package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.building.BuildingUtils;
import com.solegendary.reignofnether.roce.MapRestore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.phys.AABB;

import java.util.*;

/**
 * ROCE: the sandbox terrain tools (paint, road, trees, raise, lower, flatten, smooth, erase) and their undo.
 * One stroke (mouse down to mouse up) is one undo step; every block it changes is caught by
 * {@link com.solegendary.reignofnether.mixin.LevelSetBlockMixin}, so whatever a tree feature places is undone too.
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = com.solegendary.reignofnether.ReignOfNether.MOD_ID)
public class TerrainEdit {
    public enum Tool { PAINT, ROAD, TREES, RAISE, LOWER, FLATTEN, SMOOTH, ERASE }

    public static final Block[] GROUNDS = { Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.MOSS_BLOCK,
            Blocks.SAND, Blocks.RED_SAND, Blocks.GRAVEL, Blocks.STONE, Blocks.SNOW_BLOCK, Blocks.MYCELIUM, Blocks.NETHERRACK,
            Blocks.SOUL_SAND, Blocks.SCULK };
    public static final Block[] ROADS = { Blocks.DIRT_PATH, Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.GRAVEL, Blocks.OAK_PLANKS };
    /** the last entry is a mix of all the others */
    public static final String[] TREES = { "oak", "birch", "spruce", "jungle", "acacia", "dark_oak", "cherry", "mixed" };
    private static final List<ResourceKey<ConfiguredFeature<?, ?>>> FEATURES = List.of(TreeFeatures.OAK, TreeFeatures.BIRCH,
            TreeFeatures.SPRUCE, TreeFeatures.JUNGLE_TREE_NO_VINE, TreeFeatures.ACACIA, TreeFeatures.DARK_OAK, TreeFeatures.CHERRY);

    public static final int MAX_RADIUS = 10, MAX_ROAD = 160;
    private static final int MAX_STROKES = 40, MAX_UNDO_BLOCKS = 600_000;
    /** clients are told, but no neighbour updates: nothing pops off, flows or falls because of an edit */
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private record Stroke(int id, LinkedHashMap<BlockPos, BlockState> before) {}
    private static final Map<UUID, Deque<Stroke>> HISTORY = new HashMap<>();
    private static LinkedHashMap<BlockPos, BlockState> capture = null;
    private static ServerLevel captureLevel = null;

    /** called by the mixin before any block changes */
    public static void capture(net.minecraft.world.level.Level level, BlockPos pos) {
        if (capture == null || level != captureLevel || level.isOutsideBuildHeight(pos)) return;
        if (!capture.containsKey(pos)) capture.put(pos.immutable(), level.getBlockState(pos));
    }

    /** the history belongs to one world: a single-player client can open another without restarting */
    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onServerStopping(net.minecraftforge.event.server.ServerStoppingEvent evt) { HISTORY.clear(); }

    /** terrain is only drawn before a match: once one runs, /rts-reset would not know about the drawing */
    public static boolean allowed() { return !MapRestore.recording() && !MapRestore.restoring(); }

    /** one dab of a brush, or one segment of road from {@code from} to {@code pos} */
    public static void apply(ServerLevel level, UUID who, int strokeId, Tool tool, BlockPos pos, BlockPos from,
                             int radius, int material, int level0) {
        if (!allowed() || !level.hasChunkAt(pos)) return;
        radius = Mth.clamp(radius, 1, MAX_RADIUS);
        Deque<Stroke> strokes = HISTORY.computeIfAbsent(who, k -> new ArrayDeque<>());
        Stroke stroke = strokes.peekLast();
        if (stroke == null || stroke.id != strokeId) {
            stroke = new Stroke(strokeId, new LinkedHashMap<>());
            strokes.addLast(stroke);
        }
        capture = stroke.before;
        captureLevel = level;
        try {
            RandomSource random = level.getRandom();
            switch (tool) {
                case PAINT -> paint(level, pos, radius, GROUNDS[Math.floorMod(material, GROUNDS.length)]);
                case ROAD -> road(level, from, pos, radius, ROADS[Math.floorMod(material, ROADS.length)]);
                case TREES -> trees(level, pos, radius, Math.floorMod(material, TREES.length), random);
                case RAISE, LOWER, FLATTEN, SMOOTH -> shape(level, tool, pos, radius, level0, random);
                case ERASE -> erase(level, pos, radius);
            }
        } finally {
            capture = null;
            captureLevel = null;
        }
        if (stroke.before.isEmpty()) strokes.remove(stroke);
        trim(strokes);
        liftUnits(level, pos, from, radius);
    }

    /** puts the last stroke back; returns how many blocks changed */
    public static int undo(ServerLevel level, UUID who) {
        Deque<Stroke> strokes = HISTORY.get(who);
        if (!allowed() || strokes == null || strokes.isEmpty()) return 0;
        var entries = new ArrayList<>(strokes.removeLast().before.entrySet());
        for (int i = entries.size() - 1; i >= 0; i--) {
            var e = entries.get(i);
            if (isBuilding(level, e.getKey())) continue;      // something was built there since
            level.setBlock(e.getKey(), e.getValue(), FLAGS);
        }
        if (!entries.isEmpty()) liftUnits(level, entries.get(0).getKey(), null, MAX_RADIUS * 2);
        return entries.size();
    }

    private static void trim(Deque<Stroke> strokes) {
        int blocks = 0;
        for (Stroke s : strokes) blocks += s.before.size();
        while (strokes.size() > 1 && (strokes.size() > MAX_STROKES || blocks > MAX_UNDO_BLOCKS))
            blocks -= strokes.removeFirst().before.size();
    }

    // ---- columns ----

    /** air, fluids, trees and plants: what stands on the ground rather than being it */
    private static boolean loose(ServerLevel level, BlockPos pos, BlockState s) {
        return s.isAir() || s.is(BlockTags.LOGS) || s.is(BlockTags.LEAVES) || s.canBeReplaced()
                || s.getCollisionShape(level, pos).isEmpty() || s.is(Blocks.BAMBOO) || s.is(Blocks.CACTUS)
                || s.is(Blocks.BROWN_MUSHROOM_BLOCK) || s.is(Blocks.RED_MUSHROOM_BLOCK) || s.is(Blocks.MUSHROOM_STEM);
    }

    /** height of the highest real ground block of a column (the bed, under water) */
    public static int ground(ServerLevel level, int x, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
        while (p.getY() > level.getMinBuildHeight() && loose(level, p, level.getBlockState(p))) p.move(Direction.DOWN);
        return p.getY();
    }

    private static boolean isBuilding(ServerLevel level, BlockPos pos) { return BuildingUtils.isPosInsideAnyBuilding(false, pos); }

    /** columns under buildings, with chests and the like, or with unbreakable blocks are left alone */
    private static boolean locked(ServerLevel level, int x, int z, int y) {
        for (int dy = 0; dy <= 3; dy++) {
            BlockPos p = new BlockPos(x, y + dy, z);
            BlockState s = level.getBlockState(p);
            if (s.hasBlockEntity() || (!s.isAir() && s.getFluidState().isEmpty() && s.getDestroySpeed(level, p) < 0) || isBuilding(level, p))
                return true;
        }
        return false;
    }

    /** removes trees and plants standing on the ground; water stays water */
    private static void clearAbove(ServerLevel level, int x, int z, int y) {
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        for (int yy = top - 1; yy > y; yy--) {
            BlockPos p = new BlockPos(x, yy, z);
            BlockState s = level.getBlockState(p);
            if (s.isAir() || !loose(level, p, s) || s.hasBlockEntity() || isBuilding(level, p)) continue;
            BlockState keep = s.getFluidState().createLegacyBlock();
            if (s != keep) level.setBlock(p, keep, FLAGS);
        }
    }

    private static List<int[]> disc(BlockPos c, int radius) {
        List<int[]> out = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++)
            for (int dz = -radius; dz <= radius; dz++)
                if (dx * dx + dz * dz <= radius * radius + radius / 2)
                    out.add(new int[]{ c.getX() + dx, c.getZ() + dz });
        return out;
    }

    private static boolean soil(BlockState s) {
        return s.is(Blocks.GRASS_BLOCK) || s.is(BlockTags.DIRT) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(Blocks.SNOW_BLOCK)
                || s.is(Blocks.DIRT_PATH);
    }

    /** moves a column's surface to {@code to}, keeping what kind of ground it is */
    private static void setHeight(ServerLevel level, int x, int z, int to) {
        int old = ground(level, x, z);
        to = Mth.clamp(to, level.getMinBuildHeight() + 1, level.getMaxBuildHeight() - 40);
        if (to == old || locked(level, x, z, Math.min(old, to))) return;
        BlockState top = level.getBlockState(new BlockPos(x, old, z));
        BlockState water = level.getBlockState(new BlockPos(x, old + 1, z)).getFluidState().createLegacyBlock();
        int waterTop = old;
        while (!water.isAir() && !level.getBlockState(new BlockPos(x, waterTop + 1, z)).getFluidState().isEmpty()) waterTop++;
        clearAbove(level, x, z, old);
        BlockState under = soil(top) ? Blocks.DIRT.defaultBlockState() : top;
        if (to > old) {
            for (int y = old; y < to; y++)
                level.setBlock(new BlockPos(x, y, z), soil(top) && y < to - 3 ? Blocks.STONE.defaultBlockState() : under, FLAGS);
        } else {
            for (int y = old; y > to; y--)
                level.setBlock(new BlockPos(x, y, z), y <= waterTop ? water : Blocks.AIR.defaultBlockState(), FLAGS);
        }
        level.setBlock(new BlockPos(x, to, z), top, FLAGS);
    }

    /** natural-looking cover after shaping: grass low down, bare rock on steep slopes, snow high above the sea */
    private static void skin(ServerLevel level, List<int[]> columns) {
        int rockLine = level.getSeaLevel() + 16, snowLine = level.getSeaLevel() + 19;
        for (int[] c : columns) {
            int y = ground(level, c[0], c[1]);
            BlockPos p = new BlockPos(c[0], y, c[1]);
            BlockState top = level.getBlockState(p);
            if (!soil(top) || top.is(Blocks.DIRT_PATH) || locked(level, c[0], c[1], y)) continue;
            // a steep face (a fall of four within two blocks) shows rock here and there
            int drop = 0;
            for (Direction d : Direction.Plane.HORIZONTAL)
                drop = Math.max(drop, y - ground(level, c[0] + d.getStepX() * 2, c[1] + d.getStepZ() * 2));
            // a ragged edge to the rock and the snow
            int ragged = Math.floorMod(c[0] * 7349 + c[1] * 9151, 3);
            Block block = !level.getBlockState(p.above()).getFluidState().isEmpty() ? Blocks.DIRT
                    : y + ragged >= snowLine + 1 ? Blocks.SNOW_BLOCK : drop >= 4 && ragged == 0 || y + ragged >= rockLine + 1 ? Blocks.STONE : Blocks.GRASS_BLOCK;
            if (!top.is(block)) level.setBlock(p, block.defaultBlockState(), FLAGS);
            if (block == Blocks.STONE && soil(level.getBlockState(p.below())))        // the face a cliff shows is rock too
                level.setBlock(p.below(), Blocks.STONE.defaultBlockState(), FLAGS);
        }
    }

    // ---- tools ----

    private static void paint(ServerLevel level, BlockPos c, int radius, Block block) {
        for (int[] col : disc(c, radius)) {
            int y = ground(level, col[0], col[1]);
            if (locked(level, col[0], col[1], y)) continue;
            BlockPos p = new BlockPos(col[0], y, col[1]);
            if (level.getBlockState(p).is(block)) continue;
            clearPlant(level, p.above());
            level.setBlock(p, block.defaultBlockState(), FLAGS);
        }
    }

    /** takes a flower or grass tuft off a block that is about to change (trees stay) */
    private static void clearPlant(ServerLevel level, BlockPos p) {
        for (int i = 0; i < 2; i++, p = p.above()) {
            BlockState s = level.getBlockState(p);
            if (s.isAir() || s.is(BlockTags.LOGS) || s.is(BlockTags.LEAVES) || !(s.canBeReplaced() || s.getCollisionShape(level, p).isEmpty())) return;
            BlockState keep = s.getFluidState().createLegacyBlock();
            if (s == keep) return;
            level.setBlock(p, keep, FLAGS);
        }
    }

    private static void shape(ServerLevel level, Tool tool, BlockPos c, int radius, int flatY, RandomSource random) {
        List<int[]> columns = disc(c, radius);
        int[] target = new int[columns.size()];
        for (int i = 0; i < columns.size(); i++) {
            int x = columns.get(i)[0], z = columns.get(i)[1];
            int y = ground(level, x, z);
            double d = Math.sqrt(Mth.square(x - c.getX()) + Mth.square(z - c.getZ()));
            double fall = Math.cos(Math.min(1.0, d / (radius + 0.5)) * Math.PI / 2);
            double amount = fall * 1.2 * (0.5 + random.nextFloat());
            int step = (int) amount + (random.nextFloat() < amount - (int) amount ? 1 : 0);
            target[i] = switch (tool) {
                case RAISE -> y + step;
                case LOWER -> y - step;
                case FLATTEN -> y + Mth.clamp(flatY - y, -3, 3);
                default -> {
                    int sum = 0;
                    for (int dx = -1; dx <= 1; dx++)
                        for (int dz = -1; dz <= 1; dz++) sum += ground(level, x + dx, z + dz);
                    yield y + Mth.clamp((int) Math.round(sum / 9.0) - y, -1, 1);
                }
            };
        }
        if (tool == Tool.RAISE || tool == Tool.LOWER) limitSlope(level, columns, target, tool == Tool.RAISE ? 1 : -1, radius);
        for (int i = 0; i < columns.size(); i++) setHeight(level, columns.get(i)[0], columns.get(i)[1], target[i]);
        skin(level, columns);
    }

    /** a hill, not a pillar: no column is raised more than two blocks above (or dug below) the one beside it */
    private static void limitSlope(ServerLevel level, List<int[]> columns, int[] target, int up, int radius) {
        Map<Long, Integer> index = new HashMap<>();
        for (int i = 0; i < columns.size(); i++) index.put(BlockPos.asLong(columns.get(i)[0], 0, columns.get(i)[1]), i);
        int[] now = new int[columns.size()];
        for (int i = 0; i < now.length; i++) now[i] = ground(level, columns.get(i)[0], columns.get(i)[1]);
        boolean changed = true;
        for (int pass = 0; changed && pass <= radius * 2; pass++) {
            changed = false;
            for (int i = 0; i < columns.size(); i++) {
                if ((target[i] - now[i]) * up <= 0) continue;
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    int x = columns.get(i)[0] + d.getStepX(), z = columns.get(i)[1] + d.getStepZ();
                    Integer j = index.get(BlockPos.asLong(x, 0, z));
                    int limit = (j != null ? target[j] : ground(level, x, z)) + 2 * up;
                    if ((target[i] - limit) * up > 0) {
                        target[i] = (limit - now[i]) * up > 0 ? limit : now[i];
                        changed = true;
                    }
                }
            }
        }
    }

    /** a road from one click to the next: it follows the land, never steps more than one block at a time, and stops at water */
    private static void road(ServerLevel level, BlockPos from, BlockPos to, int radius, Block block) {
        if (from == null) from = to;
        double dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ();
        int steps = (int) Math.ceil(Math.sqrt(dx * dx + dz * dz));
        if (steps > MAX_ROAD || !level.hasChunkAt(from)) return;
        int[][] line = new int[steps + 1][];
        int[] land = new int[steps + 1], height = new int[steps + 1];
        for (int i = 0; i <= steps; i++) {
            double t = steps == 0 ? 0 : (double) i / steps;
            line[i] = new int[]{ (int) Math.round(from.getX() + dx * t), (int) Math.round(from.getZ() + dz * t) };
            land[i] = ground(level, line[i][0], line[i][1]);
        }
        for (int i = 0; i <= steps; i++) {
            int sum = 0, n = 0;
            for (int j = Math.max(0, i - 3); j <= Math.min(steps, i + 3); j++, n++) sum += land[j];
            height[i] = i == 0 || i == steps ? land[i] : (int) Math.round((double) sum / n);
        }
        for (int i = 1; i <= steps; i++) height[i] = Mth.clamp(height[i], height[i - 1] - 1, height[i - 1] + 1);
        int half = Math.max(0, (radius - 1) / 2);            // brush sizes 1..10 give roads 1..9 wide
        Map<Long, int[]> cells = new LinkedHashMap<>();       // x,z -> x, z, height, squared distance to the centre line
        for (int i = 0; i <= steps; i++)
            for (int ox = -half; ox <= half; ox++)
                for (int oz = -half; oz <= half; oz++) {
                    int d = ox * ox + oz * oz;
                    if (d > half * half + half / 2) continue;
                    int x = line[i][0] + ox, z = line[i][1] + oz, h = height[i];
                    cells.merge(BlockPos.asLong(x, 0, z), new int[]{ x, z, h, d }, (a, b) -> b[3] < a[3] ? b : a);
                }
        for (int[] cell : cells.values()) {
            int x = cell[0], z = cell[1];
            int y = ground(level, x, z);
            if (!level.getBlockState(new BlockPos(x, y + 1, z)).getFluidState().isEmpty() || locked(level, x, z, y)) continue;
            clearAbove(level, x, z, y);
            setHeight(level, x, z, cell[2]);
            level.setBlock(new BlockPos(x, ground(level, x, z), z), block.defaultBlockState(), FLAGS);
        }
    }

    private static void trees(ServerLevel level, BlockPos c, int radius, int kind, RandomSource random) {
        var registry = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        List<int[]> columns = disc(c, radius);
        Collections.shuffle(columns, new Random(random.nextLong()));
        int left = 1 + radius * radius / 8;                   // trees per dab
        for (int[] col : columns) {
            if (left <= 0) return;
            int y = ground(level, col[0], col[1]);
            BlockPos p = new BlockPos(col[0], y + 1, col[1]);
            BlockState below = level.getBlockState(p.below());
            if (!below.is(BlockTags.DIRT) && !below.is(Blocks.GRASS_BLOCK)) continue;
            if (!level.getBlockState(p).getFluidState().isEmpty() || locked(level, col[0], col[1], y) || crowded(level, p)) continue;
            var key = FEATURES.get(kind < FEATURES.size() ? kind : random.nextInt(FEATURES.size()));
            clearPlant(level, p);
            // dark oak only grows from a 2x2 trunk, which the feature checks itself
            if (registry.getOrThrow(key).place(level, level.getChunkSource().getGenerator(), random, p)) left--;
        }
    }

    /** a trunk already stands within two blocks, or a building is close */
    private static boolean crowded(ServerLevel level, BlockPos p) {
        for (int dx = -3; dx <= 3; dx++)
            for (int dz = -3; dz <= 3; dz++)
                for (int dy = -2; dy <= 3; dy++) {
                    BlockPos q = p.offset(dx, dy, dz);
                    if (isBuilding(level, q)) return true;
                    if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2 && level.getBlockState(q).is(BlockTags.LOGS)) return true;
                }
        return false;
    }

    /** takes away whole trees, plants and drawn roads */
    private static void erase(ServerLevel level, BlockPos c, int radius) {
        List<int[]> columns = disc(c, radius);
        for (int[] col : columns) {
            int y = ground(level, col[0], col[1]);
            int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, col[0], col[1]);
            for (int yy = y + 1; yy < top; yy++) {
                BlockPos p = new BlockPos(col[0], yy, col[1]);
                if (level.getBlockState(p).is(BlockTags.LOGS)) fell(level, p, c, radius);
            }
            if (locked(level, col[0], col[1], y)) continue;
            clearAbove(level, col[0], col[1], y);
            BlockPos p = new BlockPos(col[0], y, col[1]);
            BlockState s = level.getBlockState(p);
            // the dirt a tree leaves under its trunk goes back to grass, like a drawn road
            boolean bare = s.is(Blocks.DIRT) && level.getBlockState(p.above()).getFluidState().isEmpty();
            for (Block road : ROADS) bare |= s.is(road);
            if (bare) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), FLAGS);
        }
    }

    /** removes the tree a log belongs to: its logs, then the leaves near them */
    private static void fell(ServerLevel level, BlockPos start, BlockPos c, int radius) {
        Deque<BlockPos> open = new ArrayDeque<>(List.of(start));
        List<BlockPos> logs = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>(open);
        int reach = radius + 4;
        while (!open.isEmpty() && logs.size() < 200) {
            BlockPos p = open.poll();
            if (!level.getBlockState(p).is(BlockTags.LOGS) || isBuilding(level, p)) continue;
            logs.add(p);
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1)))
                if (Math.abs(q.getX() - c.getX()) <= reach && Math.abs(q.getZ() - c.getZ()) <= reach && seen.add(q.immutable()))
                    open.add(q.immutable());
        }
        for (BlockPos log : logs) level.setBlock(log, Blocks.AIR.defaultBlockState(), FLAGS);
        for (BlockPos log : logs)
            for (BlockPos q : BlockPos.betweenClosed(log.offset(-3, -2, -3), log.offset(3, 3, 3)))
                if (level.getBlockState(q).is(BlockTags.LEAVES) && !isBuilding(level, q))
                    level.setBlock(q, Blocks.AIR.defaultBlockState(), FLAGS);
    }

    /** units and players the new ground has swallowed are set on top of it */
    private static void liftUnits(ServerLevel level, BlockPos a, BlockPos b, int radius) {
        AABB area = new AABB(a);
        if (b != null) area = area.minmax(new AABB(b));
        area = area.inflate(radius + 2, 0, radius + 2).setMinY(level.getMinBuildHeight()).setMaxY(level.getMaxBuildHeight());
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (level.noCollision(e)) continue;
            double y = ground(level, e.getBlockX(), e.getBlockZ()) + 1;
            if (y > e.getY()) e.teleportTo(e.getX(), y, e.getZ());
        }
    }
}

package com.aoe2mod.economy;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A farm built by a Villager: 5x5, one water cell in the middle, 24 farmland cells of wheat. "Centre" y = ground
 * (crop layer); farmland and water at y-1. Each farm has only one Villager (like AoE2).
 */
public final class FarmPlots {
    /** v664: the economy is only Wood + Gold: Farms disabled for every faction (button, command, AI). Farm code kept so old worlds still load. */
    public static final boolean ENABLED = false;
    public static final int HALF = 2;
    public static final int CELLS = (2 * HALF + 1) * (2 * HALF + 1);      // 25 (middle cell is water)
    public static final int COST_WOOD = 60;
    private static final int MIN_RING = 7, MAX_RING = 18;
    private static final Map<Long, Long> RESERVED = new ConcurrentHashMap<>();   // centre → reservation expiry time
    private static final Map<Long, java.util.UUID> HOLDER = new ConcurrentHashMap<>();   // centre → villager holding the reservation (v473)

    /** v473: clear every reservation (switch / enter a new world): this map is static so old reservations used to survive across world joins. */
    public static void clearAll() { RESERVED.clear(); HOLDER.clear(); }

    public static void reserve(BlockPos center, long until, java.util.UUID holder) { reserve(center, until); HOLDER.put(center.asLong(), holder); }

    /** A reservation only means something while the holding villager is alive and still ordered to build exactly there. */
    private static boolean stale(ServerLevel level, long key) {
        java.util.UUID h = HOLDER.get(key);
        if (h == null) return false;
        if (level.getEntity(h) instanceof com.aoe2mod.entity.VillagerUnit v && v.isAlive()) {
            BlockPos fo = v.getFarmOrder();
            return fo == null || fo.asLong() != key;
        }
        return true;
    }

    private FarmPlots() {}

    public static void reserve(BlockPos center, long until) { RESERVED.put(center.asLong(), until); }

    public static void release(BlockPos center) { RESERVED.remove(center.asLong()); HOLDER.remove(center.asLong()); }

    private static boolean reservedNear(ServerLevel level, BlockPos c, long now) {
        for (Map.Entry<Long, Long> e : RESERVED.entrySet()) {
            if (e.getValue() < now || stale(level, e.getKey())) continue;
            BlockPos o = BlockPos.of(e.getKey());
            if (Math.abs(o.getX() - c.getX()) <= 2 * HALF + 1 && Math.abs(o.getZ() - c.getZ()) <= 2 * HALF + 1) return true;
        }
        return false;
    }

    /** Find the nearest flat free spot to `core`; null if none. */
    @Nullable
    public static BlockPos findSite(ServerLevel level, BlockPos core) {
        long now = level.getGameTime();
        for (int r = MIN_RING; r <= MAX_RING; r++) {
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int cx = core.getX() + dx, cz = core.getZ() + dz;
                    BlockPos c = validCenter(level, cx, cz);
                    if (c == null || reservedNear(level, c, now)) continue;
                    double d = dx * dx + dz * dz;
                    if (d < bestD) {
                        bestD = d;
                        best = c;
                    }
                }
            }
            if (best != null) return best;
        }
        return null;
    }

    /**
     * Farm around a Mill / Town Center (Shift+click): nearest free spot about 1 cell from the building edge, not over buildings / other farms / reserved spots.
     * `extent` = largest half side of the building (blocks).
     */
    @Nullable
    public static BlockPos findAround(ServerLevel level, BlockPos core, int extent) {
        long now = level.getGameTime();
        int r0 = extent + HALF + 2;
        for (int r = r0; r <= r0 + 12; r++) {
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int cx = core.getX() + dx, cz = core.getZ() + dz;
                    Check chk = check(level, cx, cz);
                    if (!chk.ok()) continue;
                    BlockPos c = new BlockPos(cx, chk.y(), cz);
                    if (reservedNear(level, c, now) || overlapsFarmOrBuilding(level, c)) continue;
                    double d = dx * dx + dz * dz;
                    if (d < bestD) { bestD = d; best = c; }
                }
            }
            if (best != null) return best;
        }
        return null;
    }

    private static boolean overlapsFarmOrBuilding(ServerLevel level, BlockPos c) {
        for (int dx = -HALF - 1; dx <= HALF + 1; dx++) {
            for (int dz = -HALF - 1; dz <= HALF + 1; dz++) {
                boolean edge = Math.abs(dx) == HALF + 1 || Math.abs(dz) == HALF + 1;
                BlockPos g = new BlockPos(c.getX() + dx, c.getY() - 1, c.getZ() + dz);
                if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, g)) return true;
                if (edge) continue;                                                          // the outer rim only keeps distance from buildings
                if (level.getBlockState(g).getBlock() instanceof com.aoe2mod.block.FieldSoilBlock
                        || level.getBlockState(g.above()).getBlock() instanceof com.aoe2mod.block.FieldCropBlock) return true;
            }
        }
        return false;
    }

    /** Y of the first empty cell above ground (skipping leaves / logs / grass). Doesn't use the NO_LEAVES heightmap since the client lacks it. */
    public static int groundTop(net.minecraft.world.level.LevelReader level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        int min = level.getMinBuildHeight();
        while (y > min) {
            BlockState st = level.getBlockState(new BlockPos(x, y - 1, z));
            if (st.isAir() || st.is(BlockTags.LEAVES) || st.is(BlockTags.LOGS) || (st.canBeReplaced() && st.getFluidState().isEmpty())) y--;
            else break;
        }
        return y;
    }

    @Nullable
    private static BlockPos validCenter(ServerLevel level, int cx, int cz) {
        if (!level.hasChunksAt(cx - HALF, cz - HALF, cx + HALF, cz + HALF)) return null;
        int h = groundTop(level, cx, cz);
        for (int dx = -HALF; dx <= HALF; dx++) {
            for (int dz = -HALF; dz <= HALF; dz++) {
                int x = cx + dx, z = cz + dz;
                if (groundTop(level, x, z) != h) return null;
                if (!level.getBlockState(new BlockPos(x, h - 1, z)).is(BlockTags.DIRT)) return null;
                BlockState above = level.getBlockState(new BlockPos(x, h, z));
                if (!(above.isAir() || above.canBeReplaced()) || !above.getFluidState().isEmpty()) return null;
                if (!level.getBlockState(new BlockPos(x, h + 1, z)).isAir()) return null;
            }
        }
        return new BlockPos(cx, h, cz);
    }

    /**
     * Check a 5x5 farm at (cx, cz) can be placed anywhere (no Mill / Town Center needed): terrain varies at most 2 blocks,
     * not on water / logs, clear above. Returns the crop layer y (= highest column), or Integer.MIN_VALUE if not placeable.
     * Shared by client (ghost) and server (confirm); lower spots are filled with earth when built.
     */
    public record Check(int y, String bad) {
        public boolean ok() { return bad == null; }
    }

    public static int checkCenter(net.minecraft.world.level.LevelReader level, int cx, int cz) {
        Check c = check(level, cx, cz);
        return c.ok() ? c.y() : Integer.MIN_VALUE;
    }

    /** Like checkCenter but returns the reason (lang key gui.aoe2.farm.bad.*) when not placeable. */
    public static Check check(net.minecraft.world.level.LevelReader level, int cx, int cz) {
        // v125 (like RoN): place nearly anywhere. The farm levels itself to the CENTRE height, clears plants / protruding earth, fills dips.
        // Only refuses: chunk not loaded, too steep (>8 blocks), water, or over a building / another farm (server checks more).
        if (!level.hasChunksAt(cx - HALF, cz - HALF, cx + HALF, cz + HALF)) return new Check(0, "chunk");
        int cy = groundTop(level, cx, cz);
        if (cy <= level.getMinBuildHeight() + 1) return new Check(cy, "chunk");
        for (int dx = -HALF; dx <= HALF; dx++) {
            for (int dz = -HALF; dz <= HALF; dz++) {
                int x = cx + dx, z = cz + dz;
                int h = groundTop(level, x, z);
                if (Math.abs(h - cy) > 8) return new Check(cy, "slope");
                if (!level.getBlockState(new BlockPos(x, h - 1, z)).getFluidState().isEmpty()) return new Check(cy, "water");
            }
        }
        return new Check(cy, null);
    }

    /** Whether another farm already has this spot reserved. */
    public static boolean taken(ServerLevel level, BlockPos center, long now) { return reservedNear(level, center, now); }

    /** Cell i (0 = centre water, 1..24 = farmland) of the farm centred at `c`. */
    public static BlockPos cell(BlockPos c, int i) {
        if (i == 0) return c;
        int n = i - 1;
        int idx = n >= 12 ? n + 1 : n;                       // skip the middle cell (idx 12 in the 5x5 grid)
        return c.offset(idx % 5 - HALF, 0, idx / 5 - HALF);
    }

    /** Build cell i (levelled to the centre's crop layer y); returns false if the cell is inside a building (skipped). */
    public static boolean build(ServerLevel level, BlockPos c, int i) {
        BlockPos p = cell(c, i);
        BlockPos ground = p.below();
        if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, ground) || com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, p)) return false;
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, p.getX(), p.getZ());
        for (int y = Math.min(top + 1, p.getY() + 12); y >= p.getY(); y--) {         // clear everything above the field (trees, grass, higher earth)
            BlockPos q = new BlockPos(p.getX(), y, p.getZ());
            BlockState st = level.getBlockState(q);
            if (st.isAir() || level.getBlockEntity(q) != null || com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, q)) continue;
            level.setBlock(q, Blocks.AIR.defaultBlockState(), 3);
        }
        for (int y = ground.getY(); y > ground.getY() - 10; y--) {                    // dip: fill earth until it meets ground
            BlockPos fill = new BlockPos(p.getX(), y, p.getZ());
            BlockState st = level.getBlockState(fill);
            if (!(st.isAir() || st.canBeReplaced() || !st.getFluidState().isEmpty())) break;
            level.setBlock(fill, Blocks.DIRT.defaultBlockState(), 3);
        }
        if (i == 0) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(ground, Blocks.WATER.defaultBlockState(), 3);
            return true;
        }
        level.setBlock(ground, com.aoe2mod.registry.ModBlocks.FIELD_SOIL.get().defaultBlockState(), 3);
        level.setBlock(p, com.aoe2mod.registry.ModBlocks.FIELD_CROP.get().defaultBlockState().setValue(CropBlock.AGE, 0), 3);
        return true;
    }

    // ---------------------------------------------------------------- v363: farm foundation
    /** A 5x5 player-colour carpet laid as soon as the build order is accepted, so players see where the farmer will build. Cells vanish as build() clears them. */
    public static void markFoundation(ServerLevel level, BlockPos c, net.minecraft.world.item.DyeColor dye) {
        net.minecraft.world.level.block.Block carpet = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
                new net.minecraft.resources.ResourceLocation("minecraft", dye.getName() + "_carpet"));
        if (carpet == Blocks.AIR) return;
        for (int i = 0; i < CELLS; i++) {
            BlockPos p = i == 0 ? c : cell(c, i);
            BlockState here = level.getBlockState(p);
            if (!(here.isAir() || (here.canBeReplaced() && here.getFluidState().isEmpty()))) continue;
            if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, p) || com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, p.below())) continue;
            if (!level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)) continue;
            level.setBlock(p, carpet.defaultBlockState(), 2);
        }
    }

    /** Remove leftover floor carpet (order cancelled / farmer died / farm done). Only removes carpet at the farm's crop layer. */
    public static void clearFoundation(ServerLevel level, BlockPos c) {
        for (int i = 0; i < CELLS; i++) {
            BlockPos p = i == 0 ? c : cell(c, i);
            if (level.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.WoolCarpetBlock) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
    }
}

package com.aoe2mod.building;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;

/** Geometry and placement checks for buildings (shared by the server and the client preview). */
public final class BuildingPlacement {
    private BuildingPlacement() {}

    /** The template's front is -z (north); rotate so the front faces the player. */
    public static Rotation rotationFor(Direction look) {
        return switch (look) {
            case NORTH -> Rotation.CLOCKWISE_180;
            case EAST -> Rotation.COUNTERCLOCKWISE_90;
            case WEST -> Rotation.CLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    /** World position of template cell (lx, ly, lz); origin is the floor's middle cell (where the core goes). */
    public static BlockPos worldPos(BlockPos origin, Building b, int lx, int ly, int lz, Rotation r) { return worldPos(origin, b, "", lx, ly, lz, r); }

    /** v751: as above but with the frame of architecture set `v` (The Horde has its own frames). */
    public static BlockPos worldPos(BlockPos origin, Building b, String v, int lx, int ly, int lz, Rotation r) {
        int rx = lx - b.w(v) / 2;
        int rz = lz - b.d(v) / 2;
        int wx;
        int wz;
        switch (r) {
            case CLOCKWISE_90 -> { wx = -rz; wz = rx; }
            case CLOCKWISE_180 -> { wx = -rx; wz = -rz; }
            case COUNTERCLOCKWISE_90 -> { wx = rz; wz = -rx; }
            default -> { wx = rx; wz = rz; }
        }
        return origin.offset(wx, ly, wz);
    }

    public static AABB footprint(BlockPos origin, Building b, Rotation r) { return footprint(origin, b, "", r); }

    public static AABB footprint(BlockPos origin, Building b, String v, Rotation r) {
        BlockPos a = worldPos(origin, b, v, 0, 0, 0, r);
        BlockPos c = worldPos(origin, b, v, b.w(v) - 1, 0, b.d(v) - 1, r);
        return new AABB(Math.min(a.getX(), c.getX()), origin.getY(), Math.min(a.getZ(), c.getZ()),
                Math.max(a.getX(), c.getX()) + 1, origin.getY() + b.h(v), Math.max(a.getZ(), c.getZ()) + 1);
    }

    /** v614 (like RoN: building borders may not overlap even at different heights): for normal buildings, the overlap check area spans the full world height. */
    public static AABB columnOf(AABB fp, Building b) {
        return b == Building.BRIDGE ? fp : new AABB(fp.minX, -64.0D, fp.minZ, fp.maxX, 320.0D, fp.maxZ);
    }

    /** Gaps under the floor deeper than 3 blocks get scaffolding (at most this many blocks). */
    public static final int MAX_SCAFFOLD = 8;

    private static boolean open(BlockState s) {
        return s.isAir() || s.canBeReplaced();
    }

    /** Returns null if placeable, otherwise the lang key suffix after "message.aoe2.building.". */
    @Nullable
    public static String check(Level level, BlockPos origin, Building b, Rotation r) { return check(level, origin, b, "", r); }

    @Nullable
    public static String check(Level level, BlockPos origin, Building b, String v, Rotation r) {
        if (origin.getY() + b.h(v) >= level.getMaxBuildHeight() || origin.getY() - 4 <= level.getMinBuildHeight()) return "height";
        if (com.aoe2mod.economy.AreaRegistry.overlapsBuilding(level, columnOf(footprint(origin, b, v, r).deflate(0.01D), b))) return "overlap";   // don't place over another building
        final boolean dock = b == Building.BRIDGE;          // v414: the Dock may stick out over water (pier), the core must be on land
        int waterCols = 0;
        final boolean sunk = Building.sinks(b, v);                 // v837: bottom layer goes into the ground (RoN): it may replace solid ground
        for (int lx = 0; lx < b.w(v); lx++) {
            for (int lz = 0; lz < b.d(v); lz++) {
                BlockPos col = worldPos(origin, b, v, lx, 0, lz, r);
                BlockPos q = sunk ? col : col.below();
                BlockState qs = level.getBlockState(q);
                int depth = 0;
                boolean overWater = false;
                while (open(qs) || !qs.getFluidState().isEmpty()) {
                    if (!qs.getFluidState().isEmpty()) {
                        if (!dock) return "water";
                        overWater = true;
                        break;                                       // column on water: the depth doesn't matter
                    }
                    depth++;
                    if (depth > MAX_SCAFFOLD) return "steep";
                    q = q.below();
                    qs = level.getBlockState(q);
                }
                if (overWater) waterCols++;
                for (int ly = sunk ? 1 : 0; ly < b.h(v); ly++) {
                    BlockState s = level.getBlockState(col.above(ly));
                    if (!s.getFluidState().isEmpty()) return "water";
                    if (!open(s) && !s.is(net.minecraft.tags.BlockTags.LEAVES)) return "blocked";   // leaves don't block the foundation
                }
            }
        }
        if (dock) {
            BlockState under = level.getBlockState(origin.below());
            // v612: bridge: no core-on-land requirement; segments follow each other, columns over water get piles
        }
        return null;
    }

    /** v414: rotate the Dock so the front half (pier) is over water as much as possible. */
    public static Rotation dockRotation(Level level, BlockPos origin, Building b) {
        Rotation best = Rotation.NONE;
        int bestN = -1;
        for (Rotation r : Rotation.values()) {
            int n = 0;
            for (int lx = 0; lx < b.width; lx++) {
                for (int lz = 0; lz < b.depth / 2; lz++) {
                    BlockPos c = worldPos(origin, b, lx, 0, lz, r);
                    if (!level.getFluidState(c.below()).isEmpty() || !level.getFluidState(c.below(2)).isEmpty()) n++;
                }
            }
            if (n > bestN) { bestN = n; best = r; }
        }
        return best;
    }

    /** Fill earth under the floor (at most 3 blocks); deeper gaps get scaffolding from the ground up to the floor (like RoN). */
    public static void fillBase(Level level, BlockPos origin, Building b, Rotation r) { fillBase(level, origin, b, "", r); }

    public static void fillBase(Level level, BlockPos origin, Building b, String v, Rotation r) {
        BlockState scaffold = Blocks.SCAFFOLDING.defaultBlockState()
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.STABILITY_DISTANCE, 0)
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false);
        for (int lx = 0; lx < b.w(v); lx++) {
            for (int lz = 0; lz < b.d(v); lz++) {
                for (int ly = 0; ly < b.h(v); ly++) {                       // clear leaves inside the build volume
                    BlockPos lp = worldPos(origin, b, v, lx, ly, lz, r);
                    if (level.getBlockState(lp).is(net.minecraft.tags.BlockTags.LEAVES)) level.setBlock(lp, Blocks.AIR.defaultBlockState(), 2 | 16);
                }
                BlockPos top = worldPos(origin, b, v, lx, 0, lz, r).below();
                if (b == Building.BRIDGE) {                      // v612 (formerly v414): columns over water aren't filled with earth; drive wooden piles to the bottom in some columns
                    boolean water = false;
                    BlockPos w = top;
                    for (int i = 0; i < 4; i++) {
                        BlockState ws = level.getBlockState(w);
                        if (!ws.getFluidState().isEmpty()) { water = true; break; }
                        if (!open(ws)) break;
                        w = w.below();
                    }
                    if (water) {
                        if (lx % 2 == 1 && lz % 2 == 0) {
                            BlockPos p = top.below();
                            for (int i = 0; i < 12; i++) {
                                BlockState ps = level.getBlockState(p);
                                if (!open(ps) && ps.getFluidState().isEmpty()) break;
                                level.setBlock(p, Blocks.SPRUCE_LOG.defaultBlockState(), 2 | 16);
                                p = p.below();
                            }
                        }
                        continue;
                    }
                }
                int gap = 0;
                for (BlockPos q = top; gap <= MAX_SCAFFOLD && open(level.getBlockState(q)); q = q.below()) gap++;
                if (gap > 3 && gap <= MAX_SCAFFOLD) {
                    BlockPos q = top;
                    for (int i = 0; i < gap; i++) {
                        level.setBlock(q, scaffold.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BOTTOM, i == gap - 1), 2 | 16);
                        q = q.below();
                    }
                    continue;
                }
                BlockPos q = top;
                for (int i = 0; i < 3 && open(level.getBlockState(q)); i++) {
                    level.setBlock(q, Blocks.DIRT.defaultBlockState(), 3);
                    q = q.below();
                }
            }
        }
    }

    /** Remove scaffolding under the floor: on completion the outer rim becomes a stone wall with a hollow inside; on cancel remove it all. */
    public static void clearScaffold(Level level, BlockPos origin, Building b, Rotation r, boolean finished) { clearScaffold(level, origin, b, "", r, finished); }

    public static void clearScaffold(Level level, BlockPos origin, Building b, String v, Rotation r, boolean finished) {
        for (int lx = 0; lx < b.w(v); lx++) {
            for (int lz = 0; lz < b.d(v); lz++) {
                boolean edge = lx == 0 || lz == 0 || lx == b.w(v) - 1 || lz == b.d(v) - 1;
                BlockPos q = worldPos(origin, b, v, lx, 0, lz, r).below();
                for (int i = 0; i <= MAX_SCAFFOLD + 1; i++) {
                    BlockState st = level.getBlockState(q);
                    if (st.is(Blocks.SCAFFOLDING)) {
                        level.setBlock(q, finished && edge ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16);
                    } else if (i > 0 && !st.isAir()) break;
                    q = q.below();
                }
            }
        }
    }

    /** Build the whole building at once (for map starting spots): floor, all blocks, then the core owned by the owner. */
    public static void buildInstantly(net.minecraft.server.level.ServerLevel level, BlockPos origin, Building b, Rotation r,
                                      @Nullable java.util.UUID owner, int color) {
        buildInstantly(level, origin, b, r, owner, color, true);
    }

    /** v667: placeBlocks = false: only place the core, owner, hitbox, area (the caller places template blocks gradually, e.g. a Portal growing wooden trim). */
    public static void buildInstantly(net.minecraft.server.level.ServerLevel level, BlockPos origin, Building b, Rotation r,
                                      @Nullable java.util.UUID owner, int color, boolean placeBlocks) {
        String v = BuildingTemplate.variantOf(level.getServer(), owner);
        if (placeBlocks) fillBase(level, origin, b, v, r);
        BuildingTemplate t = BuildingTemplate.get(level.getServer(), b, v);
        for (BuildingTemplate.Entry e : placeBlocks ? t.entries : java.util.List.<BuildingTemplate.Entry>of()) {
            if (e.x() == b.w(v) / 2 && e.y() == 0 && e.z() == b.d(v) / 2) continue;       // core cell placed later
            level.setBlock(worldPos(origin, b, v, e.x(), e.y(), e.z(), r),
                    com.aoe2mod.civ.PlayerColor.byOrdinal(color).recolor(e.state()).rotate(r), 3);
        }
        level.setBlock(origin, com.aoe2mod.registry.ModBlocks.AREAS.get(b.core).get().defaultBlockState(), 3);
        if (level.getBlockEntity(origin) instanceof com.aoe2mod.block.OwnedBlockEntity owned) {
            owned.setBuilding(b, r, v);
            owned.setOwner(owner);
        }
        BuildingHitbox.seal(level, origin, b, v, r);
        if (com.aoe2mod.game.NetherZone.spreads(b)) com.aoe2mod.game.NetherZone.register(level, origin, owner, b);      // v623: open the Nether zone
        com.aoe2mod.game.GloomZone.onBuilt(level, origin, b, owner);      // v630: The Horde's Gloom
    }
}

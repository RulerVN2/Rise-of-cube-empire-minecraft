package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Soldiers / villagers / trade carts may not stand on leaves (v351: nor on pumpkins / melons). Ground leaves are 1 block so soldiers could jump up and climb the canopy.
 * Pathfinding already treats leaves as blocking, but direct move orders (moveControl) or pushing can still put a soldier on them.
 * Runs server side every few ticks: if standing on leaves, move to the nearest non-leaf ground (expanding rings).
 */
public final class LeafGuard {
    private LeafGuard() {}

    public static void check(Mob m) {
        if (m.level().isClientSide || m.tickCount % 3 != 0) return;
        Entity root = m.getRootVehicle();                                    // mounted soldiers: check and move the whole stack
        if (!m.onGround() && !root.onGround()) return;
        if (!onLeaves(m.level(), root)) return;
        BlockPos safe = findGround(m.level(), root);
        if (safe == null) return;
        root.moveTo(safe.getX() + 0.5D, safe.getY(), safe.getZ() + 0.5D, root.getYRot(), root.getXRot());
        root.setDeltaMovement(0.0D, 0.0D, 0.0D);
        root.fallDistance = 0.0F;
        m.getNavigation().stop();                                            // so goals repath from the ground
    }

    private static boolean onLeaves(Level level, Entity e) {
        BlockPos below = BlockPos.containing(e.getX(), e.getY() - 0.2D, e.getZ());
        BlockState st = level.getBlockState(below);
        return st.is(BlockTags.LEAVES) || cropBlock(st);
    }

    /** v351: pumpkins / melons are harvestable food blocks, not walkable ground: soldiers may not stand on them. */
    static boolean cropBlock(BlockState st) {
        return st.is(net.minecraft.world.level.block.Blocks.PUMPKIN) || st.is(net.minecraft.world.level.block.Blocks.MELON)
                || st.is(net.minecraft.world.level.block.Blocks.CARVED_PUMPKIN)
                || st.is(net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH) || st.getBlock() instanceof com.aoe2mod.block.DepositBlock;
    }

    /** Nearest standable cell (solid non-leaf floor, 2 clear above), scanning down below canopies; null if none. */
    static BlockPos findGround(Level level, Entity e) {
        BlockPos o = e.blockPosition();
        for (int r = 0; r <= 6; r++) {
            BlockPos best = null;
            double bestD = 1.0E9D;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;       // take only ring r's edge
                    BlockPos c = standable(level, o.getX() + dx, o.getY(), o.getZ() + dz);
                    if (c == null) continue;
                    double d = c.distSqr(o);
                    if (d < bestD) { bestD = d; best = c; }
                }
            }
            if (best != null) return best;
        }
        return null;
    }

    /** From height y down at most 14 blocks in column (x, z): the first standable cell whose floor isn't leaves. */
    private static BlockPos standable(Level level, int x, int y, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int yy = y + 1; yy >= y - 14 && yy > level.getMinBuildHeight(); yy--) {
            p.set(x, yy, z);
            BlockState floor = level.getBlockState(p.below());
            if (floor.is(BlockTags.LEAVES) || cropBlock(floor)) continue;              // still leaves / pumpkin / melon: keep going down
            if (floor.isAir() || !floor.getFluidState().isEmpty()) continue;
            if (!level.getFluidState(p).isEmpty()) continue;                       // don't land in water
            if (!floor.isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)) continue;
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty() || !level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) continue;   // no room to stand (leaves / blocks overhead)
            return p.immutable();
        }
        return null;
    }
}

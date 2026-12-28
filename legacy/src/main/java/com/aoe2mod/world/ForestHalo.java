package com.aoe2mod.world;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * AoE2 style blocking forest: around each Arabia tree trunk place 2 layers of low leaves (2 high, soldiers step up at most 1 so can't climb),
 * so the forest is a solid mass: soldiers/villagers/horses can't cross, only go around or chop from outside in.
 * Leaves aren't "persistent" so vanilla rules: they decay when no wood is near; villagers chopping clear leftover leaves at once (release).
 */
public final class ForestHalo {
    /** Offset cell (dx, dz) is in the ring if dx² + dz² ≤ 5 (21 cells: a 5x5 square minus 4 corners). */
    private static final int R2 = 5;

    private ForestHalo() {}

    /** Call after the tree grows: ring trunk `trunk` with 2 layers of the canopy's leaves. */
    public static void surround(LevelAccessor level, BlockPos trunk, boolean acacia) {
        surround(level, trunk, acacia ? Blocks.ACACIA_LEAVES : Blocks.OAK_LEAVES);
    }

    /** As above but choose the leaf type (RoN Arabia uses spruce leaves); grass or sand ground both fine. */
    public static void surround(LevelAccessor level, BlockPos trunk, net.minecraft.world.level.block.Block leafBlock) {
        BlockState leaf = leafBlock.defaultBlockState().setValue(LeavesBlock.PERSISTENT, false);
        BlockPos.MutableBlockPos c = new BlockPos.MutableBlockPos();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if ((dx == 0 && dz == 0) || dx * dx + dz * dz > R2) continue;
                int dist = Math.min(6, Math.abs(dx) + Math.abs(dz));            // leaf distance to trunk (small enough not to decay)
                for (int dy : new int[]{0, -1, 1}) {                              // ground may differ by 1 block around the trunk
                    c.set(trunk.getX() + dx, trunk.getY() + dy, trunk.getZ() + dz);
                    if (!level.getBlockState(c).isAir() || !level.getBlockState(c.above()).isAir()) continue;
                    if (!level.getBlockState(c.below()).is(Blocks.GRASS_BLOCK) && !level.getBlockState(c.below()).is(Blocks.SAND)) continue;
                    level.setBlock(c, leaf.setValue(LeavesBlock.DISTANCE, dist), 2);
                    level.setBlock(c.above(), leaf.setValue(LeavesBlock.DISTANCE, dist), 2);
                    break;
                }
            }
        }
    }

    /** A log was just chopped at `log`: clear ring leaf cells with no log nearby (villagers can pass the chopped spot). */
    public static void release(LevelAccessor level, BlockPos log) {
        BlockPos.MutableBlockPos c = new BlockPos.MutableBlockPos();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > R2) continue;
                for (int y = log.getY() - 3; y <= log.getY() + 1; y++) {
                    c.set(log.getX() + dx, y, log.getZ() + dz);
                    BlockState st = level.getBlockState(c);
                    if (!st.is(BlockTags.LEAVES) || (st.hasProperty(LeavesBlock.PERSISTENT) && st.getValue(LeavesBlock.PERSISTENT))) continue;
                    if (!isGroundLayer(level, c) || supported(level, c)) continue;
                    level.setBlock(c, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    /** Leaves in the 1 or 2 layers next to ground (not canopy). */
    private static boolean isGroundLayer(LevelAccessor level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState b = level.getBlockState(below);
        if (!b.is(BlockTags.LEAVES)) return !b.isAir();
        return !level.getBlockState(below.below()).is(BlockTags.LEAVES) && !level.getBlockState(below.below()).isAir();
    }

    private static boolean supported(LevelAccessor level, BlockPos pos) {
        BlockPos.MutableBlockPos c = new BlockPos.MutableBlockPos();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > R2) continue;
                for (int dy = -1; dy <= 1; dy++) {
                    c.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (level.getBlockState(c).is(BlockTags.LOGS)) return true;
                }
            }
        }
        return false;
    }
}

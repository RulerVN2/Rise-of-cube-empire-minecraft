package com.aoe2mod.world;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Rừng chặn đường như AoE2: quanh gốc mỗi cây Arabia đặt 2 lớp lá thấp (cao 2 block, lính bước lên tối đa 1 block nên không trèo qua được),
 * nên cả khu rừng thành một mảng đặc: lính/dân/ngựa không đi xuyên qua, chỉ đi vòng hoặc chặt dần từ ngoài vào.
 * Lá không "persistent" nên theo cơ chế vanilla: khi hết gỗ gần đó lá tự rụng; Villager chặt gỗ thì dọn lá thừa ngay (release).
 */
public final class ForestHalo {
    /** Ô lệch (dx, dz) thuộc vành đai nếu dx² + dz² ≤ 5 (21 ô: hình vuông 5x5 bỏ 4 góc). */
    private static final int R2 = 5;

    private ForestHalo() {}

    /** Gọi sau khi cây đã mọc: bao quanh gốc `trunk` bằng 2 lớp lá cùng loại với tán cây. */
    public static void surround(LevelAccessor level, BlockPos trunk, boolean acacia) {
        surround(level, trunk, acacia ? Blocks.ACACIA_LEAVES : Blocks.OAK_LEAVES);
    }

    /** Như trên nhưng chọn loại lá (RoN Arabia dùng lá vân sam); mặt đất cỏ hoặc cát đều được. */
    public static void surround(LevelAccessor level, BlockPos trunk, net.minecraft.world.level.block.Block leafBlock) {
        BlockState leaf = leafBlock.defaultBlockState().setValue(LeavesBlock.PERSISTENT, false);
        BlockPos.MutableBlockPos c = new BlockPos.MutableBlockPos();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if ((dx == 0 && dz == 0) || dx * dx + dz * dz > R2) continue;
                int dist = Math.min(6, Math.abs(dx) + Math.abs(dz));            // khoảng cách lá tới thân (đủ nhỏ để không bị rụng)
                for (int dy : new int[]{0, -1, 1}) {                              // mặt đất có thể lệch 1 block quanh gốc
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

    /** Một khúc gỗ vừa bị chặt tại `log`: dọn các ô lá vành đai không còn khúc gỗ nào gần (dân làng đi được qua chỗ đã chặt). */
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

    /** Lá ở 1 hoặc 2 lớp sát mặt đất (không phải tán cây). */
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

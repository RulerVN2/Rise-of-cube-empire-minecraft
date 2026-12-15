package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Hải quân (v414): các phép kiểm tra "nước đi tàu được". Tàu luôn nổi ở mặt nước nên mọi thứ tính trên lưới 2D (x, z) tại tầng mặt nước `sea`.
 * <ul>
 *   <li>wet: ô có nước ở tầng mặt, phía trên trống (không cầu tàu / cầu / vách đá chìa ra).</li>
 *   <li>deep: wet và sâu ít nhất 2 block (bãi cạn 1 block không tính).</li>
 *   <li>navigable: tâm là nước sâu và cả vùng 3x3 quanh nó đều wet (v492: trước đây 5x5), tức kênh / sông rộng từ 3 khối trở lên tàu đi được: không mắc cạn, không cạ vào đất.</li>
 * </ul>
 * Chunk chưa tải coi như không đi được (không bao giờ ép tải chunk).
 */
public final class ShipWater {
    public static final int NONE = Integer.MIN_VALUE;
    /** Bán kính (ô) phải toàn nước quanh tâm tàu. */
    public static final int CLEAR = 1;

    private ShipWater() {}

    /** Tầng (y) của khối nước trên cùng ở cột (x, z), dò từ yHint + 3 xuống yHint - 10; NONE nếu gặp khối đặc (từ yHint trở xuống) trước hoặc không có nước. */
    public static int surface(Level level, int x, int z, int yHint) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, yHint, z);
        if (!level.isLoaded(p)) return NONE;
        for (int y = yHint + 3; y >= yHint - 10; y--) {
            p.set(x, y, z);
            if (level.getFluidState(p).is(FluidTags.WATER)) return y;
            if (y <= yHint && !level.getBlockState(p).getCollisionShape(level, p).isEmpty()) return NONE;      // khối đặc phía trên (cầu, mái che cao) không tính: tàu chui qua gầm cầu không bị coi là mất nước
        }
        return NONE;
    }

    public static boolean wet(Level level, int x, int sea, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, sea, z);
        if (!level.isLoaded(p)) return false;
        if (!level.getFluidState(p).is(FluidTags.WATER)) return false;
        p.set(x, sea + 1, z);
        if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) return false;
        p.set(x, sea + 2, z);
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty();
    }

    public static boolean deep(Level level, int x, int sea, int z) {
        return wet(level, x, sea, z) && level.getFluidState(new BlockPos(x, sea - 1, z)).is(FluidTags.WATER);
    }

    public static boolean navigable(Level level, int x, int sea, int z) {
        if (!deep(level, x, sea, z)) return false;
        for (int dx = -CLEAR; dx <= CLEAR; dx++)
            for (int dz = -CLEAR; dz <= CLEAR; dz++)
                if ((dx != 0 || dz != 0) && !wet(level, x + dx, sea, z + dz)) return false;
        return true;
    }

    /** Ô đi tàu được gần `around` nhất trong bán kính `radius` (dò theo vòng vuông lớn dần); trả về vị trí khối nước mặt (y = sea), hoặc null. */
    @Nullable
    public static BlockPos findNavigable(Level level, BlockPos around, int radius) {
        for (int r = 0; r <= radius; r++) {
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int x = around.getX() + dx, z = around.getZ() + dz;
                    int sea = surface(level, x, z, around.getY());
                    if (sea == NONE || !navigable(level, x, sea, z)) continue;
                    double d = dx * dx + dz * dz;
                    if (d < bestD) { bestD = d; best = new BlockPos(x, sea, z); }
                }
            }
            if (best != null) return best;
        }
        return null;
    }
}

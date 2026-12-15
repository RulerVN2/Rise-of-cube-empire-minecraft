package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Đơn vị trên bộ không được bước xuống nước. Pathfinding đã chặn nước (AoeUnitEntity.avoidWater) nhưng đường đi một phần,
 * lùi của cung thủ, bị đẩy, đuổi theo mục tiêu... vẫn có thể đưa lính xuống nước.
 * <ul>
 *   <li>Phía trước (~0,8 block theo hướng đang đi) là nước, hoặc mép bờ rơi xuống nước trong 2 block: dừng bước, hủy đường đi để goal tìm đường vòng.</li>
 *   <li>Lỡ đang ở dưới nước (bị đẩy, spawn): cho bơi vào bờ; quá 3 giây vẫn chưa lên thì đưa lên mặt đất khô gần nhất.</li>
 * </ul>
 * Chỉ chạy phía server. Lính cưỡi thú: xử lý cho cả vật cưỡi.
 */
public final class WaterGuard {
    private static final String WET = "aoe2_wet";

    private WaterGuard() {}

    public static void check(Mob m) {
        if (m.level().isClientSide) return;
        Entity root = m.getRootVehicle();
        Level level = m.level();
        if (root.isInWater() || root.isUnderWater()) {                       // đang ở dưới nước
            int wet = root.getPersistentData().getInt(WET) + 1;
            root.getPersistentData().putInt(WET, wet);
            if (wet > 60) {
                BlockPos dry = LeafGuard.findGround(level, root);
                if (dry != null) {
                    root.moveTo(dry.getX() + 0.5D, dry.getY(), dry.getZ() + 0.5D, root.getYRot(), root.getXRot());
                    root.setDeltaMovement(Vec3.ZERO);
                    root.fallDistance = 0.0F;
                    m.getNavigation().stop();
                }
                root.getPersistentData().putInt(WET, 0);
            }
            return;
        }
        if (root.getPersistentData().getInt(WET) != 0) root.getPersistentData().putInt(WET, 0);
        Vec3 v = root.getDeltaMovement();
        double hs = Math.sqrt(v.x * v.x + v.z * v.z);
        if (hs < 0.02D || !root.onGround()) return;
        double ax = root.getX() + v.x / hs * 0.8D, az = root.getZ() + v.z / hs * 0.8D;
        if (!waterAhead(level, ax, root.getY(), az)) return;
        root.setDeltaMovement(0.0D, v.y, 0.0D);                              // dừng ngay ở mép nước
        m.getNavigation().stop();                                            // goal sẽ tìm đường mới (đã cấm nước trong pathfinding)
        m.getMoveControl().setWantedPosition(root.getX(), root.getY(), root.getZ(), 0.0D);
    }

    /** Cột (x, z): từ chân xuống 2 block, khối không-trống đầu tiên là nước thì đúng. */
    private static boolean waterAhead(Level level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int top = (int) Math.floor(y + 0.1D);
        for (int yy = top; yy >= top - 2; yy--) {
            p.set(Math.floor(x), yy, Math.floor(z));
            BlockState st = level.getBlockState(p);
            if (st.getFluidState().is(FluidTags.WATER)) return true;
            if (!st.getCollisionShape(level, p).isEmpty()) return false;     // có nền đặc: an toàn
        }
        return false;
    }
}

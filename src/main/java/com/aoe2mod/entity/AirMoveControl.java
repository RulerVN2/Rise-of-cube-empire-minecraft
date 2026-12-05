package com.aoe2mod.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Đơn vị không quân (tag "air", ví dụ Gyrodyne): bay thẳng tới đích trên mặt phẳng ngang và luôn lơ lửng cách mặt đất / mái công trình HOVER block
 * (địa hình ở dưới đổi thì độ cao đổi theo, mượt). Không dùng vật lý của travel() vì sinh vật không có FLYING_SPEED chỉ bay 0.02 block/tick.
 */
public class AirMoveControl extends MoveControl {
    /** Độ cao lơ lửng trên bề mặt (block): cao hơn tầm với của lính cận chiến (~2 block) nên cận chiến không chạm tới. */
    public static final double HOVER = 4.5D;

    public AirMoveControl(Mob mob) { super(mob); }

    @Override
    public void tick() {
        Vec3 dm = this.mob.getDeltaMovement();
        double vx = dm.x * 0.5D, vz = dm.z * 0.5D;                       // thả trôi nhanh khi không có lệnh đi
        if (this.operation == Operation.MOVE_TO) {
            double dx = this.wantedX - this.mob.getX(), dz = this.wantedZ - this.mob.getZ();
            double d2 = dx * dx + dz * dz;
            if (d2 < 0.04D) {
                this.operation = Operation.WAIT;
            } else {
                float yaw = (float) (Mth.atan2(dz, dx) * 57.2957763671875D) - 90.0F;
                this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yaw, 25.0F));
                this.mob.yBodyRot = this.mob.getYRot();
                double d = Math.sqrt(d2);
                double sp = Math.min(d, this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
                vx = dx / d * sp;
                vz = dz / d * sp;
            }
        }
        // v680: nhìn trước theo hướng bay (và quanh thân) lấy mặt đất cao nhất, để leo lên TRƯỚC khi tới tường công trình
        // (trước đây chỉ đo ngay dưới chân nên Airship / Gyrodyne đâm vào mái và tường rồi kẹt thấp hơn công trình).
        double ground = this.mob.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(this.mob.getX()), Mth.floor(this.mob.getZ()));
        double sp2 = Math.sqrt(vx * vx + vz * vz);
        double hx = sp2 > 0.005D ? vx / sp2 : 0.0D, hz = sp2 > 0.005D ? vz / sp2 : 0.0D;
        for (int k = 1; k <= 4; k++) {
            double ax = this.mob.getX() + hx * k * 1.5D, az = this.mob.getZ() + hz * k * 1.5D;
            ground = Math.max(ground, this.mob.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(ax), Mth.floor(az)));
        }
        double r = this.mob.getBbWidth() * 0.5D + 0.5D;
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2)
            ground = Math.max(ground, this.mob.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(this.mob.getX() + sx * r), Mth.floor(this.mob.getZ() + sz * r)));
        double want = ground + (this.mob instanceof AoeUnitEntity b && b.getUnit().tags.contains("bomber") ? HOVER + 2.0D : HOVER);   // Airship cao hơn một chút để thấy rõ Pillager lái
        if (this.mob instanceof AoeUnitEntity u && !u.getUnit().isRanged() && u.getTarget() != null) {      // không quân cận chiến (Phantom): lao xuống ngang mục tiêu khi tới gần để đánh được
            var t = u.getTarget();
            double tx = t.getX() - u.getX(), tz = t.getZ() - u.getZ();
            if (tx * tx + tz * tz < 100.0D) want = t.getY() + 0.3D;
        }
        double vy = Mth.clamp((want - this.mob.getY()) * 0.25D, -0.25D, this.mob.getY() < want - 1.0D ? 0.5D : 0.25D);   // leo nhanh hơn khi đang thấp hơn độ cao cần
        this.mob.setNoGravity(true);
        // v686: tăng / giảm tốc mềm (trước đây đổi vận tốc đột ngột nên Airship / Gyrodyne giật), và gỡ khi bị kẹt trong khối
        vx = dm.x + (vx - dm.x) * 0.2D;
        vz = dm.z + (vz - dm.z) * 0.2D;
        if (this.mob.tickCount % 10 == 0 && !this.mob.level().getBlockState(this.mob.blockPosition()).getCollisionShape(this.mob.level(), this.mob.blockPosition()).isEmpty()) {
            this.mob.setPos(this.mob.getX(), want + 0.5D, this.mob.getZ());
            vy = 0.0D;
        }
        this.mob.setDeltaMovement(vx, vy, vz);
    }
}

package com.aoe2mod.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;

/**
 * v589: Slime di chuyển bằng cách nhảy thật như Slime vanilla (SlimeMoveControl): chạm đất thì chờ rồi bật lên, chỉ tiến về phía trước khi đang ở trên không.
 * Điều chỉnh cho RTS: chờ ngắn hơn giữa hai lần nhảy và bay nhanh hơn một chút để tốc độ trung bình xấp xỉ tốc độ đi của đơn vị.
 */
public class SlimeHopControl extends MoveControl {
    private static final int GROUND_WAIT = 3;       // vanilla 10-30 tick
    private static final double AIR_BOOST = 1.9D;   // bù thời gian đứng trên đất
    private int jumpDelay;

    public SlimeHopControl(Mob mob) {
        super(mob);
        this.jumpDelay = GROUND_WAIT;
    }

    @Override
    public void tick() {
        if (this.operation != Operation.MOVE_TO) {
            this.mob.setZza(0.0F);
            this.mob.setXxa(0.0F);
            return;
        }
        double dx = this.wantedX - this.mob.getX(), dz = this.wantedZ - this.mob.getZ();
        if (dx * dx + dz * dz < 2.5E-4D) {
            this.mob.setZza(0.0F);
            this.operation = Operation.WAIT;
            return;
        }
        float yaw = (float) (Mth.atan2(dz, dx) * 57.2957763671875D) - 90.0F;
        this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yaw, 90.0F));
        this.mob.yHeadRot = this.mob.getYRot();
        this.mob.yBodyRot = this.mob.getYRot();
        float speed = (float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED) * AIR_BOOST);
        if (this.mob.onGround()) {
            this.mob.setSpeed(0.0F);
            this.mob.setZza(0.0F);
            if (this.jumpDelay-- <= 0) {
                this.jumpDelay = GROUND_WAIT;
                this.mob.getJumpControl().jump();
                this.mob.setZza(1.0F);
                this.mob.setSpeed(speed);
            }
        } else {
            this.mob.setZza(1.0F);
            this.mob.setSpeed(speed);
        }
    }
}

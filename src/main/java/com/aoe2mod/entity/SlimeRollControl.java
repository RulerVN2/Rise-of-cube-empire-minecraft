package com.aoe2mod.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;

/**
 * v824: RoN SlimeRollMoveControl: a Slime / Magma Cube far from its target rolls in bursts (12 ticks rest, 4 ticks wind-up, 6 ticks burst) instead of hopping.
 * RoN reads its own move target; here the navigation's wanted position (re-armed every tick while it has a path) plays that part.
 */
public class SlimeRollControl extends MoveControl {
    private enum Phase { RESTING, WINDING_UP, BURSTING }
    private static final int BURST = 6, REST = 12, WIND_UP = 4;
    private Phase phase = Phase.RESTING;
    private int ticksLeft = REST;

    public SlimeRollControl(Mob mob) { super(mob); }

    @Override
    public void tick() {
        if (this.operation != Operation.MOVE_TO) {
            this.mob.setZza(0.0F);
            this.mob.setSpeed(0.0F);
            return;
        }
        this.operation = Operation.WAIT;                                    // the navigation sets it again next tick if the unit still has somewhere to go
        double dx = this.wantedX - this.mob.getX(), dz = this.wantedZ - this.mob.getZ();
        if (dx * dx + dz * dz < 0.04D) { this.mob.setZza(0.0F); this.mob.setSpeed(0.0F); return; }
        switch (this.phase) {
            case RESTING -> {
                this.mob.setSpeed(0.0F);
                this.mob.setZza(0.0F);
                if (--this.ticksLeft <= 0) { this.phase = Phase.WINDING_UP; this.ticksLeft = WIND_UP; }
            }
            case WINDING_UP -> {
                this.mob.setSpeed(0.0F);
                this.mob.setZza(0.0F);
                if (--this.ticksLeft <= 0) { this.phase = Phase.BURSTING; this.ticksLeft = BURST; }
            }
            case BURSTING -> {
                float yaw = (float) (Mth.atan2(dz, dx) * 57.2957763671875D) - 90.0F;
                this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yaw, 90.0F));
                this.mob.yBodyRot = this.mob.getYRot();
                this.mob.yHeadRot = this.mob.getYRot();
                this.mob.setSpeed((float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
                this.mob.setZza(1.0F);
                if (--this.ticksLeft <= 0) { this.mob.setZza(0.0F); this.mob.setSpeed(0.0F); this.phase = Phase.RESTING; this.ticksLeft = REST; }
            }
        }
    }
}

package com.aoe2mod.entity.goal;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.unit.UnitCommand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Đi theo chủ khi lệnh là FOLLOW; dịch chuyển tới chủ nếu bị bỏ lại quá xa. */
public class FollowOwnerUnitGoal extends Goal {
    private final AoeUnitEntity unit;
    private final double speed;
    private final float startDistance;
    private final float stopDistance;
    private LivingEntity owner;
    private int recalc;

    public FollowOwnerUnitGoal(AoeUnitEntity unit, double speed, float startDistance, float stopDistance) {
        this.unit = unit;
        this.speed = speed;
        this.startDistance = startDistance;
        this.stopDistance = stopDistance;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (unit.getCommand() != UnitCommand.FOLLOW || unit.getTarget() != null) return false;
        LivingEntity o = unit.getOwner();
        if (o == null || o.isSpectator() || unit.distanceToSqr(o) < startDistance * startDistance) return false;
        owner = o;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return unit.getCommand() == UnitCommand.FOLLOW && unit.getTarget() == null && owner != null
                && owner.isAlive() && unit.distanceToSqr(owner) > stopDistance * stopDistance;
    }

    @Override public void start() { recalc = 0; }
    @Override public void stop() { owner = null; unit.getNavigation().stop(); }

    @Override
    public void tick() {
        unit.getLookControl().setLookAt(owner, 10.0F, unit.getMaxHeadXRot());
        if (--recalc > 0) return;
        recalc = adjustedTickDelay(10);
        if (unit.distanceToSqr(owner) > 24.0D * 24.0D) {
            net.minecraft.world.entity.Entity mover = unit.getVehicle() != null ? unit.getVehicle() : unit;
            mover.teleportTo(owner.getX(), owner.getY(), owner.getZ());
            unit.getNavigation().stop();
        } else {
            unit.getNavigation().moveTo(owner, speed);
        }
    }
}

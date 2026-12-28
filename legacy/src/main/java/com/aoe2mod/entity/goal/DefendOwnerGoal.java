package com.aoe2mod.entity.goal;

import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;

import java.util.EnumSet;

/** Attack whoever just hit the owner (defend=true) or whom the owner just hit (defend=false). */
public class DefendOwnerGoal extends TargetGoal {
    private final AoeUnitEntity unit;
    private final boolean attackersOfOwner;
    private LivingEntity candidate;
    private int timestamp;

    public DefendOwnerGoal(AoeUnitEntity unit, boolean attackersOfOwner) {
        super(unit, false);
        this.unit = unit;
        this.attackersOfOwner = attackersOfOwner;
        setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        LivingEntity owner = unit.getOwner();
        if (owner == null) return false;
        LivingEntity t = attackersOfOwner ? owner.getLastHurtByMob() : owner.getLastHurtMob();
        int stamp = attackersOfOwner ? owner.getLastHurtByMobTimestamp() : owner.getLastHurtMobTimestamp();
        if (t == null || stamp == timestamp || !unit.canAttack(t)) return false;
        candidate = t;
        return true;
    }

    @Override
    public void start() {
        LivingEntity owner = unit.getOwner();
        if (owner != null) {
            timestamp = attackersOfOwner ? owner.getLastHurtByMobTimestamp() : owner.getLastHurtMobTimestamp();
        }
        unit.setTarget(candidate);
        super.start();
    }
}

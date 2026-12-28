package com.aoe2mod.entity.goal;

import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/**
 * v203: fights almost like vanilla MeleeAttackGoal (chase, swing when close) but the 20 tick attack rhythm is divided by
 * (1 + the soldier's added attack speed): currently used by the Franks' Oriflamme aura (see AoeUnitEntity#getCivRate).
 */
public class AoeMeleeGoal extends MeleeAttackGoal {
    private final AoeUnitEntity unit;
    private int cooldown;

    public AoeMeleeGoal(AoeUnitEntity unit, double speed, boolean followEvenIfNotSeen) {
        super(unit, speed, followEvenIfNotSeen);
        this.unit = unit;
    }

    @Override
    public void start() {
        super.start();
        cooldown = 0;
    }

    /**
     * v543: reach by the real body: a mounted soldier sits mid-horse (1.4 wide), ~1 block above the target, so vanilla's formula
     * (2 x rider width) almost never reached: cavalry circled without striking (the "Cavalry loses to Pillager" bug).
     * Now: half body width (the horse's if mounted) + half target width + 1.2 blocks, plus height difference when mounted.
     */
    @Override
    protected double getAttackReachSqr(LivingEntity target) {
        net.minecraft.world.entity.Entity body = unit.getVehicle() != null ? unit.getVehicle() : unit;
        double r = body.getBbWidth() * 0.5D + target.getBbWidth() * 0.5D + (unit.getVehicle() != null ? 2.0D : 1.2D);       // v645: cavalry has a longer spear; CI log cavalryBeatsCrossbow: the horse hovered 3.3-4 blocks away without one strike
        double up = unit.getVehicle() != null ? 1.2D : 0.0D;
        return Math.max(super.getAttackReachSqr(target), r * r + up * up);
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target, double distSqr) {
        if (cooldown > 0) cooldown--;
        if (cooldown <= 0 && distSqr <= getAttackReachSqr(target)) {
            var bal = com.aoe2mod.unit.Balance.of(unit.getUnit().id);
            int base = bal != null && bal.range() <= 0 ? bal.cd() : 20;          // v540: attack rhythm from the balance table
            cooldown = Math.max(8, (int) Math.round(base / (1.0D + unit.getCivRate()) / (com.aoe2mod.ability.UnitAbilities.bloodlusting(unit) ? com.aoe2mod.ability.UnitAbilities.BLOODLUST_ATTACK_SPEED : 1.0D)));
            unit.swing(InteractionHand.MAIN_HAND);
            boolean hit = unit.doHurtTarget(target);
            if (hit) com.aoe2mod.event.HitEvents.ensureMeleeFx(unit, target, (float) unit.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));
        }
    }
}

package com.aoe2mod.entity.goal;

import com.aoe2mod.building.BuildingDefense;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.ThrownJavelin;
import com.aoe2mod.event.ArmorEvents;
import com.aoe2mod.event.CombatEvents;
import com.aoe2mod.registry.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;

/**
 * v907: Nordic Troops (Illager Woodland Mansion). Every 20 seconds the unit holds a Spartan Weaponry javelin and throws it at its target
 * (any foe 2.5 to 16 blocks away that it can see); right after the throw it puts the javelin away and fights with the battleaxe until the
 * javelin is ready again. The goal takes no MOVE / LOOK flag, so the normal melee goal keeps steering the unit.
 */
public class NordicJavelinGoal extends Goal {
    public static final int COOLDOWN = 400;                 // 20 seconds
    public static final double DAMAGE = 6.0D;               // javelin hit (the axe uses the Balance melee value)
    private static final double MIN = 2.5D, MAX = 16.0D;

    private final AoeUnitEntity unit;
    public static final int WINDUP = 10;                    // ticks with the arm raised before the javelin leaves the hand
    private int windup = 0, lost = 0;
    private int cooldown = 0;                               // ticks until the javelin is ready (0 = ready)

    public NordicJavelinGoal(AoeUnitEntity unit) {
        this.unit = unit;
        setFlags(EnumSet.noneOf(Flag.class));
    }

    public static boolean ready(AoeUnitEntity u) { return u.getMainHandItem().is(ModItems.NORDIC_JAVELIN.get()); }

    @Override public boolean canUse() { return true; }
    @Override public boolean canContinueToUse() { return true; }
    @Override public boolean requiresUpdateEveryTick() { return true; }

    private void hold(boolean javelin) {
        ItemStack want = new ItemStack(javelin ? ModItems.NORDIC_JAVELIN.get() : ModItems.NORDIC_BATTLEAXE.get());
        if (unit.getMainHandItem().is(want.getItem())) return;
        unit.setItemSlot(EquipmentSlot.MAINHAND, want);
        unit.refreshMeleeDamage();                           // base damage = Balance value minus whatever the held item adds
    }

    @Override
    public void tick() {
        if (unit.level().isClientSide) return;
        if (cooldown > 0) {
            cooldown--;
            hold(false);
            return;
        }
        hold(true);
        LivingEntity t = unit.getTarget();
        boolean ok = t != null && t.isAlive() && !unit.isStunned();
        if (ok) { double d = unit.distanceTo(t); ok = d >= MIN && d <= MAX && unit.getSensing().hasLineOfSight(t); }
        if (!ok) { if (++lost > 20) windup = 0; return; }   // the target flickers while units re-aim: keep the wind-up for a second before giving up
        lost = 0;
        if (windup < WINDUP) { windup++; return; }          // arm up (Drowned-style pose on the client), then throw
        windup = 0;
        throwAt(t);
    }

    private void throwAt(LivingEntity target) {
        ThrownJavelin jav = new ThrownJavelin(unit.level(), unit, new ItemStack(ModItems.NORDIC_JAVELIN.get()), DAMAGE + unit.getSmithProj())
                .withKind(0, ModItems.NORDIC_JAVELIN.get());
        jav.pickup = AbstractArrow.Pickup.DISALLOWED;
        float exact = (float) (DAMAGE + unit.getSmithProj());
        jav.getPersistentData().putFloat(ArmorEvents.EXACT_TAG, exact);                // exact hit, skip the Balance melee override
        jav.getPersistentData().putBoolean(CombatEvents.BOOSTED_TAG, true);
        double dx = target.getX() - unit.getX();
        double dy = target.getEyeY() - 1.1D - jav.getY();
        double dz = target.getZ() - unit.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        jav.shoot(dx, dy + flat * 0.05D, dz, 1.9F, 1.0F);
        unit.level().addFreshEntity(jav);
        unit.swing(InteractionHand.MAIN_HAND);
        unit.playSound(SoundEvents.TRIDENT_THROW, 1.0F, 0.9F);
        cooldown = COOLDOWN;
        hold(false);
    }
}

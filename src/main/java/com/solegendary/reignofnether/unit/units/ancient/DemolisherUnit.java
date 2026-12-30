package com.solegendary.reignofnether.unit.units.ancient;

import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.AncientAnimated;
import com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.solegendary.reignofnether.entities.RoceShell;
import com.solegendary.reignofnether.roce.AncientShots;
import com.solegendary.reignofnether.unit.interfaces.RoceSiegeUnit;

/** ROCE (Ancient, Ancient Factory): Demolisher, a rope-pulled stone thrower for buildings. Model by the project owner. */
public class DemolisherUnit extends RoceClipUnit implements AncientAnimated, RoceSiegeUnit {
    final static public float maxHealth = 80f, movementSpeed = 0.17f, attackDamage = 14f, attacksPerSecond = 0.125f, attackRange = 30f, armorValue = 2f, rangedDamageResist = 0f;

    public DemolisherUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.DEMOLISHER; }
    @Override protected int releaseTick(boolean melee) { return 16; }
    @Override protected int clipTicks(boolean melee) { return 56; }
    @Override public int actClipAge() { return getActAge(); }
    @Override public String moveClip() { return "move"; }
    @Override public String actClip() { return getActAge() >= 0 ? "attack" : null; }
    @Override public float getMinAttackRange() { return 10f; }
    @Override protected boolean canShellBuildings() { return true; }
    @Override public float getBuildingDamage() { return 30f; }
    @Override public double getShownDamage() { return attackDamage; }
    @Override public float getBlastUnitMult() { return attackDamage / FULL_BLAST; }

    @Override
    protected void release(LivingEntity target, Vec3 point, boolean melee) {
        AncientShots.lob(this, target, point, modelPoint(0, 73.58, -11.32), RoceShell.ECHO_STONE, 2.5F, 1.6);
    }
}

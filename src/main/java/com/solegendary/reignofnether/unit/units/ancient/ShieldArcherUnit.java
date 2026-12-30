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

import com.solegendary.reignofnether.roce.AncientShots;
import com.solegendary.reignofnether.roce.RoceShipBolt;

/** ROCE (Ancient, Silent Barracks): Shield Archer, a slow archer behind a tall shield: arrows hurt it less. Model by the project owner. */
public class ShieldArcherUnit extends RoceClipUnit implements AncientAnimated {
    final static public float maxHealth = 50f, movementSpeed = 0.24f, attackDamage = 6f, attacksPerSecond = 0.45f, attackRange = 15f, armorValue = 3f, rangedDamageResist = 0.35f;

    public ShieldArcherUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.SHIELD_ARCHER; }
    @Override protected int releaseTick(boolean melee) { return 15; }
    @Override protected int clipTicks(boolean melee) { return 27; }
    @Override public int actClipAge() { return getActAge(); }
    @Override public String actClip() { return getActAge() >= 0 ? "shoot" : null; }

    @Override
    protected void release(LivingEntity target, Vec3 point, boolean melee) {
        AncientShots.bolt(this, target, point, modelPoint(3, 26, -10), RoceShipBolt.ANCIENT_ARROW, getUnitAttackDamage(), 0);
    }
}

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

/** ROCE (Ancient, Ancient Factory): Organ Ballista, seven bolts at once in a fan, against crowds. It cannot shoot what is close. Model by the project owner. */
public class OrganBallistaUnit extends RoceClipUnit implements AncientAnimated {
    final static public float maxHealth = 70f, movementSpeed = 0.2f, attackDamage = 5f, attacksPerSecond = 0.2f, attackRange = 22f, armorValue = 2f, rangedDamageResist = 0f;

    public OrganBallistaUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.ORGAN_BALLISTA; }
    @Override protected int releaseTick(boolean melee) { return 10; }
    @Override protected int clipTicks(boolean melee) { return 40; }
    @Override public int actClipAge() { return getActAge(); }
    public static final int BOLTS = 7;
    @Override public String moveClip() { return "move"; }
    @Override public String actClip() { return getActAge() >= 0 ? "attack" : null; }
    @Override public float getMinAttackRange() { return 5f; }

    @Override
    protected void release(LivingEntity target, Vec3 point, boolean melee) {
        for (int i = 0; i < BOLTS; i++)
            AncientShots.bolt(this, target, point, modelPoint((i - 3) * 4.0, 18, -20), RoceShipBolt.ANCIENT_BOLT, getUnitAttackDamage(), (i - 3) * 3);
    }
}

package com.solegendary.reignofnether.unit.units.monsters;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.piglins.GyrodyneUnit;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.level.Level;

/** ROCE (The Horde, Crypt): Phantom. A light, fast air skirmisher that really flies (same flight code as the Villager Gyrodyne:
 *  flying move control, flying pathfinder that climbs over walls and roofs, melee units get extra reach against it).
 *  It cruises about 4 blocks above the ground, shoots from range 14, has no artificial immunity and does not burn in daylight. */
public class PhantomUnit extends GyrodyneUnit {
    final static public float attackDamage = 2.6f;
    final static public float attacksPerSecond = 0.5f;
    final static public float maxHealth = 14.0f;
    final static public float armorValue = 0.0f;
    final static public float movementSpeed = 0.34f;
    final static public float attackRange = 14.0f;
    final static public float aggroRange = 14.0f;
    final static public int hoverHeight = 4;

    public PhantomUnit(EntityType<? extends Ghast> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.MOVEMENT_SPEED, movementSpeed)
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.ARMOR, armorValue)
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), attackDamage)
                .add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), attacksPerSecond)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), attackRange)
                .add(AttributeRegistrar.AGGRO_RANGE.get(), aggroRange)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), Unit.DEFAULT_SIGHT_RANGE)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), 0)
                .add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0);
    }

    @Override public ResourceCost getCost() { return ResourceCosts.PHANTOM; }
    @Override protected int getHoverHeight() { return hoverHeight; }
    @Override protected boolean disarmsNearGround() { return false; }
    @Override protected boolean attacksBuildings() { return false; }

    @Override protected SoundEvent getHurtSound(DamageSource src) { return SoundEvents.PHANTOM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PHANTOM_DEATH; }
}

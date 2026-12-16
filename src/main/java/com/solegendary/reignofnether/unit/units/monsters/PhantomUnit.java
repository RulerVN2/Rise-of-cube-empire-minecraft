package com.solegendary.reignofnether.unit.units.monsters;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** ROCE (The Horde, Crypt): Phantom (old mod). A light, fast skirmisher drawn as a Minecraft phantom hovering above the ground.
 *  It is a RoN Zombie body underneath (no real flight yet), but like the old mod's air unit it cannot be hurt by melee hits:
 *  only ranged units, spells and siege can damage it. It does not burn in daylight. */
public class PhantomUnit extends ZombieUnit {
    final static public float attackDamage = 2.0f;
    final static public float attacksPerSecond = 1.0f;
    final static public float maxHealth = 14.0f;
    final static public float armorValue = 0.0f;
    final static public float movementSpeed = 0.38f;
    final static public float attackRange = 2;
    final static public float aggroRange = 10;
    final static public float rangedDamageResist = 0f;

    public PhantomUnit(EntityType<? extends Zombie> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.MOVEMENT_SPEED, movementSpeed)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.ARMOR, armorValue)
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.FOLLOW_RANGE, Unit.getFollowRange())
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), attackDamage)
                .add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), attacksPerSecond)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), attackRange)
                .add(AttributeRegistrar.AGGRO_RANGE.get(), aggroRange)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), Unit.DEFAULT_SIGHT_RANGE)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), rangedDamageResist)
                .add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0)
                .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0);
    }

    @Override public ResourceCost getCost() { return ResourceCosts.PHANTOM; }

    @Override public SunlightEffect getSunlightEffect() { return SunlightEffect.NONE; }

    /** melee hits (the attacker itself is the direct cause) pass through the phantom */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity && source.getEntity() == source.getDirectEntity()) return false;
        return super.hurt(source, amount);
    }
}

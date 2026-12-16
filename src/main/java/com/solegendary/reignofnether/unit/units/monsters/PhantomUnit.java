package com.solegendary.reignofnether.unit.units.monsters;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.level.Level;

/** ROCE (The Horde, Crypt): Phantom. A light, fast ranged skirmisher drawn as a Minecraft phantom hovering above the ground.
 *  Underneath it is RoN's Skeleton (shoots from range 14), so it has no real flight yet and takes damage like any other unit.
 *  It does not burn in daylight. */
public class PhantomUnit extends SkeletonUnit {
    final static public float attackDamage = 2.0f;
    final static public float attacksPerSecond = 0.5f;
    final static public float maxHealth = 14.0f;
    final static public float armorValue = 0.0f;
    final static public float movementSpeed = 0.34f;
    final static public float attackRange = 14.0f;
    final static public float aggroRange = 14.0f;

    public PhantomUnit(EntityType<? extends Skeleton> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.MOVEMENT_SPEED, movementSpeed)
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.FOLLOW_RANGE, Unit.getFollowRange())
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

    @Override public SunlightEffect getSunlightEffect() { return SunlightEffect.NONE; }
}

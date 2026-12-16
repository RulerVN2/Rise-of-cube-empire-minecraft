package com.solegendary.reignofnether.unit.units.monsters;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/** ROCE (The Horde, Spider Lair): Cave Spider (old mod). RoN Spider logic, small and quick; every hit poisons for 3 seconds. */
public class CaveSpiderUnit extends SpiderUnit {
    final static public float attackDamage = 1.5f, attacksPerSecond = 0.909f, maxHealth = 17f, armorValue = 0f, movementSpeed = 0.33f;

    public CaveSpiderUnit(EntityType<? extends Spider> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.MOVEMENT_SPEED, movementSpeed)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.ARMOR, armorValue)
                .add(Attributes.FOLLOW_RANGE, Unit.getFollowRange())
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), attackDamage)
                .add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), attacksPerSecond)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), 2)
                .add(AttributeRegistrar.AGGRO_RANGE.get(), 10)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), Unit.DEFAULT_SIGHT_RANGE - 2)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), 0)
                .add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0)
                .add(AttributeRegistrar.WORKER_DAMAGE_BONUS.get(), 0.5);
    }

    @Override public ResourceCost getCost() { return ResourceCosts.CAVE_SPIDER; }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity victim)
            victim.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), this);
        return hit;
    }
}

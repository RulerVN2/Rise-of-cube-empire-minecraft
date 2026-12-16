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

/** ROCE (The Horde, Stronghold, max 2): Flittermass Swarm (old mod, Blockbench model). RoN Spider logic: fast bites, each hit heals the swarm (Siphon). */
public class FlittermassSwarmUnit extends SpiderUnit {
    private int lastSwarm = -1000;
    final static public float attackDamage = 2.4f, attacksPerSecond = 1.25f, maxHealth = 45f, armorValue = 2f, movementSpeed = 0.24f;

    public FlittermassSwarmUnit(EntityType<? extends Spider> entityType, Level level) { super(entityType, level); }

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

    @Override public ResourceCost getCost() { return ResourceCosts.FLITTERMASS_SWARM; }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) heal(attackDamage * 0.5f);
        // Bat Swarm (old mod): every 30 seconds the biting swarm withers all enemies within 4 blocks for 4 seconds
        if (hit && !level().isClientSide() && tickCount - lastSwarm >= 600) {
            lastSwarm = tickCount;
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.0),
                    x -> x != this && x.isAlive() && !isAlliedTo(x) && x instanceof Unit u && !u.getOwnerName().equals(getOwnerName())))
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0), this);
        }
        return hit;
    }
}

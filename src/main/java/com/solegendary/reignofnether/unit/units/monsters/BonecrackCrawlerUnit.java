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

/** ROCE (The Horde, Stronghold, max 4): Bonecrack Crawler (old mod, Blockbench model). RoN Spider logic: a fast, hard-hitting flanker. */
public class BonecrackCrawlerUnit extends SpiderUnit {
    private int lastScream = -1000;
    final static public float attackDamage = 4.2f, attacksPerSecond = 0.909f, maxHealth = 34f, armorValue = 0f, movementSpeed = 0.35f;

    public BonecrackCrawlerUnit(EntityType<? extends Spider> entityType, Level level) { super(entityType, level); }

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

    /** Scream (old mod): when it bites, enemies within 6 blocks are slowed for 3 seconds (every 20 seconds). */
    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !level().isClientSide() && tickCount - lastScream >= 400) {
            lastScream = tickCount;
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6.0),
                    x -> x != this && x.isAlive() && !isAlliedTo(x) && x instanceof Unit u && !u.getOwnerName().equals(getOwnerName())))
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
            this.playSound(net.minecraft.sounds.SoundEvents.RAVAGER_ROAR, 1.0F, 1.2F);
        }
        return hit;
    }

    @Override public ResourceCost getCost() { return ResourceCosts.BONECRACK_CRAWLER; }
}

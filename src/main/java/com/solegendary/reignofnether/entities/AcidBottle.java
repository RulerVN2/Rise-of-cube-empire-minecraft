package com.solegendary.reignofnether.entities;

import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.registrars.MobEffectRegistrar;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * ROCE (The Horde): the Acid Thrower's bottle. Drawn as a vanilla potion (green) and, on impact, shatters like a vanilla splash potion
 * (glass sound, swirling smoke particles). Every enemy unit inside the splash takes a little damage and gets Corroded: -3 armour for 5 s
 * (the effect is refreshed, never stacked, and armour cannot go below 0). Does not damage blocks or buildings.
 */
public class AcidBottle extends ThrowableItemProjectile {
    public static final int COLOR = 0x76E51A;
    public static final int CORRODE_TICKS = 100;
    public static final double SPLASH_RADIUS = 2.5;
    private float damage = 3.0f;

    public AcidBottle(EntityType<? extends ThrowableItemProjectile> type, Level level) { super(type, level); }

    public AcidBottle(Level level, LivingEntity shooter, float damage) {
        super(EntityRegistrar.ACID_BOTTLE.get(), shooter, level);
        this.damage = damage;
        this.setItem(lookStack());
    }

    public static ItemStack lookStack() {
        ItemStack s = new ItemStack(Items.POTION);
        s.getOrCreateTag().putInt("CustomPotionColor", COLOR);
        return s;
    }

    @Override
    protected boolean canHitEntity(net.minecraft.world.entity.Entity target) {   // flies over its own side
        if (!super.canHitEntity(target)) return false;
        if (getOwner() instanceof Unit ou && target instanceof Unit tu) return !ou.getOwnerName().equals(tu.getOwnerName());
        return true;
    }

    @Override protected Item getDefaultItem() { return Items.POTION; }
    @Override protected float getGravity() { return 0.04f; }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel sl) {
            if (tickCount % 2 == 0)   // count 0: speed args are the RGB colour of the swirl
                sl.sendParticles(ParticleTypes.ENTITY_EFFECT, getX(), getY(), getZ(), 0, ((COLOR >> 16) & 255) / 255.0, ((COLOR >> 8) & 255) / 255.0, (COLOR & 255) / 255.0, 1.0);
            if (tickCount > 120) discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level().isClientSide()) return;
        com.mojang.logging.LogUtils.getLogger().info("[AcidBottle] onHit at {} result {}", position(), result.getType());
        level().levelEvent(2002, blockPosition(), COLOR);   // vanilla splash potion: glass break + coloured swirls
        LivingEntity owner = getOwner() instanceof LivingEntity le ? le : null;
        for (LivingEntity le : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(SPLASH_RADIUS, 1.0, SPLASH_RADIUS))) {
            if (le == owner || !le.isAlive() || !(le instanceof Unit lu)) continue;
            if (owner instanceof Unit ou && ou.getOwnerName().equals(lu.getOwnerName())) continue;
            if (le.distanceToSqr(this) > (SPLASH_RADIUS + le.getBbWidth() * 0.5) * (SPLASH_RADIUS + le.getBbWidth() * 0.5)) continue;
            le.hurt(damageSources().thrown(this, owner), damage);
            boolean added = le.addEffect(new MobEffectInstance(MobEffectRegistrar.ACID_CORRODED.get(), CORRODE_TICKS, 0), owner);
            com.mojang.logging.LogUtils.getLogger().info("[AcidBottle] hit at {} target {} owner {} added={} hp={}", position(), le, lu.getOwnerName(), added, le.getHealth());   // same effect again = duration refreshed
        }
        discard();
    }
}

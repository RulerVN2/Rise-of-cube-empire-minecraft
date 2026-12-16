package com.solegendary.reignofnether.entities;

import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.registrars.ItemRegistrar;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * ROCE: a cannonball or rocket shot by the Cannon, Rocket Soldier and Boomhand Gunner (Villager).
 * On impact it explodes with the shooter as the exploder, so RoN's BuildingServerEvents.onExplosion damages buildings
 * (see RoceSiegeUnit) the same way it does for Ghast fireballs and mounted Pillager arrows.
 */
public class RoceShell extends ThrowableItemProjectile {
    private float radius = 1.0f;
    private int maxTicks = 100;
    private int fireSeconds = 0;

    /** ROCE tech Fire Pots: what the explosion hits burns for this many seconds (allies of the shooter excluded). */
    public void setFireSeconds(int s) { this.fireSeconds = s; }

    public RoceShell(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }

    public RoceShell(Level level, LivingEntity shooter, ItemStack look, float radius) {
        super(EntityRegistrar.ROCE_SHELL.get(), shooter, level);
        this.setItem(look);
        this.radius = radius;
    }

    @Override
    protected Item getDefaultItem() { return ItemRegistrar.CANNONBALL.get(); }

    @Override
    protected float getGravity() { return 0.04f; }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel sl && tickCount % 2 == 0)
            sl.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
        if (tickCount > maxTicks && !level().isClientSide())
            discard();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide()) {
            LivingEntity owner = getOwner() instanceof LivingEntity le ? le : null;
            level().explode(owner, getX(), getY(), getZ(), radius, false, Level.ExplosionInteraction.BLOCK);
            if (fireSeconds > 0)
                for (LivingEntity le : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius + 1.0)))
                    if (le != owner && !(owner instanceof com.solegendary.reignofnether.unit.interfaces.Unit ou && le instanceof com.solegendary.reignofnether.unit.interfaces.Unit lu && ou.getOwnerName().equals(lu.getOwnerName())))
                        le.setSecondsOnFire(fireSeconds);
            discard();
        }
    }
}

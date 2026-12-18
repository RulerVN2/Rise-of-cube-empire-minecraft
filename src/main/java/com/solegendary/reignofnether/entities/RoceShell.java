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
    private boolean rocketFx = false;

    /** Gyrodyne building rockets: a flame + smoke trail all the way and a bigger burst of fire and sparks on impact (visual only). */
    public RoceShell rocketFx() { this.rocketFx = true; return this; }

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

    /** slope (rise per flat block) of the lower arc that makes a shell fired at {@code speed} land dy higher and flat blocks away
     *  (same drag 0.99 and gravity 0.04 as this projectile); falls back to 45 degrees when the target is out of reach. */
    public static double launchSlope(double flat, double dy, double speed, double gravity) {
        // lob it: a flat shot (slope ~0) skims over the army and scenery in front of the siege weapon and bursts on the first thing it touches
        for (double slope = flat >= 10 ? 0.22 : 0.0; slope <= 1.0; slope += 0.01) {
            double len = Math.sqrt(1 + slope * slope);
            double vx = speed / len, vy = speed * slope / len, x = 0, y = 0;
            for (int t = 0; t < 200; t++) {
                x += vx; y += vy;
                vx *= 0.99; vy = vy * 0.99 - gravity;
                if (x >= flat) break;
            }
            if (x >= flat && y >= dy) return slope;
        }
        return 1.0;
    }

    /** Shells fly over the shooter's own side: friendly units (and other shells) in the line of fire no longer make it burst mid-air. */
    @Override
    protected boolean canHitEntity(net.minecraft.world.entity.Entity target) {
        if (!super.canHitEntity(target)) return false;
        if (getOwner() instanceof com.solegendary.reignofnether.unit.interfaces.Unit ou && target instanceof com.solegendary.reignofnether.unit.interfaces.Unit tu)
            return !ou.getOwnerName().equals(tu.getOwnerName());
        return true;
    }

    @Override
    protected Item getDefaultItem() { return ItemRegistrar.CANNONBALL.get(); }

    @Override
    protected float getGravity() { return 0.04f; }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel sl) {
            if (rocketFx) {
                sl.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 2, 0.04, 0.04, 0.04, 0.01);
                sl.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 2, 0.06, 0.06, 0.06, 0.0);
                if (tickCount % 3 == 0) sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 1, 0.05, 0.05, 0.05, 0.0);
            } else if (tickCount % 2 == 0)
                sl.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
        }
        if (tickCount > maxTicks && !level().isClientSide())
            discard();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide()) {
            LivingEntity owner = getOwner() instanceof LivingEntity le ? le : null;
            level().explode(owner, getX(), getY(), getZ(), radius, false, Level.ExplosionInteraction.BLOCK);
            if (rocketFx && level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 30, 0.6, 0.5, 0.6, 0.08);
                sl.sendParticles(ParticleTypes.FIREWORK, getX(), getY(), getZ(), 25, 0.5, 0.5, 0.5, 0.15);
                sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 12, 0.6, 0.4, 0.6, 0.03);
                level().playSound(null, getX(), getY(), getZ(), net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_BLAST, net.minecraft.sounds.SoundSource.NEUTRAL, 1.5F, 0.9F);
            }
            if (fireSeconds > 0)
                for (LivingEntity le : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius + 1.0)))
                    if (le != owner && !(owner instanceof com.solegendary.reignofnether.unit.interfaces.Unit ou && le instanceof com.solegendary.reignofnether.unit.interfaces.Unit lu && ou.getOwnerName().equals(lu.getOwnerName())))
                        le.setSecondsOnFire(fireSeconds);
            discard();
        }
    }
}

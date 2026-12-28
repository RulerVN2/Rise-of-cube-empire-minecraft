package com.aoe2mod.entity;

import com.aoe2mod.building.BuildingHealth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

import java.util.UUID;

/** The Scorpion's giant bolt: a vanilla Arrow (drawn as an arrow), pierces several enemies, chips buildings it sticks in. */
public class SiegeBolt extends Arrow {
    private final float buildingDamage;
    @javax.annotation.Nullable private UUID ownerPlayer;

    public SiegeBolt(net.minecraft.world.entity.EntityType<? extends SiegeBolt> type, Level level) {
        super(type, level);
        this.buildingDamage = 0F;
        this.pickup = AbstractArrow.Pickup.DISALLOWED;
    }

    public SiegeBolt(Level level, LivingEntity shooter, double damage, float buildingDamage) {
        super(com.aoe2mod.registry.ModEntities.SIEGE_BOLT.get(), level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
        this.buildingDamage = buildingDamage;
        this.setBaseDamage(damage);
        this.setPierceLevel((byte) 3);
        this.pickup = AbstractArrow.Pickup.DISALLOWED;
        if (shooter instanceof AoeUnitEntity u) this.ownerPlayer = u.getOwnerUUID().orElse(null);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && !this.inGround) {                     // a light streak behind the bolt for tracking
            level().addParticle(net.minecraft.core.particles.ParticleTypes.CRIT, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
            level().addParticle(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void onHitEntity(net.minecraft.world.phys.EntityHitResult r) {
        super.onHitEntity(r);
        if (level() instanceof ServerLevel sl)
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, r.getLocation().x, r.getLocation().y, r.getLocation().z, 10, 0.2D, 0.2D, 0.2D, 0.2D);
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        if (getOwner() instanceof AoeUnitEntity u && u.isAlliedTo(e)) return false;                 // Scorpion has NO friendly fire
        return super.canHitEntity(e);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (level() instanceof ServerLevel sl) {
            BuildingHealth.damageAt(sl, result.getLocation(), 0.8D, buildingDamage, ownerPlayer, BuildingHealth.Hit.PIERCE);   // Scorpion: piercing hit, minus pierce armour
            var p = result.getLocation();
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, p.x, p.y, p.z, 14, 0.25D, 0.25D, 0.25D, 0.25D);
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, p.x, p.y, p.z, 4, 0.15D, 0.15D, 0.15D, 0.02D);
            sl.playSound(null, p.x, p.y, p.z, net.minecraft.sounds.SoundEvents.ARROW_HIT, net.minecraft.sounds.SoundSource.NEUTRAL, 1.2F, 0.6F);
            this.discard();
        }
    }
}

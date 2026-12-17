package com.solegendary.reignofnether.entities;

import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** ROCE (Illager): the torch a Raider throws at an enemy building from a distance. It does nothing to units; where it lands on (or next to)
 *  the target building it deals the Raider's building damage once, with fire and smoke. */
public class ThrownTorch extends ThrowableProjectile {
    public double buildingDamage = 0;
    public BlockPos target = BlockPos.ZERO;

    public ThrownTorch(EntityType<? extends ThrownTorch> type, Level level) { super(type, level); }

    @Override protected void defineSynchedData() { }
    @Override protected float getGravity() { return 0.04F; }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel sl) {
            if (tickCount % 2 == 0) sl.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 1, 0.03, 0.03, 0.03, 0.0);
            if (tickCount > 100) discard();
        }
    }

    @Override protected void onHitEntity(EntityHitResult r) { }   // flies over units: it is for buildings

    @Override
    protected void onHit(HitResult r) {
        if (!(level() instanceof ServerLevel sl) || isRemoved()) return;
        if (r.getType() == HitResult.Type.ENTITY) return;
        BlockPos hit = r instanceof BlockHitResult b ? b.getBlockPos() : blockPosition();
        BuildingPlacement intended = BuildingUtils.findBuilding(false, target);
        BuildingPlacement landed = BuildingUtils.findBuilding(false, hit);
        if (intended != null && (landed == intended || (landed == null && hit.distSqr(target) <= 36))) {
            intended.damage(buildingDamage);
            if (getOwner() instanceof Mob m) intended.lastAttacker = m;
        }
        sl.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 14, 0.25, 0.25, 0.25, 0.04);
        sl.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 8, 0.25, 0.25, 0.25, 0.02);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 0.8F, 1.2F);
        discard();
    }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); }
}

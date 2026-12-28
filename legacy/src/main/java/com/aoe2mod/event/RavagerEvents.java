package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.BuildingDefense;
import com.aoe2mod.building.BuildingHealth;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/**
 * v909 (RoN Ravager): arrows of a Ravager-riding Pillager explode on hit (RoN EXPLOSIVE_ARROW_TAG, once, radius 1).
 * The blast only harms enemies and enemy buildings (no friendly fire), no block damage.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class RavagerEvents {
    public static final String EXPLOSIVE_TAG = "aoe2_explosive_arrow";
    public static final String EXPLODED_TAG = "aoe2_exploded_arrow";
    public static final String SIEGE_TAG = "aoe2_siege_arrow";
    public static final String OWNER_TAG = "aoe2_explosive_owner";
    public static final double RADIUS = 2.0D, SIEGE_RADIUS = 3.5D;      // RoN: Siege Mode arrows explode with radius 2 instead of 1
    public static final float DAMAGE = 3.0F, BUILDING_DAMAGE = 4.0F;

    private RavagerEvents() {}

    /** Mark the arrow just fired as "explosive" (called from CombatEvents.onArrowJoin). */
    public static void markExplosive(AbstractArrow arrow, UUID owner, boolean siege) {
        CompoundTag t = arrow.getPersistentData();
        t.putBoolean(EXPLOSIVE_TAG, true);
        if (siege) t.putBoolean(SIEGE_TAG, true);
        if (owner != null) t.putUUID(OWNER_TAG, owner);
    }

    /** Runs after all pass-through handling (LOWEST, ignoring cancelled events): explodes only when the arrow really hits. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow) || arrow.level().isClientSide() || !(arrow.level() instanceof ServerLevel sl)) return;
        CompoundTag t = arrow.getPersistentData();
        if (!t.getBoolean(EXPLOSIVE_TAG) || t.getBoolean(EXPLODED_TAG)) return;
        t.putBoolean(EXPLODED_TAG, true);
        explode(sl, event.getRayTraceResult().getLocation(), t.hasUUID(OWNER_TAG) ? t.getUUID(OWNER_TAG) : null, DAMAGE, t.getBoolean(SIEGE_TAG) ? SIEGE_RADIUS : RADIUS);
    }

    /** Small blast: damages enemies in the radius and enemy buildings around the point. */
    public static void explode(ServerLevel sl, Vec3 at, UUID owner, float damage, double radius) {
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(radius),
                x -> x.isAlive() && BuildingDefense.isFoe(sl.getServer(), owner, x) && x.position().distanceTo(at) <= radius + x.getBbWidth() * 0.5D))
            e.hurt(sl.damageSources().generic(), damage);
        BuildingHealth.damageAt(sl, at, radius, BUILDING_DAMAGE, owner);
        sl.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        sl.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.NEUTRAL, 0.6F, 1.4F);
    }
}

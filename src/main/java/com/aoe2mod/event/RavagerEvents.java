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
 * v909 (RoN Ravager): tên của Pillager đang cưỡi Ravager nổ khi trúng (RoN EXPLOSIVE_ARROW_TAG, nổ một lần, bán kính 1).
 * Vụ nổ chỉ làm hại kẻ thù và công trình kẻ thù (không có lửa đồng minh), không phá khối.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class RavagerEvents {
    public static final String EXPLOSIVE_TAG = "aoe2_explosive_arrow";
    public static final String EXPLODED_TAG = "aoe2_exploded_arrow";
    public static final String SIEGE_TAG = "aoe2_siege_arrow";
    public static final String OWNER_TAG = "aoe2_explosive_owner";
    public static final double RADIUS = 2.0D, SIEGE_RADIUS = 3.5D;      // RoN: tên Siege Mode nổ bán kính 2 thay vì 1
    public static final float DAMAGE = 3.0F, BUILDING_DAMAGE = 4.0F;

    private RavagerEvents() {}

    /** Gắn dấu "nổ" cho tên vừa bắn (gọi từ CombatEvents.onArrowJoin). */
    public static void markExplosive(AbstractArrow arrow, UUID owner, boolean siege) {
        CompoundTag t = arrow.getPersistentData();
        t.putBoolean(EXPLOSIVE_TAG, true);
        if (siege) t.putBoolean(SIEGE_TAG, true);
        if (owner != null) t.putUUID(OWNER_TAG, owner);
    }

    /** Chạy sau mọi xử lý xuyên qua đồng đội / công trình (LOWEST, bỏ qua sự kiện đã bị huỷ): chỉ nổ khi tên thật sự trúng. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow) || arrow.level().isClientSide() || !(arrow.level() instanceof ServerLevel sl)) return;
        CompoundTag t = arrow.getPersistentData();
        if (!t.getBoolean(EXPLOSIVE_TAG) || t.getBoolean(EXPLODED_TAG)) return;
        t.putBoolean(EXPLODED_TAG, true);
        explode(sl, event.getRayTraceResult().getLocation(), t.hasUUID(OWNER_TAG) ? t.getUUID(OWNER_TAG) : null, DAMAGE, t.getBoolean(SIEGE_TAG) ? SIEGE_RADIUS : RADIUS);
    }

    /** Nổ nhỏ: sát thương cho kẻ thù trong bán kính, công trình kẻ thù quanh điểm nổ. */
    public static void explode(ServerLevel sl, Vec3 at, UUID owner, float damage, double radius) {
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(radius),
                x -> x.isAlive() && BuildingDefense.isFoe(sl.getServer(), owner, x) && x.position().distanceTo(at) <= radius + x.getBbWidth() * 0.5D))
            e.hurt(sl.damageSources().generic(), damage);
        BuildingHealth.damageAt(sl, at, radius, BUILDING_DAMAGE, owner);
        sl.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        sl.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.NEUTRAL, 0.6F, 1.4F);
    }
}

package com.aoe2mod.game;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.BuildingDefense;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * v850 (The Horde, Plague Cloud research): a Corpse Wagon shot leaves a lingering poison cloud.
 * The picture is a vanilla AreaEffectCloud WITHOUT effects (vanilla clouds poison everyone, the shooter's own army too);
 * the poison is applied here, once a second, only to the owner's enemies (same foe rule as building defense:
 * other players' units at war, hostile mobs). Undead stay immune, as in Minecraft.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class PlagueCloud {
    public static final String TECH = "plague_cloud";
    public static final float RADIUS = 3.0F;
    public static final int DURATION = 160;                // 8 seconds
    public static final int POISON_TICKS = 60, POISON_LEVEL = 0;
    public static final int COLOR = 0x4E9331;              // Minecraft poison colour

    private record Live(AreaEffectCloud cloud, @Nullable UUID owner) {}

    private static final List<Live> LIVE = new ArrayList<>();

    private PlagueCloud() {}

    public static boolean unlocked(ServerLevel sl, @Nullable UUID owner) {
        return owner != null && com.aoe2mod.tech.MonkTech.has(sl.getServer(), owner, TECH);
    }

    public static AreaEffectCloud spawn(ServerLevel sl, Vec3 at, @Nullable UUID owner) {
        AreaEffectCloud c = new AreaEffectCloud(sl, at.x, at.y, at.z);
        c.setRadius(RADIUS);
        c.setRadiusOnUse(0.0F);
        c.setWaitTime(0);
        c.setDuration(DURATION);
        c.setRadiusPerTick(-RADIUS * 0.35F / DURATION);    // shrinks a little as it fades
        c.setFixedColor(COLOR);
        c.setParticle(ParticleTypes.ENTITY_EFFECT);
        sl.addFreshEntity(c);
        LIVE.add(new Live(c, owner));
        return c;
    }

    /** Enemies of `owner` inside the cloud (the filter: never the owner's units, allies or neutral players). */
    public static List<LivingEntity> victims(ServerLevel sl, AreaEffectCloud c, @Nullable UUID owner) {
        double r = c.getRadius();
        AABB box = new AABB(c.getX() - r, c.getY() - 1.0D, c.getZ() - r, c.getX() + r, c.getY() + 2.5D, c.getZ() + r);
        return sl.getEntitiesOfClass(LivingEntity.class, box, e -> {
            if (!e.isAlive() || e.getMobType() == net.minecraft.world.entity.MobType.UNDEAD) return false;   // undead: immune to poison
            double dx = e.getX() - c.getX(), dz = e.getZ() - c.getZ();
            if (dx * dx + dz * dz > r * r) return false;
            if (owner != null && owner.equals(com.aoe2mod.diplomacy.DiplomacyData.ownerOf(e))) return false;
            return BuildingDefense.isFoe(sl.getServer(), owner, e);
        });
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || LIVE.isEmpty()) return;
        LIVE.removeIf(l -> !l.cloud.isAlive());
        for (Live l : List.copyOf(LIVE)) {
            if (!(l.cloud.level() instanceof ServerLevel sl) || l.cloud.tickCount % 20 != 0) continue;
            for (LivingEntity v : victims(sl, l.cloud, l.owner))
                v.addEffect(new MobEffectInstance(MobEffects.POISON, POISON_TICKS, POISON_LEVEL));
        }
    }
}

package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** ROCE (The Horde, Plague Cloud): Corpse Wagon shots leave a poison cloud (radius 3, 8 seconds) that poisons only enemy units, never undead.
 *  Server side only; the cloud starts when the shot lands (a short delay after it is fired). */
@Mod.EventBusSubscriber(modid = "reignofnether")
public class PlagueClouds {
    public static final double RADIUS = 3.0;
    public static final int DURATION = 160;
    private record Cloud(ServerLevel level, Vec3 pos, String owner, long start, long end) {}
    private static final List<Cloud> CLOUDS = new ArrayList<>();

    /** called when a Corpse Wagon fires; does nothing unless its owner has researched Plague Cloud */
    public static void fired(ServerLevel level, String owner, Vec3 target, int flightTicks) {
        if (owner == null || owner.isEmpty() || !RoceTech.has(owner, ProductionItems.RESEARCH_ROCE_PLAGUE_CLOUD, false)) return;
        long now = level.getGameTime();
        synchronized (CLOUDS) { CLOUDS.add(new Cloud(level, target, owner, now + flightTicks, now + flightTicks + DURATION)); }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent evt) {
        if (evt.phase != TickEvent.Phase.END) return;
        if (com.solegendary.reignofnether.sandbox.CampaignFreeze.frozen()) return;     // campaign setup
        synchronized (CLOUDS) {
            for (int i = CLOUDS.size() - 1; i >= 0; i--) {
                Cloud c = CLOUDS.get(i);
                long now = c.level().getGameTime();
                if (now > c.end()) { CLOUDS.remove(i); continue; }
                if (now < c.start()) continue;
                if (now % 5 == 0)
                    c.level().sendParticles(ParticleTypes.SNEEZE, c.pos().x, c.pos().y + 0.5, c.pos().z, 6, RADIUS * 0.4, 0.3, RADIUS * 0.4, 0.0);
                if (now % 20 != 0) continue;
                for (LivingEntity e : c.level().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(c.pos(), c.pos()).inflate(RADIUS, 2, RADIUS),
                        x -> x.isAlive() && x instanceof Unit u && !u.getOwnerName().equals(c.owner()) && x.getMobType() != MobType.UNDEAD)
                        ) {
                    if (e.position().distanceTo(c.pos()) <= RADIUS + e.getBbWidth() * 0.5)
                        e.addEffect(new MobEffectInstance(MobEffects.POISON, Math.round(60 * RoceBuildingPerks.brewMultiplier(c.owner())), 0));
                }
            }
        }
    }
}

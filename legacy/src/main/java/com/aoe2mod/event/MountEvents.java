package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import com.aoe2mod.entity.LeafGuard;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Cavalry (v125): rider and horse are ONE unit. Horse dies, rider dies; rider dies, horse dies (vanilla only kills one).
 * Cavalry horses drop no saddle / horse armour.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class MountEvents {
    private static boolean busy;                    // block recursion: kill rider -> event -> kill horse -> event -> ...

    private MountEvents() {}

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (busy || event.getEntity().level().isClientSide) return;
        var e = event.getEntity();
        busy = true;
        try {
            if (e instanceof AoeUnitEntity rider && rider.getVehicle() instanceof AbstractHorse horse && horse.isAlive()) {
                horse.kill();
            } else if (e instanceof AbstractHorse horse) {
                for (Entity p : horse.getPassengers()) if (p instanceof AoeUnitEntity rider && rider.isAlive()) rider.kill();
            }
        } finally {
            busy = false;
        }
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof AbstractHorse horse && horse.getPersistentData().getBoolean(AoeUnitEntity.MOUNT_TAG)) event.setCanceled(true);
        var e = event.getEntity();
        if ((e instanceof net.minecraft.world.entity.animal.Animal || e instanceof com.aoe2mod.entity.WildGameEntity)
                && !e.level().isClientSide && com.aoe2mod.play.PlayStyleData.current(e.level()) == com.aoe2mod.play.PlayStyle.RTS) event.setCanceled(true);   // v493: RTS: animals drop no items (villagers get meat directly)
    }

    /** v493: RTS: no experience from animals. */
    @SubscribeEvent
    public static void onXp(net.minecraftforge.event.entity.living.LivingExperienceDropEvent event) {
        var e = event.getEntity();
        if ((e instanceof net.minecraft.world.entity.animal.Animal || e instanceof com.aoe2mod.entity.WildGameEntity)
                && !e.level().isClientSide && com.aoe2mod.play.PlayStyleData.current(e.level()) == com.aoe2mod.play.PlayStyle.RTS) event.setCanceled(true);
    }

    /** v493: sheep / animals can't stand on pumpkins, melons, leaves (like soldiers and villagers). */
    @SubscribeEvent
    public static void onAnimalTick(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.Mob m && !m.level().isClientSide
                && (m instanceof net.minecraft.world.entity.animal.Animal || m instanceof com.aoe2mod.entity.WildGameEntity)) LeafGuard.check(m);
    }
}

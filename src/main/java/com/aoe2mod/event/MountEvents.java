package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Kỵ binh (v125): người và ngựa là MỘT đơn vị. Ngựa chết thì người chết, người chết thì ngựa chết (vanilla chỉ chết một bên).
 * Ngựa của kỵ binh không rớt yên / giáp ngựa.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class MountEvents {
    private static boolean busy;                    // chặn đệ quy: kill người -> sự kiện -> kill ngựa -> sự kiện -> ...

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
    }
}

package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** v473: farm reservations are static memory, so cleared when a new server (world) starts. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class FarmReserveEvents {
    private FarmReserveEvents() {}

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent e) { com.aoe2mod.economy.FarmPlots.clearAll(); }
}

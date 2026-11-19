package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** v473: giữ chỗ ruộng là bộ nhớ static, nên xoá khi máy chủ (thế giới) mới khởi động. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class FarmReserveEvents {
    private FarmReserveEvents() {}

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent e) { com.aoe2mod.economy.FarmPlots.clearAll(); }
}

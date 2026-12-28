package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.market.MarketData;
import com.aoe2mod.network.ModNetwork;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Market prices drift back to 100 and prices/fees sync to each player on change. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class MarketEvents {
    private static final Map<UUID, int[]> LAST = new HashMap<>();

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        int t = server.getTickCount();
        if (t % MarketData.DRIFT_TICKS == 0) MarketData.get(server).drift();
        if (t % 10 != 5) return;
        MarketData d = MarketData.get(server);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            UUID id = p.getUUID();
            int[] now = {d.base(id, ResourceType.FOOD), d.base(id, ResourceType.WOOD), d.base(id, ResourceType.STONE),
                    MarketData.tradeFee(server, id), MarketData.tributeFee(server, id)};
            if (!Arrays.equals(LAST.get(id), now)) {
                LAST.put(id, now);
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ModNetwork.SyncMarket(now[0], now[1], now[2], now[3], now[4]));
            }
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) { LAST.remove(event.getEntity().getUUID()); }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) { LAST.remove(event.getEntity().getUUID()); }
}

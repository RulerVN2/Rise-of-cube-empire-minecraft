package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.network.HitboxSync;
import com.aoe2mod.network.ModNetwork;
import com.aoe2mod.pop.PopData;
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

/** Đồng bộ dân số (HUD) và khung hitbox công trình cho người chơi. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class PopEvents {
    private static final Map<UUID, int[]> LAST = new HashMap<>();

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getTickCount() % 10 != 0) return;
        PopData d = PopData.get(server);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            UUID id = p.getUUID();
            boolean on = PopData.enabled(p.level());
            int[] now = {d.count(id), on ? d.cap(id) : 0, on ? 1 : 0};
            if (!Arrays.equals(LAST.get(id), now)) {
                LAST.put(id, now);
                send(p, now);
            }
        }
        if (server.getTickCount() % 20 == 0) HitboxSync.flush(server);
    }

    private static void send(ServerPlayer p, int[] v) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ModNetwork.SyncPop(v[0], v[1], v[2] == 1));
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            LAST.remove(p.getUUID());
            HitboxSync.sendTo(p);
        }
    }

    @SubscribeEvent
    public static void onChangeDim(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            LAST.remove(p.getUUID());
            HitboxSync.sendTo(p);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) { LAST.remove(event.getEntity().getUUID()); }
}

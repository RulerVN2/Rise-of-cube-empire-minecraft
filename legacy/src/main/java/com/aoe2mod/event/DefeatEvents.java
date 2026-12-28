package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.game.DefeatData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.UUID;

/** Surrendered / defeated players: log back in as Spectator; troops and buildings in chunks loaded later are cleared too. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class DefeatEvents {
    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        if (server.getTickCount() % 20 == 11) DefeatData.tick(server);
        if (server.getTickCount() % 100 != 41) return;
        DefeatData d = DefeatData.get(server);
        if (d.all().isEmpty()) return;
        for (UUID id : new ArrayList<>(d.all().keySet())) DefeatData.sweep(server, id);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (DefeatData.isDefeated(p.server, p.getUUID())) {
            p.setGameMode(GameType.SPECTATOR);
            p.displayClientMessage(Component.translatable("message.aoe2.surrender.self"), false);
        }
    }
}

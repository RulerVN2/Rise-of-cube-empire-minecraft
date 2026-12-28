package com.aoe2mod.client;

import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** v745: copy of received chat lines so the lobby chat box (RoN style) redraws without touching Minecraft's internal list. */
@Mod.EventBusSubscriber(value = Dist.CLIENT)
public final class ChatLog {
    private static final List<Component> LINES = new ArrayList<>();

    private ChatLog() {}

    public static synchronized List<Component> lines() { return new ArrayList<>(LINES); }

    @SubscribeEvent
    public static void onChat(ClientChatReceivedEvent e) {
        synchronized (ChatLog.class) {
            LINES.add(e.getMessage());
            while (LINES.size() > 100) LINES.remove(0);
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) {
        synchronized (ChatLog.class) { LINES.clear(); }
    }
}

package com.aoe2mod.client;

import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** v745: bản sao các dòng chat nhận được, để khung chat trong phòng chờ (kiểu RoN) vẽ lại mà không đụng danh sách nội bộ của Minecraft. */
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

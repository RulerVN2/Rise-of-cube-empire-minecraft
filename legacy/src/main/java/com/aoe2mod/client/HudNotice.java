package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** v454: RTS camera: "research done" / "age up" messages don't go to chat but show as ONE line between the info frame and minimap (drawn by CommandScreen). */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
public final class HudNotice {
    private HudNotice() {}

    public static Component text;
    public static long until;

    @SubscribeEvent
    public static void onChat(ClientChatReceivedEvent.System event) {
        if (event.isOverlay() || !RtsCamera.active) return;
        if (!(event.getMessage().getContents() instanceof TranslatableContents tc)) return;
        String k = tc.getKey();
        if (!k.equals("message.aoe2.tech.researched") && !k.equals("message.aoe2.age.reached")) return;
        text = event.getMessage();
        until = System.currentTimeMillis() + 5000L;
        event.setCanceled(true);
    }
}

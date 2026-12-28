package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** v443: RTS camera: push the chat box above the command panel / two build buttons at bottom left so text (e.g. "Researched: ...") doesn't cover icons. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ChatLift {
    private ChatLift() {}

    @SubscribeEvent
    public static void onChat(CustomizeGuiOverlayEvent.Chat event) {
        if (!RtsCamera.active || CommandScreen.chatLift <= 0) return;
        if (!(Minecraft.getInstance().screen instanceof CommandScreen)) return;
        event.setPosY(event.getPosY() - CommandScreen.chatLift);
    }
}

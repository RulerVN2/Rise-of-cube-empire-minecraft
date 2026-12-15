package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** v443: camera RTS: đẩy khung chat lên trên bảng lệnh / hai nút xây ở góc dưới trái để chữ (vd. "Researched: ...") không đè lên icon. */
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

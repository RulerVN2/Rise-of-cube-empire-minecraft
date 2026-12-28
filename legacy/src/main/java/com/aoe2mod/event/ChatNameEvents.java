package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.civ.CivData;
import com.aoe2mod.civ.PlayerColor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** v447: player names in chat (and wherever display names are used) carry the exact player colour (PlayerColor RGB, not squeezed into 16 chat colours). */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class ChatNameEvents {
    private ChatNameEvents() {}

    @SubscribeEvent
    public static void onNameFormat(PlayerEvent.NameFormat event) {
        if (!CivData.hasColor(event.getEntity())) return;
        PlayerColor c = CivData.getColor(event.getEntity());
        event.setDisplayname(Component.empty().append(event.getDisplayname()).withStyle(Style.EMPTY.withColor(c.rgb)));
    }
}

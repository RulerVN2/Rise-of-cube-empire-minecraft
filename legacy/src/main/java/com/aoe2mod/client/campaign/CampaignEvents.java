package com.aoe2mod.client.campaign;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** "Campaign" button next to Singleplayer on the main menu; clear the campaign session on leaving the world. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class CampaignEvents {
    private CampaignEvents() {}

    /** v739: Campaign temporarily hidden from the main menu for the beta (code kept, set true to re-enable). */
    public static final boolean ENABLED = false;

    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post event) {
        if (!ENABLED || !(event.getScreen() instanceof TitleScreen title)) return;
        event.addListener(Button.builder(Component.translatable("screen.aoe2.campaign.button"),
                b -> Minecraft.getInstance().setScreen(new CampaignScreen(title))).bounds(title.width / 2 + 104, title.height / 4 + 48, 78, 20).build());
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        CampaignSession.clear();
    }

    /** Server reports the scenario end (action "result"): show the Victory / Defeat screen. */
    public static void onResult(boolean win, String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        mc.setScreen(new ResultScreen(win, text));
    }
}

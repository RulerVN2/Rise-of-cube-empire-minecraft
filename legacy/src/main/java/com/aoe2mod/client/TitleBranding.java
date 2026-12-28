package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * v372: the title screen shows "Rise Of Cubic Empire" instead of the Minecraft logo.
 * The vanilla logos (minecraft.png / edition.png) are replaced by transparent images in assets/minecraft; the new logo textures/gui/title_logo.png (Gemini) is drawn here.
 * The slanted yellow text is the splash (assets/minecraft/texts/splashes.txt).
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class TitleBranding {
    private TitleBranding() {}

    private static final net.minecraft.resources.ResourceLocation LOGO = new net.minecraft.resources.ResourceLocation(Aoe2Mod.MODID, "textures/gui/title_logo.png");
    private static final int LOGO_W = 996, LOGO_H = 305;

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof TitleScreen)) return;
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = event.getGuiGraphics();
        int sw = event.getScreen().width, sh = event.getScreen().height;
        int maxH = Math.max(40, sh / 4 + 40 - 8);                                   // don't overlap the first button row
        int w = Math.min(Math.min(300, sw - 20), (int) (maxH * (LOGO_W / (float) LOGO_H)));
        int h = Math.round(w * LOGO_H / (float) LOGO_W);
        g.blit(LOGO, (sw - w) / 2, 6, w, h, 0.0F, 0.0F, LOGO_W, LOGO_H, LOGO_W, LOGO_H);
    }
}

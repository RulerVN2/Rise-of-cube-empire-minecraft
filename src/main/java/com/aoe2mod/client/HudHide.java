package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Ẩn thanh kinh nghiệm của Minecraft (mod không dùng kinh nghiệm). */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
public final class HudHide {
    private HudHide() {}

    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Pre event) {
        var o = event.getOverlay();
        if (o == VanillaGuiOverlay.EXPERIENCE_BAR.type()) { event.setCanceled(true); return; }
        if (RtsCamera.active && (o == VanillaGuiOverlay.HOTBAR.type() || o == VanillaGuiOverlay.PLAYER_HEALTH.type() || o == VanillaGuiOverlay.FOOD_LEVEL.type()
                || o == VanillaGuiOverlay.ARMOR_LEVEL.type() || o == VanillaGuiOverlay.AIR_LEVEL.type() || o == VanillaGuiOverlay.CROSSHAIR.type()
                || o == VanillaGuiOverlay.ITEM_NAME.type() || o == VanillaGuiOverlay.MOUNT_HEALTH.type() || o == VanillaGuiOverlay.JUMP_BAR.type()
                || o == VanillaGuiOverlay.VIGNETTE.type())) event.setCanceled(true);          // camera RTS: không hiện HUD sinh tồn
    }
}

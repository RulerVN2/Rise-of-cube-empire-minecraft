package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * v654: HUD size in the RTS camera. 1080p players default to GUI scale 4 so HUD and tooltips are huge; in the RTS camera we cap the GUI scale
 * (default 2, set in settings) and restore the player's own option when leaving the RTS camera, the world, or closing the game.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
public final class HudScale {
    private HudScale() {}

    /** null = not changed; otherwise the player's original guiScale option value (0 = auto). */
    private static Integer original;

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        int cap = ClientConfig.HUD_MAX_SCALE.get();
        boolean want = mc.level != null && RtsCamera.active && cap > 0;
        if (want) {
            if (original == null) {
                int cur = mc.options.guiScale().get();
                int eff = mc.getWindow().getGuiScale() > 0 ? (int) mc.getWindow().getGuiScale() : cur;
                if (eff <= cap) return;                                            // already below the cap: leave it
                original = cur;
                apply(mc, cap);
            } else if (mc.options.guiScale().get() != cap && (int) mc.getWindow().getGuiScale() > cap) {
                apply(mc, cap);                                                    // player changed the config midway
            }
        } else if (original != null) {
            int back = original;
            original = null;
            apply(mc, back);
        }
    }

    private static void apply(Minecraft mc, int scale) {
        mc.options.guiScale().set(scale);
        mc.resizeDisplay();
    }
}

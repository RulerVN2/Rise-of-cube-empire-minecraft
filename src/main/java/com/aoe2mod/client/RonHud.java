package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * v841: HUD frames drawn the Reign of Nether way (RoN MyRenderer.renderFrameWithBg / renderIconFrameWithBg and Button's
 * selected frame), using RoN's own frame textures (GPL-3.0, copied unchanged to textures/gui/hud/frames/).
 */
public final class RonHud {
    private RonHud() {}

    /** RoN HudClientEvents.frameBgColour / iconBgColour. */
    public static final int FRAME_BG = 0xA0000000, ICON_BG = 0x64000000;

    private static ResourceLocation tex(String n) { return new ResourceLocation(Aoe2Mod.MODID, "textures/gui/hud/frames/" + n + ".png"); }

    private static final ResourceLocation ICON_FRAME = tex("icon_frame"), ICON_FRAME_SEL = tex("icon_frame_selected");

    /** RoN renderFrameWithBg: dark translucent fill, then the 4 edges (thickness 4; "_small" side pieces below 50 px high). */
    public static void frameWithBg(GuiGraphics g, int x, int y, int w, int h) { frameWithBg(g, x, y, w, h, FRAME_BG); }

    public static void frameWithBg(GuiGraphics g, int x, int y, int w, int h, int bg) {
        if (w < 10 || h < 10) { g.fill(x, y, x + w, y + h, bg); return; }
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, bg);
        int t = 4;
        String sfx = h < 50 ? "_small" : "";
        int sideH = h < 50 ? 17 : 42;
        g.blit(tex("unit_frame_left" + sfx), x, y, t, h, 0, 0, 3, sideH, 3, sideH);
        g.blit(tex("unit_frame_right" + sfx), x + w - t, y, t, h, 0, 0, 3, sideH, 3, sideH);
        g.blit(tex("unit_frame_top"), x + t, y, w - 2 * t, t, 0, 0, 38, 3, 38, 3);
        g.blit(tex("unit_frame_bottom"), x + t, y + h - t, w - 2 * t, t, 0, 0, 38, 3, 38, 3);
    }

    /** RoN renderIconFrameWithBg (+ the selected frame Button draws when hovered / pressed / selected). */
    public static void iconFrame(GuiGraphics g, int x, int y, int size, boolean selected) {
        g.fill(x, y, x + size, y + size, ICON_BG);
        g.blit(ICON_FRAME, x, y, size, size, 0, 0, 88, 88, 88, 88);
        if (selected) {
            int s = Math.round(size * 24F / 22F);
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.blit(ICON_FRAME_SEL, x - 1, y - 1, s, s, 0, 0, 96, 96, 96, 96);
            g.pose().popPose();
        }
    }
}

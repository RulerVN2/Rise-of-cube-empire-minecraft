package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** HUD frames. Since v636 panel / button are drawn vanilla style (colours, no images); the old nine-slice frame() remains for textures/gui/hud images if needed. */
public final class HudSkin {
    private HudSkin() {}

    private static final java.util.Map<String, ResourceLocation> CACHE = new java.util.HashMap<>();

    public static ResourceLocation tex(String name) {
        return CACHE.computeIfAbsent(name, n -> new ResourceLocation(Aoe2Mod.MODID, "textures/gui/hud/" + n + ".png"));
    }

    /**
     * Draws frame `name` (source image srcW x srcH, source border srcB px) over rectangle [x0,x1) x [y0,y1) in GUI coordinates;
     * drawn border b GUI px thick. If too small for the border only the middle colour is filled.
     */
    public static void frame(GuiGraphics g, String name, int srcW, int srcH, int srcB, int x0, int y0, int x1, int y1, int b) {
        int w = x1 - x0, h = y1 - y0;
        if (w <= 0 || h <= 0) return;
        if (w < 2 * b + 1 || h < 2 * b + 1) { g.fill(x0, y0, x1, y1, 0xFF3A2C1C); return; }
        ResourceLocation t = tex(name);
        int mw = srcW - 2 * srcB, mh = srcH - 2 * srcB;
        int[] xs = {x0, x0 + b, x1 - b, x1}, ys = {y0, y0 + b, y1 - b, y1};
        int[] us = {0, srcB, srcW - srcB, srcW}, vs = {0, srcB, srcH - srcB, srcH};
        for (int j = 0; j < 3; j++) {
            for (int i = 0; i < 3; i++) {
                int dw = xs[i + 1] - xs[i], dh = ys[j + 1] - ys[j];
                if (dw <= 0 || dh <= 0) continue;
                g.blit(t, xs[i], ys[j], dw, dh, us[i], vs[j], us[i + 1] - us[i], vs[j + 1] - vs[j], srcW, srcH);
            }
        }
    }

    /** v704: HUD frame IDENTICAL to the vanilla hotbar (like RoN): nine-slice cut from the hotbar slot in widgets.png so background / border are the game's own hotbar. */
    public static void panel(GuiGraphics g, int x0, int y0, int x1, int y1) { RonHud.frameWithBg(g, x0, y0, x1 - x0, y1 - y0); }      // v841: RoN renderFrameWithBg (RoN frame textures)      // v749: background like RoN renderFrameWithBg(0xA0000000)

    /** Optional background (RoN: HUD 0xA0000000, MatchStartScreen lobby BG_PANEL 0xDC000000). */
    public static void panel(GuiGraphics g, int x0, int y0, int x1, int y1, int bg) {
        int w = x1 - x0, h = y1 - y0;
        if (w < 5 || h < 5) { g.fill(x0, y0, x1, y1, 0xA0000000); return; }
        final int b = 2, su = 21, sv = 1, ss = 20;                                    // the hotbar slot is at (21,1), size 20x20, 2px border
        int[] xs = {x0, x0 + b, x1 - b, x1}, ys = {y0, y0 + b, y1 - b, y1};
        int[] us = {su, su + b, su + ss - b, su + ss}, vs = {sv, sv + b, sv + ss - b, sv + ss};
        for (int j = 0; j < 3; j++)
            for (int i = 0; i < 3; i++) {
                int dw = xs[i + 1] - xs[i], dh = ys[j + 1] - ys[j];
                if (dw <= 0 || dh <= 0) continue;
                if (i == 1 && j == 1) { g.fill(xs[1], ys[1], xs[2], ys[2], bg); continue; }      // v748: the frame interior is solid: stretching the hotbar's 16x16 slot over a big frame gave blurry, see-through blocks
                g.blit(WIDGETS, xs[i], ys[j], dw, dh, us[i], vs[j], us[i + 1] - us[i], vs[j + 1] - vs[j], 256, 256);
            }
    }

    /** Old pale purple frame (v636): the lobby still uses it as before. */
    public static void panelClassic(GuiGraphics g, int x0, int y0, int x1, int y1) {
        if (x1 - x0 < 2 || y1 - y0 < 2) { g.fill(x0, y0, x1, y1, 0xF0100010); return; }
        g.fill(x0 + 1, y0, x1 - 1, y1, 0xF0100010);
        g.fill(x0, y0 + 1, x1, y1 - 1, 0xF0100010);
        g.fillGradient(x0 + 1, y0 + 1, x0 + 2, y1 - 1, 0x505000FF, 0x5028007F);
        g.fillGradient(x1 - 2, y0 + 1, x1 - 1, y1 - 1, 0x505000FF, 0x5028007F);
        g.fill(x0 + 1, y0 + 1, x1 - 1, y0 + 2, 0x505000FF);
        g.fill(x0 + 1, y1 - 2, x1 - 1, y1 - 1, 0x5028007F);
    }

    /** Square Minecraft-style button: normal / hover / pressed. Drawn with colours, size independent. */
    public static void button(GuiGraphics g, int x0, int y0, int x1, int y1, boolean hover, boolean pressed) {
        if (x1 - x0 < 3 || y1 - y0 < 3) { g.fill(x0, y0, x1, y1, 0xFF6F6F6F); return; }
        int face = pressed ? 0xFF55557A : hover ? 0xFF7A83B8 : 0xFF6F6F6F;
        int light = pressed ? 0xFF2E2E48 : 0xFFB4B7D8, dark = pressed ? 0xFFB4B7D8 : 0xFF3A3A3A;
        if (!hover && !pressed) light = 0xFFA0A0A0;
        g.fill(x0, y0, x1, y1, 0xFF000000);                                            // black border
        g.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, face);
        g.fill(x0 + 1, y0 + 1, x1 - 1, y0 + 2, light);                                 // light top and left
        g.fill(x0 + 1, y0 + 1, x0 + 2, y1 - 1, light);
        g.fill(x0 + 1, y1 - 2, x1 - 1, y1 - 1, dark);                                  // dark bottom and right
        g.fill(x1 - 2, y0 + 1, x1 - 1, y1 - 1, dark);
    }

    public static boolean RON_FRAMES = true;
    private static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/widgets.png");

    /** v656: vanilla hotbar slot frame: translucent dark background; selected / hovered uses the white hotbar selection frame. */
    public static void slot(GuiGraphics g, int x, int y, int size, boolean hl) {
        if (RON_FRAMES) { RonHud.iconFrame(g, x, y, size, hl); return; }        // v841: RoN icon_frame (+ icon_frame_selected), like RoN Button.render
        g.blit(WIDGETS, x, y, size, size, 21, 1, 20, 20, 256, 256);
        if (hl) {
            int s = Math.round(size * 24F / 20F), off = (s - size) / 2;
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.blit(WIDGETS, x - off, y - off, s, s, 0, 22, 24, 24, 256, 256);
            g.pose().popPose();
        }
    }
}

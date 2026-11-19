package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Khung HUD kiểu RoN (đồng nâu, chín mảnh): textures/gui/hud/<tên>.png, do tools/art_staging/hud_simplified sinh ra. */
public final class HudSkin {
    private HudSkin() {}

    private static final java.util.Map<String, ResourceLocation> CACHE = new java.util.HashMap<>();

    public static ResourceLocation tex(String name) {
        return CACHE.computeIfAbsent(name, n -> new ResourceLocation(Aoe2Mod.MODID, "textures/gui/hud/" + n + ".png"));
    }

    /**
     * Vẽ khung `name` (ảnh nguồn srcW x srcH, viền nguồn srcB px) phủ hình chữ nhật [x0,x1) x [y0,y1) theo toạ độ GUI;
     * viền khi vẽ dày b px GUI. Hình quá nhỏ cho viền thì chỉ tô màu giữa.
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

    /** Nền bảng tối (panel 96x64). */
    public static void panel(GuiGraphics g, int x0, int y0, int x1, int y1) { frame(g, "panel", 96, 64, 6, x0, y0, x1, y1, 2); }

    /** Nút vuông 40x40: bình thường / rê chuột / đang bấm. */
    public static void button(GuiGraphics g, int x0, int y0, int x1, int y1, boolean hover, boolean pressed) {
        frame(g, pressed ? "button_pressed" : hover ? "button_hover" : "button_normal", 40, 40, 5, x0, y0, x1, y1, 2);
    }
}

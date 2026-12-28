package com.aoe2mod.client.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/** Shared draw functions for screens using the Step 2A sprite set: images, nine-slice frames, scaled text, wrapping paragraphs. */
public final class UiKit {
    private UiKit() {}

    public static void draw(GuiGraphics g, Spr s, int x, int y) {
        g.blit(s.rl(), x, y, s.w(), s.h(), 0.0F, 0.0F, s.w(), s.h(), s.w(), s.h());
    }

    public static void draw(GuiGraphics g, Spr s, int x, int y, int w, int h) {
        g.blit(s.rl(), x, y, w, h, 0.0F, 0.0F, s.w(), s.h(), s.w(), s.h());
    }

    /** Draw fitted to width w, keeping ratio, centred on x; returns the drawn height. */
    public static int drawFitW(GuiGraphics g, Spr s, int cx, int y, int w) {
        int h = Math.round(s.h() * w / (float) s.w());
        draw(g, s, cx - w / 2, y, w, h);
        return h;
    }

    public static void draw(GuiGraphics g, ResourceLocation rl, int texW, int texH, int x, int y, int w, int h) {
        g.blit(rl, x, y, w, h, 0.0F, 0.0F, texW, texH, texW, texH);
    }

    /** Nine-slice frame: corners kept, four edges and middle stretched. l,t,r,b are borders (px in the source image). */
    public static void nine(GuiGraphics g, Spr s, int x, int y, int w, int h, int l, int t, int r, int b) {
        ResourceLocation rl = s.rl();
        int sw = s.w(), sh = s.h();
        int mw = w - l - r, mh = h - t - b, smw = sw - l - r, smh = sh - t - b;
        if (mw < 0 || mh < 0) { draw(g, s, x, y, w, h); return; }
        g.blit(rl, x, y, l, t, 0, 0, l, t, sw, sh);
        g.blit(rl, x + l, y, mw, t, l, 0, smw, t, sw, sh);
        g.blit(rl, x + w - r, y, r, t, sw - r, 0, r, t, sw, sh);
        g.blit(rl, x, y + t, l, mh, 0, t, l, smh, sw, sh);
        g.blit(rl, x + l, y + t, mw, mh, l, t, smw, smh, sw, sh);
        g.blit(rl, x + w - r, y + t, r, mh, sw - r, t, r, smh, sw, sh);
        g.blit(rl, x, y + h - b, l, b, 0, sh - b, l, b, sw, sh);
        g.blit(rl, x + l, y + h - b, mw, b, l, sh - b, smw, b, sw, sh);
        g.blit(rl, x + w - r, y + h - b, r, b, sw - r, sh - b, r, b, sw, sh);
    }

    public static void text(GuiGraphics g, Font f, Component c, float x, float y, int color, float scale, boolean shadow) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.drawString(f, c, 0, 0, color, shadow);
        g.pose().popPose();
    }

    public static void textCentered(GuiGraphics g, Font f, Component c, float cx, float y, int color, float scale, boolean shadow) {
        text(g, f, c, cx - f.width(c) * scale / 2.0F, y, color, scale, shadow);
    }

    /** Trim text to width maxW (px after scale), add "..." if trimmed. */
    public static Component fit(Font f, String s, int maxW, float scale) {
        int limit = Math.max(4, (int) (maxW / scale));
        if (f.width(s) <= limit) return Component.literal(s);
        return Component.literal(f.plainSubstrByWidth(s, Math.max(1, limit - f.width("..."))) + "...");
    }

    /** Wrapping paragraph; returns lines drawn (at most maxLines, the last gets "..." if more). */
    public static int paragraph(GuiGraphics g, Font f, String s, int x, int y, int wrapW, int color, float scale, int maxLines, boolean shadow) {
        if (s == null || s.isEmpty()) return 0;
        List<FormattedCharSequence> lines = f.split(Component.literal(s), Math.max(8, (int) (wrapW / scale)));
        int n = Math.min(lines.size(), maxLines);
        for (int i = 0; i < n; i++) {
            g.pose().pushPose();
            g.pose().translate(x, y + i * (f.lineHeight + 2) * scale, 0.0F);
            g.pose().scale(scale, scale, 1.0F);
            g.drawString(f, lines.get(i), 0, 0, color, shadow);
            g.pose().popPose();
        }
        return n;
    }

    public static int lineHeight(Font f, float scale) {
        return Math.round((f.lineHeight + 2) * scale);
    }

    /** Rectangle (canvas coordinates) with cursor test. */
    public record Rect(int x, int y, int w, int h) {
        public boolean has(int px, int py) { return px >= x && py >= y && px < x + w && py < y + h; }
    }
}

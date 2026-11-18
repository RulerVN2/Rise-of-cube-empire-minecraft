package com.aoe2mod.client.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/** Hàm vẽ dùng chung cho các màn hình dùng bộ sprite Bước 2A: ảnh, khung 9 phần, chữ có tỉ lệ, đoạn văn tự xuống dòng. */
public final class UiKit {
    private UiKit() {}

    public static void draw(GuiGraphics g, Spr s, int x, int y) {
        g.blit(s.rl(), x, y, s.w(), s.h(), 0.0F, 0.0F, s.w(), s.h(), s.w(), s.h());
    }

    public static void draw(GuiGraphics g, Spr s, int x, int y, int w, int h) {
        g.blit(s.rl(), x, y, w, h, 0.0F, 0.0F, s.w(), s.h(), s.w(), s.h());
    }

    /** Vẽ vừa chiều rộng w, giữ tỉ lệ, canh giữa theo x; trả về chiều cao đã vẽ. */
    public static int drawFitW(GuiGraphics g, Spr s, int cx, int y, int w) {
        int h = Math.round(s.h() * w / (float) s.w());
        draw(g, s, cx - w / 2, y, w, h);
        return h;
    }

    public static void draw(GuiGraphics g, ResourceLocation rl, int texW, int texH, int x, int y, int w, int h) {
        g.blit(rl, x, y, w, h, 0.0F, 0.0F, texW, texH, texW, texH);
    }

    /** Khung 9 phần: bốn góc giữ nguyên, bốn cạnh và giữa kéo giãn. l,t,r,b là viền (px trong ảnh gốc). */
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

    /** Cắt bớt chữ cho vừa bề rộng maxW (px sau tỉ lệ), thêm "..." nếu phải cắt. */
    public static Component fit(Font f, String s, int maxW, float scale) {
        int limit = Math.max(4, (int) (maxW / scale));
        if (f.width(s) <= limit) return Component.literal(s);
        return Component.literal(f.plainSubstrByWidth(s, Math.max(1, limit - f.width("..."))) + "...");
    }

    /** Đoạn văn tự xuống dòng; trả về số dòng đã vẽ (tối đa maxLines, dòng cuối thêm "..." nếu còn). */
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

    /** Hình chữ nhật (toạ độ canvas) có kiểm tra con trỏ. */
    public record Rect(int x, int y, int w, int h) {
        public boolean has(int px, int py) { return px >= x && py >= y && px < x + w && py < y + h; }
    }
}

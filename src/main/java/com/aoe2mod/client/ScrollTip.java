package com.aoe2mod.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * v356: chú thích (tooltip) tự xuống dòng theo chiều rộng và CUỘN ĐƯỢC bằng con lăn chuột khi cao hơn màn hình
 * (trước đây chú thích dài tràn ra ngoài viền / xuống dưới màn hình), cùng thanh cuộn nhỏ dùng chung cho các khung chữ dài.
 */
public final class ScrollTip {
    private static int offset, maxOffset, sig;
    private static long lastNanos;

    private ScrollTip() {}

    /** Có chú thích đang hiện và cần cuộn (cao hơn màn hình)? Màn hình dùng để chặn zoom, đổi sang cuộn chú thích. */
    public static boolean active() { return maxOffset > 0 && System.nanoTime() - lastNanos < 200_000_000L; }

    /** Con lăn: delta > 0 là lăn lên (về đầu chú thích). */
    public static void scroll(double delta) { offset = Mth.clamp(offset - (int) Math.signum(delta) * 3, 0, maxOffset); }

    public static void render(GuiGraphics g, Font font, List<Component> tip, int mx, int my, int sw, int sh) {
        if (tip == null || tip.isEmpty()) return;
        int s = 1;
        for (Component c : tip) s = s * 31 + c.getString().hashCode();
        if (s != sig) { sig = s; offset = 0; }                                   // chú thích khác: về đầu
        int maxW = Math.max(120, Math.min(240, sw - 40));
        List<FormattedCharSequence> lines = new ArrayList<>();
        for (Component c : tip) lines.addAll(font.split(c, maxW));
        int fit = Math.max(4, (sh - 24) / 10);
        if (lines.size() <= fit) {
            maxOffset = 0;
            offset = 0;
            g.renderTooltip(font, lines, mx, my);
            return;
        }
        int view = fit - 1;                                                       // chừa một dòng cho chỉ dẫn cuộn
        maxOffset = lines.size() - view;
        offset = Mth.clamp(offset, 0, maxOffset);
        lastNanos = System.nanoTime();
        List<FormattedCharSequence> shown = new ArrayList<>(lines.subList(offset, offset + view));
        shown.add(Component.literal("↕ " + (offset + 1) + "-" + (offset + view) + " / " + lines.size()).withStyle(ChatFormatting.DARK_GRAY).getVisualOrderText());
        g.renderTooltip(font, shown, mx, my);
    }

    /** Thanh cuộn dọc mảnh (3 px) trong khoảng y0..y1 tại cột x; không vẽ nếu không cần cuộn. */
    public static void bar(GuiGraphics g, int x, int y0, int y1, int scroll, int max, int viewH) {
        if (max <= 0 || y1 <= y0) return;
        int len = y1 - y0;
        int th = Math.max(12, len * viewH / (viewH + max));
        int ty = y0 + (len - th) * Mth.clamp(scroll, 0, max) / max;
        g.fill(x, y0, x + 3, y1, 0x66000000);
        g.fill(x, ty, x + 3, ty + th, 0xFFC9A860);
    }
}

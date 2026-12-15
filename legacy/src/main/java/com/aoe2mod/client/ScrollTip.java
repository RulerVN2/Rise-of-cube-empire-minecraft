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

    /** v628: dòng đánh dấu "đường kẻ ngang" trong chú thích (kiểu khung mô tả của Reign of Nether). */
    public static final Component DIV = Component.literal("\u0000div");

    private static boolean isDiv(Component c) { return c == DIV || "\u0000div".equals(c.getString()); }

    private record Row(FormattedCharSequence text, boolean div) { int h() { return div ? 5 : 10; } }

    /**
     * v628: khung chú thích kiểu Reign of Nether: nền tối mờ viền gradient (vẽ bằng fill, không dùng ảnh), dòng đầu là tên,
     * đường kẻ ngang sau tên và giữa các khối (ScrollTip.DIV). Vẫn cuộn được bằng con lăn khi cao hơn màn hình.
     */
    public static void render(GuiGraphics g, Font font, List<Component> tip, int mx, int my, int sw, int sh) { render(g, font, tip, mx, my, sw, sh, sh); }

    /** v883: bottomLimit = hàng pixel thấp nhất khung được phép chạm (khung HUD đơn vị bên dưới không bị che). */
    public static void render(GuiGraphics g, Font font, List<Component> tip, int mx, int my, int sw, int sh, int bottomLimit) {
        if (tip == null || tip.isEmpty()) return;
        int sg = 1;
        for (Component c : tip) sg = sg * 31 + c.getString().hashCode();
        if (sg != sig) { sig = sg; offset = 0; }                                  // chú thích khác: về đầu
        int maxW = Math.max(110, Math.min(200, sw * 38 / 100));                   // v654: gọn hơn (trước tối đa 240)
        List<Row> rows = new ArrayList<>();
        boolean first = true;
        for (Component c : tip) {
            if (isDiv(c)) { if (!rows.isEmpty() && !rows.get(rows.size() - 1).div()) rows.add(new Row(null, true)); continue; }
            for (FormattedCharSequence l : font.split(c, maxW)) rows.add(new Row(l, false));
            if (first && tip.size() > 1) rows.add(new Row(null, true));           // đường kẻ sau tên
            first = false;
        }
        while (!rows.isEmpty() && rows.get(rows.size() - 1).div()) rows.remove(rows.size() - 1);
        int avail = Math.max(40, Math.min(sh - 24, sh * 55 / 100)), total = 0;     // v654: không che quá nửa chiều cao màn hình, dài hơn thì cuộn
        for (Row r : rows) total += r.h();
        int from = 0, to = rows.size();
        boolean scroll = total > avail;
        if (scroll) {
            int fitPx = avail - 10, acc = 0, n = 0;                               // chừa một dòng cho chỉ dẫn cuộn
            for (Row r : rows) { if (acc + r.h() > fitPx) break; acc += r.h(); n++; }
            maxOffset = Math.max(1, rows.size() - Math.max(1, n));
            offset = Mth.clamp(offset, 0, maxOffset);
            lastNanos = System.nanoTime();
            from = offset;
            to = Math.min(rows.size(), from + Math.max(1, n));
        } else { maxOffset = 0; offset = 0; }
        List<Row> shown = new ArrayList<>(rows.subList(from, to));
        if (scroll) shown.add(new Row(Component.literal("↕ " + (from + 1) + "-" + to + " / " + rows.size()).withStyle(ChatFormatting.DARK_GRAY).getVisualOrderText(), false));
        int w = 0, h = 0;
        for (Row r : shown) { if (!r.div()) w = Math.max(w, font.width(r.text())); h += r.h(); }
        h -= 1;                                                                    // khoảng cách cuối dòng không phải mực
        int x = mx + 12, y = my - 12;
        if (x + w + 6 > sw) x = Math.max(4, mx - w - 16);
        if (y + h + 6 > sh) y = Math.max(4, sh - h - 6);
        if (y + h + 6 > bottomLimit) y = bottomLimit - h - 6;
        if (y < 4) y = 4;
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        int x1 = x - 3, y1 = y - 3, x2 = x + w + 3, y2 = y + h + 3;
        g.fill(x1, y1 - 1, x2, y1, BG); g.fill(x1, y2, x2, y2 + 1, BG); g.fill(x1, y1, x2, y2, BG);
        g.fill(x1 - 1, y1, x1, y2, BG); g.fill(x2, y1, x2 + 1, y2, BG);
        g.fillGradient(x1, y1 + 1, x1 + 1, y2 - 1, BORDER_TOP, BORDER_BOTTOM);
        g.fillGradient(x2 - 1, y1 + 1, x2, y2 - 1, BORDER_TOP, BORDER_BOTTOM);
        g.fillGradient(x1, y1, x2, y1 + 1, BORDER_TOP, BORDER_TOP);
        g.fillGradient(x1, y2 - 1, x2, y2, BORDER_BOTTOM, BORDER_BOTTOM);
        int ly = y;
        for (Row r : shown) {
            if (r.div()) g.fill(x - 1, ly + 1, x + w + 1, ly + 2, DIVIDER);
            else g.drawString(font, r.text(), x, ly, 0xFFFFFFFF, true);
            ly += r.h();
        }
        g.pose().popPose();
    }

    private static final int BG = 0xF0100010, BORDER_TOP = 0x505000FF, BORDER_BOTTOM = 0x5028007F, DIVIDER = 0x66AA88FF;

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

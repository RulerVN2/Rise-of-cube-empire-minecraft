package com.aoe2mod.client;

import com.aoe2mod.tech.QueueItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * v805: RoN-style shared production queue (GlobalProductionQueueRenderer): merges the queues of EVERY building,
 * 5 icons per row, identical items stacked with a count, grey overlay by progress, click to select the building + move the camera.
 */
public final class GlobalQueue {
    private static final int ICON = 20, PER_ROW = 5, MAX_ROWS = 6;
    private static final long STALE_MS = 6000L;

    private record Site(String kind, int progress, List<String> items, long stamp) {}
    private static final Map<BlockPos, Site> SITES = new LinkedHashMap<>();
    /** Each icon on the panel: item, count, head progress (0..1, -1 if not a head item), the buildings holding it. */
    private record Cell(String item, int count, float frac, List<BlockPos> sites) {}
    private static final Map<String, Integer> CYCLE = new java.util.HashMap<>();
    private static List<Cell> cells = new ArrayList<>();

    private GlobalQueue() {}

    public static void update(BlockPos pos, String kind, int progress, List<String> items) {
        if (items.isEmpty()) SITES.remove(pos);
        else SITES.put(pos.immutable(), new Site(kind, progress, new ArrayList<>(items), System.currentTimeMillis()));
    }

    public static void clear() { SITES.clear(); cells = new ArrayList<>(); }

    /** Merge buildings into a cell list: same items stack; a running (head) item keeps the largest progress. */
    static List<Cell> build() {
        long now = System.currentTimeMillis();
        SITES.values().removeIf(s -> now - s.stamp() > STALE_MS);
        Map<String, int[]> count = new LinkedHashMap<>();
        Map<String, Float> frac = new LinkedHashMap<>();
        Map<String, List<BlockPos>> where = new LinkedHashMap<>();
        for (Map.Entry<BlockPos, Site> en : SITES.entrySet()) {
            Site s = en.getValue();
            for (int i = 0; i < s.items().size(); i++) {
                String it = s.items().get(i);
                count.computeIfAbsent(it, k -> new int[1])[0]++;
                List<BlockPos> w = where.computeIfAbsent(it, k -> new ArrayList<>());
                if (!w.contains(en.getKey())) w.add(en.getKey());
                if (i == 0) {
                    int[] c = QueueItems.cost(it);
                    float f = c == null || c[4] <= 0 ? 0F : Math.min(1F, s.progress() / (float) c[4]);
                    frac.merge(it, f, Math::max);
                }
            }
        }
        List<Cell> out = new ArrayList<>();
        for (Map.Entry<String, int[]> e : count.entrySet())
            out.add(new Cell(e.getKey(), e.getValue()[0], frac.getOrDefault(e.getKey(), -1F), where.get(e.getKey())));
        return out;
    }

    private static int rows(int n) { return Math.min(MAX_ROWS, (n + PER_ROW - 1) / PER_ROW); }

    /** Draw the panel at (x, y); returns the tooltip line when the mouse is over a cell (or null). */
    public static List<Component> draw(GuiGraphics g, Font font, int x, int y, int mx, int my) {
        cells = build();
        if (cells.isEmpty()) return null;
        int n = Math.min(cells.size(), PER_ROW * MAX_ROWS);
        int w = PER_ROW * ICON + 6, h = rows(n) * ICON + 6;
        HudSkin.panel(g, x, y, x + w, y + h);
        List<Component> tip = null;
        for (int i = 0; i < n; i++) {
            Cell c = cells.get(i);
            int cx = x + 3 + (i % PER_ROW) * ICON, cy = y + 3 + (i / PER_ROW) * ICON;
            boolean hov = mx >= cx && mx < cx + ICON && my >= cy && my < cy + ICON;
            HudSkin.slot(g, cx, cy, ICON, hov);
            String u = CommandScreen.queueUnit(c.item());
            if (u != null) UnitStats.drawIcon(g, u, cx + 2, cy + 2, 16);
            else g.renderItem(CommandScreen.iconOfQueue(c.item()), cx + 2, cy + 2);
            if (c.frac() >= 0F) g.fill(cx + 1, cy + 1, cx + ICON - 1, cy + 1 + (int) ((ICON - 2) * (1F - c.frac())), 0x90000000);   // grey overlay shrinks with progress
            if (c.count() > 1) g.drawString(font, Integer.toString(c.count()), cx + ICON - 1 - font.width(Integer.toString(c.count())), cy + ICON - 9, 0xFFFFFFFF, true);
            if (hov) {
                tip = new ArrayList<>();
                tip.add(QueueItems.name(c.item()).copy().withStyle(net.minecraft.ChatFormatting.GOLD));
                if (c.frac() >= 0F) tip.add(Component.literal(Math.round(c.frac() * 100F) + "%").withStyle(net.minecraft.ChatFormatting.GRAY));
                tip.add(Component.translatable("gui.aoe2.queue.global_tip").withStyle(net.minecraft.ChatFormatting.GRAY));
            }
        }
        return tip;
    }

    public static boolean over(int x, int y, int mx, int my) {
        if (cells.isEmpty()) return false;
        int n = Math.min(cells.size(), PER_ROW * MAX_ROWS);
        return mx >= x && mx < x + PER_ROW * ICON + 6 && my >= y && my < y + rows(n) * ICON + 6;
    }

    /** Click a cell: select the building holding the item (click again for the next) then move the camera there. */
    public static boolean click(int x, int y, double mx, double my) {
        int n = Math.min(cells.size(), PER_ROW * MAX_ROWS);
        for (int i = 0; i < n; i++) {
            int cx = x + 3 + (i % PER_ROW) * ICON, cy = y + 3 + (i / PER_ROW) * ICON;
            if (mx < cx || mx >= cx + ICON || my < cy || my >= cy + ICON) continue;
            Cell c = cells.get(i);
            int k = CYCLE.merge(c.item(), 1, (a, b) -> a + 1) - 1;
            BlockPos p = c.sites().get(k % c.sites().size());
            com.aoe2mod.network.ModNetwork.CHANNEL.sendToServer(new com.aoe2mod.network.ModNetwork.TrainOrder(p, "select", -1));
            if (RtsCamera.active) RtsCamera.focusOn(p.getX() + 0.5D, p.getZ() + 0.5D);
            return true;
        }
        return false;
    }
}

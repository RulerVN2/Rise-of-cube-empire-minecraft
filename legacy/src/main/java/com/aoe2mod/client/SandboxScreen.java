package com.aoe2mod.client;

import com.aoe2mod.building.Building;
import com.aoe2mod.unit.UnitType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * v950: Sandbox picker (F10). Pick a soldier / building in the list, click to summon at once (command /aoe2 cheat spawn|build),
 * choose the player slot (self or slot 1..8, AI too) and amount. Only opens when Sandbox mode is on in the lobby.
 */
public class SandboxScreen extends Screen {
    private static final int ROW = 14, W = 300;
    private static final int[] COUNTS = {1, 5, 10, 25};
    private static boolean buildings;
    private static int slot, countIdx, scroll;
    private final List<String[]> rows = new ArrayList<>();      // {id, display name}
    private int left, top, listTop, listH;

    public SandboxScreen() { super(Component.translatable("gui.aoe2.sandbox.title")); }

    private static String nameOf(String id, boolean building) {
        if (!building) return I18n.exists("entity.aoe2." + id) ? I18n.get("entity.aoe2." + id) : id;
        for (String civ : new String[]{"human", "nomad", "horde", "nether"}) {
            String k = "building.aoe2." + id + "." + civ;
            if (I18n.exists(k)) return I18n.get(k);
        }
        String k = "building.aoe2." + id;
        return I18n.exists(k) ? I18n.get(k) : id;
    }

    private void rebuild() {
        rows.clear();
        if (buildings) for (Building b : Building.values()) rows.add(new String[]{b.id, nameOf(b.id, true)});
        else {
            rows.add(new String[]{"villager", nameOf("villager", false)});
            for (UnitType u : UnitType.values()) if (!u.id.isEmpty() && !u.id.startsWith("slime_")) rows.add(new String[]{u.id, nameOf(u.id, false)});
        }
        rows.sort((a, b) -> a[1].compareToIgnoreCase(b[1]));
        scroll = Math.max(0, Math.min(scroll, Math.max(0, rows.size() - listH / ROW)));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = Math.max(8, (height - 220) / 2);
        listTop = top + 44;
        listH = Math.min(height - listTop - 12, 180);
        rebuild();
    }

    private void send(String id) {
        var p = Minecraft.getInstance().player;
        if (p == null) return;
        String cmd = buildings ? "aoe2 cheat build " + id + (slot > 0 ? " " + slot : "")
                : "aoe2 cheat spawn " + id + " " + COUNTS[countIdx] + (slot > 0 ? " " + slot : "");
        p.connection.sendCommand(cmd);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.fill(left - 4, top - 4, left + W + 4, listTop + listH + 4, 0xE0141210);
        g.drawString(font, title, left, top, 0xFFE9D8A6, true);
        g.drawString(font, "[" + I18n.get(buildings ? "gui.aoe2.sandbox.buildings" : "gui.aoe2.sandbox.units") + "]", left + 170, top, 0xFFFFE070, false);
        String who = slot == 0 ? I18n.get("gui.aoe2.sandbox.me") : I18n.get("gui.aoe2.sandbox.slot", slot);
        g.drawString(font, I18n.get("gui.aoe2.sandbox.for") + ": " + who + "  (S)", left, top + 14, 0xFFB8D8FF, false);
        if (!buildings) g.drawString(font, I18n.get("gui.aoe2.sandbox.count") + ": " + COUNTS[countIdx] + "  (C)", left + 150, top + 14, 0xFFB8D8FF, false);
        g.drawString(font, I18n.get("gui.aoe2.sandbox.hint"), left, top + 28, 0xFF9C8C70, false);
        int shown = listH / ROW;
        for (int i = 0; i < shown && scroll + i < rows.size(); i++) {
            String[] r = rows.get(scroll + i);
            int y = listTop + i * ROW;
            boolean hov = mx >= left && mx < left + W && my >= y && my < y + ROW;
            if (hov) g.fill(left, y, left + W, y + ROW, 0x55FFE070);
            g.drawString(font, r[1], left + 3, y + 3, hov ? 0xFFFFFFFF : 0xFFD8CBA8, false);
            g.drawString(font, r[0], left + W - font.width(r[0]) - 3, y + 3, 0xFF7C6F55, false);
        }
        super.render(g, mx, my, pt);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        int shown = listH / ROW;
        if (mx >= left && mx < left + W && my >= listTop && my < listTop + shown * ROW) {
            int i = scroll + (int) ((my - listTop) / ROW);
            if (i < rows.size()) { send(rows.get(i)[0]); return true; }
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double d) {
        scroll = Math.max(0, Math.min(scroll - (int) Math.signum(d) * 3, Math.max(0, rows.size() - listH / ROW)));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 258) { buildings = !buildings; scroll = 0; rebuild(); return true; }                 // Tab
        if (key == 83) { slot = (slot + 1) % 9; return true; }                                           // S
        if (key == 67) { countIdx = (countIdx + 1) % COUNTS.length; return true; }                       // C
        if (CivKeys.OPEN_SANDBOX.matches(key, scan)) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override public boolean isPauseScreen() { return false; }
}

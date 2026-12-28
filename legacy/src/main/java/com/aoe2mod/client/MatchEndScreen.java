package com.aoe2mod.client;

import com.aoe2mod.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** v721: RoN-style end-of-match summary (MatchEndScreen): winners / losers, one stats row each. Background only lightly dimmed to see the battlefield. */
public class MatchEndScreen extends Screen {
    private static final int WIN = 0xFF6CE26C, LOSE = 0xFFE05A5A, ACCENT = 0xFFE6C76A, DIM = 0xFFB0B8C0, W = 0xFFFFFFFF;
    private final List<ModNetwork.MatchSummary.Entry> rows;

    private MatchEndScreen(List<ModNetwork.MatchSummary.Entry> rows) {
        super(Component.translatable("screen.aoe2.matchend.title"));
        this.rows = new ArrayList<>(rows);
        this.rows.sort(Comparator.comparing((ModNetwork.MatchSummary.Entry e) -> !e.winner()).thenComparing(e -> e.name().toLowerCase()));
    }

    public static void open(List<ModNetwork.MatchSummary.Entry> rows) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.setScreen(new MatchEndScreen(rows)));
    }

    private int panelW() { return 360; }
    private int panelH() { return 40 + 22 + rows.size() * 14 + 6 + 34; }

    @Override
    protected void init() {
        int x = (width - panelW()) / 2, y = (height - panelH()) / 2;
        addRenderableWidget(Button.builder(Component.translatable("screen.aoe2.matchend.close"), b -> onClose())
                .bounds(x + panelW() / 2 - 40, y + panelH() - 28, 80, 20).build());
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0x60000000);
        int x = (width - panelW()) / 2, y = (height - panelH()) / 2, pw = panelW();
        HudSkin.panelClassic(g, x, y, x + pw, y + panelH());
        g.drawCenteredString(font, title, x + pw / 2, y + 10, ACCENT);
        int cName = x + 12, cB = x + pw - 190, cU = x + pw - 140, cM = x + pw - 92, cR = x + pw - 16;
        int hy = y + 28;
        g.drawString(font, Component.translatable("screen.aoe2.matchend.player"), cName, hy, DIM, false);
        hdr(g, "screen.aoe2.matchend.buildings", cB, hy);
        hdr(g, "screen.aoe2.matchend.units", cU, hy);
        hdr(g, "screen.aoe2.matchend.military", cM, hy);
        hdr(g, "screen.aoe2.matchend.resources", cR, hy);
        g.fill(x + 8, hy + 10, x + pw - 8, hy + 11, 0x40FFFFFF);
        int ry = hy + 14;
        for (ModNetwork.MatchSummary.Entry e : rows) {
            int col = e.winner() ? WIN : LOSE;
            g.drawString(font, font.plainSubstrByWidth(e.name(), 96) + (e.winner() ? "  ★" : ""), cName, ry, col, false);
            num(g, e.buildings(), cB, ry);
            num(g, e.units(), cU, ry);
            num(g, e.military(), cM, ry);
            num(g, e.resources(), cR, ry);
            ry += 14;
        }
        super.render(g, mx, my, pt);
    }

    private void hdr(GuiGraphics g, String key, int right, int y) {
        Component c = Component.translatable(key);
        g.drawString(font, c, right - font.width(c), y, DIM, false);
    }

    private void num(GuiGraphics g, int v, int right, int y) {
        String s = String.valueOf(v);
        g.drawString(font, s, right - font.width(s), y, W, false);
    }
}

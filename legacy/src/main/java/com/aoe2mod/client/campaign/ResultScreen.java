package com.aoe2mod.client.campaign;

import com.aoe2mod.client.ui.Spr;
import com.aoe2mod.client.ui.UiKit;
import com.aoe2mod.client.ui.UiKit.Rect;
import com.aoe2mod.client.ui.UiScreen;
import com.aoe2mod.client.ui.UiSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/**
 * End screen (victory / defeat) called by a trigger's "result" action. With a campaign running, Victory records progress and Continue goes to the next level,
 * Defeat offers Retry; without a campaign (single scenario test) only Continue playing / main menu.
 */
public class ResultScreen extends UiScreen {
    private static final int CW = 800, CH = 580;
    private static final int DARK = 0xFF3A2410, LIGHT = 0xFFF4E4BC, GOLD = 0xFFE9C46A;
    private final boolean win;
    private final String text;
    private final CampaignData campaign = CampaignSession.campaign;
    private final CampaignData.Level level = CampaignSession.level;
    private final int difficulty = CampaignSession.difficulty;
    private final Rect leftRect = new Rect(160, 492, 220, 62), rightRect = new Rect(420, 492, 220, 62);

    public ResultScreen(boolean win, String text) {
        super(Component.translatable(win ? "screen.aoe2.result.win" : "screen.aoe2.result.lose"));
        this.win = win;
        this.text = text == null ? "" : text;
        if (win && campaign != null && level != null) CampaignProgress.complete(campaign.id, level.id, difficulty);
    }

    @Override protected int cw() { return CW; }
    @Override protected int ch() { return CH; }

    private boolean inCampaign() { return campaign != null && level != null; }

    private Component leftLabel() {
        if (win) return Component.translatable(inCampaign() ? "screen.aoe2.result.next" : "screen.aoe2.result.keep");
        return Component.translatable(inCampaign() ? "screen.aoe2.result.retry" : "screen.aoe2.result.keep");
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        cover(g, win ? UiSprites.BG_VICTORY : UiSprites.BG_DEFEAT);
        beginCanvas(g);
        int px = nx(mx), py = ny(my);
        int cx = CW / 2;
        if (win) {
            UiKit.draw(g, UiSprites.B2_LAUREL_CROWN, cx - 140, 6, 280, 217);
            UiKit.draw(g, UiSprites.B2_REWARD_RIBBON, cx - 320, 212, 640, 160);
            UiKit.textCentered(g, font, Component.translatable("screen.aoe2.result.win"), cx, 280, DARK, 2.6F, false);
        } else {
            UiKit.draw(g, UiSprites.B3_SHATTERED_SHIELD, cx - 130, 0, 260, 263);
            UiKit.draw(g, UiSprites.B3_TORN_RIBBON, cx - 320, 236, 640, 137);
            UiKit.textCentered(g, font, Component.translatable("screen.aoe2.result.lose"), cx, 284, DARK, 2.6F, false);
        }
        if (inCampaign()) UiKit.textCentered(g, font, Component.literal(level.name), cx, 384, GOLD, 1.3F, true);
        UiKit.paragraph(g, font, text, cx - 280, inCampaign() ? 412 : 392, 560, LIGHT, 1.1F, 4, true);
        button(g, leftRect, leftLabel(), px, py);
        button(g, rightRect, Component.translatable(inCampaign() ? "screen.aoe2.result.campaigns" : "screen.aoe2.result.menu"), px, py);
        endCanvas(g);
    }

    private void button(GuiGraphics g, Rect r, Component label, int px, int py) {
        Spr s = r.has(px, py) ? UiSprites.H1_WIDE_HOVER : UiSprites.H1_WIDE_NORMAL;
        UiKit.draw(g, s, r.x(), r.y(), r.w(), r.h());
        UiKit.textCentered(g, font, label, r.x() + r.w() / 2.0F, r.y() + r.h() / 2.0F - 5, LIGHT, 1.1F, true);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        int px = nx(mx), py = ny(my);
        Minecraft mc = minecraft;
        if (leftRect.has(px, py)) {
            if (!inCampaign()) { mc.setScreen(null); return true; }              // single scenario test: keep playing
            CampaignData c = campaign;
            CampaignData.Level l = win ? CampaignProgress.next(c, level) : level;
            int diff = difficulty;
            CampaignLauncher.leaveWorld(mc, () -> {
                CampaignScreen cs = new CampaignScreen(new TitleScreen());
                mc.setScreen(cs);
                if (l == null) { cs.focusLevel(c.id, level.id); return; }
                cs.focusLevel(c.id, l.id);
                if (!win) CampaignLauncher.launch(mc, c, l, diff, () -> mc.setScreen(new BriefingScreen(cs, c, l, diff)));       // retry: restart at once
                else mc.setScreen(new BriefingScreen(cs, c, l, diff));
            });
            return true;
        }
        if (rightRect.has(px, py)) {
            CampaignData c = campaign;
            CampaignData.Level l = level;
            CampaignLauncher.leaveWorld(mc, () -> {
                if (c == null) { mc.setScreen(new TitleScreen()); return; }
                CampaignScreen cs = new CampaignScreen(new TitleScreen());
                cs.focusLevel(c.id, l.id);
                mc.setScreen(cs);
            });
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldCloseOnEsc() { return !inCampaign(); }
}

package com.aoe2mod.client.campaign;

import com.aoe2mod.client.ui.UiKit;
import com.aoe2mod.client.ui.UiKit.Rect;
import com.aoe2mod.client.ui.UiScreen;
import com.aoe2mod.client.ui.UiSprites;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Tờ nhiệm vụ trước khi vào màn: chân dung, mô tả, mục tiêu, bản đồ xem trước, nút Bắt đầu / Quay lại. */
public class BriefingScreen extends UiScreen {
    private static final int CW = 1000, CH = 450;
    private static final int DARK = 0xFF3A2410, SOFT = 0xFF6B4A2A, LIGHT = 0xFFF4E4BC, GOLD = 0xFFE9C46A;
    private final Screen parent;
    private final CampaignData campaign;
    private final CampaignData.Level level;
    private final int difficulty;
    private final Rect startRect = new Rect(690, 346, 140, 46), backRect = new Rect(850, 346, 140, 46);
    private boolean failed;

    public BriefingScreen(Screen parent, CampaignData campaign, CampaignData.Level level, int difficulty) {
        super(Component.translatable("screen.aoe2.campaign.briefing"));
        this.parent = parent;
        this.campaign = campaign;
        this.level = level;
        this.difficulty = difficulty;
    }

    @Override protected int cw() { return CW; }
    @Override protected int ch() { return CH; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        cover(g, UiSprites.BG_CAMPAIGN);
        g.fill(0, 0, width, height, 0x88000000);
        beginCanvas(g);
        int px = nx(mx), py = ny(my);
        int sx = 20, sy = 20;
        UiKit.draw(g, UiSprites.B1_BRIEFING_SCROLL, sx, sy);
        UiKit.draw(g, UiSprites.B1_PORTRAIT, sx + 40, sy + 62, 140, 140);
        UiKit.draw(g, CampaignScreen.portrait(level.portrait), sx + 54, sy + 76, 112, 112);
        UiKit.text(g, font, UiKit.fit(font, level.name, 380, 1.4F), sx + 200, sy + 98, DARK, 1.4F, false);
        UiKit.paragraph(g, font, level.briefing, sx + 200, sy + 128, 380, DARK, 0.95F, 8, false);
        UiKit.draw(g, UiSprites.C5_DIVIDER, sx + 160, sy + 212, 320, 22);
        int y = sy + 242;
        for (int i = 0; i < level.objectives.size() && i < 4; i++, y += 28) {
            UiKit.draw(g, UiSprites.C5_CHECKBOX_EMPTY, sx + 60, y - 4, 24, 24);
            UiKit.text(g, font, UiKit.fit(font, level.objectives.get(i), 470, 1.0F), sx + 96, y + 2, DARK, 1.0F, false);
        }
        // bản đồ xem trước
        UiKit.draw(g, UiSprites.B1_MINIMAP, 690, 20, 300, 300);
        CampaignImages.Img pre = CampaignImages.get(CampaignImages.resolve(campaign, level.preview));
        if (pre != null) UiKit.draw(g, pre.rl(), pre.w(), pre.h(), 712, 42, 256, 256);
        else UiKit.draw(g, UiSprites.MAP_BASE, 712, 42, 256, 256);
        boolean busy = CampaignLauncher.busy;
        UiKit.draw(g, busy ? UiSprites.B1_CONFIRM_NORMAL : startRect.has(px, py) ? UiSprites.B1_CONFIRM_HOVER : UiSprites.B1_CONFIRM_NORMAL, startRect.x(), startRect.y(), startRect.w(), startRect.h());
        UiKit.textCentered(g, font, Component.translatable("screen.aoe2.campaign.start"), startRect.x() + startRect.w() / 2.0F, startRect.y() + 17, LIGHT, 1.1F, true);
        UiKit.draw(g, backRect.has(px, py) ? UiSprites.B1_CANCEL_HOVER : UiSprites.B1_CANCEL_NORMAL, backRect.x(), backRect.y(), backRect.w(), backRect.h());
        UiKit.textCentered(g, font, Component.translatable("gui.back"), backRect.x() + backRect.w() / 2.0F, backRect.y() + 17, DARK, 1.1F, false);
        String note = busy ? Component.translatable("screen.aoe2.campaign.preparing").getString()
                : failed ? Component.translatable("screen.aoe2.campaign.error." + CampaignLauncher.error).getString()
                : Component.translatable("screen.aoe2.campaign.diff." + difficulty).getString();
        UiKit.textCentered(g, font, Component.literal(note), 840, 410, failed ? 0xFFFF8080 : GOLD, 1.0F, true);
        endCanvas(g);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        int px = nx(mx), py = ny(my);
        if (CampaignLauncher.busy) return true;
        if (startRect.has(px, py)) {
            failed = false;
            CampaignLauncher.launch(minecraft, campaign, level, difficulty, () -> failed = true);
            return true;
        }
        if (backRect.has(px, py)) { onClose(); return true; }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void onClose() {
        if (!CampaignLauncher.busy) minecraft.setScreen(parent);
    }
}

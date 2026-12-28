package com.aoe2mod.client.campaign;

import com.aoe2mod.client.ui.Spr;
import com.aoe2mod.client.ui.UiKit;
import com.aoe2mod.client.ui.UiKit.Rect;
import com.aoe2mod.client.ui.UiScreen;
import com.aoe2mod.client.ui.UiSprites;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Campaign selection screen (design A): campaign list left, level route map centre, level details + difficulty + Play right.
 * All positions computed on a 936 x 690 px source canvas, scaled to the window.
 */
public class CampaignScreen extends UiScreen {
    private static final int CW = 936, CH = 690;
    private static final int COL_Y = 64, COL_H = 504, LIST_X = 0, MAP_X = 216, MAP_W = 504, DET_X = 728, DET_W = 208;
    private static final int MAP_PAD = 16;
    private static final int GOLD = 0xFFE9C46A, DARK = 0xFF3A2410, SOFT = 0xFF6B4A2A, LIGHT = 0xFFF4E4BC;

    private final Screen parent;
    private final List<CampaignData> campaigns = CampaignData.loadAll();
    private int selCampaign;
    private CampaignData.Level selLevel;
    private int difficulty = CampaignProgress.lastDifficulty;
    private final List<Rect> cardRects = new ArrayList<>();
    private final Rect backRect = new Rect(0, COL_Y + COL_H + 16, 176, 52);
    private final Rect playRect = new Rect(DET_X, COL_Y + COL_H + 8, 208, 72);
    private final Rect[] diffRects = new Rect[3];
    private final Spr[] diffSprites = {UiSprites.C5_EASY, UiSprites.C5_NORMAL, UiSprites.C5_HARD};

    public CampaignScreen(Screen parent) {
        super(Component.translatable("screen.aoe2.campaign.title"));
        this.parent = parent;
        selectCampaign(0);
        for (int i = 0; i < 3; i++) diffRects[i] = new Rect(MAP_X + MAP_W / 2 - 96 + i * 66, COL_Y + COL_H + 14, 60, 60);
    }

    @Override protected int cw() { return CW; }
    @Override protected int ch() { return CH; }

    private CampaignData camp() { return campaigns.isEmpty() ? null : campaigns.get(selCampaign); }

    private void selectCampaign(int i) {
        if (campaigns.isEmpty()) { selLevel = null; return; }
        selCampaign = Math.max(0, Math.min(campaigns.size() - 1, i));
        CampaignData c = camp();
        selLevel = null;
        for (CampaignData.Level l : c.levels) if (CampaignProgress.stateOf(c, l) == CampaignProgress.State.AVAILABLE) { selLevel = l; break; }
        if (selLevel == null) selLevel = c.levels.get(0);
    }

    private Rect nodeRect(CampaignData.Level l, int size) {
        int ix = MAP_X + MAP_PAD, iy = COL_Y + MAP_PAD, iw = MAP_W - 2 * MAP_PAD, ih = COL_H - 2 * MAP_PAD;
        int cx = ix + (int) Math.round(l.x * iw), cy = iy + (int) Math.round(l.y * ih);
        return new Rect(cx - size / 2, cy - size / 2, size, size);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        cover(g, UiSprites.BG_CAMPAIGN);
        g.fill(0, 0, width, height, 0x66000000);
        beginCanvas(g);
        int px = nx(mx), py = ny(my);
        CampaignData c = camp();
        // three-column frame
        UiKit.draw(g, UiSprites.C2_LIST_COLUMN, LIST_X, COL_Y);
        UiKit.draw(g, UiSprites.C2_MAP_FRAME, MAP_X, COL_Y);
        UiKit.draw(g, UiSprites.C2_RIGHT_DETAIL, DET_X, COL_Y);
        if (c == null) {
            UiKit.paragraph(g, font, Component.translatable("screen.aoe2.campaign.none", CampaignData.root().toString()).getString(), MAP_X + 40, COL_Y + 200, MAP_W - 80, DARK, 1.1F, 8, false);
            drawBack(g, px, py);
            endCanvas(g);
            return;
        }
        drawList(g, px, py, c);
        drawMap(g, px, py, c);
        drawDetail(g, c);
        UiKit.draw(g, UiSprites.C2_TITLE_ORNAMENT, MAP_X + MAP_W / 2 - 140, 0);
        drawBottom(g, px, py);
        endCanvas(g);
    }

    private void drawList(GuiGraphics g, int px, int py, CampaignData c) {
        cardRects.clear();
        int cardW = 184, cardH = 57, x = LIST_X + 12, y = COL_Y + 14;
        for (int i = 0; i < campaigns.size() && y + cardH <= COL_Y + COL_H - 10; i++, y += cardH + 6) {
            CampaignData cd = campaigns.get(i);
            Rect r = new Rect(x, y, cardW, cardH);
            cardRects.add(r);
            Spr s = i == selCampaign ? UiSprites.C2_CARD_SELECTED : UiSprites.C2_CARD_NORMAL;
            UiKit.draw(g, s, r.x(), r.y(), r.w(), r.h());
            CampaignImages.Img img = CampaignImages.get(CampaignImages.resolve(cd, cd.banner));
            if (img != null) UiKit.draw(g, img.rl(), img.w(), img.h(), r.x() + 8, r.y() + 7, r.w() - 16, 22);
            UiKit.textCentered(g, font, UiKit.fit(font, cd.name, 96, 0.8F), r.x() + r.w() / 2.0F, r.y() + 33.5F, DARK, 0.8F, false);
            UiKit.textCentered(g, font, Component.literal(CampaignProgress.doneCount(cd) + "/" + cd.levels.size()), r.x() + r.w() / 2.0F, r.y() + 45, GOLD, 0.7F, false);
            if (r.has(px, py) && i != selCampaign) g.fill(r.x(), r.y(), r.x() + r.w(), r.y() + r.h(), 0x22FFFFFF);
        }
    }

    private void drawMap(GuiGraphics g, int px, int py, CampaignData c) {
        int ix = MAP_X + MAP_PAD, iy = COL_Y + MAP_PAD, iw = MAP_W - 2 * MAP_PAD, ih = COL_H - 2 * MAP_PAD;
        CampaignImages.Img custom = CampaignImages.get(CampaignImages.resolve(c, c.map));
        if (custom != null) UiKit.draw(g, custom.rl(), custom.w(), custom.h(), ix, iy, iw, ih);
        else UiKit.draw(g, UiSprites.MAP_BASE, ix, iy, iw, ih);
        // dotted lines joining levels in order
        for (int i = 0; i + 1 < c.levels.size(); i++) {
            Rect a = nodeRect(c.levels.get(i), 0), b = nodeRect(c.levels.get(i + 1), 0);
            boolean open = CampaignProgress.stateOf(c, c.levels.get(i + 1)) != CampaignProgress.State.LOCKED;
            double dx = b.x() - a.x(), dy = b.y() - a.y(), len = Math.sqrt(dx * dx + dy * dy);
            int steps = (int) (len / 14.0D);
            for (int s = 1; s < steps; s++) {
                int dxp = (int) (a.x() + dx * s / steps) - 4, dyp = (int) (a.y() + dy * s / steps) - 4;
                g.setColor(1.0F, 1.0F, 1.0F, open ? 1.0F : 0.5F);
                UiKit.draw(g, UiSprites.C4_ROUTE_DOT, dxp, dyp, 8, 8);
            }
        }
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        for (CampaignData.Level l : c.levels) {
            CampaignProgress.State st = CampaignProgress.stateOf(c, l);
            boolean sel = l == selLevel;
            int size = sel ? 66 : 54;
            Spr s = switch (st) {
                case LOCKED -> "secret".equals(l.kind) ? UiSprites.C4_SECRET : UiSprites.C4_LOCKED;
                case COMPLETED -> UiSprites.C4_COMPLETED;
                default -> "boss".equals(l.kind) ? UiSprites.C4_BOSS : "bonus".equals(l.kind) ? UiSprites.C4_BONUS : UiSprites.C4_AVAILABLE;
            };
            Rect r = nodeRect(l, size);
            if (sel) {
                float pulse = 0.6F + 0.4F * (float) Math.sin(System.currentTimeMillis() / 300.0D);
                g.setColor(1.0F, 1.0F, 1.0F, pulse);
                UiKit.draw(g, UiSprites.C5_SELECTION_RING, r.x() - 12, r.y() - 12, size + 24, size + 24);
                g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
            UiKit.draw(g, s, r.x(), r.y(), size, size);
            if (r.has(px, py)) UiKit.textCentered(g, font, UiKit.fit(font, l.name, 160, 1.0F), r.x() + size / 2.0F, r.y() - 10, LIGHT, 1.0F, true);
        }
    }

    private void drawDetail(GuiGraphics g, CampaignData c) {
        CampaignData.Level l = selLevel;
        int x = DET_X, y = COL_Y;
        if (l == null) return;
        Spr por = portrait(l.portrait);
        UiKit.draw(g, por, x + 62, y + 62, 84, 90);
        UiKit.textCentered(g, font, UiKit.fit(font, l.name, 138, 0.95F), x + DET_W / 2.0F, y + 197, DARK, 0.95F, false);
        CampaignProgress.State st = CampaignProgress.stateOf(c, l);
        String txt = l.summary.isEmpty() ? c.description : l.summary;
        UiKit.paragraph(g, font, txt, x + 30, y + 240, DET_W - 60, DARK, 0.85F, 9, false);
        int stars = CampaignProgress.best(c.id, l.id);
        String status = st == CampaignProgress.State.LOCKED ? Component.translatable("screen.aoe2.campaign.locked").getString()
                : st == CampaignProgress.State.COMPLETED ? Component.translatable("screen.aoe2.campaign.done").getString() : Component.translatable("screen.aoe2.campaign.ready").getString();
        UiKit.textCentered(g, font, Component.literal(status), x + DET_W / 2.0F, y + 404, SOFT, 0.9F, false);
        if (stars >= 0) {
            for (int i = 0; i < 3; i++) {
                Spr pip = i <= stars ? UiSprites.C5_PIP_GREEN : UiSprites.C5_PIP_GREY;
                UiKit.draw(g, pip, x + DET_W / 2 - 33 + i * 24, y + 455, 18, 18);
            }
        }
    }

    private void drawBack(GuiGraphics g, int px, int py) {
        UiKit.draw(g, backRect.has(px, py) ? UiSprites.C2_BACK_HOVER : UiSprites.C2_BACK_NORMAL, backRect.x(), backRect.y(), backRect.w(), backRect.h());
        UiKit.textCentered(g, font, Component.translatable("gui.back"), backRect.x() + backRect.w() / 2.0F + 12, backRect.y() + 21, LIGHT, 1.0F, true);
    }

    private void drawBottom(GuiGraphics g, int px, int py) {
        drawBack(g, px, py);
        for (int i = 0; i < 3; i++) {
            Rect r = diffRects[i];
            if (i == difficulty) {
                float pulse = 0.7F + 0.3F * (float) Math.sin(System.currentTimeMillis() / 350.0D);
                g.setColor(1.0F, 1.0F, 1.0F, pulse);
                UiKit.draw(g, UiSprites.C5_SELECTION_RING, r.x() - 8, r.y() - 8, r.w() + 16, r.h() + 16);
                g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            } else if (r.has(px, py)) {
                g.setColor(1.0F, 1.0F, 1.0F, 0.8F);
            } else {
                g.setColor(0.8F, 0.8F, 0.8F, 1.0F);
            }
            UiKit.draw(g, diffSprites[i], r.x(), r.y(), r.w(), r.h());
            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        UiKit.textCentered(g, font, Component.translatable("screen.aoe2.campaign.diff." + difficulty), MAP_X + MAP_W / 2.0F, COL_Y + COL_H + 82, LIGHT, 1.0F, true);
        boolean can = selLevel != null && CampaignProgress.stateOf(camp(), selLevel) != CampaignProgress.State.LOCKED;
        Spr s = !can ? UiSprites.C2_PLAY_DISABLED : playRect.has(px, py) ? UiSprites.C2_PLAY_HOVER : UiSprites.C2_PLAY_NORMAL;
        UiKit.draw(g, s, playRect.x(), playRect.y(), playRect.w(), playRect.h());
    }

    static Spr portrait(String id) {
        return switch (id == null ? "" : id) {
            case "villager" -> UiSprites.B5_VILLAGER;
            case "knight" -> UiSprites.B5_KNIGHT;
            case "advisor" -> UiSprites.B5_ADVISOR;
            case "warlord" -> UiSprites.B5_WARLORD;
            case "scout" -> UiSprites.B5_SCOUT;
            default -> UiSprites.B5_KING;
        };
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        int px = nx(mx), py = ny(my);
        if (backRect.has(px, py)) { onClose(); return true; }
        CampaignData c = camp();
        if (c == null) return super.mouseClicked(mx, my, button);
        for (int i = 0; i < cardRects.size(); i++) if (cardRects.get(i).has(px, py)) { selectCampaign(i); return true; }
        for (int i = 0; i < 3; i++) if (diffRects[i].has(px, py)) { difficulty = i; CampaignProgress.lastDifficulty = i; return true; }
        for (CampaignData.Level l : c.levels) if (nodeRect(l, 60).has(px, py)) { selLevel = l; return true; }
        if (playRect.has(px, py) && selLevel != null && CampaignProgress.stateOf(c, selLevel) != CampaignProgress.State.LOCKED) {
            CampaignProgress.save();
            minecraft.setScreen(new BriefingScreen(this, c, selLevel, difficulty));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void onClose() {
        CampaignProgress.save();
        minecraft.setScreen(parent);
    }

    /** Return to this level after winning / leaving a level and select the next. */
    public void focusLevel(String campaignId, String levelId) {
        for (int i = 0; i < campaigns.size(); i++) if (campaigns.get(i).id.equals(campaignId)) {
            selectCampaign(i);
            CampaignData.Level l = campaigns.get(i).level(levelId);
            if (l != null) selLevel = l;
        }
    }
}

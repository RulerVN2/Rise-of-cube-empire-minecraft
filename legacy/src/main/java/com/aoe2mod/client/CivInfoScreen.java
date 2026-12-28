package com.aoe2mod.client;

import com.aoe2mod.building.Building;
import com.aoe2mod.civ.Civ;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.TrainRecipe;
import com.aoe2mod.tech.ClientTech;
import com.aoe2mod.tech.Tech;
import com.aoe2mod.tech.Techs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The player's civ info (small button top right of the command screen): Bonus tab (text) and Tech tree tab
 * (one row of unit + tech icons per building; green frame = available, red = not in the tech tree). Read only, sends nothing to the server.
 */
public class CivInfoScreen extends Screen {
    private static final int SIDE = 104;            // v309: civ selection bar on the left like the civ picker screen
    private final List<Button> civButtons = new ArrayList<>();
    private static final int ICON = 22, GAP = 2, COLS = 3, PAD = 4;      // v747: 22px cells like RoN's button frame (HudSkin.slot)
    private int W = 380, H = 250;          // v292: panel size by screen (max 720 x 420), tech tree laid out as cards like the tech tree image
    private static final AreaKind[] KINDS = {AreaKind.TOWN_CENTER, AreaKind.BARRACKS, AreaKind.STABLE, AreaKind.SIEGE_WORKSHOP,
            AreaKind.MARKET, AreaKind.BLACKSMITH, AreaKind.UNIVERSITY};

    private record Cell(String iconId, Component name, boolean has, boolean unique) {}
    private record Row(String building, List<Cell> items) {}
    private record Card(Row row, int x, int y, int w, int h) {}
    private final List<Card> cards = new ArrayList<>();
    private int cardsH;

    private static String viewId;                        // v308: the civ being viewed (null = own); kept when reopening
    private final Screen parent;
    private Civ civ;
    private boolean treeTab = true;      // v856: Bonus (description) tab removed, only the tech tree like RoN
    private int scroll;
    private int bonusScroll, bonusMax;                  // v356: scroll the civ bonus tab
    private final List<Row> rows = new ArrayList<>();
    private Button bonusBtn, treeBtn;

    public CivInfoScreen(Screen parent) {
        super(Component.translatable("gui.aoe2.civinfo.button"));
        this.parent = parent;
    }

    private static String buildingId(AreaKind k) {
        return switch (k) {
            case TOWN_CENTER -> "town_center";
            case BARRACKS -> "barracks";
            case STABLE -> "stable";
            case SIEGE_WORKSHOP -> "siege_workshop";
            case MARKET -> "market";
            case BLACKSMITH -> "blacksmith";
            default -> "university";
        };
    }

    @Override
    protected void init() {
        civ = Civ.byId(viewId != null ? viewId : ClientTech.civ);
        W = Math.min(width - 16, 720);
        H = Math.min(height - 16, 420);
        buildRows();
        layoutCards();
        int left = (width - W) / 2, top = (height - H) / 2;
        bonusBtn = addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.civinfo.tab_bonus"), b -> { treeTab = false; refresh(); })
                .bounds(left + SIDE + 4, top + 28, 90, 16).build());
        treeBtn = addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.civinfo.tab_tree"), b -> { treeTab = true; scroll = 0; refresh(); })
                .bounds(left + SIDE + 98, top + 28, 90, 16).build());
        civButtons.clear();
        int cy = top + 30;
        for (Civ c : Civ.values()) {
            civButtons.add(addRenderableWidget(Button.builder(Component.literal("       ").append(Component.translatable("civ.aoe2." + c.id)), b -> selectCiv(c)).bounds(left + 6, cy, SIDE - 12, 20).build()));
            cy += 22;
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.civinfo.close"), b -> onClose())
                .bounds(left + W - 78, top + 28, 70, 16).build());
        refresh();
    }

    /** v309: view the civ selected on the left bar. */
    private void selectCiv(Civ c) {
        civ = c;
        viewId = civ.id.equals(ClientTech.civ) ? null : civ.id;
        scroll = 0;
        buildRows();
        layoutCards();
        refresh();
    }

    private void refresh() {
        treeTab = true;
        bonusBtn.visible = false;
        bonusBtn.active = false;
        treeBtn.visible = false;
        treeBtn.active = false;
        Civ[] all = Civ.values();
        for (int i = 0; i < civButtons.size(); i++) civButtons.get(i).active = all[i] != civ;
    }

    private boolean has(String id) { return civ == null || civ.has(id); }

    private void buildRows() {
        rows.clear();
        Set<AreaKind> done = new java.util.HashSet<>();
        Building tc = Building.townCenterFor(civ != null ? civ : Civ.byId(ClientTech.civ));
        List<Building> order = new ArrayList<>();
        order.add(tc);
        for (Building b : Building.values()) if (b != tc) order.add(b);
        for (Building bd : order) {                         // v842: every building THIS faction can build (Nether portals, Horde Crypt / Witch Hut / Stronghold...), not a fixed AoE2 list
            AreaKind k = bd.core;
            if (!has(bd.id) || !done.add(k) || !TrainRecipe.usable(k)) continue;
            List<Cell> items = new ArrayList<>();
            Set<String> seen = new LinkedHashSet<>();
            String cid = civ != null ? civ.id : ClientTech.civ;
            for (TrainRecipe r : TrainRecipe.forKind(k)) {
                if (!seen.add(r.id()) || r.id().equals("villager") && k != AreaKind.TOWN_CENTER || TrainRecipe.civBlocked(k, r.id(), cid)) continue;
                if (!has(r.id())) continue;
                items.add(new Cell(r.id(), com.aoe2mod.unit.UnitNames.of(r.id(), cid), true, false));
            }
            for (Tech t : Techs.forBuilding(k)) {         // v747: flat icons only: unit upgrades and techs on one row of cells, no coloured arrows / frames
                if (t.isAge() || !seen.add(t.id()) || !has(t.id())) continue;
                if (t.isUpgrade() && UnitStatsHasIcon(t.to())) items.add(new Cell(t.to(), Component.translatable("entity.aoe2." + t.to()), true, false));
                else items.add(new Cell("tech/" + t.id(), Component.translatable("tech.aoe2." + t.id()), true, false));
            }
            if (!items.isEmpty()) rows.add(new Row(bd.id, items));
        }
    }

    private static boolean UnitStatsHasIcon(String id) { return UnitStats.hasIcon(id); }

    private int listTop() { return (height - H) / 2 + 50; }
    private int listBottom() { return (height - H) / 2 + H - 16; }

    private int cardW() { return (W - SIDE - 16 - (COLS - 1) * 6) / COLS; }
    private int cardCols() { return Math.max(1, (cardW() - 2 * PAD) / (ICON + GAP)); }

    private int cardHeight(Row r, int cols) {
        return 16 + ((r.items.size() + cols - 1) / cols) * (ICON + GAP) + PAD;
    }

    /** Lay building cards into COLS columns (new card into the lowest column), like the tech tree image layout. */
    private void layoutCards() {
        cards.clear();
        int cw = cardW(), cols = cardCols();
        int[] colY = new int[COLS];
        for (Row r : rows) {
            int c = 0;
            for (int k = 1; k < COLS; k++) if (colY[k] < colY[c]) c = k;
            int h = cardHeight(r, cols);
            cards.add(new Card(r, c * (cw + 6), colY[c], cw, h));
            colY[c] += h + 6;
        }
        cardsH = 0;
        for (int y : colY) cardsH = Math.max(cardsH, y);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        int left = (width - W) / 2, top = (height - H) / 2;
        HudSkin.panel(g, left - 2, top - 2, left + W + 2, top + H + 2);           // v637: vanilla-style background
                if (civ == null) {
            g.drawCenteredString(font, Component.translatable("gui.aoe2.civinfo.none"), left + W / 2, top + 12, 0xFFE9C46A);
            super.render(g, mx, my, pt);
            return;
        }
        VanillaIcons.drawCivIcon(g, civ, left + 8, top + 6, 16);
        g.drawString(font, Component.translatable("gui.aoe2.civinfo.title", Component.translatable("civ.aoe2." + civ.id)), left + 30, top + 10, 0xFFE9C46A, true);
        int cl = left + SIDE;                                                       // content origin (right of the civ bar)
        g.fill(left + 4, top + 28, left + SIDE - 2, top + H - 18, 0x66000000);       // civ bar background
        g.fill(cl + 2, top + 48, left + W - 4, top + H - 18, 0x66000000);
        Cell hover = null;
        if (!treeTab) {
            bonusScroll = Math.max(0, Math.min(bonusScroll, bonusMax));
            int y0 = top + 54, y = y0 - bonusScroll;
            g.enableScissor(cl + 2, top + 48, left + W - 4, top + H - 18);
            g.drawString(font, Component.translatable("civ.aoe2." + civ.id + ".role"), cl + 8, y, 0xFFE9C46A, false);
            y += 12;
            g.drawString(font, Component.translatable("gui.aoe2.civ.unique", Component.translatable("civ.aoe2." + civ.id + ".unique")), cl + 8, y, 0xFFB8B8C8, false);
            y += 14;
            for (String line : Component.translatable("civ.aoe2." + civ.id + ".bonuses").getString().split("\n")) {
                for (FormattedCharSequence seq : font.split(Component.literal("• " + line), W - SIDE - 30)) {
                    g.drawString(font, seq, cl + 8, y, 0xFFEFE6D2, false);
                    y += 10;
                }
                y += 2;
            }
            g.disableScissor();
            int viewH = top + H - 18 - (top + 48) - 6;
            bonusMax = Math.max(0, y + bonusScroll - y0 - viewH);
            ScrollTip.bar(g, left + W - 8, top + 50, top + H - 20, bonusScroll, bonusMax, viewH);
        } else {
            int viewH = listBottom() - listTop() - 4;
            int maxScroll = Math.max(0, cardsH - viewH);
            scroll = Math.max(0, Math.min(scroll, maxScroll));
            g.enableScissor(cl + 2, listTop(), left + W - 4, listBottom() - 2);
            int ox = cl + 6, oy = listTop() + 2 - scroll, cols = cardCols();
            for (Card cd : cards) {
                int x = ox + cd.x, y = oy + cd.y;
                if (y + cd.h < listTop() || y > listBottom()) continue;
                g.fill(x, y, x + cd.w, y + cd.h, 0xFF15110D);
                g.renderOutline(x, y, cd.w, cd.h, 0xFF5B4B33);
                HudSkin.slot(g, x + PAD, y + 2, 12, false);
                if (!VanillaIcons.drawBuilding(g, cd.row.building, x + PAD + 2, y + 4, 8))
                    g.blit(new ResourceLocation("aoe2", "textures/gui/building/" + cd.row.building + ".png"), x + PAD + 2, y + 4, 8, 8, 0, 0, 64, 64, 64, 64);
                g.drawString(font, com.aoe2mod.building.BuildingNames.of(cd.row.building, civ != null ? civ.id : ClientTech.civ), x + PAD + 16, y + 5, 0xFFE9C46A, false);
                Cell h2 = drawCells(g, cd.row.items, x + PAD, y + 16, cols, mx, my);
                if (h2 != null) hover = h2;
            }
            g.disableScissor();
            ScrollTip.bar(g, left + W - 8, listTop(), listBottom() - 2, scroll, maxScroll, viewH);
        }
        super.render(g, mx, my, pt);
        Civ[] allCivs = Civ.values();
        for (int i = 0; i < allCivs.length; i++) VanillaIcons.drawCivIcon(g, allCivs[i], left + 10, top + 30 + i * 22 + 2, 16);
        if (hover != null) {
            java.util.List<Component> tip = new ArrayList<>();
            tip.add(hover.name.copy().withStyle(net.minecraft.ChatFormatting.GOLD));
            if (hover.iconId.startsWith("tech/")) {                                     // technology: price + description
                com.aoe2mod.tech.Tech t = Techs.byId(hover.iconId.substring(5));
                if (t != null) {
                    tip.add(Component.literal(TrainScreen.costText(new int[]{t.food(), t.wood(), t.gold(), t.stone()}) + "  -  " + (t.ticks() / 20) + "s").withStyle(net.minecraft.ChatFormatting.GRAY));
                    Component desc = com.aoe2mod.tech.QueueItems.techDesc(t);
                    if (desc != null) tip.add(desc.copy().withStyle(net.minecraft.ChatFormatting.GRAY));
                }
            } else {
                tip.addAll(UnitStats.recipeStats(hover.iconId));                       // health, attack, armour, speed, range...
            }
            ScrollTip.render(g, font, tip, mx, my, width, height);
        }
    }

    /** Draw a row of HUD-style cells (HudSkin.slot frame, icon inset 3/22 like RoN buttons); returns the hovered cell (or null). */
    private Cell drawCells(GuiGraphics g, List<Cell> cells, int x, int y, int cols, int mx, int my) {
        Cell hover = null;
        int in = Math.round(ICON * 3F / 22F);
        for (int i = 0; i < cells.size(); i++) {
            Cell c = cells.get(i);
            int cx = x + (i % cols) * (ICON + GAP), cy = y + (i / cols) * (ICON + GAP);
            boolean hov = mx >= cx && mx < cx + ICON && my >= cy && my < cy + ICON && my >= listTop() && my < listBottom();
            HudSkin.slot(g, cx, cy, ICON, hov);
            UnitStats.drawIcon(g, c.iconId, cx + in, cy + in, ICON - 2 * in);
            if (hov) hover = c;
        }
        return hover;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (ScrollTip.active()) { ScrollTip.scroll(delta); return true; }
        if (treeTab) { scroll -= (int) (delta * 18); return true; }
        bonusScroll = Math.max(0, Math.min(bonusMax, bonusScroll - (int) (delta * 18)));   // v356: long civ bonuses: scrollable
        return true;
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}

package com.aoe2mod.client;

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
 * Thông tin civ của người chơi (nút nhỏ ở góc trên phải màn chỉ huy): tab Bonus (chữ) và tab Tech tree
 * (mỗi công trình một hàng biểu tượng đơn vị + công nghệ; khung xanh = có, đỏ = không có trong cây công nghệ). Chỉ đọc, không gửi gì lên server.
 */
public class CivInfoScreen extends Screen {
    private static final int SIDE = 104;            // v309: thanh chọn civ bên trái như màn hình chọn civ
    private final List<Button> civButtons = new ArrayList<>();
    private static final int ICON = 16, GAP = 2, COLS = 3, PAD = 4;
    private int W = 380, H = 250;          // v292: cỡ bảng theo màn hình (tối đa 720 x 420), cây công nghệ xếp thành thẻ như ảnh tech tree
    private static final AreaKind[] KINDS = {AreaKind.TOWN_CENTER, AreaKind.BARRACKS, AreaKind.ARCHERY_RANGE, AreaKind.STABLE, AreaKind.SIEGE_WORKSHOP,
            AreaKind.CASTLE, AreaKind.MONASTERY, AreaKind.XENON_HOSPITAL, AreaKind.MARKET, AreaKind.BLACKSMITH, AreaKind.UNIVERSITY, AreaKind.DOCK};

    private record Cell(String iconId, Component name, boolean has, boolean unique) {}
    private record Row(String building, List<List<Cell>> lines, List<Cell> techs) {}
    private record Card(Row row, int x, int y, int w, int h) {}
    private final List<Card> cards = new ArrayList<>();
    private int cardsH;

    private static String viewId;                        // v308: civ đang xem (null = civ của mình); giữ khi mở lại bảng
    private final Screen parent;
    private Civ civ;
    private boolean treeTab;
    private int scroll;
    private int bonusScroll, bonusMax;                  // v356: cuộn tab thưởng civ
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
            case ARCHERY_RANGE -> "archery_range";
            case STABLE -> "stable";
            case SIEGE_WORKSHOP -> "siege_workshop";
            case CASTLE -> "castle";
            case MONASTERY -> "monastery";
            case XENON_HOSPITAL -> "xenon_hospital";
            case MARKET -> "market";
            case BLACKSMITH -> "blacksmith";
            case DOCK -> "dock";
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
            civButtons.add(addRenderableWidget(Button.builder(Component.translatable("civ.aoe2." + c.id), b -> selectCiv(c)).bounds(left + 6, cy, SIDE - 12, 20).build()));
            cy += 22;
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.civinfo.close"), b -> onClose())
                .bounds(left + W - 78, top + 28, 70, 16).build());
        refresh();
    }

    /** v309: xem civ được chọn trên thanh bên trái. */
    private void selectCiv(Civ c) {
        civ = c;
        viewId = civ.id.equals(ClientTech.civ) ? null : civ.id;
        scroll = 0;
        buildRows();
        layoutCards();
        refresh();
    }

    private void refresh() {
        bonusBtn.active = treeTab;
        treeBtn.active = !treeTab;
        Civ[] all = Civ.values();
        for (int i = 0; i < civButtons.size(); i++) civButtons.get(i).active = all[i] != civ;
    }

    private boolean has(String id) { return civ == null || civ.has(id); }

    private void buildRows() {
        rows.clear();
        for (AreaKind k : KINDS) {
            if (k == AreaKind.XENON_HOSPITAL && !has("xenon_hospital")) continue;
            List<List<Cell>> lines = new ArrayList<>();
            java.util.Map<String, List<Cell>> tail = new java.util.HashMap<>();      // v303: id đơn vị cuối của mỗi dòng nâng cấp -> dòng đó
            List<Cell> techs = new ArrayList<>();
            Set<String> seen = new LinkedHashSet<>();
            for (TrainRecipe r : TrainRecipe.forKind(k)) {
                if (!seen.add(r.id()) || r.id().equals("villager") && k != AreaKind.TOWN_CENTER || TrainRecipe.civBlocked(k, r.id(), civ != null ? civ.id : ClientTech.civ)) continue;
                if (othersUnique(r.id())) continue;                          // v300: không liệt kê đơn vị unique của civ khác
                List<Cell> ch = new ArrayList<>();
                ch.add(new Cell(r.id(), Component.translatable("entity.aoe2." + r.id()), has(r.id()), unique(r.id())));
                lines.add(ch);
                tail.put(r.id(), ch);
            }
            for (Tech t : Techs.forBuilding(k)) {
                if (t.isAge() || !seen.add(t.id()) || othersUnique(t.id())) continue;   // v300: ẩn tech / nâng cấp unique của civ khác
                if (t.isUpgrade() && UnitStatsHasIcon(t.to())) {
                    List<Cell> ch = tail.remove(t.from());
                    if (ch == null) { ch = new ArrayList<>(); lines.add(ch); }
                    ch.add(new Cell(t.to(), Component.translatable("entity.aoe2." + t.to()), has(t.id()), unique(t.id())));
                    tail.put(t.to(), ch);
                }
                else techs.add(new Cell("tech/" + t.id(), Component.translatable("tech.aoe2." + t.id()), has(t.id()), unique(t.id())));
            }
            if (!lines.isEmpty() || !techs.isEmpty()) rows.add(new Row(buildingId(k), lines, techs));
        }
    }

    private static boolean UnitStatsHasIcon(String id) { return UnitStats.hasIcon(id); }

    private int listTop() { return (height - H) / 2 + 50; }
    private int listBottom() { return (height - H) / 2 + H - 16; }

    /** Mục chỉ civ này có (mọi civ khác đều thiếu): viền vàng + sao như ảnh cây công nghệ. */
    private boolean unique(String id) {
        if (civ == null || !civ.has(id)) return false;
        boolean any = false;
        for (Civ o : Civ.values()) {
            if (o == civ) continue;
            if (o.has(id)) return false;
            any = true;
        }
        return any;
    }

    /** Mục mà civ này thiếu nhưng đúng một civ khác có (unit / tech unique của civ đó): không hiện trong bảng. */
    private boolean othersUnique(String id) {
        if (civ == null || civ.has(id)) return false;
        int n = 0;
        for (Civ o : Civ.values()) if (o != civ && o.has(id)) n++;
        return n == 1;
    }

    private static final int STEP = ICON + GAP + 4;          // một nấc dòng nâng cấp: icon + khoảng trống cho mũi tên chỉ xuống

    /** Chiều cao phần đơn vị: các dòng nâng cấp là cột dọc (thấp nhất ở trên, cao nhất ở dưới), xếp cạnh nhau theo từng dải `cols` cột. */
    private int linesHeight(Row r, int cols) {
        int h = 0;
        for (int i = 0; i < r.lines.size(); i += cols) {
            int mx = 0;
            for (int k = i; k < Math.min(r.lines.size(), i + cols); k++) mx = Math.max(mx, r.lines.get(k).size());
            h += mx * STEP;
        }
        return h;
    }

    private int cardW() { return (W - SIDE - 16 - (COLS - 1) * 6) / COLS; }
    private int cardCols() { return Math.max(1, (cardW() - 2 * PAD) / (ICON + GAP)); }

    private int cardHeight(Row r, int cols) {
        int uh = linesHeight(r, cols);
        int tr = r.techs.isEmpty() ? 0 : (r.techs.size() + cols - 1) / cols;
        return 14 + uh + tr * (ICON + GAP) + (uh > 0 && tr > 0 ? 3 : 0) + PAD;
    }

    /** Xếp các thẻ công trình thành COLS cột (thẻ mới vào cột đang thấp nhất), như bố cục ảnh cây công nghệ. */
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
        g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF1A1208);
        g.fill(left, top, left + W, top + H, 0xFF3B2C1A);
        g.fill(left + 4, top + 4, left + W - 4, top + 24, 0xFF2A1E10);
        if (civ == null) {
            g.drawCenteredString(font, Component.translatable("gui.aoe2.civinfo.none"), left + W / 2, top + 12, 0xFFE9C46A);
            super.render(g, mx, my, pt);
            return;
        }
        g.blit(new ResourceLocation("aoe2", "textures/gui/civ/" + civ.id + ".png"), left + 8, top + 6, 16, 16, 0, 0, 32, 32, 32, 32);
        g.drawString(font, Component.translatable("gui.aoe2.civinfo.title", Component.translatable("civ.aoe2." + civ.id)), left + 30, top + 10, 0xFFE9C46A, true);
        int cl = left + SIDE;                                                       // gốc nội dung (bên phải thanh civ)
        g.fill(left + 4, top + 28, left + SIDE - 2, top + H - 18, 0xFF2A1E10);       // nền thanh civ
        g.fill(cl + 2, top + 48, left + W - 4, top + H - 18, 0xFF2A1E10);
        Cell hover = null;
        if (!treeTab) {
            bonusScroll = Math.max(0, Math.min(bonusScroll, bonusMax));
            int y0 = top + 54, y = y0 - bonusScroll;
            g.enableScissor(cl + 2, top + 48, left + W - 4, top + H - 18);
            g.drawString(font, Component.translatable("civ.aoe2." + civ.id + ".role"), cl + 8, y, 0xFFE9C46A, false);
            y += 12;
            g.drawString(font, Component.translatable("gui.aoe2.civ.unique", Component.translatable("civ.aoe2." + civ.id + ".unique")), cl + 8, y, 0xFFC9B79C, false);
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
                g.fill(x, y, x + cd.w, y + cd.h, 0xFF4A3822);
                g.fill(x + 1, y + 1, x + cd.w - 1, y + cd.h - 1, 0xFF33261A);
                g.blit(new ResourceLocation("aoe2", "textures/gui/building/" + cd.row.building + ".png"), x + PAD, y + 2, 10, 10, 0, 0, 32, 32, 32, 32);
                g.drawString(font, Component.translatable("item.aoe2." + cd.row.building), x + PAD + 13, y + 3, 0xFFE9C46A, false);
                int cy = y + 14;
                Cell h1 = drawLines(g, cd.row, x + PAD, cy, cols, mx, my);
                int uh = linesHeight(cd.row, cols);
                Cell h2 = drawCells(g, cd.row.techs, x + PAD, cy + uh + (uh > 0 ? 3 : 0), cols, mx, my);
                if (h1 != null) hover = h1;
                if (h2 != null) hover = h2;
            }
            g.disableScissor();
            ScrollTip.bar(g, left + W - 8, listTop(), listBottom() - 2, scroll, maxScroll, viewH);
            g.drawString(font, Component.translatable("gui.aoe2.civinfo.legend"), cl + 6, top + H - 13, 0xFFA89880, false);
        }
        super.render(g, mx, my, pt);
        Civ[] allCivs = Civ.values();
        for (int i = 0; i < allCivs.length; i++) g.blit(new ResourceLocation("aoe2", "textures/gui/civ/" + allCivs[i].id + ".png"), left + 10, top + 30 + i * 22 + 2, 16, 16, 0, 0, 32, 32, 32, 32);
        if (hover != null) {
            java.util.List<Component> tip = new ArrayList<>();
            tip.add(hover.name.copy().withStyle(hover.unique ? net.minecraft.ChatFormatting.GOLD : hover.has ? net.minecraft.ChatFormatting.GREEN : net.minecraft.ChatFormatting.RED));
            if (hover.iconId.startsWith("tech/")) {                                     // công nghệ: giá + mô tả
                com.aoe2mod.tech.Tech t = Techs.byId(hover.iconId.substring(5));
                if (t != null) {
                    tip.add(Component.literal(TrainScreen.costText(new int[]{t.food(), t.wood(), t.gold(), t.stone()}) + "  -  " + (t.ticks() / 20) + "s").withStyle(net.minecraft.ChatFormatting.GRAY));
                    Component desc = com.aoe2mod.tech.QueueItems.techDesc(t);
                    if (desc != null) tip.add(desc.copy().withStyle(net.minecraft.ChatFormatting.GRAY));
                }
            } else {
                tip.addAll(UnitStats.recipeStats(hover.iconId));                       // máu, tấn công, giáp, tốc độ, tầm...
            }
            if (!hover.has) tip.add(Component.translatable("gui.aoe2.civ.unavailable").withStyle(net.minecraft.ChatFormatting.RED));
            ScrollTip.render(g, font, tip, mx, my, width, height);
        }
    }

    /** Vẽ các dòng nâng cấp: mỗi dòng một cột, thấp nhất ở trên, mũi tên chỉ xuống tới cấp kế (như bảng công nghệ AoE2). */
    private Cell drawLines(GuiGraphics g, Row r, int x, int y, int cols, int mx, int my) {
        Cell hover = null;
        int by = y;
        for (int i = 0; i < r.lines.size(); i += cols) {
            int maxLen = 0;
            for (int k = i; k < Math.min(r.lines.size(), i + cols); k++) {
                List<Cell> ch = r.lines.get(k);
                maxLen = Math.max(maxLen, ch.size());
                int cx = x + (k - i) * (ICON + GAP);
                for (int j = 0; j < ch.size(); j++) {
                    int cy = by + j * STEP;
                    Cell c = drawCell(g, ch.get(j), cx, cy, mx, my);
                    if (c != null) hover = c;
                    if (j + 1 < ch.size()) {                                          // mũi tên chỉ xuống
                        int ax = cx + ICON / 2, ay = cy + ICON + 1;
                        int col = ch.get(j + 1).has ? 0xFFE9C46A : 0xFF8A6A5A;
                        g.fill(ax, ay, ax + 1, ay + 2, col);
                        g.fill(ax - 2, ay + 2, ax + 3, ay + 3, col);
                        g.fill(ax - 1, ay + 3, ax + 2, ay + 4, col);
                        g.fill(ax, ay + 4, ax + 1, ay + 5, col);
                    }
                }
            }
            by += maxLen * STEP;
        }
        return hover;
    }

    /** Vẽ một ô (viền theo trạng thái, X đỏ nếu thiếu, sao nếu unique); trả ô nếu đang rê chuột vào. */
    private Cell drawCell(GuiGraphics g, Cell c, int cx, int cy, int mx, int my) {
        int frame = c.unique ? 0xFFF2C14E : c.has ? 0xFF3FA84A : 0xFFB03030;
        g.fill(cx - 1, cy - 1, cx + ICON + 1, cy + ICON + 1, frame);
        UnitStats.drawIcon(g, c.iconId, cx, cy, ICON);
        if (!c.has) {
            g.fill(cx, cy, cx + ICON, cy + ICON, 0xAA301010);
            for (int d = 2; d < ICON - 2; d++) {
                g.fill(cx + d, cy + d, cx + d + 1, cy + d + 1, 0xFFE04040);
                g.fill(cx + ICON - 1 - d, cy + d, cx + ICON - d, cy + d + 1, 0xFFE04040);
            }
        }
        if (c.unique) g.drawString(font, "\u2605", cx + ICON - 6, cy - 3, 0xFFF2C14E, true);
        return mx >= cx && mx < cx + ICON && my >= cy && my < cy + ICON && my >= listTop() && my < listBottom() ? c : null;
    }

    /** Vẽ một dãy biểu tượng từ (x, y) xuống nhiều hàng; trả ô đang được rê chuột (hoặc null). */
    private Cell drawCells(GuiGraphics g, List<Cell> cells, int x, int y, int cols, int mx, int my) {
        Cell hover = null;
        for (int i = 0; i < cells.size(); i++) {
            Cell c = cells.get(i);
            int cx = x + (i % cols) * (ICON + GAP), cy = y + (i / cols) * (ICON + GAP);
            int frame = c.unique ? 0xFFF2C14E : c.has ? 0xFF3FA84A : 0xFFB03030;
            g.fill(cx - 1, cy - 1, cx + ICON + 1, cy + ICON + 1, frame);
            UnitStats.drawIcon(g, c.iconId, cx, cy, ICON);
            if (!c.has) {                                                           // thiếu: mờ + dấu X đỏ
                g.fill(cx, cy, cx + ICON, cy + ICON, 0xAA301010);
                for (int d = 2; d < ICON - 2; d++) {
                    g.fill(cx + d, cy + d, cx + d + 1, cy + d + 1, 0xFFE04040);
                    g.fill(cx + ICON - 1 - d, cy + d, cx + ICON - d, cy + d + 1, 0xFFE04040);
                }
            }
            if (c.unique) g.drawString(font, "\u2605", cx + ICON - 6, cy - 3, 0xFFF2C14E, true);   // sao vàng
            if (mx >= cx && mx < cx + ICON && my >= cy && my < cy + ICON && my >= listTop() && my < listBottom()) hover = c;
        }
        return hover;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (ScrollTip.active()) { ScrollTip.scroll(delta); return true; }
        if (treeTab) { scroll -= (int) (delta * 18); return true; }
        bonusScroll = Math.max(0, Math.min(bonusMax, bonusScroll - (int) (delta * 18)));   // v356: thưởng civ dài: cuộn được
        return true;
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}

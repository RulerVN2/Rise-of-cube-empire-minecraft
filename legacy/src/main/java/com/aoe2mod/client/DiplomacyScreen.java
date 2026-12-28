package com.aoe2mod.client;

import com.aoe2mod.diplomacy.Stance;
import com.aoe2mod.network.ModNetwork;
import com.aoe2mod.network.ModNetwork.DipRow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Diplomacy panel: set Ally / Neutral / Enemy per other player, and tribute 100 resources (needs a Market). */
public class DiplomacyScreen extends Screen {
    private static final int W = 316, ROW_H = 54, HEAD = 26;
    private static final net.minecraft.world.item.Item[] RES_ITEM = {Items.WHEAT, Items.OAK_LOG, Items.RAW_GOLD, Items.COBBLESTONE};
    private static final String[] RES_KEY = {"food", "wood", "gold", "stone"};

    private final Screen previous;
    private final List<int[]> iconSpots = new ArrayList<>();     // {x, y, resIndex} to draw the item on the tribute button

    public DiplomacyScreen(Screen previous) {
        super(Component.translatable("gui.aoe2.diplomacy.title"));
        this.previous = previous;
    }

    private int x0() { return (width - W) / 2; }
    private int y0() { return Math.max(4, (height - panelH()) / 2); }
    private int panelH() { return HEAD + Math.max(1, ClientDiplomacy.rows.size()) * ROW_H + 8; }

    /** The server just sent new state. */
    public void refresh() { rebuildWidgets(); }

    @Override
    protected void init() {
        iconSpots.clear();
        int i = 0;
        for (DipRow r : ClientDiplomacy.rows) {
            int y = y0() + HEAD + i * ROW_H;
            for (Stance s : Stance.values()) {
                int bx = x0() + 8 + s.ordinal() * 62;
                Component label = Component.translatable("gui.aoe2.diplomacy.stance." + s.key);
                if (r.mine() == s.ordinal()) label = Component.literal("> ").append(label).append(" <");
                Button b = Button.builder(label, btn -> ModNetwork.CHANNEL.sendToServer(new ModNetwork.DiplomacyAction(1, r.id(), s.ordinal())))
                        .bounds(bx, y + 12, 60, 16).build();
                b.active = r.mine() != s.ordinal();
                addRenderableWidget(b);
            }
            for (int k = 0; k < 4; k++) {
                int bx = x0() + 8 + 74 + k * 22, by = y + 32;
                final int res = k;
                Button b = Button.builder(Component.empty(), btn -> ModNetwork.CHANNEL.sendToServer(new ModNetwork.DiplomacyAction(2, r.id(), res)))
                        .bounds(bx, by, 20, 18).build();
                b.active = ClientDiplomacy.hasMarket && ClientResources.get(k) >= 100;
                Component res0 = Component.translatable("gui.aoe2.res." + RES_KEY[k]);
                b.setTooltip(Tooltip.create(ClientDiplomacy.hasMarket
                        ? Component.translatable("gui.aoe2.diplomacy.tribute_tip", res0, r.name(), 100 * (100 - ClientDiplomacy.tributeFee) / 100)
                        : Component.translatable("gui.aoe2.diplomacy.need_market")));
                addRenderableWidget(b);
                iconSpots.add(new int[]{bx + 2, by + 1, k});
            }
            i++;
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.diplomacy.surrender"), b -> Minecraft.getInstance().setScreen(
                new net.minecraft.client.gui.screens.ConfirmScreen(yes -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (yes && mc.player != null) { mc.player.connection.sendCommand("aoe2 surrender"); mc.setScreen(null); }
                    else mc.setScreen(this);
                }, Component.translatable("gui.aoe2.surrender.confirm_title"), Component.translatable("gui.aoe2.surrender.confirm_text"))))
                .bounds(x0() + W - 142, y0() + 4, 68, 16).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(x0() + W - 68, y0() + 4, 60, 16).build());
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getGameTime() % 40 == 0) {          // refresh players joining/leaving and the other side's relations
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.DiplomacyAction(0, new java.util.UUID(0L, 0L), 0));
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        int x = x0(), y = y0();
        g.fill(x - 1, y - 1, x + W + 1, y + panelH() + 1, 0xFFB08A3C);
        g.fill(x, y, x + W, y + panelH(), 0xF01A1208);
        g.drawString(font, title, x + 8, y + 8, 0xFFE9C46A, false);
        if (ClientDiplomacy.rows.isEmpty()) {
            g.drawString(font, Component.translatable("gui.aoe2.diplomacy.none"), x + 8, y + HEAD + 8, 0xFFC9B79C, false);
        }
        int i = 0;
        for (DipRow r : ClientDiplomacy.rows) {
            int ry = y + HEAD + i * ROW_H;
            g.fill(x + 4, ry - 1, x + W - 4, ry + ROW_H - 4, 0x30FFFFFF);
            Stance theirs = Stance.byOrdinal(r.theirs());
            int col = theirs == Stance.ALLY ? 0xFF7CFC00 : theirs == Stance.ENEMY ? 0xFFFF6060 : 0xFFC9B79C;
            g.drawString(font, r.name(), x + 8, ry + 2, 0xFFFFFFFF, false);
            Component t = Component.translatable("gui.aoe2.diplomacy.theirs", Component.translatable("gui.aoe2.diplomacy.stance." + theirs.key));
            g.drawString(font, t, x + W - 8 - font.width(t), ry + 2, col, false);
            boolean mutual = r.mine() == Stance.ALLY.ordinal() && r.theirs() == Stance.ALLY.ordinal();
            if (mutual) g.drawString(font, Component.translatable("gui.aoe2.diplomacy.allied"), x + 8 + 3 * 62 + 4, ry + 16, 0xFF7CFC00, false);
            g.drawString(font, Component.translatable("gui.aoe2.diplomacy.tribute"), x + 8, ry + 36, ClientDiplomacy.hasMarket ? 0xFFC9B79C : 0xFF806050, false);
            i++;
        }
        super.render(g, mx, my, pt);
        for (int[] s : iconSpots) {
            g.renderItem(new ItemStack(RES_ITEM[s[2]]), s[0], s[1]);
        }
        if (!ClientDiplomacy.hasMarket && !ClientDiplomacy.rows.isEmpty()) {
            g.drawString(font, Component.translatable("gui.aoe2.diplomacy.need_market"), x + 8, y + panelH() - 12, 0xFFFF9060, false);
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (CivKeys.OPEN_DIPLOMACY.matches(key, scan)) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(previous);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

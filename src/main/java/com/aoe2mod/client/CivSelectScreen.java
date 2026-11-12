package com.aoe2mod.client;

import com.aoe2mod.civ.Civ;
import com.aoe2mod.civ.PlayerColor;
import com.aoe2mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/** Bảng chọn nền văn minh: danh sách bên trái, bonus bên phải. */
public class CivSelectScreen extends Screen {
    private static final int W = 340, H = 240, LIST_W = 104;

    private final String currentId;
    private Civ selected;
    private final List<Button> civButtons = new ArrayList<>();
    private Button chooseButton;
    private final int currentColor;
    private int color;

    public CivSelectScreen(String currentId, int color) {
        super(Component.translatable("gui.aoe2.civ.title"));
        this.currentId = currentId;
        this.currentColor = color;
        this.color = color;
        Civ cur = Civ.byId(currentId);
        this.selected = cur != null ? cur : Civ.values()[0];
    }

    @Override
    protected void init() {
        civButtons.clear();
        int left = (width - W) / 2, top = (height - H) / 2;
        int y = top + 30;
        for (Civ civ : Civ.values()) {
            Button b = Button.builder(Component.translatable("civ.aoe2." + civ.id), btn -> {
                selected = civ;
                refresh();
            }).bounds(left + 8, y, LIST_W, 20).build();
            civButtons.add(addRenderableWidget(b));
            y += 22;
        }
        chooseButton = addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.civ.choose"), btn -> {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.SelectCiv(selected.id, color));
            onClose();
        }).bounds(left + W - 118, top + H - 28, 110, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.civ.close"), btn -> onClose())
                .bounds(left + 8, top + H - 28, LIST_W, 20).build());
        refresh();
    }

    private int bonusScroll, bonusMax;                  // v356

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        bonusScroll = Math.max(0, Math.min(bonusMax, bonusScroll - (int) (delta * 18)));
        return true;
    }

    private void refresh() {
        bonusScroll = 0;
        Civ[] all = Civ.values();
        for (int i = 0; i < civButtons.size(); i++) civButtons.get(i).active = all[i] != selected;
        boolean isCurrent = selected.id.equals(currentId) && color == currentColor;
        chooseButton.active = !isCurrent;
        chooseButton.setMessage(Component.translatable(isCurrent ? "gui.aoe2.civ.current" : "gui.aoe2.civ.choose"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int left = (width - W) / 2, top = (height - H) / 2;
        g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF1A1208);          // viền
        g.fill(left, top, left + W, top + H, 0xFF3B2C1A);                           // nền
        g.fill(left + 4, top + 4, left + W - 4, top + 22, 0xFF2A1E10);              // thanh tiêu đề
        g.drawCenteredString(font, title, left + W / 2, top + 9, 0xFFE9C46A);

        int rx = left + LIST_W + 18, ry = top + 30, rw = W - LIST_W - 28;
        g.fill(rx - 4, ry - 4, left + W - 6, top + H - 62, 0xFF2A1E10);             // khung bonus
        g.fill(rx - 4, ry - 4, rx - 1, ry + 14, 0xFF000000 | selected.color);       // dải màu civ
        g.drawString(font, Component.translatable("civ.aoe2." + selected.id), rx + 3, ry, 0xFFFFFFFF, true);
        g.drawString(font, Component.translatable("civ.aoe2." + selected.id + ".role"), rx + 6 + font.width(Component.translatable("civ.aoe2." + selected.id)), ry, 0xFFE9C46A, false);
        g.drawString(font, Component.translatable("gui.aoe2.civ.unique",
                Component.translatable("civ.aoe2." + selected.id + ".unique")), rx, ry + 14, 0xFFC9B79C, false);
        g.drawString(font, Component.translatable("gui.aoe2.civ.bonuses"), rx, ry + 30, 0xFFE9C46A, false);
        bonusScroll = Math.max(0, Math.min(bonusScroll, bonusMax));
        int by0 = ry + 40, by1 = top + H - 64, y = ry + 42 - bonusScroll;                 // v356: danh sách thưởng dài: cắt trong khung + cuộn
        g.enableScissor(rx - 4, by0, left + W - 6, by1);
        for (String line : Component.translatable("civ.aoe2." + selected.id + ".bonuses").getString().split("\n")) {
            List<FormattedCharSequence> wrapped = font.split(Component.literal("• " + line), rw - 8);
            for (FormattedCharSequence seq : wrapped) {
                g.drawString(font, seq, rx, y, 0xFFEFE6D2, false);
                y += 10;
            }
            y += 2;
        }
        g.disableScissor();
        bonusMax = Math.max(0, y + bonusScroll - (ry + 42) - (by1 - by0 - 4));
        ScrollTip.bar(g, left + W - 11, by0, by1, bonusScroll, bonusMax, by1 - by0 - 4);
        g.drawString(font, Component.translatable("gui.aoe2.color"), left + 8, swatchY() + 4, 0xFFE9C46A, false);
        for (int i = 0; i < PlayerColor.values().length; i++) {
            int x = swatchX(i), y2 = swatchY();
            g.fill(x - 1, y2 - 1, x + 17, y2 + 17, i == color ? 0xFFFFFFFF : 0xFF000000);
            g.fill(x, y2, x + 16, y2 + 16, 0xFF000000 | PlayerColor.values()[i].rgb);
        }
        super.render(g, mouseX, mouseY, partialTick);
        Civ[] all = Civ.values();
        for (int i = 0; i < all.length; i++) {
            g.blit(icon(all[i]), left + 10, top + 30 + i * 22 + 2, 16, 16, 0, 0, 32, 32, 32, 32);
        }
        g.blit(icon(selected), rx + rw - 32, ry - 2, 32, 32, 0, 0, 32, 32, 32, 32);
    }

    private static net.minecraft.resources.ResourceLocation icon(Civ civ) {
        return new net.minecraft.resources.ResourceLocation("aoe2", "textures/gui/civ/" + civ.id + ".png");
    }

    private int swatchX(int i) { return (width - W) / 2 + 58 + i * 20; }
    private int swatchY() { return (height - H) / 2 + H - 54; }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && my >= swatchY() - 1 && my < swatchY() + 17) {
            for (int i = 0; i < PlayerColor.values().length; i++) {
                if (mx >= swatchX(i) && mx < swatchX(i) + 16) {
                    color = i;
                    refresh();
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

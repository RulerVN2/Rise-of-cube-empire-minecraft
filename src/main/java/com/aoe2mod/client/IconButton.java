package com.aoe2mod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Nút chỉ có biểu tượng (textures/gui/cmd/<key>.png, 32x32); mô tả hiện khi rê chuột. */
public class IconButton extends Button {
    private final ResourceLocation icon;
    private boolean active2 = true;

    public IconButton(int x, int y, int size, String key, Component title, Component desc, OnPress onPress) {
        super(x, y, size, size, title, onPress, DEFAULT_NARRATION);
        this.icon = new ResourceLocation("aoe2", "textures/gui/cmd/" + key + ".png");
        Component tip = desc == null ? title : Component.empty().append(title.copy().withStyle(net.minecraft.ChatFormatting.GOLD)).append("\n").append(desc.copy().withStyle(net.minecraft.ChatFormatting.GRAY));
        setTooltip(Tooltip.create(tip));
    }

    public static ResourceLocation tex(String key) { return new ResourceLocation("aoe2", "textures/gui/cmd/" + key + ".png"); }

    /** Vẽ biểu tượng 32x32 thu về size x size. */
    public static void draw(GuiGraphics g, String key, int x, int y, int size) {
        g.blit(tex(key), x, y, size, size, 0, 0, 32, 32, 32, 32);
    }

    public void setIconActive(boolean a) { active2 = a; }

    @Override
    public void renderWidget(GuiGraphics g, int mx, int my, float pt) {
        boolean hov = isHoveredOrFocused();
        g.fill(getX(), getY(), getX() + width, getY() + height, hov ? 0xFF5A4424 : 0xFF2A1E10);
        int c = hov ? 0xFFE9C46A : 0xFF4A3820;
        g.fill(getX(), getY(), getX() + width, getY() + 1, c);
        g.fill(getX(), getY() + height - 1, getX() + width, getY() + height, c);
        g.fill(getX(), getY(), getX() + 1, getY() + height, c);
        g.fill(getX() + width - 1, getY(), getX() + width, getY() + height, c);
        int pad = Math.max(1, (width - 16) / 2);
        int sz = Math.min(width, height) - 2 * Math.min(pad, 3);
        draw(g, iconKey(), getX() + (width - sz) / 2, getY() + (height - sz) / 2, sz);
        if (!active2) g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, 0x88000000);
    }

    private String iconKey() { return icon.getPath().substring("textures/gui/cmd/".length(), icon.getPath().length() - 4); }
}

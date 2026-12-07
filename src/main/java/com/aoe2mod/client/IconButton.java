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
    private net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.EMPTY;     // v443: nút dùng vật phẩm Minecraft + tên thay cho biểu tượng vẽ
    private Component label;

    /** v443: nút rộng w x h: vật phẩm Minecraft bên trái, tên đầy đủ bên phải. */
    public IconButton(int x, int y, int w, int h, net.minecraft.world.item.ItemStack stack, Component label, Component title, Component desc, OnPress onPress) {
        this(x, y, h, "build_civ", title, desc, onPress);
        setWidth(w);
        this.stack = stack;
        this.label = label;
    }

    public IconButton(int x, int y, int size, String key, Component title, Component desc, OnPress onPress) {
        super(x, y, size, size, title, onPress, DEFAULT_NARRATION);
        this.icon = new ResourceLocation("aoe2", "textures/gui/cmd/" + key + ".png");
        Component tip = desc == null ? title : Component.empty().append(title.copy().withStyle(net.minecraft.ChatFormatting.GOLD)).append("\n").append(desc.copy().withStyle(net.minecraft.ChatFormatting.GRAY));
        setTooltip(Tooltip.create(tip));
    }

    public static ResourceLocation tex(String key) { return new ResourceLocation("aoe2", "textures/gui/cmd/" + key + ".png"); }

    /** Vẽ biểu tượng 32x32 thu về size x size. */
    public static void draw(GuiGraphics g, String key, int x, int y, int size) {
        if (key.equals("detonate")) {                                        // v659: Detonate dùng vật phẩm vanilla Flint and Steel
            VanillaIcons.item(g, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.FLINT_AND_STEEL), x, y, size, 0.0F);
            return;
        }
        if (key.equals("idle") && VanillaIcons.drawUnit(g, "villager", x, y, size)) return;      // v746: nút Idle dùng mặt Villager của civ đang chơi
        g.blit(tex(key), x, y, size, size, 0, 0, 32, 32, 32, 32);
    }

    private static final ResourceLocation FRAME = new ResourceLocation("aoe2", "textures/gui/hud/frames/icon_frame.png");
    private static final ResourceLocation FRAME_SEL = new ResourceLocation("aoe2", "textures/gui/hud/frames/icon_frame_selected.png");

    /** Khung ô nút RoN: thường 88x88, sáng (96x96, tràn 1 pixel mỗi phía) khi rê chuột hoặc đang chọn. */
    public static void frame(GuiGraphics g, int x, int y, int size, boolean selected) {
        HudSkin.slot(g, x, y, size, selected);
    }

    public void setIconActive(boolean a) { active2 = a; }

    @Override
    public void renderWidget(GuiGraphics g, int mx, int my, float pt) {
        boolean hov = isHoveredOrFocused();
        if (stack.isEmpty()) {                                               // v571: nút chỉ có biểu tượng dùng khung Reign of Nether (GPL-3.0)
            int x = getX(), y = getY(), w = Math.min(width, height);
            HudSkin.slot(g, x, y, w, hov);
            int in = Math.round(w * 3F / 22F);
            draw(g, iconKey(), x + in, y + in, w - 2 * in);
            if (!active2) g.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0x88000000);
            return;
        }
        if (width < 40) HudSkin.slot(g, getX(), getY(), Math.min(width, height), hov); else
        HudSkin.button(g, getX(), getY(), getX() + width, getY() + height, hov, hov && org.lwjgl.glfw.GLFW.glfwGetMouseButton(net.minecraft.client.Minecraft.getInstance().getWindow().getWindow(), 0) == 1);
        if (!stack.isEmpty()) {
            g.pose().pushPose();
            g.pose().translate(width >= 40 ? getX() + 2 : getX() + (width - 14) / 2.0F, width >= 40 ? getY() + 1 : getY() + (height - 14) / 2.0F, 0);
            g.pose().scale(0.875f, 0.875f, 1f);
            g.renderItem(stack, 0, 0);
            g.pose().popPose();
            if (width >= 40) {
                var f = net.minecraft.client.Minecraft.getInstance().font;
                g.drawString(f, f.plainSubstrByWidth(label.getString(), width - 20), getX() + 18, getY() + (height - 8) / 2 + 1, hov ? 0xFFFFE9A8 : 0xFFE9C46A, true);
            }
            if (!active2) g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, 0x88000000);
            return;
        }
        int pad = Math.max(1, (width - 16) / 2);
        int sz = Math.min(width, height) - 2 * Math.min(pad, 3);
        draw(g, iconKey(), getX() + (width - sz) / 2, getY() + (height - sz) / 2, sz);
        if (!active2) g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, 0x88000000);
    }

    private String iconKey() { return icon.getPath().substring("textures/gui/cmd/".length(), icon.getPath().length() - 4); }
}

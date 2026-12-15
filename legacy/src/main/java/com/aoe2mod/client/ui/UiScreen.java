package com.aoe2mod.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Nền chung cho màn hình vẽ bằng sprite: bố cục viết theo toạ độ "canvas" cố định (đơn vị = 1 px ảnh gốc),
 * tự co giãn theo cỡ cửa sổ (bước 0,25 lần pixel thật) và canh giữa. Con trỏ chuột đổi sang toạ độ canvas bằng {@link #nx}/{@link #ny}.
 */
public abstract class UiScreen extends Screen {
    protected float u = 1.0F;
    protected int ox, oy;

    protected UiScreen(Component title) { super(title); }

    protected abstract int cw();
    protected abstract int ch();

    @Override
    protected void init() {
        super.init();
        double gs = minecraft.getWindow().getGuiScale();
        double real = Math.min(width * gs * 0.95D / cw(), height * gs * 0.93D / ch());
        real = Math.max(0.5D, Math.floor(real * 4.0D) / 4.0D);
        u = (float) (real / gs);
        ox = Math.round((width - cw() * u) / 2.0F);
        oy = Math.round((height - ch() * u) / 2.0F);
    }

    protected final int nx(double mx) { return (int) Math.floor((mx - ox) / u); }
    protected final int ny(double my) { return (int) Math.floor((my - oy) / u); }

    protected final void beginCanvas(GuiGraphics g) {
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0.0F);
        g.pose().scale(u, u, 1.0F);
    }

    protected final void endCanvas(GuiGraphics g) { g.pose().popPose(); }

    /** Phủ ảnh nền kín màn hình (cắt phần thừa), canh giữa. */
    protected final void cover(GuiGraphics g, Spr bg) {
        float s = Math.max((float) width / bg.w(), (float) height / bg.h());
        int w = (int) Math.ceil(bg.w() * s), h = (int) Math.ceil(bg.h() * s);
        g.blit(bg.rl(), (width - w) / 2, (height - h) / 2, w, h, 0.0F, 0.0F, bg.w(), bg.h(), bg.w(), bg.h());
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

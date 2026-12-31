package com.solegendary.reignofnether.sandbox;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** ROCE: a choice that turns forwards on a left click and back on a right click */
class TurnButton extends Button {
    private final Runnable back;

    TurnButton(int x, int y, int w, int h, String label, Runnable forward, Runnable back) {
        super(x, y, w, h, Component.literal(label), p -> forward.run(), DEFAULT_NARRATION);
        this.back = back;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 1 && back != null && active && visible && clicked(x, y)) {
            back.run();
            return true;
        }
        return super.mouseClicked(x, y, button);
    }
}

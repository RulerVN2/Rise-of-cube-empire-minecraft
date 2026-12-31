package com.solegendary.reignofnether.sandbox;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/** ROCE: the objectives panel of a running campaign, every objective in full with its heading and state. */
public class ObjectivesScreen extends Screen {
    private static final String KEY = "sandbox.reignofnether.trigger.";
    private static final int WIDTH = 280, HEIGHT = 190, LINE = 11;

    private int left, top, scroll = 0, most = 0;

    public ObjectivesScreen() {
        super(Component.translatable(KEY + "objectives"));
    }

    @Override
    public boolean isPauseScreen() { return false; }        // the match goes on

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(left + WIDTH / 2 - 50, top + HEIGHT - 22, 100, 18).build());
    }

    @Override
    public boolean mouseScrolled(double x, double y, double by) {
        scroll = Math.max(0, Math.min(scroll - (int) Math.signum(by), most));
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(left, top, left + WIDTH, top + HEIGHT, 0xF0101010);
        g.renderOutline(left, top, WIDTH, HEIGHT, 0xFF8B6914);
        g.drawCenteredString(font, title, left + WIDTH / 2, top + 7, 0xFFD83D);
        String time = TriggerClientEvents.countdownLine();
        if (!time.isEmpty()) g.drawCenteredString(font, time, left + WIDTH / 2, top + 19, 0xFFFF55);
        List<FormattedCharSequence> lines = new ArrayList<>();
        for (var o : TriggerClientEvents.objectives()) {
            if (o.header() && !lines.isEmpty()) lines.add(FormattedCharSequence.EMPTY);
            lines.addAll(font.split(TriggerClientEvents.line(o, o.text()), WIDTH - 24));
        }
        int rows = (HEIGHT - 58) / LINE;
        most = Math.max(0, lines.size() - rows);
        scroll = Math.min(scroll, most);
        for (int i = 0; i < rows && scroll + i < lines.size(); i++)
            g.drawString(font, lines.get(scroll + i), left + 12, top + 32 + i * LINE, 0xFFFFFF);
        super.render(g, mouseX, mouseY, partial);
    }
}

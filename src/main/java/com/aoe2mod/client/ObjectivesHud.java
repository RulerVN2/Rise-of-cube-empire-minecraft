package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** HUD "Objectives" của kịch bản (góc trên phải): ➤ đang làm (kèm tiến độ x/y), ✔ xong, ✘ thất bại. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ObjectivesHud {
    private static List<String> texts = new ArrayList<>();
    private static List<int[]> nums = new ArrayList<>();

    private ObjectivesHud() {}

    public static void set(List<String> t, List<int[]> n) { texts = t; nums = n; }

    @SubscribeEvent
    public static void onRegister(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("objectives", (gui, g, partialTick, width, height) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || mc.player == null || mc.options.renderDebug || texts.isEmpty()) return;
            render(g, mc, width);
        });
    }

    private static void render(GuiGraphics g, Minecraft mc, int width) {
        var font = mc.font;
        int w = 168;
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < texts.size(); i++) {
            int[] n = nums.get(i);
            String prog = n[2] > 0 && n[0] == 0 ? " (" + n[1] + "/" + n[2] + ")" : "";
            lines.add(font.plainSubstrByWidth(texts.get(i), w - 26 - font.width(prog)) + prog);
        }
        int h = 18 + lines.size() * 12;
        int x0 = width - w - 6, y0 = 6;
        HudSkin.panel(g, x0, y0, x0 + w, y0 + h);
        g.drawString(font, "Objectives", x0 + 8, y0 + 5, 0xFFE9C46A, true);
        for (int i = 0; i < lines.size(); i++) {
            int[] n = nums.get(i);
            int y = y0 + 18 + i * 12;
            String mark = n[0] == 1 ? "✔" : n[0] == 2 ? "✘" : "•";
            int col = n[0] == 1 ? 0xFF8FB89A : n[0] == 2 ? 0xFFE06C6C : 0xFFFFFFFF;
            g.drawString(font, mark, x0 + 8, y, col, true);
            g.drawString(font, lines.get(i), x0 + 20, y, col, true);
            if (n[0] == 1) g.fill(x0 + 19, y + 4, x0 + 20 + font.width(lines.get(i)) + 1, y + 5, 0xFFC8E6CF);   // hoàn thành: gạch ngang như AoE2
        }
    }
}

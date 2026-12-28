package com.aoe2mod.client;

import com.aoe2mod.economy.FarmPlots;
import com.aoe2mod.economy.Profession;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Villager command panel (Shift + right click): change job or build a farm. */
public class VillagerOrderScreen extends Screen {
    private static final int W = 230, H = 190;

    private final int entityId;
    private int profession;
    private final boolean hasFarm;
    private final List<Button> jobButtons = new ArrayList<>();

    public VillagerOrderScreen(int entityId, int profession, boolean hasFarm) {
        super(Component.translatable("gui.aoe2.villager.title"));
        this.entityId = entityId;
        this.profession = profession;
        this.hasFarm = hasFarm;
    }

    @Override
    protected void init() {
        jobButtons.clear();
        int left = (width - W) / 2, top = (height - H) / 2;
        Profession[] all = Profession.values();
        for (int i = 0; i < all.length; i++) {
            int col = i % 2, row = i / 2;
            final int index = i;
            Button b = Button.builder(Component.translatable("profession.aoe2." + all[i].key()), btn -> {
                profession = index;
                ModNetwork.CHANNEL.sendToServer(new ModNetwork.VillagerOrder(entityId, index));
                refresh();
            }).bounds(left + 10 + col * 106, top + 42 + row * 22, 104, 20).build();
            jobButtons.add(addRenderableWidget(b));
        }
        boolean affordable = ClientResources.get(ResourceType.WOOD.ordinal()) >= FarmPlots.COST_WOOD;
        Button farm = Button.builder(Component.translatable("gui.aoe2.villager.build_farm", FarmPlots.COST_WOOD), btn -> {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.VillagerOrder(entityId, ModNetwork.VillagerOrder.BUILD_FARM));
            onClose();
        }).bounds(left + 10, top + H - 54, W - 20, 22).build();
        farm.active = affordable;
        if (FarmPlots.ENABLED) addRenderableWidget(farm);       // v664: Farm removed
        addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.civ.close"), btn -> onClose())
                .bounds(left + W / 2 - 40, top + H - 26, 80, 20).build());
        refresh();
    }

    private void refresh() {
        for (int i = 0; i < jobButtons.size(); i++) jobButtons.get(i).active = i != profession;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int left = (width - W) / 2, top = (height - H) / 2;
        g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF1A1208);
        g.fill(left, top, left + W, top + H, 0xFF3B2C1A);
        g.fill(left + 4, top + 4, left + W - 4, top + 22, 0xFF2A1E10);
        g.drawCenteredString(font, title, left + W / 2, top + 9, 0xFFE9C46A);
        g.drawString(font, Component.translatable("gui.aoe2.villager.profession"), left + 10, top + 30, 0xFFC9B79C, false);
        g.drawString(font, Component.translatable(hasFarm ? "gui.aoe2.villager.has_farm" : "gui.aoe2.villager.no_farm"),
                left + 10, top + H - 66, 0xFFC9B79C, false);
        super.render(g, mouseX, mouseY, partialTick);
        // price hint when not enough wood
        if (ClientResources.get(ResourceType.WOOD.ordinal()) < FarmPlots.COST_WOOD) {
            g.drawCenteredString(font, Component.translatable("gui.aoe2.villager.need_wood"), left + W / 2, top + H - 42, 0xFFE07060);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

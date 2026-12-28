package com.aoe2mod.client;

import com.aoe2mod.network.ModNetwork;
import com.aoe2mod.unit.UnitCommand;
import com.aoe2mod.unit.UnitStance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Command panel for soldiers (Shift + right click, or V while looking at one): commands, stance, select the group, self destruct. */
public class UnitOrderScreen extends Screen {
    private static final int W = 240, H = 214;

    private final int entityId;
    private final String unitId;
    private int command, stance;
    private final int groupCount;
    private boolean group;
    private boolean confirmDisband;
    private final List<Button> commandButtons = new ArrayList<>();
    private final List<Button> stanceButtons = new ArrayList<>();
    private Button groupButton, disbandButton;

    public UnitOrderScreen(int entityId, String unitId, int command, int stance, int groupCount) {
        super(com.aoe2mod.unit.UnitNames.of(unitId, com.aoe2mod.tech.ClientTech.civ));
        this.entityId = entityId;
        this.unitId = unitId;
        this.command = command;
        this.stance = stance;
        this.groupCount = groupCount;
    }

    private void send(int action) {
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.UnitOrder(entityId, action, group));
    }

    @Override
    protected void init() {
        commandButtons.clear();
        stanceButtons.clear();
        int left = (width - W) / 2, top = (height - H) / 2;
        final boolean creeper = unitId.equals("creeper");
        // select all nearby of the same type
        groupButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
            group = !group;
            confirmDisband = false;
            refresh();
        }).bounds(left + 10, top + 28, W - 20, 20).build());
        // commands
        UnitCommand[] cmds = UnitCommand.values();
        int[] cx = {0, 1, 0, 1};
        for (int i = 0; i < Math.min(cmds.length, 4); i++) {            // IDLE (RTS default) has no button in this panel
            final int index = i;
            Button b = Button.builder(Component.translatable("gui.aoe2.unit.cmd." + cmds[i].key), btn -> {
                command = index;
                send(index);
                if (cmds[index] == UnitCommand.MOVE) onClose();
                else refresh();
            }).bounds(left + 10 + cx[i] * 110, top + 68 + (i / 2) * 22, 110, 20).build();
            b.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("gui.aoe2.unit.cmd." + cmds[i].key + ".tip")));
            commandButtons.add(addRenderableWidget(b));
        }
        // stance
        UnitStance[] st = UnitStance.values();
        for (int i = 0; i < st.length; i++) {
            final int index = i;
            Button b = Button.builder(Component.translatable("gui.aoe2.unit.stance." + st[i].key), btn -> {
                stance = index;
                send(ModNetwork.UnitOrder.STANCE_BASE + index);
                refresh();
            }).bounds(left + 10 + i * 73, top + 134, 73, 20).build();
            b.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("gui.aoe2.unit.stance." + st[i].key + ".tip")));
            stanceButtons.add(addRenderableWidget(b));
        }
        // self destruct (click twice)
        disbandButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
            if (!confirmDisband) {
                confirmDisband = true;
                refresh();
            } else {
                send(ModNetwork.UnitOrder.DISBAND);
                onClose();
            }
        }).bounds(left + 10 + (creeper ? (W - 20) / 2 + 2 : 0), top + H - 54, creeper ? (W - 20) / 2 - 2 : W - 20, 20).build());
        if (creeper) {                                                     // v658: Creeper lights its own fuse
            Button det = Button.builder(Component.translatable("gui.aoe2.panel.detonate").withStyle(net.minecraft.ChatFormatting.RED), b -> {
                send(ModNetwork.UnitOrder.DETONATE);
                onClose();
            }).bounds(left + 10, top + H - 54, (W - 20) / 2 - 2, 20).build();
            det.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("gui.aoe2.panel.detonate.tip")));
            addRenderableWidget(det);
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.civ.close"), b -> onClose())
                .bounds(left + W / 2 - 40, top + H - 28, 80, 20).build());
        refresh();
    }

    private void refresh() {
        Component unitName = com.aoe2mod.unit.UnitNames.of(unitId, com.aoe2mod.tech.ClientTech.civ);
        groupButton.setMessage(Component.translatable(group ? "gui.aoe2.unit.group_on" : "gui.aoe2.unit.group_off",
                unitName, groupCount, (int) ModNetwork.GROUP_RADIUS));
        for (int i = 0; i < commandButtons.size(); i++) commandButtons.get(i).active = i != command || i == UnitCommand.MOVE.ordinal();
        for (int i = 0; i < stanceButtons.size(); i++) stanceButtons.get(i).active = i != stance;
        int n = group ? groupCount : 1;
        disbandButton.setMessage(Component.translatable(confirmDisband ? "gui.aoe2.unit.disband_confirm" : "gui.aoe2.unit.disband", n)
                .withStyle(confirmDisband ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.GOLD));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int left = (width - W) / 2, top = (height - H) / 2;
        g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF1A1208);
        g.fill(left, top, left + W, top + H, 0xFF3B2C1A);
        g.fill(left + 4, top + 4, left + W - 4, top + 22, 0xFF2A1E10);
        g.drawCenteredString(font, title, left + W / 2, top + 9, 0xFFE9C46A);
        g.drawString(font, Component.translatable("gui.aoe2.unit.orders"), left + 10, top + 55, 0xFFC9B79C, false);
        g.drawString(font, Component.translatable("gui.aoe2.unit.stance"), left + 10, top + 121, 0xFFC9B79C, false);
        g.drawString(font, Component.translatable("gui.aoe2.unit.stance." + UnitStance.byOrdinal(stance).key + ".tip"),
                left + 10, top + 158, 0xFF9C8C70, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

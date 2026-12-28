package com.aoe2mod.client;

import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.economy.TrainRecipe;
import com.aoe2mod.network.ModNetwork;
import com.aoe2mod.tech.Age;
import com.aoe2mod.tech.ClientTech;
import com.aoe2mod.tech.QueueItems;
import com.aoe2mod.tech.Tech;
import com.aoe2mod.tech.Techs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** A building's training / research panel (RTS style): soldier buttons, Age up & upgrade buttons, queue, progress bar. */
public class TrainScreen extends Screen {
    private static final int W = 260;

    private final BlockPos pos;
    private final AreaKind kind;
    private final List<TrainRecipe> recipes;
    private List<Tech> techs;
    private int entries;
    private int h;
    private int progress;
    private List<String> queue;
    private BlockPos rally;

    public TrainScreen(BlockPos pos, String kindId, int progress, List<String> queue, BlockPos rally) {
        super(com.aoe2mod.building.BuildingNames.title(kindId, com.aoe2mod.tech.ClientTech.civ));
        AreaKind found = AreaKind.TOWN_CENTER;
        for (AreaKind k : AreaKind.values()) if (k.id.equals(kindId)) found = k;
        this.kind = found;
        this.recipes = TrainRecipe.forKind(found).stream().filter(r -> ClientTech.civHas(r.id()) && (ClientMatch.sandbox() || !TrainRecipe.needsTech(this.kind, r.id(), ClientTech.techs) && !TrainRecipe.needsBuilding(this.kind, r.id(), ClientTech.buildings)) && !TrainRecipe.civBlocked(this.kind, r.id(), ClientTech.civ)).toList();   // hide units the civ lacks
        refreshTechs();
        this.pos = pos;
        this.progress = progress;
        this.queue = new ArrayList<>(queue);
        this.rally = rally;
    }

    private void refreshTechs() {
        this.techs = visibleTechs(kind);
        this.entries = recipes.size() + techs.size();
        this.h = 30 + ((entries + 1) / 2) * 22 + 4 + 24 + OWNED_MAX * 9 + 34 + 24;
    }

    /** AoE2 style: only show each chain's next tech (the next appears when this is done), hide done / civ-lacking ones. */
    /** v308: techs with their own slot (like AoE2): shown at once, greyed until the prerequisite is done (e.g. Chemistry doesn't share a slot with Ballistics). */
    private static final java.util.Set<String> SEPARATE_SLOT = java.util.Set.of("bombard_tower", "multishot");     // v895: greyed with the reason ("needs Quick Charge") instead of fully hidden until the previous tier is done

    static List<Tech> visibleTechs(AreaKind kind) {
        List<Tech> out = new ArrayList<>();
        for (Tech t : Techs.forBuilding(kind)) {
            if (!ClientTech.civHas(t.id())) continue;
            if (t.isAge()) {
                if (t.toAge() != ClientTech.age + 1) continue;           // only show the next Age
            } else {
                if (ClientTech.techs.contains(t.id())) continue;         // researched: hide
                if (t.requires() != null && !ClientTech.techs.contains(t.requires()) && !SEPARATE_SLOT.contains(t.id())) continue;   // previous tier not done: hide (except own slots: greyed with reason)
                if (t.minAge() > ClientTech.age + 1) continue;           // still too far
            }
            out.add(t);
        }
        return out;
    }

    private static final int OWNED_MAX = com.aoe2mod.block.OwnedBlockEntity.MAX_QUEUE;

    public BlockPos pos() { return pos; }

    public void update(int progress, List<String> queue, BlockPos rally) {
        this.progress = progress;
        this.queue = new ArrayList<>(queue);
        this.rally = rally;
        refreshTechs();
        rebuildWidgets();
    }

    static String costText(int[] v) {
        StringBuilder sb = new StringBuilder();
        for (ResourceType t : ResourceType.values()) {
            if (v[t.ordinal()] > 0) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(v[t.ordinal()]).append(' ').append(Component.translatable("gui.aoe2.res." + t.key()).getString());
            }
        }
        return sb.toString();
    }

    static Component ageName(int age) { return Age.nameFor(ClientTech.civ, age); }

    /** Why this item can't be queued (null if it can). Only greys the button; the server still checks. */
    static String lockReason(Tech t) {
        if (!ClientTech.civHas(t.id())) return Component.translatable("gui.aoe2.civ.unavailable").getString();
        if (t.isAge()) {
            if (ClientTech.age >= t.toAge()) return Component.translatable("gui.aoe2.tech.researched").getString();
            if (ClientTech.age < t.toAge() - 1) return Component.translatable("gui.aoe2.tech.need_age", ageName(t.toAge() - 1)).getString();
            if (!Techs.hasBuildings(ClientTech.buildings, t.toAge())) return Component.translatable("gui.aoe2.tech.need_buildings").getString();
            return null;
        }
        if (ClientTech.techs.contains(t.id())) return Component.translatable("gui.aoe2.tech.researched").getString();
        if (ClientTech.age < t.minAge()) return Component.translatable("gui.aoe2.tech.need_age", ageName(t.minAge())).getString();
        if (t.requires() != null && !ClientTech.techs.contains(t.requires())) {
            return Component.translatable("gui.aoe2.tech.need_tech", QueueItems.techName(Techs.byId(t.requires()))).getString();
        }
        return null;
    }

    @Override
    protected void init() {
        int left = (width - W) / 2, top = (height - h) / 2;
        int i = 0;
        for (TrainRecipe r : recipes) {
            String unit = r.id().equals("villager") ? r.id() : Techs.resolve(ClientTech.techs, r.id());
            Button b = Button.builder(com.aoe2mod.unit.UnitNames.of(unit, com.aoe2mod.tech.ClientTech.civ), btn ->
                    ModNetwork.CHANNEL.sendToServer(new ModNetwork.TrainOrder(pos, r.id(), -1)))
                    .bounds(left + 10 + (i % 2) * 120, top + 30 + (i / 2) * 22, 120, 20).build();
            int[] rc = com.aoe2mod.tech.MilTech.shown(r.id(), ClientTech.techs, ClientTech.civ, ClientTech.age);
            if (rc == null) rc = new int[]{r.food(), r.wood(), r.gold(), r.stone(), r.ticks()};
            String tip = costText(new int[]{rc[0], rc[1], rc[2], rc[3]}) + "  -  " + (Math.max(1, rc[4]) / 20) + "s";
            if (!ClientTech.civHas(r.id())) {
                b.active = false;
                tip = Component.translatable("gui.aoe2.civ.unavailable").getString() + "\n" + tip;
            } else if (ClientTech.age < r.minAge()) {
                b.active = false;
                tip = Component.translatable("gui.aoe2.tech.need_age", ageName(r.minAge())).getString() + "\n" + tip;
            }
            b.setTooltip(Tooltip.create(Component.literal(tip)));
            addRenderableWidget(b);
            i++;
        }
        for (Tech t : techs) {
            final String item = Techs.PREFIX + t.id();
            Button b = Button.builder(QueueItems.techName(t), btn ->
                    ModNetwork.CHANNEL.sendToServer(new ModNetwork.TrainOrder(pos, item, -1)))
                    .bounds(left + 10 + (i % 2) * 120, top + 30 + (i / 2) * 22, 120, 20).build();
            int[] tc = com.aoe2mod.tech.MilTech.shown(item, ClientTech.techs, ClientTech.civ, ClientTech.age);
            if (tc == null) tc = new int[]{t.food(), t.wood(), t.gold(), t.stone(), t.ticks()};
            String tip = costText(new int[]{tc[0], tc[1], tc[2], tc[3]}) + "  -  " + (Math.max(1, tc[4]) / 20) + "s";
            Component desc = QueueItems.techDesc(t);
            if (desc != null) tip = desc.getString() + "\n" + tip;
            String lock = lockReason(t);
            if (lock != null) {
                b.active = false;
                tip = lock + "\n" + tip;
            }
            b.setTooltip(Tooltip.create(Component.literal(tip)));
            addRenderableWidget(b);
            i++;
        }
        // queue: each cell is a small button, click to cancel (refund)
        int qTop = top + 30 + ((entries + 1) / 2) * 22 + 4;
        for (int q = 0; q < queue.size(); q++) {
            final int index = q;
            addRenderableWidget(Button.builder(Component.literal("x"), btn ->
                    ModNetwork.CHANNEL.sendToServer(new ModNetwork.TrainOrder(pos, "", index)))
                    .bounds(left + W - 30, qTop + 24 + q * 9, 18, 9).build());
        }
        if (RtsCamera.active && TrainRecipe.trains(kind)) {
            // rally point (waypoint): new soldiers go there, new villagers go work on that resource
            Button setRally = Button.builder(Component.translatable("gui.aoe2.rally.set"), b -> {
                RtsRally.selected = pos;
                RtsRally.armed = true;
                onClose();
            }).bounds(left + 10, top + h - 50, 120, 20).build();
            setRally.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.rally.tip")));
            addRenderableWidget(setRally);
            Button clear = Button.builder(Component.translatable("gui.aoe2.rally.clear"), b ->
                    ModNetwork.CHANNEL.sendToServer(new ModNetwork.SetRally(pos, true, BlockPos.ZERO))).bounds(left + 134, top + h - 50, 116, 20).build();
            clear.active = rally != null;
            addRenderableWidget(clear);
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.civ.close"), b -> onClose())
                .bounds(left + W / 2 - 40, top + h - 26, 80, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int left = (width - W) / 2, top = (height - h) / 2;
        g.fill(left - 2, top - 2, left + W + 2, top + h + 2, 0xFF1A1208);
        g.fill(left, top, left + W, top + h, 0xFF3B2C1A);
        g.fill(left + 4, top + 4, left + W - 4, top + 22, 0xFF2A1E10);
        g.drawCenteredString(font, title, left + W / 2, top + 9, 0xFFE9C46A);
        int qTop = top + 30 + ((entries + 1) / 2) * 22 + 4;
        g.drawString(font, Component.translatable("gui.aoe2.train.queue", queue.size(), OWNED_MAX),
                left + 10, qTop, 0xFFC9B79C, false);
        // progress bar of the head item
        if (!queue.isEmpty()) {
            int[] c = QueueItems.cost(queue.get(0));
            float f = c == null ? 0F : Math.min(1F, progress / (float) c[4]);
            g.fill(left + 10, qTop + 12, left + W - 10, qTop + 20, 0xFF1A1208);
            g.fill(left + 11, qTop + 13, left + 11 + (int) ((W - 22) * f), qTop + 19, 0xFF6BA84A);
        }
        for (int i = 0; i < queue.size(); i++) {
            g.drawString(font, (i + 1) + ". " + QueueItems.name(queue.get(i)).getString(),
                    left + 12, qTop + 24 + i * 9 + 1, i == 0 ? 0xFFFFFFFF : 0xFFC9B79C, false);
        }
        if (queue.isEmpty()) {
            g.drawString(font, Component.translatable("gui.aoe2.train.empty"), left + 12, qTop + 24, 0xFF9C8C70, false);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    /** Closing the panel: if in the RTS camera return to the command screen instead of the normal view. */
    @Override
    public void onClose() {
        net.minecraft.client.Minecraft.getInstance().setScreen(RtsCamera.active ? new CommandScreen() : null);
    }
}

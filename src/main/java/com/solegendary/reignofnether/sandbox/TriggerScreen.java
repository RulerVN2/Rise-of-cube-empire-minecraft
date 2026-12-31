package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement;
import com.solegendary.reignofnether.building.production.ProdDupeRule;
import com.solegendary.reignofnether.building.production.ProductionBuilding;
import com.solegendary.reignofnether.building.production.ProductionItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.stream.IntStream;

/**
 * ROCE: the trigger editor. The list of triggers on the left, the chosen one on the right read as "when this, then that".
 * Choices turn with the left and right mouse buttons; every change is sent to the server at once.
 */
public class TriggerScreen extends Screen {
    private static final String KEY = "sandbox.reignofnether.trigger.";
    private static final int[] SECONDS = { 5, 15, 30, 60, 120, 300, 600 }, RADII = { 4, 8, 12, 20, 32 };
    private static final int[] COUNTS = { 1, 3, 5, 10, 20, 30 }, AMOUNTS = { 100, 300, 500, 1000, 5000 };
    private static final int[] REPEATS = { 0, 15, 30, 60, 90, 120, 300 };
    private static final int ROW = 16, LIST_ROW = 13, LIST_W = 148, LABEL_W = 66, HEIGHT = 236;

    private int left, top, panelWidth, scroll = 0;
    private String typedName = "", typedText = "";
    private EditBox name, text;

    public TriggerScreen() {
        super(Component.translatable(KEY + "editor"));
    }

    @Override
    public boolean isPauseScreen() { return false; }        // in single player the server must keep answering

    private static List<Trigger> list() { return TriggerClientEvents.triggers(); }
    private static int chosen() { return TriggerClientEvents.selected(); }
    private Trigger current() { return chosen() >= 0 && chosen() < list().size() ? list().get(chosen()) : null; }
    private int visibleRows() { return (HEIGHT - 14 - 42) / LIST_ROW; }

    @Override
    protected void init() {
        panelWidth = Math.min(410, width - 4);
        left = (width - panelWidth) / 2;
        top = Math.max(2, (height - HEIGHT) / 2);
        boolean locked = TriggerClientEvents.running();
        int index = chosen();
        if (index >= 0 && index < scroll) scroll = index;
        if (index >= scroll + visibleRows()) scroll = index - visibleRows() + 1;

        int y = top + HEIGHT - 38, w = (LIST_W - 4) / 3;
        small(left + 4, y, w, "+ " + I18n.get(KEY + "new"), !locked && list().size() < TriggerServerEvents.MAX_TRIGGERS, this::create);
        small(left + 4 + w, y, w, I18n.get(KEY + "copy"), !locked && current() != null && list().size() < TriggerServerEvents.MAX_TRIGGERS, this::copy);
        small(left + 4 + 2 * w, y, w, I18n.get(KEY + "delete"), !locked && current() != null, this::delete);
        small(left + 4, y + 18, w, "▲", !locked && index > 0, () -> move(-1));
        small(left + 4 + w, y + 18, w, "▼", !locked && current() != null && index < list().size() - 1, () -> move(1));

        int x = left + LIST_W + 10 + LABEL_W, field = panelWidth - LIST_W - LABEL_W - 16;
        small(x, top + HEIGHT - 20, field / 2 - 2, I18n.get(KEY + (locked ? "stop_short" : "test_short")), locked || ready(), () -> {
            flush();
            TriggerPacket.send(locked ? TriggerPacket.Op.STOP : TriggerPacket.Op.START);
            onClose();
        });
        small(x + field / 2 + 2, top + HEIGHT - 20, field / 2 - 2, I18n.get("gui.done"), true, this::onClose);

        Trigger t = current();
        name = text = null;
        if (t == null) return;
        typedName = t.name();
        typedText = t.text();
        int row = top + 6;

        name = box(x, row, field, typedName, 40, s -> typedName = s, locked);
        name.setHint(Component.translatable(KEY + "unnamed"));
        row = label(row, "name");
        cycle(x, row, field, I18n.get(KEY + (t.enabled() ? "on" : "off")), locked, () -> change(t, d -> d.enabled = !t.enabled()), null);
        row = label(row, "state");
        cycle(x, row, field, t.after() < 0 ? I18n.get(KEY + "after_none") : title(t.after()), locked,
                () -> change(t, d -> d.after = nextAfter(t.after(), 1)), () -> change(t, d -> d.after = nextAfter(t.after(), -1)));
        row = label(row, "wait");

        cycle(x, row, field, I18n.get(KEY + "condition." + lower(t.condition())), locked,
                () -> change(t, d -> d.condition = turn(Trigger.Condition.values(), t.condition(), 1)),
                () -> change(t, d -> d.condition = turn(Trigger.Condition.values(), t.condition(), -1)));
        row = label(row, "if");
        if (t.condition() != Trigger.Condition.LOST) {
            boolean timer = t.condition() == Trigger.Condition.TIMER;
            int[] choices = timer ? SECONDS : RADII;
            cycle(x, row, field, I18n.get(KEY + (timer ? "seconds" : "radius"), t.value()), locked,
                    () -> change(t, d -> d.value = turn(choices, t.value(), 1)), () -> change(t, d -> d.value = turn(choices, t.value(), -1)));
            row = label(row, timer ? "time" : "size");
        }
        if (t.condition().needsArea()) {
            pick(x, row, field, t.area(), locked, TriggerClientEvents.Placing.AREA);
            row = label(row, "area");
        }

        cycle(x, row, field, I18n.get(KEY + "action." + lower(t.action())), locked,
                () -> change(t, d -> d.action = turn(Trigger.Action.values(), t.action(), 1)),
                () -> change(t, d -> d.action = turn(Trigger.Action.values(), t.action(), -1)));
        row = label(row, "do");
        if (t.action().needsPlayer()) {
            cycle(x, row, field, PlayerSlots.roleName(true, t.player()), locked,
                    () -> change(t, d -> d.player = 1 + Math.floorMod(t.player(), PlayerSlots.COUNT - 1)),
                    () -> change(t, d -> d.player = 1 + Math.floorMod(t.player() - 2, PlayerSlots.COUNT - 1)));
            row = label(row, "who");
        }
        if (t.action() == Trigger.Action.TRAIN) {
            var units = trainable(t.player());
            var names = new java.util.ArrayList<>(units.keySet());
            String shown = t.product().isEmpty() ? (names.isEmpty() ? "§c" + I18n.get(KEY + "nothing_to_train") : "§c" + I18n.get(KEY + "choose_unit"))
                    : units.getOrDefault(t.product(), t.product());
            cycle(x, row, field, shown, locked || names.isEmpty(),
                    () -> change(t, d -> d.product = names.get(Math.floorMod(names.indexOf(t.product()) + 1, names.size()))),
                    () -> change(t, d -> d.product = names.get(Math.floorMod(Math.max(0, names.indexOf(t.product())) - 1, names.size()))));
            row = label(row, "unit");
        }
        if (t.action().needsPoint()) {
            cycle(x, row, field, I18n.get("entity.reignofnether." + t.unitName()), locked,
                    () -> change(t, d -> d.unit = Math.floorMod(t.unit() + 1, Trigger.UNITS.length)),
                    () -> change(t, d -> d.unit = Math.floorMod(t.unit() - 1, Trigger.UNITS.length)));
            row = label(row, "unit");
        }
        boolean counted = t.action().needsPoint() || t.action() == Trigger.Action.TRAIN;
        if (counted || t.action() == Trigger.Action.RESOURCES) {
            int[] choices = counted ? COUNTS : AMOUNTS;
            cycle(x, row, field, String.valueOf(t.amount()), locked,
                    () -> change(t, d -> d.amount = turn(choices, t.amount(), 1)), () -> change(t, d -> d.amount = turn(choices, t.amount(), -1)));
            row = label(row, "amount_of");
        }
        if (t.action().needsPoint()) {
            pick(x, row, field, t.point(), locked, TriggerClientEvents.Placing.POINT);
            row = label(row, "from");
        }
        if (t.action() == Trigger.Action.TRAIN) {
            String to = t.point().equals(BlockPos.ZERO) ? I18n.get(KEY + "stay") : t.point().getX() + ", " + t.point().getZ();
            cycle(x, row, field, to, locked, () -> {
                flush();
                TriggerClientEvents.pick(chosen(), TriggerClientEvents.Placing.POINT);
                onClose();
            }, t.point().equals(BlockPos.ZERO) ? null : () -> change(t, d -> d.point = BlockPos.ZERO));
            row = label(row, "to");
        }
        if (t.action() != Trigger.Action.VICTORY && t.action() != Trigger.Action.DEFEAT) {
            cycle(x, row, field, t.repeat() == 0 ? I18n.get(KEY + "once") : I18n.get(KEY + "every", t.repeat()), locked,
                    () -> change(t, d -> d.repeat = turn(REPEATS, t.repeat(), 1)),
                    () -> change(t, d -> d.repeat = turn(REPEATS, t.repeat(), -1)));
            row = label(row, "again");
        }
        text = box(x, row, field, typedText, TriggerServerEvents.MAX_TEXT, s -> typedText = s, locked);
        label(row, "say");
    }

    // ---- widgets ----

    private record Label(int y, String key) {}
    private final java.util.List<Label> labels = new java.util.ArrayList<>();

    private int label(int y, String key) {
        labels.add(new Label(y, key));
        return y + ROW;
    }

    @Override
    protected void rebuildWidgets() {
        labels.clear();
        super.rebuildWidgets();
    }

    private void small(int x, int y, int w, String label, boolean active, Runnable click) {
        Button b = Button.builder(Component.literal(label), p -> click.run()).bounds(x, y, w - 1, 16).build();
        b.active = active;
        addRenderableWidget(b);
    }

    private void cycle(int x, int y, int w, String label, boolean locked, Runnable forward, Runnable back) {
        if (font.width(label) > w - 8)
            label = font.plainSubstrByWidth(label, w - 14) + "…";
        TurnButton c = new TurnButton(x, y, w, 15, label, forward, back);
        c.active = !locked;
        addRenderableWidget(c);
    }

    private void pick(int x, int y, int w, BlockPos at, boolean locked, TriggerClientEvents.Placing what) {
        String label = at.equals(BlockPos.ZERO) ? "§c" + I18n.get(KEY + "pick") : at.getX() + ", " + at.getZ() + "  §7" + I18n.get(KEY + "repick");
        cycle(x, y, w, label, locked, () -> {
            flush();
            TriggerClientEvents.pick(chosen(), what);
            onClose();
        }, null);
    }

    private EditBox box(int x, int y, int w, String value, int max, java.util.function.Consumer<String> typed, boolean locked) {
        EditBox box = new EditBox(font, x + 1, y + 1, w - 2, 13, Component.empty());
        box.setMaxLength(max);
        box.setValue(value);
        box.setResponder(typed);
        box.setEditable(!locked);
        return addRenderableWidget(box);
    }

    // ---- changes ----

    /** the parts of a trigger, to change one of them */
    private static class Draft {
        Trigger.Condition condition; BlockPos area; int value; Trigger.Action action; BlockPos point;
        int unit, amount, after, player, repeat; String text, name, product; boolean enabled;

        Draft(Trigger t) {
            condition = t.condition(); area = t.area(); value = t.value(); action = t.action(); point = t.point();
            unit = t.unit(); amount = t.amount(); after = t.after(); text = t.text(); name = t.name(); enabled = t.enabled();
            player = t.player(); repeat = t.repeat(); product = t.product();
        }

        Trigger build() { return new Trigger(condition, area, value, action, point, unit, amount, after, text, name, enabled, player, repeat, product); }
    }

    private void change(Trigger from, java.util.function.Consumer<Draft> edit) {
        Draft d = new Draft(from);
        d.name = typedName;
        d.text = typedText;
        edit.accept(d);
        if ((d.condition == Trigger.Condition.TIMER) != (from.condition() == Trigger.Condition.TIMER))
            d.value = d.condition == Trigger.Condition.TIMER ? 30 : 8;          // seconds and blocks do not convert
        if ((d.action == Trigger.Action.RESOURCES) != (from.action() == Trigger.Action.RESOURCES))
            d.amount = d.action == Trigger.Action.RESOURCES ? 300 : 5;
        if (d.player != from.player()) d.product = "";          // the other player has other buildings
        TriggerClientEvents.put(chosen(), d.build());
        rebuildWidgets();
    }

    /** what that player's finished buildings can train: item name to the name shown */
    private static java.util.Map<String, String> trainable(int slot) {
        String owner = PlayerSlots.roleName(true, slot);
        var units = new java.util.LinkedHashMap<String, String>();
        for (var b : BuildingClientEvents.getBuildings())
            if (b instanceof ProductionPlacement place && place.ownerName.equals(owner)
                    && place.getBuilding() instanceof ProductionBuilding kind)
                for (ProductionItem item : kind.productions.get())
                    if (item.dupeRule == ProdDupeRule.ALLOW)          // units, not research or upgrades
                        units.put(item.getItemName(), shownName(place, item));
        return units;
    }

    private static String shownName(ProductionPlacement place, ProductionItem item) {
        var button = item.getStartButton(place, null);
        if (button == null || button.tooltipLines == null || button.tooltipLines.isEmpty()) return item.getItemName();
        StringBuilder out = new StringBuilder();
        button.tooltipLines.get(0).accept((i, style, code) -> {
            out.appendCodePoint(code);
            return true;
        });
        return out.toString().isBlank() ? item.getItemName() : out.toString().trim();
    }

    /** sends what was typed, if it differs */
    private void flush() {
        Trigger t = current();
        if (t == null || name == null || TriggerClientEvents.running()) return;
        if (!t.name().equals(typedName) || !t.text().equals(typedText)) {
            Draft d = new Draft(t);
            d.name = typedName;
            d.text = typedText;
            TriggerClientEvents.put(chosen(), d.build());
        }
    }

    private void create() {
        flush();
        TriggerClientEvents.append(new Trigger(Trigger.Condition.TIMER, BlockPos.ZERO, 30, Trigger.Action.MESSAGE, BlockPos.ZERO, 0, 5, -1, ""));
        rebuildWidgets();
    }

    private void copy() {
        flush();
        TriggerClientEvents.append(current());
        rebuildWidgets();
    }

    private void delete() {
        TriggerClientEvents.delete(chosen());
        rebuildWidgets();
    }

    private void move(int by) {
        flush();
        TriggerClientEvents.shift(chosen(), by);
        rebuildWidgets();
    }

    private void select(int index) {
        flush();
        TriggerClientEvents.select(index);
        rebuildWidgets();
    }

    private static int nextAfter(int after, int by) {
        List<Integer> choices = new java.util.ArrayList<>(List.of(-1));
        IntStream.range(0, list().size()).filter(i -> i != chosen() && !waitsFor(i, chosen())).forEach(choices::add);
        return choices.get(Math.floorMod(Math.max(0, choices.indexOf(after)) + by, choices.size()));
    }

    private static boolean waitsFor(int from, int target) {
        for (int i = from, steps = 0; i >= 0 && i < list().size() && steps <= list().size(); i = list().get(i).after(), steps++)
            if (i == target) return true;
        return false;
    }

    private static <T> T turn(T[] all, T now, int by) {
        return all[Math.floorMod(java.util.Arrays.asList(all).indexOf(now) + by, all.length)];
    }

    private static int turn(int[] all, int now, int by) {
        int at = IntStream.range(0, all.length).filter(i -> all[i] == now).findFirst().orElse(0);
        return all[Math.floorMod(at + by, all.length)];
    }

    private static String lower(Enum<?> e) { return e.name().toLowerCase(java.util.Locale.ROOT); }

    private static boolean ready() {
        return list().stream().anyMatch(Trigger::enabled) && list().stream().noneMatch(t -> t.enabled() && t.incomplete());
    }

    static String title(int i) {
        Trigger t = list().get(i);
        String said = !t.name().isEmpty() ? t.name()
                : I18n.get(KEY + "condition." + lower(t.condition())) + " → " + I18n.get(KEY + "action." + lower(t.action()));
        return (i + 1) + ". " + said;
    }

    /** the server's list differs from what is shown */
    void reload() {
        rebuildWidgets();
    }

    // ---- input and drawing ----

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int row = (int) Math.floor((y - top - 14) / LIST_ROW);
        if (x >= left + 4 && x < left + LIST_W && row >= 0 && row < visibleRows() && scroll + row < list().size()) {
            int i = scroll + row;
            if (x < left + 17 && !TriggerClientEvents.running()) {          // the mark switches it on and off
                select(i);
                change(list().get(i), d -> d.enabled = !list().get(i).enabled());
            } else
                select(i);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double by) {
        scroll = Math.max(0, Math.min(scroll - (int) Math.signum(by), Math.max(0, list().size() - visibleRows())));
        return true;
    }

    @Override
    public void removed() {
        flush();
        super.removed();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(left, top, left + panelWidth, top + HEIGHT, 0xF0101010);
        g.fill(left + LIST_W + 2, top + 2, left + LIST_W + 3, top + HEIGHT - 2, 0xFF606060);
        g.drawString(font, title, left + 5, top + 4, 0xFFD83D);
        boolean running = TriggerClientEvents.running();
        for (int row = 0; row < visibleRows() && scroll + row < list().size(); row++) {
            int i = scroll + row, y = top + 14 + row * LIST_ROW;
            Trigger t = list().get(i);
            if (i == chosen()) g.fill(left + 3, y, left + LIST_W, y + LIST_ROW - 1, 0x80FFFFFF);
            String mark = !t.enabled() ? "§8○" : t.incomplete() ? "§c!" : running ? (TriggerClientEvents.fired(i) ? "§a✔" : "§e…") : "§a●";
            g.drawString(font, mark, left + 7, y + 2, 0xFFFFFF);
            g.drawString(font, font.plainSubstrByWidth(title(i), LIST_W - 22), left + 19, y + 2, t.enabled() ? 0xFFFFFF : 0x808080);
        }
        int x = left + LIST_W + 10;
        if (current() == null)
            g.drawString(font, I18n.get(KEY + "empty"), x, top + 12, 0xAAAAAA);
        for (Label label : labels) {
            boolean head = label.key.equals("if") || label.key.equals("do");
            g.drawString(font, I18n.get(KEY + "field." + label.key), x, label.y + 4, head ? 0xFFD83D : 0xC0C0C0);
        }
        super.render(g, mouseX, mouseY, partial);
    }
}

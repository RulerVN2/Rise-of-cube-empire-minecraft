package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.api.ReignOfNetherRegistries;
import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.building.BuildingPlacement;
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
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.IntStream;

/**
 * ROCE: the trigger editor. The list of triggers on the left; on the right the chosen one in three pages: the trigger
 * itself, its conditions ("when") and its effects ("then"). Short choices turn with the two mouse buttons, long ones
 * open a list. Every change is sent to the server at once.
 */
public class TriggerScreen extends Screen {
    private static final String KEY = "sandbox.reignofnether.trigger.";
    private static final int[] SECONDS = { 5, 15, 30, 60, 120, 300, 600 }, RADII = { 4, 8, 12, 20, 32 };
    private static final int[] COUNTS = { 1, 3, 5, 10, 20, 30 }, AMOUNTS = { 100, 300, 500, 1000, 5000 };
    private static final int[] TAKEN = { -1000, -500, -100, 100, 300, 500, 1000, 5000 }, HARM = { 5, 10, 20, 50, 100, 1000 };
    private static final int[] PERCENT = { 10, 25, 50, 75, 90 }, TIMES = { 30, 60, 120, 180, 300, 600 };
    private static final int[] REPEATS = { 0, 15, 30, 60, 90, 120, 300 };
    private static final String[] RESOURCE = { "food", "wood", "ore" }, GIVEN = { "all", "food", "wood", "ore" };
    private static final String[] ORDERS = { "attack", "move", "guard", "patrol", "hunt", "target", "hold", "stop" };
    private static final String[] TASKS = { "attack", "guard", "patrol", "hunt", "target" };     // for new units
    private static final String[] ALLIANCE = { "ally", "enemy" };
    private static final String[] SOUNDS = { "BELL", "BEACON_ACTIVATE", "BEACON_DEACTIVATE", "LEVEL_UP", "ALLY", "ENEMY",
            "DAWN_ROOSTER", "DUSK_WOLF" };
    private static final int ROW = 16, LIST_ROW = 13, LIST_W = 130, LABEL_W = 62, HEIGHT = 236, OPTION = 13;

    private static int tab = 0, condition = 0, effect = 0;     // kept while picking on the map

    private int left, top, panelWidth, scroll = 0;
    private String typedName = "", typedText = "", typedGoal = "", typedBrief = "";
    private EditBox name, text, goal, brief;

    /** a long list to choose from, shown in place of the fields */
    private List<String[]> options = null;       // value, label
    private Consumer<String> chosenOption = null;
    private String optionTitle = "", search = "";
    private int optionScroll = 0;

    public TriggerScreen() {
        super(Component.translatable(KEY + "editor"));
    }

    @Override
    public boolean isPauseScreen() { return false; }        // in single player the server must keep answering

    private static List<Trigger> list() { return TriggerClientEvents.triggers(); }
    private static int chosen() { return TriggerClientEvents.selected(); }
    private Trigger current() { return chosen() >= 0 && chosen() < list().size() ? list().get(chosen()) : null; }
    private int visibleRows() { return (HEIGHT - 14 - 42) / LIST_ROW; }
    private int x() { return left + LIST_W + 10 + LABEL_W; }
    private int fieldWidth() { return panelWidth - LIST_W - LABEL_W - 16; }
    private static boolean locked() { return TriggerClientEvents.running(); }

    @Override
    protected void init() {
        panelWidth = Math.min(420, width - 4);
        left = (width - panelWidth) / 2;
        top = Math.max(2, (height - HEIGHT) / 2);
        boolean locked = locked();
        int index = chosen();
        if (index >= 0 && index < scroll) scroll = index;
        if (index >= scroll + visibleRows()) scroll = index - visibleRows() + 1;

        int y = top + HEIGHT - 38, w = (LIST_W - 4) / 3;
        small(left + 4, y, w, "+ " + I18n.get(KEY + "new"), !locked && list().size() < TriggerServerEvents.MAX_TRIGGERS, this::create);
        small(left + 4 + w, y, w, I18n.get(KEY + "copy"), !locked && current() != null && list().size() < TriggerServerEvents.MAX_TRIGGERS, this::copy);
        small(left + 4 + 2 * w, y, w, I18n.get(KEY + "delete"), !locked && current() != null, this::delete);
        small(left + 4, y + 18, w, "▲", !locked && index > 0, () -> move(-1));
        small(left + 4 + w, y + 18, w, "▼", !locked && current() != null && index < list().size() - 1, () -> move(1));

        int field = fieldWidth();
        small(x(), top + HEIGHT - 20, field / 2 - 2, I18n.get(KEY + (locked ? "stop_short" : "test_short")),
                locked || TriggerServerEvents.ready(list()), () -> {
            flush();
            TriggerPacket.send(locked ? TriggerPacket.Op.STOP : TriggerPacket.Op.START);
            onClose();
        });
        small(x() + field / 2 + 2, top + HEIGHT - 20, field / 2 - 2, I18n.get("gui.done"), true, this::onClose);

        Trigger t = current();
        forgetBoxes();
        if (t == null) {
            options = null;
            return;
        }
        typedName = t.name();
        condition = Math.max(0, Math.min(condition, t.conditions().size() - 1));
        effect = Math.max(0, Math.min(effect, t.effects().size() - 1));
        typedText = t.effects().isEmpty() ? "" : t.effects().get(effect).text();
        typedGoal = t.goal().text();
        typedBrief = t.goal().brief();

        if (options != null) {
            EditBox box = box(left + LIST_W + 10, top + 20, panelWidth - LIST_W - 68, search, 40, s -> {
                search = s;
                optionScroll = 0;
            }, false);
            small(left + panelWidth - 54, top + 20, 50, I18n.get("gui.back"), true, this::closeOptions);
            setInitialFocus(box);
            return;
        }

        int tabW = (panelWidth - LIST_W - 14) / 4;
        for (int i = 0; i < 4; i++) {
            int page = i;
            String label = I18n.get(KEY + "tab" + i) + (i == 1 ? " (" + t.conditions().size() + ")"
                    : i == 2 ? " (" + t.effects().size() + ")" : i == 3 && t.goal().shown() ? " ✔" : "");
            small(left + LIST_W + 10 + i * tabW, top + 4, tabW, label, tab != i, () -> {
                flush();
                tab = page;
                rebuildWidgets();
            });
        }
        if (tab == 0) triggerPage(t);
        else if (tab == 3) goalPage(t);
        else itemsPage(t);
    }

    /** the trigger as the player sees it: an objective, a heading over objectives, or nothing */
    private void goalPage(Trigger t) {
        Trigger.Goal g = t.goal();
        int row = top + 24, field = fieldWidth();
        cycle(x(), row, field, I18n.get(KEY + (g.shown() ? "yes" : "no")),
                () -> save(current().withGoal(shown(current().goal(), !g.shown(), g.header(), g.onScreen()))), null);
        row = label(row, "show");
        if (!g.shown()) return;
        cycle(x(), row, field, I18n.get(KEY + (g.header() ? "heading" : "objective")),
                () -> save(current().withGoal(shown(current().goal(), true, !g.header(), g.onScreen()))), null);
        row = label(row, "kind");
        goal = box(x(), row, field, typedGoal, TriggerServerEvents.MAX_TEXT, s -> typedGoal = s, locked());
        row = label(row, "panel");
        brief = box(x(), row, field, typedBrief, TriggerServerEvents.MAX_TEXT, s -> typedBrief = s, locked());
        brief.setHint(Component.translatable(KEY + "same"));
        row = label(row, "brief");
        cycle(x(), row, field, I18n.get(KEY + (g.onScreen() ? "yes" : "no")),
                () -> save(current().withGoal(shown(current().goal(), true, g.header(), !g.onScreen()))), null);
        label(row, "on_screen");
    }

    private static Trigger.Goal shown(Trigger.Goal g, boolean shown, boolean header, boolean onScreen) {
        return new Trigger.Goal(shown, g.text(), g.brief(), header, onScreen);
    }

    private void triggerPage(Trigger t) {
        int row = top + 24, field = fieldWidth();
        name = box(x(), row, field, typedName, 40, s -> typedName = s, locked());
        name.setHint(Component.translatable(KEY + "unnamed"));
        row = label(row, "name");
        cycle(x(), row, field, I18n.get(KEY + (t.enabled() ? "on" : "off")), () -> save(t.withEnabled(!t.enabled())), null);
        row = label(row, "state");
        cycle(x(), row, field, t.after() < 0 ? I18n.get(KEY + "after_none") : title(t.after()),
                () -> save(t.withAfter(nextAfter(t.after(), 1))), () -> save(t.withAfter(nextAfter(t.after(), -1))));
        row = label(row, "wait");
        cycle(x(), row, field, I18n.get(KEY + (t.any() ? "any" : "all")),
                () -> save(current().withAny(!t.any())), null);
        row = label(row, "need");
        cycle(x(), row, field, t.repeat() == 0 ? I18n.get(KEY + "once") : I18n.get(KEY + "every", t.repeat()),
                () -> save(current().withRepeat(turn(REPEATS, t.repeat(), 1))), () -> save(current().withRepeat(turn(REPEATS, t.repeat(), -1))));
        label(row, "again");
    }

    /** the numbered chips of the conditions or effects, then the fields of the chosen one */
    private void itemsPage(Trigger t) {
        boolean when = tab == 1;
        int size = when ? t.conditions().size() : t.effects().size(), now = when ? condition : effect;
        int cx = left + LIST_W + 10;
        for (int i = 0; i < size; i++) {
            int item = i;
            small(cx + i * 21, top + 23, 21, String.valueOf(i + 1), i != now, () -> {
                flush();
                if (when) condition = item;
                else effect = item;
                rebuildWidgets();
            });
        }
        small(cx + size * 21, top + 23, 21, "+", !locked() && size < Trigger.MAX_ITEMS, () -> addItem(when));
        small(left + panelWidth - 58, top + 23, 54, "− " + I18n.get(KEY + "delete"), !locked() && size > (when || t.goal().shown() ? 0 : 1), () -> removeItem(when));
        if (size == 0) return;
        if (when) conditionFields(t, t.conditions().get(now));
        else effectFields(t, t.effects().get(now));
    }

    private void addItem(boolean when) {
        Trigger t = typed(current());       // what was typed goes with the effect that was shown, in the same change:
        forgetBoxes();                      // two changes in a row and the first answer would pull the choice back
        List<TriggerCondition> conditions = new ArrayList<>(t.conditions());
        List<TriggerEffect> effects = new ArrayList<>(t.effects());
        if (when) {
            conditions.add(TriggerCondition.of(TriggerCondition.Type.TIMER));
            condition = conditions.size() - 1;
        } else {
            effects.add(TriggerEffect.of(TriggerEffect.Type.MESSAGE));
            effect = effects.size() - 1;
        }
        save(t.withItems(conditions, effects));
    }

    private void removeItem(boolean when) {
        Trigger t = current();
        List<TriggerCondition> conditions = new ArrayList<>(t.conditions());
        List<TriggerEffect> effects = new ArrayList<>(t.effects());
        if (when) conditions.remove(condition);
        else effects.remove(effect);
        text = null;                        // what was typed belongs to the effect that goes
        save(t.withItems(conditions, effects));
    }

    // ---- conditions ----

    private void conditionFields(Trigger t, TriggerCondition c) {
        int i = condition, field = fieldWidth();
        Consumer<TriggerCondition> put = next -> save(current().withCondition(i, next));
        int row = top + 42;
        open(row, typeName(c.type()), "if", () -> {
            List<String[]> types = new ArrayList<>();
            for (var type : TriggerCondition.Type.values()) types.add(new String[] { type.name(), typeName(type) });
            return types;
        }, chosen -> {
            var type = TriggerCondition.Type.valueOf(chosen);
            if (type == c.type()) return;
            var next = TriggerCondition.of(type);
            if (type.needsArea() && c.type().needsArea()) next = next.withPos(c.pos()).withValue(c.value());
            put.accept(next.withPlayer(c.player()));
        });
        row += ROW;
        var type = c.type();
        if (type != TriggerCondition.Type.TIMER && type != TriggerCondition.Type.AREA_CLEARED
                && type != TriggerCondition.Type.DESTROYED && type != TriggerCondition.Type.HEALTH_BELOW)
            row = player(row, c.player(), "who", 0, p -> put.accept(
                    type == TriggerCondition.Type.RESEARCHED ? c.withPlayer(p).withDetail("") : c.withPlayer(p)));
        switch (type) {
            case TIMER -> row = number(row, "time", SECONDS, c.value(), I18n.get(KEY + "seconds", c.value()), v -> put.accept(c.withValue(v)));
            case OWN_AT_LEAST, OWN_FEWER -> {
                open(row, ownedName(c.detail()), "what", TriggerScreen::owned, d -> put.accept(c.withDetail(d)));
                row = label(row, "what");
                row = number(row, "amount_of", COUNTS, c.count(), String.valueOf(c.count()), v -> put.accept(c.withCount(v)));
            }
            case UNITS_IN_AREA -> row = number(row, "amount_of", COUNTS, c.count(), String.valueOf(c.count()), v -> put.accept(c.withCount(v)));
            case RESOURCE -> {
                row = word(row, "what", RESOURCE, c.detail(), "resource.", v -> put.accept(c.withDetail(v)));
                row = number(row, "amount_of", AMOUNTS, c.count(), String.valueOf(c.count()), v -> put.accept(c.withCount(v)));
            }
            case RESEARCHED -> {
                var research = research();
                String shown = c.detail().isEmpty() ? "§c" + I18n.get(research.isEmpty() ? KEY + "nothing_to_research" : KEY + "choose")
                        : research.stream().filter(r -> r[0].equals(c.detail())).map(r -> r[1]).findFirst().orElse(c.detail());
                open(row, shown, "what", TriggerScreen::research, d -> put.accept(c.withDetail(d)));
                row = label(row, "what");
            }
            default -> {}
        }
        if (type.needsTarget()) {
            String shown = c.pos().equals(BlockPos.ZERO) ? "§c" + I18n.get(KEY + "pick_target") : targetName(c.pos(), c.detail()) + "  §7" + I18n.get(KEY + "repick");
            onMap(row, shown, TriggerClientEvents.Placing.CONDITION_TARGET, i);
            row = label(row, "target");
            if (type == TriggerCondition.Type.HEALTH_BELOW)
                number(row, "health", PERCENT, c.value(), "< " + c.value() + "%", v -> put.accept(c.withValue(v)));
        }
        if (type.needsArea()) {
            onMap(row, place(c.pos()), TriggerClientEvents.Placing.CONDITION_AREA, i);
            row = label(row, "area");
            number(row, "size", RADII, c.value(), I18n.get(KEY + "radius", c.value()), v -> put.accept(c.withValue(v)));
        }
    }

    // ---- effects ----

    private void effectFields(Trigger t, TriggerEffect e) {
        int i = effect, field = fieldWidth();
        Consumer<TriggerEffect> put = next -> {       // the line as it is now: it may have been typed since this was built
            Trigger now = current();
            save(now.withEffect(i, next.withText(now.effects().get(i).text())));
        };
        var type = e.type();
        int row = top + 42;
        open(row, typeName(type), "do", () -> {
            List<String[]> types = new ArrayList<>();
            for (var each : TriggerEffect.Type.values()) types.add(new String[] { each.name(), typeName(each) });
            return types;
        }, chosen -> {
            var next = TriggerEffect.Type.valueOf(chosen);
            if (next == type) return;
            var made = TriggerEffect.of(next);
            if (next.needsPos() && type.needsPos()) made = made.withPos(e.pos()).withRadius(e.radius());
            put.accept(made);
        });
        row += ROW;

        if (type == TriggerEffect.Type.SPAWN || type == TriggerEffect.Type.TRAIN || type.onArea() || type.onProduction()
                || type == TriggerEffect.Type.RESOURCES || type == TriggerEffect.Type.ALLIANCE)
            row = player(row, e.player(), "who", 0, p -> put.accept(
                    type == TriggerEffect.Type.TRAIN ? e.withPlayer(p).withDetail("") : e.withPlayer(p)));
        switch (type) {
            case SPAWN -> {
                open(row, unitName(e.detail()), "unit", TriggerScreen::units, d -> put.accept(e.withDetail(d)));
                row = label(row, "unit");
                row = number(row, "amount_of", COUNTS, e.amount(), String.valueOf(e.amount()), v -> put.accept(e.withAmount(v)));
                onMap(row, place(e.pos()), TriggerClientEvents.Placing.EFFECT_POS, i);
                row = label(row, "from");
                row = task(row, e, i, put);
            }
            case TRAIN -> {
                var units = trainable(e.player());
                String shown = e.detail().isEmpty() ? "§c" + I18n.get(KEY + (units.isEmpty() ? "nothing_to_train" : "choose_unit"))
                        : units.stream().filter(u -> u[0].equals(e.detail())).map(u -> u[1]).findFirst().orElse(e.detail());
                open(row, shown, "unit", () -> trainable(e.player()), d -> put.accept(e.withDetail(d)));
                row = label(row, "unit");
                row = number(row, "amount_of", COUNTS, e.amount(), String.valueOf(e.amount()), v -> put.accept(e.withAmount(v)));
                row = task(row, e, i, put);
            }
            case LOCK_TRAIN, UNLOCK_TRAIN, LOCK_TECH, UNLOCK_TECH -> {
                boolean units = type.aboutUnits();
                String shown = e.detail().isEmpty() ? "§c" + I18n.get(KEY + "choose")
                        : lockable(units).stream().filter(o -> o[0].equals(e.detail())).map(o -> o[1]).findFirst().orElse(e.detail());
                open(row, shown, units ? "unit" : "tech", () -> lockable(units), d -> put.accept(e.withDetail(d)));
                row = label(row, units ? "unit" : "tech");
            }
            case ORDER -> row = word(row, "order", ORDERS, e.mode(), "order.", v -> put.accept(e.withMode(v)));
            case GIVE -> row = player(row, e.other(), "to_player", -1, p -> put.accept(e.withOther(p)));
            case ALLIANCE -> {
                row = player(row, e.other(), "with", 0, p -> put.accept(e.withOther(p)));
                row = word(row, "what", ALLIANCE, e.detail(), "alliance.", v -> put.accept(e.withDetail(v)));
            }
            case DAMAGE, HEAL -> row = number(row, "amount_of", HARM, e.amount(), String.valueOf(e.amount()), v -> put.accept(e.withAmount(v)));
            case RESOURCES -> {
                row = word(row, "what", GIVEN, e.detail(), "resource.", v -> put.accept(e.withDetail(v)));
                row = number(row, "amount_of", TAKEN, e.amount(), (e.amount() > 0 ? "+" : "") + e.amount(), v -> put.accept(e.withAmount(v)));
            }
            case COUNTDOWN -> row = number(row, "time", TIMES, e.amount(), I18n.get(KEY + "seconds", e.amount()), v -> put.accept(e.withAmount(v)));
            case SOUND -> row = word(row, "sound", SOUNDS, e.detail(), "sound.", v -> put.accept(e.withDetail(v)));
            case CAMERA -> {
                onMap(row, place(e.pos()), TriggerClientEvents.Placing.EFFECT_POS, i);
                row = label(row, "look");
            }
            case ENABLE, DISABLE -> {
                String shown = e.amount() < 0 || e.amount() >= list().size() ? "§c" + I18n.get(KEY + "choose") : title(e.amount());
                open(row, shown, "which", () -> IntStream.range(0, list().size())
                        .mapToObj(n -> new String[] { String.valueOf(n), title(n) }).toList(), d -> put.accept(e.withAmount(Integer.parseInt(d))));
                row = label(row, "which");
            }
            default -> {}
        }
        if (type.onArea()) {
            onMap(row, place(e.pos()), TriggerClientEvents.Placing.EFFECT_POS, i);
            row = label(row, "area");
            row = number(row, "size", RADII, e.radius(), I18n.get(KEY + "radius", e.radius()), v -> put.accept(e.withRadius(v)));
            if (type == TriggerEffect.Type.TELEPORT) {
                onMap(row, place(e.to()), TriggerClientEvents.Placing.EFFECT_TO, i);
                row = label(row, "to");
            } else if (type == TriggerEffect.Type.ORDER)
                row = goal(row, e, i, put);
        }
        if (type != TriggerEffect.Type.SOUND) {
            text = box(x(), row, field, typedText, TriggerServerEvents.MAX_TEXT, s -> typedText = s, locked());
            label(row, type == TriggerEffect.Type.COUNTDOWN ? "caption" : "say");
        }
    }

    /** what new units are to do, and where */
    private int task(int row, TriggerEffect e, int i, Consumer<TriggerEffect> put) {
        row = word(row, "order", TASKS, e.mode(), "order.", v -> put.accept(e.withMode(v)));
        row = goal(row, e, i, put);
        if (e.mode().equals("guard"))
            row = number(row, "size", RADII, e.radius(), I18n.get(KEY + "radius", e.radius()), v -> put.accept(e.withRadius(v)));
        return row;
    }

    /** the field that says where an order leads, or whom it is after */
    private int goal(int row, TriggerEffect e, int i, Consumer<TriggerEffect> put) {
        switch (e.mode()) {
            case "attack", "move" -> {
                // new units may be left at home; an order to march needs somewhere to go
                if (e.type() == TriggerEffect.Type.ORDER) {
                    onMap(row, place(e.to()), TriggerClientEvents.Placing.EFFECT_TO, i);
                    return label(row, "to");
                }
                // a wave of another player's with nowhere to go charges whoever is nearest; trained units wait by their building
                return destination(row, e, i, put, e.type() == TriggerEffect.Type.SPAWN && e.player() > 0 ? "charge" : "stay", "to");
            }
            case "guard" -> {
                return destination(row, e, i, put, "here", "post");
            }
            case "patrol" -> {
                onMap(row, place(e.to()), TriggerClientEvents.Placing.EFFECT_TO, i);
                return label(row, "patrol_to");
            }
            case "hunt" -> {
                return player(row, e.other(), "victim", 0, p -> put.accept(e.withOther(p)));
            }
            case "target" -> {
                String shown = e.to().equals(BlockPos.ZERO) ? "§c" + I18n.get(KEY + "pick_target")
                        : targetName(e.to(), e.aim()) + "  §7" + I18n.get(KEY + "repick");
                onMap(row, shown, TriggerClientEvents.Placing.EFFECT_TARGET, i);
                return label(row, "target");
            }
            default -> {
                return row;
            }
        }
    }

    /** a place that may be left out; a right click forgets it */
    private int destination(int row, TriggerEffect e, int i, Consumer<TriggerEffect> put, String unset, String key) {
        String to = e.to().equals(BlockPos.ZERO) ? I18n.get(KEY + unset) : e.to().getX() + ", " + e.to().getZ();
        cycle(x(), row, fieldWidth(), to, () -> {
            flush();
            TriggerClientEvents.pick(chosen(), TriggerClientEvents.Placing.EFFECT_TO, i);
            onClose();
        }, e.to().equals(BlockPos.ZERO) ? null : () -> put.accept(e.withTo(BlockPos.ZERO)));
        return label(row, key);
    }

    // ---- names and lists ----

    private static String lower(Enum<?> e) { return e.name().toLowerCase(Locale.ROOT); }
    private static String typeName(TriggerCondition.Type type) { return I18n.get(KEY + "condition." + lower(type)); }
    private static String typeName(TriggerEffect.Type type) { return I18n.get(KEY + "action." + lower(type)); }

    private static String unitName(String path) { return I18n.get("entity.reignofnether." + path); }

    private static List<String[]> units() {
        List<String[]> out = new ArrayList<>();
        for (var type : ForgeRegistries.ENTITY_TYPES.getKeys()) {
            if (!type.getNamespace().equals("reignofnether") || !type.getPath().endsWith("_unit")
                    || !I18n.exists("entity.reignofnether." + type.getPath())) continue;
            out.add(new String[] { type.getPath(), unitName(type.getPath()) });
        }
        out.sort(Comparator.comparing(u -> u[1]));
        return out;
    }

    /** what can be counted: all units, all buildings, one kind of unit, or one kind of building standing on the map */
    private static List<String[]> owned() {
        List<String[]> out = new ArrayList<>();
        out.add(new String[] { "units", I18n.get(KEY + "any_unit") });
        out.add(new String[] { "buildings", I18n.get(KEY + "any_building") });
        Map<String, String> kinds = new TreeMap<>();
        for (BuildingPlacement b : BuildingClientEvents.getBuildings()) kinds.put("b:" + b.getBuilding().name, ownedName("b:" + b.getBuilding().name));
        kinds.forEach((value, label) -> out.add(new String[] { value, label }));
        for (String[] unit : units()) out.add(new String[] { "u:entity.reignofnether." + unit[0], unit[1] });
        return out;
    }

    private static String ownedName(String detail) {
        if (detail.equals("units")) return I18n.get(KEY + "any_unit");
        if (detail.equals("buildings")) return I18n.get(KEY + "any_building");
        if (detail.startsWith("u:")) return I18n.get(detail.substring(2));
        for (BuildingPlacement b : BuildingClientEvents.getBuildings())
            if (detail.equals("b:" + b.getBuilding().name)) return buildingName(b);
        return detail.substring(Math.min(2, detail.length()));
    }

    private static String buildingName(BuildingPlacement b) {
        var button = b.getBuilding().getBuildButton(null);
        String said = button == null ? "" : firstLine(button.tooltipLines);
        return said.isEmpty() ? b.getBuilding().name : said;
    }

    /** the building at a place, or the unit with that id */
    private static String targetName(BlockPos at, String unit) {
        if (unit.isEmpty()) {
            for (BuildingPlacement b : BuildingClientEvents.getBuildings())
                if (b.originPos.equals(at)) return buildingName(b);
            return at.getX() + ", " + at.getZ();
        }
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level != null)
            for (var entity : level.entitiesForRendering())
                if (entity.getStringUUID().equals(unit)) return entity.getType().getDescription().getString();
        return I18n.get(KEY + "a_unit") + " " + at.getX() + ", " + at.getZ();
    }

    private static String firstLine(List<net.minecraft.util.FormattedCharSequence> lines) {
        if (lines == null || lines.isEmpty()) return "";
        StringBuilder out = new StringBuilder();
        lines.get(0).accept((i, style, code) -> {
            out.appendCodePoint(code);
            return true;
        });
        return out.toString().trim();
    }

    /** what that player's finished buildings can train: item name and the name shown */
    private static List<String[]> trainable(int slot) {
        return items(PlayerSlots.roleName(true, slot), true);
    }

    /** every upgrade the buildings on the map offer: registry id and the name shown */
    private static List<String[]> research() {
        return items(null, false);
    }

    /** everything of a kind that can be taken from a player, whether or not its building stands yet */
    private static List<String[]> lockable(boolean units) {
        List<String[]> out = new ArrayList<>();
        var items = ProductionLocks.catalogue(units);
        Map<String, Integer> named = new java.util.HashMap<>();
        items.forEach((id, item) -> named.merge(productionName(id, item), 1, Integer::sum));
        items.forEach((id, item) -> {
            String name = productionName(id, item);
            out.add(new String[] { id, named.get(name) > 1 ? name + " (" + factionOf(item) + ")" : name });
        });
        out.sort(Comparator.comparing(o -> o[1]));
        out.add(0, new String[] { ProductionLocks.ALL, I18n.get(KEY + (units ? "all_units" : "all_tech")) });
        return out;
    }

    /** two factions may call a thing the same: the faction of the first building that offers it tells them apart */
    private static String factionOf(ProductionItem item) {
        for (var building : ReignOfNetherRegistries.BUILDING)
            if (building instanceof ProductionBuilding kind && kind.productions.get().contains(item))
                return I18n.get("sandbox.reignofnether.picker.faction."          // Ancient buildings carry no faction of their own
                        + (com.solegendary.reignofnether.building.Buildings.ancientFaction().contains(building) ? "ancient" : building.getFaction().key.getPath()));
        return "";
    }

    private static String productionName(String id, ProductionItem item) {
        try {
            var button = item.getStartButton(null, null);
            String said = button == null ? "" : firstLine(button.tooltipLines);
            if (!said.isEmpty()) return said;
        } catch (RuntimeException needsABuilding) {
            // fall through to the item's own name
        }
        return item.getItemName().isEmpty() ? id : item.getItemName();
    }

    private static List<String[]> items(String owner, boolean units) {
        var found = new LinkedHashMap<String, String>();
        for (var b : BuildingClientEvents.getBuildings())
            if (b instanceof ProductionPlacement place && (owner == null || place.ownerName.equals(owner))
                    && place.getBuilding() instanceof ProductionBuilding kind)
                for (ProductionItem item : kind.productions.get()) {
                    if ((item.dupeRule == ProdDupeRule.ALLOW) != units) continue;
                    var key = units ? null : ReignOfNetherRegistries.PRODUCTION_ITEM.getKey(item);
                    if (!units && key == null) continue;
                    var button = item.getStartButton(place, null);
                    String said = button == null ? "" : firstLine(button.tooltipLines);
                    found.put(units ? item.getItemName() : key.toString(), said.isEmpty() ? item.getItemName() : said);
                }
        return found.entrySet().stream().map(e -> new String[] { e.getKey(), e.getValue() }).toList();
    }

    // ---- widgets ----

    private record Label(int y, String key) {}
    private final List<Label> labels = new ArrayList<>();

    private int label(int y, String key) {
        labels.add(new Label(y, key));
        return y + ROW;
    }

    @Override
    protected void rebuildWidgets() {
        labels.clear();
        super.rebuildWidgets();
    }

    private String fit(String said, int room) {
        return font.width(said) <= room ? said : font.plainSubstrByWidth(said, room - 6) + "…";
    }

    private void small(int x, int y, int w, String label, boolean active, Runnable click) {
        Button b = Button.builder(Component.literal(fit(label, w - 4)), p -> click.run()).bounds(x, y, w - 1, 16).build();
        b.active = active;
        addRenderableWidget(b);
    }

    private void cycle(int x, int y, int w, String label, Runnable forward, Runnable back) {
        TurnButton c = new TurnButton(x, y, w, 15, fit(label, w - 8), forward, back);
        c.active = !locked();
        addRenderableWidget(c);
    }

    /** a field that opens a list */
    private void open(int row, String shown, String key, java.util.function.Supplier<List<String[]>> from, Consumer<String> then) {
        if (key.equals("if") || key.equals("do")) labels.add(new Label(row, key));
        cycle(x(), row, fieldWidth(), shown + " ▾", () -> {
            flush();
            options = from.get();
            chosenOption = then;
            optionTitle = I18n.get(KEY + "field." + key);
            search = "";
            optionScroll = 0;
            rebuildWidgets();
        }, null);
    }

    private void closeOptions() {
        options = null;
        rebuildWidgets();
    }

    private int player(int row, int slot, String key, int lowest, Consumer<Integer> put) {
        int count = PlayerSlots.COUNT - lowest;
        String shown = slot < 0 ? I18n.get("sandbox.reignofnether.player.neutral_name") : PlayerSlots.roleName(true, slot);
        cycle(x(), row, fieldWidth(), shown, () -> put.accept(lowest + Math.floorMod(slot - lowest + 1, count)),
                () -> put.accept(lowest + Math.floorMod(slot - lowest - 1, count)));
        return label(row, key);
    }

    private int number(int row, String key, int[] choices, int now, String shown, Consumer<Integer> put) {
        cycle(x(), row, fieldWidth(), shown, () -> put.accept(turn(choices, now, 1)), () -> put.accept(turn(choices, now, -1)));
        return label(row, key);
    }

    private int word(int row, String key, String[] choices, String now, String lang, Consumer<String> put) {
        int at = Math.max(0, Arrays.asList(choices).indexOf(now));
        cycle(x(), row, fieldWidth(), I18n.get(KEY + lang + now.toLowerCase(Locale.ROOT)),
                () -> put.accept(choices[Math.floorMod(at + 1, choices.length)]),
                () -> put.accept(choices[Math.floorMod(at - 1, choices.length)]));
        return label(row, key);
    }

    private static String place(BlockPos at) {
        return at.equals(BlockPos.ZERO) ? "§c" + I18n.get(KEY + "pick") : at.getX() + ", " + at.getZ() + "  §7" + I18n.get(KEY + "repick");
    }

    private void onMap(int row, String shown, TriggerClientEvents.Placing what, int item) {
        cycle(x(), row, fieldWidth(), shown, () -> {
            flush();
            TriggerClientEvents.pick(chosen(), what, item);
            onClose();
        }, null);
    }

    private EditBox box(int x, int y, int w, String value, int max, Consumer<String> typed, boolean locked) {
        EditBox box = new EditBox(font, x + 1, y + 1, w - 2, 13, Component.empty());
        box.setMaxLength(max);
        box.setValue(value);
        box.setResponder(typed);
        box.setEditable(!locked);
        return addRenderableWidget(box);
    }

    // ---- changes ----

    private void forgetBoxes() { name = text = goal = brief = null; }

    /** sends a changed trigger, keeping what is being typed */
    private void save(Trigger next) {
        Trigger typed = typed(next);
        TriggerClientEvents.put(chosen(), typed);
        rebuildWidgets();
    }

    private Trigger typed(Trigger t) {
        if (name != null && !t.name().equals(typedName)) t = t.withName(typedName);
        if (goal != null) {
            Trigger.Goal g = t.goal();
            t = t.withGoal(new Trigger.Goal(g.shown(), typedGoal, typedBrief, g.header(), g.onScreen()));
        }
        if (text != null && effect < t.effects().size() && !t.effects().get(effect).text().equals(typedText))
            t = t.withEffect(effect, t.effects().get(effect).withText(typedText));
        return t;
    }

    /** sends what was typed, if it differs */
    private void flush() {
        Trigger t = current();
        if (t == null || locked()) return;
        Trigger next = typed(t);
        if (!next.equals(t)) TriggerClientEvents.put(chosen(), next);
    }

    private void create() {
        flush();
        options = null;
        forgetBoxes();
        tab = 0;
        condition = effect = 0;
        TriggerClientEvents.append(Trigger.blank());
        rebuildWidgets();
    }

    private void copy() {
        flush();
        TriggerClientEvents.append(current());
        rebuildWidgets();
    }

    private void delete() {
        options = null;
        forgetBoxes();
        TriggerClientEvents.delete(chosen());
        rebuildWidgets();
    }

    private void move(int by) {
        flush();
        forgetBoxes();
        TriggerClientEvents.shift(chosen(), by);
        rebuildWidgets();
    }

    private void select(int index) {
        flush();
        options = null;
        forgetBoxes();
        condition = effect = 0;
        TriggerClientEvents.select(index);
        rebuildWidgets();
    }

    private static int nextAfter(int after, int by) {
        List<Integer> choices = new ArrayList<>(List.of(-1));
        IntStream.range(0, list().size()).filter(i -> i != chosen() && !waitsFor(i, chosen())).forEach(choices::add);
        return choices.get(Math.floorMod(Math.max(0, choices.indexOf(after)) + by, choices.size()));
    }

    private static boolean waitsFor(int from, int target) {
        for (int i = from, steps = 0; i >= 0 && i < list().size() && steps <= list().size(); i = list().get(i).after(), steps++)
            if (i == target) return true;
        return false;
    }

    private static int turn(int[] all, int now, int by) {
        int at = IntStream.range(0, all.length).filter(i -> all[i] == now).findFirst().orElse(0);
        return all[Math.floorMod(at + by, all.length)];
    }

    static String title(int i) {
        Trigger t = list().get(i);
        String said = t.name();
        if (said.isEmpty() && t.goal().shown() && !t.goal().onHud().isEmpty()) said = "★ " + t.goal().onHud();
        if (said.isEmpty()) {
            said = t.conditions().isEmpty() ? I18n.get(KEY + "at_once") : typeName(t.conditions().get(0).type()) + more(t.conditions().size());
            said += " → " + (t.effects().isEmpty() ? "?" : typeName(t.effects().get(0).type()) + more(t.effects().size()));
        }
        return (i + 1) + ". " + said;
    }

    private static String more(int size) { return size > 1 ? " +" + (size - 1) : ""; }

    /** the server's list differs from what is shown */
    void reload() {
        rebuildWidgets();
    }

    // ---- input and drawing ----

    private List<String[]> matching() {
        String wanted = search.toLowerCase(Locale.ROOT);
        return options.stream().filter(o -> o[1].toLowerCase(Locale.ROOT).contains(wanted)).toList();
    }

    private int optionRows() { return (HEIGHT - 40 - 24) / OPTION; }

    private int optionWidth() { return (panelWidth - LIST_W - 14) / 2; }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int row = (int) Math.floor((y - top - 14) / LIST_ROW);
        if (x >= left + 4 && x < left + LIST_W && row >= 0 && row < visibleRows() && scroll + row < list().size()) {
            int i = scroll + row;
            if (x < left + 17 && !locked()) {          // the mark switches it on and off
                select(i);
                save(list().get(i).withEnabled(!list().get(i).enabled()));
            } else
                select(i);
            return true;
        }
        if (options != null && button == 0 && x >= left + LIST_W + 10 && y >= top + 40 && y < top + 40 + optionRows() * OPTION) {
            var shown = matching();
            int at = (optionScroll + (int) ((y - top - 40) / OPTION)) * 2 + (x >= left + LIST_W + 10 + optionWidth() ? 1 : 0);
            if (at >= 0 && at < shown.size()) {
                Consumer<String> then = chosenOption;
                options = null;
                forgetBoxes();                      // the boxes are not on screen: nothing typed to keep
                then.accept(shown.get(at)[0]);
                rebuildWidgets();
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double by) {
        if (options != null && x >= left + LIST_W) {
            int rows = (matching().size() + 1) / 2;
            optionScroll = Math.max(0, Math.min(optionScroll - (int) Math.signum(by), Math.max(0, rows - optionRows())));
        } else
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
        boolean running = locked();
        for (int row = 0; row < visibleRows() && scroll + row < list().size(); row++) {
            int i = scroll + row, y = top + 14 + row * LIST_ROW;
            Trigger t = list().get(i);
            if (i == chosen()) g.fill(left + 3, y, left + LIST_W, y + LIST_ROW - 1, 0x80FFFFFF);
            String mark = !t.enabled() ? "§8○" : t.heading() ? "§6★" : t.incomplete() ? "§c!" : running ? (TriggerClientEvents.fired(i) ? "§a✔" : "§e…") : "§a●";
            g.drawString(font, mark, left + 7, y + 2, 0xFFFFFF);
            g.drawString(font, font.plainSubstrByWidth(title(i), LIST_W - 22), left + 19, y + 2, t.enabled() ? 0xFFFFFF : 0x808080);
        }
        int x = left + LIST_W + 10;
        if (current() == null)
            g.drawString(font, I18n.get(KEY + "empty"), x, top + 12, 0xAAAAAA);
        else if (options != null) {
            g.drawString(font, optionTitle, x, top + 8, 0xFFD83D);
            var shown = matching();
            int w = optionWidth();
            for (int n = optionScroll * 2; n < shown.size() && n < (optionScroll + optionRows()) * 2; n++) {
                int ox = x + (n % 2) * w, oy = top + 40 + (n / 2 - optionScroll) * OPTION;
                boolean over = mouseX >= ox && mouseX < ox + w && mouseY >= oy && mouseY < oy + OPTION;
                g.fill(ox, oy, ox + w - 2, oy + OPTION - 1, over ? 0x80FFFFFF : 0x40808080);
                g.drawString(font, fit(shown.get(n)[1], w - 6), ox + 3, oy + 2, 0xFFFFFF);
            }
            if (shown.isEmpty()) g.drawString(font, I18n.get(KEY + "none_found"), x, top + 42, 0xAAAAAA);
        } else {
            for (Label label : labels) {
                boolean head = label.key.equals("if") || label.key.equals("do");
                g.drawString(font, I18n.get(KEY + "field." + label.key), x, label.y + 4, head ? 0xFFD83D : 0xC0C0C0);
            }
            if (tab == 1 && current().conditions().isEmpty())
                g.drawString(font, I18n.get(KEY + "at_once"), x, top + 46, 0xAAAAAA);
            if (tab == 0) {                                  // the whole trigger in words
                Trigger t = current();
                int y = top + 112;
                for (int i = 0; i < t.conditions().size() && y < top + HEIGHT - 34; i++, y += 10) {
                    var c = t.conditions().get(i);
                    String word = i == 0 ? I18n.get(KEY + "field.if") : I18n.get(KEY + (t.any() ? "or" : "and"));
                    g.drawString(font, fit((c.incomplete() ? "§c" : "§7") + word + ": " + typeName(c.type()), panelWidth - LIST_W - 14), x, y, 0xFFFFFF);
                }
                for (int i = 0; i < t.effects().size() && y < top + HEIGHT - 34; i++, y += 10) {
                    var e = t.effects().get(i);
                    g.drawString(font, fit((e.incomplete() ? "§c" : "§b") + (i + 1) + ". " + typeName(e.type()), panelWidth - LIST_W - 14), x, y, 0xFFFFFF);
                }
            }
        }
        super.render(g, mouseX, mouseY, partial);
    }
}

package com.solegendary.reignofnether.sandbox;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * ROCE: one campaign trigger, "when the conditions hold, do the effects in order".
 *
 * @param after  index of an earlier trigger that must have fired first, or -1
 * @param repeat once fired, do the effects again every so many seconds, or 0 for once
 * @param any    one condition is enough; otherwise all of them have to hold at the same moment
 * @param conditions none at all means "at once"
 */
public record Trigger(String name, boolean enabled, int after, int repeat, boolean any,
                      List<TriggerCondition> conditions, List<TriggerEffect> effects, Goal goal) {
    public static final int MAX_ITEMS = 8;

    /**
     * Shows the trigger to the player as an objective, as Age of Empires II does: listed while the trigger is switched on,
     * ticked off when it fires.
     *
     * @param text     the line in the objectives panel
     * @param brief    the shorter line kept on screen; the panel's line when empty
     * @param header   a heading over the objectives that follow: never ticked off
     * @param onScreen also listed on screen, not only in the panel
     */
    public record Goal(boolean shown, String text, String brief, boolean header, boolean onScreen) {
        public static final Goal NONE = new Goal(false, "", "", false, true);

        public String onPanel() { return text.isEmpty() ? brief : text; }
        public String onHud() { return brief.isEmpty() ? text : brief; }
    }

    public Trigger(String name, boolean enabled, int after, int repeat, boolean any, List<TriggerCondition> conditions,
                   List<TriggerEffect> effects) {
        this(name, enabled, after, repeat, any, conditions, effects, Goal.NONE);
    }

    public Trigger {
        conditions = List.copyOf(conditions);
        effects = List.copyOf(effects);
    }

    public static Trigger blank() {
        return new Trigger("", true, -1, 0, false, List.of(TriggerCondition.of(TriggerCondition.Type.TIMER)),
                List.of(TriggerEffect.of(TriggerEffect.Type.MESSAGE)));
    }

    public Trigger withName(String called) { return new Trigger(called, enabled, after, repeat, any, conditions, effects, goal); }

    public Trigger withAfter(int earlier) { return new Trigger(name, enabled, earlier, repeat, any, conditions, effects, goal); }

    public Trigger withEnabled(boolean on) { return new Trigger(name, on, after, repeat, any, conditions, effects, goal); }

    public Trigger withRepeat(int seconds) { return new Trigger(name, enabled, after, seconds, any, conditions, effects, goal); }

    public Trigger withAny(boolean one) { return new Trigger(name, enabled, after, repeat, one, conditions, effects, goal); }

    public Trigger withItems(List<TriggerCondition> when, List<TriggerEffect> then) {
        return new Trigger(name, enabled, after, repeat, any, when, then, goal);
    }

    public Trigger withGoal(Goal shown) { return new Trigger(name, enabled, after, repeat, any, conditions, effects, shown); }

    public Trigger withEffects(UnaryOperator<TriggerEffect> change) {
        return withItems(conditions, effects.stream().map(change).toList());
    }

    /** a heading among the objectives: nothing happens when its turn comes */
    public boolean heading() { return goal.shown() && goal.header(); }

    public Trigger withCondition(int i, TriggerCondition c) {
        List<TriggerCondition> list = new ArrayList<>(conditions);
        list.set(i, c);
        return withItems(list, effects);
    }

    public Trigger withEffect(int i, TriggerEffect e) {
        List<TriggerEffect> list = new ArrayList<>(effects);
        list.set(i, e);
        return withItems(conditions, list);
    }

    /** the first message it shows */
    public String text() { return effects.isEmpty() ? "" : effects.get(0).text(); }

    public Trigger withText(String message) {
        List<TriggerEffect> list = new ArrayList<>(effects);
        if (!list.isEmpty()) list.set(0, list.get(0).withText(message));
        return withItems(conditions, list);
    }

    public boolean incomplete() {
        return effects.isEmpty() && !goal.shown() || goal.shown() && goal.onPanel().isEmpty() || conditions.stream().anyMatch(TriggerCondition::incomplete)
                || effects.stream().anyMatch(TriggerEffect::incomplete);
    }

    Trigger clean(int earlier) {
        return new Trigger(clip(name), enabled, earlier, Math.max(0, Math.min(repeat, 3600)), any,
                conditions.stream().limit(MAX_ITEMS).map(TriggerCondition::clean).toList(),
                effects.stream().limit(MAX_ITEMS).map(TriggerEffect::clean).toList(),
                new Goal(goal.shown(), clip(goal.text()), clip(goal.brief()), goal.header(), goal.onScreen()));
    }

    static String clip(String s) {
        return s.length() > TriggerServerEvents.MAX_TEXT ? s.substring(0, TriggerServerEvents.MAX_TEXT) : s;
    }

    static <E extends Enum<E>> E named(Class<E> kind, String name, E otherwise) {
        for (E e : kind.getEnumConstants())
            if (e.name().equals(name)) return e;
        return otherwise;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("name", name);
        tag.putBoolean("enabled", enabled);
        tag.putInt("after", after);
        tag.putInt("repeat", repeat);
        tag.putBoolean("any", any);
        ListTag when = new ListTag(), then = new ListTag();
        conditions.forEach(c -> when.add(c.save()));
        effects.forEach(e -> then.add(e.save()));
        tag.put("conditions", when);
        tag.put("effects", then);
        if (goal.shown()) {
            CompoundTag shown = new CompoundTag();
            shown.putString("text", goal.text());
            shown.putString("brief", goal.brief());
            shown.putBoolean("header", goal.header());
            shown.putBoolean("onScreen", goal.onScreen());
            tag.put("goal", shown);
        }
        return tag;
    }

    public static Trigger load(CompoundTag tag) {
        if (!tag.contains("effects")) return old(tag);
        List<TriggerCondition> when = new ArrayList<>();
        List<TriggerEffect> then = new ArrayList<>();
        for (Tag t : tag.getList("conditions", Tag.TAG_COMPOUND)) when.add(TriggerCondition.load((CompoundTag) t));
        for (Tag t : tag.getList("effects", Tag.TAG_COMPOUND)) then.add(TriggerEffect.load((CompoundTag) t));
        CompoundTag shown = tag.getCompound("goal");
        Goal goal = tag.contains("goal") ? new Goal(true, shown.getString("text"), shown.getString("brief"),
                shown.getBoolean("header"), shown.getBoolean("onScreen")) : Goal.NONE;
        return new Trigger(tag.getString("name"), tag.getBoolean("enabled"), tag.getInt("after"), tag.getInt("repeat"),
                tag.getBoolean("any"), when, then, goal);
    }

    public void write(FriendlyByteBuf buf) { buf.writeNbt(save()); }

    public static Trigger read(FriendlyByteBuf buf) { return load(buf.readNbt()); }

    // ---- the first trigger format: one condition, one action ----

    public enum Condition { TIMER, ENTER, CLEARED, LOST }

    public enum Action { MESSAGE, ATTACK_WAVE, REINFORCE, RESOURCES, VICTORY, DEFEAT, TRAIN }

    public static final String[] OLD_UNITS = { "vindicator_unit", "pillager_unit", "militia_unit", "zombie_unit", "skeleton_unit",
            "brute_unit", "ravager_unit" };

    /** a one-condition, one-action trigger, as the first editor made them */
    public static Trigger simple(Condition condition, BlockPos area, int value, Action action, BlockPos point, int unit,
                                 int amount, int after, String text) {
        return simple(condition, area, value, action, point, unit, amount, after, text, "", true, 1, 0, "");
    }

    public static Trigger simple(Condition condition, BlockPos area, int value, Action action, BlockPos point, int unit, int amount,
                                 int after, String text, String name, boolean enabled) {
        return simple(condition, area, value, action, point, unit, amount, after, text, name, enabled, 1, 0, "");
    }

    public static Trigger simple(Condition condition, BlockPos area, int value, Action action, BlockPos point, int unit, int amount,
                                 int after, String text, String name, boolean enabled, int player, int repeat, String product) {
        TriggerCondition when = switch (condition) {
            case TIMER -> new TriggerCondition(TriggerCondition.Type.TIMER, BlockPos.ZERO, value, 1, 0, "");
            case ENTER -> new TriggerCondition(TriggerCondition.Type.UNITS_IN_AREA, area, value, 1, 0, "");
            case CLEARED -> new TriggerCondition(TriggerCondition.Type.AREA_CLEARED, area, value, 1, 0, "");
            case LOST -> new TriggerCondition(TriggerCondition.Type.ALL_LOST, BlockPos.ZERO, value, 1, 0, "");
        };
        String kind = OLD_UNITS[Math.floorMod(unit, OLD_UNITS.length)];
        TriggerEffect.Type type = switch (action) {
            case ATTACK_WAVE, REINFORCE -> TriggerEffect.Type.SPAWN;
            case RESOURCES -> TriggerEffect.Type.RESOURCES;
            case TRAIN -> TriggerEffect.Type.TRAIN;
            case MESSAGE -> TriggerEffect.Type.MESSAGE;
            case VICTORY -> TriggerEffect.Type.VICTORY;
            case DEFEAT -> TriggerEffect.Type.DEFEAT;
        };
        int who = action == Action.ATTACK_WAVE || action == Action.TRAIN ? player : 0;
        String detail = type == TriggerEffect.Type.SPAWN ? kind : action == Action.TRAIN ? product
                : action == Action.RESOURCES ? "all" : "";
        // an attack that waited for a place used to march on it
        BlockPos from = action == Action.TRAIN ? BlockPos.ZERO : point;
        BlockPos to = action == Action.TRAIN ? point
                : action == Action.ATTACK_WAVE && condition != Condition.TIMER && condition != Condition.LOST ? area : BlockPos.ZERO;
        return new Trigger(name, enabled, after, repeat, false, List.of(when),
                List.of(new TriggerEffect(type, from, to, 8, amount, who, 0, detail, text)));
    }

    private static Trigger old(CompoundTag tag) {
        Condition condition = Condition.values()[Math.floorMod(tag.getInt("condition"), Condition.values().length)];
        Action action = Action.values()[Math.floorMod(tag.getInt("action"), Action.values().length)];
        return simple(condition, BlockPos.of(tag.getLong("area")), tag.getInt("value"), action, BlockPos.of(tag.getLong("point")),
                tag.getInt("unit"), tag.getInt("amount"), tag.getInt("after"), tag.getString("text"), tag.getString("name"),
                !tag.contains("enabled") || tag.getBoolean("enabled"), tag.contains("player") ? tag.getInt("player") : 1,
                tag.getInt("repeat"), tag.getString("product"));
    }
}

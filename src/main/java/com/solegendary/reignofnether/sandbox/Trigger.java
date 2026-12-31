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
                      List<TriggerCondition> conditions, List<TriggerEffect> effects) {
    public static final int MAX_ITEMS = 8;

    public Trigger {
        conditions = List.copyOf(conditions);
        effects = List.copyOf(effects);
    }

    public static Trigger blank() {
        return new Trigger("", true, -1, 0, false, List.of(TriggerCondition.of(TriggerCondition.Type.TIMER)),
                List.of(TriggerEffect.of(TriggerEffect.Type.MESSAGE)));
    }

    public Trigger withAfter(int earlier) { return new Trigger(name, enabled, earlier, repeat, any, conditions, effects); }

    public Trigger withEnabled(boolean on) { return new Trigger(name, on, after, repeat, any, conditions, effects); }

    public Trigger withEffects(UnaryOperator<TriggerEffect> change) {
        return new Trigger(name, enabled, after, repeat, any, conditions, effects.stream().map(change).toList());
    }

    public Trigger withCondition(int i, TriggerCondition c) {
        List<TriggerCondition> list = new ArrayList<>(conditions);
        list.set(i, c);
        return new Trigger(name, enabled, after, repeat, any, list, effects);
    }

    public Trigger withEffect(int i, TriggerEffect e) {
        List<TriggerEffect> list = new ArrayList<>(effects);
        list.set(i, e);
        return new Trigger(name, enabled, after, repeat, any, conditions, list);
    }

    /** the first message it shows */
    public String text() { return effects.isEmpty() ? "" : effects.get(0).text(); }

    public Trigger withText(String message) {
        List<TriggerEffect> list = new ArrayList<>(effects);
        if (!list.isEmpty()) list.set(0, list.get(0).withText(message));
        return new Trigger(name, enabled, after, repeat, any, conditions, list);
    }

    public boolean incomplete() {
        return effects.isEmpty() || conditions.stream().anyMatch(TriggerCondition::incomplete)
                || effects.stream().anyMatch(TriggerEffect::incomplete);
    }

    Trigger clean(int earlier) {
        return new Trigger(clip(name), enabled, earlier, Math.max(0, Math.min(repeat, 3600)), any,
                conditions.stream().limit(MAX_ITEMS).map(TriggerCondition::clean).toList(),
                effects.stream().limit(MAX_ITEMS).map(TriggerEffect::clean).toList());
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
        return tag;
    }

    public static Trigger load(CompoundTag tag) {
        if (!tag.contains("effects")) return old(tag);
        List<TriggerCondition> when = new ArrayList<>();
        List<TriggerEffect> then = new ArrayList<>();
        for (Tag t : tag.getList("conditions", Tag.TAG_COMPOUND)) when.add(TriggerCondition.load((CompoundTag) t));
        for (Tag t : tag.getList("effects", Tag.TAG_COMPOUND)) then.add(TriggerEffect.load((CompoundTag) t));
        return new Trigger(tag.getString("name"), tag.getBoolean("enabled"), tag.getInt("after"), tag.getInt("repeat"),
                tag.getBoolean("any"), when, then);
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

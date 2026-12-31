package com.solegendary.reignofnether.sandbox;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

/**
 * ROCE: one campaign trigger, "when the condition holds, do the action".
 *
 * @param area   centre of the area of an area condition
 * @param value  seconds for a timer, radius for an area condition
 * @param point  where an action's units appear
 * @param amount number of units, or of each resource
 * @param after  index of an earlier trigger that must have fired first, or -1
 * @param text   the author's own message, or empty for the default one
 * @param name   what the author calls it, or empty
 * @param enabled a switched off trigger never fires
 * @param player  the other player (PlayerSlots 1 to 7) an attack wave or a training order is for
 * @param repeat  once fired, do it again every so many seconds, or 0 for once
 * @param product what a training order trains, by the name of its production item
 */
public record Trigger(Condition condition, BlockPos area, int value, Action action, BlockPos point, int unit, int amount,
                      int after, String text, String name, boolean enabled, int player, int repeat, String product) {
    public Trigger(Condition condition, BlockPos area, int value, Action action, BlockPos point, int unit, int amount,
                   int after, String text) {
        this(condition, area, value, action, point, unit, amount, after, text, "", true, 1, 0, "");
    }

    public enum Condition {
        TIMER, ENTER, CLEARED, LOST;
        public boolean needsArea() { return this == ENTER || this == CLEARED; }
    }

    public enum Action {
        MESSAGE, ATTACK_WAVE, REINFORCE, RESOURCES, VICTORY, DEFEAT, TRAIN;
        public boolean needsPoint() { return this == ATTACK_WAVE || this == REINFORCE; }
        public boolean needsPlayer() { return this == ATTACK_WAVE || this == TRAIN; }
    }

    public Trigger(Condition condition, BlockPos area, int value, Action action, BlockPos point, int unit, int amount,
                   int after, String text, String name, boolean enabled) {
        this(condition, area, value, action, point, unit, amount, after, text, name, enabled, 1, 0, "");
    }

    /** the units a trigger can bring */
    public static final String[] UNITS = { "vindicator_unit", "pillager_unit", "militia_unit", "zombie_unit", "skeleton_unit",
            "brute_unit", "ravager_unit" };

    public String unitName() { return UNITS[Math.floorMod(unit, UNITS.length)]; }

    public Trigger withText(String message) {
        return new Trigger(condition, area, value, action, point, unit, amount, after, message, name, enabled, player, repeat, product);
    }

    public Trigger withAfter(int earlier) {
        return new Trigger(condition, area, value, action, point, unit, amount, earlier, text, name, enabled, player, repeat, product);
    }

    /** a place it needs has not been picked on the map yet */
    public boolean incomplete() {
        return condition.needsArea() && area.equals(BlockPos.ZERO) || action.needsPoint() && point.equals(BlockPos.ZERO)
                || action == Action.TRAIN && product.isEmpty();
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("condition", condition.ordinal());
        tag.putLong("area", area.asLong());
        tag.putInt("value", value);
        tag.putInt("action", action.ordinal());
        tag.putLong("point", point.asLong());
        tag.putInt("unit", unit);
        tag.putInt("amount", amount);
        tag.putInt("after", after);
        tag.putString("text", text);
        tag.putString("name", name);
        tag.putBoolean("enabled", enabled);
        tag.putInt("player", player);
        tag.putInt("repeat", repeat);
        tag.putString("product", product);
        return tag;
    }

    public static Trigger load(CompoundTag tag) {
        return new Trigger(Condition.values()[tag.getInt("condition")], BlockPos.of(tag.getLong("area")), tag.getInt("value"),
                Action.values()[tag.getInt("action")], BlockPos.of(tag.getLong("point")), tag.getInt("unit"), tag.getInt("amount"),
                tag.getInt("after"), tag.getString("text"), tag.getString("name"),
                !tag.contains("enabled") || tag.getBoolean("enabled"),
                tag.contains("player") ? tag.getInt("player") : 1, tag.getInt("repeat"), tag.getString("product"));
    }

    public void write(FriendlyByteBuf buf) { buf.writeNbt(save()); }

    public static Trigger read(FriendlyByteBuf buf) { return load(buf.readNbt()); }
}

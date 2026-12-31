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
 */
public record Trigger(Condition condition, BlockPos area, int value, Action action, BlockPos point, int unit, int amount,
                      int after, String text) {
    public enum Condition {
        TIMER, ENTER, CLEARED, LOST;
        public boolean needsArea() { return this == ENTER || this == CLEARED; }
    }

    public enum Action {
        MESSAGE, ATTACK_WAVE, REINFORCE, RESOURCES, VICTORY, DEFEAT;
        public boolean needsPoint() { return this == ATTACK_WAVE || this == REINFORCE; }
    }

    /** the units a trigger can bring */
    public static final String[] UNITS = { "vindicator_unit", "pillager_unit", "militia_unit", "zombie_unit", "skeleton_unit",
            "brute_unit", "ravager_unit" };

    public String unitName() { return UNITS[Math.floorMod(unit, UNITS.length)]; }

    public Trigger withText(String message) {
        return new Trigger(condition, area, value, action, point, unit, amount, after, message);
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
        return tag;
    }

    public static Trigger load(CompoundTag tag) {
        return new Trigger(Condition.values()[tag.getInt("condition")], BlockPos.of(tag.getLong("area")), tag.getInt("value"),
                Action.values()[tag.getInt("action")], BlockPos.of(tag.getLong("point")), tag.getInt("unit"), tag.getInt("amount"),
                tag.getInt("after"), tag.getString("text"));
    }

    public void write(FriendlyByteBuf buf) { buf.writeNbt(save()); }

    public static Trigger read(FriendlyByteBuf buf) { return load(buf.readNbt()); }
}

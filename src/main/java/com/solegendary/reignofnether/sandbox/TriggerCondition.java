package com.solegendary.reignofnether.sandbox;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * ROCE: one "when" of a campaign trigger.
 *
 * @param pos    centre of an area, or the chosen building
 * @param value  seconds of a timer, radius of an area, or a health percentage
 * @param count  how many, or how much of a resource
 * @param player PlayerSlots 0 to 7
 * @param detail what is counted, the resource, the research, or the id of the chosen unit
 */
public record TriggerCondition(Type type, BlockPos pos, int value, int count, int player, String detail) {
    public enum Type {
        TIMER, UNITS_IN_AREA, AREA_CLEARED, ALL_LOST, OWN_AT_LEAST, OWN_FEWER, DESTROYED, HEALTH_BELOW, CAPTURED, RESOURCE, RESEARCHED;

        public boolean needsArea() { return this == UNITS_IN_AREA || this == AREA_CLEARED; }
        /** one particular building or unit, picked on the map */
        public boolean needsTarget() { return this == DESTROYED || this == HEALTH_BELOW || this == CAPTURED; }
    }

    public static TriggerCondition of(Type type) {
        int value = type == Type.TIMER ? 30 : type == Type.HEALTH_BELOW ? 50 : 8;
        int count = type == Type.RESOURCE ? 500 : 1;
        String detail = type == Type.OWN_AT_LEAST || type == Type.OWN_FEWER ? "units" : type == Type.RESOURCE ? "wood" : "";
        return new TriggerCondition(type, BlockPos.ZERO, value, count, 0, detail);
    }

    TriggerCondition withPos(BlockPos p) { return new TriggerCondition(type, p, value, count, player, detail); }
    TriggerCondition withValue(int v) { return new TriggerCondition(type, pos, v, count, player, detail); }
    TriggerCondition withCount(int v) { return new TriggerCondition(type, pos, value, v, player, detail); }
    TriggerCondition withPlayer(int v) { return new TriggerCondition(type, pos, value, count, v, detail); }
    TriggerCondition withDetail(String d) { return new TriggerCondition(type, pos, value, count, player, d); }

    /** a place or a choice is still missing */
    public boolean incomplete() {
        return type.needsArea() && pos.equals(BlockPos.ZERO)
                || type.needsTarget() && pos.equals(BlockPos.ZERO) && detail.isEmpty()
                || type == Type.RESEARCHED && detail.isEmpty();
    }

    TriggerCondition clean() {
        return new TriggerCondition(type, pos, Math.max(1, Math.min(value, 3600)), Math.max(1, Math.min(count, 100_000)),
                Math.max(0, Math.min(player, PlayerSlots.COUNT - 1)), Trigger.clip(detail));
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("type", type.name());
        tag.putLong("pos", pos.asLong());
        tag.putInt("value", value);
        tag.putInt("count", count);
        tag.putInt("player", player);
        tag.putString("detail", detail);
        return tag;
    }

    static TriggerCondition load(CompoundTag tag) {
        Type type = Trigger.named(Type.class, tag.getString("type"), Type.TIMER);
        return new TriggerCondition(type, BlockPos.of(tag.getLong("pos")), tag.getInt("value"), tag.getInt("count"),
                tag.getInt("player"), tag.getString("detail"));
    }
}

package com.solegendary.reignofnether.sandbox;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * ROCE: one "then" of a campaign trigger.
 *
 * @param pos    centre of the area acted on, where units appear, or where the camera looks
 * @param to     where units march or are moved, or zero
 * @param radius of the area
 * @param amount number of units, of resources, of damage, seconds of a countdown, the objective or trigger number
 * @param player PlayerSlots 0 to 7: whom it is about
 * @param other  the second player of an alliance or a hand-over (-1 neutral)
 * @param detail unit, order, resource, sound or state
 */
public record TriggerEffect(Type type, BlockPos pos, BlockPos to, int radius, int amount, int player, int other,
                            String detail, String text) {
    public enum Type {
        MESSAGE, OBJECTIVE, SPAWN, TRAIN, ORDER, GIVE, DAMAGE, HEAL, REMOVE, TELEPORT, RESOURCES, ALLIANCE, CAMERA, SOUND,
        COUNTDOWN, ENABLE, DISABLE, VICTORY, DEFEAT;

        /** acts on a player's things inside a circle */
        public boolean onArea() { return this == ORDER || this == GIVE || this == DAMAGE || this == HEAL || this == REMOVE || this == TELEPORT; }
        public boolean needsPos() { return onArea() || this == SPAWN || this == CAMERA; }
        public boolean needsTo() { return this == TELEPORT; }
        public boolean aboutTrigger() { return this == ENABLE || this == DISABLE; }
    }

    public static TriggerEffect of(Type type) {
        int amount = switch (type) {
            case RESOURCES -> 300;
            case DAMAGE, HEAL -> 20;
            case COUNTDOWN -> 60;
            case OBJECTIVE -> 1;
            case ENABLE, DISABLE -> -1;
            default -> 5;
        };
        String detail = switch (type) {
            case SPAWN -> "vindicator_unit";
            case ORDER -> "attack";
            case RESOURCES -> "all";
            case SOUND -> "BELL";
            case OBJECTIVE -> "new";
            case ALLIANCE -> "ally";
            default -> "";
        };
        int player = type == Type.SPAWN || type == Type.TRAIN || type == Type.ALLIANCE ? 1 : 0;
        return new TriggerEffect(type, BlockPos.ZERO, BlockPos.ZERO, 8, amount, player, type == Type.ALLIANCE ? 2 : 0, detail, "");
    }

    TriggerEffect withPos(BlockPos p) { return new TriggerEffect(type, p, to, radius, amount, player, other, detail, text); }
    TriggerEffect withTo(BlockPos p) { return new TriggerEffect(type, pos, p, radius, amount, player, other, detail, text); }
    TriggerEffect withRadius(int v) { return new TriggerEffect(type, pos, to, v, amount, player, other, detail, text); }
    TriggerEffect withPlayer(int v) { return new TriggerEffect(type, pos, to, radius, amount, v, other, detail, text); }
    TriggerEffect withOther(int v) { return new TriggerEffect(type, pos, to, radius, amount, player, v, detail, text); }
    TriggerEffect withDetail(String d) { return new TriggerEffect(type, pos, to, radius, amount, player, other, d, text); }

    public TriggerEffect withText(String message) {
        return new TriggerEffect(type, pos, to, radius, amount, player, other, detail, message);
    }

    TriggerEffect withAmount(int value) {
        return new TriggerEffect(type, pos, to, radius, value, player, other, detail, text);
    }

    /** a place or a choice is still missing; a march order also needs somewhere to go */
    public boolean incomplete() {
        return type.needsPos() && pos.equals(BlockPos.ZERO) || type.needsTo() && to.equals(BlockPos.ZERO)
                || type == Type.ORDER && (detail.equals("move") || detail.equals("attack")) && to.equals(BlockPos.ZERO)
                || type == Type.TRAIN && detail.isEmpty() || type == Type.OBJECTIVE && detail.equals("new") && text.isEmpty()
                || type.aboutTrigger() && amount < 0;
    }

    TriggerEffect clean() {
        int most = switch (type) {
            case SPAWN, TRAIN -> TriggerServerEvents.MAX_UNITS;
            case OBJECTIVE -> TriggerServerEvents.MAX_OBJECTIVES;
            case ENABLE, DISABLE -> TriggerServerEvents.MAX_TRIGGERS - 1;
            case COUNTDOWN -> 3600;
            default -> 100_000;
        };
        int least = type.aboutTrigger() ? -1 : type == Type.RESOURCES ? -100_000 : 1;
        return new TriggerEffect(type, pos, to, Math.max(1, Math.min(radius, 64)), Math.max(least, Math.min(amount, most)),
                Math.max(0, Math.min(player, PlayerSlots.COUNT - 1)), Math.max(-1, Math.min(other, PlayerSlots.COUNT - 1)),
                Trigger.clip(detail), Trigger.clip(text));
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("type", type.name());
        tag.putLong("pos", pos.asLong());
        tag.putLong("to", to.asLong());
        tag.putInt("radius", radius);
        tag.putInt("amount", amount);
        tag.putInt("player", player);
        tag.putInt("other", other);
        tag.putString("detail", detail);
        tag.putString("text", text);
        return tag;
    }

    static TriggerEffect load(CompoundTag tag) {
        Type type = Trigger.named(Type.class, tag.getString("type"), Type.MESSAGE);
        return new TriggerEffect(type, BlockPos.of(tag.getLong("pos")), BlockPos.of(tag.getLong("to")), tag.getInt("radius"),
                tag.getInt("amount"), tag.getInt("player"), tag.getInt("other"), tag.getString("detail"), tag.getString("text"));
    }
}

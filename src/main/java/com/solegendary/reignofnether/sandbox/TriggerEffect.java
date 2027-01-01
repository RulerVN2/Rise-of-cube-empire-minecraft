package com.solegendary.reignofnether.sandbox;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * ROCE: one "then" of a campaign trigger.
 *
 * @param pos    centre of the area acted on, where units appear, or where the camera looks
 * @param to     where units march or are moved, or zero
 * @param radius of the area
 * @param amount number of units, of resources, of damage, seconds of a countdown, the trigger number
 * @param player PlayerSlots 0 to 7: whom it is about
 * @param other  the second player of an alliance or a hand-over (-1 neutral)
 * @param detail unit, resource, sound or state
 * @param mode   what units are to do: attack, move, guard, patrol, hunt, target, hold or stop
 * @param aim    id of the unit to go after, empty for a building at "to"
 */
public record TriggerEffect(Type type, BlockPos pos, BlockPos to, int radius, int amount, int player, int other,
                            String detail, String text, String mode, String aim) {
    public TriggerEffect(Type type, BlockPos pos, BlockPos to, int radius, int amount, int player, int other, String detail, String text) {
        // an order used to be named by "detail"
        this(type, pos, to, radius, amount, player, other, detail, text, type == Type.ORDER && !detail.isEmpty() ? detail : "attack", "");
    }

    /** gives units something to do */
    public boolean orders() { return type == Type.ORDER || type == Type.SPAWN || type == Type.TRAIN; }

    public enum Type {
        MESSAGE, SPAWN, TRAIN, ORDER, GIVE, DAMAGE, HEAL, REMOVE, TELEPORT, RESOURCES, ALLIANCE, CAMERA, SOUND,
        COUNTDOWN, ENABLE, DISABLE, VICTORY, DEFEAT, LOCK_TRAIN, UNLOCK_TRAIN, LOCK_TECH, UNLOCK_TECH;

        /** takes a player's unit or technology away, or gives it back */
        public boolean onProduction() { return this == LOCK_TRAIN || this == UNLOCK_TRAIN || this == LOCK_TECH || this == UNLOCK_TECH; }
        public boolean locks() { return this == LOCK_TRAIN || this == LOCK_TECH; }
        public boolean aboutUnits() { return this == LOCK_TRAIN || this == UNLOCK_TRAIN; }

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
            case ENABLE, DISABLE -> -1;
            default -> 5;
        };
        String detail = switch (type) {
            case SPAWN -> "vindicator_unit";
            case RESOURCES -> "all";
            case SOUND -> "BELL";
            case ALLIANCE -> "ally";
            default -> "";
        };
        int player = type == Type.SPAWN || type == Type.TRAIN || type == Type.ALLIANCE ? 1 : 0;
        return new TriggerEffect(type, BlockPos.ZERO, BlockPos.ZERO, 8, amount, player, type == Type.ALLIANCE ? 2 : 0, detail, "");
    }

    TriggerEffect withPos(BlockPos p) { return new TriggerEffect(type, p, to, radius, amount, player, other, detail, text, mode, aim); }
    TriggerEffect withTo(BlockPos p) { return new TriggerEffect(type, pos, p, radius, amount, player, other, detail, text, mode, aim); }
    TriggerEffect withRadius(int v) { return new TriggerEffect(type, pos, to, v, amount, player, other, detail, text, mode, aim); }
    TriggerEffect withPlayer(int v) { return new TriggerEffect(type, pos, to, radius, amount, v, other, detail, text, mode, aim); }
    TriggerEffect withOther(int v) { return new TriggerEffect(type, pos, to, radius, amount, player, v, detail, text, mode, aim); }
    TriggerEffect withDetail(String d) { return new TriggerEffect(type, pos, to, radius, amount, player, other, d, text, mode, aim); }
    /** another thing to do: the place chosen for the old one rarely suits it */
    TriggerEffect withMode(String m) { return new TriggerEffect(type, pos, BlockPos.ZERO, radius, amount, player, other, detail, text, m, ""); }
    TriggerEffect withTarget(BlockPos p, String unit) { return new TriggerEffect(type, pos, p, radius, amount, player, other, detail, text, mode, unit); }

    public TriggerEffect withText(String message) {
        return new TriggerEffect(type, pos, to, radius, amount, player, other, detail, message, mode, aim);
    }

    TriggerEffect withAmount(int value) {
        return new TriggerEffect(type, pos, to, radius, value, player, other, detail, text, mode, aim);
    }

    /** a place or a choice is still missing; a march order also needs somewhere to go */
    public boolean incomplete() {
        return type.needsPos() && pos.equals(BlockPos.ZERO) || type.needsTo() && to.equals(BlockPos.ZERO)
                || to.equals(BlockPos.ZERO) && (type == Type.ORDER && (mode.equals("move") || mode.equals("attack"))
                        || orders() && (mode.equals("patrol") || mode.equals("target")) || type == Type.TRAIN && mode.equals("guard"))
                || (type == Type.TRAIN || type.onProduction()) && detail.isEmpty()
                || type.aboutTrigger() && amount < 0;
    }

    TriggerEffect clean() {
        int most = switch (type) {
            case SPAWN, TRAIN -> TriggerServerEvents.MAX_UNITS;
            case ENABLE, DISABLE -> TriggerServerEvents.MAX_TRIGGERS - 1;
            case COUNTDOWN -> 3600;
            default -> 100_000;
        };
        int least = type.aboutTrigger() ? -1 : type == Type.RESOURCES ? -100_000 : 1;
        return new TriggerEffect(type, pos, to, Math.max(1, Math.min(radius, 64)), Math.max(least, Math.min(amount, most)),
                Math.max(0, Math.min(player, PlayerSlots.COUNT - 1)), Math.max(-1, Math.min(other, PlayerSlots.COUNT - 1)),
                Trigger.clip(detail), Trigger.clip(text), Trigger.clip(mode), Trigger.clip(aim));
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
        tag.putString("mode", mode);
        tag.putString("aim", aim);
        return tag;
    }

    static TriggerEffect load(CompoundTag tag) {
        Type type = Trigger.named(Type.class, tag.getString("type"), Type.MESSAGE);
        TriggerEffect e = new TriggerEffect(type, BlockPos.of(tag.getLong("pos")), BlockPos.of(tag.getLong("to")), tag.getInt("radius"),
                tag.getInt("amount"), tag.getInt("player"), tag.getInt("other"), tag.getString("detail"), tag.getString("text"));
        return !tag.contains("mode") ? e : new TriggerEffect(type, e.pos, e.to, e.radius, e.amount, e.player, e.other, e.detail, e.text,
                tag.getString("mode"), tag.getString("aim"));
    }
}

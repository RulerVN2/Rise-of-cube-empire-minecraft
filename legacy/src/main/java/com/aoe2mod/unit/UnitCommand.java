package com.aoe2mod.unit;

/**
 * Owner's order: follow / hold / wander / advance to rally point (then hold).
 * Manual right click only cycles FOLLOW → HOLD → WANDER; MOVE only set from the command panel.
 */
public enum UnitCommand {
    FOLLOW("follow"), HOLD("hold"), WANDER("wander"), MOVE("move"),
    /** RTS: waiting but still chasing / attacking enemies per stance (default for RTS soldiers, and after reaching the rally point). HOLD stays put. */
    IDLE("idle");

    public final String key;

    UnitCommand(String key) { this.key = key; }

    public UnitCommand next() {
        return switch (this) {
            case FOLLOW -> HOLD;
            case HOLD -> WANDER;
            default -> FOLLOW;
        };
    }

    public static UnitCommand byOrdinal(int i) {
        UnitCommand[] v = values();
        return v[Math.floorMod(i, v.length)];
    }
}

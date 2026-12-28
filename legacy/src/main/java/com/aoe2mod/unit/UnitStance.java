package com.aoe2mod.unit;

/** Stance like AoE2: aggressive / defensive (only attacks whoever attacks self or owner) / no attack. */
public enum UnitStance {
    AGGRESSIVE("aggressive"), DEFENSIVE("defensive"), PASSIVE("passive");

    public final String key;

    UnitStance(String key) { this.key = key; }

    public static UnitStance byOrdinal(int i) {
        UnitStance[] v = values();
        return v[Math.floorMod(i, v.length)];
    }
}

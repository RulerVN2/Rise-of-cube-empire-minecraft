package com.aoe2mod.unit;

/** Thế trận (stance) như AoE2: tấn công chủ động / phòng thủ (chỉ đánh kẻ tấn công mình hoặc chủ) / không đánh. */
public enum UnitStance {
    AGGRESSIVE("aggressive"), DEFENSIVE("defensive"), PASSIVE("passive");

    public final String key;

    UnitStance(String key) { this.key = key; }

    public static UnitStance byOrdinal(int i) {
        UnitStance[] v = values();
        return v[Math.floorMod(i, v.length)];
    }
}

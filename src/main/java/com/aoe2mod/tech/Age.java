package com.aoe2mod.tech;

/** Bốn Age của AoE2. Khóa lang: age.aoe2.<key>. */
public enum Age {
    DARK("dark"), FEUDAL("feudal"), CASTLE("castle"), IMPERIAL("imperial");

    public final String key;

    Age(String key) { this.key = key; }

    public static Age byOrdinal(int i) {
        Age[] v = values();
        return v[Math.max(0, Math.min(v.length - 1, i))];
    }

    public static Age byKey(String key) {
        for (Age a : values()) if (a.key.equals(key)) return a;
        return null;
    }
}

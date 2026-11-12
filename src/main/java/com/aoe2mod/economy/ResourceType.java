package com.aoe2mod.economy;

import java.util.Locale;

/** Bốn tài nguyên của AoE2. */
public enum ResourceType {
    FOOD, WOOD, GOLD, STONE;

    public String key() { return name().toLowerCase(Locale.ROOT); }

    public static ResourceType byKey(String key) {
        for (ResourceType t : values()) if (t.key().equals(key)) return t;
        return null;
    }
}

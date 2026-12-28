package com.aoe2mod.economy;

import java.util.Locale;

/** The four AoE2 resources. */
public enum ResourceType {
    FOOD, WOOD, GOLD, STONE;

    /** v569: the mod only has Wood and Gold. Food (farms, berries, hunting, fishing) and Stone harvests count as Wood, like pumpkins / melons since v548. */
    public ResourceType credited() { return this == FOOD || this == STONE ? WOOD : this; }

    public String key() { return name().toLowerCase(Locale.ROOT); }

    public static ResourceType byKey(String key) {
        for (ResourceType t : values()) if (t.key().equals(key)) return t;
        return null;
    }
}

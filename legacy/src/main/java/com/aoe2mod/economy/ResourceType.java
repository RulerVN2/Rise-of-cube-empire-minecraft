package com.aoe2mod.economy;

import java.util.Locale;

/** Bốn tài nguyên của AoE2. */
public enum ResourceType {
    FOOD, WOOD, GOLD, STONE;

    /** v569: mod chỉ còn Wood và Gold. Thu hoạch Food (ruộng, berry, săn, câu) và Stone được tính thành Wood, như bí ngô / dưa từ v548. */
    public ResourceType credited() { return this == FOOD || this == STONE ? WOOD : this; }

    public String key() { return name().toLowerCase(Locale.ROOT); }

    public static ResourceType byKey(String key) {
        for (ResourceType t : values()) if (t.key().equals(key)) return t;
        return null;
    }
}

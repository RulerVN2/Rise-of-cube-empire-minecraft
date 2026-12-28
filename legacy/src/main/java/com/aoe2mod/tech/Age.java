package com.aoe2mod.tech;

/** AoE2's four Ages. Lang key: age.aoe2.<key>. */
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

    /** v710: per-faction Age names (key age.aoe2.<civ>.<key>); factions without their own use the shared age.aoe2.<key>. */
    public static net.minecraft.network.chat.Component nameFor(String civ, int ordinal) {
        String key = byOrdinal(ordinal).key;
        String specific = "age.aoe2." + civ + "." + key;
        if (civ != null && !civ.isEmpty() && net.minecraft.client.resources.language.I18n.exists(specific)) return net.minecraft.network.chat.Component.translatable(specific);
        return net.minecraft.network.chat.Component.translatable("age.aoe2." + key);
    }
}

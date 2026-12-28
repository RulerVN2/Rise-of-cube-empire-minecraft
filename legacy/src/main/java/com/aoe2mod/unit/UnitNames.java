package com.aoe2mod.unit;

import net.minecraft.network.chat.Component;

/**
 * v546: unit names per faction. Each faction's villager has a name: Peasant (Human), Slave (Nomad), Zombie Worker (The Horde).
 * Lang key: entity.aoe2.villager_<civ>; description: unit.aoe2.info.villager_<civ>.*. Other units use entity.aoe2.<id>.
 */
public final class UnitNames {
    private UnitNames() {}

    /** Lang key (without prefix) of a unit per faction: "villager_horde" or the id itself. */
    public static String key(String id, String civ) {
        if ("villager".equals(id) && ("human".equals(civ) || "nomad".equals(civ) || "horde".equals(civ) || "nether".equals(civ))) return id + "_" + civ;
        return id;
    }

    public static net.minecraft.network.chat.MutableComponent of(String id, String civ) {
        return Component.translatable("entity.aoe2." + key(id, civ));
    }
}

package com.aoe2mod.unit;

import net.minecraft.network.chat.Component;

/**
 * v546: tên đơn vị theo phe. Dân làng mỗi phe một tên: Peasant (Human), Slave (Nomad), Zombie Worker (The Horde).
 * Khóa lang: entity.aoe2.villager_<civ>; mô tả: unit.aoe2.info.villager_<civ>.*. Đơn vị khác dùng entity.aoe2.<id>.
 */
public final class UnitNames {
    private UnitNames() {}

    /** Khóa lang (không gồm tiền tố) của đơn vị theo phe: "villager_horde" hoặc chính id. */
    public static String key(String id, String civ) {
        if ("villager".equals(id) && ("human".equals(civ) || "nomad".equals(civ) || "horde".equals(civ) || "nether".equals(civ))) return id + "_" + civ;
        return id;
    }

    public static net.minecraft.network.chat.MutableComponent of(String id, String civ) {
        return Component.translatable("entity.aoe2." + key(id, civ));
    }
}

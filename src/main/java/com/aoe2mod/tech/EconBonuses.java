package com.aoe2mod.tech;

import com.aoe2mod.economy.Profession;

import java.util.Set;

/**
 * Công nghệ kinh tế của Human / Nomad: Sharpened Axes (+25% gỗ), Deep Picks (+25% vàng), Heavy Satchels (+50% sức mang, Human),
 * Swift Legs (+10% tốc độ chạy, Nomad). Giá trị tự đặt cho Minecraft.
 */
public final class EconBonuses {
    private EconBonuses() {}

    public static final int BASE_CARRY = 30;
    public static final double LOOM_HP = 12.0D;
    public static final double LOOM_ARMOR = 1.0D;

    /** Hệ số tốc độ thu hoạch (1.0 = gốc) của nghề `job` khi có các công nghệ `t`. */
    public static double gatherMult(Profession job, Set<String> t) {
        double m = 1.0D;
        switch (job) {
            case LUMBERJACK -> { if (t.contains("sharpened_axes")) m += 0.25D; if (t.contains("charred_axes")) m += 0.25D; if (t.contains("rotwood_axes")) m += 0.20D; }
            case GOLD_MINER -> { if (t.contains("deep_picks")) m += 0.25D; if (t.contains("gilded_picks")) m += 0.25D; }
            case FARMER -> { if (t.contains("fertile_soil")) m += 0.25D; }
            case HUNTER -> { if (t.contains("hunters_lore")) m += 0.25D; }
            case FISHER -> { if (t.contains("fishing_nets")) m += 0.25D; }
            default -> { }
        }
        return m;
    }

    /** Sức mang tối đa: Heavy Satchels (Human) +50%. */
    public static int carryCapacity(Set<String> t) {
        double m = 1.0D;
        if (t.contains("heavy_satchels")) m += 0.50D;
        if (t.contains("resource_capacity")) m += 0.75D;      // v806: RoN Resource Capacity (100 -> 200)
        return (int) Math.round(BASE_CARRY * m);
    }

    /** Cộng thêm tốc độ chạy (phân số): Swift Legs (Nomad) +10%. */
    public static double speedBonus(Set<String> t) {
        return t.contains("swift_legs") ? 0.10D : 0;
    }
}

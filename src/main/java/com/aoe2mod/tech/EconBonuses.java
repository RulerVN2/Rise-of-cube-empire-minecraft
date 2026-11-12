package com.aoe2mod.tech;

import com.aoe2mod.economy.Profession;

import java.util.Set;

/**
 * Công nghệ kinh tế (Town Center, Mill, Lumber Camp, Mining Camp): tốc độ thu hoạch theo nghề, sức mang, tốc độ chạy và máu của dân làng.
 * Tỉ lệ phần trăm theo AoE2 (wiki: Double-Bit Axe/Bow Saw +20%, Two-Man Saw +10%, mining +15%, Wheelbarrow +25% mang / +10% tốc độ,
 * Hand Cart +50% mang / +10% tốc độ). Ba công nghệ Mill trong AoE2 DE tăng SỨC CHỨA của ruộng; ruộng trong mod tái sinh vô hạn nên
 * ở đây quy thành +20% tốc độ làm ruộng mỗi cấp (tự đặt). Máu Loom (+15 trên 25 máu) quy theo máu dân làng của mod (20).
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
            case LUMBERJACK -> {
                if (t.contains("double_bit_axe")) m += 0.20D;
                if (t.contains("bow_saw")) m += 0.20D;
                if (t.contains("two_man_saw")) m += 0.10D;
            }
            case FARMER -> {
                if (t.contains("horse_collar")) m += 0.20D;
                if (t.contains("heavy_plow")) m += 0.20D;
                if (t.contains("crop_rotation")) m += 0.20D;
            }
            case GOLD_MINER -> {
                if (t.contains("gold_mining")) m += 0.15D;
                if (t.contains("gold_shaft_mining")) m += 0.15D;
            }
            case STONE_MINER -> {
                if (t.contains("stone_mining")) m += 0.15D;
                if (t.contains("stone_shaft_mining")) m += 0.15D;
            }
            default -> { }
        }
        return m;
    }

    /** Sức mang tối đa: Wheelbarrow +25%, Hand Cart thêm +50% (cộng dồn trên gốc). */
    public static int carryCapacity(Set<String> t) {
        double m = 1.0D;
        if (t.contains("wheelbarrow")) m += 0.25D;
        if (t.contains("hand_cart")) m += 0.50D;
        return (int) Math.round(BASE_CARRY * m);
    }

    /** Cộng thêm tốc độ chạy (phân số): Wheelbarrow +10%, Hand Cart +10%. */
    public static double speedBonus(Set<String> t) {
        return (t.contains("wheelbarrow") ? 0.10D : 0) + (t.contains("hand_cart") ? 0.10D : 0);
    }
}

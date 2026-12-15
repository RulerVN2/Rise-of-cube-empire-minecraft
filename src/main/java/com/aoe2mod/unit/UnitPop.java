package com.aoe2mod.unit;

/**
 * Chỗ ở (dân số) mỗi đơn vị chiếm, như "Food" của Warcraft 3: dân 1, bộ binh / cung thủ / hỗ trợ 2, súng / kỵ xạ / máy bắn 3,
 * kỵ binh nặng / Iron Golem / Rhino Ram / Zombie Brute 4. Số đặt theo bảng tham khảo Warcraft 3, CHƯA cân bằng qua chơi thật.
 */
public final class UnitPop {
    private UnitPop() {}

    public static int of(String id) {
        Balance.Stat s = Balance.of(id);
        if (s != null) return s.pop();
        return switch (id) {
            case "villager", "trade_cart" -> 1;
            case "evoker" -> 3;
            case "swordman", "axeman", "raider", "nordic_troops", "pillager", "field_medic", "zombie", "husk", "skeleton_archer", "militia", "man_at_arms", "monk" -> 2;
            case "ashigaru", "rocket_soldier", "bombard_cannon", "mounted_crossbowman", "mounted_catapult" -> 3;
            case "knight", "cavalier", "paladin", "iron_golem", "battering_ram", "capped_ram", "zombie_brute" -> 4;
            default -> 1;
        };
    }
}

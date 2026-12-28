package com.aoe2mod.unit;

/**
 * Housing each unit takes, like Warcraft 3 "Food": villager 1, infantry / archers / support 2, guns / cavalry archers / siege 3,
 * heavy cavalry / Iron Golem / Rhino Ram / Zombie Brute 4. Set by a Warcraft 3 reference table, NOT balanced through real play.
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

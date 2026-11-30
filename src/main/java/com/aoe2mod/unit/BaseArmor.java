package com.aoe2mod.unit;

import java.util.Map;

/**
 * Giáp gốc của từng đơn vị theo AoE2 DE: {giáp cận chiến, giáp xuyên}. Số theo trí nhớ, CHƯA kiểm chứng; đơn vị không có trong bảng
 * giữ giáp trang bị cũ cho cả hai loại. Giáp trang bị (Minecraft) chỉ còn là hình dáng: AoeUnitEntity bù trừ để tổng đúng số này.
 */
public final class BaseArmor {
    private static final Map<String, int[]> TABLE = Map.ofEntries(
            Map.entry("swordman", new int[]{0, 1}), Map.entry("axeman", new int[]{0, 1}), Map.entry("field_medic", new int[]{0, 0}), Map.entry("summoner", new int[]{0, 0}),
            Map.entry("militia", new int[]{0, 1}), Map.entry("man_at_arms", new int[]{0, 1}),
            Map.entry("long_swordsman", new int[]{1, 1}), Map.entry("two_handed_swordsman", new int[]{1, 1}), Map.entry("champion", new int[]{1, 1}),
            Map.entry("highlander", new int[]{1, 1}), Map.entry("spearman", new int[]{0, 0}), Map.entry("pikeman", new int[]{0, 0}),
            Map.entry("halberdier", new int[]{0, 0}),
            Map.entry("varangian_guard", new int[]{2, 1}), Map.entry("elite_varangian_guard", new int[]{2, 2}),
            Map.entry("huskarl", new int[]{0, 6}), Map.entry("elite_huskarl", new int[]{0, 8}),
            Map.entry("ninja", new int[]{0, 1}), Map.entry("elite_ninja", new int[]{1, 1}),
            Map.entry("samurai", new int[]{1, 1}), Map.entry("elite_samurai", new int[]{1, 1}),
            Map.entry("woad_raider", new int[]{0, 0}), Map.entry("elite_woad_raider", new int[]{0, 0}),
            Map.entry("fire_lancer", new int[]{1, 1}), Map.entry("elite_fire_lancer", new int[]{2, 2}),
            Map.entry("throwing_axeman", new int[]{0, 0}), Map.entry("elite_throwing_axeman", new int[]{0, 1}),
            Map.entry("archer", new int[]{0, 0}), Map.entry("crossbowman", new int[]{0, 0}), Map.entry("arbalester", new int[]{0, 0}),
            Map.entry("longbowman", new int[]{0, 0}), Map.entry("elite_longbowman", new int[]{0, 0}),
            Map.entry("chu_ko_nu", new int[]{0, 0}), Map.entry("elite_chu_ko_nu", new int[]{0, 0}),
            Map.entry("skirmisher", new int[]{0, 3}), Map.entry("elite_skirmisher", new int[]{0, 4}),
            Map.entry("hand_cannoneer", new int[]{1, 0}), Map.entry("ashigaru", new int[]{1, 0}), Map.entry("huo_hu_gunner", new int[]{1, 0}),
            Map.entry("cavalry_archer", new int[]{0, 0}), Map.entry("heavy_cavalry_archer", new int[]{0, 1}),
            Map.entry("mounted_crossbowman", new int[]{0, 0}), Map.entry("heavy_mounted_crossbowman", new int[]{0, 1}),
            Map.entry("mangudai", new int[]{0, 0}), Map.entry("elite_mangudai", new int[]{0, 0}),
            Map.entry("scout_cavalry", new int[]{0, 2}), Map.entry("light_cavalry", new int[]{0, 2}), Map.entry("hussar", new int[]{0, 2}),
            Map.entry("knight", new int[]{2, 2}), Map.entry("cavalier", new int[]{2, 2}), Map.entry("paladin", new int[]{2, 3}),
            Map.entry("cataphract", new int[]{2, 2}), Map.entry("elite_cataphract", new int[]{2, 3}),
            Map.entry("royal_saiones", new int[]{1, 2}), Map.entry("scara", new int[]{3, 3}),
            Map.entry("camel_rider", new int[]{0, 0}), Map.entry("heavy_camel_rider", new int[]{0, 0}),
            Map.entry("steppe_lancer", new int[]{0, 2}), Map.entry("elite_steppe_lancer", new int[]{0, 3}),
            Map.entry("monk", new int[]{0, 0}), Map.entry("smoke_bomber", new int[]{0, 0}),
            Map.entry("oriflamme_bearer", new int[]{0, 0}), Map.entry("carnyx_player", new int[]{0, 0}), Map.entry("taiko_drummer", new int[]{0, 0}),
            // v414 tàu (thang của mod, CHƯA thử trong game): Hulk giáp cận chiến dày (chống Fire), Fire có giáp xuyên (chống Galley)
            Map.entry("fishing_ship", new int[]{0, 0}), Map.entry("galley", new int[]{0, 0}), Map.entry("war_galley", new int[]{0, 0}), Map.entry("galleon", new int[]{0, 1}),
            Map.entry("fire_galley", new int[]{0, 1}), Map.entry("fire_ship", new int[]{0, 1}), Map.entry("fast_fire_ship", new int[]{0, 2}),
            Map.entry("hulk", new int[]{2, 0}), Map.entry("war_hulk", new int[]{3, 0}), Map.entry("carrack", new int[]{4, 0}),
            Map.entry("dromon", new int[]{0, 2}), Map.entry("lou_chuan", new int[]{1, 4}), Map.entry("dragon_ship", new int[]{0, 3}), Map.entry("transport_ship", new int[]{0, 2}), Map.entry("catapult_galleon", new int[]{0, 2}), Map.entry("cannon_galleon", new int[]{0, 3}), Map.entry("elite_cannon_galleon", new int[]{1, 4}),
            Map.entry("watchman", new int[]{1, 0}), Map.entry("elite_watchman", new int[]{1, 1}), Map.entry("raider", new int[]{0, 0}), Map.entry("axe_raider", new int[]{0, 0}), Map.entry("bearded_axeman", new int[]{0, 0}), Map.entry("great_axeman", new int[]{0, 0}), Map.entry("hirdman", new int[]{0, 0}),
            Map.entry("norse_bowman", new int[]{0, 0}), Map.entry("hird_bowman", new int[]{0, 0}), Map.entry("marksman_of_the_hird", new int[]{0, 0}),
            Map.entry("berserk", new int[]{0, 1}), Map.entry("elite_berserk", new int[]{1, 2}),
            Map.entry("longship", new int[]{0, 1}), Map.entry("elite_longship", new int[]{0, 2}));

    private BaseArmor() {}

    /** {melee, pierce} của đơn vị, hoặc null nếu không có trong bảng. */
    public static int[] of(String unitId) { return TABLE.get(unitId); }
}

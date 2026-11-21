package com.aoe2weapons;

import java.util.Map;

/** TỰ SINH bởi tools/sync_weapons_mod.py. */
public final class WeaponList {
    private WeaponList() {}

    public static final String[] IDS = {"militia_mace", "man_at_arms_sword", "spearman_spear", "long_swordsman_sword", "pikeman_pike", "two_handed_swordsman_sword", "champion_sword", "highlander_sword", "halberdier_halberd", "fire_lancer_spear", "elite_fire_lancer_spear", "archer_bow", "crossbowman_crossbow", "skirmisher_javelin", "elite_skirmisher_javelin", "cavalry_archer_bow", "mounted_crossbowman_crossbow", "heavy_mounted_crossbowman_crossbow", "arbalester_crossbow", "heavy_cavalry_archer_bow", "hand_cannoneer_cannon", "ashigaru_musket", "huo_hu_gun", "scout_cavalry_lance", "knight_lance", "knight_sword", "camel_rider_scimitar", "steppe_lancer_lance", "paladin_lance", "paladin_sword", "hussar_sword", "heavy_camel_rider_scimitar", "elite_steppe_lancer_lance", "longbowman_bow", "elite_longbowman_bow", "throwing_axeman_axe", "elite_throwing_axeman_axe", "cataphract_sword", "elite_cataphract_sword", "huskarl_sword", "elite_huskarl_sword", "ninja_sword", "ninja_shuriken", "elite_ninja_sword", "elite_ninja_shuriken", "samurai_katana", "elite_samurai_katana", "war_engineer_mallet", "varangian_guard_axe", "elite_varangian_guard_axe", "raider_axe", "axe_raider_axe", "bearded_axeman_axe", "great_axeman_axe", "hirdman_axe", "watchman_bill", "elite_watchman_bill", "norse_bowman_bow", "hird_bowman_bow", "marksman_of_the_hird_bow", "berserk_axe", "elite_berserk_axe", "woad_raider_axe", "elite_woad_raider_axe", "chu_ko_nu_crossbow", "elite_chu_ko_nu_crossbow", "mangudai_bow", "elite_mangudai_bow", "light_cavalry_sword", "cavalier_sword", "scara_lance", "royal_saiones_lance"};

    /** Nhân sát thương khi mục tiêu là ngựa hoặc người đang cưỡi ngựa (giáo, pike, halberd, lạc đà). */
    public static final Map<String, Float> VS_MOUNTED = Map.ofEntries(Map.entry("spearman_spear", 1.5F), Map.entry("pikeman_pike", 1.8F), Map.entry("halberdier_halberd", 2.0F), Map.entry("camel_rider_scimitar", 1.6F), Map.entry("heavy_camel_rider_scimitar", 1.9F));

    /** Nhân sát thương khi người cầm đang cưỡi ngựa (thương xung phong, kiếm kỵ binh). */
    public static final Map<String, Float> WHEN_RIDING = Map.ofEntries(Map.entry("knight_lance", 1.6F), Map.entry("knight_sword", 1.25F), Map.entry("steppe_lancer_lance", 1.3F), Map.entry("paladin_lance", 1.7F), Map.entry("paladin_sword", 1.3F), Map.entry("hussar_sword", 1.5F), Map.entry("elite_steppe_lancer_lance", 1.4F), Map.entry("light_cavalry_sword", 1.35F), Map.entry("cavalier_sword", 1.5F), Map.entry("cataphract_sword", 1.3F), Map.entry("elite_cataphract_sword", 1.4F), Map.entry("scout_cavalry_lance", 1.4F));
}

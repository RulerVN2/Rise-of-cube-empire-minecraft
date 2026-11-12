package com.aoe2mod.unit;

import java.util.Set;

/**
 * Danh sách đơn vị lính triệu hồi được. FILE SINH TỰ ĐỘNG từ tools/aoe2_sets.py (UNITS) bằng
 * tools/gen_units.py: đừng sửa tay. Vũ khí/khiên/giáp tra theo tên item của mod (aoe2:<tên>).
 */
public enum UnitType {
    MILITIA("militia", "militia_mace", "militia_shield", "militia", Style.NONE, 22D, 0.27D, 0, 0D, 0F, 0F, 0x3D63B8, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    MAN_AT_ARMS("man_at_arms", "man_at_arms_sword", "man_at_arms_shield", "man_at_arms", Style.NONE, 26D, 0.27D, 0, 0D, 0F, 0F, 0xB83D3D, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    SPEARMAN("spearman", "spearman_spear", null, "spearman", Style.NONE, 22D, 0.28D, 0, 0D, 0F, 0F, 0x3DA04A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    LONG_SWORDSMAN("long_swordsman", "long_swordsman_sword", "long_swordsman_shield", "long_swordsman", Style.NONE, 30D, 0.27D, 0, 0D, 0F, 0F, 0xE08A2E, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    PIKEMAN("pikeman", "pikeman_pike", null, "pikeman", Style.NONE, 28D, 0.27D, 0, 0D, 0F, 0F, 0x1F8F7A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry", "pike"),
    ARCHER("archer", "archer_bow", null, "archer", Style.BOW, 16D, 0.28D, 40, 2.0D, 1.7F, 6F, 0xD6B83A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    LONGBOWMAN("longbowman", "longbowman_bow", null, "longbowman", Style.LONGBOW, 18D, 0.27D, 48, 2.2D, 2.0F, 4F, 0x2F56A6, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    ELITE_LONGBOWMAN("elite_longbowman", "elite_longbowman_bow", null, "elite_longbowman", Style.LONGBOW, 24D, 0.27D, 40, 2.4D, 2.1F, 3F, 0x2B4C9E, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    THROWING_AXEMAN("throwing_axeman", "throwing_axeman_axe", null, "throwing_axeman", Style.AXE, 24D, 0.28D, 36, 3.0D, 1.5F, 3F, 0x2B4C9E, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ELITE_THROWING_AXEMAN("elite_throwing_axeman", "elite_throwing_axeman_axe", null, "elite_throwing_axeman", Style.AXE, 30D, 0.28D, 30, 3.8D, 1.7F, 2F, 0x1F3A8A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    CHU_KO_NU("chu_ko_nu", "chu_ko_nu_crossbow", null, "chu_ko_nu", Style.CROSSBOW, 22D, 0.27D, 56, 1.4D, 2.0F, 4F, 0xC0392B, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    ELITE_CHU_KO_NU("elite_chu_ko_nu", "elite_chu_ko_nu_crossbow", null, "elite_chu_ko_nu", Style.CROSSBOW, 26D, 0.27D, 48, 1.7D, 2.1F, 3F, 0x8E1F14, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    HIGHLANDER("highlander", "highlander_sword", "highlander_shield", "highlander", Style.NONE, 40D, 0.29D, 0, 0D, 0F, 0F, 0xA83232, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    RAIDER("raider", "raider_axe", "raider_shield", "raider", Style.NONE, 19D, 0.28D, 0, 0D, 0F, 0F, 0x8B6B4A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    AXE_RAIDER("axe_raider", "axe_raider_axe", "axe_raider_shield", "axe_raider", Style.NONE, 23D, 0.28D, 0, 0D, 0F, 0F, 0x7A5C3C, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    BEARDED_AXEMAN("bearded_axeman", "bearded_axeman_axe", "bearded_axeman_shield", "bearded_axeman", Style.NONE, 26D, 0.28D, 0, 0D, 0F, 0F, 0x5E7A5A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    GREAT_AXEMAN("great_axeman", "great_axeman_axe", "great_axeman_shield", "great_axeman", Style.NONE, 28D, 0.29D, 0, 0D, 0F, 0F, 0x3E6E64, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    HIRDMAN("hirdman", "hirdman_axe", "hirdman_shield", "hirdman", Style.NONE, 35D, 0.29D, 0, 0D, 0F, 0F, 0x2F7F6F, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    NORSE_BOWMAN("norse_bowman", "norse_bowman_bow", "norse_bowman_shield", "norse_bowman", Style.BOW, 18D, 0.26D, 40, 1.8D, 1.7F, 6F, 0x9C7A3C, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    HIRD_BOWMAN("hird_bowman", "hird_bowman_bow", "hird_bowman_shield", "hird_bowman", Style.BOW, 19D, 0.25D, 50, 1.8D, 1.9F, 4F, 0x6E8A4A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    MARKSMAN_OF_THE_HIRD("marksman_of_the_hird", "marksman_of_the_hird_bow", "marksman_of_the_hird_shield", "marksman_of_the_hird", Style.BOW, 23D, 0.25D, 36, 1.9D, 2.1F, 2F, 0x2F7F6F, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    BERSERK("berserk", "berserk_axe", "berserk_shield", "berserk", Style.NONE, 30D, 0.33D, 0, 0D, 0F, 0F, 0x8E2A2A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ELITE_BERSERK("elite_berserk", "elite_berserk_axe", "elite_berserk_shield", "elite_berserk", Style.NONE, 34D, 0.33D, 0, 0D, 0F, 0F, 0x6A1717, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    WATCHMAN("watchman", "watchman_bill", "watchman_shield", "watchman", Style.NONE, 26D, 0.27D, 0, 0D, 0F, 0F, 0x3B6FB5, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ELITE_WATCHMAN("elite_watchman", "elite_watchman_bill", "elite_watchman_shield", "elite_watchman", Style.NONE, 33D, 0.27D, 0, 0D, 0F, 0F, 0x2A4F94, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    VARANGIAN_GUARD("varangian_guard", "varangian_guard_axe", null, "varangian_guard", Style.NONE, 42D, 0.29D, 0, 0D, 0F, 0F, 0x2C5AA6, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ELITE_VARANGIAN_GUARD("elite_varangian_guard", "elite_varangian_guard_axe", null, "elite_varangian_guard", Style.NONE, 48D, 0.29D, 0, 0D, 0F, 0F, 0x1B3F85, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    WAR_ENGINEER("war_engineer", "war_engineer_mallet", null, "war_engineer", Style.NONE, 26D, 0.27D, 0, 0D, 0F, 0F, 0xC0392B, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "engineer"),
    WOAD_RAIDER("woad_raider", "woad_raider_axe", "woad_raider_shield", "woad_raider", Style.NONE, 34D, 0.32D, 0, 0D, 0F, 0F, 0x2E8B57, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ELITE_WOAD_RAIDER("elite_woad_raider", "elite_woad_raider_axe", "elite_woad_raider_shield", "elite_woad_raider", Style.NONE, 42D, 0.32D, 0, 0D, 0F, 0F, 0x1F6B40, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    CATAPHRACT("cataphract", "cataphract_sword", "cataphract_shield", "cataphract", Style.NONE, 40D, 0.29D, 0, 0D, 0F, 0F, 0x2B4C9E, 0xE8E4D4, true, "iron", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry"),
    ELITE_CATAPHRACT("elite_cataphract", "elite_cataphract_sword", "elite_cataphract_shield", "elite_cataphract", Style.NONE, 50D, 0.29D, 0, 0D, 0F, 0F, 0x1F3A8A, 0xE8E4D4, true, "diamond", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry"),
    MANGUDAI("mangudai", "mangudai_bow", null, "mangudai", Style.BOW, 26D, 0.31D, 34, 2.0D, 1.8F, 5F, 0x2F6FB5, 0xE8E4D4, true, "leather", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry_archer"),
    ELITE_MANGUDAI("elite_mangudai", "elite_mangudai_bow", null, "elite_mangudai", Style.BOW, 34D, 0.31D, 28, 2.0D, 1.9F, 4F, 0x23468F, 0xE8E4D4, true, "iron", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry_archer"),
    LIGHT_CAVALRY("light_cavalry", "light_cavalry_sword", "light_cavalry_shield", "light_cavalry", Style.NONE, 26D, 0.32D, 0, 0D, 0F, 0F, 0x3A6EC0, 0xE8E4D4, true, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry", "light_cavalry"),
    CAVALIER("cavalier", "cavalier_sword", "cavalier_shield", "cavalier", Style.NONE, 40D, 0.3D, 0, 0D, 0F, 0F, 0x3B5BAA, 0xE8E4D4, true, "iron", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry"),
    SMOKE_BOMBER("smoke_bomber", "smoke_pot", null, "smoke_bomber", Style.NONE, 30D, 0.29D, 0, 0D, 0F, 0F, 0x7A2E2E, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "support"),
    CARNYX_PLAYER("carnyx_player", "carnyx", null, "carnyx_player", Style.NONE, 30D, 0.28D, 0, 0D, 0F, 0F, 0x2E8B57, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "support"),
    ORIFLAMME_BEARER("oriflamme_bearer", "oriflamme_banner", null, "oriflamme_bearer", Style.NONE, 32D, 0.27D, 0, 0D, 0F, 0F, 0xB02A2A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "support"),
    TAIKO_DRUMMER("taiko_drummer", "taiko_bachi", null, "taiko_drummer", Style.NONE, 30D, 0.27D, 0, 0D, 0F, 0F, 0x1F2A52, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "support"),
    ROYAL_SAIONES("royal_saiones", "royal_saiones_lance", "royal_saiones_shield", "royal_saiones", Style.NONE, 34D, 0.32D, 0, 0D, 0F, 0F, 0xAA2A2A, 0xE8E4D4, true, "leather", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry"),
    SCARA("scara", "scara_lance", "scara_shield", "scara", Style.NONE, 50D, 0.31D, 0, 0D, 0F, 0F, 0x2A4FA0, 0xE8E4D4, true, "iron", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry"),
    MONK("monk", "monk_staff", null, "monk", Style.NONE, 16D, 0.23D, 0, 0D, 0F, 0F, 0xE0A030, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "monk"),
    SKIRMISHER("skirmisher", "skirmisher_javelin", "skirmisher_shield", "skirmisher", Style.JAVELIN, 18D, 0.3D, 30, 2.2D, 1.6F, 4F, 0x3AB8C4, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "skirmisher"),
    SCOUT_CAVALRY("scout_cavalry", "scout_cavalry_lance", null, "scout_cavalry", Style.NONE, 24D, 0.32D, 0, 0D, 0F, 0F, 0x8B4DB8, 0xE8E4D4, true, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry", "light_cavalry"),
    CROSSBOWMAN("crossbowman", "crossbowman_crossbow", null, "crossbowman", Style.CROSSBOW, 18D, 0.27D, 50, 2.0D, 2.1F, 3F, 0x8FA82E, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    ELITE_SKIRMISHER("elite_skirmisher", "elite_skirmisher_javelin", "elite_skirmisher_shield", "elite_skirmisher", Style.JAVELIN, 22D, 0.3D, 24, 2.8D, 1.8F, 3F, 0xC24E9A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "skirmisher"),
    CAVALRY_ARCHER("cavalry_archer", "cavalry_archer_bow", null, "cavalry_archer", Style.BOW, 22D, 0.3D, 36, 2.0D, 1.7F, 6F, 0xA8472E, 0xE8E4D4, true, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry_archer"),
    MOUNTED_CROSSBOWMAN("mounted_crossbowman", "mounted_crossbowman_crossbow", null, "mounted_crossbowman", Style.CROSSBOW, 24D, 0.3D, 46, 2.0D, 2.1F, 4F, 0x2F72C8, 0xE8E4D4, true, "leather", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry_archer"),
    KNIGHT("knight", "knight_sword", "knight_shield", "knight", Style.NONE, 34D, 0.3D, 0, 0D, 0F, 0F, 0x4B3F9A, 0xE8E4D4, true, "iron", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry"),
    CAMEL_RIDER("camel_rider", "camel_rider_scimitar", "camel_rider_shield", "camel_rider", Style.NONE, 28D, 0.29D, 0, 0D, 0F, 0F, 0xD9A441, 0xE8E4D4, true, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry", "camel"),
    STEPPE_LANCER("steppe_lancer", "steppe_lancer_lance", null, "steppe_lancer", Style.NONE, 22D, 0.31D, 0, 0D, 0F, 0F, 0x8B2F3C, 0xE8E4D4, true, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry", "steppe_lancer"),
    TWO_HANDED_SWORDSMAN("two_handed_swordsman", "two_handed_swordsman_sword", null, "two_handed_swordsman", Style.NONE, 32D, 0.27D, 0, 0D, 0F, 0F, 0xC8531F, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    CHAMPION("champion", "champion_sword", null, "champion", Style.NONE, 40D, 0.28D, 0, 0D, 0F, 0F, 0x8E2A6B, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    HALBERDIER("halberdier", "halberdier_halberd", null, "halberdier", Style.NONE, 34D, 0.27D, 0, 0D, 0F, 0F, 0x137A68, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry", "pike"),
    HUSKARL("huskarl", "huskarl_sword", "huskarl_shield", "huskarl", Style.NONE, 36D, 0.29D, 0, 0D, 0F, 0F, 0x2F5FAE, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ELITE_HUSKARL("elite_huskarl", "elite_huskarl_sword", "elite_huskarl_shield", "elite_huskarl", Style.NONE, 42D, 0.29D, 0, 0D, 0F, 0F, 0x1B3F85, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    NINJA("ninja", "ninja_sword", null, "ninja", Style.NONE, 28D, 0.32D, 0, 0D, 0F, 0F, 0x2B3A55, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ELITE_NINJA("elite_ninja", "elite_ninja_sword", null, "elite_ninja", Style.NONE, 36D, 0.32D, 0, 0D, 0F, 0F, 0x1C2438, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    SAMURAI("samurai", "samurai_katana", null, "samurai", Style.NONE, 34D, 0.29D, 0, 0D, 0F, 0F, 0xA3202F, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ELITE_SAMURAI("elite_samurai", "elite_samurai_katana", null, "elite_samurai", Style.NONE, 42D, 0.29D, 0, 0D, 0F, 0F, 0x7E1624, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    FIRE_LANCER("fire_lancer", "fire_lancer_spear", null, "fire_lancer", Style.NONE, 38D, 0.27D, 0, 0D, 0F, 0F, 0x2A5C9E, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ELITE_FIRE_LANCER("elite_fire_lancer", "elite_fire_lancer_spear", null, "elite_fire_lancer", Style.NONE, 48D, 0.27D, 0, 0D, 0F, 0F, 0x1B3F7A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ARBALESTER("arbalester", "arbalester_crossbow", null, "arbalester", Style.CROSSBOW, 22D, 0.27D, 36, 2.0D, 2.3F, 2F, 0x5E8A2B, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    HEAVY_CAVALRY_ARCHER("heavy_cavalry_archer", "heavy_cavalry_archer_bow", null, "heavy_cavalry_archer", Style.BOW, 28D, 0.3D, 30, 2.0D, 1.8F, 5F, 0x7E2A1C, 0xE8E4D4, true, "iron", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry_archer"),
    HAND_CANNONEER("hand_cannoneer", "hand_cannoneer_cannon", null, "hand_cannoneer", Style.CANNON, 20D, 0.27D, 70, 9.0D, 4.2F, 1F, 0x4A5568, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cannoneer"),
    HUO_HU_GUNNER("huo_hu_gunner", "huo_hu_gun", null, "huo_hu_gunner", Style.CANNON, 22D, 0.27D, 100, 2.2D, 3.0F, 6F, 0xC0392B, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cannoneer"),
    ASHIGARU("ashigaru", "ashigaru_musket", null, "ashigaru", Style.CANNON, 22D, 0.27D, 60, 7.2D, 4.2F, 3F, 0x3A3F4B, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cannoneer"),
    PALADIN("paladin", "paladin_sword", "paladin_shield", "paladin", Style.NONE, 44D, 0.3D, 0, 0D, 0F, 0F, 0x1F3A8A, 0xE8E4D4, true, "diamond", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry"),
    HUSSAR("hussar", "hussar_sword", "hussar_shield", "hussar", Style.NONE, 28D, 0.33D, 0, 0D, 0F, 0F, 0x2F9E8F, 0xE8E4D4, true, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry", "light_cavalry"),
    HEAVY_CAMEL_RIDER("heavy_camel_rider", "heavy_camel_rider_scimitar", "heavy_camel_rider_shield", "heavy_camel_rider", Style.NONE, 34D, 0.29D, 0, 0D, 0F, 0F, 0xB5651D, 0xE8E4D4, true, "leather", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry", "camel"),
    ELITE_STEPPE_LANCER("elite_steppe_lancer", "elite_steppe_lancer_lance", null, "elite_steppe_lancer", Style.NONE, 28D, 0.31D, 0, 0D, 0F, 0F, 0xB0283A, 0xE8E4D4, true, "leather", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry", "steppe_lancer"),
    HEAVY_MOUNTED_CROSSBOWMAN("heavy_mounted_crossbowman", "heavy_mounted_crossbowman_crossbow", null, "mounted_crossbowman", Style.CROSSBOW, 29D, 0.3D, 46, 2.3D, 2.1F, 4F, 0x1F4E9A, 0xE8E4D4, true, "iron", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry_archer"),
    BATTERING_RAM("battering_ram", "", null, "", Style.NONE, 90D, 0.15D, 0, 0D, 0F, 0F, 0x8C5A2B, 0xE8E4D4, false, "", 1.5F, 1.6F, 150, 100, 0F, 0F, 0F, "siege", "siege_ram"),
    CAPPED_RAM("capped_ram", "", null, "", Style.NONE, 102D, 0.155D, 0, 0D, 0F, 0F, 0xA8743A, 0xE8E4D4, false, "", 1.5F, 1.7F, 165, 100, 0F, 0F, 0F, "siege", "siege_ram"),
    SIEGE_RAM("siege_ram", "", null, "", Style.NONE, 138D, 0.16D, 0, 0D, 0F, 0F, 0xC9A24B, 0xE8E4D4, false, "", 1.6F, 1.8F, 185, 100, 0F, 0F, 0F, "siege", "siege_ram"),
    FORK_CART("fork_cart", "", null, "", Style.NONE, 60D, 0.17D, 0, 0D, 0F, 0F, 0xB5473A, 0xE8E4D4, false, "", 1.5F, 1.6F, 95, 90, 0F, 0F, 0F, "siege", "siege_ram", "siege_fork"),
    HEAVY_FORK_CART("heavy_fork_cart", "", null, "", Style.NONE, 80D, 0.175D, 0, 0D, 0F, 0F, 0x8E2A20, 0xE8E4D4, false, "", 1.6F, 1.7F, 115, 90, 0F, 0F, 0F, "siege", "siege_ram", "siege_fork"),
    MANGONEL("mangonel", "", null, "", Style.BOULDER, 28D, 0.18D, 120, 14D, 1.5F, 0F, 0x3A6FB5, 0xE8E4D4, false, "", 1.5F, 1.5F, 35, 120, 24F, 8F, 2.6F, "siege", "siege_artillery"),
    ONAGER("onager", "", null, "", Style.BOULDER, 34D, 0.18D, 120, 19D, 1.5F, 0F, 0x2F5FA0, 0xE8E4D4, false, "", 1.6F, 1.6F, 48, 120, 27F, 8F, 3.2F, "siege", "siege_artillery"),
    SIEGE_ONAGER("siege_onager", "", null, "", Style.BOULDER, 40D, 0.18D, 120, 26D, 1.5F, 0F, 0x244A85, 0xE8E4D4, false, "", 1.7F, 1.7F, 66, 120, 27F, 8F, 3.9F, "siege", "siege_artillery"),
    SCORPION("scorpion", "", null, "", Style.BOLT, 22D, 0.195D, 72, 2.4D, 3.2F, 1F, 0x9B3A8C, 0xE8E4D4, false, "", 1.3F, 1.4F, 4, 72, 24F, 0F, 0F, "siege", "siege_bolt"),
    HEAVY_SCORPION("heavy_scorpion", "", null, "", Style.BOLT, 33D, 0.195D, 72, 3.1D, 3.4F, 1F, 0x7E2A72, 0xE8E4D4, false, "", 1.4F, 1.5F, 5, 72, 24F, 0F, 0F, "siege", "siege_bolt"),
    BOMBARD_CANNON("bombard_cannon", "", null, "", Style.BOULDER, 45D, 0.2D, 130, 22D, 2.0F, 0F, 0x4A4F58, 0xE8E4D4, false, "", 1.5F, 1.4F, 95, 130, 41F, 13F, 1.5F, "siege", "siege_artillery", "siege_cannon"),
    TREBUCHET("trebuchet", "", null, "", Style.BOULDER, 84D, 0.15D, 200, 14D, 1.5F, 0F, 0x7A5A34, 0xE8E4D4, false, "", 1.9F, 2.2F, 175, 200, 54F, 14F, 2.4F, "siege", "siege_artillery", "siege_trebuchet"),
    ROCKET_CART("rocket_cart", "", null, "", Style.BOLT, 26D, 0.18D, 110, 2.2D, 1.8F, 1F, 0xC0392B, 0xE8E4D4, false, "", 1.7F, 1.8F, 2, 110, 24F, 0F, 0F, "siege", "siege_rocket"),
    HEAVY_ROCKET_CART("heavy_rocket_cart", "", null, "", Style.BOLT, 36D, 0.18D, 105, 2.8D, 1.8F, 1F, 0x8E1F14, 0xE8E4D4, false, "", 1.8F, 1.9F, 3, 105, 24F, 0F, 0F, "siege", "siege_rocket"),
    WAGON_LAAGER("wagon_laager", "", null, "", Style.NONE, 260D, 0.17D, 0, 0D, 0F, 0F, 0x6B4A2B, 0xE8E4D4, false, "", 2.0F, 1.5F, 0, 100, 0F, 0F, 0F, "siege", "siege_wagon"),
    OIL_SMITHY("oil_smithy", "", null, "", Style.BOULDER, 30D, 0.19D, 100, 0D, 1.5F, 0F, 0xD9622B, 0xE8E4D4, false, "", 1.5F, 1.6F, 0, 100, 16F, 3F, 4.2F, "siege", "siege_artillery", "siege_oil"),
    FISHING_SHIP("fishing_ship", "", null, "", Style.NONE, 15D, 0.29D, 0, 0D, 0F, 0F, 0x5C8FB0, 0xE8E4D4, false, "", 1.8F, 2.0F, 0, 0, 0F, 0F, 0F, "ship", "ship_fishing"),
    GALLEY("galley", "", null, "", Style.BOW, 40D, 0.3D, 50, 3.0D, 1.9F, 4F, 0x4A7FB5, 0xE8E4D4, false, "", 2.2F, 2.4F, 0, 0, 20F, 0F, 0F, "ship", "ship_ranged"),
    WAR_GALLEY("war_galley", "", null, "", Style.BOW, 45D, 0.3D, 50, 3.5D, 2.0F, 3F, 0x3A6CA0, 0xE8E4D4, false, "", 2.2F, 2.4F, 0, 0, 22F, 0F, 0F, "ship", "ship_ranged"),
    GALLEON("galleon", "", null, "", Style.BOW, 55D, 0.3D, 50, 4.0D, 2.1F, 2F, 0x2A5488, 0xE8E4D4, false, "", 2.4F, 2.8F, 0, 0, 24F, 0F, 0F, "ship", "ship_ranged"),
    FIRE_GALLEY("fire_galley", "", null, "", Style.NONE, 30D, 0.31D, 0, 2.0D, 0F, 0F, 0xC8532A, 0xE8E4D4, false, "", 2.2F, 2.4F, 0, 0, 0F, 0F, 0F, "ship", "ship_fire"),
    FIRE_SHIP("fire_ship", "", null, "", Style.NONE, 33D, 0.31D, 0, 2.5D, 0F, 0F, 0xB03E1E, 0xE8E4D4, false, "", 2.2F, 2.4F, 0, 0, 0F, 0F, 0F, "ship", "ship_fire"),
    FAST_FIRE_SHIP("fast_fire_ship", "", null, "", Style.NONE, 40D, 0.33D, 0, 3.0D, 0F, 0F, 0x8E2A14, 0xE8E4D4, false, "", 2.4F, 2.8F, 0, 0, 0F, 0F, 0F, "ship", "ship_fire"),
    HULK("hulk", "", null, "", Style.NONE, 28D, 0.32D, 0, 3.0D, 0F, 0F, 0x8C6A3A, 0xE8E4D4, false, "", 2.2F, 2.4F, 0, 0, 0F, 0F, 0F, "ship", "ship_hulk"),
    WAR_HULK("war_hulk", "", null, "", Style.NONE, 34D, 0.32D, 0, 3.5D, 0F, 0F, 0x75562C, 0xE8E4D4, false, "", 2.2F, 2.4F, 0, 0, 0F, 0F, 0F, "ship", "ship_hulk"),
    CARRACK("carrack", "", null, "", Style.NONE, 40D, 0.32D, 0, 4.0D, 0F, 0F, 0x5E4320, 0xE8E4D4, false, "", 2.4F, 2.8F, 0, 0, 0F, 0F, 0F, "ship", "ship_hulk"),
    TRANSPORT_SHIP("transport_ship", "", null, "", Style.NONE, 35D, 0.27D, 0, 0D, 0F, 0F, 0x6E7F8A, 0xE8E4D4, false, "", 2.4F, 2.8F, 0, 0, 0F, 0F, 0F, "ship", "ship_transport"),
    CATAPULT_GALLEON("catapult_galleon", "", null, "", Style.BOULDER, 45D, 0.26D, 140, 12D, 1.5F, 0F, 0x7A5A34, 0xE8E4D4, false, "", 2.4F, 2.8F, 30, 140, 20F, 5F, 2.2F, "ship", "siege", "siege_artillery", "ship_siege"),
    CANNON_GALLEON("cannon_galleon", "", null, "", Style.BOULDER, 45D, 0.26D, 130, 16D, 1.5F, 0F, 0x4A4F58, 0xE8E4D4, false, "", 2.4F, 2.8F, 48, 130, 22F, 5F, 2.4F, "ship", "siege", "siege_artillery", "siege_cannon", "ship_siege"),
    LONGSHIP("longship", "", null, "", Style.BOW, 44D, 0.33D, 55, 3.5D, 2.0F, 3F, 0x7A4A2A, 0xE8E4D4, false, "", 2.0F, 2.4F, 0, 0, 20F, 0F, 0F, "ship", "ship_ranged", "ship_longship"),
    ELITE_LONGSHIP("elite_longship", "", null, "", Style.BOW, 54D, 0.33D, 55, 4.0D, 2.1F, 2F, 0x5A3418, 0xD9B45A, false, "", 2.0F, 2.4F, 0, 0, 22F, 0F, 0F, "ship", "ship_ranged", "ship_longship"),
    ELITE_CANNON_GALLEON("elite_cannon_galleon", "", null, "", Style.BOULDER, 60D, 0.26D, 120, 20D, 1.5F, 0F, 0x2E3138, 0xD9B45A, false, "", 2.6F, 3.0F, 62, 120, 24F, 5F, 2.8F, "ship", "siege", "siege_artillery", "siege_cannon", "ship_siege"),
    DROMON("dromon", "", null, "", Style.BOULDER, 42D, 0.26D, 150, 10D, 1.5F, 0F, 0x8A6A44, 0xE8E4D4, false, "", 2.4F, 2.8F, 22, 150, 20F, 4F, 3.4F, "ship", "siege", "siege_artillery", "ship_siege"),
    LOU_CHUAN("lou_chuan", "", null, "", Style.BOULDER, 75D, 0.24D, 120, 14D, 1.5F, 0F, 0xB0442C, 0xD9B45A, false, "", 2.6F, 3.0F, 40, 120, 26F, 5F, 2.4F, "ship", "siege", "siege_artillery", "ship_siege", "ship_lou_chuan"),
    CAMARA("camara", "", null, "", Style.NONE, 22D, 0.36D, 0, 2.5D, 0F, 0F, 0x6A7A4A, 0xE8E4D4, false, "", 1.8F, 2.0F, 0, 0, 0F, 0F, 0F, "ship", "ship_camara"),
    DRAGON_SHIP("dragon_ship", "", null, "", Style.NONE, 48D, 0.33D, 0, 3.6D, 0F, 0F, 0x9C2A18, 0xE8E4D4, false, "", 2.4F, 2.8F, 0, 0, 0F, 0F, 0F, "ship", "ship_fire");

    /** Kiểu bắn xa: tầm bắn (block) và độ nâng đường đạn. NONE = cận chiến. */
    public enum Style {
        NONE(0.0F, 0.0D), BOW(18.0F, 0.2D), LONGBOW(24.0F, 0.25D), CROSSBOW(18.0F, 0.15D), JAVELIN(12.0F, 0.2D), AXE(15.0F, 0.12D), CANNON(16.0F, 0.1D),
        BOULDER(24.0F, 0.0D), BOLT(24.0F, 0.02D);

        public final float range;
        public final double arc;

        Style(float range, double arc) {
            this.range = range;
            this.arc = arc;
        }
    }

    public final String id;
    public final String weapon;
    public final String offhand;       // null = không có khiên
    public final String armor;
    public final Style style;
    public final double health;
    public final double speed;
    public final int shootInterval;    // tick giữa hai phát bắn
    public final double projDamage;
    public final float projSpeed;
    public final float spread;
    public final int eggBackground;
    public final int eggSpots;
    public final boolean mounted;      // spawn là có ngựa
    public final String horseArmor;    // "", leather, iron, gold, diamond
    public final float width, height;  // hitbox (lính người 0.6 x 1.95; siege lớn hơn)
    public final int buildingDamage;   // sát thương mỗi đòn lên công trình (vũ khí công thành; 0 = không đánh công trình)
    public final int reloadTicks;      // hồi chiêu đòn công thành (tick)
    public final float reach;          // tầm bắn riêng (block) của vũ khí công thành; 0 = theo Style
    public final float minReach;       // tầm tối thiểu (block): gần hơn thì không bắn được (Mangonel, Bombard Cannon)
    public final float blast;          // bán kính nổ (block) của đạn Mangonel / Onager / Bombard Cannon
    public final Set<String> tags;     // nhóm đơn vị, dùng cho bonus nền văn minh

    UnitType(String id, String weapon, String offhand, String armor, Style style, double health, double speed,
             int shootInterval, double projDamage, float projSpeed, float spread, int eggBackground, int eggSpots,
             boolean mounted, String horseArmor, float width, float height, int buildingDamage, int reloadTicks, float reach, float minReach, float blast, String... tags) {
        this.id = id;
        this.weapon = weapon;
        this.offhand = offhand;
        this.armor = armor;
        this.style = style;
        this.health = health;
        this.speed = speed;
        this.shootInterval = shootInterval;
        this.projDamage = projDamage;
        this.projSpeed = projSpeed;
        this.spread = spread;
        this.eggBackground = eggBackground;
        this.eggSpots = eggSpots;
        this.mounted = mounted;
        this.horseArmor = horseArmor;
        this.width = width;
        this.height = height;
        this.buildingDamage = buildingDamage;
        this.reloadTicks = reloadTicks;
        this.reach = reach;
        this.minReach = minReach;
        this.blast = blast;
        this.tags = Set.of(tags);
    }

    public boolean isRanged() { return style != Style.NONE; }

    public boolean isSiege() { return tags.contains("siege"); }

    /** Tầm bắn của đơn vị (block): riêng nếu có, không thì theo kiểu bắn. */
    public float range() { return reach > 0F ? reach : style.range; }

    public static UnitType byId(String id) {
        for (UnitType t : values()) if (t.id.equals(id)) return t;
        throw new IllegalArgumentException("Đơn vị không tồn tại: " + id);
    }
}

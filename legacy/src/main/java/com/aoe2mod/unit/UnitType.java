package com.aoe2mod.unit;

import java.util.Set;

/**
 * Danh sách đơn vị lính triệu hồi được. FILE SINH TỰ ĐỘNG từ tools/aoe2_sets.py (UNITS) bằng
 * tools/gen_units.py: đừng sửa tay. Vũ khí/khiên/giáp tra theo tên item của mod (aoe2:<tên>).
 */
public enum UnitType {
    RAIDER("raider", "raider_spear", "minecraft:torch", "raider", Style.NONE, 19D, 0.28D, 0, 0D, 0F, 0F, 0x8B6B4A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    PILLAGER("pillager", "pillager_crossbow", null, "pillager", Style.CROSSBOW, 18D, 0.27D, 50, 2.0D, 2.1F, 3F, 0x8FA82E, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    // v679: Llama (Villager Stable, khạc nhổ tầm trung) và Camel Rider (Illager Stable, Vindicator cưỡi Camel)
    LLAMA("llama", "", null, "", Style.SPIT, 28D, 0.30D, 34, 3.0D, 1.1F, 5F, 0xC09E7D, 0x995F40, false, "", 0.9F, 1.87F, 0, 0, 0F, 0F, 0F, "cavalry_archer"),
    CAMEL_RIDER("camel_rider", "minecraft:iron_axe", null, "", Style.NONE, 42D, 0.31D, 0, 0D, 0F, 0F, 0xE0B060, 0x6A4A2A, false, "", 1.3F, 2.6F, 0, 0, 0F, 0F, 0F, "cavalry"),
    MOUNTED_CROSSBOWMAN("mounted_crossbowman", "mounted_crossbowman_crossbow", null, "mounted_crossbowman", Style.CROSSBOW, 24D, 0.3D, 46, 2.0D, 2.1F, 4F, 0x2F72C8, 0xE8E4D4, true, "leather", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry_archer"),
    KNIGHT("knight", "minecraft:iron_sword", "minecraft:shield", "knight", Style.NONE, 34D, 0.3D, 0, 0D, 0F, 0F, 0x4B3F9A, 0xE8E4D4, true, "iron", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry"),
    ASHIGARU("ashigaru", "ashigaru_musket", null, "ashigaru", Style.CANNON, 22D, 0.27D, 60, 7.2D, 4.2F, 3F, 0x3A3F4B, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cannoneer"),
    ROCKET_SOLDIER("rocket_soldier", "rocket_soldier_cannon", null, "rocket_soldier", Style.CANNON, 20D, 0.27D, 70, 9.0D, 4.2F, 1F, 0x4A5568, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cannoneer"),
    SWORDMAN("swordman", "minecraft:iron_sword", "minecraft:shield", "man_at_arms", Style.NONE, 26D, 0.27D, 0, 0D, 0F, 0F, 0x3D63B8, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    // v786: Militia = dân làng được gọi lên (Call to Arms như RoN), cần Governor Center; không luyện ở công trình nào
    MILITIA("militia", "militia_mace", "militia_shield", "militia", Style.NONE, 30D, 0.28D, 0, 0D, 0F, 0F, 0x6B7FA6, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    AXEMAN("axeman", "axeman_battleaxe", null, "axe_raider", Style.NONE, 23D, 0.28D, 0, 0D, 0F, 0F, 0xB8603D, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    FIELD_MEDIC("field_medic", "minecraft:golden_carrot", null, "monk", Style.NONE, 16D, 0.23D, 0, 0D, 0F, 0F, 0xE0A030, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "monk"),
    EVOKER("evoker", "minecraft:blaze_rod", null, "", Style.MAGIC, 40D, 0.25D, 50, 3.0D, 1.6F, 2F, 0x8A3DB8, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "mage"),
    IRON_GOLEM("iron_golem", "", null, "iron_golem", Style.NONE, 120D, 0.2D, 0, 9.0D, 0F, 0F, 0xB9B9B0, 0xE8E4D4, false, "", 1.4F, 2.7F, 0, 0, 0F, 0F, 0F, "infantry", "golem"),
    SKELETON_ARCHER("skeleton_archer", "minecraft:bow", null, "skeleton_archer", Style.BOW, 14D, 0.28D, 44, 2.0D, 1.7F, 6F, 0xC9C5B0, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    ELF_WARDEN("elf_warden", "minecraft:iron_sword", null, "", Style.NONE, 24D, 0.28D, 0, 0D, 0F, 0F, 0x4E8F4A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ELF_RANGER("elf_ranger", "minecraft:bow", null, "", Style.BOW, 17D, 0.28D, 46, 2.2D, 1.8F, 6F, 0x2E6B3A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    WOLF("wolf", "", null, "", Style.NONE, 12D, 0.4D, 0, 1.2D, 0F, 0F, 0xB8B2A6, 0xE8E4D4, false, "", 0.6F, 0.85F, 0, 0, 0F, 0F, 0F, "scout"),
    GYRODYNE("gyrodyne", "", null, "", Style.CANNON, 34D, 0.30D, 18, 2.6D, 2.6F, 3F, 0x9A7A4A, 0xE8E4D4, false, "", 1.6F, 1.3F, 0, 0, 0F, 0F, 0F, "air", "gyro"),
    AIRSHIP("airship", "", null, "", Style.NONE, 60D, 0.14D, 0, 9.0D, 0F, 0F, 0x4A4A52, 0xB04A3A, false, "", 2.2F, 2.8F, 0, 0, 0F, 0F, 0F, "air", "bomber"),
    // v618: khung đơn vị Nether (chỉ số + tên; chưa có công trình luyện, chưa có civ chơi được)
    PIGLIN_GRUNT("piglin_grunt", "minecraft:golden_sword", null, "", Style.NONE, 26D, 0.27D, 0, 0D, 0F, 0F, 0xB5713C, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    PIGLIN_HEADHUNTER("piglin_headhunter", "minecraft:trident", null, "", Style.JAVELIN, 18D, 0.28D, 28, 2.4D, 1.5F, 4F, 0xB5713C, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    PIGLIN_MARKSMAN("piglin_marksman", "minecraft:crossbow", null, "", Style.CROSSBOW, 16D, 0.27D, 46, 2.0D, 2.1F, 3F, 0xB5713C, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    PIGLIN_BRUTE("piglin_brute", "minecraft:golden_axe", null, "", Style.NONE, 40D, 0.26D, 0, 0D, 0F, 0F, 0x8A4B2A, 0xE8E4D4, false, "", 0.7F, 2.0F, 0, 0, 0F, 0F, 0F, "infantry"),
    HOGLIN("hoglin", "", null, "", Style.NONE, 32D, 0.34D, 0, 0D, 0F, 0F, 0x8A5A3A, 0xE8E4D4, false, "", 1.3F, 1.4F, 0, 0, 0F, 0F, 0F, "cavalry"),
    STRAY("stray", "minecraft:bow", null, "", Style.BOW, 14D, 0.28D, 44, 2.0D, 1.7F, 6F, 0xA9C7D0, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    STRAY_GOAT("stray_goat", "minecraft:bow", null, "", Style.BOW, 20D, 0.33D, 44, 2.0D, 1.7F, 6F, 0xA9C7D0, 0xE8E4D4, false, "", 0.9F, 2.1F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    WINDCALLER("windcaller", "minecraft:feather", null, "", Style.MAGIC, 32D, 0.28D, 60, 3.6D, 1.6F, 2F, 0x7FB3C8, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "mage"),
    WIZARD("wizard", "minecraft:blaze_rod", null, "", Style.MAGIC, 28D, 0.26D, 50, 3.2D, 1.6F, 2F, 0x2F4FA8, 0xE8E4D4, false, "", 0.65F, 2.2F, 0, 0, 0F, 0F, 0F, "mage"),
    WITHER_SKELETON("wither_skeleton", "minecraft:stone_sword", null, "", Style.NONE, 34D, 0.28D, 0, 0D, 0F, 0F, 0x1C1C1C, 0xE8E4D4, false, "", 0.7F, 2.4F, 0, 0, 0F, 0F, 0F, "infantry"),
    BLAZE("blaze", "", null, "", Style.CANNON, 24D, 0.28D, 16, 2.6D, 2.6F, 3F, 0xF5A300, 0xE8E4D4, false, "", 0.6F, 1.8F, 0, 0, 0F, 0F, 0F, "air", "flyer"),
    GHAST("ghast", "", null, "", Style.CANNON, 50D, 0.16D, 24, 7.0D, 3.6F, 2F, 0xF2F2F2, 0xE8E4D4, false, "", 4.0F, 4.0F, 0, 0, 0F, 0F, 0F, "air", "flyer"),
    // v771: RoN Marauder (Military Portal) and Strider (Central Portal, walks on lava)
    MARAUDER("marauder", "", null, "", Style.NONE, 140D, 0.28D, 0, 0D, 0F, 0F, 0xA03C1E, 0xE8E4D4, false, "", 1.4F, 2.7F, 0, 0, 0F, 0F, 0F, "infantry"),
    STRIDER("strider", "", null, "", Style.NONE, 30D, 0.32D, 0, 0.5D, 0F, 0F, 0xA83A2A, 0xE8E4D4, false, "", 0.9F, 1.7F, 0, 0, 0F, 0F, 0F, "scout", "lava_walker"),
    MAGMA_CUBE("magma_cube", "", null, "", Style.NONE, 50D, 0.25D, 0, 0D, 0F, 0F, 0x3A1A10, 0xE8E4D4, false, "", 1.04F, 1.04F, 0, 0, 0F, 0F, 0F, "infantry"),
    BAT("bat", "", null, "", Style.NONE, 10D, 0.28D, 0, 0.0D, 0F, 0F, 0x3B2F4A, 0xE8E4D4, false, "", 0.5F, 0.9F, 0, 0, 0F, 0F, 0F, "scout", "air", "flyer"),   // v914 RoN Bat (Mausoleum): flying spy, does not fight
    PHANTOM("phantom", "", null, "", Style.NONE, 14D, 0.38D, 0, 2.0D, 0F, 0F, 0x43518A, 0x88FF00, false, "", 1.0F, 0.6F, 0, 0, 0F, 0F, 0F, "air", "flyer"),
    ZOMBIE("zombie", "", null, "zombie", Style.NONE, 22D, 0.25D, 0, 0D, 0F, 0F, 0x4F8A4A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    HUSK("husk", "minecraft:stone_sword", null, "husk", Style.NONE, 28D, 0.26D, 0, 0D, 0F, 0F, 0xB89B5E, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    // v815: RoN units
    DROWNED("drowned", "", null, "zombie", Style.NONE, 22D, 0.25D, 0, 0D, 0F, 0F, 0x56C1A6, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ZOGLIN("zoglin", "", null, "", Style.NONE, 26D, 0.33D, 0, 0D, 0F, 0F, 0xC67E78, 0xE8E4D4, false, "", 1.3F, 1.4F, 0, 0, 0F, 0F, 0F, "cavalry"),
    SILVERFISH("silverfish", "", null, "", Style.NONE, 4D, 0.25D, 0, 0D, 0F, 0F, 0x6E6E6E, 0xE8E4D4, false, "", 0.4F, 0.3F, 0, 0, 0F, 0F, 0F, "monster"),
    BABY_HOGLIN("baby_hoglin", "", null, "", Style.NONE, 9D, 0.33D, 0, 0.5D, 0F, 0F, 0x8A5A3A, 0xE8E4D4, false, "", 0.65F, 0.7F, 0, 0, 0F, 0F, 0F, "scout"),
    WITHERBORN("witherborn", "minecraft:stone_sword", null, "", Style.NONE, 51D, 0.28D, 0, 0D, 0F, 0F, 0x2A2A2A, 0xE8E4D4, false, "", 0.8F, 2.8F, 0, 0, 0F, 0F, 0F, "infantry", "hero"),
    BOOMHAND_GUNNER("boomhand_gunner", "", null, "", Style.CANNON, 48D, 0.27D, 90, 10.0D, 3.4F, 5F, 0x6B4A2A, 0xD08A2A, false, "", 1.0F, 2.6F, 0, 0, 0F, 0F, 0F, "cannoneer"),     // v820: Villager Castle (max 3); model by @yair (CC BY)
    BONECRACK_CRAWLER("bonecrack_crawler", "", null, "", Style.NONE, 34D, 0.35D, 0, 0D, 0F, 0F, 0xB8B0A0, 0xE8E4D4, false, "", 1.2F, 1.4F, 0, 0, 0F, 0F, 0F, "infantry"),     // v818: model by @yair (CC BY)
    FLITTERMASS_SWARM("flittermass_swarm", "", null, "", Style.NONE, 45D, 0.24D, 0, 0D, 0F, 0F, 0x3A3446, 0xE8E4D4, false, "", 1.3F, 2.0F, 0, 0, 0F, 0F, 0F, "infantry"),   // v818: model by @yair (CC BY)
    ZOMBIE_BRUTE("zombie_brute", "brute_warhammer", null, "zombie_brute", Style.NONE, 55D, 0.22D, 0, 0D, 0F, 0F, 0x4F6B3A, 0xE8E4D4, false, "", 0.9F, 2.5F, 0, 0, 0F, 0F, 0F, "infantry"),
    WITCH("witch", "witch_flask", null, "witch", Style.JAVELIN, 40D, 0.25D, 32, 1.8D, 1.2F, 3F, 0x6A3D8C, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "witch"),
    SLIME("slime", "", null, "slime", Style.NONE, 50D, 0.25D, 0, 0D, 0F, 0F, 0x6DBE5A, 0xE8E4D4, false, "", 1.04F, 1.04F, 0, 0, 0F, 0F, 0F, "monster"),
    SLIME_SMALL("slime_small", "", null, "slime_small", Style.NONE, 15D, 0.25D, 0, 0D, 0F, 0F, 0x8FD47A, 0xE8E4D4, false, "", 0.52F, 0.52F, 0, 0, 0F, 0F, 0F, "monster"),
    SPIDER("spider", "", null, "spider", Style.NONE, 22D, 0.33D, 0, 0D, 0F, 0F, 0x3A2E2A, 0xE8E4D4, false, "", 1.4F, 0.9F, 0, 0, 0F, 0F, 0F, "monster"),
    CAVE_SPIDER("cave_spider", "", null, "cave_spider", Style.NONE, 16D, 0.33D, 0, 0D, 0F, 0F, 0x1F5A5C, 0xE8E4D4, false, "", 0.7F, 0.5F, 0, 0, 0F, 0F, 0F, "monster"),
    CREEPER("creeper", "", null, "creeper", Style.NONE, 20D, 0.27D, 0, 0D, 0F, 0F, 0x4CA03A, 0xE8E4D4, false, "", 0.6F, 1.7F, 0, 0, 0F, 0F, 0F, "monster"),
    GILDED_TUSKER("gilded_tusker", "", null, "", Style.BOLT, 40D, 0.2D, 90, 14D, 3.0F, 0.4F, 0xD9A21B, 0xE8E4D4, false, "", 2.2F, 2.0F, 30, 90, 26F, 0F, 0F, "siege"),   // v797: Piglin ballista
    LAVA_TANK("lava_tank", "", null, "", Style.CANNON, 80D, 0.2D, 12, 1.2D, 1.0F, 0F, 0xD0501A, 0xE8E4D4, false, "", 2.4F, 2.2F, 0, 0, 0F, 0F, 0F, "flame_tank"),   // v827: Nether flame tank (Piglin Lava Tank, owner-supplied AI-made model)
    NORDIC_TROOPS("nordic_troops", "nordic_battleaxe", "minecraft:shield", "", Style.NONE, 36D, 0.28D, 0, 0D, 0F, 0F, 0x5E6B73, 0xB8603D, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),   // v907: Illager Woodland Mansion: throws a javelin every 20 s, then fights with the battleaxe, vanilla shield
    WAR_BEAR("war_bear", "", null, "", Style.NONE, 220D, 0.3D, 0, 0D, 0F, 0F, 0x5A3A22, 0x8A6A3A, false, "", 1.7F, 1.9F, 0, 0, 0F, 0F, 0F, "cavalry"),   // v904: model "Bramblehide Bear" by @yair (CC BY)
    RAVAGER("ravager", "", null, "", Style.NONE, 110D, 0.25D, 0, 4.0D, 0F, 0F, 0x5B5149, 0xE8E4D4, false, "", 1.6F, 2.2F, 0, 0, 0F, 0F, 0F, "cavalry"),   // v909: RoN Ravager: Illager Keep, carries a Pillager / Evoker (Ravager Cavalry research)
    BATTERING_RAM("battering_ram", "", null, "", Style.NONE, 90D, 0.25D, 0, 0D, 0F, 0F, 0x8C5A2B, 0xE8E4D4, false, "", 1.5F, 1.6F, 150, 100, 0F, 0F, 0F, "siege", "siege_ram"),
    MOUNTED_CATAPULT("mounted_catapult", "", null, "", Style.BOULDER, 28D, 0.18D, 120, 14D, 1.5F, 0F, 0x3A6FB5, 0xE8E4D4, false, "", 1.5F, 1.5F, 35, 120, 24F, 8F, 2.6F, "siege", "siege_artillery"),
    BOMBARD_CANNON("bombard_cannon", "", null, "", Style.BOULDER, 45D, 0.2D, 130, 22D, 2.0F, 0F, 0x4A4F58, 0xE8E4D4, false, "", 1.5F, 1.4F, 95, 130, 41F, 13F, 1.5F, "siege", "siege_artillery", "siege_cannon"),
    CORPSE_WAGON("corpse_wagon", "", null, "", Style.BOULDER, 30D, 0.17D, 110, 8D, 1.4F, 0F, 0x4E5B2E, 0xE8E4D4, false, "", 1.5F, 1.6F, 40, 110, 22F, 5F, 2.4F, "siege", "siege_artillery", "siege_corpse");

    /** Kiểu bắn xa: tầm bắn (block) và độ nâng đường đạn. NONE = cận chiến. */
    public enum Style {
        NONE(0.0F, 0.0D), BOW(18.0F, 0.2D), LONGBOW(24.0F, 0.25D), CROSSBOW(18.0F, 0.15D), JAVELIN(12.0F, 0.2D), AXE(15.0F, 0.12D), CANNON(16.0F, 0.1D),
        BOULDER(24.0F, 0.0D), BOLT(24.0F, 0.02D), SPIT(14.0F, 0.12D), MAGIC(20.0F, 0.03D);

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
    public final float minReach;       // tầm tối thiểu (block): gần hơn thì không bắn được (Mounted Catapult, Bombard Cannon)
    public final float blast;          // bán kính nổ (block) của đạn Mounted Catapult / Onager / Bombard Cannon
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
        throw new IllegalArgumentException("Unit does not exist: " + id);
    }
}

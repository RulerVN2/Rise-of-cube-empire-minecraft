package com.aoe2mod.unit;

import java.util.Set;

/**
 * Danh sách đơn vị lính triệu hồi được. FILE SINH TỰ ĐỘNG từ tools/aoe2_sets.py (UNITS) bằng
 * tools/gen_units.py: đừng sửa tay. Vũ khí/khiên/giáp tra theo tên item của mod (aoe2:<tên>).
 */
public enum UnitType {
    MILITIA("militia", "minecraft:stone_sword", "minecraft:shield", "militia", Style.NONE, 22D, 0.27D, 0, 0D, 0F, 0F, 0x3D63B8, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    MAN_AT_ARMS("man_at_arms", "minecraft:iron_sword", "minecraft:shield", "man_at_arms", Style.NONE, 26D, 0.27D, 0, 0D, 0F, 0F, 0xB83D3D, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    LONG_SWORDSMAN("long_swordsman", "minecraft:iron_sword", "minecraft:shield", "long_swordsman", Style.NONE, 30D, 0.27D, 0, 0D, 0F, 0F, 0xE08A2E, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    RAIDER("raider", "minecraft:stone_sword", "minecraft:torch", "raider", Style.NONE, 19D, 0.28D, 0, 0D, 0F, 0F, 0x8B6B4A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    CAVALIER("cavalier", "minecraft:iron_sword", "minecraft:shield", "cavalier", Style.NONE, 40D, 0.3D, 0, 0D, 0F, 0F, 0x3B5BAA, 0xE8E4D4, true, "iron", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry"),
    MONK("monk", "minecraft:stick", null, "monk", Style.NONE, 16D, 0.23D, 0, 0D, 0F, 0F, 0xE0A030, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "monk"),
    CROSSBOWMAN("crossbowman", "crossbowman_crossbow", null, "crossbowman", Style.CROSSBOW, 18D, 0.27D, 50, 2.0D, 2.1F, 3F, 0x8FA82E, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    MOUNTED_CROSSBOWMAN("mounted_crossbowman", "mounted_crossbowman_crossbow", null, "mounted_crossbowman", Style.CROSSBOW, 24D, 0.3D, 46, 2.0D, 2.1F, 4F, 0x2F72C8, 0xE8E4D4, true, "leather", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry_archer"),
    KNIGHT("knight", "minecraft:iron_sword", "minecraft:shield", "knight", Style.NONE, 34D, 0.3D, 0, 0D, 0F, 0F, 0x4B3F9A, 0xE8E4D4, true, "iron", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry"),
    HAND_CANNONEER("hand_cannoneer", "hand_cannoneer_cannon", null, "hand_cannoneer", Style.CANNON, 20D, 0.27D, 70, 9.0D, 4.2F, 1F, 0x4A5568, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cannoneer"),
    ASHIGARU("ashigaru", "ashigaru_musket", null, "ashigaru", Style.CANNON, 22D, 0.27D, 60, 7.2D, 4.2F, 3F, 0x3A3F4B, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cannoneer"),
    PALADIN("paladin", "minecraft:diamond_sword", "minecraft:shield", "paladin", Style.NONE, 44D, 0.3D, 0, 0D, 0F, 0F, 0x1F3A8A, 0xE8E4D4, true, "diamond", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "cavalry"),
    SWORDMAN("swordman", "minecraft:iron_sword", "minecraft:shield", "man_at_arms", Style.NONE, 26D, 0.27D, 0, 0D, 0F, 0F, 0x3D63B8, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    AXEMAN("axeman", "minecraft:iron_axe", null, "axe_raider", Style.NONE, 23D, 0.28D, 0, 0D, 0F, 0F, 0xB8603D, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    FIELD_MEDIC("field_medic", "minecraft:golden_carrot", null, "monk", Style.NONE, 16D, 0.23D, 0, 0D, 0F, 0F, 0xE0A030, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "monk"),
    SUMMONER("summoner", "minecraft:blaze_rod", null, "monk", Style.NONE, 16D, 0.23D, 0, 0D, 0F, 0F, 0x8A3DB8, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "monk"),
    IRON_GOLEM("iron_golem", "", null, "iron_golem", Style.NONE, 120D, 0.2D, 0, 9.0D, 0F, 0F, 0xB9B9B0, 0xE8E4D4, false, "", 1.4F, 2.7F, 0, 0, 0F, 0F, 0F, "infantry", "golem"),
    SKELETON_ARCHER("skeleton_archer", "skeleton_bow", null, "skeleton_archer", Style.BOW, 14D, 0.28D, 44, 2.0D, 1.7F, 6F, 0xC9C5B0, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "foot_archer"),
    HUSK("husk", "minecraft:stone_sword", null, "husk", Style.NONE, 28D, 0.26D, 0, 0D, 0F, 0F, 0xB89B5E, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    ZOMBIE_BRUTE("zombie_brute", "minecraft:iron_axe", null, "zombie_brute", Style.NONE, 55D, 0.22D, 0, 0D, 0F, 0F, 0x4F6B3A, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "infantry"),
    WITCH("witch", "witch_flask", null, "witch", Style.JAVELIN, 18D, 0.25D, 32, 1.8D, 1.2F, 3F, 0x6A3D8C, 0xE8E4D4, false, "", 0.6F, 1.95F, 0, 0, 0F, 0F, 0F, "witch"),
    SLIME("slime", "", null, "slime", Style.NONE, 30D, 0.24D, 0, 0D, 0F, 0F, 0x6DBE5A, 0xE8E4D4, false, "", 1.04F, 1.04F, 0, 0, 0F, 0F, 0F, "monster"),
    SLIME_SMALL("slime_small", "", null, "slime_small", Style.NONE, 8D, 0.26D, 0, 0D, 0F, 0F, 0x8FD47A, 0xE8E4D4, false, "", 0.52F, 0.52F, 0, 0, 0F, 0F, 0F, "monster"),
    SPIDER("spider", "", null, "spider", Style.NONE, 22D, 0.33D, 0, 0D, 0F, 0F, 0x3A2E2A, 0xE8E4D4, false, "", 1.4F, 0.9F, 0, 0, 0F, 0F, 0F, "monster"),
    CAVE_SPIDER("cave_spider", "", null, "cave_spider", Style.NONE, 16D, 0.33D, 0, 0D, 0F, 0F, 0x1F5A5C, 0xE8E4D4, false, "", 0.7F, 0.5F, 0, 0, 0F, 0F, 0F, "monster"),
    CREEPER("creeper", "", null, "creeper", Style.NONE, 20D, 0.27D, 0, 0D, 0F, 0F, 0x4CA03A, 0xE8E4D4, false, "", 0.6F, 1.7F, 0, 0, 0F, 0F, 0F, "monster"),
    BATTERING_RAM("battering_ram", "", null, "", Style.NONE, 90D, 0.15D, 0, 0D, 0F, 0F, 0x8C5A2B, 0xE8E4D4, false, "", 1.5F, 1.6F, 150, 100, 0F, 0F, 0F, "siege", "siege_ram"),
    CAPPED_RAM("capped_ram", "", null, "", Style.NONE, 102D, 0.155D, 0, 0D, 0F, 0F, 0xA8743A, 0xE8E4D4, false, "", 1.5F, 1.7F, 165, 100, 0F, 0F, 0F, "siege", "siege_ram"),
    MANGONEL("mangonel", "", null, "", Style.BOULDER, 28D, 0.18D, 120, 14D, 1.5F, 0F, 0x3A6FB5, 0xE8E4D4, false, "", 1.5F, 1.5F, 35, 120, 24F, 8F, 2.6F, "siege", "siege_artillery"),
    ONAGER("onager", "", null, "", Style.BOULDER, 34D, 0.18D, 120, 19D, 1.5F, 0F, 0x2F5FA0, 0xE8E4D4, false, "", 1.6F, 1.6F, 48, 120, 27F, 8F, 3.2F, "siege", "siege_artillery"),
    BOMBARD_CANNON("bombard_cannon", "", null, "", Style.BOULDER, 45D, 0.2D, 130, 22D, 2.0F, 0F, 0x4A4F58, 0xE8E4D4, false, "", 1.5F, 1.4F, 95, 130, 41F, 13F, 1.5F, "siege", "siege_artillery", "siege_cannon"),
    CORPSE_WAGON("corpse_wagon", "", null, "", Style.BOULDER, 30D, 0.17D, 110, 8D, 1.4F, 0F, 0x4E5B2E, 0xE8E4D4, false, "", 1.5F, 1.6F, 40, 110, 22F, 5F, 2.4F, "siege", "siege_artillery", "siege_corpse");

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

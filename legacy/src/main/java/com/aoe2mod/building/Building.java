package com.aoe2mod.building;

import com.aoe2mod.economy.AreaKind;

/** Ban đầu sinh bởi tools/gen_buildings.py; v752: khung chung trở lại cỡ v749, bộ Villager / Illager / Horde có khung riêng (VARIANT_FRAMES). Lõi công trình luôn nằm ở giữa mặt nền (ô giữa, y=0). */
public enum Building {
    LUMBER_CAMP("lumber_camp", 8, 7, 8, AreaKind.LUMBER_CAMP, 0, 75, 0, 0, 42),
    MINING_CAMP("mining_camp", 8, 7, 8, AreaKind.MINING_CAMP, 0, 75, 0, 0, 42),
    MILL("mill", 9, 10, 9, AreaKind.MILL, 0, 75, 75, 0, 39),
    TOWN_CENTER("town_center", 11, 12, 11, AreaKind.TOWN_CENTER, 0, 350, 250, 0, 50),
    HOUSE("house", 9, 9, 7, AreaKind.HOUSE, 0, 90, 0, 0, 21),
    BLACKSMITH("blacksmith", 10, 11, 11, AreaKind.BLACKSMITH, 0, 100, 300, 0, 45),
    MARKET("market", 15, 12, 11, AreaKind.MARKET, 0, 75, 75, 0, 50),
    SIEGE_WORKSHOP("siege_workshop", 15, 13, 13, AreaKind.SIEGE_WORKSHOP, 0, 150, 100, 0, 55),
    WATCH_TOWER("watch_tower", 7, 22, 7, AreaKind.WATCH_TOWER, 0, 100, 75, 0, 60),
    GUARD_TOWER("guard_tower", 7, 23, 7, AreaKind.GUARD_TOWER, 0, 150, 100, 0, 60),
    KEEP("keep", 11, 20, 11, AreaKind.KEEP, 0, 400, 300, 0, 63),
    UNIVERSITY("university", 15, 14, 13, AreaKind.UNIVERSITY, 0, 275, 125, 0, 39),
    BARRACKS("barracks", 10, 10, 11, AreaKind.BARRACKS, 0, 150, 0, 0, 48),
    STABLE("stable", 10, 9, 8, AreaKind.STABLE, 0, 150, 50, 0, 47),
    PALISADE_WALL("palisade_wall", 2, 4, 2, AreaKind.PALISADE_WALL, 0, 2, 0, 0, 30),
    STONE_WALL("stone_wall", 2, 5, 2, AreaKind.STONE_WALL, 0, 0, 5, 0, 32),
    FORTIFIED_WALL("fortified_wall", 2, 6, 2, AreaKind.FORTIFIED_WALL, 0, 0, 5, 0, 32),
    PALISADE_GATE("palisade_gate", 8, 7, 2, AreaKind.PALISADE_GATE, 0, 30, 0, 0, 30),
    STONE_GATE("stone_gate", 8, 8, 2, AreaKind.STONE_GATE, 0, 0, 30, 0, 32),
    // The Horde (thêm tay, không do gen_buildings.py sinh): mẫu khối từ tools/gen_horde_pack.py
    WITCH_HUT("witch_hut", 7, 13, 7, AreaKind.WITCH_HUT, 0, 200, 50, 0, 21),
    CRYPT("crypt", 10, 13, 10, AreaKind.CRYPT, 0, 150, 75, 0, 23),
    SWAMP_NEST("swamp_nest", 9, 8, 9, AreaKind.SWAMP_NEST, 0, 150, 75, 0, 40),
    // v612: cầu (dùng chung mọi phe), cho phép dựng trên nước; xây từng đoạn nối đuôi nhau
    // v619: Town Center của Nether (mẫu Nethergate Dark Nether 16x20x15)
    CENTRAL_PORTAL("central_portal", 16, 20, 15, AreaKind.TOWN_CENTER, 0, 350, 250, 0, 50),
    PORTAL_MILITARY("portal_military", 8, 7, 7, AreaKind.PORTAL_MILITARY, 0, 100, 0, 0, 48),
    HOGLIN_STABLE("hoglin_stable", 10, 6, 8, AreaKind.HOGLIN_STABLE, 0, 150, 50, 0, 47),
    BASTION("bastion", 9, 13, 9, AreaKind.BASTION, 0, 175, 150, 0, 55),                 // v811: RoN Bastion (nghiên cứu Brute / Headhunter / Marauder)
    WITHER_SHRINE("wither_shrine", 9, 9, 9, AreaKind.WITHER_SHRINE, 0, 150, 200, 0, 45),  // v811: RoN Wither Shrine
    BASALT_SPRINGS("basalt_springs", 10, 8, 9, AreaKind.BASALT_SPRINGS, 0, 150, 200, 0, 45),   // v811: RoN Basalt Springs
    IRON_GOLEM_BUILDING("iron_golem_building", 5, 5, 3, AreaKind.IRON_GOLEM, 0, 50, 250, 0, 25),   // v817: RoN Iron Golem (50 gỗ + 250 vàng), xây xong thì thành lính
    FLAME_SPIRE("flame_spire", 11, 13, 11, AreaKind.FLAME_SPIRE, 0, 150, 200, 0, 45),
    NETHER_HOUSE("nether_house", 13, 13, 9, AreaKind.NETHER_HOUSE, 0, 90, 0, 0, 50),
    PORTAL_BLUE("portal_blue", 8, 7, 7, AreaKind.HOUSE, 0, 75, 0, 0, 21),
    PORTAL_BASIC("portal_basic", 8, 7, 7, AreaKind.PORTAL_BASIC, 0, 75, 0, 0, 21),     // v664: cổng trơn như RoN, biến đổi thành Military / Civilian Portal
    FORTRESS("fortress", 11, 19, 11, AreaKind.FORTRESS, 0, 400, 300, 0, 70),
    DARK_TOWER("dark_tower", 11, 18, 11, AreaKind.DARK_TOWER, 0, 100, 75, 0, 60),     // v633: tháp phòng thủ Nether (mẫu Dark Wizard Tower)
    PORTAL("portal", 5, 7, 8, AreaKind.PORTAL, 0, 100, 0, 0, 42),
    BRIDGE("bridge", 3, 3, 9, AreaKind.BRIDGE, 0, 100, 0, 0, 14);

    public final String id;
    /** v619: Town Center của civ (Nether có Central Portal riêng, kích thước khác). */
    /** v837: like Reign of Nether, the bottom layer goes INTO the ground (origin = the ground block, not the block above). Only the Villager Governor Center for now: its bottom layer is grass / dirt / stone floor and stood one block high. */
    public static boolean sinks(Building b, String variant) { return b == MILL && "human".equals(variant); }
    public static Building townCenterFor(com.aoe2mod.civ.Civ civ) { return civ != null && "nether".equals(civ.id) ? CENTRAL_PORTAL : TOWN_CENTER; }
    public final int width, height, depth;
    /** v752: khung riêng theo bộ kiến trúc (Villager "human", Illager "nomad", The Horde "horde"; bộ 36 công trình tỉ lệ RoN).
     *  Sinh bởi tools/import_ron36.py; bộ khác / công trình không có trong bảng dùng khung chung width/height/depth. */
    private static final java.util.Map<String, java.util.Map<String, int[]>> VARIANT_FRAMES = java.util.Map.ofEntries(
        java.util.Map.entry("human", java.util.Map.ofEntries(
            java.util.Map.entry("town_center", new int[]{11, 11, 11}),
            java.util.Map.entry("house", new int[]{7, 9, 5}),
            java.util.Map.entry("lumber_camp", new int[]{6, 7, 6}),
            java.util.Map.entry("mining_camp", new int[]{6, 7, 6}),
            java.util.Map.entry("mill", new int[]{11, 13, 11}),   // v886: = the Polished model (11x12x11 + 1), so the placement check matches what you see
            java.util.Map.entry("barracks", new int[]{10, 9, 8}),
            java.util.Map.entry("stable", new int[]{9, 8, 10}),
            java.util.Map.entry("university", new int[]{7, 7, 7}),
            java.util.Map.entry("siege_workshop", new int[]{9, 10, 9}),
            java.util.Map.entry("blacksmith", new int[]{10, 10, 8}),
            java.util.Map.entry("watch_tower", new int[]{5, 14, 5}),
            java.util.Map.entry("guard_tower", new int[]{7, 14, 7}))),
        java.util.Map.entry("nomad", java.util.Map.ofEntries(
            java.util.Map.entry("town_center", new int[]{11, 12, 11}),
            java.util.Map.entry("house", new int[]{7, 7, 7}),
            java.util.Map.entry("lumber_camp", new int[]{7, 7, 7}),
            java.util.Map.entry("mining_camp", new int[]{7, 7, 7}),
            java.util.Map.entry("market", new int[]{9, 9, 9}),
            java.util.Map.entry("mill", new int[]{9, 9, 9}),   // v927: Loot Market (the Illager Mill) uses the Loot Market V1 model
            java.util.Map.entry("barracks", new int[]{11, 10, 9}),
            java.util.Map.entry("stable", new int[]{9, 7, 9}),
            java.util.Map.entry("university", new int[]{9, 11, 9}),
            java.util.Map.entry("siege_workshop", new int[]{11, 8, 9}),
            java.util.Map.entry("blacksmith", new int[]{9, 9, 9}),
            java.util.Map.entry("watch_tower", new int[]{5, 13, 5}),   // v905: Pillager Outpost Open (5x12x5 + 1)
            java.util.Map.entry("guard_tower", new int[]{9, 16, 9}),
            java.util.Map.entry("keep", new int[]{11, 14, 11}))),   // v904: Woodland Mansion Mini (11x13x11 + 1)
        java.util.Map.entry("horde", java.util.Map.ofEntries(
            java.util.Map.entry("town_center", new int[]{10, 15, 10}),          // v838: RoN Mausoleum (Hollow Hall kept in tools/art_packs/custom/)
            java.util.Map.entry("house", new int[]{7, 9, 5}),          // v847: RoN Haunted House (Bone House kept in tools/art_packs/custom/)
            java.util.Map.entry("lumber_camp", new int[]{7, 8, 7}),
            java.util.Map.entry("mining_camp", new int[]{7, 8, 7}),
            java.util.Map.entry("witch_hut", new int[]{10, 11, 9}),
            java.util.Map.entry("mill", new int[]{5, 7, 9}),
            java.util.Map.entry("barracks", new int[]{8, 6, 8}),
            java.util.Map.entry("crypt", new int[]{9, 9, 9}),
            java.util.Map.entry("swamp_nest", new int[]{8, 7, 8}),            // v838: RoN Spider Lair
            java.util.Map.entry("stable", new int[]{9, 5, 9}),
            java.util.Map.entry("siege_workshop", new int[]{8, 9, 7}),
            java.util.Map.entry("university", new int[]{10, 10, 8}),
            java.util.Map.entry("blacksmith", new int[]{6, 5, 7}),          // v939: Bone Pit V2 (lô cốt cho 1 Skeleton Archer)
            java.util.Map.entry("watch_tower", new int[]{5, 14, 5}),
            java.util.Map.entry("guard_tower", new int[]{5, 14, 5}),
            java.util.Map.entry("keep", new int[]{11, 22, 11})))
    );
    /** Khung (rộng, cao, sâu) của công trình này với bộ kiến trúc `variant` ("" = khung chung). */
    public int[] frame(String variant) {
        var m = variant == null ? null : VARIANT_FRAMES.get(variant);
        int[] f = m == null ? null : m.get(id);
        if (f != null) return f;
        return new int[]{width, height, depth};
    }
    public int w(String variant) { return frame(variant)[0]; }
    public int h(String variant) { return frame(variant)[1]; }
    public int d(String variant) { return frame(variant)[2]; }
    public final AreaKind core;
    public final int food, wood, gold, stone;
    public final int layerTicks;

    Building(String id, int width, int height, int depth, AreaKind core, int food, int wood, int gold, int stone, int layerTicks) {
        this.id = id;
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.core = core;
        this.food = food;
        this.wood = wood + stone;                 // v548: không còn đá, giá đá cũ tính vào gỗ
        this.gold = gold;
        this.stone = 0;
        this.layerTicks = layerTicks;
    }

    public static Building byId(String id) {
        for (Building b : values()) if (b.id.equals(id)) return b;
        return null;
    }

    /** Đoạn tường: đặt bằng kéo thả thành một dãy (xem RtsPlacement). */
    public boolean isWall() { return core.isWall(); }
}

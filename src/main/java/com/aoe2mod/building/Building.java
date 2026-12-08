package com.aoe2mod.building;

import com.aoe2mod.economy.AreaKind;

/** Ban đầu sinh bởi tools/gen_buildings.py; v750: kích thước khung chỉnh theo tools/import_packs.py (bộ công trình Pack1-3). Lõi công trình luôn nằm ở giữa mặt nền (ô giữa, y=0). */
public enum Building {
    LUMBER_CAMP("lumber_camp", 10, 7, 11, AreaKind.LUMBER_CAMP, 0, 100, 0, 0, 42),
    MINING_CAMP("mining_camp", 10, 7, 11, AreaKind.MINING_CAMP, 0, 100, 0, 0, 42),
    MILL("mill", 9, 10, 9, AreaKind.MILL, 0, 100, 0, 0, 39),
    TOWN_CENTER("town_center", 14, 12, 14, AreaKind.TOWN_CENTER, 0, 275, 0, 100, 50),
    HOUSE("house", 11, 9, 9, AreaKind.HOUSE, 0, 25, 0, 0, 21),
    BLACKSMITH("blacksmith", 10, 11, 13, AreaKind.BLACKSMITH, 0, 150, 0, 0, 45),
    MARKET("market", 15, 12, 11, AreaKind.MARKET, 0, 175, 0, 0, 50),
    SIEGE_WORKSHOP("siege_workshop", 15, 13, 13, AreaKind.SIEGE_WORKSHOP, 0, 200, 0, 0, 55),
    WATCH_TOWER("watch_tower", 9, 22, 9, AreaKind.WATCH_TOWER, 0, 35, 0, 125, 60),
    GUARD_TOWER("guard_tower", 9, 23, 9, AreaKind.GUARD_TOWER, 0, 35, 0, 125, 60),
    KEEP("keep", 13, 20, 15, AreaKind.KEEP, 0, 35, 0, 125, 63),
    UNIVERSITY("university", 15, 14, 13, AreaKind.UNIVERSITY, 0, 200, 0, 0, 39),
    BARRACKS("barracks", 13, 10, 14, AreaKind.BARRACKS, 0, 175, 0, 0, 48),
    STABLE("stable", 13, 9, 10, AreaKind.STABLE, 0, 175, 0, 0, 47),
    PALISADE_WALL("palisade_wall", 2, 4, 2, AreaKind.PALISADE_WALL, 0, 2, 0, 0, 30),
    STONE_WALL("stone_wall", 2, 5, 2, AreaKind.STONE_WALL, 0, 0, 0, 5, 32),
    FORTIFIED_WALL("fortified_wall", 2, 6, 2, AreaKind.FORTIFIED_WALL, 0, 0, 0, 5, 32),
    PALISADE_GATE("palisade_gate", 8, 7, 2, AreaKind.PALISADE_GATE, 0, 30, 0, 0, 30),
    STONE_GATE("stone_gate", 8, 8, 2, AreaKind.STONE_GATE, 0, 0, 0, 30, 32),
    // The Horde (thêm tay, không do gen_buildings.py sinh): mẫu khối từ tools/gen_horde_pack.py
    WITCH_HUT("witch_hut", 9, 13, 10, AreaKind.WITCH_HUT, 0, 100, 0, 0, 21),
    CRYPT("crypt", 10, 13, 10, AreaKind.CRYPT, 0, 150, 0, 0, 23),
    SWAMP_NEST("swamp_nest", 9, 8, 11, AreaKind.SWAMP_NEST, 0, 125, 0, 0, 40),
    // v612: cầu (dùng chung mọi phe), cho phép dựng trên nước; xây từng đoạn nối đuôi nhau
    // v619: Town Center của Nether (mẫu Nethergate Dark Nether 16x20x15)
    CENTRAL_PORTAL("central_portal", 16, 20, 15, AreaKind.TOWN_CENTER, 0, 275, 0, 100, 50),
    PORTAL_MILITARY("portal_military", 8, 7, 7, AreaKind.PORTAL_MILITARY, 0, 175, 0, 0, 48),
    HOGLIN_STABLE("hoglin_stable", 10, 8, 11, AreaKind.HOGLIN_STABLE, 0, 175, 0, 0, 47),
    FLAME_SPIRE("flame_spire", 11, 13, 11, AreaKind.FLAME_SPIRE, 0, 150, 50, 0, 45),
    NETHER_HOUSE("nether_house", 13, 13, 9, AreaKind.NETHER_HOUSE, 0, 200, 0, 0, 50),
    PORTAL_BLUE("portal_blue", 8, 7, 7, AreaKind.HOUSE, 0, 25, 0, 0, 21),
    PORTAL_BASIC("portal_basic", 8, 7, 7, AreaKind.PORTAL_BASIC, 0, 25, 0, 0, 21),     // v664: cổng trơn như RoN, biến đổi thành Military / Civilian Portal
    FORTRESS("fortress", 15, 24, 17, AreaKind.FORTRESS, 0, 200, 100, 0, 70),
    DARK_TOWER("dark_tower", 11, 18, 11, AreaKind.DARK_TOWER, 0, 175, 50, 0, 60),     // v633: tháp phòng thủ Nether (mẫu Dark Wizard Tower)
    PORTAL("portal", 5, 7, 8, AreaKind.PORTAL, 0, 100, 0, 0, 42),
    BRIDGE("bridge", 3, 3, 9, AreaKind.BRIDGE, 0, 40, 0, 0, 14);

    public final String id;
    /** v619: Town Center của civ (Nether có Central Portal riêng, kích thước khác). */
    public static Building townCenterFor(com.aoe2mod.civ.Civ civ) { return civ != null && "nether".equals(civ.id) ? CENTRAL_PORTAL : TOWN_CENTER; }
    public final int width, height, depth;
    /** v751: khung riêng theo bộ kiến trúc (chỉ The Horde, mẫu Pack2 cắt sát); bộ khác dùng khung chung width/height/depth. Sinh bởi tools/horde_frames.py. */
    private static final java.util.Map<String, int[]> HORDE_FRAMES = java.util.Map.ofEntries(
        java.util.Map.entry("town_center", new int[]{14, 10, 14}),
        java.util.Map.entry("house", new int[]{6, 9, 7}),
        java.util.Map.entry("lumber_camp", new int[]{7, 7, 7}),
        java.util.Map.entry("mining_camp", new int[]{7, 7, 7}),
        java.util.Map.entry("mill", new int[]{5, 8, 9}),
        java.util.Map.entry("barracks", new int[]{6, 6, 7}),
        java.util.Map.entry("stable", new int[]{11, 6, 9}),
        java.util.Map.entry("blacksmith", new int[]{7, 6, 7}),
        java.util.Map.entry("siege_workshop", new int[]{6, 7, 7}),
        java.util.Map.entry("university", new int[]{9, 5, 9}),
        java.util.Map.entry("witch_hut", new int[]{9, 11, 10}),
        java.util.Map.entry("crypt", new int[]{9, 9, 9}),
        java.util.Map.entry("swamp_nest", new int[]{7, 5, 11})
    );
    /** Khung (rộng, cao, sâu) của công trình này với bộ kiến trúc `variant` ("" = khung chung). */
    public int[] frame(String variant) {
        if ("horde".equals(variant)) { int[] f = HORDE_FRAMES.get(id); if (f != null) return f; }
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

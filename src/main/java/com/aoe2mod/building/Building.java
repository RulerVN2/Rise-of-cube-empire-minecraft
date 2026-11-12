package com.aoe2mod.building;

import com.aoe2mod.economy.AreaKind;

/** SINH TỰ ĐỘNG bởi tools/gen_buildings.py - đừng sửa tay. Lõi công trình luôn nằm ở giữa mặt nền (ô giữa, y=0). */
public enum Building {
    LUMBER_CAMP("lumber_camp", 5, 5, 5, AreaKind.LUMBER_CAMP, 0, 100, 0, 0, 50),
    MINING_CAMP("mining_camp", 5, 5, 5, AreaKind.MINING_CAMP, 0, 100, 0, 0, 50),
    MILL("mill", 5, 7, 5, AreaKind.MILL, 0, 100, 0, 0, 50),
    TOWN_CENTER("town_center", 11, 10, 11, AreaKind.TOWN_CENTER, 0, 275, 0, 100, 60),
    HOUSE("house", 4, 5, 4, AreaKind.HOUSE, 0, 25, 0, 0, 30),
    BLACKSMITH("blacksmith", 9, 10, 11, AreaKind.BLACKSMITH, 0, 150, 0, 0, 50),
    MARKET("market", 15, 12, 11, AreaKind.MARKET, 0, 175, 0, 0, 50),
    MONASTERY("monastery", 15, 14, 13, AreaKind.MONASTERY, 0, 0, 0, 175, 60),
    XENON_HOSPITAL("xenon_hospital", 13, 14, 13, AreaKind.XENON_HOSPITAL, 0, 150, 0, 50, 45),
    SIEGE_WORKSHOP("siege_workshop", 15, 13, 13, AreaKind.SIEGE_WORKSHOP, 0, 200, 0, 0, 55),
    CASTLE("castle", 19, 28, 19, AreaKind.CASTLE, 0, 0, 0, 650, 80),
    WATCH_TOWER("watch_tower", 7, 22, 7, AreaKind.WATCH_TOWER, 0, 35, 0, 125, 60),
    GUARD_TOWER("guard_tower", 7, 23, 7, AreaKind.GUARD_TOWER, 0, 35, 0, 125, 60),
    KEEP("keep", 9, 18, 9, AreaKind.KEEP, 0, 35, 0, 125, 70),
    BOMBARD_TOWER("bombard_tower", 7, 13, 7, AreaKind.BOMBARD_TOWER, 0, 0, 100, 125, 60),
    UNIVERSITY("university", 15, 11, 13, AreaKind.UNIVERSITY, 0, 200, 0, 0, 50),
    BARRACKS("barracks", 9, 8, 11, AreaKind.BARRACKS, 0, 175, 0, 0, 60),
    ARCHERY_RANGE("archery_range", 11, 9, 9, AreaKind.ARCHERY_RANGE, 0, 175, 0, 0, 60),
    STABLE("stable", 9, 7, 7, AreaKind.STABLE, 0, 175, 0, 0, 60),
    PALISADE_WALL("palisade_wall", 2, 4, 2, AreaKind.PALISADE_WALL, 0, 2, 0, 0, 30),
    STONE_WALL("stone_wall", 2, 5, 2, AreaKind.STONE_WALL, 0, 0, 0, 5, 32),
    FORTIFIED_WALL("fortified_wall", 2, 6, 2, AreaKind.FORTIFIED_WALL, 0, 0, 0, 5, 32),
    PALISADE_GATE("palisade_gate", 8, 7, 2, AreaKind.PALISADE_GATE, 0, 30, 0, 0, 30),
    STONE_GATE("stone_gate", 8, 8, 2, AreaKind.STONE_GATE, 0, 0, 0, 30, 32),
    DOCK("dock", 11, 9, 13, AreaKind.DOCK, 0, 150, 0, 0, 50);

    public final String id;
    public final int width, height, depth;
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
        this.wood = wood;
        this.gold = gold;
        this.stone = stone;
        this.layerTicks = layerTicks;
    }

    public static Building byId(String id) {
        for (Building b : values()) if (b.id.equals(id)) return b;
        return null;
    }

    /** Đoạn tường: đặt bằng kéo thả thành một dãy (xem RtsPlacement). */
    public boolean isWall() { return core.isWall(); }
}

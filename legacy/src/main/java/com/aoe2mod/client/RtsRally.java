package com.aoe2mod.client;

import net.minecraft.core.BlockPos;

/** Công trình đang chọn (camera RTS) và điểm tập hợp (waypoint) của nó, để vẽ cờ và đường nối, và để chuột phải đặt điểm mới. */
public final class RtsRally {
    public static BlockPos selected;
    public static BlockPos rally;
    /** Đã bấm "Đặt điểm tập hợp": lần nhấp tiếp theo trên mặt đất sẽ đặt điểm. */
    public static boolean armed;

    private RtsRally() {}

    public static void select(BlockPos building, BlockPos rallyPoint) {
        selected = building;
        rally = rallyPoint;
        armed = false;
    }

    /** Cập nhật điểm tập hợp nếu gói tin nói về đúng công trình đang chọn. */
    public static void update(BlockPos building, BlockPos rallyPoint) {
        if (building.equals(selected)) rally = rallyPoint;
    }

    public static void clear() {
        ClientBuilding.clear();
        selected = null;
        rally = null;
        armed = false;
    }
}

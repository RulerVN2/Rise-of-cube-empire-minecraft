package com.aoe2mod.client;

import com.aoe2mod.building.Building;
import net.minecraft.core.BlockPos;

/** Trạng thái đang chọn chỗ đặt công trình trong camera RTS (BuildPreview vẽ khung xem trước từ đây). */
public final class RtsPlacement {
    public static Building building;
    public static BlockPos origin;
    public static int rot;
    public static boolean ok;
    /** Đang đặt ruộng (5x5, đặt ở đâu cũng được): origin = tâm, farmY = tầng cây trồng. */
    public static boolean farm;
    public static int farmY;
    public static String why;                      // lý do không đặt được ruộng (khóa lang gui.aoe2.farm.bad.*)
    /** Tường: điểm bắt đầu (null = chưa bấm lần đầu) và các đoạn 2x2 trên đường kéo (kèm đặt được hay không). */
    public static final int MAX_WALL = 40;
    public static BlockPos wallStart;
    public static final java.util.List<BlockPos> wall = new java.util.ArrayList<>();
    public static final java.util.List<Boolean> wallOk = new java.util.ArrayList<>();

    public static int wallOkCount() {
        int n = 0;
        for (boolean b : wallOk) if (b) n++;
        return n;
    }

    private RtsPlacement() {}

    public static void start(Building b, int rotation) {
        building = b;
        rot = b.isWall() ? 0 : Math.floorMod(rotation, 4);
        wallStart = null;
        wall.clear();
        wallOk.clear();
        origin = null;
        ok = false;
    }

    public static boolean active() { return building != null || farm; }

    public static void startFarm() {
        building = null;
        farm = true;
        origin = null;
        ok = false;
    }

    public static void stop() {
        wallStart = null;
        wall.clear();
        wallOk.clear();
        farm = false;
        building = null;
        origin = null;
        ok = false;
    }
}

package com.aoe2mod.client;

import com.aoe2mod.building.Building;
import net.minecraft.core.BlockPos;

/** State of placing a building in the RTS camera (BuildPreview draws the preview from here). */
public final class RtsPlacement {
    public static Building building;
    public static BlockPos origin;
    public static int rot;
    public static boolean ok;
    /** Placing a farm (5x5, anywhere): origin = centre, farmY = crop layer. */
    public static boolean farm;
    public static int farmY;
    public static String why;                      // why the farm can't be placed (lang key gui.aoe2.farm.bad.*)
    /** Walls: start point (null = first click not yet done) and 2x2 segments along the drag (with placeability). */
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

package com.aoe2mod.client;

import net.minecraft.core.BlockPos;

/** The selected building (RTS camera) and its rally point (waypoint), to draw the flag and line, and for right click to set a new point. */
public final class RtsRally {
    public static BlockPos selected;
    public static BlockPos rally;
    /** "Set rally point" pressed: the next ground click sets it. */
    public static boolean armed;

    private RtsRally() {}

    public static void select(BlockPos building, BlockPos rallyPoint) {
        selected = building;
        rally = rallyPoint;
        armed = false;
    }

    /** Update the rally point if the packet is about the selected building. */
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

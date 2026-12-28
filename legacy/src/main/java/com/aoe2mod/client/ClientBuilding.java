package com.aoe2mod.client;

import com.aoe2mod.economy.AreaKind;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;

/** The training building selected in the RTS camera (shown on the bottom bar): position, type, progress, queue and rally point. */
public final class ClientBuilding {
    public static BlockPos pos;
    public static AreaKind kind = AreaKind.TOWN_CENTER;
    public static int progress;
    public static List<String> queue = new ArrayList<>();

    private ClientBuilding() {}

    public static boolean active() { return pos != null; }

    public static void select(BlockPos p, String kindId, int prog, List<String> q, BlockPos rally) {
        pos = p;
        for (AreaKind k : AreaKind.values()) if (k.id.equals(kindId)) kind = k;
        progress = prog;
        queue = new ArrayList<>(q);
        RtsRally.select(p, rally);
    }

    public static void update(int prog, List<String> q, BlockPos rally) {
        progress = prog;
        queue = new ArrayList<>(q);
        RtsRally.rally = rally;
    }

    public static void clear() {
        pos = null;
        queue = new ArrayList<>();
        progress = 0;
    }
}

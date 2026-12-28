package com.aoe2mod.game.ai;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.economy.AreaRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Formation for group move orders: each soldier its own target cell (a line across the direction of travel, spaced by the widest soldier)
 * so the group doesn't pile on one point and jostle / jam. Cells in water or inside buildings shift nearby.
 * Soldiers assigned to cells greedily (front cells take the nearest) so paths cross less.
 */
public final class Formation {
    private Formation() {}

    /** Distance between target cells for this group (blocks). */
    public static double spacing(List<? extends AoeUnitEntity> units) {
        double w = 0.6D;
        for (AoeUnitEntity u : units) w = Math.max(w, u.getVehicle() != null ? u.getVehicle().getBbWidth() : u.getBbWidth());
        return w + 1.0D;
    }

    /** Target cells around (cx, cz), front row facing (dirX, dirZ). */
    public static List<BlockPos> slots(ServerLevel lv, double cx, double cz, double dirX, double dirZ, int n, double spacing) {
        double len = Math.sqrt(dirX * dirX + dirZ * dirZ);
        if (len < 1.0E-4D) { dirX = 0.0D; dirZ = 1.0D; len = 1.0D; }
        dirX /= len; dirZ /= len;
        double px = -dirZ, pz = dirX;                                      // the row's horizontal axis
        int cols = Math.max(1, (int) Math.ceil(Math.sqrt(n * 2.0D)));      // wider than deep
        int rows = (n + cols - 1) / cols;
        List<BlockPos> out = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            int r = i / cols, c = i % cols;
            int inRow = r == rows - 1 ? n - r * cols : cols;
            double lat = (c - (inRow - 1) / 2.0D) * spacing;
            double back = (r - (rows - 1) / 2.0D) * spacing;
            double x = cx + px * lat - dirX * back, z = cz + pz * lat - dirZ * back;
            out.add(ground(lv, x, z));
        }
        return out;
    }

    private static BlockPos ground(ServerLevel lv, double x, double z) {
        for (int k = 0; k < 6; k++) {                                       // bad cell (water / inside a house): try increasingly offset spots
            double ox = k == 0 ? 0 : ((k & 1) == 0 ? 1 : -1) * (1 + k / 2) * 1.5D;
            int bx = (int) Math.floor(x + ox), bz = (int) Math.floor(z + (k % 3 == 2 ? ox : 0));
            BlockPos top = new BlockPos(bx, lv.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz), bz);
            if (!lv.getFluidState(top.below()).isEmpty() || !lv.getFluidState(top).isEmpty()) continue;
            if (AreaRegistry.isInsideBuilding(lv, top) || AreaRegistry.isInsideBuilding(lv, top.below())) continue;
            return top;
        }
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
        return new BlockPos(bx, lv.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz), bz);
    }

    /** Order the whole group to `dest` in formation. */
    public static void move(ServerLevel lv, List<AoeUnitEntity> units, Vec3 dest) {
        if (units.isEmpty()) return;
        double sx = 0, sz = 0;
        for (AoeUnitEntity u : units) { sx += u.getX(); sz += u.getZ(); }
        sx /= units.size(); sz /= units.size();
        List<BlockPos> slots = slots(lv, dest.x, dest.z, dest.x - sx, dest.z - sz, units.size(), spacing(units));
        List<AoeUnitEntity> left = new ArrayList<>(units);
        for (BlockPos s : slots) {
            AoeUnitEntity best = null;
            double bd = Double.MAX_VALUE;
            for (AoeUnitEntity u : left) {
                double d = u.distanceToSqr(s.getX() + 0.5D, u.getY(), s.getZ() + 0.5D);
                if (d < bd) { bd = d; best = u; }
            }
            if (best == null) break;
            left.remove(best);
            best.setSiegeTarget(null);
            best.orderMove(s);
        }
    }
}

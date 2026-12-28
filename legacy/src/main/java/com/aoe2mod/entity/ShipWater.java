package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Navy (v414): checks for "ship-navigable water". Ships float on the surface so everything is computed on a 2D (x, z) grid at water level `sea`.
 * <ul>
 *   <li>wet: water at surface level, clear above (no pier / bridge / overhang).</li>
 *   <li>deep: wet and at least 2 blocks deep (1-block shallows don't count).</li>
 *   <li>navigable: centre is deep water and the whole 3x3 around is wet (v492: was 5x5), so ships use channels / rivers 3+ wide: no grounding or scraping.</li>
 * </ul>
 * Unloaded chunks count as impassable (never force chunk loads).
 */
public final class ShipWater {
    public static final int NONE = Integer.MIN_VALUE;
    /** Radius (cells) that must be all water around the ship. */
    public static final int CLEAR = 1;

    private ShipWater() {}

    /** Level (y) of the top water block in column (x, z), probing from yHint + 3 down to yHint - 10; NONE if a solid block comes first (from yHint down) or no water. */
    public static int surface(Level level, int x, int z, int yHint) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, yHint, z);
        if (!level.isLoaded(p)) return NONE;
        for (int y = yHint + 3; y >= yHint - 10; y--) {
            p.set(x, y, z);
            if (level.getFluidState(p).is(FluidTags.WATER)) return y;
            if (y <= yHint && !level.getBlockState(p).getCollisionShape(level, p).isEmpty()) return NONE;      // solid blocks above (bridge, high roof) don't count: ships passing under a bridge aren't treated as losing water
        }
        return NONE;
    }

    public static boolean wet(Level level, int x, int sea, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, sea, z);
        if (!level.isLoaded(p)) return false;
        if (!level.getFluidState(p).is(FluidTags.WATER)) return false;
        p.set(x, sea + 1, z);
        if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) return false;
        p.set(x, sea + 2, z);
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty();
    }

    public static boolean deep(Level level, int x, int sea, int z) {
        return wet(level, x, sea, z) && level.getFluidState(new BlockPos(x, sea - 1, z)).is(FluidTags.WATER);
    }

    public static boolean navigable(Level level, int x, int sea, int z) {
        if (!deep(level, x, sea, z)) return false;
        for (int dx = -CLEAR; dx <= CLEAR; dx++)
            for (int dz = -CLEAR; dz <= CLEAR; dz++)
                if ((dx != 0 || dz != 0) && !wet(level, x + dx, sea, z + dz)) return false;
        return true;
    }

    /** Nearest navigable cell to `around` within `radius` (growing square rings); returns the surface water block (y = sea), or null. */
    @Nullable
    public static BlockPos findNavigable(Level level, BlockPos around, int radius) {
        for (int r = 0; r <= radius; r++) {
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int x = around.getX() + dx, z = around.getZ() + dz;
                    int sea = surface(level, x, z, around.getY());
                    if (sea == NONE || !navigable(level, x, sea, z)) continue;
                    double d = dx * dx + dz * dz;
                    if (d < bestD) { bestD = d; best = new BlockPos(x, sea, z); }
                }
            }
            if (best != null) return best;
        }
        return null;
    }
}

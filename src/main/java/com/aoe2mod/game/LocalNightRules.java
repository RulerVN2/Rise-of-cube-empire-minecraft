package com.aoe2mod.game;

import java.util.List;

/** v651: phần tính toán thuần của đêm cục bộ (dùng chung client và test; không đụng lớp client). */
public final class LocalNightRules {
    private LocalNightRules() {}

    public static final double NOON = 6000.0D, MIDNIGHT = 18000.0D, STEP = 150.0D, MARGIN = 6.0D;

    public static boolean inside(List<int[]> list, double x, double z) {
        for (int[] q : list) {
            double dx = x - q[0], dz = z - q[1], r = q[2] + MARGIN;
            if (dx * dx + dz * dz <= r * r) return true;
        }
        return false;
    }

    /** Một bước chuyển giờ: trả về giờ mới (NaN = không can thiệp, để vanilla). */
    public static double step(double current, boolean anyZone, boolean in) {
        if (Double.isNaN(current)) { if (!anyZone) return Double.NaN; current = NOON; }
        double target = in ? MIDNIGHT : NOON;
        double next = current < target ? Math.min(target, current + STEP) : Math.max(target, current - STEP);
        if (!anyZone && next == NOON) return Double.NaN;
        return next;
    }
}

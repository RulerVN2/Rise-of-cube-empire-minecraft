package com.aoe2mod.entity;

import net.minecraft.world.phys.Vec3;

/**
 * v910: lob arrows in a high arc (RoN siege mode: high launch angle falling on the target). Find the launch speed so an arrow at a fixed angle
 * falls at exactly the horizontal distance, simulating vanilla arrow physics (step, multiply 0.99, subtract 0.05 on y).
 */
public final class ArrowLob {
    public static final double ANGLE = Math.toRadians(62.0D);
    private ArrowLob() {}

    /** Horizontal distance an arrow travels before dropping to height dy (vs launch point) at speed s. */
    static double reach(double s, double dy) {
        double vx = s * Math.cos(ANGLE), vy = s * Math.sin(ANGLE), x = 0.0D, y = 0.0D;
        for (int t = 0; t < 1200; t++) {
            double py = y;
            x += vx; y += vy;
            vx *= 0.99D; vy *= 0.99D; vy -= 0.05D;
            if (vy < 0.0D && y <= dy) {
                double f = (py - dy) / Math.max(1.0E-9D, py - y);          // interpolate the point crossing height dy
                return x - vx * (1.0D - Math.max(0.0D, Math.min(1.0D, f)));
            }
        }
        return x;
    }

    /** Initial velocity (vector, length = speed) so an arrow from the origin lands at (dx, dy, dz). */
    public static Vec3 velocity(double dx, double dy, double dz) {
        double flat = Math.sqrt(dx * dx + dz * dz);
        if (flat < 1.0D) return new Vec3(0.0D, 1.2D, 0.0D);
        double lo = 0.2D, hi = 9.0D;
        for (int i = 0; i < 40; i++) {
            double mid = (lo + hi) * 0.5D;
            if (reach(mid, dy) < flat) lo = mid; else hi = mid;
        }
        double s = (lo + hi) * 0.5D;
        return new Vec3(dx / flat * Math.cos(ANGLE) * s, Math.sin(ANGLE) * s, dz / flat * Math.cos(ANGLE) * s);
    }
}

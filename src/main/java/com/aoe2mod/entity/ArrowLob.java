package com.aoe2mod.entity;

import net.minecraft.world.phys.Vec3;

/**
 * v910: ném tên theo cung cao (RoN siege mode: tên bắn lên góc lớn rồi rơi xuống mục tiêu). Tìm tốc độ đầu để tên với góc phóng cố định
 * rơi đúng khoảng cách ngang tới mục tiêu, mô phỏng đúng vật lý tên vanilla (đi một bước, nhân 0,99, trừ 0,05 trục y).
 */
public final class ArrowLob {
    public static final double ANGLE = Math.toRadians(62.0D);
    private ArrowLob() {}

    /** Khoảng cách ngang tên bay được trước khi hạ xuống độ cao dy (so với điểm phóng) nếu phóng với tốc độ s. */
    static double reach(double s, double dy) {
        double vx = s * Math.cos(ANGLE), vy = s * Math.sin(ANGLE), x = 0.0D, y = 0.0D;
        for (int t = 0; t < 1200; t++) {
            double py = y;
            x += vx; y += vy;
            vx *= 0.99D; vy *= 0.99D; vy -= 0.05D;
            if (vy < 0.0D && y <= dy) {
                double f = (py - dy) / Math.max(1.0E-9D, py - y);          // nội suy điểm cắt độ cao dy
                return x - vx * (1.0D - Math.max(0.0D, Math.min(1.0D, f)));
            }
        }
        return x;
    }

    /** Vận tốc đầu (vector, độ dài = tốc độ) để tên phóng từ gốc rơi tại (dx, dy, dz). */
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

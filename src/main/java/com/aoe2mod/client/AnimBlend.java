package com.aoe2mod.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Chuyển tư thế mượt cho model (client): mỗi thực thể giữ vài hệ số 0..1 tiến dần về 0 hoặc 1 theo thời gian
 * (tính bằng tick có phần lẻ của khung hình), thay vì nhảy tư thế ngay lập tức khi trạng thái đổi.
 */
public final class AnimBlend {
    private AnimBlend() {}

    private static final Map<Entity, float[]> STATE = new WeakHashMap<>();
    public static final int SLOTS = 4;

    /** Hệ số kênh `slot` của `e` tiến về on ? 1 : 0 trong `ticks` tick; trả về giá trị đã làm mượt (ease in-out). */
    public static float step(Entity e, int slot, boolean on, float age, float ticks) {
        float[] s = STATE.computeIfAbsent(e, k -> new float[SLOTS * 2]);
        float last = s[slot * 2 + 1];
        float dt = last == 0 ? 0 : Math.max(0.0F, Math.min(2.0F, age - last));
        s[slot * 2 + 1] = age == 0 ? 0.001F : age;
        float v = s[slot * 2] + (on ? dt : -dt) / Math.max(0.5F, ticks);
        v = Math.max(0.0F, Math.min(1.0F, v));
        s[slot * 2] = v;
        return v * v * (3.0F - 2.0F * v);
    }

    /** Lưu góc xoay (x, y, z) của bộ phận. */
    public static float[] save(ModelPart p) { return new float[]{p.xRot, p.yRot, p.zRot}; }

    /** Đặt góc = from + (hiện tại - from) * t (t = 0 giữ nguyên tư thế from). */
    public static void mix(ModelPart p, float[] from, float t) {
        p.xRot = from[0] + (p.xRot - from[0]) * t;
        p.yRot = from[1] + (p.yRot - from[1]) * t;
        p.zRot = from[2] + (p.zRot - from[2]) * t;
    }
}

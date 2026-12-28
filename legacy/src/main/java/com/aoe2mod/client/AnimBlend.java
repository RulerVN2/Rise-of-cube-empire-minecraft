package com.aoe2mod.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Smooth pose transitions for models (client): each entity keeps a few 0..1 factors moving toward 0 or 1 over time
 * (measured in ticks with the frame's fraction), instead of jumping poses when state changes.
 */
public final class AnimBlend {
    private AnimBlend() {}

    private static final Map<Entity, float[]> STATE = new WeakHashMap<>();
    public static final int SLOTS = 4;

    /** Factor of channel `slot` of `e` moves toward on ? 1 : 0 over `ticks` ticks; returns the smoothed value (ease in-out). */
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

    /** Save a part's rotation (x, y, z). */
    public static float[] save(ModelPart p) { return new float[]{p.xRot, p.yRot, p.zRot}; }

    /** Set angle = from + (current - from) * t (t = 0 keeps the from pose). */
    public static void mix(ModelPart p, float[] from, float t) {
        p.xRot = from[0] + (p.xRot - from[0]) * t;
        p.yRot = from[1] + (p.yRot - from[1]) * t;
        p.zRot = from[2] + (p.zRot - from[2]) * t;
    }
}

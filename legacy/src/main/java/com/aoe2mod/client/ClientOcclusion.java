package com.aoe2mod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Like RoN: units hidden from the RTS camera by buildings / terrain / canopy get an outline (vanilla glow outline, team colour).
 * Checked with a ray from the camera to the unit's body and head, once every 4 ticks per unit.
 */
public final class ClientOcclusion {
    private ClientOcclusion() {}

    private static final Map<Entity, long[]> CACHE = new WeakHashMap<>();   // {check tick, 1 = hidden, consecutive times of a different result}

    public static boolean hidden(Entity e) {
        Minecraft mc = Minecraft.getInstance();
        if (!RtsCamera.active || mc.level == null || mc.player == null || e.isInvisible()) return false;
        if (!com.aoe2mod.ClientConfig.OCCLUSION_GLOW.get()) return false;                  // v291: default OFF (config aoe2-client.toml: occlusionGlow)
        if (!RtsCamera.stillFor(120L)) { long[] old = CACHE.get(e); return old != null && old[1] == 1; }   // v304: dragging / rotating the camera: keep the old result (outlines don't flicker), recompute only after the camera is still 0.12 s
        long now = mc.level.getGameTime();
        long[] c = CACHE.computeIfAbsent(e, k -> new long[]{-100, 0, 0});
        if (now - c[0] < 4 && now >= c[0]) return c[1] == 1;
        if (c[0] > -100 && !RtsCamera.stillFor(250L)) return c[1] == 1;          // dragging / rotating / zooming: keep the old result, recompute only when the camera is still (no flicker)
        c[0] = now + (e.getId() & 3);                                         // spread checks evenly
        var bb = e.getBoundingBox();
        Vec3 mid = bb.getCenter(), top = new Vec3(mid.x, bb.maxY - 0.15D, mid.z), feet = new Vec3(mid.x, bb.minY + 0.15D, mid.z);
        // v202: hidden if ANY point (feet / body / head) is blocked -> outline on at once; off only after 2 consecutive clear checks
        boolean any = blocked(mc, CommandView.originFor(mid), mid, e) || blocked(mc, CommandView.originFor(top), top, e)
                || blocked(mc, CommandView.originFor(feet), feet, e);
        long r = any ? 1 : 0;
        if (r == c[1]) c[2] = 0;                                              // v319: anti-flicker when a unit walks along a building edge: on needs 2 in a row, off needs 6 in a row
        else if (r == 1 ? ++c[2] >= 2 : ++c[2] >= 6) { c[1] = r; c[2] = 0; }
        return c[1] == 1;
    }

    /** Number of outlined units (diagnostics). */
    public static int glowCount() {
        int n = 0;
        for (long[] v : CACHE.values()) if (v[1] == 1) n++;
        return n;
    }

    private static boolean blocked(Minecraft mc, Vec3 from, Vec3 to, Entity e) {
        if (from.distanceToSqr(to) > 200.0D * 200.0D) return false;
        HitResult hit = mc.level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
        return hit.getType() == HitResult.Type.BLOCK && hit.getLocation().distanceToSqr(to) > 0.6D * 0.6D;
    }
}

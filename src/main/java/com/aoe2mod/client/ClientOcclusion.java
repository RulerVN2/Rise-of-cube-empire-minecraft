package com.aoe2mod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Như RoN: đơn vị bị công trình / địa hình / tán cây che khỏi camera RTS thì hiện viền (outline phát sáng của vanilla, màu đội).
 * Kiểm tra bằng tia từ camera tới thân và đầu đơn vị, mỗi 4 tick một lần cho mỗi đơn vị.
 */
public final class ClientOcclusion {
    private ClientOcclusion() {}

    private static final Map<Entity, long[]> CACHE = new WeakHashMap<>();   // {tick kiểm tra, 1 = bị che, số lần liên tiếp kết quả khác}

    public static boolean hidden(Entity e) {
        Minecraft mc = Minecraft.getInstance();
        if (!RtsCamera.active || mc.level == null || mc.player == null || e.isInvisible()) return false;
        if (!com.aoe2mod.ClientConfig.OCCLUSION_GLOW.get()) return false;                  // v291: mặc định TẮT (config aoe2-client.toml: occlusionGlow)
        if (!RtsCamera.stillFor(120L)) { long[] old = CACHE.get(e); return old != null && old[1] == 1; }   // v304: đang kéo / xoay camera: giữ nguyên kết quả cũ (viền không chớp), chỉ tính lại khi camera đứng yên 0,12 giây
        long now = mc.level.getGameTime();
        long[] c = CACHE.computeIfAbsent(e, k -> new long[]{-100, 0, 0});
        if (now - c[0] < 4 && now >= c[0]) return c[1] == 1;
        if (c[0] > -100 && !RtsCamera.stillFor(250L)) return c[1] == 1;          // đang kéo / xoay / zoom camera: giữ kết quả cũ, chỉ tính lại khi camera đứng yên (hết nhấp nháy)
        c[0] = now + (e.getId() & 3);                                         // rải đều các lần kiểm tra
        var bb = e.getBoundingBox();
        Vec3 mid = bb.getCenter(), top = new Vec3(mid.x, bb.maxY - 0.15D, mid.z), feet = new Vec3(mid.x, bb.minY + 0.15D, mid.z);
        // v202: bị che nếu BẤT KỲ điểm nào (chân / thân / đầu) bị chắn -> viền bật ngay; chỉ tắt sau 2 lần kiểm tra liên tiếp thấy thoáng
        boolean any = blocked(mc, CommandView.originFor(mid), mid, e) || blocked(mc, CommandView.originFor(top), top, e)
                || blocked(mc, CommandView.originFor(feet), feet, e);
        long r = any ? 1 : 0;
        if (r == c[1]) c[2] = 0;                                              // v319: chống chớp khi đơn vị đi dọc mép công trình: bật cần 2 lần liên tiếp, tắt cần 6 lần liên tiếp
        else if (r == 1 ? ++c[2] >= 2 : ++c[2] >= 6) { c[1] = r; c[2] = 0; }
        return c[1] == 1;
    }

    /** Số đơn vị đang có viền (chẩn đoán). */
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

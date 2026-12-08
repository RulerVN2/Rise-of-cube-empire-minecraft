package com.aoe2mod.client;

import com.aoe2mod.network.HitboxSync;

import java.util.ArrayList;
import java.util.List;

/** Bản sao ở client của danh sách khung hitbox công trình (server gửi mỗi khi có thay đổi). */
public final class ClientHitboxes {
    private static volatile List<HitboxSync.Box> boxes = new ArrayList<>();

    static {
        com.aoe2mod.economy.AreaRegistry.clientBoxes = () -> {
            List<net.minecraft.world.phys.AABB> l = new ArrayList<>();
            for (HitboxSync.Box b : boxes) l.add(b.box());
            return l;
        };
    }

    /** Gọi một lần lúc khởi động client để gắn nguồn khung hitbox. */
    public static void init() {}

    private ClientHitboxes() {}

    public static void set(List<HitboxSync.Box> list) { boxes = new ArrayList<>(list); }

    public static List<HitboxSync.Box> all() { return boxes; }

    public static void clear() { boxes = new ArrayList<>(); }

    /** v753: khung dùng để BẤM CHỌN công trình (không đổi va chạm hay hình dáng): công trình thấp / nhỏ (nhất là bộ Horde)
     *  được kéo cao tối thiểu PICK_H block và rộng tối thiểu PICK_W block mỗi chiều, quanh tâm, để dễ bấm trong camera RTS. */
    public static final double PICK_H = 6.0D, PICK_W = 8.0D;

    public static net.minecraft.world.phys.AABB pickBox(HitboxSync.Box b) {
        net.minecraft.world.phys.AABB a = b.box();
        double gx = Math.max(0D, (PICK_W - a.getXsize()) / 2D), gz = Math.max(0D, (PICK_W - a.getZsize()) / 2D);
        double top = Math.max(a.maxY, a.minY + PICK_H);
        return new net.minecraft.world.phys.AABB(a.minX - gx, a.minY, a.minZ - gz, a.maxX + gx, top, a.maxZ + gz);
    }
}

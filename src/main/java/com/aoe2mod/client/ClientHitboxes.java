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
}

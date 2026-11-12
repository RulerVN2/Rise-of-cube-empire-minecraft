package com.aoe2mod.client;

import com.aoe2mod.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** v449: phía client của "bia tập bám theo chuột" (/aoe2 cheat dummy). Chỉ ở camera RTS; ngoài RTS thì đặt ngay chỗ đang nhắm như cũ. */
public final class DummyCarryClient {
    private DummyCarryClient() {}

    public static boolean active;
    private static long lastSend;
    private static double lx = Double.NaN, ly, lz;

    public static void set(boolean on) {
        if (on && !RtsCamera.active) {                      // không phải camera RTS: đặt luôn tại điểm nhắm (server đã đặt bia ở đó)
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.DummyMove(1, 0, 0, 0));
            active = false;
            return;
        }
        active = on;
        lx = Double.NaN;
    }

    /** Gọi mỗi khung hình từ CommandScreen khi không ở trên thanh giao diện: gửi vị trí mặt đất dưới con trỏ (tối đa ~20 lần / giây, chỉ khi đổi chỗ). */
    public static void follow(Vec3 ground) {
        if (!active || ground == null) return;
        long now = System.currentTimeMillis();
        if (now - lastSend < 50L) return;
        if (!Double.isNaN(lx) && Math.abs(ground.x - lx) < 0.05D && Math.abs(ground.y - ly) < 0.05D && Math.abs(ground.z - lz) < 0.05D) return;
        lastSend = now;
        lx = ground.x; ly = ground.y; lz = ground.z;
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.DummyMove(0, ground.x, ground.y, ground.z));
    }

    public static void drop() {
        if (!active) return;
        active = false;
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.DummyMove(1, 0, 0, 0));
    }

    public static void cancel() {
        if (!active) return;
        active = false;
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.DummyMove(2, 0, 0, 0));
    }
}

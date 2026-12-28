package com.aoe2mod.client;

import com.aoe2mod.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** v449: client side of the "cursor-following practice dummy" (/aoe2 cheat dummy). RTS camera only; outside RTS it is placed at once where you aim, as before. */
public final class DummyCarryClient {
    private DummyCarryClient() {}

    public static boolean active;
    private static long lastSend;
    private static double lx = Double.NaN, ly, lz;

    public static void set(boolean on) {
        if (on && !RtsCamera.active) {                      // not the RTS camera: place at the aim point (the server already put the dummy there)
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.DummyMove(1, 0, 0, 0));
            active = false;
            return;
        }
        active = on;
        lx = Double.NaN;
    }

    /** Called every frame from CommandScreen when not over the UI: send the ground position under the cursor (at most ~20 times / s, only on change). */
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

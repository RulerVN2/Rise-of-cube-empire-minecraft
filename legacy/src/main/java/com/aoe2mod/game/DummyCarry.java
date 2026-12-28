package com.aoe2mod.game;

import com.aoe2mod.entity.DummyTarget;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * v449: /aoe2 cheat dummy: the Dummy Target floats following the player's cursor (RTS camera), left click again to place,
 * right click / Esc to cancel. The server keeps who "holds" which; the client sends the ground position under the cursor via ModNetwork.DummyMove.
 */
public final class DummyCarry {
    private DummyCarry() {}

    private static final Map<UUID, Integer> CARRIED = new HashMap<>();

    public static void start(ServerPlayer p, DummyTarget d) {
        Integer old = CARRIED.put(p.getUUID(), d.getId());
        if (old != null && old != d.getId() && p.serverLevel().getEntity(old) instanceof DummyTarget od) od.discard();
        d.setNoGravity(true);
    }

    private static DummyTarget get(ServerPlayer p) {
        Integer id = CARRIED.get(p.getUUID());
        if (id == null) return null;
        Entity e = p.serverLevel().getEntity(id);
        if (e instanceof DummyTarget d && d.isAlive()) return d;
        CARRIED.remove(p.getUUID());
        return null;
    }

    public static boolean carrying(ServerPlayer p) { return get(p) != null; }

    public static void move(ServerPlayer p, double x, double y, double z) {
        DummyTarget d = get(p);
        if (d == null) return;
        d.moveTo(x, y + 0.6D, z, d.getYRot(), 0.0F);       // float just above the ground under the cursor
        d.setDeltaMovement(0.0D, 0.0D, 0.0D);
        d.fallDistance = 0.0F;
    }

    /** Placing: drop naturally to the ground. */
    public static void drop(ServerPlayer p) {
        DummyTarget d = get(p);
        if (d == null) return;
        d.setNoGravity(false);
        CARRIED.remove(p.getUUID());
    }

    public static void cancel(ServerPlayer p) {
        DummyTarget d = get(p);
        if (d != null) d.discard();
        CARRIED.remove(p.getUUID());
    }
}

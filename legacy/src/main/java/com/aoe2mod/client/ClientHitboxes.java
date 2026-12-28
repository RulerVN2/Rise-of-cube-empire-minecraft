package com.aoe2mod.client;

import com.aoe2mod.network.HitboxSync;

import java.util.ArrayList;
import java.util.List;

/** Client copy of the building hitbox list (the server sends it on every change). */
public final class ClientHitboxes {
    private static volatile List<HitboxSync.Box> boxes = new ArrayList<>();

    static {
        com.aoe2mod.economy.AreaRegistry.clientBoxes = () -> {
            List<net.minecraft.world.phys.AABB> l = new ArrayList<>();
            for (HitboxSync.Box b : boxes) l.add(b.box());
            return l;
        };
    }

    /** Called once at client start to attach the hitbox source. */
    public static void init() {}

    private ClientHitboxes() {}

    public static void set(List<HitboxSync.Box> list) { boxes = new ArrayList<>(list); }

    public static List<HitboxSync.Box> all() { return boxes; }

    public static void clear() { boxes = new ArrayList<>(); }

    /** v753: box used to CLICK-SELECT buildings (collision and shape unchanged): low / small buildings (especially The Horde's)
     *  are stretched to at least PICK_H blocks tall and PICK_W blocks wide each way around the centre, for easy clicking in the RTS camera. */
    public static final double PICK_H = 6.0D, PICK_W = 8.0D;

    public static net.minecraft.world.phys.AABB pickBox(HitboxSync.Box b) {
        net.minecraft.world.phys.AABB a = b.box();
        double gx = Math.max(0D, (PICK_W - a.getXsize()) / 2D), gz = Math.max(0D, (PICK_W - a.getZsize()) / 2D);
        double top = Math.max(a.maxY, a.minY + PICK_H);
        return new net.minecraft.world.phys.AABB(a.minX - gx, a.minY, a.minZ - gz, a.maxX + gx, top, a.maxZ + gz);
    }
}

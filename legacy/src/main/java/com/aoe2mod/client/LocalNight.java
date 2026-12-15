package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.game.LocalNightRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * v815: RoN client time (ClientPacketMixin + ClientLevelMixin.tickTime): the client sky follows the real server time, except when the camera
 * (or the player) is inside a night source, where it slides to midnight ("time is distorted").
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
public final class LocalNight {
    private LocalNight() {}

    private static volatile List<int[]> zones = new ArrayList<>();
    private static long serverTime = -1L;
    private static int ticksSince;
    private static long cur = -1L;
    public static boolean distorted;

    public static void set(List<int[]> z, long dayTime) {
        zones = new ArrayList<>(z);
        serverTime = LocalNightRules.norm(Math.abs(dayTime));
        ticksSince = 0;
    }

    public static List<int[]> zones() { return zones; }

    /** Real (server) day time as known on the client, -1 before the first sync. */
    public static long realTime() { return serverTime < 0 ? -1L : LocalNightRules.norm(serverTime + ticksSince); }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel lv = mc.level;
        if (lv == null) { cur = -1L; serverTime = -1L; return; }
        if (serverTime < 0) return;
        if (!mc.isPaused()) ticksSince++;
        double x, z;
        if (RtsCamera.active) { x = RtsCamera.focusX(); z = RtsCamera.focusZ(); }
        else if (mc.player != null) { x = mc.player.getX(); z = mc.player.getZ(); }
        else return;
        long real = realTime();
        distorted = LocalNightRules.inside(zones, x, z);
        long target = distorted ? LocalNightRules.MIDNIGHT : real;
        if (cur < 0) cur = real;
        cur = LocalNightRules.step(cur, target, RtsCamera.active);
        lv.getLevelData().setDayTime(cur);
    }
}

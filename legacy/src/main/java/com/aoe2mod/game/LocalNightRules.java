package com.aoe2mod.game;

import java.util.List;
import java.util.Set;

/**
 * v815: pure rules of RoN's day / night (shared by client, server and tests).
 * Copied from Reign of Nether (TimeUtils, NightUtils, ClientLevelMixin.tickTime): a real day / night cycle, "day" for undead burning is
 * (500, 12500]; near a night source the client time slides to midnight, 100 ticks per tick (500 when the RTS camera is on and the time is far
 * from dawn / dusk); undead units burn under open sky in daytime unless they stand inside a night source.
 */
public final class LocalNightRules {
    private LocalNightRules() {}

    public static final long DAWN = 500L, DUSK = 12500L, MIDNIGHT = 18000L;
    /** RoN Mausoleum: the oldest one of each owner gives night in 60 blocks, every other one 40. */
    public static final int RANGE_MAIN = 60, RANGE_REDUCED = 40;
    /** RoN draws the circle 2 blocks inside so the border itself is safe to walk on. */
    public static final int VISIBLE_BORDER_ADJ = 2;
    /** Units that burn in daylight (RoN: zombies, skeletons, strays, drowned, zoglins, wither skeletons, phantoms; the Witherborn hero does not). */
    public static final Set<String> BURNS = Set.of("zombie", "zombie_brute", "skeleton_archer", "stray", "drowned", "zoglin", "wither_skeleton", "phantom");

    public static long norm(long t) { return ((t % 24000L) + 24000L) % 24000L; }

    public static boolean isDay(long time) {
        long n = norm(time);
        return n > DAWN && n <= DUSK;
    }

    public static boolean inside(List<int[]> list, double x, double z) {
        for (int[] q : list) {
            double dx = x - q[0], dz = z - q[1], r = q[2];
            if (dx * dx + dz * dz < r * r) return true;
        }
        return false;
    }

    /** RoN ClientLevelMixin.tickTime: one client tick of time moving toward `target` the shorter way round. */
    public static long step(long now, long target, boolean rts) {
        now = norm(now);
        long diff = 100L;
        if (rts && ((now > 2000 && now <= 10000) || (now > 14000 && now <= 22000))) diff = 500L;
        target = norm(target);
        long half = norm(target + 12000L);
        if (target < 12000 && (now > target && now <= half)) diff = -diff;
        else if (target >= 12000 && (now > target || now <= half)) diff = -diff;
        if (Math.abs(now - target) < Math.abs(diff)) return target;
        return norm(now + diff);
    }

    /** "12:30pm" (RoN TimeUtils.get12HourTimeStr). */
    public static String clock(long time) {
        long h = (norm(time) / 1000 + 6) % 24;
        String ampm = h >= 12 ? "pm" : "am";
        h = (h % 12 == 0) ? 12 : h % 12;
        long m = (norm(time) % 1000) * 60 / 1000;
        return String.format("%d:%02d%s", h, m, ampm);
    }

    /** Ticks from `now` until `target` (wraps a day). */
    public static long until(long now, long target) {
        now = norm(now);
        if (now > target) now -= 24000L;
        return target - now;
    }

    public static String mmss(long ticks) {
        int sec = (int) (ticks / 20), min = sec / 60;
        sec %= 60;
        return min == 0 ? sec + "s" : min + "m" + sec + "s";
    }
}

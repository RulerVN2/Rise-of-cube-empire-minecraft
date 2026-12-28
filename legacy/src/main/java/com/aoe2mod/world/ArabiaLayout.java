package com.aoe2mod.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Arabia map layout (pure Java, no Minecraft dependency so it can be tested apart):
 * terrain height, starting areas, forest clusters and deposits. All generated from the seed so chunks match.
 */
public final class ArabiaLayout {
    public interface Noise { double at(double x, double z); }

    /** kind: TREE / GOLD / STONE / BERRY. */
    public record Spot(int x, int z, int kind) {}

    public static final int TREE = 0, GOLD = 1, STONE = 2, BERRY = 3;
    public static final int BASE = 67, SEA = 63, MIN_Y = -64, GEN_DEPTH = 384;
    public static final int CELL = 40;
    /** Flat radius around the Town Center, and where terrain returns to normal. */
    public static final int FLAT_R = 24, BLEND_R = 46;

    public final int size, players, half;
    /** true = RoN Arabia map (size == RonMap.SIZE): terrain, forests, deposits, starting areas from baked data. */
    public final boolean ron;
    private final int[][] starts;

    public ArabiaLayout(int size, int players) {
        this.size = size;
        this.half = size / 2;
        this.ron = size == RonMap.SIZE;
        this.players = Math.max(1, Math.min(ron ? 4 : 8, players));          // v464: auto maps up to 8 players; the baked RoN map only has 4 starting areas
        int a = (int) (size * 0.3);
        int e = (int) (size * 0.42);                                              // 4 extra areas in the middle of map edges
        int[][] all = {{-a, -a}, {a, a}, {a, -a}, {-a, a}, {-e, 0}, {e, 0}, {0, -e}, {0, e}};
        if (ron) {
            RonMap m = RonMap.get();
            all = new int[][]{{m.startX(0), m.startZ(0)}, {m.startX(1), m.startZ(1)}, {m.startX(2), m.startZ(2)}, {m.startX(3), m.startZ(3)}};      // RoN: at most 4
        }
        this.starts = Arrays.copyOf(all, this.players);
    }

    /** The map's average floor height (used to set the default respawn). */
    public int baseY() { return ron ? RonMap.FLAT_Y : BASE; }

    public int startX(int slot) { return starts[slot % players][0]; }

    public int startZ(int slot) { return starts[slot % players][1]; }

    /** Sign toward map centre on the x / z axis (+1 or -1) of the starting area. */
    public int towardCenterX(int slot) { return startX(slot) < 0 ? 1 : -1; }      // areas mid-edge (coordinate 0): pick -1 / +1 freely, resource clusters stay on both sides of the start

    public int towardCenterZ(int slot) { return startZ(slot) < 0 ? 1 : -1; }

    public double startDistance(double x, double z) {
        double best = Double.MAX_VALUE;
        for (int[] s : starts) best = Math.min(best, Math.hypot(x - s[0], z - s[1]));
        return best;
    }

    private static double smooth(double t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    /** Hill sampling grid (blocks) and amplitude (blocks): gentle hills, no slope over 1 block between adjacent columns. */
    private static final int G = 16, AMP = 2;

    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }

    private static double hillAt(Noise hills, int gi, int gj) {
        double v = hills.at((double) gi * G, (double) gj * G);
        return Math.max(-AMP, Math.min(AMP, Math.round(v * 1.4)));
    }

    /**
     * Ground height (highest solid block) at (x, z). Terrain is a smooth function with slope under 1 block/block on each axis
     * (hills smoothly interpolated between samples G blocks apart, at most 2*AMP difference; fading at edges and around starts),
     * so after flooring adjacent columns differ by at most 1: walkers can go up and down everywhere.
     * `detail` unused (high frequency noise made 2-block steps).
     */
    public int height(int x, int z, Noise hills, Noise detail) {
        if (ron) return RonMap.get().ground(x, z);
        int gi = Math.floorDiv(x, G), gj = Math.floorDiv(z, G);
        double tx = smooth((x - gi * G) / (double) G), tz = smooth((z - gj * G) / (double) G);
        double rel = lerp(lerp(hillAt(hills, gi, gj), hillAt(hills, gi + 1, gj), tx),
                lerp(hillAt(hills, gi, gj + 1), hillAt(hills, gi + 1, gj + 1), tx), tz);
        double f = smooth((startDistance(x, z) - FLAT_R) / (double) (BLEND_R - FLAT_R));
        int e = half - Math.max(Math.abs(x), Math.abs(z));          // distance to the edge (negative = outside)
        double edgeF = smooth((e - 6) / 10.0);
        double h = BASE + rel * f * edgeF;
        if (e < 6) h -= 0.9 * (6 - e);                              // coast slopes evenly at 0.9 block/block, hills are gone by here
        return (int) Math.floor(Math.max(h, 24));
    }

    private static long mix(long seed, int a, int b, int salt) {
        long h = seed ^ (a * 0x9E3779B97F4A7C15L) ^ (b * 0xC2B2AE3D27D4EB4FL) ^ (salt * 0x165667B19E3779F9L);
        h ^= h >>> 33; h *= 0xff51afd7ed558ccdL; h ^= h >>> 33; h *= 0xc4ceb9fe1a85ec53L; h ^= h >>> 33;
        return h;
    }

    private boolean ok(int x, int z, double minStart) {
        return Math.abs(x) <= half - 8 && Math.abs(z) <= half - 8 && startDistance(x, z) >= minStart;
    }

    private static boolean tooClose(List<Spot> list, int x, int z) {
        for (Spot s : list) {
            int dx = s.x() - x, dz = s.z() - z;
            if (dx * dx + dz * dz < 5) return true;
        }
        return false;
    }

    private static final int[][] SHAPE_6 = {{0, 0}, {1, 0}, {2, 0}, {0, 1}, {1, 1}, {2, 1}};
    private static final int[][] SHAPE_7 = {{0, 0}, {1, 0}, {2, 0}, {0, 1}, {1, 1}, {0, 2}, {2, 2}};
    private static final int[][] SHAPE_5 = {{0, 0}, {1, 0}, {0, 1}, {2, 1}, {1, 2}};

    private void cluster(List<Spot> out, int kind, int[][] shape, int x0, int z0, double minStart) {
        for (int[] p : shape) {
            int x = x0 + p[0], z = z0 + p[1];
            if (ok(x, z, minStart)) out.add(new Spot(x, z, kind));
        }
    }

    private void forest(List<Spot> out, Random r, int cx, int cz, int radius, int count, double minStart) {
        List<Spot> local = new ArrayList<>();
        for (int k = 0; k < count; k++) {
            double a = r.nextDouble() * Math.PI * 2, d = radius * Math.sqrt(r.nextDouble());
            int x = cx + (int) Math.round(Math.cos(a) * d), z = cz + (int) Math.round(Math.sin(a) * d);
            if (!ok(x, z, minStart) || tooClose(local, x, z)) continue;
            local.add(new Spot(x, z, TREE));
        }
        out.addAll(local);
    }

    /** Resource deposits + forest around a player's Town Center (mirrored between players). */
    private void startSpots(long seed, int slot, List<Spot> out) {
        int sx = starts[slot][0], sz = starts[slot][1];
        int mx = towardCenterX(slot), mz = towardCenterZ(slot);
        cluster(out, BERRY, SHAPE_6, sx + mx * 16, sz + mz * -12, 0);
        cluster(out, GOLD, SHAPE_7, sx + mx * -14, sz + mz * -14, 0);          // WC3 style main mine: behind the base, ~20 blocks
        cluster(out, STONE, SHAPE_5, sx + mx * -19, sz + mz * 13, 0);
        forest(out, new Random(mix(seed, slot, 7, 3)), sx + mx * 23, sz + mz * 17, 7, 70, 0);
        cluster(out, GOLD, SHAPE_6, sx + mx * 38, sz + mz * 18, 0);          // the player's expansion gold mine (WC3 style): in front of the start, ~42 blocks, mirrored like the near deposits
    }

    /** Neutral gold mines mid map (owned by nobody): map centre and four on the axes, size/8 from centre; shifted off starting areas. */
    private void centralGold(List<Spot> out) {
        int r = size / 8;
        cluster(out, GOLD, SHAPE_7, -1, -1, 36);
        cluster(out, GOLD, SHAPE_6, r - 1, -1, 36);
        cluster(out, GOLD, SHAPE_6, -r - 1, -1, 36);
        cluster(out, GOLD, SHAPE_6, -1, r - 1, 36);
        cluster(out, GOLD, SHAPE_6, -1, -r - 1, 36);
    }

    private void cellSpots(long seed, int cx, int cz, List<Spot> out) {
        Random r = new Random(mix(seed, cx, cz, 1));
        boolean forest = r.nextDouble() < 0.8;
        int fx = cx * CELL + r.nextInt(CELL), fz = cz * CELL + r.nextInt(CELL);
        int rad = 5 + r.nextInt(5);                                  // compact forest 5-9 blocks, planted densely rather than sparse
        int n = (int) (rad * rad * 1.7);
        Random fr = new Random(r.nextLong());
        if (forest) forest(out, fr, fx, fz, rad, n, 38);
        double pg = r.nextDouble(), ps = r.nextDouble(), pb = r.nextDouble();
        int gx = cx * CELL + r.nextInt(CELL - 4), gz = cz * CELL + r.nextInt(CELL - 4);
        int sx = cx * CELL + r.nextInt(CELL - 4), sz = cz * CELL + r.nextInt(CELL - 4);
        int bx = cx * CELL + r.nextInt(CELL - 4), bz = cz * CELL + r.nextInt(CELL - 4);
        if (ps < 0.22) cluster(out, STONE, SHAPE_5, sx, sz, 44);
        if (pb < 0.18) cluster(out, BERRY, SHAPE_6, bx, bz, 40);
    }

    /** Every tree / mine with coordinates within the box [minX..maxX] x [minZ..maxZ]. */
    public List<Spot> spots(long seed, int minX, int minZ, int maxX, int maxZ) {
        List<Spot> all = new ArrayList<>();
        if (ron) {                                                   // preview: trunk base (lowest log), mines, pumpkin fields
            java.util.Set<Long> logs = new java.util.HashSet<>();
            for (RonMap.Obj o : RonMap.get().all()) if (o.type() == RonMap.LOG) logs.add(((long) o.x() << 40) ^ ((long) o.z() << 16) ^ o.y());
            for (RonMap.Obj o : RonMap.get().all()) {
                int kind = switch (o.type()) {
                    case RonMap.LOG -> logs.contains(((long) o.x() << 40) ^ ((long) o.z() << 16) ^ (o.y() - 1)) ? -1 : TREE;
                    case RonMap.GOLD -> GOLD;
                    case RonMap.STONE -> STONE;
                    case RonMap.PUMPKIN -> o.y() <= RonMap.FLAT_Y + 3 ? BERRY : -1;
                    default -> -1;
                };
                if (kind >= 0 && o.x() >= minX && o.x() <= maxX && o.z() >= minZ && o.z() <= maxZ) all.add(new Spot(o.x(), o.z(), kind));
            }
            return all;
        }
        for (int i = 0; i < players; i++) startSpots(seed, i, all);
        centralGold(all);
        int c0x = Math.floorDiv(minX - 16, CELL), c1x = Math.floorDiv(maxX + 16, CELL);
        int c0z = Math.floorDiv(minZ - 16, CELL), c1z = Math.floorDiv(maxZ + 16, CELL);
        for (int cx = c0x; cx <= c1x; cx++) for (int cz = c0z; cz <= c1z; cz++) cellSpots(seed, cx, cz, all);
        all.removeIf(s -> s.x() < minX || s.x() > maxX || s.z() < minZ || s.z() > maxZ);
        return all;
    }
}

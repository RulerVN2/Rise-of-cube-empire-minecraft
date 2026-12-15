package com.aoe2mod.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Bố cục map Arabia (thuần Java, không phụ thuộc Minecraft để kiểm tra riêng được):
 * chiều cao địa hình, vị trí khu xuất phát, cụm rừng và mỏ. Tất cả sinh theo seed nên mọi chunk đều khớp nhau.
 */
public final class ArabiaLayout {
    public interface Noise { double at(double x, double z); }

    /** kind: TREE / GOLD / STONE / BERRY. */
    public record Spot(int x, int z, int kind) {}

    public static final int TREE = 0, GOLD = 1, STONE = 2, BERRY = 3;
    public static final int BASE = 67, SEA = 63, MIN_Y = -64, GEN_DEPTH = 384;
    public static final int CELL = 40;
    /** Bán kính vùng phẳng quanh Town Center, và nơi địa hình trở lại bình thường. */
    public static final int FLAT_R = 24, BLEND_R = 46;

    public final int size, players, half;
    /** true = map RoN Arabia (size == RonMap.SIZE): địa hình, rừng, mỏ, khu xuất phát lấy từ dữ liệu nướng sẵn. */
    public final boolean ron;
    private final int[][] starts;

    public ArabiaLayout(int size, int players) {
        this.size = size;
        this.half = size / 2;
        this.ron = size == RonMap.SIZE;
        this.players = Math.max(1, Math.min(ron ? 4 : 8, players));          // v464: map sinh tự động tới 8 người; bản đồ nướng sẵn RoN chỉ có 4 khu xuất phát
        int a = (int) (size * 0.3);
        int e = (int) (size * 0.42);                                              // 4 khu thêm nằm giữa cạnh map
        int[][] all = {{-a, -a}, {a, a}, {a, -a}, {-a, a}, {-e, 0}, {e, 0}, {0, -e}, {0, e}};
        if (ron) {
            RonMap m = RonMap.get();
            all = new int[][]{{m.startX(0), m.startZ(0)}, {m.startX(1), m.startZ(1)}, {m.startX(2), m.startZ(2)}, {m.startX(3), m.startZ(3)}};      // RoN: tối đa 4
        }
        this.starts = Arrays.copyOf(all, this.players);
    }

    /** Độ cao nền trung bình của map (dùng đặt điểm hồi sinh mặc định). */
    public int baseY() { return ron ? RonMap.FLAT_Y : BASE; }

    public int startX(int slot) { return starts[slot % players][0]; }

    public int startZ(int slot) { return starts[slot % players][1]; }

    /** Dấu hướng về tâm map theo trục x / z (+1 hoặc -1) của khu xuất phát. */
    public int towardCenterX(int slot) { return startX(slot) < 0 ? 1 : -1; }      // khu ở giữa cạnh (toạ độ 0): chọn -1 / +1 tuỳ ý, cụm tài nguyên vẫn nằm hai bên khu xuất phát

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

    /** Lưới lấy mẫu đồi (block) và biên độ đồi (block): đồi thoải, mọi chỗ dốc không quá 1 block giữa hai cột kề nhau. */
    private static final int G = 16, AMP = 2;

    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }

    private static double hillAt(Noise hills, int gi, int gj) {
        double v = hills.at((double) gi * G, (double) gj * G);
        return Math.max(-AMP, Math.min(AMP, Math.round(v * 1.4)));
    }

    /**
     * Độ cao mặt đất (block đặc cao nhất) tại (x, z). Địa hình là hàm trơn có độ dốc theo mỗi trục dưới 1 block/block
     * (đồi nội suy mượt giữa các mẫu cách nhau G block, chênh tối đa 2*AMP; mờ dần ở biên và quanh khu xuất phát),
     * nên sau khi làm tròn xuống, hai cột kề nhau luôn chênh không quá 1 block: lính đi bộ lên xuống được mọi nơi.
     * `detail` không còn dùng (nhiễu tần số cao làm ra bậc 2 block).
     */
    public int height(int x, int z, Noise hills, Noise detail) {
        if (ron) return RonMap.get().ground(x, z);
        int gi = Math.floorDiv(x, G), gj = Math.floorDiv(z, G);
        double tx = smooth((x - gi * G) / (double) G), tz = smooth((z - gj * G) / (double) G);
        double rel = lerp(lerp(hillAt(hills, gi, gj), hillAt(hills, gi + 1, gj), tx),
                lerp(hillAt(hills, gi, gj + 1), hillAt(hills, gi + 1, gj + 1), tx), tz);
        double f = smooth((startDistance(x, z) - FLAT_R) / (double) (BLEND_R - FLAT_R));
        int e = half - Math.max(Math.abs(x), Math.abs(z));          // khoảng cách tới biên (âm = ngoài biên)
        double edgeF = smooth((e - 6) / 10.0);
        double h = BASE + rel * f * edgeF;
        if (e < 6) h -= 0.9 * (6 - e);                              // bờ biển dốc đều 0,9 block/block, đồi đã tắt hẳn ở đây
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

    /** Bãi tài nguyên + rừng quanh Town Center của một người chơi (đối xứng gương giữa các người chơi). */
    private void startSpots(long seed, int slot, List<Spot> out) {
        int sx = starts[slot][0], sz = starts[slot][1];
        int mx = towardCenterX(slot), mz = towardCenterZ(slot);
        cluster(out, BERRY, SHAPE_6, sx + mx * 16, sz + mz * -12, 0);
        cluster(out, GOLD, SHAPE_7, sx + mx * -14, sz + mz * -14, 0);          // mỏ chính kiểu WC3: sau lưng căn cứ, ~20 block
        cluster(out, STONE, SHAPE_5, sx + mx * -19, sz + mz * 13, 0);
        forest(out, new Random(mix(seed, slot, 7, 3)), sx + mx * 23, sz + mz * 17, 7, 70, 0);
        cluster(out, GOLD, SHAPE_6, sx + mx * 38, sz + mz * 18, 0);          // mỏ vàng expansion của người chơi (kiểu WC3): phía trước khu xuất phát, ~42 block, đối xứng gương như bãi vàng gần
    }

    /** Mỏ vàng trung lập ở giữa map (không thuộc ai): tâm map và bốn mỏ trên hai trục, cách tâm size/8; dịch ra khỏi khu xuất phát nếu trùng. */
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
        int rad = 5 + r.nextInt(5);                                  // rừng gọn 5-9 block, trồng dày liền nhau thay vì thưa như trước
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

    /** Mọi cây / mỏ có tọa độ nằm trong hộp [minX..maxX] x [minZ..maxZ]. */
    public List<Spot> spots(long seed, int minX, int minZ, int maxX, int maxZ) {
        List<Spot> all = new ArrayList<>();
        if (ron) {                                                   // xem trước: gốc cây (khúc gỗ thấp nhất), mỏ, bãi bí ngô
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

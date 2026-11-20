package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Điều hướng của tàu (v414): A* trên lưới 2D ở mặt nước, chỉ qua các ô ShipWater.navigable (nước sâu, cách bờ ~1 block), nên tàu không bao giờ
 * được dẫn vào bãi cạn hay sát đất. Đích không tới được (trên bờ, trong vịnh hẹp): đi tới ô nước gần đích nhất. Không dùng pathfinder vanilla.
 * Đường thẳng thông thoáng thì đi thẳng (không A*); kết quả A* được kéo thẳng (bỏ các điểm giữa nhìn thấy nhau) cho tàu chạy mượt.
 */
public class ShipNavigation extends PathNavigation {
    private static final int MAX_EXPAND = 3000;
    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    @Nullable private BlockPos lastGoal;
    private long lastTime;
    private int stuck;
    private double lastX, lastZ;

    public ShipNavigation(Mob mob, Level level) { super(mob, level); }

    @Override
    protected PathFinder createPathFinder(int maxVisited) {          // bắt buộc phải có, nhưng không dùng tới
        this.nodeEvaluator = new SwimNodeEvaluator(false);
        return new PathFinder(this.nodeEvaluator, maxVisited);
    }

    @Override protected Vec3 getTempMobPos() { return this.mob.position(); }
    @Override protected boolean canUpdatePath() { return true; }
    @Override public boolean isStableDestination(BlockPos pos) { return true; }

    @Nullable @Override public Path createPath(BlockPos pos, int accuracy) { return shipPath(pos); }
    @Nullable @Override public Path createPath(Entity entity, int accuracy) { return shipPath(entity.blockPosition()); }

    /** Bộ nhớ đệm cho một lần tìm đường: wet / navigable theo ô. */
    private final class Cells {
        final int sea;
        final int sx, sz;
        final Map<Long, Boolean> wet = new HashMap<>(), nav = new HashMap<>();

        Cells(int sea, int sx, int sz) { this.sea = sea; this.sx = sx; this.sz = sz; }

        boolean wet(int x, int z) {
            return wet.computeIfAbsent(key(x, z), k -> ShipWater.wet(level, x, sea, z));
        }

        boolean nav(int x, int z) {
            Boolean b = nav.get(key(x, z));
            if (b != null) return b;
            boolean ok = wet(x, z) && level.getFluidState(new BlockPos(x, sea - 1, z)).is(net.minecraft.tags.FluidTags.WATER);
            for (int dx = -ShipWater.CLEAR; ok && dx <= ShipWater.CLEAR; dx++)
                for (int dz = -ShipWater.CLEAR; ok && dz <= ShipWater.CLEAR; dz++)
                    if (!wet(x + dx, z + dz)) ok = false;
            // tàu đang kẹt gần bờ: cho phép các ô nước sát chỗ đang đứng để tự lui ra
            if (!ok && Math.abs(x - sx) <= 3 && Math.abs(z - sz) <= 3 && wet(x, z)) ok = true;
            nav.put(key(x, z), ok);
            return ok;
        }

        /** v493: ô "thoáng": cả vùng 5x5 quanh nó đều có nước. Dùng khi kéo thẳng đường đi để tàu không cắt góc sát bờ (thân tàu rộng 2,2 nên 3x3 chỉ đủ cho đi thẳng giữa kênh). */
        boolean roomy(int x, int z) {
            if (!nav(x, z)) return false;
            int r = ShipWater.CLEAR + 1;
            for (int dx = -r; dx <= r; dx++)
                for (int dz = -r; dz <= r; dz++)
                    if (!wet(x + dx, z + dz) && !(Math.abs(x + dx - sx) <= 3 && Math.abs(z + dz - sz) <= 3)) return false;
            return true;
        }

        /** Đoạn thẳng giữa tâm hai ô có toàn ô thoáng không. */
        boolean line(int x0, int z0, int x1, int z1) {
            double dx = x1 - x0, dz = z1 - z0;
            int n = (int) Math.ceil(Math.sqrt(dx * dx + dz * dz) * 2.0D);
            for (int i = 0; i <= n; i++) {
                double t = n == 0 ? 0.0D : (double) i / n;
                if (!roomy(Mth.floor(x0 + 0.5D + dx * t), Mth.floor(z0 + 0.5D + dz * t))) return false;
            }
            return true;
        }
    }

    private static long key(int x, int z) { return ((long) x << 32) | (z & 0xFFFFFFFFL); }

    private static final class N {
        final int x, z;
        final float g, f;
        final N parent;
        boolean closed;

        N(int x, int z, float g, float f, N parent) { this.x = x; this.z = z; this.g = g; this.f = f; this.parent = parent; }
    }

    @Nullable
    private Path shipPath(BlockPos goal) {
        if (this.level.isClientSide) return null;
        long now = this.level.getGameTime();
        if (this.path != null && !this.path.isDone() && lastGoal != null && lastGoal.distManhattan(goal) <= 1 && now - lastTime < 20L) return this.path;   // vừa tính xong: không tính lại mỗi tick
        int sx = Mth.floor(this.mob.getX()), sz = Mth.floor(this.mob.getZ());
        int sea = ShipWater.surface(this.level, sx, sz, Mth.floor(this.mob.getY()) + 1);
        if (sea == ShipWater.NONE) return null;
        lastGoal = goal.immutable();
        lastTime = now;
        int gx = goal.getX(), gz = goal.getZ();
        Cells c = new Cells(sea, sx, sz);
        if (sx == gx && sz == gz) return null;
        if (c.nav(gx, gz) && c.line(sx, sz, gx, gz)) return new Path(new ArrayList<>(List.of(new Node(gx, sea, gz))), goal, true);

        Map<Long, N> all = new HashMap<>();
        PriorityQueue<N> open = new PriorityQueue<>((a, b) -> Float.compare(a.f, b.f));
        N start = new N(sx, sz, 0.0F, h(sx, sz, gx, gz), null);
        all.put(key(sx, sz), start);
        open.add(start);
        N best = start;
        float bestH = h(sx, sz, gx, gz);
        int expanded = 0;
        while (!open.isEmpty() && expanded < MAX_EXPAND) {
            N n = open.poll();
            if (n.closed) continue;
            n.closed = true;
            expanded++;
            float hn = h(n.x, n.z, gx, gz);
            if (hn < bestH) { bestH = hn; best = n; }
            if (n.x == gx && n.z == gz) { best = n; break; }
            for (int[] d : DIRS) {
                int nx = n.x + d[0], nz = n.z + d[1];
                if (!c.nav(nx, nz)) continue;
                boolean diag = d[0] != 0 && d[1] != 0;
                if (diag && (!c.nav(n.x + d[0], n.z) || !c.nav(n.x, n.z + d[1]))) continue;      // không cắt góc qua bờ
                float ng = n.g + (diag ? 1.4142F : 1.0F);
                long k = key(nx, nz);
                N m = all.get(k);
                if (m != null && (m.closed || m.g <= ng)) continue;
                if (m != null) m.closed = true;                                   // bản cũ trong hàng đợi: bỏ
                N nn = new N(nx, nz, ng, ng + 1.2F * h(nx, nz, gx, gz), n);
                all.put(k, nn);
                open.add(nn);
            }
        }
        if (best == start) return null;
        List<N> chain = new ArrayList<>();
        for (N n = best; n != null && n != start; n = n.parent) chain.add(0, n);
        // kéo thẳng: từ điểm neo, nhảy tới điểm xa nhất còn nhìn thấy
        List<Node> nodes = new ArrayList<>();
        int ax = sx, az = sz, i = 0;
        while (i < chain.size()) {
            int far = i;
            for (int j = Math.min(chain.size() - 1, i + 24); j > i; j--) {
                if (c.line(ax, az, chain.get(j).x, chain.get(j).z)) { far = j; break; }
            }
            N w = chain.get(far);
            nodes.add(new Node(w.x, sea, w.z));
            ax = w.x; az = w.z;
            i = far + 1;
        }
        return new Path(nodes, goal, best.x == gx && best.z == gz);
    }

    private static float h(int x, int z, int gx, int gz) {
        int dx = Math.abs(x - gx), dz = Math.abs(z - gz);
        return Math.max(dx, dz) + 0.4142F * Math.min(dx, dz);
    }

    @Override
    public void tick() {
        ++this.tick;
        if (isDone()) return;
        Node n = this.path.getNextNode();
        double dx = n.x + 0.5D - this.mob.getX(), dz = n.z + 0.5D - this.mob.getZ();
        boolean last = this.path.getNextNodeIndex() >= this.path.getNodeCount() - 1;
        double r = last ? 0.9D : 1.6D;
        if (dx * dx + dz * dz < r * r) {
            this.path.advance();
            if (this.path.isDone()) return;
            n = this.path.getNextNode();
        }
        this.mob.getMoveControl().setWantedPosition(n.x + 0.5D, this.mob.getY(), n.z + 0.5D, this.speedModifier);
        if (this.tick % 40 == 0) {                                   // 2 giây không nhích: bỏ đường, goal sẽ tìm lại
            double mx = this.mob.getX() - lastX, mz = this.mob.getZ() - lastZ;
            if (mx * mx + mz * mz < 0.25D) {
                if (++stuck >= 2) { stuck = 0; lastGoal = null; stop(); }
            } else stuck = 0;
            lastX = this.mob.getX();
            lastZ = this.mob.getZ();
        }
    }
}

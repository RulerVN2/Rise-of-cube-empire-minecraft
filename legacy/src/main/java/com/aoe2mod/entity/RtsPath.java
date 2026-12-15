package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;

/**
 * v919: a small synchronous grid A* in the style of RoN's GridAStar / GridNeighbors (RoN is GPL-3.0), used as the FALLBACK when the vanilla path
 * search finds nothing (or the unit has been stuck): standing cells (solid floor, free body space), 8 directions, steps of +1 up, drops up to 3,
 * no corner cutting, wide bodies need a free 2x2, fire / lava / cactus cells are avoided. Returns a vanilla Path so the usual navigation follows it.
 * If the goal cannot be reached the path leads to the reachable cell closest to it (RoN follows partial paths too).
 */
public final class RtsPath {
    private RtsPath() {}

    public static final int MAX_FALL = 3;
    private static final int MAX_RADIUS = 64;

    private record Key(int x, int y, int z) {}

    private static final class N implements Comparable<N> {
        final int x, y, z; double g, f; N parent; boolean closed;
        N(int x, int y, int z) { this.x = x; this.y = y; this.z = z; }
        @Override public int compareTo(N o) { return Double.compare(f, o.f); }
    }

    private static final class Ctx {
        final Level lv; final int height; final boolean wide; final HashMap<Long, Boolean> free = new HashMap<>(), floor = new HashMap<>();
        final BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
        Ctx(Level lv, int height, boolean wide) { this.lv = lv; this.height = height; this.wide = wide; }

        boolean passable(int x, int y, int z) {
            long k = BlockPos.asLong(x, y, z);
            Boolean c = free.get(k);
            if (c != null) return c;
            BlockState s = lv.getBlockState(mp.set(x, y, z));
            boolean ok = s.getCollisionShape(lv, mp).isEmpty() && s.getFluidState().isEmpty()
                    && !s.is(Blocks.FIRE) && !s.is(Blocks.SOUL_FIRE) && !s.is(Blocks.CAMPFIRE) && !s.is(Blocks.SWEET_BERRY_BUSH) && !s.is(Blocks.COBWEB);
            free.put(k, ok);
            return ok;
        }

        boolean solidFloor(int x, int y, int z) {
            long k = BlockPos.asLong(x, y, z);
            Boolean c = floor.get(k);
            if (c != null) return c;
            BlockState s = lv.getBlockState(mp.set(x, y, z));
            boolean ok = !s.getCollisionShape(lv, mp).isEmpty() && s.getFluidState().isEmpty() && !s.is(Blocks.MAGMA_BLOCK) && !s.is(Blocks.CACTUS)
                    && !s.is(BlockTags.LEAVES) && !s.is(BlockTags.FENCES) && !s.is(BlockTags.WALLS);
            floor.put(k, ok);
            return ok;
        }

        boolean bodyFree(int x, int y, int z) {
            for (int h = 0; h < height; h++) if (!passable(x, y + h, z)) return false;
            return true;
        }

        boolean standable(int x, int y, int z) {
            if (!solidFloor(x, y - 1, z) || !bodyFree(x, y, z)) return false;
            if (wide) return bodyFree(x + 1, y, z) && bodyFree(x, y, z + 1) && bodyFree(x + 1, y, z + 1);
            return true;
        }
    }

    /** A path from the mob to `goal`, or null when there is no usable start cell or not even a partial route. */
    public static Path find(Mob mob, BlockPos goal, int maxNodes) {
        Level lv = mob.level();
        int height = Math.max(2, (int) Math.ceil(mob.getBbHeight()));
        Ctx c = new Ctx(lv, height, mob.getBbWidth() > 1.2F);
        BlockPos sp = mob.blockPosition();
        int sy = Integer.MIN_VALUE;
        for (int dy = 0; dy >= -3; dy--) if (c.standable(sp.getX(), sp.getY() + dy, sp.getZ())) { sy = sp.getY() + dy; break; }
        if (sy == Integer.MIN_VALUE) for (int dy = 1; dy <= 2; dy++) if (c.standable(sp.getX(), sp.getY() + dy, sp.getZ())) { sy = sp.getY() + dy; break; }
        if (sy == Integer.MIN_VALUE) return null;
        int gx = goal.getX(), gz = goal.getZ(), gy = goal.getY();
        HashMap<Key, N> nodes = new HashMap<>();
        PriorityQueue<N> open = new PriorityQueue<>();
        N start = new N(sp.getX(), sy, sp.getZ());
        start.f = h(start.x, start.y, start.z, gx, gy, gz);
        nodes.put(new Key(start.x, start.y, start.z), start);
        open.add(start);
        N best = start;
        double bestH = start.f;
        N goalNode = null;
        int expanded = 0;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        while (!open.isEmpty() && expanded < maxNodes) {
            N n = open.poll();
            if (n.closed) continue;
            n.closed = true;
            expanded++;
            double hh = h(n.x, n.y, n.z, gx, gy, gz);
            if (hh < bestH) { bestH = hh; best = n; }
            if (Math.abs(n.x - gx) <= 1 && Math.abs(n.z - gz) <= 1 && Math.abs(n.y - gy) <= 2) { goalNode = n; break; }
            for (int[] d : dirs) {
                int nx = n.x + d[0], nz = n.z + d[1];
                if (Math.abs(nx - sp.getX()) > MAX_RADIUS || Math.abs(nz - sp.getZ()) > MAX_RADIUS) continue;
                boolean diag = d[0] != 0 && d[1] != 0;
                int ny = Integer.MIN_VALUE;
                double extra = 0;
                if (c.standable(nx, n.y, nz)) ny = n.y;
                else if (c.bodyFree(n.x, n.y + height, n.z) && c.standable(nx, n.y + 1, nz)) { ny = n.y + 1; extra = 0.5; }       // step up one block (head room above the current cell)
                else if (c.bodyFree(nx, n.y, nz)) {                                                                                  // drop
                    for (int dy = 1; dy <= MAX_FALL; dy++) if (c.standable(nx, n.y - dy, nz)) { ny = n.y - dy; extra = 0.3 * dy; break; }
                }
                if (ny == Integer.MIN_VALUE) continue;
                if (diag) {                                                                                                          // no corner cutting
                    int my = Math.max(n.y, ny);
                    if (!c.bodyFree(n.x + d[0], my, n.z) || !c.bodyFree(n.x, my, n.z + d[1])) continue;
                }
                double ng = n.g + (diag ? 1.414D : 1.0D) + extra;
                Key k = new Key(nx, ny, nz);
                N m = nodes.get(k);
                if (m == null) { m = new N(nx, ny, nz); m.g = Double.MAX_VALUE; nodes.put(k, m); }
                if (m.closed || ng >= m.g) continue;
                m.g = ng; m.parent = n; m.f = ng + h(nx, ny, nz, gx, gy, gz);
                open.add(m);
            }
        }
        N end = goalNode != null ? goalNode : best;
        if (end == start) return null;
        List<Node> out = new ArrayList<>();
        for (N p = end; p != null; p = p.parent) out.add(new Node(p.x, p.y, p.z));
        Collections.reverse(out);
        return new Path(out, new BlockPos(end.x, end.y, end.z), goalNode != null);
    }

    /** Vanilla moveTo, and when its path does not reach the goal the grid A* above is tried and used if it does. Ground units only. */
    public static boolean moveTo(Mob mob, double x, double y, double z, double speed) {
        var nav = mob.getNavigation();
        BlockPos goal = BlockPos.containing(x, y, z);
        Path vp = nav.createPath(goal, 1);
        if ((vp == null || !vp.canReach()) && mob.onGround() && !(mob instanceof AoeUnitEntity u && (u.isAirUnit() || u.isShip()))) {
            Path fp = find(mob, goal, 6000);
            if (fp != null && fp.canReach()) return nav.moveTo(fp, speed);
        }
        return vp != null && nav.moveTo(vp, speed);
    }

    private static double h(int x, int y, int z, int gx, int gy, int gz) {
        double dx = Math.abs(x - gx), dz = Math.abs(z - gz);
        return Math.max(dx, dz) + 0.414D * Math.min(dx, dz) + Math.abs(y - gy) * 0.2D;
    }
}

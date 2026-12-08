package com.aoe2mod.building;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Hình học "ra/vào" công trình: nửa cạnh vùng chiếm (không phụ thuộc hướng xoay), điểm đứng bên ngoài để sinh lính
 * và điểm tiếp cận ở mép công trình để dân làng nộp tài nguyên mà không phải chui vào trong nhà.
 */
public final class BuildingExits {
    private BuildingExits() {}

    /** Nửa cạnh lớn nhất của công trình có lõi loại `kind` (0 nếu lõi không thuộc công trình: Drop-off, Work Area). */
    public static int half(AreaKind kind) {
        for (Building b : Building.values()) {
            if (b.core == kind) return Math.max(b.width, b.depth) / 2;
        }
        return 0;
    }

    /** Nửa cạnh lớn nhất của vùng chiếm (không phụ thuộc hướng xoay). */
    public static int half(Building b) { return Math.max(b.width, b.depth) / 2; }

    /** v751: theo khung của bộ kiến trúc `v`. */
    public static int half(Building b, String v) { return Math.max(b.w(v), b.d(v)) / 2; }

    private static int height(AreaKind kind) {
        for (Building b : Building.values()) {
            if (b.core == kind) return b.height;
        }
        return 3;
    }

    /** Ô đứng được ngoài trời ở (x, z), hoặc null. */
    @Nullable
    private static BlockPos standAt(Level level, int x, int z, int coreY) {
        BlockPos probe = new BlockPos(x, 0, z);
        if (!level.hasChunkAt(probe)) return null;
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos p = new BlockPos(x, y, z);
        if (Math.abs(y - coreY) > 5) return null;
        if (!level.getBlockState(p.below()).isSolid() || !level.getBlockState(p.below()).getFluidState().isEmpty()) return null;
        if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty() || !level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) return null;
        if (!level.getFluidState(p).isEmpty()) return null;
        return p;
    }

    /** Ô đứng được gần (x, z) nhất (tìm tối đa 3 ô quanh), hoặc null. */
    @Nullable
    public static BlockPos standNear(Level level, int x, int z, int coreY) {
        for (int r = 0; r <= 3; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    BlockPos p = standAt(level, x + dx, z + dz, coreY);
                    if (p != null) return p;
                }
            }
        }
        return null;
    }

    /** Điểm đứng ngoài vùng chiếm của công trình (gần nhất có thể, chọn ngẫu nhiên trong cùng một vòng). */
    public static BlockPos exitFor(Level level, BlockPos core, AreaKind kind) {
        int half = half(kind);
        for (int r = half + 2; r <= half + 12; r++) {
            List<BlockPos> ring = new ArrayList<>();
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    BlockPos p = standAt(level, core.getX() + dx, core.getZ() + dz, core.getY());
                    if (p != null) ring.add(p);
                }
            }
            if (!ring.isEmpty()) return ring.get(level.random.nextInt(ring.size()));
        }
        return core.above();
    }

    /** Điểm ở mép công trình (cách vùng chiếm 2 block) hướng về phía `from`, để tiếp cận nộp tài nguyên. */
    public static BlockPos approachPoint(Level level, BlockPos core, AreaKind kind, BlockPos from) {
        BlockPos p = approachPoint(level, core, half(kind), from);
        return p == null ? exitFor(level, core, kind) : p;
    }

    /** Như trên với nửa cạnh cho trước; trả về `core` nếu half = 0, null nếu không có chỗ đứng. */
    @Nullable
    public static BlockPos approachPoint(Level level, BlockPos core, int half, BlockPos from) {
        if (half == 0) return core;
        int lim = half + 2;
        int dx = Math.max(-lim, Math.min(lim, from.getX() - core.getX()));
        int dz = Math.max(-lim, Math.min(lim, from.getZ() - core.getZ()));
        if (Math.abs(dx) < lim && Math.abs(dz) < lim) {          // đang ở trong vùng: đẩy ra mép gần nhất
            if (Math.abs(dx) >= Math.abs(dz)) dx = dx >= 0 ? lim : -lim; else dz = dz >= 0 ? lim : -lim;
        }
        return standAt(level, core.getX() + dx, core.getZ() + dz, core.getY());
    }

    /** Đã tới đủ gần để nộp: trong cách vùng chiếm 3 block (hoặc 2,5 block quanh Drop-off) và cùng tầng. */
    public static boolean atEdge(BlockPos core, AreaKind kind, Vec3 pos) { return atEdge(core, half(kind), pos); }

    public static boolean atEdge(BlockPos core, int half, Vec3 pos) {
        double dx = Math.abs(pos.x - (core.getX() + 0.5D)), dz = Math.abs(pos.z - (core.getZ() + 0.5D));
        if (half == 0) return dx * dx + dz * dz + Math.pow(pos.y - core.getY(), 2) <= 6.25D;
        return Math.max(dx, dz) <= half + 3.0D && Math.abs(pos.y - core.getY()) <= 6.0D;
    }

    /**
     * Đưa mọi lính/dân của `owner` đang kẹt bên trong vùng chiếm công trình của họ ra ngoài (lệnh /aoe2 unstick).
     * Trả về số đơn vị đã đưa ra.
     */
    public static int evict(ServerLevel level, UUID owner) {
        int moved = 0;
        for (OwnedBlockEntity be : AreaRegistry.coresOf(level, owner)) {
            int half = half(be.getKind());
            if (half == 0) continue;
            BlockPos core = be.getBlockPos();
            AABB box = new AABB(core).inflate(half, 0, half).expandTowards(0, height(be.getKind()), 0).expandTowards(0, -2, 0);
            for (Mob m : level.getEntitiesOfClass(Mob.class, box, e -> (e instanceof AoeUnitEntity || e instanceof VillagerUnit) && e.isAlive())) {
                UUID o = m instanceof AoeUnitEntity u ? u.getOwnerUUID().orElse(null) : ((VillagerUnit) m).getOwnerUUID().orElse(null);
                if (!owner.equals(o)) continue;
                BlockPos out = exitFor(level, core, be.getKind());
                Entity target = m.getVehicle() != null ? m.getVehicle() : m;
                target.moveTo(out.getX() + 0.5D, out.getY(), out.getZ() + 0.5D, target.getYRot(), target.getXRot());
                target.setDeltaMovement(Vec3.ZERO);
                m.getNavigation().stop();
                moved++;
            }
        }
        return moved;
    }

    /**
     * Gọi mỗi ~20 tick từ đơn vị của `owner`: nếu đứng trong vùng chiếm của công trình của chính mình quá 5 giây
     * (kẹt trong nhà) thì đưa ra ngoài.
     */
    public static void escapeIfInside(Mob m, UUID owner) {
        if (!(m.level() instanceof ServerLevel level) || m.isPassenger() && !(m.getVehicle() instanceof Mob)) return;
        Entity body = m.getVehicle() != null ? m.getVehicle() : m;
        for (OwnedBlockEntity be : AreaRegistry.coresOf(level, owner)) {
            int half = half(be.getKind());
            if (half == 0) continue;
            BlockPos c = be.getBlockPos();
            net.minecraft.world.phys.AABB hb = be.hitbox();       // vùng chiếm thật (theo hướng xoay), không phải hình vuông ngoại tiếp
            boolean in = hb != null
                    ? body.getX() > hb.minX + 0.2D && body.getX() < hb.maxX - 0.2D && body.getZ() > hb.minZ + 0.2D && body.getZ() < hb.maxZ - 0.2D
                      && body.getY() >= c.getY() - 1.0D && body.getY() <= c.getY() + height(be.getKind())
                    : Math.abs(body.getX() - (c.getX() + 0.5D)) <= half - 0.5D && Math.abs(body.getZ() - (c.getZ() + 0.5D)) <= half - 0.5D
                      && body.getY() >= c.getY() - 1.0D && body.getY() <= c.getY() + height(be.getKind());
            if (!in) continue;
            int n = m.getPersistentData().getInt("aoe2_inside") + 1;
            if (n >= 8) {
                m.getPersistentData().putInt("aoe2_inside", 0);
                BlockPos out = exitFor(level, c, be.getKind());
                body.moveTo(out.getX() + 0.5D, out.getY(), out.getZ() + 0.5D, body.getYRot(), body.getXRot());
                body.setDeltaMovement(Vec3.ZERO);
                m.getNavigation().stop();
            } else {
                m.getPersistentData().putInt("aoe2_inside", n);
            }
            return;
        }
        m.getPersistentData().putInt("aoe2_inside", 0);
    }
}

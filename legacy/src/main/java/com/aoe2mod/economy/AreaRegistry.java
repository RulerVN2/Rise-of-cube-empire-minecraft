package com.aoe2mod.economy;

import com.aoe2mod.block.OwnedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/** Danh sách các Work Area / Drop-off đang được nạp ở mỗi thế giới (server). */
public final class AreaRegistry {
    private static final Map<Level, Map<BlockPos, OwnedBlockEntity>> AREAS = new WeakHashMap<>();

    private static final Map<Level, java.util.Set<BlockPos>> SITES = new WeakHashMap<>();

    private AreaRegistry() {}

    private static synchronized java.util.Set<BlockPos> sites(Level level) {
        return SITES.computeIfAbsent(level, l -> ConcurrentHashMap.newKeySet());
    }

    public static void addSite(Level level, BlockPos pos) { sites(level).add(pos.immutable()); }

    public static void removeSite(Level level, BlockPos pos) { sites(level).remove(pos); }

    /** Khối `pos` nằm trong vùng chiếm (hoặc bệ / giàn giáo ngay dưới) của một công trình hay công trường: không phải tài nguyên để thu hoạch. */
    public static boolean isInsideBuilding(Level level, BlockPos pos) {
        double cx = pos.getX() + 0.5D, cy = pos.getY() + 0.5D, cz = pos.getZ() + 0.5D;
        for (OwnedBlockEntity be : map(level).values()) {
            if (Math.abs(be.getBlockPos().getX() - pos.getX()) > 24 || Math.abs(be.getBlockPos().getZ() - pos.getZ()) > 24) continue;
            net.minecraft.world.phys.AABB hb = be.hitbox();
            if (hb != null && hb.inflate(0.8D, 0.0D, 0.8D).expandTowards(0.0D, -(BuildingPlacement_MAX_SCAFFOLD + 1), 0.0D).expandTowards(0.0D, 1.5D, 0.0D).contains(cx, cy, cz)) return true;   // v125: nới lề 0,8 và lên trên 1,5 block (mái / trang trí nhô ra)
        }
        for (BlockPos sp : sites(level)) {
            if (Math.abs(sp.getX() - pos.getX()) > 24 || Math.abs(sp.getZ() - pos.getZ()) > 24) continue;
            if (level.getBlockEntity(sp) instanceof com.aoe2mod.block.ConstructionSiteBlockEntity site && !site.isRemoved()
                    && site.area().inflate(0.8D, 0.0D, 0.8D).expandTowards(0.0D, -(BuildingPlacement_MAX_SCAFFOLD + 1), 0.0D).expandTowards(0.0D, 1.5D, 0.0D).contains(cx, cy, cz)) return true;
        }
        return false;
    }

    /** v675: quặng sát công trình (không nằm trong thân công trình) vẫn là tài nguyên: chỉ loại khối thật sự nằm trong hitbox, không nới lề / mái / giàn giáo như gỗ. */
    public static boolean isInsideBuildingStrict(Level level, BlockPos pos) {
        double cx = pos.getX() + 0.5D, cy = pos.getY() + 0.5D, cz = pos.getZ() + 0.5D;
        for (OwnedBlockEntity be : map(level).values()) {
            if (Math.abs(be.getBlockPos().getX() - pos.getX()) > 24 || Math.abs(be.getBlockPos().getZ() - pos.getZ()) > 24) continue;
            net.minecraft.world.phys.AABB hb = be.hitbox();
            if (hb != null && hb.contains(cx, cy, cz)) return true;
        }
        for (BlockPos sp : sites(level)) {
            if (Math.abs(sp.getX() - pos.getX()) > 24 || Math.abs(sp.getZ() - pos.getZ()) > 24) continue;
            if (level.getBlockEntity(sp) instanceof com.aoe2mod.block.ConstructionSiteBlockEntity site && !site.isRemoved() && site.area().contains(cx, cy, cz)) return true;
        }
        return false;
    }

    /** v735 (như RoN: tên của lính đồn trú bay xuyên công trình của chính nó): hộp công trình (đã nới `inflate`) chứa điểm `p`; chạy cả server lẫn client (client dùng khung hitbox đồng bộ). */
    @javax.annotation.Nullable
    public static net.minecraft.world.phys.AABB boxAround(Level level, net.minecraft.world.phys.Vec3 p, double inflate) {
        if (level.isClientSide) {
            for (net.minecraft.world.phys.AABB a : clientBoxes.get()) if (a.inflate(inflate).contains(p)) return a.inflate(inflate);
            return null;
        }
        for (OwnedBlockEntity be : map(level).values()) {
            net.minecraft.world.phys.AABB hb = be.hitbox();
            if (hb != null && hb.inflate(inflate).contains(p)) return hb.inflate(inflate);
        }
        return null;
    }

    /** Client gắn nguồn khung hitbox (ClientHitboxes) để ghost đặt công trình cũng biết chỗ nào đã có công trình. */
    public static java.util.function.Supplier<java.util.List<net.minecraft.world.phys.AABB>> clientBoxes = java.util.List::of;

    /** Vùng `fp` có đè lên công trình / công trường nào đã có không (chạm mép không tính). */
    public static boolean overlapsBuilding(Level level, net.minecraft.world.phys.AABB fp) {
        if (level.isClientSide) {
            for (net.minecraft.world.phys.AABB a : clientBoxes.get()) if (a.intersects(fp)) return true;
            return false;
        }
        for (OwnedBlockEntity be : map(level).values()) {
            net.minecraft.world.phys.AABB hb = be.hitbox();
            if (hb != null && hb.intersects(fp)) return true;
        }
        for (BlockPos sp : sites(level)) {
            if (level.getBlockEntity(sp) instanceof com.aoe2mod.block.ConstructionSiteBlockEntity site && !site.isRemoved() && site.area().intersects(fp)) return true;
        }
        return false;
    }

    private static final int BuildingPlacement_MAX_SCAFFOLD = com.aoe2mod.building.BuildingPlacement.MAX_SCAFFOLD;

    /** Công trường chưa xong của `owner` có vùng nền (nới 1,5 block) chứa điểm `near`; null nếu không có. */
    @Nullable
    public static BlockPos siteNear(Level level, BlockPos near, @Nullable UUID owner) {
        for (BlockPos p : sites(level)) {
            if (Math.abs(p.getX() - near.getX()) > 16 || Math.abs(p.getZ() - near.getZ()) > 16) continue;
            if (level.getBlockEntity(p) instanceof com.aoe2mod.block.ConstructionSiteBlockEntity s && !s.isFinished() && !s.isRemoved()
                    && (owner == null || s.getOwner() == null || owner.equals(s.getOwner()))
                    && s.area().inflate(1.5D, 2.0D, 1.5D).contains(near.getX() + 0.5D, near.getY() + 0.5D, near.getZ() + 0.5D)) {
                return p;
            }
        }
        return null;
    }

    private static synchronized Map<BlockPos, OwnedBlockEntity> map(Level level) {
        return AREAS.computeIfAbsent(level, l -> new ConcurrentHashMap<>());
    }

    /** Mọi khối đang nạp ở thế giới này (bản sao). */
    public static java.util.List<OwnedBlockEntity> all(Level level) {
        return new java.util.ArrayList<>(map(level).values());
    }

    /** Công trường chưa xong đang nạp ở thế giới này (bản sao). */
    public static java.util.List<com.aoe2mod.block.ConstructionSiteBlockEntity> activeSites(Level level) {
        java.util.List<com.aoe2mod.block.ConstructionSiteBlockEntity> out = new java.util.ArrayList<>();
        for (BlockPos p : sites(level)) {
            if (level.getBlockEntity(p) instanceof com.aoe2mod.block.ConstructionSiteBlockEntity s && !s.isFinished() && !s.isRemoved()) out.add(s);
        }
        return out;
    }

    public static void add(Level level, OwnedBlockEntity be) { map(level).put(be.getBlockPos().immutable(), be); }

    public static void remove(Level level, BlockPos pos) {
        OwnedBlockEntity gone = map(level).remove(pos);
        if (gone != null && gone.getOwner() != null && level instanceof net.minecraft.server.level.ServerLevel sl && sl.getServer() != null) {
            UUID o = gone.getOwner();
            sl.getServer().execute(() -> com.aoe2mod.tech.PlayerTechData.sync(sl.getServer(), o));      // v725: công trình mất thì cập nhật điều kiện mở khoá
        }
    }

    /** Các khối của `owner` đang nạp (lõi công trình, Work Area, Drop-off). */
    public static java.util.List<OwnedBlockEntity> coresOf(Level level, UUID owner) {
        java.util.List<OwnedBlockEntity> out = new java.util.ArrayList<>();
        for (OwnedBlockEntity be : map(level).values()) {
            if (!be.isRemoved() && owner.equals(be.getOwner())) out.add(be);
        }
        return out;
    }

    /** Số khối (công trình) từng loại của `owner` đang nạp: id loại -> số lượng. */
    public static java.util.Map<String, Integer> countByOwner(Level level, UUID owner) {
        java.util.Map<String, Integer> out = new java.util.HashMap<>();
        for (OwnedBlockEntity be : map(level).values()) {
            if (be.isRemoved() || be.getOwner() == null || !be.getOwner().equals(owner)) continue;
            out.merge(be.getKind().id, 1, Integer::sum);
        }
        return out;
    }

    /** Khối gần nhất thuộc loại `kind` của `owner` trong bán kính `maxDist`; null nếu không có. */
    @Nullable
    public static BlockPos nearest(Level level, BlockPos from, AreaKind kind, @Nullable UUID owner, double maxDist) {
        BlockPos best = null;
        double bestD = maxDist * maxDist;
        for (Map.Entry<BlockPos, OwnedBlockEntity> e : map(level).entrySet()) {
            OwnedBlockEntity be = e.getValue();
            if (be.isRemoved() || be.getKind() != kind) continue;
            if (owner != null && be.getOwner() != null && !owner.equals(be.getOwner())) continue;
            BlockPos k = e.getKey();
            int half = com.aoe2mod.building.BuildingExits.half(be.getKind());       // v930 (như RoN returnToClosestBuilding): đo tới MÉP công trình (getClosestGroundPos), không tới tâm
            double ex = Math.max(0, Math.abs(from.getX() - k.getX()) - half), ez = Math.max(0, Math.abs(from.getZ() - k.getZ()) - half), ey = from.getY() - k.getY();
            double d = ex * ex + ez * ez + ey * ey;
            if (d < bestD) {
                bestD = d;
                best = k;
            }
        }
        return best;
    }

    /** Mill hoặc Town Center gần nhất của `owner` (để dựng ruộng). */
    @Nullable
    public static BlockPos nearestFarmHost(Level level, BlockPos from, @Nullable UUID owner, double maxDist) {
        BlockPos best = null;
        double bestD = maxDist * maxDist;
        for (Map.Entry<BlockPos, OwnedBlockEntity> e : map(level).entrySet()) {
            OwnedBlockEntity be = e.getValue();
            if (be.isRemoved() || !be.getKind().hostsFarms()) continue;
            if (owner != null && be.getOwner() != null && !owner.equals(be.getOwner())) continue;
            double d = e.getKey().distSqr(from);
            if (d < bestD) {
                bestD = d;
                best = e.getKey();
            }
        }
        return best;
    }

    /** Điểm nộp (Drop-off hoặc camp phù hợp) gần nhất của `owner` nhận được loại tài nguyên `type`. */
    @Nullable
    public static BlockPos nearestDrop(Level level, BlockPos from, @Nullable UUID owner, ResourceType type, double maxDist) {
        return nearestDrop(level, from, owner, type, maxDist, java.util.Set.of());
    }

    /** Như trên nhưng bỏ qua các điểm nộp trong `exclude` (điểm nộp đã thử mà không tới được). */
    @Nullable
    public static BlockPos nearestDrop(Level level, BlockPos from, @Nullable UUID owner, ResourceType type, double maxDist, java.util.Set<BlockPos> exclude) {
        BlockPos best = null;
        double bestD = maxDist * maxDist;
        for (Map.Entry<BlockPos, OwnedBlockEntity> e : map(level).entrySet()) {
            OwnedBlockEntity be = e.getValue();
            if (be.isRemoved() || !be.getKind().accepts(type) || exclude.contains(e.getKey())) continue;
            if (owner != null && be.getOwner() != null && !owner.equals(be.getOwner())) continue;
            double d = e.getKey().distSqr(from);
            if (d < bestD) {
                bestD = d;
                best = e.getKey();
            }
        }
        return best;
    }
}

package com.aoe2mod.economy;

import com.aoe2mod.block.OwnedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/** List of loaded Work Areas / Drop-offs per world (server). */
public final class AreaRegistry {
    private static final Map<Level, Map<BlockPos, OwnedBlockEntity>> AREAS = new WeakHashMap<>();

    private static final Map<Level, java.util.Set<BlockPos>> SITES = new WeakHashMap<>();

    private AreaRegistry() {}

    private static synchronized java.util.Set<BlockPos> sites(Level level) {
        return SITES.computeIfAbsent(level, l -> ConcurrentHashMap.newKeySet());
    }

    public static void addSite(Level level, BlockPos pos) { sites(level).add(pos.immutable()); }

    public static void removeSite(Level level, BlockPos pos) { sites(level).remove(pos); }

    /** Block `pos` lies within a building's or construction site's footprint (or plinth / scaffolding just below): not a harvestable resource. */
    public static boolean isInsideBuilding(Level level, BlockPos pos) {
        double cx = pos.getX() + 0.5D, cy = pos.getY() + 0.5D, cz = pos.getZ() + 0.5D;
        for (OwnedBlockEntity be : map(level).values()) {
            if (Math.abs(be.getBlockPos().getX() - pos.getX()) > 24 || Math.abs(be.getBlockPos().getZ() - pos.getZ()) > 24) continue;
            net.minecraft.world.phys.AABB hb = be.hitbox();
            if (hb != null && hb.inflate(0.8D, 0.0D, 0.8D).expandTowards(0.0D, -(BuildingPlacement_MAX_SCAFFOLD + 1), 0.0D).expandTowards(0.0D, 1.5D, 0.0D).contains(cx, cy, cz)) return true;   // v125: widened by 0.8 margin and 1.5 blocks upward (protruding roofs / decor)
        }
        for (BlockPos sp : sites(level)) {
            if (Math.abs(sp.getX() - pos.getX()) > 24 || Math.abs(sp.getZ() - pos.getZ()) > 24) continue;
            if (level.getBlockEntity(sp) instanceof com.aoe2mod.block.ConstructionSiteBlockEntity site && !site.isRemoved()
                    && site.area().inflate(0.8D, 0.0D, 0.8D).expandTowards(0.0D, -(BuildingPlacement_MAX_SCAFFOLD + 1), 0.0D).expandTowards(0.0D, 1.5D, 0.0D).contains(cx, cy, cz)) return true;
        }
        return false;
    }

    /** v675: ore right beside a building (not inside its body) is still a resource: only blocks really inside the hitbox are excluded, no margin / roof / scaffolding expansion like wood. */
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

    /** v735 (like RoN: garrisoned soldiers' arrows fly through their own building): the building box (expanded by `inflate`) contains point `p`; runs on server and client (client uses synced hitbox boxes). */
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

    /** The client attaches the hitbox source (ClientHitboxes) so the placement ghost also knows where buildings already are. */
    public static java.util.function.Supplier<java.util.List<net.minecraft.world.phys.AABB>> clientBoxes = java.util.List::of;

    /** Whether area `fp` overlaps an existing building / construction site (touching edges doesn't count). */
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

    /** `owner`'s unfinished site whose floor area (expanded 1.5 blocks) contains a point near `near`; null if none. */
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

    /** Every block loaded in this world (copy). */
    public static java.util.List<OwnedBlockEntity> all(Level level) {
        return new java.util.ArrayList<>(map(level).values());
    }

    /** Unfinished sites loaded in this world (copy). */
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
            sl.getServer().execute(() -> com.aoe2mod.tech.PlayerTechData.sync(sl.getServer(), o));      // v725: losing a building updates unlock conditions
        }
    }

    /** `owner`'s loaded blocks (building cores, Work Areas, Drop-offs). */
    public static java.util.List<OwnedBlockEntity> coresOf(Level level, UUID owner) {
        java.util.List<OwnedBlockEntity> out = new java.util.ArrayList<>();
        for (OwnedBlockEntity be : map(level).values()) {
            if (!be.isRemoved() && owner.equals(be.getOwner())) out.add(be);
        }
        return out;
    }

    /** Count of `owner`'s loaded blocks (buildings) per type: type id -> count. */
    public static java.util.Map<String, Integer> countByOwner(Level level, UUID owner) {
        java.util.Map<String, Integer> out = new java.util.HashMap<>();
        for (OwnedBlockEntity be : map(level).values()) {
            if (be.isRemoved() || be.getOwner() == null || !be.getOwner().equals(owner)) continue;
            out.merge(be.getKind().id, 1, Integer::sum);
        }
        return out;
    }

    /** `owner`'s nearest block of type `kind` within `maxDist`; null if none. */
    @Nullable
    public static BlockPos nearest(Level level, BlockPos from, AreaKind kind, @Nullable UUID owner, double maxDist) {
        BlockPos best = null;
        double bestD = maxDist * maxDist;
        for (Map.Entry<BlockPos, OwnedBlockEntity> e : map(level).entrySet()) {
            OwnedBlockEntity be = e.getValue();
            if (be.isRemoved() || be.getKind() != kind) continue;
            if (owner != null && be.getOwner() != null && !owner.equals(be.getOwner())) continue;
            BlockPos k = e.getKey();
            int half = com.aoe2mod.building.BuildingExits.half(be.getKind());       // v930 (like RoN returnToClosestBuilding): measure to the building EDGE (getClosestGroundPos), not the centre
            double ex = Math.max(0, Math.abs(from.getX() - k.getX()) - half), ez = Math.max(0, Math.abs(from.getZ() - k.getZ()) - half), ey = from.getY() - k.getY();
            double d = ex * ex + ez * ez + ey * ey;
            if (d < bestD) {
                bestD = d;
                best = k;
            }
        }
        return best;
    }

    /** `owner`'s nearest Mill or Town Center (to build farms). */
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

    /** `owner`'s nearest drop-off (Drop-off or matching camp) accepting resource type `type`. */
    @Nullable
    public static BlockPos nearestDrop(Level level, BlockPos from, @Nullable UUID owner, ResourceType type, double maxDist) {
        return nearestDrop(level, from, owner, type, maxDist, java.util.Set.of());
    }

    /** As above but skipping drop-offs in `exclude` (tried but unreachable). */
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

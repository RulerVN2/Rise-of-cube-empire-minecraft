package com.aoe2mod.game;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.Building;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * v825: Nether zones by Reign of Nether's exact NetherZone mechanism (Piglin faction): every 5 ticks radius +0.1 (mod ranges: Central Portal 24 -> 40, others 12 -> 32; RoN is 6 -> 30 and 3 -> 20),
 * 3D block scan (horizontal +-range, vertical +-range/2), each block converts with probability (1 - d^2/max^2)/10, water next to >= 3 obsidian always converts, blocks inside buildings skipped,
 * plants above follow, flow level kept for water <-> lava; at max range 60 more scans. When the building is destroyed (or rule aoe2DoNetherConversion off)
 * the zone shrinks 0.05 per beat, restoring Overworld blocks (10% per block outside range + 5, skipping other still-spreading zones), done after 60 more scans.
 * Mod's addition: Nether buildings (except Central Portal, small Portal, Bridge) can only be built when over 80% of their floor columns are on Nether blocks.
 */
public class NetherZone extends SavedData {
    private static final String NAME = "aoe2_nether_zone";
    public static final int MIN_RADIUS = 24, MAX_RADIUS = 40, STEP_TICKS = 5, MAX_CONVERTS_AFTER_CONSTANT_RANGE = 60;   // the mod's ranges kept (RoN: 6 -> 30): AI / players need building room at once
    public static final double GROW_PER_STEP = 0.1D, SHRINK_PER_STEP = 0.05D, MIN_NETHER_PERCENT = 0.8D;

    /** v825: rule to stop / resume Nether spread (like RoN's doNetherConversion): /gamerule aoe2DoNetherConversion false shrinks every zone. */
    public static final net.minecraft.world.level.GameRules.Key<net.minecraft.world.level.GameRules.BooleanValue> DO_NETHER_CONVERSION =
            net.minecraft.world.level.GameRules.register("aoe2DoNetherConversion", net.minecraft.world.level.GameRules.Category.UPDATES, net.minecraft.world.level.GameRules.BooleanValue.create(true));

    public static final class Zone {
        public final BlockPos pos;
        @Nullable public final UUID owner;
        public double range;
        public double max = MAX_RADIUS;                               // each building type has its own spread range (Central Portal 30, others 20 like RoN)
        public String bid = "central_portal";
        public boolean restoring;
        public int ticksLeft = STEP_TICKS;                            // v825: countdown to the next scan
        public int extra;                                             // v825: extra scans after reaching max range / zero (RoN convertsAfterConstantRange)

        Zone(BlockPos pos, @Nullable UUID owner, double range) { this.pos = pos; this.owner = owner; this.range = range; }
        public int radius() { return (int) range; }
        public Building building() { return Building.byId(bid); }
    }

    private final List<Zone> zones = new ArrayList<>();

    public static NetherZone get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(NetherZone::load, NetherZone::new, NAME);
    }

    public static NetherZone load(CompoundTag tag) {
        NetherZone d = new NetherZone();
        for (Tag t : tag.getList("zones", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            Zone z = new Zone(BlockPos.of(c.getLong("pos")), c.hasUUID("owner") ? c.getUUID("owner") : null, c.contains("range") ? c.getDouble("range") : c.getInt("r"));
            z.restoring = c.getBoolean("restoring");
            if (c.contains("bid")) z.bid = c.getString("bid");
            z.max = c.contains("max") ? c.getDouble("max") : MAX_RADIUS;
            z.ticksLeft = c.contains("ticksLeft") ? c.getInt("ticksLeft") : STEP_TICKS;
            z.extra = c.getInt("extra");
            d.zones.add(z);
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag l = new ListTag();
        for (Zone z : zones) {
            CompoundTag c = new CompoundTag();
            c.putLong("pos", z.pos.asLong());
            if (z.owner != null) c.putUUID("owner", z.owner);
            c.putDouble("range", z.range);
            c.putBoolean("restoring", z.restoring);
            c.putString("bid", z.bid);
            c.putDouble("max", z.max);
            c.putInt("ticksLeft", z.ticksLeft);
            c.putInt("extra", z.extra);
            l.add(c);
        }
        tag.put("zones", l);
        return tag;
    }

    public List<Zone> zones() { return zones; }

    /** Test / cleanup: remove the zone at `pos`. */
    public static void removeAt(MinecraftServer server, BlockPos pos) {
        NetherZone d = get(server);
        if (d.zones.removeIf(z -> z.pos.equals(pos))) d.setDirty();
    }

    /** v663: which Nether buildings spread the zone themselves (like RoN: every portal, market, camp spreads, only ranges differ). */
    public static boolean spreads(Building b) {
        return b == Building.CENTRAL_PORTAL || b == Building.PORTAL_MILITARY || b == Building.PORTAL_BLUE || b == Building.PORTAL_BASIC || b == Building.PORTAL || b == Building.HOGLIN_STABLE
                || b == Building.BASTION || b == Building.WITHER_SHRINE || b == Building.BASALT_SPRINGS || b == Building.FLAME_SPIRE || b == Building.NETHER_HOUSE || b == Building.DARK_TOWER;
    }
    public static int startRange(Building b) { return b == Building.CENTRAL_PORTAL ? MIN_RADIUS : 12; }   // mod range (RoN: 6 / 3)
    public static int maxRange(Building b) { return b == Building.CENTRAL_PORTAL ? MAX_RADIUS : 32; }   // mod range (RoN: 30 / 20)

    /** Central Portal just built at `pos` (core cell): open a zone of radius MIN_RADIUS. */
    public static void register(ServerLevel level, BlockPos pos, @Nullable UUID owner) { register(level, pos, owner, Building.CENTRAL_PORTAL); }

    /** Nether building `b` just built at `pos` (core cell): open a zone around it. */
    public static void register(ServerLevel level, BlockPos pos, @Nullable UUID owner, Building b) {
        if (!spreads(b)) return;
        NetherZone d = get(level.getServer());
        for (Zone z : d.zones) if (z.pos.equals(pos)) { if (z.restoring) { z.restoring = false; z.extra = 0; d.setDirty(); } return; }   // rebuilt in place: the zone spreads again
        Zone z = new Zone(pos.immutable(), owner, startRange(b));
        z.bid = b.id;
        z.max = maxRange(b);
        d.zones.add(z);
        int n = convertVolume(level, pos, -1, startRange(b), 1.0D);
        org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] Nether zone opened ({}) at {} (owner {}), converted {} blocks", Aoe2Mod.BUILD, b.id, pos, owner, n);
        d.setDirty();
    }

    /** v664: a plain portal just converted into `to` at the same core: its Nether zone stays, only the type changes (not treated as destroyed). */
    public static void retarget(MinecraftServer server, BlockPos pos, Building to) {
        Zone z = zoneAt(server, pos);
        if (z == null) return;
        z.bid = to.id;
        z.max = Math.max(z.max, maxRange(to));
        get(server).setDirty();
    }

    /** Which Nether buildings are exempt from the "Nether floor" requirement. */
    public static boolean exempt(Building b) { return b == Building.CENTRAL_PORTAL || b == Building.PORTAL || b == Building.BRIDGE; }

    /** Is `pos` inside `owner`'s Nether zone (horizontal distance to the Central Portal core <= current radius)? */
    public static boolean inZone(MinecraftServer server, @Nullable UUID owner, BlockPos pos) {
        for (Zone z : get(server).zones) {
            if (owner != null && z.owner != null && !owner.equals(z.owner)) continue;
            long dx = pos.getX() - z.pos.getX(), dz = pos.getZ() - z.pos.getZ();
            if (!z.restoring && dx * dx + dz * dz <= z.range * z.range) return true;
        }
        return false;
    }

    /** Nether blocks the zone creates (and natural ones): valid floor for Nether buildings. */
    public static boolean isNetherGround(Block b) {
        return b == Blocks.NETHERRACK || b == Blocks.CRIMSON_NYLIUM || b == Blocks.WARPED_NYLIUM || b == Blocks.SOUL_SAND || b == Blocks.SOUL_SOIL
                || b == Blocks.BLACKSTONE || b == Blocks.BASALT || b == Blocks.MAGMA_BLOCK || b == Blocks.NETHER_BRICKS || b == Blocks.GILDED_BLACKSTONE
                || b == Blocks.RED_NETHER_BRICKS || b == Blocks.POLISHED_BLACKSTONE_BRICKS || b == Blocks.CHISELED_NETHER_BRICKS;
    }

    /** Share of floor columns (excluding under other buildings and water) on Nether blocks when placing `b` with core at `origin`; try both rotations, take the better. */
    public static double netherShare(ServerLevel level, Building b, BlockPos origin) {
        java.util.List<net.minecraft.world.phys.AABB> boxes = boxesNear(level, origin, Math.max(b.width, b.depth));
        double best = 0.0D;
        for (int rot = 0; rot < 2; rot++) {
            int w = rot == 0 ? b.width : b.depth, d = rot == 0 ? b.depth : b.width;
            int good = 0, total = 0;
            for (int dx = -(w / 2); dx < w - w / 2; dx++) {
                for (int dz = -(d / 2); dz < d - d / 2; dz++) {
                    int x = origin.getX() + dx, z = origin.getZ() + dz;
                    BlockPos probe = new BlockPos(x, origin.getY(), z);
                    if (!level.hasChunkAt(probe)) { total++; continue; }
                    BlockPos g = new BlockPos(x, groundY(level, x, z, boxes), z);
                    if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, g)) continue;
                    BlockState st = level.getBlockState(g);
                    if (!st.getFluidState().isEmpty()) continue;
                    total++;
                    if (isNetherGround(st.getBlock())) good++;
                }
            }
            if (total > 0) best = Math.max(best, (double) good / total);
        }
        return best;
    }

    /** null = placeable; "nether_zone" if a Nether building's floor lacks enough Nether blocks (needs over 80%). */
    @Nullable
    public static String rule(MinecraftServer server, @Nullable com.aoe2mod.civ.Civ civ, @Nullable UUID owner, Building b, BlockPos origin) {
        if (civ == null || !"nether".equals(civ.id) || exempt(b)) return null;
        ServerLevel ow = server.overworld();
        boolean any = false;
        for (Zone z : get(server).zones) if (owner == null || z.owner == null || owner.equals(z.owner)) { any = true; break; }
        if (!any) heal(ow);                                                                // v643: preexisting Central Portal with no registered zone
        double share = netherShare(ow, b, origin);
        if (share > MIN_NETHER_PERCENT) return null;
        org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] nether_zone refused {} at {} (owner {}): {}% of the ground is Nether blocks, needs more than {}%", Aoe2Mod.BUILD, b.id, origin, owner, (int) (share * 100), (int) (MIN_NETHER_PERCENT * 100));
        return "nether_zone";
    }

    /** v643: any loaded Central Portal without a zone gets one (real log: a Central Portal present from match start never called register so nothing could be built). */
    public static void heal(ServerLevel level) {
        for (com.aoe2mod.block.OwnedBlockEntity be : com.aoe2mod.economy.AreaRegistry.all(level)) {
            if (be.isRemoved()) continue;
            for (Building b : Building.values()) {
                if (!spreads(b) || be.getBlockState().getBlock() != com.aoe2mod.registry.ModBlocks.AREAS.get(b.core).get()) continue;
                if (be.getBuilding() == b || (be.getBuilding() == null && b == Building.CENTRAL_PORTAL)) register(level, be.getBlockPos(), be.getOwner(), b);
                break;
            }
        }
    }

    /** A soul fire ring at the zone edge so players see the buildable area. */
    private static void ring(ServerLevel level, Zone z) {
        int n = Math.max(24, z.radius() * 2);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            double x = z.pos.getX() + 0.5D + Math.cos(a) * z.range, zz = z.pos.getZ() + 0.5D + Math.sin(a) * z.range;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(zz));
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.2D, zz, 1, 0.0D, 0.05D, 0.0D, 0.0D);
        }
    }

    @Nullable
    private static Zone zoneAt(MinecraftServer server, BlockPos c) {
        for (Zone z : get(server).zones) if (z.pos.equals(c)) return z;
        return null;
    }

    /** Instant conversion (used when opening a zone and in tests): every column with lo < horizontal distance <= hi around `c`, per RoN's block table. */
    public static int convert(ServerLevel level, BlockPos c, int lo, int hi, double chance) { return convertVolume(level, c, lo, hi, chance); }

    /** Test / force: convert every column in the radius (no randomness). */
    public static int convert(ServerLevel level, BlockPos c, int lo, int hi) { return convertVolume(level, c, lo, hi, 1.0D); }

    /** v665: buildings' boxes near (x, z) EXACTLY as hitboxes (AreaRegistry.isInsideBuilding widens by 0.8 and extends below the floor to scaffolding,
     *  so ground around / under the Central Portal counted as "inside a building" and never converted). */
    public static java.util.List<net.minecraft.world.phys.AABB> boxesNear(ServerLevel level, BlockPos c, int r) {
        java.util.List<net.minecraft.world.phys.AABB> out = new java.util.ArrayList<>();
        for (com.aoe2mod.block.OwnedBlockEntity be : com.aoe2mod.economy.AreaRegistry.all(level)) {
            if (be.isRemoved() || Math.abs(be.getBlockPos().getX() - c.getX()) > r + 24 || Math.abs(be.getBlockPos().getZ() - c.getZ()) > r + 24) continue;
            net.minecraft.world.phys.AABB hb = be.hitbox();
            if (hb != null) out.add(hb);
        }
        return out;
    }

    static boolean inBox(java.util.List<net.minecraft.world.phys.AABB> boxes, int x, int y, int z) {
        for (net.minecraft.world.phys.AABB b : boxes) if (b.contains(x + 0.5D, y + 0.5D, z + 0.5D)) return true;
        return false;
    }

    /** The column's real ground block (x, z): go down through building blocks and air (the box covers the building frame so the heightmap returns it). */
    public static int groundY(ServerLevel level, int x, int z) { return groundY(level, x, z, boxesNear(level, new BlockPos(x, 0, z), 0)); }

    public static int groundY(ServerLevel level, int x, int z, java.util.List<net.minecraft.world.phys.AABB> boxes) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        int min = level.getMinBuildHeight() + 1;
        for (int i = 0; i < 48 && y > min; i++) {
            BlockState st = level.getBlockState(new BlockPos(x, y, z));
            if (!st.getFluidState().isEmpty()) break;
            if (!st.isAir() && !inBox(boxes, x, y, z) && !treePart(st)) break;      // v667: a converted canopy (Nether Wart Block) isn't ground
            y--;
        }
        return y;
    }

    /** Instantly convert the ground, 4 blocks below, trees and plants above, of columns with lo < horizontal distance <= hi around `c` (RoN table); each column converts with probability chance * (1 - d²/max²) (chance >= 1: all). Each block actually converted counts 1. */
    public static int convertVolume(ServerLevel level, BlockPos c, int lo, int hi, double chance) {
        int done = 0;
        RandomSource rnd = level.getRandom();
        Zone zone = zoneAt(level.getServer(), c);
        double reach = zone == null ? MAX_RADIUS : zone.max;
        java.util.List<net.minecraft.world.phys.AABB> boxes = boxesNear(level, c, hi);
        for (int dx = -hi; dx <= hi; dx++) {
            for (int dz = -hi; dz <= hi; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > hi || d <= lo) continue;
                if (chance < 1.0D && rnd.nextDouble() > chance * Math.max(0.15D, 1.0D - d * d / (reach * reach))) continue;
                int x = c.getX() + dx, z = c.getZ() + dz;
                if (!level.hasChunkAt(new BlockPos(x, c.getY(), z))) continue;
                int gy = groundY(level, x, z, boxes);
                int top = Math.min(level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, gy + 24);
                for (int y = top; y >= gy - 4; y--) {
                    if (inBox(boxes, x, y, z)) continue;
                    BlockPos p = new BlockPos(x, y, z);
                    BlockState s = level.getBlockState(p);
                    if (s.isAir() || !s.getFluidState().isEmpty()) continue;
                    if (y > gy && !treePart(s)) continue;                                          // above ground only convert trees; grass and flowers convert by the block below
                    BlockState to = NetherBlocks.toNether(s);
                    if (to == null) continue;
                    BlockPos up = p.above();
                    BlockState plant = NetherBlocks.plantToNether(level.getBlockState(up));
                    if (plant != null && !inBox(boxes, x, y + 1, z)) level.setBlock(up, plant, 2);
                    level.setBlock(p, to, y > gy ? 2 | 16 : 2);
                    done++;
                }
            }
        }
        return done;
    }

    static boolean treePart(BlockState s) {
        return s.is(net.minecraft.tags.BlockTags.LOGS) || s.is(net.minecraft.tags.BlockTags.LEAVES) || s.is(Blocks.NETHER_WART_BLOCK) || s.is(Blocks.WARPED_WART_BLOCK) || s.is(Blocks.SHROOMLIGHT);
    }

    // ---------------------------------------------------------------- v825: RoN mechanics

    /** Scan centre: 1 block below the core column's real ground (RoN puts the centre 2-6 blocks under the building), so the 3D scan covers surface and the soil below. */
    static BlockPos origin(ServerLevel level, Zone z) {
        return new BlockPos(z.pos.getX(), groundY(level, z.pos.getX(), z.pos.getZ()) - 1, z.pos.getZ());
    }

    /** One spread beat (RoN netherConvertTick): scan the 3D block around the centre, convert random Overworld blocks (nearer more likely) to Nether. */
    static int netherConvertTick(ServerLevel level, Zone z) {
        BlockPos o = origin(level, z);
        double range = z.range, rangeSqr = range * range, maxSqr = z.max * z.max;
        RandomSource rnd = level.getRandom();
        java.util.List<net.minecraft.world.phys.AABB> boxes = boxesNear(level, z.pos, (int) z.max);
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
        int done = 0;
        for (double fx = -range; fx < range; fx++) {
            int ix = (int) fx;
            for (double fz = -range; fz < range; fz++) {
                int iz = (int) fz;
                int px = o.getX() + ix, pz = o.getZ() + iz;
                if (!level.hasChunkAt(new BlockPos(px, o.getY(), pz))) continue;
                for (double fy = -range / 2; fy < range / 2; fy++) {
                    int iy = (int) fy;
                    double distSqr = ix * ix + iy * iy + iz * iz;
                    if (distSqr > rangeSqr) continue;
                    double chance = (1 - distSqr / maxSqr) / 10;                                   // nearer the centre converts faster
                    int py = o.getY() + iy;
                    if (py < level.getMinBuildHeight() || py >= level.getMaxBuildHeight()) continue;
                    boolean hit = rnd.nextDouble() <= chance;
                    if (!hit && rnd.nextInt(4) != 0) continue;                                     // water sandwiched with obsidian only needs sparse checks (cheaper): converts in a few beats
                    mp.set(px, py, pz);
                    BlockState old = level.getBlockState(mp);
                    if (!hit) {
                        if (!old.is(Blocks.WATER) && !old.is(Blocks.BUBBLE_COLUMN)) continue;
                        int adj = 0;
                        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.Plane.HORIZONTAL) if (level.getBlockState(mp.relative(dir)).is(Blocks.OBSIDIAN)) adj++;
                        if (adj < 3) continue;
                    }
                    BlockState bs = NetherBlocks.toNether(old);
                    if (bs == null || inBox(boxes, px, py, pz)) continue;
                    BlockPos bp = mp.immutable();
                    if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, bp)) continue;
                    bs = retainFluidState(old, bs);
                    BlockState plant = NetherBlocks.plantToNether(level.getBlockState(bp.above()));
                    if (plant != null) level.setBlock(bp.above(), plant, 3);
                    level.setBlock(bp, bs, 3);
                    done++;
                }
            }
        }
        return done;
    }

    /** One shrink beat (RoN overworldRestoreTick): Nether blocks outside the current range (within range + 5) return to Overworld with 10% chance, except zones still spreading from other buildings. */
    public static int restoreTick(ServerLevel level, Zone z, java.util.List<Zone> all) {
        BlockPos o = origin(level, z);
        double range = z.range, restoreRange = range + 5, rangeSqr = range * range;
        RandomSource rnd = level.getRandom();
        java.util.List<net.minecraft.world.phys.AABB> boxes = boxesNear(level, z.pos, (int) z.max);
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
        int done = 0;
        for (double fx = -restoreRange; fx < restoreRange; fx++) {
            int ix = (int) fx;
            for (double fz = -restoreRange; fz < restoreRange; fz++) {
                int iz = (int) fz;
                int px = o.getX() + ix, pz = o.getZ() + iz;
                if (!level.hasChunkAt(new BlockPos(px, o.getY(), pz))) continue;
                for (double fy = -restoreRange / 2; fy < restoreRange / 2; fy++) {
                    int iy = (int) fy;
                    if (ix * ix + iy * iy + iz * iz < rangeSqr) continue;
                    if (rnd.nextDouble() > 0.10D) continue;
                    int py = o.getY() + iy;
                    if (py < level.getMinBuildHeight() || py >= level.getMaxBuildHeight()) continue;
                    mp.set(px, py, pz);
                    boolean held = false;
                    for (Zone other : all) {
                        if (other == z || other.restoring) continue;
                        double dx = px - other.pos.getX(), dy = py - other.pos.getY(), dz = pz - other.pos.getZ();
                        if (dx * dx + dy * dy + dz * dz < other.max * other.max) { held = true; break; }
                    }
                    if (held) continue;
                    BlockState old = level.getBlockState(mp);
                    BlockState bs = NetherBlocks.toOverworld(old);
                    if (bs == null || inBox(boxes, px, py, pz)) continue;
                    BlockPos bp = mp.immutable();
                    if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, bp)) continue;
                    bs = retainFluidState(old, bs);
                    BlockState plant = NetherBlocks.plantToOverworld(level.getBlockState(bp.above()));
                    level.setBlock(bp, bs, 3);
                    if (plant != null) level.setBlock(bp.above(), plant, 3);
                    done++;
                }
            }
        }
        return done;
    }

    /** Water <-> lava keep the flow level (0 = source, 1-7 = flowing, 8+ = falling) instead of resetting to a source. */
    private static BlockState retainFluidState(BlockState oldBs, BlockState newBs) {
        if (newBs.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock && oldBs.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock
                && oldBs.hasProperty(net.minecraft.world.level.block.LiquidBlock.LEVEL) && newBs.hasProperty(net.minecraft.world.level.block.LiquidBlock.LEVEL))
            return newBs.setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, oldBs.getValue(net.minecraft.world.level.block.LiquidBlock.LEVEL));
        return newBs;
    }

    /** Zone fully done: shrinking and scanned enough extra times. */
    public static boolean isDone(Zone z) { return z.restoring && z.extra >= MAX_CONVERTS_AFTER_CONSTANT_RANGE; }

    /** Let the zone start shrinking (building destroyed / rule off). */
    public static void startRestoring(Zone z) { z.extra = 0; z.restoring = true; }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
    public static class Events {
        @SubscribeEvent
        public static void onTick(TickEvent.ServerTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
            if (server == null) return;
            ServerLevel ow = server.overworld();
            NetherZone d = get(server);
            if (server.getTickCount() % 20 == 0) heal(ow);
            boolean dirty = false;
            boolean doConversion = ow.getGameRules().getBoolean(DO_NETHER_CONVERSION);
            for (Iterator<Zone> it = d.zones.iterator(); it.hasNext(); ) {
                Zone z = it.next();
                if (!ow.hasChunkAt(z.pos)) continue;
                if (!z.restoring && (!doConversion || ow.getBlockState(z.pos).getBlock() != com.aoe2mod.registry.ModBlocks.AREAS.get(z.building().core).get())) { startRestoring(z); dirty = true; }   // building destroyed or rule off
                if (!z.restoring && server.getTickCount() % 60 == 0) ring(ow, z);                  // show the Nether zone border
                if (--z.ticksLeft > 0 || z.extra >= MAX_CONVERTS_AFTER_CONSTANT_RANGE) { if (isDone(z)) { it.remove(); dirty = true; } continue; }
                if (!z.restoring) {
                    netherConvertTick(ow, z);
                    if (z.range < z.max) z.range += GROW_PER_STEP; else z.extra++;
                } else {
                    restoreTick(ow, z, d.zones);
                    if (z.range > 0) z.range = Math.max(0, z.range - SHRINK_PER_STEP); else z.extra++;
                }
                z.ticksLeft = STEP_TICKS;
                dirty = true;
                if (isDone(z)) it.remove();
            }
            if (dirty) d.setDirty();
        }
    }
}

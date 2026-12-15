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
 * v825: vùng Nether theo ĐÚNG cơ chế NetherZone của Reign of Nether (phe Piglin): mỗi 5 tick bán kính +0,1 (tầm của mod: Central Portal 24 -> 40, công trình khác 12 -> 32; RoN là 6 -> 30 và 3 -> 20),
 * quét khối 3D (ngang +-range, đứng +-range/2), mỗi khối đổi với xác suất (1 - d^2/max^2)/10, nước sát >= 3 obsidian đổi chắc chắn, bỏ qua khối trong công trình,
 * cây cỏ phía trên đổi theo, giữ mức chảy khi nước <-> dung nham; tới tầm tối đa còn quét thêm 60 lần. Công trình bị phá (hoặc tắt luật aoe2DoNetherConversion)
 * thì vùng co lại 0,05 mỗi nhịp, trả khối về Overworld (10% mỗi khối ngoài tầm + 5, bỏ qua khối thuộc vùng khác còn đang lan), xong sau 60 lần quét thêm.
 * Phần của mod: công trình Nether (trừ Central Portal, Portal nhỏ, Bridge) chỉ xây được khi trên 80% cột nền của nó nằm trên khối Nether.
 */
public class NetherZone extends SavedData {
    private static final String NAME = "aoe2_nether_zone";
    public static final int MIN_RADIUS = 24, MAX_RADIUS = 40, STEP_TICKS = 5, MAX_CONVERTS_AFTER_CONSTANT_RANGE = 60;   // tầm của mod giữ nguyên (RoN: 6 -> 30): AI / người chơi cần chỗ xây ngay
    public static final double GROW_PER_STEP = 0.1D, SHRINK_PER_STEP = 0.05D, MIN_NETHER_PERCENT = 0.8D;

    /** v825: luật tắt / bật lan Nether (như doNetherConversion của RoN): /gamerule aoe2DoNetherConversion false thì mọi vùng co lại. */
    public static final net.minecraft.world.level.GameRules.Key<net.minecraft.world.level.GameRules.BooleanValue> DO_NETHER_CONVERSION =
            net.minecraft.world.level.GameRules.register("aoe2DoNetherConversion", net.minecraft.world.level.GameRules.Category.UPDATES, net.minecraft.world.level.GameRules.BooleanValue.create(true));

    public static final class Zone {
        public final BlockPos pos;
        @Nullable public final UUID owner;
        public double range;
        public double max = MAX_RADIUS;                               // mỗi loại công trình có tầm lan riêng (Central Portal 30, các công trình khác 20 như RoN)
        public String bid = "central_portal";
        public boolean restoring;
        public int ticksLeft = STEP_TICKS;                            // v825: đếm lùi tới nhịp quét kế
        public int extra;                                             // v825: số lần quét thêm sau khi đạt tầm tối đa / về 0 (RoN convertsAfterConstantRange)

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

    /** Test / dọn dẹp: bỏ vùng tại `pos`. */
    public static void removeAt(MinecraftServer server, BlockPos pos) {
        NetherZone d = get(server);
        if (d.zones.removeIf(z -> z.pos.equals(pos))) d.setDirty();
    }

    /** v663: công trình nào của phe Nether tự lan vùng Nether (như RoN: mọi cổng, chợ, trại đều lan, chỉ khác tầm). */
    public static boolean spreads(Building b) {
        return b == Building.CENTRAL_PORTAL || b == Building.PORTAL_MILITARY || b == Building.PORTAL_BLUE || b == Building.PORTAL_BASIC || b == Building.PORTAL || b == Building.HOGLIN_STABLE
                || b == Building.BASTION || b == Building.WITHER_SHRINE || b == Building.BASALT_SPRINGS || b == Building.FLAME_SPIRE || b == Building.NETHER_HOUSE || b == Building.DARK_TOWER;
    }
    public static int startRange(Building b) { return b == Building.CENTRAL_PORTAL ? MIN_RADIUS : 12; }   // tầm của mod (RoN: 6 / 3)
    public static int maxRange(Building b) { return b == Building.CENTRAL_PORTAL ? MAX_RADIUS : 32; }   // tầm của mod (RoN: 30 / 20)

    /** Central Portal vừa dựng xong tại `pos` (ô lõi): mở vùng bán kính MIN_RADIUS. */
    public static void register(ServerLevel level, BlockPos pos, @Nullable UUID owner) { register(level, pos, owner, Building.CENTRAL_PORTAL); }

    /** Công trình Nether `b` vừa dựng xong tại `pos` (ô lõi): mở vùng quanh nó. */
    public static void register(ServerLevel level, BlockPos pos, @Nullable UUID owner, Building b) {
        if (!spreads(b)) return;
        NetherZone d = get(level.getServer());
        for (Zone z : d.zones) if (z.pos.equals(pos)) { if (z.restoring) { z.restoring = false; z.extra = 0; d.setDirty(); } return; }   // dựng lại đúng chỗ: vùng lan lại
        Zone z = new Zone(pos.immutable(), owner, startRange(b));
        z.bid = b.id;
        z.max = maxRange(b);
        d.zones.add(z);
        int n = convertVolume(level, pos, -1, startRange(b), 1.0D);
        org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] Nether zone opened ({}) at {} (owner {}), converted {} blocks", Aoe2Mod.BUILD, b.id, pos, owner, n);
        d.setDirty();
    }

    /** v664: cổng trơn vừa biến đổi thành `to` tại cùng ô lõi: vùng Nether của nó giữ nguyên, chỉ đổi loại (để không bị coi là đã bị phá). */
    public static void retarget(MinecraftServer server, BlockPos pos, Building to) {
        Zone z = zoneAt(server, pos);
        if (z == null) return;
        z.bid = to.id;
        z.max = Math.max(z.max, maxRange(to));
        get(server).setDirty();
    }

    /** Công trình Nether nào được miễn điều kiện "nền Nether". */
    public static boolean exempt(Building b) { return b == Building.CENTRAL_PORTAL || b == Building.PORTAL || b == Building.BRIDGE; }

    /** Vị trí `pos` có nằm trong vùng Nether của `owner` không (khoảng cách ngang tới lõi Central Portal <= bán kính hiện tại). */
    public static boolean inZone(MinecraftServer server, @Nullable UUID owner, BlockPos pos) {
        for (Zone z : get(server).zones) {
            if (owner != null && z.owner != null && !owner.equals(z.owner)) continue;
            long dx = pos.getX() - z.pos.getX(), dz = pos.getZ() - z.pos.getZ();
            if (!z.restoring && dx * dx + dz * dz <= z.range * z.range) return true;
        }
        return false;
    }

    /** Khối Nether mà vùng tạo ra (và khối Nether tự nhiên): nền hợp lệ cho công trình Nether. */
    public static boolean isNetherGround(Block b) {
        return b == Blocks.NETHERRACK || b == Blocks.CRIMSON_NYLIUM || b == Blocks.WARPED_NYLIUM || b == Blocks.SOUL_SAND || b == Blocks.SOUL_SOIL
                || b == Blocks.BLACKSTONE || b == Blocks.BASALT || b == Blocks.MAGMA_BLOCK || b == Blocks.NETHER_BRICKS || b == Blocks.GILDED_BLACKSTONE
                || b == Blocks.RED_NETHER_BRICKS || b == Blocks.POLISHED_BLACKSTONE_BRICKS || b == Blocks.CHISELED_NETHER_BRICKS;
    }

    /** Tỉ lệ cột nền (bỏ cột dưới công trình khác và cột nước) nằm trên khối Nether khi đặt công trình `b` với lõi tại `origin`; thử cả hai hướng xoay, lấy hướng tốt hơn. */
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

    /** null = đặt được; "nether_zone" nếu nền của công trình phe Nether chưa đủ khối Nether (cần trên 80%). */
    @Nullable
    public static String rule(MinecraftServer server, @Nullable com.aoe2mod.civ.Civ civ, @Nullable UUID owner, Building b, BlockPos origin) {
        if (civ == null || !"nether".equals(civ.id) || exempt(b)) return null;
        ServerLevel ow = server.overworld();
        boolean any = false;
        for (Zone z : get(server).zones) if (owner == null || z.owner == null || owner.equals(z.owner)) { any = true; break; }
        if (!any) heal(ow);                                                                // v643: Central Portal có sẵn chưa đăng ký vùng
        double share = netherShare(ow, b, origin);
        if (share > MIN_NETHER_PERCENT) return null;
        org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] nether_zone refused {} at {} (owner {}): {}% of the ground is Nether blocks, needs more than {}%", Aoe2Mod.BUILD, b.id, origin, owner, (int) (share * 100), (int) (MIN_NETHER_PERCENT * 100));
        return "nether_zone";
    }

    /** v643: mọi Central Portal đang nạp mà chưa có vùng thì mở vùng cho nó (log thật: Central Portal có từ đầu ván không bao giờ gọi register nên không xây được gì). */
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

    /** Vòng lửa linh hồn ở mép vùng để người chơi thấy vùng được xây. */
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

    /** Đổi tức thì (dùng khi mở vùng và trong test): mọi cột có lo < khoảng cách ngang <= hi quanh `c`, theo bảng khối của RoN. */
    public static int convert(ServerLevel level, BlockPos c, int lo, int hi, double chance) { return convertVolume(level, c, lo, hi, chance); }

    /** Test / cưỡng bức: đổi hết mọi cột trong bán kính (không ngẫu nhiên). */
    public static int convert(ServerLevel level, BlockPos c, int lo, int hi) { return convertVolume(level, c, lo, hi, 1.0D); }

    /** v665: khung công trình gần (x, z) ĐÚNG như hitbox (AreaRegistry.isInsideBuilding nới lề 0,8 và kéo xuống dưới nền tới tầng giàn giáo,
     *  nên đất quanh / dưới chân Central Portal bị coi là "trong công trình" và không bao giờ đổi). */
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

    /** Khối mặt đất thật của cột (x, z): đi xuống qua khối của công trình và khối rỗng (khối hộp chiếm cả khung công trình nên heightmap trả về nó). */
    public static int groundY(ServerLevel level, int x, int z) { return groundY(level, x, z, boxesNear(level, new BlockPos(x, 0, z), 0)); }

    public static int groundY(ServerLevel level, int x, int z, java.util.List<net.minecraft.world.phys.AABB> boxes) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        int min = level.getMinBuildHeight() + 1;
        for (int i = 0; i < 48 && y > min; i++) {
            BlockState st = level.getBlockState(new BlockPos(x, y, z));
            if (!st.getFluidState().isEmpty()) break;
            if (!st.isAir() && !inBox(boxes, x, y, z) && !treePart(st)) break;      // v667: tán cây đã đổi (Nether Wart Block) không phải mặt đất
            y--;
        }
        return y;
    }

    /** Đổi tức thì mặt đất, 4 block dưới nó, cây và cây cỏ trên nó của các cột có lo < khoảng cách ngang <= hi quanh `c` (theo bảng khối RoN); mỗi cột đổi với xác suất chance * (1 - d²/max²) (chance >= 1: đổi hết). Mỗi khối thật sự đổi tính 1. */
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
                    if (y > gy && !treePart(s)) continue;                                          // trên mặt đất chỉ đổi cây; cỏ hoa đổi theo khối dưới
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

    // ---------------------------------------------------------------- v825: cơ chế RoN

    /** Tâm quét: dưới mặt đất thật của cột lõi 1 block (RoN đặt tâm thấp hơn công trình 2-6 block), để khối quét 3D phủ cả mặt đất lẫn lớp đất dưới. */
    static BlockPos origin(ServerLevel level, Zone z) {
        return new BlockPos(z.pos.getX(), groundY(level, z.pos.getX(), z.pos.getZ()) - 1, z.pos.getZ());
    }

    /** Một nhịp lan (RoN netherConvertTick): quét khối 3D quanh tâm, đổi khối Overworld ngẫu nhiên (gần tâm dễ đổi hơn) sang khối Nether. */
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
                    double chance = (1 - distSqr / maxSqr) / 10;                                   // gần tâm đổi nhanh hơn
                    int py = o.getY() + iy;
                    if (py < level.getMinBuildHeight() || py >= level.getMaxBuildHeight()) continue;
                    boolean hit = rnd.nextDouble() <= chance;
                    if (!hit && rnd.nextInt(4) != 0) continue;                                     // nước kẹp obsidian chỉ cần xét thưa (đỡ tốn): vài nhịp là đổi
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

    /** Một nhịp co (RoN overworldRestoreTick): khối Nether ngoài tầm hiện tại (trong range + 5) trả về khối Overworld với xác suất 10%, trừ vùng còn đang lan của công trình khác. */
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

    /** Nước <-> dung nham giữ mức chảy (0 = nguồn, 1-7 = chảy, 8+ = rơi) thay vì reset thành khối nguồn. */
    private static BlockState retainFluidState(BlockState oldBs, BlockState newBs) {
        if (newBs.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock && oldBs.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock
                && oldBs.hasProperty(net.minecraft.world.level.block.LiquidBlock.LEVEL) && newBs.hasProperty(net.minecraft.world.level.block.LiquidBlock.LEVEL))
            return newBs.setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, oldBs.getValue(net.minecraft.world.level.block.LiquidBlock.LEVEL));
        return newBs;
    }

    /** Vùng xong hẳn: đang co và đã quét thêm đủ số lần. */
    public static boolean isDone(Zone z) { return z.restoring && z.extra >= MAX_CONVERTS_AFTER_CONSTANT_RANGE; }

    /** Cho vùng bắt đầu co (công trình bị phá / tắt luật). */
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
                if (!z.restoring && (!doConversion || ow.getBlockState(z.pos).getBlock() != com.aoe2mod.registry.ModBlocks.AREAS.get(z.building().core).get())) { startRestoring(z); dirty = true; }   // công trình bị phá hoặc luật tắt
                if (!z.restoring && server.getTickCount() % 60 == 0) ring(ow, z);                  // hiện viền vùng Nether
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

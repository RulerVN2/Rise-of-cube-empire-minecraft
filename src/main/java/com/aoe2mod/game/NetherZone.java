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
 * v650: vùng Nether quanh Central Portal theo cơ chế Reign of Nether: bán kính 24 (v660: lớn hơn RoN để có chỗ xây ngay) lớn dần tới 40 (0,4 block mỗi giây), mặt đất trong vùng đổi dần
 * từng cột ngẫu nhiên (gần tâm đổi nhanh hơn) thành khối Nether. Công trình Nether (trừ Central Portal, Portal nhỏ, Bridge) chỉ xây được khi
 * trên 80% cột nền của nó nằm trên khối Nether thật. Central Portal bị phá thì vùng co lại: đất đã đổi được trả về khối gốc đã ghi lại.
 */
public class NetherZone extends SavedData {
    private static final String NAME = "aoe2_nether_zone";
    public static final int MIN_RADIUS = 24, MAX_RADIUS = 40, STEP_TICKS = 20;
    public static final double GROW_PER_STEP = 0.4D, MIN_NETHER_PERCENT = 0.8D;

    public static final class Zone {
        public final BlockPos pos;
        @Nullable public final UUID owner;
        public double range;
        public boolean restoring;
        public final java.util.Map<Long, Block> orig = new java.util.HashMap<>();

        Zone(BlockPos pos, @Nullable UUID owner, double range) { this.pos = pos; this.owner = owner; this.range = range; }
        public int radius() { return (int) range; }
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
            for (Tag ot : c.getList("orig", Tag.TAG_COMPOUND)) {
                CompoundTag o = (CompoundTag) ot;
                Block b = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation(o.getString("b")));
                if (b != null) z.orig.put(o.getLong("p"), b);
            }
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
            ListTag ol = new ListTag();
            for (var e : z.orig.entrySet()) {
                CompoundTag o = new CompoundTag();
                o.putLong("p", e.getKey());
                o.putString("b", String.valueOf(net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(e.getValue())));
                ol.add(o);
            }
            c.put("orig", ol);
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

    /** Central Portal vừa dựng xong tại `pos` (ô lõi): mở vùng bán kính MIN_RADIUS. */
    public static void register(ServerLevel level, BlockPos pos, @Nullable UUID owner) {
        NetherZone d = get(level.getServer());
        for (Zone z : d.zones) if (z.pos.equals(pos)) return;
        d.zones.add(new Zone(pos.immutable(), owner, MIN_RADIUS));
        int n = convert(level, pos, -1, MIN_RADIUS, 1.0D);
        org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] Nether zone opened at {} (owner {}), converted {} ground blocks", Aoe2Mod.BUILD, pos, owner, n);
        d.setDirty();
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
                || b == Blocks.BLACKSTONE || b == Blocks.BASALT || b == Blocks.MAGMA_BLOCK || b == Blocks.NETHER_BRICKS || b == Blocks.GILDED_BLACKSTONE;
    }

    /** Tỉ lệ cột nền (bỏ cột dưới công trình khác và cột nước) nằm trên khối Nether khi đặt công trình `b` với lõi tại `origin`; thử cả hai hướng xoay, lấy hướng tốt hơn. */
    public static double netherShare(ServerLevel level, Building b, BlockPos origin) {
        double best = 0.0D;
        for (int rot = 0; rot < 2; rot++) {
            int w = rot == 0 ? b.width : b.depth, d = rot == 0 ? b.depth : b.width;
            int good = 0, total = 0;
            for (int dx = -(w / 2); dx < w - w / 2; dx++) {
                for (int dz = -(d / 2); dz < d - d / 2; dz++) {
                    int x = origin.getX() + dx, z = origin.getZ() + dz;
                    BlockPos probe = new BlockPos(x, origin.getY(), z);
                    if (!level.hasChunkAt(probe)) { total++; continue; }
                    BlockPos g = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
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
        org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] nether_zone refused {} at {} (owner {}): {}% nền là khối Nether, cần trên {}%", Aoe2Mod.BUILD, b.id, origin, owner, (int) (share * 100), (int) (MIN_NETHER_PERCENT * 100));
        return "nether_zone";
    }

    /** v643: mọi Central Portal đang nạp mà chưa có vùng thì mở vùng cho nó (log thật: Central Portal có từ đầu ván không bao giờ gọi register nên không xây được gì). */
    public static void heal(ServerLevel level) {
        NetherZone d = get(level.getServer());
        net.minecraft.world.level.block.Block cp = com.aoe2mod.registry.ModBlocks.AREAS.get(Building.CENTRAL_PORTAL.core).get();
        for (com.aoe2mod.block.OwnedBlockEntity be : com.aoe2mod.economy.AreaRegistry.all(level)) {
            if (be.isRemoved() || be.getBlockState().getBlock() != cp) continue;
            register(level, be.getBlockPos(), be.getOwner());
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

    /** Đổi mặt đất các cột có lo < khoảng cách <= hi quanh `c` sang khối Nether; mỗi cột đổi với xác suất chance * (1 - d²/MAX²) (chance >= 1: đổi hết). Ghi lại khối gốc để trả khi vùng co lại. */
    public static int convert(ServerLevel level, BlockPos c, int lo, int hi, double chance) {
        int done = 0;
        RandomSource rnd = level.getRandom();
        Zone zone = zoneAt(level.getServer(), c);
        for (int dx = -hi; dx <= hi; dx++) {
            for (int dz = -hi; dz <= hi; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > hi || d <= lo) continue;
                if (chance < 1.0D && rnd.nextDouble() > chance * Math.max(0.15D, 1.0D - d * d / ((double) MAX_RADIUS * MAX_RADIUS))) continue;
                int x = c.getX() + dx, z = c.getZ() + dz;
                if (!level.hasChunkAt(new BlockPos(x, c.getY(), z))) continue;
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                BlockPos p = new BlockPos(x, y, z);
                if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, p)) continue;
                BlockState s = level.getBlockState(p);
                if (!s.getFluidState().isEmpty()) continue;
                Block to = target(s.getBlock(), rnd);
                if (to == null) continue;
                if (zone != null) zone.orig.putIfAbsent(p.asLong(), s.getBlock());
                level.setBlock(p, to.defaultBlockState(), 2);
                done++;
                BlockPos up = p.above();
                if (level.getBlockState(up).getBlock() instanceof net.minecraft.world.level.block.BushBlock) level.setBlock(up, Blocks.AIR.defaultBlockState(), 2);   // cỏ, hoa
            }
        }
        return done;
    }

    /** Test / cưỡng bức: đổi hết mọi cột trong bán kính (không ngẫu nhiên). */
    public static int convert(ServerLevel level, BlockPos c, int lo, int hi) { return convert(level, c, lo, hi, 1.0D); }

    /** Trả `fraction` (0..1) số cột đã đổi về khối gốc; trả về số cột còn lại. Chỉ trả cột vẫn là khối Nether và không nằm dưới công trình. */
    public static int restoreSome(ServerLevel level, Zone z, double fraction) {
        RandomSource rnd = level.getRandom();
        Iterator<java.util.Map.Entry<Long, Block>> it = z.orig.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            if (fraction < 1.0D && rnd.nextDouble() > fraction) continue;
            BlockPos p = BlockPos.of(e.getKey());
            if (level.hasChunkAt(p)) {
                BlockState cur = level.getBlockState(p);
                if (isNetherGround(cur.getBlock()) && !com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, p)) level.setBlock(p, e.getValue().defaultBlockState(), 2);
            }
            it.remove();
        }
        return z.orig.size();
    }

    @Nullable
    static Block target(Block b, RandomSource r) {
        if (b == Blocks.GRASS_BLOCK) { int k = r.nextInt(10); return k == 0 ? Blocks.CRIMSON_NYLIUM : k == 1 ? Blocks.WARPED_NYLIUM : Blocks.NETHERRACK; }
        if (b == Blocks.DIRT || b == Blocks.COARSE_DIRT || b == Blocks.PODZOL || b == Blocks.MYCELIUM || b == Blocks.ROOTED_DIRT || b == Blocks.DIRT_PATH || b == Blocks.FARMLAND) return Blocks.NETHERRACK;
        if (b == Blocks.SAND || b == Blocks.RED_SAND) return Blocks.SOUL_SAND;
        if (b == Blocks.GRAVEL) return Blocks.SOUL_SOIL;
        if (b == Blocks.STONE || b == Blocks.ANDESITE || b == Blocks.GRANITE || b == Blocks.DIORITE) return r.nextBoolean() ? Blocks.BLACKSTONE : Blocks.BASALT;
        if (b == Blocks.SNOW_BLOCK || b == Blocks.PODZOL) return Blocks.NETHERRACK;
        if (b == Blocks.SANDSTONE || b == Blocks.SMOOTH_SANDSTONE || b == Blocks.CUT_SANDSTONE || b == Blocks.RED_SANDSTONE || b == Blocks.SMOOTH_RED_SANDSTONE) return Blocks.SOUL_SAND;   // v646: sa mạc có thể lót sa thạch
        if (b == Blocks.TERRACOTTA || b == Blocks.CLAY || b == Blocks.MUD) return Blocks.NETHERRACK;
        if (b.defaultBlockState().is(net.minecraft.tags.BlockTags.SAND)) return Blocks.SOUL_SAND;
        if (b.defaultBlockState().is(net.minecraft.tags.BlockTags.DIRT)) return Blocks.NETHERRACK;
        return null;
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
    public static class Events {
        @SubscribeEvent
        public static void onTick(TickEvent.ServerTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
            if (server == null || server.getTickCount() % STEP_TICKS != 0) return;
            ServerLevel ow = server.overworld();
            NetherZone d = get(server);
            heal(ow);
            boolean dirty = false;
            for (Iterator<Zone> it = d.zones.iterator(); it.hasNext(); ) {
                Zone z = it.next();
                if (!ow.hasChunkAt(z.pos)) continue;
                if (!z.restoring && ow.getBlockState(z.pos).getBlock() != com.aoe2mod.registry.ModBlocks.AREAS.get(Building.CENTRAL_PORTAL.core).get()) { z.restoring = true; dirty = true; }   // Central Portal đã bị phá
                if (z.restoring) {
                    if (restoreSome(ow, z, 0.2D) <= 0) it.remove();
                    dirty = true;
                    continue;
                }
                if (server.getTickCount() % (STEP_TICKS * 3) == 0) ring(ow, z);                    // hiện viền vùng Nether
                if (z.range < MAX_RADIUS) z.range = Math.min(MAX_RADIUS, z.range + GROW_PER_STEP);
                if (convert(ow, z.pos, -1, z.radius() + 1, 0.12D) > 0) dirty = true;
            }
            if (dirty) d.setDirty();
        }
    }
}

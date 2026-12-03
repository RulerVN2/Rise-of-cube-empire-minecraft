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
 * v623: vùng Nether quanh Central Portal (như Reign of Nether): bán kính 18 lớn dần tới 40 (1 block mỗi 3 giây), mặt đất trong vùng
 * biến thành đá Nether. Công trình Nether (trừ Central Portal, Portal nhỏ, Bridge) chỉ xây được trong vùng của chính chủ.
 * Mặt đất đã biến đổi KHÔNG tự trả lại khi Central Portal bị phá (chưa làm). Cây, nước và đất dưới công trình được giữ nguyên.
 */
public class NetherZone extends SavedData {
    private static final String NAME = "aoe2_nether_zone";
    public static final int MIN_RADIUS = 18, MAX_RADIUS = 40, GROW_TICKS = 60;        // v649: Central Portal rộng 16x15 nên vùng bán kính 6 nằm gọn dưới chân nó: không còn chỗ nào để xây

    public static final class Zone {
        public final BlockPos pos;
        @Nullable public final UUID owner;
        public int radius;

        Zone(BlockPos pos, @Nullable UUID owner, int radius) { this.pos = pos; this.owner = owner; this.radius = radius; }
    }

    private final List<Zone> zones = new ArrayList<>();

    public static NetherZone get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(NetherZone::load, NetherZone::new, NAME);
    }

    public static NetherZone load(CompoundTag tag) {
        NetherZone d = new NetherZone();
        for (Tag t : tag.getList("zones", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            d.zones.add(new Zone(BlockPos.of(c.getLong("pos")), c.hasUUID("owner") ? c.getUUID("owner") : null, c.getInt("r")));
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
            c.putInt("r", z.radius);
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

    /** Central Portal vừa dựng xong tại `pos` (ô lõi): mở vùng bán kính 6. */
    public static void register(ServerLevel level, BlockPos pos, @Nullable UUID owner) {
        NetherZone d = get(level.getServer());
        for (Zone z : d.zones) if (z.pos.equals(pos)) return;
        d.zones.add(new Zone(pos.immutable(), owner, MIN_RADIUS));
        int n = convert(level, pos, -1, MIN_RADIUS);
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
            if (dx * dx + dz * dz <= (long) z.radius * z.radius) return true;
        }
        return false;
    }

    /** null = đặt được; "nether_zone" nếu công trình của phe Nether nằm ngoài vùng Nether của chủ. */
    @Nullable
    public static String rule(MinecraftServer server, @Nullable com.aoe2mod.civ.Civ civ, @Nullable UUID owner, Building b, BlockPos origin) {
        if (civ == null || !"nether".equals(civ.id) || exempt(b)) return null;
        if (!inZone(server, owner, origin)) heal(server.overworld());
        if (!inZone(server, owner, origin)) org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] nether_zone refused {} at {} (owner {}), zones={}", Aoe2Mod.BUILD, b.id, origin, owner, get(server).zones.size());                       // v643: Central Portal có sẵn (điểm xuất phát, scenario) chưa từng đăng ký vùng
        return inZone(server, owner, origin) ? null : "nether_zone";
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
        int n = Math.max(24, z.radius * 2);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            double x = z.pos.getX() + 0.5D + Math.cos(a) * z.radius, zz = z.pos.getZ() + 0.5D + Math.sin(a) * z.radius;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(zz));
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.2D, zz, 1, 0.0D, 0.05D, 0.0D, 0.0D);
        }
    }

    /** Biến mặt đất của các cột có lo < khoảng cách <= hi quanh `c` thành khối Nether (lo = -1: gồm cả tâm). */
    public static int convert(ServerLevel level, BlockPos c, int lo, int hi) {
        int done = 0;
        RandomSource rnd = level.getRandom();
        for (int dx = -hi; dx <= hi; dx++) {
            for (int dz = -hi; dz <= hi; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > hi || d <= lo) continue;
                int x = c.getX() + dx, z = c.getZ() + dz;
                if (!level.hasChunkAt(new BlockPos(x, c.getY(), z))) continue;
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                BlockPos p = new BlockPos(x, y, z);
                if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, p)) continue;
                BlockState s = level.getBlockState(p);
                if (!s.getFluidState().isEmpty()) continue;
                Block to = target(s.getBlock(), rnd);
                if (to == null) continue;
                level.setBlock(p, to.defaultBlockState(), 2);
                done++;
                BlockPos up = p.above();
                if (level.getBlockState(up).getBlock() instanceof net.minecraft.world.level.block.BushBlock) level.setBlock(up, Blocks.AIR.defaultBlockState(), 2);   // cỏ, hoa
            }
        }
        return done;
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
            if (server == null || server.getTickCount() % 20 != 0) return;
            ServerLevel ow = server.overworld();
            NetherZone d = get(server);
            for (Zone z : d.zones) if (ow.hasChunkAt(z.pos) && server.getTickCount() % 60 == 0) ring(ow, z);      // v643: hiện viền vùng Nether
            if (server.getTickCount() % GROW_TICKS != 0) return;
            heal(ow);
            boolean dirty = false;
            for (Iterator<Zone> it = d.zones.iterator(); it.hasNext(); ) {
                Zone z = it.next();
                if (!ow.hasChunkAt(z.pos)) continue;
                if (!(ow.getBlockState(z.pos).getBlock() == com.aoe2mod.registry.ModBlocks.AREAS.get(Building.CENTRAL_PORTAL.core).get())) { it.remove(); dirty = true; continue; }   // Central Portal đã bị phá
                if (z.radius < MAX_RADIUS) { z.radius++; convert(ow, z.pos, z.radius - 1, z.radius); dirty = true; }
            }
            if (dirty) d.setDirty();
        }
    }
}

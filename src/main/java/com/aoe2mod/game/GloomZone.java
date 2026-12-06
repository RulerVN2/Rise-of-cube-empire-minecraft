package com.aoe2mod.game;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.Building;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
 * v630: "Gloom" của The Horde (ý tưởng lấy cảm hứng từ Night Source của Reign of Nether, thiết kế lại cho mod này vì ván luôn là ban ngày).
 * Town Center (bán kính 24) và Crypt (bán kính 40) của Horde tạo vùng Gloom quanh lõi công trình. Lính Horde của cùng chủ:
 *  - Trong Gloom: +10% tốc độ, hồi 1 máu mỗi 8 giây.
 *  - Ngoài mọi vùng Gloom của chủ: -1 giáp (nhẹ, không slow, không cháy).
 * Các vùng chồng nhau không cộng dồn (modifier dùng UUID cố định). Công trình nguồn bị phá thì vùng biến mất. Dân làng không bị ảnh hưởng.
 */
public class GloomZone extends SavedData {
    private static final String NAME = "aoe2_gloom_zone";
    public static final int TC_RADIUS = 24, CRYPT_RADIUS = 40, HEAL_TICKS = 160, CHECK_TICKS = 20;
    public static final double SPEED_BONUS = 0.10D;
    public static final double OUTSIDE_ARMOR = -1.0D;
    public static final UUID SPEED_ID = UUID.fromString("5c7a2e00-aaaa-4c10-9e11-000000000630");
    public static final UUID ARMOR_ID = UUID.fromString("5c7a2e00-aaaa-4c10-9e11-000000000631");

    public static final class Zone {
        public final BlockPos pos;
        @Nullable public final UUID owner;
        public final AreaKind core;
        public final int radius;

        Zone(BlockPos pos, @Nullable UUID owner, AreaKind core, int radius) { this.pos = pos; this.owner = owner; this.core = core; this.radius = radius; }
    }

    private final List<Zone> zones = new ArrayList<>();

    public static GloomZone get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(GloomZone::load, GloomZone::new, NAME);
    }

    public static GloomZone load(CompoundTag tag) {
        GloomZone d = new GloomZone();
        for (Tag t : tag.getList("zones", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            AreaKind k;
            try { k = AreaKind.valueOf(c.getString("core")); } catch (IllegalArgumentException e) { continue; }
            d.zones.add(new Zone(BlockPos.of(c.getLong("pos")), c.hasUUID("owner") ? c.getUUID("owner") : null, k, c.getInt("r")));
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
            c.putString("core", z.core.name());
            c.putInt("r", z.radius);
            l.add(c);
        }
        tag.put("zones", l);
        return tag;
    }

    public List<Zone> zones() { return zones; }

    /** Công trình nào là nguồn Gloom: bán kính, 0 nếu không phải. */
    public static int radiusOf(Building b) { return b == Building.TOWN_CENTER ? TC_RADIUS : b == Building.CRYPT ? CRYPT_RADIUS : 0; }

    /** Công trình vừa dựng xong tại `pos` (ô lõi). Gọi cho mọi công trình, chỉ nguồn Gloom mới tạo vùng. */
    public static void onBuilt(ServerLevel level, BlockPos pos, Building b, @Nullable UUID owner) {
        int r = radiusOf(b);
        if (r <= 0 || owner == null) return;
        GloomZone d = get(level.getServer());
        for (Zone z : d.zones) if (z.pos.equals(pos)) return;
        d.zones.add(new Zone(pos.immutable(), owner, b.core, r));
        d.setDirty();
        var civ = com.aoe2mod.civ.Owners.civ(level.getServer(), owner);
        if (civ != null && "horde".equals(civ.id)) {
            int n = darken(level, pos, r);
            org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] Gloom zone opened at {} radius {} (owner {}), darkened {} ground blocks", Aoe2Mod.BUILD, pos, r, owner, n);
        }
    }

    /** v646: mặt đất trong Gloom tối đi (cỏ -> podzol / đất thô, đất -> đất thô, cát và sa thạch -> đất thô / sỏi) để vùng "ban đêm" của Horde nhìn thấy được từ camera RTS. */
    public static int darken(ServerLevel level, BlockPos c, int radius) {
        java.util.List<net.minecraft.world.phys.AABB> boxes = NetherZone.boxesNear(level, c, radius);
        int done = 0;
        net.minecraft.util.RandomSource rnd = level.getRandom();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius) continue;
                int x = c.getX() + dx, z = c.getZ() + dz;
                if (!level.hasChunkAt(new BlockPos(x, c.getY(), z))) continue;
                int y = NetherZone.groundY(level, x, z, boxes);
                BlockPos p = new BlockPos(x, y, z);
                var s = level.getBlockState(p);
                if (!s.getFluidState().isEmpty()) continue;
                // v660: mảng 4x4 liền nhau (không rải từng khối như bàn cờ) và thưa dần về mép vùng
                net.minecraft.util.RandomSource cell = new net.minecraft.world.level.levelgen.LegacyRandomSource(((long) (x >> 2)) * 341873128712L + ((long) (z >> 2)) * 132897987541L);
                double cover = 0.95D - 0.8D * (dx * dx + dz * dz) / ((double) radius * radius);
                boolean inCell = cell.nextDouble() < cover;
                if (rnd.nextDouble() < 0.12D) inCell = !inCell;
                if (!inCell) continue;
                net.minecraft.world.level.block.Block to = darkTarget(s, cell);
                if (to == null) continue;
                level.setBlock(p, to.defaultBlockState(), 2);
                done++;
            }
        }
        return done;
    }

    @Nullable
    public static net.minecraft.world.level.block.Block darkTarget(net.minecraft.world.level.block.state.BlockState s, net.minecraft.util.RandomSource r) {
        var b = s.getBlock();
        if (b == net.minecraft.world.level.block.Blocks.GRASS_BLOCK) return r.nextInt(4) == 0 ? net.minecraft.world.level.block.Blocks.COARSE_DIRT : net.minecraft.world.level.block.Blocks.PODZOL;
        if (b == net.minecraft.world.level.block.Blocks.DIRT || b == net.minecraft.world.level.block.Blocks.DIRT_PATH || b == net.minecraft.world.level.block.Blocks.FARMLAND) return net.minecraft.world.level.block.Blocks.COARSE_DIRT;
        if (s.is(net.minecraft.tags.BlockTags.SAND) || b == net.minecraft.world.level.block.Blocks.SANDSTONE || b == net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE || b == net.minecraft.world.level.block.Blocks.CUT_SANDSTONE)
            return r.nextInt(8) == 0 ? net.minecraft.world.level.block.Blocks.GRAVEL : net.minecraft.world.level.block.Blocks.COARSE_DIRT;
        return null;
    }

    /** v644: Town Center / Crypt có sẵn (điểm xuất phát, scenario) chưa đi qua onBuilt thì mở vùng bù; cùng lỗi với NetherZone ở v643: lính Horde ngoài vùng bị trừ giáp mãi. */
    public static void heal(ServerLevel level) {
        for (com.aoe2mod.block.OwnedBlockEntity be : com.aoe2mod.economy.AreaRegistry.all(level)) {
            if (be.isRemoved() || be.getOwner() == null) continue;
            net.minecraft.world.level.block.Block blk = be.getBlockState().getBlock();
            if (blk == com.aoe2mod.registry.ModBlocks.AREAS.get(Building.TOWN_CENTER.core).get()) onBuilt(level, be.getBlockPos(), Building.TOWN_CENTER, be.getOwner());
            else if (blk == com.aoe2mod.registry.ModBlocks.AREAS.get(Building.CRYPT.core).get()) onBuilt(level, be.getBlockPos(), Building.CRYPT, be.getOwner());
        }
    }

    /** Vùng này có thuộc người chơi Horde đang online không (vòng khói chỉ hiện cho Horde, không hiện ở Town Center của phe khác). */
    private static boolean hordeOwner(MinecraftServer server, Zone z) {
        if (z.owner == null) return false;
        var p = server.getPlayerList().getPlayer(z.owner);
        if (p == null) return false;
        com.aoe2mod.civ.Civ c = com.aoe2mod.civ.CivData.getCiv(p);          // v692: người chơi chưa chọn văn minh (phòng chờ map RoN) có civ null: trước đây làm sập server
        return c != null && "horde".equals(c.id);
    }

    /** Test / dọn dẹp: bỏ vùng tại `pos`. */
    public static void removeAt(MinecraftServer server, BlockPos pos) {
        GloomZone d = get(server);
        if (d.zones.removeIf(z -> z.pos.equals(pos))) d.setDirty();
    }

    /** Điểm (x, z) có nằm trong Gloom của `owner` không (khoảng cách ngang tới lõi nguồn <= bán kính). */
    public static boolean inGloom(MinecraftServer server, @Nullable UUID owner, double x, double z) {
        if (owner == null) return false;
        for (Zone zn : get(server).zones) {
            if (!owner.equals(zn.owner)) continue;
            double dx = x - (zn.pos.getX() + 0.5D), dz = z - (zn.pos.getZ() + 0.5D);
            if (dx * dx + dz * dz <= (double) zn.radius * zn.radius) return true;
        }
        return false;
    }

    private static void setMod(AttributeInstance a, UUID id, String name, double amount, AttributeModifier.Operation op, boolean on) {
        if (a == null) return;
        AttributeModifier cur = a.getModifier(id);
        if (!on) { if (cur != null) a.removeModifier(id); return; }
        if (cur != null && cur.getAmount() == amount) return;
        if (cur != null) a.removeModifier(id);
        a.addTransientModifier(new AttributeModifier(id, name, amount, op));
    }

    /** Điểm giáp bị trừ thật (giáp Minecraft không xuống dưới 0 nên tính riêng trong ArmorEvents): 1 nếu đang chịu phạt ngoài Gloom. */
    public static double armorPenalty(net.minecraft.world.entity.LivingEntity e) {
        AttributeInstance a = e.getAttribute(Attributes.ARMOR);
        return a != null && a.getModifier(ARMOR_ID) != null ? -OUTSIDE_ARMOR : 0.0D;
    }

    /** Áp hiệu ứng lên lính Horde trong `level`. forceHeal = hồi máu ngay (dùng cho test), nếu không thì mỗi 8 giây một lần. */
    public static void update(ServerLevel level, boolean forceHeal) {
        for (Entity e : level.getAllEntities()) {
            if (!(e instanceof AoeUnitEntity u) || !"horde".equals(u.getCivId())) continue;
            UUID owner = u.getOwnerUUID().orElse(null);
            boolean in = inGloom(level.getServer(), owner, u.getX(), u.getZ());
            setMod(u.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_ID, "aoe2_gloom_speed", SPEED_BONUS, AttributeModifier.Operation.MULTIPLY_BASE, in);
            setMod(u.getAttribute(Attributes.ARMOR), ARMOR_ID, "aoe2_gloom_outside", OUTSIDE_ARMOR, AttributeModifier.Operation.ADDITION, !in && owner != null);
            if (in && u.isAlive() && u.getHealth() < u.getMaxHealth() && (forceHeal || u.tickCount % HEAL_TICKS < CHECK_TICKS)) u.heal(1.0F);
        }
    }

    /** Vòng khói thưa ở mép vùng để người chơi thấy tầm Gloom. */
    private static void ring(ServerLevel level, Zone z) {
        int n = Math.max(24, z.radius * 2);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            double x = z.pos.getX() + 0.5D + Math.cos(a) * z.radius, zz = z.pos.getZ() + 0.5D + Math.sin(a) * z.radius;
            int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(zz));
            level.sendParticles(ParticleTypes.SOUL, x, y + 0.3D, zz, 1, 0.0D, 0.1D, 0.0D, 0.0D);
        }
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
    public static class Events {
        @SubscribeEvent
        public static void onTick(TickEvent.ServerTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
            if (server == null || server.getTickCount() % CHECK_TICKS != 0) return;
            ServerLevel ow = server.overworld();
            GloomZone d = get(server);
            boolean dirty = false;
            for (Iterator<Zone> it = d.zones.iterator(); it.hasNext(); ) {
                Zone z = it.next();
                if (!ow.hasChunkAt(z.pos)) continue;
                if (ow.getBlockState(z.pos).getBlock() != com.aoe2mod.registry.ModBlocks.AREAS.get(z.core).get()) { it.remove(); dirty = true; }
            }
            if (dirty) d.setDirty();
            heal(ow);
            update(ow, false);
            if (server.getTickCount() % (CHECK_TICKS * 2) == 0) com.aoe2mod.network.GloomSync.broadcast(server);       // v651: client tự chuyển giờ sang đêm trong vùng
            if (server.getTickCount() % (CHECK_TICKS * 5) == 0) for (Zone z : d.zones) if (ow.hasChunkAt(z.pos) && hordeOwner(server, z)) ring(ow, z);
        }
    }
}

package com.aoe2mod.game;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.Building;
import com.aoe2mod.economy.AreaKind;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * v815: night sources of The Horde, as RoN's NightSourceAddon (v820: the Stronghold, the Horde Keep, is one too: always 60 blocks, RoN Stronghold.nightRange). The Horde's Town Center is RoN's Mausoleum: the oldest one of each owner makes
 * night in 60 blocks, every other one 40 (RoN Mausoleum.getRange). Inside any night source undead units do not burn in daylight and the client
 * shows midnight. (Replaces the v630 Gloom buffs, the v646 darkened ground and the Crypt source, which RoN does not have.)
 */
public class GloomZone extends SavedData {
    private static final String NAME = "aoe2_gloom_zone";
    public static final int CHECK_TICKS = 20;

    public static final class Zone {
        public final BlockPos pos;
        @Nullable public final UUID owner;
        public final AreaKind core;
        public int radius;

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
            if (k != Building.TOWN_CENTER.core && k != Building.KEEP.core) continue;                // v815: the Crypt is no longer a night source; v820: the Stronghold (the Horde Keep) is one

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

    /** Is this building a night source at all (radius it gets when it is not the owner's oldest). */
    public static int radiusOf(Building b) { return b == Building.TOWN_CENTER ? LocalNightRules.RANGE_REDUCED : b == Building.KEEP ? LocalNightRules.RANGE_MAIN : 0; }

    /** RoN Mausoleum rule: the first (oldest) Town Center of each owner gets 60, the rest 40. Zones are kept in build order. */
    public void rerank() {
        Set<UUID> seen = new HashSet<>();
        for (Zone z : zones) {
            if (z.core == Building.KEEP.core) { z.radius = LocalNightRules.RANGE_MAIN; continue; }      // v820 RoN Stronghold.nightRange = 60, no matter how many there are
            z.radius = z.owner != null && seen.add(z.owner) ? LocalNightRules.RANGE_MAIN : LocalNightRules.RANGE_REDUCED;
        }
    }

    public static void onBuilt(ServerLevel level, BlockPos pos, Building b, @Nullable UUID owner) {
        if (radiusOf(b) <= 0 || owner == null) return;
        if (b == Building.KEEP) { var civ = com.aoe2mod.civ.Owners.civ(level.getServer(), owner); if (civ == null || !"horde".equals(civ.id)) return; }      // only the Horde Keep is a Stronghold
        GloomZone d = get(level.getServer());
        for (Zone z : d.zones) if (z.pos.equals(pos)) return;
        d.zones.add(new Zone(pos.immutable(), owner, b.core, radiusOf(b)));
        d.rerank();
        d.setDirty();
        org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] night source at {} (owner {})", Aoe2Mod.BUILD, pos, owner);
    }

    /** Town Centers already standing (start positions, scenarios) that never went through onBuilt. */
    public static void heal(ServerLevel level) {
        for (com.aoe2mod.block.OwnedBlockEntity be : com.aoe2mod.economy.AreaRegistry.all(level)) {
            if (be.isRemoved() || be.getOwner() == null) continue;
            if (be.getBlockState().getBlock() == com.aoe2mod.registry.ModBlocks.AREAS.get(Building.TOWN_CENTER.core).get()) onBuilt(level, be.getBlockPos(), Building.TOWN_CENTER, be.getOwner());
            else if (be.getBlockState().getBlock() == com.aoe2mod.registry.ModBlocks.AREAS.get(Building.KEEP.core).get()) onBuilt(level, be.getBlockPos(), Building.KEEP, be.getOwner());
        }
    }

    public static void removeAt(MinecraftServer server, BlockPos pos) {
        GloomZone d = get(server);
        if (d.zones.removeIf(z -> z.pos.equals(pos))) { d.rerank(); d.setDirty(); }
    }

    /** Only Horde owners' Town Centers make night. */
    public static boolean active(MinecraftServer server, Zone z) {
        var civ = com.aoe2mod.civ.Owners.civ(server, z.owner);
        return civ != null && "horde".equals(civ.id);
    }

    /** {x, z, radius} of every active night source. */
    public static List<int[]> sources(MinecraftServer server) {
        List<int[]> out = new ArrayList<>();
        for (Zone z : get(server).zones) if (active(server, z)) out.add(new int[]{z.pos.getX(), z.pos.getZ(), z.radius});
        return out;
    }

    /** RoN NightUtils.isInRangeOfNightSource: inside any active night source, whoever owns it. */
    public static boolean inNight(MinecraftServer server, double x, double z) {
        return LocalNightRules.inside(sources(server), x, z);
    }

    /** Kept for the older call sites: inside a night source of `owner`. */
    public static boolean inGloom(MinecraftServer server, @Nullable UUID owner, double x, double z) {
        if (owner == null) return false;
        for (Zone zn : get(server).zones) {
            if (!owner.equals(zn.owner)) continue;
            double dx = x - zn.pos.getX(), dz = z - zn.pos.getZ();
            if (dx * dx + dz * dz < (double) zn.radius * zn.radius) return true;
        }
        return false;
    }

    /** RoN Unit.tick sunlight slowness (Bat): daytime and outside every night source (no open-sky check, as RoN). */
    public static boolean sunSlows(net.minecraft.world.entity.Mob mob) {
        if (mob.level().isClientSide || !LocalNightRules.isDay(mob.level().getDayTime())) return false;
        return mob.getServer() != null && !inNight(mob.getServer(), mob.getX(), mob.getZ());
    }

    /** RoN NightUtils.isSunBurnTick for one unit (called every 10 ticks). */
    public static boolean sunBurns(net.minecraft.world.entity.Mob mob) {
        if (mob.level().isClientSide || !LocalNightRules.isDay(mob.level().getDayTime())) return false;
        if (mob.isInWaterRainOrBubble() || mob.isInPowderSnow || mob.wasInPowderSnow || mob.isOnFire()) return false;
        if (!mob.level().canSeeSky(BlockPos.containing(mob.getX(), mob.getEyeY(), mob.getZ()))) return false;
        return mob.getServer() != null && !inNight(mob.getServer(), mob.getX(), mob.getZ());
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
            if (dirty) { d.rerank(); d.setDirty(); }
            heal(ow);
            com.aoe2mod.network.GloomSync.broadcast(server);      // every second, like RoN's time packet: night sources + real server time
        }
    }
}

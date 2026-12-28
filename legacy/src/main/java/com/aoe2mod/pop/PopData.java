package com.aoe2mod.pop;

import com.aoe2mod.ModConfig;
import com.aoe2mod.play.PlayStyle;
import com.aoe2mod.play.PlayStyleData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Each player's population, saved with the world.
 * <ul>
 *   <li>Current = the set of UUIDs of that player's units (soldiers + villagers). A UUID SET instead of scanning entities so soldiers in unloaded chunks
 *       still count, and adding/removing twice doesn't skew (idempotent).</li>
 *   <li>Limit = total housing of finished buildings (Town Center, House...), keyed by position so buildings in unloaded chunks
 *       still count. Capped by the hard cap in config.</li>
 * </ul>
 */
public class PopData extends SavedData {
    private static final String NAME = "aoe2_pop";

    private final Map<UUID, Set<UUID>> units = new HashMap<>();
    /** v539: unit housing other than 1 (like Warcraft 3 Food), see UnitPop. */
    private final Map<UUID, Integer> weights = new HashMap<>();
    private final Map<UUID, Map<String, Integer>> housing = new HashMap<>();
    /** Cheat /aoe2 cheat pop: force the player's population limit (ignoring housing and config cap). */
    private final Map<UUID, Integer> capOverride = new HashMap<>();
    /** The match population limit (set in the lobby), 0 = no extra limit. */
    private int matchCap;

    public static PopData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PopData::load, PopData::new, NAME);
    }

    /** Whether population applies in this world (config on + RTS style). */
    public static boolean enabled(Level level) {
        return ModConfig.POP_LIMIT.get() && PlayStyleData.current(level) == PlayStyle.RTS;
    }

    // ------------------------------------------------------------------ queries
    public int count(UUID owner) {
        Set<UUID> s = units.get(owner);
        if (s == null) return 0;
        int n = 0;
        for (UUID u : s) n += weights.getOrDefault(u, 1);
        return n;
    }

    /** Record the housing unit `unit` takes (1 needn't be recorded). */
    public static void setWeight(MinecraftServer server, UUID unit, int w) {
        PopData d = get(server);
        Integer old = w == 1 ? d.weights.remove(unit) : d.weights.put(unit, w);
        if (old == null ? w != 1 : old != w) d.setDirty();
    }

    /** Total housing from buildings (uncapped). */
    public int rawCap(UUID owner) {
        Map<String, Integer> m = housing.get(owner);
        if (m == null) return 0;
        int sum = 0;
        for (int v : m.values()) sum += v;
        return sum;
    }

    /** Tent Expansion (Nomad): +10 population housing (counted while the owner is online). */
    private static final int TENT_POP = 10;

    private static int civBonus(UUID owner) {
        MinecraftServer srv = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        if (srv == null) return 0;
        var td = com.aoe2mod.tech.PlayerTechData.get(srv);
        return td.has(owner, "tent_expansion") || td.has(owner, "bone_housing") || td.has(owner, "nether_housing") ? TENT_POP : 0;   // Nomad: Tent Expansion; The Horde: Bone Housing
    }

    /** The real population limit (with the config hard cap). */
    public int cap(UUID owner) {
        Integer o = capOverride.get(owner);
        if (o != null) return o;
        int c = Math.min(ModConfig.MAX_POP.get(), rawCap(owner) + civBonus(owner));
        return matchCap > 0 ? Math.min(matchCap, c) : c;
    }

    public static void setMatchCap(MinecraftServer server, int n) {
        PopData d = get(server);
        d.matchCap = Math.max(0, n);
        d.setDirty();
    }

    /** Cheat: set a fixed population limit (n <= 0 removes it, back to house-based). */
    public static void setCapOverride(MinecraftServer server, UUID owner, int n) {
        PopData d = get(server);
        if (n <= 0) d.capOverride.remove(owner); else d.capOverride.put(owner, n);
        d.setDirty();
    }

    /** At the limit: can't train more. Creative players aren't blocked. */
    public static boolean capped(ServerPlayer owner) {
        if (com.aoe2mod.play.PlayStyleData.freeBuild(owner) || !enabled(owner.level())) return false;
        PopData d = get(owner.server);
        return d.count(owner.getUUID()) >= d.cap(owner.getUUID());
    }

    /** Like capped(ServerPlayer) but by UUID (AI players). */
    public static boolean capped(MinecraftServer server, UUID owner) { return capped(server, owner, 1); }

    /** Would adding a unit taking `need` housing exceed the cap (AI player). */
    public static boolean capped(MinecraftServer server, UUID owner, int need) {
        if (!enabled(server.overworld())) return false;
        PopData d = get(server);
        return d.count(owner) + need > d.cap(owner);
    }

    /** Player: would adding a unit taking `need` exceed the cap? Creative not blocked. */
    public static boolean capped(ServerPlayer owner, int need) {
        if (com.aoe2mod.play.PlayStyleData.freeBuild(owner) || !enabled(owner.level())) return false;
        PopData d = get(owner.server);
        return d.count(owner.getUUID()) + need > d.cap(owner.getUUID());
    }

    // ------------------------------------------------------------------ units
    public static void track(MinecraftServer server, UUID owner, UUID unit) {
        PopData d = get(server);
        if (d.units.computeIfAbsent(owner, k -> new HashSet<>()).add(unit)) d.setDirty();
    }

    public static void untrack(MinecraftServer server, UUID owner, UUID unit) {
        PopData d = get(server);
        Set<UUID> s = d.units.get(owner);
        if (s != null && s.remove(unit)) d.setDirty();
    }

    /** Unit changes owner (or loses it): move from the old set to the new. */
    public static void retarget(MinecraftServer server, UUID oldOwner, UUID newOwner, UUID unit) {
        if (oldOwner != null && !oldOwner.equals(newOwner)) untrack(server, oldOwner, unit);
        if (newOwner != null) track(server, newOwner, unit);
    }

    /** Rebuild every player's unit sets from loaded entities (/aoe2 pop recount). Returns units found. */
    public static int recount(MinecraftServer server) {
        PopData d = get(server);
        d.units.clear();
        int n = 0;
        for (ServerLevel level : server.getAllLevels()) {
            for (net.minecraft.world.entity.Entity e : level.getAllEntities()) {
                UUID owner = null;
                if (e instanceof com.aoe2mod.entity.AoeUnitEntity u && u.isAlive()) owner = u.getOwnerUUID().orElse(null);
                else if (e instanceof com.aoe2mod.entity.VillagerUnit v && v.isAlive()) owner = v.getOwnerUUID().orElse(null);
                if (owner == null) continue;
                d.units.computeIfAbsent(owner, k -> new HashSet<>()).add(e.getUUID());
                if (e instanceof com.aoe2mod.entity.AoeUnitEntity u) {
                    int w = com.aoe2mod.unit.UnitPop.of(u.getUnit().id);
                    if (w != 1) d.weights.put(e.getUUID(), w);
                }
                n++;
            }
        }
        d.setDirty();
        return n;
    }

    // ------------------------------------------------------------------ building housing
    private static String key(Level level, BlockPos pos) { return level.dimension().location() + "|" + pos.asLong(); }

    /** Record (or update) the housing the core building at `pos` gives `owner`; amount <= 0 removes. */
    public static void setHousing(ServerLevel level, UUID owner, BlockPos pos, int amount) {
        PopData d = get(level.getServer());
        String k = key(level, pos);
        // building changed owner: remove from all other owners
        for (Map.Entry<UUID, Map<String, Integer>> e : d.housing.entrySet()) {
            if (!e.getKey().equals(owner) && e.getValue().remove(k) != null) d.setDirty();
            if (!e.getKey().equals(owner) && e.getValue().remove("bonus|" + k) != null) d.setDirty();
        }
        Map<String, Integer> m = d.housing.computeIfAbsent(owner, x -> new HashMap<>());
        if (amount <= 0) {
            if (m.remove(k) != null) d.setDirty();
        } else if (!Integer.valueOf(amount).equals(m.put(k, amount))) {
            d.setDirty();
        }
    }

    /** Extra housing from civ bonuses (Chinese: Town Center +15) in its own key; amount <= 0 removes. Only call while the owner is online (civ known). */
    public static void setBonusHousing(ServerLevel level, UUID owner, BlockPos pos, int amount) {
        PopData d = get(level.getServer());
        String k = "bonus|" + key(level, pos);
        Map<String, Integer> m = d.housing.computeIfAbsent(owner, x -> new HashMap<>());
        if (amount <= 0) {
            if (m.remove(k) != null) d.setDirty();
        } else if (!Integer.valueOf(amount).equals(m.put(k, amount))) {
            d.setDirty();
        }
    }

    /** Nomads: move the housing of the house at `pos` to a separate key, not removed when the house is lost. */
    public static void keepAsNomad(ServerLevel level, UUID owner, BlockPos pos) {
        PopData d = get(level.getServer());
        String k = key(level, pos);
        Map<String, Integer> m = d.housing.get(owner);
        if (m == null) return;
        Integer v = m.remove(k);
        if (v == null) return;
        int i = 0;
        while (m.containsKey("nomad|" + i + "|" + k)) i++;
        m.put("nomad|" + i + "|" + k, v);
        d.setDirty();
    }

    /** Building at `pos` destroyed / cancelled: drop its housing (existing soldiers remain, you just can't train more). */
    public static void removeHousing(ServerLevel level, BlockPos pos) {
        PopData d = get(level.getServer());
        String k = key(level, pos);
        for (Map<String, Integer> m : d.housing.values()) {
            if (m.remove(k) != null) d.setDirty();
            if (m.remove("bonus|" + k) != null) d.setDirty();
        }
    }

    // ------------------------------------------------------------------ storage
    private static PopData load(CompoundTag tag) {
        PopData d = new PopData();
        for (Tag t : tag.getList("Units", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            if (!c.hasUUID("Owner")) continue;
            Set<UUID> s = d.units.computeIfAbsent(c.getUUID("Owner"), k -> new HashSet<>());
            for (Tag u : c.getList("Ids", Tag.TAG_INT_ARRAY)) s.add(net.minecraft.nbt.NbtUtils.loadUUID(u));
        }
        for (Tag t : tag.getList("Housing", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            if (!c.hasUUID("Owner")) continue;
            Map<String, Integer> m = d.housing.computeIfAbsent(c.getUUID("Owner"), k -> new HashMap<>());
            CompoundTag src = c.getCompound("Sources");
            for (String k : src.getAllKeys()) m.put(k, src.getInt(k));
        }
        d.matchCap = tag.getInt("MatchCap");
        CompoundTag ws = tag.getCompound("Weights");
        for (String k : ws.getAllKeys()) {
            try { d.weights.put(UUID.fromString(k), ws.getInt(k)); } catch (IllegalArgumentException ignored) {}
        }
        for (Tag t : tag.getList("CapOverride", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            if (c.hasUUID("Owner")) d.capOverride.put(c.getUUID("Owner"), c.getInt("Cap"));
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag us = new ListTag();
        units.forEach((owner, set) -> {
            CompoundTag c = new CompoundTag();
            c.putUUID("Owner", owner);
            ListTag ids = new ListTag();
            for (UUID u : set) ids.add(net.minecraft.nbt.NbtUtils.createUUID(u));
            c.put("Ids", ids);
            us.add(c);
        });
        tag.put("Units", us);
        CompoundTag ws = new CompoundTag();
        java.util.Set<UUID> live = new java.util.HashSet<>();
        for (Set<UUID> s : units.values()) live.addAll(s);
        weights.forEach((u, w) -> { if (live.contains(u)) ws.putInt(u.toString(), w); });
        tag.put("Weights", ws);
        ListTag hs = new ListTag();
        housing.forEach((owner, m) -> {
            CompoundTag c = new CompoundTag();
            c.putUUID("Owner", owner);
            CompoundTag src = new CompoundTag();
            m.forEach(src::putInt);
            c.put("Sources", src);
            hs.add(c);
        });
        tag.put("Housing", hs);
        ListTag co = new ListTag();
        capOverride.forEach((owner, n) -> {
            CompoundTag c = new CompoundTag();
            c.putUUID("Owner", owner);
            c.putInt("Cap", n);
            co.add(c);
        });
        tag.put("CapOverride", co);
        tag.putInt("MatchCap", matchCap);
        return tag;
    }
}

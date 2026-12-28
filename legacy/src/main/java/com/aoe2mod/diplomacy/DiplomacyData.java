package com.aoe2mod.diplomacy;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.TradeCartEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Diplomatic relations between players, saved with the world. Each player A sets THEIR stance to B (default NEUTRAL: no auto fighting,
 * same as before).
 * <ul>
 *   <li>ENEMY: A's Aggressive soldiers seek and attack B's soldiers / villagers / player within 10 blocks.</li>
 *   <li>ALLY: only takes effect when BOTH set ALLY to each other (avoids abuse): soldiers don't fight or hurt each other.</li>
 * </ul>
 */
public class DiplomacyData extends SavedData {
    private static final String NAME = "aoe2_diplomacy";

    private final Map<UUID, Map<UUID, Stance>> stances = new HashMap<>();

    public static DiplomacyData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(DiplomacyData::load, DiplomacyData::new, NAME);
    }

    public Stance stance(UUID from, UUID to) {
        Map<UUID, Stance> m = stances.get(from);
        Stance s = m == null ? null : m.get(to);
        return s == null ? Stance.NEUTRAL : s;
    }

    public void set(UUID from, UUID to, Stance s) {
        if (from.equals(to)) return;
        Map<UUID, Stance> m = stances.computeIfAbsent(from, k -> new HashMap<>());
        if (s == Stance.NEUTRAL) m.remove(to); else m.put(to, s);
        setDirty();
    }

    /** All true allies (both set ALLY) of `id`. */
    public java.util.List<UUID> allies(UUID id) {
        java.util.List<UUID> out = new java.util.ArrayList<>();
        Map<UUID, Stance> m = stances.get(id);
        if (m == null) return out;
        for (Map.Entry<UUID, Stance> e : m.entrySet()) if (e.getValue() == Stance.ALLY && allied(id, e.getKey())) out.add(e.getKey());
        return out;
    }

    /** /aoe2 newgame: clear all relations (back to Neutral). */
    public void clearAll() {
        stances.clear();
        setDirty();
    }

    /** True allies: both set ALLY. */
    public boolean allied(UUID a, UUID b) { return stance(a, b) == Stance.ALLY && stance(b, a) == Stance.ALLY; }

    // ------------------------------------------------------------------ entity helpers
    /** UUID of the player owning the entity (a player: itself; soldier / villager / trade cart: the owner); null if unowned. */
    @Nullable
    public static UUID ownerOf(Entity e) {
        if (e instanceof Player p) return p.getUUID();
        if (e instanceof AoeUnitEntity u) return u.getOwnerUUID().orElse(null);
        if (e instanceof VillagerUnit v) return v.getOwnerUUID().orElse(null);
        if (e instanceof TradeCartEntity c) return c.getOwnerUUID().orElse(null);
        return null;
    }

    /** `self` (owned) and `other` are true allies (different owners). Server side only. */
    public static boolean alliedTo(Entity self, @Nullable UUID selfOwner, Entity other) {
        if (selfOwner == null || self.level().isClientSide || self.getServer() == null) return false;
        UUID oo = ownerOf(other);
        return oo != null && !oo.equals(selfOwner) && get(self.getServer()).allied(selfOwner, oo);
    }

    /** `other` belongs to a player that `self`'s owner marked as enemy. Server side only. */
    public static boolean enemyOf(Entity self, @Nullable UUID selfOwner, Entity other) {
        if (selfOwner == null || self.level().isClientSide || self.getServer() == null) return false;
        UUID oo = ownerOf(other);
        return oo != null && !oo.equals(selfOwner) && get(self.getServer()).stance(selfOwner, oo) == Stance.ENEMY;
    }

    // ------------------------------------------------------------------ save
    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag all = new CompoundTag();
        for (Map.Entry<UUID, Map<UUID, Stance>> e : stances.entrySet()) {
            CompoundTag m = new CompoundTag();
            for (Map.Entry<UUID, Stance> s : e.getValue().entrySet()) m.putInt(s.getKey().toString(), s.getValue().ordinal());
            all.put(e.getKey().toString(), m);
        }
        tag.put("stances", all);
        return tag;
    }

    public static DiplomacyData load(CompoundTag tag) {
        DiplomacyData d = new DiplomacyData();
        CompoundTag all = tag.getCompound("stances");
        for (String k : all.getAllKeys()) {
            try {
                UUID from = UUID.fromString(k);
                CompoundTag m = all.getCompound(k);
                for (String t : m.getAllKeys()) d.set(from, UUID.fromString(t), Stance.byOrdinal(m.getInt(t)));
            } catch (IllegalArgumentException ignored) {}
        }
        d.setDirty(false);
        return d;
    }
}

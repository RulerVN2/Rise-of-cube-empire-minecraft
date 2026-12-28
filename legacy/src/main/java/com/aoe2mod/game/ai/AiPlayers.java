package com.aoe2mod.game.ai;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * AI players of the match: each is a "virtual owner" UUID (ScenarioData.syntheticOwner(slot)) so economy, population,
 * tech and diplomacy reuse the existing per-UUID paths. Saved with the world; the brain (AiBrain) is rebuilt when needed, not saved.
 */
public final class AiPlayers extends SavedData {
    private static final String NAME = "aoe2_ai_players";
    public static final int EASY = 0, NORMAL = 1, HARD = 2;

    public static final class Entry {
        public UUID id;
        public int slot;              // 0..7 (lobby slot)
        public String civ = "";
        public int color;
        public int team;
        public int level = NORMAL;    // EASY / NORMAL / HARD
        public String name = "AI";
    }

    private final Map<UUID, Entry> map = new LinkedHashMap<>();

    public static AiPlayers get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(AiPlayers::load, AiPlayers::new, NAME);
    }

    public static boolean isAi(@Nullable MinecraftServer server, @Nullable UUID id) {
        return server != null && id != null && get(server).map.containsKey(id);
    }

    @Nullable
    public static Entry entry(MinecraftServer server, UUID id) { return get(server).map.get(id); }

    public Collection<Entry> all() { return map.values(); }

    public Entry register(UUID id, int slot, String civ, int color, int team, int level, String name) {
        Entry e = new Entry();
        e.id = id; e.slot = slot; e.civ = civ; e.color = color; e.team = team; e.level = level; e.name = name;
        map.put(id, e);
        setDirty();
        AiBrain.forget(id);
        return e;
    }

    public void remove(UUID id) {
        if (map.remove(id) != null) setDirty();
        AiBrain.forget(id);
    }

    public void clear() {
        for (UUID id : map.keySet()) AiBrain.forget(id);
        map.clear();
        setDirty();
    }

    private static AiPlayers load(CompoundTag tag) {
        AiPlayers d = new AiPlayers();
        for (Tag t : tag.getList("Ai", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            if (!c.hasUUID("Id")) continue;
            Entry e = new Entry();
            e.id = c.getUUID("Id"); e.slot = c.getInt("Slot"); e.civ = c.getString("Civ"); e.color = c.getInt("Color");
            e.team = c.getInt("Team"); e.level = c.getInt("Level"); e.name = c.getString("Name");
            d.map.put(e.id, e);
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag l = new ListTag();
        for (Entry e : map.values()) {
            CompoundTag c = new CompoundTag();
            c.putUUID("Id", e.id); c.putInt("Slot", e.slot); c.putString("Civ", e.civ); c.putInt("Color", e.color);
            c.putInt("Team", e.team); c.putInt("Level", e.level); c.putString("Name", e.name);
            l.add(c);
        }
        tag.put("Ai", l);
        return tag;
    }
}

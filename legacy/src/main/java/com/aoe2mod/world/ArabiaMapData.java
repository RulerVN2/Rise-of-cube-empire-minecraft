package com.aoe2mod.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Arabia map state of the world: initialized or not, and which starting slot each player holds. */
public class ArabiaMapData extends SavedData {
    private static final String NAME = "aoe2_arabia_map";
    public boolean initialized;
    private final Map<UUID, Integer> slots = new HashMap<>();
    private int next;

    public static ArabiaMapData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(ArabiaMapData::load, ArabiaMapData::new, NAME);
    }

    public int slotOf(UUID id) { return slots.getOrDefault(id, -1); }

    /** Lobby (v122): assign slot `slot` to the player. */
    public void setSlot(UUID id, int slot) {
        slots.put(id, slot);
        next = Math.max(next, slot + 1);
        setDirty();
    }

    /** Whether slot `slot` is taken. */
    public boolean slotTaken(int slot) { return slots.containsValue(slot); }

    public java.util.Set<UUID> players() { return java.util.Collections.unmodifiableSet(slots.keySet()); }

    /** /aoe2 newgame: free all slots. */
    public void clearSlots() {
        slots.clear();
        next = 0;
        setDirty();
    }

    /** Give the next starting slot (ascending; may exceed the slot count if too many players). */
    public int assign(UUID id) {
        int slot = next++;
        slots.put(id, slot);
        setDirty();
        return slot;
    }

    private static ArabiaMapData load(CompoundTag tag) {
        ArabiaMapData d = new ArabiaMapData();
        d.initialized = tag.getBoolean("Init");
        d.next = tag.getInt("Next");
        CompoundTag s = tag.getCompound("Slots");
        for (String k : s.getAllKeys()) {
            try {
                d.slots.put(UUID.fromString(k), s.getInt(k));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Init", initialized);
        tag.putInt("Next", next);
        CompoundTag s = new CompoundTag();
        slots.forEach((k, v) -> s.putInt(k.toString(), v));
        tag.put("Slots", s);
        return tag;
    }
}

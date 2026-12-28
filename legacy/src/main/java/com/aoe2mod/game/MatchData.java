package com.aoe2mod.game;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Multiplayer match state on the Arabia map (AoE2 lobby style):
 * LOBBY (everyone spectates, pick position / civ / colour / team, press Ready) -> host presses Start -> countdown -> PLAYING.
 * Saved with the world. Worlds from before the lobby count as playing (old saves not broken).
 */
public class MatchData extends SavedData {
    private static final String NAME = "aoe2_match";
    public static final int LOBBY = 0, PLAYING = 1;
    public static final int MAX_SLOTS = 8;                 // v464: 4 -> 8 (matches the 8 PlayerColors)
    /** Special civ value: the player in this seat only watches (Spectator), no starting area. */
    public static final int SPECTATOR = -2;

    /** Setting values (selected index) and lookup tables. */
    public static final int S_RES = 0, S_AGE = 1, S_POP = 2, S_CHEATS = 3, S_FOG = 4, S_LOCK = 5, S_REVEAL = 6, S_STYLE = 7, S_BORDER = 8, S_SANDBOX = 9, S_COUNT = 10;     // S_BORDER: 1 = show the map border effect (default), 0 = off   // S_STYLE: unused since v507 (RTS only), slot kept so the packet format doesn't change
    public static final int[] RES_VALUES = {200, 500, 1000};
    public static final int[] POP_VALUES = {75, 100, 125, 150, 200};
    private static final int[] DEFAULTS = {0, 0, 3, 1, 1, 1, 0, 0, 0, 0};     // v455: border effect OFF by default     // cheats ON by default for testing the mod (host can turn off)
    private static final int[] MAX = {RES_VALUES.length - 1, 3, POP_VALUES.length - 1, 1, 1, 1, 1, 1, 1, 1};

    public static final class Slot {
        @Nullable public UUID player;
        public String name = "";
        public int civ = -1;          // -1 = random, others follow Civ.values() order
        public int color = -1;
        public int team;              // 0 = free for all, 1..8 = team
        public boolean ready;
        /** AI player: -1 = none (real / empty), 0 Easy, 1 Medium, 2 Hard. player = the slot's virtual owner. */
        public int ai = -1;

        public boolean isAi() { return ai >= 0; }

        void clear() { player = null; name = ""; civ = -1; color = -1; team = 0; ready = false; ai = -1; }
    }

    public boolean known;             // whether this world's state is decided (old worlds => PLAYING)
    public int state = LOBBY;
    @Nullable public UUID host;
    public final Slot[] slots = new Slot[MAX_SLOTS];
    public final int[] settings = DEFAULTS.clone();
    public int countdown;             // ticks left before start (0 = not counting), not saved
    public long startTick;
    /** Match generation: incremented on each /aoe2 newgame; old-generation soldiers / buildings are cleared on reload. */
    public int generation;
    /** Players whose civ / resources need clearing on next login (they were offline at /aoe2 newgame). */
    public final Set<UUID> pendingReset = new HashSet<>();
    /** Custom map: players in the match who haven't placed their starting Town Center. */
    public final Set<UUID> pendingTc = new HashSet<>();
    /** Starting Town Center position (x, z), revealed to all if S_REVEAL is on. */
    public int[] startTcs = new int[0];

    public MatchData() {
        for (int i = 0; i < MAX_SLOTS; i++) slots[i] = new Slot();
    }

    public static MatchData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(MatchData::load, MatchData::new, NAME);
    }

    public int setting(int id) { return settings[id]; }

    public boolean flag(int id) { return settings[id] != 0; }

    public void set(int id, int value) {
        if (id < 0 || id >= S_COUNT) return;
        settings[id] = Math.max(0, Math.min(MAX[id], value));
        setDirty();
    }

    public int startResources() { return RES_VALUES[settings[S_RES]]; }

    public int popLimit() { return POP_VALUES[settings[S_POP]]; }

    public int slotOf(UUID id) {
        for (int i = 0; i < MAX_SLOTS; i++) if (id.equals(slots[i].player)) return i;
        return -1;
    }

    public boolean colorUsed(int color, int exceptSlot) {
        for (int i = 0; i < MAX_SLOTS; i++) if (i != exceptSlot && slots[i].player != null && slots[i].civ != SPECTATOR && slots[i].color == color) return true;
        return false;
    }

    public void clearSlots() {
        for (Slot s : slots) s.clear();
        setDirty();
    }

    private static MatchData load(CompoundTag tag) {
        MatchData d = new MatchData();
        d.known = tag.getBoolean("Known");
        d.state = tag.getInt("State");
        d.host = tag.hasUUID("Host") ? tag.getUUID("Host") : null;
        d.startTick = tag.getLong("StartTick");
        d.generation = tag.getInt("Gen");
        int[] st = tag.getIntArray("Settings");
        for (int i = 0; i < Math.min(st.length, S_COUNT); i++) d.settings[i] = Math.max(0, Math.min(MAX[i], st[i]));
        ListTag sl = tag.getList("Slots", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(sl.size(), MAX_SLOTS); i++) {
            CompoundTag c = sl.getCompound(i);
            Slot s = d.slots[i];
            s.player = c.hasUUID("Player") ? c.getUUID("Player") : null;
            s.name = c.getString("Name");
            s.civ = c.contains("Civ") ? c.getInt("Civ") : -1;
            s.color = c.contains("Color") ? c.getInt("Color") : -1;
            s.team = c.getInt("Team");
            s.ai = c.contains("Ai") ? c.getInt("Ai") : -1;
            if (s.ai >= 0) s.ready = true;
        }
        for (Tag t : tag.getList("Pending", Tag.TAG_INT_ARRAY)) d.pendingReset.add(net.minecraft.nbt.NbtUtils.loadUUID(t));
        d.startTcs = tag.getIntArray("StartTcs");
        for (Tag t : tag.getList("PendingTc", Tag.TAG_INT_ARRAY)) d.pendingTc.add(net.minecraft.nbt.NbtUtils.loadUUID(t));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Known", known);
        tag.putInt("State", state);
        if (host != null) tag.putUUID("Host", host);
        tag.putLong("StartTick", startTick);
        tag.putInt("Gen", generation);
        tag.putIntArray("Settings", settings);
        ListTag sl = new ListTag();
        for (Slot s : slots) {
            CompoundTag c = new CompoundTag();
            if (s.player != null) c.putUUID("Player", s.player);
            c.putString("Name", s.name);
            c.putInt("Civ", s.civ);
            c.putInt("Color", s.color);
            c.putInt("Team", s.team);
            c.putInt("Ai", s.ai);
            sl.add(c);
        }
        tag.put("Slots", sl);
        ListTag p = new ListTag();
        for (UUID u : pendingReset) p.add(net.minecraft.nbt.NbtUtils.createUUID(u));
        tag.put("Pending", p);
        tag.putIntArray("StartTcs", startTcs);
        ListTag pt = new ListTag();
        for (UUID u : pendingTc) pt.add(net.minecraft.nbt.NbtUtils.createUUID(u));
        tag.put("PendingTc", pt);
        return tag;
    }
}

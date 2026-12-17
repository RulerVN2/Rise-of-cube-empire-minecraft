package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingServerEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ROCE: restores the terrain when /rts-reset runs (ported from the old mod's MapRestore).
 * From the moment a match starts, {@link com.solegendary.reignofnether.mixin.LevelSetBlockMixin} records the ORIGINAL state of every
 * block that gets changed in the overworld (first change wins). /rts-reset puts those blocks back, {@link #PER_TICK} per tick.
 * Saved to disk so a restart in the middle of a match still restores. Block entity contents (chests...) are not kept.
 */
@Mod.EventBusSubscriber(modid = ReignOfNether.MOD_ID)
public class MapRestore {
    public static final int CAP = 4_000_000;      // stop recording past this (memory)
    public static final int PER_TICK = 20_000;
    private static Map<Long, BlockState> orig = new HashMap<>();
    private static boolean recording = false;
    private static boolean restoring = false;
    private static List<Map.Entry<Long, BlockState>> queue = new ArrayList<>();
    private static int qi = 0;
    private static ServerLevel queueLevel;
    private static int savedSize = -1;

    public static boolean recording() { return recording && !restoring; }
    public static boolean restoring() { return restoring; }
    public static int recorded() { return orig.size(); }

    /** Start recording (match start). Edits recorded by an earlier, never-reset match are kept: the oldest state is the real terrain. */
    public static void start() {
        if (restoring) finishNow();
        recording = true;
    }

    /** Called by the mixin before a block changes. */
    public static void record(BlockPos pos, BlockState before) {
        if (!recording || restoring || orig.size() >= CAP) return;
        orig.putIfAbsent(pos.asLong(), before);
    }

    /** Stops recording and queues every recorded block to be put back. Returns how many blocks will be restored. */
    public static int beginRestore(ServerLevel level) {
        if (restoring) finishNow();
        recording = false;
        queue = new ArrayList<>(orig.entrySet());
        orig = new HashMap<>();
        qi = 0;
        queueLevel = level;
        restoring = !queue.isEmpty();
        if (!restoring) flush(level.getServer());
        return queue.size();
    }

    /** Restores up to {@code max} blocks; true when finished. */
    public static boolean step(int max) {
        if (!restoring || queueLevel == null) return true;
        int n = 0;
        while (qi < queue.size() && n++ < max) {
            var e = queue.get(qi++);
            BlockPos p = BlockPos.of(e.getKey());
            if (queueLevel.getBlockState(p) != e.getValue())
                queueLevel.setBlock(p, e.getValue(), 2 | 16 | 32);   // send to clients, no neighbour reactions, no drops
        }
        if (qi >= queue.size()) {
            ServerLevel lvl = queueLevel;
            restoring = false; queue = new ArrayList<>(); queueLevel = null;
            for (BuildingPlacement b : new ArrayList<>(BuildingServerEvents.getBuildings()))
                if (b.getLevel() == lvl) b.initPlacedBlocks();       // surviving buildings recount their blocks
            flush(lvl.getServer());
            return true;
        }
        return false;
    }

    /** Finish the whole restore this tick (used before a new match starts, and by tests). */
    public static void finishNow() {
        while (!step(Integer.MAX_VALUE)) { /* step ends the loop itself */ }
    }

    /** For tests: forget everything. */
    public static void clear() { recording = false; restoring = false; orig = new HashMap<>(); queue = new ArrayList<>(); queueLevel = null; }

    // ---- saved with the world so a restart mid-match still restores
    public static class Data extends SavedData {
        static final String NAME = "roce_maprestore";
        public Data() {}
        @Override public CompoundTag save(CompoundTag tag) {
            Map<BlockState, Integer> pal = new HashMap<>();
            ListTag pl = new ListTag();
            long[] keys = new long[orig.size()];
            int[] idx = new int[orig.size()];
            int i = 0;
            for (var e : orig.entrySet()) {
                Integer id = pal.get(e.getValue());
                if (id == null) { id = pal.size(); pal.put(e.getValue(), id); pl.add(NbtUtils.writeBlockState(e.getValue())); }
                keys[i] = e.getKey(); idx[i++] = id;
            }
            tag.put("P", pl); tag.putLongArray("K", keys); tag.putIntArray("I", idx);
            tag.putBoolean("R", recording);
            return tag;
        }
        public static Data load(CompoundTag tag) {
            Data d = new Data();
            ListTag pl = tag.getList("P", Tag.TAG_COMPOUND);
            var reg = net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup();
            List<BlockState> pal = new ArrayList<>();
            for (int i = 0; i < pl.size(); i++) pal.add(NbtUtils.readBlockState(reg, pl.getCompound(i)));
            long[] keys = tag.getLongArray("K"); int[] idx = tag.getIntArray("I");
            Map<Long, BlockState> m = new HashMap<>();
            for (int i = 0; i < keys.length && i < idx.length; i++)
                if (idx[i] >= 0 && idx[i] < pal.size()) m.put(keys[i], pal.get(idx[i]));
            orig = m;
            recording = tag.getBoolean("R");
            return d;
        }
    }

    private static Data data(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, Data.NAME);
    }

    private static void flush(MinecraftServer server) {
        if (!recording && orig.isEmpty() && savedSize <= 0) return;
        if (orig.size() == savedSize) return;
        data(server).setDirty();
        savedSize = orig.size();
    }

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        clear();
        data(event.getServer());      // loads the saved edits (and whether a match was recording) into this class
        savedSize = orig.size();
    }

    @SubscribeEvent
    public static void onStopping(ServerStoppingEvent event) { flush(event.getServer()); }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        if (restoring) { step(PER_TICK); return; }
        if (recording && server.getTickCount() % 600 == 0) flush(server);
    }
}

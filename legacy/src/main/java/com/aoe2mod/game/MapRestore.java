package com.aoe2mod.game;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * v696: restore terrain after the match. From match start, every changed block (Level.setBlock, via LevelSetBlockMixin) records its ORIGINAL state the first time.
 * "Play again" (/aoe2 newgame) returns them, one batch per tick. In memory only (lost on a mid-match server restart); block entity data (chests...) not saved.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class MapRestore {
    private static final int CAP = 4_000_000;                 // stop recording past the limit (avoid running out of memory)
    private static final int PER_TICK = 20_000;
    private static Map<Long, BlockState> orig = new HashMap<>();
    private static boolean recording = false;
    private static boolean restoring = false;
    private static List<Map.Entry<Long, BlockState>> queue = new ArrayList<>();
    private static int qi = 0;
    private static ServerLevel queueLevel;

    public static boolean recording() { return recording && !restoring; }

    public static void start() { if (restoring) return; orig = new HashMap<>(); recording = true; }

    public static int recorded() { return orig.size(); }

    /** Called from the mixin before a block changes. */
    public static void record(BlockPos pos, BlockState before) {
        if (!recording || restoring || orig.size() >= CAP) return;
        orig.putIfAbsent(pos.asLong(), before);
    }

    /** Stop recording and queue blocks to be restored; returns the number to restore. */
    public static int beginRestore(ServerLevel level) {
        recording = false;
        queue = new ArrayList<>(orig.entrySet());
        orig = new HashMap<>();
        qi = 0; queueLevel = level; restoring = !queue.isEmpty();
        if (!restoring) flush(level.getServer());
        return queue.size();
    }

    /** Do one batch; true when done. */
    public static boolean step(int max) {
        if (!restoring || queueLevel == null) return true;
        int n = 0;
        while (qi < queue.size() && n++ < max) {
            var e = queue.get(qi++);
            BlockPos p = BlockPos.of(e.getKey());
            if (queueLevel.getBlockState(p) != e.getValue()) queueLevel.setBlock(p, e.getValue(), 2 | 16 | 32);
        }
        if (qi >= queue.size()) { restoring = false; queue = new ArrayList<>(); queueLevel = null; return true; }
        return false;
    }

    public static boolean restoring() { return restoring; }

    // v701: saved to disk so rejoining mid-match (or restarting) still restores terrain
    private static int savedSize = -1;

    /** Save format: block state table (palette) + position keys + palette indices. */
    public static class Data extends SavedData {
        public Data() {}
        static final String NAME = "aoe2_maprestore";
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
            return tag;
        }
        public static Data load(CompoundTag tag) {
            Data d = new Data();
            ListTag pl = tag.getList("P", Tag.TAG_COMPOUND);
            net.minecraft.core.HolderGetter<net.minecraft.world.level.block.Block> reg = net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup();
            List<BlockState> pal = new ArrayList<>();
            for (int i = 0; i < pl.size(); i++) pal.add(NbtUtils.readBlockState(reg, pl.getCompound(i)));
            long[] keys = tag.getLongArray("K"); int[] idx = tag.getIntArray("I");
            Map<Long, BlockState> m = new HashMap<>();
            for (int i = 0; i < keys.length && i < idx.length; i++) if (idx[i] >= 0 && idx[i] < pal.size()) m.put(keys[i], pal.get(idx[i]));
            if (!m.isEmpty()) orig = m;
            return d;
        }
    }

    private static Data data(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, Data.NAME);
    }

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        orig = new HashMap<>();
        data(server);                                                              // load the save (if any) into orig
        recording = com.aoe2mod.game.MatchControl.active(server) && MatchData.get(server).state == MatchData.PLAYING;
        savedSize = orig.size();
    }

    @SubscribeEvent
    public static void onStopping(ServerStoppingEvent event) { flush(event.getServer()); }

    private static void flush(MinecraftServer server) {
        if (!recording && orig.isEmpty() && savedSize <= 0) return;
        if (orig.size() == savedSize) return;
        data(server).setDirty();
        savedSize = orig.size();
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        if (restoring) { if (step(PER_TICK)) flush(server); return; }
        if (recording && server.getTickCount() % 600 == 0) flush(server);
    }
}

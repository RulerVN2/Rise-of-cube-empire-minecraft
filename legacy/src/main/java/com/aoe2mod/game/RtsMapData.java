package com.aoe2mod.game;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * v688: Reign of Nether format maps (rtsmap.json beside level.dat: name, author, startPositions[id,x,z], modes). A world with this file
 * counts as a Custom map (lobby, civ pick, own Town Center placement); the player in slot N appears at the startPosition with id N.
 */
public final class RtsMapData {
    public static final String FILE = "rtsmap.json";

    public final String name;
    public final java.util.TreeMap<Integer, int[]> starts = new java.util.TreeMap<>();

    private RtsMapData(String name) { this.name = name; }

    private static final Map<MinecraftServer, RtsMapData> CACHE = new java.util.WeakHashMap<>();
    private static final RtsMapData NONE = new RtsMapData("");

    /** RoN maps without rtsmap.json (like Crossings): starting points stored in data/saved-start-pos-data.dat, list order = slot 1, 2... */
    public static final String START_DAT = "data/saved-start-pos-data.dat";

    public static boolean exists(@Nullable MinecraftServer server) {
        if (server == null) return false;
        Path root = server.getWorldPath(LevelResource.ROOT);
        return Files.exists(root.resolve(FILE)) || Files.exists(root.resolve(START_DAT));
    }

    @Nullable
    public static RtsMapData get(@Nullable MinecraftServer server) {
        if (server == null) return null;
        synchronized (CACHE) {
            RtsMapData d = CACHE.get(server);
            if (d == null) {
                Path root = server.getWorldPath(LevelResource.ROOT);
                d = load(root.resolve(FILE));
                if (d == null) d = loadStartDat(root.resolve(START_DAT));
                CACHE.put(server, d == null ? NONE : d);
            }
            return d == NONE ? null : d;
        }
    }

    @Nullable
    static RtsMapData load(Path file) {
        try {
            if (!Files.exists(file)) return null;
            return parse(Files.readString(file));
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().warn("Could not read {}: {}", file, e.toString());
            return null;
        }
    }

    @Nullable
    static RtsMapData loadStartDat(Path file) {
        try {
            if (!Files.exists(file)) return null;
            try (java.io.InputStream in = Files.newInputStream(file)) {
                return fromStartNbt(net.minecraft.nbt.NbtIo.readCompressed(in), "RTS map");
            }
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().warn("Could not read {}: {}", file, e.toString());
            return null;
        }
    }

    /** NBT of saved-start-pos-data.dat: data.startPoses[{x,y,z,colorId}]. */
    public static RtsMapData fromStartNbt(net.minecraft.nbt.CompoundTag root, String name) {
        RtsMapData d = new RtsMapData(name);
        net.minecraft.nbt.ListTag l = root.getCompound("data").getList("startPoses", 10);
        for (int i = 0; i < l.size(); i++) d.starts.put(i + 1, new int[]{l.getCompound(i).getInt("x"), l.getCompound(i).getInt("z")});
        return d;
    }

    public static RtsMapData parse(String text) {
        JsonObject root = JsonParser.parseString(text).getAsJsonObject();
        RtsMapData d = new RtsMapData(root.has("name") ? root.get("name").getAsString() : "RTS map");
        if (root.has("startPositions") && root.get("startPositions").isJsonArray()) for (JsonElement el : root.getAsJsonArray("startPositions")) {
            if (!el.isJsonObject()) continue;
            JsonObject o = el.getAsJsonObject();
            if (!o.has("id") || !o.has("x") || !o.has("z")) continue;
            d.starts.put(o.get("id").getAsInt(), new int[]{o.get("x").getAsInt(), o.get("z").getAsInt()});
        }
        return d;
    }

    /** Starting point (x, z) of slot 1..N, or null if the map doesn't declare them. */
    @Nullable
    public int[] startOf(int slot) { return starts.get(slot); }
}

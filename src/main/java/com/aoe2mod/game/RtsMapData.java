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
 * v688: map định dạng Reign of Nether (rtsmap.json cạnh level.dat: name, author, startPositions[id,x,z], modes). Thế giới có tệp này
 * được xem là Custom map (phòng chờ, chọn văn minh, tự đặt Town Center); người ngồi ở ô N xuất hiện ở startPositions có id N.
 */
public final class RtsMapData {
    public static final String FILE = "rtsmap.json";

    public final String name;
    public final java.util.TreeMap<Integer, int[]> starts = new java.util.TreeMap<>();

    private RtsMapData(String name) { this.name = name; }

    private static final Map<MinecraftServer, RtsMapData> CACHE = new java.util.WeakHashMap<>();
    private static final RtsMapData NONE = new RtsMapData("");

    public static boolean exists(@Nullable MinecraftServer server) {
        return server != null && Files.exists(server.getWorldPath(LevelResource.ROOT).resolve(FILE));
    }

    @Nullable
    public static RtsMapData get(@Nullable MinecraftServer server) {
        if (server == null) return null;
        synchronized (CACHE) {
            RtsMapData d = CACHE.get(server);
            if (d == null) {
                d = load(server.getWorldPath(LevelResource.ROOT).resolve(FILE));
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
            com.mojang.logging.LogUtils.getLogger().warn("Không đọc được {}: {}", file, e.toString());
            return null;
        }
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

    /** Điểm xuất phát (x, z) của ô 1..N, hoặc null nếu map không khai báo. */
    @Nullable
    public int[] startOf(int slot) { return starts.get(slot); }
}

package com.aoe2mod.game;

import com.aoe2mod.civ.Civ;
import com.aoe2mod.civ.PlayerColor;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

/**
 * Kịch bản do Map Builder xuất (aoe2_scenario.json cạnh level.dat): 8 ô người chơi kiểu AoE2 Scenario Editor.
 * Đơn vị đặt trong editor mang tag ScenarioSlot (1..8); khi ván bắt đầu, mỗi ô có một "chủ": người đang ngồi ở ô đó,
 * hoặc một UUID cố định cho ô không ai ngồi (quân của ô đó vẫn có phe, màu, văn minh và ngoại giao riêng).
 */
public final class ScenarioData {
    public static final String FILE = "aoe2_scenario.json";
    public static final int SLOTS = 8;

    public static final class Player {
        public boolean active;
        public Civ civ = Civ.BRITONS;
        public PlayerColor color = PlayerColor.BLUE;
        public int team, age;
        public int food, wood, gold, stone;
    }

    public final String name;
    public final boolean fog;
    public final Player[] players = new Player[SLOTS];

    private ScenarioData(String name, boolean fog) {
        this.name = name;
        this.fog = fog;
        for (int i = 0; i < SLOTS; i++) players[i] = new Player();
    }

    private static final Map<MinecraftServer, ScenarioData> CACHE = new java.util.WeakHashMap<>();
    private static final ScenarioData NONE = new ScenarioData("", true);

    /** Kịch bản của thế giới này, hoặc null nếu không có tệp (hoặc tệp hỏng). */
    @Nullable
    public static ScenarioData get(@Nullable MinecraftServer server) {
        if (server == null) return null;
        synchronized (CACHE) {
            ScenarioData s = CACHE.get(server);
            if (s == null) {
                s = load(server.getWorldPath(LevelResource.ROOT).resolve(FILE));
                CACHE.put(server, s == null ? NONE : s);
            }
            return s == NONE ? null : s;
        }
    }

    @Nullable
    static ScenarioData load(Path file) {
        try {
            if (!Files.exists(file)) return null;
            return parse(Files.readString(file));
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().warn("Không đọc được {}: {}", file, e.toString());
            return null;
        }
    }

    static ScenarioData parse(String text) {
        JsonObject root = JsonParser.parseString(text).getAsJsonObject();
        ScenarioData s = new ScenarioData(str(root, "name", "Scenario"), !root.has("fog") || root.get("fog").getAsBoolean());
        JsonArray arr = root.has("players") && root.get("players").isJsonArray() ? root.getAsJsonArray("players") : new JsonArray();
        for (JsonElement el : arr) {
            if (!el.isJsonObject()) continue;
            JsonObject o = el.getAsJsonObject();
            int slot = num(o, "slot", 0);
            if (slot < 1 || slot > SLOTS) continue;
            Player p = s.players[slot - 1];
            p.active = o.has("active") && o.get("active").getAsBoolean();
            Civ c = Civ.byId(str(o, "civ", ""));
            if (c != null) p.civ = c;
            String col = str(o, "color", "");
            for (PlayerColor pc : PlayerColor.values()) if (pc.id.equals(col)) p.color = pc;
            p.team = Math.max(0, Math.min(SLOTS, num(o, "team", 0)));
            p.age = Math.max(0, Math.min(3, num(o, "age", 0)));
            if (o.has("resources") && o.get("resources").isJsonObject()) {
                JsonObject r = o.getAsJsonObject("resources");
                p.food = Math.max(0, num(r, "food", 0)); p.wood = Math.max(0, num(r, "wood", 0));
                p.gold = Math.max(0, num(r, "gold", 0)); p.stone = Math.max(0, num(r, "stone", 0));
            }
        }
        return s;
    }

    private static String str(JsonObject o, String k, String d) { return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : d; }
    private static int num(JsonObject o, String k, int d) { return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsInt() : d; }

    /** UUID cố định đại diện cho ô không có người ngồi. */
    public static UUID syntheticOwner(int slot) {
        return UUID.nameUUIDFromBytes(("aoe2-scenario-slot-" + slot).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** Chủ của ô `slot` (1..8): người đang ngồi, hoặc UUID cố định. */
    public static UUID ownerOf(MinecraftServer server, int slot) {
        MatchData d = MatchData.get(server);
        UUID seated = slot >= 1 && slot <= MatchData.MAX_SLOTS ? d.slots[slot - 1].player : null;
        return seated != null ? seated : syntheticOwner(slot);
    }

    /** Đơn vị vừa nạp mang tag ScenarioSlot mà chưa có chủ: gán chủ theo ô, nếu ván kịch bản đang chạy. */
    public static void tryAdopt(net.minecraft.world.entity.Entity e) {
        if (!(e.level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        int slot; boolean hasOwner;
        if (e instanceof com.aoe2mod.entity.AoeUnitEntity u) { slot = u.scenarioSlot; hasOwner = u.getOwnerUUID().isPresent(); }
        else if (e instanceof com.aoe2mod.entity.VillagerUnit v) { slot = v.scenarioSlot; hasOwner = v.getOwnerUUID().isPresent(); }
        else return;
        if (slot <= 0 || hasOwner) return;
        MinecraftServer server = sl.getServer();
        ScenarioData s = get(server);
        if (s == null || MatchData.get(server).state != MatchData.PLAYING || !s.activeSlot(slot)) return;
        Player p = s.player(slot);
        UUID owner = ownerOf(server, slot);
        if (e instanceof com.aoe2mod.entity.AoeUnitEntity u) u.adoptScenario(owner, p.civ, p.color);
        else ((com.aoe2mod.entity.VillagerUnit) e).adoptScenario(owner, p.civ, p.color);
    }

    public boolean activeSlot(int slot) { return slot >= 1 && slot <= SLOTS && players[slot - 1].active; }

    public Player player(int slot) { return players[slot - 1]; }
}

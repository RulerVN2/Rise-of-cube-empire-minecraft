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
 * A scenario exported by the Map Builder (aoe2_scenario.json beside level.dat): 8 player slots like the AoE2 Scenario Editor.
 * Units placed in the editor carry the ScenarioSlot tag (1..8); at match start each slot has an "owner": the seated player,
 * or a fixed UUID for an unseated slot (its troops still have their faction, colour, civ and diplomacy).
 */
public final class ScenarioData {
    public static final String FILE = "aoe2_scenario.json";
    /** A marker the Campaign menu writes into the copied world: the server seats the player in their slot and starts the match. */
    public static final String CAMPAIGN_MARKER = "aoe2_campaign.json";
    public static final int SLOTS = 8;

    public static final class Player {
        public boolean active;
        public Civ civ = Civ.HUMAN;
        public PlayerColor color = PlayerColor.BLUE;
        public int team, age;
        public int food, wood, gold, stone;
        public boolean hasStart;                       // camera start point computed by the editor (first Town Center > building > troop > placeholder)
        public int startX, startZ;
        public String startKind = "";                  // town_center | building | unit | placeholder
    }

    /** Buildings preplaced in the editor: the mod finishes them at match start. rot 0..3 in Rotation order (NONE, CW90, CW180, CCW90). */
    public static final class Placed {
        public int slot, x, z, rot;
        public String building = "";
    }

    public final java.util.List<Placed> buildings = new java.util.ArrayList<>();
    /** Slots with an invisible placeholder (like AoE2's "Invisible Object"): not eliminated when key buildings run out. Index 1..8. */
    public final boolean[] placeholder = new boolean[SLOTS + 1];

    public final String name;
    public final boolean fog;
    public final Player[] players = new Player[SLOTS];
    public int difficulty = 1;                                                    // 0 Easy, 1 Normal, 2 Hard
    public int humanSlot = 1;                                                     // the player's slot (1..8) in single player / campaign
    public final Map<String, Zone> zones = new java.util.LinkedHashMap<>();
    public final Map<String, TaskForce> taskforces = new java.util.LinkedHashMap<>();
    public final AiCfg[] ai = new AiCfg[SLOTS];
    public final java.util.List<Trigger> triggers = new java.util.ArrayList<>();
    public final java.util.List<ObjDef> objectives = new java.util.ArrayList<>();

    /** Objectives declared in the editor: shown from start (shown) or waiting for a trigger; with goal > 0, complete when flag `flag` reaches goal. */
    public static final class ObjDef {
        public String id = "", text = "", flag = "";
        public boolean shown = true;
        public int goal;
    }

    /** A rectangle drawn in the editor (block coordinates, both ends included). */
    public static final class Zone {
        public String id = "", name = "";
        public int x0, z0, x1, z1;
        public boolean contains(double x, double z) { return x >= x0 && x < x1 + 1 && z >= z0 && z < z1 + 1; }
        public int cx() { return (x0 + x1) / 2; }
        public int cz() { return (z0 + z1) / 2; }
    }

    /** A force's composition: list of (unit type, count). */
    public static final class TaskForce {
        public String id = "", name = "";
        public final java.util.List<String> units = new java.util.ArrayList<>();
        public final java.util.List<Integer> counts = new java.util.ArrayList<>();
    }

    /** AI settings for an unseated slot. jobs = weights {food, wood, gold, stone}. */
    public static final class AiCfg {
        public boolean enabled, cheat;
        public int cheatRate = 60;                     // of each resource per minute when cheat is on
        public int builders = 2;                       // villagers sent per construction site
        public int[] jobs = {25, 40, 20, 15};
    }

    public static final class Trigger {
        public String id = "", name = "";
        public boolean enabled = true, once = true, any;
        public int repeat;                              // seconds between runs when not "once"
        public boolean[] diff = {true, true, true};
        public final java.util.List<JsonObject> conds = new java.util.ArrayList<>();
        public final java.util.List<JsonObject> acts = new java.util.ArrayList<>();
    }

    private ScenarioData(String name, boolean fog) {
        this.name = name;
        this.fog = fog;
        for (int i = 0; i < SLOTS; i++) { players[i] = new Player(); ai[i] = new AiCfg(); }
    }

    private static final Map<MinecraftServer, ScenarioData> CACHE = new java.util.WeakHashMap<>();
    private static final ScenarioData NONE = new ScenarioData("", true);

    /** This world's scenario, or null if no file (or broken file). */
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
            com.mojang.logging.LogUtils.getLogger().warn("Could not read {}: {}", file, e.toString());
            return null;
        }
    }

    /** For GameTest: build a scenario from JSON without a file / without touching the world's real scenario. */
    public static ScenarioData parseForTest(String text) { return parse(text); }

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
            if (o.has("start") && o.get("start").isJsonObject()) {
                JsonObject st = o.getAsJsonObject("start");
                p.hasStart = true; p.startX = num(st, "x", 0); p.startZ = num(st, "z", 0); p.startKind = str(st, "kind", "unit");
            }
        }
        s.difficulty = Math.max(0, Math.min(2, num(root, "difficulty", 1)));
        s.humanSlot = Math.max(1, Math.min(SLOTS, num(root, "humanSlot", 1)));
        if (root.has("buildings") && root.get("buildings").isJsonArray()) for (JsonElement el : root.getAsJsonArray("buildings")) {
            if (!el.isJsonObject()) continue;
            JsonObject o = el.getAsJsonObject();
            Placed b = new Placed();
            b.slot = num(o, "slot", 0); b.building = str(o, "building", ""); b.x = num(o, "x", 0); b.z = num(o, "z", 0); b.rot = Math.floorMod(num(o, "rot", 0), 4);
            if (b.slot >= 1 && b.slot <= SLOTS && !b.building.isEmpty()) s.buildings.add(b);
        }
        if (root.has("placeholders") && root.get("placeholders").isJsonArray()) for (JsonElement el : root.getAsJsonArray("placeholders")) {
            if (!el.isJsonObject()) continue;
            int slot = num(el.getAsJsonObject(), "slot", 0);
            if (slot >= 1 && slot <= SLOTS) s.placeholder[slot] = true;
        }
        if (root.has("zones") && root.get("zones").isJsonArray()) for (JsonElement el : root.getAsJsonArray("zones")) {
            if (!el.isJsonObject()) continue;
            JsonObject o = el.getAsJsonObject();
            Zone z = new Zone();
            z.id = str(o, "id", ""); z.name = str(o, "name", z.id);
            int a = num(o, "x0", 0), b = num(o, "x1", 0), c = num(o, "z0", 0), d = num(o, "z1", 0);
            z.x0 = Math.min(a, b); z.x1 = Math.max(a, b); z.z0 = Math.min(c, d); z.z1 = Math.max(c, d);
            if (!z.id.isEmpty()) s.zones.put(z.id, z);
        }
        if (root.has("taskforces") && root.get("taskforces").isJsonArray()) for (JsonElement el : root.getAsJsonArray("taskforces")) {
            if (!el.isJsonObject()) continue;
            JsonObject o = el.getAsJsonObject();
            TaskForce tf = new TaskForce();
            tf.id = str(o, "id", ""); tf.name = str(o, "name", tf.id);
            if (o.has("units") && o.get("units").isJsonArray()) for (JsonElement ue : o.getAsJsonArray("units")) {
                if (!ue.isJsonObject()) continue;
                JsonObject u = ue.getAsJsonObject();
                int n = Math.max(0, Math.min(200, num(u, "count", 1)));
                if (n > 0 && !str(u, "unit", "").isEmpty()) { tf.units.add(str(u, "unit", "")); tf.counts.add(n); }
            }
            if (!tf.id.isEmpty()) s.taskforces.put(tf.id, tf);
        }
        if (root.has("ai") && root.get("ai").isJsonArray()) for (JsonElement el : root.getAsJsonArray("ai")) {
            if (!el.isJsonObject()) continue;
            JsonObject o = el.getAsJsonObject();
            int slot = num(o, "slot", 0);
            if (slot < 1 || slot > SLOTS) continue;
            AiCfg c = s.ai[slot - 1];
            c.enabled = o.has("enabled") && o.get("enabled").getAsBoolean();
            c.cheat = o.has("cheat") && o.get("cheat").getAsBoolean();
            c.cheatRate = Math.max(0, Math.min(10000, num(o, "cheatRate", 60)));
            c.builders = Math.max(1, Math.min(10, num(o, "builders", 2)));
            if (o.has("jobs") && o.get("jobs").isJsonObject()) {
                JsonObject j = o.getAsJsonObject("jobs");
                c.jobs = new int[]{Math.max(0, num(j, "food", 0)), Math.max(0, num(j, "wood", 0)), Math.max(0, num(j, "gold", 0)), Math.max(0, num(j, "stone", 0))};
            }
        }
        if (root.has("objectives") && root.get("objectives").isJsonArray()) for (JsonElement el : root.getAsJsonArray("objectives")) {
            if (!el.isJsonObject()) continue;
            JsonObject o = el.getAsJsonObject();
            ObjDef d = new ObjDef();
            d.id = str(o, "id", ""); d.text = str(o, "text", d.id); d.flag = str(o, "flag", "");
            d.shown = !o.has("shown") || o.get("shown").getAsBoolean();
            d.goal = Math.max(0, num(o, "goal", 0));
            if (!d.id.isEmpty()) s.objectives.add(d);
        }
        if (root.has("triggers") && root.get("triggers").isJsonArray()) for (JsonElement el : root.getAsJsonArray("triggers")) {
            if (!el.isJsonObject()) continue;
            JsonObject o = el.getAsJsonObject();
            Trigger tr = new Trigger();
            tr.id = str(o, "id", ""); tr.name = str(o, "name", tr.id);
            tr.enabled = !o.has("enabled") || o.get("enabled").getAsBoolean();
            tr.once = !o.has("once") || o.get("once").getAsBoolean();
            tr.any = o.has("any") && o.get("any").getAsBoolean();
            tr.repeat = Math.max(0, num(o, "repeat", 0));
            if (o.has("diff") && o.get("diff").isJsonArray()) {
                JsonArray da = o.getAsJsonArray("diff");
                for (int i = 0; i < 3 && i < da.size(); i++) tr.diff[i] = da.get(i).getAsBoolean();
            }
            if (o.has("conditions") && o.get("conditions").isJsonArray()) for (JsonElement ce : o.getAsJsonArray("conditions")) if (ce.isJsonObject()) tr.conds.add(ce.getAsJsonObject());
            if (o.has("actions") && o.get("actions").isJsonArray()) for (JsonElement ae : o.getAsJsonArray("actions")) if (ae.isJsonObject()) tr.acts.add(ae.getAsJsonObject());
            if (!tr.id.isEmpty()) s.triggers.add(tr);
        }
        return s;
    }

    static String str(JsonObject o, String k, String d) { return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : d; }
    static int num(JsonObject o, String k, int d) { return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsInt() : d; }

    private static final java.util.Set<UUID> SYNTHETIC = new java.util.HashSet<>();
    static { for (int i = 1; i <= SLOTS; i++) SYNTHETIC.add(syntheticOwner(i)); }

    /** Is this owner the "virtual owner" of an unseated scenario slot (economy run by AI/scenario)? */
    public static boolean isSynthetic(@Nullable UUID id) { return id != null && SYNTHETIC.contains(id); }

    /** Slot number (1..8) of a virtual owner, or 0. */
    public static int slotOfSynthetic(UUID id) { for (int i = 1; i <= SLOTS; i++) if (syntheticOwner(i).equals(id)) return i; return 0; }

    /** The fixed UUID representing an unseated slot. */
    public static UUID syntheticOwner(int slot) {
        return UUID.nameUUIDFromBytes(("aoe2-scenario-slot-" + slot).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** Does owner `id` (player or virtual) belong to a slot with an invisible placeholder? */
    public static boolean hasPlaceholder(MinecraftServer server, UUID id) {
        ScenarioData sc = get(server);
        if (sc == null || id == null) return false;
        int slot = slotOfSynthetic(id);
        if (slot == 0) { int i = MatchData.get(server).slotOf(id); slot = i >= 0 ? i + 1 : 0; }
        return slot >= 1 && slot <= SLOTS && sc.placeholder[slot];
    }

    /** Owner of slot `slot` (1..8): the seated player, or the fixed UUID. */
    public static UUID ownerOf(MinecraftServer server, int slot) {
        MatchData d = MatchData.get(server);
        UUID seated = slot >= 1 && slot <= MatchData.MAX_SLOTS ? d.slots[slot - 1].player : null;
        return seated != null ? seated : syntheticOwner(slot);
    }

    /** A just loaded unit with the ScenarioSlot tag and no owner: assign by slot, if the scenario match is running. */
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

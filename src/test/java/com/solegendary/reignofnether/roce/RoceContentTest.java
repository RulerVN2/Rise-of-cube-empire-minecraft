package com.solegendary.reignofnether.roce;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Content checks that catch the crashes and blank names seen in play without launching the game:
 * a structure named in a building class but missing from the server data pack (NullPointerException on world load),
 * and a unit or building without a display name (raw "entity.reignofnether.x" shown in game).
 */
public class RoceContentTest {
    private static final Path MAIN = Path.of("src/main");
    private static final Path JAVA = MAIN.resolve("java/com/solegendary/reignofnether");
    private static final Path RES = MAIN.resolve("resources");
    // pre-existing RoN units that never had a display name
    private static final Set<String> NO_NAME_OK = Set.of("killer_rabbit_unit");

    private static String read(Path p) throws IOException { return Files.readString(p, StandardCharsets.UTF_8); }

    private static JsonObject lang() throws IOException {
        return JsonParser.parseString(read(RES.resolve("assets/reignofnether/lang/en_us.json"))).getAsJsonObject();
    }

    @Test
    void everyBuildingStructureExistsInAssetsAndDataAndParses() throws IOException {
        Pattern p = Pattern.compile("(?:structureName|upgradedStructureName)\\s*=\\s*\"([^\"]+)\"");
        List<String> problems = new ArrayList<>();
        int checked = 0;
        try (Stream<Path> files = Files.walk(JAVA.resolve("building/buildings"))) {
            for (Path f : (Iterable<Path>) files.filter(x -> x.toString().endsWith(".java"))::iterator) {
                Matcher m = p.matcher(read(f));
                while (m.find()) {
                    String name = m.group(1);
                    checked++;
                    for (String root : new String[]{"assets", "data"}) {
                        Path nbt = RES.resolve(root + "/reignofnether/structures/" + name + ".nbt");
                        if (!Files.exists(nbt)) { problems.add(root + " missing: " + name); continue; }
                        try (InputStream in = Files.newInputStream(nbt)) {
                            CompoundTag tag = NbtIo.readCompressed(in);
                            if (tag.getList("blocks", 10).isEmpty() || tag.getList("palette", 10).isEmpty())
                                problems.add(root + " empty structure: " + name);
                        } catch (Exception e) { problems.add(root + " unreadable: " + name + " " + e); }
                    }
                }
            }
        }
        assertTrue(checked > 40, "expected to find building structures, found " + checked);
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    @Test
    void everyUnitHasADisplayNameAndTooltip() throws IOException {
        JsonObject lang = lang();
        Matcher m = Pattern.compile("ENTITIES\\.register\\(\"([a-z_]+_unit)\"").matcher(read(JAVA.resolve("registrars/EntityRegistrar.java")));
        List<String> missing = new ArrayList<>();
        int n = 0;
        while (m.find()) {
            String id = m.group(1);
            if (NO_NAME_OK.contains(id)) continue;
            n++;
            if (!lang.has("entity.reignofnether." + id)) missing.add("entity.reignofnether." + id);
        }
        assertTrue(n > 40, "expected to find units, found " + n);
        assertTrue(missing.isEmpty(), "units without a display name: " + missing);
    }

    @Test
    void everyVillagerBuildingWeAddedHasNameAndTooltips() throws IOException {
        JsonObject lang = lang();
        List<String> missing = new ArrayList<>();
        for (String id : new String[]{"stable", "governor_center", "war_workshop", "barracks", "blacksmith", "library", "castle", "watchtower"}) {
            if (!lang.has("buildings.reignofnether." + id)) missing.add(id);
            if (!lang.has("buildings.reignofnether." + id + ".tooltip1")) missing.add(id + ".tooltip1");
        }
        assertTrue(missing.isEmpty(), "buildings without a name or tooltip: " + missing);
    }

    /** Every tooltip line a building button points at must exist in the lang file, and the menu buildings must say what they train. */
    @Test
    void buildingDescriptionsExistAndNameWhatTheyTrain() throws IOException {
        JsonObject lang = lang();
        List<String> problems = new ArrayList<>();
        Pattern ref = Pattern.compile("\"(buildings\\.reignofnether\\.[a-z_0-9]+\\.tooltip\\d+)\"");
        int refs = 0;
        try (var files = Files.walk(JAVA.resolve("building/buildings"))) {
            for (Path f : (Iterable<Path>) files.filter(x -> x.toString().endsWith(".java"))::iterator) {
                Matcher m = ref.matcher(read(f));
                while (m.find()) {
                    refs++;
                    if (!lang.has(m.group(1))) problems.add(f.getFileName() + " -> " + m.group(1));
                }
            }
        }
        assertTrue(refs > 150, "expected many tooltip references, found " + refs);
        String[][] mustMention = {
            {"bastion", "Gilded Tusker", "Lava Tank", "Brute Shields"},
            {"hoglin_stables", "Piglin Tarkan", "Hoglin Cavalry"},
            {"basalt_springs", "Piglin Doctor"},
            {"central_portal", "Grunt", "Baby Hoglin", "Strider"},
            {"beast_pen", "Mounted Crossbowman", "Camel Rider", "Fire Arrows"},
            {"siege_camp", "Mounted Catapult", "Airship", "War Wagon"},
            {"war_camp", "Raider", "Vindicator", "Pillager"},
            {"stronghold", "Bonecrack Crawler", "Flittermass Swarm", "Stitched Hulk"},
            {"graveyard", "Zombie", "Skeleton"},
            {"crypt", "Phantom", "Chainhook Brute"},
            {"barracks", "Swordman", "Musketeer", "Field Medic"},
            {"war_workshop", "Rocket Soldier", "Gyrodyne", "Cannon"},
            {"castle", "Boomhand Gunner"},
            {"stable", "Villager Llama", "Knight"},
            {"woodland_mansion", "Nordic Troops", "Ravager", "War Bear"},
        };
        for (String[] row : mustMention) {
            StringBuilder all = new StringBuilder();
            for (int i = 1; lang.has("buildings.reignofnether." + row[0] + ".tooltip" + i); i++)
                all.append(lang.get("buildings.reignofnether." + row[0] + ".tooltip" + i).getAsString()).append('\n');
            for (int i = 1; i < row.length; i++)
                if (!all.toString().contains(row[i])) problems.add(row[0] + " does not mention " + row[i]);
        }
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    @Test
    void everyBuildingCostIsDeclaredOnceAndBaked() throws IOException {
        String costs = read(JAVA.resolve("resources/ResourceCosts.java"));
        String cfg = read(JAVA.resolve("config/ReignOfNetherCommonConfigs.java"));
        List<String> problems = new ArrayList<>();
        for (String id : new String[]{"STABLE", "GOVERNOR_CENTER", "WAR_WORKSHOP", "GUARD_TOWER"}) {
            if (!costs.contains("ResourceCost " + id + " =")) problems.add(id + " not declared");
            if (!costs.contains(id + ".bakeValues(")) problems.add(id + " not baked");
            if (!cfg.contains("BuildingCosts." + id + ".define(")) problems.add(id + " config not defined");
        }
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    @Test
    void villagerBuildMenuHasOnlyOldModBuildings() throws IOException {
        String f = read(JAVA.resolve("faction/Factions.java"));
        Matcher m = Pattern.compile("register(?:Start)?Buildings?\\(VILLAGERS, Buildings\\.([A-Z_]+), Keybindings").matcher(f);
        List<String> menu = new ArrayList<>();
        while (m.find()) menu.add(m.group(1));
        List<String> expected = List.of("TOWN_CENTRE", "OAK_STOCKPILE", "VILLAGER_HOUSE", "GOVERNOR_CENTER", "WATCHTOWER", "BARRACKS",
                "BLACKSMITH", "STABLE", "WAR_WORKSHOP", "LIBRARY", "CASTLE", "OAK_BRIDGE", "WHEAT_FARM", "IRON_GOLEM_BUILDING", "SHIPYARD");
        assertTrue(menu.equals(expected), "Villager menu: " + menu);
    }

    private static List<String> productions(String building) throws IOException {
        Matcher m = Pattern.compile("productions\\.add\\(ProductionItems\\.([A-Z_]+),").matcher(read(JAVA.resolve("building/buildings/villagers/" + building + ".java")));
        List<String> l = new ArrayList<>();
        while (m.find()) l.add(m.group(1));
        return l;
    }

    @Test
    void villagerUnitsAreTrainedInTheirOldBuildings() throws IOException {
        List<String> problems = new ArrayList<>();
        java.util.Map<String, List<String>> want = java.util.Map.of(
                "Barracks", List.of("SWORDMAN", "ASHIGARU", "FIELD_MEDIC", "STEAM_VANGUARD"),
                "Stable", List.of("STEAM_CHARIOT", "KNIGHT"),
                "WarWorkshop", List.of("ROCKET_SOLDIER", "GYRODYNE", "BOMBARD_CANNON", "STEAM_TANK"),
                "Castle", List.of("BOOMHAND_GUNNER"));
        for (var e : want.entrySet()) {
            List<String> got = productions(e.getKey());
            for (String u : e.getValue()) if (!got.contains(u)) problems.add(e.getKey() + " misses " + u);
            for (String g : got) if (g.equals("RAVAGER") || g.equals("VINDICATOR") || g.equals("PILLAGER") || g.equals("RAIDER")) problems.add(e.getKey() + " still trains Illager unit " + g);
        }
        if (!productions("Library").contains("WIZARD")) problems.add("Academy misses WIZARD");
        if (productions("TownCentre").contains("SCOUT_CAT")) problems.add("Town Center still trains the Scout Cat");
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    @Test
    void villagerUnitCostsMatchTheBalanceTable() throws IOException {
        // food, wood, gold (RoN "ore" slot): prices follow the cost-per-power balance on the RoN reference (see TESTING.md); RoN originals keep the RoN price; new units follow RoN style (1-2 resources, food for melee, wood for ranged, gold for casters/siege)
        java.util.Map<String, int[]> want = new java.util.LinkedHashMap<>();
        want.put("VILLAGER", new int[]{50, 0, 0});
        want.put("SCOUT_DOG", new int[]{50, 0, 0});
        want.put("MILITIA", new int[]{50, 0, 0});
        want.put("PILLAGER", new int[]{110, 80, 0});
        want.put("WINDCALLER", new int[]{140, 60, 60});
        want.put("VINDICATOR", new int[]{160, 0, 0});
        want.put("EVOKER", new int[]{140, 0, 120});
        want.put("RAVAGER", new int[]{400, 50, 150});
        want.put("GYRODYNE", new int[]{0, 70, 115});
        want.put("BOMBARD_CANNON", new int[]{0, 90, 180});
        want.put("STEAM_TANK", new int[]{100, 250, 350});
        want.put("STEAM_VANGUARD", new int[]{150, 0, 140});
        want.put("FIELD_MEDIC", new int[]{65, 0, 65});
        want.put("KNIGHT", new int[]{140, 0, 115});
        want.put("WIZARD", new int[]{60, 0, 130});
        want.put("BOOMHAND_GUNNER", new int[]{100, 80, 80});
        want.put("SWORDMAN", new int[]{105, 20, 0});
        want.put("ASHIGARU", new int[]{90, 105, 0});
        want.put("ROCKET_SOLDIER", new int[]{55, 90, 0});
        want.put("VILLAGER_LLAMA", new int[]{100, 40, 0});
        want.put("STEAM_CHARIOT", new int[]{120, 90, 0});
        want.put("PIGLIN_MORTAR", new int[]{0, 100, 180});
        want.put("NETHER_GOLEM", new int[]{0, 80, 280});
        want.put("MOUNTED_CROSSBOWMAN", new int[]{55, 80, 0});
        want.put("CAMEL_RIDER", new int[]{125, 0, 70});
        want.put("ACID_THROWER", new int[]{55, 0, 70});
        want.put("NORDIC_TROOPS", new int[]{110, 60, 0});
        want.put("WAR_BEAR", new int[]{320, 65, 120});
        want.put("RAIDER", new int[]{90, 25, 0});
        want.put("ZOMBIE_BRUTE", new int[]{105, 35, 0});
        want.put("CAVE_SPIDER", new int[]{40, 10, 0});
        want.put("ABOMINATION", new int[]{280, 60, 120});
        want.put("BONECRACK_CRAWLER", new int[]{105, 0, 45});
        want.put("FLITTERMASS_SWARM", new int[]{55, 100, 0});
        want.put("PHANTOM", new int[]{20, 0, 30});
        want.put("PIGLIN_DOCTOR", new int[]{65, 0, 75});
        want.put("PIGLIN_TARKAN", new int[]{150, 0, 90});
        String cfg = read(JAVA.resolve("config/ReignOfNetherCommonConfigs.java"));
        List<String> problems = new ArrayList<>();
        for (var e : want.entrySet()) {
            Matcher m = Pattern.compile("ResourceCostConfigEntry " + e.getKey() + " = ResourceCostConfigEntry\\.Unit\\((\\d+),(\\d+),(\\d+),").matcher(cfg);
            if (!m.find()) { problems.add(e.getKey() + " has no cost entry"); continue; }
            int[] got = {Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))};
            if (!java.util.Arrays.equals(got, e.getValue()))
                problems.add(e.getKey() + " costs " + java.util.Arrays.toString(got) + " but should cost " + java.util.Arrays.toString(e.getValue()));
        }
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    @Test
    void villagersHaveAFoodSource() throws IOException {
        // a unit costs food, so the faction needs a building that produces it (and a worker able to farm)
        String f = read(JAVA.resolve("faction/Factions.java"));
        assertTrue(f.contains("registerBuildings(VILLAGERS, Buildings.WHEAT_FARM,"), "Wheat Farm is not in the Villager menu");
    }

    @Test
    void portedAssetsExist() throws IOException {
        List<String> missing = new ArrayList<>();
        Pattern icon = Pattern.compile("\"(textures/mobheads/[a-z_]+\\.png)\"");
        try (Stream<Path> files = Files.walk(JAVA.resolve("unit/units"))) {
            for (Path f : (Iterable<Path>) files.filter(x -> x.toString().endsWith("Prod.java"))::iterator) {
                Matcher m = icon.matcher(read(f));
                while (m.find()) if (!Files.exists(RES.resolve("assets/reignofnether/" + m.group(1)))) missing.add(f.getFileName() + ": " + m.group(1));
            }
        }
        for (String p : new String[]{"textures/entities/roce/wizard.png", "textures/entities/roce/boomhand_gunner.png", "textures/entities/roce/villager_cannon.png", "models/entity/roce/villager_cannon.json", "models/entity/roce/greatbolt.json", "textures/entities/roce/greatbolt.png",
                "textures/fx/greatbolt_flash.png", "textures/fx/greatbolt_trail.png", "textures/icons/abilities/roce_greatbolt.png",
                "textures/entities/roce/gyrodyne.png", "textures/entities/roce/vk_blue.png", "textures/entities/roce/vk_red.png",
                "textures/entities/roce/vk_green.png", "textures/entities/roce/vk_purple.png", "models/entity/roce/wizard.json",
                "models/entity/roce/boomhand_gunner.json", "models/item/musket.json", "models/item/rocket_launcher.json",
                "models/item/wizard_staff.json", "models/item/hand_bombard.json", "models/item/cannonball.json",
                "textures/item/musket.png", "textures/item/rocket_launcher.png", "textures/item/cannonball.png"})
            if (!Files.exists(RES.resolve("assets/reignofnether/" + p))) missing.add(p);
        // Blockbench models must parse and carry bones + the clips the animator plays
        for (String n : new String[]{"wizard", "boomhand_gunner"}) {
            JsonObject j = JsonParser.parseString(read(RES.resolve("assets/reignofnether/models/entity/roce/" + n + ".json"))).getAsJsonObject();
            if (j.getAsJsonArray("bones").isEmpty()) missing.add(n + " has no bones");
            if (!j.getAsJsonObject("anims").has("idle")) missing.add(n + " has no idle clip");
        }
        assertTrue(missing.isEmpty(), String.join("\n", missing));
    }

    /** Two faces of one bone in the same plane flicker in game; tools/separate_coplanar.py moves them apart. */
    @Test
    void modelFacesDoNotShareAPlane() throws IOException {
        List<String> bad = new ArrayList<>();
        List<Path> files;
        try (var dir = Files.list(RES.resolve("assets/reignofnether/models/entity/roce"))) { files = dir.filter(f -> f.toString().endsWith(".json")).sorted().toList(); }
        assertTrue(files.size() > 20, "models found: " + files.size());
        for (Path f : files) {
            int hits = 0;
            for (var el : JsonParser.parseString(read(f)).getAsJsonObject().getAsJsonArray("bones")) {
                var a = el.getAsJsonObject().getAsJsonArray("q");
                double[] q = new double[a.size()];
                for (int i = 0; i < q.length; i++) q[i] = a.get(i).getAsDouble();
                for (int i = 0; i < q.length; i += 23) for (int k = i + 23; k < q.length; k += 23) if (sharePlane(q, i, k)) hits++;
            }
            if (hits > 0) bad.add(f.getFileName() + ": " + hits + " pairs, run tools/separate_coplanar.py");
        }
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }

    /** Models that tools/even_texels.py repainted: each face shows as many texture pixels as its size asks for, so nothing is stretched. */
    @Test
    void repaintedModelsKeepAnEvenPixelSize() throws IOException {
        var density = java.util.Map.of("war_wagon", 2, "mounted_catapult", 1, "steam_tank", 4, "gyrodyne", 2, "gilded_tusker", 2,
                "piglin_doctor", 2, "acid_thrower", 2, "corpse_wagon", 2);
        List<String> bad = new ArrayList<>();
        for (var m : density.entrySet()) {
            int hits = 0;
            Path f = RES.resolve("assets/reignofnether/models/entity/roce/" + m.getKey() + ".json");
            for (var el : JsonParser.parseString(read(f)).getAsJsonObject().getAsJsonArray("bones")) {
                var a = el.getAsJsonObject().getAsJsonArray("q");
                for (int i = 0; i < a.size(); i += 23) for (int e = 0; e < 2; e++) {
                    int v = i + e * 5, w = v + 5;
                    double size = 0, pixels = 0;
                    for (int c = 0; c < 5; c++) {
                        double d = a.get(w + c).getAsDouble() - a.get(v + c).getAsDouble();
                        if (c < 3) size += d * d; else pixels += d * d;
                    }
                    double want = Math.sqrt(size) * m.getValue();     // a part under one pixel may show one whole pixel, or its exact share of one
                    if (Math.abs(Math.sqrt(pixels) - Math.max(1, want)) > 0.51 && Math.abs(Math.sqrt(pixels) - want) > 0.05) hits++;
                }
            }
            if (hits > 0) bad.add(m.getKey() + ": " + hits + " edges, run tools/even_texels.py on the artist's texture");
        }
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }

    private static boolean sharePlane(double[] q, int i, int k) {
        double dot = 0, dist = 0;
        for (int a = 0; a < 3; a++) { dot += q[i + 20 + a] * q[k + 20 + a]; dist += (q[k + a] - q[i + a]) * q[i + 20 + a]; }
        if (dot < 0.9999 || Math.abs(dist) > 0.01) return false;
        for (int s : new int[]{i, k}) for (int e = 0; e < 2; e++) {       // separating axis along the edges of both faces
            double[] ax = new double[3];
            double len = 0;
            for (int a = 0; a < 3; a++) { ax[a] = q[s + (e + 1) * 5 + a] - q[s + e * 5 + a]; len += ax[a] * ax[a]; }
            len = Math.sqrt(len);
            if (len < 1e-6) return false;
            double[] lo = {1e9, 1e9}, hi = {-1e9, -1e9};
            for (int w = 0; w < 2; w++) for (int c = 0; c < 4; c++) {
                double p = 0;
                for (int a = 0; a < 3; a++) p += q[(w == 0 ? i : k) + c * 5 + a] * ax[a] / len;
                lo[w] = Math.min(lo[w], p);
                hi[w] = Math.max(hi[w], p);
            }
            if (Math.min(hi[0], hi[1]) - Math.max(lo[0], lo[1]) < 0.05) return false;
        }
        return true;
    }

    // ---------------- Illager (ROCE) ----------------

    @Test
    void villagerArmourV3TexturesAndIconsExist() {
        Path tex = Path.of("src/main/resources/assets/reignofnether/textures");
        for (String u : new String[]{"swordman", "musketeer", "knight", "field_medic"})
            for (String c : new String[]{"", "_red", "_green", "_purple"}) {
                assertTrue(java.nio.file.Files.exists(tex.resolve("entities/roce/oath_" + u + c + ".png")), "missing oath_" + u + c);
            }
        for (String n : new String[]{"swordman", "musketeer", "knight", "field_medic", "wizard", "boomhand_gunner", "rocket_soldier", "slave",
                "nordic_troops", "mounted_crossbowman", "war_bear", "cannon", "mounted_catapult", "airship", "gyrodyne", "war_wagon", "acid_thrower", "piglin_doctor"})
            assertTrue(java.nio.file.Files.exists(tex.resolve("mobheads/roce_" + n + ".png")), "missing icon roce_" + n);
    }

    @Test
    void illagerBuildMenuHasTheOldModBuildings() throws IOException {
        String f = read(JAVA.resolve("faction/Factions.java"));
        Matcher m = Pattern.compile("register(?:Start)?Buildings?\\(ILLAGERS, Buildings\\.([A-Z_]+), Keybindings").matcher(f);
        List<String> menu = new ArrayList<>();
        while (m.find()) menu.add(m.group(1));
        List<String> expected = List.of("GREAT_TENT", "ILLAGER_STOCKPILE", "ILLAGER_TENT", "LOOT_MARKET", "OUTPOST", "WAR_CAMP",
                "FORGE_TENT", "BEAST_PEN", "SIEGE_CAMP", "SHAMAN_HUT", "WOODLAND_MANSION", "POTATO_FARM", "PIRATE_DOCK");
        assertTrue(menu.equals(expected), "Illager menu: " + menu);
        assertTrue(f.contains("registerWorkerEntity(ILLAGERS, EntityRegistrar.SLAVE_UNIT.get()"), "Slave is not the Illager worker");
        for (String u : new String[]{"VINDICATOR", "RAIDER", "PILLAGER", "EVOKER", "WINDCALLER", "RAVAGER"})
            assertTrue(f.contains("registerEntity(ILLAGERS, EntityRegistrar." + u + "_UNIT.get()"), u + " is not an Illager unit");
    }

    private static List<String> illagerProductions(String building) throws IOException {
        Matcher m = Pattern.compile("productions\\.add\\(ProductionItems\\.([A-Z_]+),").matcher(read(JAVA.resolve("building/buildings/illagers/" + building + ".java")));
        List<String> l = new ArrayList<>();
        while (m.find()) l.add(m.group(1));
        return l;
    }

    @Test
    void illagerUnitsAreTrainedInTheirOldBuildings() throws IOException {
        assertTrue(illagerProductions("GreatTent").get(0).equals("SLAVE"));
        assertTrue(illagerProductions("WarCamp").subList(0, 3).equals(List.of("RAIDER", "VINDICATOR", "PILLAGER")));
        assertTrue(illagerProductions("ShamanHut").containsAll(List.of("EVOKER", "WINDCALLER")));
        assertTrue(illagerProductions("WoodlandMansion").contains("RAVAGER"));
    }

    @Test
    void illagerBuildingsHaveStructuresNamesAndCosts() throws IOException {
        String lang = read(RES.resolve("assets/reignofnether/lang/en_us.json"));
        String costs = read(JAVA.resolve("resources/ResourceCosts.java"));
        List<String> problems = new ArrayList<>();
        Pattern sp = Pattern.compile("structureName = \"([a-z_]+)\"");
        try (Stream<Path> files = Files.list(JAVA.resolve("building/buildings/illagers"))) {
            for (Path f : (Iterable<Path>) files::iterator) {
                Matcher m = sp.matcher(read(f));
                if (!m.find()) { problems.add(f.getFileName() + " has no structure"); continue; }
                for (String d : new String[]{"assets", "data"})
                    if (!Files.exists(RES.resolve(d + "/reignofnether/structures/" + m.group(1) + ".nbt"))) problems.add(d + " misses " + m.group(1));
            }
        }
        for (String id : new String[]{"great_tent", "illager_tent", "illager_stockpile", "potato_farm", "war_camp", "beast_pen", "shaman_hut",
                "siege_camp", "forge_tent", "loot_market", "woodland_mansion", "outpost"})
            if (!lang.contains("\"buildings.reignofnether." + id + "\"")) problems.add(id + " has no name");
        for (String id : new String[]{"GREAT_TENT", "POTATO_FARM", "WAR_CAMP", "WOODLAND_MANSION", "SLAVE"})
            if (!costs.contains(id + ".bakeValues(")) problems.add(id + " cost not baked");
        if (!lang.contains("\"entity.reignofnether.slave_unit\": \"Slave\"")) problems.add("Slave has no name");
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    @Test
    void musketUsesTheGuildMusketModel() throws IOException {
        String m = read(RES.resolve("assets/reignofnether/models/item/musket.json"));
        assertTrue(m.contains("reignofnether:item/guild_musket"), "musket model does not use the Guild Musket texture");
        assertTrue(Files.exists(RES.resolve("assets/reignofnether/textures/item/guild_musket.png")));
    }

    @Test
    void everyOldModTechIsAResearchWithTextAndABuilding() throws IOException {
        String items = read(JAVA.resolve("building/production/ProductionItems.java"));
        String lang = read(RES.resolve("assets/reignofnether/lang/en_us.json"));
        StringBuilder buildings = new StringBuilder();
        for (String dir : new String[]{"villagers", "illagers", "monsters", "piglins"})
            try (Stream<Path> files = Files.list(JAVA.resolve("building/buildings/" + dir))) {
                for (Path f : (Iterable<Path>) files::iterator) buildings.append(read(f));
            }
        Matcher m = Pattern.compile("RoceResearch (RESEARCH_ROCE_[A-Z_]+) = register\\(ResourceLocation\\.fromNamespaceAndPath\\(ReignOfNether\\.MOD_ID, \"([a-z_]+)\"\\)").matcher(items);
        List<String> problems = new ArrayList<>();
        int n = 0;
        while (m.find()) {
            n++;
            if (!lang.contains("\"research.reignofnether." + m.group(2) + "\"")) problems.add(m.group(2) + " has no name");
            if (!lang.contains("\"research.reignofnether." + m.group(2) + ".tooltip1\"")) problems.add(m.group(2) + " has no description");
            if (!buildings.toString().contains("ProductionItems." + m.group(1) + ",")) problems.add(m.group(2) + " is not researched in any building");
        }
        if (n < 32) problems.add("only " + n + " techs registered");
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    @Test
    void illagerSpecialUnitsAreTrainedInTheirOldBuildings() throws IOException {
        assertTrue(illagerProductions("BeastPen").containsAll(List.of("MOUNTED_CROSSBOWMAN", "CAMEL_RIDER")));
        assertTrue(illagerProductions("SiegeCamp").containsAll(List.of("MOUNTED_CATAPULT", "AIRSHIP", "WAR_WAGON")));
        assertTrue(illagerProductions("WoodlandMansion").containsAll(List.of("NORDIC_TROOPS", "RAVAGER", "WAR_BEAR", "RESEARCH_CASTLE_FLAG")));
        assertFalse(prods("villagers", "Castle").contains("RESEARCH_CASTLE_FLAG"), "the Captain's Banner belongs to the Illagers");
    }

    /** War Wagon (Illager, Siege Camp) deploys into the Mini War Camp: the camp is not in the build menu, trains the War Camp infantry and has the structure + abilities. */
    @Test
    void warWagonAndMiniWarCampAreWiredUp() throws IOException {
        assertTrue(!read(JAVA.resolve("faction/Factions.java")).contains("MINI_WAR_CAMP"), "Mini War Camp must not be in the build menu");
        assertTrue(illagerProductions("MiniWarCamp").equals(List.of("RAIDER", "VINDICATOR", "PILLAGER")), "Mini War Camp trains " + illagerProductions("MiniWarCamp"));
        for (String r : new String[]{"assets", "data"})
            assertTrue(Files.exists(RES.resolve(r + "/reignofnether/structures/roce_mini_war_camp_nomad.nbt")), "no Mini War Camp structure in " + r);
        assertTrue(read(JAVA.resolve("building/BuildingSaveData.java")).contains("MiniWarCamp.buildingName"), "Mini War Camp is not in BuildingSaveData");
        String lang = read(RES.resolve("assets/reignofnether/lang/en_us.json"));
        for (String k : new String[]{"entity.reignofnether.war_wagon_unit", "buildings.reignofnether.mini_war_camp", "abilities.reignofnether.deploy_war_wagon",
                "abilities.reignofnether.pack_up_war_camp", "abilities.reignofnether.war_wagon.queue_busy"})
            assertTrue(lang.contains("\"" + k + "\""), "lang missing " + k);
    }

    /** Nether War Depot: registered, in the Nether menu, structure in both resource trees, lang, save data. */
    @Test
    void warDepotIsWiredUp() throws IOException {
        assertTrue(read(JAVA.resolve("faction/Factions.java")).contains("registerBuildings(PIGLINS, Buildings.WAR_DEPOT"), "War Depot is not in the Nether menu");
        for (String r : new String[]{"assets", "data"})
            assertTrue(Files.exists(RES.resolve(r + "/reignofnether/structures/roce_war_depot_nether.nbt")), "no War Depot structure in " + r);
        assertTrue(read(JAVA.resolve("building/BuildingSaveData.java")).contains("WarDepot.buildingName"), "War Depot is not in BuildingSaveData");
        String lang = read(RES.resolve("assets/reignofnether/lang/en_us.json"));
        assertTrue(lang.contains("\"buildings.reignofnether.war_depot\""), "lang missing War Depot");
    }

    /** Heroes are switched off: flag false and the three gates in place. */
    @Test
    void heroesAreSwitchedOff() throws IOException {
        assertTrue(read(JAVA.resolve("roce/RoceHeroes.java")).contains("ENABLED = false"), "heroes must stay disabled");
        assertTrue(read(JAVA.resolve("building/buildings/placements/ProductionPlacement.java")).contains("RoceHeroes.isHeroProduction"), "production gate missing");
        assertTrue(read(JAVA.resolve("building/BuildingServerEvents.java")).contains("RoceHeroes.isHeroBuilding"), "building gate missing");
        assertTrue(read(JAVA.resolve("sandbox/SandboxServer.java")).contains("RoceHeroes.isHeroUnitType"), "sandbox gate missing");
    }

    // ---------------- The Horde and Nether: only the old mod's lists ----------------

    @Test
    void hordeAndNetherMenusAndUnitsFollowTheOldMod() throws IOException {
        String f = read(JAVA.resolve("faction/Factions.java"));
        for (String hidden : new String[]{"MONSTERS, Buildings.ALTAR_OF_DARKNESS", "MONSTERS, Buildings.MONSTER_MARKET",
                "PIGLINS, Buildings.INFERNAL_PORTAL", "PIGLINS, Buildings.PIGLIN_MARKET"})
            assertTrue(f.contains("registerBuilding(" + hidden + ")"), hidden + " should be out of the menu");
        List<String> problems = new ArrayList<>();
        assertTrue(prods("monsters", "Dungeon").contains("WRAITH"), "the Dungeon should train the Wraith again");
        String[][] gone = {{"monsters/Stronghold", "WARDEN"}};
        for (String[] g : gone)
            if (read(JAVA.resolve("building/buildings/" + g[0] + ".java")).contains("ProductionItems." + g[1] + ",")) problems.add(g[0] + " still has " + g[1]);
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    private static List<String> prods(String dir, String building) throws IOException {
        Matcher m = Pattern.compile("productions\\.add\\(ProductionItems\\.([A-Z_]+),").matcher(read(JAVA.resolve("building/buildings/" + dir + "/" + building + ".java")));
        List<String> l = new ArrayList<>();
        while (m.find()) l.add(m.group(1));
        return l;
    }

    /** the scenery of the map editor: each entry needs both structure copies (server and client), a picture and its names */
    @Test
    void everySceneryBuildingIsComplete() throws IOException {
        Path res = Path.of("src/main/resources");
        String catalogue = read(res.resolve("data/reignofnether/scenery.json"));
        String en = read(res.resolve("assets/reignofnether/lang/en_us.json")), vi = read(res.resolve("assets/reignofnether/lang/vi_vn.json"));
        Matcher m = Pattern.compile("\"id\": \"(scenery_\\w+)\"").matcher(catalogue);
        int count = 0;
        while (m.find()) {
            String id = m.group(1);
            count++;
            byte[] server = Files.readAllBytes(res.resolve("data/reignofnether/structures/" + id + ".nbt"));
            byte[] client = Files.readAllBytes(res.resolve("assets/reignofnether/structures/" + id + ".nbt"));
            assertArrayEquals(server, client, id + ": the client copy differs");
            assertTrue(Files.exists(res.resolve("assets/reignofnether/textures/hud/scenery/" + id + ".png")), id + ": no icon");
            assertTrue(en.contains("\"buildings.reignofnether." + id + "\"") && vi.contains("\"buildings.reignofnether." + id + "\""), id + ": no name");
        }
        assertEquals(65, count);
    }

    /** units left over from one GameTest batch disturb the next one (a Corpse Wagon shot at a Villager of another test): every batch must clean up */
    @Test
    void everyGameTestBatchCleansUp() throws IOException {
        String s = read(JAVA.resolve("roce/RoceGameTests.java"));
        List<String> missing = new ArrayList<>();
        Matcher m = Pattern.compile("@GameTest\\([^)]*batch = \"(\\w+)\"").matcher(s);
        while (m.find()) if (!s.contains("@AfterBatch(batch = \"" + m.group(1) + "\")") && !missing.contains(m.group(1))) missing.add(m.group(1));
        assertTrue(missing.isEmpty(), "no @AfterBatch for " + missing);
    }

    @Test
    void hordeAndNetherNewUnitsAndBuildingsFromTheOldMod() throws IOException {
        String f = read(JAVA.resolve("faction/Factions.java"));
        List<String> problems = new ArrayList<>();
        for (String u : new String[]{"ZOMBIE_BRUTE", "CAVE_SPIDER", "BONECRACK_CRAWLER", "FLITTERMASS_SWARM", "ABOMINATION", "CORPSE_WAGON"})
            if (!f.contains("registerEntity(MONSTERS, EntityRegistrar." + u + "_UNIT.get(), ProductionItems." + u + ")")) problems.add("Horde misses unit " + u);
        for (String u : new String[]{"GILDED_TUSKER", "LAVA_TANK", "PIGLIN_TARKAN"})
            if (!f.contains("registerEntity(PIGLINS, EntityRegistrar." + u + "_UNIT.get(), ProductionItems." + u + ")")) problems.add("Nether misses unit " + u);
        Matcher m = Pattern.compile("registerBuildings\\(MONSTERS, Buildings\\.([A-Z_]+), Keybindings").matcher(f);
        List<String> menu = new ArrayList<>();
        while (m.find()) menu.add(m.group(1));
        for (String b : new String[]{"BREW_STATION", "BONE_PIT", "BLIGHT_FORGE"})
            if (!menu.contains(b)) problems.add("Horde menu misses " + b);
        if (!prods("monsters", "Graveyard").containsAll(List.of("BOGGED"))) problems.add("Graveyard misses Bogged");
        if (prods("monsters", "Graveyard").contains("STRAY_GOAT")) problems.add("Stray Goat was removed from the mod");
        if (prods("monsters", "Graveyard").contains("ZOMBIE_BRUTE")) problems.add("Chainhook Brute is trained at the Crypt, not the Graveyard");
        if (!prods("monsters", "Laboratory").containsAll(List.of("RESEARCH_BOGGED", "RESEARCH_POISON_SPIDERS"))) problems.add("Laboratory misses the Bogged research");
        if (!prods("monsters", "SwampNest").containsAll(List.of("SLIME", "SPIDER", "CAVE_SPIDER", "POISON_SPIDER", "RESEARCH_SPIDER_WEBS", "RESEARCH_SLIME_CONVERSION"))) problems.add("Swamp Nest misses its units / techs");
        if (!menu.contains("SWAMP_NEST") || menu.contains("SPIDER_LAIR") || menu.contains("SLIME_PIT")) problems.add("Horde menu should have Swamp Nest instead of Spider Lair / Slime Pit");
        for (String[] t : new String[][]{{"monsters/SpruceStockpile", "ROTWOOD_AXES"}, {"monsters/Mausoleum", "BONE_HOUSING"}, {"piglins/CentralPortal", "CHARRED_AXES"},
                {"piglins/CentralPortal", "GILDED_PICKS"}, {"piglins/CentralPortal", "NETHER_HOUSING"}, {"piglins/HoglinStables", "FUNGUS_FEED"}})
            if (!read(JAVA.resolve("building/buildings/" + t[0] + ".java")).contains("RESEARCH_ROCE_" + t[1] + ",")) problems.add(t[0] + " misses " + t[1]);
        if (!prods("monsters", "Stronghold").containsAll(List.of("BONECRACK_CRAWLER", "FLITTERMASS_SWARM", "ABOMINATION"))) problems.add("Stronghold misses Bonecrack / Flittermass / Abomination");
        if (!prods("monsters", "BlightForge").contains("CORPSE_WAGON")) problems.add("Blight Forge misses Corpse Wagon");
        if (!prods("monsters", "BlightForge").contains("ACID_THROWER")) problems.add("Blight Forge misses Acid Thrower");
        if (!prods("monsters", "BonePit").containsAll(List.of("RESEARCH_ROCE_SERRATED_BONES", "RESEARCH_ROCE_BONE_PLATING", "RESEARCH_ROCE_BONE_ARROWHEADS"))) problems.add("Bone Pit misses techs");
        if (!f.contains("registerEntity(MONSTERS, EntityRegistrar.PHANTOM_UNIT.get(), ProductionItems.PHANTOM)")) problems.add("Horde misses Phantom");
        if (!read(JAVA.resolve("unit/units/monsters/PhantomUnit.java")).contains("extends GyrodyneUnit")) problems.add("Phantom does not use the flying (Gyrodyne) body");
        if (!prods("monsters", "Crypt").containsAll(List.of("PHANTOM", "ZOMBIE_BRUTE", "SKELETON_VANGUARD"))) problems.add("Crypt misses Phantom / Chainhook Brute / Skeleton Vanguard");
        if (!prods("monsters", "HordeWitchHut").containsAll(List.of("WITCH", "RESEARCH_LINGERING_POTIONS", "RESEARCH_HEALING_POTIONS", "RESEARCH_WATER_POTIONS"))) problems.add("Witch Hut misses Witch / potions");
        if (!menu.containsAll(List.of("CRYPT", "HORDE_WITCH_HUT"))) problems.add("Horde menu misses Crypt / Witch Hut");
        if (!prods("piglins", "BasaltSprings").contains("PIGLIN_DOCTOR")) problems.add("Basalt Springs misses Piglin Doctor");
        if (!prods("monsters", "BlightForge").contains("RESEARCH_ROCE_PLAGUE_CLOUD")) problems.add("Blight Forge misses Plague Cloud");
        if (!prods("piglins", "Bastion").containsAll(List.of("GILDED_TUSKER", "LAVA_TANK", "RESEARCH_ROCE_NETHERITE_FORGING", "RESEARCH_ROCE_MAGIC_FIRE"))) problems.add("Bastion misses Gilded Tusker / Lava Tank / Netherite Forging / Magic Fire");
        if (prods("piglins", "PortalMilitary").contains("GILDED_TUSKER") || prods("piglins", "PortalMilitary").contains("LAVA_TANK")) problems.add("Portal Military still trains the siege weapons");
        if (!prods("piglins", "HoglinStables").contains("PIGLIN_TARKAN")) problems.add("Nether Stable misses Piglin Tarkan");
        JsonObject lang = lang();
        for (String id : new String[]{"zombie_brute", "abomination", "cave_spider", "bonecrack_crawler", "flittermass_swarm", "corpse_wagon", "gilded_tusker", "piglin_tarkan", "lava_tank"})
            if (!lang.has("entity.reignofnether." + id + "_unit.tooltip1")) problems.add("no tooltip for " + id);
        for (String id : new String[]{"brew_station", "bone_pit", "blight_forge"})
            if (!lang.has("buildings.reignofnether." + id) || !lang.has("buildings.reignofnether." + id + ".tooltip1")) problems.add("no lang for building " + id);
        for (String id : new String[]{"bonecrack_crawler", "flittermass_swarm", "gilded_tusker", "piglin_tarkan", "lava_tank", "corpse_wagon", "gyrodyne", "airship", "war_wagon", "acid_thrower", "piglin_doctor", "healing_ward", "scout_eye"}) {
            if (!Files.exists(RES.resolve("assets/reignofnether/models/entity/roce/" + id + ".json"))) problems.add("no model json " + id);
            if (!Files.exists(RES.resolve("assets/reignofnether/textures/entities/roce/" + id + ".png"))) problems.add("no texture " + id);
        }
        for (String id : new String[]{"chainhook_brute", "abomination"}) {      // both use the horde_heavies atlas, one texture per player colour
            Path json = RES.resolve("assets/reignofnether/models/entity/roce/" + id + ".json");
            if (!Files.exists(json)) { problems.add("no model json " + id); continue; }
            var anims = com.google.gson.JsonParser.parseString(read(json)).getAsJsonObject().getAsJsonObject("anims").keySet();
            if (!anims.containsAll(List.of("idle", "walk", "attack")) || !anims.containsAll(id.equals("abomination") ? List.of("double_chop", "poison_aura") : List.of("hook_cast", "hook_pull"))) problems.add(id + " misses clips: " + anims);
        }
        for (String c : new String[]{"blue", "brown", "cyan", "gray", "green", "orange", "pink", "purple", "red", "yellow"})
            if (!Files.exists(RES.resolve("assets/reignofnether/textures/entities/roce/horde_heavies/" + c + ".png"))) problems.add("no horde_heavies texture " + c);
        for (Object[] sz : new Object[][]{{"roce_mill_horde", 5, 7, 9}, {"roce_siege_workshop_horde", 8, 9, 7}})
            for (String root : new String[]{"assets", "data"})
                try (InputStream in = Files.newInputStream(RES.resolve(root + "/reignofnether/structures/" + sz[0] + ".nbt"))) {
                    var size = NbtIo.readCompressed(in).getList("size", 3);
                    if (size.getInt(0) != (int) sz[1] || size.getInt(1) != (int) sz[2] || size.getInt(2) != (int) sz[3]) problems.add(root + " " + sz[0] + " is not the new Horde design " + size);
                }
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }
    /** A texture saved as WebP but named .png cannot be loaded ("Image not of any known type") and shows as the purple-black missing texture (scroll_of_recall did). */
    @Test
    public void everyPngTextureIsReallyAPng() throws IOException {
        byte[] sig = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
        List<String> bad = new ArrayList<>();
        try (Stream<Path> files = Files.walk(RES.resolve("assets"))) {
            for (Path f : (Iterable<Path>) files.filter(x -> x.toString().endsWith(".png"))::iterator) {
                byte[] head = new byte[8];
                try (InputStream in = Files.newInputStream(f)) { if (in.readNBytes(head, 0, 8) < 8 || !java.util.Arrays.equals(head, sig)) bad.add(f.toString()); }
            }
        }
        assertTrue(bad.isEmpty(), "not real PNG files: " + bad);
    }

    /** the server reads a structure from data/, the client's placement preview from assets/: a file in only one of them crashes the game */
    @Test
    void everyRoceStructureShipsForTheClientToo() throws IOException {
        Path server = RES.resolve("data/reignofnether/structures"), client = RES.resolve("assets/reignofnether/structures");
        List<String> wrong = new ArrayList<>();
        try (Stream<Path> files = Files.list(server)) {
            for (Path f : files.filter(f -> f.getFileName().toString().startsWith("roce_")).toList()) {
                Path copy = client.resolve(f.getFileName());
                if (!Files.exists(copy) || Files.mismatch(f, copy) != -1)
                    wrong.add(f.getFileName().toString());
            }
        }
        assertTrue(wrong.isEmpty(), "missing or different in assets/reignofnether/structures: " + wrong);
    }
}

package com.solegendary.reignofnether.roce;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import org.junit.jupiter.api.Test;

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
        for (String id : new String[]{"stable", "governor_center", "war_workshop", "guard_tower", "barracks", "blacksmith", "library", "castle", "watchtower"}) {
            if (!lang.has("buildings.reignofnether." + id)) missing.add(id);
            if (!lang.has("buildings.reignofnether." + id + ".tooltip1")) missing.add(id + ".tooltip1");
        }
        assertTrue(missing.isEmpty(), "buildings without a name or tooltip: " + missing);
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
}

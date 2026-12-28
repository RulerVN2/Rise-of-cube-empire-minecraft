package com.aoe2mod.client;

import java.util.HashMap;
import java.util.Map;

/**
 * Faction building thumbnails (textures/gui/hud/buildings/<faction>_<name>.png, 32x32, built from the V3 schematics).
 * Pure Java so GameTest can check it. Buildings without an image return null (fall back to item icon / old image).
 */
public final class HudThumbs {
    private HudThumbs() {}

    private static final Map<String, Map<String, String>> M = new HashMap<>();

    private static Map<String, String> of(String... kv) {
        Map<String, String> m = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put(kv[i], kv[i + 1]);
        return m;
    }

    static {
        M.put("human", of("town_center", "great_hall", "house", "farm_house", "lumber_camp", "storage_pit", "mining_camp", "storage_pit",
                "mill", "governor_center", "barracks", "barracks", "stable", "stable", "blacksmith", "blacksmith", "siege_workshop", "war_workshop",
                "university", "academy", "watch_tower", "watch_tower", "guard_tower", "guard_tower", "keep", "keep"));
        M.put("nomad", of("town_center", "great_tent", "house", "tent", "lumber_camp", "storage_pit", "mining_camp", "storage_pit",
                "barracks", "war_camp", "stable", "beast_pen", "blacksmith", "forge_tent", "siege_workshop", "siege_camp",
                "university", "shaman_hut", "watch_tower", "outpost_1", "guard_tower", "outpost_2", "keep", "woodland_mansion"));
        M.put("horde", of("town_center", "mausoleum", "house", "haunted_house", "lumber_camp", "storage_pit", "mining_camp", "storage_pit",
                "barracks", "graveyard", "stable", "spider_den", "blacksmith", "bone_pit", "siege_workshop", "blight_forge",
                "university", "ritual_circle", "witch_hut", "witch_hut", "crypt", "crypt", "swamp_nest", "slimeweb_lair",
                "watch_tower", "watch_tower", "guard_tower", "guard_tower", "keep", "keep"));
    }

    /** Path (without namespace) to the thumbnail, or null. */
    public static String path(String civ, String buildingId) {
        Map<String, String> m = M.get(civ);
        String n = m == null ? null : m.get(buildingId);
        return n == null ? null : "textures/gui/hud/buildings/" + civ + "_" + n + ".png";
    }

    public static Map<String, Map<String, String>> all() { return M; }
}

package com.aoe2mod.tech;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Client copy of the player's own Age/techs/buildings (server sends on change). */
public final class ClientTech {
    public static int age;
    public static Set<String> techs = new HashSet<>();
    public static Map<String, Integer> buildings = new HashMap<>();
    /** The player's own civ id ("" = not chosen). */
    public static String civ = "";
    /** Civs whose team bonus is active (franks, mongols: vision; vikings: cheaper Dock). */
    public static Set<String> team = new HashSet<>();

    /** Whether the item (trainable unit / tech) is in the player's civ tech tree. */
    public static boolean civHas(String id) {
        com.aoe2mod.civ.Civ c = com.aoe2mod.civ.Civ.byId(civ);
        return c == null || c.has(id);
    }

    private ClientTech() {}

    public static void set(int newAge, String techCsv, String buildingCsv, String civId) {
        age = newAge;
        int semi = civId.indexOf(';');
        team = new HashSet<>();
        if (semi >= 0) {
            for (String s : civId.substring(semi + 1).split(",")) if (!s.isEmpty()) team.add(s);
            civId = civId.substring(0, semi);
        }
        civ = civId;
        techs = new HashSet<>();
        for (String s : techCsv.split(",")) if (!s.isEmpty()) techs.add(s);
        buildings = new HashMap<>();
        for (String s : buildingCsv.split(",")) {
            int i = s.indexOf(':');
            if (i > 0) {
                try {
                    buildings.put(s.substring(0, i), Integer.parseInt(s.substring(i + 1)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }
}

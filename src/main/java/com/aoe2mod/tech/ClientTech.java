package com.aoe2mod.tech;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Bản sao phía client của Age/công nghệ/công trình của chính người chơi (server gửi khi đổi). */
public final class ClientTech {
    public static int age;
    public static Set<String> techs = new HashSet<>();
    public static Map<String, Integer> buildings = new HashMap<>();
    /** Id civ của chính người chơi ("" = chưa chọn). */
    public static String civ = "";
    /** Civ có bonus đồng đội đang hưởng (franks, mongols: tầm nhìn; vikings: Dock rẻ hơn). */
    public static Set<String> team = new HashSet<>();

    /** Mục (đơn vị huấn luyện / công nghệ) có nằm trong cây công nghệ civ của người chơi không. */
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

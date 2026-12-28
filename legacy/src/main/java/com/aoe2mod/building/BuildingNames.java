package com.aoe2mod.building;

import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** v548: building names by faction (Human / Nomad / The Horde), like UnitNames for units. Lang key: building.aoe2.<id>.<civ>; buildings not renamed per faction use item.aoe2.<id>. */
public final class BuildingNames {
    private BuildingNames() {}

    private static final Set<String> BY_CIV = Set.of("town_center", "house", "lumber_camp", "mining_camp", "mill", "barracks", "stable", "university",
            "siege_workshop", "blacksmith", "watch_tower", "guard_tower", "keep");

    private static boolean faction(String civ) { return "human".equals(civ) || "nomad".equals(civ) || "horde".equals(civ); }

    public static MutableComponent of(String id, String civ) {
        return Component.translatable(BY_CIV.contains(id) && (faction(civ) || "nether".equals(civ) && id.equals("town_center")) ? "building.aoe2." + id + "." + civ : "item.aoe2." + id);
    }

    /** Title of a building core's training / research panel (e.g. "mill_core"). */
    public static MutableComponent title(String coreId, String civ) {
        String id = coreId.replace("_core", "");
        return Component.translatable(BY_CIV.contains(id) && (faction(civ) || "nether".equals(civ) && id.equals("town_center")) ? "gui.aoe2.train.title." + coreId + "." + civ : "gui.aoe2.train.title." + coreId);
    }
}

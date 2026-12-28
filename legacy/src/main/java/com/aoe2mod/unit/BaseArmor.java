package com.aoe2mod.unit;

import java.util.Map;

/**
 * Each unit's base armour: {melee, pierce}. Numbers from memory, UNVERIFIED; units not in the table
 * keep their old equipment armour for both. Equipment armour (Minecraft) is now only visual: AoeUnitEntity offsets so the total matches this.
 * v828: removed 83 lines of old AoE2 units no longer in the mod (only units in UnitType remain).
 */
public final class BaseArmor {
    private static final Map<String, int[]> TABLE = Map.ofEntries(
            Map.entry("swordman", new int[]{0, 1}), Map.entry("axeman", new int[]{0, 1}), Map.entry("field_medic", new int[]{0, 0}), Map.entry("evoker", new int[]{0, 0}),
            Map.entry("militia", new int[]{0, 1}), Map.entry("pillager", new int[]{0, 0}),
            Map.entry("rocket_soldier", new int[]{1, 0}), Map.entry("ashigaru", new int[]{1, 0}),
            Map.entry("mounted_crossbowman", new int[]{0, 0}), Map.entry("knight", new int[]{2, 2}),
            Map.entry("camel_rider", new int[]{0, 0}), Map.entry("raider", new int[]{0, 0}));

    private BaseArmor() {}

    /** {melee, pierce} of the unit, or null if not in the table. */
    public static int[] of(String unitId) { return TABLE.get(unitId); }
}

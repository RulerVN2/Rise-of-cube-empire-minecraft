package com.aoe2mod.unit;

import java.util.Map;

/**
 * Armour against counter (bonus) damage, v409. In AoE2 the bonus is reduced by its own armour (e.g. Cataphract against spears).
 * Value = share of the bonus removed (0 = none, 1 = immune to bonus). A share since the mod's bonus is a multiplier, not AoE2 points.
 * Numbers from memory, UNVERIFIED. Sources: "spear" (Spearman/Pikeman/Halberdier), "camel", "other".
 */
public final class BonusArmor {
    private static final Map<String, Map<String, Float>> TABLE = Map.of();   // v828: Cataphract (AoE2) removed; table left empty until a mod unit needs anti counter

    private BonusArmor() {}

    /** Share of the bonus reduced when unit {@code unitId} is hit by source {@code cls}. */
    public static float resist(String unitId, String cls) {
        Map<String, Float> m = TABLE.get(unitId);
        return m == null ? 0.0F : m.getOrDefault(cls, 0.0F);
    }
}

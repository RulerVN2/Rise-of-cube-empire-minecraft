package com.aoe2weapons.item;

/** Ranged weapons make arrows fire harder (handled in CombatEvents). */
public interface RangedBoost {
    double getArrowDamageMultiplier();
}

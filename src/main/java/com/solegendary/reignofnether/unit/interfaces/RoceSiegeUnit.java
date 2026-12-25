package com.solegendary.reignofnether.unit.interfaces;

/** ROCE: a unit whose explosive shots hurt buildings (handled in BuildingServerEvents.onExplosion). */
public interface RoceSiegeUnit {
    /** damage dealt to a building by one explosion of this unit's shot */
    float getBuildingDamage();

    /** a radius-2 blast that touches an unarmoured unit takes about this much from it; the units below state their damage as a share of it */
    float FULL_BLAST = 18f;

    /** share of the blast that units take (UnitServerEvents.onEntityDamaged); buildings are not affected */
    default float getBlastUnitMult() { return 1f; }
}

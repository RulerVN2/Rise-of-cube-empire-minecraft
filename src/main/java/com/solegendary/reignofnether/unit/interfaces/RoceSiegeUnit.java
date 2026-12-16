package com.solegendary.reignofnether.unit.interfaces;

/** ROCE: a unit whose explosive shots hurt buildings (handled in BuildingServerEvents.onExplosion). */
public interface RoceSiegeUnit {
    /** damage dealt to a building by one explosion of this unit's shot */
    float getBuildingDamage();
}

package com.aoe2mod.tech;

import com.aoe2mod.economy.AreaKind;

/**
 * A building-researched tech: Age up (toAge > 0, at the Town Center) or unit upgrade (from -> to).
 * minAge: minimum player Age to research. requires: prerequisite tech (or null).
 */
public record Tech(String id, AreaKind building, int minAge, int food, int wood, int gold, int stone, int ticks,
                   String requires, String from, String to, int toAge) {
    /** v538: no more provisions: the old food price is added into wood. */
    public Tech {
        wood += food + stone;   // v548: no more stone
        food = 0;
        stone = 0;
        minAge = 0;             // v791: Age system removed: no tech requires an Age
    }

    public boolean isAge() { return toAge > 0; }

    /** Unit upgrades (from -> to), unlike the Blacksmith's stat techs. */
    public boolean isUpgrade() { return toAge == 0 && from != null; }

    /** Blacksmith techs: add stats to soldiers (see SmithBonuses). */
    public boolean isSmith() { return toAge == 0 && from == null; }
}

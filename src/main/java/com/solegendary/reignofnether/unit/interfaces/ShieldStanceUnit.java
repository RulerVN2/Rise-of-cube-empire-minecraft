package com.solegendary.reignofnether.unit.interfaces;

/** A unit with the Shield Stance toggle ({@link com.solegendary.reignofnether.ability.abilities.ToggleShield}): Brute (Nether) and Steam Vanguard (Villager). */
public interface ShieldStanceUnit {
    boolean isHoldingUpShield();
    void toggleShield();
    /** false hides the button (the Brute needs its shield research) */
    boolean canUseShieldStance();
}

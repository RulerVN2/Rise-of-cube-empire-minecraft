package com.aoe2mod.diplomacy;

/** A player's stance toward another (like AoE2): ally / neutral / enemy. */
public enum Stance {
    ALLY("ally"), NEUTRAL("neutral"), ENEMY("enemy");

    public final String key;

    Stance(String key) { this.key = key; }

    public static Stance byOrdinal(int i) { return i >= 0 && i < values().length ? values()[i] : NEUTRAL; }
}

package com.aoe2mod.diplomacy;

/** Thái độ của một người chơi với người chơi khác (như AoE2): đồng minh / trung lập / kẻ thù. */
public enum Stance {
    ALLY("ally"), NEUTRAL("neutral"), ENEMY("enemy");

    public final String key;

    Stance(String key) { this.key = key; }

    public static Stance byOrdinal(int i) { return i >= 0 && i < values().length ? values()[i] : NEUTRAL; }
}

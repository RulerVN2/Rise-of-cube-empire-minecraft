package com.aoe2mod.play;

/**
 * The only play style left: RTS = strategy (soldiers trained at buildings with resources, controlled in command mode, G key).
 * v507: removed Adventure mode (summon cards + eggs). The enum keeps one value so old code still compares and old world data still reads.
 */
public enum PlayStyle {
    RTS("rts");

    public final String key;

    PlayStyle(String key) { this.key = key; }

    public static PlayStyle byOrdinal(int i) {
        PlayStyle[] v = values();
        return v[Math.floorMod(i, v.length)];
    }

    /** The value the client knows (server sends on join and every change). */
    public static PlayStyle client = RTS;
}

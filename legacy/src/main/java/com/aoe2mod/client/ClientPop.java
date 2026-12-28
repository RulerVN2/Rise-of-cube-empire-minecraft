package com.aoe2mod.client;

/** The player's own population (server sends on change): current / limit, and whether the mechanic applies. */
public final class ClientPop {
    public static int count, cap;
    public static boolean enabled;

    private ClientPop() {}

    public static void set(int c, int cp, boolean en) { count = c; cap = cp; enabled = en; }

    public static boolean full() { return enabled && count >= cap; }
}

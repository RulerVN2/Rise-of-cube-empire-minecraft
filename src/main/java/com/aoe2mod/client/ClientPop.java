package com.aoe2mod.client;

/** Dân số của chính người chơi (server gửi mỗi khi đổi): số đang có / giới hạn, và cơ chế có đang áp dụng không. */
public final class ClientPop {
    public static int count, cap;
    public static boolean enabled;

    private ClientPop() {}

    public static void set(int c, int cp, boolean en) { count = c; cap = cp; enabled = en; }

    public static boolean full() { return enabled && count >= cap; }
}

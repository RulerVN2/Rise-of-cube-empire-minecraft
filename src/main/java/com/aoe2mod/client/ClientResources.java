package com.aoe2mod.client;

/** Bản sao số dư tài nguyên ở phía client (server gửi mỗi khi thay đổi). Thứ tự: food, wood, gold, stone. */
public final class ClientResources {
    private static final int[] VALUES = new int[4];

    private ClientResources() {}

    public static void set(int[] values) { System.arraycopy(values, 0, VALUES, 0, VALUES.length); }

    public static int get(int index) { return VALUES[index]; }
}

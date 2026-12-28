package com.aoe2mod.client;

/** The player's own market prices (server sends on change): base food/wood/stone, trade fee %, tribute fee %. */
public final class ClientMarket {
    public static int food = 100, wood = 100, stone = 100, tradeFee = 30, tributeFee = 30;
    private ClientMarket() {}

    public static void set(int f, int w, int s, int tf, int tr) { food = f; wood = w; stone = s; tradeFee = tf; tributeFee = tr; }

    public static int base(int resIndex) { return resIndex == 0 ? food : resIndex == 1 ? wood : stone; }
}

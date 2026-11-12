package com.aoe2mod.client;

/** Giá chợ của chính người chơi (server gửi khi đổi): base food/wood/stone, phí mua bán %, phí tribute %. */
public final class ClientMarket {
    public static int food = 100, wood = 100, stone = 100, tradeFee = 30, tributeFee = 30;
    private ClientMarket() {}

    public static void set(int f, int w, int s, int tf, int tr) { food = f; wood = w; stone = s; tradeFee = tf; tributeFee = tr; }

    public static int base(int resIndex) { return resIndex == 0 ? food : resIndex == 1 ? wood : stone; }
}

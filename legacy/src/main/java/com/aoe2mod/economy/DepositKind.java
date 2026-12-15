package com.aoe2mod.economy;

/**
 * Bãi tài nguyên trên mặt đất. Mỗi khối có trữ lượng (max); mỗi lần khai thác lấy `chunk`;
 * khi còn dưới `chunk` thì chuyển sang trạng thái cạn (rubble) và tự hồi dần mỗi `regenTicks` tick được 1 đơn vị.
 */
public enum DepositKind {
    //             id               loại tài nguyên     trữ lượng  mỗi lần  hồi 1 đơn vị sau (tick)
    GOLD("gold_deposit", ResourceType.GOLD, 10000, 15, 20),
    STONE("stone_deposit", ResourceType.STONE, 350, 8, 40),
    BERRIES("berry_bush", ResourceType.FOOD, 200, 5, 100),
    FISH("fish_shoal", ResourceType.FOOD, 300, 8, 80);

    public final String id;
    public final ResourceType type;
    public final int max;
    public final int chunk;
    public final int regenTicks;

    DepositKind(String id, ResourceType type, int max, int chunk, int regenTicks) {
        this.id = id;
        this.type = type;
        this.max = max;
        this.chunk = chunk;
        this.regenTicks = regenTicks;
    }
}

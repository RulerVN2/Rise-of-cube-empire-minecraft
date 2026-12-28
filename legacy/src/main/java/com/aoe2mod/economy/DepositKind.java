package com.aoe2mod.economy;

/**
 * Resource deposit on the ground. Each block has a reserve (max); each harvest takes a `chunk`;
 * below `chunk` it turns depleted (rubble) and slowly regenerates 1 unit every `regenTicks` ticks.
 */
public enum DepositKind {
    //             id               resource type     reserve  per take  1 unit regenerates after (ticks)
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

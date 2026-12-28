package com.aoe2mod.game.ai;

/**
 * AI player parameters by difficulty. No AI cheats resources / vision: they differ in decision speed,
 * population, age-up timing, military building count, attack size and pace, research level. Hand-set numbers, NOT balanced through real play.
 */
public record AiLevel(String key, int thinkTicks, int villagers, int maxArmy, int firstAttackSec, int attackSize, int attackGrow,
                      int age1Villagers, int age2Villagers, int age1MinSec, int age2MinSec, int barracks, boolean researchMilitary,
                      int researchGapSec, int houseMargin, int buildersPerSite, double defendRadius, int maxSiege) {

    public static final AiLevel EASY = new AiLevel("easy", 60, 14, 14, 900, 6, 2,
            12, 16, 480, 1200, 1, false, 90, 4, 1, 28.0D, 0);
    public static final AiLevel NORMAL = new AiLevel("normal", 30, 24, 32, 600, 10, 3,
            16, 22, 0, 0, 2, true, 30, 7, 2, 40.0D, 2);
    public static final AiLevel HARD = new AiLevel("hard", 15, 34, 60, 420, 14, 5,
            18, 24, 0, 0, 3, true, 10, 10, 3, 52.0D, 4);

    public static AiLevel of(int level) {
        return level <= AiPlayers.EASY ? EASY : level >= AiPlayers.HARD ? HARD : NORMAL;
    }
}

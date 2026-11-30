package com.aoe2mod.game.ai;

/**
 * Thông số theo độ khó của người chơi máy. Không AI nào gian lận tài nguyên / tầm nhìn: khác nhau ở tốc độ ra quyết định,
 * số dân, thời điểm lên đời, số nhà quân sự, quy mô và nhịp tấn công, mức nghiên cứu. Số đặt tay, CHƯA cân bằng qua chơi thật.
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

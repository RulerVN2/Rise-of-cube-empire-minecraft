package com.aoe2mod.tech;

import net.minecraft.server.MinecraftServer;

import java.util.UUID;

/**
 * Công nghệ Monastery ảnh hưởng đến Monk (số liệu AoE2 thu nhỏ cho Minecraft; chưa kiểm thử trong game).
 * Fervor +15% tốc độ, Sanctity +máu, Block Printing +tầm, Illumination hồi "đức tin" nhanh hơn,
 * Theocracy: nhiều Monk cùng cải đạo chỉ một người phải nghỉ, Devotion/Faith kháng cải đạo,
 * Atonement: cải đạo được Monk, Heresy: đơn vị bị cải đạo chết thay vì đổi phe.
 * Redemption (cải đạo công trình/máy bắn đá) và Herbal Medicine (hồi máu trong công trình) CHƯA có hiệu ứng vì mod chưa có
 * máy bắn đá / đồn trú.
 */
public final class MonkTech {
    private MonkTech() {}

    public static final double SPEED_FERVOR = 0.15D;
    public static final double HP_SANCTITY = 8.0D;
    public static final double RANGE_BLOCK_PRINTING = 3.0D;
    public static final double HEAL_RANGE = 7.0D;
    public static final double CONVERT_RANGE = 9.0D;
    public static final int CHANT_TICKS = 70;
    public static final int RECHARGE_TICKS = 600;
    public static final double BASE_CHANCE = 0.9D;

    public static boolean has(MinecraftServer server, UUID owner, String tech) {
        return owner != null && PlayerTechData.get(server).has(owner, tech);
    }

    /** Xác suất bị cải đạo giảm bao nhiêu nhờ Devotion / Faith của chủ đơn vị bị nhắm. */
    public static double resistance(MinecraftServer server, UUID targetOwner) {
        double r = 0;
        if (has(server, targetOwner, "devotion")) r += 0.1D;
        if (has(server, targetOwner, "faith")) r += 0.3D;
        return r;
    }

    public static int rechargeTicks(MinecraftServer server, UUID owner) {
        return has(server, owner, "illumination") ? (int) (RECHARGE_TICKS * 0.6D) : RECHARGE_TICKS;
    }
}

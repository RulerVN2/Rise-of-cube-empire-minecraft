package com.aoe2mod.tech;

import net.minecraft.server.MinecraftServer;

import java.util.UUID;

/**
 * Monastery techs affect Monks (AoE2 numbers scaled for Minecraft; not tested in game).
 * Fervor +15% speed, Sanctity +health, Block Printing +range, Illumination faster faith recharge,
 * Theocracy: of Monks converting together only one must rest, Devotion/Faith resist conversion,
 * Atonement: can convert Monks, Heresy: converted units die instead of changing sides.
 * Redemption (convert buildings / siege) and Herbal Medicine (heal inside buildings) have NO effect yet since the mod lacks
 * catapult conversion / garrison.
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

    /** How much the targeted unit's owner's Devotion / Faith reduce conversion chance. */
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

package com.aoe2mod;

import net.minecraftforge.common.ForgeConfigSpec;

/** Cấu hình chung (config/aoe2-common.toml). */
public class ModConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue DISABLE_VANILLA_MONSTERS;
    public static final ForgeConfigSpec.BooleanValue POP_LIMIT;
    public static final ForgeConfigSpec.IntValue MAX_POP;
    public static final ForgeConfigSpec.BooleanValue AOE2_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue MIN_DAMAGE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        DISABLE_VANILLA_MONSTERS = b
                .comment("If true, vanilla hostile mobs (zombies, skeletons, creepers...) no longer spawn naturally.",
                        "Spawn eggs, commands and other mods' mobs are not affected. Takes effect without restart.")
                .define("disableVanillaMonsters", false);
        POP_LIMIT = b
                .comment("RTS worlds only: units (soldiers + villagers) are limited by housing (Town Center +5, House +5 each).",
                        "Training pauses at the limit until more housing is built. Creative players are never blocked.")
                .define("populationLimit", true);
        MAX_POP = b
                .comment("Hard cap on a player's population no matter how many houses they have (performance guard: every unit is a pathfinding mob).")
                .defineInRange("maxPopulation", 150, 10, 1000);
        AOE2_DAMAGE = b
                .comment("Damage against units and villagers uses the Age of Empires II rule: damage = max(minimum, attack - armor),",
                        "with melee armor against melee hits and pierce armor against projectiles. False = Minecraft's percentage armor.")
                .define("aoe2DamageFormula", true);
        MIN_DAMAGE = b
                .comment("Minimum damage of a hit that is fully absorbed by armor (AoE2: 1).")
                .defineInRange("minimumDamage", 1.0D, 0.0D, 5.0D);
        SPEC = b.build();
    }
}

package com.aoe2mod;

import net.minecraftforge.common.ForgeConfigSpec;

/** Cấu hình riêng của client (config/aoe2-client.toml). */
public class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue HIDE_BORDER_EFFECT;
    public static final ForgeConfigSpec.BooleanValue OCCLUSION_GLOW;
    public static final ForgeConfigSpec.BooleanValue MAP_PRELOAD;
    public static final ForgeConfigSpec.IntValue PRELOAD_CAP;
    public static final ForgeConfigSpec.IntValue MINIMAP_REFRESH;
    public static final ForgeConfigSpec.IntValue HUD_MAX_SCALE;
    public static final ForgeConfigSpec.IntValue UNIT_DRAW_DISTANCE;
    public static final ForgeConfigSpec.BooleanValue FOG_SLOW;
    public static final ForgeConfigSpec.BooleanValue MELEE_TRAILS;
    public static final ForgeConfigSpec.BooleanValue VANILLA_UNIT_TRIAL;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        HIDE_BORDER_EFFECT = b
                .comment("If true, the world border wall is not drawn on this client (the lobby \"Border effect\" setting can also turn it off for everyone).")
                .define("hideBorderEffect", false);
        OCCLUSION_GLOW = b
                .comment("If true (default), units hidden behind buildings / trees get an outline in their player's colour in the RTS camera (enemies too, while visible).")
                .define("occlusionOutline", true);
        MAP_PRELOAD = b
                .comment("RTS camera: preload the whole match map by raising render / simulation distance (smooth camera jumps, heavy on weak PCs). Turn off on low-end machines.")
                .define("mapPreload", true);
        PRELOAD_CAP = b
                .comment("Upper limit (chunks) for the render / simulation distance that map preload may set.")
                .defineInRange("mapPreloadCap", 32, 8, 32);
        HUD_MAX_SCALE = b
                .comment("RTS camera: largest GUI scale used while the RTS HUD is open (0 = use your normal GUI scale). Your own GUI scale option is restored when you leave the RTS camera.")
                .defineInRange("hudScaleCap", 0, 0, 4);
        MINIMAP_REFRESH = b
                .comment("Ticks between minimap terrain rebuilds in the RTS camera (20 = once a second). Higher = lighter.")
                .defineInRange("minimapRefreshTicks", 20, 10, 100);
        UNIT_DRAW_DISTANCE = b
                .comment("Units, villagers and wild game farther than this many blocks (horizontally) from the camera are not drawn.")
                .defineInRange("unitDrawDistance", 192, 48, 512);
        FOG_SLOW = b
                .comment("Update the fog of war less often (lighter, the fog edge follows the camera with a small delay).")
                .define("fogSlowUpdate", false);
        MELEE_TRAILS = b
                .comment("Draw weapon swing trails on melee attacks (Better Combat style).")
                .define("meleeTrails", true);
        VANILLA_UNIT_TRIAL = b
                .comment("Trial: Swordman, Field Medic (Human), Axeman and Crossbowman (Nomad) use vanilla Villager / Vindicator / Pillager textures (profession outfit) instead of the custom skins. Set false to compare with the custom skins.")
                .define("vanillaUnitTrial", true);
        SPEC = b.build();
    }
}

package com.aoe2mod.building;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.HashMap;
import java.util.Map;

/**
 * v875: the block that stands for each building, copied from Reign of Nether (each RoN Building sets `portraitBlock` for its big 3D portrait
 * and `icon` for its button). Keyed by faction (human = Villager, horde = The Horde, nether = Nether) and mod building id; buildings RoN does
 * not have, and the Illager (nomad) faction, are not listed and keep their old icon. Shared by client (HUD) and tests.
 */
public final class RonBuildingBlocks {
    private RonBuildingBlocks() {}

    /** icon: "namespace:path" of the flat texture RoN shows on the button; block: RoN portraitBlock. */
    public record Entry(String icon, Block block) {}

    private static final Map<String, Entry> M = new HashMap<>();
    private static final String RB = "aoe2:textures/gui/hud/ron_blocks/";

    private static void put(String civ, String id, Block block, String icon) { M.put(civ + ":" + id, new Entry(icon, block)); }

    private static String mc(String name) { return "minecraft:textures/block/" + name + ".png"; }

    static {
        // ---- Villager (RoN villagers/*)
        put("human", "town_center", Blocks.POLISHED_GRANITE, mc("polished_granite"));          // TownCentre
        put("human", "house", Blocks.OAK_LOG, mc("oak_log"));                                   // VillagerHouse
        put("human", "lumber_camp", Blocks.CHEST, RB + "chest.png");                            // OakStockpile
        put("human", "mining_camp", Blocks.CHEST, RB + "chest.png");
        put("human", "barracks", Blocks.FLETCHING_TABLE, mc("fletching_table_front"));          // Barracks
        put("human", "university", Blocks.AMETHYST_BLOCK, mc("amethyst_block"));                // ArcaneTower (Evoker, Windcaller)
        put("human", "blacksmith", Blocks.SMITHING_TABLE, mc("smithing_table_front"));          // Blacksmith
        put("human", "watch_tower", Blocks.STONE_BRICKS, mc("stone_bricks"));                   // Watchtower
        put("human", "keep", Blocks.COBBLESTONE, mc("cobblestone"));                            // Castle
        put("human", "market", Blocks.EMERALD_BLOCK, mc("emerald_block"));                      // VillagerMarket
        put("human", "iron_golem_building", Blocks.IRON_BLOCK, mc("iron_block"));               // IronGolemBuilding
        put("human", "bridge", Blocks.OAK_FENCE, RB + "oak_fence.png");                         // OakBridge
        // ---- The Horde (RoN monsters/*)
        put("horde", "town_center", Blocks.DEEPSLATE_TILES, mc("deepslate_tiles"));             // Mausoleum
        put("horde", "house", Blocks.DARK_OAK_LOG, mc("dark_oak_log"));                         // HauntedHouse
        put("horde", "lumber_camp", Blocks.CHEST, RB + "chest.png");                            // SpruceStockpile
        put("horde", "mining_camp", Blocks.CHEST, RB + "chest.png");
        put("horde", "barracks", Blocks.MOSSY_STONE_BRICKS, mc("mossy_stone_bricks"));          // Graveyard
        put("horde", "stable", Blocks.COBWEB, mc("cobweb"));                                    // SpiderLair
        put("horde", "university", Blocks.BREWING_STAND, mc("brewing_stand"));                  // Laboratory
        put("horde", "siege_workshop", Blocks.SPAWNER, mc("spawner"));                          // Dungeon (Creeper)
        put("horde", "watch_tower", Blocks.DEEPSLATE_BRICKS, mc("deepslate_bricks"));           // DarkWatchtower
        put("horde", "keep", Blocks.REINFORCED_DEEPSLATE, mc("reinforced_deepslate_side"));     // Stronghold
        put("horde", "market", Blocks.POLISHED_DEEPSLATE, mc("polished_deepslate"));            // MonsterMarket
        put("horde", "bridge", Blocks.DARK_OAK_FENCE, RB + "spruce_fence.png");                 // SpruceBridge
        put("horde", "witch_hut", Blocks.STRIPPED_CRIMSON_STEM, mc("stripped_crimson_stem_top"));   // WitchHut
        put("horde", "swamp_nest", Blocks.SLIME_BLOCK, RB + "slime_head.png");                  // SlimePit
        // ---- Nether (RoN piglins/*)
        put("nether", "town_center", Blocks.OBSIDIAN, mc("obsidian"));                          // CentralPortal
        put("nether", "central_portal", Blocks.OBSIDIAN, mc("obsidian"));
        put("nether", "portal_basic", Blocks.GRAY_GLAZED_TERRACOTTA, mc("gray_glazed_terracotta"));      // PortalBasic
        put("nether", "portal_military", Blocks.RED_GLAZED_TERRACOTTA, mc("red_glazed_terracotta"));     // PortalMilitary
        put("nether", "portal_blue", Blocks.CYAN_GLAZED_TERRACOTTA, mc("cyan_glazed_terracotta"));       // PortalCivilian
        put("nether", "hoglin_stable", Blocks.CRIMSON_STEM, RB + "crimson_stem.png");           // HoglinStables
        put("nether", "bastion", Blocks.CHISELED_POLISHED_BLACKSTONE, mc("chiseled_polished_blackstone"));   // Bastion
        put("nether", "wither_shrine", Blocks.GILDED_BLACKSTONE, mc("gilded_blackstone"));      // WitherShrine
        put("nether", "basalt_springs", Blocks.POLISHED_BASALT, mc("polished_basalt_top"));     // BasaltSprings
        put("nether", "flame_spire", Blocks.MAGMA_BLOCK, RB + "magma.png");                     // FlameSanctuary
        put("nether", "fortress", Blocks.CHISELED_NETHER_BRICKS, mc("chiseled_nether_bricks")); // Fortress
        put("nether", "market", Blocks.RAW_GOLD_BLOCK, mc("raw_gold_block"));                   // PiglinMarket
        put("nether", "bridge", Blocks.NETHER_BRICK_FENCE, RB + "netherbrick_fence.png");       // BlackstoneBridge
    }

    /** RoN block + icon for this building in this faction, or null (Illager, or a building RoN does not have). */
    public static Entry of(String civ, String buildingId) { return civ == null ? null : M.get(civ + ":" + buildingId); }

    public static Map<String, Entry> all() { return M; }
}

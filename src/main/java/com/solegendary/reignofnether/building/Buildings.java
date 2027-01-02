package com.solegendary.reignofnether.building;

import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.api.ReignOfNetherRegistries;
import com.solegendary.reignofnether.building.buildings.monsters.*;
import com.solegendary.reignofnether.building.buildings.neutral.*;
import com.solegendary.reignofnether.building.buildings.piglins.*;
import com.solegendary.reignofnether.building.buildings.villagers.*;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

public class Buildings {
    public static final Mausoleum MAUSOLEUM = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "mausoleum"), new Mausoleum());
    public static final SpruceStockpile SPRUCE_STOCKPILE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "spruce_stockpile"), new SpruceStockpile());
    public static final HauntedHouse HAUNTED_HOUSE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "haunted_house"), new HauntedHouse());
    public static final PumpkinFarm PUMPKIN_FARM = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "pumpkin_farm"), new PumpkinFarm());
    public static final DarkWatchtower DARK_WATCHTOWER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "dark_watchtower"), new DarkWatchtower());
    public static final Graveyard GRAVEYARD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "graveyard"), new Graveyard());
    public static final Dungeon DUNGEON = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "dungeon"), new Dungeon());
    public static final SpiderLair SPIDER_LAIR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "spider_lair"), new SpiderLair());
    public static final SlimePit SLIME_PIT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "slime_pit"), new SlimePit());
    public static final Laboratory LABORATORY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "laboratory"), new Laboratory());
    public static final Stronghold STRONGHOLD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "stronghold"), new Stronghold());
    public static final SpruceBridge SPRUCE_BRIDGE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "spruce_bridge"), new SpruceBridge());
    public static final SculkCatalyst SCULK_CATALYST = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "sculk_catalyst"), new SculkCatalyst());
    public static final CentralPortal CENTRAL_PORTAL = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "central_portal"), new CentralPortal());
    public static final PortalBasic PORTAL_BASIC = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "portal_basic"), new PortalBasic());
    public static final PortalPocket PORTAL_POCKET = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "portal_pocket"), new PortalPocket());
    public static final PortalCivilian PORTAL_CIVILIAN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "portal_civilian"), new PortalCivilian());
    public static final PortalMilitary PORTAL_MILITARY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "portal_military"), new PortalMilitary());
    public static final PortalTransport PORTAL_TRANSPORT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "portal_transport"), new PortalTransport());
    public static final NetherwartFarm NETHERWART_FARM = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "netherwart_farm"), new NetherwartFarm());
    public static final Bastion BASTION = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bastion"), new Bastion());
    public static final HoglinStables HOGLIN_STABLES = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "hoglin_stables"), new HoglinStables());
    public static final FlameSanctuary FLAME_SANCTUARY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "flame_sanctuary"), new FlameSanctuary());
    public static final WitherShrine WITHER_SHRINE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wither_shrine"), new WitherShrine());
    public static final BasaltSprings BASALT_SPRINGS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "basalt_springs"), new BasaltSprings());
    public static final Fortress FORTRESS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "fortress"), new Fortress());
    public static final BlackstoneBridge BLACKSTONE_BRIDGE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "blackstone_bridge"), new BlackstoneBridge());
    public static final TownCentre TOWN_CENTRE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "town_centre"), new TownCentre());
    public static final OakStockpile OAK_STOCKPILE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "oak_stockpile"), new OakStockpile());
    public static final VillagerHouse VILLAGER_HOUSE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "villager_house"), new VillagerHouse());
    public static final WheatFarm WHEAT_FARM = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wheat_farm"), new WheatFarm());
    public static final Watchtower WATCHTOWER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "watchtower"), new Watchtower());
    public static final Barracks BARRACKS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "barracks"), new Barracks());
    public static final GovernorCenter GOVERNOR_CENTER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "governor_center"), new GovernorCenter());
    public static final WarWorkshop WAR_WORKSHOP = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "war_workshop"), new WarWorkshop());
    public static final GuardTower GUARD_TOWER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "guard_tower"), new GuardTower());
    public static final com.solegendary.reignofnether.building.buildings.illagers.GreatTent GREAT_TENT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "great_tent"), new com.solegendary.reignofnether.building.buildings.illagers.GreatTent());
    public static final com.solegendary.reignofnether.building.buildings.illagers.IllagerTent ILLAGER_TENT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "illager_tent"), new com.solegendary.reignofnether.building.buildings.illagers.IllagerTent());
    public static final com.solegendary.reignofnether.building.buildings.illagers.IllagerStockpile ILLAGER_STOCKPILE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "illager_stockpile"), new com.solegendary.reignofnether.building.buildings.illagers.IllagerStockpile());
    public static final com.solegendary.reignofnether.building.buildings.illagers.PotatoFarm POTATO_FARM = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "potato_farm"), new com.solegendary.reignofnether.building.buildings.illagers.PotatoFarm());
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding ANCIENT_HEART = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_heart"),
            ancient(new com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding("ancient_heart", "Ancient Heart", ResourceCosts.ANCIENT_HEART, true, 380,
                    () -> com.solegendary.reignofnether.registrars.BlockRegistrar.ANCIENT_HEART_CORE, net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE, net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS, net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS),
                    true, ProductionItems.PEASANT));
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding ANCIENT_DWELLING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_dwelling"),
            ancient(new com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding("ancient_dwelling", "Ancient Dwelling", ResourceCosts.ANCIENT_DWELLING, false, 140,
                    () -> com.solegendary.reignofnether.registrars.BlockRegistrar.ANCIENT_DWELLING_CORE, net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE, net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE_STAIRS),
                    false));
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding ANCIENT_VAULT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_vault"),
            ancient(new com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding("ancient_vault", "Ancient Vault", ResourceCosts.ANCIENT_VAULT, false, 110,
                    () -> com.solegendary.reignofnether.registrars.BlockRegistrar.ANCIENT_VAULT_CORE, net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE, net.minecraft.world.level.block.Blocks.SPRUCE_LOG, net.minecraft.world.level.block.Blocks.BARREL),
                    true, ProductionItems.RESEARCH_ANCIENT_ORE_CAPACITY, ProductionItems.RESEARCH_ANCIENT_WOODCUTTING_SPEED, ProductionItems.RESEARCH_ANCIENT_PASTURE_DISCOUNT));
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding SILENT_BARRACKS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "silent_barracks"),
            ancient(new com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding("silent_barracks", "Silent Barracks", ResourceCosts.SILENT_BARRACKS, false, 170,
                    () -> com.solegendary.reignofnether.registrars.BlockRegistrar.SILENT_BARRACKS_CORE, net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE),
                    false, ProductionItems.DARK_FOOTMAN, ProductionItems.SHIELD_ARCHER, ProductionItems.FLAMETHROWER, ProductionItems.IMMORTAL));
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding COLOSSUS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "colossus"),
            ancient(new com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding("colossus", "Colossus", ResourceCosts.COLOSSUS, false, 220,
                    () -> com.solegendary.reignofnether.registrars.BlockRegistrar.COLOSSUS_CORE, net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE, net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS),
                    false, ProductionItems.GLADIATOR, ProductionItems.KIPCHACK, ProductionItems.STORM_ROC, ProductionItems.RESEARCH_ANCIENT_KIPCHACK_DISCOUNT));
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding ANCIENT_FACTORY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_factory"),
            ancient(new com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding("ancient_factory", "Ancient Factory", ResourceCosts.ANCIENT_FACTORY, false, 190,
                    () -> com.solegendary.reignofnether.registrars.BlockRegistrar.ANCIENT_FACTORY_CORE, net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE, net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES).buildTime(1.26f),
                    false, ProductionItems.ORGAN_BALLISTA, ProductionItems.DEMOLISHER, ProductionItems.RESEARCH_ANCIENT_SIEGE_RANGE));
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding ANCIENT_FORT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_fort"),
            ancient(new com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding("ancient_fort", "Ancient Fort", ResourceCosts.ANCIENT_FORT, false, 340,
                    () -> com.solegendary.reignofnether.registrars.BlockRegistrar.ANCIENT_FORT_CORE, net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE, net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_LOG).buildTime(0.85f),
                    false, ProductionItems.CATAPHRACT, ProductionItems.WARDEN, ProductionItems.RESEARCH_ANCIENT_BUILDING_HEALTH));
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding ANCIENT_MONASTERY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_monastery"),
            ancient(new com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding("ancient_monastery", "Ancient Monastery", ResourceCosts.ANCIENT_MONASTERY, false, 170,
                    () -> com.solegendary.reignofnether.registrars.BlockRegistrar.ANCIENT_MONASTERY_CORE, net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE),
                    false, ProductionItems.PLAGUE_DOCTOR, ProductionItems.PRIEST));
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding SOUL_FORGE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "soul_forge"),
            ancient(new com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding("soul_forge", "Soul Forge", ResourceCosts.SOUL_FORGE, false, 170,
                    () -> com.solegendary.reignofnether.registrars.BlockRegistrar.SOUL_FORGE_CORE, net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS, net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES),
                    false, ProductionItems.RESEARCH_ANCIENT_MELEE_DEFENSE_1, ProductionItems.RESEARCH_ANCIENT_MELEE_DEFENSE_2, ProductionItems.RESEARCH_ANCIENT_ARCHER_ATTACK_1,
                    ProductionItems.RESEARCH_ANCIENT_ARCHER_ATTACK_2, ProductionItems.RESEARCH_ANCIENT_MOUNTED_ARMOR, ProductionItems.RESEARCH_ANCIENT_CHEMISTRY));
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding SIGNAL_TRIBUNE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "signal_tribune"),
            ancient(new com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding("signal_tribune", "Signal Tribune", ResourceCosts.SIGNAL_TRIBUNE, false, 170,
                    () -> com.solegendary.reignofnether.registrars.BlockRegistrar.SIGNAL_TRIBUNE_CORE, net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE, net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS),
                    false));
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientWatchtower ANCIENT_WATCHTOWER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_watchtower"), new com.solegendary.reignofnether.building.buildings.ancient.AncientWatchtower());

    /** ROCE (Ancient): sets what a building trains and whether workers bring their load to it */
    private static com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding ancient(com.solegendary.reignofnether.building.buildings.ancient.AncientBuilding building, boolean storage,
                                             com.solegendary.reignofnether.building.production.ProductionItem... trains) {
        building.canAcceptResources = storage;
        var slots = new com.solegendary.reignofnether.keybinds.Keybinding[] { com.solegendary.reignofnether.keybinds.Keybindings.abilitySlot1,
                com.solegendary.reignofnether.keybinds.Keybindings.abilitySlot2, com.solegendary.reignofnether.keybinds.Keybindings.abilitySlot3,
                com.solegendary.reignofnether.keybinds.Keybindings.abilitySlot4, com.solegendary.reignofnether.keybinds.Keybindings.abilitySlot5,
                com.solegendary.reignofnether.keybinds.Keybindings.abilitySlot6 };
        for (int i = 0; i < trains.length; i++)
            building.productions.add(trains[i], slots[i]);
        building.canSetRallyPoint = java.util.Arrays.stream(trains).anyMatch(t -> t instanceof com.solegendary.reignofnether.building.production.IUnitProductionItem);
        return building;
    }

    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientPasture ANCIENT_PASTURE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_pasture"), new com.solegendary.reignofnether.building.buildings.ancient.AncientPasture());
    public static final com.solegendary.reignofnether.building.buildings.illagers.WarCamp WAR_CAMP = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "war_camp"), new com.solegendary.reignofnether.building.buildings.illagers.WarCamp());
    public static final com.solegendary.reignofnether.building.buildings.illagers.BeastPen BEAST_PEN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "beast_pen"), new com.solegendary.reignofnether.building.buildings.illagers.BeastPen());
    public static final com.solegendary.reignofnether.building.buildings.illagers.ShamanHut SHAMAN_HUT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "shaman_hut"), new com.solegendary.reignofnether.building.buildings.illagers.ShamanHut());
    public static final com.solegendary.reignofnether.building.buildings.illagers.MiniWarCamp MINI_WAR_CAMP = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "mini_war_camp"), new com.solegendary.reignofnether.building.buildings.illagers.MiniWarCamp());
    public static final com.solegendary.reignofnether.building.buildings.illagers.SiegeCamp SIEGE_CAMP = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "siege_camp"), new com.solegendary.reignofnether.building.buildings.illagers.SiegeCamp());
    public static final com.solegendary.reignofnether.building.buildings.illagers.ForgeTent FORGE_TENT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "forge_tent"), new com.solegendary.reignofnether.building.buildings.illagers.ForgeTent());
    public static final com.solegendary.reignofnether.building.buildings.illagers.LootMarket LOOT_MARKET = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "loot_market"), new com.solegendary.reignofnether.building.buildings.illagers.LootMarket());
    public static final com.solegendary.reignofnether.building.buildings.illagers.WoodlandMansion WOODLAND_MANSION = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "woodland_mansion"), new com.solegendary.reignofnether.building.buildings.illagers.WoodlandMansion());
    public static final com.solegendary.reignofnether.building.buildings.illagers.Outpost OUTPOST = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "outpost"), new com.solegendary.reignofnether.building.buildings.illagers.Outpost());
    public static final com.solegendary.reignofnether.building.buildings.piglins.WarDepot WAR_DEPOT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "war_depot"), new com.solegendary.reignofnether.building.buildings.piglins.WarDepot());
    public static final com.solegendary.reignofnether.building.buildings.monsters.BrewStation BREW_STATION = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "brew_station"), new com.solegendary.reignofnether.building.buildings.monsters.BrewStation());
    public static final com.solegendary.reignofnether.building.buildings.monsters.BonePit BONE_PIT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bone_pit"), new com.solegendary.reignofnether.building.buildings.monsters.BonePit());
    public static final com.solegendary.reignofnether.building.buildings.monsters.BlightForge BLIGHT_FORGE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "blight_forge"), new com.solegendary.reignofnether.building.buildings.monsters.BlightForge());
    public static final com.solegendary.reignofnether.building.buildings.monsters.SwampNest SWAMP_NEST = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "swamp_nest"), new com.solegendary.reignofnether.building.buildings.monsters.SwampNest());
    public static final com.solegendary.reignofnether.building.buildings.monsters.Crypt CRYPT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "crypt"), new com.solegendary.reignofnether.building.buildings.monsters.Crypt());
    public static final com.solegendary.reignofnether.building.buildings.monsters.HordeWitchHut HORDE_WITCH_HUT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "horde_witch_hut"), new com.solegendary.reignofnether.building.buildings.monsters.HordeWitchHut());
    public static final com.solegendary.reignofnether.building.buildings.illagers.FortifiedOutpost FORTIFIED_OUTPOST = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "fortified_outpost"), new com.solegendary.reignofnether.building.buildings.illagers.FortifiedOutpost());
    public static final com.solegendary.reignofnether.building.buildings.shared.ShipyardBuilding SHIPYARD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "shipyard"),
            new com.solegendary.reignofnether.building.buildings.shared.ShipyardBuilding("shipyard", "Shipyard", "roce_villager_shipyard",
                    net.minecraft.world.level.block.Blocks.BARREL, "barrel_side", java.util.List.of(com.solegendary.reignofnether.building.production.ProductionItems.SHIP_TRANSPORT, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_PIERCER, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_STEAM_CANNON, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_ANCHOR_CARRACK, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_STEAM_SUBMARINE), net.minecraft.world.level.block.Blocks.STONE_BRICKS, net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS));
    public static final com.solegendary.reignofnether.building.buildings.shared.ShipyardBuilding PIRATE_DOCK = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "pirate_dock"),
            new com.solegendary.reignofnether.building.buildings.shared.ShipyardBuilding("pirate_dock", "Pirate Dock", "roce_illager_pirate_dock",
                    net.minecraft.world.level.block.Blocks.BARREL, "reignofnether:roce_dark_oak_barrel/side", java.util.List.of(com.solegendary.reignofnether.building.production.ProductionItems.SHIP_PIRATE_TRANSPORT, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_FLAME_WARCOG, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_CATAPULT_GALLEON, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_RAVEN_LONGBOAT, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_RAIDER_FLAGSHIP), net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS, net.minecraft.world.level.block.Blocks.COBBLESTONE));
    public static final com.solegendary.reignofnether.building.buildings.shared.ShipyardBuilding HAUNTED_SHIPYARD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "haunted_shipyard"),
            new com.solegendary.reignofnether.building.buildings.shared.ShipyardBuilding("haunted_shipyard", "Haunted Shipyard", "roce_horde_haunted_shipyard",
                    net.minecraft.world.level.block.Blocks.BONE_BLOCK, "reignofnether:roce_acacia_barrel/side", java.util.List.of(com.solegendary.reignofnether.building.production.ProductionItems.SHIP_DARK_TRANSPORT, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_MONSTER_CANOE, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_ZOMBIE_SIEGE_SHIP, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_BONE_RAM, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_WITCH_DESTROYER), net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS, net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE));
    public static final com.solegendary.reignofnether.building.buildings.shared.ShipyardBuilding BASTION_SHIPYARD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bastion_shipyard"),
            new com.solegendary.reignofnether.building.buildings.shared.ShipyardBuilding("bastion_shipyard", "Bastion Shipyard", "roce_nether_bastion_shipyard",
                    net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE, "reignofnether:roce_crimson_barrel/side", java.util.List.of(com.solegendary.reignofnether.building.production.ProductionItems.SHIP_NETHER_TRANSPORT, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_LAVA_GHAST, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_OBSIDIAN_WARSHIP, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_BASTION_FORK, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_NETHER_CRUISER), net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS, net.minecraft.world.level.block.Blocks.CRIMSON_PLANKS));
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientHarbour ANCIENT_HARBOUR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_harbour"),
            new com.solegendary.reignofnether.building.buildings.ancient.AncientHarbour(java.util.List.of(com.solegendary.reignofnether.building.production.ProductionItems.SHIP_ANCIENT_TRANSPORT, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_TRIREME, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_DROMON, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_FIRE_GALLEY, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_ANCIENT_CARAVEL)));
    public static final com.solegendary.reignofnether.building.buildings.ancient.AncientSculkCatalyst ANCIENT_SCULK_CATALYST = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_sculk_catalyst"), new com.solegendary.reignofnether.building.buildings.ancient.AncientSculkCatalyst());
    public static final Stable STABLE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "stable"), new Stable());
    public static final Blacksmith BLACKSMITH = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "blacksmith"), new Blacksmith());
    public static final WitchHut WITCH_HUT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "witch_hut"), new WitchHut());
    public static final ArcaneTower ARCANE_TOWER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "arcane_tower"), new ArcaneTower());
    public static final Library LIBRARY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "library"), new Library());
    public static final Castle CASTLE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "castle"), new Castle());
    public static final IronGolemBuilding IRON_GOLEM_BUILDING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "iron_golem_building"), new IronGolemBuilding());
    public static final OakBridge OAK_BRIDGE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "oak_bridge"), new OakBridge());
    public static final Beacon BEACON = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "beacon"), new Beacon());
    public static final CapturableBeacon CAPTURABLE_BEACON = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "capturable_beacon"), new CapturableBeacon());
    public static final EndPortal END_PORTAL = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "end_portal"), new EndPortal());
    public static final HealingFountain HEALING_FOUNTAIN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "healing_fountain"), new HealingFountain());
    public static final NeutralTransportPortal NEUTRAL_TRANSPORT_PORTAL = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "neutral_transport_portal"), new NeutralTransportPortal());
    public static final AltarOfDarkness ALTAR_OF_DARKNESS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "altar_of_darkness"), new AltarOfDarkness());
    public static final ShrineOfProsperity SHRINE_OF_PROSPERITY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "shrine_of_prosperity"), new ShrineOfProsperity());
    public static final InfernalPortal INFERNAL_PORTAL = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "infernal_portal"), new InfernalPortal());
    public static final MonsterMarket MONSTER_MARKET = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "monster_market"), new MonsterMarket());
    public static final PiglinMarket PIGLIN_MARKET = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "piglin_market"), new PiglinMarket());
    public static final VillagerMarket VILLAGER_MARKET = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "villager_market"), new VillagerMarket());

    /** ROCE: scenery for map authors, in the order of the panel */
    public static final java.util.List<SceneryBuilding> SCENERY = SceneryBuilding.catalogue().stream()
            .map(e -> register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, e.id()), new SceneryBuilding(e)))
            .toList();

    private static <T extends Building> T register(ResourceLocation id, T building) {
        return Registry.register(ReignOfNetherRegistries.BUILDING, id, building);
    }

    public static void init() {}

    /** ROCE (Ancient): everything a Peasant can build, in the order of its menu */
    public static java.util.List<Building> ancientFaction() {
        return java.util.List.of(ANCIENT_HEART, ANCIENT_DWELLING, ANCIENT_VAULT, ANCIENT_PASTURE, SILENT_BARRACKS, COLOSSUS, ANCIENT_FACTORY, ANCIENT_FORT, ANCIENT_MONASTERY, ANCIENT_WATCHTOWER, SOUL_FORGE, SIGNAL_TRIBUNE, ANCIENT_SCULK_CATALYST, ANCIENT_HARBOUR);
    }
}

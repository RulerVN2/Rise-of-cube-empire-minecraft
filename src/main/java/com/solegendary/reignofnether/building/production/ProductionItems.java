package com.solegendary.reignofnether.building.production;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.api.ReignOfNetherRegistries;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.research.researchItems.*;
import com.solegendary.reignofnether.unit.units.monsters.*;
import com.solegendary.reignofnether.unit.units.neutral.*;
import com.solegendary.reignofnether.unit.units.piglins.*;
import com.solegendary.reignofnether.unit.units.villagers.*;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import com.solegendary.reignofnether.resources.ResourceCosts;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import javax.annotation.Nullable;
import java.util.List;

public class ProductionItems {
    public static final CreeperProd CREEPER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "creeper"), new CreeperProd());
    public static final WraithProd WRAITH = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wraith"), new WraithProd());
    public static final SkeletonProd SKELETON = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "skeleton"), new SkeletonProd());
    public static final SkeletonVanguardProd SKELETON_VANGUARD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "skeleton_vanguard"), new SkeletonVanguardProd());
    public static final BoggedProd BOGGED = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bogged"), new BoggedProd());
    public static final ZombieProd ZOMBIE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "zombie"), new ZombieProd());
    public static final StrayProd STRAY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "stray"), new StrayProd());
    public static final HuskProd HUSK = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "husk"), new HuskProd());
    public static final DrownedProd DROWNED = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "drowned"), new DrownedProd());
    public static final SpiderProd SPIDER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "spider"), new SpiderProd());
    public static final PoisonSpiderProd POISON_SPIDER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "poison_spider"), new PoisonSpiderProd());
    public static final VillagerProd VILLAGER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "villager"), new VillagerProd());
    public static final com.solegendary.reignofnether.unit.units.illagers.SlaveProd SLAVE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "slave"), new com.solegendary.reignofnether.unit.units.illagers.SlaveProd());
    public static final com.solegendary.reignofnether.unit.units.ancient.AncientProd DARK_FOOTMAN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "dark_footman"),
            new com.solegendary.reignofnether.unit.units.ancient.AncientProd("dark_footman", "Dark Footman", ResourceCosts.DARK_FOOTMAN, () -> com.solegendary.reignofnether.registrars.EntityRegistrar.DARK_FOOTMAN_UNIT.get()));
    public static final com.solegendary.reignofnether.unit.units.ancient.AncientProd SHIELD_ARCHER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "shield_archer"),
            new com.solegendary.reignofnether.unit.units.ancient.AncientProd("shield_archer", "Shield Archer", ResourceCosts.SHIELD_ARCHER, () -> com.solegendary.reignofnether.registrars.EntityRegistrar.SHIELD_ARCHER_UNIT.get()));
    public static final com.solegendary.reignofnether.unit.units.ancient.AncientProd FLAMETHROWER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "flamethrower"),
            new com.solegendary.reignofnether.unit.units.ancient.AncientProd("flamethrower", "Flamethrower", ResourceCosts.FLAMETHROWER, () -> com.solegendary.reignofnether.registrars.EntityRegistrar.FLAMETHROWER_UNIT.get()));
    public static final com.solegendary.reignofnether.unit.units.ancient.AncientProd IMMORTAL = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "immortal"),
            new com.solegendary.reignofnether.unit.units.ancient.AncientProd("immortal", "Immortal", ResourceCosts.IMMORTAL, () -> com.solegendary.reignofnether.registrars.EntityRegistrar.IMMORTAL_UNIT.get()));
    public static final com.solegendary.reignofnether.unit.units.ancient.AncientProd GLADIATOR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "gladiator"),
            new com.solegendary.reignofnether.unit.units.ancient.AncientProd("gladiator", "Gladiator", ResourceCosts.GLADIATOR, () -> com.solegendary.reignofnether.registrars.EntityRegistrar.GLADIATOR_UNIT.get()));
    public static final com.solegendary.reignofnether.unit.units.ancient.AncientProd KIPCHACK = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "kipchack"),
            new com.solegendary.reignofnether.unit.units.ancient.AncientProd("kipchack", "Kipchack", ResourceCosts.KIPCHACK, () -> com.solegendary.reignofnether.registrars.EntityRegistrar.KIPCHACK_UNIT.get()));
    public static final com.solegendary.reignofnether.unit.units.ancient.AncientProd STORM_ROC = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "storm_roc"),
            new com.solegendary.reignofnether.unit.units.ancient.AncientProd("storm_roc", "Storm Roc", ResourceCosts.STORM_ROC, () -> com.solegendary.reignofnether.registrars.EntityRegistrar.STORM_ROC_UNIT.get()));
    public static final com.solegendary.reignofnether.unit.units.ancient.AncientProd ORGAN_BALLISTA = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "organ_ballista"),
            new com.solegendary.reignofnether.unit.units.ancient.AncientProd("organ_ballista", "Organ Ballista", ResourceCosts.ORGAN_BALLISTA, () -> com.solegendary.reignofnether.registrars.EntityRegistrar.ORGAN_BALLISTA_UNIT.get()));
    public static final com.solegendary.reignofnether.unit.units.ancient.AncientProd DEMOLISHER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "demolisher"),
            new com.solegendary.reignofnether.unit.units.ancient.AncientProd("demolisher", "Demolisher", ResourceCosts.DEMOLISHER, () -> com.solegendary.reignofnether.registrars.EntityRegistrar.DEMOLISHER_UNIT.get()));
    public static final com.solegendary.reignofnether.unit.units.ancient.AncientProd CATAPHRACT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "cataphract"),
            new com.solegendary.reignofnether.unit.units.ancient.AncientProd("cataphract", "Cataphract", ResourceCosts.CATAPHRACT, () -> com.solegendary.reignofnether.registrars.EntityRegistrar.CATAPHRACT_UNIT.get()));
    public static final com.solegendary.reignofnether.unit.units.ancient.AncientProd PLAGUE_DOCTOR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "plague_doctor"),
            new com.solegendary.reignofnether.unit.units.ancient.AncientProd("plague_doctor", "Plague Doctor", ResourceCosts.PLAGUE_DOCTOR, () -> com.solegendary.reignofnether.registrars.EntityRegistrar.PLAGUE_DOCTOR_UNIT.get()));
    public static final com.solegendary.reignofnether.unit.units.ancient.AncientProd PRIEST = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "priest"),
            new com.solegendary.reignofnether.unit.units.ancient.AncientProd("priest", "Priest", ResourceCosts.PRIEST, () -> com.solegendary.reignofnether.registrars.EntityRegistrar.PRIEST_UNIT.get()));
    public static final com.solegendary.reignofnether.unit.units.ancient.PeasantProd PEASANT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "peasant"), new com.solegendary.reignofnether.unit.units.ancient.PeasantProd());
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ANCIENT_MELEE_DEFENSE_1 = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_melee_defense_1"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("ancient_melee_defense_1", "Ancient Melee Armor I", ResourceCosts.RESEARCH_ANCIENT_MELEE_DEFENSE_1, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/upgrades/melee_defense_1.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ANCIENT_MELEE_DEFENSE_2 = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_melee_defense_2"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("ancient_melee_defense_2", "Ancient Melee Armor II", ResourceCosts.RESEARCH_ANCIENT_MELEE_DEFENSE_2, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/upgrades/melee_defense_2.png"), () -> RESEARCH_ANCIENT_MELEE_DEFENSE_1));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ANCIENT_ARCHER_ATTACK_1 = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_archer_attack_1"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("ancient_archer_attack_1", "Ancient Steel Arrows I", ResourceCosts.RESEARCH_ANCIENT_ARCHER_ATTACK_1, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/upgrades/archer_attack_1.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ANCIENT_ARCHER_ATTACK_2 = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_archer_attack_2"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("ancient_archer_attack_2", "Ancient Steel Arrows II", ResourceCosts.RESEARCH_ANCIENT_ARCHER_ATTACK_2, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/upgrades/archer_attack_2.png"), () -> RESEARCH_ANCIENT_ARCHER_ATTACK_1));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ANCIENT_MOUNTED_ARMOR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_mounted_armor"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("ancient_mounted_armor", "Mount Barding", ResourceCosts.RESEARCH_ANCIENT_MOUNTED_ARMOR, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/upgrades/mounted_armor.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ANCIENT_CHEMISTRY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_chemistry"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("ancient_chemistry", "Chemistry", ResourceCosts.RESEARCH_ANCIENT_CHEMISTRY, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/upgrades/chemistry.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ANCIENT_SIEGE_RANGE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_siege_range"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("ancient_siege_range", "Siege Calibration", ResourceCosts.RESEARCH_ANCIENT_SIEGE_RANGE, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/upgrades/siege_range.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ANCIENT_KIPCHACK_DISCOUNT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_kipchack_discount"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("ancient_kipchack_discount", "Nomad Contract", ResourceCosts.RESEARCH_ANCIENT_KIPCHACK_DISCOUNT, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/upgrades/kipchack_discount.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ANCIENT_BUILDING_HEALTH = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_building_health"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("ancient_building_health", "Reinforced Masonry", ResourceCosts.RESEARCH_ANCIENT_BUILDING_HEALTH, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/upgrades/building_health.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ANCIENT_ORE_CAPACITY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_ore_capacity"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("ancient_ore_capacity", "Ore Satchels", ResourceCosts.RESEARCH_ANCIENT_ORE_CAPACITY, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/upgrades/ore_capacity.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ANCIENT_WOODCUTTING_SPEED = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_woodcutting_speed"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("ancient_woodcutting_speed", "Keen Axes", ResourceCosts.RESEARCH_ANCIENT_WOODCUTTING_SPEED, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/upgrades/woodcutting_speed.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ANCIENT_PASTURE_DISCOUNT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ancient_pasture_discount"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("ancient_pasture_discount", "Efficient Pastures", ResourceCosts.RESEARCH_ANCIENT_PASTURE_DISCOUNT, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/upgrades/pasture_discount.png"), null));
    public static final MilitiaProd MILITIA = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "militia"), new MilitiaProd());
    public static final com.solegendary.reignofnether.unit.units.monsters.PhantomProd PHANTOM = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "phantom"), new com.solegendary.reignofnether.unit.units.monsters.PhantomProd());
    public static final com.solegendary.reignofnether.unit.units.piglins.LavaTankProd LAVA_TANK = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "lava_tank"), new com.solegendary.reignofnether.unit.units.piglins.LavaTankProd());
    public static final com.solegendary.reignofnether.unit.units.piglins.NetherGolemProd NETHER_GOLEM = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "nether_golem"), new com.solegendary.reignofnether.unit.units.piglins.NetherGolemProd());
    public static final com.solegendary.reignofnether.unit.units.piglins.PiglinMortarProd PIGLIN_MORTAR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "piglin_mortar"), new com.solegendary.reignofnether.unit.units.piglins.PiglinMortarProd());
    public static final com.solegendary.reignofnether.unit.units.piglins.NetherGuardProd NETHER_GUARD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "nether_guard"), new com.solegendary.reignofnether.unit.units.piglins.NetherGuardProd());
    public static final com.solegendary.reignofnether.unit.units.villagers.SteamChariotProd STEAM_CHARIOT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "steam_chariot"), new com.solegendary.reignofnether.unit.units.villagers.SteamChariotProd());
    public static final com.solegendary.reignofnether.unit.units.piglins.GildedTuskerProd GILDED_TUSKER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "gilded_tusker"), new com.solegendary.reignofnether.unit.units.piglins.GildedTuskerProd());
    public static final com.solegendary.reignofnether.unit.units.piglins.PiglinTarkanProd PIGLIN_TARKAN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "piglin_tarkan"), new com.solegendary.reignofnether.unit.units.piglins.PiglinTarkanProd());
    public static final com.solegendary.reignofnether.unit.units.monsters.CorpseWagonProd CORPSE_WAGON = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "corpse_wagon"), new com.solegendary.reignofnether.unit.units.monsters.CorpseWagonProd());
    public static final com.solegendary.reignofnether.unit.units.piglins.PiglinDoctorProd PIGLIN_DOCTOR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "piglin_doctor"), new com.solegendary.reignofnether.unit.units.piglins.PiglinDoctorProd());
    public static final com.solegendary.reignofnether.unit.units.monsters.AcidThrowerProd ACID_THROWER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "acid_thrower"), new com.solegendary.reignofnether.unit.units.monsters.AcidThrowerProd());
    public static final com.solegendary.reignofnether.unit.units.monsters.FlittermassSwarmProd FLITTERMASS_SWARM = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "flittermass_swarm"), new com.solegendary.reignofnether.unit.units.monsters.FlittermassSwarmProd());
    public static final com.solegendary.reignofnether.unit.units.monsters.BonecrackCrawlerProd BONECRACK_CRAWLER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bonecrack_crawler"), new com.solegendary.reignofnether.unit.units.monsters.BonecrackCrawlerProd());
    public static final com.solegendary.reignofnether.unit.units.monsters.AbominationProd ABOMINATION = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "abomination"), new com.solegendary.reignofnether.unit.units.monsters.AbominationProd());
    public static final com.solegendary.reignofnether.unit.units.monsters.CaveSpiderProd CAVE_SPIDER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "cave_spider"), new com.solegendary.reignofnether.unit.units.monsters.CaveSpiderProd());
    public static final com.solegendary.reignofnether.unit.units.monsters.ZombieBruteProd ZOMBIE_BRUTE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "zombie_brute"), new com.solegendary.reignofnether.unit.units.monsters.ZombieBruteProd());
    public static final com.solegendary.reignofnether.unit.units.illagers.WarBearProd WAR_BEAR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "war_bear"), new com.solegendary.reignofnether.unit.units.illagers.WarBearProd());
    public static final com.solegendary.reignofnether.unit.units.illagers.NordicTroopsProd NORDIC_TROOPS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "nordic_troops"), new com.solegendary.reignofnether.unit.units.illagers.NordicTroopsProd());
    public static final com.solegendary.reignofnether.unit.units.illagers.AirshipProd AIRSHIP = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "airship"), new com.solegendary.reignofnether.unit.units.illagers.AirshipProd());
    public static final com.solegendary.reignofnether.unit.units.illagers.WarWagonProd WAR_WAGON = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "war_wagon"), new com.solegendary.reignofnether.unit.units.illagers.WarWagonProd());
    public static final com.solegendary.reignofnether.unit.units.illagers.MountedCatapultProd MOUNTED_CATAPULT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "mounted_catapult"), new com.solegendary.reignofnether.unit.units.illagers.MountedCatapultProd());
    public static final com.solegendary.reignofnether.unit.units.illagers.CamelRiderProd CAMEL_RIDER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "camel_rider"), new com.solegendary.reignofnether.unit.units.illagers.CamelRiderProd());
    public static final com.solegendary.reignofnether.unit.units.illagers.MountedCrossbowmanProd MOUNTED_CROSSBOWMAN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "mounted_crossbowman"), new com.solegendary.reignofnether.unit.units.illagers.MountedCrossbowmanProd());
    public static final BoomhandGunnerProd BOOMHAND_GUNNER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "boomhand_gunner"), new BoomhandGunnerProd());
    public static final BombardCannonProd BOMBARD_CANNON = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bombard_cannon"), new BombardCannonProd());
    public static final SteamTankProd STEAM_TANK = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "steam_tank"), new SteamTankProd());
    public static final SteamVanguardProd STEAM_VANGUARD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "steam_vanguard"), new SteamVanguardProd());
    public static final WizardProd WIZARD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wizard"), new WizardProd());
    public static final KnightProd KNIGHT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "knight"), new KnightProd());
    public static final FieldMedicProd FIELD_MEDIC = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "field_medic"), new FieldMedicProd());
    public static final ScoutDogProd SCOUT_DOG = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "scout_dog"), new ScoutDogProd());
    public static final ScoutCatProd SCOUT_CAT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "scout_cat"), new ScoutCatProd());
    public static final ZombieVillagerProd ZOMBIE_VILLAGER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "zombie_villager"), new ZombieVillagerProd());
    public static final BatProd BAT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bat"), new BatProd());
    public static final VindicatorProd VINDICATOR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "vindicator"), new VindicatorProd());
    public static final SwordmanProd SWORDMAN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "swordman"), new SwordmanProd());
    public static final RaiderProd RAIDER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "raider"), new RaiderProd());
    public static final PillagerProd PILLAGER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "pillager"), new PillagerProd());
    public static final RocketSoldierProd ROCKET_SOLDIER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "rocket_soldier"), new RocketSoldierProd());
    public static final AshigaruProd ASHIGARU = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ashigaru"), new AshigaruProd());
    public static final IronGolemProd IRON_GOLEM = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "iron_golem"), new IronGolemProd());
    public static final WitchProd WITCH = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "witch"), new WitchProd());
    public static final EvokerProd EVOKER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "evoker"), new EvokerProd());
    public static final WindcallerProd WINDCALLER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "windcaller"), new WindcallerProd());
    public static final SlimeProd SLIME = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "slime"), new SlimeProd());
    public static final WardenProd WARDEN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "warden"), new WardenProd());
    public static final RavagerProd RAVAGER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ravager"), new RavagerProd());

    public static final GruntProd GRUNT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "grunt"), new GruntProd());
    public static final StriderProd STRIDER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "strider"), new StriderProd());
    public static final BabyHoglinProd BABY_HOGLIN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "baby_hoglin"), new BabyHoglinProd());
    public static final BruteProd BRUTE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "brute"), new BruteProd());
    public static final HeadhunterProd HEADHUNTER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "headhunter"), new HeadhunterProd());
    public static final MarauderProd MARAUDER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "marauder"), new MarauderProd());
    public static final HoglinProd HOGLIN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "hoglin"), new HoglinProd());
    public static final BlazeProd BLAZE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "blaze"), new BlazeProd());
    public static final WitherSkeletonProd WITHER_SKELETON = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wither_skeleton"), new WitherSkeletonProd());
    public static final WitherbornProd WITHERBORN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "witherborn"), new WitherbornProd());
    public static final MagmaCubeProd MAGMA_CUBE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "magma_cube"), new MagmaCubeProd());
    public static final GhastProd GHAST = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ghast"), new GhastProd());
    public static final GyrodyneProd GYRODYNE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "gyrodyne"), new GyrodyneProd());
    public static final RoyalGuardProd ROYAL_GUARD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "royal_guard"), new RoyalGuardProd());
    public static final RoyalGuardReviveProd ROYAL_GUARD_REVIVE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "royal_guard_revive"), new RoyalGuardReviveProd());
    public static final EnchanterProd ENCHANTER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "enchanter"), new EnchanterProd());
    public static final EnchanterReviveProd ENCHANTER_REVIVE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "enchanter_revive"), new EnchanterReviveProd());
    public static final NecromancerProd NECROMANCER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "necromancer"), new NecromancerProd());
    public static final NecromancerReviveProd NECROMANCER_REVIVE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "necromancer_revive"), new NecromancerReviveProd());
    public static final WretchedWraithProd WRETCHED_WRAITH = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wretched_wraith"), new WretchedWraithProd());
    public static final WretchedWraithReviveProd WRETCHED_WRAITH_REVIVE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wretched_wraith_revive"), new WretchedWraithReviveProd());
    public static final PiglinMerchantProd PIGLIN_MERCHANT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "piglin_merchant"), new PiglinMerchantProd());
    public static final PiglinMerchantReviveProd PIGLIN_MERCHANT_REVIVE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "piglin_merchant_revive"), new PiglinMerchantReviveProd());
    public static final WildfireProd WILDFIRE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wildfire"), new WildfireProd());
    public static final WildfireReviveProd WILDFIRE_REVIVE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wildfire_revive"), new WildfireReviveProd());
    public static final ZombiePiglinProd ZOMBIE_PIGLIN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "zombie_piglin"), new ZombiePiglinProd());
    public static final ZoglinProd ZOGLIN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "zoglin"), new ZoglinProd());
    public static final EndermanProd ENDERMAN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "enderman"), new EndermanProd());
    public static final PolarBearProd POLAR_BEAR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "polar_bear"), new PolarBearProd());
    public static final GrizzlyBearProd GRIZZLY_BEAR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "grizzly_bear"), new GrizzlyBearProd());
    public static final PandaProd PANDA = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "panda"), new PandaProd());
    public static final WolfProd WOLF = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wolf"), new WolfProd());
    public static final LlamaProd LLAMA = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "llama"), new LlamaProd());
    public static final VillagerLlamaProd VILLAGER_LLAMA = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "villager_llama"), new VillagerLlamaProd());
    public static final BeeProd BEE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bee"), new BeeProd());

    public static final ResearchVindicatorAxes RESEARCH_VINDICATOR_AXES = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "vindicator_axes"), new ResearchVindicatorAxes());
    public static final ResearchPillagerCrossbows RESEARCH_PILLAGER_CROSSBOWS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "pillager_crossbows"), new ResearchPillagerCrossbows());
    public static final ResearchMilitiaBows RESEARCH_MILITIA_BOWS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "militia_bows"), new ResearchMilitiaBows());
    public static final ResearchLabLightningRod RESEARCH_LAB_LIGHTNING_ROD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "lab_lightning_rod"), new ResearchLabLightningRod());
    public static final ResearchResourceCapacity RESEARCH_RESOURCE_CAPACITY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "resource_capacity"), new ResearchResourceCapacity());
    public static final ResearchItemBackpacks RESEARCH_ITEM_BACKPACKS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "item_backpacks"), new ResearchItemBackpacks());
    public static final ResearchSpiderJockeys RESEARCH_SPIDER_JOCKEYS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "spider_jockeys"), new ResearchSpiderJockeys());
    public static final ResearchPoisonSpiders RESEARCH_POISON_SPIDERS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "research_poison_spiders"), new ResearchPoisonSpiders());
    public static final ResearchHusks RESEARCH_HUSKS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "research_husks"), new ResearchHusks());
    public static final ResearchDrowned RESEARCH_DROWNED = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "research_drowned"), new ResearchDrowned());
    public static final ResearchStrays RESEARCH_STRAYS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "research_strays"), new ResearchStrays());
    public static final ResearchBogged RESEARCH_BOGGED = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "research_bogged"), new ResearchBogged());
    public static final ResearchOverflowingGraveyard RESEARCH_OVERFLOWING_GRAVEYARD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "research_overflowing_graveyard"), new ResearchOverflowingGraveyard());
    public static final ResearchMassBurials RESEARCH_MASS_BURIAL = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "research_mass_burial"), new ResearchMassBurials());
    public static final ResearchSlimeConversion RESEARCH_SLIME_CONVERSION = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "slime_conversion"), new ResearchSlimeConversion());
    public static final ResearchLingeringPotions RESEARCH_LINGERING_POTIONS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "lingering_potions"), new ResearchLingeringPotions());
    public static final ResearchWaterPotions RESEARCH_WATER_POTIONS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "water_potions"), new ResearchWaterPotions());
    public static final ResearchHealingPotions RESEARCH_HEALING_POTIONS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "healing_potions"), new ResearchHealingPotions());
    public static final ResearchEvokerVexes RESEARCH_EVOKER_VEXES = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "evoker_vexes"), new ResearchEvokerVexes());
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_PLAGUE_CLOUD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "plague_cloud"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("plague_cloud", "Plague Cloud", ResourceCosts.RESEARCH_ROCE_PLAGUE_CLOUD, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/spider_eye.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_FUNGUS_FEED = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "fungus_feed"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("fungus_feed", "Fungus Feed", ResourceCosts.RESEARCH_ROCE_FUNGUS_FEED, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/red_mushroom.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_NETHER_HOUSING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "nether_housing"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("nether_housing", "Nether Housing", ResourceCosts.RESEARCH_ROCE_NETHER_HOUSING, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/nether_bricks.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_GILDED_PICKS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "gilded_picks"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("gilded_picks", "Gilded Picks", ResourceCosts.RESEARCH_ROCE_GILDED_PICKS, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/golden_pickaxe.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_CHARRED_AXES = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "charred_axes"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("charred_axes", "Charred Axes", ResourceCosts.RESEARCH_ROCE_CHARRED_AXES, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/golden_axe.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_BONE_HOUSING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bone_housing"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("bone_housing", "Haunted Housing", ResourceCosts.RESEARCH_ROCE_BONE_HOUSING, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/bone_meal.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_ROTWOOD_AXES = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "rotwood_axes"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("rotwood_axes", "Rotwood Axes", ResourceCosts.RESEARCH_ROCE_ROTWOOD_AXES, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/stone_axe.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_BONE_ARROWHEADS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bone_arrowheads"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("bone_arrowheads", "Bone Arrowheads", ResourceCosts.RESEARCH_ROCE_BONE_ARROWHEADS, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/arrow.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_BONE_PLATING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bone_plating"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("bone_plating", "Bone Plating", ResourceCosts.RESEARCH_ROCE_BONE_PLATING, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/bone_meal.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_SERRATED_BONES = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "serrated_bones"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("serrated_bones", "Serrated Bones", ResourceCosts.RESEARCH_ROCE_SERRATED_BONES, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/bone.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_MAIMING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "maiming"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("maiming", "Maiming", ResourceCosts.RESEARCH_ROCE_MAIMING, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/cobweb.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_QUICK_CHARGE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "quick_charge"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("quick_charge", "Quick Charge", ResourceCosts.RESEARCH_ROCE_QUICK_CHARGE, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/crossbow_standby.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_PLUNDER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "plunder"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("plunder", "Plunder", ResourceCosts.RESEARCH_ROCE_PLUNDER, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/gold_nugget.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_IRON_BINDINGS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "iron_bindings"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("iron_bindings", "Iron Bindings", ResourceCosts.RESEARCH_ROCE_IRON_BINDINGS, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/chain.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_HEAVY_STONES = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "heavy_stones"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("heavy_stones", "Heavy Stones", ResourceCosts.RESEARCH_ROCE_HEAVY_STONES, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/cobblestone.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_FIRE_POTS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "fire_pots"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("fire_pots", "Fire Pots", ResourceCosts.RESEARCH_ROCE_FIRE_POTS, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/fire_charge.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_ZEAL = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "zeal"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("zeal", "Zeal", ResourceCosts.RESEARCH_ROCE_ZEAL, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/blaze_powder.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_VIGOR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "vigor"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("vigor", "Vigor", ResourceCosts.RESEARCH_ROCE_VIGOR, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/sugar.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_BEAST_PLATING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "beast_plating"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("beast_plating", "Beast Plating", ResourceCosts.RESEARCH_ROCE_BEAST_PLATING, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/iron_horse_armor.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_BOLT_TIPS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bolt_tips"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("bolt_tips", "Bolt Tips", ResourceCosts.RESEARCH_ROCE_BOLT_TIPS, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/arrow.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_FIRE_ARROWS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "fire_arrows"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("fire_arrows", "Fire Arrows", ResourceCosts.RESEARCH_ROCE_FIRE_ARROWS, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/flint_and_steel.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_HIDE_ARMOR = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "hide_armor"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("hide_armor", "Hide Armor", ResourceCosts.RESEARCH_ROCE_HIDE_ARMOR, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/leather_chestplate.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_HONED_AXES = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "honed_axes"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("honed_axes", "Honed Axes", ResourceCosts.RESEARCH_ROCE_HONED_AXES, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/iron_axe.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_LIGHT_PACKS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "light_packs"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("light_packs", "Light Packs", ResourceCosts.RESEARCH_ROCE_LIGHT_PACKS, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/leather.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_TENT_EXPANSION = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "tent_expansion"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("tent_expansion", "Tent Expansion", ResourceCosts.RESEARCH_ROCE_TENT_EXPANSION, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/white_wool.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_SWIFT_LEGS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "swift_legs"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("swift_legs", "Swift Legs", ResourceCosts.RESEARCH_ROCE_SWIFT_LEGS, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/leather_boots.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_TRIBAL_PICKS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "tribal_picks"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("tribal_picks", "Tribal Picks", ResourceCosts.RESEARCH_ROCE_TRIBAL_PICKS, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/stone_pickaxe.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_TRIBAL_AXES = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "tribal_axes"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("tribal_axes", "Tribal Axes", ResourceCosts.RESEARCH_ROCE_TRIBAL_AXES, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/stone_axe.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_DRILL_TRAINING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "drill_training"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("drill_training", "Drill Training", ResourceCosts.RESEARCH_ROCE_DRILL_TRAINING, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/leather_chestplate.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_FORTIFYING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "fortifying"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("fortifying", "Fortifying", ResourceCosts.RESEARCH_ROCE_FORTIFYING, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/golden_apple.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_BREACHING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "breaching"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("breaching", "Breaching", ResourceCosts.RESEARCH_ROCE_BREACHING, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/flint.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_ARCANE_SURGE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "arcane_surge"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("arcane_surge", "Arcane Surge", ResourceCosts.RESEARCH_ROCE_ARCANE_SURGE, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/glowstone_dust.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_ARCANE_FOCUS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "arcane_focus"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("arcane_focus", "Arcane Focus", ResourceCosts.RESEARCH_ROCE_ARCANE_FOCUS, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/amethyst_shard.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_REINFORCED_FRAME = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "reinforced_frame"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("reinforced_frame", "Reinforced Frame", ResourceCosts.RESEARCH_ROCE_REINFORCED_FRAME, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/iron_ingot.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_SIEGE_ORDNANCE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "siege_ordnance"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("siege_ordnance", "Siege Ordnance", ResourceCosts.RESEARCH_ROCE_SIEGE_ORDNANCE, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/fire_charge.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_RAPID_TRAINING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "rapid_training"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("rapid_training", "Rapid Training", ResourceCosts.RESEARCH_ROCE_RAPID_TRAINING, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/feather.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_GUNPOWDER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "gunpowder"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("gunpowder", "Gunpowder", ResourceCosts.RESEARCH_ROCE_GUNPOWDER, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/gunpowder.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_PRESSURE_GAUGE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "pressure_gauge"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("pressure_gauge", "Pressure Gauge", ResourceCosts.RESEARCH_ROCE_PRESSURE_GAUGE, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/research/pressure_gauge.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_NETHERITE_FORGING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "netherite_forging"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("netherite_forging", "Netherite Forging", ResourceCosts.RESEARCH_ROCE_NETHERITE_FORGING, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/research/netherite_forging.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_MAGIC_FIRE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "magic_fire"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("magic_fire", "Magic Fire", ResourceCosts.RESEARCH_ROCE_MAGIC_FIRE, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/research/magic_fire.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_IMBUED_GUNPOWDER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "imbued_gunpowder"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("imbued_gunpowder", "Imbued Gunpowder", ResourceCosts.RESEARCH_ROCE_IMBUED_GUNPOWDER, ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/research/imbued_gunpowder.png"), () -> ProductionItems.RESEARCH_ROCE_GUNPOWDER));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_PLATING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "plating"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("plating", "Plating", ResourceCosts.RESEARCH_ROCE_PLATING, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/iron_chestplate.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_BLADES = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "blades"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("blades", "Blades", ResourceCosts.RESEARCH_ROCE_BLADES, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/iron_sword.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_CIVIL_GUARD = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "civil_guard"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("civil_guard", "Civil Guard", ResourceCosts.RESEARCH_ROCE_CIVIL_GUARD, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/iron_helmet.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_HEAVY_SATCHELS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "heavy_satchels"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("heavy_satchels", "Heavy Satchels", ResourceCosts.RESEARCH_ROCE_HEAVY_SATCHELS, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/bundle.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_DEEP_PICKS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "deep_picks"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("deep_picks", "Deep Picks", ResourceCosts.RESEARCH_ROCE_DEEP_PICKS, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/iron_pickaxe.png"), null));
    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch RESEARCH_ROCE_SHARPENED_AXES = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "sharpened_axes"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("sharpened_axes", "Sharpened Axes", ResourceCosts.RESEARCH_ROCE_SHARPENED_AXES, ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/iron_axe.png"), null));
    public static final ResearchUpgradedWindcallers RESEARCH_UPGRADED_WINDCALLERS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "upgraded_windcallers"), new ResearchUpgradedWindcallers());
    public static final ResearchGolemSmithing RESEARCH_GOLEM_SMITHING = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "golem_smithing"), new ResearchGolemSmithing());
    public static final ResearchSilverfish RESEARCH_SILVERFISH = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "silverfish"), new ResearchSilverfish());
    public static final ResearchSculkAmplifiers RESEARCH_SCULK_AMPLIFIERS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "sculk_amplifiers"), new ResearchSculkAmplifiers());
    public static final ResearchCastleFlag RESEARCH_CASTLE_FLAG = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "castle_flag"), new ResearchCastleFlag());
    public static final ResearchRavagerCavalry RESEARCH_RAVAGER_CAVALRY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ravager_cavalry"), new ResearchRavagerCavalry());
    public static final ResearchBruteShields RESEARCH_BRUTE_SHIELDS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "brute_shields"), new ResearchBruteShields());
    public static final ResearchHoglinCavalry RESEARCH_HOGLIN_CAVALRY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "hoglin_cavalry"), new ResearchHoglinCavalry());
    public static final ResearchHeavyTridents RESEARCH_HEAVY_TRIDENTS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "heavy_tridents"), new ResearchHeavyTridents());
    public static final ResearchGreedyTridents RESEARCH_GREEDY_TRIDENTS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "greedy_tridents"), new ResearchGreedyTridents());
    public static final ResearchCleavingFlails RESEARCH_CLEAVING_FLAILS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "cleaving_flails"), new ResearchCleavingFlails());
    public static final ResearchBlazeFirewall RESEARCH_BLAZE_FIREWALL = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "blaze_firewall"), new ResearchBlazeFirewall());
    public static final ResearchWitherClouds RESEARCH_WITHER_CLOUDS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wither_clouds"), new ResearchWitherClouds());
    public static final ResearchAdvancedPortals RESEARCH_ADVANCED_PORTALS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "advanced_portals"), new ResearchAdvancedPortals());
    public static final ResearchFireResistance RESEARCH_FIRE_RESISTANCE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "fire_resistance"), new ResearchFireResistance());
    public static final ResearchGrandLibrary RESEARCH_GRAND_LIBRARY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "grand_library"), new ResearchGrandLibrary());
    public static final ResearchSuperiorBlacksmith RESEARCH_SUPERIOR_BLACKSMITH = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "superior_blacksmith"), new ResearchSuperiorBlacksmith());
    public static final ResearchSpiderWebs RESEARCH_SPIDER_WEBS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "spider_webs"), new ResearchSpiderWebs());
    public static final ResearchPossession RESEARCH_POSSESSION = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "possession"), new ResearchPossession());
    public static final ResearchBloodlust RESEARCH_BLOODLUST = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bloodlust"), new ResearchBloodlust());
    public static final ResearchCubeMagma RESEARCH_CUBE_MAGMA = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "cube_magma"), new ResearchCubeMagma());
    public static final ResearchSoulFireballs RESEARCH_SOUL_FIREBALLS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "soul_fireballs"), new ResearchSoulFireballs());
    public static final ResearchMarketUpgradeVillager RESEARCH_MARKET_UPGRADE_VILLAGER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "research_market_upgrade_villager"), new ResearchMarketUpgradeVillager());
    public static final ResearchMarketUpgradeMonster RESEARCH_MARKET_UPGRADE_MONSTERS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "research_market_upgrade_monster"), new ResearchMarketUpgradeMonster());
    public static final ResearchMarketUpgradePiglin RESEARCH_MARKET_UPGRADE_PIGLINS = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "research_market_upgrade_piglin"), new ResearchMarketUpgradePiglin());

    public static final ResearchPortalForCivilian RESEARCH_PORTAL_FOR_CIVILIAN = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "portal_for_civilian"), new ResearchPortalForCivilian());
    public static final ResearchPortalForMilitary RESEARCH_PORTAL_FOR_MILITARY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "portal_for_military"), new ResearchPortalForMilitary());
    public static final ResearchPortalForTransport RESEARCH_PORTAL_FOR_TRANSPORT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "portal_for_transport"), new ResearchPortalForTransport());
    public static final ResearchBeaconLevel1 RESEARCH_BEACON_LEVEL_1 = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "beacon_level_1"), new ResearchBeaconLevel1());
    public static final ResearchBeaconLevel2 RESEARCH_BEACON_LEVEL_2 = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "beacon_level_2"), new ResearchBeaconLevel2());
    public static final ResearchBeaconLevel3 RESEARCH_BEACON_LEVEL_3 = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "beacon_level_3"), new ResearchBeaconLevel3());
    public static final ResearchBeaconLevel4 RESEARCH_BEACON_LEVEL_4 = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "beacon_level_4"), new ResearchBeaconLevel4());
    public static final ResearchBeaconLevel5 RESEARCH_BEACON_LEVEL_5 = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "beacon_level_5"), new ResearchBeaconLevel5());

    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_TRANSPORT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_transport"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.TRANSPORT));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_PIERCER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_piercer"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.PIERCER));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_STEAM_CANNON = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_steam_cannon"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.STEAM_CANNON));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_ANCHOR_CARRACK = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_anchor_carrack"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.ANCHOR_CARRACK));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_PIRATE_TRANSPORT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_pirate_transport"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.PIRATE_TRANSPORT));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_FLAME_WARCOG = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_flame_warcog"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.FLAME_WARCOG));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_CATAPULT_GALLEON = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_catapult_galleon"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.CATAPULT_GALLEON));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_RAVEN_LONGBOAT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_raven_longboat"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.RAVEN_LONGBOAT));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_ANCIENT_TRANSPORT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_ancient_transport"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.ANCIENT_TRANSPORT));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_TRIREME = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_trireme"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.TRIREME));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_DROMON = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_dromon"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.DROMON));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_FIRE_GALLEY = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_fire_galley"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.FIRE_GALLEY));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_STEAM_SUBMARINE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_steam_submarine"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.STEAM_SUBMARINE));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_RAIDER_FLAGSHIP = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_raider_flagship"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.RAIDER_FLAGSHIP));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_WITCH_DESTROYER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_witch_destroyer"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.WITCH_DESTROYER));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_NETHER_CRUISER = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_nether_cruiser"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.NETHER_CRUISER));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_ANCIENT_CARAVEL = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_ancient_caravel"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.ANCIENT_CARAVEL));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_DARK_TRANSPORT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_dark_transport"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.DARK_TRANSPORT));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_MONSTER_CANOE = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_monster_canoe"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.MONSTER_CANOE));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_ZOMBIE_SIEGE_SHIP = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_zombie_siege_ship"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.ZOMBIE_SIEGE_SHIP));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_BONE_RAM = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_bone_ram"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.BONE_RAM));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_NETHER_TRANSPORT = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_nether_transport"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.NETHER_TRANSPORT));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_LAVA_GHAST = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_lava_ghast"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.LAVA_GHAST));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_OBSIDIAN_WARSHIP = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_obsidian_warship"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.OBSIDIAN_WARSHIP));
    public static final com.solegendary.reignofnether.roce.ShipProd SHIP_BASTION_FORK = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_bastion_fork"),
            new com.solegendary.reignofnether.roce.ShipProd(com.solegendary.reignofnether.roce.ShipPrototype.Hull.BASTION_FORK));

    private static <T extends ProductionItem> T register(ResourceLocation id, T building) {
        return Registry.register(ReignOfNetherRegistries.PRODUCTION_ITEM, id, building);
    }

    public static void init() {}

    private static final List<ProductionItem> ALL = List.of(
        CREEPER,
        WRAITH,
        SKELETON,
        SKELETON_VANGUARD,
        BOGGED,
        ZOMBIE,
        STRAY,
        HUSK,
        DROWNED,
        SPIDER,
        POISON_SPIDER,
        VILLAGER,
        SLAVE,
        PEASANT,
        DARK_FOOTMAN,
        SHIELD_ARCHER,
        FLAMETHROWER,
        IMMORTAL,
        GLADIATOR,
        KIPCHACK,
        STORM_ROC,
        ORGAN_BALLISTA,
        DEMOLISHER,
        CATAPHRACT,
        PLAGUE_DOCTOR,
        PRIEST,
        MILITIA,
        PHANTOM,
        LAVA_TANK,
        NETHER_GOLEM,
        PIGLIN_MORTAR,
        NETHER_GUARD,
        STEAM_CHARIOT,
        GILDED_TUSKER,
        PIGLIN_TARKAN,
        CORPSE_WAGON,
        ACID_THROWER,
        PIGLIN_DOCTOR,
        FLITTERMASS_SWARM,
        BONECRACK_CRAWLER,
        ABOMINATION,
        CAVE_SPIDER,
        ZOMBIE_BRUTE,
        WAR_BEAR,
        NORDIC_TROOPS,
        AIRSHIP,
        MOUNTED_CATAPULT,
        WAR_WAGON,
        CAMEL_RIDER,
        MOUNTED_CROSSBOWMAN,
        BOOMHAND_GUNNER,
        BOMBARD_CANNON,
        STEAM_TANK,
        STEAM_VANGUARD,
        WIZARD,
        KNIGHT,
        FIELD_MEDIC,
        SCOUT_DOG,
        SCOUT_CAT,
        ZOMBIE_VILLAGER,
        BAT,
        VINDICATOR,
        SWORDMAN,
        RAIDER,
        PILLAGER,
        ROCKET_SOLDIER,
        ASHIGARU,
        IRON_GOLEM,
        WITCH,
        EVOKER,
        WINDCALLER,
        SLIME,
        WARDEN,
        RAVAGER,
        GRUNT,
        STRIDER,
        BABY_HOGLIN,
        BRUTE,
        HEADHUNTER,
        MARAUDER,
        HOGLIN,
        BLAZE,
        WITHER_SKELETON,
        WITHERBORN,
        MAGMA_CUBE,
        GHAST,
        GYRODYNE,
        ROYAL_GUARD,
        ROYAL_GUARD_REVIVE,
        ENCHANTER,
        ENCHANTER_REVIVE,
        NECROMANCER,
        NECROMANCER_REVIVE,
        WRETCHED_WRAITH,
        WRETCHED_WRAITH_REVIVE,
        PIGLIN_MERCHANT,
        PIGLIN_MERCHANT_REVIVE,
        WILDFIRE,
        WILDFIRE_REVIVE,
        ZOMBIE_PIGLIN,
        ZOGLIN,
        ENDERMAN,
        POLAR_BEAR,
        GRIZZLY_BEAR,
        PANDA,
        WOLF,
        LLAMA,
        VILLAGER_LLAMA,
        BEE
    );

    @Nullable
    /** the item whose default cost object this is (tooltips only know the static cost), or null */
    public static ProductionItem byDefaultCost(com.solegendary.reignofnether.resources.ResourceCost cost) {
        for (ProductionItem p : ALL)
            if (p.defaultCost == cost) return p;
        return null;
    }

    public static ProductionItem getProductionItem(EntityType<? extends Mob> entityType) {
        for (ProductionItem prodItem : ALL) {
            String itemName = prodItem.getItemName();
            if (itemName != null && EntityRegistrar.getEntityType(prodItem.getItemName()) == entityType)
                return prodItem;
        }
        return null;
    }

    /** ROCE: the training items of the Ancient units (all but the Peasant) */
    public static java.util.List<com.solegendary.reignofnether.unit.units.ancient.AncientProd> ancient() {
        return java.util.List.of(DARK_FOOTMAN, SHIELD_ARCHER, FLAMETHROWER, IMMORTAL, GLADIATOR, KIPCHACK, STORM_ROC, ORGAN_BALLISTA, DEMOLISHER, CATAPHRACT, PLAGUE_DOCTOR, PRIEST);
    }
}

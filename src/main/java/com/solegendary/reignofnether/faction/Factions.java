package com.solegendary.reignofnether.faction;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.api.ReignOfNetherRegistries;
import com.solegendary.reignofnether.building.Building;
import com.solegendary.reignofnether.building.Buildings;
import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.building.production.IUnitProductionItem;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.keybinds.Keybindings;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.registrars.SoundRegistrar;
import com.solegendary.reignofnether.survival.spawners.IllagerWaveSpawner;
import com.solegendary.reignofnether.survival.spawners.MonsterWaveSpawner;
import com.solegendary.reignofnether.survival.spawners.PiglinWaveSpawner;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.VillagerProd;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.fml.loading.FMLEnvironment;

import java.util.ArrayList;
import java.util.HashMap;

public class Factions {
	
	public static final ArrayList<ResourceLocation> CLASSIC_FACTIONS = new ArrayList<>();
	public static final ArrayList<ResourceLocation> SURVIVAL_FACTIONS = new ArrayList<>();
	public static final ArrayList<ResourceLocation> PLAYABLE_FACTIONS = new ArrayList<>();
	
	public static final HashMap<ResourceLocation, ResourceLocation> ENTITY_FACTION = new HashMap<>();
	
	public static Faction VILLAGERS;
	public static Faction MONSTERS;
	public static Faction PIGLINS;
	public static Faction ILLAGERS;
	public static Faction NEUTRAL;
	public static Faction RANDOM;
	public static Faction NONE;
	
	public static void register() {
		VILLAGERS = register("villagers", new Faction()
			.setWorkerIcon(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/villager.png"))
			.setIcon(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/villager.png"))
			.setSound(SoundRegistrar.VILLAGER_CALM_THEME_SONG.get())
			.setSpawnWave(IllagerWaveSpawner::spawnIllagerWave)
			.setCustomBuildingCondition((cb) -> cb.buildableByVillagers)
		);
		
		MONSTERS = register("monsters", new Faction()
			.setWorkerIcon(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/zombie_villager.png"))
			.setIcon(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/creeper.png"))
			.setSound(SoundRegistrar.MONSTER_CALM_THEME_SONG.get())
			.setSpawnWave(MonsterWaveSpawner::spawnMonsterWave)
			.setCustomBuildingCondition((cb) -> cb.buildableByMonsters)
		);
		
		PIGLINS = register("piglins", new Faction()
			.setWorkerIcon(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/grunt.png"))
			.setIcon(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/grunt.png"))
			.setSpawnWave(IllagerWaveSpawner::spawnIllagerWave)
			.setSound(SoundRegistrar.PIGLIN_CALM_THEME_SONG.get())
			.setCustomBuildingCondition((cb) -> cb.buildableByPiglins)
			.setSpawnWave(PiglinWaveSpawner::spawnPiglinWave)
		);
		
		// ROCE: the Illager faction of the old mod (Slave worker, Great Tent capital, Potato Farm). No title panorama, no survival waves.
		ILLAGERS = register("illagers", new Faction()
			.setWorkerIcon(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/roce_slave.png"))
			.setIcon(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/pillager.png"))
			.setSound(SoundRegistrar.VILLAGER_CALM_THEME_SONG.get())
			.noCubeMap()
		);
		
		NEUTRAL = register("neutral", new Faction()
			.setWorkerIcon(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/sheep.png"))
			.noCubeMap()
		);
		
		RANDOM = register("random", new Faction()
			.setWorkerIcon(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/unknown.png"))
			.setIcon(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/hud/question_mark_bg.png"))
			.setUnplayable()
			.noCubeMap()
		);
		
		NONE = register("none", new Faction()
			.setUnplayable()
			.noCubeMap()
		);
		
		registerUnits();
		registerBuildings();
	}
	
	public static void registerUnits() {
		// Villagers
		registerWorkerEntity(VILLAGERS, EntityRegistrar.VILLAGER_UNIT.get(), ProductionItems.VILLAGER);
		registerEntity(VILLAGERS, EntityRegistrar.MILITIA_UNIT.get(), ProductionItems.VILLAGER);
		registerEntity(VILLAGERS, EntityRegistrar.GYRODYNE_UNIT.get(), ProductionItems.GYRODYNE);
		registerEntity(VILLAGERS, EntityRegistrar.VILLAGER_LLAMA_UNIT.get(), ProductionItems.VILLAGER_LLAMA);
		registerEntity(VILLAGERS, EntityRegistrar.BOOMHAND_GUNNER_UNIT.get(), ProductionItems.BOOMHAND_GUNNER);
		registerEntity(VILLAGERS, EntityRegistrar.BOMBARD_CANNON_UNIT.get(), ProductionItems.BOMBARD_CANNON);
		registerEntity(VILLAGERS, EntityRegistrar.STEAM_TANK_UNIT.get(), ProductionItems.STEAM_TANK);
		registerEntity(VILLAGERS, EntityRegistrar.STEAM_VANGUARD_UNIT.get(), ProductionItems.STEAM_VANGUARD);
		registerEntity(VILLAGERS, EntityRegistrar.WIZARD_UNIT.get(), ProductionItems.WIZARD);
		registerEntity(VILLAGERS, EntityRegistrar.KNIGHT_UNIT.get(), ProductionItems.KNIGHT);
		registerEntity(VILLAGERS, EntityRegistrar.FIELD_MEDIC_UNIT.get(), ProductionItems.FIELD_MEDIC);
		registerScoutEntity(VILLAGERS, EntityRegistrar.SCOUT_DOG_UNIT.get(), ProductionItems.SCOUT_DOG);
		registerEntity(VILLAGERS, EntityRegistrar.SCOUT_CAT_UNIT.get(), ProductionItems.SCOUT_CAT);
		registerEntity(ILLAGERS, EntityRegistrar.VINDICATOR_UNIT.get(), ProductionItems.VINDICATOR);
		registerEntity(VILLAGERS, EntityRegistrar.SWORDMAN_UNIT.get(), ProductionItems.SWORDMAN);
		registerEntity(ILLAGERS, EntityRegistrar.RAIDER_UNIT.get(), ProductionItems.RAIDER);
		registerEntity(ILLAGERS, EntityRegistrar.PILLAGER_UNIT.get(), ProductionItems.PILLAGER);
		registerEntity(VILLAGERS, EntityRegistrar.ROCKET_SOLDIER_UNIT.get(), ProductionItems.ROCKET_SOLDIER);
		registerEntity(VILLAGERS, EntityRegistrar.ASHIGARU_UNIT.get(), ProductionItems.ASHIGARU);
		registerEntity(VILLAGERS, EntityRegistrar.IRON_GOLEM_UNIT.get(), ProductionItems.IRON_GOLEM);
		registerEntity(MONSTERS, EntityRegistrar.WITCH_UNIT.get(), ProductionItems.WITCH);   // ROCE: the Witch is a Horde unit (Witch Hut)
		registerEntity(ILLAGERS, EntityRegistrar.EVOKER_UNIT.get(), ProductionItems.EVOKER);
		registerEntity(ILLAGERS, EntityRegistrar.WINDCALLER_UNIT.get(), ProductionItems.WINDCALLER);
		registerEntity(ILLAGERS, EntityRegistrar.RAVAGER_UNIT.get(), ProductionItems.RAVAGER);
		registerEntity(VILLAGERS, EntityRegistrar.ROYAL_GUARD_UNIT.get(), ProductionItems.ROYAL_GUARD);
		registerEntity(VILLAGERS, EntityRegistrar.ENCHANTER_UNIT.get(), ProductionItems.ENCHANTER);
		
		// Illagers (ROCE)
		registerWorkerEntity(ILLAGERS, EntityRegistrar.SLAVE_UNIT.get(), ProductionItems.SLAVE);
		registerEntity(ILLAGERS, EntityRegistrar.WAR_BEAR_UNIT.get(), ProductionItems.WAR_BEAR);
		registerEntity(ILLAGERS, EntityRegistrar.NORDIC_TROOPS_UNIT.get(), ProductionItems.NORDIC_TROOPS);
		registerEntity(ILLAGERS, EntityRegistrar.AIRSHIP_UNIT.get(), ProductionItems.AIRSHIP);
		registerEntity(ILLAGERS, EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(), ProductionItems.MOUNTED_CATAPULT);
		registerEntity(ILLAGERS, EntityRegistrar.WAR_WAGON_UNIT.get(), ProductionItems.WAR_WAGON);
		registerEntity(ILLAGERS, EntityRegistrar.CAMEL_RIDER_UNIT.get(), ProductionItems.CAMEL_RIDER);
		registerEntity(ILLAGERS, EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT.get(), ProductionItems.MOUNTED_CROSSBOWMAN);

		// Monsters
		registerWorkerEntity(MONSTERS, EntityRegistrar.ZOMBIE_VILLAGER_UNIT.get(), ProductionItems.ZOMBIE_VILLAGER);
		registerScoutEntity(MONSTERS, EntityRegistrar.BAT_UNIT.get(), ProductionItems.BAT);
		registerEntity(MONSTERS, EntityRegistrar.ZOMBIE_UNIT.get(), ProductionItems.ZOMBIE);
		registerEntity(MONSTERS, EntityRegistrar.DROWNED_UNIT.get(), ProductionItems.DROWNED);
		registerEntity(MONSTERS, EntityRegistrar.HUSK_UNIT.get(), ProductionItems.HUSK);
		registerEntity(MONSTERS, EntityRegistrar.SKELETON_UNIT.get(), ProductionItems.SKELETON);
		registerEntity(MONSTERS, EntityRegistrar.BOGGED_UNIT.get(), ProductionItems.BOGGED);
		registerEntity(MONSTERS, EntityRegistrar.STRAY_UNIT.get(), ProductionItems.STRAY);
		registerEntity(MONSTERS, EntityRegistrar.SKELETON_VANGUARD_UNIT.get(), ProductionItems.SKELETON_VANGUARD);
		registerEntity(MONSTERS, EntityRegistrar.SPIDER_UNIT.get(), ProductionItems.SPIDER);
		registerEntity(MONSTERS, EntityRegistrar.POISON_SPIDER_UNIT.get(), ProductionItems.POISON_SPIDER);
		registerEntity(MONSTERS, EntityRegistrar.CREEPER_UNIT.get(), ProductionItems.CREEPER);
		registerEntity(MONSTERS, EntityRegistrar.WRAITH_UNIT.get(), ProductionItems.WRAITH);
		registerEntity(MONSTERS, EntityRegistrar.SLIME_UNIT.get(), ProductionItems.SLIME);
		registerEntity(MONSTERS, EntityRegistrar.WARDEN_UNIT.get(), ProductionItems.WARDEN);
		registerEntity(MONSTERS, EntityRegistrar.ZOMBIE_PIGLIN_UNIT.get(), ProductionItems.ZOMBIE_PIGLIN);
		registerEntity(MONSTERS, EntityRegistrar.ZOGLIN_UNIT.get(), ProductionItems.ZOGLIN);
		registerEntity(MONSTERS, EntityRegistrar.NECROMANCER_UNIT.get(), ProductionItems.NECROMANCER);
		registerEntity(MONSTERS, EntityRegistrar.WRETCHED_WRAITH_UNIT.get(), ProductionItems.WRETCHED_WRAITH);
		registerEntity(MONSTERS, EntityRegistrar.SILVERFISH_UNIT.get());
		registerEntity(MONSTERS, EntityRegistrar.PHANTOM_UNIT.get(), ProductionItems.PHANTOM);
		registerEntity(MONSTERS, EntityRegistrar.CORPSE_WAGON_UNIT.get(), ProductionItems.CORPSE_WAGON);
		registerEntity(MONSTERS, EntityRegistrar.ACID_THROWER_UNIT.get(), ProductionItems.ACID_THROWER);
		registerEntity(MONSTERS, EntityRegistrar.FLITTERMASS_SWARM_UNIT.get(), ProductionItems.FLITTERMASS_SWARM);
		registerEntity(MONSTERS, EntityRegistrar.BONECRACK_CRAWLER_UNIT.get(), ProductionItems.BONECRACK_CRAWLER);
		registerEntity(MONSTERS, EntityRegistrar.ABOMINATION_UNIT.get(), ProductionItems.ABOMINATION);
		registerEntity(MONSTERS, EntityRegistrar.CAVE_SPIDER_UNIT.get(), ProductionItems.CAVE_SPIDER);
		registerEntity(MONSTERS, EntityRegistrar.ZOMBIE_BRUTE_UNIT.get(), ProductionItems.ZOMBIE_BRUTE);
		
		// Piglins
		registerWorkerEntity(PIGLINS, EntityRegistrar.GRUNT_UNIT.get(), ProductionItems.GRUNT);
		registerEntity(PIGLINS, EntityRegistrar.STRIDER_UNIT.get(), ProductionItems.STRIDER);
		registerScoutEntity(PIGLINS, EntityRegistrar.BABY_HOGLIN_UNIT.get(), ProductionItems.BABY_HOGLIN);
		registerEntity(PIGLINS, EntityRegistrar.BRUTE_UNIT.get(), ProductionItems.BRUTE);
		registerEntity(PIGLINS, EntityRegistrar.PIGLIN_DOCTOR_UNIT.get(), ProductionItems.PIGLIN_DOCTOR);
		registerEntity(PIGLINS, EntityRegistrar.HEADHUNTER_UNIT.get(), ProductionItems.HEADHUNTER);
		registerEntity(PIGLINS, EntityRegistrar.MARAUDER_UNIT.get(), ProductionItems.MARAUDER);
		registerEntity(PIGLINS, EntityRegistrar.HOGLIN_UNIT.get(), ProductionItems.HOGLIN);
		registerEntity(PIGLINS, EntityRegistrar.BLAZE_UNIT.get(), ProductionItems.BLAZE);
		registerEntity(PIGLINS, EntityRegistrar.WITHER_SKELETON_UNIT.get(), ProductionItems.WITHER_SKELETON);
		registerEntity(PIGLINS, EntityRegistrar.MAGMA_CUBE_UNIT.get(), ProductionItems.MAGMA_CUBE);
		registerEntity(PIGLINS, EntityRegistrar.GHAST_UNIT.get(), ProductionItems.GHAST);
		registerEntity(PIGLINS, EntityRegistrar.PIGLIN_MERCHANT_UNIT.get(), ProductionItems.PIGLIN_MERCHANT);
		registerEntity(PIGLINS, EntityRegistrar.WILDFIRE_UNIT.get(), ProductionItems.WILDFIRE);
		//registerEntity(PIGLINS, EntityRegistrar.WITHERBORN_UNIT.get(), ProductionItems.WITHERBORN);
		registerEntity(PIGLINS, EntityRegistrar.ARMOURED_HOGLIN_UNIT.get());
		registerEntity(PIGLINS, EntityRegistrar.LAVA_TANK_UNIT.get(), ProductionItems.LAVA_TANK);
		registerEntity(PIGLINS, EntityRegistrar.NETHER_GOLEM_UNIT.get(), ProductionItems.NETHER_GOLEM);
		registerEntity(PIGLINS, EntityRegistrar.PIGLIN_MORTAR_UNIT.get(), ProductionItems.PIGLIN_MORTAR);
		registerEntity(PIGLINS, EntityRegistrar.NETHER_GUARD_UNIT.get(), ProductionItems.NETHER_GUARD);
		registerEntity(VILLAGERS, EntityRegistrar.STEAM_CHARIOT_UNIT.get(), ProductionItems.STEAM_CHARIOT);
		registerEntity(PIGLINS, EntityRegistrar.GILDED_TUSKER_UNIT.get(), ProductionItems.GILDED_TUSKER);
		registerEntity(PIGLINS, EntityRegistrar.PIGLIN_TARKAN_UNIT.get(), ProductionItems.PIGLIN_TARKAN);
		
		// ROCE: the fleets (built by their shipyards, or spawned from the sandbox)
		registerEntity(VILLAGERS, EntityRegistrar.SHIP_TRANSPORT.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_TRANSPORT);
		registerEntity(VILLAGERS, EntityRegistrar.SHIP_PIERCER.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_PIERCER);
		registerEntity(VILLAGERS, EntityRegistrar.SHIP_STEAM_CANNON.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_STEAM_CANNON);
		registerEntity(VILLAGERS, EntityRegistrar.SHIP_ANCHOR_CARRACK.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_ANCHOR_CARRACK);
		registerEntity(VILLAGERS, EntityRegistrar.SHIP_STEAM_SUBMARINE.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_STEAM_SUBMARINE);
		registerEntity(ILLAGERS, EntityRegistrar.SHIP_PIRATE_TRANSPORT.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_PIRATE_TRANSPORT);
		registerEntity(ILLAGERS, EntityRegistrar.SHIP_FLAME_WARCOG.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_FLAME_WARCOG);
		registerEntity(ILLAGERS, EntityRegistrar.SHIP_CATAPULT_GALLEON.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_CATAPULT_GALLEON);
		registerEntity(ILLAGERS, EntityRegistrar.SHIP_RAVEN_LONGBOAT.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_RAVEN_LONGBOAT);
		registerEntity(ILLAGERS, EntityRegistrar.SHIP_RAIDER_FLAGSHIP.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_RAIDER_FLAGSHIP);
		registerEntity(MONSTERS, EntityRegistrar.SHIP_DARK_TRANSPORT.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_DARK_TRANSPORT);
		registerEntity(MONSTERS, EntityRegistrar.SHIP_MONSTER_CANOE.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_MONSTER_CANOE);
		registerEntity(MONSTERS, EntityRegistrar.SHIP_ZOMBIE_SIEGE_SHIP.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_ZOMBIE_SIEGE_SHIP);
		registerEntity(MONSTERS, EntityRegistrar.SHIP_BONE_RAM.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_BONE_RAM);
		registerEntity(MONSTERS, EntityRegistrar.SHIP_WITCH_DESTROYER.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_WITCH_DESTROYER);
		registerEntity(PIGLINS, EntityRegistrar.SHIP_NETHER_TRANSPORT.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_NETHER_TRANSPORT);
		registerEntity(PIGLINS, EntityRegistrar.SHIP_LAVA_GHAST.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_LAVA_GHAST);
		registerEntity(PIGLINS, EntityRegistrar.SHIP_OBSIDIAN_WARSHIP.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_OBSIDIAN_WARSHIP);
		registerEntity(PIGLINS, EntityRegistrar.SHIP_BASTION_FORK.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_BASTION_FORK);
		registerEntity(PIGLINS, EntityRegistrar.SHIP_NETHER_CRUISER.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_NETHER_CRUISER);

		// Neutral
		registerEntity(NEUTRAL, EntityRegistrar.ENDERMAN_UNIT.get(), ProductionItems.ENDERMAN);
		registerEntity(NEUTRAL, EntityRegistrar.POLAR_BEAR_UNIT.get(), ProductionItems.POLAR_BEAR);
		registerEntity(NEUTRAL, EntityRegistrar.GRIZZLY_BEAR_UNIT.get(), ProductionItems.GRIZZLY_BEAR);
		registerEntity(NEUTRAL, EntityRegistrar.PANDA_UNIT.get(), ProductionItems.PANDA);
		registerEntity(NEUTRAL, EntityRegistrar.WOLF_UNIT.get(), ProductionItems.WOLF);
		registerEntity(NEUTRAL, EntityRegistrar.LLAMA_UNIT.get(), ProductionItems.LLAMA);
		registerEntity(NEUTRAL, EntityRegistrar.BEE_UNIT.get(), ProductionItems.BEE);
	}
	
	
	public static void registerBuildings() {
		// Monsters
		// ROCE: The Horde menu follows the old mod (docs/BUILDING_NAMES.md); Altar of Darkness, Monster Market (and the Nether Infernal Portal, Piglin Market) stay registered but out of the menu.
		registerStartBuilding(MONSTERS, Buildings.MAUSOLEUM, Keybindings.abilitySlot1);
		registerBuildings(MONSTERS, Buildings.SPRUCE_STOCKPILE, Keybindings.abilitySlot2);
		registerBuildings(MONSTERS, Buildings.SCULK_CATALYST, Keybindings.abilitySlot3);
		registerBuildings(MONSTERS, Buildings.PUMPKIN_FARM, Keybindings.abilitySlot4);
		registerBuildings(MONSTERS, Buildings.DARK_WATCHTOWER, Keybindings.abilitySlot5);
		registerBuildings(MONSTERS, Buildings.GRAVEYARD, Keybindings.abilitySlot6);
		registerBuildings(MONSTERS, Buildings.DUNGEON, Keybindings.abilitySlot7);
		registerBuildings(MONSTERS, Buildings.SWAMP_NEST, Keybindings.abilitySlot8);
		registerBuilding(MONSTERS, Buildings.SPIDER_LAIR);
		registerBuilding(MONSTERS, Buildings.SLIME_PIT);
		registerBuildings(MONSTERS, Buildings.LABORATORY, Keybindings.abilitySlot10);
		registerBuildings(MONSTERS, Buildings.STRONGHOLD, Keybindings.hotkey2);
		registerBuilding(MONSTERS, Buildings.ALTAR_OF_DARKNESS);
		registerBuildings(MONSTERS, Buildings.SPRUCE_BRIDGE, Keybindings.hotkey4);
		registerBuildings(MONSTERS, Buildings.BREW_STATION, Keybindings.hotkey3);
		registerBuildings(MONSTERS, Buildings.BONE_PIT, Keybindings.hotkey5);
		registerBuildings(MONSTERS, Buildings.BLIGHT_FORGE, Keybindings.hotkey6);
		registerBuildings(MONSTERS, Buildings.CRYPT, Keybindings.hotkey7);
		registerBuildings(MONSTERS, Buildings.HORDE_WITCH_HUT, Keybindings.hotkey8);
		registerBuildings(MONSTERS, Buildings.HAUNTED_HOUSE);
		registerBuildings(MONSTERS, Buildings.HAUNTED_SHIPYARD, Keybindings.hotkey9);
		
		registerBuilding(MONSTERS, Buildings.MONSTER_MARKET);
		registerBuildings(MONSTERS, Buildings.BEACON);
		
		//Piglins
		registerStartBuilding(PIGLINS, Buildings.CENTRAL_PORTAL, Keybindings.abilitySlot1);
		registerBuildings(PIGLINS, Buildings.PORTAL_BASIC, Keybindings.abilitySlot2);
		registerBuildings(PIGLINS, Buildings.NETHERWART_FARM, Keybindings.abilitySlot3);
		registerBuildings(PIGLINS, Buildings.BASTION, Keybindings.abilitySlot4);
		registerBuildings(PIGLINS, Buildings.HOGLIN_STABLES, Keybindings.abilitySlot5);
		registerBuildings(PIGLINS, Buildings.FLAME_SANCTUARY, Keybindings.abilitySlot6);
		registerBuildings(PIGLINS, Buildings.WITHER_SHRINE, Keybindings.abilitySlot7);
		registerBuildings(PIGLINS, Buildings.BASALT_SPRINGS, Keybindings.abilitySlot8);
		registerBuildings(PIGLINS, Buildings.FORTRESS, Keybindings.abilitySlot9);
		registerBuildings(PIGLINS, Buildings.WAR_DEPOT, Keybindings.hotkey3);
		registerBuildings(PIGLINS, Buildings.BASTION_SHIPYARD, Keybindings.hotkey5);
		registerBuilding(PIGLINS, Buildings.INFERNAL_PORTAL);
		registerBuildings(PIGLINS, Buildings.BLACKSTONE_BRIDGE, Keybindings.hotkey4);
		registerBuilding(PIGLINS, Buildings.PIGLIN_MARKET);
		registerBuildings(PIGLINS, Buildings.BEACON);
		registerBuilding(PIGLINS, Buildings.PORTAL_CIVILIAN);
		registerBuilding(PIGLINS, Buildings.PORTAL_POCKET);
		registerBuilding(PIGLINS, Buildings.PORTAL_MILITARY);
		registerBuilding(PIGLINS, Buildings.PORTAL_TRANSPORT);
		
		//VillagersFaction
		// ROCE: the Villager build menu has only the old mod's Villager buildings (docs/BUILDING_NAMES.md).
		registerStartBuilding(VILLAGERS, Buildings.TOWN_CENTRE, Keybindings.abilitySlot1);
		registerBuildings(VILLAGERS, Buildings.OAK_STOCKPILE, Keybindings.abilitySlot2);
		registerBuildings(VILLAGERS, Buildings.VILLAGER_HOUSE, Keybindings.abilitySlot3);
		registerBuildings(VILLAGERS, Buildings.GOVERNOR_CENTER, Keybindings.abilitySlot4);
		registerBuildings(VILLAGERS, Buildings.WATCHTOWER, Keybindings.abilitySlot5);
		registerBuildings(VILLAGERS, Buildings.BARRACKS, Keybindings.abilitySlot6);
		registerBuildings(VILLAGERS, Buildings.BLACKSMITH, Keybindings.abilitySlot7);
		registerBuildings(VILLAGERS, Buildings.STABLE, Keybindings.abilitySlot8);
		registerBuildings(VILLAGERS, Buildings.WAR_WORKSHOP, Keybindings.abilitySlot9);
		registerBuildings(VILLAGERS, Buildings.LIBRARY, Keybindings.abilitySlot10);
		registerBuildings(VILLAGERS, Buildings.CASTLE, Keybindings.hotkey2);
		registerBuildings(VILLAGERS, Buildings.OAK_BRIDGE, Keybindings.hotkey4);
		registerBuildings(VILLAGERS, Buildings.WHEAT_FARM, Keybindings.hotkey3);
		registerBuildings(VILLAGERS, Buildings.IRON_GOLEM_BUILDING, Keybindings.hotkey9);
		registerBuildings(VILLAGERS, Buildings.SHIPYARD, Keybindings.hotkey5);
		// ROCE: RoN Villager buildings that the old mod's Villager faction does not have: kept (old saves, other code) but out of the menu for now
		registerBuilding(VILLAGERS, Buildings.WITCH_HUT);
		registerBuilding(VILLAGERS, Buildings.ARCANE_TOWER);
		registerBuilding(VILLAGERS, Buildings.SHRINE_OF_PROSPERITY);
		registerBuilding(VILLAGERS, Buildings.VILLAGER_MARKET);
		registerBuilding(VILLAGERS, Buildings.GUARD_TOWER);
		registerBuildings(VILLAGERS, Buildings.BEACON);
		
		// Illagers (ROCE): names in docs/BUILDING_NAMES.md
		registerStartBuilding(ILLAGERS, Buildings.GREAT_TENT, Keybindings.abilitySlot1);
		registerBuildings(ILLAGERS, Buildings.ILLAGER_STOCKPILE, Keybindings.abilitySlot2);
		registerBuildings(ILLAGERS, Buildings.ILLAGER_TENT, Keybindings.abilitySlot3);
		registerBuildings(ILLAGERS, Buildings.LOOT_MARKET, Keybindings.abilitySlot4);
		registerBuildings(ILLAGERS, Buildings.OUTPOST, Keybindings.abilitySlot5);
		registerBuildings(ILLAGERS, Buildings.WAR_CAMP, Keybindings.abilitySlot6);
		registerBuildings(ILLAGERS, Buildings.FORGE_TENT, Keybindings.abilitySlot7);
		registerBuildings(ILLAGERS, Buildings.BEAST_PEN, Keybindings.abilitySlot8);
		registerBuildings(ILLAGERS, Buildings.SIEGE_CAMP, Keybindings.abilitySlot9);
		registerBuildings(ILLAGERS, Buildings.SHAMAN_HUT, Keybindings.abilitySlot10);
		registerBuildings(ILLAGERS, Buildings.WOODLAND_MANSION, Keybindings.hotkey2);
		registerBuildings(ILLAGERS, Buildings.POTATO_FARM, Keybindings.hotkey3);
		registerBuildings(ILLAGERS, Buildings.PIRATE_DOCK, Keybindings.hotkey4);

		//Neutral
		registerBuildings(NEUTRAL, Buildings.CAPTURABLE_BEACON, Keybindings.abilitySlot1);
		registerBuildings(NEUTRAL, Buildings.HEALING_FOUNTAIN, Keybindings.abilitySlot2);
		registerBuildings(NEUTRAL, Buildings.END_PORTAL, Keybindings.abilitySlot3);
		registerBuildings(NEUTRAL, Buildings.NEUTRAL_TRANSPORT_PORTAL, Keybindings.abilitySlot4);
		for (Building scenery : Buildings.SCENERY)          // ROCE: no buttons of their own, the building panel lists them
			registerBuilding(NEUTRAL, scenery);

		/*
		if (FMLEnvironment.dist.isClient())
			for (ResourceLocation faction : PLAYABLE_FACTIONS) {
				getFaction(faction).addCustomBuildings();
			}
		 */
	}
	
	public static Faction register(String name, Faction faction) {
		ResourceLocation key = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, name);
		if (faction.hasCubeMap)
			CLASSIC_FACTIONS.add(key);
		if (faction.playable)
			PLAYABLE_FACTIONS.add(key);
		if (faction.spawnWave != null)
			SURVIVAL_FACTIONS.add(key);
		faction = register(key, faction).setKey(key);
		return faction;
	}
	
	public static <T extends Faction> T register(ResourceLocation key, T faction) {
		return Registry.register(ReignOfNetherRegistries.FACTIONS, key, faction);
	}
	
	public static void registerStartBuilding(Faction faction, Building building, Keybinding key) {
		registerBuildings(faction, building, key);
		faction.capitolBuilding = ReignOfNetherRegistries.BUILDING.getKey(building);
	}
	
	public static void registerBuildings(Faction faction, Building building, Keybinding key) {
		building.setFaction(faction.key);
		if (FMLEnvironment.dist.isClient())
			faction.addBuilding(building, key);
	}
	
	public static void registerBuilding(Faction faction, Building building) {
		building.setFaction(faction.key);
	}
	
	public static <T extends IUnitProductionItem> void registerWorkerEntity(Faction faction, EntityType<? extends Unit> unit, T productionItem) {
		registerEntity(faction, unit, productionItem);
		faction.setWorkerEntityType(unit);
	}
	
	public static <T extends IUnitProductionItem> void registerScoutEntity(Faction faction, EntityType<? extends Unit> unit, T productionItem) {
		registerEntity(faction, unit, productionItem);
		faction.setScoutEntityType(unit);
	}
	
	public static <T extends IUnitProductionItem> void registerEntity(Faction faction, EntityType<? extends Unit> unit, T productionItem) {
		if (FMLEnvironment.dist.isClient())
			if (unit == EntityRegistrar.MILITIA_UNIT.get())
				faction.addEntityButton(((VillagerProd) productionItem).getMilitiaPlaceButton());
			else
				faction.addEntityButton(productionItem.getPlaceButton());
		ENTITY_FACTION.put(EntityType.getKey(unit), faction.key);
	}
	
	public static void registerEntity(Faction faction, EntityType<? extends Unit> unit) {
		ENTITY_FACTION.put(EntityType.getKey(unit), faction.key);
	}
	
	public static void registerBuildings(Faction faction, Building building) {
		registerBuildings(faction, building, null);
	}
	
	public static Faction getFaction(ResourceLocation pKey) {
		if (pKey == null) return Factions.NONE;
		Faction faction = ReignOfNetherRegistries.FACTIONS.get(pKey);
		if (faction == null) return Factions.NONE;
		return faction; 
	}
	
	public static Faction getFaction(Unit unit) {
		return getFaction(ENTITY_FACTION.get(EntityType.getKey(((Entity) unit).getType())));
	}
	
	public static Faction getFaction(int id) {
		Faction faction = ReignOfNetherRegistries.FACTIONS.byId(id);
		if (faction == null) return Factions.NONE;
		return faction;
	}

	
	public static ResourceLocation getKey(Faction faction) {
		return ReignOfNetherRegistries.FACTIONS.getKey(faction);
	}
}

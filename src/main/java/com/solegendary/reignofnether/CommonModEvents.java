package com.solegendary.reignofnether;

import com.solegendary.reignofnether.registrars.BlockRegistrar;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.registrars.ItemRegistrar;
import com.solegendary.reignofnether.registrars.PacketHandler;
import com.solegendary.reignofnether.unit.UnitChunkTickets;
import com.solegendary.reignofnether.unit.units.monsters.*;
import com.solegendary.reignofnether.unit.units.neutral.*;
import com.solegendary.reignofnether.unit.units.piglins.*;
import com.solegendary.reignofnether.unit.units.villagers.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = ReignOfNether.MOD_ID, bus = Bus.MOD)
public class CommonModEvents {

    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event) {
        // ROCE: the shipyards' barrels exist only once blocks are registered, after the buildings are created
        event.enqueueWork(() -> {
            com.solegendary.reignofnether.building.Buildings.PIRATE_DOCK.portraitBlock = com.solegendary.reignofnether.registrars.BlockRegistrar.DARK_OAK_PORT_BARREL.get();
            com.solegendary.reignofnether.building.Buildings.HAUNTED_SHIPYARD.portraitBlock = com.solegendary.reignofnether.registrars.BlockRegistrar.ACACIA_PORT_BARREL.get();
            com.solegendary.reignofnether.building.Buildings.BASTION_SHIPYARD.portraitBlock = com.solegendary.reignofnether.registrars.BlockRegistrar.CRIMSON_PORT_BARREL.get();
        });
        event.enqueueWork(PacketHandler::init);
        event.enqueueWork(UnitChunkTickets::registerLoadingCallback);
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent evt) {
        evt.put(EntityRegistrar.POLAR_BEAR_UNIT.get(), PolarBearUnit.createAttributes().build());
        evt.put(EntityRegistrar.GRIZZLY_BEAR_UNIT.get(), GrizzlyBearUnit.createAttributes().build());
        evt.put(EntityRegistrar.PANDA_UNIT.get(), PandaUnit.createAttributes().build());
        evt.put(EntityRegistrar.WOLF_UNIT.get(), WolfUnit.createAttributes().build());
        evt.put(EntityRegistrar.LLAMA_UNIT.get(), LlamaUnit.createAttributes().build());
        evt.put(EntityRegistrar.VILLAGER_LLAMA_UNIT.get(), VillagerLlamaUnit.createAttributes().build());
        evt.put(EntityRegistrar.BEE_UNIT.get(), BeeUnit.createAttributes().build());
        evt.put(EntityRegistrar.PHANTOM_SUMMON.get(), PhantomSummon.createAttributes().build());
        evt.put(EntityRegistrar.ZOMBIE_UNIT.get(), ZombieUnit.createAttributes().build());
        evt.put(EntityRegistrar.ZOMBIE_PIGLIN_UNIT.get(), ZombiePiglinUnit.createAttributes().build());
        evt.put(EntityRegistrar.ZOGLIN_UNIT.get(), ZoglinUnit.createAttributes().build());
        evt.put(EntityRegistrar.SKELETON_UNIT.get(), SkeletonUnit.createAttributes().build());
        evt.put(EntityRegistrar.HUSK_UNIT.get(), HuskUnit.createAttributes().build());
        evt.put(EntityRegistrar.DROWNED_UNIT.get(), DrownedUnit.createAttributes().build());
        evt.put(EntityRegistrar.STRAY_UNIT.get(), StrayUnit.createAttributes().build());
        evt.put(EntityRegistrar.BOGGED_UNIT.get(), BoggedUnit.createAttributes().build());
        evt.put(EntityRegistrar.SKELETON_VANGUARD_UNIT.get(), SkeletonVanguardUnit.createAttributes().build());
        evt.put(EntityRegistrar.CREEPER_UNIT.get(), CreeperUnit.createAttributes().build());
        evt.put(EntityRegistrar.SPIDER_UNIT.get(), SpiderUnit.createAttributes().build());
        evt.put(EntityRegistrar.POISON_SPIDER_UNIT.get(), SpiderUnit.createAttributes().build());
        evt.put(EntityRegistrar.WRAITH_UNIT.get(), WraithUnit.createAttributes().build());
        evt.put(EntityRegistrar.VILLAGER_UNIT.get(), VillagerUnit.createAttributes().build());
        evt.put(EntityRegistrar.SLAVE_UNIT.get(), VillagerUnit.createAttributes().build());
        evt.put(EntityRegistrar.DARK_FOOTMAN_UNIT.get(), com.solegendary.reignofnether.unit.units.ancient.DarkFootmanUnit.createAttributes().build());
        evt.put(EntityRegistrar.SHIELD_ARCHER_UNIT.get(), com.solegendary.reignofnether.unit.units.ancient.ShieldArcherUnit.createAttributes().build());
        evt.put(EntityRegistrar.FLAMETHROWER_UNIT.get(), com.solegendary.reignofnether.unit.units.ancient.FlamethrowerUnit.createAttributes().build());
        evt.put(EntityRegistrar.IMMORTAL_UNIT.get(), com.solegendary.reignofnether.unit.units.ancient.ImmortalUnit.createAttributes().build());
        evt.put(EntityRegistrar.GLADIATOR_UNIT.get(), com.solegendary.reignofnether.unit.units.ancient.GladiatorUnit.createAttributes().build());
        evt.put(EntityRegistrar.KIPCHACK_UNIT.get(), com.solegendary.reignofnether.unit.units.ancient.KipchackUnit.createAttributes().build());
        evt.put(EntityRegistrar.STORM_ROC_UNIT.get(), com.solegendary.reignofnether.unit.units.ancient.StormRocUnit.createAttributes().build());
        evt.put(EntityRegistrar.ORGAN_BALLISTA_UNIT.get(), com.solegendary.reignofnether.unit.units.ancient.OrganBallistaUnit.createAttributes().build());
        evt.put(EntityRegistrar.DEMOLISHER_UNIT.get(), com.solegendary.reignofnether.unit.units.ancient.DemolisherUnit.createAttributes().build());
        evt.put(EntityRegistrar.CATAPHRACT_UNIT.get(), com.solegendary.reignofnether.unit.units.ancient.CataphractUnit.createAttributes().build());
        evt.put(EntityRegistrar.PLAGUE_DOCTOR_UNIT.get(), com.solegendary.reignofnether.unit.units.ancient.PlagueDoctorUnit.createAttributes().build());
        evt.put(EntityRegistrar.PRIEST_UNIT.get(), com.solegendary.reignofnether.unit.units.ancient.PriestUnit.createAttributes().build());
        evt.put(EntityRegistrar.PEASANT_UNIT.get(), VillagerUnit.createAttributes().build());
        evt.put(EntityRegistrar.DARK_SHEEP.get(), com.solegendary.reignofnether.unit.units.ancient.DarkSheep.createDarkSheepAttributes().build());
        evt.put(EntityRegistrar.SCOUT_DOG_UNIT.get(), ScoutDogUnit.createAttributes().build());
        evt.put(EntityRegistrar.SCOUT_CAT_UNIT.get(), ScoutCatUnit.createAttributes().build());
        evt.put(EntityRegistrar.MILITIA_UNIT.get(), MilitiaUnit.createAttributes().build());
        evt.put(EntityRegistrar.PHANTOM_UNIT.get(), com.solegendary.reignofnether.unit.units.monsters.PhantomUnit.createAttributes().build());
        evt.put(EntityRegistrar.LAVA_TANK_UNIT.get(), com.solegendary.reignofnether.unit.units.piglins.LavaTankUnit.createAttributes().build());
        evt.put(EntityRegistrar.NETHER_GOLEM_UNIT.get(), com.solegendary.reignofnether.unit.units.piglins.NetherGolemUnit.createAttributes().build());
        evt.put(EntityRegistrar.PIGLIN_MORTAR_UNIT.get(), com.solegendary.reignofnether.unit.units.piglins.PiglinMortarUnit.createAttributes().build());
        evt.put(EntityRegistrar.NETHER_GUARD_UNIT.get(), com.solegendary.reignofnether.unit.units.piglins.NetherGuardUnit.createAttributes().build());
        evt.put(EntityRegistrar.STEAM_CHARIOT_UNIT.get(), com.solegendary.reignofnether.unit.units.villagers.SteamChariotUnit.createAttributes().build());
        evt.put(EntityRegistrar.GILDED_TUSKER_UNIT.get(), com.solegendary.reignofnether.unit.units.piglins.GildedTuskerUnit.createAttributes().build());
        evt.put(EntityRegistrar.PIGLIN_TARKAN_UNIT.get(), com.solegendary.reignofnether.unit.units.piglins.PiglinTarkanUnit.createAttributes().build());
        evt.put(EntityRegistrar.PIGLIN_DOCTOR_UNIT.get(), com.solegendary.reignofnether.unit.units.piglins.PiglinDoctorUnit.createAttributes().build());
        evt.put(EntityRegistrar.HEALING_WARD.get(), AbstractTotem.createAttributes().build());
        evt.put(EntityRegistrar.SCOUT_EYE.get(), com.solegendary.reignofnether.entities.ScoutEye.createEyeAttributes().build());
        evt.put(EntityRegistrar.ACID_THROWER_UNIT.get(), com.solegendary.reignofnether.unit.units.monsters.AcidThrowerUnit.createAttributes().build());
        evt.put(EntityRegistrar.CORPSE_WAGON_UNIT.get(), com.solegendary.reignofnether.unit.units.monsters.CorpseWagonUnit.createAttributes().build());
        evt.put(EntityRegistrar.FLITTERMASS_SWARM_UNIT.get(), com.solegendary.reignofnether.unit.units.monsters.FlittermassSwarmUnit.createAttributes().build());
        evt.put(EntityRegistrar.BONECRACK_CRAWLER_UNIT.get(), com.solegendary.reignofnether.unit.units.monsters.BonecrackCrawlerUnit.createAttributes().build());
        evt.put(EntityRegistrar.ABOMINATION_UNIT.get(), com.solegendary.reignofnether.unit.units.monsters.AbominationUnit.createAttributes().build());
        evt.put(EntityRegistrar.CAVE_SPIDER_UNIT.get(), com.solegendary.reignofnether.unit.units.monsters.CaveSpiderUnit.createAttributes().build());
        evt.put(EntityRegistrar.ZOMBIE_BRUTE_UNIT.get(), com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit.createAttributes().build());
        evt.put(EntityRegistrar.WAR_BEAR_UNIT.get(), com.solegendary.reignofnether.unit.units.illagers.WarBearUnit.createAttributes().build());
        evt.put(EntityRegistrar.NORDIC_TROOPS_UNIT.get(), com.solegendary.reignofnether.unit.units.illagers.NordicTroopsUnit.createAttributes().build());
        for (var hull : com.solegendary.reignofnether.roce.ShipPrototype.Hull.values())
            evt.put(com.solegendary.reignofnether.roce.ShipPrototypeCommand.type(hull), com.solegendary.reignofnether.roce.ShipPrototype.createAttributes(hull).build());
        evt.put(EntityRegistrar.AIRSHIP_UNIT.get(), com.solegendary.reignofnether.unit.units.illagers.AirshipUnit.createAttributes().build());
        evt.put(EntityRegistrar.WAR_WAGON_UNIT.get(), com.solegendary.reignofnether.unit.units.illagers.WarWagonUnit.createAttributes().build());
        evt.put(EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(), com.solegendary.reignofnether.unit.units.illagers.MountedCatapultUnit.createAttributes().build());
        evt.put(EntityRegistrar.CAMEL_RIDER_UNIT.get(), com.solegendary.reignofnether.unit.units.illagers.CamelRiderUnit.createAttributes().build());
        evt.put(EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT.get(), com.solegendary.reignofnether.unit.units.illagers.MountedCrossbowmanUnit.createAttributes().build());
        evt.put(EntityRegistrar.BOOMHAND_GUNNER_UNIT.get(), BoomhandGunnerUnit.createAttributes().build());
        evt.put(EntityRegistrar.BOMBARD_CANNON_UNIT.get(), BombardCannonUnit.createAttributes().build());
        evt.put(EntityRegistrar.STEAM_TANK_UNIT.get(), com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit.createAttributes().build());
        evt.put(EntityRegistrar.STEAM_VANGUARD_UNIT.get(), com.solegendary.reignofnether.unit.units.villagers.SteamVanguardUnit.createAttributes().build());
        evt.put(EntityRegistrar.WIZARD_UNIT.get(), WizardUnit.createAttributes().build());
        evt.put(EntityRegistrar.KNIGHT_UNIT.get(), KnightUnit.createAttributes().build());
        evt.put(EntityRegistrar.FIELD_MEDIC_UNIT.get(), FieldMedicUnit.createAttributes().build());
        evt.put(EntityRegistrar.TEMPORARY_MILITIA_UNIT.get(), MilitiaUnit.createAttributes().build());
        evt.put(EntityRegistrar.ZOMBIE_VILLAGER_UNIT.get(), ZombieVillagerUnit.createAttributes().build());
        evt.put(EntityRegistrar.BAT_UNIT.get(), BatUnit.createAttributes().build());
        evt.put(EntityRegistrar.PILLAGER_UNIT.get(), PillagerUnit.createAttributes().build());
        evt.put(EntityRegistrar.ROCKET_SOLDIER_UNIT.get(), RocketSoldierUnit.createAttributes().build());
        evt.put(EntityRegistrar.ASHIGARU_UNIT.get(), AshigaruUnit.createAttributes().build());
        evt.put(EntityRegistrar.VINDICATOR_UNIT.get(), VindicatorUnit.createAttributes().build());
        evt.put(EntityRegistrar.SWORDMAN_UNIT.get(), SwordmanUnit.createAttributes().build());
        evt.put(EntityRegistrar.RAIDER_UNIT.get(), RaiderUnit.createAttributes().build());
        evt.put(EntityRegistrar.WINDCALLER_UNIT.get(), WindcallerUnit.createAttributes().build());
        evt.put(EntityRegistrar.IRON_GOLEM_UNIT.get(), IronGolemUnit.createAttributes().build());
        evt.put(EntityRegistrar.WITCH_UNIT.get(), WitchUnit.createAttributes().build());
        evt.put(EntityRegistrar.EVOKER_UNIT.get(), EvokerUnit.createAttributes().build());
        evt.put(EntityRegistrar.ENDERMAN_UNIT.get(), EndermanUnit.createAttributes().build());
        evt.put(EntityRegistrar.WARDEN_UNIT.get(), WardenUnit.createAttributes().build());
        evt.put(EntityRegistrar.RAVAGER_UNIT.get(), RavagerUnit.createAttributes().build());
        evt.put(EntityRegistrar.SILVERFISH_UNIT.get(), SilverfishUnit.createAttributes().build());
        evt.put(EntityRegistrar.GRUNT_UNIT.get(), GruntUnit.createAttributes().build());
        evt.put(EntityRegistrar.STRIDER_UNIT.get(), StriderUnit.createAttributes().build());
        evt.put(EntityRegistrar.BABY_HOGLIN_UNIT.get(), BabyHoglinUnit.createAttributes().build());
        evt.put(EntityRegistrar.HEADHUNTER_UNIT.get(), HeadhunterUnit.createAttributes().build());
        evt.put(EntityRegistrar.MARAUDER_UNIT.get(), MarauderUnit.createAttributes().build());
        evt.put(EntityRegistrar.BRUTE_UNIT.get(), BruteUnit.createAttributes().build());
        evt.put(EntityRegistrar.HOGLIN_UNIT.get(), HoglinUnit.createAttributes().build());
        evt.put(EntityRegistrar.ARMOURED_HOGLIN_UNIT.get(), ArmouredHoglinUnit.createAttributes().build());
        evt.put(EntityRegistrar.BLAZE_UNIT.get(), BlazeUnit.createAttributes().build());
        evt.put(EntityRegistrar.WITHER_SKELETON_UNIT.get(), WitherSkeletonUnit.createAttributes().build());
        evt.put(EntityRegistrar.GHAST_UNIT.get(), GhastUnit.createAttributes().build());
        evt.put(EntityRegistrar.GYRODYNE_UNIT.get(), GyrodyneUnit.createAttributes().build());
        evt.put(EntityRegistrar.MAGMA_CUBE_UNIT.get(), SlimeUnit.createAttributes().build());
        evt.put(EntityRegistrar.SLIME_UNIT.get(), SlimeUnit.createAttributes().build());
        evt.put(EntityRegistrar.ROYAL_GUARD_UNIT.get(), RoyalGuardUnit.createAttributes().build());
        evt.put(EntityRegistrar.ENCHANTER_UNIT.get(), EnchanterUnit.createAttributes().build());
        evt.put(EntityRegistrar.NECROMANCER_UNIT.get(), NecromancerUnit.createAttributes().build());
        evt.put(EntityRegistrar.WRETCHED_WRAITH_UNIT.get(), WretchedWraithUnit.createAttributes().build());
        evt.put(EntityRegistrar.PIGLIN_MERCHANT_UNIT.get(), PiglinMerchantUnit.createAttributes().build());
        evt.put(EntityRegistrar.WILDFIRE_UNIT.get(), WildfireUnit.createAttributes().build());
        evt.put(EntityRegistrar.WITHERBORN_UNIT.get(), WitherbornUnit.createAttributes().build());
        evt.put(EntityRegistrar.KILLER_RABBIT_UNIT.get(), KillerRabbitUnit.createAttributes().build());
        evt.put(EntityRegistrar.TOTEM_OF_REGENERATION.get(), AbstractTotem.createAttributes().build());
        evt.put(EntityRegistrar.TOTEM_OF_CASTING.get(), AbstractTotem.createAttributes().build());
        evt.put(EntityRegistrar.TOTEM_OF_PROTECTION.get(), AbstractTotem.createAttributes().build());
        evt.put(EntityRegistrar.TOTEM_OF_SHIELDING.get(), AbstractTotem.createAttributes().build());
    }

    @SubscribeEvent
    public static void creativeTabSetup(BuildCreativeModeTabContentsEvent event) {
        if(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(event.getTab())==CreativeModeTabs.BUILDING_BLOCKS.location()){
            for(Item item : BlockRegistrar.blockItems.get(CreativeModeTabs.BUILDING_BLOCKS)){
                event.accept(item);
            }
        }
        if(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(event.getTab())==CreativeModeTabs.FUNCTIONAL_BLOCKS.location()){
            for(Item item : BlockRegistrar.blockItems.get(CreativeModeTabs.FUNCTIONAL_BLOCKS)){
                event.accept(item);
            }
        }
        if(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(event.getTab())==CreativeModeTabs.SPAWN_EGGS.location()){
            event.accept(ItemRegistrar.ZOMBIE_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.HUSK_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.DROWNED_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.ZOMBIE_PIGLIN_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.ZOGLIN_UNIT);
            event.accept(ItemRegistrar.SKELETON_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.STRAY_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.BOGGED_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.SKELETON_VANGUARD_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.CREEPER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.SPIDER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.POISON_SPIDER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.WRAITH_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.WRETCHED_WRAITH_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.VILLAGER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.MILITIA_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.ZOMBIE_VILLAGER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.VINDICATOR_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.PILLAGER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.WINDCALLER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.IRON_GOLEM_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.WITCH_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.EVOKER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.ENCHANTER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.ENDERMAN_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.WARDEN_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.RAVAGER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.SILVERFISH_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.GRUNT_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.BRUTE_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.HEADHUNTER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.MARAUDER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.HOGLIN_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.BLAZE_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.WILDFIRE_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.WITHER_SKELETON_UNIT_SPAWN_EGG);
            //event.accept(ItemRegistrar.WITHERBORN_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.GHAST_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.MAGMA_CUBE_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.SLIME_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.ROYAL_GUARD_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.NECROMANCER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.PIGLIN_MERCHANT_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.WOLF_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.LLAMA_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.BEE_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.PANDA_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.GRIZZLY_BEAR_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.POLAR_BEAR_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.SCOUT_DOG_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.SCOUT_CAT_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.STRIDER_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.BABY_HOGLIN_UNIT_SPAWN_EGG);
            event.accept(ItemRegistrar.BAT_UNIT_SPAWN_EGG);
        }
        if (BuiltInRegistries.CREATIVE_MODE_TAB.getKey(event.getTab())==CreativeModeTabs.TOOLS_AND_UTILITIES.location()){
            event.accept(ItemRegistrar.THROWABLE_TNT);
            event.accept(ItemRegistrar.THROWN_HERO_EXPERIENCE_BOTTLE);
            event.accept(ItemRegistrar.STAFF_OF_LIGHTNING);
        }
    }
}


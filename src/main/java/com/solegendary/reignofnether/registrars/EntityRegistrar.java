package com.solegendary.reignofnether.registrars;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.entities.*;
import com.solegendary.reignofnether.hero.HeroExperienceOrb;
import com.solegendary.reignofnether.unit.modelling.renderers.*;
import com.solegendary.reignofnether.unit.units.monsters.*;
import com.solegendary.reignofnether.unit.units.neutral.*;
import com.solegendary.reignofnether.unit.units.piglins.*;
import com.solegendary.reignofnether.unit.units.villagers.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;


public class EntityRegistrar {

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ReignOfNether.MOD_ID);

    private static final int UNIT_CLIENT_TRACKING_RANGE = 100;
    // all hero units share the same hitbox; their visual selection boxes are set in getInflatedSelectionBox()
    private static final float HERO_WIDTH = 0.9f;
    private static final float HERO_HEIGHT = 2.0f;

    public static final RegistryObject<EntityType<ZombieVillagerUnit>> ZOMBIE_VILLAGER_UNIT = ENTITIES.register("zombie_villager_unit",
            () -> EntityType.Builder.of(ZombieVillagerUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.ZOMBIE_VILLAGER.getWidth(), EntityType.ZOMBIE_VILLAGER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "zombie_villager_unit").toString()));

    public static final RegistryObject<EntityType<BatUnit>> BAT_UNIT = ENTITIES.register("bat_unit",
            () -> EntityType.Builder.of(BatUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.BAT.getWidth(), EntityType.BAT.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bat_unit").toString()));

    public static final RegistryObject<EntityType<ZombieUnit>> ZOMBIE_UNIT = ENTITIES.register("zombie_unit",
            // can add other attributes here like sized() for hitbox, no summon, fire immunity, etc.
            () -> EntityType.Builder.of(ZombieUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.ZOMBIE.getWidth(), EntityType.ZOMBIE.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "zombie_unit").toString()));

    public static final RegistryObject<EntityType<HuskUnit>> HUSK_UNIT = ENTITIES.register("husk_unit",
            () -> EntityType.Builder.of(HuskUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.HUSK.getWidth(), EntityType.HUSK.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "husk_unit").toString()));

    public static final RegistryObject<EntityType<DrownedUnit>> DROWNED_UNIT = ENTITIES.register("drowned_unit",
            () -> EntityType.Builder.of(DrownedUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.DROWNED.getWidth(), EntityType.DROWNED.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "drowned_unit").toString()));

    public static final RegistryObject<EntityType<ZombiePiglinUnit>> ZOMBIE_PIGLIN_UNIT = ENTITIES.register("zombie_piglin_unit",
            () -> EntityType.Builder.of(ZombiePiglinUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.ZOMBIFIED_PIGLIN.getWidth(), EntityType.ZOMBIFIED_PIGLIN.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "zombie_piglin_unit").toString()));

    public static final RegistryObject<EntityType<ZoglinUnit>> ZOGLIN_UNIT = ENTITIES.register("zoglin_unit",
            () -> EntityType.Builder.of(ZoglinUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.ZOGLIN.getWidth(), EntityType.ZOGLIN.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "zoglin_unit").toString()));

    public static final RegistryObject<EntityType<SkeletonUnit>> SKELETON_UNIT = ENTITIES.register("skeleton_unit",
            () -> EntityType.Builder.of(SkeletonUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.SKELETON.getWidth(), EntityType.SKELETON.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "skeleton_unit").toString()));

    public static final RegistryObject<EntityType<StrayUnit>> STRAY_UNIT = ENTITIES.register("stray_unit",
            () -> EntityType.Builder.of(StrayUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.STRAY.getWidth(), EntityType.STRAY.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "stray_unit").toString()));

    public static final RegistryObject<EntityType<BoggedUnit>> BOGGED_UNIT = ENTITIES.register("bogged_unit",
            () -> EntityType.Builder.of(BoggedUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.SKELETON.getWidth(), EntityType.SKELETON.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bogged_unit").toString()));

    // matches the hitbox in the Blockbench model (14x37 px)
    public static final RegistryObject<EntityType<SkeletonVanguardUnit>> SKELETON_VANGUARD_UNIT = ENTITIES.register("skeleton_vanguard_unit",
            () -> EntityType.Builder.of(SkeletonVanguardUnit::new, MobCategory.CREATURE)
                    .sized(0.875f, 2.3f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "skeleton_vanguard_unit").toString()));

    public static final RegistryObject<EntityType<CreeperUnit>> CREEPER_UNIT = ENTITIES.register("creeper_unit",
            () -> EntityType.Builder.of(CreeperUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.CREEPER.getWidth(), EntityType.CREEPER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "creeper_unit").toString()));

    public static final RegistryObject<EntityType<SpiderUnit>> SPIDER_UNIT = ENTITIES.register("spider_unit",
            () -> EntityType.Builder.of(SpiderUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.SPIDER.getWidth() - 0.4f, EntityType.SPIDER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "spider_unit").toString()));

    public static final RegistryObject<EntityType<PoisonSpiderUnit>> POISON_SPIDER_UNIT = ENTITIES.register("poison_spider_unit",
            () -> EntityType.Builder.of(PoisonSpiderUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.SPIDER.getWidth() - 0.4f, EntityType.SPIDER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "poison_spider_unit").toString()));

    public static final RegistryObject<EntityType<WraithUnit>> WRAITH_UNIT = ENTITIES.register("wraith_unit",
            () -> EntityType.Builder.of(WraithUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.BLAZE.getWidth(), EntityType.BLAZE.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wraith_unit").toString()));

    public static final RegistryObject<EntityType<VillagerUnit>> VILLAGER_UNIT = ENTITIES.register("villager_unit",
            () -> EntityType.Builder.of(VillagerUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VILLAGER.getWidth(), EntityType.VILLAGER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "villager_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.DarkFootmanUnit>> DARK_FOOTMAN_UNIT = ENTITIES.register("dark_footman_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.DarkFootmanUnit::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.95f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "dark_footman_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.ShieldArcherUnit>> SHIELD_ARCHER_UNIT = ENTITIES.register("shield_archer_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.ShieldArcherUnit::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.95f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "shield_archer_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.FlamethrowerUnit>> FLAMETHROWER_UNIT = ENTITIES.register("flamethrower_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.FlamethrowerUnit::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.95f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "flamethrower_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.ImmortalUnit>> IMMORTAL_UNIT = ENTITIES.register("immortal_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.ImmortalUnit::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.95f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "immortal_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.GladiatorUnit>> GLADIATOR_UNIT = ENTITIES.register("gladiator_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.GladiatorUnit::new, MobCategory.CREATURE)
                    .sized(1.4f, 2.9f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "gladiator_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.KipchackUnit>> KIPCHACK_UNIT = ENTITIES.register("kipchack_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.KipchackUnit::new, MobCategory.CREATURE)
                    .sized(1.1f, 2.6f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "kipchack_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.StormRocUnit>> STORM_ROC_UNIT = ENTITIES.register("storm_roc_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.StormRocUnit::new, MobCategory.CREATURE)
                    .sized(2.4f, 2.0f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "storm_roc_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.OrganBallistaUnit>> ORGAN_BALLISTA_UNIT = ENTITIES.register("organ_ballista_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.OrganBallistaUnit::new, MobCategory.CREATURE)
                    .sized(1.8f, 1.4f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "organ_ballista_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.DemolisherUnit>> DEMOLISHER_UNIT = ENTITIES.register("demolisher_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.DemolisherUnit::new, MobCategory.CREATURE)
                    .sized(1.9f, 2.2f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "demolisher_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.CataphractUnit>> CATAPHRACT_UNIT = ENTITIES.register("cataphract_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.CataphractUnit::new, MobCategory.CREATURE)
                    .sized(1.2f, 2.7f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "cataphract_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.PlagueDoctorUnit>> PLAGUE_DOCTOR_UNIT = ENTITIES.register("plague_doctor_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.PlagueDoctorUnit::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.95f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "plague_doctor_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.PriestUnit>> PRIEST_UNIT = ENTITIES.register("priest_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.PriestUnit::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.95f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "priest_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.PeasantUnit>> PEASANT_UNIT = ENTITIES.register("peasant_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.PeasantUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VILLAGER.getWidth(), EntityType.VILLAGER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "peasant_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.ancient.DarkSheep>> DARK_SHEEP = ENTITIES.register("dark_sheep",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.ancient.DarkSheep::new, MobCategory.CREATURE)
                    .sized(EntityType.SHEEP.getWidth(), EntityType.SHEEP.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "dark_sheep").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.illagers.SlaveUnit>> SLAVE_UNIT = ENTITIES.register("slave_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.illagers.SlaveUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VILLAGER.getWidth(), EntityType.VILLAGER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "slave_unit").toString()));

    public static final RegistryObject<EntityType<ScoutDogUnit>> SCOUT_DOG_UNIT = ENTITIES.register("scout_dog_unit",
            () -> EntityType.Builder.of(ScoutDogUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.WOLF.getWidth(), EntityType.WOLF.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "scout_dog_unit").toString()));

    public static final RegistryObject<EntityType<ScoutCatUnit>> SCOUT_CAT_UNIT = ENTITIES.register("scout_cat_unit",
            () -> EntityType.Builder.of(ScoutCatUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.WOLF.getWidth(), EntityType.WOLF.getHeight()) // must be the same size for balance
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "scout_cat_unit").toString()));

    public static final RegistryObject<EntityType<BabyHoglinUnit>> BABY_HOGLIN_UNIT = ENTITIES.register("baby_hoglin_unit",
            () -> EntityType.Builder.of(BabyHoglinUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.HOGLIN.getWidth(), EntityType.HOGLIN.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "baby_hoglin_unit").toString()));

    public static final RegistryObject<EntityType<FieldMedicUnit>> FIELD_MEDIC_UNIT = ENTITIES.register("field_medic_unit",
            () -> EntityType.Builder.of(FieldMedicUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VINDICATOR.getWidth(), EntityType.VINDICATOR.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "field_medic_unit").toString()));

    public static final RegistryObject<EntityType<KnightUnit>> KNIGHT_UNIT = ENTITIES.register("knight_unit",
            () -> EntityType.Builder.of(KnightUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VINDICATOR.getWidth(), EntityType.VINDICATOR.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "knight_unit").toString()));

    public static final RegistryObject<EntityType<WizardUnit>> WIZARD_UNIT = ENTITIES.register("wizard_unit",
            () -> EntityType.Builder.of(WizardUnit::new, MobCategory.CREATURE)
                    .sized(0.65F, 2.2F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wizard_unit").toString()));

    public static final RegistryObject<EntityType<BombardCannonUnit>> BOMBARD_CANNON_UNIT = ENTITIES.register("bombard_cannon_unit",
            () -> EntityType.Builder.of(BombardCannonUnit::new, MobCategory.CREATURE)
                    .sized(1.5F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bombard_cannon_unit").toString()));

    public static final RegistryObject<EntityType<SteamTankUnit>> STEAM_TANK_UNIT = ENTITIES.register("steam_tank_unit",
            () -> EntityType.Builder.of(SteamTankUnit::new, MobCategory.CREATURE)
                    .sized(2.4F, 2.5F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "steam_tank_unit").toString()));

    public static final RegistryObject<EntityType<SteamVanguardUnit>> STEAM_VANGUARD_UNIT = ENTITIES.register("steam_vanguard_unit",
            () -> EntityType.Builder.of(SteamVanguardUnit::new, MobCategory.CREATURE)
                    .sized(0.7F, 2.2F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "steam_vanguard_unit").toString()));

    public static final RegistryObject<EntityType<BoomhandGunnerUnit>> BOOMHAND_GUNNER_UNIT = ENTITIES.register("boomhand_gunner_unit",
            () -> EntityType.Builder.of(BoomhandGunnerUnit::new, MobCategory.CREATURE)
                    .sized(1.0F, 2.6F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "boomhand_gunner_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.illagers.MountedCrossbowmanUnit>> MOUNTED_CROSSBOWMAN_UNIT = ENTITIES.register("mounted_crossbowman_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.illagers.MountedCrossbowmanUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.PILLAGER.getWidth(), EntityType.PILLAGER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "mounted_crossbowman_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.illagers.CamelRiderUnit>> CAMEL_RIDER_UNIT = ENTITIES.register("camel_rider_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.illagers.CamelRiderUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VINDICATOR.getWidth(), EntityType.VINDICATOR.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "camel_rider_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.illagers.MountedCatapultUnit>> MOUNTED_CATAPULT_UNIT = ENTITIES.register("mounted_catapult_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.illagers.MountedCatapultUnit::new, MobCategory.CREATURE)
                    .sized(1.5F, 1.5F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "mounted_catapult_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.illagers.WarWagonUnit>> WAR_WAGON_UNIT = ENTITIES.register("war_wagon_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.illagers.WarWagonUnit::new, MobCategory.CREATURE)
                    .sized(2.0F, 2.2F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "war_wagon_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.illagers.AirshipUnit>> AIRSHIP_UNIT = ENTITIES.register("airship_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.illagers.AirshipUnit::new, MobCategory.CREATURE)
                    .sized(2.2F, 2.0F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "airship_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.illagers.NordicTroopsUnit>> NORDIC_TROOPS_UNIT = ENTITIES.register("nordic_troops_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.illagers.NordicTroopsUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VINDICATOR.getWidth(), EntityType.VINDICATOR.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "nordic_troops_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.illagers.WarBearUnit>> WAR_BEAR_UNIT = ENTITIES.register("war_bear_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.illagers.WarBearUnit::new, MobCategory.CREATURE)
                    .sized(1.7F, 1.9F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "war_bear_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit>> ZOMBIE_BRUTE_UNIT = ENTITIES.register("zombie_brute_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit::new, MobCategory.CREATURE)
                    .sized(0.7F, 2.2F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "zombie_brute_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.monsters.CaveSpiderUnit>> CAVE_SPIDER_UNIT = ENTITIES.register("cave_spider_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.monsters.CaveSpiderUnit::new, MobCategory.CREATURE)
                    .sized(0.7F, 0.5F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "cave_spider_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.monsters.BonecrackCrawlerUnit>> BONECRACK_CRAWLER_UNIT = ENTITIES.register("bonecrack_crawler_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.monsters.BonecrackCrawlerUnit::new, MobCategory.CREATURE)
                    .sized(1.4F, 1.0F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bonecrack_crawler_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.monsters.AbominationUnit>> ABOMINATION_UNIT = ENTITIES.register("abomination_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.monsters.AbominationUnit::new, MobCategory.CREATURE)
                    .sized(1.3F, 2.6F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "abomination_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.monsters.FlittermassSwarmUnit>> FLITTERMASS_SWARM_UNIT = ENTITIES.register("flittermass_swarm_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.monsters.FlittermassSwarmUnit::new, MobCategory.CREATURE)
                    .sized(1.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "flittermass_swarm_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.monsters.CorpseWagonUnit>> CORPSE_WAGON_UNIT = ENTITIES.register("corpse_wagon_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.monsters.CorpseWagonUnit::new, MobCategory.CREATURE)
                    .sized(1.5F, 1.5F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "corpse_wagon_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.piglins.PiglinDoctorUnit>> PIGLIN_DOCTOR_UNIT = ENTITIES.register("piglin_doctor_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.piglins.PiglinDoctorUnit::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "piglin_doctor_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.entities.ThrownTorch>> THROWN_TORCH = ENTITIES.register("thrown_torch",
            () -> EntityType.Builder.<com.solegendary.reignofnether.entities.ThrownTorch>of(com.solegendary.reignofnether.entities.ThrownTorch::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "thrown_torch").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.entities.GunRound>> GUN_ROUND = ENTITIES.register("gun_round",
            () -> EntityType.Builder.<com.solegendary.reignofnether.entities.GunRound>of(com.solegendary.reignofnether.entities.GunRound::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "gun_round").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.entities.ThrownJavelin>> THROWN_JAVELIN = ENTITIES.register("thrown_javelin",
            () -> EntityType.Builder.<com.solegendary.reignofnether.entities.ThrownJavelin>of(com.solegendary.reignofnether.entities.ThrownJavelin::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "thrown_javelin").toString()));

    public static final RegistryObject<EntityType<HealingWard>> HEALING_WARD = ENTITIES.register("healing_ward",
            () -> EntityType.Builder.of(HealingWard::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(0.75f, 1.4f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "healing_ward").toString()));

    public static final RegistryObject<EntityType<ScoutEye>> SCOUT_EYE = ENTITIES.register("scout_eye",
            () -> EntityType.Builder.of(ScoutEye::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(0.7f, 1.4f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "scout_eye").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.monsters.AcidThrowerUnit>> ACID_THROWER_UNIT = ENTITIES.register("acid_thrower_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.monsters.AcidThrowerUnit::new, MobCategory.CREATURE)
                    .sized(1.6F, 1.8F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "acid_thrower_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.entities.AcidBottle>> ACID_BOTTLE = ENTITIES.register("acid_bottle",
            () -> EntityType.Builder.<com.solegendary.reignofnether.entities.AcidBottle>of(com.solegendary.reignofnether.entities.AcidBottle::new, MobCategory.MISC)
                    .sized(0.3F, 0.3F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "acid_bottle").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.piglins.PiglinTarkanUnit>> PIGLIN_TARKAN_UNIT = ENTITIES.register("piglin_tarkan_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.piglins.PiglinTarkanUnit::new, MobCategory.CREATURE)
                    .sized(1.4F, 2.5F)   // the Ember Hoglin's body with the rider on top: one wide entity
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "piglin_tarkan_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.piglins.GildedTuskerUnit>> GILDED_TUSKER_UNIT = ENTITIES.register("gilded_tusker_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.piglins.GildedTuskerUnit::new, MobCategory.CREATURE)
                    .sized(1.6F, 1.6F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "gilded_tusker_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.villagers.SteamChariotUnit>> STEAM_CHARIOT_UNIT = ENTITIES.register("steam_chariot_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.villagers.SteamChariotUnit::new, MobCategory.CREATURE)
                    .sized(1.4F, 2.2F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "steam_chariot_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.piglins.NetherGuardUnit>> NETHER_GUARD_UNIT = ENTITIES.register("nether_guard_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.piglins.NetherGuardUnit::new, MobCategory.CREATURE)
                    .sized(0.9F, 2.1F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "nether_guard_unit").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.piglins.PiglinMortarUnit>> PIGLIN_MORTAR_UNIT = ENTITIES.register("piglin_mortar_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.piglins.PiglinMortarUnit::new, MobCategory.CREATURE)
                    .sized(1.6F, 1.6F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "piglin_mortar_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.piglins.NetherGolemUnit>> NETHER_GOLEM_UNIT = ENTITIES.register("nether_golem_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.piglins.NetherGolemUnit::new, MobCategory.CREATURE)
                    .sized(1.4F, 2.7F).fireImmune()
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "nether_golem_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.piglins.LavaTankUnit>> LAVA_TANK_UNIT = ENTITIES.register("lava_tank_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.piglins.LavaTankUnit::new, MobCategory.CREATURE)
                    .sized(1.8F, 1.8F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "lava_tank_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.unit.units.monsters.PhantomUnit>> PHANTOM_UNIT = ENTITIES.register("phantom_unit",
            () -> EntityType.Builder.of(com.solegendary.reignofnether.unit.units.monsters.PhantomUnit::new, MobCategory.CREATURE)
                    .sized(0.9F, 0.7F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "phantom_unit").toString()));

    public static final RegistryObject<EntityType<MilitiaUnit>> MILITIA_UNIT = ENTITIES.register("militia_unit",
            () -> EntityType.Builder.of(MilitiaUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VILLAGER.getWidth(), EntityType.VILLAGER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "militia_unit").toString()));

    public static final RegistryObject<EntityType<TemporaryMilitiaUnit>> TEMPORARY_MILITIA_UNIT = ENTITIES.register("temporary_militia_unit",
            () -> EntityType.Builder.of(TemporaryMilitiaUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VILLAGER.getWidth(), EntityType.VILLAGER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "temporary_militia_unit").toString()));

    public static final RegistryObject<EntityType<VindicatorUnit>> VINDICATOR_UNIT = ENTITIES.register("vindicator_unit",
            () -> EntityType.Builder.of(VindicatorUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VINDICATOR.getWidth(), EntityType.VINDICATOR.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "vindicator_unit").toString()));

    public static final RegistryObject<EntityType<SwordmanUnit>> SWORDMAN_UNIT = ENTITIES.register("swordman_unit",
            () -> EntityType.Builder.of(SwordmanUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VINDICATOR.getWidth(), EntityType.VINDICATOR.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "swordman_unit").toString()));

    public static final RegistryObject<EntityType<RaiderUnit>> RAIDER_UNIT = ENTITIES.register("raider_unit",
            () -> EntityType.Builder.of(RaiderUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VINDICATOR.getWidth(), EntityType.VINDICATOR.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "raider_unit").toString()));

    public static final RegistryObject<EntityType<PillagerUnit>> PILLAGER_UNIT = ENTITIES.register("pillager_unit",
            () -> EntityType.Builder.of(PillagerUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.PILLAGER.getWidth(), EntityType.PILLAGER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "pillager_unit").toString()));

    public static final RegistryObject<EntityType<RocketSoldierUnit>> ROCKET_SOLDIER_UNIT = ENTITIES.register("rocket_soldier_unit",
            () -> EntityType.Builder.of(RocketSoldierUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VINDICATOR.getWidth(), EntityType.VINDICATOR.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "rocket_soldier_unit").toString()));

    public static final RegistryObject<EntityType<AshigaruUnit>> ASHIGARU_UNIT = ENTITIES.register("ashigaru_unit",
            () -> EntityType.Builder.of(AshigaruUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.VINDICATOR.getWidth(), EntityType.VINDICATOR.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ashigaru_unit").toString()));

    public static final RegistryObject<EntityType<WindcallerUnit>> WINDCALLER_UNIT = ENTITIES.register("windcaller_unit",
            () -> EntityType.Builder.of(WindcallerUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.PILLAGER.getWidth(), EntityType.PILLAGER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "windcaller_unit").toString()));

    public static final RegistryObject<EntityType<IronGolemUnit>> IRON_GOLEM_UNIT = ENTITIES.register("iron_golem_unit",
            () -> EntityType.Builder.of(IronGolemUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.IRON_GOLEM.getWidth(), EntityType.IRON_GOLEM.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "iron_golem_unit").toString()));

    public static final RegistryObject<EntityType<WitchUnit>> WITCH_UNIT = ENTITIES.register("witch_unit",
            () -> EntityType.Builder.of(WitchUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.WITCH.getWidth(), EntityType.WITCH.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "witch_unit").toString()));

    public static final RegistryObject<EntityType<EvokerUnit>> EVOKER_UNIT = ENTITIES.register("evoker_unit",
            () -> EntityType.Builder.of(EvokerUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.EVOKER.getWidth(), EntityType.EVOKER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "evoker_unit").toString()));

    public static final RegistryObject<EntityType<EndermanUnit>> ENDERMAN_UNIT = ENTITIES.register("enderman_unit",
            () -> EntityType.Builder.of(EndermanUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.ENDERMAN.getWidth(), EntityType.ENDERMAN.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "enderman_unit").toString()));

    public static final RegistryObject<EntityType<RavagerUnit>> RAVAGER_UNIT = ENTITIES.register("ravager_unit",
            () -> EntityType.Builder.of(RavagerUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.RAVAGER.getWidth(), EntityType.RAVAGER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ravager_unit").toString()));

    public static final RegistryObject<EntityType<WardenUnit>> WARDEN_UNIT = ENTITIES.register("warden_unit",
            () -> EntityType.Builder.of(WardenUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.WARDEN.getWidth(), EntityType.WARDEN.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "warden_unit").toString()));

    public static final RegistryObject<EntityType<SilverfishUnit>> SILVERFISH_UNIT = ENTITIES.register("silverfish_unit",
            () -> EntityType.Builder.of(SilverfishUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.SILVERFISH.getWidth(), EntityType.SILVERFISH.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "silverfish_unit").toString()));

    public static final RegistryObject<EntityType<GruntUnit>> GRUNT_UNIT = ENTITIES.register("grunt_unit",
            () -> EntityType.Builder.of(GruntUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.PIGLIN.getWidth(), EntityType.PIGLIN.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "grunt_unit").toString()));

    public static final RegistryObject<EntityType<StriderUnit>> STRIDER_UNIT = ENTITIES.register("strider_unit",
            () -> EntityType.Builder.of(StriderUnit::new, MobCategory.CREATURE)
                    .fireImmune()
                    .sized(EntityType.STRIDER.getWidth(), EntityType.STRIDER.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "strider_unit").toString()));

    public static final RegistryObject<EntityType<BruteUnit>> BRUTE_UNIT = ENTITIES.register("brute_unit",
            () -> EntityType.Builder.of(BruteUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.PIGLIN_BRUTE.getWidth(), EntityType.PIGLIN_BRUTE.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "brute_unit").toString()));

    public static final RegistryObject<EntityType<HeadhunterUnit>> HEADHUNTER_UNIT = ENTITIES.register("headhunter_unit",
            () -> EntityType.Builder.of(HeadhunterUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.PIGLIN_BRUTE.getWidth(), EntityType.PIGLIN_BRUTE.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "headhunter_unit").toString()));

    public static final RegistryObject<EntityType<MarauderUnit>> MARAUDER_UNIT = ENTITIES.register("marauder_unit",
            () -> EntityType.Builder.of(MarauderUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.IRON_GOLEM.getWidth(), EntityType.IRON_GOLEM.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "marauder_unit").toString()));

    public static final RegistryObject<EntityType<HoglinUnit>> HOGLIN_UNIT = ENTITIES.register("hoglin_unit",
            () -> EntityType.Builder.of(HoglinUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.HOGLIN.getWidth(), EntityType.HOGLIN.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "hoglin_unit").toString()));

    public static final RegistryObject<EntityType<ArmouredHoglinUnit>> ARMOURED_HOGLIN_UNIT = ENTITIES.register("armoured_hoglin_unit",
            () -> EntityType.Builder.of(ArmouredHoglinUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.HOGLIN.getWidth(), EntityType.HOGLIN.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "armoured_hoglin_unit").toString()));

    public static final RegistryObject<EntityType<BlazeUnit>> BLAZE_UNIT = ENTITIES.register("blaze_unit",
            () -> EntityType.Builder.of(BlazeUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.BLAZE.getWidth(), EntityType.BLAZE.getHeight())
                    .fireImmune()
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "blaze_unit").toString()));

    public static final RegistryObject<EntityType<WitherSkeletonUnit>> WITHER_SKELETON_UNIT = ENTITIES.register("wither_skeleton_unit",
            () -> EntityType.Builder.of(WitherSkeletonUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.WITHER_SKELETON.getWidth(), EntityType.WITHER_SKELETON.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wither_skeleton_unit").toString()));

    public static final RegistryObject<EntityType<GhastUnit>> GHAST_UNIT = ENTITIES.register("ghast_unit",
            () -> EntityType.Builder.of(GhastUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.GHAST.getWidth() * GhastUnitRenderer.SCALE_MULT,
                            EntityType.GHAST.getHeight() * GhastUnitRenderer.SCALE_MULT)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ghast_unit").toString()));

    public static final RegistryObject<EntityType<GyrodyneUnit>> GYRODYNE_UNIT = ENTITIES.register("gyrodyne_unit",
            () -> EntityType.Builder.of(GyrodyneUnit::new, MobCategory.CREATURE)
                    .sized(1.6F, 1.3F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "gyrodyne_unit").toString()));

    public static final RegistryObject<EntityType<MagmaCubeUnit>> MAGMA_CUBE_UNIT = ENTITIES.register("magma_cube_unit",
            () -> EntityType.Builder.of(MagmaCubeUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.MAGMA_CUBE.getWidth(), EntityType.MAGMA_CUBE.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "magma_cube_unit").toString()));

    public static final RegistryObject<EntityType<SlimeUnit>> SLIME_UNIT = ENTITIES.register("slime_unit",
            () -> EntityType.Builder.of(SlimeUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.SLIME.getWidth(), EntityType.SLIME.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "slime_unit").toString()));

    public static final RegistryObject<EntityType<RoyalGuardUnit>> ROYAL_GUARD_UNIT = ENTITIES.register("royal_guard_unit",
            () -> EntityType.Builder.of(RoyalGuardUnit::new, MobCategory.CREATURE)
                    .sized(HERO_WIDTH, HERO_HEIGHT)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "royal_guard_unit").toString()));

    public static final RegistryObject<EntityType<EnchanterUnit>> ENCHANTER_UNIT = ENTITIES.register("enchanter_unit",
            () -> EntityType.Builder.of(EnchanterUnit::new, MobCategory.CREATURE)
                    .sized(HERO_WIDTH, HERO_HEIGHT)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "enchanter_unit").toString()));

    public static final RegistryObject<EntityType<NecromancerUnit>> NECROMANCER_UNIT = ENTITIES.register("necromancer_unit",
            () -> EntityType.Builder.of(NecromancerUnit::new, MobCategory.CREATURE)
                    .sized(HERO_WIDTH, HERO_HEIGHT)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "necromancer_unit").toString()));

    public static final RegistryObject<EntityType<WretchedWraithUnit>> WRETCHED_WRAITH_UNIT = ENTITIES.register("wretched_wraith_unit",
            () -> EntityType.Builder.of(WretchedWraithUnit::new, MobCategory.CREATURE)
                    .sized(HERO_WIDTH, HERO_HEIGHT)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wretched_wraith_unit").toString()));

    public static final RegistryObject<EntityType<PiglinMerchantUnit>> PIGLIN_MERCHANT_UNIT = ENTITIES.register("piglin_merchant_unit",
            () -> EntityType.Builder.of(PiglinMerchantUnit::new, MobCategory.CREATURE)
                    .sized(HERO_WIDTH, HERO_HEIGHT)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "piglin_merchant_unit").toString()));

    public static final RegistryObject<EntityType<WildfireUnit>> WILDFIRE_UNIT = ENTITIES.register("wildfire_unit",
            () -> EntityType.Builder.of(WildfireUnit::new, MobCategory.CREATURE)
                    .sized(HERO_WIDTH, HERO_HEIGHT)
                    .fireImmune()
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wildfire_unit").toString()));

    public static final RegistryObject<EntityType<WitherbornUnit>> WITHERBORN_UNIT = ENTITIES.register("witherborn_unit",
            () -> EntityType.Builder.of(WitherbornUnit::new, MobCategory.CREATURE)
                    .sized(HERO_WIDTH, HERO_HEIGHT)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "witherborn_unit").toString()));

    public static final RegistryObject<EntityType<PolarBearUnit>> POLAR_BEAR_UNIT = ENTITIES.register("polar_bear_unit",
            () -> EntityType.Builder.of(PolarBearUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.POLAR_BEAR.getWidth(), EntityType.POLAR_BEAR.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "polar_bear_unit").toString()));

    public static final RegistryObject<EntityType<GrizzlyBearUnit>> GRIZZLY_BEAR_UNIT = ENTITIES.register("grizzly_bear_unit",
            () -> EntityType.Builder.of(GrizzlyBearUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.POLAR_BEAR.getWidth(), EntityType.POLAR_BEAR.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "grizzly_bear_unit").toString()));

    public static final RegistryObject<EntityType<PandaUnit>> PANDA_UNIT = ENTITIES.register("panda_unit",
            () -> EntityType.Builder.of(PandaUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.PANDA.getWidth(), EntityType.PANDA.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "panda_unit").toString()));

    public static final RegistryObject<EntityType<WolfUnit>> WOLF_UNIT = ENTITIES.register("wolf_unit",
            () -> EntityType.Builder.of(WolfUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.WOLF.getWidth(), EntityType.WOLF.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wolf_unit").toString()));

    public static final RegistryObject<EntityType<LlamaUnit>> LLAMA_UNIT = ENTITIES.register("llama_unit",
            () -> EntityType.Builder.of(LlamaUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.LLAMA.getWidth(), EntityType.LLAMA.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "llama_unit").toString()));

    public static final RegistryObject<EntityType<VillagerLlamaUnit>> VILLAGER_LLAMA_UNIT = ENTITIES.register("villager_llama_unit",
            () -> EntityType.Builder.of(VillagerLlamaUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.LLAMA.getWidth(), EntityType.LLAMA.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "villager_llama_unit").toString()));

    public static final RegistryObject<EntityType<BeeUnit>> BEE_UNIT = ENTITIES.register("bee_unit",
            () -> EntityType.Builder.of(BeeUnit::new, MobCategory.CREATURE)
                    .sized(EntityType.BEE.getWidth(), EntityType.BEE.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "bee_unit").toString()));

    public static final RegistryObject<EntityType<PhantomSummon>> PHANTOM_SUMMON = ENTITIES.register("phantom_summon",
            () -> EntityType.Builder.of(PhantomSummon::new, MobCategory.MONSTER)
                    .sized(EntityType.PHANTOM.getWidth(), EntityType.PHANTOM.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "phantom_summon").toString()));

    public static final RegistryObject<EntityType<HeroExperienceOrb>> HERO_EXPERIENCE_ORB = ENTITIES.register("hero_experience_orb",
            () -> EntityType.Builder.of(HeroExperienceOrb::new, MobCategory.MISC)
                    .sized(EntityType.EXPERIENCE_ORB.getWidth(), EntityType.EXPERIENCE_ORB.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "hero_experience_orb").toString()));

    public static final RegistryObject<EntityType<KillerRabbitUnit>> KILLER_RABBIT_UNIT = ENTITIES.register("killer_rabbit_unit",
            () -> EntityType.Builder.of(KillerRabbitUnit::new, MobCategory.MISC)
                    .sized(EntityType.RABBIT.getWidth(), EntityType.RABBIT.getHeight())
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "killer_rabbit_unit").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.entities.RoceShell>> ROCE_SHELL = ENTITIES.register("roce_shell",
            () -> EntityType.Builder.<com.solegendary.reignofnether.entities.RoceShell>of(com.solegendary.reignofnether.entities.RoceShell::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "roce_shell").toString()));

    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_STEAM_SUBMARINE = ENTITIES.register("ship_steam_submarine",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_steam_submarine").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_RAIDER_FLAGSHIP = ENTITIES.register("ship_raider_flagship",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_raider_flagship").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_WITCH_DESTROYER = ENTITIES.register("ship_witch_destroyer",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_witch_destroyer").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_NETHER_CRUISER = ENTITIES.register("ship_nether_cruiser",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_nether_cruiser").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_ANCIENT_CARAVEL = ENTITIES.register("ship_ancient_caravel",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_ancient_caravel").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_TRANSPORT = ENTITIES.register("ship_transport",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_transport").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_PIRATE_TRANSPORT = ENTITIES.register("ship_pirate_transport",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_pirate_transport").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_ANCIENT_TRANSPORT = ENTITIES.register("ship_ancient_transport",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_ancient_transport").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_TRIREME = ENTITIES.register("ship_trireme",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_trireme").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_DROMON = ENTITIES.register("ship_dromon",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_dromon").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_FIRE_GALLEY = ENTITIES.register("ship_fire_galley",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_fire_galley").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_DARK_TRANSPORT = ENTITIES.register("ship_dark_transport",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_dark_transport").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_MONSTER_CANOE = ENTITIES.register("ship_monster_canoe",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_monster_canoe").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_ZOMBIE_SIEGE_SHIP = ENTITIES.register("ship_zombie_siege_ship",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_zombie_siege_ship").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_NETHER_TRANSPORT = ENTITIES.register("ship_nether_transport",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .fireImmune().build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_nether_transport").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_LAVA_GHAST = ENTITIES.register("ship_lava_ghast",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .fireImmune().build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_lava_ghast").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_OBSIDIAN_WARSHIP = ENTITIES.register("ship_obsidian_warship",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .fireImmune().build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_obsidian_warship").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_FLAME_WARCOG = ENTITIES.register("ship_flame_warcog",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_flame_warcog").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_CATAPULT_GALLEON = ENTITIES.register("ship_catapult_galleon",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_catapult_galleon").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_PIERCER = ENTITIES.register("ship_piercer",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_piercer").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_STEAM_CANNON = ENTITIES.register("ship_steam_cannon",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_steam_cannon").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_ANCHOR_CARRACK = ENTITIES.register("ship_anchor_carrack",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_anchor_carrack").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_RAVEN_LONGBOAT = ENTITIES.register("ship_raven_longboat",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_raven_longboat").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_BONE_RAM = ENTITIES.register("ship_bone_ram",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_bone_ram").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.ShipPrototype>> SHIP_BASTION_FORK = ENTITIES.register("ship_bastion_fork",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.ShipPrototype>of(com.solegendary.reignofnether.roce.ShipPrototype::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.4F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .fireImmune().build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "ship_bastion_fork").toString()));
    public static final RegistryObject<EntityType<com.solegendary.reignofnether.roce.RoceShipBolt>> SHIP_BOLT = ENTITIES.register("ship_bolt",
            () -> EntityType.Builder.<com.solegendary.reignofnether.roce.RoceShipBolt>of(com.solegendary.reignofnether.roce.RoceShipBolt::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F).clientTrackingRange(8).updateInterval(1).build("ship_bolt"));

    public static final RegistryObject<EntityType<ThrowableTntProjectile>> THROWABLE_TNT_PROJECTILE = ENTITIES.register("tnt_throwable_projectile",
            () -> EntityType.Builder.<ThrowableTntProjectile>of(ThrowableTntProjectile::new, MobCategory.MISC)
                    .sized(0.98F, 0.98F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "tnt_throwable_projectile").toString()));

    public static final RegistryObject<EntityType<ThrownHeroExperienceBottle>> THROWN_HERO_EXPERIENCE_BOTTLE = ENTITIES.register("thrown_hero_experience_bottle",
            () -> EntityType.Builder.<ThrownHeroExperienceBottle>of(ThrownHeroExperienceBottle::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "thrown_hero_experience_bottle").toString()));

    public static final RegistryObject<EntityType<AdjustablePrimedTnt>> ADJUSTABLE_PRIMED_TNT = ENTITIES.register("adjustable_primed_tnt",
            () -> EntityType.Builder.<AdjustablePrimedTnt>of(AdjustablePrimedTnt::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(0.98F, 0.98F)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "adjustable_primed_tnt").toString()));

    public static final RegistryObject<EntityType<NecromancerProjectile>> NECROMANCER_PROJECTILE = ENTITIES.register("necromancer_projectile",
            () -> EntityType.Builder.<NecromancerProjectile>of(NecromancerProjectile::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "necromancer_projectile").toString()));

    public static final RegistryObject<EntityType<WindcallerProjectile>> WINDCALLER_PROJECTILE = ENTITIES.register("windcaller_projectile",
            () -> EntityType.Builder.<WindcallerProjectile>of(WindcallerProjectile::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "windcaller_projectile").toString()));

    public static final RegistryObject<EntityType<WraithSnowball>> WRAITH_SNOWBALL = ENTITIES.register("wraith_snowball",
            () -> EntityType.Builder.of(WraithSnowball::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(0.3f, 0.3f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "wraith_snowball").toString()));

    public static final RegistryObject<EntityType<MoltenBombProjectile>> MOLTEN_BOMB_PROJECTILE = ENTITIES.register("molten_bomb_projectile",
            () -> EntityType.Builder.<MoltenBombProjectile>of(MoltenBombProjectile::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(0.6f, 0.6f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "molten_bomb_projectile").toString()));

    public static final RegistryObject<EntityType<TotemOfRegeneration>> TOTEM_OF_REGENERATION = ENTITIES.register("totem_of_regeneration",
            () -> EntityType.Builder.of(TotemOfRegeneration::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(0.75f, 1.25f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "totem_of_regeneration").toString()));

    public static final RegistryObject<EntityType<TotemOfCasting>> TOTEM_OF_CASTING = ENTITIES.register("totem_of_casting",
            () -> EntityType.Builder.of(TotemOfCasting::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(0.75f, 1.25f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "totem_of_casting").toString()));

    public static final RegistryObject<EntityType<TotemOfProtection>> TOTEM_OF_PROTECTION = ENTITIES.register("totem_of_protection",
            () -> EntityType.Builder.of(TotemOfProtection::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(0.75f, 1.25f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "totem_of_protection").toString()));

    public static final RegistryObject<EntityType<TotemOfShielding>> TOTEM_OF_SHIELDING = ENTITIES.register("totem_of_shielding",
            () -> EntityType.Builder.of(TotemOfShielding::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(0.75f, 1.25f)
                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "totem_of_shielding").toString()));

    public static void init(FMLJavaModLoadingContext context) {
        ENTITIES.register(context.getModEventBus());
    }

    @Nullable
    public static EntityType<? extends Mob> getEntityType(String unitName) {
        return switch(unitName) {
            case CreeperProd.itemName -> EntityRegistrar.CREEPER_UNIT.get();
            case SkeletonProd.itemName -> EntityRegistrar.SKELETON_UNIT.get();
            case ZombieProd.itemName -> EntityRegistrar.ZOMBIE_UNIT.get();
            case StrayProd.itemName -> EntityRegistrar.STRAY_UNIT.get();
            case SkeletonVanguardProd.itemName -> EntityRegistrar.SKELETON_VANGUARD_UNIT.get();
            case BoggedProd.itemName -> EntityRegistrar.BOGGED_UNIT.get();
            case HuskProd.itemName -> EntityRegistrar.HUSK_UNIT.get();
            case DrownedProd.itemName -> EntityRegistrar.DROWNED_UNIT.get();
            case SpiderProd.itemName -> EntityRegistrar.SPIDER_UNIT.get();
            case PoisonSpiderProd.itemName -> EntityRegistrar.POISON_SPIDER_UNIT.get();
            case WraithProd.itemName -> EntityRegistrar.WRAITH_UNIT.get();
            case VillagerProd.itemName -> EntityRegistrar.VILLAGER_UNIT.get();
            case com.solegendary.reignofnether.unit.units.illagers.SlaveProd.itemName -> EntityRegistrar.SLAVE_UNIT.get();
            case com.solegendary.reignofnether.unit.units.ancient.PeasantProd.itemName -> EntityRegistrar.PEASANT_UNIT.get();
            case ScoutDogProd.itemName -> EntityRegistrar.SCOUT_DOG_UNIT.get();
            case ScoutCatProd.itemName -> EntityRegistrar.SCOUT_CAT_UNIT.get();
            case ZombieVillagerProd.itemName -> EntityRegistrar.ZOMBIE_VILLAGER_UNIT.get();
            case BatProd.itemName -> EntityRegistrar.BAT_UNIT.get();
            case VindicatorProd.itemName -> EntityRegistrar.VINDICATOR_UNIT.get();
            case SwordmanProd.itemName -> EntityRegistrar.SWORDMAN_UNIT.get();
            case RaiderProd.itemName -> EntityRegistrar.RAIDER_UNIT.get();
            case PillagerProd.itemName -> EntityRegistrar.PILLAGER_UNIT.get();
            case RocketSoldierProd.itemName -> EntityRegistrar.ROCKET_SOLDIER_UNIT.get();
            case AshigaruProd.itemName -> EntityRegistrar.ASHIGARU_UNIT.get();
            case WindcallerProd.itemName -> EntityRegistrar.WINDCALLER_UNIT.get();
            case IronGolemProd.itemName -> EntityRegistrar.IRON_GOLEM_UNIT.get();
            case WitchProd.itemName -> EntityRegistrar.WITCH_UNIT.get();
            case EvokerProd.itemName -> EntityRegistrar.EVOKER_UNIT.get();
            case SlimeProd.itemName -> EntityRegistrar.SLIME_UNIT.get();
            case WardenProd.itemName -> EntityRegistrar.WARDEN_UNIT.get();
            case RavagerProd.itemName -> EntityRegistrar.RAVAGER_UNIT.get();
            case GruntProd.itemName -> EntityRegistrar.GRUNT_UNIT.get();
            case StriderProd.itemName -> EntityRegistrar.STRIDER_UNIT.get();
            case BabyHoglinProd.itemName -> EntityRegistrar.BABY_HOGLIN_UNIT.get();
            case BruteProd.itemName -> EntityRegistrar.BRUTE_UNIT.get();
            case HeadhunterProd.itemName -> EntityRegistrar.HEADHUNTER_UNIT.get();
            case MarauderProd.itemName -> EntityRegistrar.MARAUDER_UNIT.get();
            case HoglinProd.itemName -> EntityRegistrar.HOGLIN_UNIT.get();
            case BlazeProd.itemName -> EntityRegistrar.BLAZE_UNIT.get();
            case WitherSkeletonProd.itemName -> EntityRegistrar.WITHER_SKELETON_UNIT.get();
            case WitherbornProd.itemName -> EntityRegistrar.WITHERBORN_UNIT.get();
            case MagmaCubeProd.itemName -> EntityRegistrar.MAGMA_CUBE_UNIT.get();
            case GhastProd.itemName -> EntityRegistrar.GHAST_UNIT.get();
            case GyrodyneProd.itemName -> EntityRegistrar.GYRODYNE_UNIT.get();
            case NecromancerProd.itemName -> EntityRegistrar.NECROMANCER_UNIT.get();
            case PiglinMerchantProd.itemName -> EntityRegistrar.PIGLIN_MERCHANT_UNIT.get();
            case WildfireProd.itemName -> EntityRegistrar.WILDFIRE_UNIT.get();
            case RoyalGuardProd.itemName -> EntityRegistrar.ROYAL_GUARD_UNIT.get();
            case EnchanterProd.itemName -> EntityRegistrar.ENCHANTER_UNIT.get();
            case WretchedWraithProd.itemName -> EntityRegistrar.WRETCHED_WRAITH_UNIT.get();
            case EndermanProd.itemName -> EntityRegistrar.ENDERMAN_UNIT.get();
            case ZombiePiglinProd.itemName -> EntityRegistrar.ZOMBIE_PIGLIN_UNIT.get();
            case ZoglinProd.itemName -> EntityRegistrar.ZOGLIN_UNIT.get();
            case PolarBearProd.itemName -> EntityRegistrar.POLAR_BEAR_UNIT.get();
            case GrizzlyBearProd.itemName -> EntityRegistrar.GRIZZLY_BEAR_UNIT.get();
            case PandaProd.itemName -> EntityRegistrar.PANDA_UNIT.get();
            case WolfProd.itemName -> EntityRegistrar.WOLF_UNIT.get();
            case LlamaProd.itemName -> EntityRegistrar.LLAMA_UNIT.get();
            case VillagerLlamaProd.itemName -> EntityRegistrar.VILLAGER_LLAMA_UNIT.get();
            case BeeProd.itemName -> EntityRegistrar.BEE_UNIT.get();
            case "Killer Rabbit" -> EntityRegistrar.KILLER_RABBIT_UNIT.get();
            case "Militia" -> EntityRegistrar.MILITIA_UNIT.get();
            case com.solegendary.reignofnether.unit.units.monsters.PhantomProd.itemName -> EntityRegistrar.PHANTOM_UNIT.get();
            case com.solegendary.reignofnether.unit.units.piglins.LavaTankProd.itemName -> EntityRegistrar.LAVA_TANK_UNIT.get();
            case com.solegendary.reignofnether.unit.units.piglins.NetherGolemProd.itemName -> EntityRegistrar.NETHER_GOLEM_UNIT.get();
            case com.solegendary.reignofnether.unit.units.piglins.PiglinMortarProd.itemName -> EntityRegistrar.PIGLIN_MORTAR_UNIT.get();
            case com.solegendary.reignofnether.unit.units.piglins.NetherGuardProd.itemName -> EntityRegistrar.NETHER_GUARD_UNIT.get();
            case com.solegendary.reignofnether.unit.units.villagers.SteamChariotProd.itemName -> EntityRegistrar.STEAM_CHARIOT_UNIT.get();
            case com.solegendary.reignofnether.unit.units.piglins.GildedTuskerProd.itemName -> EntityRegistrar.GILDED_TUSKER_UNIT.get();
            case com.solegendary.reignofnether.unit.units.piglins.PiglinTarkanProd.itemName -> EntityRegistrar.PIGLIN_TARKAN_UNIT.get();
            case com.solegendary.reignofnether.unit.units.piglins.PiglinDoctorProd.itemName -> EntityRegistrar.PIGLIN_DOCTOR_UNIT.get();
            case com.solegendary.reignofnether.unit.units.monsters.AcidThrowerProd.itemName -> EntityRegistrar.ACID_THROWER_UNIT.get();
            case com.solegendary.reignofnether.unit.units.monsters.CorpseWagonProd.itemName -> EntityRegistrar.CORPSE_WAGON_UNIT.get();
            case com.solegendary.reignofnether.unit.units.monsters.FlittermassSwarmProd.itemName -> EntityRegistrar.FLITTERMASS_SWARM_UNIT.get();
            case com.solegendary.reignofnether.unit.units.monsters.BonecrackCrawlerProd.itemName -> EntityRegistrar.BONECRACK_CRAWLER_UNIT.get();
            case com.solegendary.reignofnether.unit.units.monsters.AbominationProd.itemName -> EntityRegistrar.ABOMINATION_UNIT.get();
            case com.solegendary.reignofnether.unit.units.monsters.CaveSpiderProd.itemName -> EntityRegistrar.CAVE_SPIDER_UNIT.get();
            case com.solegendary.reignofnether.unit.units.monsters.ZombieBruteProd.itemName -> EntityRegistrar.ZOMBIE_BRUTE_UNIT.get();
            case com.solegendary.reignofnether.unit.units.illagers.WarBearProd.itemName -> EntityRegistrar.WAR_BEAR_UNIT.get();
            case com.solegendary.reignofnether.unit.units.illagers.NordicTroopsProd.itemName -> EntityRegistrar.NORDIC_TROOPS_UNIT.get();
            case com.solegendary.reignofnether.unit.units.illagers.AirshipProd.itemName -> EntityRegistrar.AIRSHIP_UNIT.get();
            case com.solegendary.reignofnether.unit.units.illagers.MountedCatapultProd.itemName -> EntityRegistrar.MOUNTED_CATAPULT_UNIT.get();
            case com.solegendary.reignofnether.unit.units.illagers.WarWagonProd.itemName -> EntityRegistrar.WAR_WAGON_UNIT.get();
            case com.solegendary.reignofnether.unit.units.illagers.CamelRiderProd.itemName -> EntityRegistrar.CAMEL_RIDER_UNIT.get();
            case com.solegendary.reignofnether.unit.units.illagers.MountedCrossbowmanProd.itemName -> EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT.get();
            case BoomhandGunnerProd.itemName -> EntityRegistrar.BOOMHAND_GUNNER_UNIT.get();
            case BombardCannonProd.itemName -> EntityRegistrar.BOMBARD_CANNON_UNIT.get();
            case SteamTankProd.itemName -> EntityRegistrar.STEAM_TANK_UNIT.get();
            case SteamVanguardProd.itemName -> EntityRegistrar.STEAM_VANGUARD_UNIT.get();
            case WizardProd.itemName -> EntityRegistrar.WIZARD_UNIT.get();
            case KnightProd.itemName -> EntityRegistrar.KNIGHT_UNIT.get();
            case FieldMedicProd.itemName -> EntityRegistrar.FIELD_MEDIC_UNIT.get();
            default -> {
                for (var item : com.solegendary.reignofnether.building.production.ProductionItems.ancient())   // ROCE: the Ancient units
                    if (item.getItemName().equals(unitName))
                        yield item.entityType();
                var hull = com.solegendary.reignofnether.roce.ShipProd.hullOf(unitName);
                yield hull == null ? null : com.solegendary.reignofnether.roce.ShipPrototypeCommand.type(hull);
            }
        };
    }
}
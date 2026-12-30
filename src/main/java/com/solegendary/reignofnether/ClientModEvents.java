package com.solegendary.reignofnether;

import com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer;
import com.solegendary.reignofnether.unit.modelling.models.RoceBbModel;
import com.solegendary.reignofnether.blocks.InvisibleBlockRenderer;
import com.solegendary.reignofnether.blocks.SkullTypes;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingUtils;
import com.solegendary.reignofnether.building.buildings.placements.PortalPlacement;
import com.solegendary.reignofnether.entities.models.MagicProjectileModel;
import com.solegendary.reignofnether.entities.renderers.*;
import com.solegendary.reignofnether.fogofwar.FogTintingBakedModel;
import com.solegendary.reignofnether.fogofwar.FogTintingBlockColor;
import com.solegendary.reignofnether.mixin.fogofwar.BlockColorsAccessor;
import com.solegendary.reignofnether.guiscreen.TopdownGui;
import com.solegendary.reignofnether.particles.*;
import com.solegendary.reignofnether.registrars.*;
import com.solegendary.reignofnether.unit.modelling.layers.GlintLayer;
import com.solegendary.reignofnether.unit.modelling.models.*;
import com.solegendary.reignofnether.unit.modelling.renderers.*;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.HashSet;
import java.util.List;

@Mod.EventBusSubscriber(modid = ReignOfNether.MOD_ID, bus = Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerFjordArms(ModelEvent.RegisterAdditional evt) {
        com.solegendary.reignofnether.unit.modelling.renderers.RoceFjordArms.register(evt);
    }

    // wrap every baked model so the fog tint applies to untinted quads
    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult evt) {
        var models = evt.getModels();
        for (var entry : models.entrySet()) {
            entry.setValue(new FogTintingBakedModel(entry.getValue()));
        }
    }

    // LOWEST so we wrap after vanilla and other mods
    @SubscribeEvent(priority = EventPriority.LOWEST)
    @OnlyIn(Dist.CLIENT)
    public static void onBlockColourEvent(RegisterColorHandlersEvent.Block evt) {
        evt.register((bs, blockAndTintGetter, bp, tintIndex) -> {
            int tint = 0xFFFFFF;
            if (bp != null) {
                BuildingPlacement building = BuildingUtils.findBuilding(true, bp);
                if (building instanceof PortalPlacement portal) {
                    switch (portal.getPortalType()) {
                        case CIVILIAN -> tint = 0x00FF00;
                        case MILITARY -> tint = 0xFF0000;
                        case TRANSPORT -> tint = 0x0000FF;
                    }
                }
            }
            return tint;
        }, Blocks.NETHER_PORTAL);

        evt.register(
                (state, level, pos, tintIndex) -> 0xE0E0E0,
                BlockRegistrar.WRAITH_SNOW_LAYER.get()
        );

        // wrap every block's provider with the fog multiplier; biome-tinted ones only fog their untinted quads
        // (BiomeColorsMixin fogs the biome colour itself)
        java.util.Set<Block> biomeTinted = java.util.Set.of(
                Blocks.GRASS_BLOCK, Blocks.FERN, Blocks.GRASS, Blocks.POTTED_FERN,
                Blocks.PINK_PETALS, Blocks.SUGAR_CANE, Blocks.LARGE_FERN, Blocks.TALL_GRASS,
                Blocks.OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES,
                Blocks.DARK_OAK_LEAVES, Blocks.VINE, Blocks.MANGROVE_LEAVES,
                Blocks.WATER, Blocks.BUBBLE_COLUMN
        );
        BlockColors blockColors = evt.getBlockColors();
        java.util.Map<Holder.Reference<Block>, BlockColor> map =
                ((BlockColorsAccessor) (Object) blockColors).getBlockColors();
        for (Block block : ForgeRegistries.BLOCKS.getValues()) {
            BlockColor existing = map.get(ForgeRegistries.BLOCKS.getDelegateOrThrow(block));
            evt.register(new FogTintingBlockColor(existing, biomeTinted.contains(block)), block);
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers evt) {
        evt.registerEntityRenderer(EntityRegistrar.ZOMBIE_UNIT.get(), ZombieRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.ZOMBIE_PIGLIN_UNIT.get(), PiglinUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.ZOGLIN_UNIT.get(), ZoglinRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.SKELETON_UNIT.get(), SkeletonRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.HUSK_UNIT.get(), HuskRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.DROWNED_UNIT.get(), DrownedRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.STRAY_UNIT.get(), StrayRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.BOGGED_UNIT.get(), BoggedUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.SKELETON_VANGUARD_UNIT.get(), SkeletonVanguardRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.CREEPER_UNIT.get(), CreeperRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.SPIDER_UNIT.get(), SpiderRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.POISON_SPIDER_UNIT.get(), PoisonSpiderUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.WRAITH_UNIT.get(), WraithRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.VILLAGER_UNIT.get(), VillagerUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.SLAVE_UNIT.get(), com.solegendary.reignofnether.unit.modelling.renderers.SlaveUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.DARK_FOOTMAN_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_footman", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ANCIENT), "ancient_footman", 0.9375F, 0.5F, true));
        evt.registerEntityRenderer(EntityRegistrar.SHIELD_ARCHER_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_shield_archer", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ANCIENT), "ancient_shield_archer", 0.9375F, 0.5F, true));
        evt.registerEntityRenderer(EntityRegistrar.FLAMETHROWER_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_flamethrower", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ANCIENT), "ancient_flamethrower", 0.9375F, 0.5F, true));
        evt.registerEntityRenderer(EntityRegistrar.IMMORTAL_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_immortal", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ANCIENT), "ancient_immortal", 0.9375F, 0.5F, true));
        evt.registerEntityRenderer(EntityRegistrar.GLADIATOR_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_gladiator", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ANCIENT), "ancient_gladiator", 1.0F, 0.9F, true));
        evt.registerEntityRenderer(EntityRegistrar.KIPCHACK_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_kipchack", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ANCIENT), "ancient_kipchack", 1.0F, 0.8F, true));
        evt.registerEntityRenderer(EntityRegistrar.STORM_ROC_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_storm_roc", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ANCIENT), "ancient_storm_roc", 1.0F, 1.0F, false));
        evt.registerEntityRenderer(EntityRegistrar.ORGAN_BALLISTA_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_ballista", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ANCIENT), "ancient_ballista", 1.0F, 1.0F, true));
        evt.registerEntityRenderer(EntityRegistrar.DEMOLISHER_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_demolisher", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ANCIENT), "ancient_demolisher", 1.0F, 1.1F, true));
        evt.registerEntityRenderer(EntityRegistrar.CATAPHRACT_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_cataphract", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ANCIENT), "ancient_cataphract", 1.0F, 0.9F, true));
        evt.registerEntityRenderer(EntityRegistrar.PLAGUE_DOCTOR_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_doctor", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ANCIENT), "ancient_doctor", 0.9375F, 0.5F, true));
        evt.registerEntityRenderer(EntityRegistrar.PRIEST_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_priest", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ANCIENT), "ancient_priest", 0.9375F, 0.5F, true));
        evt.registerEntityRenderer(EntityRegistrar.PEASANT_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_peasant", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.PEASANT), "ancient_peasant", 0.9375F, 0.5F, true));
        evt.registerEntityRenderer(EntityRegistrar.DARK_SHEEP.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("ancient_dark_sheep", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.GRAZER), "ancient_dark_sheep", 0.7F, 0.6F, true));
        evt.registerEntityRenderer(EntityRegistrar.SCOUT_DOG_UNIT.get(), DogUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.SCOUT_CAT_UNIT.get(), CatUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.MILITIA_UNIT.get(), VillagerUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.PHANTOM_UNIT.get(), com.solegendary.reignofnether.unit.modelling.renderers.PhantomUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.LAVA_TANK_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("lava_tank", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.WAGON), "lava_tank", 0.42F, 1.5F, true));
        evt.registerEntityRenderer(EntityRegistrar.NETHER_GOLEM_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("nether_golem", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.CLIPS), "nether_golem", 1.0F, 0.9F, true));
        evt.registerEntityRenderer(EntityRegistrar.PIGLIN_MORTAR_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("piglin_mortar", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.CLIPS), "piglin_mortar", 0.9F, 1.1F, true));
        evt.registerEntityRenderer(EntityRegistrar.NETHER_GUARD_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("nether_guard", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.GUARD), "nether_guard", 0.95F, 0.6F, true));
        evt.registerEntityRenderer(EntityRegistrar.STEAM_CHARIOT_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("steam_chariot", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.CLIPS), "steam_chariot", 1.0F, 1.0F, true));
        evt.registerEntityRenderer(EntityRegistrar.GILDED_TUSKER_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("gilded_tusker", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.TUSKER), "gilded_tusker", 1.0F, 1.2F, true));
        evt.registerEntityRenderer(EntityRegistrar.PIGLIN_TARKAN_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("piglin_tarkan", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.TARKAN), "piglin_tarkan", 1.0F, 0.9F, false));
        evt.registerEntityRenderer(EntityRegistrar.PIGLIN_DOCTOR_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("piglin_doctor", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.DOCTOR), "piglin_doctor", 1.0F, 0.5F, false));
        evt.registerEntityRenderer(EntityRegistrar.THROWN_JAVELIN.get(), com.solegendary.reignofnether.unit.modelling.renderers.ThrownJavelinRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.HEALING_WARD.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("healing_ward", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.PROP), "healing_ward", 1.0F, 0.5F, false));
        evt.registerEntityRenderer(EntityRegistrar.SCOUT_EYE.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("scout_eye", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.PROP), "scout_eye", 1.0F, 0.5F, false));
        evt.registerEntityRenderer(EntityRegistrar.ACID_THROWER_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("acid_thrower", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.ACID), "acid_thrower", 0.8F, 1.2F, false));
        evt.registerEntityRenderer(EntityRegistrar.ACID_BOTTLE.get(), ctx -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(ctx, 1.0F, true));
        evt.registerEntityRenderer(EntityRegistrar.CORPSE_WAGON_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("corpse_wagon", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.WAGON), "corpse_wagon", 0.33F, 0.9F, true));
        evt.registerEntityRenderer(EntityRegistrar.FLITTERMASS_SWARM_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("flittermass_swarm", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.CREATURE), "flittermass_swarm", 1.0F, 0.9F, true));
        evt.registerEntityRenderer(EntityRegistrar.BONECRACK_CRAWLER_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("bonecrack_crawler", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.CREATURE), "bonecrack_crawler", 1.0F, 1.0F, true));
        evt.registerEntityRenderer(EntityRegistrar.CAVE_SPIDER_UNIT.get(), com.solegendary.reignofnether.unit.modelling.renderers.CaveSpiderUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.ZOMBIE_BRUTE_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceTeamBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("chainhook_brute", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.HEAVY), "horde_heavies", com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit.MODEL_SCALE, 0.9F, true, "purple"));   // art supplied by the project owner; one atlas for both Horde heavies
        evt.registerEntityRenderer(EntityRegistrar.ABOMINATION_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceTeamBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("abomination", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.HEAVY), "horde_heavies", com.solegendary.reignofnether.unit.units.monsters.AbominationUnit.MODEL_SCALE, 1.3F, true, "purple"));   // art supplied by the project owner; one atlas for both Horde heavies
        evt.registerEntityRenderer(EntityRegistrar.WAR_BEAR_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("war_bear", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.WAR_BEAR), "war_bear", 1.15F, 1.5F, true));
        evt.registerEntityRenderer(EntityRegistrar.NORDIC_TROOPS_UNIT.get(), com.solegendary.reignofnether.unit.modelling.renderers.RoceIllagerSkinRenderers.NordicTroops::new);
        evt.registerEntityRenderer(EntityRegistrar.AIRSHIP_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("airship", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.AIRSHIP), "airship", 1.4F, 1.2F, false));
        evt.registerEntityRenderer(EntityRegistrar.WAR_WAGON_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("war_wagon", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.WAGON), "war_wagon", 0.9F, 1.4F, false));
        evt.registerEntityRenderer(EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("mounted_catapult", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.CLIPS), "mounted_catapult", 1.0F, 1.3F, true));
        evt.registerEntityRenderer(EntityRegistrar.CAMEL_RIDER_UNIT.get(), com.solegendary.reignofnether.unit.modelling.renderers.RoceIllagerSkinRenderers.CamelRider::new);
        evt.registerEntityRenderer(EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT.get(), com.solegendary.reignofnether.unit.modelling.renderers.RoceIllagerSkinRenderers.MountedCrossbowman::new);
        evt.registerEntityRenderer(EntityRegistrar.ROCKET_SOLDIER_UNIT.get(), VillagerUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.KNIGHT_UNIT.get(), VillagerUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.FIELD_MEDIC_UNIT.get(), VillagerUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.ASHIGARU_UNIT.get(), VillagerUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.SWORDMAN_UNIT.get(), VillagerUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.BOOMHAND_GUNNER_UNIT.get(), ctx -> new RoceBbRenderer<>(ctx, new RoceBbModel<>("boomhand_gunner", RoceBbModel.Kind.BOOMHAND), "boomhand_gunner", 1.15F, 0.9F, true));
        evt.registerEntityRenderer(EntityRegistrar.STEAM_TANK_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("steam_tank", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.TANK), "steam_tank", 1.0F, 1.4F, false));   // Steam Tank (Ironvale V2, by the project owner)
        evt.registerEntityRenderer(EntityRegistrar.STEAM_VANGUARD_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceTeamBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("steam_vanguard", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.VANGUARD), "steam_vanguard", 1.0F, 0.5F, true));   // Steam Vanguard (by the project owner), one texture per player colour
        evt.registerEntityRenderer(EntityRegistrar.BOMBARD_CANNON_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("villager_cannon", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.CATAPULT), "villager_cannon", 1.0F, 0.9F, true));   // Cannon (Nova Studio, @Hieu02)
        evt.registerEntityRenderer(EntityRegistrar.WIZARD_UNIT.get(), ctx -> new RoceBbRenderer<>(ctx, new RoceBbModel<>("wizard", RoceBbModel.Kind.WIZARD), "wizard", 0.88F, 0.6F, true));
        evt.registerEntityRenderer(EntityRegistrar.TEMPORARY_MILITIA_UNIT.get(), VillagerUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.ZOMBIE_VILLAGER_UNIT.get(), ZombieVillagerUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.BAT_UNIT.get(), BatUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.PILLAGER_UNIT.get(), PillagerUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.VINDICATOR_UNIT.get(), VindicatorUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.RAIDER_UNIT.get(), RaiderUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.WINDCALLER_UNIT.get(), WindcallerRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.IRON_GOLEM_UNIT.get(), IronGolemRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.WITCH_UNIT.get(), WitchRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.EVOKER_UNIT.get(), EvokerUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.ENDERMAN_UNIT.get(), EndermanRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.WARDEN_UNIT.get(), WardenRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.RAVAGER_UNIT.get(), RavagerUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.SILVERFISH_UNIT.get(), SilverfishRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.GRUNT_UNIT.get(), PiglinUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.STRIDER_UNIT.get(), StriderRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.BRUTE_UNIT.get(), PiglinUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.HEADHUNTER_UNIT.get(), PiglinUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.MARAUDER_UNIT.get(), MarauderRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.HOGLIN_UNIT.get(), HoglinRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.BABY_HOGLIN_UNIT.get(), BabyHoglinUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.ARMOURED_HOGLIN_UNIT.get(), ArmouredHoglinUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.BLAZE_UNIT.get(), BlazeUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.WITHER_SKELETON_UNIT.get(), WitherSkeletonRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.WITHERBORN_UNIT.get(), WitherbornRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.GHAST_UNIT.get(), GhastUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.GYRODYNE_UNIT.get(), ctx -> new com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer<>(ctx, new com.solegendary.reignofnether.unit.modelling.models.RoceBbModel<>("gyrodyne", com.solegendary.reignofnether.unit.modelling.models.RoceBbModel.Kind.GYRO), "gyrodyne", 1.0F, 0.9F, false));
        evt.registerEntityRenderer(EntityRegistrar.MAGMA_CUBE_UNIT.get(), MagmaCubeUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.SLIME_UNIT.get(), SlimeUnitRenderer::new);

        evt.registerEntityRenderer(EntityRegistrar.ROYAL_GUARD_UNIT.get(), RoyalGuardRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.ENCHANTER_UNIT.get(), EnchanterRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.NECROMANCER_UNIT.get(), NecromancerRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.WRETCHED_WRAITH_UNIT.get(), WretchedWraithRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.PIGLIN_MERCHANT_UNIT.get(), PiglinMerchantRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.WILDFIRE_UNIT.get(), WildfireRenderer::new);

        evt.registerEntityRenderer(EntityRegistrar.POLAR_BEAR_UNIT.get(), PolarBearRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.GRIZZLY_BEAR_UNIT.get(), GrizzlyBearRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.PANDA_UNIT.get(), PandaRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.WOLF_UNIT.get(), WolfRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.LLAMA_UNIT.get(), LlamaUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.VILLAGER_LLAMA_UNIT.get(), VillagerLlamaUnitRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.BEE_UNIT.get(), BeeRenderer::new);

        evt.registerEntityRenderer(EntityRegistrar.PHANTOM_SUMMON.get(), PhantomRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.KILLER_RABBIT_UNIT.get(), RabbitRenderer::new);

        evt.registerEntityRenderer(EntityRegistrar.ADJUSTABLE_PRIMED_TNT.get(), TntRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.THROWABLE_TNT_PROJECTILE.get(), ThrowableTntRenderer::new);
        for (var hull : com.solegendary.reignofnether.roce.ShipPrototype.Hull.values()) {   // fleet prototypes
            evt.registerEntityRenderer(com.solegendary.reignofnether.roce.ShipPrototypeCommand.type(hull), ctx -> new com.solegendary.reignofnether.roce.ShipPrototypeRenderer(ctx, hull.model));
        }
        evt.registerEntityRenderer(EntityRegistrar.SHIP_BOLT.get(), com.solegendary.reignofnether.roce.ShipBoltRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.ROCE_SHELL.get(), com.solegendary.reignofnether.unit.modelling.renderers.RocketShellRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.THROWN_TORCH.get(), com.solegendary.reignofnether.unit.modelling.renderers.ThrownTorchRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.GUN_ROUND.get(), com.solegendary.reignofnether.unit.modelling.renderers.GunRoundRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.THROWN_HERO_EXPERIENCE_BOTTLE.get(), ThrownItemRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.NECROMANCER_PROJECTILE.get(), NecromancerProjectileRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.WINDCALLER_PROJECTILE.get(), WindcallerProjectileRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.WRAITH_SNOWBALL.get(), ThrownItemRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.MOLTEN_BOMB_PROJECTILE.get(), (ctx) -> new ThrownItemRenderer<>(ctx, 3.0F, true));
        evt.registerEntityRenderer(EntityRegistrar.TOTEM_OF_REGENERATION.get(), TotemOfRegenerationRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.TOTEM_OF_CASTING.get(), TotemOfCastingRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.TOTEM_OF_PROTECTION.get(), TotemOfProtectionRenderer::new);
        evt.registerEntityRenderer(EntityRegistrar.TOTEM_OF_SHIELDING.get(), TotemOfShieldingRenderer::new);
    }

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public static void onClientSetupEvent(FMLClientSetupEvent evt) {
        evt.enqueueWork(() -> {
            MenuScreens.register(ContainerRegistrar.TOPDOWNGUI_CONTAINER.get(), TopdownGui::new);
            ItemBlockRenderTypes.setRenderLayer(
                    BlockRegistrar.UNEXTINGUISHABLE_SOUL_FIRE.get(),
                    RenderType.cutout()
            );
        });
        evt.enqueueWork(() -> {
            SkullBlockRenderer.SKIN_BY_TYPE.put(
                    SkullTypes.DROWNED,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/zombie/drowned.png")
            );
        });
        evt.enqueueWork(() -> {
            SkullBlockRenderer.SKIN_BY_TYPE.put(
                    SkullTypes.HUSK,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/zombie/husk.png")
            );
        });
        evt.enqueueWork(() -> {
            SkullBlockRenderer.SKIN_BY_TYPE.put(
                    SkullTypes.STRAY,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/skeleton/stray.png")
            );
        });
        evt.enqueueWork(() -> {
            SkullBlockRenderer.SKIN_BY_TYPE.put(
                    SkullTypes.BOGGED,
                    ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/bogged_overlay.png")
            );
        });

        BlockEntityType.SKULL.validBlocks = new HashSet<>(BlockEntityType.SKULL.validBlocks);
        BlockEntityType.SKULL.validBlocks.add(BlockRegistrar.DROWNED_HEAD.get());
        BlockEntityType.SKULL.validBlocks.add(BlockRegistrar.HUSK_HEAD.get());
        BlockEntityType.SKULL.validBlocks.add(BlockRegistrar.STRAY_SKULL.get());
        BlockEntityType.SKULL.validBlocks.add(BlockRegistrar.BOGGED_SKULL.get());
        BlockEntityType.SKULL.validBlocks.add(BlockRegistrar.DROWNED_WALL_HEAD.get());
        BlockEntityType.SKULL.validBlocks.add(BlockRegistrar.HUSK_WALL_HEAD.get());
        BlockEntityType.SKULL.validBlocks.add(BlockRegistrar.STRAY_WALL_SKULL.get());
        BlockEntityType.SKULL.validBlocks.add(BlockRegistrar.BOGGED_WALL_SKULL.get());
    }

    @SubscribeEvent
    public static void onCreateSkullModels(EntityRenderersEvent.CreateSkullModels evt) {
        EntityModelSet modelSet = evt.getEntityModelSet();
        evt.registerSkullModel(
                SkullTypes.DROWNED,
                new SkullModel(modelSet.bakeLayer(ModelLayers.ZOMBIE_HEAD))
        );
        evt.registerSkullModel(
                SkullTypes.HUSK,
                new SkullModel(modelSet.bakeLayer(ModelLayers.ZOMBIE_HEAD))
        );
        evt.registerSkullModel(
                SkullTypes.STRAY,
                new SkullModel(modelSet.bakeLayer(ModelLayers.SKELETON_SKULL))
        );
        evt.registerSkullModel(
                SkullTypes.BOGGED,
                new SkullModel(modelSet.bakeLayer(ModelLayers.SKELETON_SKULL))
        );
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers evt) {
        evt.registerBlockEntityRenderer(BlockEntityRegistrar.INVISIBLE_BLOCK_ENTITY.get(), InvisibleBlockRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(VillagerUnitModel.LAYER_LOCATION, VillagerUnitModel::createBodyLayer);
        event.registerLayerDefinition(com.solegendary.reignofnether.unit.modelling.models.RoceSlaveModel.LAYER_LOCATION, com.solegendary.reignofnether.unit.modelling.models.RoceSlaveModel::createBodyLayer);
        event.registerLayerDefinition(RoyalGuardModel.LAYER_LOCATION, RoyalGuardModel::createBodyLayer);
        event.registerLayerDefinition(NecromancerModel.LAYER_LOCATION, NecromancerModel::createBodyLayer);
        event.registerLayerDefinition(PiglinMerchantModel.LAYER_LOCATION, PiglinMerchantModel::createBodyLayer);
        event.registerLayerDefinition(WitherbornModel.LAYER_LOCATION, WitherbornModel::createBodyLayer);
        event.registerLayerDefinition(SkeletonVanguardModel.LAYER_LOCATION, SkeletonVanguardModel::createBodyLayer);
        event.registerLayerDefinition(MarauderModel.LAYER_LOCATION, MarauderModel::createBodyLayer);
        event.registerLayerDefinition(ArmouredHoglinUnitModel.LAYER_LOCATION, ArmouredHoglinUnitModel::createBodyLayer);
        event.registerLayerDefinition(MagicProjectileModel.LAYER_LOCATION, MagicProjectileModel::createBodyLayer);
        event.registerLayerDefinition(EnchanterModel.LAYER_LOCATION, EnchanterModel::createBodyLayer);
        event.registerLayerDefinition(WretchedWraithModel.LAYER_LOCATION, WretchedWraithModel::createBodyLayer);
        event.registerLayerDefinition(WildfireModel.LAYER_LOCATION, WildfireModel::createBodyLayer);
        event.registerLayerDefinition(WindcallerModel.LAYER_LOCATION, WindcallerModel::createBodyLayer);
        event.registerLayerDefinition(WraithModel.LAYER_LOCATION, WraithModel::createBodyLayer);
        event.registerLayerDefinition(TotemOfRegenerationModel.LAYER_LOCATION, TotemOfRegenerationModel::createBodyLayer);
        event.registerLayerDefinition(TotemOfCastingModel.LAYER_LOCATION, TotemOfCastingModel::createBodyLayer);
        event.registerLayerDefinition(TotemOfShieldingModel.LAYER_LOCATION, TotemOfShieldingModel::createBodyLayer);
        event.registerLayerDefinition(TotemOfProtectionModel.LAYER_LOCATION, TotemOfProtectionModel::createBodyLayer);
        event.registerLayerDefinition(AbstractVillagerUnitRenderer.VILLAGER_ARMOR_OUTER_LAYER, IllagerArmorModel::createOuterArmorLayer);
        event.registerLayerDefinition(AbstractVillagerUnitRenderer.VILLAGER_ARMOR_INNER_LAYER, IllagerArmorModel::createInnerArmorLayer);
    }

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public static void registerParticles(RegisterParticleProvidersEvent evt) {
        evt.registerSpriteSet(
                ParticleRegistrar.BIG_ENCHANT.get(),
                BigEnchantParticle.Provider::new
        );
        evt.registerSpriteSet(
                ParticleRegistrar.BIG_SOUL_FLAME.get(),
                BigSoulFlameParticle.Provider::new
        );
        evt.registerSpriteSet(
                ParticleRegistrar.LEVEL_UP.get(),
                LevelUpParticle.Provider::new
        );
        evt.registerSpriteSet(
                ParticleRegistrar.FLOATING_CRIT.get(),
                AbstractFloatingParticle.Provider::new
        );
        evt.registerSpriteSet(
                ParticleRegistrar.FLOATING_HEART.get(),
                FloatingHeartParticle.Provider::new
        );
        evt.registerSpriteSet(
                ParticleRegistrar.MANA.get(),
                ManaParticle.Provider::new
        );
        evt.registerSpriteSet(
                ParticleRegistrar.BIG_VIBRATION.get(),
                BigVibrationParticle.Provider::new
        );
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES.getValues()) {
            LivingEntityRenderer living;
            try {
                living = event.getRenderer((EntityType) type);
            } catch (ClassCastException e) {
                continue; // not a living entity renderer
            }
            if (living != null) {
                living.addLayer(new GlintLayer(living));
            }
        }
        // Players use separate renderers
        for (String skin : event.getSkins()) {
            LivingEntityRenderer player = event.getSkin(skin);
            if (player != null) player.addLayer(new GlintLayer(player));
        }
    }
}


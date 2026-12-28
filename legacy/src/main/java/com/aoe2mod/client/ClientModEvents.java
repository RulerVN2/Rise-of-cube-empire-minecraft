package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.ThrownJavelin;
import com.aoe2mod.registry.ModEntities;
import com.aoe2mod.registry.ModItems;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    /**
     * Unit bows and crossbows need the model properties (pull/pulling/charged/firework)
     * to swap textures when drawing, like vanilla bows / crossbows.
     */
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        com.aoe2mod.client.ClientHitboxes.init();
        event.enqueueWork(() -> {
            for (Item item : net.minecraftforge.registries.ForgeRegistries.ITEMS.getValues()) {          // every bow / crossbow of the mod (including Chu Ko Nu, Mangudai, ...)
                var key = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item);
                if (key == null || !Aoe2Mod.MODID.equals(key.getNamespace())) continue;
                if (item instanceof net.minecraft.world.item.BowItem) {
                    ItemProperties.register(item, new ResourceLocation("pull"), (stack, level, entity, seed) -> {
                        if (entity == null || entity.getUseItem() != stack) return 0.0F;
                        return (float) (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
                    });
                    ItemProperties.register(item, new ResourceLocation("pulling"), (stack, level, entity, seed) ->
                            entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
                } else if (item instanceof CrossbowItem) {
                    ItemProperties.register(item, new ResourceLocation("pull"), (stack, level, entity, seed) -> {
                        if (entity == null) return 0.0F;
                        return CrossbowItem.isCharged(stack) ? 0.0F
                                : (float) (stack.getUseDuration() - entity.getUseItemRemainingTicks())
                                        / (float) CrossbowItem.getChargeDuration(stack);
                    });
                    ItemProperties.register(item, new ResourceLocation("pulling"), (stack, level, entity, seed) ->
                            entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                                    && !CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
                    ItemProperties.register(item, new ResourceLocation("charged"), (stack, level, entity, seed) ->
                            entity != null && CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
                    ItemProperties.register(item, new ResourceLocation("firework"), (stack, level, entity, seed) ->
                            entity != null && CrossbowItem.isCharged(stack)
                                    && CrossbowItem.containsChargedProjectile(stack, Items.FIREWORK_ROCKET) ? 1.0F : 0.0F);
                }
            }
        });
    }

    /** Tint layer 0 (grey) of armour/shield icons by dye colour; layer 1 (overlay) unchanged. */
    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0
                        ? ((DyeableLeatherItem) stack.getItem()).getColor(stack) : -1,
                ModItems.DYEABLE_ARMOR.stream().map(RegistryObject::get).toArray(Item[]::new));
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(com.aoe2mod.registry.ModBlockEntities.OWNED.get(), CoreBlockRenderer::new);     // v808
        event.registerEntityRenderer(ModEntities.JAVELIN.get(), JavelinRenderer::new);
        event.registerEntityRenderer(ModEntities.UNIT_ARROW.get(), net.minecraft.client.renderer.entity.TippableArrowRenderer::new);     // v676
        event.registerEntityRenderer(ModEntities.UNIT_SPIT.get(), net.minecraft.client.renderer.entity.LlamaSpitRenderer::new);     // v679
        event.registerEntityRenderer(ModEntities.TOWER_ARROW.get(), net.minecraft.client.renderer.entity.TippableArrowRenderer::new);
        event.registerEntityRenderer(ModEntities.SIEGE_BOULDER.get(), BoulderRenderer::new);
        event.registerEntityRenderer(ModEntities.SIEGE_BOLT.get(), BoltRenderer::new);
        event.registerEntityRenderer(ModEntities.VILLAGER.get(), VillagerRenderer::new);
        event.registerEntityRenderer(ModEntities.DUMMY_TARGET.get(), DummyTargetRenderer::new);
        ModEntities.UNITS.forEach((unit, type) -> {
            if (unit.id.equals("battering_ram") || unit.id.equals("capped_ram") || unit.id.equals("ravager")) event.registerEntityRenderer(type.get(), RavagerRamRenderer::new);   // v576: Ram = Ravager vanilla
            else if (unit.id.equals("airship")) event.registerEntityRenderer(type.get(), AirshipRenderer::new);          // v613: Illager air units
            else if (unit.id.equals("gyrodyne")) event.registerEntityRenderer(type.get(), GyrodyneRenderer::new);         // v605: Human air units
            else if (unit.id.equals("corpse_wagon")) event.registerEntityRenderer(type.get(), GraveHaulerRenderer::new);   // v773: Grave Hauler (CC BY, @yair), replaces the old model
            else if (unit.id.equals("mounted_catapult")) event.registerEntityRenderer(type.get(), MountedCatapultRenderer::new);   // v939: Rook (Blockbench, pulled by a vanilla horse, team colour = texture)
            else if (unit.id.equals("zombie_brute")) event.registerEntityRenderer(type.get(), ctx -> new BbEntityRenderer(ctx, new ChainhookBruteModel(), "chainhook_brute", 0.8F, 1.0F, false));   // v792: Chainhook Brute (CC BY, @yair)
            else if (unit.id.equals("marauder")) event.registerEntityRenderer(type.get(), MarauderRenderer::new);   // v823: RoN Marauder model
            else if (unit.id.equals("boomhand_gunner")) event.registerEntityRenderer(type.get(), ctx -> new BbEntityRenderer(ctx, new BoomhandGunnerModel(), "boomhand_gunner", 1.7F, 0.9F, true));   // v820: Boomhand Gunner (CC BY, @yair)
            else if (unit.id.equals("bonecrack_crawler")) event.registerEntityRenderer(type.get(), ctx -> new BbEntityRenderer(ctx, new BonecrackCrawlerModel(), "bonecrack_crawler", 1.0F, 0.9F, false));   // v818: Bonecrack Crawler (CC BY, @yair)
            else if (unit.id.equals("flittermass_swarm")) event.registerEntityRenderer(type.get(), ctx -> new BbEntityRenderer(ctx, new FlittermassSwarmModel(), "flittermass_swarm", 0.9F, 1.1F, false));   // v818: Flittermass Swarm (CC BY, @yair)
            else if (unit.id.equals("gilded_tusker")) event.registerEntityRenderer(type.get(), ctx -> new BbEntityRenderer(ctx, new GildedTuskerModel(), "gilded_tusker", 1.3F, 1.6F, true));   // v797: Gilded Tusker (CC BY, @yair)
            else if (unit.id.equals("lava_tank")) event.registerEntityRenderer(type.get(), ctx -> new BbEntityRenderer(ctx, new LavaTankModel(), "lava_tank", 0.55F, 1.4F, true));   // v827: Piglin Lava Tank (owner-supplied model)
            else if (unit.id.equals("war_bear")) event.registerEntityRenderer(type.get(), ctx -> new BbEntityRenderer(ctx, new WarBearModel(), "war_bear", 1.25F, 1.3F, true));   // v904: War Bear ("Bramblehide Bear", CC BY, @yair)
            else if (unit.id.equals("wizard")) event.registerEntityRenderer(type.get(), ctx -> new BbEntityRenderer(ctx, new WizardModel(), "wizard", 0.82F, 0.6F, false));   // v795: Wizard NPC (CC BY, @phillay)
            else if (unit.id.equals("stray_goat")) event.registerEntityRenderer(type.get(), ctx -> new BbEntityRenderer(ctx, new StrayGoatModel(), "stray_goat", 0.9F, 0.8F, true));   // v792: Stray Goat (CC BY, @elma_taburlas)
            else if (unit.isSiege()) event.registerEntityRenderer(type.get(), ctx -> new SiegeRenderer(ctx, unit.id));
            else if (MonsterUnitRenderer.handles(unit.id)) event.registerEntityRenderer(type.get(), ctx -> new MonsterUnitRenderer(ctx, unit.id));   // The Horde: tamed beasts
            else event.registerEntityRenderer(type.get(), AoeUnitRenderer::new);
        });
        ModEntities.GAME.forEach((kind, type) -> event.registerEntityRenderer(type.get(), ctx -> new GameRenderer(ctx, kind)));
        event.registerEntityRenderer(ModEntities.TRADE_CART.get(), TradeCartRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TradeCartModel.LAYER, TradeCartModel::createLayer);
        event.registerLayerDefinition(MarauderModel.LAYER_LOCATION, MarauderModel::createBodyLayer);   // v823: RoN Marauder
        event.registerLayerDefinition(ExtraGearLayer.LAYER, ExtraGearLayer::create);
        for (String k : SiegeModels.IDS)
            event.registerLayerDefinition(SiegeModel.layer(k), () -> SiegeModels.create(k));
        event.registerLayerDefinition(GameRenderer.layer(com.aoe2mod.entity.GameKind.BOAR), GameModels::createBoar);
        event.registerLayerDefinition(GameRenderer.layer(com.aoe2mod.entity.GameKind.DEER), GameModels::createDeer);
        event.registerLayerDefinition(GameRenderer.layer(com.aoe2mod.entity.GameKind.ELEPHANT), GameModels::createElephant);
    }

    /** Flying javelins / axes / cannonballs: draw the item itself (axes spin, javelins point along the flight, cannonballs are black balls). */
    public static class JavelinRenderer extends net.minecraft.client.renderer.entity.EntityRenderer<ThrownJavelin> {
        private final net.minecraft.client.renderer.entity.ItemRenderer items;

        public JavelinRenderer(EntityRendererProvider.Context context) {
            super(context);
            this.items = context.getItemRenderer();
        }

        @Override
        public void render(ThrownJavelin e, float yaw, float pt, com.mojang.blaze3d.vertex.PoseStack ps,
                           net.minecraft.client.renderer.MultiBufferSource buf, int light) {
            net.minecraft.world.item.ItemStack stack = e.displayStack();
            if (stack.isEmpty()) return;
            int kind = e.getKind();
            ps.pushPose();
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(net.minecraft.util.Mth.lerp(pt, e.yRotO, e.getYRot()) - 90.0F));
            float pitch = net.minecraft.util.Mth.lerp(pt, e.xRotO, e.getXRot());
            double mvx = e.getX() - e.xo, mvy = e.getY() - e.yo, mvz = e.getZ() - e.zo;
            boolean flying = mvx * mvx + mvy * mvy + mvz * mvz > 0.0004D;        // v312: stuck in the ground it stays still (deltaMovement is still left over so not used)
            if (kind == 1) {
                ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(flying ? -(e.tickCount + pt) * 55.0F : pitch));   // axe spins in the vertical plane
                ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-45.0F));
                ps.scale(1.5F, 1.5F, 1.5F);
            } else if (kind == 2) {
                ps.scale(0.6F, 0.6F, 0.6F);
            } else {
                ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(pitch));
                ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-45.0F));                                          // javelin tip points where it flies
                ps.scale(1.9F, 1.9F, 1.9F);
            }
            items.renderStatic(stack, net.minecraft.world.item.ItemDisplayContext.FIXED, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
                    ps, buf, e.level(), e.getId());
            ps.popPose();
            super.render(e, yaw, pt, ps, buf, light);
        }

        @Override
        public ResourceLocation getTextureLocation(ThrownJavelin entity) {
            return net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS;
        }
    }

    /** Catapult shots: draw an enlarged stone / shot / oil pot (fire charge), spinning in flight, always slightly lit to be visible. */
    public static class BoulderRenderer extends net.minecraft.client.renderer.entity.EntityRenderer<com.aoe2mod.entity.SiegeBoulder> {
        private final net.minecraft.client.renderer.entity.ItemRenderer items;

        public BoulderRenderer(EntityRendererProvider.Context context) {
            super(context);
            this.items = context.getItemRenderer();
        }

        @Override
        public void render(com.aoe2mod.entity.SiegeBoulder e, float yaw, float pt, com.mojang.blaze3d.vertex.PoseStack ps,
                           net.minecraft.client.renderer.MultiBufferSource buf, int light) {
            if (e.tickCount < 2) return;                                   // avoid flicker right at the muzzle
            ps.pushPose();
            float s = e.getScale();
            ps.scale(s, s, s);
            ps.translate(0.0D, 0.25D, 0.0D);
            if (e.isRocket()) {                                            // rocket: no spin, always faces the camera
                ps.mulPose(this.entityRenderDispatcher.cameraOrientation());
                ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
            } else {
                ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees((e.tickCount + pt) * 17.0F));
                ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees((e.tickCount + pt) * 23.0F));
            }
            items.renderStatic(e.getItem(), net.minecraft.world.item.ItemDisplayContext.GROUND, 0xF000F0, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
                    ps, buf, e.level(), e.getId());
            ps.popPose();
            if (e.isOnFire() && !e.isRocket() && !e.isOil()) {                 // Chemistry: Minecraft fire around the stone (fire block, doesn't spin with it)
                ps.pushPose();
                ps.scale(s * 0.6F, s * 0.6F, s * 0.6F);
                ps.translate(-0.5D, 0.0D, -0.5D);
                net.minecraft.client.Minecraft.getInstance().getBlockRenderer().renderSingleBlock(net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState(), ps, buf,
                        0xF000F0, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
                ps.popPose();
            }
            super.render(e, yaw, pt, ps, buf, light);
        }

        @Override
        public ResourceLocation getTextureLocation(com.aoe2mod.entity.SiegeBoulder entity) {
            return net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS;
        }
    }

    /** The Scorpion's giant bolt: vanilla arrow scaled about 2.6x. */
    public static class BoltRenderer extends ArrowRenderer<com.aoe2mod.entity.SiegeBolt> {
        private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/projectiles/arrow.png");

        public BoltRenderer(EntityRendererProvider.Context context) { super(context); }

        @Override
        public void render(com.aoe2mod.entity.SiegeBolt e, float yaw, float pt, com.mojang.blaze3d.vertex.PoseStack ps,
                           net.minecraft.client.renderer.MultiBufferSource buf, int light) {
            ps.pushPose();
            ps.scale(2.6F, 2.6F, 2.6F);
            super.render(e, yaw, pt, ps, buf, 0xF000F0);
            ps.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(com.aoe2mod.entity.SiegeBolt entity) { return TEXTURE; }
    }
}

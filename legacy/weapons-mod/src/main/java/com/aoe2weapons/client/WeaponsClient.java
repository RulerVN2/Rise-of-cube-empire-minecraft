package com.aoe2weapons.client;

import com.aoe2weapons.WeaponsMod;
import com.aoe2weapons.entity.ThrownJavelin;
import com.aoe2weapons.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = WeaponsMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class WeaponsClient {

    /** Bows and crossbows need model properties (pull / pulling / charged / firework) to switch textures when drawn, like vanilla. */
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Item item : net.minecraftforge.registries.ForgeRegistries.ITEMS.getValues()) {
                var key = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item);
                if (key == null || !WeaponsMod.MODID.equals(key.getNamespace())) continue;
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
                                : (float) (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / (float) CrossbowItem.getChargeDuration(stack);
                    });
                    ItemProperties.register(item, new ResourceLocation("pulling"), (stack, level, entity, seed) ->
                            entity != null && entity.isUsingItem() && entity.getUseItem() == stack && !CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
                    ItemProperties.register(item, new ResourceLocation("charged"), (stack, level, entity, seed) ->
                            entity != null && CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
                    ItemProperties.register(item, new ResourceLocation("firework"), (stack, level, entity, seed) ->
                            entity != null && CrossbowItem.isCharged(stack) && CrossbowItem.containsChargedProjectile(stack, Items.FIREWORK_ROCKET) ? 1.0F : 0.0F);
                }
            }
        });
    }

    /** Tint layer 0 (grey layer) of armour / shield icons by dye colour; layer 1 (overlay) unchanged. */
    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0 ? ((net.minecraft.world.item.DyeableLeatherItem) stack.getItem()).getColor(stack) : -1,
                com.aoe2weapons.registry.ModItems.DYEABLE_ARMOR.stream().map(RegistryObject::get).toArray(Item[]::new));
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.JAVELIN.get(), JavelinRenderer::new);
    }

    /** Flying javelin / axe: render the item itself (axe spins, javelin points along flight). */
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
            boolean flying = mvx * mvx + mvy * mvy + mvz * mvz > 0.0004D;
            if (kind == 1) {
                ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(flying ? -(e.tickCount + pt) * 55.0F : pitch));
                ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-45.0F));
                ps.scale(1.5F, 1.5F, 1.5F);
            } else if (kind == 2) {
                ps.scale(0.6F, 0.6F, 0.6F);
            } else {
                ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(pitch));
                ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-45.0F));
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
}

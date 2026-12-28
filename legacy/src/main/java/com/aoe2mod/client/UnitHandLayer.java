package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.item.TintedShieldItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Like ItemInHandLayer, but the shield is strapped flat to the outer forearm (not held like a sword). */
public class UnitHandLayer extends ItemInHandLayer<AoeUnitEntity, AoeUnitModel> {
    public UnitHandLayer(RenderLayerParent<AoeUnitEntity, AoeUnitModel> parent, ItemInHandRenderer renderer) {
        super(parent, renderer);
    }

    @Override
    protected void renderArmWithItem(LivingEntity entity, ItemStack stack, ItemDisplayContext ctx, HumanoidArm arm,
                                     PoseStack pose, MultiBufferSource buffer, int light) {
        if (!(stack.getItem() instanceof TintedShieldItem)) {
            super.renderArmWithItem(entity, stack, ctx, arm, pose, buffer, light);
            return;
        }
        pose.pushPose();
        getParentModel().translateToHand(arm, pose);
        pose.mulPose(Axis.ZP.rotationDegrees(180.0F));            // into the upright axis system: front = -z, up = +y
        float side = arm == HumanoidArm.LEFT ? -1.0F : 1.0F;      // outer side of the arm
        pose.translate(side * 0.25D, -0.34D, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(side * 90.0F));       // shield face turned outward
        pose.scale(0.8F, 0.8F, 0.8F);
        Minecraft.getInstance().getItemRenderer().renderStatic(entity, stack, ItemDisplayContext.NONE, false, pose,
                buffer, entity.level(), light, OverlayTexture.NO_OVERLAY, entity.getId());
        pose.popPose();
    }
}

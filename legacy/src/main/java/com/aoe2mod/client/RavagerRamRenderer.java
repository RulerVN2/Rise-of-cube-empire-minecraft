package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * v576: the Nomad Ram drawn with the vanilla Ravager model and texture (replaces the old wooden ram). The model reuses the baked part of
 * ModelLayers.RAVAGER; leg and head poses copied from vanilla RavagerModel (it only takes Ravager entities so can't be used directly).
 */
public class RavagerRamRenderer extends MobRenderer<AoeUnitEntity, RavagerRamRenderer.RamModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("minecraft", "textures/entity/illager/ravager.png");

    public RavagerRamRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new RamModel(ctx.bakeLayer(ModelLayers.RAVAGER)), 1.1F);
    }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity entity) { return TEXTURE; }

    @Override
    protected void scale(AoeUnitEntity e, PoseStack pose, float partialTick) {
        float s = RtsCamera.active ? 1.2F : 1.0F;   // in RTS mode slightly scaled like other soldiers
        pose.scale(s, s, s);
        if (e.isSiegeLocked()) pose.translate(0.0F, -e.siegeSink(partialTick) / s, 0.0F);      // v910: Siege Mode: sinks into the ground
    }

    public static class RamModel extends EntityModel<AoeUnitEntity> {
        private final ModelPart root, neck, head, mouth, rightHind, leftHind, rightFront, leftFront;

        public RamModel(ModelPart root) {
            this.root = root;
            this.neck = root.getChild("neck");
            this.head = neck.getChild("head");
            this.mouth = head.getChild("mouth");
            this.rightHind = root.getChild("right_hind_leg");
            this.leftHind = root.getChild("left_hind_leg");
            this.rightFront = root.getChild("right_front_leg");
            this.leftFront = root.getChild("left_front_leg");
        }

        @Override
        public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
            head.xRot = headPitch * ((float) Math.PI / 180F);
            head.yRot = netHeadYaw * ((float) Math.PI / 180F);
            float f = 0.4F * limbSwingAmount;
            rightHind.xRot = Mth.cos(limbSwing * 0.6662F) * f;
            leftHind.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * f;
            rightFront.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * f;
            leftFront.xRot = Mth.cos(limbSwing * 0.6662F) * f;
            mouth.xRot = e.swinging || e.siegeTransitioning() ? 0.6F : 0.0F;   // mouth open while ramming
        }

        @Override
        public void renderToBuffer(PoseStack pose, VertexConsumer buf, int light, int overlay, float r, float g, float b, float a) {
            root.render(pose, buf, light, overlay, r, g, b, a);
        }
    }
}

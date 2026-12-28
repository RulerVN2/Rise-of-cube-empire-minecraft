package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** v772: vanilla Strider frame for the Nether's Strider (vanilla StriderModel needs a Strider entity so rebuilt from the baked ModelPart, like HoglinUnitModel). Copies the leg and body bob part of StriderModel.setupAnim. */
public class StriderUnitModel extends EntityModel<AoeUnitEntity> {
    private final ModelPart root, body, rightLeg, leftLeg;

    public StriderUnitModel(ModelPart root) {
        this.root = root;
        this.body = part(root, "body");
        this.rightLeg = part(root, "right_leg");
        this.leftLeg = part(root, "left_leg");
    }

    private static ModelPart part(ModelPart root, String name) { return root.hasChild(name) ? root.getChild(name) : null; }

    @Override
    public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        limbSwingAmount = Math.min(limbSwingAmount, 0.25F);
        if (body != null) {
            body.xRot = headPitch * ((float) Math.PI / 180F);
            body.yRot = headYaw * ((float) Math.PI / 180F);
            body.zRot = 0.1F * Mth.sin(limbSwing * 1.5F) * 4.0F * limbSwingAmount;
            body.y = 2.0F - 2.0F * Mth.cos(limbSwing * 1.5F) * 2.0F * limbSwingAmount;
        }
        if (leftLeg != null) {
            leftLeg.xRot = Mth.sin(limbSwing * 0.75F) * 2.0F * limbSwingAmount;
            leftLeg.zRot = 0.17453292F * Mth.cos(limbSwing * 0.75F) * limbSwingAmount;
        }
        if (rightLeg != null) {
            rightLeg.xRot = Mth.sin(limbSwing * 0.75F + (float) Math.PI) * 2.0F * limbSwingAmount;
            rightLeg.zRot = 0.17453292F * Mth.cos(limbSwing * 0.75F + (float) Math.PI) * limbSwingAmount;
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        root.render(pose, vc, light, overlay, r, g, b, a);
    }
}

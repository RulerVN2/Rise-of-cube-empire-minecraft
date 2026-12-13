package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** v914: vanilla Bat frame for the Horde Bat (RoN BatUnit). BatModel wants a Bat entity, so it is rebuilt from the baked parts of ModelLayers.BAT and flapped like vanilla (flying pose). Missing parts are skipped. */
public class BatUnitModel extends EntityModel<AoeUnitEntity> {
    private final ModelPart root;
    private final ModelPart head, body, rightWing, rightTip, leftWing, leftTip;

    public BatUnitModel(ModelPart root) {
        this.root = root;
        this.head = child(root, "head");
        this.body = child(root, "body");
        this.rightWing = child(body, "right_wing");
        this.rightTip = child(rightWing, "right_wing_tip");
        this.leftWing = child(body, "left_wing");
        this.leftTip = child(leftWing, "left_wing_tip");
    }

    private static ModelPart child(ModelPart p, String name) { return p != null && p.hasChild(name) ? p.getChild(name) : null; }

    @Override
    public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        float rad = (float) Math.PI / 180F;
        if (head != null) { head.xRot = headPitch * rad; head.yRot = headYaw * rad; head.zRot = 0.0F; }
        if (body != null) { body.xRot = (float) Math.PI / 4F + Mth.cos(age * 0.1F) * 0.15F; body.yRot = 0.0F; }
        float flap = Mth.cos(age * 74.48451F * rad) * (float) Math.PI * 0.25F;
        if (rightWing != null) rightWing.yRot = flap;
        if (leftWing != null) leftWing.yRot = -flap;
        if (rightTip != null) rightTip.yRot = flap * 0.5F;
        if (leftTip != null) leftTip.yRot = -flap * 0.5F;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        root.render(pose, vc, light, overlay, r, g, b, a);
    }
}

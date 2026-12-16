package com.solegendary.reignofnether.unit.modelling.models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.solegendary.reignofnether.unit.units.monsters.PhantomUnit;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

/** ROCE: Minecraft's baked phantom geometry driven by a small wing flap, for a unit that is not a vanilla Phantom
 *  (the vanilla PhantomModel only accepts Phantom entities). Missing parts are tolerated: the model then stays still. */
public class PhantomUnitModel extends EntityModel<PhantomUnit> {
    private final ModelPart root;
    private ModelPart leftWing, leftTip, rightWing, rightTip;

    public PhantomUnitModel(ModelPart root) {
        this.root = root;
        try {
            ModelPart body = root.getChild("body");
            leftWing = body.getChild("left_wing_base");
            leftTip = leftWing.getChild("left_wing_tip");
            rightWing = body.getChild("right_wing_base");
            rightTip = rightWing.getChild("right_wing_tip");
        } catch (java.util.NoSuchElementException e) {
            leftWing = leftTip = rightWing = rightTip = null;
        }
    }

    @Override
    public void setupAnim(@NotNull PhantomUnit entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (leftWing == null) return;
        float f = (entity.getId() * 3 + ageInTicks) * 0.35F;
        leftWing.zRot = 0.1F + Mth.cos(f) * 0.6F;
        leftTip.zRot = Mth.cos(f + 0.4F) * 0.5F;
        rightWing.zRot = -(0.1F + Mth.cos(f) * 0.6F);
        rightTip.zRot = -(Mth.cos(f + 0.4F) * 0.5F);
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack pose, @NotNull VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
        root.render(pose, buffer, light, overlay, r, g, b, a);
    }
}

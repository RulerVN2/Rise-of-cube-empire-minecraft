package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

/** v623: vanilla Magma Cube frame (vanilla MagmaCubeModel needs a Slime entity): draws the baked blocks whole, no squash/stretch. */
public class MagmaCubeUnitModel extends EntityModel<AoeUnitEntity> {
    private final ModelPart root;

    public MagmaCubeUnitModel(ModelPart root) { this.root = root; }

    /** v824: as vanilla LavaSlimeModel.prepareMobModel: the body slices spread out with the squish. */
    @Override
    public void prepareMobModel(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float partialTick) {
        float f = Math.max(0.0F, net.minecraft.util.Mth.lerp(partialTick, e.oSquish, e.squish));
        for (int i = 0; i < 8; i++) if (root.hasChild("cube" + i)) root.getChild("cube" + i).y = -(4 - i) * f * 1.7F;
    }

    @Override
    public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) { }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        root.render(pose, vc, light, overlay, r, g, b, a);
    }
}

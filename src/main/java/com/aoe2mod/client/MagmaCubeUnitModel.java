package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

/** v623: khung Magma Cube vanilla (MagmaCubeModel vanilla đòi thực thể Slime): vẽ nguyên các khối đã nướng, không nén giãn. */
public class MagmaCubeUnitModel extends EntityModel<AoeUnitEntity> {
    private final ModelPart root;

    public MagmaCubeUnitModel(ModelPart root) { this.root = root; }

    @Override
    public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) { }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        root.render(pose, vc, light, overlay, r, g, b, a);
    }
}

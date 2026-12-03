package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** v623: khung Hoglin vanilla cho Hoglin / Hoglin Rider của Nether (HoglinModel vanilla đòi thực thể Hoglin nên dựng lại từ ModelPart đã nướng, như WolfUnitModel). */
public class HoglinUnitModel extends EntityModel<AoeUnitEntity> {
    private final ModelPart root, head, rf, lf, rh, lh;

    public HoglinUnitModel(ModelPart root) {
        this.root = root;
        this.head = part(root, "head");
        this.rf = part(root, "right_front_leg");
        this.lf = part(root, "left_front_leg");
        this.rh = part(root, "right_hind_leg");
        this.lh = part(root, "left_hind_leg");
    }

    private static ModelPart part(ModelPart root, String name) { return root.hasChild(name) ? root.getChild(name) : null; }

    @Override
    public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        float a = Mth.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount, b = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.2F * limbSwingAmount;
        if (rf != null) rf.xRot = a;
        if (lf != null) lf.xRot = b;
        if (rh != null) rh.xRot = b;
        if (lh != null) lh.xRot = a;
        if (head != null) {
            head.xRot = headPitch * ((float) Math.PI / 180F);
            head.yRot = headYaw * ((float) Math.PI / 180F);
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        root.render(pose, vc, light, overlay, r, g, b, a);
    }
}

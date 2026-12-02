package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * v607: khung Phantom vanilla cho đơn vị Phantom của The Horde. PhantomModel vanilla đòi thực thể Phantom nên dựng lại từ ModelPart đã nướng
 * của ModelLayers.PHANTOM: vỗ cánh, vẫy đuôi theo ageInTicks như vanilla. Thiếu bộ phận nào thì bỏ qua, không làm sập game.
 */
public class PhantomUnitModel extends EntityModel<AoeUnitEntity> {
    private final ModelPart root;
    private final ModelPart leftWing, leftTip, rightWing, rightTip, tail, tailTip;

    public PhantomUnitModel(ModelPart root) {
        this.root = root;
        ModelPart body = child(root, "body");
        this.leftWing = child(body, "left_wing_base");
        this.leftTip = child(leftWing, "left_wing_tip");
        this.rightWing = child(body, "right_wing_base");
        this.rightTip = child(rightWing, "right_wing_tip");
        this.tail = child(body, "tail_base");
        this.tailTip = child(tail, "tail_tip");
    }

    private static ModelPart child(ModelPart p, String name) { return p != null && p.hasChild(name) ? p.getChild(name) : null; }

    @Override
    public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        float f = (e.getId() * 3 + age) * 7.448451F * ((float) Math.PI / 180F);
        float flap = Mth.cos(f) * 16.0F * ((float) Math.PI / 180F);
        float wag = -(5.0F + Mth.cos(f * 2.0F) * 5.0F) * ((float) Math.PI / 180F);
        if (leftWing != null) leftWing.zRot = flap;
        if (leftTip != null) leftTip.zRot = flap;
        if (rightWing != null) rightWing.zRot = -flap;
        if (rightTip != null) rightTip.zRot = -flap;
        if (tail != null) tail.xRot = wag;
        if (tailTip != null) tailTip.xRot = wag;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        root.render(pose, vc, light, overlay, r, g, b, a);
    }
}

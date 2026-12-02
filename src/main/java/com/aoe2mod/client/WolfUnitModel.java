package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * v603: khung Wolf vanilla cho đơn vị Wolf của Human. WolfModel vanilla bắt buộc thực thể là Wolf nên ở đây dựng lại từ chính
 * ModelPart đã nướng của ModelLayers.WOLF và chỉ lo chân chạy, đầu xoay, đuôi cố định. Thiếu bộ phận nào thì bỏ qua, không làm sập game.
 */
public class WolfUnitModel extends EntityModel<AoeUnitEntity> {
    private final ModelPart root;
    private final ModelPart head, tail, leg0, leg1, leg2, leg3;

    public WolfUnitModel(ModelPart root) {
        this.root = root;
        this.head = part(root, "head");
        this.tail = part(root, "tail");
        this.leg0 = part(root, "right_hind_leg");
        this.leg1 = part(root, "left_hind_leg");
        this.leg2 = part(root, "right_front_leg");
        this.leg3 = part(root, "left_front_leg");
    }

    private static ModelPart part(ModelPart root, String name) { return root.hasChild(name) ? root.getChild(name) : null; }

    @Override
    public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        float swing = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        float swingBack = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        if (leg0 != null) leg0.xRot = swing;
        if (leg1 != null) leg1.xRot = swingBack;
        if (leg2 != null) leg2.xRot = swingBack;
        if (leg3 != null) leg3.xRot = swing;
        if (tail != null) tail.xRot = 0.62831855F;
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

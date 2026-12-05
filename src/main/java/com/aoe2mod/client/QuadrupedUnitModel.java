package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * v679: khung bốn chân vanilla cho Llama / Camel (LlamaModel / CamelModel vanilla đòi thực thể ngựa nên dựng lại từ ModelPart đã nướng, như HoglinUnitModel).
 * Tìm bộ phận theo tên ở gốc hoặc trong "body"; thiếu bộ phận nào thì bỏ qua bộ phận đó. Llama ẩn hai thùng hàng.
 */
public class QuadrupedUnitModel extends EntityModel<AoeUnitEntity> {
    private final ModelPart root, head, rf, lf, rh, lh;

    public QuadrupedUnitModel(ModelPart root, boolean camel) {
        this.root = root;
        ModelPart body = find(root, "body");
        this.head = find(root, "head") != null ? find(root, "head") : body == null ? null : find(body, "head");
        this.rf = find(root, "right_front_leg");
        this.lf = find(root, "left_front_leg");
        this.rh = find(root, "right_hind_leg");
        this.lh = find(root, "left_hind_leg");
        if (!camel) {
            ModelPart rc = find(root, "right_chest"), lc = find(root, "left_chest");
            if (rc != null) rc.visible = false;
            if (lc != null) lc.visible = false;
        } else {
            ModelPart saddle = body == null ? null : find(body, "saddle");
            if (saddle != null) saddle.visible = false;
        }
    }

    private static ModelPart find(ModelPart p, String name) { return p.hasChild(name) ? p.getChild(name) : null; }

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

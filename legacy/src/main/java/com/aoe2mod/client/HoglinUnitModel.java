package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** v623: vanilla Hoglin frame for the Nether's Hoglin / Hoglin Rider (vanilla HoglinModel needs a Hoglin entity so it is rebuilt from the baked ModelPart, like WolfUnitModel). */
public class HoglinUnitModel extends EntityModel<AoeUnitEntity> {
    private final ModelPart root, head, rf, lf, rh, lh;
    /** v838 (RoN BabyHoglinUnitRenderer): baby layout of vanilla HoglinModel (AgeableListModel true, 8, 6, 1.9, 2, 24) and legs at 0.33 speed. */
    private final boolean young;

    public HoglinUnitModel(ModelPart root) { this(root, false); }

    public HoglinUnitModel(ModelPart root, boolean young) {
        this.young = young;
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
        if (young) limbSwing *= 0.33F;                                   // RoN SlowLimbHoglinModel: short legs look frantic at hoglin speed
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
        if (!young || head == null) { root.render(pose, vc, light, overlay, r, g, b, a); return; }
        pose.pushPose();                                                 // vanilla AgeableListModel.renderToBuffer, young branch
        float hs = 1.5F / 1.9F;
        pose.scale(hs, hs, hs);
        pose.translate(0.0F, 8.0F / 16.0F, 6.0F / 16.0F);
        head.render(pose, vc, light, overlay, r, g, b, a);
        pose.popPose();
        pose.pushPose();
        float bs = 1.0F / 2.0F;
        pose.scale(bs, bs, bs);
        pose.translate(0.0F, 24.0F / 16.0F, 0.0F);
        boolean v = head.visible;
        head.visible = false;
        root.render(pose, vc, light, overlay, r, g, b, a);
        head.visible = v;
        pose.popPose();
    }
}

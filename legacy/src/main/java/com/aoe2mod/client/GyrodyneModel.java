package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Gyrodyne (Human, không quân): model có mặt UV tự do nên vẽ thẳng từng quad (xem GyrodyneQuads, sinh bởi tools/gen_gyrodyne.py)
 * thay vì dùng ModelPart. Cánh quạt chính quay quanh trục Y; thân đứng yên.
 */
public class GyrodyneModel extends EntityModel<AoeUnitEntity> {
    private float rotor;

    @Override
    public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        rotor = ageInTicks * 1.1F;                      // quay liên tục (đang bay)
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        draw(ps, vc, GyrodyneQuads.FRAME, light, overlay, r, g, b, a);
        ps.pushPose();
        float[] p = GyrodyneQuads.ROTOR_PIVOT;
        ps.translate(p[0] / 16.0F, p[1] / 16.0F, p[2] / 16.0F);
        ps.mulPose(Axis.YP.rotation(rotor));
        draw(ps, vc, GyrodyneQuads.ROTOR, light, overlay, r, g, b, a);
        ps.popPose();
    }

    private static void draw(PoseStack ps, VertexConsumer vc, float[] q, int light, int overlay, float r, float g, float b, float a) {
        Matrix4f m = ps.last().pose();
        Matrix3f n = ps.last().normal();
        float t = GyrodyneQuads.TEX;
        for (int i = 0; i + 22 < q.length; i += 23) {
            for (int k = 0; k < 4; k++) {
                int o = i + k * 5;
                vc.vertex(m, q[o] / 16.0F, q[o + 1] / 16.0F, q[o + 2] / 16.0F).color(r, g, b, a).uv(q[o + 3] / t, q[o + 4] / t)
                        .overlayCoords(overlay).uv2(light).normal(n, q[i + 20], q[i + 21], q[i + 22]).endVertex();
            }
        }
    }
}

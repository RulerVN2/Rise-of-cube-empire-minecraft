package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Airship (Illager, không quân): thân + khí cầu vẽ thẳng từng quad (AirshipQuads, sinh bởi tools/gen_airship.py); chong chóng mũi quay quanh trục Z. */
public class AirshipModel extends EntityModel<AoeUnitEntity> {
    private float prop;

    @Override
    public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        prop = ageInTicks * 0.9F;
    }

    /** Thân + chong chóng (texture airship.png). */
    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        draw(ps, vc, AirshipQuads.FRAME, light, overlay, r, g, b, a);
        ps.pushPose();
        float[] p = AirshipQuads.ROTOR_PIVOT;
        ps.translate(p[0] / 16.0F, p[1] / 16.0F, p[2] / 16.0F);
        ps.mulPose(Axis.ZP.rotation(prop));
        draw(ps, vc, AirshipQuads.ROTOR, light, overlay, r, g, b, a);
        ps.popPose();
    }

    /** Khí cầu (texture airship_color.png, nhuộm bằng màu truyền vào). */
    public void renderBalloon(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b) {
        draw(ps, vc, AirshipQuads.BALLOON, light, overlay, r, g, b, 1.0F);
    }

    private static void draw(PoseStack ps, VertexConsumer vc, float[] q, int light, int overlay, float r, float g, float b, float a) {
        Matrix4f m = ps.last().pose();
        Matrix3f n = ps.last().normal();
        float t = AirshipQuads.TEX;
        for (int i = 0; i + 22 < q.length; i += 23) {
            for (int k = 0; k < 4; k++) {
                int o = i + k * 5;
                vc.vertex(m, q[o] / 16.0F, q[o + 1] / 16.0F, q[o + 2] / 16.0F).color(r, g, b, a).uv(q[o + 3] / t, q[o + 4] / t)
                        .overlayCoords(overlay).uv2(light).normal(n, q[i + 20], q[i + 21], q[i + 22]).endVertex();
            }
        }
    }
}

package com.solegendary.reignofnether.unit.modelling.models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.Mob;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** ROCE (old mod AirshipModel): Airship hull, frame and nose rotor drawn quad by quad (RoceAirshipQuads); balloon drawn
 *  separately, tinted. Model from Immersive Aircraft (GPL-3.0). */
public class RoceAirshipModel<T extends Mob> extends EntityModel<T> {
    private float prop;

    @Override
    public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        prop = ageInTicks * 0.9F;
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        draw(ps, vc, RoceAirshipQuads.FRAME, light, overlay, r, g, b, a);
        ps.pushPose();
        float[] p = RoceAirshipQuads.ROTOR_PIVOT;
        ps.translate(p[0] / 16.0F, p[1] / 16.0F, p[2] / 16.0F);
        ps.mulPose(Axis.ZP.rotation(prop));
        draw(ps, vc, RoceAirshipQuads.ROTOR, light, overlay, r, g, b, a);
        ps.popPose();
    }

    public void renderBalloon(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b) {
        draw(ps, vc, RoceAirshipQuads.BALLOON, light, overlay, r, g, b, 1.0F);
    }

    private static void draw(PoseStack ps, VertexConsumer vc, float[] q, int light, int overlay, float r, float g, float b, float a) {
        Matrix4f m = ps.last().pose();
        Matrix3f n = ps.last().normal();
        float t = RoceAirshipQuads.TEX;
        for (int i = 0; i + 22 < q.length; i += 23) {
            for (int k = 0; k < 4; k++) {
                int o = i + k * 5;
                vc.vertex(m, q[o] / 16.0F, q[o + 1] / 16.0F, q[o + 2] / 16.0F).color(r, g, b, a).uv(q[o + 3] / t, q[o + 4] / t)
                        .overlayCoords(overlay).uv2(light).normal(n, q[i + 20], q[i + 21], q[i + 22]).endVertex();
            }
        }
    }
}

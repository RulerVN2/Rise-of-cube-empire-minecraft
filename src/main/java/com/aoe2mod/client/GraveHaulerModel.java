package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * v773: Corpse Wagon của The Horde = "Grave Hauler" (biến tấu từ Breakwall Catapult của @yair, CC BY), vẽ thẳng từng quad (GraveHaulerQuads, sinh bởi tools/gen_grave_hauler.py).
 * Phần: frame (thân, cha của mọi phần), 4 bánh (quay theo quãng đường), tời, cần ném (arm) > gàu (bucket) > tảng đá (boulder, biến mất lúc ném).
 * Góc xoay trong bbmodel là tay phải trong hệ y-lên; không gian model của Minecraft là y-xuống nên mọi góc đổi dấu (arm -105° trong Blockbench = +105° ở đây).
 */
public class GraveHaulerModel extends EntityModel<AoeUnitEntity> {
    /** Góc quật tối đa (độ) lấy từ animation "fire" của bbmodel. */
    private static final float ARM_FIRE = 105.0F, BUCKET_FIRE = 30.0F, WINCH_FIRE = 120.0F, FRAME_RECOIL = 3.0F;
    private float spin, pulse, atk;

    @Override
    public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        spin = limbSwing * 1.3F;                                    // bánh bán kính ~4,9 px: quay theo quãng đường đi
        atk = this.attackTime;                                      // 0..1 trong vài tick sau mỗi đòn
        pulse = (float) Math.sin(atk * Math.PI);
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        ps.pushPose();
        move(ps, GraveHaulerQuads.PIVOT_FRAME, ZERO);
        ps.mulPose(Axis.XP.rotationDegrees(-FRAME_RECOIL * pulse));  // thân nhún nhẹ khi quật
        draw(ps, vc, GraveHaulerQuads.FRAME, light, overlay, r, g, b, a);
        wheel(ps, vc, GraveHaulerQuads.WHLR0, GraveHaulerQuads.PIVOT_WHLR0, light, overlay, r, g, b, a);
        wheel(ps, vc, GraveHaulerQuads.WHLR1, GraveHaulerQuads.PIVOT_WHLR1, light, overlay, r, g, b, a);
        wheel(ps, vc, GraveHaulerQuads.WHLL0, GraveHaulerQuads.PIVOT_WHLL0, light, overlay, r, g, b, a);
        wheel(ps, vc, GraveHaulerQuads.WHLL1, GraveHaulerQuads.PIVOT_WHLL1, light, overlay, r, g, b, a);
        ps.pushPose();
        move(ps, GraveHaulerQuads.PIVOT_WINCH, GraveHaulerQuads.PIVOT_FRAME);
        ps.mulPose(Axis.XP.rotationDegrees(-WINCH_FIRE * pulse));
        draw(ps, vc, GraveHaulerQuads.WINCH, light, overlay, r, g, b, a);
        ps.popPose();
        ps.pushPose();                                              // cần ném > gàu > đá
        move(ps, GraveHaulerQuads.PIVOT_ARM, GraveHaulerQuads.PIVOT_FRAME);
        ps.mulPose(Axis.XP.rotationDegrees(ARM_FIRE * pulse));
        draw(ps, vc, GraveHaulerQuads.ARM, light, overlay, r, g, b, a);
        ps.pushPose();
        move(ps, GraveHaulerQuads.PIVOT_BUCKET, GraveHaulerQuads.PIVOT_ARM);
        ps.mulPose(Axis.XP.rotationDegrees(BUCKET_FIRE * pulse));
        draw(ps, vc, GraveHaulerQuads.BUCKET, light, overlay, r, g, b, a);
        if (atk <= 0.0F) {                                          // đá rời gàu lúc ném (như rock của Corpse Wagon cũ)
            ps.pushPose();
            move(ps, GraveHaulerQuads.PIVOT_BOULDER, GraveHaulerQuads.PIVOT_BUCKET);
            draw(ps, vc, GraveHaulerQuads.BOULDER, light, overlay, r, g, b, a);
            ps.popPose();
        }
        ps.popPose();
        ps.popPose();
        ps.popPose();
    }

    private static final float[] ZERO = {0.0F, 0.0F, 0.0F};

    /** Dịch tới trục quay của phần (tính tương đối với trục của phần cha; cha = ZERO nghĩa là tuyệt đối). */
    private static void move(PoseStack ps, float[] pivot, float[] parent) {
        ps.translate((pivot[0] - parent[0]) / 16.0F, (pivot[1] - parent[1]) / 16.0F, (pivot[2] - parent[2]) / 16.0F);
    }

    private void wheel(PoseStack ps, VertexConsumer vc, float[] quads, float[] pivot, int light, int overlay, float r, float g, float b, float a) {
        ps.pushPose();
        move(ps, pivot, GraveHaulerQuads.PIVOT_FRAME);
        ps.mulPose(Axis.XP.rotation(spin));
        draw(ps, vc, quads, light, overlay, r, g, b, a);
        ps.popPose();
    }

    private static void draw(PoseStack ps, VertexConsumer vc, float[] q, int light, int overlay, float r, float g, float b, float a) {
        Matrix4f m = ps.last().pose();
        Matrix3f n = ps.last().normal();
        float t = GraveHaulerQuads.TEX;
        for (int i = 0; i + 22 < q.length; i += 23) {
            for (int k = 0; k < 4; k++) {
                int o = i + k * 5;
                vc.vertex(m, q[o] / 16.0F, q[o + 1] / 16.0F, q[o + 2] / 16.0F).color(r, g, b, a).uv(q[o + 3] / t, q[o + 4] / t)
                        .overlayCoords(overlay).uv2(light).normal(n, q[i + 20], q[i + 21], q[i + 22]).endVertex();
            }
        }
    }
}

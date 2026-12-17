package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.roce.RoceVolleyFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ROCE v954 (from the old mod's VolleySprite): the Musketeer, Gyrodyne and Rocket Soldier shots are drawn as a glowing round with a streak
 *  behind it (camera-facing sprites) instead of an arrow model. Purely visual. */
public final class RoceGunSprite {
    private RoceGunSprite() {}

    private static final String[] NAMES = {"musket", "gyro", "rocket"};
    private static final RenderType[] ROUND = new RenderType[3], STREAK = new RenderType[3];
    static {
        for (int i = 0; i < 3; i++) {
            ROUND[i] = RenderType.entityTranslucent(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/fx/" + NAMES[i] + "_round.png"));
            STREAK[i] = RenderType.entityTranslucent(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/fx/" + NAMES[i] + "_streak.png"));
        }
    }

    /** draws the projectile sprite if its shooter has a gun style; the pose is already at the entity position. Returns true when drawn. */
    public static boolean draw(Entity e, Entity shooter, float pt, PoseStack pose, MultiBufferSource buf) {
        return drawStyle(e, RoceVolleyFx.styleOf(shooter), pt, pose, buf);
    }

    public static boolean drawStyle(Entity e, int style, float pt, PoseStack pose, MultiBufferSource buf) {
        if (style == 0) return false;
        int i = style - 1;
        Quaternionf camera = Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation();
        Vec3 v = e.getDeltaMovement();
        Vector3f local = new Vector3f((float) v.x, (float) v.y, (float) v.z).rotate(new Quaternionf(camera).conjugate());
        float planar = (float) Math.hypot(local.x, local.y);
        float fraction = planar / Math.max(.001f, local.length());
        float len = Math.min((i == 1 ? .60f : i == 2 ? .92f : .75f) * fraction, planar * Math.min(1f, e.tickCount + pt));
        float radius = i == 1 ? .083f : i == 2 ? .116f : .096f;
        pose.pushPose();
        pose.mulPose(camera);
        if (len > .035f) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotation((float) Math.atan2(local.y, local.x)));
            quad(pose, buf.getBuffer(STREAK[i]), -len, 0, i == 1 ? .033f : i == 2 ? .05f : .04f, -.008f);
            pose.popPose();
        }
        quad(pose, buf.getBuffer(ROUND[i]), -radius, radius, radius, 0);
        pose.popPose();
        return true;
    }

    private static void quad(PoseStack pose, VertexConsumer vc, float x0, float x1, float h, float z) {
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        float[][] c = {{x0, -h, 0, 1}, {x1, -h, 1, 1}, {x1, h, 1, 0}, {x0, h, 0, 0}};
        for (float[] p : c)
            vc.vertex(m, p[0], p[1], z).color(255, 255, 255, 255).uv(p[2], p[3]).overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(15728880).normal(n, 0, 0, 1).endVertex();
    }
}

package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** v792: draws a BbEntityModel (Blockbench model) with its texture at textures/entity/&lt;name&gt;.png. The model has no team cloth, so a square ring in the team colour lies under the feet, like the other Horde monsters. */
public class BbEntityRenderer extends MobRenderer<AoeUnitEntity, BbEntityModel> {
    private static final ResourceLocation WHITE = new ResourceLocation("minecraft", "textures/misc/white.png");
    private final ResourceLocation texture;
    private final float scale;
    private final boolean tipOnDeath;

    /** scale = blocks per model pixel x 16 (1.0 = the file's own size); tipOnDeath: the corpse falls over (for a model without a death clip). */
    public BbEntityRenderer(EntityRendererProvider.Context ctx, BbEntityModel model, String name, float scale, float shadow, boolean tipOnDeath) {
        super(ctx, model, shadow);
        this.texture = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/" + name + ".png");
        this.scale = scale;
        this.tipOnDeath = tipOnDeath;
    }

    protected final float modelScale() { return RtsCamera.active ? scale * 1.2F : scale; }

    @Override
    protected void scale(AoeUnitEntity entity, PoseStack pose, float partialTick) {
        float k = modelScale();
        pose.scale(k, k, k);
    }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity entity) { return texture; }

    @Override
    protected float getFlipDegrees(AoeUnitEntity e) { return tipOnDeath ? 90.0F : 0.0F; }

    @Override
    public void render(AoeUnitEntity e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(e, yaw, partialTick, pose, buffer, light);
        int rgb = TeamBandLayer.teamRgb(e);
        if (rgb < 0 || e.isInvisible()) return;
        float r = (rgb >> 16 & 255) / 255.0F, g = (rgb >> 8 & 255) / 255.0F, b = (rgb & 255) / 255.0F;
        float half = e.getBbWidth() * 0.5F + 0.1F, t = 0.1F, y = 0.06F;
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        ring(vc, m, n, -half, y, -half, half, -half + t, r, g, b, light);
        ring(vc, m, n, -half, y, half - t, half, half, r, g, b, light);
        ring(vc, m, n, -half, y, -half + t, -half + t, half - t, r, g, b, light);
        ring(vc, m, n, half - t, y, -half + t, half, half - t, r, g, b, light);
    }

    private static void ring(VertexConsumer vc, Matrix4f m, Matrix3f n, float x0, float y, float z0, float x1, float z1, float r, float g, float b, int light) {
        float[][] p = {{x0, y, z0}, {x0, y, z1}, {x1, y, z1}, {x1, y, z0}};
        float[][] uv = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        for (int i = 0; i < 4; i++)
            vc.vertex(m, p[i][0], p[i][1], p[i][2]).color(r, g, b, 1.0F).uv(uv[i][0], uv[i][1])
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 1, 0).endVertex();
    }
}

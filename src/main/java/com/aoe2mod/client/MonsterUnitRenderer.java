package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.Set;

/**
 * The Horde: quái thu phục vẽ bằng khung quái vanilla (Slime / Spider / Cave Spider / Creeper) với skin GPT ở textures/entity/unit/art/<id>_skin.png,
 * cộng vòng màu đội dưới chân (quái không có áo để nhuộm). Slime nhỏ dùng skin Slime, thu nhỏ. Creeper phồng lên khi châm ngòi.
 */
public class MonsterUnitRenderer extends MobRenderer<AoeUnitEntity, EntityModel<AoeUnitEntity>> {
    private static final Set<String> IDS = Set.of("slime", "slime_small", "spider", "cave_spider", "creeper");
    private static final ResourceLocation WHITE = new ResourceLocation("minecraft", "textures/misc/white.png");

    public static boolean handles(String unitId) { return IDS.contains(unitId); }

    private final String id;
    private final ResourceLocation skin;

    public MonsterUnitRenderer(EntityRendererProvider.Context ctx, String id) {
        super(ctx, model(ctx, id), shadow(id));
        this.id = id;
        this.skin = com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get() ? vanilla(id)             // v582: texture vanilla như Reign of Nether
                : new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit/art/" + id + "_skin.png");
        if (id.startsWith("slime")) this.addLayer(new SlimeOuter(this, ctx.getModelSet()));
    }

    private static ResourceLocation vanilla(String id) {
        return new ResourceLocation("minecraft", switch (id) {
            case "slime", "slime_small" -> "textures/entity/slime/slime.png";
            case "spider" -> "textures/entity/spider/spider.png";
            case "cave_spider" -> "textures/entity/spider/cave_spider.png";
            default -> "textures/entity/creeper/creeper.png";
        });
    }

    private static EntityModel<AoeUnitEntity> model(EntityRendererProvider.Context ctx, String id) {
        return switch (id) {
            case "slime", "slime_small" -> new SlimeModel<>(ctx.bakeLayer(ModelLayers.SLIME));
            case "spider", "cave_spider" -> new SpiderModel<>(ctx.bakeLayer(ModelLayers.SPIDER));
            default -> new CreeperModel<>(ctx.bakeLayer(ModelLayers.CREEPER));
        };
    }

    private static float shadow(String id) {
        return switch (id) { case "slime" -> 0.5F; case "slime_small" -> 0.25F; case "spider" -> 0.8F; case "cave_spider" -> 0.5F; default -> 0.5F; };
    }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity e) { return skin; }

    @Override
    protected void scale(AoeUnitEntity e, PoseStack pose, float partialTick) {
        float s = switch (id) { case "slime" -> 2.0F; case "slime_small" -> 1.0F; case "cave_spider" -> 0.7F; default -> 1.0F; };
        if (id.equals("creeper") && e.getFuse() > 0) {                            // phồng dần như Creeper vanilla
            float f = Mth.clamp((e.getFuse() + partialTick) / com.aoe2mod.game.HordeMonsters.FUSE, 0.0F, 1.0F);
            float w = 1.0F + Mth.sin(f * 100.0F) * f * 0.01F;
            f = f * f * f * f;
            float xz = (1.0F + f * 0.4F) * w, y = (1.0F + f * 0.1F) / w;
            pose.scale(xz, y, xz);
        }
        if (id.startsWith("slime")) {                                             // v587: nhảy như Slime vanilla (nén lúc chạm đất, giãn lúc bật lên)
            float speed = e.walkAnimation.speed(partialTick);
            float hop = speed > 0.02F ? Math.abs(Mth.sin(e.walkAnimation.position(partialTick) * 0.9F)) : 0.0F;
            float squash = 1.0F - 0.25F * (1.0F - hop) * Math.min(1.0F, speed * 4.0F);
            float stretch = 1.0F + 0.2F * hop * Math.min(1.0F, speed * 4.0F);
            pose.translate(0.0F, 0.001F + hop * 0.45F * Math.min(1.0F, speed * 4.0F) * (id.equals("slime") ? 1.0F : 0.5F), 0.0F);
            pose.scale(1.0F / squash * 0.9F + 0.1F, stretch * 0.9F + 0.1F * squash, 1.0F / squash * 0.9F + 0.1F);
        }
        if (RtsCamera.active) s *= 1.2F;                                          // RTS: to hơn chút như lính khác
        pose.scale(s, s, s);
    }

    @Override
    protected float getWhiteOverlayProgress(AoeUnitEntity e, float partialTick) { return 0.0F; }

    @Override
    protected float getFlipDegrees(AoeUnitEntity e) { return id.contains("spider") ? 180.0F : 90.0F; }

    @Override
    public void render(AoeUnitEntity e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(e, yaw, partialTick, pose, buffer, light);
        int rgb = TeamBandLayer.teamRgb(e);
        if (rgb < 0 || e.isInvisible()) return;
        float r = (rgb >> 16 & 255) / 255.0F, g = (rgb >> 8 & 255) / 255.0F, b = (rgb & 255) / 255.0F;
        float half = e.getBbWidth() * 0.5F + 0.15F, t = 0.1F, y0 = 0.02F, y1 = 0.06F;
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        top(vc, m, n, -half, y1, -half, half, -half + t, r, g, b, light);         // vòng vuông màu đội dưới chân
        top(vc, m, n, -half, y1, half - t, half, half, r, g, b, light);
        top(vc, m, n, -half, y1, -half + t, -half + t, half - t, r, g, b, light);
        top(vc, m, n, half - t, y1, -half + t, half, half - t, r, g, b, light);
    }

    private static void top(VertexConsumer vc, Matrix4f m, Matrix3f n, float x0, float y, float z0, float x1, float z1, float r, float g, float b, int light) {
        float[][] p = {{x0, y, z0}, {x0, y, z1}, {x1, y, z1}, {x1, y, z0}};
        float[][] uv = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        for (int i = 0; i < 4; i++)
            vc.vertex(m, p[i][0], p[i][1], p[i][2]).color(r, g, b, 1.0F).uv(uv[i][0], uv[i][1])
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 1, 0).endVertex();
    }

    /** Lớp vỏ trong mờ của Slime (như SlimeOuterLayer vanilla, nhưng nhận parent kiểu EntityModel). */
    private static final class SlimeOuter extends net.minecraft.client.renderer.entity.layers.RenderLayer<AoeUnitEntity, EntityModel<AoeUnitEntity>> {
        private final EntityModel<AoeUnitEntity> outer;

        SlimeOuter(net.minecraft.client.renderer.entity.RenderLayerParent<AoeUnitEntity, EntityModel<AoeUnitEntity>> parent, net.minecraft.client.model.geom.EntityModelSet set) {
            super(parent);
            this.outer = new SlimeModel<>(set.bakeLayer(ModelLayers.SLIME_OUTER));
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int light, AoeUnitEntity e, float limb, float limbAmt, float pt, float age, float yaw, float pitch) {
            if (e.isInvisible()) return;
            getParentModel().copyPropertiesTo(outer);
            outer.prepareMobModel(e, limb, limbAmt, pt);
            outer.setupAnim(e, limb, limbAmt, age, yaw, pitch);
            VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(getTextureLocation(e)));
            outer.renderToBuffer(pose, vc, light, net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(e, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}

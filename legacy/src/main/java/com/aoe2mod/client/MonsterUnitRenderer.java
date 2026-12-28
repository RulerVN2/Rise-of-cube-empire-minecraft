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
 * The Horde: tamed beasts drawn with the vanilla mob frames (Slime / Spider / Cave Spider / Creeper) with GPT skins at textures/entity/unit/art/<id>_skin.png,
 * plus a team-colour ring underfoot (beasts have no clothes to dye). Small slime uses the Slime skin, scaled down. Creeper swells when primed.
 */
public class MonsterUnitRenderer extends MobRenderer<AoeUnitEntity, EntityModel<AoeUnitEntity>> {
    private static final Set<String> IDS = Set.of("slime", "slime_small", "spider", "cave_spider", "creeper", "wolf", "phantom", "bat", "blaze", "ghast", "hoglin", "magma_cube", "llama", "camel_rider", "strider", "zoglin", "baby_hoglin", "silverfish");
    private static final ResourceLocation WHITE = new ResourceLocation("minecraft", "textures/misc/white.png");

    public static boolean handles(String unitId) { return IDS.contains(unitId); }

    private final String id;
    private final ResourceLocation skin;

    public MonsterUnitRenderer(EntityRendererProvider.Context ctx, String id) {
        super(ctx, model(ctx, id), shadow(id));
        this.id = id;
        this.skin = id.equals("wolf") || id.equals("phantom") || id.equals("bat") || id.equals("blaze") || id.equals("ghast") || id.equals("hoglin") || id.equals("zoglin") || id.equals("baby_hoglin") || id.equals("silverfish") || id.equals("strider") || id.equals("magma_cube") || id.equals("llama") || id.equals("camel_rider") || com.aoe2mod.ClientConfig.VANILLA_UNIT_TRIAL.get() ? vanilla(id)             // v582: vanilla textures like Reign of Nether
                : new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit/art/" + id + "_skin.png");
        if (id.startsWith("slime")) this.addLayer(new SlimeOuter(this, ctx.getModelSet()));
        if (id.equals("camel_rider")) this.addLayer(new VindicatorRider(this, ctx));
    }

    private static ResourceLocation vanilla(String id) {
        return new ResourceLocation("minecraft", switch (id) {
            case "slime", "slime_small" -> "textures/entity/slime/slime.png";
            case "spider" -> "textures/entity/spider/spider.png";
            case "cave_spider" -> "textures/entity/spider/cave_spider.png";
            case "wolf" -> "textures/entity/wolf/wolf.png";
            case "phantom" -> "textures/entity/phantom.png";
            case "bat" -> "textures/entity/bat.png";
            case "blaze" -> "textures/entity/blaze.png";
            case "hoglin", "baby_hoglin" -> "textures/entity/hoglin/hoglin.png";
            case "zoglin" -> "textures/entity/hoglin/zoglin.png";
            case "silverfish" -> "textures/entity/silverfish.png";
            case "magma_cube" -> "textures/entity/slime/magmacube.png";
            case "llama" -> "textures/entity/llama/creamy.png";          // v679
            case "camel_rider" -> "textures/entity/camel/camel.png";
            case "strider" -> "textures/entity/strider/strider.png";
            case "ghast" -> "textures/entity/ghast/ghast.png";
            default -> "textures/entity/creeper/creeper.png";
        });
    }

    private static EntityModel<AoeUnitEntity> model(EntityRendererProvider.Context ctx, String id) {
        return switch (id) {
            case "slime", "slime_small" -> new SlimeModel<>(ctx.bakeLayer(ModelLayers.SLIME));
            case "wolf" -> new WolfUnitModel(ctx.bakeLayer(ModelLayers.WOLF));
            case "phantom" -> new PhantomUnitModel(ctx.bakeLayer(ModelLayers.PHANTOM));
            case "bat" -> new BatUnitModel(ctx.bakeLayer(ModelLayers.BAT));
            case "hoglin" -> new HoglinUnitModel(ctx.bakeLayer(ModelLayers.HOGLIN));
            case "baby_hoglin" -> new HoglinUnitModel(ctx.bakeLayer(ModelLayers.HOGLIN), true);      // v838: RoN BabyHoglinUnitRenderer
            case "zoglin" -> new HoglinUnitModel(ctx.bakeLayer(ModelLayers.ZOGLIN));
            case "silverfish" -> new net.minecraft.client.model.SilverfishModel<>(ctx.bakeLayer(ModelLayers.SILVERFISH));
            case "llama" -> new QuadrupedUnitModel(ctx.bakeLayer(ModelLayers.LLAMA), false);        // v679
            case "camel_rider" -> new QuadrupedUnitModel(ctx.bakeLayer(ModelLayers.CAMEL), true);
            case "magma_cube" -> new MagmaCubeUnitModel(ctx.bakeLayer(ModelLayers.MAGMA_CUBE));
            case "blaze" -> new net.minecraft.client.model.BlazeModel<>(ctx.bakeLayer(ModelLayers.BLAZE));
            case "ghast" -> new net.minecraft.client.model.GhastModel<>(ctx.bakeLayer(ModelLayers.GHAST));
            case "strider" -> new StriderUnitModel(ctx.bakeLayer(ModelLayers.STRIDER));
            case "spider", "cave_spider" -> new SpiderModel<>(ctx.bakeLayer(ModelLayers.SPIDER));
            default -> new CreeperModel<>(ctx.bakeLayer(ModelLayers.CREEPER));
        };
    }

    private static float shadow(String id) {
        return switch (id) { case "baby_hoglin" -> 0.7F; case "slime" -> 0.5F; case "slime_small" -> 0.25F; case "spider" -> 0.8F; case "cave_spider" -> 0.5F; default -> 0.5F; };
    }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity e) { return skin; }

    @Override
    protected void scale(AoeUnitEntity e, PoseStack pose, float partialTick) {
        float s = e.isSizedSlime() ? e.slimeSize() : baseScale(id);                // v733: Slime drawn by size like the vanilla SlimeRenderer
        if (id.equals("creeper") && e.getFuse() > 0) {                            // swells like the vanilla Creeper
            float f = Mth.clamp((e.getFuse() + partialTick) / com.aoe2mod.game.HordeMonsters.FUSE, 0.0F, 1.0F);
            float w = 1.0F + Mth.sin(f * 100.0F) * f * 0.01F;
            f = f * f * f * f;
            float xz = (1.0F + f * 0.4F) * w, y = (1.0F + f * 0.1F) / w;
            pose.scale(xz, y, xz);
        }
        if (RtsCamera.active) s *= 1.2F;                                          // RTS: a bit bigger like other soldiers
        if (e.isSizedSlime()) {                                                   // v824 RoN SlimeUnitRenderer.scale: squish from the landing / take-off state
            pose.scale(0.999F, 0.999F, 0.999F);
            pose.translate(0.0F, 0.001F, 0.0F);
            float size = e.slimeSize();
            float q = Mth.lerp(partialTick, e.oSquish, e.squish) / (size * 0.5F + 1.0F);
            float w = 1.0F / (q + 1.0F);
            pose.scale(w * s, 1.0F / w * s, w * s);
            return;
        }
        pose.scale(s, s, s);
    }

    /** Own scale of each beast (not counting the RTS 1.2). */
    public static float baseScale(String id) {
        return switch (id) { case "slime" -> 2.0F; case "slime_small" -> 1.0F; case "cave_spider" -> 0.7F; case "ghast" -> 4.5F; case "magma_cube" -> 1.6F; case "hoglin", "zoglin" -> 1.15F; case "baby_hoglin" -> 1.0F; case "bat" -> 1.6F; case "llama" -> 1.1F; case "camel_rider" -> 1.0F; default -> 1.0F; };
    }

    @Override
    protected float getWhiteOverlayProgress(AoeUnitEntity e, float partialTick) { return 0.0F; }

    /** v824 RoN SlimeUnitRenderer.setupRotations: the body rolls about X around its middle. */
    @Override
    protected void setupRotations(AoeUnitEntity e, PoseStack pose, float ageInTicks, float yaw, float partialTick) {
        super.setupRotations(e, pose, ageInTicks, yaw, partialTick);
        if (!e.isSizedSlime()) return;
        float roll = Mth.lerp(partialTick, e.oRollAngle, e.rollAngle);
        float half = e.getBbHeight() / 2.0F;
        pose.translate(0.0F, half, 0.0F);
        pose.mulPose(com.mojang.math.Axis.XN.rotationDegrees(roll));
        pose.translate(0.0F, -half, 0.0F);
    }

    @Override
    protected float getFlipDegrees(AoeUnitEntity e) { return id.contains("spider") ? 180.0F : 90.0F; }

    @Override
    public void render(AoeUnitEntity e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        if (e.isSizedSlime()) this.shadowRadius = 0.25F * e.slimeSize();          // v838: RoN Slime / MagmaCubeUnitRenderer.render
        super.render(e, yaw, partialTick, pose, buffer, light);
        int rgb = TeamBandLayer.teamRgb(e);
        if (rgb < 0 || e.isInvisible()) return;
        float r = (rgb >> 16 & 255) / 255.0F, g = (rgb >> 8 & 255) / 255.0F, b = (rgb & 255) / 255.0F;
        float half = e.getBbWidth() * 0.5F + 0.15F, t = 0.1F, y0 = 0.02F, y1 = 0.06F;
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        top(vc, m, n, -half, y1, -half, half, -half + t, r, g, b, light);         // team-colour square ring underfoot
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

    /** The translucent Slime shell (like vanilla SlimeOuterLayer, but with an EntityModel parent). */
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

    /**
     * v731: Camel Rider: uses the VANILLA Vindicator model (IllagerModel + ModelLayers.VINDICATOR, as RoN uses vanilla mobs) instead of the assembled AoeUnitModel frame
     * (the v679 one only showed the axe). A sample Vindicator (not added to the world) for IllagerModel to read arm poses (attacking / crossed).
     */
    private static final class VindicatorRider extends net.minecraft.client.renderer.entity.layers.RenderLayer<AoeUnitEntity, EntityModel<AoeUnitEntity>> {
        private static final ResourceLocation VINDICATOR = new ResourceLocation("minecraft", "textures/entity/illager/vindicator.png");
        private final net.minecraft.client.model.IllagerModel<net.minecraft.world.entity.monster.Vindicator> rider;
        private net.minecraft.world.entity.monster.Vindicator dummy;

        VindicatorRider(net.minecraft.client.renderer.entity.RenderLayerParent<AoeUnitEntity, EntityModel<AoeUnitEntity>> parent, EntityRendererProvider.Context ctx) {
            super(parent);
            this.rider = new net.minecraft.client.model.IllagerModel<>(ctx.bakeLayer(ModelLayers.VINDICATOR));
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int light, AoeUnitEntity e, float limb, float limbAmt, float pt, float age, float yaw, float pitch) {
            if (e.isInvisible()) return;
            if (dummy == null || dummy.level() != e.level()) {
                dummy = net.minecraft.world.entity.EntityType.VINDICATOR.create(e.level());
                if (dummy == null) return;
            }
            dummy.setAggressive(e.isAggressive());
            dummy.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, e.getMainHandItem());
            dummy.tickCount = e.tickCount;
            pose.pushPose();
            pose.translate(0.0F, -1.30F, -0.1F);                                  // v730: vanilla Camel ridingOffset 1.775 + rider ~ -0.5
            rider.riding = true;
            rider.attackTime = e.getAttackAnim(pt);
            rider.prepareMobModel(dummy, 0.0F, 0.0F, pt);
            rider.setupAnim(dummy, 0.0F, 0.0F, age, yaw, pitch);
            rider.renderToBuffer(pose, buffer.getBuffer(rider.renderType(VINDICATOR)), light,
                    net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(e, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
            net.minecraft.world.item.ItemStack weapon = e.getMainHandItem();
            if (!weapon.isEmpty() && e.isAggressive()) {                         // like the vanilla Vindicator: holds the axe only in combat (put away while arms are crossed)
                pose.pushPose();
                rider.translateToHand(net.minecraft.world.entity.HumanoidArm.RIGHT, pose);
                pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90.0F));
                pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
                pose.translate(1.0F / 16.0F, 0.125F, -0.625F);
                net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer().renderItem(e, weapon,
                        net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, pose, buffer, light);
                pose.popPose();
            }
            pose.popPose();
        }
    }
}

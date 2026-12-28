package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

/** Draws human-like soldiers: shared skin, dyed armour (overlay layer), weapon in hand. */
public class AoeUnitRenderer extends HumanoidMobRenderer<AoeUnitEntity, AoeUnitModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit.png");

    private final AoeUnitModel zombieModel;
    private final AoeUnitModel illagerModel;
    private final AoeUnitModel villagerModel;
    private final AoeUnitModel golemModel;
    private final AoeUnitModel skeletonModel;
    private final AoeUnitModel witchModel;
    private final AoeUnitModel piglinModel;

    public AoeUnitRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AoeUnitModel(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
        this.zombieModel = this.model;
        ModelPart ir = ArtModels.illagerRoot(ctx.bakeLayer(ModelLayers.PILLAGER));
        ModelPart vr = ArtModels.villagerRoot(ctx.bakeLayer(ModelLayers.VILLAGER));
        ModelPart gr = ArtModels.golemRoot(ctx.bakeLayer(ModelLayers.IRON_GOLEM));
        this.golemModel = gr == null ? null : new AoeUnitModel(gr);
        UnitArt.golemOk = gr != null;
        ModelPart sr = ctx.bakeLayer(ModelLayers.SKELETON);
        this.skeletonModel = new AoeUnitModel(sr);
        UnitArt.skeletonOk = true;
        ModelPart wr = ArtModels.witchRoot(ctx.bakeLayer(ModelLayers.WITCH));
        this.witchModel = wr == null ? null : new AoeUnitModel(wr);
        UnitArt.witchOk = wr != null;
        this.piglinModel = new AoeUnitModel(ctx.bakeLayer(ModelLayers.PIGLIN));          // v623: Piglin (Grunt / Headhunter / Marksman / Brute)
        UnitArt.piglinOk = true;
        this.illagerModel = ir == null ? null : new AoeUnitModel(ir);
        this.villagerModel = vr == null ? null : new AoeUnitModel(vr);
        UnitArt.illagerOk = ir != null;
        UnitArt.villagerOk = vr != null;
        this.layers.removeIf(l -> l instanceof net.minecraft.client.renderer.entity.layers.ItemInHandLayer);
        this.addLayer(new UnitHandLayer(this, ctx.getItemInHandRenderer()));
        // Units with new art drop the old own blocks and armour (the new art includes clothing)
        this.addLayer(new GatedLayer(this, new ExtraGearLayer(this, ctx.bakeLayer(ExtraGearLayer.LAYER))));
        this.addLayer(new ProfessionOverlayLayer(this));
        this.addLayer(new TeamBandLayer<>(this, false));
        this.addLayer(new GatedLayer(this, new HumanoidArmorLayer<>(this,
                new HumanoidArmorModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
                new HumanoidArmorModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)),
                ctx.getModelManager())));
        this.addLayer(new UnitArmorLayer(this,                                   // v575: armour on the Villager / Illager frame (Reign of Nether style)
                new HumanoidArmorModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
                new HumanoidArmorModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR))));
    }

    /** Pick the mob frame by the soldier's art (Illager / Villager / old Zombie frame) then draw as usual. */
    @Override
    public void render(AoeUnitEntity entity, float yaw, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose,
                       net.minecraft.client.renderer.MultiBufferSource buffer, int light) {
        boolean lift = entity.getVehicle() instanceof AoeUnitEntity m && m.isMountFor(entity);
        if (lift) {                                                              // v732: mounts are drawn bigger than the hitbox (RTS x1.2, Hoglin x1.15...) so raise the rider onto the mount's back
            AoeUnitEntity m = (AoeUnitEntity) entity.getVehicle();
            float ms = MonsterUnitRenderer.baseScale(m.getUnit().id) * (RtsCamera.active ? 1.2F : 1.0F);
            pose.pushPose();
            pose.translate(0.0D, m.seatHeight() * (ms - 1.0F), 0.0D);
        }
        try {
            renderInner(entity, yaw, partialTick, pose, buffer, light);
        } finally {
            if (lift) pose.popPose();
        }
    }

    private void renderInner(AoeUnitEntity entity, float yaw, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose,
                             net.minecraft.client.renderer.MultiBufferSource buffer, int light) {
        UnitArt.Art art = UnitArt.of(entity);
        this.model = art == null ? zombieModel : art.frame() == UnitArt.Frame.ILLAGER ? illagerModel : art.frame() == UnitArt.Frame.GOLEM ? golemModel : art.frame() == UnitArt.Frame.SKELETON ? skeletonModel : art.frame() == UnitArt.Frame.WITCH ? witchModel : art.frame() == UnitArt.Frame.PIGLIN ? piglinModel : villagerModel;
        try {
            super.render(entity, yaw, partialTick, pose, buffer, light);
        } finally {
            this.model = zombieModel;
        }
    }

    /** Vanilla profession layer (Villager): redraw the same frame with a transparent profession texture over the base skin. */
    private static final class ProfessionOverlayLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<AoeUnitEntity, AoeUnitModel> {
        ProfessionOverlayLayer(net.minecraft.client.renderer.entity.RenderLayerParent<AoeUnitEntity, AoeUnitModel> parent) { super(parent); }

        @Override
        public void render(com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffer, int light,
                           AoeUnitEntity e, float limbSwing, float limbSwingAmount, float partialTick, float age, float yaw, float pitch) {
            UnitArt.Art art = UnitArt.of(e);
            if (art == null || art.overlay() == null || e.isInvisible()) return;
            renderColoredCutoutModel(getParentModel(), art.overlay(), pose, buffer, light, e, 1.0F, 1.0F, 1.0F);
        }
    }

    /** Wraps a layer: only draws for units WITHOUT new art. */
    private static final class GatedLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<AoeUnitEntity, AoeUnitModel> {
        private final net.minecraft.client.renderer.entity.layers.RenderLayer<AoeUnitEntity, AoeUnitModel> inner;

        GatedLayer(net.minecraft.client.renderer.entity.RenderLayerParent<AoeUnitEntity, AoeUnitModel> parent,
                   net.minecraft.client.renderer.entity.layers.RenderLayer<AoeUnitEntity, AoeUnitModel> inner) {
            super(parent);
            this.inner = inner;
        }

        @Override
        public void render(com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffer, int light,
                           AoeUnitEntity e, float limbSwing, float limbSwingAmount, float partialTick, float age, float yaw, float pitch) {
            if (UnitArt.of(e) != null) return;
            inner.render(pose, buffer, light, e, limbSwing, limbSwingAmount, partialTick, age, yaw, pitch);
        }
    }

    private static final java.util.Map<String, ResourceLocation> SKINS = new java.util.HashMap<>();

    /** Own skin per soldier type (textures/entity/unit/<id>.png). */
    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity entity) {
        UnitArt.Art art = UnitArt.of(entity);
        if (art != null) return art.skin();
        ResourceLocation vz = UnitArt.vanillaZombieSkin(entity);
        if (vz != null) return vz;
        return SKINS.computeIfAbsent(entity.getUnit().id,
                id -> new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit/" + id + ".png"));
    }

    /** In RTS mode units are a bit larger for easier selection / control (like RoN). */
    @Override
    protected void scale(AoeUnitEntity entity, com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTick) {
        float k = "zombie_brute".equals(entity.getUnit().id) ? 1.25F : 1.0F;       // v583: Brute bigger than normal soldiers
        if (RtsCamera.active) k *= 1.2F;
        if (k != 1.0F) poseStack.scale(k, k, k);
    }
}

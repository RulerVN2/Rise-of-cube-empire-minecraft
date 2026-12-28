package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Draws a Villager as a commoner (own skin), holding the job's tool. */
public class VillagerRenderer extends HumanoidMobRenderer<VillagerUnit, VillagerModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Aoe2Mod.MODID, "textures/entity/villager.png");

    private final VillagerModel zombieModel;
    private final VillagerModel villagerModel;
    private final VillagerModel piglinModel;            // v624: Zombified Piglin (Nether economy villager)
    private final VillagerModel slaveModel;             // v924: Slave (Illager) = Wild Pillager
    private final VillagerModel zombieVillagerModel;     // v595: Zombie Worker = Zombie Villager vanilla

    public VillagerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new VillagerModel(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
        this.zombieModel = this.model;
        ModelPart vr = ArtModels.villagerRoot(ctx.bakeLayer(ModelLayers.VILLAGER));
        this.villagerModel = vr == null ? null : new VillagerModel(vr);
        UnitArt.villagerOk = vr != null;
        VillagerModel sm;
        try { sm = new VillagerModel(ArtModels.slaveRoot()); } catch (RuntimeException ex) { System.err.println("[aoe2] could not build the Slave frame: " + ex); sm = null; }
        this.slaveModel = sm;
        this.piglinModel = new VillagerModel(ctx.bakeLayer(ModelLayers.PIGLIN));
        this.zombieVillagerModel = new VillagerModel(ctx.bakeLayer(ModelLayers.ZOMBIE_VILLAGER));
        this.addLayer(new TeamBandLayer<>(this, true));
    }

    /** Worker (Human) / Slave (Nomad) use the vanilla Villager frame; unknown faction keeps the old frame and skin. */
    @Override
    public void render(VillagerUnit entity, float yaw, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose,
                       net.minecraft.client.renderer.MultiBufferSource buffer, int light) {
        this.model = "nether".equals(entity.civId()) ? piglinModel : "nomad".equals(entity.civId()) && slaveModel != null ? slaveModel : UnitArt.zombieVillagerSkin(entity.civId()) != null ? zombieVillagerModel
                : villagerModel != null && UnitArt.villagerSkin(entity.civId()) != null ? villagerModel : zombieModel;
        try {
            super.render(entity, yaw, partialTick, pose, buffer, light);
        } finally {
            this.model = zombieModel;
        }
    }

    @Override
    public ResourceLocation getTextureLocation(VillagerUnit entity) {
        if ("nether".equals(entity.civId())) return new ResourceLocation("minecraft", "textures/entity/piglin/zombified_piglin.png");   // v625: Laborer = Zombified Piglin (distinct from Piglin soldiers)
        ResourceLocation skin = UnitArt.zombieVillagerSkin(entity.civId());
        if (skin == null) skin = UnitArt.villagerSkin(entity.civId());
        if (skin == null) skin = UnitArt.zombieWorkerSkin(entity.civId());
        return skin != null ? skin : TEXTURE;
    }

    /** In RTS mode units are a bit larger for easier selection / control (like RoN). */
    @Override
    protected void scale(VillagerUnit entity, com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTick) {
        if (RtsCamera.active) poseStack.scale(1.2F, 1.2F, 1.2F);
    }
}

package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

/** Draws the Gyrodyne (Human, air) with GyrodyneModel. */
public class GyrodyneRenderer extends MobRenderer<AoeUnitEntity, GyrodyneModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/gyrodyne.png");

    public GyrodyneRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GyrodyneModel(), 0.9F);
        final VillagerModel<AoeUnitEntity> pilot = new VillagerModel<>(ctx.bakeLayer(ModelLayers.VILLAGER));
        final ResourceLocation villagerTex = new ResourceLocation("minecraft", "textures/entity/villager/villager.png");
        this.addLayer(new RenderLayer<>(this) {                       // v612: a Villager pilot (visual, not a real passenger)
            @Override
            public void render(PoseStack pose, MultiBufferSource buf, int light, AoeUnitEntity e, float limb, float limbAmt,
                               float partial, float age, float yaw, float pitch) {
                if (e.isInvisible()) return;
                pose.pushPose();
                pose.translate(0.0F, 0.10F, -0.28F);                  // seat: middle of the body, slightly toward the nose (adjust after seeing it in game)
                pose.scale(0.55F, 0.55F, 0.55F);
                pilot.setupAnim(e, 0.0F, 0.0F, age, 0.0F, 0.0F);
                pilot.getHead().xRot = 0.0F;
                pilot.renderToBuffer(pose, buf.getBuffer(RenderType.entityCutoutNoCull(villagerTex)), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                pose.popPose();
            }
        });
    }

    /** Scaled down: at source size the rotor is 3 blocks wide and the body over 4 blocks long. */
    @Override
    protected void scale(AoeUnitEntity entity, com.mojang.blaze3d.vertex.PoseStack pose, float partialTick) {
        pose.scale(0.8F, 0.8F, 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity entity) { return TEXTURE; }
}

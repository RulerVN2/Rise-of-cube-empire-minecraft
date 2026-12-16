package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.unit.modelling.models.RoceGyrodyneModel;
import com.solegendary.reignofnether.unit.units.piglins.GyrodyneUnit;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** ROCE (Villager): Gyrodyne drawn with the old mod's model (rotor spins), a villager pilot sits in it (old mod v612). */
@OnlyIn(Dist.CLIENT)
public class GyrodyneUnitRenderer extends MobRenderer<GyrodyneUnit, RoceGyrodyneModel<GyrodyneUnit>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/gyrodyne.png");
    private static final ResourceLocation VILLAGER = ResourceLocation.parse("textures/entity/villager/villager.png");

    public GyrodyneUnitRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new RoceGyrodyneModel<>(), 0.9F);
        final VillagerModel<GyrodyneUnit> pilot = new VillagerModel<>(ctx.bakeLayer(ModelLayers.VILLAGER));
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buf, int light, GyrodyneUnit e, float limb, float limbAmt,
                               float partial, float age, float yaw, float pitch) {
                if (e.isInvisible()) return;
                pose.pushPose();
                pose.translate(0.0F, 0.10F, -0.28F);
                pose.scale(0.55F, 0.55F, 0.55F);
                pilot.setupAnim(e, 0.0F, 0.0F, age, 0.0F, 0.0F);
                pilot.getHead().xRot = 0.0F;
                pilot.renderToBuffer(pose, buf.getBuffer(RenderType.entityCutoutNoCull(VILLAGER)), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                pose.popPose();
            }
        });
    }

    @Override
    protected void scale(GyrodyneUnit entity, PoseStack pose, float partialTick) {
        pose.scale(0.8F, 0.8F, 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(GyrodyneUnit entity) { return TEXTURE; }
}

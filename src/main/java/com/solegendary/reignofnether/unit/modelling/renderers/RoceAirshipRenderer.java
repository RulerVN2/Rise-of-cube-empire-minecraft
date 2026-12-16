package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.unit.modelling.models.RoceAirshipModel;
import com.solegendary.reignofnether.unit.units.illagers.AirshipUnit;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** ROCE (old mod AirshipRenderer): hull + tinted balloon + a Pillager pilot. */
@OnlyIn(Dist.CLIENT)
public class RoceAirshipRenderer extends MobRenderer<AirshipUnit, RoceAirshipModel<AirshipUnit>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/airship.png");
    private static final ResourceLocation BALLOON = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/airship_color.png");
    private static final ResourceLocation PILLAGER = ResourceLocation.parse("textures/entity/illager/pillager.png");

    public RoceAirshipRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new RoceAirshipModel<>(), 1.2F);
        final RoceAirshipModel<AirshipUnit> body = this.getModel();
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buf, int light, AirshipUnit e, float limb, float limbAmt,
                               float partial, float age, float yaw, float pitch) {
                if (e.isInvisible()) return;
                body.renderBalloon(pose, buf.getBuffer(RenderType.entityCutoutNoCull(BALLOON)), light, OverlayTexture.NO_OVERLAY, 0.55F, 0.62F, 0.66F);
            }
        });
        final IllagerModel<AbstractIllager> pilot = new IllagerModel<>(ctx.bakeLayer(ModelLayers.PILLAGER));
        pilot.root().getChild("right_arm").visible = false;
        pilot.root().getChild("left_arm").visible = false;
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buf, int light, AirshipUnit e, float limb, float limbAmt,
                               float partial, float age, float yaw, float pitch) {
                if (e.isInvisible()) return;
                pose.pushPose();
                pose.translate(0.0F, -0.30F, 0.59F);
                pose.scale(0.66F, 0.66F, 0.66F);
                pilot.renderToBuffer(pose, buf.getBuffer(RenderType.entityCutoutNoCull(PILLAGER)), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                pose.popPose();
            }
        });
    }

    @Override
    protected void scale(AirshipUnit entity, PoseStack pose, float partialTick) { pose.scale(1.5F, 1.5F, 1.5F); }

    @Override
    public ResourceLocation getTextureLocation(AirshipUnit entity) { return TEXTURE; }
}

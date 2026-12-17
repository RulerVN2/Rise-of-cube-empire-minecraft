package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.solegendary.reignofnether.entities.ThrownJavelin;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws the Nordic javelin model (nose along local -Z) along the flight direction. */
public class ThrownJavelinRenderer extends EntityRenderer<ThrownJavelin> {
    public ThrownJavelinRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public void render(ThrownJavelin e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(Mth.lerp(pt, e.yRotO, e.getYRot()) - 90.0F));
        ps.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.xRotO, e.getXRot())));
        ps.mulPose(Axis.YP.rotationDegrees(-90.0F)); // model -Z (nose) to the flight direction (+X)
        RoceFjordArms.draw(3, ps, buf, light);
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    @Override public ResourceLocation getTextureLocation(ThrownJavelin e) { return ResourceLocation.withDefaultNamespace("textures/entity/arrow.png"); }
}

package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.solegendary.reignofnether.entities.ThrownTorch;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** The Raider's torch, tumbling in flight (the "raider_torch" model of Fjord Arms). */
public class ThrownTorchRenderer extends EntityRenderer<ThrownTorch> {
    public ThrownTorchRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public void render(ThrownTorch e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.translate(0, 0.25, 0);
        ps.mulPose(Axis.YP.rotationDegrees(e.getYRot()));
        ps.mulPose(Axis.XP.rotationDegrees((e.tickCount + pt) * 35F));
        RoceFjordArms.draw(1, ps, buf, 15728880);
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    @Override public ResourceLocation getTextureLocation(ThrownTorch e) { return ResourceLocation.withDefaultNamespace("textures/entity/arrow.png"); }
}

package com.aoe2mod.client;

import com.aoe2mod.entity.DummyTarget;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Practice dummy: a straw man (vanilla humanoid model + straw texture, red-white target on the chest). */
public class DummyTargetRenderer extends MobRenderer<DummyTarget, HumanoidModel<DummyTarget>> {
    private static final ResourceLocation TEX = new ResourceLocation("aoe2", "textures/entity/dummy_target.png");

    public DummyTargetRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(DummyTarget e) { return TEX; }
}

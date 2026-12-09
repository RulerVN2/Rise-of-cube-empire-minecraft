package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** v823: the RoN Marauder (model + texture of Reign of Nether, GPL-3.0), drawn at its own size (RoN SCALE_MULT 1.0). */
public class MarauderRenderer extends MobRenderer<AoeUnitEntity, MarauderModel<AoeUnitEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/marauder.png");

    public MarauderRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new MarauderModel<>(ctx.bakeLayer(MarauderModel.LAYER_LOCATION)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity e) { return TEXTURE; }

    @Override
    protected void scale(AoeUnitEntity e, com.mojang.blaze3d.vertex.PoseStack pose, float partialTick) {
        if (RtsCamera.active) pose.scale(1.2F, 1.2F, 1.2F);       // RTS: a little bigger like the other units
    }
}

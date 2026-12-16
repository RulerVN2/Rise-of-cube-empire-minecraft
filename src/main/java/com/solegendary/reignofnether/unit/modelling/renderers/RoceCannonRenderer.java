package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.unit.modelling.models.RoceCannonModel;
import com.solegendary.reignofnether.unit.units.villagers.BombardCannonUnit;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** ROCE (Villager): Cannon drawn with the old mod's Wagon Cannon model, scaled x1.6 as before (v686). */
public class RoceCannonRenderer extends MobRenderer<BombardCannonUnit, RoceCannonModel<BombardCannonUnit>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/wagon_cannon.png");

    public RoceCannonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new RoceCannonModel<>(ctx.bakeLayer(RoceCannonModel.LAYER_LOCATION)), 0.9F);
    }

    @Override
    protected void scale(BombardCannonUnit entity, PoseStack pose, float partialTick) {
        pose.scale(1.6F, 1.6F, 1.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(BombardCannonUnit entity) { return TEXTURE; }
}

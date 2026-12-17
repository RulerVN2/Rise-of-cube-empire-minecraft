package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.entities.GunRound;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Draws the Musketeer / Gyrodyne round as the glowing gun sprite (never an arrow). */
public class GunRoundRenderer extends EntityRenderer<GunRound> {
    public GunRoundRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public void render(GunRound e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        RoceGunSprite.drawStyle(e, e.getStyle(), pt, ps, buf);
    }

    @Override public ResourceLocation getTextureLocation(GunRound e) { return ResourceLocation.withDefaultNamespace("textures/entity/arrow.png"); }
}

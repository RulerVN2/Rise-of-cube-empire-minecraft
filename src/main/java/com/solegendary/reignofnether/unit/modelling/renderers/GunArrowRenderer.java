package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TippableArrowRenderer;
import net.minecraft.world.entity.projectile.Arrow;

/** The vanilla arrow renderer, except that arrows shot by a Musketeer or Gyrodyne are drawn as gun rounds (see RoceGunSprite). */
public class GunArrowRenderer extends TippableArrowRenderer {
    public GunArrowRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public void render(Arrow arrow, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        if (RoceGunSprite.draw(arrow, arrow.getOwner(), pt, ps, buf)) return;
        super.render(arrow, yaw, pt, ps, buf, light);
    }
}

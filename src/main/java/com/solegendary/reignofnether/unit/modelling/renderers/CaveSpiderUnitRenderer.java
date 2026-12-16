package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.monster.Spider;

/** ROCE (old mod): the Cave Spider is the vanilla cave spider texture at 0.7 scale. */
public class CaveSpiderUnitRenderer extends PoisonSpiderUnitRenderer {
    public CaveSpiderUnitRenderer(EntityRendererProvider.Context ctx) { super(ctx); }
    @Override
    protected void scale(Spider e, PoseStack pose, float t) { pose.scale(0.7F, 0.7F, 0.7F); }
}

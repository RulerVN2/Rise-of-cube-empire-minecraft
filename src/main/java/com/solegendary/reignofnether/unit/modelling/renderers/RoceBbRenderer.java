package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.unit.modelling.models.RoceBbModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** ROCE: draws a Blockbench model ported from the old mod (Wizard by @phillay, Boomhand Gunner by @yair, both CC BY). */
public class RoceBbRenderer<T extends Mob> extends MobRenderer<T, RoceBbModel<T>> {
    private final ResourceLocation texture;
    private final float scale;
    private final boolean tipOnDeath;

    public RoceBbRenderer(EntityRendererProvider.Context ctx, RoceBbModel<T> model, String name, float scale, float shadow, boolean tipOnDeath) {
        super(ctx, model, shadow);
        this.texture = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/" + name + ".png");
        this.scale = scale;
        this.tipOnDeath = tipOnDeath;
    }

    @Override
    protected void scale(T entity, PoseStack pose, float partialTick) {
        pose.scale(scale, scale, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) { return texture; }

    @Override
    protected float getFlipDegrees(T e) { return tipOnDeath ? 90.0F : 0.0F; }
}

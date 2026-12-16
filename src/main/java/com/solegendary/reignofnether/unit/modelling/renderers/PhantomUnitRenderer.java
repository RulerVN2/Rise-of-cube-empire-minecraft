package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.unit.units.monsters.PhantomUnit;
import com.solegendary.reignofnether.unit.modelling.models.PhantomUnitModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

/** ROCE: the Horde Phantom, drawn with Minecraft's phantom model and hovering about a block above its ground-level body. */
@OnlyIn(Dist.CLIENT)
public class PhantomUnitRenderer extends MobRenderer<PhantomUnit, PhantomUnitModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/phantom.png");

    public PhantomUnitRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PhantomUnitModel(ctx.bakeLayer(ModelLayers.PHANTOM)), 0.3F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull PhantomUnit entity) { return TEXTURE; }

    @Override
    protected void scale(@NotNull PhantomUnit entity, PoseStack pose, float partialTick) {
        pose.scale(0.9F, 0.9F, 0.9F);
        pose.translate(0.0F, -1.2F, 0.0F);   // the model is drawn upside down at this point, so negative lifts it
    }
}

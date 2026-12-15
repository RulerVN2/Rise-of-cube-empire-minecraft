package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.GameKind;
import com.aoe2mod.entity.WildGameEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Vẽ thú săn bằng model tự định nghĩa (GameModels) và texture sinh bởi tools/gen_game.py. */
public class GameRenderer extends MobRenderer<WildGameEntity, QuadrupedModel<WildGameEntity>> {
    public static ModelLayerLocation layer(GameKind kind) {
        return new ModelLayerLocation(new ResourceLocation(Aoe2Mod.MODID, kind.id), "main");
    }

    /** QuadrupedModel yêu cầu các part: head, body, right/left hind/front leg (đã có trong GameModels). */
    public static class Model extends QuadrupedModel<WildGameEntity> {
        public Model(ModelPart root) {
            super(root, false, 4.0F, 4.0F, 2.0F, 2.0F, 24);
        }
    }

    private final ResourceLocation texture;
    private final float scale;

    public GameRenderer(EntityRendererProvider.Context ctx, GameKind kind) {
        super(ctx, new Model(ctx.bakeLayer(layer(kind))), 0.5F * kind.modelScale);
        this.texture = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/" + kind.id + ".png");
        this.scale = kind.modelScale;
    }

    @Override
    protected void scale(WildGameEntity entity, PoseStack poseStack, float partialTick) {
        float k = RtsCamera.active ? 1.2F : 1.0F;
        poseStack.scale(scale * k, scale * k, scale * k);
    }

    @Override
    public ResourceLocation getTextureLocation(WildGameEntity entity) {
        return texture;
    }
}

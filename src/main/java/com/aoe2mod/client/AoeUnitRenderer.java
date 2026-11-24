package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

/** Vẽ lính như người: skin chung, giáp nhuộm màu (lớp overlay), vũ khí trên tay. */
public class AoeUnitRenderer extends HumanoidMobRenderer<AoeUnitEntity, AoeUnitModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit.png");

    public AoeUnitRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AoeUnitModel(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
        this.layers.removeIf(l -> l instanceof net.minecraft.client.renderer.entity.layers.ItemInHandLayer);
        this.addLayer(new UnitHandLayer(this, ctx.getItemInHandRenderer()));
        this.addLayer(new ExtraGearLayer(this, ctx.bakeLayer(ExtraGearLayer.LAYER)));
        this.addLayer(new TeamBandLayer<>(this, false));
        this.addLayer(new HumanoidArmorLayer<>(this,
                new HumanoidArmorModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
                new HumanoidArmorModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)),
                ctx.getModelManager()));
    }

    private static final java.util.Map<String, ResourceLocation> SKINS = new java.util.HashMap<>();

    /** Skin riêng cho từng loại lính (textures/entity/unit/<id>.png). */
    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity entity) {
        return SKINS.computeIfAbsent(entity.getUnit().id,
                id -> new ResourceLocation(Aoe2Mod.MODID, "textures/entity/unit/" + id + ".png"));
    }

    /** Trong chế độ RTS đơn vị to hơn một chút để dễ chọn / điều khiển (như RoN). */
    @Override
    protected void scale(AoeUnitEntity entity, com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTick) {
        if (RtsCamera.active) poseStack.scale(1.2F, 1.2F, 1.2F);
    }
}

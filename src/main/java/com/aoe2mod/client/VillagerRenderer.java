package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Vẽ Villager như người mặc áo thường dân (skin riêng), cầm dụng cụ theo nghề. */
public class VillagerRenderer extends HumanoidMobRenderer<VillagerUnit, VillagerModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Aoe2Mod.MODID, "textures/entity/villager.png");

    public VillagerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new VillagerModel(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
        this.addLayer(new TeamBandLayer<>(this, true));
    }

    @Override
    public ResourceLocation getTextureLocation(VillagerUnit entity) {
        return TEXTURE;
    }

    /** Trong chế độ RTS đơn vị to hơn một chút để dễ chọn / điều khiển (như RoN). */
    @Override
    protected void scale(VillagerUnit entity, com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTick) {
        if (RtsCamera.active) poseStack.scale(1.2F, 1.2F, 1.2F);
    }
}

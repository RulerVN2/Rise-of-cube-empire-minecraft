package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Vẽ Gyrodyne (Human, không quân) bằng GyrodyneModel. */
public class GyrodyneRenderer extends MobRenderer<AoeUnitEntity, GyrodyneModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/gyrodyne.png");

    public GyrodyneRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GyrodyneModel(), 0.9F);
    }

    /** Thu nhỏ: cánh quạt rộng 3 block, thân dài hơn 4 block khi để nguyên kích thước gốc. */
    @Override
    protected void scale(AoeUnitEntity entity, com.mojang.blaze3d.vertex.PoseStack pose, float partialTick) {
        pose.scale(0.8F, 0.8F, 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity entity) { return TEXTURE; }
}

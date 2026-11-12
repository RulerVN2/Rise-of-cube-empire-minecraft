package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Vẽ vũ khí công thành (ram, onager, scorpion, bombard) bằng SiegeModel, một texture dùng chung. */
public class SiegeRenderer extends MobRenderer<AoeUnitEntity, SiegeModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/siege.png");

    public SiegeRenderer(EntityRendererProvider.Context ctx, String kind) {
        super(ctx, new SiegeModel(ctx.bakeLayer(SiegeModel.layer(kind)), kind), shadowFor(kind));
    }

    private static float shadowFor(String id) { return id.contains("ram") ? 1.1F : id.equals("bombard_cannon") ? 0.9F : 0.85F; }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity entity) {
        return TEXTURE;
    }
}

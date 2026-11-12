package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.TradeCartEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TradeCartRenderer extends MobRenderer<TradeCartEntity, TradeCartModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/trade_cart.png");

    public TradeCartRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new TradeCartModel(ctx.bakeLayer(TradeCartModel.LAYER)), 0.9F);
        this.addLayer(new TradeCartHorseLayer(this, ctx));
    }

    @Override
    public ResourceLocation getTextureLocation(TradeCartEntity entity) {
        return TEXTURE;
    }
}

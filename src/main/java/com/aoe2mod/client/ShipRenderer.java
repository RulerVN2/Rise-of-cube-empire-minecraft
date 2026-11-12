package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Vẽ tàu (v414) bằng ShipModel; ba họ model, đời sau to hơn một chút (War / Heavy Warships). */
public class ShipRenderer extends MobRenderer<AoeUnitEntity, ShipModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/ship.png");
    private static final ResourceLocation TEXTURE_CN = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/ship_cn.png");      // v428: sơn mài đỏ + vàng (Lou Chuan, Dragon Ship)
    private final float size;
    private final boolean cn;

    public ShipRenderer(EntityRendererProvider.Context ctx, String id) {
        super(ctx, new ShipModel(ctx.bakeLayer(ShipModel.layer(family(id)))), 0.0F);
        this.cn = id.equals("lou_chuan") || id.equals("dragon_ship");
        this.size = switch (id) {
            case "galley", "fire_galley", "hulk", "fishing_ship" -> 1.0F;
            case "camara" -> 0.95F;
            case "war_galley", "fire_ship", "war_hulk" -> 1.1F;
            case "elite_cannon_galleon" -> 1.32F;
            case "lou_chuan" -> 1.2F;
            case "dragon_ship" -> 1.2F;
            case "longship", "elite_longship" -> 1.1F;
            default -> 1.22F;
        };
    }

    public static String family(String id) {
        if (id.contains("fishing")) return "fishing";
        if (id.equals("dragon_ship")) return "dragon";           // v428: model riêng theo tranh icon
        if (id.equals("dromon")) return "dromon";
        if (id.equals("camara")) return "camara";
        if (id.equals("lou_chuan")) return "lou_chuan";
        if (id.equals("fire_galley")) return "fire_galley";
        if (id.equals("fast_fire_ship")) return "fast_fire";
        if (id.contains("fire")) return "fire";
        if (id.equals("war_galley") || id.equals("war_hulk") || id.equals("carrack")) return id;
        if (id.contains("galleon")) return "galleon";
        if (id.equals("transport_ship")) return "transport";
        return id.contains("hulk") ? "hulk" : "galley";
    }

    @Override
    protected void scale(AoeUnitEntity e, PoseStack ps, float partialTick) { ps.scale(size, size, size); }

    /** Tàu chìm: không lật ngang như sinh vật chết, chỉ nghiêng dần (xem ShipUnit, deathTime). */
    @Override
    protected float getFlipDegrees(AoeUnitEntity e) { return 35.0F; }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity entity) { return cn ? TEXTURE_CN : TEXTURE; }
}

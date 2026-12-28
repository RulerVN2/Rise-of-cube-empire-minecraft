package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Draws siege weapons (ram, onager, scorpion, bombard) with SiegeModel, one shared texture. */
public class SiegeRenderer extends MobRenderer<AoeUnitEntity, SiegeModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/siege.png");

    private static final ResourceLocation MOUNTED = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/mounted_catapult.png");
    private static final ResourceLocation CORPSE = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/corpse_wagon.png");
    private static final ResourceLocation WAGON_CANNON = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/wagon_cannon.png");
    private final boolean wagonCannon;
    private final boolean mounted;
    private final boolean corpse;

    /** Mangonel / Onager (Nomad units) temporarily drawn with the Mounted Catapult model; entity ids unchanged. */
    private static String modelFor(String kind) { return kind.equals("mounted_catapult") || kind.equals("onager") ? "mounted_catapult" : kind; }

    public SiegeRenderer(EntityRendererProvider.Context ctx, String kind) {
        super(ctx, new SiegeModel(ctx.bakeLayer(SiegeModel.layer(modelFor(kind))), modelFor(kind)), shadowFor(modelFor(kind)));
        this.mounted = modelFor(kind).equals("mounted_catapult");
        this.corpse = kind.equals("corpse_wagon");
        this.wagonCannon = kind.equals("bombard_cannon");
    }

    private static float shadowFor(String id) { return id.equals("corpse_wagon") ? 1.0F : id.contains("ram") ? 1.1F : id.equals("bombard_cannon") ? 0.9F : id.equals("mounted_catapult") ? 1.3F : 0.85F; }

    /** v585: Mounted Catapult and Corpse Wagon drawn bigger (were small next to soldiers and other siege engines). */
    @Override
    protected void scale(AoeUnitEntity entity, com.mojang.blaze3d.vertex.PoseStack pose, float partialTick) {
        float k = wagonCannon ? 1.6F : mounted || corpse ? 1.4F : 1.0F;      // v686: the Villager Cannon bigger
        if (k != 1.0F) pose.scale(k, k, k);
    }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity entity) {
        return wagonCannon ? WAGON_CANNON : mounted ? MOUNTED : corpse ? CORPSE : TEXTURE;
    }
}

package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Vẽ vũ khí công thành (ram, onager, scorpion, bombard) bằng SiegeModel, một texture dùng chung. */
public class SiegeRenderer extends MobRenderer<AoeUnitEntity, SiegeModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/siege.png");

    private static final ResourceLocation MOUNTED = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/mounted_catapult.png");
    private static final ResourceLocation CORPSE = new ResourceLocation(Aoe2Mod.MODID, "textures/entity/corpse_wagon.png");
    private final boolean mounted;
    private final boolean corpse;

    /** Mangonel / Onager (đơn vị Nomad) tạm vẽ bằng model Mounted Catapult; id thực thể giữ nguyên. */
    private static String modelFor(String kind) { return kind.equals("mangonel") || kind.equals("onager") ? "mounted_catapult" : kind; }

    public SiegeRenderer(EntityRendererProvider.Context ctx, String kind) {
        super(ctx, new SiegeModel(ctx.bakeLayer(SiegeModel.layer(modelFor(kind))), modelFor(kind)), shadowFor(modelFor(kind)));
        this.mounted = modelFor(kind).equals("mounted_catapult");
        this.corpse = kind.equals("corpse_wagon");
    }

    private static float shadowFor(String id) { return id.equals("corpse_wagon") ? 1.0F : id.contains("ram") ? 1.1F : id.equals("bombard_cannon") ? 0.9F : id.equals("mounted_catapult") ? 1.3F : 0.85F; }

    @Override
    public ResourceLocation getTextureLocation(AoeUnitEntity entity) {
        return mounted ? MOUNTED : corpse ? CORPSE : TEXTURE;
    }
}

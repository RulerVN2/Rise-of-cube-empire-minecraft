package com.solegendary.reignofnether.unit.modelling.renderers;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.unit.units.villagers.PillagerUnit;
import com.solegendary.reignofnether.unit.units.villagers.VindicatorUnit;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** ROCE (Illager): RoN's Pillager / Vindicator renderers with the old mod's skins (Illager UV). */
@OnlyIn(Dist.CLIENT)
public final class RoceIllagerSkinRenderers {
    private RoceIllagerSkinRenderers() {}

    private static ResourceLocation skin(String n) { return ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/" + n + ".png"); }

    public static class MountedCrossbowman extends PillagerUnitRenderer {
        private static final ResourceLocation SKIN = skin("mounted_crossbowman");
        public MountedCrossbowman(EntityRendererProvider.Context ctx) { super(ctx); }
        @Override public ResourceLocation getTextureLocation(PillagerUnit e) { return SKIN; }
    }

    public static class NordicTroops extends VindicatorUnitRenderer {
        private static final ResourceLocation SKIN = skin("nordic_troops");
        public NordicTroops(EntityRendererProvider.Context ctx) { super(ctx); }
        @Override public ResourceLocation getTextureLocation(VindicatorUnit e) { return SKIN; }
    }

    public static class CamelRider extends VindicatorUnitRenderer {
        private static final ResourceLocation SKIN = skin("camel_rider");
        public CamelRider(EntityRendererProvider.Context ctx) { super(ctx); }
        @Override public ResourceLocation getTextureLocation(VindicatorUnit e) { return SKIN; }
    }
}

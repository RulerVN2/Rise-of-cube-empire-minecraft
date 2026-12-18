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

    /** Camel Rider: one wide entity. A vanilla camel is drawn through a client-only dummy (never added to the world) that copies the unit's heading and
     *  walk cycle, and the Vindicator is drawn raised onto its back. */
    public static class CamelRider extends VindicatorUnitRenderer {
        private static final ResourceLocation SKIN = skin("camel_rider");
        private static final float RIDER_LIFT = 1.45F;   // not seen in game yet: tune
        private static final java.util.Map<net.minecraft.world.entity.Entity, net.minecraft.world.entity.animal.camel.Camel> DUMMIES = new java.util.WeakHashMap<>();
        private final EntityRendererProvider.Context ctx;
        public CamelRider(EntityRendererProvider.Context ctx) { super(ctx); this.ctx = ctx; }
        @Override public ResourceLocation getTextureLocation(VindicatorUnit e) { return SKIN; }

        @Override
        public void render(VindicatorUnit e, float yaw, float pt, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource buf, int light) {
            try { drawCamel(e, yaw, pt, ps, buf, light); } catch (RuntimeException ex) { /* a broken camel must never take the unit's render down */ }
            ps.pushPose();
            ps.translate(0, RIDER_LIFT, 0);
            super.render(e, yaw, pt, ps, buf, light);
            ps.popPose();
        }

        private void drawCamel(VindicatorUnit e, float yaw, float pt, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource buf, int light) {
            var level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null) return;
            var c = DUMMIES.get(e);
            if (c == null || c.level() != level) { c = net.minecraft.world.entity.EntityType.CAMEL.create(level); if (c == null) return; DUMMIES.put(e, c); }
            c.setPos(e.getX(), e.getY(), e.getZ());
            c.setYRot(e.getYRot()); c.yRotO = e.yRotO; c.setXRot(0); c.xRotO = 0;
            c.yBodyRot = e.yBodyRot; c.yBodyRotO = e.yBodyRotO; c.yHeadRot = e.yBodyRot; c.yHeadRotO = e.yBodyRotO;
            if (c.tickCount != e.tickCount) { c.walkAnimation.update(e.walkAnimation.speed(), 0.4F); c.tickCount = e.tickCount; }
            var r = ctx.getEntityRenderDispatcher().getRenderer(c);
            @SuppressWarnings("unchecked") var rr = (net.minecraft.client.renderer.entity.EntityRenderer<net.minecraft.world.entity.Entity>) r;
            rr.render(c, yaw, pt, ps, buf, light);
        }
    }
}

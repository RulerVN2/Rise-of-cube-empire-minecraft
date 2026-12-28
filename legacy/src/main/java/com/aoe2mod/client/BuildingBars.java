package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.network.HitboxSync;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/** Floating health bar over damaged buildings (health < 100%), facing the camera; green / yellow / red by health left. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class BuildingBars {
    private static final double RANGE = 110.0D;
    /** v681 (like RoN): the selected / hovered building always shows its health bar, not only when damaged. */
    public static volatile net.minecraft.core.BlockPos selected;
    /** Any owner's building (enemies too) under the cursor: show its health bar like RoN. */
    public static volatile net.minecraft.core.BlockPos hovered;

    private BuildingBars() {}

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        java.util.List<HitboxSync.Box> list = ClientHitboxes.all();
        if (list.isEmpty()) return;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ps = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        boolean any = false;
        for (HitboxSync.Box b : list) {
            if (b.site()) continue;
            boolean pick = b.core().equals(selected) || b.core().equals(hovered) || b.core().equals(HitboxRenderer.hover);
            if (b.frac() >= 0.999F && !pick) continue;
            Vec3 c = b.box().getCenter();
            if (c.distanceToSqr(cam) > RANGE * RANGE) continue;
            float hp = Math.max(0F, Math.min(1F, b.frac()));
            ps.pushPose();
            ps.translate(c.x - cam.x, b.box().maxY + 1.2D - cam.y, c.z - cam.z);
            ps.mulPose(event.getCamera().rotation());
            ps.scale(2.4F, 2.4F, 2.4F);
            Matrix4f m = ps.last().pose();
            VertexConsumer vc = buffers.getBuffer(RenderType.debugQuads());
            float w = 1.6F, h = 0.16F, e = 0.04F;
            quad(vc, m, -w / 2 - e, h, w / 2 + e, h + e, 0F, 0F, 0F);
            quad(vc, m, -w / 2 - e, -e, w / 2 + e, 0F, 0F, 0F, 0F);
            quad(vc, m, w / 2, 0F, w / 2 + e, h, 0F, 0F, 0F);
            quad(vc, m, -w / 2 - e, 0F, -w / 2, h, 0F, 0F, 0F);
            int rgb = gradient(hp);
            float edge = w / 2 - w * hp;
            if (hp > 0F) quad(vc, m, edge, 0F, w / 2, h, ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F);
            if (hp < 1F) quad(vc, m, -w / 2, 0F, edge, h, 0.29F, 0.08F, 0.08F);
            ps.popPose();
            any = true;
        }
        if (any) buffers.endBatch(RenderType.debugQuads());
    }

    /** Continuous colour like RoN: green when full, yellow at 50%, red when nearly gone. */
    static int gradient(float p) {
        int r = (int) (255 * Math.max(0F, Math.min(1F, 2F - p * 2F))), g = (int) (255 * Math.max(0F, Math.min(1F, p * 2F)));
        return (r << 16) | (g << 8);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float x1, float y1, float r, float g, float bl) {
        vc.vertex(m, x0, y0, 0F).color(r, g, bl, 1F).endVertex();
        vc.vertex(m, x1, y0, 0F).color(r, g, bl, 1F).endVertex();
        vc.vertex(m, x1, y1, 0F).color(r, g, bl, 1F).endVertex();
        vc.vertex(m, x0, y1, 0F).color(r, g, bl, 1F).endVertex();
    }
}

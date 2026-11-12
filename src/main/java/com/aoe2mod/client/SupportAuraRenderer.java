package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Vòng tầm ảnh hưởng quanh đơn vị hỗ trợ của mình (Taiko Drummer, Oriflamme Bearer, Carnyx Player, Smoke Bomber):
 * vẽ trong camera RTS, mờ khi không chọn, sáng khi đang chọn.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class SupportAuraRenderer {
    private static final int SEGMENTS = 64;
    private static final double RANGE = 150.0D;

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || (!RtsCamera.active && !HitboxRenderer.showAll)) return;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ps = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = null;
        float pt = event.getPartialTick();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof AoeUnitEntity u) || !u.isAlive()) continue;
            double radius = u.auraRadius();
            if (radius <= 0.0D || !mc.player.getUUID().equals(u.getOwnerUUID().orElse(null))) continue;
            double cx = Mth_lerp(pt, u.xo, u.getX()), cy = Mth_lerp(pt, u.yo, u.getY()) + 0.12D, cz = Mth_lerp(pt, u.zo, u.getZ());
            if ((cx - cam.x) * (cx - cam.x) + (cz - cam.z) * (cz - cam.z) > RANGE * RANGE) continue;
            float r, g, b;
            switch (u.getUnit().id) {
                case "taiko_drummer" -> { r = 1.0F; g = 0.78F; b = 0.2F; }
                case "oriflamme_bearer" -> { r = 1.0F; g = 0.3F; b = 0.3F; }
                case "carnyx_player" -> { r = 0.3F; g = 1.0F; b = 0.5F; }
                default -> { r = 0.75F; g = 0.75F; b = 0.85F; }
            }
            float a = CommandScreen.isSelected(u.getId()) ? 1.0F : 0.4F;
            if (vc == null) vc = buffers.getBuffer(RenderType.lines());
            PoseStack.Pose pose = ps.last();
            for (int k = 0; k < SEGMENTS; k++) {
                double a0 = 2.0D * Math.PI * k / SEGMENTS, a1 = 2.0D * Math.PI * (k + 1) / SEGMENTS;
                float x0 = (float) (cx + Math.cos(a0) * radius - cam.x), z0 = (float) (cz + Math.sin(a0) * radius - cam.z);
                float x1 = (float) (cx + Math.cos(a1) * radius - cam.x), z1 = (float) (cz + Math.sin(a1) * radius - cam.z);
                float y = (float) (cy - cam.y);
                float nx = x1 - x0, nz = z1 - z0, len = (float) Math.sqrt(nx * nx + nz * nz);
                nx /= len; nz /= len;
                vc.vertex(pose.pose(), x0, y, z0).color(r, g, b, a).normal(pose.normal(), nx, 0.0F, nz).endVertex();
                vc.vertex(pose.pose(), x1, y, z1).color(r, g, b, a).normal(pose.normal(), nx, 0.0F, nz).endVertex();
            }
        }
        if (vc != null) buffers.endBatch(RenderType.lines());
    }

    private static double Mth_lerp(float t, double a, double b) { return a + (b - a) * t; }
}

package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.network.HitboxSync;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/**
 * Building hitbox outlines (areas soldiers can't pass). RTS camera: thin outline on the ground for every building
 * (green = own, red = others, yellow = construction site) and a full 3D box for the selected one; H turns on 3D boxes for all.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class HitboxRenderer {
    /** H key (on the command screen): draw 3D boxes for all buildings, even without the RTS camera. */
    public static boolean showAll;

    /** Own building under the cursor (CommandScreen updates every frame): bright 3D outline to show the click will hit. */
    public static net.minecraft.core.BlockPos hover;

    private static final double RANGE = 150.0D;

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || (!RtsCamera.active && !showAll)) return;
        java.util.List<HitboxSync.Box> list = ClientHitboxes.all();
        if (list.isEmpty()) return;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ps = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(RenderType.lines());
        UUID me = mc.player.getUUID();
        for (HitboxSync.Box b : list) {
            AABB bb = b.box();
            if (bb.getCenter().distanceToSqr(cam) > RANGE * RANGE) continue;
            boolean mine = me.equals(b.owner());
            boolean sel = ClientBuilding.pos != null && ClientBuilding.pos.equals(b.core());
            boolean hov = hover != null && hover.equals(b.core());
            float r, g, bl;
            if (b.site()) { r = 1.0F; g = 0.85F; bl = 0.2F; }
            else if (mine) { r = 0.3F; g = 1.0F; bl = 0.3F; }
            else if (b.owner() == null) { r = 0.85F; g = 0.85F; bl = 0.85F; }
            else { r = 1.0F; g = 0.3F; bl = 0.3F; }
            AABB ground = new AABB(bb.minX, bb.minY + 0.02D, bb.minZ, bb.maxX, bb.minY + 0.05D, bb.maxZ);
            LevelRenderer.renderLineBox(ps, vc, ground.move(-cam.x, -cam.y, -cam.z), r, g, bl, sel ? 1.0F : 0.6F);
            if (b.site()) {                                          // construction floor: grid lines like a house foundation, easy to see and click (like RoN)
                for (double x = bb.minX + 1.0D; x < bb.maxX - 0.01D; x += 1.0D) {
                    LevelRenderer.renderLineBox(ps, vc, new AABB(x, bb.minY + 0.03D, bb.minZ, x, bb.minY + 0.03D, bb.maxZ).move(-cam.x, -cam.y, -cam.z), r, g, bl, 0.45F);
                }
                for (double z = bb.minZ + 1.0D; z < bb.maxZ - 0.01D; z += 1.0D) {
                    LevelRenderer.renderLineBox(ps, vc, new AABB(bb.minX, bb.minY + 0.03D, z, bb.maxX, bb.minY + 0.03D, z).move(-cam.x, -cam.y, -cam.z), r, g, bl, 0.45F);
                }
            }
            if (sel || showAll || hov) LevelRenderer.renderLineBox(ps, vc, bb.move(-cam.x, -cam.y, -cam.z), hov && !sel ? 1.0F : r, hov && !sel ? 1.0F : g, hov && !sel ? 1.0F : bl, sel || hov ? 1.0F : 0.55F);
        }
        buffers.endBatch(RenderType.lines());
    }
}

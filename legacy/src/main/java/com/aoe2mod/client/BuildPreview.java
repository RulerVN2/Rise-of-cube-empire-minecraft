package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.Building;
import com.aoe2mod.building.BuildingPlacement;
import com.aoe2mod.item.BuildingItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Building footprint preview while holding a blueprint: green = placeable, red = blocked; the yellow cell is the front. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class BuildPreview {
    /** v815: footprint of the ghost being placed this frame (for RangeCircles). */
    public static AABB ghostBox;
    public static Building ghostBuilding;
    public static long ghostStamp;

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null) return;
        if (RtsPlacement.farm && RtsPlacement.origin != null) {                    // 5x5 farm ghost
            Vec3 camF = event.getCamera().getPosition();
            MultiBufferSource.BufferSource bf = mc.renderBuffers().bufferSource();
            VertexConsumer vcf = bf.getBuffer(RenderType.lines());
            float fr = RtsPlacement.ok ? 0.2F : 1.0F, fg = RtsPlacement.ok ? 1.0F : 0.2F;
            int cx = RtsPlacement.origin.getX(), cz = RtsPlacement.origin.getZ(), fy = RtsPlacement.farmY;
            int hf = com.aoe2mod.economy.FarmPlots.HALF;
            LevelRenderer.renderLineBox(event.getPoseStack(), vcf, new AABB(cx - hf, fy - 1, cz - hf, cx + hf + 1, fy, cz + hf + 1).move(-camF.x, -camF.y, -camF.z), fr, fg, 0.2F, 1.0F);
            for (int dx = -hf; dx <= hf; dx++) {
                for (int dz = -hf; dz <= hf; dz++) {
                    AABB cell = new AABB(cx + dx, fy, cz + dz, cx + dx + 1, fy + 0.02, cz + dz + 1);
                    LevelRenderer.renderLineBox(event.getPoseStack(), vcf, cell.move(-camF.x, -camF.y, -camF.z), dx == 0 && dz == 0 ? 0.3F : fr, dx == 0 && dz == 0 ? 0.5F : fg, dx == 0 && dz == 0 ? 1.0F : 0.2F, 0.8F);
                }
            }
            bf.endBatch(RenderType.lines());
            return;
        }
        if (RtsPlacement.building != null && RtsPlacement.building.isWall() && !RtsPlacement.wall.isEmpty()) {   // wall row
            Vec3 camW = event.getCamera().getPosition();
            MultiBufferSource.BufferSource bw = mc.renderBuffers().bufferSource();
            VertexConsumer vw = bw.getBuffer(RenderType.lines());
            for (int i = 0; i < RtsPlacement.wall.size(); i++) {
                boolean ok = RtsPlacement.wallOk.get(i);
                AABB seg = BuildingPlacement.footprint(RtsPlacement.wall.get(i), RtsPlacement.building, Rotation.NONE);
                LevelRenderer.renderLineBox(event.getPoseStack(), vw, seg.move(-camW.x, -camW.y, -camW.z), ok ? 0.2F : 1.0F, ok ? 1.0F : 0.2F, 0.2F, 1.0F);
            }
            bw.endBatch(RenderType.lines());
            return;
        }
        Building b;
        BlockPos origin;
        Rotation rot;
        boolean ok;
        if (RtsPlacement.building != null && RtsPlacement.origin != null) {       // RTS camera: position by mouse cursor
            b = RtsPlacement.building;
            origin = RtsPlacement.origin;
            rot = Rotation.values()[RtsPlacement.rot];
            ok = RtsPlacement.ok;
        } else {
            b = held(player.getMainHandItem());
            if (b == null) b = held(player.getOffhandItem());
            if (b == null) return;
            if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
            BlockPos clicked = hit.getBlockPos();
            boolean faceOk = hit.getDirection() == Direction.UP || level.getBlockState(clicked).canBeReplaced();
            origin = BuildingItem.originFor(level, clicked, b, com.aoe2mod.building.BuildingTemplate.variantOfCiv(com.aoe2mod.civ.Civ.byId(com.aoe2mod.tech.ClientTech.civ)));
            rot = BuildingPlacement.rotationFor(player.getDirection());
            ok = faceOk && BuildingPlacement.check(level, origin, b, com.aoe2mod.building.BuildingTemplate.variantOfCiv(com.aoe2mod.civ.Civ.byId(com.aoe2mod.tech.ClientTech.civ)), rot) == null;
        }

        Vec3 cam = event.getCamera().getPosition();
        PoseStack ps = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        final String fv = com.aoe2mod.building.BuildingTemplate.variantOfCiv(com.aoe2mod.civ.Civ.byId(com.aoe2mod.tech.ClientTech.civ));
        AABB frame = BuildingPlacement.footprint(origin, b, fv, rot);
        ghostBox = frame; ghostBuilding = b; ghostStamp = System.currentTimeMillis();      // v815: range circle of the building being placed
        float r = ok ? 0.2F : 1.0F, g = ok ? 1.0F : 0.2F;

        // v886 (RoN drawBuilding): the real blocks as a ghost, tinted green / red by validity, then a flat outline + translucent plate under it
        com.aoe2mod.building.BuildingTemplate t = com.aoe2mod.building.BuildingTemplate.getClient(b, fv);
        float tr = ok ? 0.55F : 1.0F, tg = ok ? 1.0F : 0.35F, tb = ok ? 0.55F : 0.35F;
        VertexConsumer bv = buffers.getBuffer(RenderType.entityTranslucentCull(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS));
        var dispatcher = mc.getBlockRenderer();
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (com.aoe2mod.building.BuildingTemplate.Entry e : t.entries) {
            if (e.x() == b.w(fv) / 2 && e.y() == 0 && e.z() == b.d(fv) / 2) continue;                  // core cell
            BlockPos bp = BuildingPlacement.worldPos(origin, b, fv, e.x(), e.y(), e.z(), rot);
            minX = Math.min(minX, bp.getX()); maxX = Math.max(maxX, bp.getX());
            minZ = Math.min(minZ, bp.getZ()); maxZ = Math.max(maxZ, bp.getZ());
            minY = Math.min(minY, bp.getY());
            net.minecraft.world.level.block.state.BlockState st = e.state().rotate(rot);
            if (st.getRenderShape() != net.minecraft.world.level.block.RenderShape.MODEL) continue;      // signs, banners etc. are block entities
            ps.pushPose();
            ps.translate(bp.getX() - cam.x, bp.getY() - cam.y, bp.getZ() - cam.z);
            dispatcher.getModelRenderer().renderModel(ps.last(), bv, st, dispatcher.getBlockModel(st), tr, tg, tb,
                    net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
            ps.popPose();
        }
        buffers.endBatch(RenderType.entityTranslucentCull(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS));
        VertexConsumer vc = buffers.getBuffer(RenderType.lines());
        double fx0, fx1, fz0, fz1, fy;
        if (minX == Integer.MAX_VALUE) { fx0 = frame.minX; fx1 = frame.maxX; fz0 = frame.minZ; fz1 = frame.maxZ; fy = frame.minY + 0.05D; }          // no template: frame footprint
        else { fx0 = minX; fx1 = maxX + 1; fz0 = minZ; fz1 = maxZ + 1; fy = minY + 0.05D; }
        AABB plate = new AABB(fx0, fy, fz0, fx1, fy, fz1).move(-cam.x, -cam.y, -cam.z);
        LevelRenderer.renderLineBox(ps, vc, plate, r, g, 0.2F, 0.9F);
        buffers.endBatch(RenderType.lines());
        VertexConsumer fill = buffers.getBuffer(RenderType.debugFilledBox());
        LevelRenderer.addChainedFilledBoxVertices(ps, fill, plate.minX, plate.minY, plate.minZ, plate.maxX, plate.maxY + 0.01D, plate.maxZ, r, g, 0.2F, 0.35F);
        buffers.endBatch(RenderType.debugFilledBox());
        vc = buffers.getBuffer(RenderType.lines());
        BlockPos fp = BuildingPlacement.worldPos(origin, b, fv, b.w(fv) / 2, 0, 0, rot);               // yellow = front cell (R rotates)
        LevelRenderer.renderLineBox(ps, vc, new AABB(fp.getX(), fy, fp.getZ(), fp.getX() + 1, fy + 0.02D, fp.getZ() + 1).move(-cam.x, -cam.y, -cam.z), 1.0F, 0.9F, 0.1F, 1.0F);
        buffers.endBatch(RenderType.lines());
    }

    private static Building held(ItemStack stack) {
        return stack.getItem() instanceof BuildingItem bi ? bi.building : null;
    }
}

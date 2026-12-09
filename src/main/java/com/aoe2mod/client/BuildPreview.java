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

/** Khung xem trước nền công trình khi cầm bản vẽ: xanh = đặt được, đỏ = bị vướng; ô vàng là mặt trước. */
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
        if (RtsPlacement.farm && RtsPlacement.origin != null) {                    // ghost ruộng 5x5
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
        if (RtsPlacement.building != null && RtsPlacement.building.isWall() && !RtsPlacement.wall.isEmpty()) {   // dãy tường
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
        if (RtsPlacement.building != null && RtsPlacement.origin != null) {       // camera RTS: vị trí theo con trỏ chuột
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
        VertexConsumer vc = buffers.getBuffer(RenderType.lines());
        float r = ok ? 0.2F : 1.0F;
        float g = ok ? 1.0F : 0.2F;
        final String fv = com.aoe2mod.building.BuildingTemplate.variantOfCiv(com.aoe2mod.civ.Civ.byId(com.aoe2mod.tech.ClientTech.civ));
        AABB box = BuildingPlacement.footprint(origin, b, fv, rot);
        ghostBox = box; ghostBuilding = b; ghostStamp = System.currentTimeMillis();      // v815: range circle of the building being placed
        LevelRenderer.renderLineBox(ps, vc, box.move(-cam.x, -cam.y, -cam.z), r, g, 0.2F, 1.0F);
        for (int lx = 0; lx < b.w(fv); lx++) {                    // lưới ô nền
            for (int lz = 0; lz < b.d(fv); lz++) {
                BlockPos p = BuildingPlacement.worldPos(origin, b, fv, lx, 0, lz, rot);
                AABB cell = new AABB(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 0.02, p.getZ() + 1);
                boolean front = lz == 0 && lx == b.w(fv) / 2;
                LevelRenderer.renderLineBox(ps, vc, cell.move(-cam.x, -cam.y, -cam.z),
                        front ? 1.0F : r, front ? 0.9F : g, front ? 0.1F : 0.2F, 0.8F);
            }
        }
        buffers.endBatch(RenderType.lines());
    }

    private static Building held(ItemStack stack) {
        return stack.getItem() instanceof BuildingItem bi ? bi.building : null;
    }
}

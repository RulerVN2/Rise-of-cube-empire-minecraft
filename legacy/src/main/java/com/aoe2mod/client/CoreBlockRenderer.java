package com.aoe2mod.client;

import com.aoe2mod.block.OwnedBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/**
 * v808: the building core is no longer a differently coloured box: it is drawn like the template block at that cell
 * (usually the floor), so buildings look seamless. Without a known template block (core placed alone) draw the core model as before.
 */
public class CoreBlockRenderer implements BlockEntityRenderer<OwnedBlockEntity> {
    public CoreBlockRenderer(BlockEntityRendererProvider.Context ctx) {}

    /**
     * v854: vanilla only draws a block entity within 64 blocks of the camera. The RTS camera floats 64-150 blocks away (camDist=64 in ortho view),
     * so the disguised core sat right on that limit and blinked in and out (showing the invisible block = a hole) as the camera moved.
     * Draw it from any RTS distance.
     */
    @Override
    public int getViewDistance() { return 512; }

    @Override
    public void render(OwnedBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var dispatcher = Minecraft.getInstance().getBlockRenderer();
        BlockState mimic = be.getMimic();
        if (be.getLevel() != null)                                  // v836: the core is a full block, so the light INSIDE it is 0 and the mimic was drawn black: use the brightest neighbour (block and sky light separately)
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
                int n = net.minecraft.client.renderer.LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(d));
                light = Math.max(light & 0xFFFF, n & 0xFFFF) | Math.max(light >>> 16, n >>> 16) << 16;
            }
        if (mimic != null && !mimic.isAir()) {
            dispatcher.renderSingleBlock(mimic, pose, buffers, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
            return;
        }
        BlockState self = be.getBlockState();                     // fallback: the original core model (renderSingleBlock skips INVISIBLE blocks so draw the model directly)
        var model = dispatcher.getBlockModel(self);
        dispatcher.getModelRenderer().renderModel(pose.last(), buffers.getBuffer(net.minecraft.client.renderer.RenderType.cutout()), self, model,
                1F, 1F, 1F, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
    }
}

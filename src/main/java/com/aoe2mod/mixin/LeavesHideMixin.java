package com.aoe2mod.mixin;

import com.aoe2mod.client.RtsCamera;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ẩn lá cây khi bật tuỳ chọn ẩn lá của camera RTS (như RoN): lá không còn được dựng vào mảnh chunk. Chỉ ảnh hưởng hiển thị, không đổi va chạm. */
@Mixin(BlockBehaviour.class)
public class LeavesHideMixin {
    @Inject(method = {"getRenderShape", "m_7514_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void aoe2$hideLeaves(BlockState state, CallbackInfoReturnable<RenderShape> cir) {
        if (RtsCamera.leavesHidden() && state.getBlock() instanceof LeavesBlock) cir.setReturnValue(RenderShape.INVISIBLE);
    }
}

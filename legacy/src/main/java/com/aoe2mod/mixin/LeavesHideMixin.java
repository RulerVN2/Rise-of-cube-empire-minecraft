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

/** Hide leaves when the RTS camera's hide leaves option is on (like RoN): leaves aren't built into chunk meshes. Display only, collision unchanged. */
@Mixin(BlockBehaviour.class)
public class LeavesHideMixin {
    @Inject(method = "getRenderShape", at = @At("HEAD"), cancellable = true)
    private void aoe2$hideLeaves(BlockState state, CallbackInfoReturnable<RenderShape> cir) {
        if (RtsCamera.leavesHidden() && state.getBlock() instanceof LeavesBlock) cir.setReturnValue(RenderShape.INVISIBLE);
    }
}

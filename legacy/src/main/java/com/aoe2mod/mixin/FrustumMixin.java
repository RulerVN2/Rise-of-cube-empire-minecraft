package com.aoe2mod.mixin;

import com.aoe2mod.client.RtsCamera;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Like RoN (FrustumMixin): with orthographic projection don't offset the culling frustum to "enclose the block around the camera" (pointless and costly). */
@Mixin(Frustum.class)
public class FrustumMixin {
    @Inject(method = "offsetToFullyIncludeCameraCube", at = @At("HEAD"), cancellable = true)
    private void aoe2$noOffset(int size, CallbackInfoReturnable<Frustum> cir) {
        if (RtsCamera.orthoWorking()) cir.setReturnValue((Frustum) (Object) this);
    }
}

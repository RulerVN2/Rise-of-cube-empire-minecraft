package com.aoe2mod.mixin;

import com.aoe2mod.client.RtsCamera;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Như RoN (FrustumMixin): với chiếu trực giao không dời khối cắt để "bao trọn khối quanh camera" (vô nghĩa và tốn công). */
@Mixin(Frustum.class)
public class FrustumMixin {
    @Inject(method = {"offsetToFullyIncludeCameraCube", "m_194441_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void aoe2$noOffset(int size, CallbackInfoReturnable<Frustum> cir) {
        if (RtsCamera.orthoWorking()) cir.setReturnValue((Frustum) (Object) this);
    }
}

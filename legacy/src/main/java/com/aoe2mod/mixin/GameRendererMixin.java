package com.aoe2mod.mixin;

import com.aoe2mod.client.RtsCamera;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Like Reign of Nether (OrthoViewMixin): in the RTS camera replace the perspective projection matrix with an orthographic one.
 * Method names listed in both Mojang (dev) and SRG (release) form since no refmap is used.
 * This mixin is optional: if it can't apply, RtsCamera falls back to a near-orthographic perspective.
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getProjectionMatrix", at = @At("HEAD"), cancellable = true)
    private void aoe2$ortho(double fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (RtsCamera.orthoWanted()) {
            cir.setReturnValue(RtsCamera.orthoMatrix());
            RtsCamera.markOrtho();
        }
    }
}

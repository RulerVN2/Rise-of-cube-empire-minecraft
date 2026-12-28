package com.aoe2mod.mixin;

import com.aoe2mod.client.ClientMatch;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.aoe2mod.client.RtsCamera;
import net.minecraft.core.BlockPos;

/** Turn off the map border effect (striped wall) when the lobby setting or client option asks. If the method name doesn't match, the Mixin is skipped (defaultRequire 0). */
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Inject(method = "renderWorldBorder", at = @At("HEAD"), cancellable = true)
    private void aoe2$noBorder(Camera camera, CallbackInfo ci) {
        if (!ClientMatch.borderEffectOn()) ci.cancel();
    }

    /**
     * v324: vanilla only draws entities when their chunk section is compiled. In the RTS camera (leaves falling, chopping, building keep changing sections)
     * this made soldiers / villagers flicker. The ortho camera always treats it as compiled (without ground, just ground missing for an instant).
     */
    @Inject(method = "isChunkCompiled", at = @At("RETURN"), cancellable = true)
    private void aoe2$entityChunkAlways(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && RtsCamera.orthoWorking()) {
            RtsCamera.diagUncompiled++;
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}

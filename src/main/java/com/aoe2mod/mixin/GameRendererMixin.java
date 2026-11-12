package com.aoe2mod.mixin;

import com.aoe2mod.client.RtsCamera;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Như Reign of Nether (OrthoViewMixin): trong camera RTS thay ma trận chiếu phối cảnh bằng ma trận trực giao.
 * Tên phương thức ghi cả tên Mojang (môi trường dev) và tên SRG (bản chạy thật) vì không dùng refmap.
 * Mixin này không bắt buộc: nếu không áp dụng được, RtsCamera tự dùng lại phép chiếu phối cảnh gần trực giao.
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = {"getProjectionMatrix", "m_253088_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void aoe2$ortho(double fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (RtsCamera.orthoWanted()) {
            cir.setReturnValue(RtsCamera.orthoMatrix());
            RtsCamera.markOrtho();
        }
    }
}

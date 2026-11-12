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

/** Tắt hiệu ứng biên giới map (bức tường sọc) khi cài đặt phòng chờ hoặc tùy chọn client yêu cầu. Nếu tên phương thức không khớp thì Mixin bỏ qua (defaultRequire 0). */
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Inject(method = "renderWorldBorder", at = @At("HEAD"), cancellable = true, remap = false)
    private void aoe2$noBorder(Camera camera, CallbackInfo ci) {
        if (!ClientMatch.borderEffectOn()) ci.cancel();
    }

    /**
     * v324: vanilla chỉ vẽ thực thể khi mảnh chunk chứa nó đã biên dịch. Trong camera RTS (lá rụng, chặt cây, xây nhà liên tục đổi mảnh)
     * điều này làm lính / dân chớp tắt. Ở camera trực giao luôn coi như đã biên dịch (không có nền thì chỉ thiếu mặt đất trong tích tắc).
     */
    @Inject(method = {"isChunkCompiled", "m_194358_"}, at = @At("RETURN"), cancellable = true, remap = false)
    private void aoe2$entityChunkAlways(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && RtsCamera.orthoWorking()) {
            RtsCamera.diagUncompiled++;
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}

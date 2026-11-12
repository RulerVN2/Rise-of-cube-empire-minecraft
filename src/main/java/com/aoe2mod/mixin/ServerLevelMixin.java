package com.aoe2mod.mixin;

import com.aoe2mod.play.PlayStyle;
import com.aoe2mod.play.PlayStyleData;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * v450: camera RTS: thân người chơi đứng yên còn camera bay khắp bản đồ, nhưng vanilla chỉ gửi hạt (particle) cho người chơi trong 32 block
 * quanh THÂN và client bỏ hạt cách CAMERA hơn 32 block. Hệ quả: mọi hiệu ứng hạt (đòn cận chiến, khói, tia lửa...) ở chỗ camera đang nhìn đều mất.
 * Ở chế độ RTS ép cờ longDistance (tầm 512 block, client bỏ qua giới hạn 32 block). Nếu tên phương thức không khớp thì Mixin bỏ qua (defaultRequire 0).
 */
@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    @ModifyVariable(method = "sendParticles(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/particles/ParticleOptions;ZDDDIDDDD)Z",
            at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false)
    private boolean aoe2$rtsLongParticles(boolean longDistance) {
        return longDistance || PlayStyleData.current((ServerLevel) (Object) this) == PlayStyle.RTS;
    }
}

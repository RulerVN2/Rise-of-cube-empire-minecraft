package com.aoe2mod.mixin;

import com.aoe2mod.play.PlayStyle;
import com.aoe2mod.play.PlayStyleData;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * v450: RTS camera: the player body stays while the camera flies over the map, but vanilla only sends particles to players within 32 blocks
 * of the BODY and the client drops particles more than 32 from the CAMERA. So every particle effect (melee, smoke, sparks...) where the camera looks was lost.
 * In RTS mode force the longDistance flag (512-block range, client skips the 32 limit). If the method name doesn't match, the Mixin is skipped (defaultRequire 0).
 */
@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    @ModifyVariable(method = "sendParticles(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/particles/ParticleOptions;ZDDDIDDDD)Z",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean aoe2$rtsLongParticles(boolean longDistance) {
        return longDistance || PlayStyleData.current((ServerLevel) (Object) this) == PlayStyle.RTS;
    }
}

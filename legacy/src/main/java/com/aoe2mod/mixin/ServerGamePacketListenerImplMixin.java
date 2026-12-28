package com.aoe2mod.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * v902 (like RoN ServerGamePacketListenerImplMixin): in multiplayer the server treats every player as the single player world owner in two movement checks
 * ("moved too quickly" / "vehicle moved too quickly"), so players flying fast or moved by the RTS camera or minimap aren't rubber-banded.
 * If the method name doesn't match, the Mixin is skipped (defaultRequire 0).
 */
@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
    @Redirect(method = "handleMoveVehicle(Lnet/minecraft/network/protocol/game/ServerboundMoveVehiclePacket;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;isSingleplayerOwner()Z"))
    private boolean aoe2$vehicleOwner(ServerGamePacketListenerImpl self) {
        return true;
    }

    @Redirect(method = "handleMovePlayer(Lnet/minecraft/network/protocol/game/ServerboundMovePlayerPacket;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;isSingleplayerOwner()Z"))
    private boolean aoe2$playerOwner(ServerGamePacketListenerImpl self) {
        return true;
    }
}

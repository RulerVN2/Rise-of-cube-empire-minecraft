package com.aoe2mod.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * v902 (như RoN ServerGamePacketListenerImplMixin): khi chơi nhiều người, server coi mọi người chơi như chủ thế giới chơi đơn ở hai chỗ kiểm tra
 * di chuyển ("moved too quickly" / "vehicle moved too quickly"), để người chơi bay nhanh, bị dời bằng camera RTS hay minimap không bị kéo ngược.
 * Nếu tên phương thức không khớp thì Mixin bỏ qua (defaultRequire 0).
 */
@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
    @Redirect(method = "handleMoveVehicle(Lnet/minecraft/network/protocol/game/ServerboundMoveVehiclePacket;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;isSingleplayerOwner()Z", remap = false), remap = false)
    private boolean aoe2$vehicleOwner(ServerGamePacketListenerImpl self) {
        return true;
    }

    @Redirect(method = "handleMovePlayer(Lnet/minecraft/network/protocol/game/ServerboundMovePlayerPacket;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;isSingleplayerOwner()Z", remap = false), remap = false)
    private boolean aoe2$playerOwner(ServerGamePacketListenerImpl self) {
        return true;
    }
}

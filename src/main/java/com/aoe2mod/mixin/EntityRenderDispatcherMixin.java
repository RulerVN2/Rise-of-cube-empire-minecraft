package com.aoe2mod.mixin;

import com.aoe2mod.client.RtsCamera;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * v304: camera RTS trực giao: không cắt thực thể theo khối nhìn (frustum) trong vùng quanh điểm nhìn.
 * Ngựa của kỵ binh, thú và mọi thực thể khác cũng không bị "chớp" ở rìa màn hình. Nếu tên phương thức không khớp thì Mixin bỏ qua (defaultRequire 0).
 */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = {"shouldRender", "m_114397_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void aoe2$noFrustumCull(Entity e, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (!RtsCamera.orthoWorking()) return;
        double dx = e.getX() - RtsCamera.focusX(), dz = e.getZ() - RtsCamera.focusZ(), r = RtsCamera.orthoHalfH() * 3.0D + 40.0D;
        if (dx * dx + dz * dz < r * r) {
            // v339: bỏ luôn kiểm tra khoảng cách tới camera. Camera trực giao đặt cách điểm nhìn 64 block nên lính nằm dưới / sau điểm nhìn vài block
            // (nhất là khi click minimap sang vùng địa hình cao thấp khác) bị vanilla cắt theo khoảng cách (tầm vẽ ~ 64 x cỡ hitbox) và nhấp nháy.
            if (!e.shouldRender(x, y, z)) RtsCamera.diagDistCulled++;   // đếm số lần cứu được (log: distCulled)
            cir.setReturnValue(true);
        }
    }
}

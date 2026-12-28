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
 * v304: orthographic RTS camera: don't frustum cull entities around the view point.
 * Cavalry horses, animals and all other entities no longer "flash" at screen edges. If the method name doesn't match, the Mixin is skipped (defaultRequire 0).
 */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void aoe2$noFrustumCull(Entity e, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (!RtsCamera.orthoWorking()) return;
        double dx = e.getX() - RtsCamera.focusX(), dz = e.getZ() - RtsCamera.focusZ(), r = RtsCamera.orthoHalfH() * 3.0D + 40.0D;
        if (dx * dx + dz * dz < r * r) {
            // v339: also drop the distance-to-camera check. The ortho camera sits 64 blocks from the view point so units a few blocks below / behind it
            // (especially after minimap clicks to terrain of different heights) were distance culled by vanilla (range ~ 64 x hitbox size) and flickered.
            if (!e.shouldRender(x, y, z)) RtsCamera.diagDistCulled++;   // count rescues (log: distCulled)
            cir.setReturnValue(true);
        }
    }
}

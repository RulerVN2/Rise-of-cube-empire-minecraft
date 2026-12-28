package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Projection maths for command mode: from a screen point to a world ray, and from a world position to a screen point.
 * Minecraft camera system: +z = forward, +x = LEFT, +y = up (see Camera.getLookVector/getLeftVector).
 */
public final class CommandView {
    private static double lastFov = 70.0D;

    private CommandView() {}

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class Events {
        /** Records the actual FOV used for drawing (including sprint / potion effects). */
        @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
        public static void onFov(ViewportEvent.ComputeFov event) {
            lastFov = event.getFOV();
        }
    }

    public static double observedFov() { return lastFov; }

    /** RTS camera: use exactly the FOV RtsCamera asks for (independent of event order); outside RTS: the recorded FOV. */
    private static double tanHalf() { return Math.tan(Math.toRadians(RtsCamera.active ? RtsCamera.fov() : lastFov) / 2.0D); }

    private static double aspect() {
        var w = Minecraft.getInstance().getWindow();
        return (double) w.getWidth() / Math.max(1, w.getHeight());
    }

    /** Real camera position (perspective projection: every ray starts here). */
    public static Vec3 origin() { return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(); }

    /**
     * Start of the ray through (mx, my). Perspective: camera position. Orthographic (mixin active): rays are parallel so the start
     * shifts with the cursor on the screen plane.
     */
    public static Vec3 origin(double mx, double my) {
        Vec3 cam = origin();
        if (!RtsCamera.orthoWorking()) return cam;
        var w = Minecraft.getInstance().getWindow();
        double nx = mx / w.getGuiScaledWidth() * 2.0D - 1.0D;
        double ny = 1.0D - my / w.getGuiScaledHeight() * 2.0D;
        Vector3f d = new Vector3f((float) (-nx * RtsCamera.orthoHalfH() * aspect()), (float) (ny * RtsCamera.orthoHalfH()), 0.0F);
        new Quaternionf(Minecraft.getInstance().gameRenderer.getMainCamera().rotation()).transform(d);
        return cam.add(d.x, d.y, d.z);
    }

    /** Start of the ray to world point `target` (occlusion check): orthographic backs off along the view direction. */
    public static Vec3 originFor(Vec3 target) {
        if (!RtsCamera.orthoWorking()) return origin();
        Vec3 f = ray(0.0D, 0.0D);
        return target.subtract(f.scale(RtsCamera.orthoDist()));
    }

    /** Normalised ray direction through (mx, my) in GUI coordinates. */
    public static Vec3 ray(double mx, double my) {
        var w = Minecraft.getInstance().getWindow();
        double nx = mx / w.getGuiScaledWidth() * 2.0D - 1.0D;
        double ny = 1.0D - my / w.getGuiScaledHeight() * 2.0D;
        Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vector3f d = RtsCamera.orthoWorking() ? new Vector3f(0.0F, 0.0F, 1.0F)                         // orthographic: all rays share the view direction
                : new Vector3f((float) (-nx * tanHalf() * aspect()), (float) (ny * tanHalf()), 1.0F);
        new Quaternionf(cam.rotation()).transform(d);
        return new Vec3(d.x, d.y, d.z).normalize();
    }

    /** Project a world point to GUI coordinates {x, y}; null if behind the camera. */
    public static double[] project(Vec3 p) {
        Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 o = cam.getPosition();
        Vector3f v = new Vector3f((float) (p.x - o.x), (float) (p.y - o.y), (float) (p.z - o.z));
        new Quaternionf(cam.rotation()).conjugate().transform(v);
        double nx, ny;
        if (RtsCamera.orthoWorking()) {
            nx = -v.x / (RtsCamera.orthoHalfH() * aspect());
            ny = v.y / RtsCamera.orthoHalfH();
        } else {
            if (v.z < 0.05F) return null;
            nx = -v.x / (v.z * tanHalf() * aspect());
            ny = v.y / (v.z * tanHalf());
        }
        var w = Minecraft.getInstance().getWindow();
        return new double[]{(nx + 1.0D) / 2.0D * w.getGuiScaledWidth(), (1.0D - ny) / 2.0D * w.getGuiScaledHeight()};
    }
}

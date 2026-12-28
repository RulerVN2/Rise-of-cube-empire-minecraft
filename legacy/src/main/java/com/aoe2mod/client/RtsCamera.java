package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.network.ModNetwork;
import com.aoe2mod.play.PlayStyle;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * Reign of Nether style RTS camera: looks down at an angle from high onto a "look point" on the ground, detached from the player.
 *
 * Controls (like RoN):
 *  - WASD / arrows, or mouse at the screen edge: drag the camera (W = up the screen, A = left...).
 *  - Mouse wheel: zoom (scroll up = closer). Alt + scroll zooms too.
 *  - Alt + hold left and drag: drag the map. Alt + right drag sideways (or hold middle): rotate the camera.
 *  - Q / E: smooth rotate. Alt + left/right arrow: rotate exactly 90 degrees.
 *
 * Minecraft's real camera is attached to a dummy entity (an ArmorStand not added to the world), the player stands still.
 * The camera's whole position/angle is recomputed from (look point, yaw, distance) at the start of each frame so no drift/jitter.
 * When the look point goes far from the player ask the server to move the player along so chunks around the camera stay loaded.
 */
public final class RtsCamera {
    public static boolean active;
    /** Chat opened from the command screen: closing chat reopens CommandScreen instead of leaving the RTS camera. */
    public static boolean returnAfterChat;

    /**
     * Like RoN (read from the Reign of Nether 1.5.1 mod): ORTHOGRAPHIC projection, 45 degree pitch, default yaw 135, "zoom" = height of the visible area (blocks),
     * default 30, min 10, max 90, 1 per wheel notch. Vanilla has no orthographic projection without a mixin, so here the camera is put very far
     * (CAM_DIST) with a small vertical FOV exactly matching the visible height => nearly parallel (no more "far small near big" of the old FOV 24).
     */
    private static final float PITCH = 45.0F;
    private static final double MIN_VIEW = 10.0D, MAX_VIEW = 90.0D, DEFAULT_VIEW = 30.0D, ZOOM_STEP = 1.0D;
    private static final double CAM_DIST = 150.0D;    // farther is closer to orthographic but the z-buffer (vanilla near plane 0.05) starts flickering thin layers; 150 ~ 0.027 block depth error
    /** Camera drag speed (blocks/s) = SCROLL_BASE + SCROLL_PER_VIEW * zoom; change these two for faster / slower. */
    private static final double SCROLL_BASE = 7.0D, SCROLL_PER_VIEW = 0.56D;
    private static boolean entered;                    // first entry: yaw 135 degrees like RoN

    private static ArmorStand dummy;
    private static double fx, fy, fz;
    private static float yaw, targetYaw;
    private static double view = DEFAULT_VIEW;          // visible area height (blocks), smoothed
    private static double targetView = DEFAULT_VIEW;
    private static double vx, vz;                    // camera drag velocity (smooth)
    private static double dragX, dragZ;              // map drag (Alt + left mouse) waiting to apply next frame
    private static long lastNanos, lastHitchLog, missingSince, lastMissingLog;
    /** v349: no terrain at the look point (chunk not arrived / empty): CommandScreen shows "Loading terrain" and tick() resends the chunk load request. */
    public static boolean terrainLoading;
    private static double fyV;
    private static int cooldown;
    private static boolean autoDone;
    /** Player left the RTS camera themself (G): don't auto re-enter until the next match. */
    public static boolean userExited;
    private static int stuckTicks, diagTicks;
    private static CameraType savedType;
    private static net.minecraft.client.CloudStatus savedClouds;
    private static String lastScreen = "-";
    private static double savedViewScale = -1.0D;
    /** Vanilla entity visibility range = average collision box size * 64 * factor: an arrow (0.5) only 32 blocks, soldiers (~1) ~67 blocks, while the RTS camera is 50-150 blocks away => raise the factor (max 5 like the Entity Distance option). */
    private static void boostEntityDistance() {
        if (savedViewScale < 0) savedViewScale = net.minecraft.world.entity.Entity.getViewScale();
        if (net.minecraft.world.entity.Entity.getViewScale() < 5.0D) net.minecraft.world.entity.Entity.setViewScale(5.0D);
    }
    private static void restoreEntityDistance() {
        if (savedViewScale >= 0) net.minecraft.world.entity.Entity.setViewScale(savedViewScale);
        savedViewScale = -1.0D;
    }

    private RtsCamera() {}

    // ------------------------------------------------------------------ enter / leave
    public static void enter() {
        Minecraft mc = Minecraft.getInstance();
        if (active || mc.level == null || mc.player == null) return;
        dummy = new ArmorStand(EntityType.ARMOR_STAND, mc.level);
        dummy.setInvisible(true);
        fx = mc.player.getX();
        fy = mc.player.getY(); fyV = 0.0D;
        fz = mc.player.getZ();
        yaw = targetYaw = entered ? Math.round((Mth.wrapDegrees(mc.player.getYRot()) - 45.0F) / 90.0F) * 90.0F + 45.0F : 135.0F;   // first 135 degrees like RoN, then keep the diagonal angle near the view direction
        entered = true;
        userExited = false;
        lastNanos = System.nanoTime();
        vx = vz = dragX = dragZ = 0;
        view = targetView;
        cooldown = 40;
        // third person view (F5) gets the camera pushed back by block collision (jitter) or flipped (facing backwards) => force first person
        savedType = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        active = true;
        boostEntityDistance();
        savedClouds = mc.options.cloudStatus().get();                          // orthographic projection: clouds (behind the camera) draw over the whole screen as stripes => turn clouds off in the RTS camera
        mc.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
        apply();
        mc.setCameraEntity(dummy);
    }

    private static void restoreClouds() {
        if (savedClouds != null) Minecraft.getInstance().options.cloudStatus().set(savedClouds);
        savedClouds = null;
    }

    /** Allow the RTS camera to auto-open again (just entered the match from the lobby). */
    public static void resetAuto() { autoDone = false; userExited = false; stuckTicks = 0; }

    /** Like RoN: hide leaves so they don't cover troops / buildings (L key in the RTS camera). Only while in the RTS camera. */
    public static boolean hideLeaves;
    public static boolean leavesHidden() { return hideLeaves && active; }
    public static void toggleLeaves() {
        hideLeaves = !hideLeaves;
        var mc = Minecraft.getInstance();
        if (mc.levelRenderer != null) mc.levelRenderer.allChanged();           // rebuild every mesh so leaves vanish / reappear
    }

    public static void exit() {
        Minecraft mc = Minecraft.getInstance();
        if (!active) return;
        boolean hadHidden = hideLeaves;
        LOG.info("[aoe2 {}] RtsCamera.exit() called (last screen: {})", Aoe2Mod.BUILD, lastScreen, new Throwable("who called exit"));
        active = false;
        if (hadHidden && mc.levelRenderer != null) mc.levelRenderer.allChanged();   // leaving the RTS camera: leaves come back
        dummy = null;
        restoreEntityDistance();
        restoreClouds();
        RtsPlacement.stop();
        if (savedType != null) mc.options.setCameraType(savedType);
        if (mc.player != null) mc.setCameraEntity(mc.player);
    }

    // ------------------------------------------------------------------ queries
    /** v302: the look point doesn't leave the map border (centre 0,0, side = ClientMatch.size), whether the border effect is on or off. */
    private static void clampToMap() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !ClientMatch.known) return;
        var wb = mc.level.getWorldBorder();
        double m = 2.0D;
        fx = Mth.clamp(fx, wb.getMinX() + m, wb.getMaxX() - m);
        fz = Mth.clamp(fz, wb.getMinZ() + m, wb.getMaxZ() - m);
    }

    public static double focusX() { return fx; }
    public static double focusZ() { return fz; }
    public static float yaw() { return yaw; }

    /** Move the look point to (x, z). */
    public static void focusOn(double x, double z) {
        fx = x;
        fz = z;
        clampToMap();
        vx = vz = 0;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.hasChunkAt(new net.minecraft.core.BlockPos(Mth.floor(x), 64, Mth.floor(z)))) {
            int gy = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            if (gy > mc.level.getMinBuildHeight() + 2) { fy = gy; fyV = 0.0D; }                // jump straight to the new ground height, no slow glide from the old height
        }
        cooldown = 0;                                                          // ask the server to load chunks around the new point now
        Fog.invalidate();                                                      // apply fog at once, don't reveal newly loaded terrain
    }

    // ------------------------------------------------------------------ controls
    /** Mouse wheel: delta > 0 is closer. ~12% per notch. */
    public static void zoom(double delta) { targetView = Mth.clamp(targetView - delta * ZOOM_STEP, MIN_VIEW, MAX_VIEW); }

    /** Zoom toward the cursor (like RTS games): the ground point (px, pz) under the cursor stays nearly still when zooming. */
    public static void zoomAt(double delta, double px, double pz) {
        double before = targetView;
        zoom(delta);
        double ratio = before <= 0 ? 1.0D : targetView / before;
        double shift = 1.0D - ratio;                           // zoom in (ratio < 1): the look point shifts toward the cursor
        fx += (px - fx) * shift;
        fz += (pz - fz) * shift;
    }

    public static double focusY() { return fy; }

    // ------------------------------------------------------------------ true orthographic projection (through GameRendererMixin)
    private static final double ORTHO_DIST = 64.0D;     // camera distance from the look point (v198: 100 -> 64 to keep it nearer the scene, within the chunks vanilla draws around the camera); orthographic so distance doesn't change the image, clip range is +-3000
    private static long orthoStamp = Long.MIN_VALUE / 2;
    /** The mixin asks: should it return an orthographic matrix (in the RTS camera). */
    public static boolean orthoWanted() { return active; }
    public static void markOrtho() { orthoStamp = System.nanoTime(); }
    /** The mixin supplied an orthographic matrix within the last ~0.5 s (if the mixin can't run it is always false and near-orthographic perspective is used). */
    public static boolean orthoWorking() { return active && System.nanoTime() - orthoStamp < 500_000_000L; }
    public static double orthoHalfH() { return view / 2.0D; }
    public static double orthoDist() { return ORTHO_DIST; }

    /** Orthographic matrix like RoN: `view` blocks high, view * aspect wide, near/far -3000..3000. */
    public static org.joml.Matrix4f orthoMatrix() {
        var w = Minecraft.getInstance().getWindow();
        float h = (float) view, wd = h * (float) w.getWidth() / Math.max(1, w.getHeight());
        return new org.joml.Matrix4f().setOrtho(-wd / 2.0F, wd / 2.0F, -h / 2.0F, h / 2.0F, -3000.0F, 3000.0F);
    }

    /** Real camera distance: fixed ORTHO_DIST when orthographic; otherwise CAM_DIST (or shorter if over the world height limit). */
    private static double camDist() { return orthoWorking() ? Math.min(ORTHO_DIST, heightCap()) : Math.min(Math.min(CAM_DIST, heightCap()), renderCap()); }

    /** Near-orthographic perspective: the camera's horizontal offset from the look point CAM_DIST*cos(45) must be within the chunks vanilla draws around the camera (view distance), otherwise far screen parts are dropped / rebuilt => flicker while dragging. */
    private static double renderCap() {
        int rd = Minecraft.getInstance().options.getEffectiveRenderDistance();
        return Math.max(60.0D, (rd * 16.0D - 48.0D) / Math.cos(Math.toRadians(PITCH)));
    }

    /** Vertical FOV (degrees) so the visible area at the look point is exactly `view` blocks high. */
    public static float fov() { return fovDeg(); }
    private static float fovDeg() { return (float) Math.toDegrees(2.0D * Math.atan(view / (2.0D * camDist()))); }

    /** The camera must not exceed the world height limit: max distance by look point height. */
    private static double heightCap() {
        Minecraft mc = Minecraft.getInstance();
        double top = (mc.level == null ? 320 : mc.level.getMaxBuildHeight()) - 6.0D;
        return Math.max(40.0D, (top - fy - 1.0D) / Math.sin(Math.toRadians(PITCH)));
    }

    /** Rotate the camera by `degrees` more (positive = turn right). */
    public static void rotate(float degrees) { targetYaw += degrees; }

    /** Rotate to the next 90 degree angle (dir > 0: right). */
    public static void snapRotate(int dir) {
        float base = Math.round(targetYaw / 90.0F) * 90.0F;
        targetYaw = base + 90.0F * Integer.signum(dir);
    }

    /** Drag the map with the mouse (screen pixels): the ground point under the cursor follows the cursor. */
    public static void dragPan(double dxPx, double dyPx) {
        Minecraft mc = Minecraft.getInstance();
        double h = Math.max(1, mc.getWindow().getHeight());
        double perPx = view / h;                                                      // view plane blocks / pixel (orthographic: `view` blocks high)
        double right = -dxPx * perPx;                                                // mouse right => map right => look point left
        double fwd = dyPx * perPx / Math.sin(Math.toRadians(PITCH));                  // mouse down => map down => look point forward
        double ry = Math.toRadians(yaw);
        dragX += -Math.sin(ry) * fwd + -Math.cos(ry) * right;
        dragZ += Math.cos(ry) * fwd + -Math.sin(ry) * right;
    }

    // ------------------------------------------------------------------ camera geometry
    private static double[] basis() {
        double cy = Math.cos(Math.toRadians(yaw)), sy = Math.sin(Math.toRadians(yaw));
        double cp = Math.cos(Math.toRadians(PITCH)), sp = Math.sin(Math.toRadians(PITCH));
        // view direction f, right r, up u = r x f
        double fxv = -sy * cp, fyv = -sp, fzv = cy * cp;
        double rx = -cy, ry = 0.0D, rz = -sy;
        double ux = ry * fzv - rz * fyv, uy = rz * fxv - rx * fzv, uz = rx * fyv - ry * fxv;
        return new double[]{fxv, fyv, fzv, rx, ry, rz, ux, uy, uz};
    }

    /** Place the dummy entity so its eyes are at the wanted camera position. */
    private static void apply() {
        if (dummy == null) return;
        double[] b = basis();
        double cd = camDist();
        double px = fx - b[0] * cd, py = fy + 1.0D - b[1] * cd, pz = fz - b[2] * cd;
        double ey = py - dummy.getEyeHeight();
        dummy.setPos(px, ey, pz);
        dummy.xo = dummy.xOld = px;
        dummy.yo = dummy.yOld = ey;
        dummy.zo = dummy.zOld = pz;
        dummy.setYRot(yaw);
        dummy.setXRot(PITCH);
        dummy.yRotO = yaw;
        dummy.xRotO = PITCH;
        dummy.yHeadRot = yaw;
        dummy.yHeadRotO = yaw;
    }

    /**
     * Four screen corners projected to the ground (x, z for: top-left, top-right, bottom-right, bottom-left) to draw the frame on the minimap.
     */
    public static double[] groundCorners() {
        Minecraft mc = Minecraft.getInstance();
        double aspect = (double) mc.getWindow().getWidth() / Math.max(1, mc.getWindow().getHeight());
        double cd0 = camDist();
        double th = view / (2.0D * cd0);
        double[] b = basis();
        double camX = fx - b[0] * cd0, camY = fy + 1.0D - b[1] * cd0, camZ = fz - b[2] * cd0;
        double[] out = new double[8];
        int[][] c = {{-1, 1}, {1, 1}, {1, -1}, {-1, -1}};
        if (orthoWorking()) {                                                         // orthographic: parallel rays, origin offset by screen angle
            for (int i = 0; i < 4; i++) {
                double ox = camX + c[i][0] * (view / 2.0D) * aspect * b[3] + c[i][1] * (view / 2.0D) * b[6];
                double oy = camY + c[i][0] * (view / 2.0D) * aspect * b[4] + c[i][1] * (view / 2.0D) * b[7];
                double oz = camZ + c[i][0] * (view / 2.0D) * aspect * b[5] + c[i][1] * (view / 2.0D) * b[8];
                double t = b[1] < -0.03D ? (fy - oy) / b[1] : 140.0D;
                t = Math.min(t, 300.0D);
                out[i * 2] = ox + b[0] * t;
                out[i * 2 + 1] = oz + b[2] * t;
            }
            return out;
        }
        for (int i = 0; i < 4; i++) {
            double nx = c[i][0] * th * aspect, ny = c[i][1] * th;
            double dx = b[0] + nx * b[3] + ny * b[6], dy = b[1] + nx * b[4] + ny * b[7], dz = b[2] + nx * b[5] + ny * b[8];
            double t = dy < -0.03D ? (fy - camY) / dy : 140.0D;
            t = Math.min(t, 200.0D);
            out[i * 2] = camX + dx * t;
            out[i * 2 + 1] = camZ + dz * t;
        }
        return out;
    }

    private static boolean down(long win, net.minecraft.client.KeyMapping k) {
        return k.getKey().getType() == InputConstants.Type.KEYSYM && InputConstants.isKeyDown(win, k.getKey().getValue());
    }

    /** Every frame: move the look point by WASD / arrows / screen edge, Q/E rotate, then place the camera. */
    private static void frame() {
        Minecraft mc = Minecraft.getInstance();
        long now = System.nanoTime();
        double rawDt = (now - lastNanos) / 1.0e9D;
        double dt = Math.min(0.05D, rawDt);
        lastNanos = now;
        if (mc.level == null || mc.player == null || dummy == null) return;
        boostEntityDistance();                                                  // changing options during play doesn't lose far arrows / soldiers either
        if (mc.options.cloudStatus().get() != net.minecraft.client.CloudStatus.OFF) mc.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
        if (mc.getCameraEntity() != dummy) mc.setCameraEntity(dummy);          // something returned the camera to the player
        if (mc.options.getCameraType() != CameraType.FIRST_PERSON) mc.options.setCameraType(CameraType.FIRST_PERSON);
        double wantX = 0, wantZ = 0;
        if (mc.screen instanceof CommandScreen cs && mc.isWindowActive()) {
            long win = mc.getWindow().getWindow();
            var o = mc.options;
            boolean alt = InputConstants.isKeyDown(win, GLFW.GLFW_KEY_LEFT_ALT) || InputConstants.isKeyDown(win, GLFW.GLFW_KEY_RIGHT_ALT);
            double fwd = 0, right = 0;
            if (InputConstants.isKeyDown(win, GLFW.GLFW_KEY_UP)) fwd += 1;                     // v863: RoN pans with the arrow keys only (WASD are command keys)
            if (InputConstants.isKeyDown(win, GLFW.GLFW_KEY_DOWN)) fwd -= 1;
            if (!alt && InputConstants.isKeyDown(win, GLFW.GLFW_KEY_RIGHT)) right += 1;
            if (!alt && InputConstants.isKeyDown(win, GLFW.GLFW_KEY_LEFT)) right -= 1;
            // screen edge scroll (only when the cursor is inside the window, not box selecting / dragging)
            double mxp = mc.mouseHandler.xpos(), myp = mc.mouseHandler.ypos();
            int sw = mc.getWindow().getScreenWidth(), sh = mc.getWindow().getScreenHeight();
            double edge = Math.max(14.0D, sw * 0.008D);
            if (!mc.mouseHandler.isLeftPressed() && !cs.cameraDragging() && mxp >= 0 && myp >= 0 && mxp <= sw && myp <= sh) {
                if (mxp < edge) right -= 0.5D + 0.5D * (1.0D - mxp / edge);
                if (mxp > sw - edge) right += 0.5D + 0.5D * (1.0D - (sw - mxp) / edge);
                if (myp < edge) fwd += 0.5D + 0.5D * (1.0D - myp / edge);
                if (myp > sh - edge) fwd -= 0.5D + 0.5D * (1.0D - (sh - myp) / edge);     // bottom edge: it was only 3px so windows with borders/taskbar never reached it
            }
            double speed = (SCROLL_BASE + view * SCROLL_PER_VIEW) * (InputConstants.isKeyDown(win, GLFW.GLFW_KEY_LEFT_SHIFT) ? 2.0D : 1.0D);   // v138: more moderate (was 10 + 0.37 * dist)
            double ry = Math.toRadians(yaw);
            fwd = Mth.clamp(fwd, -1.0D, 1.0D);
            right = Mth.clamp(right, -1.0D, 1.0D);
            double len = Math.max(1.0D, Math.sqrt(fwd * fwd + right * right));         // diagonal moves aren't faster
            wantX = (-Math.sin(ry) * fwd + -Math.cos(ry) * right) / len * speed;
            wantZ = (Math.cos(ry) * fwd + -Math.sin(ry) * right) / len * speed;
        }
        double k = 1.0D - Math.exp(-dt * 12.0D);                // smooth accel/decel, frame rate independent
        vx += (wantX - vx) * k;
        vz += (wantZ - vz) * k;
        fx += vx * dt + dragX;
        fz += vz * dt + dragZ;
        dragX = dragZ = 0;
        clampToMap();
        view += (targetView - view) * (1.0D - Math.exp(-dt * 12.0D));           // smooth zoom
        yaw += Mth.wrapDegrees(targetYaw - yaw) * (float) (1.0D - Math.exp(-dt * 14.0D));   // smooth rotation
        if (Math.abs(targetYaw) > 720.0F) { targetYaw = Mth.wrapDegrees(targetYaw); yaw = Mth.wrapDegrees(yaw); }
        // v347: height follows the GROUND, not roofs / tree trunks. It used to average a 3x3 heightmap grid so scrolling past tall buildings
        // jumped the target height by several blocks and the camera bounced (jitter). Now: take the lowest quarter of a 5x5 grid (4 blocks apart), the target may be at most
        // 2.5 blocks above the current height (truly steep hills are at most 1 block/block so it still keeps up), then smooth with VELOCITY (soft start, no jerks).
        double[] hs = new double[25];
        double[] all = new double[25];
        int cnt = 0, valid = 0;
        int minY = mc.level.getMinBuildHeight() + 2;
        for (int ix = -2; ix <= 2; ix++) {
            for (int iz = -2; iz <= 2; iz++) {
                int gy = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(fx) + ix * 4, Mth.floor(fz) + iz * 4);
                if (gy > minY) {
                    all[valid++] = gy;                                          // v351: "has terrain" only needs a loaded chunk (valid height), NOT compared with the player's height
                    if (gy > mc.player.getY() - 40.0D) hs[cnt++] = gy;
                }
            }
        }
        if (cnt < 9 && valid >= 9) { System.arraycopy(all, 0, hs, 0, valid); cnt = valid; }   // player far away (e.g. underground / high up): still follow the visible ground
        if (valid < 9) {                                                          // v349: no terrain around the look point (chunk not on the client, or outside the map = empty)
            if (missingSince == 0L) missingSince = now;
            terrainLoading = now - missingSince > 800_000_000L;
            if (terrainLoading && now - lastMissingLog > 3_000_000_000L) {
                lastMissingLog = now;
                var cp = new net.minecraft.core.BlockPos(Mth.floor(fx), 64, Mth.floor(fz));
                LOG.info("[aoe2 {}] no terrain near focus ({}, {}): focusChunkLoaded={} player=({}, {}, {}) distToPlayer={} samples={} worldBorder=[{}..{}, {}..{}]", Aoe2Mod.BUILD,
                        Mth.floor(fx), Mth.floor(fz), mc.level.hasChunkAt(cp), Mth.floor(mc.player.getX()), Mth.floor(mc.player.getY()), Mth.floor(mc.player.getZ()),
                        Mth.floor(Math.sqrt((fx - mc.player.getX()) * (fx - mc.player.getX()) + (fz - mc.player.getZ()) * (fz - mc.player.getZ()))), valid,
                        Mth.floor(mc.level.getWorldBorder().getMinX()), Mth.floor(mc.level.getWorldBorder().getMaxX()), Mth.floor(mc.level.getWorldBorder().getMinZ()), Mth.floor(mc.level.getWorldBorder().getMaxZ()));
            }
        } else { missingSince = 0L; terrainLoading = false; }
        if (cnt >= 9) {
            java.util.Arrays.sort(hs, 0, cnt);
            double raw = hs[cnt / 4];
            if (Math.abs(raw - fy) > 12.0D) { fy = raw; fyV = 0.0D; }             // far jump (minimap): go straight to the new height
            else {
                double target = Mth.clamp(raw, fy - 6.0D, fy + 2.5D);
                double wantV = Mth.clamp((target - fy) * 2.5D, -6.0D, 6.0D);
                fyV += (wantV - fyV) * (1.0D - Math.exp(-dt * 8.0D));
                fy += fyV * dt;
            }
        }
        if (rawDt > 0.06D && (Math.abs(vx) > 1.0D || Math.abs(vz) > 1.0D) && now - lastHitchLog > 1_000_000_000L) {      // jitter diagnostics: long frames while scrolling
            lastHitchLog = now;
            LOG.info("[aoe2 {}] frame hitch {} ms while scrolling (focusY={} fyV={} glowing={} uncompiledFixed={} distCulled={})", Aoe2Mod.BUILD,
                    Math.round(rawDt * 1000.0D), String.format("%.1f", fy), String.format("%.2f", fyV), ClientOcclusion.glowCount(), diagUncompiled, diagDistCulled);
        }
        apply();
        if (Math.abs(fx - mvX) > 0.02D || Math.abs(fz - mvZ) > 0.02D || Math.abs(view - mvView) > 0.02D || Math.abs(yaw - mvYaw) > 0.05F) lastMoveNanos = now;
        mvX = fx; mvZ = fz; mvView = view; mvYaw = yaw;
        if (now - lastLogNanos > 5_000_000_000L) {                                // diagnostic: write to latest.log every 5 s in the RTS camera
            lastLogNanos = now;
            LOG.info("[aoe2 {}] RTS camera: view={} fovWanted={} fovUsed={} camDist={} ortho={} focusY={} pitch={} yaw={} fovEvents={} fovIn={} fovOut={} renderDist={} fogCulled={} glowing={} uncompiledFixed={} distCulled={}",
                    Aoe2Mod.BUILD, String.format("%.1f", view), String.format("%.2f", fovDeg()), String.format("%.2f", CommandView.observedFov()),
                    String.format("%.1f", camDist()), orthoWorking(), String.format("%.1f", fy), PITCH, String.format("%.1f", yaw),
                    fovEvents, String.format("%.2f", fovSeen), String.format("%.2f", fovFinal), mc.options.getEffectiveRenderDistance(),
                    Fog.ForgeBus.fogCulled, ClientOcclusion.glowCount(), diagUncompiled, diagDistCulled);
            diagUncompiled = 0; diagDistCulled = 0;
            Fog.ForgeBus.fogCulled = 0;
        }
    }
    public static volatile int diagUncompiled, diagDistCulled;
    private static long lastLogNanos, lastMoveNanos, fovEvents;
    private static double fovSeen, fovFinal;
    private static double mvX, mvZ, mvView;
    private static float mvYaw;
    /** Has the camera been still for at least `ms` milliseconds (look point, zoom, angle unchanged)? Used to not recompute "hidden" outlines while dragging (no flicker). */
    public static boolean stillFor(long ms) { return System.nanoTime() - lastMoveNanos > ms * 1_000_000L; }
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

    /** Every tick: move the player with the look point when too far, and auto-enter the RTS camera the first time in an RTS world. */
    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (!active && ++diagTicks >= 100) {                         // v287: diagnostics, every 5 s while not in the RTS camera
            diagTicks = 0;
            LOG.info("[aoe2 {}] camera idle: style={} lobby={} autoDone={} userExited={} screen={}", Aoe2Mod.BUILD, PlayStyle.client, ClientMatch.inLobby(), autoDone, userExited, mc.screen == null ? "none" : mc.screen.getClass().getSimpleName());
        }
        if (PlayStyle.client != PlayStyle.RTS) {
            autoDone = false;
            if (active) exit();
            return;
        }
        if (!active) {
            if (mc.screen != null) stuckTicks = 0;
            if (mc.screen == null && !ClientMatch.inLobby() && autoDone && ++stuckTicks >= 10) {   // v493: RTS style can't be exited with G so whenever the camera closes with no screen (e.g. closing the Esc menu / settings) it re-enters after half a second, no G needed
                  // v286: match running but still not in the RTS camera (the autoDone flag used up early) => re-enter, unless the player left with G
                stuckTicks = 0;
                LOG.info("[aoe2 {}] RTS camera was not active during a running match (autoDone=true, no screen); opening it now", Aoe2Mod.BUILD);
                mc.setScreen(new CommandScreen());
                return;
            }
            if (!autoDone && mc.screen == null) {
                autoDone = true;
                stuckTicks = 0;
                LOG.info("[aoe2 {}] auto-opening RTS screen (lobby={})", Aoe2Mod.BUILD, ClientMatch.inLobby());
                mc.setScreen(ClientMatch.inLobby() ? new LobbyScreen() : new CommandScreen());   // lobby: open the lobby panel instead of the RTS camera
            }
            return;
        }
        if (mc.screen == null && returnAfterChat) { returnAfterChat = false; LOG.info("[aoe2 {}] chat closed: reopening command screen", Aoe2Mod.BUILD); mc.setScreen(new CommandScreen()); return; }
        if (mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen) return;     // typing chat: keep the camera
        returnAfterChat = returnAfterChat && mc.screen != null;
        if (mc.screen != null) lastScreen = mc.screen.getClass().getSimpleName();
        if (mc.screen == null) {                                            // screen closed by something else (not the player's G / Esc, which call exit() first): reopen instead of dropping out of RTS
            LOG.info("[aoe2 {}] RTS screen was closed by something else (last screen: {}); reopening it", Aoe2Mod.BUILD, lastScreen);
            if (mc.player.isAlive()) mc.setScreen(new CommandScreen()); else exit();
            return;
        }
        if (cooldown > 0) cooldown--;
        double dx = fx - mc.player.getX(), dz = fz - mc.player.getZ();
        if (cooldown == 0 && (dx * dx + dz * dz > 40.0D * 40.0D || (terrainLoading && dx * dx + dz * dz > 12.0D * 12.0D))) {         // v349: missing terrain while the player isn't near the look point: ask the server to move them again
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.RtsRecenter(Mth.floor(fx), Mth.floor(fz)));
            LOG.info("[aoe2 {}] recenter request sent: focus=({}, {}) player=({}, {}) terrainLoading={}", Aoe2Mod.BUILD, Mth.floor(fx), Mth.floor(fz), Mth.floor(mc.player.getX()), Mth.floor(mc.player.getZ()), terrainLoading);   // v355 diagnostics
            cooldown = 30;
        }
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class Events {
        @SubscribeEvent
        public static void onRender(TickEvent.RenderTickEvent event) {
            if (event.phase == TickEvent.Phase.START && active) frame();
        }

        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END) tick();
        }

        /** Fixed narrow FOV for the RTS camera (CommandView reads this FOV back at the lowest priority). */
        @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
        public static void onFov(ViewportEvent.ComputeFov event) {
            fovEvents++;
            fovSeen = event.getFOV();
            if (active) event.setFOV(fovDeg());
        }

        /** Set again at the lowest priority so nothing else overrides the narrow FOV (same value so order with CommandView doesn't matter). */
        @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
        public static void onFovLast(ViewportEvent.ComputeFov event) {
            if (active) event.setFOV(fovDeg());
            fovFinal = event.getFOV();
        }

        /** No fog while the RTS camera is high (the camera is beyond the fog start so the ground would blur). */
        @SubscribeEvent
        public static void onFog(ViewportEvent.RenderFog event) {
            if (!active) return;
            event.setNearPlaneDistance(20000.0F);
            event.setFarPlaneDistance(30000.0F);
            event.setCanceled(true);
        }

        /** Don't draw the player's hand/held item in the RTS camera. */
        @SubscribeEvent
        public static void onHand(RenderHandEvent event) {
            if (active) event.setCanceled(true);
        }

        /** Like RoN: all players are invisible in an RTS world (only soldiers / villagers / buildings). */
        @SubscribeEvent
        public static void onRenderPlayer(net.minecraftforge.client.event.RenderPlayerEvent.Pre event) {
            if (PlayStyle.client == PlayStyle.RTS) event.setCanceled(true);       // all players (others too) are invisible
        }

        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            active = false;
            dummy = null;
            restoreEntityDistance();
            restoreClouds();
            autoDone = false;
        }
    }
}

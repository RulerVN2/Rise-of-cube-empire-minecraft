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
 * Camera RTS kiểu Reign of Nether: nhìn chéo từ trên cao xuống một "điểm nhìn" trên mặt đất, tách khỏi người chơi.
 *
 * Điều khiển (giống RoN):
 *  - WASD / mũi tên, hoặc đưa chuột sát mép màn hình: kéo camera (W = đi lên phía trên màn hình, A = sang trái...).
 *  - Cuộn chuột: zoom (cuộn lên = lại gần). Alt + cuộn cũng zoom.
 *  - Alt + giữ chuột trái và kéo: kéo bản đồ. Alt + chuột phải kéo ngang (hoặc giữ chuột giữa): xoay camera.
 *  - Q / E: xoay trơn. Alt + mũi tên trái/phải: xoay đúng 90 độ.
 *
 * Camera thật của Minecraft được gắn vào một thực thể giả (ArmorStand không thêm vào thế giới), người chơi đứng yên.
 * Toàn bộ vị trí/góc camera được tính lại từ (điểm nhìn, yaw, khoảng cách) ở đầu mỗi khung hình nên không bị lệch/rung.
 * Điểm nhìn đi xa khỏi người chơi thì xin server dời người chơi theo để chunk quanh camera luôn được nạp.
 */
public final class RtsCamera {
    public static boolean active;
    /** Đang mở chat từ màn chỉ huy: đóng chat thì mở lại CommandScreen thay vì thoát camera RTS. */
    public static boolean returnAfterChat;

    /**
     * Giống RoN (đọc từ mod Reign of Nether 1.5.1): chiếu TRỰC GIAO, cúi 45 độ, yaw mặc định 135, "zoom" = chiều cao vùng nhìn thấy (block),
     * mặc định 30, tối thiểu 10, tối đa 90, mỗi nấc cuộn 1. Vanilla không có chiếu trực giao nếu không dùng mixin, nên ở đây đặt camera thật xa
     * (CAM_DIST) và chọn góc nhìn dọc nhỏ sao cho đúng bằng chiều cao vùng nhìn thấy => gần như song song (không còn "xa nhỏ gần to" như FOV 24 cũ).
     */
    private static final float PITCH = 45.0F;
    private static final double MIN_VIEW = 10.0D, MAX_VIEW = 90.0D, DEFAULT_VIEW = 30.0D, ZOOM_STEP = 1.0D;
    private static final double CAM_DIST = 150.0D;    // xa hơn thì giống trực giao hơn nhưng z-buffer (mặt phẳng gần 0,05 của vanilla) bắt đầu nhấp nháy các lớp mỏng; 150 ~ sai số độ sâu 0,027 block
    /** Tốc độ kéo camera (block/giây) = SCROLL_BASE + SCROLL_PER_VIEW * zoom; chỉnh hai số này nếu muốn nhanh / chậm hơn. */
    private static final double SCROLL_BASE = 7.0D, SCROLL_PER_VIEW = 0.56D;
    private static boolean entered;                    // lần đầu vào: yaw 135 độ như RoN

    private static ArmorStand dummy;
    private static double fx, fy, fz;
    private static float yaw, targetYaw;
    private static double view = DEFAULT_VIEW;          // chiều cao vùng nhìn thấy (block), đã làm mượt
    private static double targetView = DEFAULT_VIEW;
    private static double vx, vz;                    // vận tốc kéo camera (mượt)
    private static double dragX, dragZ;              // phần kéo bản đồ (Alt + chuột trái) chờ áp dụng ở khung tiếp theo
    private static long lastNanos, lastHitchLog, missingSince, lastMissingLog;
    /** v349: điểm nhìn không có địa hình (chunk chưa về / trống): CommandScreen hiện chữ "Đang tải địa hình" và tick() gửi lại lệnh nạp chunk. */
    public static boolean terrainLoading;
    private static double fyV;
    private static int cooldown;
    private static boolean autoDone;
    /** Người chơi tự thoát camera RTS (G): không tự vào lại cho tới ván sau. */
    public static boolean userExited;
    private static int stuckTicks, diagTicks;
    private static CameraType savedType;
    private static net.minecraft.client.CloudStatus savedClouds;
    private static String lastScreen = "-";
    private static double savedViewScale = -1.0D;
    /** Khoảng nhìn thấy thực thể của vanilla = cỡ hộp va chạm trung bình * 64 * hệ số: mũi tên (0,5) chỉ 32 block, lính (~1) ~67 block, mà camera RTS cách 50-150 block => phải nâng hệ số (tối đa 5 như tuỳ chọn Entity Distance). */
    private static void boostEntityDistance() {
        if (savedViewScale < 0) savedViewScale = net.minecraft.world.entity.Entity.getViewScale();
        if (net.minecraft.world.entity.Entity.getViewScale() < 5.0D) net.minecraft.world.entity.Entity.setViewScale(5.0D);
    }
    private static void restoreEntityDistance() {
        if (savedViewScale >= 0) net.minecraft.world.entity.Entity.setViewScale(savedViewScale);
        savedViewScale = -1.0D;
    }

    private RtsCamera() {}

    // ------------------------------------------------------------------ vào / ra
    public static void enter() {
        Minecraft mc = Minecraft.getInstance();
        if (active || mc.level == null || mc.player == null) return;
        dummy = new ArmorStand(EntityType.ARMOR_STAND, mc.level);
        dummy.setInvisible(true);
        fx = mc.player.getX();
        fy = mc.player.getY(); fyV = 0.0D;
        fz = mc.player.getZ();
        yaw = targetYaw = entered ? Math.round((Mth.wrapDegrees(mc.player.getYRot()) - 45.0F) / 90.0F) * 90.0F + 45.0F : 135.0F;   // lần đầu 135 độ như RoN, sau đó giữ góc chéo gần hướng nhìn
        entered = true;
        userExited = false;
        lastNanos = System.nanoTime();
        vx = vz = dragX = dragZ = 0;
        view = targetView;
        cooldown = 40;
        // góc nhìn thứ ba (F5) làm camera bị đẩy lùi theo va chạm khối (rung) hoặc lật ngược (ngược hướng) => ép góc nhìn thứ nhất
        savedType = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        active = true;
        boostEntityDistance();
        savedClouds = mc.options.cloudStatus().get();                          // chiếu trực giao: mây (ở phía sau camera) bị vẽ đè lên cả màn hình thành các sọc => tắt mây trong camera RTS
        mc.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
        apply();
        mc.setCameraEntity(dummy);
    }

    private static void restoreClouds() {
        if (savedClouds != null) Minecraft.getInstance().options.cloudStatus().set(savedClouds);
        savedClouds = null;
    }

    /** Cho phép tự mở camera RTS lại (vừa từ phòng chờ vào ván). */
    public static void resetAuto() { autoDone = false; userExited = false; stuckTicks = 0; }

    /** Như RoN: ẩn lá cây để không che quân / công trình (phím L trong camera RTS). Chỉ có hiệu lực khi đang ở camera RTS. */
    public static boolean hideLeaves;
    public static boolean leavesHidden() { return hideLeaves && active; }
    public static void toggleLeaves() {
        hideLeaves = !hideLeaves;
        var mc = Minecraft.getInstance();
        if (mc.levelRenderer != null) mc.levelRenderer.allChanged();           // dựng lại mọi mảnh để lá biến mất / hiện lại
    }

    public static void exit() {
        Minecraft mc = Minecraft.getInstance();
        if (!active) return;
        boolean hadHidden = hideLeaves;
        LOG.info("[aoe2 {}] RtsCamera.exit() called (last screen: {})", Aoe2Mod.BUILD, lastScreen, new Throwable("who called exit"));
        active = false;
        if (hadHidden && mc.levelRenderer != null) mc.levelRenderer.allChanged();   // ra khỏi camera RTS: lá hiện lại
        dummy = null;
        restoreEntityDistance();
        restoreClouds();
        RtsPlacement.stop();
        if (savedType != null) mc.options.setCameraType(savedType);
        if (mc.player != null) mc.setCameraEntity(mc.player);
    }

    // ------------------------------------------------------------------ truy vấn
    /** v302: điểm nhìn không đi ra ngoài biên bản đồ (tâm 0,0, cạnh = ClientMatch.size), dù hiệu ứng biên giới tắt hay bật. */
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

    /** Đưa điểm nhìn tới (x, z). */
    public static void focusOn(double x, double z) {
        fx = x;
        fz = z;
        clampToMap();
        vx = vz = 0;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.hasChunkAt(new net.minecraft.core.BlockPos(Mth.floor(x), 64, Mth.floor(z)))) {
            int gy = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            if (gy > mc.level.getMinBuildHeight() + 2) { fy = gy; fyV = 0.0D; }                // bay thẳng tới độ cao mặt đất mới, không trượt chậm từ độ cao cũ
        }
        cooldown = 0;                                                          // xin server nạp chunk quanh điểm mới ngay
        Fog.invalidate();                                                      // phủ sương ngay, không lộ địa hình mới tải
    }

    // ------------------------------------------------------------------ điều khiển
    /** Cuộn chuột: delta > 0 là lại gần. Mỗi nấc ~12%. */
    public static void zoom(double delta) { targetView = Mth.clamp(targetView - delta * ZOOM_STEP, MIN_VIEW, MAX_VIEW); }

    /** Zoom về phía con trỏ (như game RTS): điểm đất (px, pz) dưới con trỏ gần như đứng yên khi zoom. */
    public static void zoomAt(double delta, double px, double pz) {
        double before = targetView;
        zoom(delta);
        double ratio = before <= 0 ? 1.0D : targetView / before;
        double shift = 1.0D - ratio;                           // zoom vào (ratio < 1): điểm nhìn dịch về phía con trỏ
        fx += (px - fx) * shift;
        fz += (pz - fz) * shift;
    }

    public static double focusY() { return fy; }

    // ------------------------------------------------------------------ chiếu trực giao thật (qua mixin GameRendererMixin)
    private static final double ORTHO_DIST = 64.0D;     // camera cách điểm nhìn (v198: 100 -> 64 để camera nằm gần cảnh hơn, trong vùng chunk quanh camera mà vanilla vẽ); trực giao nên khoảng cách không đổi hình ảnh, vùng cắt là +-3000
    private static long orthoStamp = Long.MIN_VALUE / 2;
    /** Mixin hỏi: có nên trả ma trận trực giao không (đang ở camera RTS). */
    public static boolean orthoWanted() { return active; }
    public static void markOrtho() { orthoStamp = System.nanoTime(); }
    /** Mixin vừa cấp ma trận trực giao trong ~0,5 giây qua (nếu mixin không chạy được thì luôn false và dùng phối cảnh gần trực giao). */
    public static boolean orthoWorking() { return active && System.nanoTime() - orthoStamp < 500_000_000L; }
    public static double orthoHalfH() { return view / 2.0D; }
    public static double orthoDist() { return ORTHO_DIST; }

    /** Ma trận trực giao như RoN: cao `view` block, rộng view * tỉ lệ khung, gần/xa -3000..3000. */
    public static org.joml.Matrix4f orthoMatrix() {
        var w = Minecraft.getInstance().getWindow();
        float h = (float) view, wd = h * (float) w.getWidth() / Math.max(1, w.getHeight());
        return new org.joml.Matrix4f().setOrtho(-wd / 2.0F, wd / 2.0F, -h / 2.0F, h / 2.0F, -3000.0F, 3000.0F);
    }

    /** Khoảng cách camera thật: trực giao thì cố định ORTHO_DIST; không thì CAM_DIST (hoặc ngắn hơn nếu vượt giới hạn chiều cao thế giới). */
    private static double camDist() { return orthoWorking() ? Math.min(ORTHO_DIST, heightCap()) : Math.min(Math.min(CAM_DIST, heightCap()), renderCap()); }

    /** Phối cảnh gần trực giao: camera cách điểm nhìn theo phương ngang CAM_DIST*cos(45) phải nằm trong vùng chunk quanh camera mà vanilla vẽ (khoảng nhìn), nếu không phần xa màn hình bị bỏ / dựng lại => nhấp nháy khi kéo camera. */
    private static double renderCap() {
        int rd = Minecraft.getInstance().options.getEffectiveRenderDistance();
        return Math.max(60.0D, (rd * 16.0D - 48.0D) / Math.cos(Math.toRadians(PITCH)));
    }

    /** Góc nhìn dọc (độ) để vùng nhìn thấy tại điểm nhìn cao đúng `view` block. */
    public static float fov() { return fovDeg(); }
    private static float fovDeg() { return (float) Math.toDegrees(2.0D * Math.atan(view / (2.0D * camDist()))); }

    /** Camera không được vượt giới hạn chiều cao thế giới: khoảng cách tối đa theo độ cao điểm nhìn. */
    private static double heightCap() {
        Minecraft mc = Minecraft.getInstance();
        double top = (mc.level == null ? 320 : mc.level.getMaxBuildHeight()) - 6.0D;
        return Math.max(40.0D, (top - fy - 1.0D) / Math.sin(Math.toRadians(PITCH)));
    }

    /** Xoay camera thêm `degrees` (dương = quay sang phải). */
    public static void rotate(float degrees) { targetYaw += degrees; }

    /** Xoay tới góc 90 độ kế tiếp (dir > 0: sang phải). */
    public static void snapRotate(int dir) {
        float base = Math.round(targetYaw / 90.0F) * 90.0F;
        targetYaw = base + 90.0F * Integer.signum(dir);
    }

    /** Kéo bản đồ theo chuột (pixel màn hình): điểm đất dưới con trỏ đi theo con trỏ. */
    public static void dragPan(double dxPx, double dyPx) {
        Minecraft mc = Minecraft.getInstance();
        double h = Math.max(1, mc.getWindow().getHeight());
        double perPx = view / h;                                                      // block mặt phẳng nhìn / pixel (trực giao: cao `view` block)
        double right = -dxPx * perPx;                                                // chuột sang phải => bản đồ sang phải => điểm nhìn sang trái
        double fwd = dyPx * perPx / Math.sin(Math.toRadians(PITCH));                  // chuột xuống => bản đồ xuống => điểm nhìn tiến lên
        double ry = Math.toRadians(yaw);
        dragX += -Math.sin(ry) * fwd + -Math.cos(ry) * right;
        dragZ += Math.cos(ry) * fwd + -Math.sin(ry) * right;
    }

    // ------------------------------------------------------------------ hình học camera
    private static double[] basis() {
        double cy = Math.cos(Math.toRadians(yaw)), sy = Math.sin(Math.toRadians(yaw));
        double cp = Math.cos(Math.toRadians(PITCH)), sp = Math.sin(Math.toRadians(PITCH));
        // hướng nhìn f, phải r, lên u = r x f
        double fxv = -sy * cp, fyv = -sp, fzv = cy * cp;
        double rx = -cy, ry = 0.0D, rz = -sy;
        double ux = ry * fzv - rz * fyv, uy = rz * fxv - rx * fzv, uz = rx * fyv - ry * fxv;
        return new double[]{fxv, fyv, fzv, rx, ry, rz, ux, uy, uz};
    }

    /** Đặt thực thể giả sao cho mắt của nó ở đúng vị trí camera mong muốn. */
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
     * Bốn góc màn hình chiếu xuống mặt đất (x, z lần lượt: trên-trái, trên-phải, dưới-phải, dưới-trái) để vẽ khung trên minimap.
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
        if (orthoWorking()) {                                                         // trực giao: tia song song, gốc lệch theo góc màn hình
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

    /** Mỗi khung hình: di chuyển điểm nhìn bằng WASD / mũi tên / chạm mép màn hình, Q/E xoay, rồi đặt lại camera. */
    private static void frame() {
        Minecraft mc = Minecraft.getInstance();
        long now = System.nanoTime();
        double rawDt = (now - lastNanos) / 1.0e9D;
        double dt = Math.min(0.05D, rawDt);
        lastNanos = now;
        if (mc.level == null || mc.player == null || dummy == null) return;
        boostEntityDistance();                                                  // đổi tuỳ chọn trong lúc chơi cũng không làm mất mũi tên / lính ở xa
        if (mc.options.cloudStatus().get() != net.minecraft.client.CloudStatus.OFF) mc.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
        if (mc.getCameraEntity() != dummy) mc.setCameraEntity(dummy);          // có thứ gì đó trả camera về người chơi
        if (mc.options.getCameraType() != CameraType.FIRST_PERSON) mc.options.setCameraType(CameraType.FIRST_PERSON);
        double wantX = 0, wantZ = 0;
        if (mc.screen instanceof CommandScreen cs && mc.isWindowActive()) {
            long win = mc.getWindow().getWindow();
            var o = mc.options;
            boolean alt = InputConstants.isKeyDown(win, GLFW.GLFW_KEY_LEFT_ALT) || InputConstants.isKeyDown(win, GLFW.GLFW_KEY_RIGHT_ALT);
            double fwd = 0, right = 0;
            if (down(win, o.keyUp) || InputConstants.isKeyDown(win, GLFW.GLFW_KEY_UP)) fwd += 1;
            if (down(win, o.keyDown) || InputConstants.isKeyDown(win, GLFW.GLFW_KEY_DOWN)) fwd -= 1;
            if (down(win, o.keyRight) || (!alt && InputConstants.isKeyDown(win, GLFW.GLFW_KEY_RIGHT))) right += 1;
            if (down(win, o.keyLeft) || (!alt && InputConstants.isKeyDown(win, GLFW.GLFW_KEY_LEFT))) right -= 1;
            // chạm mép màn hình (chỉ khi con trỏ nằm trong cửa sổ, không đang kéo chọn / kéo camera)
            double mxp = mc.mouseHandler.xpos(), myp = mc.mouseHandler.ypos();
            int sw = mc.getWindow().getScreenWidth(), sh = mc.getWindow().getScreenHeight();
            double edge = Math.max(14.0D, sw * 0.008D);
            if (!mc.mouseHandler.isLeftPressed() && !cs.cameraDragging() && mxp >= 0 && myp >= 0 && mxp <= sw && myp <= sh) {
                if (mxp < edge) right -= 0.5D + 0.5D * (1.0D - mxp / edge);
                if (mxp > sw - edge) right += 0.5D + 0.5D * (1.0D - (sw - mxp) / edge);
                if (myp < edge) fwd += 0.5D + 0.5D * (1.0D - myp / edge);
                if (myp > sh - edge) fwd -= 0.5D + 0.5D * (1.0D - (sh - myp) / edge);     // mép dưới: trước đây chỉ 3px nên cửa sổ có viền/thanh tác vụ không bao giờ chạm tới
            }
            if (InputConstants.isKeyDown(win, GLFW.GLFW_KEY_Q)) targetYaw -= 110.0F * (float) dt;
            if (InputConstants.isKeyDown(win, GLFW.GLFW_KEY_E)) targetYaw += 110.0F * (float) dt;
            double speed = (SCROLL_BASE + view * SCROLL_PER_VIEW) * (InputConstants.isKeyDown(win, GLFW.GLFW_KEY_LEFT_SHIFT) ? 2.0D : 1.0D);   // v138: vừa phải hơn (trước 10 + 0,37 * dist)
            double ry = Math.toRadians(yaw);
            fwd = Mth.clamp(fwd, -1.0D, 1.0D);
            right = Mth.clamp(right, -1.0D, 1.0D);
            double len = Math.max(1.0D, Math.sqrt(fwd * fwd + right * right));         // đi chéo không nhanh hơn
            wantX = (-Math.sin(ry) * fwd + -Math.cos(ry) * right) / len * speed;
            wantZ = (Math.cos(ry) * fwd + -Math.sin(ry) * right) / len * speed;
        }
        double k = 1.0D - Math.exp(-dt * 12.0D);                // tăng/giảm tốc mượt, không phụ thuộc tốc độ khung hình
        vx += (wantX - vx) * k;
        vz += (wantZ - vz) * k;
        fx += vx * dt + dragX;
        fz += vz * dt + dragZ;
        dragX = dragZ = 0;
        clampToMap();
        view += (targetView - view) * (1.0D - Math.exp(-dt * 12.0D));           // zoom mượt
        yaw += Mth.wrapDegrees(targetYaw - yaw) * (float) (1.0D - Math.exp(-dt * 14.0D));   // xoay mượt
        if (Math.abs(targetYaw) > 720.0F) { targetYaw = Mth.wrapDegrees(targetYaw); yaw = Mth.wrapDegrees(yaw); }
        // v347: độ cao bám theo MẶT ĐẤT, không theo mái nhà / thân cây. Trước đây lấy trung bình lưới 3x3 của heightmap nên khi cuộn ngang qua công trình cao
        // thì độ cao đích nhảy vài block và camera nảy lên xuống (giật). Giờ: lấy phần tư thấp nhất của lưới 5x5 (cách 4 block), đích chỉ được cao hơn
        // độ cao hiện tại tối đa 2,5 block (đồi thật dốc tối đa 1 block/block nên vẫn leo kịp), rồi làm mượt bằng VẬN TỐC (khởi động êm, không giật cục).
        double[] hs = new double[25];
        double[] all = new double[25];
        int cnt = 0, valid = 0;
        int minY = mc.level.getMinBuildHeight() + 2;
        for (int ix = -2; ix <= 2; ix++) {
            for (int iz = -2; iz <= 2; iz++) {
                int gy = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(fx) + ix * 4, Mth.floor(fz) + iz * 4);
                if (gy > minY) {
                    all[valid++] = gy;                                          // v351: "có địa hình" chỉ cần chunk đã tải (cao độ hợp lệ), KHÔNG so với độ cao người chơi
                    if (gy > mc.player.getY() - 40.0D) hs[cnt++] = gy;
                }
            }
        }
        if (cnt < 9 && valid >= 9) { System.arraycopy(all, 0, hs, 0, valid); cnt = valid; }   // người chơi ở xa (vd. dưới hầm / trên cao): vẫn bám mặt đất đang thấy
        if (valid < 9) {                                                          // v349: không có địa hình quanh điểm nhìn (chunk chưa tải về client, hoặc ngoài bản đồ = trống)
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
            if (Math.abs(raw - fy) > 12.0D) { fy = raw; fyV = 0.0D; }             // nhảy xa (minimap): vào thẳng độ cao mới
            else {
                double target = Mth.clamp(raw, fy - 6.0D, fy + 2.5D);
                double wantV = Mth.clamp((target - fy) * 2.5D, -6.0D, 6.0D);
                fyV += (wantV - fyV) * (1.0D - Math.exp(-dt * 8.0D));
                fy += fyV * dt;
            }
        }
        if (rawDt > 0.06D && (Math.abs(vx) > 1.0D || Math.abs(vz) > 1.0D) && now - lastHitchLog > 1_000_000_000L) {      // chẩn đoán giật: khung hình lâu khi đang cuộn
            lastHitchLog = now;
            LOG.info("[aoe2 {}] frame hitch {} ms while scrolling (focusY={} fyV={} glowing={} uncompiledFixed={} distCulled={})", Aoe2Mod.BUILD,
                    Math.round(rawDt * 1000.0D), String.format("%.1f", fy), String.format("%.2f", fyV), ClientOcclusion.glowCount(), diagUncompiled, diagDistCulled);
        }
        apply();
        if (Math.abs(fx - mvX) > 0.02D || Math.abs(fz - mvZ) > 0.02D || Math.abs(view - mvView) > 0.02D || Math.abs(yaw - mvYaw) > 0.05F) lastMoveNanos = now;
        mvX = fx; mvZ = fz; mvView = view; mvYaw = yaw;
        if (now - lastLogNanos > 5_000_000_000L) {                                // chẩn đoán: ghi vào latest.log mỗi 5 giây khi ở camera RTS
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
    /** Camera đã đứng yên ít nhất `ms` mili giây (điểm nhìn, zoom, góc xoay không đổi)? Dùng để không tính lại viền "bị che" khi đang kéo camera (tránh nhấp nháy). */
    public static boolean stillFor(long ms) { return System.nanoTime() - lastMoveNanos > ms * 1_000_000L; }
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

    /** Mỗi tick: dời người chơi theo điểm nhìn khi đi quá xa, và tự vào camera RTS lần đầu ở thế giới RTS. */
    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (!active && ++diagTicks >= 100) {                         // v287: chẩn đoán, mỗi 5 giây khi chưa ở camera RTS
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
            if (mc.screen == null && !ClientMatch.inLobby() && autoDone && ++stuckTicks >= 10) {   // v493: kiểu RTS không thoát bằng G nên mọi lần camera tắt khi đang không có màn hình (vd. đóng menu Esc / cài đặt) đều tự vào lại sau nửa giây, không cần bấm G
                  // v286: ván đã chạy mà vẫn chưa vào camera RTS (cờ autoDone bị dùng hết sớm) => vào lại, trừ khi người chơi tự thoát bằng G
                stuckTicks = 0;
                LOG.info("[aoe2 {}] RTS camera was not active during a running match (autoDone=true, no screen); opening it now", Aoe2Mod.BUILD);
                mc.setScreen(new CommandScreen());
                return;
            }
            if (!autoDone && mc.screen == null) {
                autoDone = true;
                stuckTicks = 0;
                LOG.info("[aoe2 {}] auto-opening RTS screen (lobby={})", Aoe2Mod.BUILD, ClientMatch.inLobby());
                mc.setScreen(ClientMatch.inLobby() ? new LobbyScreen() : new CommandScreen());   // phòng chờ: mở bảng phòng chờ thay vì camera RTS
            }
            return;
        }
        if (mc.screen == null && returnAfterChat) { returnAfterChat = false; LOG.info("[aoe2 {}] chat closed: reopening command screen", Aoe2Mod.BUILD); mc.setScreen(new CommandScreen()); return; }
        if (mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen) return;     // đang gõ chat: giữ nguyên camera
        returnAfterChat = returnAfterChat && mc.screen != null;
        if (mc.screen != null) lastScreen = mc.screen.getClass().getSimpleName();
        if (mc.screen == null) {                                            // màn hình bị đóng bởi việc khác (không phải G / Esc của người chơi, hai cái đó tự gọi exit() trước): mở lại thay vì đột ngột thoát RTS
            LOG.info("[aoe2 {}] RTS screen was closed by something else (last screen: {}); reopening it", Aoe2Mod.BUILD, lastScreen);
            if (mc.player.isAlive()) mc.setScreen(new CommandScreen()); else exit();
            return;
        }
        if (cooldown > 0) cooldown--;
        double dx = fx - mc.player.getX(), dz = fz - mc.player.getZ();
        if (cooldown == 0 && (dx * dx + dz * dz > 40.0D * 40.0D || (terrainLoading && dx * dx + dz * dz > 12.0D * 12.0D))) {         // v349: thiếu địa hình mà người chơi chưa ở gần điểm nhìn: xin server đưa tới lại
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.RtsRecenter(Mth.floor(fx), Mth.floor(fz)));
            LOG.info("[aoe2 {}] recenter request sent: focus=({}, {}) player=({}, {}) terrainLoading={}", Aoe2Mod.BUILD, Mth.floor(fx), Mth.floor(fz), Mth.floor(mc.player.getX()), Mth.floor(mc.player.getZ()), terrainLoading);   // v355 chẩn đoán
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

        /** Góc nhìn hẹp cố định cho camera RTS (CommandView đọc lại FOV này ở mức ưu tiên thấp nhất). */
        @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
        public static void onFov(ViewportEvent.ComputeFov event) {
            fovEvents++;
            fovSeen = event.getFOV();
            if (active) event.setFOV(fovDeg());
        }

        /** Đặt lại lần nữa ở mức thấp nhất để không thứ gì khác đè lên FOV hẹp (cùng giá trị nên thứ tự với CommandView không quan trọng). */
        @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
        public static void onFovLast(ViewportEvent.ComputeFov event) {
            if (active) event.setFOV(fovDeg());
            fovFinal = event.getFOV();
        }

        /** Không sương mù khi camera RTS ở cao (camera xa hơn khoảng bắt đầu sương nên mặt đất bị mờ). */
        @SubscribeEvent
        public static void onFog(ViewportEvent.RenderFog event) {
            if (!active) return;
            event.setNearPlaneDistance(20000.0F);
            event.setFarPlaneDistance(30000.0F);
            event.setCanceled(true);
        }

        /** Không vẽ bàn tay/vật cầm của người chơi trong camera RTS. */
        @SubscribeEvent
        public static void onHand(RenderHandEvent event) {
            if (active) event.setCanceled(true);
        }

        /** Như RoN: mọi người chơi vô hình trong thế giới RTS (chỉ còn lính / dân làng / công trình). */
        @SubscribeEvent
        public static void onRenderPlayer(net.minecraftforge.client.event.RenderPlayerEvent.Pre event) {
            if (PlayStyle.client == PlayStyle.RTS) event.setCanceled(true);       // mọi người chơi (kể cả người khác) đều vô hình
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

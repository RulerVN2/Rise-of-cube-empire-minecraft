package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Chân dung đầu - vai của đơn vị, vẽ bằng chính renderer entity (đúng skin, khung, lớp trang bị, băng màu đội) vào một
 * RenderTarget 128x128 nền trong, rồi thu về ô 32x32 của bảng thông tin. Cách dựng theo InventoryScreen.renderEntityInInventory.
 *
 * - Entity mẫu chỉ ở client: EntityType.create(level) nhưng KHÔNG addFreshEntity, không tick, không gửi lên server.
 * - Trang bị / phe / chủ / màu đội: chép SynchedEntityData + ô trang bị + UUID của lính thật (UUID giúp TeamBandLayer tìm đúng team).
 * - Cache theo khóa (loại, phe, màu đội, trang bị, RTS); chỉ vẽ lại khi khóa đổi, xóa khi reload tài nguyên / thoát thế giới.
 * - Bản thử: mới bật cho Husk (The Horde). Zombie Worker CHƯA có trong code (dân Horde vẫn là VillagerUnit dùng chung),
 *   nên Husk là đơn vị Horde gần nhất cùng khung Zombie. Thêm đơn vị khác: thêm một dòng vào PROFILES.
 */
public final class UnitPortrait {
    private UnitPortrait() {}

    /** Khung hình của từng loại lính. zoom: pixel / block trên ảnh 128; focusY: độ cao (block, từ chân) đặt vào giữa ảnh;
     *  yaw: góc nghiêng thân (độ, 0 = nhìn thẳng); pitch: cúi camera (độ, dương = nhìn từ trên xuống). */
    public record Profile(float zoom, float focusY, float yaw, float pitch) {}

    /** === CHỈNH Ở ĐÂY: góc camera, zoom và độ cao khung cho từng loại mob. === */
    public static final Map<String, Profile> PROFILES = new HashMap<>();
    static {
        PROFILES.put("zombie", new Profile(135.0F, 1.58F, 25.0F, 8.0F));
        PROFILES.put("husk", new Profile(135.0F, 1.58F, 25.0F, 8.0F));
    }

    private static final int RES = 128;              // độ phân giải ảnh dựng
    private static final int MAX_CACHE = 24;         // số ảnh giữ lại (LRU), ảnh bị đẩy ra được giải phóng GPU ngay

    private static final Map<String, RenderTarget> CACHE = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, RenderTarget> e) {
            if (size() <= MAX_CACHE) return false;
            e.getValue().destroyBuffers();
            return true;
        }
    };
    private static final Map<EntityType<?>, LivingEntity> SAMPLES = new HashMap<>();
    private static Level samplesLevel;
    private static boolean failed;                   // lỗi dựng một lần thì tắt hẳn, quay về icon cũ (không spam log / không làm hỏng khung hình)

    /** Vẽ chân dung vào ô size x size tại (x, y). false = không vẽ (đơn vị chưa bật / level chưa sẵn / lỗi): dùng icon dự phòng. */
    public static boolean draw(GuiGraphics g, LivingEntity real, int x, int y, int size) {
        if (failed || !(real instanceof AoeUnitEntity u) || !RenderSystem.isOnRenderThread()) return false;
        Profile prof = PROFILES.get(u.getUnit().id);
        if (prof == null) prof = autoProfile(u);                                         // v709: mọi đơn vị đều có chân dung, khung tính theo kích thước
        Minecraft mc = Minecraft.getInstance();
        if (prof == null || mc.level == null || real.level() != mc.level) return false;
        try {
            LivingEntity sample = sample(u, mc.level);
            if (sample == null) return false;
            animate(u.getId());
            if (DIAG_ID != u.getId()) { DIAG_ID = u.getId(); org.slf4j.LoggerFactory.getLogger(Aoe2Mod.MODID).info("[aoe2] chân dung 3D (vẽ thẳng như RoN): {} id={} khung zoom={} focusY={} (auto={})", u.getUnit().id, u.getId(), prof.zoom(), prof.focusY(), PROFILES.get(u.getUnit().id) == null); }
            g.flush();
            g.enableScissor(x, y, x + size, y + size);
            try {
                headYaw = lookX; headPitch = lookY;
                drawing = true;
                boolean probe = PROBED.add("direct:" + u.getUnit().id);
                java.nio.ByteBuffer before = probe ? grab(mc, x, y, size) : null;
                drawVanilla(g, mc, sample, prof, x, y, size);
                if (probe) {
                    java.nio.ByteBuffer after = grab(mc, x, y, size);
                    int diff = 0, nzB = 0, nzA = 0;
                    if (before != null && after != null && before.capacity() == after.capacity()) for (int i = 0; i < before.capacity(); i++) { if (before.get(i) != after.get(i)) diff++; if (before.get(i) != 0) nzB++; if (after.get(i) != 0) nzA++; }
                    org.slf4j.LoggerFactory.getLogger(Aoe2Mod.MODID).info("[aoe2] chân dung 3D đo pixel màn hình v723: {} byte đổi = {} / {}; khác 0 trước = {}, sau = {} (nếu cả hai = 0 thì không đọc được màn hình)", u.getUnit().id, diff, before == null ? -1 : before.capacity(), nzB, nzA);
                }
            } finally {
                drawing = false;
                headYaw = 0.0F; headPitch = 0.0F;
                g.disableScissor();
            }
            return true;
        } catch (RuntimeException ex) {
            failed = true;
            org.slf4j.LoggerFactory.getLogger(Aoe2Mod.MODID).warn("[aoe2] chân dung đơn vị lỗi, quay về icon cũ: {}", ex.toString());
            return false;
        }
    }

    // ===== v709: đầu quay ngẫu nhiên (cách RoN: cứ vài giây chọn hướng nhìn mới rồi xoay dần sang đó) =====
    private static int DIAG_ID = Integer.MIN_VALUE;
    /** v724: đang vẽ chân dung: các handler RenderLivingEvent (sương mù, khoảng cách vẽ, thanh máu) bỏ qua thực thể mẫu. */
    public static volatile boolean drawing;
    private static float headYaw, headPitch;                    // góc đầu áp vào lần vẽ hiện tại
    private static float lookX, lookY, tgtX, tgtY;
    private static int animId = Integer.MIN_VALUE;
    private static long nextChange, lastNano;
    private static final java.util.Random RND = new java.util.Random();
    private static final Map<String, Float> LAST_ANGLE = new HashMap<>();

    private static void animate(int id) {
        long now = System.nanoTime();
        float dt = lastNano == 0 ? 0F : Math.min(0.1F, (now - lastNano) / 1.0E9F);
        lastNano = now;
        long ms = now / 1_000_000L;
        if (id != animId) { animId = id; lookX = lookY = 0F; tgtX = tgtY = 0F; nextChange = ms + 300; }
        if (ms >= nextChange) {
            do { tgtX = (RND.nextFloat() * 2F - 1F) * 38F; } while (Math.abs(tgtX - lookX) < 15F);
            tgtY = (RND.nextFloat() * 2F - 1F) * 16F;
            nextChange = ms + 2000 + RND.nextInt(3000);
        }
        lookX += (tgtX - lookX) * Math.min(1F, 3F * dt);
        lookY += (tgtY - lookY) * Math.min(1F, 3F * dt);
    }

    /** Khung tự tính cho đơn vị chưa có trong PROFILES: đầu - vai theo chiều cao, giới hạn theo bề ngang. */
    private static Profile autoProfile(AoeUnitEntity u) {
        float h = Math.max(0.5F, u.getBbHeight()), w = Math.max(0.3F, u.getBbWidth());
        float zoom = RES * 0.80F / (h * 0.42F);
        float zw = RES * 0.80F / (w * 1.3F);
        if (zw < zoom) return new Profile(zw, h * 0.5F, 25.0F, 8.0F);       // đơn vị rộng: vẽ cả thân
        return new Profile(zoom, h * 0.87F, 25.0F, 8.0F);
    }

    /** Khóa cache: loại lính + phe + màu đội + từng ô trang bị + chế độ RTS (renderer phóng 1,2 lần khi RTS). */
    static String key(AoeUnitEntity u) {
        StringBuilder sb = new StringBuilder(u.getUnit().id).append('|').append(u.getCivId()).append('|').append(TeamBandLayer.teamRgb(u))
                .append('|').append(RtsCamera.active);
        for (EquipmentSlot s : EquipmentSlot.values()) {
            var st = u.getItemBySlot(s);
            sb.append('|').append(st.isEmpty() ? "-" : ForgeRegistries.ITEMS.getKey(st.getItem()));
            if (st.hasTag()) sb.append('#').append(st.getTag().hashCode());   // màu nhuộm giáp nằm trong NBT
        }
        return sb.toString();
    }

    /** Entity mẫu (một cái cho mỗi loại, dùng lại), chép trạng thái hiển thị của lính thật và đặt tư thế đứng yên. */
    private static LivingEntity sample(AoeUnitEntity real, Level level) {
        if (samplesLevel != level) { SAMPLES.clear(); samplesLevel = level; }
        LivingEntity s = SAMPLES.get(real.getType());
        if (s == null) {
            Entity made = real.getType().create(level);   // KHÔNG thêm vào thế giới
            if (!(made instanceof LivingEntity le)) return null;
            s = le;
            SAMPLES.put(real.getType(), s);
        }
        var values = real.getEntityData().getNonDefaultValues();
        if (values != null) s.getEntityData().assignValues(values);     // phe, chủ, cờ... qua đúng logic đồng bộ của mod
        s.setUUID(real.getUUID());                                       // team (màu đội) tra theo tên scoreboard = UUID
        for (EquipmentSlot slot : EquipmentSlot.values()) s.setItemSlot(slot, real.getItemBySlot(slot).copy());
        // tư thế cố định: không đi, không đánh, không bị thương, không tên nổi
        s.setPose(Pose.STANDING);
        s.setSprinting(false);
        s.setShiftKeyDown(false);
        s.setInvisible(false);
        s.setCustomNameVisible(false);
        s.setCustomName(null);
        if (s instanceof net.minecraft.world.entity.Mob m) m.setAggressive(false);
        s.hurtTime = 0;
        s.deathTime = 0;
        s.swinging = false;
        s.attackAnim = 0.0F;
        s.oAttackAnim = 0.0F;
        s.tickCount = 0;
        s.walkAnimation.setSpeed(0.0F);
        return s;
    }

    private static void renderInto(Minecraft mc, RenderTarget target, LivingEntity e, Profile p) {
        Matrix4f oldProj = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorting oldSort = RenderSystem.getVertexSorting();
        PoseStack mv = RenderSystem.getModelViewStack();
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        float k = RtsCamera.active ? 1.2F : 1.0F;          // AoeUnitRenderer.scale phóng 1,2 khi RTS: bù để khung không đổi
        float s = p.zoom() / k;
        // thân quay về phía camera (giống InventoryScreen: 180 = nhìn thẳng), đầu theo thân, không cúi
        e.yBodyRot = e.yBodyRotO = 180.0F + p.yaw();
        e.yHeadRot = e.yHeadRotO = e.yBodyRot + headYaw;
        e.setYRot(e.yBodyRot);
        e.yRotO = e.yBodyRot;
        e.setXRot(headPitch);
        e.xRotO = headPitch;
        mv.pushPose();
        try {
            target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            target.clear(Minecraft.ON_OSX);
            target.bindWrite(true);                           // đặt viewport 128x128
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0.0F, target.width, target.height, 0.0F, 1000.0F, 21000.0F), VertexSorting.ORTHOGRAPHIC_Z);
            mv.setIdentity();
            mv.translate(0.0F, 0.0F, -11000.0F);
            RenderSystem.applyModelViewMatrix();
            RenderSystem.enableDepthTest();
            Lighting.setupForEntityInInventory();
            PoseStack pose = new PoseStack();
            pose.translate(target.width / 2.0F, target.height / 2.0F + p.focusY() * p.zoom(), 50.0F);   // chân đặt dưới tâm để điểm focusY nằm giữa ảnh
            pose.mulPoseMatrix(new Matrix4f().scaling(s, s, -s));
            Quaternionf rot = Axis.ZP.rotationDegrees(180.0F);
            Quaternionf cam = Axis.XP.rotationDegrees(p.pitch());
            rot.mul(cam);
            pose.mulPose(rot);
            cam.conjugate();
            d.overrideCameraOrientation(cam);
            d.setRenderShadow(false);
            MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
            RenderSystem.runAsFancy(() -> d.render(e, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, pose, buf, 0xF000F0));
            buf.endBatch();
        } finally {
            d.setRenderShadow(true);
            mv.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(oldProj, oldSort);
            Lighting.setupFor3DItems();                       // ánh sáng mặc định của GUI
            mc.getMainRenderTarget().bindWrite(true);         // trả framebuffer + viewport cửa sổ
        }
    }

    /** v723: đúng cách vanilla InventoryScreen.renderEntityInInventory (PoseStack của GuiGraphics, z=50, scale(s,s,-s)). */
    private static void drawVanilla(GuiGraphics g, Minecraft mc, LivingEntity e, Profile p, int x, int y, int size) {
        float k = RtsCamera.active ? 1.2F : 1.0F;
        float sc = p.zoom() * size / (float) RES / k;
        float cx = x + size / 2.0F;
        float feetY = y + size / 2.0F + p.focusY() * p.zoom() * size / (float) RES;
        e.yBodyRot = e.yBodyRotO = 180.0F + p.yaw();
        e.yHeadRot = e.yHeadRotO = e.yBodyRot + headYaw;
        e.setYRot(e.yBodyRot);
        e.yRotO = e.yBodyRot;
        e.setXRot(headPitch);
        e.xRotO = headPitch;
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(cx, feetY, 50.0D);
        pose.mulPoseMatrix(new org.joml.Matrix4f().scaling(sc, sc, -sc));
        Quaternionf rot = Axis.ZP.rotationDegrees(180.0F);
        Quaternionf cam = Axis.XP.rotationDegrees(p.pitch());
        rot.mul(cam);
        pose.mulPose(rot);
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        cam.conjugate();
        d.overrideCameraOrientation(cam);
        d.setRenderShadow(false);
        RenderSystem.runAsFancy(() -> d.render(e, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, pose, g.bufferSource(), 15728880));
        g.flush();
        d.setRenderShadow(true);
        pose.popPose();
        Lighting.setupFor3DItems();
    }

    /** v722: đọc lại pixel khung hình chính trong ô chân dung (chỉ để chẩn đoán, một lần mỗi loại lính). */
    private static java.nio.ByteBuffer grab(Minecraft mc, int x, int y, int size) {
        try {
            double sc = mc.getWindow().getGuiScale();
            int px = (int) Math.round(x * sc), pw = (int) Math.round(size * sc);
            int py = mc.getWindow().getHeight() - (int) Math.round((y + size) * sc);
            java.nio.ByteBuffer b = org.lwjgl.BufferUtils.createByteBuffer(pw * pw * 4);
            mc.getMainRenderTarget().bindRead();
            org.lwjgl.opengl.GL11.glReadPixels(px, py, pw, pw, org.lwjgl.opengl.GL11.GL_RGBA, org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE, b);
            mc.getMainRenderTarget().unbindRead();
            return b;
        } catch (Throwable t) {
            return null;
        }
    }

    /** v717: vẽ thẳng vào khung hình chính như PortraitRendererUnit.drawEntityOnScreen của RoN (không offscreen, không đổi ma trận chiếu). */
    private static void drawDirect(Minecraft mc, LivingEntity e, Profile p, int x, int y, int size) {
        float k = RtsCamera.active ? 1.2F : 1.0F;
        float sc = p.zoom() * size / (float) RES / k;                           // pixel GUI trên mỗi block
        float cx = x + size / 2.0F;
        float feetY = y + size / 2.0F + p.focusY() * p.zoom() * size / (float) RES;
        e.yBodyRot = e.yBodyRotO = 180.0F + p.yaw();
        e.yHeadRot = e.yHeadRotO = e.yBodyRot + headYaw;
        e.setYRot(e.yBodyRot);
        e.yRotO = e.yBodyRot;
        e.setXRot(headPitch);
        e.xRotO = headPitch;
        PoseStack mv = RenderSystem.getModelViewStack();
        mv.pushPose();
        mv.translate(cx, feetY, 1050.0D);
        mv.scale(1.0F, 1.0F, -1.0F);
        RenderSystem.applyModelViewMatrix();
        PoseStack pose = new PoseStack();
        pose.translate(0.0D, 0.0D, 10.0D);
        pose.scale(sc, sc, sc);
        Quaternionf rot = Axis.ZP.rotationDegrees(180.0F);
        Quaternionf cam = Axis.XP.rotationDegrees(p.pitch());
        rot.mul(cam);
        pose.mulPose(rot);
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        d.setRenderShadow(false);
        cam.conjugate();
        d.overrideCameraOrientation(cam);
        try {
            RenderSystem.runAsFancy(() -> {
                MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
                d.render(e, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, pose, buf, 15728880);
                buf.endBatch();
            });
        } finally {
            d.setRenderShadow(true);
            mv.popPose();
            RenderSystem.applyModelViewMatrix();
            Lighting.setupFor3DItems();
        }
    }

    /** v716: chẩn đoán một lần cho mỗi loại lính: đếm pixel không trong suốt của ảnh vừa dựng, ghi vào log. */
    private static final java.util.Set<String> PROBED = new java.util.HashSet<>();
    private static void probe(RenderTarget t, String id) {
        if (!PROBED.add(id)) return;
        try (com.mojang.blaze3d.platform.NativeImage img = new com.mojang.blaze3d.platform.NativeImage(t.width, t.height, false)) {
            RenderSystem.bindTexture(t.getColorTextureId());
            img.downloadTexture(0, false);
            int n = 0;
            for (int yy = 0; yy < t.height; yy++) for (int xx = 0; xx < t.width; xx++) if ((img.getPixelRGBA(xx, yy) >>> 24) != 0) n++;
            org.slf4j.LoggerFactory.getLogger(Aoe2Mod.MODID).info("[aoe2] chân dung 3D probe: {} pixel không trong suốt = {} / {}", id, n, t.width * t.height);
        } catch (Throwable ex) {
            org.slf4j.LoggerFactory.getLogger(Aoe2Mod.MODID).warn("[aoe2] chân dung 3D probe lỗi: {}", ex.toString());
        }
    }

    /** Vẽ texture màu của RenderTarget vào ô GUI. Texture framebuffer gốc ở dưới-trái nên lật v (trên = 1). */
    private static void blit(GuiGraphics g, RenderTarget t, int x, int y, int size) {
        g.flush();                                            // v715: xả khung ô / nền đang chờ trong bộ đệm GUI, nếu không chúng được vẽ SAU ảnh này và đè mất chân dung
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, t.getColorTextureId());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        Matrix4f m = g.pose().last().pose();
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        b.vertex(m, x, y, 0.0F).uv(0.0F, 1.0F).endVertex();
        b.vertex(m, x, y + size, 0.0F).uv(0.0F, 0.0F).endVertex();
        b.vertex(m, x + size, y + size, 0.0F).uv(1.0F, 0.0F).endVertex();
        b.vertex(m, x + size, y, 0.0F).uv(1.0F, 1.0F).endVertex();
        BufferUploader.drawWithShader(b.end());
        RenderSystem.disableBlend();
    }

    /** Giải phóng mọi RenderTarget và entity mẫu (chỉ gọi trên render thread). */
    public static void clear() {
        Runnable r = () -> {
            for (RenderTarget t : CACHE.values()) t.destroyBuffers();
            CACHE.clear();
            LAST_ANGLE.clear();
            SAMPLES.clear();
            samplesLevel = null;
            failed = false;
        };
        if (RenderSystem.isOnRenderThread()) r.run();
        else RenderSystem.recordRenderCall(r::run);
    }

    // ===== v573: xuất chân dung PNG cho mọi đơn vị đang có trong thế giới (lệnh client /aoe2chandung) =====
    private static final int DUMP_RES = 256;

    /** Chụp từng cặp (loại lính, phe) đang đứng trong thế giới client thành PNG nền trong, khung tự tính theo hộp va chạm. Trả về số ảnh. */
    public static int dumpAll(Minecraft mc, java.nio.file.Path dir) throws java.io.IOException {
        if (mc.level == null) return 0;
        java.nio.file.Files.createDirectories(dir);
        java.util.Set<String> done = new java.util.HashSet<>();
        int n = 0;
        for (Entity real : mc.level.entitiesForRendering()) {
            String id, civ;
            if (real instanceof AoeUnitEntity u) { id = u.getUnit().id; civ = u.getCivId(); }
            else if (real instanceof com.aoe2mod.entity.VillagerUnit v) { id = "villager"; civ = v.civId(); }
            else continue;
            if (!done.add(id + "_" + civ)) continue;
            LivingEntity s = dumpSample((LivingEntity) real, mc.level);
            if (s == null) continue;
            float h = Math.max(1.0F, real.getBbHeight());
            float fit = Math.max(h, real.getBbWidth() * 1.5F);   // đơn vị rộng (máy công thành, nhện) không bị cắt hai bên
            float zoom = DUMP_RES * 0.80F / fit;
            RenderTarget t = new TextureTarget(DUMP_RES, DUMP_RES, true, Minecraft.ON_OSX);
            try {
                renderInto(mc, t, s, new Profile(zoom, h * 0.5F, 25.0F, 8.0F));
                com.mojang.blaze3d.platform.NativeImage img = new com.mojang.blaze3d.platform.NativeImage(DUMP_RES, DUMP_RES, false);
                try {
                    RenderSystem.bindTexture(t.getColorTextureId());
                    img.downloadTexture(0, false);
                    img.flipY();
                    img.writeToFile(dir.resolve((civ.isEmpty() ? "none" : civ) + "_" + id + ".png"));
                    n++;
                } finally { img.close(); }
            } finally { t.destroyBuffers(); }
        }
        return n;
    }

    /** Entity mẫu mới (không thêm vào thế giới) chép dữ liệu hiển thị và trang bị của lính thật, đứng yên. */
    private static LivingEntity dumpSample(LivingEntity real, Level level) {
        Entity made = real.getType().create(level);
        if (!(made instanceof LivingEntity s)) return null;
        var values = real.getEntityData().getNonDefaultValues();
        if (values != null) s.getEntityData().assignValues(values);
        s.setUUID(real.getUUID());
        for (EquipmentSlot slot : EquipmentSlot.values()) s.setItemSlot(slot, real.getItemBySlot(slot).copy());
        s.setPose(Pose.STANDING);
        s.setInvisible(false);
        s.setCustomNameVisible(false);
        s.setCustomName(null);
        if (s instanceof net.minecraft.world.entity.Mob m) m.setAggressive(false);
        s.walkAnimation.setSpeed(0.0F);
        return s;
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class DumpCommand {
        @SubscribeEvent
        public static void register(net.minecraftforge.client.event.RegisterClientCommandsEvent e) {
            e.getDispatcher().register(net.minecraft.commands.Commands.literal("aoe2chandung").executes(c -> {
                Minecraft mc = Minecraft.getInstance();
                java.nio.file.Path dir = mc.gameDirectory.toPath().resolve("aoe2_portraits");
                try {
                    int n = dumpAll(mc, dir);
                    c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("Đã lưu " + n + " ảnh vào " + dir), false);
                    return n;
                } catch (Exception ex) {
                    c.getSource().sendFailure(net.minecraft.network.chat.Component.literal("Lỗi: " + ex));
                    return 0;
                }
            }));
        }
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBus {
        @SubscribeEvent
        public static void onReload(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener((ResourceManagerReloadListener) rm -> clear());   // F3+T: skin / model mới thì vẽ lại
        }
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class ForgeBus {
        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) { clear(); }
    }
}

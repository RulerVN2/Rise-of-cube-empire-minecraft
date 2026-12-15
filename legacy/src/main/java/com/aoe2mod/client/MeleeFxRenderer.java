package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * v460: hiệu ứng đánh cận chiến bằng sprite (textures/fx/*.png, dải 8 khung 64x64, vẽ cộng sáng nên nền đen = trong suốt) kiểu Better Combat.
 * Đồng bộ theo attackAnim của lính (cùng nguồn với MeleeTrailRenderer, thay thế vệt cũ khi ENABLED):
 * kiếm = combo 3 nhát (chém ngang, chéo xuống, chéo lên), rìu / chùy / đao = bổ từ trên xuống + sóng chấn động đập đất, thương = đâm thẳng; kèm tia lửa trúng đòn.
 * Mặt phẳng hiệu ứng chứa trục của đòn và xoay về phía camera, nên nhìn từ trên cao (camera RTS) vẫn thấy rõ.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class MeleeFxRenderer {
    public static boolean ENABLED = true;
    private static final double RANGE = 110.0D;
    private static final Map<Entity, float[]> STATE = new WeakHashMap<>();     // {tiến độ khung trước, số đòn trong combo, tick của đòn trước}
    private static final ResourceLocation H = tex("slash_sword_h"), DOWN = tex("slash_sword_diag_down"), UP = tex("slash_sword_diag_up"),
            HEAVY = tex("slash_heavy_down"), GROUND = tex("impact_ground"), THRUST = tex("thrust_spear"), SPARK = tex("hit_sparks"), HEAVY_HIT = tex("hit_heavy");

    private MeleeFxRenderer() {}

    private static ResourceLocation tex(String n) { return new ResourceLocation(Aoe2Mod.MODID, "textures/fx/" + n + ".png"); }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (!ENABLED || event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        Vec3 cam = event.getCamera().getPosition();
        Vector3f look = event.getCamera().getLookVector();
        float pt = event.getPartialTick();
        long now = mc.level.getGameTime();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Matrix4f m = event.getPoseStack().last().pose();
        boolean any = false;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof AoeUnitEntity u) || !u.isAlive() || u.getUnit().isRanged()) continue;
            float t = u.getAttackAnim(pt);
            float[] st = STATE.computeIfAbsent(u, k -> new float[]{0.0F, 0.0F, -999.0F});
            if (t > 0.0F && st[0] <= 0.0F) {                                  // đòn mới
                st[1] = (now - st[2] > 40L) ? 0.0F : st[1] + 1.0F;
                st[2] = now;
            }
            st[0] = t;
            if (t <= 0.0F) continue;
            double x = Mth.lerp(pt, u.xo, u.getX()), y = Mth.lerp(pt, u.yo, u.getY()), z = Mth.lerp(pt, u.zo, u.getZ());
            double dx = x - cam.x, dz = z - cam.z;
            if (dx * dx + dz * dz > RANGE * RANGE) continue;
            if (Fog.active() && !Minimap.isVisible(x, z)) continue;
            String kind = com.aoe2mod.combat.MeleeStyle.kind(u);
            if (kind.equals("other")) continue;
            float yaw = Mth.rotLerp(pt, u.yBodyRotO, u.yBodyRot) * Mth.DEG_TO_RAD;
            Vector3f f = new Vector3f(-Mth.sin(yaw), 0.0F, Mth.cos(yaw));    // hướng nhìn
            Vector3f r = new Vector3f(-f.z, 0.0F, f.x);                        // bên phải của lính
            Vector3f c0 = new Vector3f((float) (x - cam.x), (float) (y - cam.y + u.getBbHeight() * 0.62D), (float) (z - cam.z));
            float scale = Mth.clamp(u.getBbHeight() / 1.95F, 0.8F, 1.6F);
            int combo = (int) st[1] % 3;
            if (kind.equals("sword")) {
                ResourceLocation tx = combo == 0 ? H : combo == 1 ? DOWN : UP;
                any |= quad(buffers, m, look, tx, frame(t, 0.22F, 1.0F), add(c0, f, 1.25F * scale), r, f, 2.9F * scale, 1.0F, true);
                any |= quad(buffers, m, look, SPARK, frame(t, 0.55F, 1.0F), add(c0, f, 1.7F * scale), r, f, 1.3F * scale, 0.9F, true);
            } else if (kind.equals("heavy")) {
                any |= quad(buffers, m, look, HEAVY, frame(t, 0.3F, 0.95F), add(c0, f, 1.35F * scale), f, r, 3.1F * scale, 1.0F, false);
                Vector3f g = new Vector3f((float) (x - cam.x), (float) (y - cam.y + 0.08D), (float) (z - cam.z));
                any |= flat(buffers, m, GROUND, frame(t, 0.55F, 1.0F), add(g, f, 1.7F * scale), 3.4F * scale);
                any |= quad(buffers, m, look, HEAVY_HIT, frame(t, 0.55F, 1.0F), add(c0, f, 1.7F * scale), r, f, 1.6F * scale, 0.9F, true);
            } else {
                any |= quad(buffers, m, look, THRUST, frame(t, 0.15F, 0.9F), add(c0, f, 1.9F * scale), f, r, 3.3F * scale, 1.0F, false);
                any |= quad(buffers, m, look, SPARK, frame(t, 0.5F, 1.0F), add(c0, f, 2.7F * scale), r, f, 1.2F * scale, 0.9F, true);
            }
        }
        if (any) buffers.endBatch();
    }

    private static Vector3f add(Vector3f a, Vector3f d, float k) { return new Vector3f(a).add(d.x * k, d.y * k, d.z * k); }

    /** Khung hình 0..7 theo tiến độ đòn trong khoảng [a, b]; -1 nếu ngoài khoảng. */
    private static int frame(float t, float a, float b) {
        if (t < a || t > b) return -1;
        return Mth.clamp((int) ((t - a) / (b - a) * 8.0F), 0, 7);
    }

    /** Mặt phẳng chứa trục `axis` (ảnh chạy theo trục này) và xoay về phía camera; `fallback` chọn chiều "lên" khi nhìn thẳng từ trên xuống. */
    private static boolean quad(MultiBufferSource.BufferSource buffers, Matrix4f m, Vector3f look, ResourceLocation tx, int fr, Vector3f c,
                                Vector3f axis, Vector3f fallback, float size, float alpha, boolean sheetAxisIsRight) {
        if (fr < 0) return false;
        Vector3f a = new Vector3f(axis).normalize();
        Vector3f n = new Vector3f(look).negate();
        n.sub(new Vector3f(a).mul(n.dot(a)));
        if (n.lengthSquared() < 1.0E-4F) n.set(0.0F, 1.0F, 0.0F);
        n.normalize();
        Vector3f u = new Vector3f(n).cross(a);                                 // trục "lên" của ảnh, nằm trong mặt phẳng
        if (Math.abs(u.y) > 0.25F) { if (u.y < 0.0F) u.negate(); }
        else if (u.dot(fallback) < 0.0F) u.negate();
        float h = size * 0.5F;
        Vector3f ax = new Vector3f(a).mul(h), uy = new Vector3f(u).mul(h);
        VertexConsumer vc = buffers.getBuffer(RenderType.eyes(tx));
        float v0 = fr / 8.0F, v1 = (fr + 1) / 8.0F;
        v(vc, m, c, ax, uy, -1, 1, 0.0F, v0, alpha);
        v(vc, m, c, ax, uy, -1, -1, 0.0F, v1, alpha);
        v(vc, m, c, ax, uy, 1, -1, 1.0F, v1, alpha);
        v(vc, m, c, ax, uy, 1, 1, 1.0F, v0, alpha);
        return true;
    }

    private static boolean flat(MultiBufferSource.BufferSource buffers, Matrix4f m, ResourceLocation tx, int fr, Vector3f c, float size) {
        if (fr < 0) return false;
        float h = size * 0.5F;
        Vector3f ax = new Vector3f(h, 0.0F, 0.0F), uy = new Vector3f(0.0F, 0.0F, h);
        VertexConsumer vc = buffers.getBuffer(RenderType.eyes(tx));
        float v0 = fr / 8.0F, v1 = (fr + 1) / 8.0F;
        v(vc, m, c, ax, uy, -1, 1, 0.0F, v0, 0.9F);
        v(vc, m, c, ax, uy, -1, -1, 0.0F, v1, 0.9F);
        v(vc, m, c, ax, uy, 1, -1, 1.0F, v1, 0.9F);
        v(vc, m, c, ax, uy, 1, 1, 1.0F, v0, 0.9F);
        return true;
    }

    private static void v(VertexConsumer vc, Matrix4f m, Vector3f c, Vector3f ax, Vector3f uy, int sx, int sy, float u, float v, float a) {
        vc.vertex(m, c.x + ax.x * sx + uy.x * sy, c.y + ax.y * sx + uy.y * sy, c.z + ax.z * sx + uy.z * sy)
                .color(1.0F, 1.0F, 1.0F, a).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(0.0F, 1.0F, 0.0F).endVertex();
    }
}

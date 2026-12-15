package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * v404: vệt vung vũ khí kiểu Better Combat cho lính cận chiến (client, bật / tắt bằng ClientConfig.meleeTrails):
 * kiếm = cung quét ngang trước ngực (đổi chiều mỗi đòn), rìu / chùy = cung bổ dọc từ trên xuống, thương = vệt đâm thẳng.
 * Vệt đi theo đúng tiến độ đòn (attackAnim) của AoeUnitModel, mờ dần về đuôi.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class MeleeTrailRenderer {
    private static final double RANGE = 96.0D;
    private static final int SEG = 10;
    private static final Map<Entity, float[]> SWING = new WeakHashMap<>();     // {tiến độ khung trước, chiều vung}

    private MeleeTrailRenderer() {}

    private static float ease(float k) {
        float c = Mth.clamp(k, 0.0F, 1.0F);
        return c * c * (3.0F - 2.0F * c);
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        if (MeleeFxRenderer.ENABLED || !com.aoe2mod.ClientConfig.MELEE_TRAILS.get()) return;      // v460: hiệu ứng sprite thay vệt cũ
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        Vec3 cam = event.getCamera().getPosition();
        float pt = event.getPartialTick();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Matrix4f m = event.getPoseStack().last().pose();
        VertexConsumer vc = null;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof AoeUnitEntity u) || !u.isAlive() || u.getUnit().isRanged()) continue;
            float t = u.getAttackAnim(pt);
            float[] sw = SWING.computeIfAbsent(u, k -> new float[]{0.0F, 1.0F});
            if (t > 0.0F && sw[0] <= 0.0F) sw[1] = -sw[1];
            sw[0] = t;
            if (t <= 0.0F) continue;
            double x = Mth.lerp(pt, u.xo, u.getX()), y = Mth.lerp(pt, u.yo, u.getY()), z = Mth.lerp(pt, u.zo, u.getZ());
            double dx = x - cam.x, dz = z - cam.z;
            if (dx * dx + dz * dz > RANGE * RANGE) continue;
            if (Fog.active() && !Minimap.isVisible(x, z)) continue;
            String kind = com.aoe2mod.combat.MeleeStyle.kind(u);
            if (kind.equals("other")) continue;
            float yaw = Mth.rotLerp(pt, u.yBodyRotO, u.yBodyRot) * Mth.DEG_TO_RAD;
            float fx = -Mth.sin(yaw), fz = Mth.cos(yaw);            // hướng nhìn
            float rx = -fz, rz = fx;                                // bên phải của lính
            float ox = (float) (x - cam.x), oy = (float) (y - cam.y + u.getBbHeight() * 0.68D), oz = (float) (z - cam.z);
            if (vc == null) vc = buffers.getBuffer(RenderType.debugQuads());
            float fade = t > 0.8F ? (1.0F - t) / 0.2F : 1.0F;
            if (kind.equals("sword")) {
                float k = t < 0.3F ? 0.0F : ease((t - 0.3F) / 0.7F);
                if (k <= 0.0F) continue;
                float head = sw[1] * Mth.lerp(k, 1.25F, -1.05F), start = sw[1] * 1.25F;
                float tail = head + sw[1] * Math.min(1.1F, Math.abs(start - head));
                for (int i = 0; i < SEG; i++) {
                    float a0 = Mth.lerp(i / (float) SEG, tail, head), a1 = Mth.lerp((i + 1) / (float) SEG, tail, head);
                    float al0 = 0.55F * fade * i / SEG, al1 = 0.55F * fade * (i + 1) / SEG;
                    arcQuad(vc, m, ox, oy, oz, fx, fz, rx, rz, a0, a1, 0.75F, 1.55F, al0, al1);
                }
            } else if (kind.equals("heavy")) {
                float k = t < 0.5F ? 0.0F : ease((t - 0.5F) / 0.5F);
                if (k <= 0.0F) continue;
                float head = Mth.lerp(k, -0.5F, 2.1F);                 // góc trong mặt phẳng dọc: 0 = thẳng lên, PI/2 = thẳng tới trước
                float tail = Math.max(-0.5F, head - 1.2F);
                float side = 0.28F;
                for (int i = 0; i < SEG; i++) {
                    float a0 = Mth.lerp(i / (float) SEG, tail, head), a1 = Mth.lerp((i + 1) / (float) SEG, tail, head);
                    float al0 = 0.6F * fade * i / SEG, al1 = 0.6F * fade * (i + 1) / SEG;
                    float bx = ox + rx * side, bz = oz + rz * side;
                    v(vc, m, bx + fx * Mth.sin(a0) * 0.8F, oy + Mth.cos(a0) * 0.8F, bz + fz * Mth.sin(a0) * 0.8F, al0);
                    v(vc, m, bx + fx * Mth.sin(a0) * 1.6F, oy + Mth.cos(a0) * 1.6F, bz + fz * Mth.sin(a0) * 1.6F, al0);
                    v(vc, m, bx + fx * Mth.sin(a1) * 1.6F, oy + Mth.cos(a1) * 1.6F, bz + fz * Mth.sin(a1) * 1.6F, al1);
                    v(vc, m, bx + fx * Mth.sin(a1) * 0.8F, oy + Mth.cos(a1) * 0.8F, bz + fz * Mth.sin(a1) * 0.8F, al1);
                }
            } else {                                                   // spear: vệt đâm thẳng
                float k = t < 0.4F ? 0.0F : ease((t - 0.4F) / 0.6F);
                if (k <= 0.0F) continue;
                float tip = 0.9F + 1.5F * k, back = Math.max(0.7F, tip - 1.1F);
                float side = 0.25F, hw = 0.07F, al = 0.6F * fade;
                float bx = ox + rx * side, bz = oz + rz * side, by = oy - 0.1F;
                // hai dải mỏng vuông góc nhau (ngang + dọc) để nhìn từ góc nào cũng thấy
                v(vc, m, bx + fx * back - rx * hw, by, bz + fz * back - rz * hw, 0.0F);
                v(vc, m, bx + fx * back + rx * hw, by, bz + fz * back + rz * hw, 0.0F);
                v(vc, m, bx + fx * tip + rx * hw, by, bz + fz * tip + rz * hw, al);
                v(vc, m, bx + fx * tip - rx * hw, by, bz + fz * tip - rz * hw, al);
                v(vc, m, bx + fx * back, by - hw, bz + fz * back, 0.0F);
                v(vc, m, bx + fx * back, by + hw, bz + fz * back, 0.0F);
                v(vc, m, bx + fx * tip, by + hw, bz + fz * tip, al);
                v(vc, m, bx + fx * tip, by - hw, bz + fz * tip, al);
            }
        }
        if (vc != null) buffers.endBatch(RenderType.debugQuads());
    }

    /** Một mảnh của cung ngang: góc a (0 = trước mặt, dương = lệch sang phải), bán kính r0..r1, hơi nghiêng theo góc. */
    private static void arcQuad(VertexConsumer vc, Matrix4f m, float ox, float oy, float oz, float fx, float fz, float rx, float rz,
                                float a0, float a1, float r0, float r1, float al0, float al1) {
        float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
        float y0 = oy + s0 * 0.12F, y1 = oy + s1 * 0.12F;
        v(vc, m, ox + (fx * c0 + rx * s0) * r0, y0, oz + (fz * c0 + rz * s0) * r0, al0 * 0.4F);
        v(vc, m, ox + (fx * c0 + rx * s0) * r1, y0, oz + (fz * c0 + rz * s0) * r1, al0);
        v(vc, m, ox + (fx * c1 + rx * s1) * r1, y1, oz + (fz * c1 + rz * s1) * r1, al1);
        v(vc, m, ox + (fx * c1 + rx * s1) * r0, y1, oz + (fz * c1 + rz * s1) * r0, al1 * 0.4F);
    }

    private static void v(VertexConsumer vc, Matrix4f m, float x, float y, float z, float a) {
        vc.vertex(m, x, y, z).color(1.0F, 0.97F, 0.88F, a).endVertex();
    }
}

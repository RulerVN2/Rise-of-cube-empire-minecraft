package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * Thanh máu trong thế giới trên đầu đơn vị đang được chọn, dùng khi màn hình chỉ huy KHÔNG mở (đóng bảng chỉ huy nhưng vẫn còn chọn).
 * Khi màn hình chỉ huy mở, nó tự vẽ thanh máu 2D (CommandScreen.drawUnitBars) nên ở đây bỏ qua để không vẽ đôi.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class UnitBars {
    private UnitBars() {}

    @SubscribeEvent
    public static void onPost(RenderLivingEvent.Post<?, ?> event) {
        Minecraft mc = Minecraft.getInstance();
        LivingEntity u = event.getEntity();
        if (UnitPortrait.drawing) return;
        if (mc.screen instanceof CommandScreen || !CommandScreen.isSelected(u.getId()) || !u.isAlive()) return;
        float hp = Math.max(0F, Math.min(1F, u.getHealth() / Math.max(1.0F, u.getMaxHealth())));
        PoseStack ps = event.getPoseStack();
        ps.pushPose();
        ps.translate(0.0D, u.getBbHeight() + 0.35D, 0.0D);
        ps.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        Matrix4f m = ps.last().pose();
        MultiBufferSource buffers = event.getMultiBufferSource();
        VertexConsumer vc = buffers.getBuffer(RenderType.debugQuads());
        float w = 0.6F, h = 0.07F, b = 0.018F;
        // các hình chữ nhật không chồng lên nhau (tránh z-fighting): 4 cạnh viền, phần máu, phần trống
        quad(vc, m, -w / 2 - b, h, w / 2 + b, h + b, 0F, 0F, 0F, 1F);
        quad(vc, m, -w / 2 - b, -b, w / 2 + b, 0F, 0F, 0F, 0F, 1F);
        quad(vc, m, w / 2, 0F, w / 2 + b, h, 0F, 0F, 0F, 1F);
        quad(vc, m, -w / 2 - b, 0F, -w / 2, h, 0F, 0F, 0F, 1F);
        int rgb = hp > 0.5F ? 0x3CCB3C : hp > 0.25F ? 0xE0C030 : 0xD83030;
        float edge = w / 2 - w * hp;                       // trục x cục bộ hướng sang trái màn hình: đầy từ +x về -x
        if (hp > 0F) quad(vc, m, edge, 0F, w / 2, h, ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F, 1F);
        if (hp < 1F) quad(vc, m, -w / 2, 0F, edge, h, 0.29F, 0.08F, 0.08F, 1F);
        if (buffers instanceof MultiBufferSource.BufferSource bs) bs.endBatch(RenderType.debugQuads());
        ps.popPose();
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float x1, float y1, float r, float g, float bl, float a) {
        vc.vertex(m, x0, y0, 0F).color(r, g, bl, a).endVertex();
        vc.vertex(m, x1, y0, 0F).color(r, g, bl, a).endVertex();
        vc.vertex(m, x1, y1, 0F).color(r, g, bl, a).endVertex();
        vc.vertex(m, x0, y1, 0F).color(r, g, bl, a).endVertex();
    }
}

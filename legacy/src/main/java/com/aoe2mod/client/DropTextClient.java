package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * v846: "+N" with an icon floating up where a villager drops resources, copying RoN (ResourcesClientEvents.floatingTexts):
 * drawn in the world, always facing the camera, 2.5 blocks high rising 1 block per second, lives 200 ticks,
 * fading (alpha = (200 - age) * 1.5 / 200, clamped 0.05..1), small text 0.05, bigger (0.075) in RTS mode.
 * Differs from RoN: age grows by ticks (RoN by frames) and the icon is the mod's resource art.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
public final class DropTextClient {
    private static final int MAX_AGE = 200;

    private static final class Entry {
        final BlockPos pos;
        final int resource;
        final String text;
        int age;
        Entry(BlockPos pos, int resource, String text) { this.pos = pos; this.resource = resource; this.text = text; }
    }

    private static final List<Entry> LIVE = new ArrayList<>();

    private DropTextClient() {}

    public static void add(BlockPos pos, int resource, int amount) {
        synchronized (LIVE) { LIVE.add(new Entry(pos, resource, "+" + amount)); }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || Minecraft.getInstance().isPaused()) return;
        synchronized (LIVE) {
            for (Entry t : LIVE) t.age++;
            LIVE.removeIf(t -> t.age > MAX_AGE);
        }
    }

    private static net.minecraft.world.item.ItemStack stackFor(int resource) {
        return new net.minecraft.world.item.ItemStack(switch (resource) {
            case 0 -> net.minecraft.world.item.Items.BEEF;
            case 1 -> net.minecraft.world.item.Items.OAK_LOG;
            case 2 -> net.minecraft.world.item.Items.RAW_GOLD;
            default -> net.minecraft.world.item.Items.COBBLESTONE;
        });
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent evt) {
        if (evt.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        synchronized (LIVE) {
            if (LIVE.isEmpty()) return;
            PoseStack pose = evt.getPoseStack();
            Camera cam = mc.getEntityRenderDispatcher().camera;
            Vec3 cp = cam.getPosition();
            MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
            Font font = mc.font;
            for (Entry t : LIVE) {
                float age = t.age + evt.getPartialTick();
                pose.pushPose();
                pose.translate(t.pos.getX() + 0.5D - cp.x, t.pos.getY() - cp.y + 2.5D + age / 20.0D, t.pos.getZ() + 0.5D - cp.z);
                pose.mulPose(Axis.YP.rotationDegrees(-cam.getYRot()));
                pose.mulPose(Axis.XP.rotationDegrees(cam.getXRot()));
                float s = RtsCamera.active ? 0.075F : 0.05F;
                pose.scale(-s, -s, s);
                float alpha = Math.max(0.05F, Math.min(1.0F, (MAX_AGE - age) * 1.5F / MAX_AGE));
                int a = (int) (0xFF * alpha);
                int textCol = 0x00FFFFFF | (a << 24);
                int bgCol = (int) (mc.options.getBackgroundOpacity(0.25F) * 255.0F * alpha) << 24;
                int w = font.width(t.text);
                float icon = 9.0F;
                float x0 = -(w + 3 + icon) / 2.0F;
                font.drawInBatch(Component.literal(t.text), x0, 0, textCol, false, pose.last().pose(), buf, Font.DisplayMode.NORMAL, bgCol, LightTexture.FULL_BRIGHT);
                // v856: like RoN and the resource bar: draw the vanilla item (wood = oak log, gold = raw gold), not hand art
                float ix = x0 + w + 3, iy = -0.5F;
                pose.pushPose();
                pose.translate(ix + icon / 2.0F, iy + icon / 2.0F, 0.0F);
                pose.scale(icon, -icon, 0.01F);
                mc.getItemRenderer().renderStatic(stackFor(t.resource), net.minecraft.world.item.ItemDisplayContext.GUI,
                        LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, pose, buf, mc.level, 0);
                pose.popPose();
                pose.popPose();
            }
            buf.endBatch();
        }
    }
}

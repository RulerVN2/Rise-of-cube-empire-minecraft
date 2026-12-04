package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * v654: cỡ HUD khi ở camera RTS. Người chơi 1080p mặc định GUI scale 4 nên HUD và chú thích rất to; ở camera RTS ta giới hạn GUI scale tối đa
 * (mặc định 2, chỉnh trong cài đặt) và trả lại đúng tùy chọn của người chơi khi rời camera RTS, thoát thế giới hoặc đóng game.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
public final class HudScale {
    private HudScale() {}

    /** null = chưa đổi; khác null = giá trị tùy chọn guiScale gốc của người chơi (0 = tự động). */
    private static Integer original;

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        int cap = ClientConfig.HUD_MAX_SCALE.get();
        boolean want = mc.level != null && RtsCamera.active && cap > 0;
        if (want) {
            if (original == null) {
                int cur = mc.options.guiScale().get();
                int eff = mc.getWindow().getGuiScale() > 0 ? (int) mc.getWindow().getGuiScale() : cur;
                if (eff <= cap) return;                                            // đã nhỏ hơn mức giới hạn: không đụng tới
                original = cur;
                apply(mc, cap);
            } else if (mc.options.guiScale().get() != cap && (int) mc.getWindow().getGuiScale() > cap) {
                apply(mc, cap);                                                    // người chơi đổi cấu hình giữa chừng
            }
        } else if (original != null) {
            int back = original;
            original = null;
            apply(mc, back);
        }
    }

    private static void apply(Minecraft mc, int scale) {
        mc.options.guiScale().set(scale);
        mc.resizeDisplay();
    }
}

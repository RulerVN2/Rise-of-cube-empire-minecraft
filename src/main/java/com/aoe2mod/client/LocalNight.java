package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * v651: đêm cục bộ của Horde (như Reign of Nether): chỉ chỉnh giờ ở client. Server luôn giữ giữa trưa; khi camera (hoặc người chơi) ở trong vùng Gloom của Horde,
 * giờ của client trượt về nửa đêm (ánh trăng vẫn đủ sáng để nhìn), ra khỏi vùng thì trượt lại về trưa.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
public final class LocalNight {
    private LocalNight() {}

    private static volatile List<int[]> zones = new ArrayList<>();
    private static double cur = Double.NaN;

    public static void set(List<int[]> z) { zones = new ArrayList<>(z); }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel lv = mc.level;
        if (lv == null) { cur = Double.NaN; return; }
        List<int[]> list = zones;
        double x, z;
        if (RtsCamera.active) { x = RtsCamera.focusX(); z = RtsCamera.focusZ(); }
        else if (mc.player != null) { x = mc.player.getX(); z = mc.player.getZ(); }
        else return;
        cur = com.aoe2mod.game.LocalNightRules.step(cur, !list.isEmpty(), com.aoe2mod.game.LocalNightRules.inside(list, x, z));
        if (!Double.isNaN(cur)) lv.getLevelData().setDayTime((long) cur);
    }
}

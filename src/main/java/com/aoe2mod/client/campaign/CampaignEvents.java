package com.aoe2mod.client.campaign;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Nút "Campaign" cạnh nút Singleplayer ở menu chính; xóa phiên chiến dịch khi thoát thế giới. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class CampaignEvents {
    private CampaignEvents() {}

    /** v739: Campaign tạm ẩn khỏi menu chính cho bản beta (giữ nguyên code, đặt true để bật lại). */
    public static final boolean ENABLED = false;

    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post event) {
        if (!ENABLED || !(event.getScreen() instanceof TitleScreen title)) return;
        event.addListener(Button.builder(Component.translatable("screen.aoe2.campaign.button"),
                b -> Minecraft.getInstance().setScreen(new CampaignScreen(title))).bounds(title.width / 2 + 104, title.height / 4 + 48, 78, 20).build());
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        CampaignSession.clear();
    }

    /** Server báo kết thúc kịch bản (hành động "result"): hiện màn Thắng / Thua. */
    public static void onResult(boolean win, String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        mc.setScreen(new ResultScreen(win, text));
    }
}

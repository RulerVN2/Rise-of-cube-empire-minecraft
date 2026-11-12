package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Tắt hẳn bảng hướng dẫn của Minecraft ("Move with W, A, S and D / Jump with Space"): vô nghĩa trong chế độ RTS và che màn hình. */
public final class NoTutorial {
    private static boolean cloudsDone;

    private NoTutorial() {}

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class Events {
        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null && mc.options.tutorialStep != TutorialSteps.NONE) mc.getTutorial().setStep(TutorialSteps.NONE);
            if (mc.level != null && !cloudsDone) {                      // mây tắt mặc định: một lần mỗi lần mở game (sau đó bạn bật lại trong Video Settings thì giữ nguyên)
                cloudsDone = true;
                if (mc.options.cloudStatus().get() != net.minecraft.client.CloudStatus.OFF) {
                    mc.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
                    mc.options.save();
                }
            }
        }
    }
}

package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Turn off Minecraft's tutorial ("Move with W, A, S and D / Jump with Space"): meaningless in RTS mode and covers the screen. */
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
            if (mc.level != null && !cloudsDone) {                      // clouds off by default: once per game launch (turning them on again in Video Settings sticks)
                cloudsDone = true;
                if (mc.options.cloudStatus().get() != net.minecraft.client.CloudStatus.OFF) {
                    mc.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
                    mc.options.save();
                }
            }
        }
    }
}

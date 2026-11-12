package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.play.PlayStyle;
import com.aoe2mod.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * v301: nhạc nền của trận (match_start) phát LẶP LẠI trong suốt trận RTS. Tự dừng khi trận kết thúc, về lobby hoặc thoát thế giới.
 * Chỉnh âm lượng bằng thanh "Music" trong Options > Music & Sounds.
 */
public final class MatchMusic {
    private static Loop current;
    private static int idle;

    private MatchMusic() {}

    private static final class Loop extends AbstractTickableSoundInstance {
        Loop() {
            super(ModSounds.MATCH_START.get(), SoundSource.MUSIC, RandomSource.create());
            this.looping = true;
            this.delay = 0;
            this.volume = 1.0F;
            this.relative = true;                                  // nghe như nhạc nền, không theo vị trí
            this.attenuation = SoundInstance.Attenuation.NONE;
        }

        @Override
        public void tick() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || !shouldPlay()) stop();
        }
    }

    private static boolean shouldPlay() {
        return PlayStyle.client == PlayStyle.RTS && ClientMatch.known && ClientMatch.state == 1;
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class Events {
        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null || !shouldPlay()) { current = null; idle = 0; return; }
            boolean live = current != null && !current.isStopped() && mc.getSoundManager().isActive(current);
            idle = live ? 0 : idle + 1;
            if (current == null || current.isStopped() || idle > 60) {          // chờ ~3 giây trước khi coi là mất tiếng (isActive trễ vài tick lúc mới phát)
                current = new Loop();
                idle = 0;
                mc.getSoundManager().play(current);
            }
        }
    }
}

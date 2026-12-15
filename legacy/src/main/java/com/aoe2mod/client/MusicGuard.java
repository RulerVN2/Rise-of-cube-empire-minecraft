package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.play.PlayStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Trong thế giới RTS không để nhạc nền Minecraft chạy (v886: nhạc match_start cũ đã gỡ, nên trận chỉ còn hiệu ứng âm thanh):
 * mọi âm thanh nguồn MUSIC không thuộc mod này bị chặn, và bản nhạc vanilla đang phát dở bị dừng ngay.
 * Đĩa nhạc (nguồn RECORDS) và âm thanh môi trường không bị ảnh hưởng.
 */
public final class MusicGuard {
    private MusicGuard() {}

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class Events {
        @SubscribeEvent
        public static void onPlay(PlaySoundEvent event) {
            var snd = event.getSound();
            if (snd == null || PlayStyle.client != PlayStyle.RTS) return;
            if (snd.getSource() == SoundSource.MUSIC && !Aoe2Mod.MODID.equals(snd.getLocation().getNamespace())) event.setSound(null);
        }

        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END || PlayStyle.client != PlayStyle.RTS) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;
            mc.getMusicManager().stopPlaying();            // dừng bản nhạc vanilla đang phát dở (bản của mod không đi qua MusicManager nên không bị dừng)
        }
    }
}

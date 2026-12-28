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
 * In the RTS world don't let Minecraft background music play (v886: the old match_start track removed, so a match has only sound effects):
 * every MUSIC source sound not from this mod is blocked, and a playing vanilla track is stopped at once.
 * Music discs (RECORDS source) and ambient sounds are unaffected.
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
            mc.getMusicManager().stopPlaying();            // stop the playing vanilla track (the mod's track doesn't go through MusicManager so isn't stopped)
        }
    }
}

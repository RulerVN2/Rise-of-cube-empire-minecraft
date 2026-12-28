package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.network.ModNetwork;
import com.aoe2mod.play.PlayStyleData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/** Sync the play style to newcomers. v507: only RTS left, the /aoe2 style command removed. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class PlayStyleEvents {
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp),
                    new ModNetwork.SyncPlayStyle(PlayStyleData.get(sp.server).current().ordinal()));
        }
    }
}

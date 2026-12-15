package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.game.LocalNightRules;
import com.aoe2mod.network.ModNetwork;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/**
 * v815: RoN day / night. The vanilla day cycle runs (20 minutes a day); undead units burn in daylight outside night sources (GloomZone).
 * Crossing dusk (12500) and dawn (500) is announced to everyone with RoN's wolf howl and rooster (TimeServerEvents.onWorldTick).
 * (Before v815 the mod kept the sky at noon forever.)
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class DaylightEvents {
    private static long lastTime = -1L;

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        if (server instanceof net.minecraft.gametest.framework.GameTestServer) {        // automated tests: frozen midnight so fights are not decided by sunburn
            server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            for (ServerLevel l : server.getAllLevels()) l.setDayTime(LocalNightRules.MIDNIGHT);
        } else server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(true, server);
        lastTime = -1L;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel l) || l.dimension() != ServerLevel.OVERWORLD) return;
        long now = LocalNightRules.norm(l.getDayTime());
        if (lastTime >= 0) {
            if (lastTime <= LocalNightRules.DUSK && now > LocalNightRules.DUSK) ModNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), new ModNetwork.DayNight(false));
            else if (lastTime <= LocalNightRules.DAWN && now > LocalNightRules.DAWN) ModNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), new ModNetwork.DayNight(true));
        }
        lastTime = now;
    }
}

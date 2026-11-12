package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Như AoE2: không có ban đêm. Tắt chu kỳ ngày đêm và giữ trời luôn ở buổi trưa sáng. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class DaylightEvents {
    private static final long NOON = 6000L;

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
        for (ServerLevel l : server.getAllLevels()) l.setDayTime(NOON);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel l)) return;
        if (l.getGameTime() % 100 != 0 || l.dimension() != ServerLevel.OVERWORLD) return;
        long t = Math.floorMod(l.getDayTime(), 24000L);
        if (t > 11000L && t < 23500L) l.setDayTime(l.getDayTime() - t + 24000L + NOON);  // /time set night, ngủ... => về trưa
        if (l.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT))
            l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, l.getServer());
    }
}

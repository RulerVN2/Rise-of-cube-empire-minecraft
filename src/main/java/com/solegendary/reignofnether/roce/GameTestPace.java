package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Only on the GameTest server. It ticks as fast as it can (hundreds of ticks a second) while chunks still load in real time, so a unit that walked or spawned into a
 *  chunk could stand unticked for hundreds of test ticks (Camel Rider "froze" at tickCount 424 for 235 ticks). While a unit waits for its chunk, give the loader real time. */
@Mod.EventBusSubscriber(modid = "reignofnether")
public final class GameTestPace {
    private GameTestPace() {}

    private static final int SLEEP_MS = 10;
    /** never hold up a run for more than this in total */
    private static int budgetMs = 30_000;

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent evt) {
        if (evt.phase != TickEvent.Phase.END || budgetMs <= 0 || !(evt.getServer() instanceof GameTestServer)) return;
        var level = evt.getServer().overworld();
        for (Entity e : level.getAllEntities()) {
            if (!(e instanceof Unit) || level.isPositionEntityTicking(e.blockPosition())) continue;
            budgetMs -= SLEEP_MS;
            try { Thread.sleep(SLEEP_MS); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            if (budgetMs <= 0) com.mojang.logging.LogUtils.getLogger().warn("GameTestPace: waited 30 s for chunks, not waiting any more");
            return;
        }
    }
}

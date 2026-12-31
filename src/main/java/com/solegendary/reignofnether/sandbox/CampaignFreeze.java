package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.roce.MapRestore;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * ROCE: campaign setup mode. Time stands still in the overworld while a map is being laid out: nothing but the players
 * moves, fights, trains or burns, and the sun stays where it is. It never outlives the server, and a match ends it.
 */
@Mod.EventBusSubscriber(modid = ReignOfNether.MOD_ID)
public class CampaignFreeze {
    private static boolean on = false;
    private static boolean daylight = true;        // the gamerule as it was
    private static int randomTicks = 3;
    private static String owner = null;            // the sandbox player who asked for it
    private static int ticks = 0;

    public static boolean frozen() { return on && !MapRestore.recording(); }

    /** asked by the mixin for every entity about to tick */
    public static boolean holds(Level level, Entity entity) {
        if (!frozen() || level.dimension() != Level.OVERWORLD || entity instanceof Player || entity.hasExactlyOnePlayerPassenger())
            return false;
        return !(entity instanceof LivingEntity living && living.isDeadOrDying());     // the dead may still fall
    }

    public static void set(MinecraftServer server, boolean freeze, String player) {
        if (freeze == on) return;
        var rule = server.overworld().getGameRules().getRule(GameRules.RULE_DAYLIGHT);
        if (freeze) {
            daylight = rule.get();
            rule.set(false, server);
            var growth = server.overworld().getGameRules().getRule(GameRules.RULE_RANDOMTICKING);
            randomTicks = growth.get();
            growth.set(0, server);                          // no fire spreading, nothing growing
        } else {
            rule.set(daylight, server);
            server.overworld().getGameRules().getRule(GameRules.RULE_RANDOMTICKING).set(randomTicks, server);
        }
        on = freeze;
        owner = freeze ? player : null;
    }

    /** the player who froze time has left the sandbox: let it run again */
    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent evt) {
        if (evt.phase != TickEvent.Phase.END || !on || owner == null || ++ticks % 40 != 0) return;
        if (!SandboxServer.isSandboxPlayer(owner) || evt.getServer().getPlayerList().getPlayerByName(owner) == null)
            set(evt.getServer(), false, null);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent evt) { set(evt.getServer(), false, null); }
}

package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.game.MatchControl;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

/**
 * Multiplayer match (MatchControl): countdown, long disconnect surrenders, clearing old match things, and commands:
 * /aoe2 lobby (open the lobby), /aoe2 start [force] (host), /aoe2 slot &lt;player&gt; &lt;slot&gt; (host, join mid-match),
 * /aoe2 newgame (host).
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class MatchEvents {
    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) MatchControl.tick(server);
    }

    /** v902 (RoN PlayerServerEvents.onServerStarted): turn off elytra movement checks like RoN, so multiplayer doesn't rubber-band. */
    @SubscribeEvent
    public static void onServerStarted(net.minecraftforge.event.server.ServerStartedEvent event) {
        event.getServer().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DISABLE_ELYTRA_MOVEMENT_CHECK).set(true, event.getServer());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) MatchControl.onLogout(sp);
    }

    /** Soldiers / villagers / trade carts: record the match generation, or clear if from the match before /aoe2 newgame. */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        var e = event.getEntity();
        if (e instanceof com.aoe2mod.entity.AoeUnitEntity || e instanceof com.aoe2mod.entity.VillagerUnit || e instanceof com.aoe2mod.entity.TradeCartEntity)
            MatchControl.stampEntity(e);
        com.aoe2mod.game.ScenarioData.tryAdopt(e);
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("aoe2")
                .then(Commands.literal("lobby").executes(c -> lobby(c.getSource())))
                .then(Commands.literal("start").executes(c -> start(c.getSource(), false))
                        .then(Commands.literal("force").executes(c -> start(c.getSource(), true))))
                .then(Commands.literal("slot").then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("slot", IntegerArgumentType.integer(1, com.aoe2mod.game.MatchData.MAX_SLOTS))
                                .executes(c -> slot(c.getSource(), EntityArgument.getPlayer(c, "player"), IntegerArgumentType.getInteger(c, "slot"))))))
                .then(Commands.literal("difficulty").then(Commands.argument("level", IntegerArgumentType.integer(0, 2))
                        .executes(c -> difficulty(c.getSource(), IntegerArgumentType.getInteger(c, "level")))))
                .then(Commands.literal("objectives").executes(c -> objectives(c.getSource())))
                .then(Commands.literal("win").requires(c -> c.hasPermission(2)).executes(c -> {      // v698: cheat to test the victory screen / Play again
                    int n = com.aoe2mod.game.DefeatData.cheatWin(c.getSource().getPlayerOrException());
                    if (n == 0) c.getSource().sendFailure(Component.literal("No opponents are playing."));
                    return n;
                }))
                .then(Commands.literal("newgame").executes(c -> newGame(c.getSource()))));
    }

    /** /aoe2 difficulty <0 Easy | 1 Normal | 2 Hard>: choose the difficulty for scenario triggers (set before Start). */
    private static int difficulty(CommandSourceStack src, int level) {
        if (!hostOrOp(src)) { src.sendFailure(Component.translatable("message.aoe2.lobby.host_only")); return 0; }
        com.aoe2mod.game.ScenarioState st = com.aoe2mod.game.ScenarioState.get(src.getServer());
        st.difficulty = level; st.setDirty();
        src.sendSuccess(() -> Component.literal("Scenario difficulty: " + new String[]{"Easy", "Normal", "Hard"}[level]), false);
        return 1;
    }

    /** /aoe2 objectives: list the scenario objectives. */
    private static int objectives(CommandSourceStack src) {
        com.aoe2mod.game.ScenarioState st = com.aoe2mod.game.ScenarioState.get(src.getServer());
        if (st.objectives.isEmpty()) { src.sendSuccess(() -> Component.literal("No objectives yet."), false); return 1; }
        for (var e : st.objectives.entrySet()) {
            String mark = e.getValue().state == 1 ? "✔ " : e.getValue().state == 2 ? "✘ " : "➤ ";
            src.sendSuccess(() -> Component.literal(mark + e.getValue().text), false);
        }
        return 1;
    }

    private static boolean hostOrOp(CommandSourceStack src) {
        if (src.hasPermission(2)) return true;
        return src.getEntity() instanceof ServerPlayer p && MatchControl.isHost(p);
    }

    private static int lobby(CommandSourceStack src) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        if (!MatchControl.active(src.getServer())) {
            src.sendFailure(Component.translatable("message.aoe2.lobby.no_arabia"));
            return 0;
        }
        MatchControl.sync(p, true);
        return 1;
    }

    private static int start(CommandSourceStack src, boolean force) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        if (!MatchControl.inLobby(src.getServer())) {
            src.sendFailure(Component.translatable("message.aoe2.lobby.not_lobby"));
            return 0;
        }
        if (!MatchControl.isHost(p)) {
            src.sendFailure(Component.translatable("message.aoe2.lobby.host_only"));
            return 0;
        }
        return MatchControl.tryStart(p, force) ? 1 : 0;
    }

    private static int slot(CommandSourceStack src, ServerPlayer target, int slot) {
        if (!hostOrOp(src)) {
            src.sendFailure(Component.translatable("message.aoe2.lobby.host_only"));
            return 0;
        }
        String err = MatchControl.seatLate(src.getServer(), target, slot - 1);
        if (err != null) {
            src.sendFailure(Component.translatable(err));
            return 0;
        }
        return 1;
    }

    private static int newGame(CommandSourceStack src) {
        if (!hostOrOp(src)) {
            src.sendFailure(Component.translatable("message.aoe2.lobby.host_only"));
            return 0;
        }
        if (!MatchControl.active(src.getServer())) {
            src.sendFailure(Component.translatable("message.aoe2.lobby.no_arabia"));
            return 0;
        }
        MatchControl.newGame(src.getServer());
        return 1;
    }
}

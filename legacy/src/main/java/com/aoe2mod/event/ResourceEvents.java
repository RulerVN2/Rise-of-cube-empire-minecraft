package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.economy.GatherRates;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;

/** Thu hoạch tài nguyên của người chơi, đồng bộ HUD, lệnh /resources. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class ResourceEvents {

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player == null || player.isCreative()) return;   // creative không tính tài nguyên (dùng /resources add để test)
        if (event.getState().getBlock() instanceof com.aoe2mod.block.DepositBlock deposit) {
            event.setCanceled(true);                  // bãi tài nguyên không bị phá: chỉ lấy dần trữ lượng
            int got = com.aoe2mod.block.DepositBlock.harvest(player.level(), event.getPos());
            if (got > 0) ResourceData.add(player, deposit.kind.type.credited(), got);
            return;
        }
        GatherRates.Gain gain = GatherRates.forBlock(event.getState());
        if (gain != null) ResourceData.add(player, gain.type().credited(), gain.amount());
    }

    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        GatherRates.Gain gain = GatherRates.forKill(event.getEntity().getType());
        if (gain != null) ResourceData.add(player, gain.type().credited(), gain.amount());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) { ResourceData.sync(event.getEntity()); }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) { ResourceData.sync(event.getEntity()); }

    @SubscribeEvent
    public static void onChangeDim(PlayerEvent.PlayerChangedDimensionEvent event) { ResourceData.sync(event.getEntity()); }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) { ResourceData.copy(event.getOriginal(), event.getEntity()); }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("resources")
                .executes(ctx -> show(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                .then(Commands.literal("get")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> show(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("add").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.players())
                                .then(Commands.argument("type", StringArgumentType.word()).suggests(TYPES)
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(-ResourceData.MAX, ResourceData.MAX))
                                                .executes(ctx -> change(ctx.getSource(), EntityArgument.getPlayers(ctx, "player"),
                                                        StringArgumentType.getString(ctx, "type"),
                                                        IntegerArgumentType.getInteger(ctx, "amount"), false))))))
                .then(Commands.literal("set").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.players())
                                .then(Commands.argument("type", StringArgumentType.word()).suggests(TYPES)
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0, ResourceData.MAX))
                                                .executes(ctx -> change(ctx.getSource(), EntityArgument.getPlayers(ctx, "player"),
                                                        StringArgumentType.getString(ctx, "type"),
                                                        IntegerArgumentType.getInteger(ctx, "amount"), true)))))));
    }

    private static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> TYPES =
            (c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(ResourceType.values()).map(ResourceType::key), b);

    private static int show(CommandSourceStack src, ServerPlayer target) {
        src.sendSuccess(() -> Component.translatable("message.aoe2.resources.show", target.getDisplayName(),
                ResourceData.get(target, ResourceType.FOOD), ResourceData.get(target, ResourceType.WOOD),
                ResourceData.get(target, ResourceType.GOLD), ResourceData.get(target, ResourceType.STONE)), false);
        return 1;
    }

    private static int change(CommandSourceStack src, java.util.Collection<ServerPlayer> players, String typeKey, int amount, boolean set) {
        ResourceType type = ResourceType.byKey(typeKey);
        if (type == null) {
            src.sendFailure(Component.translatable("message.aoe2.resources.unknown", typeKey));
            return 0;
        }
        for (ServerPlayer p : players) {
            if (set) ResourceData.set(p, type, amount); else ResourceData.add(p, type, amount);
        }
        src.sendSuccess(() -> Component.translatable("message.aoe2.resources.changed", players.size(),
                Component.translatable("resource.aoe2." + type.key()), amount), true);
        return players.size();
    }
}

package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.civ.Civ;
import com.aoe2mod.civ.CivData;
import com.aoe2mod.network.ModNetwork;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;

/** Chọn nền văn minh: tự mở bảng khi vào thế giới lần đầu, áp lại bonus khi đăng nhập/hồi sinh, lệnh /civ. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class CivEvents {

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (CivData.getCiv(player) == null) {
            if (!com.aoe2mod.game.MatchControl.active(player.server)) ModNetwork.openCivScreen(player);   // map Arabia: chọn civ trong phòng chờ
        }
        else { CivData.applyPlayerBonuses(player); com.aoe2mod.civ.TeamBonus.remember(player.getUUID(), CivData.getCiv(player).id); }
        com.aoe2mod.civ.TeamColors.apply(player);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        CivData.copy(event.getOriginal(), event.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        CivData.applyPlayerBonuses(event.getEntity());
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("civ")
                .executes(ctx -> {                                   // /civ: mở bảng chọn
                    ModNetwork.openCivScreen(ctx.getSource().getPlayerOrException());
                    return 1;
                })
                .then(Commands.literal("set")                         // /civ set <civ>
                        .then(Commands.argument("civ", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(Civ.values()).map(v -> v.id), b))
                                .executes(ctx -> {
                                    CommandSourceStack src = ctx.getSource();
                                    String id = StringArgumentType.getString(ctx, "civ");
                                    Civ civ = Civ.byId(id);
                                    if (civ == null) {
                                        src.sendFailure(Component.translatable("message.aoe2.civ.unknown", id));
                                        return 0;
                                    }
                                    ServerPlayer player = src.getPlayerOrException();
                                    CivData.setCiv(player, civ);
                                    src.sendSuccess(() -> Component.translatable("message.aoe2.civ.chosen",
                                            Component.translatable("civ.aoe2." + civ.id)), false);
                                    return 1;
                                })))
                .then(Commands.literal("reset")                       // /civ reset <người chơi> (OP)
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                    CivData.reset(target);
                                    ctx.getSource().sendSuccess(() -> Component.translatable(
                                            "message.aoe2.civ.reset", target.getDisplayName()), true);
                                    ModNetwork.openCivScreen(target);
                                    return 1;
                                }))));
    }
}

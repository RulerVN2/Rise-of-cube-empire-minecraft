package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.network.ModNetwork;
import com.aoe2mod.play.PlayStyle;
import com.aoe2mod.play.PlayStyleData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/** Lệnh /aoe2 style [adventure|rts] và đồng bộ cách chơi cho người mới vào. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class PlayStyleEvents {
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp),
                    new ModNetwork.SyncPlayStyle(PlayStyleData.get(sp.server).current().ordinal()));
        }
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        var style = Commands.literal("style").executes(ctx -> report(ctx.getSource()));
        for (PlayStyle s : PlayStyle.values()) {
            style = style.then(Commands.literal(s.key).requires(src -> src.hasPermission(2)).executes(ctx -> {
                if (com.aoe2mod.game.MatchControl.playing(ctx.getSource().getServer())) {      // ván đã bắt đầu: cách chơi đã chốt ở phòng chờ
                    ctx.getSource().sendFailure(Component.translatable("message.aoe2.style.locked"));
                    return 0;
                }
                PlayStyleData.set(ctx.getSource().getServer(), s);
                ctx.getSource().sendSuccess(() -> Component.translatable("message.aoe2.style.set",
                        Component.translatable("style.aoe2." + s.key)), true);
                return 1;
            }));
        }
        event.getDispatcher().register(Commands.literal("aoe2").then(style));
    }

    private static int report(CommandSourceStack src) {
        PlayStyle cur = PlayStyleData.get(src.getServer()).current();
        src.sendSuccess(() -> Component.translatable("message.aoe2.style.current", Component.translatable("style.aoe2." + cur.key)), false);
        return 1;
    }
}

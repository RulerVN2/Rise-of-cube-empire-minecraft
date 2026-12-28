package com.solegendary.reignofnether.roce;

import com.mojang.brigadier.context.CommandContext;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** PROTOTYPE: /roce-ship puts a test ship of yours on the nearest water, /roce-ship enemy one that belongs to "Enemy". */
@Mod.EventBusSubscriber(modid = ReignOfNether.MOD_ID)
public class ShipPrototypeCommand {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent evt) {
        evt.getDispatcher().register(Commands.literal("roce-ship").requires(s -> s.hasPermission(2))
                .executes(c -> spawn(c, c.getSource().getPlayerOrException().getName().getString()))
                .then(Commands.literal("enemy").executes(c -> spawn(c, "Enemy"))));
    }

    private static int spawn(CommandContext<CommandSourceStack> c, String owner) {
        var level = c.getSource().getLevel();
        BlockPos from = BlockPos.containing(c.getSource().getPosition());
        // a throwaway ship answers where the nearest water is that a hull fits in
        ShipPrototype probe = EntityRegistrar.SHIP_PROTOTYPE.get().create(level);
        BlockPos water = null;
        for (int down = 0; water == null && down <= 60; down += 6) water = probe.nearestWater(from.below(down));
        if (water == null) {
            c.getSource().sendFailure(Component.literal("No water at least 3 x 3 wide within 8 blocks of you."));
            return 0;
        }
        UnitServerEvents.spawnMob(EntityRegistrar.SHIP_PROTOTYPE.get(), level, water.above(), owner);
        return 1;
    }
}

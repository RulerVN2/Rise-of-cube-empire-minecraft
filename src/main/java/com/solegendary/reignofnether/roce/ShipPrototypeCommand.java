package com.solegendary.reignofnether.roce;

import com.mojang.brigadier.context.CommandContext;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** PROTOTYPE: /roce-ship <hull> (see ShipPrototype.Hull) puts a test ship of yours on the nearest water; add "enemy" for one of "Enemy". */
@Mod.EventBusSubscriber(modid = ReignOfNether.MOD_ID)
public class ShipPrototypeCommand {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent evt) {
        var root = Commands.literal("roce-ship").requires(s -> s.hasPermission(2));
        for (var hull : ShipPrototype.Hull.values()) {
            String name = hull.name().toLowerCase(java.util.Locale.ROOT);
            root.then(Commands.literal(name).executes(c -> spawn(c, hull, c.getSource().getPlayerOrException().getName().getString()))
                    .then(Commands.literal("enemy").executes(c -> spawn(c, hull, "Enemy"))));
        }
        evt.getDispatcher().register(root);
    }

    /** units aboard a transport cannot be hurt; they die only if the ship does */
    @SubscribeEvent
    public static void shelterPassengers(net.minecraftforge.event.entity.living.LivingAttackEvent evt) {
        if (evt.getEntity().getVehicle() instanceof ShipPrototype) evt.setCanceled(true);
        // only a ship's weapons reach a submarine under water
        if (evt.getEntity() instanceof ShipPrototype ship && ship.isSubmerged()
                && evt.getSource().getEntity() != null && !(evt.getSource().getEntity() instanceof ShipPrototype)) evt.setCanceled(true);
    }

    public static EntityType<ShipPrototype> type(ShipPrototype.Hull hull) {
        return switch (hull) {
            case TRANSPORT -> EntityRegistrar.SHIP_TRANSPORT.get();
            case PIERCER -> EntityRegistrar.SHIP_PIERCER.get();
            case STEAM_CANNON -> EntityRegistrar.SHIP_STEAM_CANNON.get();
            case ANCHOR_CARRACK -> EntityRegistrar.SHIP_ANCHOR_CARRACK.get();
            case PIRATE_TRANSPORT -> EntityRegistrar.SHIP_PIRATE_TRANSPORT.get();
            case FLAME_WARCOG -> EntityRegistrar.SHIP_FLAME_WARCOG.get();
            case CATAPULT_GALLEON -> EntityRegistrar.SHIP_CATAPULT_GALLEON.get();
            case RAVEN_LONGBOAT -> EntityRegistrar.SHIP_RAVEN_LONGBOAT.get();
            case DARK_TRANSPORT -> EntityRegistrar.SHIP_DARK_TRANSPORT.get();
            case MONSTER_CANOE -> EntityRegistrar.SHIP_MONSTER_CANOE.get();
            case ZOMBIE_SIEGE_SHIP -> EntityRegistrar.SHIP_ZOMBIE_SIEGE_SHIP.get();
            case BONE_RAM -> EntityRegistrar.SHIP_BONE_RAM.get();
            case NETHER_TRANSPORT -> EntityRegistrar.SHIP_NETHER_TRANSPORT.get();
            case LAVA_GHAST -> EntityRegistrar.SHIP_LAVA_GHAST.get();
            case OBSIDIAN_WARSHIP -> EntityRegistrar.SHIP_OBSIDIAN_WARSHIP.get();
            case BASTION_FORK -> EntityRegistrar.SHIP_BASTION_FORK.get();
            case ANCIENT_TRANSPORT -> EntityRegistrar.SHIP_ANCIENT_TRANSPORT.get();
            case TRIREME -> EntityRegistrar.SHIP_TRIREME.get();
            case DROMON -> EntityRegistrar.SHIP_DROMON.get();
            case FIRE_GALLEY -> EntityRegistrar.SHIP_FIRE_GALLEY.get();
            case STEAM_SUBMARINE -> EntityRegistrar.SHIP_STEAM_SUBMARINE.get();
            case RAIDER_FLAGSHIP -> EntityRegistrar.SHIP_RAIDER_FLAGSHIP.get();
            case WITCH_DESTROYER -> EntityRegistrar.SHIP_WITCH_DESTROYER.get();
            case NETHER_CRUISER -> EntityRegistrar.SHIP_NETHER_CRUISER.get();
            case ANCIENT_CARAVEL -> EntityRegistrar.SHIP_ANCIENT_CARAVEL.get();
        };
    }

    /** the nearest water this hull fits in, looking down from a point; null if there is none */
    public static BlockPos waterFor(net.minecraft.server.level.ServerLevel level, ShipPrototype.Hull hull, BlockPos from) {
        ShipPrototype probe = type(hull).create(level);     // a throwaway ship answers where a hull fits
        BlockPos water = null;
        for (int down = 0; water == null && down <= 60; down += 6) water = probe.nearestWater(from.below(down));
        return water;
    }

    private static int spawn(CommandContext<CommandSourceStack> c, ShipPrototype.Hull hull, String owner) {
        var level = c.getSource().getLevel();
        BlockPos from = BlockPos.containing(c.getSource().getPosition());
        BlockPos water = waterFor(level, hull, from);
        if (water == null) {
            c.getSource().sendFailure(Component.literal("No water at least 5 x 5 wide within 8 blocks of you."));
            return 0;
        }
        UnitServerEvents.spawnMob(type(hull), level, water.above(), owner);
        return 1;
    }
}

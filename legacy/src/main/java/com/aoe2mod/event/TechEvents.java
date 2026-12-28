package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.tech.PlayerTechData;
import com.aoe2mod.tech.Techs;
import com.aoe2mod.tech.UnitUpgrades;
import com.aoe2mod.unit.UnitType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Sync Age/tech on world join, and late upgrades for soldiers loaded/appearing whose owner already has the tech. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class TechEvents {
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) PlayerTechData.sync(sp);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof AoeUnitEntity unit)) return;
        MinecraftServer server = event.getLevel().getServer();
        if (server == null || unit.getOwnerUUID().isEmpty()) return;
        String now = unit.getUnit().id;
        String target = Techs.resolve(PlayerTechData.get(server).techs(unit.getOwnerUUID().get()), now);
        if (target.equals(now)) return;
        // don't change while being loaded into the world: leave to the next tick
        server.execute(() -> UnitUpgrades.replace(unit, UnitType.byId(target)));
    }
}

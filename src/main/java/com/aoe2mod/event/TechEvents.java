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

/** Đồng bộ Age/công nghệ khi vào thế giới, và nâng cấp muộn cho lính vừa nạp/hiện ra mà chủ đã có công nghệ. */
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
        // không đổi ngay trong lúc đang nạp vào thế giới: để tick sau
        server.execute(() -> UnitUpgrades.replace(unit, UnitType.byId(target)));
    }
}

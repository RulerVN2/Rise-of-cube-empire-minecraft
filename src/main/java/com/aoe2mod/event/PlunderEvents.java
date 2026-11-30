package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.BuildingDefense;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/** Plunder (Nomad): đơn vị hạ một đơn vị địch được thưởng 3 vàng cho chủ. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class PlunderEvents {
    private PlunderEvents() {}

    public static final int LOOT_GOLD = 3;

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof AoeUnitEntity killer) || !killer.ownerHasTech("plunder")) return;
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof AoeUnitEntity) || killer.level().getServer() == null) return;
        UUID owner = killer.getOwnerUUID().orElse(null);
        if (owner == null || !BuildingDefense.isFoe(killer.level().getServer(), owner, victim)) return;
        ServerPlayer p = killer.level().getServer().getPlayerList().getPlayer(owner);
        if (p != null) ResourceData.add(p, ResourceType.GOLD, LOOT_GOLD);
    }
}

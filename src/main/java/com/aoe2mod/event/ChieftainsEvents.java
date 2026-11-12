package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.BuildingDefense;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/** Chieftains (Vikings, v421): bộ binh hạ dân làng +5 vàng, Monk hoặc xe buôn +20 vàng cho chủ (khi đã nghiên cứu Chieftains). */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class ChieftainsEvents {
    private ChieftainsEvents() {}

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof AoeUnitEntity killer) || !killer.getUnit().tags.contains("infantry") || !killer.ownerHasTech("chieftains")) return;
        LivingEntity victim = event.getEntity();
        int gold = 0;
        if (victim instanceof VillagerUnit) gold = 5;
        else if (victim instanceof AoeUnitEntity v && (v.getUnit().tags.contains("monk") || v.getUnit().id.equals("trade_cart"))) gold = 20;
        if (gold == 0 || killer.level().getServer() == null) return;
        UUID owner = killer.getOwnerUUID().orElse(null);
        if (owner == null || !BuildingDefense.isFoe(killer.level().getServer(), owner, victim)) return;
        ServerPlayer p = killer.level().getServer().getPlayerList().getPlayer(owner);
        if (p != null) ResourceData.add(p, ResourceType.GOLD, gold);
    }
}

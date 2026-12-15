package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.registry.ModEntities;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEvents {
    @SubscribeEvent
    public static void onSpawnPlacements(net.minecraftforge.event.entity.SpawnPlacementRegisterEvent event) {
        ModEntities.GAME.values().forEach(type -> event.register(type.get(),
                net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.aoe2mod.entity.WildGameEntity::checkSpawn,
                net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation.OR));
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        ModEntities.UNITS.forEach((unit, type) -> event.put(type.get(), AoeUnitEntity.createAttributes(unit).build()));
        ModEntities.GAME.forEach((kind, type) -> event.put(type.get(), com.aoe2mod.entity.WildGameEntity.createAttributes(kind).build()));
        event.put(ModEntities.DUMMY_TARGET.get(), com.aoe2mod.entity.DummyTarget.createAttributes().build());
        event.put(ModEntities.VILLAGER.get(), com.aoe2mod.entity.VillagerUnit.createAttributes().build());
        event.put(ModEntities.TRADE_CART.get(), com.aoe2mod.entity.TradeCartEntity.createAttributes().build());
    }
}

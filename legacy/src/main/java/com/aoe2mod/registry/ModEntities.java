package com.aoe2mod.registry;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.ThrownJavelin;
import com.aoe2mod.entity.GameKind;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.entity.WildGameEntity;
import com.aoe2mod.unit.UnitType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Aoe2Mod.MODID);

    public static final RegistryObject<EntityType<ThrownJavelin>> JAVELIN = ENTITIES.register("javelin",
            () -> EntityType.Builder.<ThrownJavelin>of(ThrownJavelin::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build("javelin"));

    /** v676: soldier / tower arrows have a long sync range (RTS camera far from the player body). */
    public static final RegistryObject<EntityType<com.aoe2mod.entity.UnitArrow>> UNIT_ARROW = ENTITIES.register("unit_arrow",
            () -> EntityType.Builder.<com.aoe2mod.entity.UnitArrow>of(com.aoe2mod.entity.UnitArrow::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(10).updateInterval(20).build("unit_arrow"));
    public static final RegistryObject<EntityType<com.aoe2mod.entity.UnitSpit>> UNIT_SPIT = ENTITIES.register("unit_spit",
            () -> EntityType.Builder.<com.aoe2mod.entity.UnitSpit>of(com.aoe2mod.entity.UnitSpit::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(10).updateInterval(10).build("unit_spit"));
    public static final RegistryObject<EntityType<com.aoe2mod.entity.TowerArrow>> TOWER_ARROW = ENTITIES.register("tower_arrow",
            () -> EntityType.Builder.<com.aoe2mod.entity.TowerArrow>of(com.aoe2mod.entity.TowerArrow::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(10).updateInterval(20).build("tower_arrow"));

    public static final RegistryObject<EntityType<com.aoe2mod.entity.SiegeBoulder>> SIEGE_BOULDER = ENTITIES.register("siege_boulder",
            () -> EntityType.Builder.<com.aoe2mod.entity.SiegeBoulder>of(com.aoe2mod.entity.SiegeBoulder::new, MobCategory.MISC)
                    .sized(0.6F, 0.6F).clientTrackingRange(10).updateInterval(2).build("siege_boulder"));

    public static final RegistryObject<EntityType<com.aoe2mod.entity.SiegeBolt>> SIEGE_BOLT = ENTITIES.register("siege_bolt",
            () -> EntityType.Builder.<com.aoe2mod.entity.SiegeBolt>of(com.aoe2mod.entity.SiegeBolt::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(10).updateInterval(2).build("siege_bolt"));

    public static final RegistryObject<EntityType<VillagerUnit>> VILLAGER = ENTITIES.register("villager",
            () -> EntityType.Builder.<VillagerUnit>of(VillagerUnit::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(20)
                    .updateInterval(2)                         // send position more often (default 3): smoother seen from the RTS camera
                    .build("villager"));

    public static final RegistryObject<EntityType<com.aoe2mod.entity.TradeCartEntity>> TRADE_CART = ENTITIES.register("trade_cart",
            () -> EntityType.Builder.<com.aoe2mod.entity.TradeCartEntity>of(com.aoe2mod.entity.TradeCartEntity::new, MobCategory.CREATURE)
                    .sized(1.5F, 1.6F)
                    .clientTrackingRange(20)
                    .build("trade_cart"));

    /** Practice dummy (solo testing): stands still, doesn't fight back, counts as Enemy for soldiers and towers. */
    public static final RegistryObject<EntityType<com.aoe2mod.entity.DummyTarget>> DUMMY_TARGET = ENTITIES.register("dummy_target",
            () -> EntityType.Builder.<com.aoe2mod.entity.DummyTarget>of(com.aoe2mod.entity.DummyTarget::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build("dummy_target"));

    /** Game: wild_boar, deer, wild_elephant. */
    public static final Map<GameKind, RegistryObject<EntityType<WildGameEntity>>> GAME = new EnumMap<>(GameKind.class);

    static {
        for (GameKind kind : GameKind.values()) {
            GAME.put(kind, ENTITIES.register(kind.id,
                    () -> EntityType.Builder.<WildGameEntity>of(WildGameEntity::new, MobCategory.CREATURE)
                            .sized(kind.width, kind.height)
                            .clientTrackingRange(20)
                            .updateInterval(2)
                            .build(kind.id)));
        }
    }

    /** One EntityType per soldier type (same class AoeUnitEntity), registry name = UnitType.id. */
    public static final Map<UnitType, RegistryObject<EntityType<AoeUnitEntity>>> UNITS = new EnumMap<>(UnitType.class);

    static {
        for (UnitType unit : UnitType.values()) {
            UNITS.put(unit, ENTITIES.register(unit.id,
                    () -> EntityType.Builder.<AoeUnitEntity>of(factoryFor(unit), MobCategory.CREATURE)
                            .sized(unit.width, unit.height)
                            .clientTrackingRange(20)
                            .updateInterval(2)
                            .build(unit.id)));
        }
    }

    /** v414: units tagged "ship" use ShipUnit (moving on water), the rest AoeUnitEntity. */
    private static EntityType.EntityFactory<AoeUnitEntity> factoryFor(UnitType unit) {
        return AoeUnitEntity::new;
    }
}

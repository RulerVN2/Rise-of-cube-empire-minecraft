package com.aoe2weapons.registry;

import com.aoe2weapons.WeaponsMod;
import com.aoe2weapons.entity.ThrownJavelin;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Only the thrown javelin / axe entity (JavelinItem). */
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, WeaponsMod.MODID);

    public static final RegistryObject<EntityType<ThrownJavelin>> JAVELIN = ENTITIES.register("javelin",
            () -> EntityType.Builder.<ThrownJavelin>of(ThrownJavelin::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(10).updateInterval(2).build("javelin"));
}

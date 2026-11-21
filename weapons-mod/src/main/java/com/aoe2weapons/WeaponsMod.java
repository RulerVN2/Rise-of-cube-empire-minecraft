package com.aoe2weapons;

import com.aoe2weapons.registry.ModCreativeTabs;
import com.aoe2weapons.registry.ModEntities;
import com.aoe2weapons.registry.ModItems;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** AoE2 Weapons & Armor: chỉ có vũ khí, khiên và giáp AoE2 của Rise of Cubic Empire (xem tools/sync_weapons_mod.py). */
@Mod(WeaponsMod.MODID)
public class WeaponsMod {
    public static final String MODID = "aoe2weapons";

    public WeaponsMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        modBus.addListener(this::commonSetup);
    }

    /** Rửa màu giáp / khiên trong cauldron có nước (như giáp da vanilla). */
    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> ModItems.DYEABLE_ARMOR.forEach(item -> CauldronInteraction.WATER.put(item.get(), CauldronInteraction.DYED_ITEM)));
    }
}

package com.aoe2mod;

import com.aoe2mod.registry.ModBlockEntities;
import com.aoe2mod.registry.ModBlocks;
import com.aoe2mod.registry.ModCreativeTabs;
import com.aoe2mod.registry.ModEntities;
import com.aoe2mod.network.ModNetwork;
import com.aoe2mod.registry.ModItems;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Aoe2Mod.MODID)
public class Aoe2Mod {
    public static final String MODID = "aoe2";
    /** Build number (shown in the corner of the command screen and in latest.log) to know the right new jar is running. */
    public static final String BUILD = "v965";
    /** v888: switch for cheat commands (/aoe2 cheat ...). BETA / RELEASE: set to false, the commands then stop working (ops too). */
    public static final boolean DEV_CHEATS = false;

    public Aoe2Mod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        com.aoe2mod.registry.ModAttributes.ATTRIBUTES.register(modBus);
        com.aoe2mod.registry.ModEffects.EFFECTS.register(modBus);
        com.aoe2mod.registry.ModSounds.SOUNDS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        com.aoe2mod.registry.ModWorldgen.CHUNK_GENERATORS.register(modBus);

        com.aoe2mod.game.NetherZone.DO_NETHER_CONVERSION.getId();     // v825: register game rule aoe2DoNetherConversion
        ModLoadingContext.get().registerConfig(Type.COMMON, ModConfig.SPEC);
        ModLoadingContext.get().registerConfig(Type.CLIENT, ClientConfig.SPEC);
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
        // Allow washing armour dye in a water cauldron (like vanilla leather armour)
        event.enqueueWork(() -> ModItems.DYEABLE_ARMOR.forEach(
                item -> CauldronInteraction.WATER.put(item.get(), CauldronInteraction.DYED_ITEM)));
    }
}

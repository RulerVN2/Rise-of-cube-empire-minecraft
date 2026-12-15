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
    /** Số bản dựng (hiện ở góc màn hình chỉ huy và trong latest.log) để biết đang chạy đúng jar mới. */
    public static final String BUILD = "v960";
    /** v888: công tắc lệnh cheat (/aoe2 cheat ...). BẢN BETA / RELEASE: đổi thành false, lệnh sẽ không còn dùng được (op cũng không). */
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

        com.aoe2mod.game.NetherZone.DO_NETHER_CONVERSION.getId();     // v825: đăng ký game rule aoe2DoNetherConversion
        ModLoadingContext.get().registerConfig(Type.COMMON, ModConfig.SPEC);
        ModLoadingContext.get().registerConfig(Type.CLIENT, ClientConfig.SPEC);
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
        // Cho phép rửa màu giáp trong cauldron có nước (như giáp da vanilla)
        event.enqueueWork(() -> ModItems.DYEABLE_ARMOR.forEach(
                item -> CauldronInteraction.WATER.put(item.get(), CauldronInteraction.DYED_ITEM)));
    }
}

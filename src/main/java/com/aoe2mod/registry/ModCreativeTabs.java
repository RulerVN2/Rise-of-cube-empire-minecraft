package com.aoe2mod.registry;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Aoe2Mod.MODID);

    public static final RegistryObject<CreativeModeTab> AOE2_TAB = TABS.register("aoe2_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.aoe2.aoe2_tab"))
                    .icon(() -> new ItemStack(ModItems.MILITIA_MACE.get()))
                    .displayItems((params, output) ->
                            ModItems.ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                    .build());
}

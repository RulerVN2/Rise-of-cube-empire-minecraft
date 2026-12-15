package com.aoe2weapons.registry;

import com.aoe2weapons.WeaponsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WeaponsMod.MODID);

    public static final RegistryObject<CreativeModeTab> WEAPONS_TAB = TABS.register("weapons_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.aoe2weapons.weapons_tab"))
                    .icon(() -> new ItemStack(ModItems.ITEMS.getEntries().iterator().next().get()))
                    .displayItems((params, output) -> ModItems.ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                    .build());
}

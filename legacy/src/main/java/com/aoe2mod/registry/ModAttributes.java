package com.aoe2mod.registry;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Giáp xuyên (pierce armor) của lính / dân làng; thuộc tính ARMOR của vanilla được dùng làm giáp cận chiến (melee armor). */
public final class ModAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, Aoe2Mod.MODID);

    public static final RegistryObject<Attribute> PIERCE_ARMOR = ATTRIBUTES.register("pierce_armor",
            () -> new RangedAttribute("attribute.name.aoe2.pierce_armor", 0.0D, 0.0D, 1024.0D).setSyncable(true));

    private ModAttributes() {}
}

package com.aoe2mod.registry;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.effect.SmokedEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Hiệu ứng của mod (hiện chỉ có Smoked: khói làm giảm sát thương gây ra). */
public final class ModEffects {
    private ModEffects() {}

    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Aoe2Mod.MODID);

    public static final RegistryObject<MobEffect> SMOKED = EFFECTS.register("smoked", SmokedEffect::new);
}

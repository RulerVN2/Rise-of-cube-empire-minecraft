package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.effect.SmokedEffect;
import com.aoe2mod.registry.ModEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Bị bom khói (Smoked) thì mọi sát thương gây ra, cận chiến lẫn tầm xa, giảm 30%. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class SmokeEvents {
    private SmokeEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        if (attacker.hasEffect(ModEffects.SMOKED.get())) event.setAmount(event.getAmount() * SmokedEffect.DAMAGE_MULT);
    }
}

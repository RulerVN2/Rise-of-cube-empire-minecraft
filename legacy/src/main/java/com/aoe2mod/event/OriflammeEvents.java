package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.tags.DamageTypeTags;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Aura Oriflamme của Franks: lính được hưởng aura nhận +1 giáp cung, tức sát thương từ đạn (tên, lao, đạn chì...) giảm nhẹ. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class OriflammeEvents {
    private OriflammeEvents() {}

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof AoeUnitEntity u && u.hasOriflamme() && event.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
            event.setAmount(event.getAmount() * AoeUnitEntity.ORIFLAMME_PIERCE_MULT);
        }
    }
}

package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Carnyx của Celts: lính được hưởng tiếng kèn giảm 30% sát thương đòn đầu và 10% đòn thứ hai của kẻ địch (đòn cận chiến lẫn đạn). */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class CarnyxEvents {
    private CarnyxEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof AoeUnitEntity u) || !u.hasCarnyx()) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker == u) return;
        event.setAmount(event.getAmount() * u.takeCarnyxCut());
    }
}

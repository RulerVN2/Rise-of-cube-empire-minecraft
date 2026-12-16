package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.unit.units.illagers.NordicTroopsUnit;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** ROCE combat rules that are not part of a single unit class. */
@Mod.EventBusSubscriber(modid = "reignofnether")
public final class RoceCombatEvents {
    private RoceCombatEvents() {}

    /** Nordic Troops javelin: fixed 6 damage (after the target's ranged resist), not the thrower's axe damage. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurt(LivingHurtEvent evt) {
        if (evt.getSource().getDirectEntity() != null && evt.getSource().getDirectEntity().getPersistentData().getBoolean(NordicTroopsUnit.JAVELIN_TAG)) {
            AttributeInstance res = evt.getEntity().getAttribute(AttributeRegistrar.RANGED_DAMAGE_RESIST.get());
            float resist = res != null ? (float) res.getValue() : 0f;
            evt.setAmount(NordicTroopsUnit.JAVELIN_DAMAGE * (1f - resist));
        }
    }
}

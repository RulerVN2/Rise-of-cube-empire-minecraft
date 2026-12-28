package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** v632: the Stray's (Horde) arrows slow the target: Slowness II for 2 s, like the vanilla Stray. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class StrayEvents {
    private StrayEvents() {}

    public static final int SLOW_TICKS = 40, SLOW_AMP = 1;

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent event) {
        apply(event.getSource(), event.getEntity());
    }

    /** Called when `target` just took damage from `src`; returns true if a slow was applied. */
    public static boolean apply(DamageSource src, LivingEntity target) {
        if (src.getEntity() instanceof AoeUnitEntity w && w.getUnit().id.equals("windcaller") && src.is(DamageTypeTags.IS_PROJECTILE) && target.isAlive() && target != w) {
            target.knockback(0.6D, w.getX() - target.getX(), w.getZ() - target.getZ());     // v793: Windcaller: the wind pushes the target back
            return true;
        }
        if (!(src.getEntity() instanceof AoeUnitEntity a) || !(a.getUnit().id.equals("stray") || a.getUnit().id.equals("stray_goat"))) return false;
        if (!src.is(DamageTypeTags.IS_PROJECTILE) || !target.isAlive() || target == a) return false;
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOW_TICKS, SLOW_AMP));
        return true;
    }
}

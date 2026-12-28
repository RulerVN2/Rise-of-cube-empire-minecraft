package com.aoe2mod.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Smoked: a smoke bomb victim. The damage it DEALS is reduced (see event/SmokeEvents), smoke lingering around its head.
 * The damage reduction itself is in SmokeEvents so it applies to melee, arrows, shots and siege.
 */
public class SmokedEffect extends MobEffect {
    /** Outgoing damage factor while smoked (0.7 = 30% less). */
    public static final float DAMAGE_MULT = 0.7F;
    /** Effect duration per bomb hit (ticks): 5 seconds. */
    public static final int DURATION = 100;

    public SmokedEffect() {
        super(MobEffectCategory.HARMFUL, 0x6B6B72);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 4 == 0;
    }

    @Override
    public void applyEffectTick(LivingEntity e, int amplifier) {
        if (e.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SMOKE, e.getX(), e.getY() + e.getBbHeight() * 0.95D, e.getZ(), 3, 0.25D, 0.15D, 0.25D, 0.01D);
            double ang = e.tickCount * 0.35D, r = e.getBbWidth() * 0.8D;                                  // smoke swirl around the body
            for (int k = 0; k < 2; k++) {
                double a = ang + k * Math.PI;
                sl.sendParticles(ParticleTypes.LARGE_SMOKE, e.getX() + Math.cos(a) * r, e.getY() + e.getBbHeight() * 0.5D, e.getZ() + Math.sin(a) * r, 0, -Math.sin(a) * 0.4D, 0.02D, Math.cos(a) * 0.4D, 0.06D);
            }
            if (e.getRandom().nextInt(4) == 0)
                sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, e.getX(), e.getY() + e.getBbHeight() * 0.7D, e.getZ(), 0, 0.0D, 0.06D, 0.0D, 1.0D);
        }
    }
}

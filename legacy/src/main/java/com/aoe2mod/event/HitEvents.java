package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Attacks by soldiers / villagers (v125):
 *  - No more knockback: a victim just hit by a soldier / villager (or their arrow) stays put.
 *  - Hit effects: crit sparks + blood + slash trail (melee) and hit sound; arrow hits have small sparks.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class HitEvents {
    private HitEvents() {}

    private static boolean unit(Entity e) { return e instanceof AoeUnitEntity || e instanceof VillagerUnit; }

    @SubscribeEvent
    public static void onKnockBack(LivingKnockBackEvent event) {
        LivingEntity victim = event.getEntity();
        if (unit(victim.getLastHurtByMob()) || unit(victim)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel sl)) return;
        Entity src = event.getSource().getEntity();
        if (!unit(src) || event.getAmount() <= 0.0F) return;
        LivingEntity t = event.getEntity();
        float amt = event.getAmount();
        double x = t.getX(), y = t.getY() + t.getBbHeight() * 0.6D, z = t.getZ();
        boolean melee = event.getSource().getDirectEntity() == src;
        if (melee) meleeHit(sl, src, t, amt);
        else {
            sl.sendParticles(ParticleTypes.CRIT, x, y, z, 3, 0.15D, 0.15D, 0.15D, 0.2D);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()), x, y, z, 3, 0.15D, 0.15D, 0.15D, 0.05D);
        }
    }

    private static final String FX_TAG = "aoe2_melee_fx";

    /**
     * v444: effects of one melee hit (particles, slash, sound). Called from onDamage; AoeMeleeGoal also calls {@link #ensureMeleeFx} after each hit
     * so hits on animals / Dummy Target always show effects even if the damage event doesn't arrive (no doubles thanks to a per-tick flag).
     */
    private static long lastFxLog;

    private static void meleeHit(ServerLevel sl, Entity src, LivingEntity t, float amt) {
        src.getPersistentData().putLong(FX_TAG, sl.getGameTime());
        if (sl.getGameTime() - lastFxLog >= 40L) {                       // v448: a log trace to know effects run (one line per 2 s)
            lastFxLog = sl.getGameTime();
            org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] melee fx: {} -> {} kind={} dmg={}", com.aoe2mod.Aoe2Mod.BUILD, src.getType().builtInRegistryHolder().key().location().getPath(),
                    t.getType().builtInRegistryHolder().key().location().getPath(), com.aoe2mod.combat.MeleeStyle.kind(src), String.format("%.1f", amt));
        }
        double x = t.getX(), y = t.getY() + t.getBbHeight() * 0.6D, z = t.getZ();
        {
            sl.sendParticles(ParticleTypes.CRIT, x, y, z, Math.min(14, 4 + (int) amt), 0.25D, 0.25D, 0.25D, 0.35D);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()), x, y, z, Math.min(10, 3 + (int) amt), 0.2D, 0.2D, 0.2D, 0.08D);
            if (amt >= 4.0F) sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, x, y + 0.2D, z, Math.min(4, 1 + (int) (amt / 4.0F)), 0.2D, 0.1D, 0.2D, 0.1D);
            meleeFx(sl, src, t, x, y, z, amt);
            sl.playSound(null, x, y, z, src instanceof AoeUnitEntity ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK,
                    SoundSource.NEUTRAL, 0.7F, 0.85F + sl.random.nextFloat() * 0.3F);
        }
    }

    /** v444: call after a melee soldier's doHurtTarget: if the damage event hasn't drawn the effect this tick, draw it. */
    public static void ensureMeleeFx(Entity src, LivingEntity t, float amt) {
        if (!(src.level() instanceof ServerLevel sl)) return;
        if (src.getPersistentData().getLong(FX_TAG) == sl.getGameTime()) return;
        org.slf4j.LoggerFactory.getLogger("aoe2").debug("[aoe2 {}] melee fx fallback vs {}", com.aoe2mod.Aoe2Mod.BUILD, t.getType());
        meleeHit(sl, src, t, Math.max(1.0F, amt));
    }

    /** Melee weapon type from the held item: sword, trident / spear (spear), axe / mace / blade (heavy), otherwise (other). */
    /**
     * Melee hit effects by weapon:
     *  - sword: a 100° slash arc around the victim (attacker's side), enchanted-hit sparks along the arc;
     *  - axe / mace / blade: a big sweep + dust underfoot + heavy thud;
     *  - spear / trident: straight thrust streak from attacker to victim;
     *  - others: a small slash arc.
     */
    private static void meleeFx(ServerLevel sl, Entity src, LivingEntity t, double x, double y, double z, float amt) {
        String kind = com.aoe2mod.combat.MeleeStyle.kind(src);
        if (kind.equals("other") && src instanceof com.aoe2mod.entity.VillagerUnit) kind = "sword";          // v448: villagers hunting (bare hands / tools) also show a clear slash
        double ax = src.getX(), az = src.getZ();
        double base = Math.atan2(az - z, ax - x);                       // direction from victim toward attacker
        int n = Math.min(11, 6 + (int) (amt / 3.0F));                    // v448: more sparks, visible from a far RTS camera
        if (kind.equals("spear")) {
            double sy = src.getY() + src.getBbHeight() * 0.6D;
            for (int i = 1; i <= 6; i++) {
                double f = i / 6.0D;
                double px = ax + (x - ax) * f * 0.9D, py = sy + (y - sy) * f * 0.9D, pz = az + (z - az) * f * 0.9D;
                sl.sendParticles(ParticleTypes.CRIT, px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            sl.sendParticles(ParticleTypes.ENCHANTED_HIT, x, y, z, 6, 0.15D, 0.15D, 0.15D, 0.1D);
            sl.playSound(null, x, y, z, SoundEvents.TRIDENT_HIT, SoundSource.NEUTRAL, 0.6F, 1.3F + sl.random.nextFloat() * 0.2F);
            return;
        }
        double span = kind.equals("heavy") ? 1.3D : 1.75D;             // rad: axes/maces sweep a bit wider
        double r = 0.95D;
        for (int i = 0; i < n; i++) {
            double a = base + (i / (double) (n - 1) - 0.5D) * span;
            double px = x + Math.cos(a) * r, pz = z + Math.sin(a) * r;
            double tx = -Math.sin(a), tz = Math.cos(a);                  // arc tangent: shoot sparks along the slash
            sl.sendParticles(ParticleTypes.CRIT, px, y + (i % 2) * 0.2D, pz, 1, tx * 0.05D, 0.0D, tz * 0.05D, 0.15D);
            if (kind.equals("sword") || kind.equals("other"))
                sl.sendParticles(ParticleTypes.ENCHANTED_HIT, px, y, pz, 1, tx * 0.1D, 0.1D, tz * 0.1D, 0.05D);
        }
        double mx = x + Math.cos(base) * 0.6D, mz = z + Math.sin(base) * 0.6D;
        sl.sendParticles(ParticleTypes.SWEEP_ATTACK, mx, y, mz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        for (int k = -1; k <= 1; k += 2) {                              // v448: two extra sweeps beside the slash arc
            double a2 = base + k * span * 0.35D;
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, x + Math.cos(a2) * 0.7D, y + 0.1D, z + Math.sin(a2) * 0.7D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        sl.sendParticles(ParticleTypes.POOF, x, y, z, 4, 0.2D, 0.2D, 0.2D, 0.03D);
        if (kind.equals("heavy")) {
            sl.sendParticles(ParticleTypes.POOF, x, t.getY() + 0.1D, z, 6, 0.35D, 0.05D, 0.35D, 0.02D);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()), x, t.getY() + 0.05D, z, 6, 0.4D, 0.02D, 0.4D, 0.05D);
            sl.playSound(null, x, y, z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.NEUTRAL, 0.8F, 0.8F + sl.random.nextFloat() * 0.2F);
        }
    }
}

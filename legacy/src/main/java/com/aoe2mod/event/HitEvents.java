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
 * Đòn đánh của lính / dân làng (v125):
 *  - Không còn knockback: nạn nhân vừa bị lính / dân làng đánh (hoặc bị tên / đạn của họ bắn) đứng yên tại chỗ.
 *  - Hiệu ứng trúng đòn: tia chí mạng + máu bắn + vệt chém (đòn cận chiến) và tiếng đòn; tên bắn trúng có tia nhỏ.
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
     * v444: hiệu ứng một đòn cận chiến (hạt, vệt chém, âm thanh). Gọi từ onDamage; AoeMeleeGoal cũng gọi {@link #ensureMeleeFx} sau mỗi đòn
     * để đòn lên động vật / Dummy Target luôn có hiệu ứng dù sự kiện sát thương không tới được (không trùng nhờ cờ theo tick).
     */
    private static long lastFxLog;

    private static void meleeHit(ServerLevel sl, Entity src, LivingEntity t, float amt) {
        src.getPersistentData().putLong(FX_TAG, sl.getGameTime());
        if (sl.getGameTime() - lastFxLog >= 40L) {                       // v448: dấu vết trong log để biết hiệu ứng có chạy (mỗi 2 giây một dòng)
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

    /** v444: gọi sau doHurtTarget của lính cận chiến: nếu sự kiện sát thương chưa kịp vẽ hiệu ứng trong tick này thì vẽ bù. */
    public static void ensureMeleeFx(Entity src, LivingEntity t, float amt) {
        if (!(src.level() instanceof ServerLevel sl)) return;
        if (src.getPersistentData().getLong(FX_TAG) == sl.getGameTime()) return;
        org.slf4j.LoggerFactory.getLogger("aoe2").debug("[aoe2 {}] melee fx fallback vs {}", com.aoe2mod.Aoe2Mod.BUILD, t.getType());
        meleeHit(sl, src, t, Math.max(1.0F, amt));
    }

    /** Loại vũ khí cận chiến suy ra từ vật cầm trên tay: kiếm (sword), đinh ba / thương (spear), rìu / chùy / đao (heavy), còn lại (other). */
    /**
     * Hiệu ứng đòn cận chiến theo vũ khí:
     *  - kiếm: cung chém 100° quanh nạn nhân (phía người đánh), tia lửa phép (enchanted hit) bung ra theo cung;
     *  - rìu / chùy / đao: vệt quét lớn + bụi đất dưới chân + tiếng đập nặng;
     *  - thương / đinh ba: vệt đâm thẳng từ người đánh tới nạn nhân;
     *  - còn lại: cung chém nhỏ.
     */
    private static void meleeFx(ServerLevel sl, Entity src, LivingEntity t, double x, double y, double z, float amt) {
        String kind = com.aoe2mod.combat.MeleeStyle.kind(src);
        if (kind.equals("other") && src instanceof com.aoe2mod.entity.VillagerUnit) kind = "sword";          // v448: dân làng săn thú (tay không / dụng cụ) cũng có cung chém rõ
        double ax = src.getX(), az = src.getZ();
        double base = Math.atan2(az - z, ax - x);                       // hướng từ nạn nhân về phía người đánh
        int n = Math.min(11, 6 + (int) (amt / 3.0F));                    // v448: nhiều tia hơn, nhìn rõ ở camera RTS xa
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
        double span = kind.equals("heavy") ? 1.3D : 1.75D;             // rad: rìu/chùy quét rộng hơn một chút
        double r = 0.95D;
        for (int i = 0; i < n; i++) {
            double a = base + (i / (double) (n - 1) - 0.5D) * span;
            double px = x + Math.cos(a) * r, pz = z + Math.sin(a) * r;
            double tx = -Math.sin(a), tz = Math.cos(a);                  // tiếp tuyến của cung: bắn tia theo hướng chém
            sl.sendParticles(ParticleTypes.CRIT, px, y + (i % 2) * 0.2D, pz, 1, tx * 0.05D, 0.0D, tz * 0.05D, 0.15D);
            if (kind.equals("sword") || kind.equals("other"))
                sl.sendParticles(ParticleTypes.ENCHANTED_HIT, px, y, pz, 1, tx * 0.1D, 0.1D, tz * 0.1D, 0.05D);
        }
        double mx = x + Math.cos(base) * 0.6D, mz = z + Math.sin(base) * 0.6D;
        sl.sendParticles(ParticleTypes.SWEEP_ATTACK, mx, y, mz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        for (int k = -1; k <= 1; k += 2) {                              // v448: thêm hai vệt quét hai bên cung chém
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

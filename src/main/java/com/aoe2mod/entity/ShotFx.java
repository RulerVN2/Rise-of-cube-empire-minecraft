package com.aoe2mod.entity;

import com.aoe2mod.unit.UnitType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** Hiệu ứng lúc BẮN của lính tầm xa (chỉ server, dùng sendParticles): chớp sáng + khói nón ở nòng súng, hơi gió ở cung / nỏ / lao. */
public final class ShotFx {
    private ShotFx() {}

    /** Điểm ở tay cầm vũ khí, hơi phía trước mặt. */
    public static Vec3 muzzle(AoeUnitEntity u, double fwd) {
        Vec3 look = u.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0D, look.z);
        flat = flat.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, 1.0D) : flat.normalize();
        return new Vec3(u.getX() + flat.x * fwd, u.getEyeY() - 0.4D, u.getZ() + flat.z * fwd);
    }

    /** Tia khói / lửa bay ra theo hướng nhìn (count = 0 nên delta là vận tốc). */
    private static void cone(ServerLevel sl, net.minecraft.core.particles.ParticleOptions p, Vec3 at, Vec3 dir, int n, double speed, double spread) {
        var r = sl.getRandom();
        for (int i = 0; i < n; i++) {
            double vx = dir.x + (r.nextDouble() - 0.5D) * spread, vy = dir.y + (r.nextDouble() - 0.5D) * spread, vz = dir.z + (r.nextDouble() - 0.5D) * spread;
            sl.sendParticles(p, at.x, at.y, at.z, 0, vx, vy, vz, speed);
        }
    }

    /** Fire Lancer: luồng lửa phun từ mũi giáo tới mục tiêu (nhiều hạt dọc đường, chớp sáng đầu giáo, bùng lửa ở mục tiêu, tiếng phụt lửa). */
    public static void fireJet(AoeUnitEntity u, Vec3 to) {
        if (!(u.level() instanceof ServerLevel sl)) return;
        Vec3 from = muzzle(u, 1.3D);
        Vec3 d = to.subtract(from);
        double len = Math.max(0.5D, d.length());
        Vec3 dir = d.scale(1.0D / len);
        sl.sendParticles(ParticleTypes.FLASH, from.x, from.y, from.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        int steps = (int) Math.min(14, Math.ceil(len * 3.0D));
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            Vec3 p = from.add(d.scale(t));
            double w = 0.05D + 0.18D * t;                                    // luồng loe dần về phía mục tiêu
            sl.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 2, w, w, w, 0.01D);
            if (i % 3 == 0) sl.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 1, w, w, w, 0.01D);
        }
        cone(sl, ParticleTypes.FLAME, from, dir, 6, 0.22D, 0.3D);
        sl.sendParticles(ParticleTypes.FLAME, to.x, to.y, to.z, 14, 0.25D, 0.3D, 0.25D, 0.05D);
        sl.sendParticles(ParticleTypes.LAVA, to.x, to.y, to.z, 3, 0.2D, 0.2D, 0.2D, 0.0D);
        sl.sendParticles(ParticleTypes.LARGE_SMOKE, to.x, to.y + 0.3D, to.z, 3, 0.15D, 0.2D, 0.15D, 0.02D);
        u.playSound(SoundEvents.BLAZE_SHOOT, 0.7F, 1.1F + u.getRandom().nextFloat() * 0.2F);
    }

    public static void shoot(AoeUnitEntity u, UnitType.Style style, boolean big) {
        if (!(u.level() instanceof ServerLevel sl)) return;
        Vec3 dir = u.getLookAngle();
        Vec3 m = muzzle(u, big ? 1.0D : 0.7D);
        switch (style) {
            case CANNON -> {                                              // súng thuốc: chớp sáng, lửa, khói đen toả hình nón, tia lửa
                sl.sendParticles(ParticleTypes.FLASH, m.x, m.y, m.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                cone(sl, ParticleTypes.FLAME, m, dir, big ? 10 : 6, 0.18D, 0.45D);
                cone(sl, ParticleTypes.LARGE_SMOKE, m, dir, big ? 9 : 5, 0.07D, 0.5D);
                cone(sl, ParticleTypes.SMOKE, m.add(dir.scale(0.3D)), dir, 5, 0.04D, 0.7D);
                cone(sl, ParticleTypes.CRIT, m, dir, big ? 8 : 4, 0.35D, 0.6D);
                u.playSound(SoundEvents.FIREWORK_ROCKET_BLAST_FAR, 0.5F, 1.0F + u.getRandom().nextFloat() * 0.2F);
            }
            case CROSSBOW -> {                                            // nỏ: tiếng bật dây, vài tia sáng ngắn
                cone(sl, ParticleTypes.CRIT, m, dir, 3, 0.25D, 0.3D);
                sl.sendParticles(ParticleTypes.CLOUD, m.x, m.y, m.z, 0, dir.x * 0.5D, dir.y * 0.5D, dir.z * 0.5D, 0.06D);
            }
            case JAVELIN, AXE -> {                                        // lao / rìu: luồng gió lúc vung tay
                sl.sendParticles(ParticleTypes.SWEEP_ATTACK, m.x, m.y + 0.1D, m.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                cone(sl, ParticleTypes.CLOUD, m, dir, 2, 0.08D, 0.3D);
            }
            default -> {                                                  // cung: dây cung bật, một tia sáng nhỏ
                cone(sl, ParticleTypes.CRIT, m, dir, 2, 0.2D, 0.25D);
            }
        }
    }
}

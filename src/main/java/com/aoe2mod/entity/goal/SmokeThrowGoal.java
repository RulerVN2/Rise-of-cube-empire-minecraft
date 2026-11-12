package com.aoe2mod.entity.goal;

import com.aoe2mod.building.BuildingDefense;
import com.aoe2mod.effect.SmokedEffect;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.registry.ModEffects;
import com.aoe2mod.unit.UnitCommand;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

/**
 * Smoke Bomber (Mông Cổ): đơn vị hỗ trợ, KHÔNG gây sát thương. Cứ 6 giây ném một bình gốm bom khói vào một địch trong tầm
 * (ưu tiên kẻ chưa bị khói); bình bay theo đường vòng cung, nổ khói khi chạm đích và gắn hiệu ứng Smoked (giảm 30% sát thương gây ra, 5 giây).
 */
public class SmokeThrowGoal extends Goal {
    private static final int COOLDOWN = 120;          // 6 giây
    private static final double RANGE = 18.0D;                                  // = tầm Cavalry Archer (Style.BOW)
    private static final double MIN_DIST = 4.0D;

    private final AoeUnitEntity unit;
    private int cooldown;
    private LivingEntity flying;                      // địch đang bị bình bay tới
    private int flightLeft;
    private int flightTotal;
    private Vec3 from = Vec3.ZERO;
    private final java.util.List<double[]> clouds = new java.util.ArrayList<>();   // đám khói còn lởn vởn tại chỗ nổ: {x, y, z, tick còn lại}

    public SmokeThrowGoal(AoeUnitEntity unit) {
        this.unit = unit;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity t = unit.getTarget();
        return (t != null && t.isAlive()) || flightLeft > 0;
    }

    @Override public boolean canContinueToUse() { return canUse(); }
    @Override public void start() { unit.setAggressive(true); cooldown = Math.max(cooldown, 10); }

    /** Đám khói tại chỗ bình vỡ: lởn vởn khoảng 3 giây rồi tan dần. */
    private void tickClouds() {
        if (clouds.isEmpty() || !(unit.level() instanceof ServerLevel sl)) { if (!clouds.isEmpty()) clouds.clear(); return; }
        for (java.util.Iterator<double[]> it = clouds.iterator(); it.hasNext(); ) {
            double[] c = it.next();
            if (--c[3] <= 0) { it.remove(); continue; }
            if ((int) c[3] % 4 == 0) {
                sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c[0] + (unit.getRandom().nextDouble() - 0.5D) * 1.2D, c[1] - 0.2D, c[2] + (unit.getRandom().nextDouble() - 0.5D) * 1.2D, 0, 0.0D, 0.05D, 0.0D, 1.0D);
                sl.sendParticles(ParticleTypes.LARGE_SMOKE, c[0], c[1], c[2], 1, 0.5D, 0.2D, 0.5D, 0.005D);
            }
        }
    }

    @Override
    public void stop() {
        clouds.clear();
        unit.setAggressive(false);
        unit.getNavigation().stop();
    }

    @Override public boolean requiresUpdateEveryTick() { return true; }

    private boolean smoked(LivingEntity e) {
        MobEffectInstance m = e.getEffect(ModEffects.SMOKED.get());
        return m != null && m.getDuration() > 50;
    }

    /** Địch trong tầm, thấy được, chưa bị khói; gần nhất trước. Không có thì trả null. */
    private LivingEntity pickVictim(LivingEntity primary) {
        if (!(unit.level() instanceof ServerLevel sl)) return null;
        java.util.UUID owner = unit.getOwnerUUID().orElse(null);
        List<LivingEntity> list = sl.getEntitiesOfClass(LivingEntity.class, unit.getBoundingBox().inflate(RANGE),
                e -> e != unit && e.isAlive() && BuildingDefense.isFoe(sl.getServer(), owner, e) && (!(e instanceof com.aoe2mod.entity.DummyTarget) || e == primary) && !smoked(e) && unit.getSensing().hasLineOfSight(e));
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        for (LivingEntity e : list) {
            double d = unit.distanceToSqr(e) - (e == primary ? 9.0D : 0.0D);     // ưu tiên nhẹ mục tiêu chính
            if (d < bd) { bd = d; best = e; }
        }
        return best;
    }

    @Override
    public void tick() {
        tickFlight();
        tickClouds();
        LivingEntity target = unit.getTarget();
        if (target == null) return;
        double dist = unit.distanceToSqr(target);
        unit.getLookControl().setLookAt(target, 30.0F, 30.0F);

        boolean hold = unit.getCommand() == UnitCommand.HOLD;
        if (!hold) {
            if (dist > (RANGE - 2.0D) * (RANGE - 2.0D) || !unit.getSensing().hasLineOfSight(target)) {
                unit.getNavigation().moveTo(target, 1.0D);                          // tiến tới tầm ném
            } else if (dist < MIN_DIST * MIN_DIST) {
                Vec3 away = unit.position().subtract(target.position()).normalize().scale(4.0D);
                unit.getNavigation().moveTo(unit.getX() + away.x, unit.getY(), unit.getZ() + away.z, 1.1D);   // đừng đứng sát địch
            } else {
                unit.getNavigation().stop();
            }
        }
        if (--cooldown <= 0 && flightLeft <= 0) {
            LivingEntity victim = pickVictim(target);
            if (victim != null) throwAt(victim);
            else cooldown = 10;                                                     // mọi địch gần đó đã bị khói: chờ
        }
    }

    private void throwAt(LivingEntity victim) {
        flying = victim;
        from = new Vec3(unit.getX(), unit.getEyeY() - 0.2D, unit.getZ());
        flightTotal = flightLeft = Math.max(8, Math.min(30, (int) (unit.distanceTo(victim) * 1.4D)));
        cooldown = COOLDOWN;
        unit.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        unit.playSound(SoundEvents.SNOWBALL_THROW, 0.8F, 0.7F);
        unit.playSound(SoundEvents.FLINTANDSTEEL_USE, 0.6F, 1.3F);                   // châm ngòi
        if (unit.level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.SMALL_FLAME, from.x, from.y + 0.2D, from.z, 5, 0.08D, 0.08D, 0.08D, 0.02D);
    }

    /** Bình gốm bay theo vòng cung (hạt khói + vụn gốm), tới nơi thì nổ khói và gắn Smoked. */
    private void tickFlight() {
        if (flightLeft <= 0 || flying == null) { flightLeft = 0; return; }
        if (!(unit.level() instanceof ServerLevel sl)) return;
        flightLeft--;
        double t = 1.0D - flightLeft / (double) flightTotal;
        Vec3 to = new Vec3(flying.getX(), flying.getY() + flying.getBbHeight() * 0.7D, flying.getZ());
        Vec3 p = from.lerp(to, t).add(0.0D, Math.sin(Math.PI * t) * 1.6D, 0.0D);
        sl.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 2, 0.04D, 0.04D, 0.04D, 0.0D);
        sl.sendParticles(ParticleTypes.SMALL_FLAME, p.x, p.y + 0.1D, p.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);              // ngòi cháy
        if (flightLeft % 3 == 0) sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.x, p.y, p.z, 0, 0.0D, 0.02D, 0.0D, 1.0D);   // vệt khói dài
        sl.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CLAY_BALL)),
                p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        if (flightLeft > 0) return;
        if (flying.isAlive()) {
            flying.addEffect(new MobEffectInstance(ModEffects.SMOKED.get(), SmokedEffect.DURATION, 0, false, true));
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, to.x, to.y, to.z, 24, 0.45D, 0.35D, 0.45D, 0.03D);
            sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, to.x, to.y - 0.3D, to.z, 0, 0.0D, 0.08D, 0.0D, 1.0D);
            sl.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CLAY_BALL)),
                    to.x, to.y, to.z, 10, 0.25D, 0.25D, 0.25D, 0.12D);
            sl.sendParticles(ParticleTypes.POOF, to.x, to.y, to.z, 8, 0.3D, 0.3D, 0.3D, 0.06D);                    // tia chớp bụng bom
            double gy = flying.getY() + 0.15D;
            for (int k = 0; k < 16; k++) {                                                                       // vòng khói tỏa ra mặt đất
                double ang = k * Math.PI / 8.0D;
                sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, to.x, gy, to.z, 0, Math.cos(ang) * 0.5D, 0.02D, Math.sin(ang) * 0.5D, 0.12D);
            }
            clouds.add(new double[]{to.x, to.y, to.z, 60});
            sl.playSound(null, to.x, to.y, to.z, SoundEvents.DECORATED_POT_SHATTER, net.minecraft.sounds.SoundSource.NEUTRAL, 0.9F, 0.9F);
        }
        flying = null;
    }
}

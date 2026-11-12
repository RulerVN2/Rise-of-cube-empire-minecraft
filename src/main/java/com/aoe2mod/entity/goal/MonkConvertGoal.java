package com.aoe2mod.entity.goal;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.tech.MonkTech;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Monk niệm chú rồi cải đạo lính / dân làng của phe địch (đặt Enemy trong menu ngoại giao, hoặc lệnh tấn công).
 * Sau mỗi lần thử Monk phải "nghỉ" để nạp lại đức tin. Cải đạo được Monk khác chỉ khi có Atonement.
 */
public class MonkConvertGoal extends Goal {
    private final AoeUnitEntity monk;
    private int chant;

    public MonkConvertGoal(AoeUnitEntity monk) {
        this.monk = monk;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public static Optional<UUID> ownerOf(LivingEntity e) {
        if (e instanceof AoeUnitEntity u) return u.getOwnerUUID();
        if (e instanceof VillagerUnit v) return v.getOwnerUUID();
        return Optional.empty();
    }

    /** Có cải đạo được mục tiêu này không (không tính cooldown). */
    public static boolean convertible(AoeUnitEntity monk, LivingEntity t) {
        if (!t.isAlive() || t == monk) return false;
        Optional<UUID> to = ownerOf(t);
        Optional<UUID> mo = monk.getOwnerUUID();
        if (to.isEmpty() || mo.isEmpty() || to.equals(mo) || monk.isAlliedTo(t)) return false;
        if (t instanceof AoeUnitEntity u && u.getUnit().tags.contains("monk")) return monk.ownerHasTech("atonement");
        return true;
    }

    private double range() { return MonkTech.CONVERT_RANGE + monk.getCivRange(); }

    @Override
    public boolean canUse() {
        LivingEntity t = monk.getTarget();
        return t != null && convertible(monk, t) && monk.getMonkRecharge() <= 0;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity t = monk.getTarget();
        return t != null && convertible(monk, t) && (chant > 0 || monk.getMonkRecharge() <= 0);
    }

    @Override public void start() { chant = 0; }

    @Override
    public void stop() {
        chant = 0;
        monk.getNavigation().stop();
        if (monk.getTarget() != null && !convertible(monk, monk.getTarget())) monk.setTarget(null);
    }

    @Override
    public void tick() {
        LivingEntity t = monk.getTarget();
        if (t == null) return;
        monk.getLookControl().setLookAt(t, 30.0F, 30.0F);
        double r = range();
        if (monk.distanceToSqr(t) > r * r || !monk.getSensing().hasLineOfSight(t)) {
            chant = 0;
            monk.getNavigation().moveTo(t, 1.0D);
            return;
        }
        monk.getNavigation().stop();
        if (!(monk.level() instanceof ServerLevel sl)) return;
        chant++;
        if (chant % 4 == 0) {
            sl.sendParticles(ParticleTypes.ENCHANT, t.getX(), t.getY() + t.getBbHeight() + 0.2D, t.getZ(), 6, 0.3, 0.3, 0.3, 0.3);
            sl.sendParticles(ParticleTypes.END_ROD, monk.getX(), monk.getY() + 2.2D, monk.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
        }
        if (chant == 1) sl.playSound(null, monk.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.NEUTRAL, 0.6F, 1.4F);
        if (chant < MonkTech.CHANT_TICKS) return;
        chant = 0;
        attempt(sl, t);
    }

    private void attempt(ServerLevel sl, LivingEntity t) {
        UUID mo = monk.getOwnerUUID().orElse(null);
        UUID to = ownerOf(t).orElse(null);
        Player newOwner = mo == null ? null : sl.getServer().getPlayerList().getPlayer(mo);
        int recharge = MonkTech.rechargeTicks(sl.getServer(), mo);
        monk.setMonkRecharge(recharge);
        double chance = MonkTech.BASE_CHANCE - MonkTech.resistance(sl.getServer(), to);
        if (newOwner == null || monk.getRandom().nextDouble() >= chance) {
            sl.sendParticles(ParticleTypes.SMOKE, t.getX(), t.getY() + 1.0D, t.getZ(), 8, 0.3, 0.5, 0.3, 0.01);
            return;
        }
        boolean heresy = MonkTech.has(sl.getServer(), to, "heresy");
        if (heresy) {
            sl.sendParticles(ParticleTypes.SOUL, t.getX(), t.getY() + 1.0D, t.getZ(), 14, 0.3, 0.5, 0.3, 0.02);
            t.kill();
        } else {
            if (t instanceof AoeUnitEntity u) u.setOwner(newOwner);
            else if (t instanceof VillagerUnit v) v.setOwner(newOwner);
            if (t instanceof net.minecraft.world.entity.Mob tm) tm.setTarget(null);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, t.getX(), t.getY() + 1.0D, t.getZ(), 16, 0.4, 0.6, 0.4, 0.02);
            sl.playSound(null, t.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 0.5F, 1.6F);
        }
        monk.setTarget(null);
        if (monk.ownerHasTech("theocracy")) {            // Theocracy: các Monk khác cùng nhắm mục tiêu này không phải nghỉ
            List<AoeUnitEntity> others = sl.getEntitiesOfClass(AoeUnitEntity.class, monk.getBoundingBox().inflate(16.0D),
                    u -> u != monk && u.getUnit().tags.contains("monk") && u.getTarget() == t);
            for (AoeUnitEntity o : others) o.setMonkRecharge(0);
        }
    }
}

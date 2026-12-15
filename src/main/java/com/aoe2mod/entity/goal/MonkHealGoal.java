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

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/** Monk chữa lành đồng đội bị thương (lính, dân làng cùng chủ / đồng minh, chính người chơi). Không tốn gì; 1.5 máu mỗi giây. */
public class MonkHealGoal extends Goal {
    private final AoeUnitEntity monk;
    private LivingEntity patient;
    private int scan;

    public MonkHealGoal(AoeUnitEntity monk) {
        this.monk = monk;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private double range() { return MonkTech.HEAL_RANGE + monk.getCivRange(); }

    private boolean wounded(LivingEntity e) {
        if (e == monk || !e.isAlive() || e.getHealth() >= e.getMaxHealth()) return false;
        if (e instanceof Player p) return monk.getOwnerUUID().filter(p.getUUID()::equals).isPresent() || monk.isAlliedTo(p);
        if (e instanceof AoeUnitEntity u) return monk.isAlliedTo(u);
        if (e instanceof VillagerUnit v) return v.getOwnerUUID().isPresent() && v.getOwnerUUID().equals(monk.getOwnerUUID());
        return false;
    }

    @Override
    public boolean canUse() {
        if (monk.getTarget() != null || monk.getOwnerUUID().isEmpty() || monk.getCommand() == com.aoe2mod.unit.UnitCommand.MOVE) return false;      // v950: lệnh đi thắng việc tự chữa
        if (++scan < 10) return false;
        scan = 0;
        List<LivingEntity> near = monk.level().getEntitiesOfClass(LivingEntity.class, monk.getBoundingBox().inflate(16.0D),
                e -> (e instanceof Player || e instanceof AoeUnitEntity || e instanceof VillagerUnit) && wounded(e));
        patient = near.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(monk))).orElse(null);
        return patient != null;
    }

    @Override
    public boolean canContinueToUse() {
        return patient != null && wounded(patient) && monk.getTarget() == null && monk.getCommand() != com.aoe2mod.unit.UnitCommand.MOVE && monk.distanceToSqr(patient) < 24 * 24;
    }

    @Override public void stop() { patient = null; monk.getNavigation().stop(); }

    @Override
    public void tick() {
        monk.getLookControl().setLookAt(patient, 30.0F, 30.0F);
        double r = range();
        if (monk.distanceToSqr(patient) > (r - 1.5D) * (r - 1.5D)) {
            monk.getNavigation().moveTo(patient, 1.0D);
            return;
        }
        monk.getNavigation().stop();
        if (monk.tickCount % 20 == 0 && monk.level() instanceof ServerLevel sl) {
            patient.heal(1.5F);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, patient.getX(), patient.getY() + patient.getBbHeight() * 0.6D, patient.getZ(), 4, 0.3, 0.4, 0.3, 0.0);
            sl.sendParticles(ParticleTypes.END_ROD, monk.getX(), monk.getY() + 2.1D, monk.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
            if (monk.tickCount % 60 == 0) sl.playSound(null, monk.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.6F, 1.2F);
        }
    }
}

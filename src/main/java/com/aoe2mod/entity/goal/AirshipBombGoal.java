package com.aoe2mod.entity.goal;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.SiegeBoulder;
import com.aoe2mod.unit.UnitCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.UUID;

/**
 * v613 Airship (Illager, không quân): bay chậm tới ngay trên đầu mục tiêu (lính hoặc công trình được lệnh) rồi thả bom TNT xuống
 * (SiegeBoulder.setBomb: nổ diện rộng, CHỈ gây sát thương, không phá khối). Pillager ngồi trên thuyền tự vệ: bắn tên vào kẻ địch
 * trong ~14 block mà bom chưa với tới. Số liệu tự đặt, CHƯA cân bằng.
 */
public class AirshipBombGoal extends Goal {
    private static final double OVER = 2.6D;          // cách mục tiêu theo phương ngang tới mức này thì thả bom
    private static final double SHOT_RANGE = 14.0D;

    private final AoeUnitEntity unit;
    private int bombCd = 20, shotCd = 20, repath;

    public AirshipBombGoal(AoeUnitEntity unit) {
        this.unit = unit;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private OwnedBlockEntity building() {
        if (!(unit.level() instanceof ServerLevel sl) || unit.getSiegeTarget() == null) return null;
        UUID o = unit.getOwnerUUID().orElse(null);
        OwnedBlockEntity be = BuildingHealth.at(sl, unit.getSiegeTarget());
        if (be != null && o != null && BuildingHealth.isEnemy(sl, o, be)) return be;
        unit.setSiegeTarget(null);
        return null;
    }

    @Override
    public boolean canUse() {
        LivingEntity t = unit.getTarget();
        return (t != null && t.isAlive()) || building() != null;
    }

    @Override public boolean canContinueToUse() { return canUse(); }
    @Override public void start() { unit.setAggressive(true); bombCd = Math.max(bombCd, 10); }
    @Override public void stop() { unit.setAggressive(false); unit.getNavigation().stop(); }
    @Override public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        if (!(unit.level() instanceof ServerLevel sl)) return;
        LivingEntity t = unit.getTarget();
        boolean foe = t != null && t.isAlive();
        OwnedBlockEntity be = foe ? null : building();
        if (!foe && be == null) return;
        Vec3 at = foe ? t.position() : BuildingHealth.closestPoint(be, unit.position());
        double dx = at.x - unit.getX(), dz = at.z - unit.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        unit.getLookControl().setLookAt(at.x, at.y, at.z, 20.0F, 20.0F);
        if (flat > OVER && unit.getCommand() != UnitCommand.HOLD) {
            unit.getMoveControl().setWantedPosition(at.x, unit.getY(), at.z, 1.0D);      // v686: ra lệnh bay mỗi tick (không dựng lại đường 8 tick một lần nên không giật)
        } else if (flat <= OVER) {
            unit.getMoveControl().setWantedPosition(unit.getX(), unit.getY(), unit.getZ(), 0.0D);
        }
        if (--bombCd <= 0 && flat <= OVER + 1.5D) {
            bombCd = Math.max(30, com.aoe2mod.unit.Balance.interval(unit.getUnit()));
            float ud = (float) unit.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * 1.6F;
            float bd = 14.0F;
            SiegeBoulder bomb = new SiegeBoulder(sl, unit, ud, bd, 2.6F, false).setBomb();
            bomb.setPos(unit.getX(), unit.getY() - 0.4D, unit.getZ());
            bomb.setDeltaMovement(unit.getDeltaMovement().x * 0.5D, -0.15D, unit.getDeltaMovement().z * 0.5D);
            sl.addFreshEntity(bomb);
            unit.playSound(SoundEvents.TNT_PRIMED, 0.9F, 1.0F);
        }
        if (foe && --shotCd <= 0 && flat > OVER + 1.5D && flat <= SHOT_RANGE && unit.getSensing().hasLineOfSight(t)) {      // Pillager tự vệ
            shotCd = 36;
            Arrow a = new com.aoe2mod.entity.UnitArrow(sl, unit);
            a.setBaseDamage(2.4D + unit.getSmithProj());
            a.pickup = AbstractArrow.Pickup.DISALLOWED;
            double ex = t.getX() - unit.getX(), ey = t.getEyeY() - 1.1D - a.getY(), ez = t.getZ() - unit.getZ();
            double fl = Math.sqrt(ex * ex + ez * ez);
            a.shoot(ex, ey + fl * 0.15D, ez, 2.2F, 2.0F);
            sl.addFreshEntity(a);
            unit.playSound(SoundEvents.CROSSBOW_SHOOT, 1.0F, 1.0F);
        }
    }
}

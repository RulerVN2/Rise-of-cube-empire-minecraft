package com.solegendary.reignofnether.unit.goals;

import com.solegendary.reignofnether.entities.ThrownTorch;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.unit.interfaces.AttackerUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;

/** ROCE (Illager Raider): attacks an enemy building by throwing torches from up to {@link #RANGE} blocks away instead of walking up to it.
 *  Everything else (walking to the building, the attack rhythm, the damage per hit) is the melee goal's; only "in reach" and "hit" differ. */
public class TorchBuildingGoal extends MeleeAttackBuildingGoal {
    public static final double RANGE = 7.0;

    public TorchBuildingGoal(Mob mob) { super(mob); }

    private double rangeToBuilding() {
        BlockPos g = buildingTarget.getClosestGroundPos(mob.getOnPos(), 1);
        double dx = mob.getX() - (g.getX() + 0.5), dz = mob.getZ() - (g.getZ() + 0.5);
        return Math.sqrt(dx * dx + dz * dz);
    }

    @Override
    public boolean isAttacking() {
        return buildingTarget != null && rangeToBuilding() <= RANGE;
    }

    @Override
    public void tick() {
        if (buildingTarget != null && isAttacking() && !mob.getNavigation().isDone())
            mob.getNavigation().stop();      // in range: stand and throw
        super.tick();
    }

    @Override
    protected void doBuildingAttack() {
        mob.swing(InteractionHand.MAIN_HAND);
        AttackerUnit unit = (AttackerUnit) mob;
        ticksToNextBlockBreak = (int) unit.getAttackCooldown();
        ThrownTorch t = new ThrownTorch(EntityRegistrar.THROWN_TORCH.get(), mob.level());
        t.setOwner(mob);
        t.buildingDamage = unit.getUnitAttackDamage() * buildingTarget.getMeleeDamageMult() * unit.getBuildingDamageMultiplier();
        BlockPos c = buildingTarget.centrePos;
        t.target = new BlockPos(c.getX(), buildingTarget.originPos.getY() + 1, c.getZ());
        t.setPos(mob.getX(), mob.getEyeY() - 0.1, mob.getZ());
        double dx = c.getX() + 0.5 - t.getX(), dy = buildingTarget.originPos.getY() + 2.5 - t.getY(), dz = c.getZ() + 0.5 - t.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        t.shoot(dx, dy + h * 0.09, dz, 1.0F, 1.0F);
        mob.level().addFreshEntity(t);
        buildingTarget.lastAttacker = mob;
    }
}

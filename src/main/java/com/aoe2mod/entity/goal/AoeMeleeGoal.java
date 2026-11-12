package com.aoe2mod.entity.goal;

import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/**
 * v203: đánh gần như MeleeAttackGoal của vanilla (đuổi theo, vung đòn khi đủ gần) nhưng nhịp đánh 20 tick được chia cho
 * (1 + tốc độ đánh cộng thêm của lính): hiện dùng cho aura Oriflamme của Franks (xem AoeUnitEntity#getCivRate).
 */
public class AoeMeleeGoal extends MeleeAttackGoal {
    private final AoeUnitEntity unit;
    private int cooldown;

    public AoeMeleeGoal(AoeUnitEntity unit, double speed, boolean followEvenIfNotSeen) {
        super(unit, speed, followEvenIfNotSeen);
        this.unit = unit;
    }

    @Override
    public void start() {
        super.start();
        cooldown = 0;
    }

    private int throwCooldown;

    /** Ninja: ném phi tiêu vào Skirmisher khi còn cách 3-9 block (vừa chạy tới vừa ném), tới gần thì chém. */
    private void maybeThrowShuriken(LivingEntity target, double distSqr) {
        if (throwCooldown > 0) { throwCooldown--; return; }
        String id = unit.getUnit().id;
        if (!id.endsWith("ninja") || !(target instanceof AoeUnitEntity tu) || !tu.getUnit().tags.contains("skirmisher")) return;
        if (distSqr < 9.0D || distSqr > 81.0D || !unit.getSensing().hasLineOfSight(target)) return;
        boolean elite = id.startsWith("elite_");
        net.minecraft.world.item.Item star = elite ? com.aoe2mod.registry.ModItems.ELITE_NINJA_SHURIKEN.get() : com.aoe2mod.registry.ModItems.NINJA_SHURIKEN.get();
        com.aoe2mod.entity.ThrownJavelin proj = new com.aoe2mod.entity.ThrownJavelin(unit.level(), unit, new net.minecraft.world.item.ItemStack(star), elite ? 2.4D : 1.9D).withKind(1, star);
        proj.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
        double dx = target.getX() - unit.getX(), dz = target.getZ() - unit.getZ(), dy = target.getEyeY() - 1.1D - proj.getY();
        double flat = Math.sqrt(dx * dx + dz * dz);
        proj.shoot(dx, dy + flat * 0.08D, dz, 1.8F, 1.2F);
        unit.swing(InteractionHand.OFF_HAND);
        unit.playSound(net.minecraft.sounds.SoundEvents.TRIDENT_THROW, 0.8F, 1.5F);
        unit.level().addFreshEntity(proj);
        throwCooldown = Math.max(8, (int) Math.round(24.0D / (1.0D + unit.getCivRate())));
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target, double distSqr) {
        maybeThrowShuriken(target, distSqr);
        if (cooldown > 0) cooldown--;
        if (cooldown <= 0 && distSqr <= getAttackReachSqr(target)) {
            cooldown = Math.max(8, (int) Math.round(20.0D / (1.0D + unit.getCivRate())));
            unit.swing(InteractionHand.MAIN_HAND);
            boolean hit = unit.doHurtTarget(target);
            if (hit) com.aoe2mod.event.HitEvents.ensureMeleeFx(unit, target, (float) unit.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));
        }
    }
}

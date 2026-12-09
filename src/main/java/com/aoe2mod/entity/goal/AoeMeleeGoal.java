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

    private int lanceCooldown;

    /**
     * v478 Fire Lancer (như AoE2 DE): trước khi áp sát phun một loạt lửa tầm ngắn (3 phát xuyên giáp), nạp lại 30 giây;
     * không dùng lên công trình / máy công thành. Sau đó đánh giáp lá cà như thường.
     */
    private void maybeFireVolley(LivingEntity target, double distSqr) {
        if (lanceCooldown > 0) { lanceCooldown--; return; }
        String id = unit.getUnit().id;
        if (!id.endsWith("fire_lancer")) return;
        if (target instanceof AoeUnitEntity tu && tu.getUnit().tags.stream().anyMatch(t -> t.startsWith("siege"))) return;
        if (distSqr < 4.0D || distSqr > 49.0D || !unit.getSensing().hasLineOfSight(target)) return;     // 2 - 7 block
        boolean elite = id.startsWith("elite_");
        float dmg = elite ? 4.0F : 3.0F;
        net.minecraft.world.phys.Vec3 aim = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        unit.swing(InteractionHand.MAIN_HAND);
        com.aoe2mod.entity.ShotFx.fireJet(unit, aim);
        for (int i = 0; i < 3; i++) {                                         // 3 phát; bỏ khung miễn sát thương giữa các phát
            target.invulnerableTime = 0;
            target.hurt(unit.damageSources().mobAttack(unit), dmg);
        }
        target.setSecondsOnFire(2);
        unit.openingVolleys++;
        lanceCooldown = 600;
    }

    /**
     * v543: tầm đánh tính theo thân thật: lính cưỡi ngựa ngồi giữa lưng ngựa (rộng 1,4) và cao hơn mục tiêu ~1 block, nên công thức vanilla
     * (2 x bề rộng người cưỡi) gần như không bao giờ chạm tới: kỵ binh cứ chạy vòng mà không chém (lỗi "Cavalry thua Crossbowman").
     * Nay: nửa bề rộng thân (ngựa nếu đang cưỡi) + nửa bề rộng mục tiêu + 1,2 block, cộng phần chênh độ cao khi đang cưỡi.
     */
    @Override
    protected double getAttackReachSqr(LivingEntity target) {
        net.minecraft.world.entity.Entity body = unit.getVehicle() != null ? unit.getVehicle() : unit;
        double r = body.getBbWidth() * 0.5D + target.getBbWidth() * 0.5D + (unit.getVehicle() != null ? 2.0D : 1.2D);       // v645: kỵ binh có cán giáo dài hơn; log CI cavalryBeatsCrossbow: ngựa lượn ở cách 3,3-4 block mà không chém được lần nào
        double up = unit.getVehicle() != null ? 1.2D : 0.0D;
        return Math.max(super.getAttackReachSqr(target), r * r + up * up);
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target, double distSqr) {
        maybeFireVolley(target, distSqr);
        maybeThrowShuriken(target, distSqr);
        if (cooldown > 0) cooldown--;
        if (cooldown <= 0 && distSqr <= getAttackReachSqr(target)) {
            var bal = com.aoe2mod.unit.Balance.of(unit.getUnit().id);
            int base = bal != null && bal.range() <= 0 ? bal.cd() : 20;          // v540: nhịp đánh theo bảng cân bằng
            cooldown = Math.max(8, (int) Math.round(base / (1.0D + unit.getCivRate()) / (com.aoe2mod.ability.UnitAbilities.bloodlusting(unit) ? com.aoe2mod.ability.UnitAbilities.BLOODLUST_ATTACK_SPEED : 1.0D)));
            unit.swing(InteractionHand.MAIN_HAND);
            boolean hit = unit.doHurtTarget(target);
            if (hit) com.aoe2mod.event.HitEvents.ensureMeleeFx(unit, target, (float) unit.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));
        }
    }
}

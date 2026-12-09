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

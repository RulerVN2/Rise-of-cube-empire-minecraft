package com.aoe2mod.entity.goal;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.unit.UnitCommand;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;

/** Đi dạo ngẫu nhiên, chỉ khi lệnh là WANDER. */
public class UnitWanderGoal extends WaterAvoidingRandomStrollGoal {
    private final AoeUnitEntity unit;

    public UnitWanderGoal(AoeUnitEntity unit, double speed) {
        super(unit, speed);
        this.unit = unit;
    }

    @Override
    public boolean canUse() {
        return unit.getCommand() == UnitCommand.WANDER && super.canUse();
    }
}

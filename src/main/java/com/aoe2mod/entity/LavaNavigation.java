package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** v771: điều hướng của Strider: lava cũng là điểm đứng hợp lệ (như StriderPathNavigation vanilla), và tính lại đường khi đang trôi trong lava. */
public class LavaNavigation extends UnitNavigation {
    public LavaNavigation(Mob mob, Level level) { super(mob, level); }

    @Override
    public boolean isStableDestination(BlockPos pos) {
        return this.level.getBlockState(pos).is(Blocks.LAVA) || super.isStableDestination(pos);
    }

    @Override
    protected boolean canUpdatePath() { return this.mob.onGround() || this.mob.isInLava() || super.canUpdatePath(); }
}

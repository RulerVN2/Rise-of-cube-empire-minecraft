package com.aoe2mod.block;

import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * v824: RoN WalkableMagmaBlock: a magma floor a Magma Cube (size 4+, Cube Magma research) leaves behind for 5 seconds. Stepping on it hurts for 3 every second,
 * except for sneaking and fire-proof creatures and the Nether faction's own units.
 */
public class WalkableMagmaBlock extends Block {
    public static final int DAMAGE_DELAY = 20, DAMAGE = 3;

    public WalkableMagmaBlock(Properties props) { super(props); }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity e) {
        if (level.isClientSide || !(e instanceof LivingEntity) || e.isSteppingCarefully() || e.fireImmune() || e.tickCount % DAMAGE_DELAY != 0) return;
        if (e instanceof AoeUnitEntity u && com.aoe2mod.civ.Civ.byId("nether").has(u.getUnit().id)) return;
        e.hurt(e.damageSources().hotFloor(), DAMAGE);
    }
}

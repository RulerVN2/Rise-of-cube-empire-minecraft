package com.aoe2mod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * v663: glowing portal face of Nether buildings (replaces purple glass). Drawn like a real Nether portal but decoration only:
 * teleports nobody, spawns no Zombified Piglins, not removed when the frame isn't an obsidian frame.
 */
public class NetherGateBlock extends NetherPortalBlock {
    public NetherGateBlock(Properties props) { super(props); }

    @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) { }
    @Override public boolean isRandomlyTicking(BlockState state) { return false; }
    @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) { }
    @Override public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) { return state; }
    @Override public boolean skipRendering(BlockState state, BlockState adjacent, Direction dir) { return adjacent.is(this) || super.skipRendering(state, adjacent, dir); }
}

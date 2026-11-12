package com.aoe2mod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Đất cày của ruộng Villager: cao 15/16 như farmland, luôn "ẩm", không bị giẫm thành đất, texture luống riêng. */
public class FieldSoilBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 15, 16);

    public FieldSoilBlock(Properties props) {
        super(props);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }
}

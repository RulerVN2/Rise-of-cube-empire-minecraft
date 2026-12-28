package com.aoe2mod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;

/** The Villager farm's wheat (8 stages, own texture). Grows on FieldSoilBlock (or vanilla farmland); the soil always counts as moist. */
public class FieldCropBlock extends CropBlock {
    public FieldCropBlock(Properties props) {
        super(props);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getBlock() instanceof FieldSoilBlock || state.is(Blocks.FARMLAND);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return Items.WHEAT_SEEDS;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getRawBrightness(pos, 0) < 9) return;
        int age = getAge(state);
        if (age >= getMaxAge()) return;
        float f = 1.0F;                                           // like vanilla: moist soil +3, the 8 neighbours +0.75; a solid field so halve it
        BlockPos below = pos.below();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getBlockState(below.offset(dx, 0, dz)).getBlock() instanceof FieldSoilBlock)
                    f += (dx == 0 && dz == 0) ? 3.0F : 0.75F;
            }
        }
        f /= 2.0F;
        if (ForgeHooks.onCropsGrowPre(level, pos, state, random.nextInt((int) (25.0F / f) + 1) == 0)) {
            level.setBlock(pos, getStateForAge(age + 1), 2);
            ForgeHooks.onCropsGrowPost(level, pos, state);
        }
    }
}

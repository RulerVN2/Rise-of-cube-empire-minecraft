package com.aoe2mod.block;

import com.aoe2mod.economy.DepositKind;
import com.aoe2mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/**
 * Gold / stone / berry bush / fish deposits. Mining doesn't break the block but drains the reserve; when empty the model changes and it slowly refills.
 * Berry bushes and fish deposits are small blocks, the fish deposit holds water (waterlogged).
 */
public class DepositBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty DEPLETED = BooleanProperty.create("depleted");
    private static final VoxelShape BUSH_SHAPE = net.minecraft.world.level.block.Block.box(0, 0, 0, 16, 15, 16);
    private static final VoxelShape FISH_SHAPE = net.minecraft.world.level.block.Block.box(1, 0, 1, 15, 6, 15);

    private static final VoxelShape TALL_SHAPE = net.minecraft.world.level.block.Block.box(0, 0, 0, 16, 24, 16);

    public final DepositKind kind;

    public DepositBlock(DepositKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(DEPLETED, false).setValue(BlockStateProperties.WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(DEPLETED, BlockStateProperties.WATERLOGGED);
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return switch (kind) {
            case BERRIES -> BUSH_SHAPE;
            case FISH -> FISH_SHAPE;
            default -> Shapes.block();
        };
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        if (kind == DepositKind.BERRIES || kind == DepositKind.FISH) return Shapes.empty();
        return TALL_SHAPE;                                                  // v321: 1.5 blocks tall like a fence: units / villagers can't jump or climb over gold / stone deposits
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        boolean water = ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER;
        return defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, water || kind == DepositKind.FISH);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DepositBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.DEPOSIT.get(), DepositBlockEntity::serverTick);
    }

    /** Ambient effects of deposits (client): gold glitter, stone dust / small sparks, bushes dropping leaves and berries, fish splashing. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource r) {
        boolean dep = state.getValue(DEPLETED);
        double x = pos.getX() + r.nextDouble(), y = pos.getY() + 0.3D + r.nextDouble() * 0.9D, z = pos.getZ() + r.nextDouble();
        switch (kind) {
            case GOLD -> {
                if (dep) { if (r.nextInt(8) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, x, pos.getY() + 1.0D, z, 0.0D, 0.01D, 0.0D); }
                else {
                    if (r.nextInt(3) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.WAX_OFF, x, y, z, 0.0D, 0.0D, 0.0D);        // gold glitter
                    if (r.nextInt(7) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD, x, y, z, 0.0D, 0.02D, 0.0D);
                }
            }
            case STONE -> {
                if (r.nextInt(dep ? 14 : 8) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.CLOUD, x, pos.getY() + 1.0D, z, 0.0D, 0.015D, 0.0D);
                if (!dep && r.nextInt(10) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, x, y, z, 0.0D, 0.0D, 0.0D);
            }
            case BERRIES -> {
                if (!dep && r.nextInt(6) == 0) level.addParticle(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.FALLING_DUST,
                        net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH.defaultBlockState()), x, y, z, 0.0D, -0.02D, 0.0D);                       // small falling leaves
                if (!dep && r.nextInt(12) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, x, y, z, 0.0D, 0.0D, 0.0D);
                if (!dep && r.nextInt(16) == 0) level.addParticle(new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM,
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SWEET_BERRIES)), x, y, z, 0.0D, 0.03D, 0.0D);
            }
            case FISH -> {
                if (r.nextInt(5) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.BUBBLE_POP, x, pos.getY() + 0.6D, z, 0.0D, 0.0D, 0.0D);
                if (r.nextInt(9) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.FISHING, x, pos.getY() + 0.7D, z, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** Take one "chunk" of resource. Returns 0 if empty. */
    public static int harvest(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof DepositBlock d) || state.getValue(DEPLETED)) return 0;
        if (level.getBlockEntity(pos) instanceof DepositBlockEntity be) return be.take(d.kind.chunk * 3);
        return 0;
    }
}

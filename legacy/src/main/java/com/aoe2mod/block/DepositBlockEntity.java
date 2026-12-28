package com.aoe2mod.block;

import com.aoe2mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Remaining reserve of a deposit; slowly refills per DepositKind.regenTicks. */
public class DepositBlockEntity extends BlockEntity {
    private int amount;
    private int regenCounter;

    public DepositBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DEPOSIT.get(), pos, state);
        this.amount = state.getBlock() instanceof DepositBlock d ? d.kind.max : 0;
    }

    public int getAmount() { return amount; }

    /** Take at most `want` units, returns the amount actually taken. Updates the empty state. */
    public int take(int want) {
        int taken = Math.min(want, amount);
        amount -= taken;
        setChanged();
        refreshState();
        return taken;
    }

    private void refreshState() {
        if (level == null || !(getBlockState().getBlock() instanceof DepositBlock d)) return;
        boolean depleted = amount < d.kind.chunk;
        if (getBlockState().getValue(DepositBlock.DEPLETED) != depleted) {
            level.setBlock(worldPosition, getBlockState().setValue(DepositBlock.DEPLETED, depleted), 3);
            if (level instanceof net.minecraft.server.level.ServerLevel sl) {          // empty: crumbles; refilled: sparkles
                double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 0.6, z = worldPosition.getZ() + 0.5;
                if (depleted) {
                    sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, getBlockState()), x, y, z, 30, 0.4D, 0.4D, 0.4D, 0.1D);
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, x, y, z, 8, 0.4D, 0.3D, 0.4D, 0.03D);
                    sl.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.AMETHYST_CLUSTER_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 0.8F);
                } else {
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, x, y, z, 8, 0.4D, 0.3D, 0.4D, 0.0D);
                    sl.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 1.3F);
                }
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DepositBlockEntity be) {
        if (!(state.getBlock() instanceof DepositBlock d) || be.amount >= d.kind.max) return;
        if (++be.regenCounter >= d.kind.regenTicks) {
            be.regenCounter = 0;
            be.amount++;
            be.setChanged();
            be.refreshState();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Amount", amount);
        tag.putInt("Regen", regenCounter);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        amount = tag.getInt("Amount");
        regenCounter = tag.getInt("Regen");
    }
}

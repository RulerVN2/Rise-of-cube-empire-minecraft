package com.aoe2mod.entity.goal;

import com.aoe2mod.economy.FarmPlots;
import com.aoe2mod.economy.Profession;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** The Villager walks to the farm spot (beside a Mill/Town Center) then builds cell by cell: water in the middle, then farmland + seeds. */
public class FarmBuildGoal extends Goal {
    private static final int STEP_TICKS = 8;
    private static final int TIMEOUT = 3600;

    private final VillagerUnit villager;
    private int cell;
    private int timer;
    private int elapsed;
    private int repath;

    public FarmBuildGoal(VillagerUnit villager) {
        this.villager = villager;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() { return villager.getFarmOrder() != null && !villager.level().isClientSide; }

    @Override public boolean canContinueToUse() { return canUse(); }

    @Override
    public void start() {
        cell = 0;
        timer = 0;
        elapsed = 0;
        villager.setProfession(Profession.FARMER);        // hold the hoe
    }

    @Override
    public void tick() {
        BlockPos plot = villager.getFarmOrder();
        if (plot == null || !(villager.level() instanceof ServerLevel level)) return;
        if (++elapsed > TIMEOUT) {
            villager.cancelFarmOrder(true);
            return;
        }
        villager.getLookControl().setLookAt(plot.getX() + 0.5, plot.getY(), plot.getZ() + 0.5);
        if (villager.distanceToSqr(plot.getX() + 0.5, plot.getY(), plot.getZ() + 0.5) > 20.0D) {
            villager.setActivity(VillagerUnit.ACT_MOVING, 0);
            villager.moveToSmart(plot, 1.1D, 2);
            return;
        }
        villager.getNavigation().stop();
        villager.setActivity(VillagerUnit.ACT_BUILDING, cell * 100 / FarmPlots.CELLS);
        if (++timer < STEP_TICKS) return;
        timer = 0;
        villager.swing(InteractionHand.MAIN_HAND);
        FarmPlots.build(level, plot, cell);
        level.playSound(null, FarmPlots.cell(plot, cell), cell == 0 ? SoundEvents.BUCKET_EMPTY : SoundEvents.HOE_TILL,
                SoundSource.BLOCKS, 0.7F, 1.0F);
        if (++cell >= FarmPlots.CELLS) {
            villager.finishFarmOrder();
            ServerPlayer owner = villager.getOwnerUUID().map(id -> level.getServer().getPlayerList().getPlayer(id)).orElse(null);
            if (owner != null) owner.displayClientMessage(Component.translatable("message.aoe2.farm.done"), true);
        }
    }

    @Override
    public void stop() { villager.setActivity(VillagerUnit.ACT_IDLE, 0); }
}

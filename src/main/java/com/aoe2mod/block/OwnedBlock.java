package com.aoe2mod.block;

import com.aoe2mod.economy.AreaKind;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import com.aoe2mod.play.PlayStyle;
import com.aoe2mod.play.PlayStyleData;
import com.aoe2mod.registry.ModBlockEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

/** Khối Work Area / Drop-off: nhớ người đặt, Villager của người đó sẽ dùng khối này. */
public class OwnedBlock extends BaseEntityBlock {
    public final AreaKind kind;

    public OwnedBlock(AreaKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;        // BaseEntityBlock mặc định là INVISIBLE
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OwnedBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer != null && level.getBlockEntity(pos) instanceof OwnedBlockEntity be) be.setOwner(placer.getUUID());
    }

    /** Lõi bị phá (không phải chỉ bị bỏ nạp): bỏ chỗ ở và gỡ hitbox của công trình. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level instanceof net.minecraft.server.level.ServerLevel sl) {
            if (level.getBlockEntity(pos) instanceof OwnedBlockEntity be) be.onDestroyed(sl);
            else { com.aoe2mod.pop.PopData.removeHousing(sl, pos); com.aoe2mod.game.DefeatData.removeKey(sl, pos); }
            com.aoe2mod.network.HitboxSync.markDirty(level);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || !(com.aoe2mod.economy.TrainRecipe.usable(kind) || kind.defends() || kind.isGate())) return null;     // v290: cổng cũng cần ticker (trước đây không có => GateLogic không bao giờ chạy, cổng đóng mãi)
        return createTickerHelper(type, ModBlockEntities.OWNED.get(), OwnedBlockEntity::serverTick);
    }

    /** Chuột phải vào lõi công trình huấn luyện (Town Center, Barracks, Archery Range, Stable): mở bảng huấn luyện (chỉ ở cách chơi RTS, chỉ chủ công trình). */
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!com.aoe2mod.economy.TrainRecipe.usable(kind)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof net.minecraft.server.level.ServerPlayer sp) || !(level.getBlockEntity(pos) instanceof OwnedBlockEntity be)) return InteractionResult.PASS;
        if (be.getOwner() != null && !be.getOwner().equals(player.getUUID())) {
            player.displayClientMessage(Component.translatable("message.aoe2.train.not_owner"), true);
            return InteractionResult.CONSUME;
        }
        if (PlayStyleData.current(level) != PlayStyle.RTS) {
            player.displayClientMessage(Component.translatable("message.aoe2.train.adventure"), true);
            return InteractionResult.CONSUME;
        }
        com.aoe2mod.network.ModNetwork.openTrainMenu(sp, pos, be);
        return InteractionResult.CONSUME;
    }
}

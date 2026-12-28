package com.aoe2mod.mixin;

import com.aoe2mod.game.MapRestore;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** v696: record a block's original state before it changes, so "Play again" restores terrain (see MapRestore). */
@Mixin(Level.class)
public class LevelSetBlockMixin {
    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
            at = @At("HEAD"))
    private void aoe2$recordBlock(BlockPos pos, BlockState state, int flags, int depth, CallbackInfoReturnable<Boolean> cir) {
        if (!MapRestore.recording()) return;
        Level self = (Level) (Object) this;
        if (self instanceof ServerLevel sl && sl.dimension() == Level.OVERWORLD && !self.isOutsideBuildHeight(pos)) MapRestore.record(pos.immutable(), self.getBlockState(pos));
    }
}

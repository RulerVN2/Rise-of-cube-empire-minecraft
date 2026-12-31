package com.solegendary.reignofnether.mixin;

import com.solegendary.reignofnether.roce.MapRestore;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** ROCE: records the original state of a block before it changes, so /rts-reset can restore the terrain (see MapRestore). */
@Mixin(Level.class)
public class LevelSetBlockMixin {
    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
            at = @At("HEAD"))
    private void roce$recordBlock(BlockPos pos, BlockState state, int flags, int depth, CallbackInfoReturnable<Boolean> cir) {
        Level self = (Level) (Object) this;
        com.solegendary.reignofnether.sandbox.TerrainEdit.capture(self, pos);     // sandbox terrain undo
        com.solegendary.reignofnether.sandbox.CampaignSnapshot.record(self, pos);     // campaign test reset
        if (!MapRestore.recording()) return;
        if (self instanceof ServerLevel sl && sl.dimension() == Level.OVERWORLD && !self.isOutsideBuildHeight(pos))
            MapRestore.record(pos.immutable(), self.getBlockState(pos));
    }
}

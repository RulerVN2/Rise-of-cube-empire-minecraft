package com.aoe2mod.ability;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** v815: blocks placed by an ability that disappear after a while (RoN Spin Webs: 6 s). Not saved: a reload keeps the blocks. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class TempBlocks {
    private TempBlocks() {}

    private record Entry(ServerLevel level, BlockPos pos, Block block, long until) {}
    private static final List<Entry> LIST = new ArrayList<>();

    public static void add(ServerLevel level, List<BlockPos> ps, Block b, int ticks) {
        long until = level.getGameTime() + ticks;
        for (BlockPos p : ps) LIST.add(new Entry(level, p.immutable(), b, until));
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || LIST.isEmpty()) return;
        for (Iterator<Entry> it = LIST.iterator(); it.hasNext(); ) {
            Entry en = it.next();
            if (en.level.getGameTime() < en.until) continue;
            if (en.level.getBlockState(en.pos).is(en.block)) en.level.setBlock(en.pos, Blocks.AIR.defaultBlockState(), 3);
            it.remove();
        }
    }
}

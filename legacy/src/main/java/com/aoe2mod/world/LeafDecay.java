package com.aoe2mod.world;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * v322: canopy leaves decay fast after chopping (vanilla is very slow waiting for random ticks, leaves block the camera and paths).
 * After each chop, scan around the trunk a few times: non-persistent leaves with DISTANCE = 7 (no log within 6 cells) are removed gradually, a few per tick.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class LeafDecay {
    private record Scan(ServerLevel level, BlockPos pos, long due) {}
    private static final List<Scan> SCANS = new ArrayList<>();
    private static final ArrayDeque<Object[]> REMOVE = new ArrayDeque<>();      // {level, pos}
    private static final int PER_TICK = 8;

    private LeafDecay() {}

    /** Call after a log is chopped at `pos`. */
    public static void trigger(ServerLevel level, BlockPos pos) {
        long now = level.getGameTime();
        synchronized (SCANS) {
            for (int d : new int[]{12, 40, 90}) SCANS.add(new Scan(level, pos.immutable(), now + d));      // wait for vanilla to finish updating DISTANCE
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        synchronized (SCANS) {
            for (int i = SCANS.size() - 1; i >= 0; i--) {
                Scan s = SCANS.get(i);
                if (s.level.getGameTime() < s.due) continue;
                SCANS.remove(i);
                scan(s);
            }
        }
        for (int n = 0; n < PER_TICK && !REMOVE.isEmpty(); n++) {
            Object[] o = REMOVE.poll();
            ServerLevel lv = (ServerLevel) o[0];
            BlockPos p = (BlockPos) o[1];
            BlockState st = lv.getBlockState(p);
            if (st.is(BlockTags.LEAVES) && st.hasProperty(LeavesBlock.DISTANCE) && st.getValue(LeavesBlock.DISTANCE) == 7
                    && !(st.hasProperty(LeavesBlock.PERSISTENT) && st.getValue(LeavesBlock.PERSISTENT))) {
                lv.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    private static void scan(Scan s) {
        BlockPos.MutableBlockPos c = new BlockPos.MutableBlockPos();
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                for (int dy = -3; dy <= 16; dy++) {
                    c.set(s.pos.getX() + dx, s.pos.getY() + dy, s.pos.getZ() + dz);
                    if (!s.level.isLoaded(c)) continue;
                    BlockState st = s.level.getBlockState(c);
                    if (!st.is(BlockTags.LEAVES) || !st.hasProperty(LeavesBlock.DISTANCE) || st.getValue(LeavesBlock.DISTANCE) != 7) continue;
                    if (st.hasProperty(LeavesBlock.PERSISTENT) && st.getValue(LeavesBlock.PERSISTENT)) continue;
                    REMOVE.add(new Object[]{s.level, c.immutable()});
                }
            }
        }
    }
}

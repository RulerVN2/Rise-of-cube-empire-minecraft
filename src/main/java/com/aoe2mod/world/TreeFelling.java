package com.aoe2mod.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Như RoN: chặt một khúc gỗ thì các khúc nối ở phía trên đổ xuống (rơi thành khối, vẫn chặt tiếp được, không rơi ra vật phẩm). */
public final class TreeFelling {
    private TreeFelling() {}

    private static final int MAX_LOGS = 24;

    public static void fell(ServerLevel level, BlockPos chopped) {
        List<BlockPos> logs = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(chopped);
        seen.add(chopped);
        while (!queue.isEmpty() && logs.size() < MAX_LOGS) {
            BlockPos p = queue.poll();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = 0; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        BlockPos q = p.offset(dx, dy, dz);
                        if (q.getY() <= chopped.getY() || !seen.add(q)) continue;
                        if (!level.getBlockState(q).is(BlockTags.LOGS) || com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, q)) continue;   // không kéo đổ gỗ của công trình
                        logs.add(q);
                        queue.add(q);
                    }
                }
            }
        }
        logs.sort(java.util.Comparator.comparingInt(BlockPos::getY));
        for (BlockPos q : logs) {
            BlockState st = level.getBlockState(q);
            if (!st.is(BlockTags.LOGS)) continue;
            FallingBlockEntity fb = FallingBlockEntity.fall(level, q, st);
            fb.dropItem = false;
        }
    }
}

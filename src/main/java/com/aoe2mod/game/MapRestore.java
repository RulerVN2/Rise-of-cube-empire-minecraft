package com.aoe2mod.game;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * v696: khôi phục địa hình sau ván. Từ lúc ván bắt đầu, mọi khối bị đổi (Level.setBlock, qua LevelSetBlockMixin) được ghi trạng thái GỐC lần đầu tiên.
 * "Chơi lại" (/aoe2 newgame) trả các khối đó về như cũ, mỗi tick một đợt. Chỉ lưu trong bộ nhớ (khởi động lại server giữa ván thì mất); không lưu dữ liệu block entity (rương...).
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class MapRestore {
    private static final int CAP = 4_000_000;                 // quá ngưỡng thì ngừng ghi (tránh tràn bộ nhớ)
    private static final int PER_TICK = 20_000;
    private static Map<Long, BlockState> orig = new HashMap<>();
    private static boolean recording = false;
    private static boolean restoring = false;
    private static List<Map.Entry<Long, BlockState>> queue = new ArrayList<>();
    private static int qi = 0;
    private static ServerLevel queueLevel;

    public static boolean recording() { return recording && !restoring; }

    public static void start() { if (restoring) return; orig = new HashMap<>(); recording = true; }

    public static int recorded() { return orig.size(); }

    /** Gọi từ mixin trước khi khối đổi. */
    public static void record(BlockPos pos, BlockState before) {
        if (!recording || restoring || orig.size() >= CAP) return;
        orig.putIfAbsent(pos.asLong(), before);
    }

    /** Dừng ghi và xếp hàng trả khối về như cũ; trả số khối sẽ khôi phục. */
    public static int beginRestore(ServerLevel level) {
        recording = false;
        queue = new ArrayList<>(orig.entrySet());
        orig = new HashMap<>();
        qi = 0; queueLevel = level; restoring = !queue.isEmpty();
        return queue.size();
    }

    /** Làm một đợt; true khi xong. */
    public static boolean step(int max) {
        if (!restoring || queueLevel == null) return true;
        int n = 0;
        while (qi < queue.size() && n++ < max) {
            var e = queue.get(qi++);
            BlockPos p = BlockPos.of(e.getKey());
            if (queueLevel.getBlockState(p) != e.getValue()) queueLevel.setBlock(p, e.getValue(), 2 | 16 | 32);
        }
        if (qi >= queue.size()) { restoring = false; queue = new ArrayList<>(); queueLevel = null; return true; }
        return false;
    }

    public static boolean restoring() { return restoring; }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !restoring) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) step(PER_TICK);
    }
}

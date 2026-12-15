package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.network.ModNetwork;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Theo dõi lính / dân làng của mình ở xa (Scout đi dò):
 *  - Gửi vị trí của chúng (mỗi 10 tick) cho minimap: client chỉ có thực thể trong tầm theo dõi nên đơn vị đi xa biến mất khỏi minimap và mất luôn tầm nhìn.
 *  - Giữ chunk quanh đơn vị đang di chuyển ở xa được nạp (ticket 2 chunk, sống 2 giây) để chúng không đứng khựng khi ra khỏi vùng mô phỏng.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class UnitTrackEvents {
    public static final int MAX = 400;
    private static final double FAR = 70.0D;
    private static final TicketType<ChunkPos> FAR_UNIT = TicketType.create("aoe2_far_unit", Comparator.comparingLong(ChunkPos::toLong), 40);
    private static final Set<UUID> HAD = new HashSet<>();

    private record Entry(int id, float x, float z, byte type) {}

    private UnitTrackEvents() {}

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getTickCount() % 10 != 3) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (com.aoe2mod.play.PlayStyleData.current(p.level()) != com.aoe2mod.play.PlayStyle.RTS) continue;
            ServerLevel lv = p.serverLevel();
            List<Entry> far = new ArrayList<>();
            for (Entity e : lv.getAllEntities()) {
                byte type = e instanceof VillagerUnit ? (byte) 2 : e instanceof AoeUnitEntity ? (byte) 1 : -1;
                if (type < 0 || !e.isAlive()) continue;
                UUID o = com.aoe2mod.diplomacy.DiplomacyData.ownerOf(e);
                if (o == null || !o.equals(p.getUUID())) continue;
                double dx = e.getX() - p.getX(), dz = e.getZ() - p.getZ();
                if (dx * dx + dz * dz < FAR * FAR) continue;
                if (far.size() < MAX) far.add(new Entry(e.getId(), (float) e.getX(), (float) e.getZ(), type));
                if (e instanceof Mob m && !m.getNavigation().isDone()) {                      // đang đi ở xa: giữ chunk xung quanh nạp
                    ChunkPos cp = new ChunkPos(e.blockPosition());
                    lv.getChunkSource().addRegionTicket(FAR_UNIT, cp, 2, cp);
                }
            }
            if (far.isEmpty() && !HAD.contains(p.getUUID())) continue;
            if (far.isEmpty()) HAD.remove(p.getUUID()); else HAD.add(p.getUUID());
            int n = far.size();
            int[] ids = new int[n];
            float[] xs = new float[n], zs = new float[n];
            byte[] ts = new byte[n];
            for (int i = 0; i < n; i++) { Entry en = far.get(i); ids[i] = en.id(); xs[i] = en.x(); zs[i] = en.z(); ts[i] = en.type(); }
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ModNetwork.SyncOwnFar(ids, xs, zs, ts));
        }
    }
}

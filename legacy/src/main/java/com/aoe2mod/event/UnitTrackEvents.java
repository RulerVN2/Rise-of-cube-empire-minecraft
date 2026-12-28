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
 * Track own far-off soldiers / villagers (Scout scouting):
 *  - Send their positions (every 10 ticks) for the minimap: the client only has entities in tracking range, so far units vanished from the minimap and lost vision.
 *  - Keep chunks around far moving units loaded (2-chunk ticket, lives 2 s) so they don't freeze leaving the simulation area.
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
                if (e instanceof Mob m && !m.getNavigation().isDone()) {                      // moving far away: keep surrounding chunks loaded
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

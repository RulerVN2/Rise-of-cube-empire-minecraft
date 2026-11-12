package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.network.ModNetwork;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Fog of war giai đoạn 2: chia sẻ tầm nhìn đồng minh. Mỗi giây server gom vị trí (người chơi, lính, dân làng, công trình xong) của mọi chủ
 * rồi gửi cho từng người chơi phần thuộc về ĐỒNG MINH THẬT SỰ (cả hai cùng đặt Ally) trong cùng thế giới. Client dùng chúng làm thêm nguồn nhìn.
 * Spies (Castle, Imperial): người chơi có công nghệ này nhận thêm tầm nhìn của kẻ địch (ENEMY).
 * Không gửi gì nếu không có đồng minh (gửi một gói rỗng đúng một lần khi vừa mất đồng minh để xóa vùng nhìn cũ).
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class AllyVisionEvents {
    public static final int MAX = 700;
    private static final Set<UUID> HAD = new HashSet<>();

    private record Entry(UUID owner, float x, float z, int type) {}

    private AllyVisionEvents() {}

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getTickCount() % 20 != 7) return;
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.size() < 2) { clearAll(players); return; }
        DiplomacyData dip = DiplomacyData.get(server);
        Map<ServerLevel, List<Entry>> byLevel = new HashMap<>();
        for (ServerPlayer p : players) {
            ServerLevel lv = p.serverLevel();
            if (byLevel.containsKey(lv)) continue;
            List<Entry> list = new ArrayList<>();
            for (Entity e : lv.getAllEntities()) {
                UUID o = DiplomacyData.ownerOf(e);
                if (o == null || list.size() > 4000) continue;
                int type = e instanceof Player ? 0 : e instanceof com.aoe2mod.entity.VillagerUnit ? 2 : e instanceof com.aoe2mod.entity.AoeUnitEntity ? 1 : -1;
                if (type >= 0) list.add(new Entry(o, (float) e.getX(), (float) e.getZ(), type));
            }
            for (OwnedBlockEntity be : AreaRegistry.all(lv)) {
                if (be.isRemoved() || be.getOwner() == null || be.getKind().placeable) continue;
                list.add(new Entry(be.getOwner(), be.getBlockPos().getX() + 0.5F, be.getBlockPos().getZ() + 0.5F, 3));
            }
            byLevel.put(lv, list);
        }
        for (ServerPlayer p : players) {
            List<Entry> all = byLevel.get(p.serverLevel());
            Map<UUID, Boolean> ally = new HashMap<>();
            boolean spies = com.aoe2mod.tech.PlayerTechData.get(server).has(p.getUUID(), "spies");      // Spies: thấy tầm nhìn của kẻ địch
            float[] xs = new float[Math.min(MAX, all.size())], zs = new float[xs.length];
            byte[] ts = new byte[xs.length];
            int n = 0;
            Set<Long> seen = new HashSet<>();                                  // thưa hóa: một nguồn mỗi ô 6x6 block / loại (bán kính nhìn >= 24 nên sai số không đáng kể)
            for (Entry en : all) {
                if (n >= xs.length) break;
                if (en.owner().equals(p.getUUID())) continue;
                if (!ally.computeIfAbsent(en.owner(), o -> dip.allied(p.getUUID(), o) || (spies && dip.stance(p.getUUID(), o) == com.aoe2mod.diplomacy.Stance.ENEMY))) continue;
                long key = ((long) Math.floor(en.x() / 6.0F) << 34) ^ ((long) Math.floor(en.z() / 6.0F) << 3) ^ en.type();
                if (!seen.add(key)) continue;
                xs[n] = en.x(); zs[n] = en.z(); ts[n] = (byte) en.type(); n++;
            }
            if (n == 0 && !HAD.contains(p.getUUID())) continue;
            if (n > 0) HAD.add(p.getUUID()); else HAD.remove(p.getUUID());
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ModNetwork.SyncAllyVision(java.util.Arrays.copyOf(xs, n), java.util.Arrays.copyOf(zs, n), java.util.Arrays.copyOf(ts, n)));
        }
    }

    private static void clearAll(List<ServerPlayer> players) {
        for (ServerPlayer p : players) {
            if (HAD.remove(p.getUUID())) ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ModNetwork.SyncAllyVision(new float[0], new float[0], new byte[0]));
        }
    }
}

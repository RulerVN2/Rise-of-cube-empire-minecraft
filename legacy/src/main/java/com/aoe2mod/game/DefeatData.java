package com.aoe2mod.game;

import com.aoe2mod.block.ConstructionSiteBlockEntity;
import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.economy.AreaRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Luật thắng / thua của ván (RTS) và người chơi đã thua / đầu hàng.
 *  - Thua: đầu hàng (/aoe2 surrender), hoặc mất HẾT công trình quan trọng (Town Center, Castle, Barracks, Archery Range, Stable, Siege Workshop;
 *    công trường của loại đó đang dựng vẫn tính) và không dựng lại được trong {@link #GRACE_TICKS}. Chỉ xét người đã từng có công trình quan trọng
 *    ("đã vào ván") và đang online.
 *  - Thắng: có ít nhất 2 người đã vào ván, ít nhất một người đã thua, và mọi người còn lại đều là đồng minh của nhau.
 * Danh sách công trình quan trọng ghi theo vị trí (như PopData) nên công trình ở chunk chưa nạp vẫn được tính.
 *
 * Người chơi đã thua / đầu hàng (kiểu Reign of Nether: /rts-surrender "Surrender and leave the game"). Người đầu hàng mất mọi đơn vị và
 * công trình, chuyển sang chế độ Spectator và không được đặt công trình / huấn luyện nữa. Lưu cùng thế giới.
 * Công trình / lính ở chunk chưa nạp lúc đầu hàng được dọn dần (quét lại mỗi 5 giây khi chúng được nạp), xem {@link #sweep}.
 */
public class DefeatData extends SavedData {
    private static final String NAME = "aoe2_defeat";
    /** Người thua -> tên hiển thị lúc thua. */
    private final Map<UUID, String> defeated = new HashMap<>();
    /** Người đã vào ván (từng có công trình quan trọng) -> tên. */
    private final Map<UUID, String> active = new HashMap<>();
    /** Công trình quan trọng của từng người: khóa "chiều|vị trí". */
    private final Map<UUID, Set<String>> keys = new HashMap<>();
    private boolean ended;
    /** Thời điểm (game time) người chơi hết công trình quan trọng; không lưu (đếm lại sau khi mở lại game). */
    private final Map<UUID, Long> noKeySince = new HashMap<>();
    public static final long GRACE_TICKS = 1200L;     // 60 giây dựng lại

    public static boolean isKeyKind(com.aoe2mod.economy.AreaKind k) {
        return k == com.aoe2mod.economy.AreaKind.TOWN_CENTER || k == com.aoe2mod.economy.AreaKind.BARRACKS
                || k == com.aoe2mod.economy.AreaKind.STABLE || k == com.aoe2mod.economy.AreaKind.SIEGE_WORKSHOP
                || k == com.aoe2mod.economy.AreaKind.WITCH_HUT || k == com.aoe2mod.economy.AreaKind.CRYPT || k == com.aoe2mod.economy.AreaKind.SWAMP_NEST;
    }

    private static String keyOf(ServerLevel l, BlockPos p) { return l.dimension().location() + "|" + p.asLong(); }

    /** Công trình quan trọng tại pos thuộc `owner` (hoặc bỏ nếu on = false). Gọi từ OwnedBlockEntity. */
    public static void setKey(ServerLevel level, UUID owner, BlockPos pos, boolean on) {
        DefeatData d = get(level.getServer());
        String k = keyOf(level, pos);
        for (Map.Entry<UUID, Set<String>> e : d.keys.entrySet()) {
            if (!e.getKey().equals(owner) && e.getValue().remove(k)) d.setDirty();
        }
        Set<String> s = d.keys.computeIfAbsent(owner, x -> new HashSet<>());
        if (on ? s.add(k) : s.remove(k)) d.setDirty();
        if (on) {
            d.noKeySince.remove(owner);
            if (!d.active.containsKey(owner)) {
                d.active.put(owner, nameOf(level.getServer(), owner));
                d.setDirty();
            }
        }
    }

    public static void removeKey(ServerLevel level, BlockPos pos) {
        DefeatData d = get(level.getServer());
        String k = keyOf(level, pos);
        for (Set<String> s : d.keys.values()) if (s.remove(k)) d.setDirty();
    }

    private static String nameOf(MinecraftServer server, UUID id) {
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p != null) return p.getGameProfile().getName();
        com.aoe2mod.game.ai.AiPlayers.Entry ai = com.aoe2mod.game.ai.AiPlayers.entry(server, id);
        if (ai != null) return ai.name;
        return server.getProfileCache() == null ? "Player" : server.getProfileCache().get(id).map(g -> g.getName()).orElse("Player");
    }

    /** Mỗi giây: người online đã vào ván mà hết công trình quan trọng thì đếm ngược 60 giây rồi thua; sau đó xét thắng. */
    public static void tick(MinecraftServer server) {
        DefeatData d = get(server);
        if (d.active.isEmpty() || MatchControl.inLobby(server)) return;
        long now = server.overworld().getGameTime();
        for (UUID id : new ArrayList<>(d.active.keySet())) {
            if (d.defeated.containsKey(id)) continue;
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p == null && com.aoe2mod.game.ai.AiPlayers.isAi(server, id)) {          // người chơi máy: cùng luật, không cần online
                if (hasKey(server, d, id)) { d.noKeySince.remove(id); continue; }
                Long since = d.noKeySince.computeIfAbsent(id, k -> now);
                if (now - since >= GRACE_TICKS) { d.noKeySince.remove(id); defeatAi(server, id); }
                continue;
            }
            if (p == null || com.aoe2mod.play.PlayStyleData.current(p.level()) != com.aoe2mod.play.PlayStyle.RTS) { d.noKeySince.remove(id); continue; }
            if (hasKey(server, d, id)) {
                if (d.noKeySince.remove(id) != null) p.displayClientMessage(Component.translatable("message.aoe2.nokey.safe"), true);
                continue;
            }
            Long since = d.noKeySince.get(id);
            if (since == null) {
                d.noKeySince.put(id, now);
                p.displayClientMessage(Component.translatable("message.aoe2.nokey.warn", GRACE_TICKS / 20), false);
            } else if (now - since >= GRACE_TICKS) {
                d.noKeySince.remove(id);
                defeat(p, false);
            } else if ((now - since) % 200 < 20) {
                p.displayClientMessage(Component.translatable("message.aoe2.nokey.count", (GRACE_TICKS - (now - since)) / 20), true);
            }
        }
    }

    private static boolean hasKey(MinecraftServer server, DefeatData d, UUID id) {
        if (ScenarioData.hasPlaceholder(server, id)) return true;            // vật giữ chỗ vô hình của kịch bản: không bị loại vì hết công trình
        Set<String> s = d.keys.get(id);
        if (s != null && !s.isEmpty()) return true;
        for (ServerLevel lv : server.getAllLevels()) {                       // công trường quan trọng đang dựng cũng cho thời gian
            for (ConstructionSiteBlockEntity site : AreaRegistry.activeSites(lv)) {
                if (id.equals(site.getOwner()) && site.building() != null && isKeyKind(site.building().core)) return true;
            }
        }
        return false;
    }

    /** Thắng khi có >= 2 người đã vào ván, có người đã thua và những người còn lại đều là đồng minh của nhau. */
    private static void checkVictory(MinecraftServer server) {
        DefeatData d = get(server);
        if (d.ended || d.active.size() < 2 || d.defeated.isEmpty()) return;
        List<UUID> alive = new ArrayList<>();
        for (UUID id : d.active.keySet()) if (!d.defeated.containsKey(id)) alive.add(id);
        if (alive.isEmpty()) return;
        DiplomacyData dip = DiplomacyData.get(server);
        for (int i = 0; i < alive.size(); i++)
            for (int j = i + 1; j < alive.size(); j++)
                if (!dip.allied(alive.get(i), alive.get(j))) return;
        d.ended = true;
        d.setDirty();
        StringBuilder names = new StringBuilder();
        for (UUID id : alive) names.append(names.length() == 0 ? "" : ", ").append(d.active.get(id));
        server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.victory.broadcast", names.toString()), false);
        server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.victory.replay").withStyle(st -> st
                .withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/aoe2 newgame"))
                .withColor(net.minecraft.ChatFormatting.GREEN).withUnderlined(true)), false);      // v695: nút "Chơi lại" (chủ phòng) dọn ván cũ, về phòng chờ
        sendSummary(server, d, alive);
        for (UUID id : alive) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p == null) continue;
            p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 100, 30));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("message.aoe2.victory.title")));
            com.aoe2mod.network.ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), new com.aoe2mod.network.ModNetwork.MatchResultSound(true));
        }
    }

    /** v721: gửi bảng tổng kết (thắng / thua + thống kê từng người) cho mọi người chơi đang online. */
    private static void sendSummary(MinecraftServer server, DefeatData d, List<UUID> alive) {
        List<com.aoe2mod.network.ModNetwork.MatchSummary.Entry> rows = new ArrayList<>();
        for (Map.Entry<UUID, String> en : d.active.entrySet()) {
            MatchStats.Row r = MatchStats.peek(en.getKey());
            rows.add(new com.aoe2mod.network.ModNetwork.MatchSummary.Entry(en.getValue(), alive.contains(en.getKey()), r.buildings, r.units, r.military, r.resources));
        }
        com.aoe2mod.network.ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.ALL.noArg(), new com.aoe2mod.network.ModNetwork.MatchSummary(rows));
    }

    public static DefeatData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(DefeatData::load, DefeatData::new, NAME);
    }

    public static boolean isDefeated(MinecraftServer server, UUID id) {
        return server != null && id != null && get(server).defeated.containsKey(id);
    }

    public Map<UUID, String> all() { return defeated; }

    public Set<UUID> activePlayers() { return active.keySet(); }

    /** Người trong ván thoát quá lâu: xử thua khi đang offline (đăng nhập lại sẽ là Spectator). */
    public static void defeatOffline(MinecraftServer server, UUID id, String name) {
        DefeatData d = get(server);
        if (d.defeated.containsKey(id)) return;
        d.defeated.put(id, name);
        d.setDirty();
        server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.defeat.left", name), false);
        sweep(server, id);
        checkVictory(server);
    }

    /** /aoe2 newgame: xóa toàn bộ dữ liệu thắng / thua. */
    public static void resetAll(MinecraftServer server) {
        DefeatData d = get(server);
        MatchStats.reset();
        d.defeated.clear();
        d.active.clear();
        d.keys.clear();
        d.noKeySince.clear();
        d.ended = false;
        d.setDirty();
    }

    /** Đầu hàng / thua: đánh dấu, thông báo cho mọi người, dọn đơn vị + công trình, chuyển Spectator. Trả về false nếu đã thua từ trước. */
    public static boolean defeat(ServerPlayer p, boolean surrendered) {
        MinecraftServer server = p.server;
        DefeatData d = get(server);
        if (d.defeated.containsKey(p.getUUID())) return false;
        d.defeated.put(p.getUUID(), p.getGameProfile().getName());
        d.setDirty();
        Component msg = Component.translatable(surrendered ? "message.aoe2.surrender.broadcast" : "message.aoe2.defeat.broadcast", p.getDisplayName());
        server.getPlayerList().broadcastSystemMessage(msg, false);
        sweep(server, p.getUUID());
        p.setGameMode(GameType.SPECTATOR);
        p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("message.aoe2.defeat.title")));
        com.aoe2mod.network.ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), new com.aoe2mod.network.ModNetwork.MatchResultSound(false));
        p.displayClientMessage(Component.translatable("message.aoe2.surrender.self"), false);
        checkVictory(server);
        return true;
    }

    /** v698 cheat /aoe2 win: mọi người khác (AI, người chơi) thua ngay, người gõ lệnh thắng. Trả số người bị xử thua. */
    public static int cheatWin(ServerPlayer me) {
        MinecraftServer server = me.server;
        DefeatData d = get(server);
        int n = 0;
        for (UUID id : new ArrayList<>(d.active.keySet())) {
            if (id.equals(me.getUUID()) || d.defeated.containsKey(id)) continue;
            n++;
            ServerPlayer other = server.getPlayerList().getPlayer(id);
            if (other != null) defeat(other, false);
            else if (com.aoe2mod.game.ai.AiPlayers.entry(server, id) != null) defeatAi(server, id);
            else defeatOffline(server, id, d.active.get(id));
        }
        return n;
    }

    /** Người chơi máy thua (hết công trình quan trọng quá thời gian): đánh dấu, thông báo, dọn đơn vị + công trình. */
    public static void defeatAi(MinecraftServer server, UUID id) {
        DefeatData d = get(server);
        if (d.defeated.containsKey(id)) return;
        com.aoe2mod.game.ai.AiPlayers.Entry e = com.aoe2mod.game.ai.AiPlayers.entry(server, id);
        String name = e == null ? "AI" : e.name;
        d.defeated.put(id, name);
        d.setDirty();
        server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.defeat.broadcast", name), false);
        sweep(server, id);
        checkVictory(server);
    }

    /** Cheat: cho `id` chơi lại (xóa trạng thái thua, trả về Survival). Không hồi sinh đơn vị / công trình đã mất. */
    public static boolean revive(MinecraftServer server, UUID id) {
        DefeatData d = get(server);
        if (d.defeated.remove(id) == null) return false;
        d.ended = false;
        d.setDirty();
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p != null) p.setGameMode(GameType.SURVIVAL);
        return true;
    }

    /** Cheat: cả ván chơi lại, mọi người thua được trở lại và cờ "đã kết thúc" bị xóa. */
    public static int rematch(MinecraftServer server) {
        DefeatData d = get(server);
        int n = d.defeated.size();
        for (UUID id : new ArrayList<>(d.defeated.keySet())) revive(server, id);
        d.ended = false;
        d.noKeySince.clear();
        d.setDirty();
        return n;
    }

    /** Dọn mọi lính / dân làng / xe buôn, công trình và công trường của `id` đang nạp. Gọi lúc thua và định kỳ cho phần chunk nạp sau. */
    public static int sweep(MinecraftServer server, UUID id) {
        int n = 0;
        for (ServerLevel lv : server.getAllLevels()) {
            List<Entity> mine = new ArrayList<>();
            for (Entity e : lv.getAllEntities()) {
                if (e instanceof Player) continue;
                if (id.equals(DiplomacyData.ownerOf(e))) mine.add(e);
            }
            for (Entity e : mine) {
                lv.sendParticles(ParticleTypes.POOF, e.getX(), e.getY() + 0.8D, e.getZ(), 6, 0.2D, 0.3D, 0.2D, 0.02D);
                e.discard();
                n++;
            }
            for (ConstructionSiteBlockEntity s : AreaRegistry.activeSites(lv)) {
                if (id.equals(s.getOwner())) { s.cancel(false); n++; }
            }
            for (OwnedBlockEntity be : AreaRegistry.coresOf(lv, id)) {
                if (be.isRemoved()) continue;
                if (BuildingHealth.isBuilding(be) && be.getBuilding() != null) BuildingHealth.collapse(lv, be);
                else lv.setBlock(be.getBlockPos(), Blocks.AIR.defaultBlockState(), 3);
                n++;
            }
        }
        if (n > 0) com.aoe2mod.pop.PopData.recount(server);
        return n;
    }

    private static DefeatData load(CompoundTag tag) {
        DefeatData d = new DefeatData();
        for (Tag t : tag.getList("Defeated", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            if (c.hasUUID("Id")) d.defeated.put(c.getUUID("Id"), c.getString("Name"));
        }
        for (Tag t : tag.getList("Active", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            if (c.hasUUID("Id")) d.active.put(c.getUUID("Id"), c.getString("Name"));
        }
        for (Tag t : tag.getList("Keys", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            if (!c.hasUUID("Id")) continue;
            Set<String> s = d.keys.computeIfAbsent(c.getUUID("Id"), x -> new HashSet<>());
            for (Tag k : c.getList("Pos", Tag.TAG_STRING)) s.add(k.getAsString());
        }
        d.ended = tag.getBoolean("Ended");
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag l = new ListTag();
        defeated.forEach((id, name) -> {
            CompoundTag c = new CompoundTag();
            c.putUUID("Id", id);
            c.putString("Name", name);
            l.add(c);
        });
        tag.put("Defeated", l);
        ListTag a = new ListTag();
        active.forEach((id, name) -> {
            CompoundTag c = new CompoundTag();
            c.putUUID("Id", id);
            c.putString("Name", name);
            a.add(c);
        });
        tag.put("Active", a);
        ListTag ks = new ListTag();
        keys.forEach((id, set) -> {
            CompoundTag c = new CompoundTag();
            c.putUUID("Id", id);
            ListTag ps = new ListTag();
            for (String k : set) ps.add(net.minecraft.nbt.StringTag.valueOf(k));
            c.put("Pos", ps);
            ks.add(c);
        });
        tag.put("Keys", ks);
        tag.putBoolean("Ended", ended);
        return tag;
    }
}

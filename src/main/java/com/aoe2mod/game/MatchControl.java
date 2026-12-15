package com.aoe2mod.game;

import com.aoe2mod.block.ConstructionSiteBlockEntity;
import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.civ.Civ;
import com.aoe2mod.civ.CivData;
import com.aoe2mod.civ.PlayerColor;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.diplomacy.Stance;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.event.MapEvents;
import com.aoe2mod.network.ModNetwork;
import com.aoe2mod.tech.PlayerTechData;
import com.aoe2mod.world.ArabiaChunkGenerator;
import com.aoe2mod.world.ArabiaLayout;
import com.aoe2mod.world.ArabiaMapData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Điều khiển ván chơi multiplayer trên map Arabia: phòng chờ, bắt đầu đồng loạt, áp đội, người vào giữa ván,
 * tự đầu hàng khi thoát quá lâu, /aoe2 newgame. Dữ liệu ở {@link MatchData}.
 */
public final class MatchControl {
    public static final int A_SIT = 0, A_LEAVE = 1, A_CIV = 2, A_COLOR = 3, A_TEAM = 4, A_READY = 5, A_SETTING = 6,
            A_START = 7, A_CANCEL = 8, A_RANDOM_SLOTS = 9,
            A_AI = 10, A_AI_CIV = 11, A_AI_COLOR = 12, A_AI_TEAM = 13;        // chủ phòng: thêm / đổi độ khó / bỏ người chơi máy, đổi civ / màu / đội của nó
    public static final int COUNTDOWN = 100;
    public static final long OFFLINE_SURRENDER = 6000L;            // 5 phút

    private static final Map<UUID, Long> OFFLINE_SINCE = new HashMap<>();
    private static final List<Object[]> STALE_BLOCKS = new ArrayList<>();   // {ServerLevel, BlockPos}
    private static final List<Entity> STALE_ENTITIES = new ArrayList<>();

    private MatchControl() {}

    // ------------------------------------------------------------------ truy vấn
    @Nullable
    public static ArabiaLayout layout(MinecraftServer server) {
        return server != null && server.overworld().getChunkSource().getGenerator() instanceof ArabiaChunkGenerator g ? g.layout() : null;
    }

    private static final Map<MinecraftServer, Boolean> CUSTOM = new java.util.WeakHashMap<>();
    public static final String CUSTOM_MARKER = "aoe2_custom.json";

    /** Thế giới này là Custom map (save do chủ phòng đưa vào, có file đánh dấu aoe2_custom.json): phòng chờ + đặt Town Center tự do. */
    /** v901 (như RoN): thế giới loại Default sinh bằng noise aoe2:custom_overworld (preset minecraft:normal của mod) có phòng chờ như Custom map. */
    public static boolean ronDefaultWorld(MinecraftServer server) {
        return server.overworld().getChunkSource().getGenerator() instanceof net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator n
                && n.generatorSettings().unwrapKey().map(k -> k.location().equals(new net.minecraft.resources.ResourceLocation(com.aoe2mod.Aoe2Mod.MODID, "custom_overworld"))).orElse(false);
    }

    public static boolean custom(MinecraftServer server) {
        if (server == null) return false;
        synchronized (CUSTOM) {
            Boolean c = CUSTOM.get(server);
            if (c == null) {
                c = java.nio.file.Files.exists(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve(CUSTOM_MARKER))
                        || java.nio.file.Files.exists(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve(ScenarioData.FILE))
                        || RtsMapData.exists(server)                                      // v688: map Reign of Nether (rtsmap.json)
                        || ronDefaultWorld(server);                                       // v901: thế giới Default tạo theo kiểu RoN
                CUSTOM.put(server, c);
            }
            return c;
        }
    }

    /** Có phòng chờ / ván: map Arabia hoặc Custom map. */
    public static boolean active(MinecraftServer server) {
        return layout(server) != null || custom(server);
    }

    public static int slotCount(MinecraftServer server) {
        ArabiaLayout l = layout(server);
        if (l == null) {
            RtsMapData rts = custom(server) ? RtsMapData.get(server) : null;
            if (rts != null && !rts.starts.isEmpty()) return Math.min(MatchData.MAX_SLOTS, rts.starts.size());      // v690: map RoN: số ô = số điểm xuất phát
            return custom(server) ? MatchData.MAX_SLOTS : 0;
        }
        return Math.min(MatchData.MAX_SLOTS, l.players);
    }

    public static boolean inLobby(MinecraftServer server) {
        if (!active(server)) return false;
        MatchData d = MatchData.get(server);
        return d.known && d.state == MatchData.LOBBY;
    }

    /** Có ván Arabia (đã xác định) đang chơi. */
    public static boolean playing(MinecraftServer server) {
        if (!active(server)) return false;
        MatchData d = MatchData.get(server);
        return d.known && d.state == MatchData.PLAYING;
    }

    public static boolean isHost(ServerPlayer p) {
        MatchData d = MatchData.get(p.server);
        return p.hasPermissions(2) || p.getUUID().equals(d.host) || p.server.isSingleplayerOwner(p.getGameProfile());      // v902 (RoN isOpOrHost): chủ LAN luôn là chủ phòng
    }

    /** Lệnh /aoe2 cheat: ngoài map Arabia luôn được (theo quyền); trong ván theo cài đặt "Allow cheats" của phòng chờ. */
    /** v943: chế độ Sandbox (chủ phòng bật ở phòng chờ): tài nguyên luôn đầy, mở khoá mọi lính và công trình, lệnh /aoe2 cheat dùng được không cần quyền. */
    public static final int SANDBOX_FILL = 5000;

    public static boolean sandbox(MinecraftServer server) {
        return active(server) && MatchData.get(server).flag(MatchData.S_SANDBOX);
    }

    public static boolean cheatsAllowed(MinecraftServer server) {
        if (!active(server)) return true;
        return MatchData.get(server).flag(MatchData.S_CHEATS);
    }

    /** Khóa đội: trong ván, không đổi ngoại giao với người chơi khác. */
    public static boolean teamsLocked(MinecraftServer server) {
        return playing(server) && MatchData.get(server).flag(MatchData.S_LOCK);
    }

    // ------------------------------------------------------------------ đăng nhập
    /** Gọi từ MapEvents mỗi lần có người vào thế giới Arabia. `wasInitialized` = thế giới đã có người chơi trước đó. */
    public static void onArabiaLogin(ServerPlayer sp, boolean wasInitialized) {
        MinecraftServer server = sp.server;
        MatchData d = MatchData.get(server);
        if (!d.known) {                                   // lần đầu: thế giới mới -> phòng chờ; thế giới cũ -> đang chơi như trước
            d.known = true;
            d.state = wasInitialized ? MatchData.PLAYING : MatchData.LOBBY;
            if (wasInitialized) d.set(MatchData.S_CHEATS, 1);
            d.setDirty();
        }
        if (d.pendingReset.remove(sp.getUUID())) { resetPlayer(sp); d.setDirty(); }
        OFFLINE_SINCE.remove(sp.getUUID());
        applyBorder(server);
        if (d.state == MatchData.LOBBY) {
            if (d.host == null || (server.getPlayerList().getPlayer(d.host) == null && d.slotOf(d.host) < 0)) d.host = sp.getUUID();
            d.setDirty();
            toCenter(sp);
            if (campaignAutoStart(sp, d)) return;
            sp.displayClientMessage(Component.translatable("message.aoe2.lobby.welcome"), false);
            if (isHost(sp)) sp.displayClientMessage(Component.translatable("message.aoe2.lobby.host_help"), false);   // v902 (RoN): chủ phòng / op thấy các lệnh của mình
            syncAll(server, sp.getUUID());
            return;
        }
        ArabiaMapData amd = ArabiaMapData.get(server);
        if (amd.slotOf(sp.getUUID()) >= 0) {                                 // người trong ván vào lại: tiếp tục
            sp.displayClientMessage(Component.translatable("message.aoe2.lobby.welcome_back"), false);       // v902 (RoN welcome_back)
            sync(sp, false);
            if (d.pendingTc.contains(sp.getUUID())) ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp), new ModNetwork.CustomStart(true));
            return;
        }
        toCenter(sp);                                                        // vào giữa ván: làm khán giả
        sp.displayClientMessage(Component.translatable("message.aoe2.lobby.late"), false);
        sync(sp, false);
    }

    public static void onLogout(ServerPlayer sp) {
        MinecraftServer server = sp.server;
        if (!active(server)) return;
        MatchData d = MatchData.get(server);
        if (d.state == MatchData.LOBBY) {
            int s = d.slotOf(sp.getUUID());
            if (s >= 0 && d.countdown <= 0) { d.slots[s].clear(); d.setDirty(); }
            server.execute(() -> syncAll(server, null));
        } else {
            OFFLINE_SINCE.put(sp.getUUID(), server.overworld().getGameTime());
        }
    }

    /**
     * Thế giới chép từ menu Chiến dịch (có aoe2_campaign.json cạnh aoe2_scenario.json): người vào đầu tiên tự ngồi vào ô của người chơi
     * (humanSlot của kịch bản) và ván tự bắt đầu, không qua phòng chờ.
     */
    private static boolean campaignAutoStart(ServerPlayer sp, MatchData d) {
        MinecraftServer server = sp.server;
        ScenarioData sc = ScenarioData.get(server);
        if (sc == null || d.countdown > 0 || !java.nio.file.Files.exists(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve(ScenarioData.CAMPAIGN_MARKER))) return false;
        int slot = Math.max(0, Math.min(slotCount(server) - 1, sc.humanSlot - 1));
        MatchData.Slot s = d.slots[slot];
        if (s.player != null && !s.player.equals(sp.getUUID())) return false;
        for (MatchData.Slot o : d.slots) if (o.player != null && o.player.equals(sp.getUUID())) o.clear();
        s.player = sp.getUUID();
        s.name = sp.getGameProfile().getName();
        s.civ = -1;                                                       // begin() lấy văn minh, màu, đội theo kịch bản
        s.color = firstFreeColor(d, slot, CivData.getColor(sp).ordinal());
        s.ready = true;
        d.host = sp.getUUID();
        d.setDirty();
        return tryStart(sp, true);
    }

    /** Khán giả bay trên tâm map. */
    private static void toCenter(ServerPlayer sp) {
        ServerLevel ow = sp.server.overworld();
        sp.setGameMode(GameType.SPECTATOR);
        int cx = 0, cz = 0;
        if (custom(sp.server)) { BlockPos sp0 = ow.getSharedSpawnPos(); cx = sp0.getX(); cz = sp0.getZ(); }      // Custom map: bay trên điểm hồi sinh của save
        ow.getChunk(cx >> 4, cz >> 4);
        int y = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz) + 30;
        sp.teleportTo(ow, cx + 0.5D, y, cz + 0.5D, 0.0F, 45.0F);
    }

    /** Xóa civ, tài nguyên và công nghệ của người chơi (sau /aoe2 newgame). */
    private static void resetPlayer(ServerPlayer sp) {
        for (ResourceType t : ResourceType.values()) ResourceData.set(sp, t, 0);
        CivData.reset(sp);
        PlayerTechData.clear(sp.server, sp.getUUID());
    }

    // ------------------------------------------------------------------ hành động trong phòng chờ
    public static void handle(ServerPlayer sp, int action, int a, int b) {
        MinecraftServer server = sp.server;
        if (!active(server)) return;
        MatchData d = MatchData.get(server);
        if (d.state != MatchData.LOBBY) return;
        boolean host = isHost(sp);
        if (d.countdown > 0 && !(action == A_CANCEL && host)) return;        // đang đếm ngược: khóa phòng
        int n = slotCount(server);
        int mine = d.slotOf(sp.getUUID());
        MatchData.Slot me = mine >= 0 ? d.slots[mine] : null;
        switch (action) {
            case A_AI -> {
                if (!host || a < 0 || a >= n) return;
                MatchData.Slot s = d.slots[a];
                if (b < 0) { if (s.isAi()) s.clear(); }
                else if (s.isAi()) s.ai = Math.min(2, b);
                else if (s.player == null) {
                    s.player = ScenarioData.syntheticOwner(a + 1);
                    s.ai = Math.min(2, b);
                    s.name = "AI " + (a + 1);
                    s.civ = -1;
                    s.team = 0;
                    s.color = firstFreeColor(d, a, a % PlayerColor.values().length);
                    s.ready = true;
                }
            }
            case A_AI_CIV, A_AI_COLOR, A_AI_TEAM -> {
                if (!host || a < 0 || a >= n || !d.slots[a].isAi()) return;
                MatchData.Slot s = d.slots[a];
                if (action == A_AI_CIV) { if (b < -1 || b >= Civ.values().length) return; s.civ = b; }
                else if (action == A_AI_COLOR) { if (b < 0 || b >= PlayerColor.values().length || d.colorUsed(b, a)) return; s.color = b; }
                else { if (b < 0 || b > MatchData.MAX_SLOTS) return; s.team = b; }
            }
            case A_SIT -> {
                if (a < 0 || a >= n || d.slots[a].player != null) return;
                int keepColor = me != null ? me.color : -1, keepCiv = me != null ? me.civ : -1, keepTeam = me != null ? me.team : 0;
                if (me != null) me.clear();
                MatchData.Slot s = d.slots[a];
                s.player = sp.getUUID();
                s.name = sp.getGameProfile().getName();
                s.civ = keepCiv;
                s.team = keepTeam;
                s.color = keepColor >= 0 && !d.colorUsed(keepColor, a) ? keepColor : firstFreeColor(d, a, CivData.getColor(sp).ordinal());
                s.ready = false;
            }
            case A_LEAVE -> { if (me != null) me.clear(); }
            case A_CIV -> {
                if (me == null || b < MatchData.SPECTATOR || b >= Civ.values().length) return;
                me.civ = b;
                me.ready = false;
            }
            case A_COLOR -> {
                if (me == null || b < 0 || b >= PlayerColor.values().length || d.colorUsed(b, mine)) return;
                me.color = b;
            }
            case A_TEAM -> {
                if (me == null || b < 0 || b > MatchData.MAX_SLOTS) return;
                me.team = b;
                me.ready = false;
            }
            case A_READY -> { if (me != null) me.ready = !me.ready; }
            case A_SETTING -> {
                if (!host) return;
                if (a == MatchData.S_STYLE && d.state != MatchData.LOBBY) return;      // cách chơi chỉ quyết định một lần, trước khi Start
                d.set(a, b);
                if (a == MatchData.S_BORDER) applyBorder(server);
                for (MatchData.Slot s : d.slots) s.ready = s.isAi();          // như AoE2: đổi cài đặt thì mọi người phải bấm Sẵn sàng lại (máy luôn sẵn sàng)
                for (ServerPlayer p : server.getPlayerList().getPlayers()) server.getCommands().sendCommands(p);
            }
            case A_START -> { if (host) tryStart(sp, b == 1); }
            case A_CANCEL -> {
                if (!host || d.countdown <= 0) return;
                d.countdown = 0;
                server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.lobby.cancelled"), false);
            }
            case A_RANDOM_SLOTS -> {
                if (!host) return;
                List<MatchData.Slot> seated = new ArrayList<>();
                for (int i = 0; i < n; i++) if (d.slots[i].player != null) seated.add(copy(d.slots[i]));
                Collections.shuffle(seated, new java.util.Random(server.overworld().getGameTime()));
                List<Integer> order = new ArrayList<>();
                for (int i = 0; i < n; i++) order.add(i);
                Collections.shuffle(order, new java.util.Random(server.overworld().getGameTime() * 31 + 7));
                for (int i = 0; i < n; i++) d.slots[i].clear();
                for (int i = 0; i < seated.size(); i++) paste(seated.get(i), d.slots[order.get(i)]);
                for (int i = 0; i < n; i++) if (d.slots[i].isAi()) { d.slots[i].player = ScenarioData.syntheticOwner(i + 1); d.slots[i].name = "AI " + (i + 1); }   // chủ ảo gắn theo ô
            }
            default -> { return; }
        }
        d.setDirty();
        syncAll(server, null);
    }

    private static MatchData.Slot copy(MatchData.Slot s) {
        MatchData.Slot c = new MatchData.Slot();
        paste(s, c);
        return c;
    }

    private static void paste(MatchData.Slot from, MatchData.Slot to) {
        to.player = from.player; to.name = from.name; to.civ = from.civ; to.color = from.color; to.team = from.team; to.ready = from.ready; to.ai = from.ai;
    }

    private static int firstFreeColor(MatchData d, int slot, int prefer) {
        if (prefer >= 0 && !d.colorUsed(prefer, slot)) return prefer;
        for (int c = 0; c < PlayerColor.values().length; c++) if (!d.colorUsed(c, slot)) return c;
        return 0;
    }

    /** Chủ phòng bấm Start: cần >= 2 người đã ngồi và đều Sẵn sàng; `force` (Start ngay) chỉ cần >= 1 người. */
    public static boolean tryStart(ServerPlayer sp, boolean force) {
        MinecraftServer server = sp.server;
        MatchData d = MatchData.get(server);
        if (d.state != MatchData.LOBBY || d.countdown > 0) return false;
        int seated = 0, ready = 0, humans = 0;
        for (int i = 0; i < slotCount(server); i++) {
            MatchData.Slot s = d.slots[i];
            if (s.isAi()) { seated++; ready++; continue; }
            if (s.player == null || s.civ == MatchData.SPECTATOR || server.getPlayerList().getPlayer(s.player) == null) continue;      // khán giả không tính là người chơi
            seated++;
            humans++;
            if (s.ready) ready++;
        }
        if (humans == 0 || (!force && (seated < 2 || ready < seated))) {
            sp.displayClientMessage(Component.translatable(force ? "message.aoe2.lobby.need_one" : "message.aoe2.lobby.need_ready"), false);
            return false;
        }
        d.countdown = COUNTDOWN;
        server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.lobby.starting"), false);
        syncAll(server, null);
        return true;
    }

    /** Có ít nhất 1 người thật ngồi, tổng >= 2 ô có người (kể cả máy) và tất cả đã Sẵn sàng. */
    private static boolean everyoneReady(MinecraftServer server, MatchData d) {
        int seated = 0, humans = 0;
        for (int i = 0; i < slotCount(server); i++) {
            MatchData.Slot s = d.slots[i];
            if (s.isAi()) { seated++; continue; }
            if (s.player == null || s.civ == MatchData.SPECTATOR || server.getPlayerList().getPlayer(s.player) == null) continue;
            seated++;
            humans++;
            if (!s.ready) return false;
        }
        return humans >= 1 && seated >= 2;
    }

    // ------------------------------------------------------------------ mỗi tick
    public static void tick(MinecraftServer server) {
        if (!STALE_ENTITIES.isEmpty()) {
            for (Entity e : new ArrayList<>(STALE_ENTITIES)) if (!e.isRemoved()) e.discard();
            STALE_ENTITIES.clear();
        }
        if (!STALE_BLOCKS.isEmpty()) {
            List<Object[]> todo = new ArrayList<>(STALE_BLOCKS);
            STALE_BLOCKS.clear();
            for (Object[] o : todo) removeStaleBlock((ServerLevel) o[0], (BlockPos) o[1]);
        }
        if (!active(server)) return;
        MatchData d = MatchData.get(server);
        if (d.state == MatchData.LOBBY && server.getTickCount() % 10 == 0) startMarkers(server, d);
        if (d.state == MatchData.LOBBY && custom(server) && server.getTickCount() % 40 == 5) com.aoe2mod.network.LobbyFill.tick(server);      // v945: ảnh nền cho bản đồ xem trước
        if (d.state == MatchData.LOBBY && d.countdown == 0 && server.getTickCount() % 10 == 3 && everyoneReady(server, d)) {      // v744: như RoN — mọi người sẵn sàng thì tự đếm ngược 5 giây, không cần chủ phòng bấm Start
            d.countdown = COUNTDOWN;
            server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.lobby.starting"), false);
            syncAll(server, null);
        }
        if (d.state == MatchData.LOBBY && d.countdown > 0) {
            if (d.countdown % 20 == 0) {
                Component t = Component.literal(String.valueOf(d.countdown / 20));
                for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                    p.connection.send(new ClientboundSetTitlesAnimationPacket(0, 22, 4));
                    p.connection.send(new ClientboundSetTitleTextPacket(t));
                }
            }
            if (--d.countdown == 0) begin(server);
        }
        if (d.state == MatchData.PLAYING && server.getTickCount() % 20 == 13) offlineCheck(server);
        if (d.state == MatchData.PLAYING && d.flag(MatchData.S_SANDBOX) && server.getTickCount() % 20 == 7) {      // v943: Sandbox giữ mỗi loại tài nguyên ở mức đầy
            for (net.minecraft.server.level.ServerPlayer sp : server.getPlayerList().getPlayers())
                for (com.aoe2mod.economy.ResourceType t : com.aoe2mod.economy.ResourceType.values())
                    if (com.aoe2mod.economy.ResourceData.get(sp, t) < SANDBOX_FILL) com.aoe2mod.economy.ResourceData.set(sp, t, SANDBOX_FILL);
        }
        if (d.state == MatchData.PLAYING) ScenarioRuntime.tick(server);
        if (d.state == MatchData.PLAYING) com.aoe2mod.game.ai.AiBrain.tickAll(server);       // người chơi máy
    }

    /** Hết đếm ngược: mọi người ngồi trong phòng cùng nhận khu xuất phát trong một tick. */
    private static void begin(MinecraftServer server) {
        MatchData d = MatchData.get(server);
        ArabiaLayout layout = layout(server);
        if (layout == null && !custom(server)) return;
        ServerLevel ow = server.overworld();
        MatchStats.reset();
        MapRestore.start();                                                                  // v696: ghi khối gốc để "Chơi lại" khôi phục địa hình
        ArabiaMapData amd = ArabiaMapData.get(server);
        java.util.Random rnd = new java.util.Random(ow.getGameTime() ^ ow.getSeed());
        List<Integer> used = new ArrayList<>();
        List<ServerPlayer> inGame = new ArrayList<>();
        ScenarioData sc = ScenarioData.get(server);          // kịch bản từ Map Builder: văn minh, màu, phe, tài nguyên, thời đại, sương mù theo ô
        if (sc != null) { d.set(MatchData.S_FOG, sc.fog ? 1 : 0); ScenarioState.reset(server); }
        com.aoe2mod.game.ai.AiPlayers.get(server).clear();
        for (int i = 0; i < slotCount(server); i++) {
            MatchData.Slot s = d.slots[i];
            if (s.player == null) continue;
            if (s.isAi()) {                                                                  // người chơi máy
                RtsMapData rtsAi = layout == null && sc == null ? RtsMapData.get(server) : null;
                int[] aiStart = rtsAi == null ? null : rtsAi.startOf(i + 1);
                if (sc != null || (layout == null && aiStart == null)) { s.clear(); continue; }   // kịch bản / Custom map thường: chưa hỗ trợ; map RoN có điểm xuất phát thì AI được
                Civ civ = s.civ < 0 || s.civ >= Civ.values().length ? Civ.random(rnd) : Civ.values()[s.civ];
                s.civ = civ.ordinal();
                if (s.color < 0) s.color = firstFreeColor(d, i, i % PlayerColor.values().length);
                UUID owner = ScenarioData.syntheticOwner(i + 1);
                s.player = owner;
                String[] lv = {"Easy", "Normal", "Hard"};
                s.name = "AI " + (i + 1) + " (" + lv[Math.max(0, Math.min(2, s.ai))] + ")";
                com.aoe2mod.game.ai.AiPlayers.get(server).register(owner, i, civ.id, s.color, s.team, s.ai, s.name);
                PlayerTechData.clear(server, owner);
                int age = d.setting(MatchData.S_AGE);
                if (age > 0) PlayerTechData.setAge(server, owner, age);
                if (layout != null) MapEvents.giveStartAi(ow, owner, layout, i, d.startResources());
                else {                                                                      // v691: map RoN: AI dựng Town Center ngay tại điểm xuất phát của ô
                    ow.getChunk(aiStart[0] >> 4, aiStart[1] >> 4);      // v697: độ cao theo khối THẬT của map (không phải địa hình gốc lúc sinh thế giới: TC bị chìm 5 block)
                    BlockPos at = new BlockPos(aiStart[0], ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, aiStart[0], aiStart[1]), aiStart[1]);
                    MapEvents.giveStartAiAt(ow, owner, at, net.minecraft.world.level.block.Rotation.NONE, d.startResources());
                }
                amd.setSlot(owner, i);
                used.add(i);
                continue;
            }
            ServerPlayer sp = server.getPlayerList().getPlayer(s.player);
            if (sp == null) { s.clear(); continue; }
            if (s.civ == MatchData.SPECTATOR) { toCenter(sp); s.clear(); continue; }          // khán giả: bay trên tâm map, không nhận khu xuất phát, nhả ghế
            if (sc != null) {
                if (!sc.activeSlot(i + 1)) { toCenter(sp); s.clear(); continue; }               // ô bị tắt trong kịch bản: người ngồi nhầm thành khán giả
                ScenarioData.Player sp1 = sc.player(i + 1);
                s.civ = sp1.civ.ordinal(); s.color = sp1.color.ordinal(); s.team = sp1.team;
            }
            Civ civ = s.civ < 0 || s.civ >= Civ.values().length ? Civ.random(rnd) : Civ.values()[s.civ];
            s.civ = civ.ordinal();
            setUpPlayer(server, sp, layout, i, s.color, civ, d);
            if (sc != null) {
                ScenarioData.Player sp1 = sc.player(i + 1);
                ResourceData.set(sp, ResourceType.FOOD, sp1.food); ResourceData.set(sp, ResourceType.WOOD, sp1.wood);
                ResourceData.set(sp, ResourceType.GOLD, sp1.gold); ResourceData.set(sp, ResourceType.STONE, sp1.stone);
                if (sp1.age > 0) PlayerTechData.setAge(server, sp.getUUID(), sp1.age);
            }
            amd.setSlot(sp.getUUID(), i);
            used.add(i);
            inGame.add(sp);
        }
        if (used.isEmpty()) {
            server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.lobby.need_one"), false);
            syncAll(server, null);
            return;
        }
        DiplomacyData dip = DiplomacyData.get(server);
        for (int i : used) for (int j : used) {
            if (i == j) continue;
            MatchData.Slot a = d.slots[i], b = d.slots[j];
            dip.set(a.player, b.player, a.team > 0 && a.team == b.team ? Stance.ALLY : Stance.ENEMY);
        }
        if (sc != null) {                                    // ngoại giao theo phe của kịch bản, kể cả ô không ai ngồi
            for (int i = 1; i <= ScenarioData.SLOTS; i++) for (int j = 1; j <= ScenarioData.SLOTS; j++) {
                if (i == j || !sc.activeSlot(i) || !sc.activeSlot(j)) continue;
                int ti = sc.player(i).team;
                dip.set(ScenarioData.ownerOf(server, i), ScenarioData.ownerOf(server, j), ti > 0 && ti == sc.player(j).team ? Stance.ALLY : Stance.ENEMY);
            }
        }
        com.aoe2mod.pop.PopData.setMatchCap(server, d.popLimit());
        int[] tcs = layout == null ? new int[0] : new int[used.size() * 2];
        if (layout != null) for (int k = 0; k < used.size(); k++) { tcs[k * 2] = layout.startX(used.get(k)); tcs[k * 2 + 1] = layout.startZ(used.get(k)); }
        d.startTcs = tcs;
        com.aoe2mod.play.PlayStyleData.set(server, com.aoe2mod.play.PlayStyle.RTS);      // v507: chỉ còn RTS
        server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.lobby.style_started",
                Component.translatable("style.aoe2." + com.aoe2mod.play.PlayStyleData.get(server).current().key)), false);      // cho mọi người thấy cách chơi đã chốt
        d.state = MatchData.PLAYING;
        if (sc != null) scenarioStart(server, sc, d);          // công trình đặt sẵn + đưa camera tới điểm bắt đầu của từng ô
        if (sc != null) for (ServerLevel lv : server.getAllLevels()) {
            List<Entity> loaded = new ArrayList<>();
            for (Entity en : lv.getAllEntities()) loaded.add(en);
            for (Entity en : loaded) ScenarioData.tryAdopt(en);
        }   // quân đã nạp sẵn nhận chủ; quân nạp sau nhận qua sự kiện join
        d.startTick = ow.getGameTime();
        d.setDirty();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            server.getCommands().sendCommands(p);
            p.connection.send(new ClientboundSetTitlesAnimationPacket(5, 40, 15));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("message.aoe2.lobby.go")));
            if (!inGame.contains(p)) p.displayClientMessage(Component.translatable("message.aoe2.lobby.spectating"), false);
        }
        server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.lobby.started"), false);
        syncAll(server, null);
        for (ServerPlayer p : inGame) com.aoe2mod.tech.PlayerTechData.sync(p);
    }

    /**
     * Kịch bản: dựng công trình đặt sẵn, rồi đưa mỗi người ngồi tới điểm bắt đầu của ô mình (Town Center đầu tiên, nếu không thì công trình / quân / vật giữ chỗ).
     * Ô đã có Town Center đặt sẵn thì không phải đặt Town Center khởi đầu nữa.
     */
    private static void scenarioStart(MinecraftServer server, ScenarioData sc, MatchData d) {
        ServerLevel ow = server.overworld();
        java.util.Set<Integer> tcSlots = ScenarioStart.placeBuildings(server, sc);
        for (int i = 0; i < slotCount(server); i++) {
            if (d.slots[i].player == null) continue;
            ServerPlayer sp = server.getPlayerList().getPlayer(d.slots[i].player);
            if (sp == null || !sc.activeSlot(i + 1)) continue;
            ScenarioData.Player pl = sc.player(i + 1);
            if (tcSlots.contains(i + 1) && d.pendingTc.remove(sp.getUUID())) {
                d.setDirty();
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp), new ModNetwork.CustomStart(false));
            }
            if (!pl.hasStart) continue;
            int[] at = ScenarioStart.cameraSpot(pl);
            ow.getChunk(at[0] >> 4, at[1] >> 4);
            int py = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at[0], at[1]);
            sp.teleportTo(ow, at[0] + 0.5D, py, at[1] + 0.5D, 0.0F, 0.0F);
            sp.setRespawnPosition(ow.dimension(), new BlockPos(at[0], py, at[1]), 0.0F, true, false);
        }
    }

    /** Một người vào ván ở ô `slot`: civ, màu, Age khởi đầu, khu xuất phát, chế độ Survival. */
    private static void setUpPlayer(MinecraftServer server, ServerPlayer sp, ArabiaLayout layout, int slot, int color, Civ civ, MatchData d) {
        CivData.setColor(sp, PlayerColor.byOrdinal(Math.max(0, color)));
        CivData.setCiv(sp, civ);
        PlayerTechData.clear(server, sp.getUUID());
        int age = d.setting(MatchData.S_AGE);
        if (age > 0) PlayerTechData.setAge(server, sp.getUUID(), age);
        sp.setGameMode(GameType.SURVIVAL);
        if (layout != null) {
            MapEvents.giveStart(server.overworld(), sp, layout, slot, d.startResources());
        } else {                                   // Custom map: chưa có khu xuất phát, người chơi tự chọn chỗ đặt Town Center (foundCapital)
            for (ResourceType t : ResourceType.values()) ResourceData.set(sp, t, 0);
            ServerLevel ow = server.overworld();
            BlockPos sp0 = ow.getSharedSpawnPos();
            RtsMapData rts = RtsMapData.get(server);
            int[] rs = rts == null ? null : rts.startOf(slot + 1);
            if (rs != null) sp0 = new BlockPos(rs[0], sp0.getY(), rs[1]);                      // v688: map RoN: xuất hiện ở điểm xuất phát của ô mình
            ow.getChunk(sp0.getX() >> 4, sp0.getZ() >> 4);
            sp.teleportTo(ow, sp0.getX() + 0.5D, ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sp0.getX(), sp0.getZ()), sp0.getZ() + 0.5D, 0.0F, 0.0F);
            d.pendingTc.add(sp.getUUID());
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp), new ModNetwork.CustomStart(true));
            sp.displayClientMessage(Component.translatable("message.aoe2.custom.place_tc"), false);
        }
        com.aoe2mod.civ.TeamColors.apply(sp);
    }

    /** /aoe2 slot <người chơi> <ô>: cho người vào giữa ván lấy một ô trống (đánh tự do với mọi người). */
    public static String seatLate(MinecraftServer server, ServerPlayer target, int slot) {
        ArabiaLayout layout = layout(server);
        if (layout == null && !custom(server)) return "message.aoe2.lobby.no_arabia";
        MatchData d = MatchData.get(server);
        if (d.state != MatchData.PLAYING) return "message.aoe2.lobby.not_playing";
        ArabiaMapData amd = ArabiaMapData.get(server);
        if (slot < 0 || slot >= slotCount(server) || amd.slotTaken(slot)) return "message.aoe2.lobby.slot_taken";
        if (amd.slotOf(target.getUUID()) >= 0) return "message.aoe2.lobby.already_in";
        if (DefeatData.isDefeated(server, target.getUUID())) DefeatData.revive(server, target.getUUID());
        MatchData.Slot s = d.slots[slot];
        s.clear();
        s.player = target.getUUID();
        s.name = target.getGameProfile().getName();
        s.color = firstFreeColor(d, slot, CivData.getColor(target).ordinal());
        Civ civ = CivData.getCiv(target);
        if (civ == null) civ = Civ.random(new java.util.Random(server.overworld().random.nextLong()));
        s.civ = civ.ordinal();
        setUpPlayer(server, target, layout, slot, s.color, civ, d);
        amd.setSlot(target.getUUID(), slot);
        DiplomacyData dip = DiplomacyData.get(server);
        for (UUID other : amd.players()) {
            if (other.equals(target.getUUID())) continue;
            dip.set(other, target.getUUID(), Stance.ENEMY);
            dip.set(target.getUUID(), other, Stance.ENEMY);
        }
        d.setDirty();
        server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.lobby.joined_late", target.getDisplayName(), slot + 1), false);
        com.aoe2mod.tech.PlayerTechData.sync(target);
        syncAll(server, null);
        return null;
    }

    // ------------------------------------------------------------------ Custom map: đặt Town Center đầu tiên ở bất cứ đâu
    public static boolean pendingTc(ServerPlayer sp) {
        return custom(sp.server) && MatchData.get(sp.server).pendingTc.contains(sp.getUUID());
    }

    /** Người chơi bấm đặt Town Center khởi đầu tại `origin`: dựng ngay, phát dân + tài nguyên, rồi mở khóa xây dựng thường. */
    public static void foundCapital(ServerPlayer sp, BlockPos origin, net.minecraft.world.level.block.Rotation rot) {
        MinecraftServer server = sp.server;
        MatchData d = MatchData.get(server);
        if (!d.pendingTc.contains(sp.getUUID())) return;
        ServerLevel ow = server.overworld();
        String why = com.aoe2mod.building.BuildingPlacement.check(ow, origin, com.aoe2mod.building.Building.townCenterFor(com.aoe2mod.civ.CivData.getCiv(sp)), com.aoe2mod.building.BuildingTemplate.variantOf(server, sp.getUUID()), rot);
        if (why != null) {
            sp.displayClientMessage(Component.translatable("message.aoe2.custom.bad_spot"), true);
            return;
        }
        d.pendingTc.remove(sp.getUUID());
        d.setDirty();
        MapEvents.foundAt(ow, sp, origin, rot, d.startResources());
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp), new ModNetwork.CustomStart(false));
    }

    /** Người trong ván thoát quá 5 phút: tự đầu hàng. */
    private static void offlineCheck(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        ArabiaMapData amd = ArabiaMapData.get(server);
        MatchData d = MatchData.get(server);
        for (UUID id : new ArrayList<>(amd.players())) {
            if (DefeatData.isDefeated(server, id)) continue;
            if (com.aoe2mod.game.ai.AiPlayers.isAi(server, id)) continue;                  // người chơi máy không bao giờ "offline"
            if (server.getPlayerList().getPlayer(id) != null) { OFFLINE_SINCE.remove(id); continue; }
            long since = OFFLINE_SINCE.computeIfAbsent(id, k -> now);
            if (now - since < OFFLINE_SURRENDER) continue;
            OFFLINE_SINCE.remove(id);
            int s = d.slotOf(id);
            DefeatData.defeatOffline(server, id, s >= 0 && !d.slots[s].name.isEmpty() ? d.slots[s].name : "Player");
        }
    }

    // ------------------------------------------------------------------ ván mới
    /** /aoe2 newgame: dọn đơn vị + công trình của mọi người, xóa civ / tài nguyên / công nghệ / ngoại giao, về phòng chờ. */
    public static void newGame(MinecraftServer server) {
        MatchData d = MatchData.get(server);
        ArabiaMapData amd = ArabiaMapData.get(server);
        Set<UUID> everyone = new HashSet<>(amd.players());
        everyone.addAll(DefeatData.get(server).all().keySet());
        everyone.addAll(DefeatData.get(server).activePlayers());
        for (MatchData.Slot s : d.slots) if (s.player != null) everyone.add(s.player);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) everyone.add(p.getUUID());
        d.generation++;
        for (UUID id : everyone) {
            DefeatData.sweep(server, id);
            PlayerTechData.clear(server, id);
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p != null) resetPlayer(p); else d.pendingReset.add(id);
        }
        DefeatData.resetAll(server);
        com.aoe2mod.game.ai.AiPlayers.get(server).clear();
        DiplomacyData.get(server).clearAll();
        amd.clearSlots();
        com.aoe2mod.pop.PopData.setMatchCap(server, 0);
        com.aoe2mod.pop.PopData.recount(server);
        OFFLINE_SINCE.clear();
        d.state = MatchData.LOBBY;
        d.countdown = 0;
        d.pendingTc.clear();
        d.startTcs = new int[0];
        d.clearSlots();
        d.setDirty();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            toCenter(p);
            server.getCommands().sendCommands(p);
        }
        int restored = MapRestore.beginRestore(server.overworld());
        server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.lobby.newgame"), false);
        if (restored > 0) server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.lobby.restoring", restored), false);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) sync(p, true);
    }

    // ------------------------------------------------------------------ dọn đồ của ván cũ (thế hệ cũ) khi nạp lại
    public static int generation(MinecraftServer server) {
        return server == null || !active(server) ? 0 : MatchData.get(server).generation;
    }

    public static int generation(Level level) {
        return level instanceof ServerLevel sl ? generation(sl.getServer()) : 0;
    }

    /** Khối công trình (thế hệ `gen`, -1 = chưa ghi) thuộc ván cũ? */
    public static boolean isStale(Level level, int gen) {
        return gen >= 0 && level instanceof ServerLevel && gen < generation(level);
    }

    /** Xếp hàng dọn công trình / công trường của ván cũ ở tick kế tiếp (không sửa thế giới ngay lúc chunk đang nạp). */
    public static void queueStale(Level level, BlockPos pos) {
        if (level instanceof ServerLevel sl) STALE_BLOCKS.add(new Object[]{sl, pos.immutable()});
    }

    /** Lính / dân / xe buôn vào thế giới: ghi thế hệ, hoặc dọn nếu thuộc ván cũ. */
    public static void stampEntity(Entity e) {
        if (!(e.level() instanceof ServerLevel sl)) return;
        int cur = generation(sl.getServer());
        var tag = e.getPersistentData();
        if (!tag.contains("aoe2_gen")) { tag.putInt("aoe2_gen", cur); return; }
        if (tag.getInt("aoe2_gen") < cur) STALE_ENTITIES.add(e);
    }

    private static void removeStaleBlock(ServerLevel level, BlockPos pos) {
        var be = level.getBlockEntity(pos);
        if (be instanceof ConstructionSiteBlockEntity s) {
            s.cancel(true);
        } else if (be instanceof OwnedBlockEntity o) {
            if (BuildingHealth.isBuilding(o) && o.getBuilding() != null) BuildingHealth.collapse(level, o);
            else level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    // ------------------------------------------------------------------ đồng bộ tới client
    public static void syncAll(MinecraftServer server, @Nullable UUID openFor) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) sync(p, p.getUUID().equals(openFor));
    }

    /** Hiệu ứng biên giới map: tắt = không viền đỏ cảnh báo (client còn ẩn tường qua mixin). */
    public static void applyBorder(MinecraftServer server) {
        if (layout(server) == null) return;
        boolean on = MatchData.get(server).flag(MatchData.S_BORDER);
        net.minecraft.world.level.border.WorldBorder wb = server.overworld().getWorldBorder();
        wb.setWarningBlocks(on ? 5 : 0);
        wb.setWarningTime(on ? 15 : 0);
    }

    /** v690 (như RoN StartPos): cột bụi tại mỗi điểm xuất phát của map RoN: trắng = trống, màu người chơi = đã có người ngồi. */
    private static void startMarkers(MinecraftServer server, MatchData d) {
        RtsMapData rts = custom(server) ? RtsMapData.get(server) : null;
        if (rts == null || rts.starts.isEmpty()) return;
        ServerLevel ow = server.overworld();
        int n = slotCount(server);
        for (var e : rts.starts.entrySet()) {
            int slot = e.getKey() - 1;
            if (slot < 0 || slot >= n) continue;
            int x = e.getValue()[0], z = e.getValue()[1];
            if (!ow.hasChunk(x >> 4, z >> 4)) continue;
            MatchData.Slot s = d.slots[slot];
            int rgb = s.player != null && s.color >= 0 ? PlayerColor.byOrdinal(s.color).rgb : 0xFFFFFF;
            var dust = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(((rgb >> 16) & 255) / 255.0F, ((rgb >> 8) & 255) / 255.0F, (rgb & 255) / 255.0F), 2.5F);
            int y0 = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            for (int k = 0; k < 24; k++)
                for (ServerPlayer p : server.getPlayerList().getPlayers()) ow.sendParticles(p, dust, true, x + 0.5D, y0 + k * 1.5D, z + 0.5D, 1, 0.15D, 0.0D, 0.15D, 0.0D);
        }
    }

    /** Điểm xuất phát của map RoN gửi cho client (ô, x, z) để bấm chọn trong thế giới; rỗng ngoài phòng chờ. */
    private static void sendStarts(ServerPlayer p) {
        MinecraftServer server = p.server;
        RtsMapData rts = custom(server) ? RtsMapData.get(server) : null;
        int[] flat = new int[0];
        if (rts != null && MatchData.get(server).state == MatchData.LOBBY) {
            int n = slotCount(server);
            java.util.List<Integer> l = new ArrayList<>();
            for (var e : rts.starts.entrySet()) if (e.getKey() >= 1 && e.getKey() <= n) { l.add(e.getKey() - 1); l.add(e.getValue()[0]); l.add(e.getValue()[1]); }
            flat = l.stream().mapToInt(Integer::intValue).toArray();
        }
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ModNetwork.SyncStarts(flat));
    }

    public static void sync(ServerPlayer p, boolean open) {
        sendStarts(p);
        MinecraftServer server = p.server;
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p),
                new ModNetwork.SyncPlayStyle(com.aoe2mod.play.PlayStyleData.get(server).current().ordinal()));      // luôn đồng bộ lại cách chơi cùng trạng thái phòng
        ArabiaLayout l = layout(server);
        if (l == null && !custom(server)) return;
        MatchData d = MatchData.get(server);
        int n = slotCount(server);
        String[] names = new String[n];
        int[] civ = new int[n], color = new int[n], team = new int[n];
        boolean[] taken = new boolean[n], ready = new boolean[n], online = new boolean[n];
        int[] ai = new int[n];
        for (int i = 0; i < n; i++) {
            MatchData.Slot s = d.slots[i];
            taken[i] = s.player != null;
            names[i] = s.name;
            civ[i] = s.civ;
            color[i] = s.color;
            team[i] = s.team;
            ready[i] = s.ready;
            online[i] = s.isAi() || s.player != null && server.getPlayerList().getPlayer(s.player) != null;
            ai[i] = s.ai;
        }
        int[] tcs = d.state == MatchData.PLAYING && d.flag(MatchData.S_REVEAL) ? d.startTcs : new int[0];
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ModNetwork.SyncMatch(d.state, d.countdown, isHost(p), d.slotOf(p.getUUID()),
                l == null ? 0 : l.size, n, server.overworld().getSeed(), d.settings.clone(), names, civ, color, team, taken, ready, online, tcs, d.generation, open, ai));
    }
}

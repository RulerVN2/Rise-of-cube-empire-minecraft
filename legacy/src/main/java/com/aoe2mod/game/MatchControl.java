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
 * Controls multiplayer matches on the Arabia map: lobby, simultaneous start, teams, mid-match joiners,
 * auto-surrender after long disconnects, /aoe2 newgame. Data in {@link MatchData}.
 */
public final class MatchControl {
    public static final int A_SIT = 0, A_LEAVE = 1, A_CIV = 2, A_COLOR = 3, A_TEAM = 4, A_READY = 5, A_SETTING = 6,
            A_START = 7, A_CANCEL = 8, A_RANDOM_SLOTS = 9,
            A_AI = 10, A_AI_CIV = 11, A_AI_COLOR = 12, A_AI_TEAM = 13;        // host: add / change difficulty / remove AI players, change their civ / colour / team
    public static final int COUNTDOWN = 100;
    public static final long OFFLINE_SURRENDER = 6000L;            // 5 minutes

    private static final Map<UUID, Long> OFFLINE_SINCE = new HashMap<>();
    private static final List<Object[]> STALE_BLOCKS = new ArrayList<>();   // {ServerLevel, BlockPos}
    private static final List<Entity> STALE_ENTITIES = new ArrayList<>();

    private MatchControl() {}

    // ------------------------------------------------------------------ queries
    @Nullable
    public static ArabiaLayout layout(MinecraftServer server) {
        return server != null && server.overworld().getChunkSource().getGenerator() instanceof ArabiaChunkGenerator g ? g.layout() : null;
    }

    private static final Map<MinecraftServer, Boolean> CUSTOM = new java.util.WeakHashMap<>();
    public static final String CUSTOM_MARKER = "aoe2_custom.json";

    /** This world is a Custom map (a save the host brings, with the marker file aoe2_custom.json): lobby + free Town Center placement. */
    /** v901 (like RoN): Default-type worlds generated with noise aoe2:custom_overworld (the mod's minecraft:normal preset) have a lobby like Custom maps. */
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
                        || ronDefaultWorld(server);                                       // v901: Default world created the RoN way
                CUSTOM.put(server, c);
            }
            return c;
        }
    }

    /** Has a lobby / match: Arabia map or Custom map. */
    public static boolean active(MinecraftServer server) {
        return layout(server) != null || custom(server);
    }

    public static int slotCount(MinecraftServer server) {
        ArabiaLayout l = layout(server);
        if (l == null) {
            RtsMapData rts = custom(server) ? RtsMapData.get(server) : null;
            if (rts != null && !rts.starts.isEmpty()) return Math.min(MatchData.MAX_SLOTS, rts.starts.size());      // v690: RoN map: slot count = starting points
            return custom(server) ? MatchData.MAX_SLOTS : 0;
        }
        return Math.min(MatchData.MAX_SLOTS, l.players);
    }

    public static boolean inLobby(MinecraftServer server) {
        if (!active(server)) return false;
        MatchData d = MatchData.get(server);
        return d.known && d.state == MatchData.LOBBY;
    }

    /** An Arabia match (identified) is running. */
    public static boolean playing(MinecraftServer server) {
        if (!active(server)) return false;
        MatchData d = MatchData.get(server);
        return d.known && d.state == MatchData.PLAYING;
    }

    public static boolean isHost(ServerPlayer p) {
        MatchData d = MatchData.get(p.server);
        return p.hasPermissions(2) || p.getUUID().equals(d.host) || p.server.isSingleplayerOwner(p.getGameProfile());      // v902 (RoN isOpOrHost): the LAN owner is always host
    }

    /** /aoe2 cheat: outside the Arabia map always allowed (by permission); in a match by the lobby's "Allow cheats". */
    /** v943: Sandbox mode (host enables in the lobby): resources always full, all units and buildings unlocked, /aoe2 cheat usable without permission. */
    public static final int SANDBOX_FILL = 5000;

    public static boolean sandbox(MinecraftServer server) {
        return active(server) && MatchData.get(server).flag(MatchData.S_SANDBOX);
    }

    public static boolean cheatsAllowed(MinecraftServer server) {
        if (!active(server)) return true;
        return MatchData.get(server).flag(MatchData.S_CHEATS);
    }

    /** Team lock: in a match, diplomacy with other players doesn't change. */
    public static boolean teamsLocked(MinecraftServer server) {
        return playing(server) && MatchData.get(server).flag(MatchData.S_LOCK);
    }

    // ------------------------------------------------------------------ login
    /** Called from MapEvents whenever someone joins an Arabia world. `wasInitialized` = the world had players before. */
    public static void onArabiaLogin(ServerPlayer sp, boolean wasInitialized) {
        MinecraftServer server = sp.server;
        MatchData d = MatchData.get(server);
        if (!d.known) {                                   // first time: new world -> lobby; old world -> playing as before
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
            if (isHost(sp)) sp.displayClientMessage(Component.translatable("message.aoe2.lobby.host_help"), false);   // v902 (RoN): host / op sees their commands
            syncAll(server, sp.getUUID());
            return;
        }
        ArabiaMapData amd = ArabiaMapData.get(server);
        if (amd.slotOf(sp.getUUID()) >= 0) {                                 // in-match player rejoins: continue
            sp.displayClientMessage(Component.translatable("message.aoe2.lobby.welcome_back"), false);       // v902 (RoN welcome_back)
            sync(sp, false);
            if (d.pendingTc.contains(sp.getUUID())) ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp), new ModNetwork.CustomStart(true));
            return;
        }
        toCenter(sp);                                                        // joining mid-match: spectator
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
     * A world copied from the Campaign menu (has aoe2_campaign.json beside aoe2_scenario.json): the first joiner sits in the player's slot
     * (the scenario's humanSlot) and the match starts itself, no lobby.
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
        s.civ = -1;                                                       // begin() takes civ, colour, team from the scenario
        s.color = firstFreeColor(d, slot, CivData.getColor(sp).ordinal());
        s.ready = true;
        d.host = sp.getUUID();
        d.setDirty();
        return tryStart(sp, true);
    }

    /** Spectators fly over the map centre. */
    private static void toCenter(ServerPlayer sp) {
        ServerLevel ow = sp.server.overworld();
        sp.setGameMode(GameType.SPECTATOR);
        int cx = 0, cz = 0;
        if (custom(sp.server)) { BlockPos sp0 = ow.getSharedSpawnPos(); cx = sp0.getX(); cz = sp0.getZ(); }      // Custom map: fly over the save's spawn point
        ow.getChunk(cx >> 4, cz >> 4);
        int y = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz) + 30;
        sp.teleportTo(ow, cx + 0.5D, y, cz + 0.5D, 0.0F, 45.0F);
    }

    /** Clear the player's civ, resources and techs (after /aoe2 newgame). */
    private static void resetPlayer(ServerPlayer sp) {
        for (ResourceType t : ResourceType.values()) ResourceData.set(sp, t, 0);
        CivData.reset(sp);
        PlayerTechData.clear(sp.server, sp.getUUID());
    }

    // ------------------------------------------------------------------ lobby actions
    public static void handle(ServerPlayer sp, int action, int a, int b) {
        MinecraftServer server = sp.server;
        if (!active(server)) return;
        MatchData d = MatchData.get(server);
        if (d.state != MatchData.LOBBY) return;
        boolean host = isHost(sp);
        if (d.countdown > 0 && !(action == A_CANCEL && host)) return;        // counting down: lock the room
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
                if (a == MatchData.S_STYLE && d.state != MatchData.LOBBY) return;      // play style decided only once, before Start
                d.set(a, b);
                if (a == MatchData.S_BORDER) applyBorder(server);
                for (MatchData.Slot s : d.slots) s.ready = s.isAi();          // like AoE2: changing settings requires everyone to press Ready again (AI always ready)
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
                for (int i = 0; i < n; i++) if (d.slots[i].isAi()) { d.slots[i].player = ScenarioData.syntheticOwner(i + 1); d.slots[i].name = "AI " + (i + 1); }   // virtual owner tied to the slot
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

    /** Host presses Start: needs >= 2 seated and all Ready; `force` (Start now) needs >= 1. */
    public static boolean tryStart(ServerPlayer sp, boolean force) {
        MinecraftServer server = sp.server;
        MatchData d = MatchData.get(server);
        if (d.state != MatchData.LOBBY || d.countdown > 0) return false;
        int seated = 0, ready = 0, humans = 0;
        for (int i = 0; i < slotCount(server); i++) {
            MatchData.Slot s = d.slots[i];
            if (s.isAi()) { seated++; ready++; continue; }
            if (s.player == null || s.civ == MatchData.SPECTATOR || server.getPlayerList().getPlayer(s.player) == null) continue;      // spectators don't count as players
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

    /** At least 1 real seated player, >= 2 occupied slots total (AI counted) and all Ready. */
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

    // ------------------------------------------------------------------ every tick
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
        if (d.state == MatchData.LOBBY && custom(server) && server.getTickCount() % 40 == 5) com.aoe2mod.network.LobbyFill.tick(server);      // v945: background image for the preview map
        if (d.state == MatchData.LOBBY && d.countdown == 0 && server.getTickCount() % 10 == 3 && everyoneReady(server, d)) {      // v744: like RoN: everyone ready starts a 5 s countdown, no host Start needed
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
        if (d.state == MatchData.PLAYING && d.flag(MatchData.S_SANDBOX) && server.getTickCount() % 20 == 7) {      // v943: Sandbox keeps each resource full
            for (net.minecraft.server.level.ServerPlayer sp : server.getPlayerList().getPlayers())
                for (com.aoe2mod.economy.ResourceType t : com.aoe2mod.economy.ResourceType.values())
                    if (com.aoe2mod.economy.ResourceData.get(sp, t) < SANDBOX_FILL) com.aoe2mod.economy.ResourceData.set(sp, t, SANDBOX_FILL);
        }
        if (d.state == MatchData.PLAYING) ScenarioRuntime.tick(server);
        if (d.state == MatchData.PLAYING) com.aoe2mod.game.ai.AiBrain.tickAll(server);       // AI player
    }

    /** Countdown over: everyone seated in the room gets their starting area in one tick. */
    private static void begin(MinecraftServer server) {
        MatchData d = MatchData.get(server);
        ArabiaLayout layout = layout(server);
        if (layout == null && !custom(server)) return;
        ServerLevel ow = server.overworld();
        MatchStats.reset();
        MapRestore.start();                                                                  // v696: record original blocks so "Play again" restores terrain
        ArabiaMapData amd = ArabiaMapData.get(server);
        java.util.Random rnd = new java.util.Random(ow.getGameTime() ^ ow.getSeed());
        List<Integer> used = new ArrayList<>();
        List<ServerPlayer> inGame = new ArrayList<>();
        ScenarioData sc = ScenarioData.get(server);          // Map Builder scenario: civ, colour, team, resources, age, fog per slot
        if (sc != null) { d.set(MatchData.S_FOG, sc.fog ? 1 : 0); ScenarioState.reset(server); }
        com.aoe2mod.game.ai.AiPlayers.get(server).clear();
        for (int i = 0; i < slotCount(server); i++) {
            MatchData.Slot s = d.slots[i];
            if (s.player == null) continue;
            if (s.isAi()) {                                                                  // AI player
                RtsMapData rtsAi = layout == null && sc == null ? RtsMapData.get(server) : null;
                int[] aiStart = rtsAi == null ? null : rtsAi.startOf(i + 1);
                if (sc != null || (layout == null && aiStart == null)) { s.clear(); continue; }   // plain scenario / Custom map: not supported yet; RoN maps with starting points support AI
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
                else {                                                                      // v691: RoN map: the AI builds a Town Center right at its slot's starting point
                    ow.getChunk(aiStart[0] >> 4, aiStart[1] >> 4);      // v697: height by the map's REAL blocks (not the original generated terrain: the TC sank 5 blocks)
                    BlockPos at = new BlockPos(aiStart[0], ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, aiStart[0], aiStart[1]), aiStart[1]);
                    MapEvents.giveStartAiAt(ow, owner, at, net.minecraft.world.level.block.Rotation.NONE, d.startResources());
                }
                amd.setSlot(owner, i);
                used.add(i);
                continue;
            }
            ServerPlayer sp = server.getPlayerList().getPlayer(s.player);
            if (sp == null) { s.clear(); continue; }
            if (s.civ == MatchData.SPECTATOR) { toCenter(sp); s.clear(); continue; }          // spectator: fly over the map centre, no starting area, release the seat
            if (sc != null) {
                if (!sc.activeSlot(i + 1)) { toCenter(sp); s.clear(); continue; }               // slot disabled in the scenario: a wrongly seated player becomes spectator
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
        if (sc != null) {                                    // diplomacy by the scenario's teams, unseated slots included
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
        com.aoe2mod.play.PlayStyleData.set(server, com.aoe2mod.play.PlayStyle.RTS);      // v507: RTS only
        server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.lobby.style_started",
                Component.translatable("style.aoe2." + com.aoe2mod.play.PlayStyleData.get(server).current().key)), false);      // show everyone the decided play style
        d.state = MatchData.PLAYING;
        if (sc != null) scenarioStart(server, sc, d);          // preplaced buildings + move the camera to each slot's start
        if (sc != null) for (ServerLevel lv : server.getAllLevels()) {
            List<Entity> loaded = new ArrayList<>();
            for (Entity en : lv.getAllEntities()) loaded.add(en);
            for (Entity en : loaded) ScenarioData.tryAdopt(en);
        }   // preloaded troops get owners; later ones via the join event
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
     * Scenario: build preplaced buildings, then take each seated player to their slot's start (first Town Center, otherwise building / troop / placeholder).
     * A slot with a preplaced Town Center needn't place a starting one.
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

    /** A player joins the match in slot `slot`: civ, colour, starting Age, starting area, Survival mode. */
    private static void setUpPlayer(MinecraftServer server, ServerPlayer sp, ArabiaLayout layout, int slot, int color, Civ civ, MatchData d) {
        CivData.setColor(sp, PlayerColor.byOrdinal(Math.max(0, color)));
        CivData.setCiv(sp, civ);
        PlayerTechData.clear(server, sp.getUUID());
        int age = d.setting(MatchData.S_AGE);
        if (age > 0) PlayerTechData.setAge(server, sp.getUUID(), age);
        sp.setGameMode(GameType.SURVIVAL);
        if (layout != null) {
            MapEvents.giveStart(server.overworld(), sp, layout, slot, d.startResources());
        } else {                                   // Custom map: no starting area yet, the player picks the Town Center spot (foundCapital)
            for (ResourceType t : ResourceType.values()) ResourceData.set(sp, t, 0);
            ServerLevel ow = server.overworld();
            BlockPos sp0 = ow.getSharedSpawnPos();
            RtsMapData rts = RtsMapData.get(server);
            int[] rs = rts == null ? null : rts.startOf(slot + 1);
            if (rs != null) sp0 = new BlockPos(rs[0], sp0.getY(), rs[1]);                      // v688: RoN map: appear at your slot's starting point
            ow.getChunk(sp0.getX() >> 4, sp0.getZ() >> 4);
            sp.teleportTo(ow, sp0.getX() + 0.5D, ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sp0.getX(), sp0.getZ()), sp0.getZ() + 0.5D, 0.0F, 0.0F);
            d.pendingTc.add(sp.getUUID());
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp), new ModNetwork.CustomStart(true));
            sp.displayClientMessage(Component.translatable("message.aoe2.custom.place_tc"), false);
        }
        com.aoe2mod.civ.TeamColors.apply(sp);
    }

    /** /aoe2 slot <player> <slot>: let a mid-match joiner take an empty slot (free for all). */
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

    // ------------------------------------------------------------------ Custom map: place the first Town Center anywhere
    public static boolean pendingTc(ServerPlayer sp) {
        return custom(sp.server) && MatchData.get(sp.server).pendingTc.contains(sp.getUUID());
    }

    /** Player places the starting Town Center at `origin`: build at once, give villagers + resources, then unlock normal building. */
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

    /** In-match player gone over 5 minutes: auto surrender. */
    private static void offlineCheck(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        ArabiaMapData amd = ArabiaMapData.get(server);
        MatchData d = MatchData.get(server);
        for (UUID id : new ArrayList<>(amd.players())) {
            if (DefeatData.isDefeated(server, id)) continue;
            if (com.aoe2mod.game.ai.AiPlayers.isAi(server, id)) continue;                  // AI players are never "offline"
            if (server.getPlayerList().getPlayer(id) != null) { OFFLINE_SINCE.remove(id); continue; }
            long since = OFFLINE_SINCE.computeIfAbsent(id, k -> now);
            if (now - since < OFFLINE_SURRENDER) continue;
            OFFLINE_SINCE.remove(id);
            int s = d.slotOf(id);
            DefeatData.defeatOffline(server, id, s >= 0 && !d.slots[s].name.isEmpty() ? d.slots[s].name : "Player");
        }
    }

    // ------------------------------------------------------------------ new match
    /** /aoe2 newgame: clear everyone's units + buildings, civ / resources / tech / diplomacy, back to the lobby. */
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

    // ------------------------------------------------------------------ clear things of the old match (old generation) on reload
    public static int generation(MinecraftServer server) {
        return server == null || !active(server) ? 0 : MatchData.get(server).generation;
    }

    public static int generation(Level level) {
        return level instanceof ServerLevel sl ? generation(sl.getServer()) : 0;
    }

    /** Does a building block (generation `gen`, -1 = unrecorded) belong to the old match? */
    public static boolean isStale(Level level, int gen) {
        return gen >= 0 && level instanceof ServerLevel && gen < generation(level);
    }

    /** Queue old-match buildings / sites for clearing next tick (don't edit the world while the chunk loads). */
    public static void queueStale(Level level, BlockPos pos) {
        if (level instanceof ServerLevel sl) STALE_BLOCKS.add(new Object[]{sl, pos.immutable()});
    }

    /** Soldier / villager / trade cart joining the world: record the generation, or clear if old. */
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

    // ------------------------------------------------------------------ sync to client
    public static void syncAll(MinecraftServer server, @Nullable UUID openFor) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) sync(p, p.getUUID().equals(openFor));
    }

    /** Map border effect: off = no red warning border (the client also hides the wall via mixin). */
    public static void applyBorder(MinecraftServer server) {
        if (layout(server) == null) return;
        boolean on = MatchData.get(server).flag(MatchData.S_BORDER);
        net.minecraft.world.level.border.WorldBorder wb = server.overworld().getWorldBorder();
        wb.setWarningBlocks(on ? 5 : 0);
        wb.setWarningTime(on ? 15 : 0);
    }

    /** v690 (like RoN StartPos): a dust column at each RoN map starting point: white = empty, player colour = taken. */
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

    /** RoN map starting points sent to the client (slot, x, z) for clicking in the world; empty outside the lobby. */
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
                new ModNetwork.SyncPlayStyle(com.aoe2mod.play.PlayStyleData.get(server).current().ordinal()));      // always resync the play style with the lobby state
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

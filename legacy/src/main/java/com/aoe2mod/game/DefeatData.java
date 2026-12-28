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
 * Match win / loss rules (RTS) and defeated / surrendered players.
 *  - Defeat: surrender (/aoe2 surrender), or losing ALL key buildings (Town Center, Castle, Barracks, Archery Range, Stable, Siege Workshop;
 *    construction sites of those count) without rebuilding within {@link #GRACE_TICKS}. Only players who have had a key building
 *    ("in the match") and are online.
 *  - Victory: at least 2 players in the match, at least one defeated, and all the rest allied with each other.
 * Key buildings recorded by position (like PopData) so those in unloaded chunks still count.
 *
 * Defeated / surrendered players (Reign of Nether style: /rts-surrender "Surrender and leave the game"). A surrendered player loses all units and
 * buildings, becomes Spectator and can't place / train any more. Saved with the world.
 * Buildings / soldiers in unloaded chunks at surrender are cleared gradually (rescanned every 5 s as they load), see {@link #sweep}.
 */
public class DefeatData extends SavedData {
    private static final String NAME = "aoe2_defeat";
    /** Loser -> display name at the time. */
    private final Map<UUID, String> defeated = new HashMap<>();
    /** Players in the match (had a key building) -> name. */
    private final Map<UUID, String> active = new HashMap<>();
    /** Each player's key buildings: key "dimension|position". */
    private final Map<UUID, Set<String>> keys = new HashMap<>();
    private boolean ended;
    /** Time (game time) the player ran out of key buildings; not saved (recounted after reopening). */
    private final Map<UUID, Long> noKeySince = new HashMap<>();
    public static final long GRACE_TICKS = 1200L;     // 60 s to rebuild

    public static boolean isKeyKind(com.aoe2mod.economy.AreaKind k) {
        return k == com.aoe2mod.economy.AreaKind.TOWN_CENTER || k == com.aoe2mod.economy.AreaKind.BARRACKS
                || k == com.aoe2mod.economy.AreaKind.STABLE || k == com.aoe2mod.economy.AreaKind.SIEGE_WORKSHOP
                || k == com.aoe2mod.economy.AreaKind.WITCH_HUT || k == com.aoe2mod.economy.AreaKind.CRYPT || k == com.aoe2mod.economy.AreaKind.SWAMP_NEST;
    }

    private static String keyOf(ServerLevel l, BlockPos p) { return l.dimension().location() + "|" + p.asLong(); }

    /** A key building at pos belongs to `owner` (or remove if on = false). Called from OwnedBlockEntity. */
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

    /** Every second: online in-match players with no key building count down 60 s then lose; then check victory. */
    public static void tick(MinecraftServer server) {
        DefeatData d = get(server);
        if (d.active.isEmpty() || MatchControl.inLobby(server)) return;
        long now = server.overworld().getGameTime();
        for (UUID id : new ArrayList<>(d.active.keySet())) {
            if (d.defeated.containsKey(id)) continue;
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p == null && com.aoe2mod.game.ai.AiPlayers.isAi(server, id)) {          // AI players: same rule, need not be online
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
        if (ScenarioData.hasPlaceholder(server, id)) return true;            // the scenario's invisible placeholder: not eliminated for lack of buildings
        Set<String> s = d.keys.get(id);
        if (s != null && !s.isEmpty()) return true;
        for (ServerLevel lv : server.getAllLevels()) {                       // key sites under construction also give time
            for (ConstructionSiteBlockEntity site : AreaRegistry.activeSites(lv)) {
                if (id.equals(site.getOwner()) && site.building() != null && isKeyKind(site.building().core)) return true;
            }
        }
        return false;
    }

    /** Victory when >= 2 players in the match, someone defeated and the rest all allied. */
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
                .withColor(net.minecraft.ChatFormatting.GREEN).withUnderlined(true)), false);      // v695: "Play again" button (host) clears the old match, back to the lobby
        sendSummary(server, d, alive);
        for (UUID id : alive) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p == null) continue;
            p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 100, 30));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("message.aoe2.victory.title")));
            com.aoe2mod.network.ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), new com.aoe2mod.network.ModNetwork.MatchResultSound(true));
        }
    }

    /** v721: send the summary (winners / losers + per player stats) to every online player. */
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

    /** An in-match player gone too long: defeated while offline (will log in as Spectator). */
    public static void defeatOffline(MinecraftServer server, UUID id, String name) {
        DefeatData d = get(server);
        if (d.defeated.containsKey(id)) return;
        d.defeated.put(id, name);
        d.setDirty();
        server.getPlayerList().broadcastSystemMessage(Component.translatable("message.aoe2.defeat.left", name), false);
        sweep(server, id);
        checkVictory(server);
    }

    /** /aoe2 newgame: clear all win / loss data. */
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

    /** Surrender / defeat: mark, notify everyone, clear units + buildings, move to Spectator. Returns false if already defeated. */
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

    /** v698 cheat /aoe2 win: everyone else (AI, players) loses at once, the caller wins. Returns the number defeated. */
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

    /** AI player defeated (out of key buildings too long): mark, notify, clear units + buildings. */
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

    /** Cheat: let `id` play again (clear defeat, back to Survival). Lost units / buildings not revived. */
    public static boolean revive(MinecraftServer server, UUID id) {
        DefeatData d = get(server);
        if (d.defeated.remove(id) == null) return false;
        d.ended = false;
        d.setDirty();
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p != null) p.setGameMode(GameType.SURVIVAL);
        return true;
    }

    /** Cheat: the whole match replays, every loser returns and the "ended" flag is cleared. */
    public static int rematch(MinecraftServer server) {
        DefeatData d = get(server);
        int n = d.defeated.size();
        for (UUID id : new ArrayList<>(d.defeated.keySet())) revive(server, id);
        d.ended = false;
        d.noKeySince.clear();
        d.setDirty();
        return n;
    }

    /** Clear every soldier / villager / trade cart, building and site of `id` that is loaded. Called on defeat and periodically for chunks loaded later. */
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

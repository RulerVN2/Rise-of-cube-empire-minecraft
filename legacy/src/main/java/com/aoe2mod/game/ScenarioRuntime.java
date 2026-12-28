package com.aoe2mod.game;

import com.aoe2mod.building.Building;
import com.aoe2mod.civ.Civ;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.diplomacy.Stance;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.economy.TrainRecipe;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.registry.ModEntities;
import com.aoe2mod.unit.UnitCommand;
import com.aoe2mod.unit.UnitStance;
import com.aoe2mod.unit.UnitType;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.Rotation;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * The scenario trigger engine: every second check triggers (condition → action) then run the AI of unseated slots.
 * Trigger data read from aoe2_scenario.json ({@link ScenarioData}), run state kept in {@link ScenarioState}.
 */
public final class ScenarioRuntime {
    private static final java.util.Random RND = new java.util.Random();

    private ScenarioRuntime() {}

    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 != 7) return;
        ScenarioData sc = ScenarioData.get(server);
        if (sc == null) return;
        MatchData d = MatchData.get(server);
        if (d.state != MatchData.PLAYING) return;
        ScenarioState st = ScenarioState.get(server);
        if (st.result != 0) return;
        ServerLevel ow = server.overworld();
        long secs = (ow.getGameTime() - d.startTick) / 20;
        run(server, sc, st, secs);
    }

    /** One trigger + AI beat (separated so GameTest can call it with a prebuilt scenario). */
    public static void run(MinecraftServer server, ScenarioData sc, ScenarioState st, long secs) {
        if (!st.objInit) initObjectives(sc, st);
        for (Iterator<ScenarioState.Delayed> it = st.delayed.iterator(); it.hasNext(); ) {       // timer triggers: run actions, skip conditions
            ScenarioState.Delayed dl = it.next();
            if (secs < dl.due()) continue;
            it.remove(); st.setDirty();
            ScenarioData.Trigger t = find(sc, dl.trigger());
            if (t != null) for (JsonObject a : t.acts) act(server, sc, st, a, secs);
        }
        int diff = st.difficulty >= 0 ? st.difficulty : sc.difficulty;
        for (ScenarioData.Trigger t : sc.triggers) {
            if (st.result != 0) return;
            if (!st.isEnabled(t) || !t.diff[diff]) continue;
            if (t.once && st.fired.contains(t.id)) continue;
            Long last = st.lastRun.get(t.id);
            if (!t.once && t.repeat > 0 && last != null && secs - last < t.repeat) continue;
            if (!check(server, sc, st, t, secs)) continue;
            st.fired.add(t.id); st.lastRun.put(t.id, secs); st.setDirty();
            for (JsonObject a : t.acts) act(server, sc, st, a, secs);
        }
        autoCompleteObjectives(server, st);
        AiDirector.tick(server, sc, st);
        syncObjectives(server, st);
    }

    private static ScenarioData.Trigger find(ScenarioData sc, String id) {
        for (ScenarioData.Trigger t : sc.triggers) if (t.id.equals(id)) return t;
        return null;
    }

    // ------------------------------------------------------------------ conditions
    private static boolean check(MinecraftServer server, ScenarioData sc, ScenarioState st, ScenarioData.Trigger t, long secs) {
        if (t.conds.isEmpty()) return true;
        for (JsonObject c : t.conds) {
            boolean r = cond(server, sc, st, c, secs);
            if (t.any && r) return true;
            if (!t.any && !r) return false;
        }
        return !t.any;
    }

    static boolean cmp(int v, String op, int n) {
        return switch (op) { case "<=" -> v <= n; case "==" -> v == n; case ">" -> v > n; case "<" -> v < n; case "!=" -> v != n; default -> v >= n; };
    }

    private static int slotOf(JsonObject o, String key) { return ScenarioData.num(o, key, 0); }

    private static boolean cond(MinecraftServer server, ScenarioData sc, ScenarioState st, JsonObject c, long secs) {
        String type = ScenarioData.str(c, "type", "");
        String op = ScenarioData.str(c, "op", ">=");
        int n = ScenarioData.num(c, "n", 1);
        ServerLevel ow = server.overworld();
        switch (type) {
            case "timer": return secs >= ScenarioData.num(c, "seconds", 0);
            case "unitCount": {
                UUID owner = ScenarioData.ownerOf(server, slotOf(c, "slot"));
                String kind = ScenarioData.str(c, "unit", "any");
                return cmp(countUnits(ow, owner, kind), op, n);
            }
            case "buildingCount": {
                UUID owner = ScenarioData.ownerOf(server, slotOf(c, "slot"));
                String id = ScenarioData.str(c, "building", "any");
                int total = 0;
                for (var e : AreaRegistry.countByOwner(ow, owner).entrySet()) {
                    if (id.equals("any") ? e.getKey().endsWith("_core") : (Building.byId(id) != null && e.getKey().equals(Building.byId(id).core.id))) total += e.getValue();
                }
                return cmp(total, op, n);
            }
            case "inZone": {
                ScenarioData.Zone z = sc.zones.get(ScenarioData.str(c, "zone", ""));
                if (z == null) return false;
                UUID owner = ScenarioData.ownerOf(server, slotOf(c, "slot"));
                int cnt = 0;
                for (Entity e : ow.getAllEntities()) if (isOwnedBy(e, owner) && z.contains(e.getX(), e.getZ())) cnt++;
                ServerPlayer p = server.getPlayerList().getPlayer(owner);
                if (p != null && z.contains(p.getX(), p.getZ())) cnt++;
                return cmp(cnt, op, n);
            }
            case "detect": return detect(server, ow, ScenarioData.ownerOf(server, slotOf(c, "viewer")), ScenarioData.ownerOf(server, slotOf(c, "target")), ScenarioData.str(c, "what", "any"));
            case "resource": {
                ResourceType rt = ResourceType.byKey(ScenarioData.str(c, "res", "food"));
                return rt != null && cmp(Economy.get(server, ScenarioData.ownerOf(server, slotOf(c, "slot")), rt), op, n);
            }
            case "flag": return cmp(st.flags.getOrDefault(ScenarioData.str(c, "name", ""), 0), op, n);
            case "objectiveIs": {
                var o = st.objectives.get(ScenarioData.str(c, "id", ""));
                int want = switch (ScenarioData.str(c, "state", "done")) { case "active" -> 0; case "fail" -> 2; case "hidden" -> 3; default -> 1; };
                return o != null && o.state == want;
            }
            case "ageReached": return cmp(com.aoe2mod.tech.PlayerTechData.get(server).age(ScenarioData.ownerOf(server, slotOf(c, "slot"))), op, ScenarioData.num(c, "n", 1));
            case "techDone": return com.aoe2mod.tech.PlayerTechData.get(server).has(ScenarioData.ownerOf(server, slotOf(c, "slot")), ScenarioData.str(c, "tech", ""));
            case "population": return cmp(com.aoe2mod.pop.PopData.get(server).count(ScenarioData.ownerOf(server, slotOf(c, "slot"))), op, n);
            case "kills": return cmp(st.flags.getOrDefault("kills_" + slotOf(c, "slot"), 0), op, n);
            case "teamCount": {
                List<UUID> m = st.teams.get(ScenarioData.str(c, "team", ""));
                if (m == null) return false;
                int alive = 0;
                for (UUID u : m) { Entity e = ow.getEntity(u); if (e != null && e.isAlive()) alive++; }
                return cmp(alive, op, n);
            }
            case "teamDead": {
                List<UUID> m = st.teams.get(ScenarioData.str(c, "team", ""));
                if (m == null || m.isEmpty()) return false;                          // a force never raised: not yet "destroyed"
                int alive = 0;
                for (UUID u : m) { Entity e = ow.getEntity(u); if (e != null && e.isAlive()) alive++; }
                return alive == 0;
            }
            default: return false;
        }
    }

    static boolean isOwnedBy(Entity e, UUID owner) {
        if (e instanceof AoeUnitEntity u) return u.isAlive() && u.getOwnerUUID().filter(owner::equals).isPresent();
        if (e instanceof VillagerUnit v) return v.isAlive() && v.getOwnerUUID().filter(owner::equals).isPresent();
        return false;
    }

    static int countUnits(ServerLevel ow, UUID owner, String kind) {
        int n = 0;
        for (Entity e : ow.getAllEntities()) {
            if (!isOwnedBy(e, owner)) continue;
            if (kind.equals("any")) n++;
            else if (kind.equals("villager")) { if (e instanceof VillagerUnit) n++; }
            else if (kind.equals("military")) { if (e instanceof AoeUnitEntity) n++; }
            else if (e instanceof AoeUnitEntity u && u.getUnit().id.equals(kind)) n++;
        }
        return n;
    }

    private static final double SIGHT_UNIT = 30.0D, SIGHT_VILLAGER = 24.0D, SIGHT_BUILDING = 32.0D, SIGHT_PLAYER = 40.0D;   // like the client's fog vision (Minimap)

    /** Faction `viewer` has seen troops / buildings of faction `target` (within vision of viewer's soldiers, villagers, buildings or player). */
    private static boolean detect(MinecraftServer server, ServerLevel ow, UUID viewer, UUID target, String what) {
        List<double[]> src = new ArrayList<>();
        for (Entity e : ow.getAllEntities()) {
            if (!isOwnedBy(e, viewer)) continue;
            src.add(new double[]{e.getX(), e.getZ(), e instanceof VillagerUnit ? SIGHT_VILLAGER : SIGHT_UNIT});
        }
        ServerPlayer vp = server.getPlayerList().getPlayer(viewer);
        if (vp != null) src.add(new double[]{vp.getX(), vp.getZ(), SIGHT_PLAYER});
        for (var be : AreaRegistry.coresOf(ow, viewer)) src.add(new double[]{be.getBlockPos().getX(), be.getBlockPos().getZ(), SIGHT_BUILDING});
        if (src.isEmpty()) return false;
        if (!what.equals("building")) {
            for (Entity e : ow.getAllEntities()) if (isOwnedBy(e, target) && seen(src, e.getX(), e.getZ())) return true;
        }
        if (!what.equals("unit")) {
            for (var be : AreaRegistry.coresOf(ow, target)) if (seen(src, be.getBlockPos().getX(), be.getBlockPos().getZ())) return true;
        }
        return false;
    }

    private static boolean seen(List<double[]> src, double x, double z) {
        for (double[] s : src) { double dx = x - s[0], dz = z - s[1]; if (dx * dx + dz * dz <= s[2] * s[2]) return true; }
        return false;
    }

    // ------------------------------------------------------------------ actions
    private static void act(MinecraftServer server, ScenarioData sc, ScenarioState st, JsonObject a, long secs) {
        String type = ScenarioData.str(a, "type", "");
        int slot = slotOf(a, "slot");
        switch (type) {
            case "createTeam" -> createTeam(server, sc, st, slot, ScenarioData.str(a, "taskforce", ""), ScenarioData.str(a, "zone", ""), ScenarioData.str(a, "team", ""));
            case "teamOrder" -> teamOrder(server, sc, st, ScenarioData.str(a, "team", ""), ScenarioData.str(a, "order", "move"), ScenarioData.str(a, "zone", ""));
            case "aiJobs" -> {
                if (slot >= 1 && slot <= ScenarioData.SLOTS) {
                    st.jobs[slot - 1] = new int[]{Math.max(0, ScenarioData.num(a, "food", 0)), Math.max(0, ScenarioData.num(a, "wood", 0)), Math.max(0, ScenarioData.num(a, "gold", 0)), Math.max(0, ScenarioData.num(a, "stone", 0))};
                    st.setDirty();
                }
            }
            case "aiCheat" -> {
                if (slot >= 1 && slot <= ScenarioData.SLOTS) {
                    boolean on = !a.has("on") || a.get("on").getAsBoolean();
                    st.cheat[slot - 1] = on ? 1 : 2;
                    if (a.has("rate")) st.cheatRate[slot - 1] = Math.max(0, ScenarioData.num(a, "rate", 60));
                    st.setDirty();
                }
            }
            case "aiBuild" -> aiBuild(server, sc, slot, ScenarioData.str(a, "building", ""), ScenarioData.str(a, "zone", ""));
            case "giveRes" -> {
                ResourceType rt = ResourceType.byKey(ScenarioData.str(a, "res", "food"));
                if (rt != null && slot >= 1 && slot <= ScenarioData.SLOTS) Economy.add(server, ScenarioData.ownerOf(server, slot), rt, ScenarioData.num(a, "n", 0));
            }
            case "diplomacy" -> {
                int s1 = slotOf(a, "a"), s2 = slotOf(a, "b");
                if (s1 >= 1 && s1 <= ScenarioData.SLOTS && s2 >= 1 && s2 <= ScenarioData.SLOTS && s1 != s2) {
                    Stance sn = switch (ScenarioData.str(a, "stance", "enemy")) { case "ally" -> Stance.ALLY; case "neutral" -> Stance.NEUTRAL; default -> Stance.ENEMY; };
                    DiplomacyData dip = DiplomacyData.get(server);
                    UUID o1 = ScenarioData.ownerOf(server, s1), o2 = ScenarioData.ownerOf(server, s2);
                    dip.set(o1, o2, sn); dip.set(o2, o1, sn);
                }
            }
            case "objective" -> objective(server, st, ScenarioData.str(a, "id", ""), ScenarioData.str(a, "text", ""), ScenarioData.str(a, "state", "add"), ScenarioData.num(a, "goal", 0), ScenarioData.str(a, "flag", ""));
            case "setAge" -> { if (slot >= 1 && slot <= ScenarioData.SLOTS) com.aoe2mod.tech.PlayerTechData.setAge(server, ScenarioData.ownerOf(server, slot), ScenarioData.num(a, "age", 1)); }
            case "research" -> {
                String id = ScenarioData.str(a, "tech", "");
                if (slot >= 1 && slot <= ScenarioData.SLOTS && !id.isEmpty()) {
                    UUID o = ScenarioData.ownerOf(server, slot);
                    com.aoe2mod.tech.Tech tech = com.aoe2mod.tech.Techs.byId(id);
                    if (tech != null) com.aoe2mod.tech.PlayerTechData.complete(server, o, tech); else com.aoe2mod.tech.PlayerTechData.addTech(server, o, id);
                }
            }
            case "killTeam" -> {
                List<UUID> m = st.teams.get(ScenarioData.str(a, "team", ""));
                if (m != null) for (UUID u : new ArrayList<>(m)) { Entity e = server.overworld().getEntity(u); if (e != null && e.isAlive()) e.kill(); }
            }
            case "sound" -> {
                net.minecraft.sounds.SoundEvent snd = switch (ScenarioData.str(a, "sound", "horn")) { case "bell" -> net.minecraft.sounds.SoundEvents.BELL_BLOCK; case "growl" -> net.minecraft.sounds.SoundEvents.ENDER_DRAGON_GROWL; default -> net.minecraft.sounds.SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(0).value(); };
                for (ServerPlayer p : server.getPlayerList().getPlayers()) p.level().playSound(null, p.blockPosition(), snd, net.minecraft.sounds.SoundSource.MASTER, 1.0F, 1.0F);
            }
            case "setStance" -> {
                List<UUID> m = st.teams.get(ScenarioData.str(a, "team", ""));
                if (m != null) for (UUID u : m) if (server.overworld().getEntity(u) instanceof AoeUnitEntity un && un.isAlive()) un.setStance(switch (ScenarioData.str(a, "stance", "aggressive")) { case "defensive" -> UnitStance.DEFENSIVE; case "passive" -> UnitStance.PASSIVE; default -> UnitStance.AGGRESSIVE; });
            }
            case "result" -> result(server, st, "win".equals(ScenarioData.str(a, "value", "win")), ScenarioData.str(a, "text", ""));
            case "message" -> server.getPlayerList().broadcastSystemMessage(Component.literal(ScenarioData.str(a, "text", "")), false);
            case "setFlag" -> {
                String name = ScenarioData.str(a, "name", "");
                if (!name.isEmpty()) {
                    int n = ScenarioData.num(a, "n", 1);
                    st.flags.put(name, "add".equals(ScenarioData.str(a, "op", "set")) ? st.flags.getOrDefault(name, 0) + n : n);
                    st.setDirty();
                }
            }
            case "trigger" -> {
                String id = ScenarioData.str(a, "id", "");
                switch (ScenarioData.str(a, "op", "run")) {
                    case "enable" -> { st.enabled.put(id, true); st.fired.remove(id); st.setDirty(); }
                    case "disable" -> { st.enabled.put(id, false); st.setDirty(); }
                    default -> {
                        int delay = Math.max(0, ScenarioData.num(a, "delay", 0));
                        ScenarioData.Trigger t = find(sc, id);
                        if (t == null) break;
                        if (delay > 0) { st.delayed.add(new ScenarioState.Delayed(secs + delay, id)); st.setDirty(); }
                        else for (JsonObject sub : t.acts) act(server, sc, st, sub, secs);
                    }
                }
            }
            default -> com.mojang.logging.LogUtils.getLogger().warn("[aoe2] scenario: unknown action '{}'", type);
        }
    }

    /** Load editor-declared objectives into the match state (at start): ones not "shown from start" begin hidden. */
    static void initObjectives(ScenarioData sc, ScenarioState st) {
        st.objInit = true;
        for (ScenarioData.ObjDef d : sc.objectives) {
            ScenarioState.Objective o = st.objectives.computeIfAbsent(d.id, k -> new ScenarioState.Objective());
            o.text = d.text; o.goal = d.goal; o.flag = d.flag; o.state = d.shown ? 0 : 3;
        }
        st.setDirty();
    }

    /** Counting objectives: complete (struck through) when the flag reaches the target. */
    private static void autoCompleteObjectives(MinecraftServer server, ScenarioState st) {
        for (var o : st.objectives.values()) {
            if (o.state == 0 && o.goal > 0 && st.flags.getOrDefault(o.flag, 0) >= o.goal) {
                o.state = 1; st.setDirty();
                server.getPlayerList().broadcastSystemMessage(Component.literal("✔ Completed: " + o.text), false);
            }
        }
    }

    private static void objective(MinecraftServer server, ScenarioState st, String id, String text, String state, int goal, String flag) {
        if (id.isEmpty()) return;
        ScenarioState.Objective o = st.objectives.computeIfAbsent(id, k -> new ScenarioState.Objective());
        if (!text.isEmpty()) o.text = text;                    // old file compatibility: objectives declared inside actions
        if (goal > 0) { o.goal = goal; o.flag = flag; }
        String prefix;
        switch (state) {
            case "done" -> { o.state = 1; prefix = "✔ Completed: "; }
            case "fail" -> { o.state = 2; prefix = "✘ Failed: "; }
            case "hide" -> { o.state = 3; prefix = null; }
            default -> { o.state = 0; prefix = "➤ New objective: "; }
        }
        st.setDirty();
        if (prefix != null) server.getPlayerList().broadcastSystemMessage(Component.literal(prefix + o.text), false);
    }

    private static int lastObjHash = Integer.MIN_VALUE;

    /** Send the objective list to all players when it changes (Objectives HUD). */
    static void syncObjectives(MinecraftServer server, ScenarioState st) {
        List<String> texts = new ArrayList<>(); List<int[]> nums = new ArrayList<>();
        for (var e : st.objectives.values()) {
            if (e.state == 3) continue;                                         // hidden: not on the HUD
            texts.add(e.text);
            nums.add(new int[]{e.state, e.goal > 0 ? Math.min(e.goal, st.flags.getOrDefault(e.flag, 0)) : 0, e.goal});
        }
        int h = texts.hashCode() * 31 + java.util.Arrays.deepHashCode(nums.toArray());
        if (h == lastObjHash) return;
        lastObjHash = h;
        com.aoe2mod.network.ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.ALL.noArg(), new com.aoe2mod.network.ModNetwork.ScenarioObjectives(texts, nums));
    }

    /** New match / new joiner: send from scratch. */
    public static void resetObjectiveSync() { lastObjHash = Integer.MIN_VALUE; }

    private static void result(MinecraftServer server, ScenarioState st, boolean win, String text) {
        st.result = win ? 1 : 2;
        st.setDirty();
        // the Victory / Defeat screen is drawn by the client (client/campaign/ResultScreen); the message comes in the packet
        com.aoe2mod.network.ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.ALL.noArg(), new com.aoe2mod.network.ModNetwork.ScenarioResult(win, text));
    }

    // ------------------------------------------------------------------ troops (TaskForce)
    private static UnitType unitById(String id) {
        for (UnitType t : UnitType.values()) if (t.id.equals(id)) return t;
        return null;
    }

    /** The force's spawn point: area centre, or beside the owner's first building. */
    private static BlockPos spawnCenter(ServerLevel ow, ScenarioData sc, UUID owner, String zone) {
        ScenarioData.Zone z = sc.zones.get(zone);
        if (z != null) return new BlockPos(z.cx(), 0, z.cz());
        var cores = AreaRegistry.coresOf(ow, owner);
        for (var be : cores) if (be.getKind() == com.aoe2mod.economy.AreaKind.TOWN_CENTER) return be.getBlockPos().offset(0, 0, 8);
        return cores.isEmpty() ? null : cores.get(0).getBlockPos().offset(0, 0, 6);
    }

    private static void createTeam(MinecraftServer server, ScenarioData sc, ScenarioState st, int slot, String tfId, String zone, String label) {
        ScenarioData.TaskForce tf = sc.taskforces.get(tfId);
        if (tf == null || !sc.activeSlot(slot)) return;
        ServerLevel ow = server.overworld();
        UUID owner = ScenarioData.ownerOf(server, slot);
        BlockPos c = spawnCenter(ow, sc, owner, zone);
        if (c == null) { com.mojang.logging.LogUtils.getLogger().warn("[aoe2] scenario: slot {} has no place to form squad '{}' (no building yet, no area chosen)", slot, tfId); return; }
        ScenarioData.Player pl = sc.player(slot);
        com.aoe2mod.pop.PopData pop = com.aoe2mod.pop.PopData.get(server);
        List<UUID> members = st.teams.computeIfAbsent(label.isEmpty() ? tfId + "@" + slot : label, k -> new ArrayList<>());
        int made = 0, wanted = 0;
        for (int k = 0; k < tf.units.size(); k++) {
            String uid = tf.units.get(k);
            boolean villager = uid.equals("villager");
            UnitType ut = villager ? null : unitById(uid);
            if (!villager && ut == null) continue;
            TrainRecipe rec = TrainRecipe.byId(uid);
            for (int i = 0; i < tf.counts.get(k); i++) {
                wanted++;
                if (pop.count(owner) >= pop.cap(owner)) continue;                              // out of housing: skip
                if (rec != null && !Economy.spend(server, owner, rec.food(), rec.wood(), rec.gold(), rec.stone())) continue;   // short of resources: skip
                double x = c.getX() + 0.5D + (RND.nextDouble() - 0.5D) * 6.0D, zz = c.getZ() + 0.5D + (RND.nextDouble() - 0.5D) * 6.0D;
                double y = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(zz));
                Entity e = villager ? ModEntities.VILLAGER.get().create(ow) : ModEntities.UNITS.get(ut).get().create(ow);
                if (e == null) continue;
                e.moveTo(x, y, zz, RND.nextFloat() * 360.0F, 0.0F);
                if (e instanceof AoeUnitEntity u) { u.scenarioSlot = slot; u.adoptScenario(owner, pl.civ, pl.color); u.setCommand(UnitCommand.IDLE); }
                else if (e instanceof VillagerUnit v) { v.scenarioSlot = slot; v.adoptScenario(owner, pl.civ, pl.color); }
                ow.addFreshEntity(e);
                members.add(e.getUUID());
                made++;
            }
        }
        st.setDirty();
        if (made < wanted) com.mojang.logging.LogUtils.getLogger().info("[aoe2] scenario: squad '{}' of slot {} could only form {}/{} (not enough resources or housing)", tfId, slot, made, wanted);
    }

    private static void teamOrder(MinecraftServer server, ScenarioData sc, ScenarioState st, String team, String order, String zone) {
        List<UUID> m = st.teams.get(team);
        if (m == null) return;
        ServerLevel ow = server.overworld();
        ScenarioData.Zone z = sc.zones.get(zone);
        if (order.equals("disband")) { st.teams.remove(team); st.setDirty(); return; }
        for (UUID id : new ArrayList<>(m)) {
            Entity e = ow.getEntity(id);
            if (!(e instanceof AoeUnitEntity u) || !u.isAlive()) continue;
            switch (order) {
                case "hold" -> { u.setRally(null); u.setCommand(UnitCommand.HOLD); }
                case "guard" -> { u.setRally(null); u.setCommand(UnitCommand.IDLE); u.setStance(UnitStance.AGGRESSIVE); }
                case "home" -> {
                    BlockPos home = null;
                    UUID owner = u.getOwnerUUID().orElse(null);
                    if (owner != null) for (var be : AreaRegistry.coresOf(ow, owner)) if (be.getKind() == com.aoe2mod.economy.AreaKind.TOWN_CENTER) { home = be.getBlockPos().offset(0, 0, 8); break; }
                    if (home != null) go(ow, u, home);
                }
                default -> {                                                                    // move / attack: go to the area, then stand guard and attack enemies around
                    if (z == null) continue;
                    if (order.equals("attack")) u.setStance(UnitStance.AGGRESSIVE);
                    go(ow, u, new BlockPos(z.cx() + RND.nextInt(5) - 2, 0, z.cz() + RND.nextInt(5) - 2));
                }
            }
        }
    }

    private static void go(ServerLevel ow, AoeUnitEntity u, BlockPos xz) {
        int y = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, xz.getX(), xz.getZ());
        u.orderMove(new BlockPos(xz.getX(), y, xz.getZ()));
    }

    // ------------------------------------------------------------------ place a foundation for the AI
    private static void aiBuild(MinecraftServer server, ScenarioData sc, int slot, String buildingId, String zone) {
        Building b = Building.byId(buildingId);
        ScenarioData.Zone z = sc.zones.get(zone);
        if (b == null || z == null || !sc.activeSlot(slot)) return;
        ServerLevel ow = server.overworld();
        UUID owner = ScenarioData.ownerOf(server, slot);
        ScenarioData.Player pl = sc.player(slot);
        int[] cost = com.aoe2mod.economy.BuildCost.of(b, pl.civ.id);
        if (!Economy.has(server, owner, cost[0], cost[1], cost[2], cost[3])) {
            com.mojang.logging.LogUtils.getLogger().info("[aoe2] scenario: slot {} lacks resources to place {}", slot, buildingId);
            return;
        }
        Rotation rot = Rotation.NONE;
        final String sv = com.aoe2mod.building.BuildingTemplate.variantOf(server, owner);
        // try spiral points around the area centre (step = building width), take the first placeable
        int step = Math.max(b.width, b.depth) + 1;
        for (int ring = 0; ring <= 4; ring++) {
            for (int dx = -ring; dx <= ring; dx++) for (int dz = -ring; dz <= ring; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                int x = z.cx() + dx * step, zz = z.cz() + dz * step;
                if (!ow.hasChunkAt(new BlockPos(x, 64, zz))) continue;
                int y = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, zz);
                for (int dy : new int[]{0, -1}) {
                    BlockPos origin = new BlockPos(x, y + dy, zz);
                    if (com.aoe2mod.building.BuildingPlacement.check(ow, origin, b, sv, rot) != null) continue;
                    Economy.spend(server, owner, cost[0], cost[1], cost[2], cost[3]);
                    com.aoe2mod.building.BuildingPlacement.fillBase(ow, origin, b, sv, rot);
                    ow.setBlock(origin, com.aoe2mod.registry.ModBlocks.CONSTRUCTION_SITE.get().defaultBlockState(), 3);
                    if (ow.getBlockEntity(origin) instanceof com.aoe2mod.block.ConstructionSiteBlockEntity site) {
                        site.start(b, rot, owner, true, pl.color.ordinal());
                        site.setNeedBuilders(true);
                    }
                    return;
                }
            }
        }
        com.mojang.logging.LogUtils.getLogger().info("[aoe2] scenario: slot {} found no place for {} in area '{}'", slot, buildingId, zone);
    }
}

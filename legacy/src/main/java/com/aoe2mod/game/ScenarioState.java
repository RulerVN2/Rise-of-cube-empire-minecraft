package com.aoe2mod.game;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Scenario run state (saved with the world): fired triggers, flags, objectives, forces, AI storage, AI settings changed by triggers. */
public final class ScenarioState extends SavedData {
    private static final String NAME = "aoe2_scenario_state";

    public static final class Objective { public String text = ""; public int state; public int goal; public String flag = ""; }   // goal > 0: count progress by flag `flag`     // 0 in progress, 1 done (struck), 2 failed, 3 hidden (not shown)
    public record Delayed(long due, String trigger) {}

    public final Map<UUID, int[]> aiRes = new HashMap<>();                 // {food, wood, gold, stone}
    public final Map<String, Integer> flags = new HashMap<>();
    public final Set<String> fired = new HashSet<>();
    public final Map<String, Boolean> enabled = new HashMap<>();
    public final Map<String, Long> lastRun = new HashMap<>();
    public final Map<String, Objective> objectives = new LinkedHashMap<>();
    public final Map<String, List<UUID>> teams = new HashMap<>();
    public final int[][] jobs = new int[ScenarioData.SLOTS][];             // null = use the original settings
    public final int[] cheat = new int[ScenarioData.SLOTS];                // 0 as original, 1 on, 2 off
    public final int[] cheatRate = new int[ScenarioData.SLOTS];
    public final double[] cheatCarry = new double[ScenarioData.SLOTS];
    public final List<Delayed> delayed = new ArrayList<>();
    public boolean objInit;                                                // whether declared objectives are loaded into this match
    public int result;                                                     // 0 playing, 1 won, 2 lost
    public int difficulty = -1;                                            // -1 by the scenario file

    public static ScenarioState get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(ScenarioState::load, ScenarioState::new, NAME);
    }

    /** New match: wipe the old state (keeping the chosen difficulty). */
    public static void reset(MinecraftServer server) {
        ScenarioState s = get(server);
        int diff = s.difficulty;
        s.aiRes.clear(); s.flags.clear(); s.fired.clear(); s.enabled.clear(); s.lastRun.clear(); s.objectives.clear(); s.teams.clear(); s.delayed.clear();
        for (int i = 0; i < ScenarioData.SLOTS; i++) { s.jobs[i] = null; s.cheat[i] = 0; s.cheatRate[i] = 0; s.cheatCarry[i] = 0; }
        s.result = 0; s.objInit = false; s.difficulty = diff; ScenarioRuntime.resetObjectiveSync();
        s.setDirty();
    }

    public boolean isEnabled(ScenarioData.Trigger t) { return enabled.getOrDefault(t.id, t.enabled); }

    public int[] res(UUID id) { return aiRes.computeIfAbsent(id, k -> new int[4]); }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag res = new CompoundTag();
        for (var e : aiRes.entrySet()) res.putIntArray(e.getKey().toString(), e.getValue());
        tag.put("res", res);
        CompoundTag f = new CompoundTag(); for (var e : flags.entrySet()) f.putInt(e.getKey(), e.getValue()); tag.put("flags", f);
        tag.put("fired", strings(fired));
        CompoundTag en = new CompoundTag(); for (var e : enabled.entrySet()) en.putBoolean(e.getKey(), e.getValue()); tag.put("enabled", en);
        CompoundTag lr = new CompoundTag(); for (var e : lastRun.entrySet()) lr.putLong(e.getKey(), e.getValue()); tag.put("lastRun", lr);
        CompoundTag ob = new CompoundTag();
        for (var e : objectives.entrySet()) { CompoundTag o = new CompoundTag(); o.putString("text", e.getValue().text); o.putInt("state", e.getValue().state); o.putInt("goal", e.getValue().goal); o.putString("flag", e.getValue().flag); ob.put(e.getKey(), o); }
        tag.put("objectives", ob);
        CompoundTag tm = new CompoundTag();
        for (var e : teams.entrySet()) { ListTag l = new ListTag(); for (UUID u : e.getValue()) l.add(StringTag.valueOf(u.toString())); tm.put(e.getKey(), l); }
        tag.put("teams", tm);
        for (int i = 0; i < ScenarioData.SLOTS; i++) if (jobs[i] != null) tag.putIntArray("jobs" + i, jobs[i]);
        tag.putIntArray("cheat", cheat); tag.putIntArray("cheatRate", cheatRate);
        ListTag dl = new ListTag();
        for (Delayed d : delayed) { CompoundTag o = new CompoundTag(); o.putLong("due", d.due()); o.putString("id", d.trigger()); dl.add(o); }
        tag.put("delayed", dl);
        tag.putBoolean("objInit", objInit); tag.putInt("result", result); tag.putInt("difficulty", difficulty);
        return tag;
    }

    private static ListTag strings(Set<String> s) { ListTag l = new ListTag(); for (String x : s) l.add(StringTag.valueOf(x)); return l; }

    public static ScenarioState load(CompoundTag tag) {
        ScenarioState s = new ScenarioState();
        CompoundTag res = tag.getCompound("res");
        for (String k : res.getAllKeys()) { try { int[] a = res.getIntArray(k); if (a.length == 4) s.aiRes.put(UUID.fromString(k), a); } catch (IllegalArgumentException ignored) {} }
        CompoundTag f = tag.getCompound("flags"); for (String k : f.getAllKeys()) s.flags.put(k, f.getInt(k));
        for (Tag t : tag.getList("fired", Tag.TAG_STRING)) s.fired.add(t.getAsString());
        CompoundTag en = tag.getCompound("enabled"); for (String k : en.getAllKeys()) s.enabled.put(k, en.getBoolean(k));
        CompoundTag lr = tag.getCompound("lastRun"); for (String k : lr.getAllKeys()) s.lastRun.put(k, lr.getLong(k));
        CompoundTag ob = tag.getCompound("objectives");
        for (String k : ob.getAllKeys()) { Objective o = new Objective(); o.text = ob.getCompound(k).getString("text"); o.state = ob.getCompound(k).getInt("state"); o.goal = ob.getCompound(k).getInt("goal"); o.flag = ob.getCompound(k).getString("flag"); s.objectives.put(k, o); }
        CompoundTag tm = tag.getCompound("teams");
        for (String k : tm.getAllKeys()) {
            List<UUID> l = new ArrayList<>();
            for (Tag t : tm.getList(k, Tag.TAG_STRING)) { try { l.add(UUID.fromString(t.getAsString())); } catch (IllegalArgumentException ignored) {} }
            s.teams.put(k, l);
        }
        for (int i = 0; i < ScenarioData.SLOTS; i++) if (tag.contains("jobs" + i)) s.jobs[i] = tag.getIntArray("jobs" + i);
        int[] c = tag.getIntArray("cheat"), cr = tag.getIntArray("cheatRate");
        for (int i = 0; i < ScenarioData.SLOTS; i++) { if (i < c.length) s.cheat[i] = c[i]; if (i < cr.length) s.cheatRate[i] = cr[i]; }
        for (Tag t : tag.getList("delayed", Tag.TAG_COMPOUND)) { CompoundTag o = (CompoundTag) t; s.delayed.add(new Delayed(o.getLong("due"), o.getString("id"))); }
        s.objInit = tag.getBoolean("objInit"); s.result = tag.getInt("result");
        s.difficulty = tag.contains("difficulty") ? tag.getInt("difficulty") : -1;
        return s;
    }
}

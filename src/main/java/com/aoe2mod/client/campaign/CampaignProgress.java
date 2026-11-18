package com.aoe2mod.client.campaign;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Tiến độ chiến dịch của máy này: aoe2_campaigns/progress.json (màn đã thắng và mức khó cao nhất đã thắng). */
public final class CampaignProgress {
    private CampaignProgress() {}

    public enum State { LOCKED, AVAILABLE, COMPLETED }

    private static final Map<String, Set<String>> DONE = new HashMap<>();
    private static final Map<String, Integer> BEST = new HashMap<>();   // "camp/level" -> mức khó cao nhất đã thắng (0 dễ, 1 thường, 2 khó)
    private static boolean loaded;
    public static int lastDifficulty = 1;

    private static Path file() { return CampaignData.root().resolve("progress.json"); }

    private static synchronized void ensure() {
        if (loaded) return;
        loaded = true;
        try {
            if (!Files.isRegularFile(file())) return;
            JsonObject o = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            if (o.has("lastDifficulty")) lastDifficulty = Math.max(0, Math.min(2, o.get("lastDifficulty").getAsInt()));
            if (o.has("done")) for (var e : o.getAsJsonObject("done").entrySet()) {
                Set<String> s = new HashSet<>();
                e.getValue().getAsJsonArray().forEach(x -> s.add(x.getAsString()));
                DONE.put(e.getKey(), s);
            }
            if (o.has("best")) for (var e : o.getAsJsonObject("best").entrySet()) BEST.put(e.getKey(), e.getValue().getAsInt());
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().warn("[aoe2] không đọc được progress.json: {}", e.toString());
        }
    }

    public static synchronized void save() {
        ensure();
        try {
            JsonObject o = new JsonObject();
            o.addProperty("lastDifficulty", lastDifficulty);
            JsonObject done = new JsonObject();
            for (var e : DONE.entrySet()) { JsonArray a = new JsonArray(); e.getValue().forEach(a::add); done.add(e.getKey(), a); }
            o.add("done", done);
            JsonObject best = new JsonObject();
            for (var e : BEST.entrySet()) best.addProperty(e.getKey(), e.getValue());
            o.add("best", best);
            Files.createDirectories(file().getParent());
            Files.writeString(file(), o.toString());
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().warn("[aoe2] không lưu được progress.json: {}", e.toString());
        }
    }

    public static synchronized boolean isDone(String campaign, String level) {
        ensure();
        return DONE.getOrDefault(campaign, Set.of()).contains(level);
    }

    public static synchronized int best(String campaign, String level) {
        ensure();
        return BEST.getOrDefault(campaign + "/" + level, -1);
    }

    public static synchronized void complete(String campaign, String level, int difficulty) {
        ensure();
        DONE.computeIfAbsent(campaign, k -> new HashSet<>()).add(level);
        BEST.merge(campaign + "/" + level, difficulty, Math::max);
        save();
    }

    public static synchronized int doneCount(CampaignData c) {
        ensure();
        int n = 0;
        for (CampaignData.Level l : c.levels) if (DONE.getOrDefault(c.id, Set.of()).contains(l.id)) n++;
        return n;
    }

    public static State stateOf(CampaignData c, CampaignData.Level l) {
        if (isDone(c.id, l.id)) return State.COMPLETED;
        if (l.hasUnlock) {
            for (String need : l.unlock) if (!isDone(c.id, need)) return State.LOCKED;
            return State.AVAILABLE;
        }
        int i = c.indexOf(l);
        return i <= 0 || isDone(c.id, c.levels.get(i - 1).id) ? State.AVAILABLE : State.LOCKED;
    }

    /** Màn kế tiếp theo thứ tự trong danh sách, hoặc null nếu hết. */
    public static CampaignData.Level next(CampaignData c, CampaignData.Level l) {
        int i = c.indexOf(l);
        return i >= 0 && i + 1 < c.levels.size() ? c.levels.get(i + 1) : null;
    }
}

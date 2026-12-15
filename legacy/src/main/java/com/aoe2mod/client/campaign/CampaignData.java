package com.aoe2mod.client.campaign;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Một chiến dịch: thư mục .minecraft/aoe2_campaigns/&lt;id&gt;/ có campaign.json và các thế giới màn chơi (xuất từ Map Builder).
 * Chỉ dùng ở client (menu chính). Định dạng campaign.json xem docs/CAMPAIGN.md.
 */
public final class CampaignData {
    public static final String FILE = "campaign.json";

    public static final class Level {
        public String id = "", name = "", world = "", summary = "", briefing = "", portrait = "king", kind = "normal", preview = "";
        public final List<String> objectives = new ArrayList<>();
        public final List<String> unlock = new ArrayList<>();      // rỗng = mở sau khi thắng màn ngay trước
        public double x = 0.5D, y = 0.5D;                           // vị trí trên bản đồ (0..1)
        public boolean hasUnlock;
    }

    public String id = "", name = "", description = "", banner = "", map = "";
    public Path dir;
    public final List<Level> levels = new ArrayList<>();

    public static Path root() {
        return FMLPaths.GAMEDIR.get().resolve("aoe2_campaigns");
    }

    public Level level(String lid) {
        for (Level l : levels) if (l.id.equals(lid)) return l;
        return null;
    }

    public int indexOf(Level l) { return levels.indexOf(l); }

    /** Đọc mọi chiến dịch hợp lệ trong thư mục aoe2_campaigns (theo thứ tự tên thư mục). */
    public static List<CampaignData> loadAll() {
        List<CampaignData> out = new ArrayList<>();
        Path root = root();
        try {
            if (!Files.isDirectory(root)) Files.createDirectories(root);
            try (var st = Files.list(root)) {
                List<Path> dirs = new ArrayList<>();
                st.filter(Files::isDirectory).sorted().forEach(dirs::add);
                for (Path d : dirs) {
                    CampaignData c = load(d);
                    if (c != null) out.add(c);
                }
            }
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().warn("[aoe2] could not read the campaign folder: {}", e.toString());
        }
        return out;
    }

    static CampaignData load(Path dir) {
        Path f = dir.resolve(FILE);
        if (!Files.isRegularFile(f)) return null;
        try {
            JsonObject o = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
            CampaignData c = new CampaignData();
            c.dir = dir;
            c.id = str(o, "id", dir.getFileName().toString()).replaceAll("[^A-Za-z0-9_.-]", "_");
            c.name = str(o, "name", c.id);
            c.description = str(o, "description", "");
            c.banner = str(o, "banner", "");
            c.map = str(o, "map", "");
            if (o.has("levels") && o.get("levels").isJsonArray()) {
                int i = 0;
                for (JsonElement el : o.getAsJsonArray("levels")) {
                    i++;
                    if (!el.isJsonObject()) continue;
                    JsonObject lo = el.getAsJsonObject();
                    Level l = new Level();
                    l.id = str(lo, "id", "l" + i).replaceAll("[^A-Za-z0-9_.-]", "_");
                    l.name = str(lo, "name", l.id);
                    l.world = str(lo, "world", "levels/" + l.id);
                    l.summary = str(lo, "summary", "");
                    l.briefing = str(lo, "briefing", l.summary);
                    l.portrait = str(lo, "portrait", "king");
                    l.kind = str(lo, "kind", "normal");
                    l.preview = str(lo, "preview", "");
                    l.x = Math.max(0.0D, Math.min(1.0D, num(lo, "x", 0.15D + 0.7D * ((i - 1) % 5) / 4.0D)));
                    l.y = Math.max(0.0D, Math.min(1.0D, num(lo, "y", 0.2D + 0.6D * ((i - 1) / 5))));
                    if (lo.has("objectives") && lo.get("objectives").isJsonArray()) for (JsonElement e : lo.getAsJsonArray("objectives")) l.objectives.add(e.getAsString());
                    if (lo.has("unlock") && lo.get("unlock").isJsonArray()) { l.hasUnlock = true; for (JsonElement e : lo.getAsJsonArray("unlock")) l.unlock.add(e.getAsString()); }
                    c.levels.add(l);
                }
            }
            return c.levels.isEmpty() ? null : c;
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().warn("[aoe2] campaign.json is broken at {}: {}", dir, e.toString());
            return null;
        }
    }

    private static String str(JsonObject o, String k, String d) { return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : d; }
    private static double num(JsonObject o, String k, double d) { return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsDouble() : d; }
}

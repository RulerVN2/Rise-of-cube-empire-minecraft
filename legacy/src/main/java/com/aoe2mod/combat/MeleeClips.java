package com.aoe2mod.combat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Melee attack keyframe table (assets/aoe2/melee_poses.json, schema roce.melee.poses.v1) and sampling.
 * Uses no client classes so it can be tested server side (GameTest).
 * Pose = {rightArm x,y,z, leftArm x,y,z, body x,y, head x,y, rightLeg x, leftLeg x} (radian).
 */
public final class MeleeClips {
    private MeleeClips() {}

    public static final class Clip {
        public float[] pct; public float[][] pose; public String[] curves;
        public int ticks, hitTick; public float lunge;
    }

    public static final class Group {
        public String id, offhand; public boolean mountedDefault; public List<String> units = new ArrayList<>(); public List<Clip> clips = new ArrayList<>();
    }

    private static List<Group> groups;
    private static float[] mountScale = {0.4F, 0.5F};

    public static synchronized List<Group> groups() {
        if (groups == null) groups = load();
        return groups;
    }

    private static List<Group> load() {
        List<Group> out = new ArrayList<>();
        try (InputStream in = MeleeClips.class.getResourceAsStream("/assets/aoe2/melee_poses.json")) {
            if (in == null) return out;
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            if (root.has("mounted_override")) {
                JsonArray s = root.getAsJsonObject("mounted_override").getAsJsonArray("body_scale");
                mountScale = new float[]{s.get(0).getAsFloat(), s.get(1).getAsFloat()};
            }
            for (JsonElement ge : root.getAsJsonArray("groups")) {
                JsonObject go = ge.getAsJsonObject();
                Group g = new Group();
                g.id = go.get("id").getAsString();
                g.offhand = go.get("offhand").getAsString();
                g.mountedDefault = go.get("mounted_default").getAsBoolean();
                for (JsonElement u : go.getAsJsonArray("units")) g.units.add(u.getAsString());
                for (JsonElement ce : go.getAsJsonArray("clips")) {
                    JsonObject co = ce.getAsJsonObject();
                    Clip c = new Clip();
                    c.ticks = co.get("ticks").getAsInt();
                    c.hitTick = co.get("hit_tick").getAsInt();
                    c.lunge = co.get("lunge_blocks").getAsFloat();
                    JsonArray fr = co.getAsJsonArray("frames");
                    int n = fr.size();
                    c.pct = new float[n]; c.pose = new float[n][12];
                    for (int i = 0; i < n; i++) {
                        JsonObject f = fr.get(i).getAsJsonObject();
                        c.pct[i] = f.get("pct").getAsFloat();
                        float[] p = c.pose[i];
                        arr(f.getAsJsonArray("rightArm"), p, 0, 3);
                        arr(f.getAsJsonArray("leftArm"), p, 3, 3);
                        arr(f.getAsJsonArray("body"), p, 6, 2);
                        arr(f.getAsJsonArray("head"), p, 8, 2);
                        p[10] = f.get("rightLeg_xRot").getAsFloat();
                        p[11] = f.get("leftLeg_xRot").getAsFloat();
                    }
                    JsonArray cv = co.getAsJsonArray("curves");
                    c.curves = new String[cv.size()];
                    for (int i = 0; i < c.curves.length; i++) c.curves[i] = cv.get(i).getAsString();
                    g.clips.add(c);
                }
                out.add(g);
            }
        } catch (Exception e) {
            System.err.println("[aoe2] melee_poses.json error: " + e);
        }
        return out;
    }

    private static void arr(JsonArray a, float[] dst, int off, int n) {
        for (int i = 0; i < n; i++) dst[off + i] = a.get(i).getAsFloat();
    }

    /** The unit's group; several groups for one unit (Knight/Paladin) pick by weapon: spear → horse_lance, others → horse_sword. */
    public static Group find(String unitId, boolean spearInHand) {
        if (unitId.startsWith("elite_") && find0(unitId, spearInHand) == null) unitId = unitId.substring(6);
        return find0(unitId, spearInHand);
    }

    /** Fallback group by weapon style for units not named in the table (hirdman, ethnic variants...): sword/heavy/spear, with mounted variant. */
    public static Group byKind(String kind, boolean mounted) {
        String id = switch (kind) {
            case "sword" -> mounted ? "horse_sword" : "foot_sword";
            case "heavy" -> mounted ? "horse_sword" : "axe_mace";
            case "spear" -> mounted ? "horse_lance" : "spear";
            default -> null;
        };
        if (id == null) return null;
        for (Group g : groups()) if (g.id.equals(id)) return g;
        return null;
    }

    private static Group find0(String unitId, boolean spearInHand) {
        Group pick = null;
        for (Group g : groups()) {
            if (!g.units.contains(unitId)) continue;
            if (pick == null) pick = g;
            boolean lance = g.id.equals("horse_lance");
            if (lance == spearInHand) return g;
        }
        return pick;
    }

    private static float ease(String curve, float u) {
        return switch (curve) {
            case "easeIn" -> u * u;
            case "easeOut" -> 1.0F - (1.0F - u) * (1.0F - u);
            default -> u;
        };
    }

    /** Sample the pose at pct (0..100) of the attack. */
    public static void sample(Clip c, float pct, float[] out) {
        int n = c.pct.length;
        if (pct <= c.pct[0]) { System.arraycopy(c.pose[0], 0, out, 0, 12); return; }
        if (pct >= c.pct[n - 1]) { System.arraycopy(c.pose[n - 1], 0, out, 0, 12); return; }
        int i = 0;
        while (i < n - 2 && pct > c.pct[i + 1]) i++;
        float span = c.pct[i + 1] - c.pct[i];
        float u = span <= 0 ? 1.0F : (pct - c.pct[i]) / span;
        u = ease(i < c.curves.length ? c.curves[i] : "linear", u);
        for (int k = 0; k < 12; k++) out[k] = c.pose[i][k] + (c.pose[i + 1][k] - c.pose[i][k]) * u;
    }

    /** Mounted variant: body x ×0.40, y ×0.50 (legs follow the sitting pose handled by the renderer). */
    public static void applyMounted(float[] p) {
        p[6] *= mountScale[0];
        p[7] *= mountScale[1];
    }
}

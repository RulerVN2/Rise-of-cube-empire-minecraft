package com.aoe2mod.building;

import com.aoe2mod.Aoe2Mod;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Mẫu khối của một công trình, đọc từ data/aoe2/buildings/<id>.json (sinh bởi tools/gen_buildings.py). */
public final class BuildingTemplate {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<String, BuildingTemplate> CACHE = new java.util.HashMap<>();

    /** Bộ kiến trúc châu Á (data/aoe2/buildings/<id>_asia.json) cho các civ này; công trình không có bản riêng dùng mẫu chung. */
    private static final java.util.Set<String> ASIA_CIVS = java.util.Set.of("japanese", "chinese", "mongols");

    /** Tên bộ kiến trúc theo civ của chủ: "asia" hoặc "" (mẫu chung). Chủ không online / chưa chọn civ thì dùng mẫu chung. */
    public static String variantOf(MinecraftServer server, @javax.annotation.Nullable java.util.UUID owner) {
        if (server == null || owner == null) return "";
        return variantOfCiv(com.aoe2mod.civ.Owners.civ(server, owner));      // người chơi online hoặc người chơi máy
    }

    /** v751: như variantOf nhưng từ civ (client biết civ của mình). */
    public static String variantOfCiv(@javax.annotation.Nullable com.aoe2mod.civ.Civ civ) {
        if (civ != null && civ.id.equals("nomad")) return "nomad";          // bộ lều / trại Nomad (<id>_nomad.json); thiếu bản nào thì rơi về mẫu chung
        if (civ != null && civ.id.equals("horde")) return "horde";          // bộ công trình The Horde (<id>_horde.json); công trình mới của phe không có bản riêng thì dùng <id>.json
        if (civ != null && civ.id.equals("nether")) return "nether";        // v616: bộ công trình Nether (<id>_nether.json); thiếu bản nào thì rơi về mẫu chung
        if (civ != null && civ.id.equals("human")) return "human";          // bộ công trình Human (<id>_human.json); thiếu bản nào thì rơi về mẫu chung
        if (civ != null && civ.id.equals("chinese")) return "chinese";      // có bản riêng (castle_chinese), thiếu thì rơi về "asia" rồi mẫu chung
        return civ != null && ASIA_CIVS.contains(civ.id) ? "asia" : "";
    }

    public record Entry(int x, int y, int z, BlockState state) {}

    public final List<Entry> entries = new ArrayList<>();

    public static BuildingTemplate get(MinecraftServer server, Building building) { return get(server, building, ""); }

    /** v886: server == null (client, e.g. the placement ghost): read the same JSON straight from the mod jar's data/ folder. */
    private static Optional<java.io.InputStream> open(@javax.annotation.Nullable MinecraftServer server, ResourceLocation loc) throws IOException {
        if (server != null) {
            Optional<Resource> r = server.getResourceManager().getResource(loc);
            return r.isPresent() ? Optional.of(r.get().open()) : Optional.empty();
        }
        return Optional.ofNullable(BuildingTemplate.class.getResourceAsStream("/data/" + loc.getNamespace() + "/" + loc.getPath()));
    }

    /** v886: client-side template (placement ghost, like RoN's blocksToDraw). */
    public static BuildingTemplate getClient(Building building, String variant) { return get(null, building, variant); }

    public static synchronized BuildingTemplate get(@javax.annotation.Nullable MinecraftServer server, Building building, String variant) {
        String key = building.id + "|" + variant;
        BuildingTemplate cached = CACHE.get(key);
        if (cached != null) return cached;
        BuildingTemplate t = new BuildingTemplate();
        ResourceLocation loc = new ResourceLocation(Aoe2Mod.MODID, "buildings/" + building.id + (variant.isEmpty() ? "" : "_" + variant) + ".json");
        Optional<java.io.InputStream> res;
        try { res = open(server, loc); } catch (IOException e) { res = Optional.empty(); }
        if (res.isEmpty() && !variant.isEmpty()) {                       // không có bản riêng cho bộ kiến trúc này: dùng mẫu chung
            BuildingTemplate base = get(server, building, variant.equals("chinese") ? "asia" : "");
            CACHE.put(key, base);
            return base;
        }
        if (res.isEmpty()) {
            LOGGER.error("[aoe2] Missing building template {}", loc);
            return t;                       // rỗng: công trình chỉ có lõi
        }
        try (Reader reader = new InputStreamReader(res.get())) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            int ox = 0, oz = 0;                        // v750: mẫu nhỏ hơn khung (khung được nới cho bộ công trình mới) thì canh để ô lõi trùng ô lõi của khung
            if (root.has("size")) {
                JsonArray sz = root.getAsJsonArray("size");
                ox = Math.max(0, building.w(variant) / 2 - sz.get(0).getAsInt() / 2);
                oz = Math.max(0, building.d(variant) / 2 - sz.get(2).getAsInt() / 2);
            }
            JsonArray palette = root.getAsJsonArray("palette");
            BlockState[] states = new BlockState[palette.size()];
            for (int i = 0; i < states.length; i++) {
                String s = palette.get(i).getAsString();
                try {
                    states[i] = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), s, false).blockState();
                } catch (CommandSyntaxException e) {
                    LOGGER.error("[aoe2] Bad block state '{}' in {}: {}", s, loc, e.getMessage());
                }
            }
            java.util.Set<Integer> gx = new java.util.HashSet<>(), gz = new java.util.HashSet<>();   // v663: kính tím -> cổng sáng; trục theo hình dạng mặt kính
            for (var el : root.getAsJsonArray("blocks")) {
                JsonArray a = el.getAsJsonArray();
                BlockState gs = states[a.get(3).getAsInt()];
                if (gs != null && gs.is(net.minecraft.world.level.block.Blocks.PURPLE_STAINED_GLASS)) { gx.add(a.get(0).getAsInt()); gz.add(a.get(2).getAsInt()); }
            }
            BlockState gate = com.aoe2mod.registry.ModBlocks.NETHER_GATE.get().defaultBlockState().setValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS,
                    gx.size() >= gz.size() ? net.minecraft.core.Direction.Axis.X : net.minecraft.core.Direction.Axis.Z);
            for (var el : root.getAsJsonArray("blocks")) {
                JsonArray a = el.getAsJsonArray();
                BlockState st = states[a.get(3).getAsInt()];
                if (st != null && st.is(net.minecraft.world.level.block.Blocks.PURPLE_STAINED_GLASS) && building != Building.FORTRESS) st = gate;
                if (st != null) t.entries.add(new Entry(a.get(0).getAsInt() + ox, a.get(1).getAsInt(), a.get(2).getAsInt() + oz, st));
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.error("[aoe2] Failed to read building template {}", loc, e);
        }
        CACHE.put(key, t);
        return t;
    }
}

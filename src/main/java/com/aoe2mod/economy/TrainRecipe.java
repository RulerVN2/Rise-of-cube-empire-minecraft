package com.aoe2mod.economy;

import java.util.List;

/** Một món huấn luyện: giá (food, wood, gold, stone) và thời gian (tick). Giá/thời gian lấy theo AoE2 (đời cơ bản; minAge: 0 Dark ... 3 Imperial, nâng cấp lính đổi đơn vị ra ở Techs). */
public record TrainRecipe(String id, int food, int wood, int gold, int stone, int ticks, int minAge) {
    /** v538: không còn lương thực (cả 3 phe chỉ dùng gỗ + vàng): phần giá food cũ cộng vào gỗ. */
    public TrainRecipe {
        wood += food + stone;   // v548: không còn đá
        food = 0;
        stone = 0;
        minAge = 0;             // v791: đã bỏ hệ Age: mọi món luyện được ngay (chỉ còn đòi công trình / nghiên cứu)
    }

    /** v540: giá / thời gian / đời lấy từ bảng cân bằng (unit/Balance). */
    private static TrainRecipe b(String id) {
        var s = com.aoe2mod.unit.Balance.of(id);
        return new TrainRecipe(id, 0, s.wood(), s.gold(), 0, s.ticks(), s.age());
    }

    public static final List<TrainRecipe> TOWN_CENTER = List.of(
            new TrainRecipe("villager", 0, 0, 50, 0, 400, 0), b("piglin_grunt"), b("strider"), b("baby_hoglin"));   // v621: Nether: Central Portal huấn luyện Laborer + Grunt (như RoN)                      // giá theo phe ở MilTech (Peasant 75 / Slave 60 / Zombie Worker 50)
    public static final List<TrainRecipe> BARRACKS = List.of(
            b("wolf"), b("swordman"), b("ashigaru"), b("rocket_soldier"), b("field_medic"),  // Human
            b("axeman"), b("raider"), b("pillager"),            // Nomad (v789: Evoker ở Shaman Hut)
            b("zombie"), b("husk"), b("skeleton_archer"), b("stray"), b("stray_goat"), b("zoglin"));                                      // The Horde
    /** v621: như RoN, Military Portal huấn luyện hầu hết quân Nether. */
    public static final List<TrainRecipe> PORTAL_MILITARY = List.of(b("piglin_headhunter"), b("piglin_marksman"), b("piglin_brute"), b("hoglin"),
            b("marauder"), b("wither_skeleton"), b("blaze"), b("ghast"), b("magma_cube"));
    /** v818/v820: Keep-type building: the Horde Stronghold trains Bonecrack Crawler + Flittermass Swarm, the Villager Castle trains the Boomhand Gunner (Civ lists filter per faction); Illager Great Outpost trains nothing. */
    public static final List<TrainRecipe> STRONGHOLD = List.of(b("bonecrack_crawler"), b("flittermass_swarm"), b("boomhand_gunner"), b("battering_ram"));   // v891: + Illager Great Outpost trains the Ravager Ram (RoN Castle trains the Ravager)
    /** v826: Fortress huấn luyện Gilded Tusker (Ballista của Nether); Military Portal giữ đúng bộ quân của RoN (+ Marksman của mod). */
    public static final List<TrainRecipe> FORTRESS = List.of(b("gilded_tusker"), b("lava_tank"));
    /** v815: RoN Witherborn (hero) at the Wither Shrine. */
    public static final List<TrainRecipe> WITHER_SHRINE = List.of(b("witherborn"));
    public static final List<TrainRecipe> CRYPT = List.of(b("zombie_brute"), b("phantom"));
    public static final List<TrainRecipe> WITCH_HUT = List.of(b("witch"));
    public static final List<TrainRecipe> SWAMP_NEST = List.of(b("slime"), b("spider"), b("cave_spider"));      // v770: Creeper chuyển sang Siege Workshop (Dungeon) của Horde, cùng Corpse Wagon
    public static final List<TrainRecipe> STABLE = List.of(b("knight"), b("mounted_crossbowman"), b("llama"), b("camel_rider"));
    public static final List<TrainRecipe> MARKET = List.of(
            new TrainRecipe("trade_cart", 0, 100, 50, 0, 500, 1));
    /** v789: Illager: Shaman Hut (University) huấn luyện Evoker (trước ở War Camp). RoN Evoker chưa có trong mod, Evoker là bản thay thế. */
    public static final List<TrainRecipe> UNIVERSITY = List.of(b("evoker"), b("windcaller"), b("wizard"));
    /** v817 (như RoN): Iron Golem không luyện ở Blacksmith nữa mà xây như công trình nhỏ (Building.IRON_GOLEM_BUILDING); Blacksmith chỉ nghiên cứu. */
    public static final List<TrainRecipe> BLACKSMITH = List.of();
    public static final List<TrainRecipe> SIEGE_WORKSHOP = List.of(b("battering_ram"), b("mangonel"), b("bombard_cannon"), b("corpse_wagon"), b("creeper"), b("gyrodyne"), b("airship"));

    /** Danh sách món của loại công trình (rỗng nếu không huấn luyện được). */
    public static List<TrainRecipe> forKind(AreaKind kind) {
        return switch (kind) {
            case TOWN_CENTER -> TOWN_CENTER;
            case BARRACKS -> BARRACKS;
            case STABLE -> STABLE;
            case PORTAL_MILITARY -> PORTAL_MILITARY;
            case CRYPT -> CRYPT;
            case WITCH_HUT -> WITCH_HUT;
            case SWAMP_NEST -> SWAMP_NEST;
            case MARKET -> MARKET;
            case SIEGE_WORKSHOP -> SIEGE_WORKSHOP;
            case BLACKSMITH -> BLACKSMITH;
            case UNIVERSITY -> UNIVERSITY;
            case WITHER_SHRINE -> WITHER_SHRINE;
            case FORTRESS -> FORTRESS;
            case KEEP -> STRONGHOLD;
            default -> List.of();
        };
    }

    public static boolean trains(AreaKind kind) { return !forKind(kind).isEmpty(); }

    /** Món này ở toà này cần công nghệ chưa nghiên cứu (Huskarl ở Barracks cần Anarchy)? true = đang bị khoá, ẩn / từ chối. */
    public static boolean needsTech(AreaKind kind, String id, java.util.Set<String> techs) {
        if (kind == AreaKind.SWAMP_NEST && id.equals("spider_jockey")) return !techs.contains("spider_jockeys");     // RoN: Spider Jockeys phải nghiên cứu
        if (kind == AreaKind.PORTAL_MILITARY) {                                           // v622: RoN: mỗi công trình nghiên cứu mở một đơn vị
            if (id.equals("hoglin_rider")) return !techs.contains("hoglin_cavalry");
            if (id.equals("ghast")) return !techs.contains("ghast_summoning");
            if (id.equals("wither_skeleton")) return !techs.contains("wither_rites");
        }
        if (kind == AreaKind.BARRACKS && id.equals("husk")) return !techs.contains("husks");          // v790 (như RoN, Horde): Husk và Stray chỉ luyện được sau khi nghiên cứu ở Ritual Circle
        if (kind == AreaKind.BARRACKS && (id.equals("stray") || id.equals("stray_goat"))) return !techs.contains("strays");
        return kind == AreaKind.BARRACKS && id.equals("huskarl") && !techs.contains("anarchy");
    }

    /** v433: số đơn vị tối đa cùng lúc (sống + đang xếp hàng ở toà này) của một món; 0 = không giới hạn. Scara (Franks): 6. */
    public static int maxAlive(String id) { return id.equals("scara") ? 6 : id.equals("witherborn") ? 1 : id.equals("bonecrack_crawler") ? 4 : id.equals("flittermass_swarm") ? 2 : id.equals("boomhand_gunner") ? 3 : 0; }

    /** Món chỉ dành cho một civ ở loại công trình này (Byzantines: Monastery huấn luyện Spearman). */
    public static boolean civBlocked(AreaKind kind, String id, String civId) {
        if (kind == AreaKind.KEEP && id.equals("battering_ram")) return !"nomad".equals(civId);       // v891: Keep-type buildings share one list; the Ram is the Illager Great Outpost's unit only
        return false;
    }

    /** Có bảng điều khiển (huấn luyện hoặc nghiên cứu): Town Center, Barracks, Archery Range, Stable, Blacksmith. */
    public static boolean usable(AreaKind kind) { return trains(kind) || !com.aoe2mod.tech.Techs.forBuilding(kind).isEmpty() || kind == AreaKind.PORTAL_BASIC; }   // v665: Portal trơn chọn được (nút biến đổi)

    /** Tìm món theo id trong mọi công trình (dùng khi hoàn tiền / sinh đơn vị). */
    public static TrainRecipe byId(String id) {
        for (AreaKind k : AreaKind.values()) {
            for (TrainRecipe r : forKind(k)) if (r.id().equals(id)) return r;
        }
        return null;
    }

    /** Tìm món theo id nhưng chỉ trong danh sách của đúng loại công trình. */
    public static TrainRecipe byId(AreaKind kind, String id) {
        for (TrainRecipe r : forKind(kind)) if (r.id().equals(id)) return r;
        return null;
    }
}

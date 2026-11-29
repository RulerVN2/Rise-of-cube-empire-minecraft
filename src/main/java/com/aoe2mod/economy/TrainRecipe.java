package com.aoe2mod.economy;

import java.util.List;

/** Một món huấn luyện: giá (food, wood, gold, stone) và thời gian (tick). Giá/thời gian lấy theo AoE2 (đời cơ bản; minAge: 0 Dark ... 3 Imperial, nâng cấp lính đổi đơn vị ra ở Techs). */
public record TrainRecipe(String id, int food, int wood, int gold, int stone, int ticks, int minAge) {
    public static final List<TrainRecipe> TOWN_CENTER = List.of(
            new TrainRecipe("villager", 50, 0, 0, 0, 500, 0));
    public static final List<TrainRecipe> BARRACKS = List.of(
            new TrainRecipe("militia", 50, 0, 20, 0, 420, 0),
            new TrainRecipe("raider", 50, 0, 20, 0, 420, 0),            // v421 Vikings: thay Militia-line         // bản 2025: bỏ Supplies, dòng Militia còn 50F 20G
            new TrainRecipe("spearman", 35, 25, 0, 0, 440, 1),
            new TrainRecipe("huskarl", 75, 0, 35, 0, 260, 2),             // Goths: chỉ train được ở Barracks SAU KHI nghiên cứu Anarchy (xem needsTech)
            new TrainRecipe("taiko_drummer", 35, 0, 60, 0, 500, 3),       // Japanese (mod-only, giá tự đặt, CHƯA cân bằng): Imperial Age, chủ yếu tốn vàng
            new TrainRecipe("ninja", 45, 0, 25, 0, 140, 2),               // Japanese (mod-only, giá tự đặt, CHƯA cân bằng): 45F 25G, 7s
            new TrainRecipe("fire_lancer", 0, 45, 45, 0, 700, 2),         // Chinese (data.json: 45W 45G, 35s)
            new TrainRecipe("oriflamme_bearer", 60, 0, 50, 0, 500, 2),
            new TrainRecipe("watchman", 50, 0, 40, 0, 400, 2),            // v426 Britons: 50F 40G (giá tự đặt, CHƯA cân bằng)
            new TrainRecipe("varangian_guard", 65, 0, 45, 0, 360, 2),     // Byzantines (DLC The Viking Sagas): 65F 45G, v287: huấn luyện ở Barracks (không phải Castle)
            new TrainRecipe("carnyx_player", 50, 0, 40, 0, 460, 2),
            // v513: Human / Nomad không có Archery Range; đơn vị tạm huấn luyện ở Barracks (đổi id/tên ở bước cuối)
            new TrainRecipe("ashigaru", 40, 0, 40, 0, 540, 1),            // Human: Musketeer (tạm)
            new TrainRecipe("hand_cannoneer", 45, 0, 50, 0, 600, 2),      // Human: Rocket Soldier (tạm)
            new TrainRecipe("monk", 0, 0, 100, 0, 1020, 2),               // Human: Field Medic, Nomad: Summoner (tạm)
            new TrainRecipe("crossbowman", 0, 40, 45, 0, 600, 1));        // Nomad: Crossbowman (tạm)      // Celts (mod-only, giá tự đặt, CHƯA cân bằng): Castle Age   // Franks (mod-only, giá tự đặt, CHƯA cân bằng): Castle Age
    public static final List<TrainRecipe> ARCHERY_RANGE = List.of(
            new TrainRecipe("archer", 0, 25, 45, 0, 700, 1),
            new TrainRecipe("norse_bowman", 0, 25, 45, 0, 700, 1),      // v421 Vikings: thay Archer-line
            new TrainRecipe("skirmisher", 25, 35, 0, 0, 440, 1),
            new TrainRecipe("cavalry_archer", 0, 40, 60, 0, 680, 2),
            new TrainRecipe("mounted_crossbowman", 0, 40, 65, 0, 800, 2),   // Update 185872: thay Cavalry Archer cho Britons, Franks (40W 65G 40s)
            new TrainRecipe("smoke_bomber", 0, 40, 45, 0, 560, 3),        // Mongols (mod-only, giá tự đặt): Imperial Age
            new TrainRecipe("huo_hu_gunner", 45, 0, 55, 0, 600, 3));      // Chinese (mod tự đặt giá, CHƯA cân bằng)
    public static final List<TrainRecipe> STABLE = List.of(
            new TrainRecipe("scout_cavalry", 80, 0, 0, 0, 600, 1),
            new TrainRecipe("knight", 60, 0, 75, 0, 600, 2),
            new TrainRecipe("camel_rider", 55, 0, 60, 0, 440, 2),
            new TrainRecipe("steppe_lancer", 70, 0, 40, 0, 480, 2),    // Mongols
            new TrainRecipe("mounted_crossbowman", 0, 40, 65, 0, 800, 2),   // v513 Nomad: kỵ nỏ huấn luyện ở Stable (Beast Pen)
            new TrainRecipe("scara", 140, 0, 110, 0, 1000, 3));         // v433 Franks: Imperial, đứng riêng, tối đa 6 (maxAlive), aura +1 tấn công cho Knight-line; ĐẮT (giá tự đặt, CHƯA cân bằng) (AoE2 DE: 70F 40G 24s, CHƯA kiểm chứng)
    public static final List<TrainRecipe> MARKET = List.of(
            new TrainRecipe("trade_cart", 0, 100, 50, 0, 500, 1));
    /** Xenon Hospital (Byzantines, mod-only): chỉ huấn luyện Skirmisher (giá/thời gian như Archery Range). */
    public static final List<TrainRecipe> XENON_HOSPITAL = List.of(
            new TrainRecipe("skirmisher", 25, 35, 0, 0, 440, 2));
    public static final List<TrainRecipe> MONASTERY = List.of(
            new TrainRecipe("monk", 0, 0, 100, 0, 1020, 2),
            new TrainRecipe("spearman", 35, 25, 0, 0, 440, 2));        // Byzantines (mod-only): Monastery cũng huấn luyện dòng Spearman (tự lên Pikeman / Halberdier theo công nghệ)
    /** Siege Workshop (data.json): Battering Ram 160W 75G 36s, Mangonel 160W 135G 46s, Scorpion 75W 75G 30s (Castle Age); Bombard Cannon 225W 225G 56s (Imperial Age). */
    public static final List<TrainRecipe> SIEGE_WORKSHOP = List.of(
            new TrainRecipe("battering_ram", 0, 160, 75, 0, 720, 2),
            new TrainRecipe("fork_cart", 0, 120, 60, 0, 640, 2),         // Chinese (mod tự đặt giá, CHƯA cân bằng)
            new TrainRecipe("mangonel", 0, 160, 135, 0, 920, 2),
            new TrainRecipe("scorpion", 0, 75, 75, 0, 600, 2),
            new TrainRecipe("rocket_cart", 0, 135, 155, 0, 800, 2),      // Chinese (data.json: 135W 155G, 40s)
            new TrainRecipe("war_engineer", 60, 40, 0, 0, 500, 2),    // Chinese (mod tự đặt giá, CHƯA cân bằng)
            new TrainRecipe("wagon_laager", 0, 120, 30, 0, 600, 2),   // Goths (mod tự đặt giá, CHƯA cân bằng)
            new TrainRecipe("oil_smithy", 0, 100, 75, 0, 700, 2),   // Britons (mod tự đặt giá, CHƯA cân bằng)
            new TrainRecipe("bombard_cannon", 0, 225, 225, 0, 1120, 3));

    /**
     * Castle (data.json): Trebuchet 200W 200G 50s; Longbowman 35W 40G 18s; Mangudai 55W 65G 26s; Throwing Axeman 55F 25G 13s; Woad Raider 70F 25G 10s; Chu Ko Nu 40W 35G 16s; Cataphract 70F 75G 20s (Castle Age).
     * Đơn vị unique chỉ hiện với civ sở hữu (các civ khác có id trong `lacks`, xem aoe2_civs.py).
     */
    public static final List<TrainRecipe> CASTLE = List.of(
            new TrainRecipe("berserk", 65, 0, 25, 0, 280, 2),             // v421 Vikings (AoE2: 65F 25G, 14s)
            new TrainRecipe("trebuchet", 0, 200, 200, 0, 1000, 2),
            new TrainRecipe("longbowman", 0, 35, 40, 0, 360, 2),
            new TrainRecipe("mangudai", 0, 55, 65, 0, 520, 2),
            new TrainRecipe("throwing_axeman", 55, 0, 25, 0, 260, 2),
            new TrainRecipe("huskarl", 75, 0, 35, 0, 260, 2),             // Goths (data.json: 75F 35G, 13s)
            new TrainRecipe("samurai", 60, 0, 30, 0, 180, 2),            // Japanese (AoE2: 60F 30G, 9s)
            new TrainRecipe("chu_ko_nu", 0, 40, 35, 0, 320, 2),          // Chinese (data.json: 40W 35G, 16s)
            new TrainRecipe("woad_raider", 70, 0, 25, 0, 200, 2),        // Celts (data.json: 70F 25G, 10s)
            new TrainRecipe("cataphract", 70, 0, 75, 0, 400, 2));

    /** Dock (v414; giá theo AoE2 DE, Hulk tự đặt, CHƯA cân bằng): ba dòng tàu chiến của tam giác khắc chế mới. Lên War Galley / Fire Ship / War Hulk ... qua Medium / Heavy Warships. */
    public static final List<TrainRecipe> DOCK = List.of(
            new TrainRecipe("fishing_ship", 0, 75, 0, 0, 800, 0),            // v415: tàu cá từ Dark Age (AoE2: 75 gỗ)
            new TrainRecipe("galley", 0, 90, 30, 0, 1100, 1),
            new TrainRecipe("fire_galley", 0, 75, 45, 0, 1200, 1),
            new TrainRecipe("hulk", 0, 85, 40, 0, 1100, 1),
            new TrainRecipe("longship", 0, 100, 50, 0, 500, 2),             // v419: Bắc Âu (Vikings, Danes, Saxons, Varangians); các civ khác có id trong `lacks`
            new TrainRecipe("transport_ship", 0, 125, 0, 0, 1000, 1),         // v417: chở 20 người (AoE2: 125 gỗ)
            new TrainRecipe("catapult_galleon", 0, 150, 125, 0, 1400, 3),      // v417: tàu công thành Imperial, CHƯA cân bằng
            new TrainRecipe("camara", 0, 70, 25, 0, 1000, 1),                 // v433 Goths: tàu cướp biển nhỏ, nhanh (giá tự đặt, CHƯA cân bằng)
            new TrainRecipe("dromon", 0, 160, 110, 0, 1300, 3),                // v427 Byzantines, Goths: Imperial, không cần Chemistry (CHƯA cân bằng)
            new TrainRecipe("lou_chuan", 0, 220, 200, 0, 1800, 3),             // v427 Chinese: cần Chemistry như Cannon Galleon (CHƯA cân bằng)
            new TrainRecipe("cannon_galleon", 0, 200, 150, 0, 1500, 3));       // v417: cần Chemistry (thuốc súng)

    /** Danh sách món của loại công trình (rỗng nếu không huấn luyện được). */
    public static List<TrainRecipe> forKind(AreaKind kind) {
        return switch (kind) {
            case TOWN_CENTER -> TOWN_CENTER;
            case BARRACKS -> BARRACKS;
            case ARCHERY_RANGE -> ARCHERY_RANGE;
            case STABLE -> STABLE;
            case MARKET -> MARKET;
            case MONASTERY -> MONASTERY;
            case XENON_HOSPITAL -> XENON_HOSPITAL;
            case SIEGE_WORKSHOP -> SIEGE_WORKSHOP;
            case CASTLE -> CASTLE;
            case DOCK -> DOCK;
            default -> List.of();
        };
    }

    public static boolean trains(AreaKind kind) { return !forKind(kind).isEmpty(); }

    /** Món này ở toà này cần công nghệ chưa nghiên cứu (Huskarl ở Barracks cần Anarchy)? true = đang bị khoá, ẩn / từ chối. */
    public static boolean needsTech(AreaKind kind, String id, java.util.Set<String> techs) {
        if (kind == AreaKind.DOCK && (id.equals("cannon_galleon") || id.equals("lou_chuan"))) return !techs.contains("chemistry");      // v417: Cannon Galleon cần Chemistry
        return kind == AreaKind.BARRACKS && id.equals("huskarl") && !techs.contains("anarchy");
    }

    /** v433: số đơn vị tối đa cùng lúc (sống + đang xếp hàng ở toà này) của một món; 0 = không giới hạn. Scara (Franks): 6. */
    public static int maxAlive(String id) { return id.equals("scara") ? 6 : 0; }

    /** Món chỉ dành cho một civ ở loại công trình này (Byzantines: Monastery huấn luyện Spearman). */
    public static boolean civBlocked(AreaKind kind, String id, String civId) {
        return kind == AreaKind.MONASTERY && id.equals("spearman") && !"byzantines".equals(civId);
    }

    /** Có bảng điều khiển (huấn luyện hoặc nghiên cứu): Town Center, Barracks, Archery Range, Stable, Blacksmith. */
    public static boolean usable(AreaKind kind) { return trains(kind) || !com.aoe2mod.tech.Techs.forBuilding(kind).isEmpty(); }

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

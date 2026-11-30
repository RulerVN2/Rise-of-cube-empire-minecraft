package com.aoe2mod.economy;

import java.util.List;

/** Một món huấn luyện: giá (food, wood, gold, stone) và thời gian (tick). Giá/thời gian lấy theo AoE2 (đời cơ bản; minAge: 0 Dark ... 3 Imperial, nâng cấp lính đổi đơn vị ra ở Techs). */
public record TrainRecipe(String id, int food, int wood, int gold, int stone, int ticks, int minAge) {
    /** v538: không còn lương thực (cả 3 phe chỉ dùng gỗ + vàng): phần giá food cũ cộng vào gỗ. */
    public TrainRecipe {
        wood += food;
        food = 0;
    }

    public static final List<TrainRecipe> TOWN_CENTER = List.of(
            new TrainRecipe("villager", 50, 0, 0, 0, 500, 0));
    public static final List<TrainRecipe> BARRACKS = List.of(
            new TrainRecipe("militia", 50, 0, 20, 0, 420, 0),
            new TrainRecipe("raider", 50, 0, 20, 0, 420, 0),
            new TrainRecipe("ashigaru", 40, 0, 40, 0, 540, 1),
            new TrainRecipe("hand_cannoneer", 45, 0, 50, 0, 600, 2),
            new TrainRecipe("monk", 0, 0, 100, 0, 1020, 2),
            new TrainRecipe("crossbowman", 0, 40, 45, 0, 600, 1),
            new TrainRecipe("swordman", 0, 50, 20, 0, 420, 0),              // Human: 1 loại kiếm sĩ duy nhất (gỗ + vàng)
            new TrainRecipe("axeman", 0, 45, 20, 0, 420, 0),                // Nomad
            new TrainRecipe("field_medic", 0, 0, 100, 0, 1020, 2),
            new TrainRecipe("summoner", 0, 0, 100, 0, 1020, 2),
            new TrainRecipe("husk", 0, 50, 15, 0, 420, 0),                  // The Horde (gỗ + vàng, không thức ăn); giá tự đặt, CHƯA cân bằng
            new TrainRecipe("skeleton_archer", 0, 40, 30, 0, 500, 0));        // Nomad: Crossbowman (tạm)      // Celts (mod-only, giá tự đặt, CHƯA cân bằng): Castle Age   // Franks (mod-only, giá tự đặt, CHƯA cân bằng): Castle Age
    public static final List<TrainRecipe> CRYPT = List.of(
            new TrainRecipe("zombie_brute", 0, 80, 60, 0, 700, 1));
    public static final List<TrainRecipe> STABLE = List.of(
            new TrainRecipe("knight", 60, 0, 75, 0, 600, 2),
            new TrainRecipe("mounted_crossbowman", 0, 40, 65, 0, 800, 2));         // v433 Franks: Imperial, đứng riêng, tối đa 6 (maxAlive), aura +1 tấn công cho Knight-line; ĐẮT (giá tự đặt, CHƯA cân bằng) (AoE2 DE: 70F 40G 24s, CHƯA kiểm chứng)
    public static final List<TrainRecipe> MARKET = List.of(
            new TrainRecipe("trade_cart", 0, 100, 50, 0, 500, 1));
    /** Siege Workshop (data.json): Battering Ram 160W 75G 36s, Mangonel 160W 135G 46s, Scorpion 75W 75G 30s (Castle Age); Bombard Cannon 225W 225G 56s (Imperial Age). */
    public static final List<TrainRecipe> SIEGE_WORKSHOP = List.of(
            new TrainRecipe("battering_ram", 0, 160, 75, 0, 720, 2),
            new TrainRecipe("mangonel", 0, 160, 135, 0, 920, 2),
            new TrainRecipe("bombard_cannon", 0, 225, 225, 0, 1120, 3),
            new TrainRecipe("iron_golem", 0, 180, 120, 0, 1000, 2));       // Human (giá tự đặt, CHƯA cân bằng)

    /** Danh sách món của loại công trình (rỗng nếu không huấn luyện được). */
    public static List<TrainRecipe> forKind(AreaKind kind) {
        return switch (kind) {
            case TOWN_CENTER -> TOWN_CENTER;
            case BARRACKS -> BARRACKS;
            case STABLE -> STABLE;
            case CRYPT -> CRYPT;
            case MARKET -> MARKET;
            case SIEGE_WORKSHOP -> SIEGE_WORKSHOP;
            default -> List.of();
        };
    }

    public static boolean trains(AreaKind kind) { return !forKind(kind).isEmpty(); }

    /** Món này ở toà này cần công nghệ chưa nghiên cứu (Huskarl ở Barracks cần Anarchy)? true = đang bị khoá, ẩn / từ chối. */
    public static boolean needsTech(AreaKind kind, String id, java.util.Set<String> techs) {
        return kind == AreaKind.BARRACKS && id.equals("huskarl") && !techs.contains("anarchy");
    }

    /** v433: số đơn vị tối đa cùng lúc (sống + đang xếp hàng ở toà này) của một món; 0 = không giới hạn. Scara (Franks): 6. */
    public static int maxAlive(String id) { return id.equals("scara") ? 6 : 0; }

    /** Món chỉ dành cho một civ ở loại công trình này (Byzantines: Monastery huấn luyện Spearman). */
    public static boolean civBlocked(AreaKind kind, String id, String civId) {
        return false;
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

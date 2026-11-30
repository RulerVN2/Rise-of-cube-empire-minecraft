package com.aoe2mod.economy;

import java.util.List;

/** Một món huấn luyện: giá (food, wood, gold, stone) và thời gian (tick). Giá/thời gian lấy theo AoE2 (đời cơ bản; minAge: 0 Dark ... 3 Imperial, nâng cấp lính đổi đơn vị ra ở Techs). */
public record TrainRecipe(String id, int food, int wood, int gold, int stone, int ticks, int minAge) {
    /** v538: không còn lương thực (cả 3 phe chỉ dùng gỗ + vàng): phần giá food cũ cộng vào gỗ. */
    public TrainRecipe {
        wood += food;
        food = 0;
    }

    // v539: giá theo bảng Warcraft 3 (vàng là chính, gỗ ít); "Food" của Warcraft 3 = chỗ ở (dân số) xem UnitPop.
    // Human ~ Liên Minh, Nomad tham chiếu Night Elf theo vai trò, The Horde rẻ hơn một chút (thắng nhờ số đông). Số CHƯA cân bằng qua chơi thật.
    public static final List<TrainRecipe> TOWN_CENTER = List.of(
            new TrainRecipe("villager", 0, 0, 75, 0, 500, 0));                      // Peasant 75g
    public static final List<TrainRecipe> BARRACKS = List.of(
            new TrainRecipe("militia", 0, 0, 135, 0, 420, 0),                     // id cũ, không phe nào dùng
            new TrainRecipe("raider", 0, 20, 145, 0, 480, 0),                     // Nomad Raider (lính đột kích cầm đuốc)
            new TrainRecipe("ashigaru", 0, 30, 205, 0, 540, 1),                   // Human Musketeer ~ Rifleman 205g 30w
            new TrainRecipe("hand_cannoneer", 0, 70, 180, 0, 600, 2),             // Human Rocket Soldier ~ Mortar Team 180g 70w
            new TrainRecipe("monk", 0, 10, 135, 0, 800, 2),                       // id cũ
            new TrainRecipe("crossbowman", 0, 10, 130, 0, 500, 1),                // Nomad ~ Archer 130g 10w
            new TrainRecipe("swordman", 0, 0, 135, 0, 420, 0),                    // Human ~ Footman 135g
            new TrainRecipe("axeman", 0, 0, 135, 0, 420, 0),                      // Nomad ~ Footman 135g
            new TrainRecipe("field_medic", 0, 10, 135, 0, 800, 2),                // Human ~ Priest 135g 10w
            new TrainRecipe("summoner", 0, 20, 135, 0, 800, 2),                   // Nomad ~ Druid of the Talon 135g 20w
            new TrainRecipe("husk", 0, 0, 115, 0, 400, 0),                        // The Horde: rẻ hơn Footman
            new TrainRecipe("skeleton_archer", 0, 10, 115, 0, 460, 0));           // The Horde: rẻ hơn Archer
    public static final List<TrainRecipe> CRYPT = List.of(
            new TrainRecipe("zombie_brute", 0, 50, 230, 0, 700, 1));              // The Horde: lính nặng ~ Knight nhưng chậm
    public static final List<TrainRecipe> STABLE = List.of(
            new TrainRecipe("knight", 0, 60, 245, 0, 600, 2),                     // Human Cavalry ~ Knight 245g 60w
            new TrainRecipe("mounted_crossbowman", 0, 60, 145, 0, 640, 1));       // Nomad ~ Dryad 145g 60w (kỵ xạ nhanh)
    public static final List<TrainRecipe> MARKET = List.of(
            new TrainRecipe("trade_cart", 0, 100, 50, 0, 500, 1));
    public static final List<TrainRecipe> SIEGE_WORKSHOP = List.of(
            new TrainRecipe("battering_ram", 0, 80, 255, 0, 720, 2),              // Nomad Rhino Ram ~ Druid of the Claw 255g 80w
            new TrainRecipe("mangonel", 0, 70, 200, 0, 860, 2),                   // Nomad Mounted Catapult
            new TrainRecipe("bombard_cannon", 0, 60, 195, 0, 900, 2),             // Human Cannon ~ Siege Engine 195g 60w (trước đây minAge 3 nên không bao giờ luyện được)
            new TrainRecipe("iron_golem", 0, 70, 280, 0, 1000, 2));               // Human unique ~ Gryphon Rider 280g 70w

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

package com.aoe2mod.economy;

/** Các khối đánh dấu của kinh tế: 4 loại Work Area (khoanh vùng làm việc) và điểm nộp tài nguyên. */
public enum AreaKind {
    LUMBER("lumber_area", "Lumber Area"),
    FARM("farm_area", "Farm Area"),
    GOLD("gold_area", "Gold Mining Area"),
    STONE("stone_area", "Stone Quarry Area"),
    HUNT("hunt_area", "Hunting Area"),
    FISH("fish_area", "Fishing Area"),
    DROP_OFF("drop_off", "Drop-off Post"),
    // lõi của công trình thật (do Construction Site tạo ra, không có item)
    LUMBER_CAMP("lumber_camp_core", "Lumber Camp Stockpile", false),
    MINING_CAMP("mining_camp_core", "Mining Camp Stockpile", false),
    MILL("mill_core", "Mill Stockpile", false),
    TOWN_CENTER("town_center_core", "Town Center Stockpile", false),
    // công trình huấn luyện quân: lõi là "bục huấn luyện" (chuột phải để mở bảng huấn luyện)
    BARRACKS("barracks_core", "Barracks Training Post", false),
    STABLE("stable_core", "Stable Training Post", false),
    // nhà dân: cho thêm chỗ ở (population)
    HOUSE("house_core", "House Hearth", false),
    // nhà rèn: chỉ nghiên cứu công nghệ (không huấn luyện)
    BLACKSMITH("blacksmith_core", "Blacksmith Forge", false),
    // đại học (Castle Age): chỉ nghiên cứu công nghệ
    UNIVERSITY("university_core", "University Lectern", false),
    // chợ: mua bán tài nguyên, tribute, xe buôn, công nghệ chợ
    MARKET("market_core", "Market Stall", false),
    // tu viện (Castle Age): huấn luyện Monk, nghiên cứu công nghệ tu viện
    // xưởng công thành (Castle Age): huấn luyện Battering Ram, Mangonel, Scorpion
    // bệnh viện Xenon (Byzantines, Feudal Age): chậm rãi hồi máu cho quân mình đứng quanh, huấn luyện Skirmisher
    SIEGE_WORKSHOP("siege_workshop_core", "Siege Workshop Assembly Post", false),
    // lâu đài (Castle Age): huấn luyện Trebuchet + đơn vị unique của civ, tự bắn tên vào kẻ thù
    // dòng tháp canh: tự bắn tên (Bombard Tower bắn đạn đại bác) vào kẻ thù trong tầm
    WATCH_TOWER("watch_tower_core", "Watch Tower Beacon", false),
    GUARD_TOWER("guard_tower_core", "Guard Tower Beacon", false),
    KEEP("keep_core", "Keep Beacon", false),
    DARK_TOWER("dark_tower_core", "Dark Tower Beacon", false),                       // v633: tháp phòng thủ của Nether (tên RoN: Bastion)
    // tường (một đoạn 2x2 block = 1 ô AoE2), kéo thả để đặt cả dãy
    PALISADE_WALL("palisade_wall_core", "Palisade Wall Post", false),
    STONE_WALL("stone_wall_core", "Stone Wall Block", false),
    FORTIFIED_WALL("fortified_wall_core", "Fortified Wall Block", false),
    // cổng (v125): mở cho quân mình / đồng minh, đóng khi kẻ địch lại gần (xem building/GateLogic)
    PALISADE_GATE("palisade_gate_core", "Palisade Gate Post", false),
    STONE_GATE("stone_gate_core", "Stone Gate Post", false),
    // The Horde: công trình huấn luyện riêng của phe (Witch Hut / Crypt / Swamp Nest)
    WITCH_HUT("witch_hut_core", "Witch Hut Cauldron", false),
    CRYPT("crypt_core", "Crypt Training Post", false),
    SWAMP_NEST("swamp_nest_core", "Swamp Nest Training Post", false),
    // cầu (v612): bắc qua nước / khe, dùng chung cho Villager và Illager
    BRIDGE("bridge_core", "Bridge Deck", false),
    // v617: Portal nhỏ của Nether: điểm nộp gỗ + vàng
    PORTAL("portal_core", "Nether Storehouse", false),      // v670: đổi tên cho khỏi lẫn với các Portal khác
    // v621: Nether: Military Portal (huấn luyện hết quân như RoN) và Fortress (nghiên cứu)
    PORTAL_MILITARY("portal_military_core", "Military Portal", false),
    FORTRESS("fortress_core", "Nether Fortress", false),
    HOGLIN_STABLE("hoglin_stable_core", "Hoglin Stable", false),
    BASTION("bastion_core", "Bastion", false),
    WITHER_SHRINE("wither_shrine_core", "Wither Shrine", false),
    BASALT_SPRINGS("basalt_springs_core", "Basalt Springs", false),
    IRON_GOLEM("iron_golem_core", "Iron Golem", false),                                   // v817: như RoN, công trình nhỏ xây xong thì biến thành Iron Golem
    FLAME_SPIRE("flame_spire_core", "Flame Spire", false),
    NETHER_HOUSE("nether_house_core", "Nether House", false),
    // v664: cổng trơn (chưa chọn loại) như Basic Portal của RoN
    PORTAL_BASIC("portal_basic_core", "Basic Portal", false);
    // bến tàu (v414): đóng tàu, đặt ở mép nước (cầu tàu nhô ra nước)

    /** Cổng (Palisade Gate / Stone Gate). */
    public boolean isGate() { return this == PALISADE_GATE || this == STONE_GATE; }

    /** Đoạn tường (Palisade / Stone Wall). */
    public boolean isWall() { return this == PALISADE_WALL || this == STONE_WALL || this == FORTIFIED_WALL; }

    public final String id;
    public final String englishName;

    public final boolean placeable;

    AreaKind(String id, String englishName) {
        this(id, englishName, true);
    }

    AreaKind(String id, String englishName, boolean placeable) {
        this.id = id;
        this.englishName = englishName;
        this.placeable = placeable;
    }

    /** Công trình tự bắn kẻ thù trong tầm (Castle và dòng tháp). */
    public boolean defends() {
        return this == TOWN_CENTER || this == WATCH_TOWER || this == GUARD_TOWER || this == KEEP || this == DARK_TOWER;
    }

    /** Số chỗ ở (population) mà công trình này cho thêm khi đã xây xong. */
    public int housing() {
        return switch (this) {
            case TOWN_CENTER -> 10;           // v887: theo RoN (Town Centre / Villager House / Haunted House đều +10); đơn vị chiếm 1-4 chỗ
            case HOUSE -> 10;
            case PORTAL_BASIC -> 10;          // nhà của Nether (RoN: Civilian/Pocket Portal +15, Central Portal +10)
            default -> 0;
        };
    }

    /** Công trình mà Villager có thể xây ruộng cạnh bên (Mill, Town Center). */
    public boolean hostsFarms() { return this == MILL || this == TOWN_CENTER; }

    /** Điểm nộp này nhận loại tài nguyên nào. */
    public boolean accepts(ResourceType type) {
        return switch (this) {
            case DROP_OFF, TOWN_CENTER -> true;
            case PORTAL -> type == ResourceType.WOOD || type == ResourceType.GOLD;
            case LUMBER_CAMP -> type == ResourceType.WOOD || type == ResourceType.GOLD;   // v548: Storage Pit nhận cả gỗ và vàng
            case MINING_CAMP -> type == ResourceType.GOLD;
            case MILL -> type == ResourceType.FOOD;
            default -> false;
        };
    }
}

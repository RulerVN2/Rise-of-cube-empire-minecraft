package com.aoe2mod.tech;

import com.aoe2mod.economy.AreaKind;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Danh sách công nghệ: lên Age và nâng cấp lính theo AoE2 DE.
 * Giá / thời gian đối chiếu với aoe2techtree data.json (AoE2 DE). Hiệu ứng là cân bằng riêng cho Minecraft.
 */
public final class Techs {
    public static final List<Tech> ALL = new ArrayList<>();
    /** Tiền tố của mục công nghệ trong hàng đợi (phân biệt với id đơn vị). */
    public static final String PREFIX = "tech:";

    private static void age(String id, int minAge, int toAge, int food, int gold, int seconds) {
        ALL.add(new Tech(id, AreaKind.TOWN_CENTER, minAge, food, 0, gold, 0, seconds * 20, null, null, null, toAge));
    }

    private static void up(AreaKind building, String to, int minAge, int food, int gold, int seconds, String requires, String from) {
        upw(building, to, minAge, food, 0, gold, seconds, requires, from);
    }

    /** Nâng cấp lính có tốn gỗ (Elite Skirmisher). */
    private static void upw(AreaKind building, String to, int minAge, int food, int wood, int gold, int seconds, String requires, String from) {
        ALL.add(new Tech(to, building, minAge, food, wood, gold, 0, seconds * 20, requires, from, to, 0));
    }

    /** Công nghệ Blacksmith: cộng chỉ số, không đổi lính (from/to = null). */
    private static void smith(String id, int minAge, int food, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, AreaKind.BLACKSMITH, minAge, food, 0, gold, 0, seconds * 20, requires, null, null, 0));
    }

    /** Công nghệ University (không đổi lính). */
    private static void univ(String id, int minAge, int food, int wood, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, AreaKind.UNIVERSITY, minAge, food, wood, gold, 0, seconds * 20, requires, null, null, 0));
    }

    /** Công nghệ Market (không đổi lính): cộng hưởng do MarketData / TradeCartEntity đọc. */
    private static void mkt(String id, int minAge, int food, int wood, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, AreaKind.MARKET, minAge, food, wood, gold, 0, seconds * 20, requires, null, null, 0));
    }

    /** Công nghệ Monastery (không đổi lính): hiệu ứng ở MonkTech / AoeUnitEntity. */
    private static void mon(String id, int minAge, int food, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, AreaKind.MONASTERY, minAge, food, 0, gold, 0, seconds * 20, requires, null, null, 0));
    }

    /** Công nghệ kinh tế (không đổi lính): hiệu ứng ở EconBonuses (áp lên dân làng). */
    private static void eco(AreaKind building, String id, int minAge, int food, int wood, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, building, minAge, food, wood, gold, 0, seconds * 20, requires, null, null, 0));
    }

    /** Công nghệ quân sự / unique tech không đổi lính: hiệu ứng ở MilTech (giá nhớ theo AoE2 DE, CHƯA kiểm chứng). */
    private static void mil(AreaKind building, String id, int minAge, int food, int wood, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, building, minAge, food, wood, gold, 0, seconds * 20, requires, null, null, 0));
    }

    static {
        age("feudal_age", 0, 1, 500, 0, 130);
        age("castle_age", 1, 2, 800, 200, 160);
        age("imperial_age", 2, 3, 1000, 800, 190);
        // Kinh tế (giá/thời gian theo aoe2techtree data.json, hiệu ứng thu nhỏ cho Minecraft: xem EconBonuses)
        eco(AreaKind.TOWN_CENTER, "loom", 0, 0, 0, 50, 25, null);
        eco(AreaKind.TOWN_CENTER, "wheelbarrow", 1, 175, 50, 0, 75, null);
        eco(AreaKind.TOWN_CENTER, "hand_cart", 2, 300, 200, 0, 55, "wheelbarrow");
        eco(AreaKind.TOWN_CENTER, "town_watch", 1, 75, 0, 0, 25, null);
        eco(AreaKind.TOWN_CENTER, "town_patrol", 2, 300, 0, 100, 40, "town_watch");
        eco(AreaKind.MILL, "horse_collar", 1, 75, 75, 0, 20, null);
        eco(AreaKind.MILL, "heavy_plow", 2, 125, 125, 0, 40, "horse_collar");
        eco(AreaKind.MILL, "crop_rotation", 3, 250, 250, 0, 70, "heavy_plow");
        eco(AreaKind.LUMBER_CAMP, "double_bit_axe", 1, 100, 50, 0, 25, null);
        eco(AreaKind.LUMBER_CAMP, "bow_saw", 2, 150, 100, 0, 50, "double_bit_axe");
        eco(AreaKind.LUMBER_CAMP, "two_man_saw", 3, 300, 200, 0, 100, "bow_saw");
        eco(AreaKind.MINING_CAMP, "gold_mining", 1, 100, 75, 0, 30, null);
        eco(AreaKind.MINING_CAMP, "gold_shaft_mining", 2, 175, 75, 0, 75, "gold_mining");
        eco(AreaKind.MINING_CAMP, "stone_mining", 1, 100, 75, 0, 30, null);
        eco(AreaKind.MINING_CAMP, "stone_shaft_mining", 2, 175, 75, 0, 75, "stone_mining");
        // Barracks (giá/thời gian đối chiếu aoe2techtree data.json)
        up(AreaKind.BARRACKS, "man_at_arms", 1, 100, 40, 40, null, "militia");
        up(AreaKind.BARRACKS, "long_swordsman", 2, 150, 65, 40, "man_at_arms", "man_at_arms");
        up(AreaKind.BARRACKS, "two_handed_swordsman", 3, 200, 100, 45, "long_swordsman", "long_swordsman");
        up(AreaKind.BARRACKS, "champion", 3, 650, 350, 70, "two_handed_swordsman", "two_handed_swordsman");
        up(AreaKind.BARRACKS, "axe_raider", 1, 100, 40, 40, null, "raider");                       // v421 Vikings: dòng bộ binh rìu, giá như Militia-line
        up(AreaKind.BARRACKS, "bearded_axeman", 2, 150, 65, 40, "axe_raider", "axe_raider");
        up(AreaKind.BARRACKS, "great_axeman", 3, 200, 100, 45, "bearded_axeman", "bearded_axeman");
        up(AreaKind.BARRACKS, "hirdman", 3, 650, 350, 70, "great_axeman", "great_axeman");
        up(AreaKind.BARRACKS, "highlander", 3, 650, 350, 70, "two_handed_swordsman", "two_handed_swordsman");   // Celts thay Champion (giá như Champion)
        upw(AreaKind.BARRACKS, "elite_fire_lancer", 3, 750, 0, 400, 50, null, "fire_lancer");     // Chinese (data.json: 750F 400G, 50s)
        up(AreaKind.BARRACKS, "pikeman", 2, 160, 90, 35, null, "spearman");
        up(AreaKind.BARRACKS, "halberdier", 3, 300, 600, 50, "pikeman", "pikeman");
        mil(AreaKind.BARRACKS, "gambesons", 1, 100, 0, 50, 25, null);
        mil(AreaKind.BARRACKS, "squires", 2, 200, 0, 0, 40, null);
        mil(AreaKind.BARRACKS, "arson", 1, 75, 0, 25, 25, null);              // bản 2025: Arson xuống Feudal, 75F 25G (Supplies bị bỏ)
        // Archery Range
        up(AreaKind.ARCHERY_RANGE, "hird_bowman", 2, 175, 100, 35, null, "norse_bowman");         // v421 Vikings: dòng cung thủ Bắc Âu, giá như Archer-line
        up(AreaKind.ARCHERY_RANGE, "marksman_of_the_hird", 3, 450, 350, 50, "hird_bowman", "hird_bowman");
        up(AreaKind.ARCHERY_RANGE, "crossbowman", 2, 175, 100, 35, null, "archer");
        up(AreaKind.ARCHERY_RANGE, "arbalester", 3, 450, 350, 50, "crossbowman", "crossbowman");
        upw(AreaKind.ARCHERY_RANGE, "elite_skirmisher", 2, 0, 230, 130, 50, null, "skirmisher");
        up(AreaKind.ARCHERY_RANGE, "heavy_cavalry_archer", 3, 900, 500, 50, null, "cavalry_archer");
        mil(AreaKind.ARCHERY_RANGE, "thumb_ring", 2, 300, 250, 0, 45, null);
        mil(AreaKind.ARCHERY_RANGE, "parthian_tactics", 3, 200, 0, 250, 65, null);
        // Update 185872: Heavy Mounted Crossbowman, nâng cấp 1000F 650G 50s (theo wiki fandom)
        up(AreaKind.ARCHERY_RANGE, "heavy_mounted_crossbowman", 3, 1000, 650, 50, null, "mounted_crossbowman");
        mil(AreaKind.ARCHERY_RANGE, "cranequins", 3, 300, 0, 200, 70, null);       // Imperial 300F 200G 70s: Mounted + Heavy Mounted Crossbowman +2 giáp xuyên, +1 giáp cận chiến (v377)
        // Stable
        up(AreaKind.STABLE, "light_cavalry", 2, 150, 50, 45, null, "scout_cavalry");
        up(AreaKind.STABLE, "hussar", 3, 500, 600, 50, "light_cavalry", "light_cavalry");
        up(AreaKind.STABLE, "cavalier", 3, 300, 300, 80, null, "knight");
        up(AreaKind.STABLE, "royal_saiones", 3, 240, 220, 70, null, "knight");   // Goths thay Cavalier: rẻ hơn ~20%, mod tự đặt
        up(AreaKind.STABLE, "paladin", 3, 1300, 750, 170, "cavalier", "cavalier");
        up(AreaKind.STABLE, "heavy_camel_rider", 3, 325, 360, 105, null, "camel_rider");
        up(AreaKind.STABLE, "elite_steppe_lancer", 3, 900, 550, 80, null, "steppe_lancer");
        mil(AreaKind.STABLE, "bloodlines", 1, 150, 0, 100, 50, null);
        mil(AreaKind.STABLE, "husbandry", 2, 150, 0, 0, 40, null);
        // Siege Workshop (giá/thời gian theo aoe2techtree data.json): Ram -> Capped Ram -> Siege Ram, Mangonel -> Onager -> Siege Onager, Scorpion -> Heavy Scorpion
        up(AreaKind.SIEGE_WORKSHOP, "capped_ram", 2, 300, 0, 50, null, "battering_ram");
        up(AreaKind.SIEGE_WORKSHOP, "siege_ram", 3, 1000, 0, 75, "capped_ram", "capped_ram");
        up(AreaKind.SIEGE_WORKSHOP, "onager", 2, 800, 500, 75, null, "mangonel");
        up(AreaKind.SIEGE_WORKSHOP, "siege_onager", 3, 1450, 1000, 150, "onager", "onager");
        upw(AreaKind.SIEGE_WORKSHOP, "heavy_scorpion", 3, 800, 750, 0, 50, null, "scorpion");
        upw(AreaKind.SIEGE_WORKSHOP, "heavy_fork_cart", 3, 0, 500, 400, 60, null, "fork_cart");   // Chinese (mod tự đặt, CHƯA cân bằng)
        upw(AreaKind.SIEGE_WORKSHOP, "heavy_rocket_cart", 3, 0, 800, 600, 75, null, "rocket_cart");   // Chinese (data.json: 800W 600G, 75s)
        // Blacksmith (giá/thời gian nhớ theo AoE2 DE, CHƯA kiểm chứng)
        smith("forging", 1, 150, 0, 50, null);
        smith("iron_casting", 2, 220, 120, 75, "forging");
        smith("blast_furnace", 3, 275, 225, 100, "iron_casting");
        smith("fletching", 1, 100, 50, 30, null);
        smith("bodkin_arrow", 2, 200, 100, 35, "fletching");
        smith("bracer", 3, 300, 200, 40, "bodkin_arrow");
        smith("scale_mail_armor", 1, 100, 0, 40, null);
        smith("chain_mail_armor", 2, 200, 100, 55, "scale_mail_armor");
        smith("plate_mail_armor", 3, 300, 150, 70, "chain_mail_armor");
        smith("scale_barding_armor", 1, 150, 0, 45, null);
        smith("chain_barding_armor", 2, 250, 150, 60, "scale_barding_armor");
        smith("plate_barding_armor", 3, 350, 200, 75, "chain_barding_armor");
        smith("padded_archer_armor", 1, 100, 0, 40, null);
        smith("leather_archer_armor", 2, 150, 150, 55, "padded_archer_armor");
        smith("ring_archer_armor", 3, 250, 250, 70, "leather_archer_armor");
        // Castle: nâng cấp đơn vị unique lên Elite (giá/thời gian theo aoe2techtree data.json, Imperial Age)
        up(AreaKind.CASTLE, "elite_longbowman", 3, 850, 850, 60, null, "longbowman");
        up(AreaKind.CASTLE, "elite_throwing_axeman", 3, 850, 550, 45, null, "throwing_axeman");
        up(AreaKind.CASTLE, "elite_cataphract", 3, 1200, 800, 50, null, "cataphract");
        up(AreaKind.CASTLE, "elite_huskarl", 3, 1200, 550, 40, null, "huskarl");               // Goths (data.json: 1200F 550G, 40s)
        ALL.add(new Tech("anarchy", AreaKind.CASTLE, 2, 450, 0, 250, 0, 40 * 20, null, null, null, 0));     // Goths: Huskarl train được ở Barracks (data.json: 450F 250G, 40s)
        ALL.add(new Tech("perfusion", AreaKind.CASTLE, 3, 0, 400, 600, 0, 40 * 20, null, null, null, 0));  // Goths: Barracks nhanh gấp đôi (data.json: 400W 600G, 40s)
        up(AreaKind.BARRACKS, "elite_ninja", 3, 700, 450, 40, null, "ninja");                  // Japanese (mod-only, giá tự đặt)
        up(AreaKind.CASTLE, "elite_samurai", 3, 1000, 600, 40, null, "samurai");               // Japanese (giá nhớ theo AoE2 DE, CHƯA kiểm chứng)
        mil(AreaKind.CASTLE, "yasama", 2, 400, 0, 300, 50, null);                              // Japanese: tháp bắn thêm 2 mũi tên (BuildingDefense)
        mil(AreaKind.CASTLE, "kataparuto", 3, 0, 300, 300, 50, null);                          // Japanese: Trebuchet tháo / lắp nhanh gấp 4, bắn nhanh hơn 33% (giá CHƯA kiểm chứng)
        up(AreaKind.CASTLE, "elite_chu_ko_nu", 3, 1300, 1300, 50, null, "chu_ko_nu");      // data.json: 1300F 1300G, 50s
        up(AreaKind.BARRACKS, "elite_watchman", 3, 500, 300, 45, null, "watchman");          // v426 Britons (giá tự đặt, CHƯA cân bằng)
        up(AreaKind.BARRACKS, "elite_varangian_guard", 3, 750, 475, 50, null, "varangian_guard");   // Byzantines (wiki: 750F 475G, 50s)
        up(AreaKind.CASTLE, "elite_woad_raider", 3, 1000, 800, 45, null, "woad_raider");
        up(AreaKind.CASTLE, "elite_mangudai", 3, 1100, 675, 50, null, "mangudai");
        // Unique tech (Castle Age / Imperial Age) của từng civ: hiệu ứng ở MilTech
        mil(AreaKind.CASTLE, "chieftains", 2, 600, 0, 450, 40, null);          // v421 Vikings: bộ binh +5 / +4 vs kỵ / lạc đà, vàng khi hạ dân / Monk / xe buôn
        mil(AreaKind.CASTLE, "bogsveigar", 3, 650, 0, 500, 45, null);         // v421 Vikings: cung thủ đi bộ và Longship +1 sát thương tên
        up(AreaKind.CASTLE, "elite_berserk", 3, 750, 550, 40, null, "berserk");
        mil(AreaKind.CASTLE, "yeomen", 2, 750, 0, 450, 60, null);
        mil(AreaKind.CASTLE, "warwolf", 3, 0, 800, 400, 60, null);
        mil(AreaKind.CASTLE, "yam_network", 2, 400, 0, 300, 50, null);
        mil(AreaKind.CASTLE, "drill", 3, 500, 0, 450, 60, null);
        // Franks (Update 185872, 09/2026): Bearded Axe bị bỏ, thay bằng Ordonnance Companies; Chivalry 600W 500G (Imperial, 40s)
        mil(AreaKind.CASTLE, "ordonnance_companies", 2, 400, 0, 250, 40, null);
        mil(AreaKind.CASTLE, "chivalry", 3, 0, 600, 500, 40, null);
        mil(AreaKind.CASTLE, "greek_fire", 2, 250, 0, 300, 60, null);
        mil(AreaKind.CASTLE, "logistica", 3, 1000, 0, 600, 60, null);
        // Chinese (data.json): Great Wall 400W 200S 40s (Castle) / Rocketry 1100F 900G 60s (Imperial)
        ALL.add(new Tech("great_wall", AreaKind.CASTLE, 2, 0, 400, 0, 200, 40 * 20, null, null, null, 0));
        mil(AreaKind.CASTLE, "rocketry", 3, 1100, 0, 900, 60, null);
        // Celts (data.json): Stronghold 250F 200G 30s (Castle) / Furor Celtica 750F 450G 50s (Imperial)
        mil(AreaKind.CASTLE, "stronghold", 2, 250, 0, 200, 30, null);
        mil(AreaKind.CASTLE, "furor_celtica", 3, 750, 0, 450, 50, null);
        // Castle chung (v124; giá/thời gian theo aoe2techtree data.json, Age nhớ theo AoE2 DE, CHƯA kiểm chứng): Byzantines thiếu Sappers
        mil(AreaKind.CASTLE, "hoardings", 2, 400, 400, 0, 75, null);
        mil(AreaKind.CASTLE, "sappers", 2, 400, 200, 0, 10, null);
        mil(AreaKind.CASTLE, "conscription", 3, 150, 0, 150, 60, null);
        mil(AreaKind.CASTLE, "spies", 3, 0, 0, 200, 1, null);               // AoE2: 200 vàng MỖI dân/xe buôn của địch; mod: giá cố định 200 vàng
        // Dock (v414, Naval Overhaul): một công nghệ nâng cả ba dòng tàu chiến (xem resolve / navalLines)
        mil(AreaKind.DOCK, "fishing_lines", 1, 50, 100, 0, 30, null);          // v415: tàu cá nhanh hơn ~10%, chở thêm 8 (FishingShipGoal)
        mil(AreaKind.DOCK, "gillnets", 2, 100, 125, 0, 45, "fishing_lines");
        mil(AreaKind.DOCK, "medium_warships", 2, 0, 150, 100, 45, null);
        mil(AreaKind.DOCK, "heavy_warships", 3, 0, 400, 315, 60, "medium_warships");
        up(AreaKind.DOCK, "elite_longship", 3, 750, 475, 60, null, "longship");               // v419: Longship -> Elite Longship (Imperial, giá theo AoE2)
        up(AreaKind.DOCK, "fast_fire_ship", 3, 280, 200, 35, "heavy_warships", "fire_ship");      // v427: tách khỏi Heavy Warships (Celts, Franks, Chinese không có); giá tự đặt
        up(AreaKind.DOCK, "dragon_ship", 3, 340, 260, 45, "heavy_warships", "fire_ship");         // v427 Chinese: Dragon Ship thay Fast Fire Ship
        up(AreaKind.DOCK, "elite_cannon_galleon", 3, 525, 400, 60, null, "cannon_galleon");       // v417: Cannon Galleon -> Elite (giá tự đặt, CHƯA cân bằng)
        mil(AreaKind.DOCK, "careening", 2, 100, 0, 200, 50, null);                    // v425: +0,5 giáp xuyên cho mọi tàu (thang mod; AoE2 +1)
        mil(AreaKind.DOCK, "dry_dock", 3, 200, 0, 400, 60, "careening");              // v425: thêm +0,5 giáp xuyên
        mil(AreaKind.DOCK, "shipwright", 3, 1000, 0, 300, 60, null);                  // v425: tàu rẻ hơn 20% Gỗ, đóng nhanh hơn 54%
        // University (giá/thời gian theo aoe2techtree data.json; Age và tech tiên quyết nhớ theo AoE2 DE, CHƯA kiểm chứng)
        univ("ballistics", 2, 0, 300, 175, 60, null);
        univ("treadmill_crane", 2, 300, 200, 0, 50, null);
        univ("chemistry", 3, 300, 0, 200, 100, null);
        univ("masonry", 2, 150, 175, 0, 50, null);
        univ("fortified_wall", 2, 200, 100, 0, 50, null);        // data.json: 200F 100W, 50s; mở Fortified Wall, thay Stone Wall trong menu xây
        univ("architecture", 3, 300, 200, 0, 70, "masonry");
        univ("guard_tower", 2, 100, 250, 0, 30, null);
        univ("keep", 3, 500, 350, 0, 75, "guard_tower");
        univ("bombard_tower", 3, 800, 400, 0, 60, "chemistry");
        univ("arrowslits", 3, 250, 250, 0, 25, null);
        ALL.add(new Tech("murder_holes", AreaKind.UNIVERSITY, 2, 200, 0, 0, 100, 35 * 20, null, null, null, 0));   // 200 food + 100 đá
        univ("siege_engineers", 3, 500, 600, 0, 45, null);
        // v425 Hải quân (University; giá nhớ theo AoE2 DE, CHƯA kiểm chứng)
        univ("carvel_hull", 2, 150, 100, 0, 40, null);                 // tàu +10% tốc độ
        univ("clinker_construction", 3, 350, 200, 0, 50, "carvel_hull");   // thêm +10% tốc độ
        univ("siphons", 2, 100, 0, 175, 40, null);                     // Fire Ship +30% sát thương phun lửa
        univ("incendiaries", 3, 200, 0, 325, 50, "siphons");           // Fire Ship chìm sẽ nổ, gây sát thương lan cho tàu địch ở gần
        // Market (giá/thời gian/hiệu ứng nhớ theo AoE2 DE, CHƯA kiểm chứng)
        mkt("caravan", 2, 200, 0, 200, 40, null);
        mkt("coinage", 2, 200, 0, 100, 70, null);
        mkt("banking", 3, 300, 0, 200, 70, "coinage");
        mkt("guilds", 3, 300, 0, 200, 50, null);
        // Monastery (giá/thời gian theo aoe2techtree data.json; hiệu ứng thu nhỏ cho Minecraft, xem MonkTech)
        mon("fervor", 2, 0, 140, 50, null);
        mon("sanctity", 2, 0, 175, 60, null);
        mon("redemption", 2, 0, 475, 50, null);
        mon("atonement", 2, 0, 325, 40, null);
        mon("herbal_medicine", 2, 0, 200, 35, null);
        mon("heresy", 2, 0, 1000, 60, null);
        mon("devotion", 2, 100, 200, 40, null);
        mon("faith", 3, 550, 750, 60, "devotion");
        mon("illumination", 3, 0, 120, 65, null);
        mon("block_printing", 3, 0, 200, 55, null);
        mon("theocracy", 3, 0, 200, 75, null);
    }

    private Techs() {}

    public static Tech byId(String id) {
        for (Tech t : ALL) if (t.id().equals(id)) return t;
        return null;
    }

    public static List<Tech> forBuilding(AreaKind kind) {
        List<Tech> out = new ArrayList<>();
        for (Tech t : ALL) if (t.building() == kind) out.add(t);
        return out;
    }

    /** Đơn vị hiện đại nhất của dòng lính `unit` theo các công nghệ đã nghiên cứu. */
    private static final Map<String, String> NAVAL_MEDIUM = Map.of("galley", "war_galley", "fire_galley", "fire_ship", "hulk", "war_hulk");
    private static final Map<String, String> NAVAL_HEAVY = Map.of("war_galley", "galleon", "war_hulk", "carrack");     // v427: Fast Fire Ship / Dragon Ship là nâng cấp riêng (up bên dưới) để civ có thể thiếu

    /** Các đơn vị cần đổi sang đời mới khi nghiên cứu xong công nghệ tàu chiến `techId` (rỗng nếu không phải). */
    public static List<String> navalLines(String techId) {
        if (techId.equals("medium_warships")) return List.of("galley", "fire_galley", "hulk");
        if (techId.equals("heavy_warships")) return List.of("galley", "fire_galley", "hulk", "war_galley", "war_hulk");
        return List.of();
    }

    public static String resolve(Set<String> have, String unit) {
        if (have.contains("medium_warships") && NAVAL_MEDIUM.containsKey(unit)) unit = NAVAL_MEDIUM.get(unit);
        if (have.contains("heavy_warships") && NAVAL_HEAVY.containsKey(unit)) unit = NAVAL_HEAVY.get(unit);
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Tech t : ALL) {
                if (t.isUpgrade() && t.from().equals(unit) && have.contains(t.id())) {
                    unit = t.to();
                    changed = true;
                    break;
                }
            }
        }
        return unit;
    }

    /** Công trình có lõi huấn luyện/cư trú (đếm cho điều kiện lên Age). */
    public static boolean isBuildingCore(AreaKind k) {
        return switch (k) {
            case LUMBER_CAMP, MINING_CAMP, MILL, TOWN_CENTER, BARRACKS, ARCHERY_RANGE, STABLE, HOUSE, BLACKSMITH, UNIVERSITY, MARKET, MONASTERY, XENON_HOSPITAL, SIEGE_WORKSHOP, CASTLE, DOCK -> true;
            default -> false;
        };
    }

    /** Age tối thiểu để xây công trình (0 Dark ... 3 Imperial). */
    public static int buildingAge(AreaKind k) {
        return switch (k) {
            case ARCHERY_RANGE, STABLE, BLACKSMITH, MARKET -> 1;
            case UNIVERSITY, MONASTERY, XENON_HOSPITAL, SIEGE_WORKSHOP, CASTLE, GUARD_TOWER -> 2;
            case WATCH_TOWER, STONE_WALL, STONE_GATE -> 1;
            case FORTIFIED_WALL -> 2;
            case KEEP, BOMBARD_TOWER -> 3;
            default -> 0;
        };
    }

    /** Công trình (đã xây xong) phải có trước, theo cây công nghệ AoE2 (nhớ theo DE, chưa kiểm chứng); null nếu không cần. */
    public static AreaKind requiredBuilding(AreaKind k) {
        return switch (k) {
            case ARCHERY_RANGE, STABLE -> AreaKind.BARRACKS;
            case MARKET -> AreaKind.MILL;
            case SIEGE_WORKSHOP -> AreaKind.BLACKSMITH;
            default -> null;
        };
    }

    /** Công nghệ University phải có trước khi xây công trình này (tháp nâng cấp); null nếu không cần. Trùng id Building: "guard_tower", "keep", "bombard_tower". */
    public static String requiredTech(AreaKind k) {
        return switch (k) {
            case GUARD_TOWER -> "guard_tower";
            case KEEP -> "keep";
            case BOMBARD_TOWER -> "bombard_tower";
            case FORTIFIED_WALL -> "fortified_wall";
            default -> null;
        };
    }

    /**
     * Điều kiện công trình để lên Age `toAge`: có ít nhất 2 LOẠI công trình khác nhau của Age liền trước
     * (hoặc tất cả các loại nếu Age đó mới có ít hơn 2 loại: hiện Castle Age mới có University). Town Center không tính.
     */
    public static boolean hasBuildings(Map<String, Integer> counts, int toAge) {
        int prev = toAge - 1;
        int kinds = 0, distinct = 0;
        for (AreaKind k : AreaKind.values()) {
            if (!isBuildingCore(k) || k == AreaKind.TOWN_CENTER || buildingAge(k) != prev) continue;
            kinds++;
            if (counts.getOrDefault(k.id, 0) > 0) distinct++;
        }
        return distinct >= Math.min(2, kinds);
    }
}

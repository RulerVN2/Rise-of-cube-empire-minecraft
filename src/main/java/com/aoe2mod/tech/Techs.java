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

    private static void age(String id, int minAge, int toAge, int food, int wood, int gold, int seconds) {
        ALL.add(new Tech(id, AreaKind.TOWN_CENTER, minAge, food, wood, gold, 0, seconds * 20, null, null, null, toAge));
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

    /** Công nghệ kinh tế (không đổi lính): hiệu ứng ở EconBonuses (áp lên dân làng). */
    private static void eco(AreaKind building, String id, int minAge, int food, int wood, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, building, minAge, food, wood, gold, 0, seconds * 20, requires, null, null, 0));
    }

    /** Công nghệ quân sự / unique tech không đổi lính: hiệu ứng ở MilTech (giá nhớ theo AoE2 DE, CHƯA kiểm chứng). */
    private static void mil(AreaKind building, String id, int minAge, int food, int wood, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, building, minAge, food, wood, gold, 0, seconds * 20, requires, null, null, 0));
    }

    static {
        // Lên cấp (3 cấp: Hamlet/Village/Kingdom cho Human, Wanderers/Raiders' Camp/Warhorde cho Nomad). Chỉ dùng gỗ và vàng.
        age("village_age", 0, 1, 0, 300, 100, 60);
        age("kingdom_age", 1, 2, 0, 600, 300, 90);
        age("raiders_camp_age", 0, 1, 0, 250, 100, 60);
        age("warhorde_age", 1, 2, 0, 550, 300, 90);
        age("rite_of_the_swarm", 0, 1, 0, 275, 100, 60);          // The Horde: Tier 2
        age("rite_of_the_blight", 1, 2, 0, 550, 300, 90);         // The Horde: Tier 3
        // Công nghệ chung của Human và Nomad (giá gỗ / vàng; hiệu ứng ở EconBonuses / SmithBonuses)
        eco(AreaKind.LUMBER_CAMP, "sharpened_axes", 0, 0, 100, 50, 30, null);
        eco(AreaKind.LUMBER_CAMP, "deep_picks", 0, 0, 100, 75, 30, null);       // v664: Mining Camp đã gộp vào Storage Pit (v548) nên trước đây không nghiên cứu được
        // Human
        eco(AreaKind.TOWN_CENTER, "heavy_satchels", 0, 0, 100, 50, 30, null);
        smith("blades", 1, 0, 100, 40, null);
        smith("plating", 1, 0, 100, 40, null);
        smith("gunpowder", 2, 0, 200, 60, "blades");
        mil(AreaKind.SIEGE_WORKSHOP, "siege_ordnance", 2, 0, 200, 200, 60, null);
        eco(AreaKind.TOWN_CENTER, "civil_guard", 1, 0, 100, 100, 40, null);
        mil(AreaKind.BARRACKS, "rapid_training", 1, 0, 100, 100, 40, null);
        mil(AreaKind.SIEGE_WORKSHOP, "reinforced_frame", 1, 0, 150, 100, 45, null);
        // The Horde
        eco(AreaKind.LUMBER_CAMP, "rotwood_axes", 0, 0, 100, 50, 30, null);          // Rot Depot: Zombie Worker chặt gỗ nhanh hơn
        // v790 (như RoN, Laboratory = Ritual Circle): đơn vị chỉ huấn luyện được sau khi nghiên cứu xong; giá RoN (thức ăn / gỗ / vàng) đổi sang kinh tế của mod (CHƯA cân bằng)
        mil(AreaKind.UNIVERSITY, "spider_jockeys", 1, 0, 200, 150, 100, null);          // RoN Spider Jockeys: mở Skeleton cưỡi Spider (cơ chế cưỡi)
        mil(AreaKind.UNIVERSITY, "husks", 1, 0, 150, 250, 120, null);                   // RoN Husks: mở Husk ở Graveyard
        mil(AreaKind.UNIVERSITY, "strays", 1, 0, 250, 150, 120, null);                  // RoN Strays: mở Stray ở Graveyard
        eco(AreaKind.TOWN_CENTER, "bone_housing", 1, 0, 150, 50, 40, null);          // +10 dân số (như Tent Expansion)
        // Nether (v622): như RoN, mỗi công trình nghiên cứu mở một đơn vị; Portal tăng thu hoạch
        age("hellfire_age", 0, 1, 0, 275, 100, 60);
        age("infernal_age", 1, 2, 0, 550, 300, 90);
        eco(AreaKind.PORTAL, "charred_axes", 0, 0, 100, 50, 30, null);          // Zombified Piglin chặt gỗ +25%
        eco(AreaKind.PORTAL, "gilded_picks", 0, 0, 100, 75, 30, null);          // Zombified Piglin đào vàng +25%
        mil(AreaKind.HOGLIN_STABLE, "hoglin_cavalry", 1, 0, 150, 100, 45, null);        // mở Hoglin Rider
        mil(AreaKind.HOGLIN_STABLE, "fungus_feed", 1, 0, 125, 100, 40, null);           // v676: nấm đỏ: Hoglin và Hoglin Rider +15 máu
        mil(AreaKind.FLAME_SPIRE, "ghast_summoning", 2, 0, 200, 150, 60, null);          // mở Ghast
        mil(AreaKind.FORTRESS, "wither_rites", 2, 0, 200, 200, 60, null);                // mở Wither Skeleton
        eco(AreaKind.NETHER_HOUSE, "nether_housing", 1, 0, 150, 50, 40, null);          // +10 dân số
        // Nomad
        eco(AreaKind.TOWN_CENTER, "swift_legs", 0, 0, 75, 50, 30, null);
        smith("honed_axes", 1, 0, 100, 40, null);
        smith("hide_armor", 1, 0, 100, 40, null);
        smith("bolt_tips", 1, 0, 100, 40, null);
        eco(AreaKind.TOWN_CENTER, "tent_expansion", 1, 0, 150, 50, 40, null);
        smith("beast_plating", 1, 0, 120, 45, null);
        mil(AreaKind.SIEGE_WORKSHOP, "fire_pots", 1, 0, 150, 100, 45, null);
        mil(AreaKind.BARRACKS, "plunder", 1, 0, 100, 150, 45, null);
        // v562: phù phép kiểu RoN (Library: Quick Charge / Maiming / Multishot), làm thành công nghệ Barracks của Nomad. Sharpness đã có sẵn là Honed Axes.
        mil(AreaKind.BARRACKS, "quick_charge", 1, 0, 75, 100, 40, null);      // Crossbowman + Mounted Crossbowman bắn nhanh hơn 15%
        mil(AreaKind.BARRACKS, "maiming", 2, 0, 100, 150, 45, null);          // Axeman + Raider: đòn đánh làm chậm
        mil(AreaKind.BARRACKS, "multishot", 2, 0, 150, 150, 50, "quick_charge");   // Crossbowman: bắn 3 mũi tên
        eco(AreaKind.TOWN_CENTER, "light_packs", 1, 0, 100, 100, 40, null);
        // Barracks (giá/thời gian đối chiếu aoe2techtree data.json)
        // Archery Range
        // Update 185872: Heavy Mounted Crossbowman, nâng cấp 1000F 650G 50s (theo wiki fandom)
        // Stable
        // Siege Workshop (giá/thời gian theo aoe2techtree data.json): Ram -> Capped Ram -> Siege Ram, Mangonel -> Onager -> Siege Onager, Scorpion -> Heavy Scorpion
        // Blacksmith (giá/thời gian nhớ theo AoE2 DE, CHƯA kiểm chứng)
        // Castle: nâng cấp đơn vị unique lên Elite (giá/thời gian theo aoe2techtree data.json, Imperial Age)
        // Unique tech (Castle Age / Imperial Age) của từng civ: hiệu ứng ở MilTech
        // Franks (Update 185872, 09/2026): Bearded Axe bị bỏ, thay bằng Ordonnance Companies; Chivalry 600W 500G (Imperial, 40s)
        // Chinese (data.json): Great Wall 400W 200S 40s (Castle) / Rocketry 1100F 900G 60s (Imperial)
        // Celts (data.json): Stronghold 250F 200G 30s (Castle) / Furor Celtica 750F 450G 50s (Imperial)
        // Castle chung (v124; giá/thời gian theo aoe2techtree data.json, Age nhớ theo AoE2 DE, CHƯA kiểm chứng): Byzantines thiếu Sappers
        
        // University (giá/thời gian theo aoe2techtree data.json; Age và tech tiên quyết nhớ theo AoE2 DE, CHƯA kiểm chứng)
        // v425 Hải quân (University; giá nhớ theo AoE2 DE, CHƯA kiểm chứng)
        // Market đã bỏ (v565): không còn công nghệ thương mại
        // Monastery (giá/thời gian theo aoe2techtree data.json; hiệu ứng thu nhỏ cho Minecraft, xem MonkTech)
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

    public static String resolve(Set<String> have, String unit) {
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
            case LUMBER_CAMP, MINING_CAMP, MILL, TOWN_CENTER, BARRACKS, STABLE, HOUSE, BLACKSMITH, UNIVERSITY, MARKET, SIEGE_WORKSHOP, WITCH_HUT, CRYPT, SWAMP_NEST, PORTAL_MILITARY, HOGLIN_STABLE, FLAME_SPIRE, NETHER_HOUSE, PORTAL, PORTAL_BASIC -> true;     // v664: Portal nộp và Portal trơn cũng tính cho điều kiện lên Age
            default -> false;
        };
    }

    /** Age tối thiểu để xây công trình (0 Dark ... 3 Imperial). */
    public static int buildingAge(AreaKind k) {
        return switch (k) {
            case STABLE, BLACKSMITH, MARKET, CRYPT, SWAMP_NEST, UNIVERSITY -> 1;      // v790: University (Ritual Circle của Horde nghiên cứu Husk / Stray) mở từ Age 1
            case SIEGE_WORKSHOP, GUARD_TOWER -> 2;
            case WATCH_TOWER, DARK_TOWER, STONE_WALL, STONE_GATE, HOGLIN_STABLE, FLAME_SPIRE, NETHER_HOUSE -> 1;
            case FORTIFIED_WALL -> 2;
            case KEEP, FORTRESS -> 2;
            default -> 0;
        };
    }

    /** Công trình (đã xây xong) phải có trước, theo cây công nghệ AoE2 (nhớ theo DE, chưa kiểm chứng); null nếu không cần. */
    public static AreaKind requiredBuilding(AreaKind k) {
        return switch (k) {
            case STABLE, CRYPT, SWAMP_NEST -> AreaKind.BARRACKS;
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

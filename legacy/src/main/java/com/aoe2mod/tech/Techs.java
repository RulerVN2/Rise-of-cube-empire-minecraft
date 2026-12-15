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
        // v896: mỗi phe có bộ công nghệ riêng, không dùng chung (Human: Sharpened Axes / Deep Picks; Nomad: Tribal Axes / Tribal Picks, cùng hiệu ứng ở EconBonuses)
        eco(AreaKind.LUMBER_CAMP, "sharpened_axes", 0, 0, 250, 125, 60, null);
        eco(AreaKind.LUMBER_CAMP, "deep_picks", 0, 0, 250, 200, 60, null);       // v664: Mining Camp đã gộp vào Storage Pit (v548) nên trước đây không nghiên cứu được
        eco(AreaKind.LUMBER_CAMP, "tribal_axes", 0, 0, 250, 125, 60, null);      // Nomad (Illager)
        eco(AreaKind.LUMBER_CAMP, "tribal_picks", 0, 0, 250, 200, 60, null);
        // Human
        eco(AreaKind.TOWN_CENTER, "heavy_satchels", 0, 0, 250, 125, 60, null);
        // v806 (Villager, RoN): Golem Smithing mở Iron Golem ở Blacksmith; Resource Capacity như RoN (200 vàng + 200 gỗ, 90s)
        eco(AreaKind.BLACKSMITH, "golem_smithing", 1, 0, 150, 200, 90, null);
        eco(AreaKind.TOWN_CENTER, "resource_capacity", 0, 0, 200, 200, 90, null);
        smith("blades", 1, 0, 250, 80, null);
        smith("plating", 1, 0, 250, 80, null);
        smith("gunpowder", 2, 0, 500, 120, null);        // v900: nâng cấp riêng, không còn đòi Blades (trước đó bị ẩn tới khi xong Blades)
        mil(AreaKind.SIEGE_WORKSHOP, "siege_ordnance", 2, 0, 500, 500, 120, null);
        eco(AreaKind.TOWN_CENTER, "civil_guard", 1, 0, 250, 250, 80, null);
        mil(AreaKind.BARRACKS, "rapid_training", 1, 0, 250, 250, 80, null);
        mil(AreaKind.SIEGE_WORKSHOP, "reinforced_frame", 1, 0, 375, 250, 90, null);
        // The Horde
        eco(AreaKind.LUMBER_CAMP, "rotwood_axes", 0, 0, 250, 125, 60, null);          // Rot Depot: Zombie Worker chặt gỗ nhanh hơn
        // v790 (như RoN, Laboratory = Ritual Circle): đơn vị chỉ huấn luyện được sau khi nghiên cứu xong; giá RoN (thức ăn / gỗ / vàng) đổi sang kinh tế của mod (CHƯA cân bằng)
        mil(AreaKind.KEEP, "ravager_cavalry", 1, 0, 200, 400, 140, null);              // v909 RoN Ravager Cavalry (400 food + 350 ore, 140 s): lets Pillagers and Evokers ride Ravagers (Illager Keep)
        mil(AreaKind.UNIVERSITY, "spider_jockeys", 1, 0, 250, 300, 100, null);          // RoN Spider Jockeys: mở Skeleton cưỡi Spider (cơ chế cưỡi)
        mil(AreaKind.UNIVERSITY, "husks", 1, 0, 0, 1000, 200, null);                   // RoN Husks: mở Husk ở Graveyard
        up(AreaKind.UNIVERSITY, "drowned", 1, 0, 1000, 200, null, "zombie");          // v815 RoN Drowned (500 food + 500 ore): every Zombie becomes a Drowned
        mil(AreaKind.UNIVERSITY, "silverfish", 1, 0, 300, 300, 120, null);              // v815 RoN Silverfish (300 wood + 300 ore): damaged buildings may release silverfish
        mil(AreaKind.SWAMP_NEST, "spider_webs", 1, 0, 300, 300, 140, null);            // v815 RoN Spider Webs (300 wood + 300 ore): Spin Webs ability
        mil(AreaKind.UNIVERSITY, "strays", 1, 0, 500, 500, 200, null);                  // RoN Strays: mở Stray ở Graveyard
        eco(AreaKind.TOWN_CENTER, "bone_housing", 1, 0, 375, 125, 80, null);          // +10 dân số (như Tent Expansion)
        // v804 (như RoN, Witch Hut): Healing / Water Potion phải nghiên cứu mới ném được; Extended Lingering Potions kéo vũng đọng từ 5 lên 10 giây. Giá RoN (gỗ / quặng) đổi sang gỗ / vàng.
        mil(AreaKind.WITCH_HUT, "lingering_potions", 0, 0, 250, 250, 140, null);
        mil(AreaKind.WITCH_HUT, "healing_potions", 0, 0, 350, 350, 180, null);
        mil(AreaKind.WITCH_HUT, "water_potions", 0, 0, 250, 250, 140, null);
        // Nether (v622): như RoN, mỗi công trình nghiên cứu mở một đơn vị; Portal tăng thu hoạch
        eco(AreaKind.PORTAL, "charred_axes", 0, 0, 250, 125, 60, null);          // Zombified Piglin chặt gỗ +25%
        eco(AreaKind.PORTAL, "gilded_picks", 0, 0, 250, 200, 60, null);          // Zombified Piglin đào vàng +25%
        mil(AreaKind.HOGLIN_STABLE, "hoglin_cavalry", 1, 0, 375, 250, 90, null);        // mở nút Mount Hoglin: Headhunter cưỡi Hoglin (RoN)
        mil(AreaKind.HOGLIN_STABLE, "fungus_feed", 1, 0, 300, 250, 80, null);           // v676: nấm đỏ: Hoglin và Hoglin Rider +15 máu
        mil(AreaKind.FLAME_SPIRE, "ghast_summoning", 2, 0, 500, 375, 120, null);          // mở Ghast
        mil(AreaKind.FORTRESS, "wither_rites", 2, 0, 500, 500, 120, null);                // mở Wither Skeleton
        eco(AreaKind.NETHER_HOUSE, "nether_housing", 1, 0, 375, 125, 80, null);          // +10 dân số
        // v810 (RoN, Piglin): công nghệ mở khả năng cho Nether; giá RoN đổi sang vàng (= thức ăn + quặng) và gỗ
        eco(AreaKind.PORTAL, "portal_capacity", 0, 0, 200, 200, 90, null);                 // Resource Capacity của Civil Portal
        mil(AreaKind.BASTION, "brute_shields", 1, 0, 300, 300, 150, null);         // Brute dựng khiên: đứng yên nhận ít sát thương đạn hơn
        mil(AreaKind.BASTION, "cleaving_flails", 1, 0, 350, 350, 160, null);       // đòn Marauder lan sang 2 kẻ địch cạnh mục tiêu
        mil(AreaKind.BASTION, "greedy_tridents", 1, 0, 350, 350, 160, null);       // Headhunter hạ địch nhận tiền thưởng
        mil(AreaKind.BASALT_SPRINGS, "cube_magma", 1, 0, 0, 600, 140, null);              // Magma Cube đốt kẻ địch quanh mục tiêu
        mil(AreaKind.FORTRESS, "bloodlust", 1, 0, 250, 500, 150, null);                    // Piglin / Hoglin dưới nửa máu: nhanh và mạnh hơn
        mil(AreaKind.FORTRESS, "soul_fireballs", 1, 0, 250, 250, 120, null);               // cầu lửa Ghast: lửa hồn làm chậm
        mil(AreaKind.WITHER_SHRINE, "fire_resistance", 1, 0, 125, 125, 60, null);               // Charred Bones: Wither Skeleton miễn nhiễm lửa thường
        mil(AreaKind.WITHER_SHRINE, "wither_clouds", 1, 0, 0, 600, 150, null);                  // Wither Skeleton chết để lại mây héo
        mil(AreaKind.FLAME_SPIRE, "blaze_firewall", 1, 0, 300, 300, 140, null);            // đạn Blaze đốt cả nhóm quanh mục tiêu
        // v810 (RoN, Horde): Mass Burials (Graveyard) và Slimy Conversion (Slime Pit)
        mil(AreaKind.BARRACKS, "mass_burial", 1, 0, 400, 400, 160, null);
        mil(AreaKind.SWAMP_NEST, "slime_conversion", 1, 0, 0, 600, 140, null);
        // v810 (Villager): phù phép kiểu RoN ở Library (University)
        mil(AreaKind.UNIVERSITY, "vigor", 1, 0, 250, 300, 90, null);                       // Vigor: pháp sư hồi chiêu nhanh hơn 25%
        mil(AreaKind.UNIVERSITY, "evoker_vexes", 1, 0, 0, 800, 120, null);                 // v814: RoN Evoker Vexes (500 food + 300 ore -> 800 gold, 120 s): Evokers auto-summon 3 vexes
        mil(AreaKind.UNIVERSITY, "zeal", 1, 0, 250, 300, 90, null);
        mil(AreaKind.UNIVERSITY, "arcane_focus", 1, 0, 250, 300, 90, null);                // v898: Wizard của Villager hồi chiêu nhanh hơn 25% (bản Villager của Vigor)
        mil(AreaKind.UNIVERSITY, "arcane_surge", 1, 0, 250, 300, 90, null);                // Wizard gây thêm 25% sát thương (bản Villager của Zeal)                        // Zeal: pháp sư gây thêm 25% sát thương
        mil(AreaKind.UNIVERSITY, "breaching", 1, 0, 250, 300, 90, null);                   // Breaching: đòn cận chiến làm giáp địch yếu đi
        mil(AreaKind.UNIVERSITY, "fortifying", 1, 0, 250, 300, 90, null);                  // Fortifying: lính tích dần máu hấp thụ
        // v845 (Villager): Governor Center (Mill) now has its own research for the Call to Arms Militia
        mil(AreaKind.MILL, "drill_training", 0, 0, 250, 250, 80, null);                    // Drill Training: Militia +12 health, +1 armor
        mil(AreaKind.MILL, "extended_muster", 0, 0, 200, 200, 60, null);                   // Extended Muster: Call to Arms range 30 -> 40 blocks
        // Nomad
        eco(AreaKind.TOWN_CENTER, "swift_legs", 0, 0, 200, 125, 60, null);
        smith("honed_axes", 1, 0, 250, 80, null);
        smith("hide_armor", 1, 0, 250, 80, null);
        smith("bolt_tips", 1, 0, 250, 80, null);
        eco(AreaKind.TOWN_CENTER, "tent_expansion", 1, 0, 375, 125, 80, null);
        smith("beast_plating", 1, 0, 300, 90, null);
        // v838 The Horde (Bone Pit = Blacksmith): its own attack / armor upgrades, same values as Blades / Plating / Bolt Tips
        smith("serrated_bones", 1, 0, 250, 80, null);
        smith("bone_plating", 1, 0, 250, 80, null);
        smith("bone_arrowheads", 1, 0, 250, 80, null);
        mil(AreaKind.SIEGE_WORKSHOP, "fire_pots", 1, 0, 375, 250, 90, null);
        // v898: bù cho Illager (cân bằng theo tech Human cùng loại: Siege Ordnance 500/500 +3, Reinforced Frame 375/250); v899: bỏ Raider's Hide và Fleet Hooves
        mil(AreaKind.SIEGE_WORKSHOP, "heavy_stones", 2, 0, 400, 400, 110, null);       // Mangonel +2 sát thương (+21% trên 9,7): rẻ hơn Siege Ordnance vì Illager chỉ có Mangonel nhận được
        mil(AreaKind.SIEGE_WORKSHOP, "iron_bindings", 1, 0, 375, 250, 90, null);       // Ram / Mangonel +25% máu, như Reinforced Frame
        mil(AreaKind.SIEGE_WORKSHOP, "plague_cloud", 1, 0, 300, 250, 90, null);        // v850 (The Horde): Corpse Wagon shots leave a poison cloud that hurts only enemies
        mil(AreaKind.BARRACKS, "plunder", 1, 0, 250, 375, 90, null);
        // v562: phù phép kiểu RoN (Library: Quick Charge / Maiming / Multishot), làm thành công nghệ Barracks của Nomad. Sharpness đã có sẵn là Honed Axes.
        mil(AreaKind.BARRACKS, "quick_charge", 1, 0, 200, 250, 80, null);      // Pillager + Mounted Crossbowman bắn nhanh hơn 15%
        mil(AreaKind.BARRACKS, "maiming", 2, 0, 250, 375, 90, null);          // Axeman + Raider: đòn đánh làm chậm
        mil(AreaKind.BARRACKS, "multishot", 2, 0, 375, 375, 100, "quick_charge");   // Pillager: bắn 3 mũi tên
        eco(AreaKind.TOWN_CENTER, "light_packs", 1, 0, 250, 250, 80, null);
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
            case LUMBER_CAMP, MINING_CAMP, MILL, TOWN_CENTER, BARRACKS, STABLE, HOUSE, BLACKSMITH, UNIVERSITY, MARKET, SIEGE_WORKSHOP, WITCH_HUT, CRYPT, SWAMP_NEST, PORTAL_MILITARY, HOGLIN_STABLE, BASTION, WITHER_SHRINE, BASALT_SPRINGS, FLAME_SPIRE, NETHER_HOUSE, PORTAL, PORTAL_BASIC -> true;     // v664: Portal nộp và Portal trơn cũng tính cho điều kiện lên Age
            default -> false;
        };
    }

    /** Age tối thiểu để xây công trình (0 Dark ... 3 Imperial). */
    /** v791: đã bỏ hệ Age (như RoN: mở đồ bằng công trình và nghiên cứu); luôn 0, giữ hàm cho mã cũ. */
    public static int buildingAge(AreaKind k) {
        return 0;
    }

    /** Công trình (đã xây xong) phải có trước, theo cây công nghệ AoE2 (nhớ theo DE, chưa kiểm chứng); null nếu không cần. */
    public static AreaKind requiredBuilding(AreaKind k) {
        return switch (k) {
            case STABLE, CRYPT, SWAMP_NEST -> AreaKind.BARRACKS;
            case MARKET -> AreaKind.MILL;
            case SIEGE_WORKSHOP, IRON_GOLEM -> AreaKind.BLACKSMITH;
            case BASTION, HOGLIN_STABLE -> AreaKind.PORTAL_MILITARY;    // v941: chuỗi Nether theo RoN (Military Portal thay Portal Basic): Bastion và Hoglin Stable cần Military Portal
            case WITHER_SHRINE, BASALT_SPRINGS -> AreaKind.BASTION;    // Wither Shrine và Basalt Springs cần Bastion
            case FLAME_SPIRE -> AreaKind.HOGLIN_STABLE;                // Flame Spire cần Hoglin Stable
            case FORTRESS -> AreaKind.FLAME_SPIRE;                     // Fortress cần Flame Spire (+ Bastion, xem extraBuildings)
            case KEEP -> AreaKind.UNIVERSITY;                       // v838: The Horde Stronghold needs a finished Laboratory (RoN asks for 3 of Laboratory / Spider Lair / Dungeon / Slime Pit)
            default -> null;
        };
    }

    /** v890: công trình phụ cũng phải có (ngoài requiredBuilding), theo civ. Castle của Villager (RoN: Witch Hut + Blacksmith + Arcane Tower; mod: Witch Hut chỉ có ở Horde nên dùng Barracks + Blacksmith + University). */
    public static java.util.List<AreaKind> extraBuildings(AreaKind k, String civ) {
        if (k == AreaKind.KEEP && ("human".equals(civ) || "nomad".equals(civ))) return java.util.List.of(AreaKind.BARRACKS, AreaKind.BLACKSMITH);
        if (k == AreaKind.FORTRESS) return java.util.List.of(AreaKind.BASTION);                 // v941: RoN cần Basalt Springs hoặc Wither Shrine, cả hai đều cần Bastion
        return java.util.List.of();
    }

    /** Công nghệ University phải có trước khi xây công trình này (tháp nâng cấp); null nếu không cần. Trùng id Building: "guard_tower", "keep", "bombard_tower". */
    public static String requiredTech(AreaKind k) {
        return switch (k) {
            case GUARD_TOWER -> "guard_tower";
            case IRON_GOLEM -> "golem_smithing";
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

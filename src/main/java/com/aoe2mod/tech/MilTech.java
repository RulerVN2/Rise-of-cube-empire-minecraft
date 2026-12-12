package com.aoe2mod.tech;

import java.util.Set;

/**
 * Công nghệ quân sự của Barracks / Archery Range / Stable và unique tech của Castle (theo AoE2 DE).
 * Giá trị được thu nhỏ cho Minecraft (máu lính ~1/3 AoE2, 1 ô AoE2 ~ 2 block):
 *  (Supplies đã bị bỏ ở bản 2025: dòng Militia rẻ sẵn 50F 20G)
 *  Gambesons     dòng Militia +1 giáp (AoE2: +1 giáp xuyên)
 *  Squires       bộ binh +10% tốc độ
 *  Arson         (Feudal) bộ binh +2 sát thương lên công trình (bộ binh hiện chưa đánh công trình: chỉ ghi nhận)
 *  Thumb Ring    cung thủ đi bộ + kỵ cung bắn nhanh hơn 18%, đạn chụm tuyệt đối
 *  Parthian      kỵ cung +2 giáp
 *  Cranequins    (Imperial, civ có Mounted Crossbowman, thay Parthian Tactics) Mounted + Heavy Mounted Crossbowman +2 giáp xuyên, +1 giáp cận chiến (v377)
 *  Bloodlines    kỵ binh + kỵ cung +6 máu (AoE2: +20)
 *  Husbandry     kỵ binh + kỵ cung +10% tốc độ
 *  Yeomen        (Britons) cung thủ đi bộ + lính phóng lao (Skirmisher) +2 block tầm, tháp +2 sát thương
 *  Warwolf       (Britons) Trebuchet nổ rộng hơn 50%
 *  Yam Network   (Mongols, v233) kỵ binh + kỵ cung +5% tốc độ; Stable huấn luyện nhanh hơn 10% (Nomads cũ thành bonus civ ở Imperial Age)
 *  Drill         (Mongols) vũ khí Siege Workshop +50% tốc độ
 *  Ordonnance Companies (Franks) Mounted Crossbowman rẻ hơn 40% vàng (Bearded Axe đã bị bỏ)
 *  Chivalry      (Franks) Stable huấn luyện nhanh hơn 40%
 *  Greek Fire    (Byzantines) Fire Ship +1 tầm: mod chưa có tàu nên chưa có hiệu ứng
 *  Hoardings     (Castle, v124) Castle +20% máu (BuildingHealth)
 *  Sappers       (Castle, v124; Byzantines không có) dân làng đánh công trình mạnh hơn: dân làng chưa đánh công trình nên chỉ ghi nhận
 *  Conscription  (Imperial, v124) Barracks / Archery Range / Stable / Siege Workshop / Castle huấn luyện nhanh hơn 33% (OwnedBlockEntity.serverTick)
 *  Spies         (Imperial, v124) thấy tầm nhìn của kẻ địch (AllyVisionEvents); AoE2 tính 200 vàng mỗi dân địch, mod giá cố định 200 vàng
 *  Great Wall    (Chinese) tường và tháp +30% máu (BuildingHealth.maxHp)
 *  Rocketry      (Chinese) Scorpion + Rocket Cart +25% sát thương (SiegeAttackGoal); Lou Chuan chưa có trong mod
 *  Highlander    (Celts, thay Champion) đòn đánh thứ 3 đánh 2 lần, lần 2 = 50% sát thương (AoeUnitEntity.doHurtTarget / tick)
 *  Stronghold    (Celts) Castle và tháp bắn nhanh hơn 25% (BuildingDefense)
 *  Furor Celtica (Celts) vũ khí Siege Workshop +40% máu (MilTech.total)
 *  Logistica     (Byzantines) Cataphract gây sát thương lan (trample) 25% quanh mục tiêu
 */
public final class MilTech {
    private MilTech() {}

    public static final double BLOODLINES_HP = 6.0D;
    /** Drill Training (Villager): Militia gets +12 health, +1 armor. */
    public static final double DRILL_HP = 12.0D;
    /** Quick Charge (Nomad): nỏ bắn nhanh hơn 15% (RoN: -0,25s nạp). */
    public static final double QUICK_CHARGE_RATE = 0.15D;
    /** Multishot (Nomad): Pillager bắn 3 mũi, hai mũi phụ gây 60% sát thương. Maiming (Nomad): đòn đánh làm chậm 3 giây. */
    public static final double MULTISHOT_SIDE_DAMAGE = 0.6D;
    public static final int MAIMING_TICKS = 60;

    public static boolean militiaLine(String unit) {
        return switch (unit) {
            case "swordman", "axeman", "militia", "man_at_arms", "long_swordsman", "two_handed_swordsman", "champion", "highlander",
                 "raider", "axe_raider", "bearded_axeman", "great_axeman", "hirdman" -> true;
            default -> false;
        };
    }

    /** Giảm giá food khi huấn luyện `item` (Supplies đã bị bỏ ở bản 2025: luôn 0, giữ hàm cho chỗ gọi cũ). */
    public static int foodDiscount(String item, Set<String> techs) { return 0; }

    public static boolean mountedCrossbow(String unit) {
        return unit.equals("mounted_crossbowman") || unit.equals("heavy_mounted_crossbowman");
    }

    /** Ordonnance Companies (Franks): Mounted Crossbowman rẻ hơn 40% vàng. */
    public static int gold(String item, int gold, Set<String> techs) {
        return item.equals("mounted_crossbowman") && techs.contains("ordonnance_companies") ? Math.round(gold * 0.6F) : gold;
    }

    /** Giá thật sự của mục hàng đợi sau công nghệ của chủ ({food, wood, gold, stone, ticks}). */
    public static int[] cost(String item, Set<String> techs) {
        int[] c = QueueItems.cost(item);
        if (c == null) return null;
        c = c.clone();
        c[0] = Math.max(0, c[0] - foodDiscount(item, techs));
        c[2] = gold(item, c[2], techs);
        if (techs.contains("light_packs") && QueueItems.tech(item) == null) for (int i = 0; i < 3; i++) c[i] = Math.round(c[i] * 0.9F);   // Light Packs (Nomad): đơn vị rẻ hơn 10%
        if (techs.contains("rapid_training") && QueueItems.tech(item) == null) c[4] = Math.max(1, Math.round(c[4] * 0.8F));   // Rapid Training (Human): huấn luyện nhanh hơn 20%
        return c;
    }

    /** Giá sau công nghệ và nền văn minh: Chinese giảm 5% / 10% / 15% giá công nghệ (không tính lên Age) ở Feudal / Castle / Imperial. */
    public static int[] cost(String item, Set<String> techs, String civId, int age) {
        int[] c = cost(item, techs);
        if (c == null) return c;
        if (item.equals("villager")) c[2] = Math.round(com.aoe2mod.unit.Balance.villagerGold(civId) * (techs.contains("light_packs") ? 0.9F : 1.0F));   // v540: dân theo phe
        if ("franks".equals(civId) || "byzantines".equals(civId)) {
            Tech ft = QueueItems.tech(item);
            if (ft != null && "franks".equals(civId) && (ft.id().equals("horse_collar") || ft.id().equals("heavy_plow") || ft.id().equals("crop_rotation")))
                c[0] = 0;                                                  // Franks: tech Mill (nông nghiệp) không tốn thức ăn
            if (ft != null && "byzantines".equals(civId) && ft.isAge() && ft.id().equals("imperial_age"))
                for (int i = 0; i < 4; i++) c[i] = (int) Math.round(c[i] * 0.67D);   // Byzantines: lên Imperial Age rẻ hơn 33%
            return c;
        }
        if ("goths".equals(civId)) {                                   // Goths: bộ binh rẻ hơn theo Age; Loom nghiên cứu xong ngay
            Tech gt = QueueItems.tech(item);
            if (gt == null) {
                double m = civUnitMult(item, civId, age);
                if (item.equals("dromon")) m *= 0.9D;                     // v433 Goths: Dromon rẻ hơn 10%
                for (int i = 0; i < 3; i++) c[i] = (int) Math.round(c[i] * m);
            } else if (gt.id().equals("loom")) {
                c[4] = 1;
            }
            return c;
        }
        if ("vikings".equals(civId)) {                                 // v419 Vikings: tàu chiến rẻ hơn theo Age; Wheelbarrow / Hand Cart miễn phí
            Tech vt = QueueItems.tech(item);
            if (vt == null) {
                double m = vikingShipMult(item, age);
                for (int i = 0; i < 3; i++) c[i] = (int) Math.round(c[i] * m);
            } else if (vt.id().equals("wheelbarrow") || vt.id().equals("hand_cart")) {
                for (int i = 0; i < 4; i++) c[i] = 0;
                c[4] = 1;
            }
            return c;
        }
        if (!"chinese".equals(civId)) return c;
        Tech t = QueueItems.tech(item);
        if (t == null || t.isAge()) return c;
        double keep = age >= 3 ? 0.85D : age == 2 ? 0.90D : age == 1 ? 0.95D : 1.0D;
        for (int i = 0; i < 4; i++) c[i] = (int) Math.round(c[i] * keep);
        return c;
    }

    /** Giá thật sự phía client (đúng như server trừ tiền): đơn vị `id` hoặc công nghệ `Techs.PREFIX + id`; trả {food, wood, gold, stone, ticks}, null nếu không có. */
    public static int[] shown(String item, Set<String> techs, String civId, int age) {
        return cost(item, techs, civId, age);
    }

    /** Vikings: tàu chiến (không tính tàu cá / tàu vận tải) rẻ hơn 10% / 15% / 20% ở Feudal / Castle / Imperial. */
    public static double vikingShipMult(String unitId, int age) {
        for (com.aoe2mod.unit.UnitType u : com.aoe2mod.unit.UnitType.values()) {
            if (u.id.equals(unitId)) {
                boolean war = u.tags.contains("ship") && !u.tags.contains("ship_fishing") && !u.tags.contains("ship_transport");
                if (!war) return 1.0D;
                return age >= 3 ? 0.80D : age == 2 ? 0.85D : age == 1 ? 0.90D : 1.0D;
            }
        }
        return 1.0D;
    }

    /** Hệ số giá của civ cho một đơn vị (Goths: bộ binh -15% / -20% / -25% / -30% ở Dark / Feudal / Castle / Imperial). */
    public static double civUnitMult(String unitId, String civId, int age) {
        if (!"goths".equals(civId)) return 1.0D;
        for (com.aoe2mod.unit.UnitType u : com.aoe2mod.unit.UnitType.values()) {
            if (u.id.equals(unitId)) {
                if (!u.tags.contains("infantry")) return 1.0D;
                return age >= 3 ? 0.70D : age == 2 ? 0.75D : age == 1 ? 0.80D : 0.85D;
            }
        }
        return 1.0D;
    }

    /** Cộng thêm cho một lính: máu, tốc độ (phân số), giáp, tầm (block), tốc độ bắn (phân số), độ chụm. */
    /** armor = giáp xuyên; meleeArmor = giáp cận chiến. */
    public record Total(double hp, double speed, double armor, double range, double rate, double accuracy, double meleeArmor) {
        public static final Total NONE = new Total(0, 0, 0, 0, 0, 0, 0);
    }

    public static Total total(Set<String> t, String unit, Set<String> tags) {
        double hp = 0, speed = 0, armor = 0, range = 0, rate = 0, acc = 0, meleeArmor = 0;
        boolean inf = tags.contains("infantry"), cav = tags.contains("cavalry"), ca = tags.contains("cavalry_archer"),
                foot = tags.contains("foot_archer");
        if (militiaLine(unit) && t.contains("gambesons")) armor += 1.0D;
        if (unit.equals("militia") && t.contains("drill_training")) { hp += DRILL_HP; armor += 1.0D; meleeArmor += 1.0D; }   // Drill Training (Villager, Governor Center)
        if (inf && t.contains("squires")) speed += 0.10D;
        if ((unit.equals("pillager") || mountedCrossbow(unit)) && t.contains("quick_charge")) rate += QUICK_CHARGE_RATE;   // Quick Charge (Nomad)
        if ((foot || ca) && t.contains("thumb_ring")) { rate += 0.18D; acc += 0.5D; }
        if (ca && t.contains("parthian_tactics")) { armor += 2.0D; meleeArmor += 1.0D; }    // AoE2: +1 giáp cận chiến, +2 giáp xuyên
        if (cav && t.contains("beast_plating")) { armor += 1.0D; meleeArmor += 1.0D; }       // Beast Plating (Nomad): ngựa +1 giáp
        if ((unit.equals("hoglin") || unit.equals("hoglin_rider")) && t.contains("fungus_feed")) hp += 15.0D;    // Fungus Feed (Nether): +15 máu
        if (tags.contains("siege") && (t.contains("reinforced_frame") || t.contains("iron_bindings"))) hp += com.aoe2mod.unit.UnitType.byId(unit).health * 0.25D;   // Reinforced Frame (Human): +25% máu vũ khí công thành
        if ((cav || ca) && t.contains("fleet_hooves")) speed += 0.08D;      // Fleet Hooves (Nomad)
        if ((cav || ca) && t.contains("yam_network")) speed += 0.05D;    // Yam Network (Mongols)
        if ((foot || tags.contains("skirmisher")) && t.contains("yeomen")) range += 2.0D;   // v325: cả Skirmisher
        if (unit.equals("elite_throwing_axeman")) range += 3.0D;
        if (mountedCrossbow(unit) && t.contains("cranequins")) { armor += 2.0D; meleeArmor += 1.0D; }      // v377: Cranequins chỉ nâng giáp (như Parthian Tactics của Kỵ cung): +2 giáp xuyên, +1 giáp cận chiến   // không phải tech: Elite Throwing Axeman tầm 6 ô (thường 5 ô) theo Update 185872
        if (tags.contains("siege") && !tags.contains("siege_trebuchet") && t.contains("drill")) speed += 0.50D;
        if (tags.contains("siege") && t.contains("furor_celtica")) hp += com.aoe2mod.unit.UnitType.byId(unit).health * 0.40D;   // Furor Celtica: +40% máu cho vũ khí công thành
        return new Total(hp, speed, armor, range, rate, acc, meleeArmor);
    }
}

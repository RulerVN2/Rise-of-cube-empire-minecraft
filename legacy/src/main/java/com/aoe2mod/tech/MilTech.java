package com.aoe2mod.tech;

import java.util.Set;

/**
 * Military techs of Barracks / Archery Range / Stable and Castle unique techs (per AoE2 DE).
 * Values scaled down for Minecraft (soldier health ~1/3 of AoE2, 1 AoE2 tile ~ 2 blocks):
 *  (Supplies removed in the 2025 version: Militia line already cheap 50F 20G)
 *  Gambesons     Militia line +1 armour (AoE2: +1 pierce armour)
 *  Squires       infantry +10% speed
 *  Arson         (Feudal) infantry +2 damage to buildings (infantry can't attack buildings yet: recorded only)
 *  Thumb Ring    foot archers + cavalry archers fire 18% faster, perfect accuracy
 *  Parthian      cavalry archers +2 armour
 *  Cranequins    (Imperial, civs with Mounted Crossbowman, replaces Parthian Tactics) Mounted + Heavy Mounted Crossbowman +2 pierce, +1 melee armour (v377)
 *  Bloodlines    cavalry + cavalry archers +6 health (AoE2: +20)
 *  Husbandry     cavalry + cavalry archers +10% speed
 *  Yeomen        (Britons) foot archers + Skirmishers +2 block range, towers +2 damage
 *  Warwolf       (Britons) Trebuchet blast 50% wider
 *  Yam Network   (Mongols, v233) cavalry + cavalry archers +5% speed; Stable trains 10% faster (old Nomads became a civ bonus in Imperial Age)
 *  Drill         (Mongols) Siege Workshop weapons +50% speed
 *  Ordonnance Companies (Franks) Mounted Crossbowman 40% cheaper in gold (Bearded Axe removed)
 *  Chivalry      (Franks) Stable trains 40% faster
 *  Greek Fire    (Byzantines) Fire Ship +1 range: no ships yet so no effect
 *  Hoardings     (Castle, v124) Castle +20% health (BuildingHealth)
 *  Sappers       (Castle, v124; Byzantines lack) villagers hit buildings harder: villagers can't attack buildings yet so recorded only
 *  Conscription  (Imperial, v124) Barracks / Archery Range / Stable / Siege Workshop / Castle train 33% faster (OwnedBlockEntity.serverTick)
 *  Spies         (Imperial, v124) see the enemy's vision (AllyVisionEvents); AoE2 charges 200 gold per enemy villager, the mod a fixed 200 gold
 *  Great Wall    (Chinese) walls and towers +30% health (BuildingHealth.maxHp)
 *  Rocketry      (Chinese) Scorpion + Rocket Cart +25% damage (SiegeAttackGoal); Lou Chuan not in the mod yet
 *  Highlander    (Celts, replaces Champion) every 3rd attack hits twice, the second at 50% (AoeUnitEntity.doHurtTarget / tick)
 *  Stronghold    (Celts) Castle and towers fire 25% faster (BuildingDefense)
 *  Furor Celtica (Celts) Siege Workshop weapons +40% health (MilTech.total)
 *  Logistica     (Byzantines) Cataphract deals 25% trample damage around the target
 */
public final class MilTech {
    private MilTech() {}

    public static final double BLOODLINES_HP = 6.0D;
    /** Drill Training (Villager): Militia gets +12 health, +1 armor. */
    public static final double DRILL_HP = 12.0D;
    /** Quick Charge (Nomad): crossbows fire 15% faster (RoN: -0.25 s load). */
    public static final double QUICK_CHARGE_RATE = 0.15D;
    /** Multishot (Nomad): Pillager fires 3 bolts, the two extras at 60% damage. Maiming (Nomad): hits slow for 3 s. */
    public static final double MULTISHOT_SIDE_DAMAGE = 0.6D;
    public static final int MAIMING_TICKS = 60;

    public static boolean militiaLine(String unit) {
        return switch (unit) {
            case "swordman", "axeman", "militia", "man_at_arms", "long_swordsman", "two_handed_swordsman", "champion", "highlander",
                 "raider", "axe_raider", "bearded_axeman", "great_axeman", "hirdman" -> true;
            default -> false;
        };
    }

    /** Food discount when training `item` (Supplies removed in 2025: always 0, function kept for old callers). */
    public static int foodDiscount(String item, Set<String> techs) { return 0; }

    public static boolean mountedCrossbow(String unit) {
        return unit.equals("mounted_crossbowman") || unit.equals("heavy_mounted_crossbowman");
    }

    /** Ordonnance Companies (Franks): Mounted Crossbowman 40% cheaper gold. */
    public static int gold(String item, int gold, Set<String> techs) {
        return item.equals("mounted_crossbowman") && techs.contains("ordonnance_companies") ? Math.round(gold * 0.6F) : gold;
    }

    /** The queue item's real price after the owner's techs ({food, wood, gold, stone, ticks}). */
    public static int[] cost(String item, Set<String> techs) {
        int[] c = QueueItems.cost(item);
        if (c == null) return null;
        c = c.clone();
        c[0] = Math.max(0, c[0] - foodDiscount(item, techs));
        c[2] = gold(item, c[2], techs);
        if (techs.contains("light_packs") && QueueItems.tech(item) == null) for (int i = 0; i < 3; i++) c[i] = Math.round(c[i] * 0.9F);   // Light Packs (Nomad): units 10% cheaper
        if (techs.contains("rapid_training") && QueueItems.tech(item) == null) c[4] = Math.max(1, Math.round(c[4] * 0.8F));   // Rapid Training (Human): training 20% faster
        return c;
    }

    /** Price after techs and civ: Chinese 5% / 10% / 15% off tech prices (not Age ups) in Feudal / Castle / Imperial. */
    public static int[] cost(String item, Set<String> techs, String civId, int age) {
        int[] c = cost(item, techs);
        if (c == null) return c;
        if (item.equals("villager")) c[2] = Math.round(com.aoe2mod.unit.Balance.villagerGold(civId) * (techs.contains("light_packs") ? 0.9F : 1.0F));   // v540: villagers per faction
        if ("franks".equals(civId) || "byzantines".equals(civId)) {
            Tech ft = QueueItems.tech(item);
            if (ft != null && "franks".equals(civId) && (ft.id().equals("horse_collar") || ft.id().equals("heavy_plow") || ft.id().equals("crop_rotation")))
                c[0] = 0;                                                  // Franks: Mill techs (farming) cost no food
            if (ft != null && "byzantines".equals(civId) && ft.isAge() && ft.id().equals("imperial_age"))
                for (int i = 0; i < 4; i++) c[i] = (int) Math.round(c[i] * 0.67D);   // Byzantines: Imperial Age 33% cheaper
            return c;
        }
        if ("goths".equals(civId)) {                                   // Goths: infantry cheaper per Age; Loom researched instantly
            Tech gt = QueueItems.tech(item);
            if (gt == null) {
                double m = civUnitMult(item, civId, age);
                if (item.equals("dromon")) m *= 0.9D;                     // v433 Goths: Dromon 10% cheaper
                for (int i = 0; i < 3; i++) c[i] = (int) Math.round(c[i] * m);
            } else if (gt.id().equals("loom")) {
                c[4] = 1;
            }
            return c;
        }
        if ("vikings".equals(civId)) {                                 // v419 Vikings: warships cheaper per Age; Wheelbarrow / Hand Cart free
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

    /** The real client price (exactly what the server charges): unit `id` or tech `Techs.PREFIX + id`; returns {food, wood, gold, stone, ticks}, null if none. */
    public static int[] shown(String item, Set<String> techs, String civId, int age) {
        return cost(item, techs, civId, age);
    }

    /** Vikings: warships (not fishing / transport ships) 10% / 15% / 20% cheaper in Feudal / Castle / Imperial. */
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

    /** Civ price factor for a unit (Goths: infantry -15% / -20% / -25% / -30% in Dark / Feudal / Castle / Imperial). */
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

    /** Extra for a soldier: health, speed (fraction), armour, range (blocks), fire rate (fraction), accuracy. */
    /** armor = pierce armour; meleeArmor = melee armour. */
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
        if (ca && t.contains("parthian_tactics")) { armor += 2.0D; meleeArmor += 1.0D; }    // AoE2: +1 melee armour, +2 pierce armour
        if (cav && t.contains("beast_plating")) { armor += 1.0D; meleeArmor += 1.0D; }       // Beast Plating (Nomad): horse +1 armour
        if (unit.equals("hoglin") && t.contains("fungus_feed")) hp += 15.0D;    // Fungus Feed (Nether): +15 health
        if (tags.contains("siege") && (t.contains("reinforced_frame") || t.contains("iron_bindings"))) hp += com.aoe2mod.unit.UnitType.byId(unit).health * 0.25D;   // Reinforced Frame (Human): siege weapon health +25%
        if ((cav || ca) && t.contains("yam_network")) speed += 0.05D;    // Yam Network (Mongols)
        if ((foot || tags.contains("skirmisher")) && t.contains("yeomen")) range += 2.0D;   // v325: Skirmishers too
        if (unit.equals("elite_throwing_axeman")) range += 3.0D;
        if (mountedCrossbow(unit) && t.contains("cranequins")) { armor += 2.0D; meleeArmor += 1.0D; }      // v377: Cranequins only raises armour (like the Cavalry Archer's Parthian Tactics): +2 pierce, +1 melee   // not a tech: Elite Throwing Axeman range 6 (normally 5) per Update 185872
        if (tags.contains("siege") && !tags.contains("siege_trebuchet") && t.contains("drill")) speed += 0.50D;
        if (tags.contains("siege") && t.contains("furor_celtica")) hp += com.aoe2mod.unit.UnitType.byId(unit).health * 0.40D;   // Furor Celtica: +40% health for siege weapons
        return new Total(hp, speed, armor, range, rate, acc, meleeArmor);
    }
}

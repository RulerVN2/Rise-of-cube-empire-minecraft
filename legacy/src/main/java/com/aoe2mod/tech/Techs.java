package com.aoe2mod.tech;

import com.aoe2mod.economy.AreaKind;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tech list: Age ups and unit upgrades per AoE2 DE.
 * Price / time checked against aoe2techtree data.json (AoE2 DE). Effects are our own Minecraft balance.
 */
public final class Techs {
    public static final List<Tech> ALL = new ArrayList<>();
    /** Prefix of tech items in queues (to tell them from unit ids). */
    public static final String PREFIX = "tech:";

    private static void age(String id, int minAge, int toAge, int food, int wood, int gold, int seconds) {
        ALL.add(new Tech(id, AreaKind.TOWN_CENTER, minAge, food, wood, gold, 0, seconds * 20, null, null, null, toAge));
    }

    private static void up(AreaKind building, String to, int minAge, int food, int gold, int seconds, String requires, String from) {
        upw(building, to, minAge, food, 0, gold, seconds, requires, from);
    }

    /** Unit upgrade costs wood (Elite Skirmisher). */
    private static void upw(AreaKind building, String to, int minAge, int food, int wood, int gold, int seconds, String requires, String from) {
        ALL.add(new Tech(to, building, minAge, food, wood, gold, 0, seconds * 20, requires, from, to, 0));
    }

    /** Blacksmith techs: add stats, no unit change (from/to = null). */
    private static void smith(String id, int minAge, int food, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, AreaKind.BLACKSMITH, minAge, food, 0, gold, 0, seconds * 20, requires, null, null, 0));
    }

    /** University techs (no unit change). */
    private static void univ(String id, int minAge, int food, int wood, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, AreaKind.UNIVERSITY, minAge, food, wood, gold, 0, seconds * 20, requires, null, null, 0));
    }

    /** Market techs (no unit change): bonuses read by MarketData / TradeCartEntity. */
    private static void mkt(String id, int minAge, int food, int wood, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, AreaKind.MARKET, minAge, food, wood, gold, 0, seconds * 20, requires, null, null, 0));
    }

    /** Economy techs (no unit change): effects in EconBonuses (on villagers). */
    private static void eco(AreaKind building, String id, int minAge, int food, int wood, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, building, minAge, food, wood, gold, 0, seconds * 20, requires, null, null, 0));
    }

    /** Military / unique techs without unit change: effects in MilTech (prices from memory of AoE2 DE, UNVERIFIED). */
    private static void mil(AreaKind building, String id, int minAge, int food, int wood, int gold, int seconds, String requires) {
        ALL.add(new Tech(id, building, minAge, food, wood, gold, 0, seconds * 20, requires, null, null, 0));
    }

    static {
        // Tier up (3 tiers: Hamlet/Village/Kingdom for Human, Wanderers/Raiders' Camp/Warhorde for Nomad). Wood and gold only.
        // v896: each faction has its own techs, not shared (Human: Sharpened Axes / Deep Picks; Nomad: Tribal Axes / Tribal Picks, same effects in EconBonuses)
        eco(AreaKind.LUMBER_CAMP, "sharpened_axes", 0, 0, 250, 125, 60, null);
        eco(AreaKind.LUMBER_CAMP, "deep_picks", 0, 0, 250, 200, 60, null);       // v664: the Mining Camp merged into the Storage Pit (v548) so couldn't be researched before
        eco(AreaKind.LUMBER_CAMP, "tribal_axes", 0, 0, 250, 125, 60, null);      // Nomad (Illager)
        eco(AreaKind.LUMBER_CAMP, "tribal_picks", 0, 0, 250, 200, 60, null);
        // Human
        eco(AreaKind.TOWN_CENTER, "heavy_satchels", 0, 0, 250, 125, 60, null);
        // v806 (Villager, RoN): Golem Smithing unlocks Iron Golem at the Blacksmith; Resource Capacity like RoN (200 gold + 200 wood, 90s)
        eco(AreaKind.BLACKSMITH, "golem_smithing", 1, 0, 150, 200, 90, null);
        eco(AreaKind.TOWN_CENTER, "resource_capacity", 0, 0, 200, 200, 90, null);
        smith("blades", 1, 0, 250, 80, null);
        smith("plating", 1, 0, 250, 80, null);
        smith("gunpowder", 2, 0, 500, 120, null);        // v900: separate upgrade, no longer requires Blades (was hidden until Blades done)
        mil(AreaKind.SIEGE_WORKSHOP, "siege_ordnance", 2, 0, 500, 500, 120, null);
        eco(AreaKind.TOWN_CENTER, "civil_guard", 1, 0, 250, 250, 80, null);
        mil(AreaKind.BARRACKS, "rapid_training", 1, 0, 250, 250, 80, null);
        mil(AreaKind.SIEGE_WORKSHOP, "reinforced_frame", 1, 0, 375, 250, 90, null);
        // The Horde
        eco(AreaKind.LUMBER_CAMP, "rotwood_axes", 0, 0, 250, 125, 60, null);          // Rot Depot: Zombie Workers chop wood faster
        // v790 (like RoN, Laboratory = Ritual Circle): the unit can only be trained after research; RoN prices (food / wood / gold) converted to the mod's economy (NOT balanced)
        mil(AreaKind.KEEP, "ravager_cavalry", 1, 0, 200, 400, 140, null);              // v909 RoN Ravager Cavalry (400 food + 350 ore, 140 s): lets Pillagers and Evokers ride Ravagers (Illager Keep)
        mil(AreaKind.UNIVERSITY, "spider_jockeys", 1, 0, 250, 300, 100, null);          // RoN Spider Jockeys: unlocks Skeletons riding Spiders (riding mechanic)
        mil(AreaKind.UNIVERSITY, "husks", 1, 0, 0, 1000, 200, null);                   // RoN Husks: unlocks Husk at the Graveyard
        up(AreaKind.UNIVERSITY, "drowned", 1, 0, 1000, 200, null, "zombie");          // v815 RoN Drowned (500 food + 500 ore): every Zombie becomes a Drowned
        mil(AreaKind.UNIVERSITY, "silverfish", 1, 0, 300, 300, 120, null);              // v815 RoN Silverfish (300 wood + 300 ore): damaged buildings may release silverfish
        mil(AreaKind.SWAMP_NEST, "spider_webs", 1, 0, 300, 300, 140, null);            // v815 RoN Spider Webs (300 wood + 300 ore): Spin Webs ability
        mil(AreaKind.UNIVERSITY, "strays", 1, 0, 500, 500, 200, null);                  // RoN Strays: unlocks Stray at the Graveyard
        eco(AreaKind.TOWN_CENTER, "bone_housing", 1, 0, 375, 125, 80, null);          // +10 population (like Tent Expansion)
        // v804 (like RoN, Witch Hut): Healing / Water Potion must be researched to throw; Extended Lingering Potions lengthens pools from 5 to 10 s. RoN prices (wood / ore) converted to wood / gold.
        mil(AreaKind.WITCH_HUT, "lingering_potions", 0, 0, 250, 250, 140, null);
        mil(AreaKind.WITCH_HUT, "healing_potions", 0, 0, 350, 350, 180, null);
        mil(AreaKind.WITCH_HUT, "water_potions", 0, 0, 250, 250, 140, null);
        // Nether (v622): like RoN, each building's research unlocks a unit; Portal boosts gathering
        eco(AreaKind.PORTAL, "charred_axes", 0, 0, 250, 125, 60, null);          // Zombified Piglin chop wood +25%
        eco(AreaKind.PORTAL, "gilded_picks", 0, 0, 250, 200, 60, null);          // Zombified Piglin mine gold +25%
        mil(AreaKind.HOGLIN_STABLE, "hoglin_cavalry", 1, 0, 375, 250, 90, null);        // unlocks the Mount Hoglin button: Headhunter rides a Hoglin (RoN)
        mil(AreaKind.HOGLIN_STABLE, "fungus_feed", 1, 0, 300, 250, 80, null);           // v676: red mushroom: Hoglin and Hoglin Rider +15 health
        mil(AreaKind.FLAME_SPIRE, "ghast_summoning", 2, 0, 500, 375, 120, null);          // unlocks Ghast
        mil(AreaKind.FORTRESS, "wither_rites", 2, 0, 500, 500, 120, null);                // unlocks Wither Skeleton
        eco(AreaKind.NETHER_HOUSE, "nether_housing", 1, 0, 375, 125, 80, null);          // +10 population
        // v810 (RoN, Piglin): techs that unlock abilities for Nether; RoN prices converted to gold (= food + ore) and wood
        eco(AreaKind.PORTAL, "portal_capacity", 0, 0, 200, 200, 90, null);                 // Resource Capacity of the Civil Portal
        mil(AreaKind.BASTION, "brute_shields", 1, 0, 300, 300, 150, null);         // Brute raises a shield: standing still takes less projectile damage
        mil(AreaKind.BASTION, "cleaving_flails", 1, 0, 350, 350, 160, null);       // Marauder's hit spreads to 2 enemies beside the target
        mil(AreaKind.BASTION, "greedy_tridents", 1, 0, 350, 350, 160, null);       // Headhunter kills earn a bounty
        mil(AreaKind.BASALT_SPRINGS, "cube_magma", 1, 0, 0, 600, 140, null);              // Magma Cube burns enemies around its target
        mil(AreaKind.FORTRESS, "bloodlust", 1, 0, 250, 500, 150, null);                    // Piglin / Hoglin below half health: faster and stronger
        mil(AreaKind.FORTRESS, "soul_fireballs", 1, 0, 250, 250, 120, null);               // Ghast fireball: soul fire slows
        mil(AreaKind.WITHER_SHRINE, "fire_resistance", 1, 0, 125, 125, 60, null);               // Charred Bones: Wither Skeletons immune to normal fire
        mil(AreaKind.WITHER_SHRINE, "wither_clouds", 1, 0, 0, 600, 150, null);                  // A dying Wither Skeleton leaves a withering cloud
        mil(AreaKind.FLAME_SPIRE, "blaze_firewall", 1, 0, 300, 300, 140, null);            // Blaze rounds burn the group around the target
        // v810 (RoN, Horde): Mass Burials (Graveyard) and Slimy Conversion (Slime Pit)
        mil(AreaKind.BARRACKS, "mass_burial", 1, 0, 400, 400, 160, null);
        mil(AreaKind.SWAMP_NEST, "slime_conversion", 1, 0, 0, 600, 140, null);
        // v810 (Villager): RoN style enchants at the Library (University)
        mil(AreaKind.UNIVERSITY, "vigor", 1, 0, 250, 300, 90, null);                       // Vigor: casters' cooldowns 25% shorter
        mil(AreaKind.UNIVERSITY, "evoker_vexes", 1, 0, 0, 800, 120, null);                 // v814: RoN Evoker Vexes (500 food + 300 ore -> 800 gold, 120 s): Evokers auto-summon 3 vexes
        mil(AreaKind.UNIVERSITY, "zeal", 1, 0, 250, 300, 90, null);
        mil(AreaKind.UNIVERSITY, "arcane_focus", 1, 0, 250, 300, 90, null);                // v898: the Villager's Wizard cooldown 25% shorter (the Villager version of Vigor)
        mil(AreaKind.UNIVERSITY, "arcane_surge", 1, 0, 250, 300, 90, null);                // Wizard deals 25% more damage (the Villager version of Zeal)                        // Zeal: casters deal 25% more damage
        mil(AreaKind.UNIVERSITY, "breaching", 1, 0, 250, 300, 90, null);                   // Breaching: melee hits weaken enemy armour
        mil(AreaKind.UNIVERSITY, "fortifying", 1, 0, 250, 300, 90, null);                  // Fortifying: soldiers slowly build up absorption health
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
        // v898: compensation for Illager (balanced against similar Human techs: Siege Ordnance 500/500 +3, Reinforced Frame 375/250); v899: removed Raider's Hide and Fleet Hooves
        mil(AreaKind.SIEGE_WORKSHOP, "heavy_stones", 2, 0, 400, 400, 110, null);       // Mangonel +2 damage (+21% on 9.7): cheaper than Siege Ordnance since only the Illager's Mangonel gets it
        mil(AreaKind.SIEGE_WORKSHOP, "iron_bindings", 1, 0, 375, 250, 90, null);       // Ram / Mangonel +25% health, like Reinforced Frame
        mil(AreaKind.SIEGE_WORKSHOP, "plague_cloud", 1, 0, 300, 250, 90, null);        // v850 (The Horde): Corpse Wagon shots leave a poison cloud that hurts only enemies
        mil(AreaKind.BARRACKS, "plunder", 1, 0, 250, 375, 90, null);
        // v562: RoN style enchants (Library: Quick Charge / Maiming / Multishot), made Nomad Barracks techs. Sharpness already exists as Honed Axes.
        mil(AreaKind.BARRACKS, "quick_charge", 1, 0, 200, 250, 80, null);      // Pillager + Mounted Crossbowman fire 15% faster
        mil(AreaKind.BARRACKS, "maiming", 2, 0, 250, 375, 90, null);          // Axeman + Raider: hits slow
        mil(AreaKind.BARRACKS, "multishot", 2, 0, 375, 375, 100, "quick_charge");   // Pillager: fires 3 bolts
        eco(AreaKind.TOWN_CENTER, "light_packs", 1, 0, 250, 250, 80, null);
        // Barracks (price/time checked against aoe2techtree data.json)
        // Archery Range
        // Update 185872: Heavy Mounted Crossbowman, upgrade 1000F 650G 50s (per the fandom wiki)
        // Stable
        // Siege Workshop (price/time per aoe2techtree data.json): Ram -> Capped Ram -> Siege Ram, Mangonel -> Onager -> Siege Onager, Scorpion -> Heavy Scorpion
        // Blacksmith (price/time from memory of AoE2 DE, UNVERIFIED)
        // Castle: upgrade the unique unit to Elite (price/time per aoe2techtree data.json, Imperial Age)
        // Unique techs (Castle Age / Imperial Age) per civ: effects in MilTech
        // Franks (Update 185872, 09/2026): Bearded Axe removed, replaced by Ordonnance Companies; Chivalry 600W 500G (Imperial, 40s)
        // Chinese (data.json): Great Wall 400W 200S 40s (Castle) / Rocketry 1100F 900G 60s (Imperial)
        // Celts (data.json): Stronghold 250F 200G 30s (Castle) / Furor Celtica 750F 450G 50s (Imperial)
        // Shared Castle (v124; price/time per aoe2techtree data.json, Age from memory of AoE2 DE, UNVERIFIED): Byzantines lack Sappers
        
        // University (price/time per aoe2techtree data.json; Age and prerequisite techs from memory of AoE2 DE, UNVERIFIED)
        // v425 Navy (University; prices from memory of AoE2 DE, UNVERIFIED)
        // Market removed (v565): no more trade techs
        // Monastery (price/time per aoe2techtree data.json; effects scaled for Minecraft, see MonkTech)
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

    /** Buildings with a training/housing core (counted for the Age up requirement). */
    public static boolean isBuildingCore(AreaKind k) {
        return switch (k) {
            case LUMBER_CAMP, MINING_CAMP, MILL, TOWN_CENTER, BARRACKS, STABLE, HOUSE, BLACKSMITH, UNIVERSITY, MARKET, SIEGE_WORKSHOP, WITCH_HUT, CRYPT, SWAMP_NEST, PORTAL_MILITARY, HOGLIN_STABLE, BASTION, WITHER_SHRINE, BASALT_SPRINGS, FLAME_SPIRE, NETHER_HOUSE, PORTAL, PORTAL_BASIC -> true;     // v664: drop-off Portals and plain Portals also count for Age up requirements
            default -> false;
        };
    }

    /** Minimum Age to build a building (0 Dark ... 3 Imperial). */
    /** v791: Age system removed (like RoN: unlock via buildings and research); always 0, function kept for old code. */
    public static int buildingAge(AreaKind k) {
        return 0;
    }

    /** Building (finished) required first, per the AoE2 tech tree (from memory of DE, unverified); null if none. */
    public static AreaKind requiredBuilding(AreaKind k) {
        return switch (k) {
            case STABLE, CRYPT, SWAMP_NEST -> AreaKind.BARRACKS;
            case MARKET -> AreaKind.MILL;
            case SIEGE_WORKSHOP, IRON_GOLEM -> AreaKind.BLACKSMITH;
            case BASTION, HOGLIN_STABLE -> AreaKind.PORTAL_MILITARY;    // v941: Nether chain per RoN (Military Portal replaces Portal Basic): Bastion and Hoglin Stable need Military Portal
            case WITHER_SHRINE, BASALT_SPRINGS -> AreaKind.BASTION;    // Wither Shrine and Basalt Springs need Bastion
            case FLAME_SPIRE -> AreaKind.HOGLIN_STABLE;                // Flame Spire needs Hoglin Stable
            case FORTRESS -> AreaKind.FLAME_SPIRE;                     // Fortress needs Flame Spire (+ Bastion, see extraBuildings)
            case KEEP -> AreaKind.UNIVERSITY;                       // v838: The Horde Stronghold needs a finished Laboratory (RoN asks for 3 of Laboratory / Spider Lair / Dungeon / Slime Pit)
            default -> null;
        };
    }

    /** v890: extra required buildings (besides requiredBuilding), per civ. Villager Castle (RoN: Witch Hut + Blacksmith + Arcane Tower; mod: Witch Hut is Horde only so use Barracks + Blacksmith + University). */
    public static java.util.List<AreaKind> extraBuildings(AreaKind k, String civ) {
        if (k == AreaKind.KEEP && ("human".equals(civ) || "nomad".equals(civ))) return java.util.List.of(AreaKind.BARRACKS, AreaKind.BLACKSMITH);
        if (k == AreaKind.FORTRESS) return java.util.List.of(AreaKind.BASTION);                 // v941: RoN needs Basalt Springs or Wither Shrine, both need Bastion
        return java.util.List.of();
    }

    /** University tech required before building this (tower upgrades); null if none. Same ids as Building: "guard_tower", "keep", "bombard_tower". */
    public static String requiredTech(AreaKind k) {
        return switch (k) {
            case GUARD_TOWER -> "guard_tower";
            case IRON_GOLEM -> "golem_smithing";
            case FORTIFIED_WALL -> "fortified_wall";
            default -> null;
        };
    }

    /**
     * Building requirement to reach Age `toAge`: at least 2 different building TYPES of the previous Age
     * (or all types if that Age has fewer than 2: currently Castle Age only has University). Town Center doesn't count.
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

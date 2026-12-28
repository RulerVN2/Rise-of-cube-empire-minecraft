package com.aoe2mod.economy;

import java.util.List;

/** A training item: price (food, wood, gold, stone) and time (ticks). Price/time per AoE2 (base age; minAge: 0 Dark ... 3 Imperial, upgrades swap units in Techs). */
public record TrainRecipe(String id, int food, int wood, int gold, int stone, int ticks, int minAge) {
    /** v538: no more provisions (all 3 factions use only wood + gold): the old food part of prices added to wood. */
    public TrainRecipe {
        wood += food + stone;   // v548: no more stone
        food = 0;
        stone = 0;
        minAge = 0;             // v791: the Age system removed: everything trainable at once (only buildings / research required)
    }

    /** v540: price / time / age from the balance table (unit/Balance). */
    private static TrainRecipe b(String id) {
        var s = com.aoe2mod.unit.Balance.of(id);
        return new TrainRecipe(id, 0, s.wood(), s.gold(), 0, s.ticks(), s.age());
    }

    public static final List<TrainRecipe> TOWN_CENTER = List.of(
            new TrainRecipe("villager", 0, 0, 50, 0, 400, 0), b("wolf"), b("strider"), b("baby_hoglin"), b("bat"));   // v621: Nether: Central Portal trains Laborer + Grunt (like RoN)                      // prices per faction in MilTech (Peasant 75 / Slave 60 / Zombie Worker 50)
    public static final List<TrainRecipe> BARRACKS = List.of(
            b("swordman"), b("ashigaru"), b("field_medic"),  // Human (v913: Rocket Soldier moved to the War Workshop); v928: tier 1 -> 2, support last
            b("raider"), b("axeman"), b("pillager"),            // Nomad (v789: Evoker at the Shaman Hut); v928: ordered by cost
            b("zombie"), b("husk"), b("skeleton_archer"), b("stray"), b("zoglin"), b("stray_goat"));                                      // The Horde (v928: ordered by cost)
    /** v621: like RoN, the Military Portal trains most Nether troops. */
    public static final List<TrainRecipe> PORTAL_MILITARY = List.of(b("piglin_grunt"), b("piglin_headhunter"),                                   // tier 1: only needs the Military Portal
            b("piglin_brute"), b("piglin_marksman"), b("hoglin"), b("blaze"), b("magma_cube"),                                                     // tier 2 (v940: ordered by tier, then price)
            b("marauder"), b("wither_skeleton"), b("ghast"));                                                                                      // tier 3
    /** v818/v820: Keep-type building: the Horde Stronghold trains Bonecrack Crawler + Flittermass Swarm, the Villager Castle trains the Boomhand Gunner (Civ lists filter per faction); Illager Great Outpost trains nothing. */
    public static final List<TrainRecipe> STRONGHOLD = List.of(b("bonecrack_crawler"), b("flittermass_swarm"), b("boomhand_gunner"), b("nordic_troops"), b("ravager"), b("war_bear"));      // v928: by tier (Illager: Nordic Troops, Ravager, War Bear)      // v907 Nordic Troops; v904: Illager Woodland Mansion trains the War Bear
    /** v826: the Fortress trains the Gilded Tusker (Nether's Ballista); the Military Portal keeps exactly RoN's troops (+ the mod's Marksman). */
    public static final List<TrainRecipe> FORTRESS = List.of(b("gilded_tusker"), b("lava_tank"));
    /** v815: RoN Witherborn (hero) at the Wither Shrine. */
    public static final List<TrainRecipe> WITHER_SHRINE = List.of(b("witherborn"));
    public static final List<TrainRecipe> CRYPT = List.of(b("phantom"), b("zombie_brute"));
    public static final List<TrainRecipe> WITCH_HUT = List.of(b("witch"));
    public static final List<TrainRecipe> SWAMP_NEST = List.of(b("slime"), b("spider"), b("cave_spider"));      // v770: Creeper moved to The Horde's Siege Workshop (Dungeon), with the Corpse Wagon
    public static final List<TrainRecipe> STABLE = List.of(b("llama"), b("knight"), b("mounted_crossbowman"), b("camel_rider"));      // v928: Villager Llama -> Cavalry, Illager Provoker -> Camel Rider
    public static final List<TrainRecipe> MARKET = List.of(
            new TrainRecipe("trade_cart", 0, 100, 50, 0, 500, 1));
    /** v789: Illager: the Shaman Hut (University) trains the Evoker (was War Camp). RoN's Evoker isn't in the mod yet, Evoker is the stand-in. */
    public static final List<TrainRecipe> UNIVERSITY = List.of(b("wizard"), b("windcaller"), b("evoker"));      // v928: by cost
    /** v817 (like RoN): the Iron Golem is no longer trained at the Blacksmith but built as a small building (Building.IRON_GOLEM_BUILDING); the Blacksmith only researches. */
    public static final List<TrainRecipe> BLACKSMITH = List.of();
    public static final List<TrainRecipe> SIEGE_WORKSHOP = List.of(b("rocket_soldier"), b("gyrodyne"), b("bombard_cannon"), b("mounted_catapult"), b("airship"), b("creeper"), b("corpse_wagon"));      // v928/v929: by Warcraft 3 style tier inside each faction (Villager, Illager, Horde)

    /** Items of a building type (empty if it can't train). */
    public static List<TrainRecipe> forKind(AreaKind kind) {
        return switch (kind) {
            case TOWN_CENTER -> TOWN_CENTER;
            case BARRACKS -> BARRACKS;
            case STABLE -> STABLE;
            case PORTAL_MILITARY -> PORTAL_MILITARY;
            case CRYPT -> CRYPT;
            case WITCH_HUT -> WITCH_HUT;
            case SWAMP_NEST -> SWAMP_NEST;
            case MARKET -> MARKET;
            case SIEGE_WORKSHOP -> SIEGE_WORKSHOP;
            case BLACKSMITH -> BLACKSMITH;
            case UNIVERSITY -> UNIVERSITY;
            case WITHER_SHRINE -> WITHER_SHRINE;
            case FORTRESS -> FORTRESS;
            case KEEP -> STRONGHOLD;
            default -> List.of();
        };
    }

    public static boolean trains(AreaKind kind) { return !forKind(kind).isEmpty(); }

    /** Does this item at this building need unresearched tech (Huskarl at Barracks needs Anarchy)? true = locked, hidden / refused. */
    public static boolean needsTech(AreaKind kind, String id, java.util.Set<String> techs) {
        if (kind == AreaKind.PORTAL_MILITARY) {                                           // v622: RoN: each research building unlocks a unit
            if (id.equals("ghast")) return !techs.contains("ghast_summoning");
            if (id.equals("wither_skeleton")) return !techs.contains("wither_rites");
        }
        if (kind == AreaKind.BARRACKS && id.equals("husk")) return !techs.contains("husks");          // v790 (like RoN, Horde): Husk and Stray only trainable after research at the Ritual Circle
        if (kind == AreaKind.BARRACKS && (id.equals("stray") || id.equals("stray_goat"))) return !techs.contains("strays");
        return kind == AreaKind.BARRACKS && id.equals("huskarl") && !techs.contains("anarchy");
    }

    /**
     * v937 / v938 (Warcraft 3 style): the side building required to train this item; null = none.
     * Basic ranged troops at Barracks (Musketeer, Pillager, Skeleton Archer) need a Blacksmith (Blacksmith / Forge Tent / Bone Pit); Field Medic needs a University;
     * tier 3 units (Cavalry, Camel Rider, Cannon, Gyrodyne, Zombie Brute) need a Keep (Castle / Woodland Mansion / Stronghold).
     */
    @javax.annotation.Nullable
    public static AreaKind requiredBuilding(AreaKind kind, String id) {
        if (kind == AreaKind.BARRACKS) {
            if (id.equals("ashigaru") || id.equals("pillager") || id.equals("skeleton_archer")) return AreaKind.BLACKSMITH;
            if (id.equals("field_medic")) return AreaKind.UNIVERSITY;
        }
        if (kind == AreaKind.STABLE && (id.equals("knight") || id.equals("camel_rider"))) return AreaKind.KEEP;
        if (kind == AreaKind.SIEGE_WORKSHOP && (id.equals("bombard_cannon") || id.equals("gyrodyne"))) return AreaKind.KEEP;
        if (kind == AreaKind.CRYPT && id.equals("zombie_brute")) return AreaKind.KEEP;
        if (kind == AreaKind.PORTAL_MILITARY) {                                           // v940: Nether per RoN: each big unit needs its own building (Marksman needs a Bastion like other factions' ranged rule)
            switch (id) {
                case "piglin_marksman", "marauder" -> { return AreaKind.BASTION; }
                case "hoglin" -> { return AreaKind.HOGLIN_STABLE; }
                case "blaze" -> { return AreaKind.FLAME_SPIRE; }
                case "magma_cube" -> { return AreaKind.BASALT_SPRINGS; }
                case "ghast" -> { return AreaKind.FORTRESS; }              // plus the Ghast Summoning tech at the Flame Spire
                case "wither_skeleton" -> { return AreaKind.WITHER_SHRINE; }   // plus the Wither Rites tech at the Fortress
                default -> { return null; }
            }
        }
        return null;
    }

    /** true = locked because the owner lacks the required side building (see requiredBuilding). */
    public static boolean needsBuilding(AreaKind kind, String id, java.util.Map<String, Integer> owned) {
        AreaKind need = requiredBuilding(kind, id);
        return need != null && owned.getOrDefault(need.id, 0) <= 0;
    }

    /** v433: max units at once (alive + queued at this building) of an item; 0 = unlimited. Scara (Franks): 6. */
    public static int maxAlive(String id) { return id.equals("scara") ? 6 : id.equals("witherborn") ? 1 : id.equals("bonecrack_crawler") ? 4 : id.equals("flittermass_swarm") ? 2 : id.equals("boomhand_gunner") ? 3 : id.equals("war_bear") ? 5 : 0; }

    /** Items only for one civ at this building type (Byzantines: the Monastery trains Spearman). */
    public static boolean civBlocked(AreaKind kind, String id, String civId) {
        return false;
    }

    /** Has a control panel (training or research): Town Center, Barracks, Archery Range, Stable, Blacksmith. */
    public static boolean usable(AreaKind kind) { return trains(kind) || !com.aoe2mod.tech.Techs.forBuilding(kind).isEmpty() || kind == AreaKind.PORTAL_BASIC; }   // v665: the plain Portal is selectable (convert button)

    /** Find an item by id in any building (used for refunds / spawning units). */
    public static TrainRecipe byId(String id) {
        for (AreaKind k : AreaKind.values()) {
            for (TrainRecipe r : forKind(k)) if (r.id().equals(id)) return r;
        }
        return null;
    }

    /** Find an item by id only in the given building type's list. */
    public static TrainRecipe byId(AreaKind kind, String id) {
        for (TrainRecipe r : forKind(kind)) if (r.id().equals(id)) return r;
        return null;
    }
}

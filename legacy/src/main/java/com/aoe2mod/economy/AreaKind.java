package com.aoe2mod.economy;

/** Economy marker blocks: 4 kinds of Work Area (marking work zones) and resource drop-offs. */
public enum AreaKind {
    LUMBER("lumber_area", "Lumber Area"),
    FARM("farm_area", "Farm Area"),
    GOLD("gold_area", "Gold Mining Area"),
    STONE("stone_area", "Stone Quarry Area"),
    HUNT("hunt_area", "Hunting Area"),
    FISH("fish_area", "Fishing Area"),
    DROP_OFF("drop_off", "Drop-off Post"),
    // core of a real building (made by a Construction Site, no item)
    LUMBER_CAMP("lumber_camp_core", "Lumber Camp Stockpile", false),
    MINING_CAMP("mining_camp_core", "Mining Camp Stockpile", false),
    MILL("mill_core", "Mill Stockpile", false),
    TOWN_CENTER("town_center_core", "Town Center Stockpile", false),
    // military training building: the core is the "training stand" (right click opens the training panel)
    BARRACKS("barracks_core", "Barracks Training Post", false),
    STABLE("stable_core", "Stable Training Post", false),
    // house: adds housing (population)
    HOUSE("house_core", "House Hearth", false),
    // blacksmith: research only (no training)
    BLACKSMITH("blacksmith_core", "Blacksmith Forge", false),
    // university (Castle Age): research only
    UNIVERSITY("university_core", "University Lectern", false),
    // market: trade resources, tribute, trade carts, market techs
    MARKET("market_core", "Market Stall", false),
    // monastery (Castle Age): trains Monks, researches monastery techs
    // siege workshop (Castle Age): trains Battering Ram, Mangonel, Scorpion
    // Xenon hospital (Byzantines, Feudal Age): slowly heals own troops standing around, trains Skirmisher
    SIEGE_WORKSHOP("siege_workshop_core", "Siege Workshop Assembly Post", false),
    // castle (Castle Age): trains Trebuchet + the civ's unique unit, shoots enemies itself
    // watch tower line: shoots enemies in range itself (Bombard Tower fires cannonballs)
    WATCH_TOWER("watch_tower_core", "Watch Tower Beacon", false),
    GUARD_TOWER("guard_tower_core", "Guard Tower Beacon", false),
    KEEP("keep_core", "Keep Beacon", false),
    DARK_TOWER("dark_tower_core", "Dark Tower Beacon", false),                       // v633: the Nether's defence tower (RoN name: Bastion)
    // wall (one 2x2 block segment = 1 AoE2 tile), drag to place a row
    PALISADE_WALL("palisade_wall_core", "Palisade Wall Post", false),
    STONE_WALL("stone_wall_core", "Stone Wall Block", false),
    FORTIFIED_WALL("fortified_wall_core", "Fortified Wall Block", false),
    // gate (v125): opens for own / allied troops, closes when enemies approach (see building/GateLogic)
    PALISADE_GATE("palisade_gate_core", "Palisade Gate Post", false),
    STONE_GATE("stone_gate_core", "Stone Gate Post", false),
    // The Horde: the faction's own training buildings (Witch Hut / Crypt / Swamp Nest)
    WITCH_HUT("witch_hut_core", "Witch Hut Cauldron", false),
    CRYPT("crypt_core", "Crypt Training Post", false),
    SWAMP_NEST("swamp_nest_core", "Swamp Nest Training Post", false),
    // bridge (v612): spans water / gaps, shared by Villager and Illager
    BRIDGE("bridge_core", "Bridge Deck", false),
    // v617: the Nether's small Portal: wood + gold drop-off
    PORTAL("portal_core", "Nether Storehouse", false),      // v670: renamed to avoid confusion with other Portals
    // v621: Nether: Military Portal (trains all troops like RoN) and Fortress (research)
    PORTAL_MILITARY("portal_military_core", "Military Portal", false),
    FORTRESS("fortress_core", "Nether Fortress", false),
    HOGLIN_STABLE("hoglin_stable_core", "Hoglin Stable", false),
    BASTION("bastion_core", "Bastion", false),
    WITHER_SHRINE("wither_shrine_core", "Wither Shrine", false),
    BASALT_SPRINGS("basalt_springs_core", "Basalt Springs", false),
    IRON_GOLEM("iron_golem_core", "Iron Golem", false),                                   // v817: like RoN, a small building that turns into an Iron Golem when built
    FLAME_SPIRE("flame_spire_core", "Flame Spire", false),
    NETHER_HOUSE("nether_house_core", "Nether House", false),
    // v664: plain portal (type not chosen) like RoN's Basic Portal
    PORTAL_BASIC("portal_basic_core", "Basic Portal", false);
    // dock (v414): builds ships, placed at the water's edge (pier over water)

    /** Gates (Palisade Gate / Stone Gate). */
    public boolean isGate() { return this == PALISADE_GATE || this == STONE_GATE; }

    /** Wall segments (Palisade / Stone Wall). */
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

    /** Buildings that shoot enemies in range themselves (Castle and the tower line). */
    public boolean defends() {
        return this == TOWN_CENTER || this == WATCH_TOWER || this == GUARD_TOWER || this == KEEP || this == DARK_TOWER;
    }

    /** Housing (population) this building adds once built. */
    public int housing() {
        return switch (this) {
            case TOWN_CENTER -> 10;           // v887: per RoN (Town Centre / Villager House / Haunted House all +10); units take 1-4 slots
            case HOUSE -> 10;
            case PORTAL_BASIC -> 10;          // Nether houses (RoN: Civilian/Pocket Portal +15, Central Portal +10)
            default -> 0;
        };
    }

    /** Buildings beside which a Villager can build farms (Mill, Town Center). */
    public boolean hostsFarms() { return this == MILL || this == TOWN_CENTER; }

    /** Which resource type this drop-off accepts. */
    public boolean accepts(ResourceType type) {
        return switch (this) {
            case DROP_OFF, TOWN_CENTER -> true;
            case PORTAL -> type == ResourceType.WOOD || type == ResourceType.GOLD;
            case LUMBER_CAMP -> type == ResourceType.WOOD || type == ResourceType.GOLD;   // v548: Storage Pit takes both wood and gold
            case MINING_CAMP -> type == ResourceType.GOLD;
            case MILL -> type == ResourceType.FOOD;
            default -> false;
        };
    }
}

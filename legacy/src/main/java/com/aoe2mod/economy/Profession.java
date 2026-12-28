package com.aoe2mod.economy;

/** Villager jobs. resource = resource gathered, area = matching Work Area block type. */
public enum Profession {
    IDLE(null, null),
    LUMBERJACK(ResourceType.WOOD, AreaKind.LUMBER),
    FARMER(ResourceType.FOOD, AreaKind.FARM),
    GOLD_MINER(ResourceType.GOLD, AreaKind.GOLD),
    STONE_MINER(ResourceType.STONE, AreaKind.STONE),
    HUNTER(ResourceType.FOOD, AreaKind.HUNT),
    FISHER(ResourceType.FOOD, AreaKind.FISH);

    public final ResourceType resource;
    public final AreaKind area;

    Profession(ResourceType resource, AreaKind area) {
        this.resource = resource;
        this.area = area;
    }

    public String key() { return name().toLowerCase(java.util.Locale.ROOT); }

    public Profession next() { Profession p = values()[(ordinal() + 1) % values().length]; return p == STONE_MINER ? p.next() : p; }   // v548: removed the stone miner job

    public static Profession byOrdinal(int i) { return values()[Math.floorMod(i, values().length)]; }
}

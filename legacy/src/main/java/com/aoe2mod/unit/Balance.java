package com.aoe2mod.unit;

import java.util.HashMap;
import java.util.Map;

/**
 * Balance table of 3 factions (v540), the single source for price, housing, health, speed, damage, attack rate, range, armour.
 * v911: damage computed like RoN (see armorPoints / armorFactor below), no more Warcraft 3 table.
 * Minecraft scale: health ~ Warcraft 3 / 16, damage ~ / 6, attack rate = seconds x 20 ticks. Hand-set + rough simulation, NOT balanced through real play.
 * Units not in the table (old AoE2 line) keep the old mechanics.
 */
public final class Balance {
    private Balance() {}

    public enum Atk { NORMAL, PIERCE, SIEGE, MAGIC }

    public enum Arm { LIGHT, MEDIUM, HEAVY, FORTIFIED, UNARMORED }

    /**
     * v911: damage like Reign of Nether. No attack type x armour type table, no counter bonuses.
     * Damage = base x (1 - Minecraft style armour%) x (1 - ranged resistance for projectiles); magic ignores armour.
     * The old "armour type" is only used to convert into Minecraft armour points when creating soldiers.
     */
    public static double armorPoints(Stat s) {
        double base = switch (s.arm()) { case LIGHT, UNARMORED -> 0.0D; case MEDIUM -> 2.0D; case HEAVY -> 6.0D; case FORTIFIED -> 10.0D; };
        return base + 2.0D * s.armor();
    }

    /** Ranged damage resistance (RoN's RANGED_DAMAGE_RESIST): heavy soldiers take arrows better. */
    public static double rangedResist(Stat s) {
        return switch (s.arm()) { case HEAVY -> 0.15D; case FORTIFIED -> 0.30D; default -> 0.0D; };
    }

    /** Damage fraction left after armour, exactly the vanilla formula RoN uses (CombatRules.getDamageAfterAbsorb(1, armour, toughness)). */
    public static double armorFactor(double armor, double toughness) {
        return net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(1.0F, (float) Math.max(0.0D, armor), (float) toughness);
    }

    /**
     * gold, wood: price; pop: housing; ticks: train time; age: minimum age (0..2);
     * hp, speed (MOVEMENT_SPEED attribute); atk, dmg, cd (ticks between hits), range (0 = melee); arm, armor (points).
     */
    public record Stat(int gold, int wood, int pop, int ticks, int age, double hp, double speed,
                       Atk atk, double dmg, int cd, float range, Arm arm, double armor) {}

    private static final Map<String, Stat> T = new HashMap<>();

    private static void s(String id, int gold, int wood, int pop, int sec, int age, double hp, double speed,
                          Atk atk, double dmg, int cd, float range, Arm arm, double armor) {
        T.put(id, new Stat(gold, wood, pop, sec * 20, age, hp, speed, atk, dmg, cd, range, arm, armor));
    }

    static {
        // ---- Human (Alliance): tough, thick armour, quality; expensive, high housing
        s("swordman",       100,  20, 2, 20, 0, 30, 0.27, Atk.NORMAL, 2.4, 27, 0,  Arm.HEAVY, 2);
        s("militia",          30, 0, 1, 15, 0, 30, 0.28, Atk.NORMAL, 3.0, 27, 0,  Arm.MEDIUM, 0);   // v786: like RoN (30 HP, 3 damage, 0.28 speed); only exists when villagers are called up
        s("ashigaru",       140, 45, 3, 26, 0, 32, 0.27, Atk.PIERCE, 4.0, 30, 20, Arm.MEDIUM, 0);    // Musketeer
        s("knight",         155, 60, 4, 30, 2, 46, 0.32, Atk.NORMAL, 4.6, 28, 0,  Arm.HEAVY, 4);     // Cavalry
        s("rocket_soldier", 115, 80, 3, 30, 1, 22, 0.26, Atk.SIEGE,  7.5, 70, 26, Arm.MEDIUM, 0);    // Rocket Soldier (Blunderbuss MusketMod)
        s("field_medic", 90, 10, 2, 28, 1, 22, 0.25, Atk.MAGIC,  1.6, 40, 0,  Arm.UNARMORED, 0);
        s("iron_golem", 160, 50, 4, 45, 2, 120, 0.22, Atk.NORMAL, 10.0, 50, 0,  Arm.HEAVY, 0);   // v817: like RoN (120 HP, 10 damage, 0.4 attacks/s, speed 0.22, no armour)
        // ---- Nomad: fast, long range, thin armour; cheaper, more wood
        s("axeman",         85, 20, 2, 24, 0, 29, 0.28, Atk.NORMAL, 2.6, 26, 0,  Arm.MEDIUM, 1);
        s("raider", 80, 15, 2, 20, 0, 24, 0.32, Atk.NORMAL, 2.3, 24, 0,  Arm.LIGHT, 1);
        s("pillager", 65, 80, 2, 32, 0, 19, 0.27, Atk.PIERCE, 3.4, 30, 22, Arm.MEDIUM, 0);
        s("mounted_crossbowman", 100, 40, 3, 28, 1, 26, 0.32, Atk.PIERCE, 2.9, 30, 20, Arm.MEDIUM, 0);
        s("wizard",         105, 40, 3, 32, 1, 28, 0.26, Atk.MAGIC,  3.2, 50, 20, Arm.UNARMORED, 0);   // v795: Villager caster (Academy): ranged magic, strong against heavy armour
        s("windcaller",     110, 50, 3, 35, 1, 32, 0.28, Atk.MAGIC,  3.6, 60, 22, Arm.UNARMORED, 0);   // v793: RoN Windcaller (illusioner-style caster): slow magic bolts that push the target back
        s("evoker",       130, 60, 3, 35, 1, 40, 0.25, Atk.MAGIC,  3.0, 160, 10, Arm.UNARMORED, 0);   // v814: pure RoN Evoker (Shaman Hut): 40 HP, fangs line (range 10) / circle (close), 8 s cycle as RoN; no healing
        // ---- The Horde: cheap swarm, low health, 1 housing; Zombie Brute is the tank
        s("zombie",          50, 0, 1, 18, 0, 13, 0.25, Atk.NORMAL, 1.3, 22, 0,  Arm.MEDIUM, 0);   // Horde tier 1 (Barracks), vanilla Zombie
        s("drowned",         50, 0, 1, 18, 0, 13, 0.25, Atk.NORMAL, 1.3, 22, 0,  Arm.MEDIUM, 0);   // v815 RoN Drowned (= Zombie stats; Drowned research)
        s("zoglin",         80, 20, 2, 25, 1, 26, 0.33, Atk.NORMAL, 3.0, 29, 0,  Arm.MEDIUM, 0);   // v815 RoN Zoglin (100 food + 40 ore), Graveyard
        s("silverfish",      25, 0, 0, 1, 0, 3.3, 0.25, Atk.NORMAL, 0.9, 26, 0, Arm.LIGHT, 0);     // v815 RoN Silverfish (spawned by the Silverfish research, 10 s life)
        s("husk",            50, 10, 1, 18, 0, 16, 0.26, Atk.NORMAL, 1.5, 22, 0,  Arm.HEAVY, 0);
        s("skeleton_archer", 30, 45, 1, 18, 0, 11, 0.28, Atk.PIERCE, 2.0, 28, 20, Arm.MEDIUM, 0);
        s("stray",           30, 45, 1, 18, 1, 13, 0.28, Atk.PIERCE, 1.8, 28, 20, Arm.MEDIUM, 0);   // v632: cold Skeleton, slowing shots (StrayEvents), from Age 1
        s("stray_goat",      60, 45, 2, 28, 1, 20, 0.33, Atk.PIERCE, 1.8, 28, 20, Arm.MEDIUM, 0);   // v792: Stray on a goat: faster, sturdier Stray (same slowing arrows); opens after the Strays research
        s("zombie_brute",   105, 40, 3, 35, 2, 40, 0.22, Atk.NORMAL, 3.6, 36, 0,  Arm.HEAVY, 2);
        s("boomhand_gunner", 210, 110, 4, 45, 2, 42, 0.27, Atk.SIEGE, 2.3, 90, 10, Arm.HEAVY, 1);   // v820 Villager Castle (max 3): 5 fire-charge pellets per blast (dmg is per pellet, x1.9 point-blank to x0.3 at 9 blocks), x2.2 shot damage vs buildings from ~13 blocks
        s("bonecrack_crawler", 125, 50, 3, 32, 1, 34, 0.35, Atk.NORMAL, 4.2, 22, 0,  Arm.LIGHT, 0);    // v818 Stronghold (max 4): fast flanker, Scream slows enemies around it
        s("flittermass_swarm", 115, 60, 4, 40, 2, 45, 0.24, Atk.NORMAL, 2.4, 16, 0,  Arm.MEDIUM, 0);   // v818 Stronghold (max 2): fast bites that heal it (Siphon), Bat Swarm withers an area
        s("witch",           100, 70, 3, 35, 1, 40, 0.25, Atk.MAGIC,  1.8, 32, 8, Arm.UNARMORED, 0);   // v804 like RoN: 90 food+90 wood+90 ore, 35 s, population 3, 40 health, throw range 8, 60% magic resist
        // tamed beasts (Swamp Nest): see game/HordeMonsters
        s("slime", 70, 50, 2, 25, 0, 50, 0.25, Atk.NORMAL, 4.0, 40, 0,  Arm.MEDIUM, 0);   // v823 RoN SlimeUnit: size 2 = 50 HP, 2 damage per size every 2 s (sizes 1..6: 15 / 50 / 90 / 135 / 180 / 225 HP)     // splits into 3 small Slimes on death
        s("slime_small",      0,  0, 0, 1,  0, 15, 0.25, Atk.NORMAL, 2.0, 40, 0,  Arm.LIGHT, 0);      // v823 RoN size 1 Slime: 15 HP, 2 damage; no housing      // not trainable, no housing
        s("spider",         70, 20, 2, 25, 0, 22, 0.33, Atk.NORMAL, 2.2, 22, 0,  Arm.LIGHT, 1);      // fast, harassing
        s("elf_warden",     80, 20, 2, 20, 0, 26, 0.28, Atk.NORMAL, 2.3, 26, 0,  Arm.MEDIUM, 1);   // Elves: forest infantry (preview, no faction yet)
        s("elf_ranger",     70, 30, 2, 22, 0, 17, 0.28, Atk.PIERCE, 2.2, 28, 22, Arm.LIGHT, 0);    // Elves: forest archer (preview)
        s("wolf",            40, 0, 1, 15, 0, 12, 0.40, Atk.NORMAL, 1.2, 20, 0,  Arm.UNARMORED, 0);   // Human tier 1 (Barracks): scout, very fast, little damage
        s("gyrodyne",       115, 70, 3, 36, 2, 34, 0.30, Atk.PIERCE, 2.6, 18, 18, Arm.LIGHT, 0);   // Human air (Siege Workshop): hovers 4.5 blocks, only ranged can hit
        s("airship",        130, 120, 4, 50, 1, 60, 0.14, Atk.NORMAL, 9.0, 60, 0,  Arm.LIGHT, 0);   // Illager air (Siege Workshop): slow flyer, drops TNT (damage only, no block damage), Pillager self defence
        // v618: Nether (frame, no training building yet)
        s("piglin_grunt", 50, 15, 1, 15, 0, 22, 0.27, Atk.NORMAL, 2.2, 24, 0, Arm.MEDIUM, 0);
        s("piglin_headhunter", 60, 60, 2, 25, 0, 16, 0.28, Atk.PIERCE, 2.6, 26, 14, Arm.LIGHT, 0);
        s("piglin_marksman", 70, 60, 1, 22, 1, 15, 0.27, Atk.PIERCE, 3.2, 30, 22, Arm.LIGHT, 0);
        s("piglin_brute", 100, 30, 2, 25, 1, 46, 0.26, Atk.NORMAL, 4.3, 34, 0, Arm.HEAVY, 2);
        s("llama",          100, 40, 2, 28, 1, 28, 0.30, Atk.PIERCE, 3.0, 34, 14, Arm.LIGHT, 0);   // v679: Villager Stable, medium range spitting
        s("camel_rider",    125, 50, 3, 30, 2, 42, 0.31, Atk.NORMAL, 4.2, 28, 0,  Arm.HEAVY, 2);   // v679: Illager Stable, Vindicator riding a Camel
        s("bat",             30, 0, 1, 15, 0, 10, 0.28, Atk.NORMAL, 0.0, 40, 0, Arm.UNARMORED, 0);   // v914 RoN Bat: 10 HP, 50 food, 15 s, 1 pop, flying scout that does not fight
        s("baby_hoglin",     30, 0, 1, 15, 0, 9, 0.33, Atk.NORMAL, 0.5, 40, 0, Arm.LIGHT, 0);     // v815 RoN Baby Hoglin: scout from the Central Portal
        s("witherborn",       0, 0, 5, 30, 0, 51, 0.28, Atk.NORMAL, 10.0, 24, 0, Arm.MEDIUM, 0);   // v815 RoN Witherborn (hero, free, max 1), hits wither the target
        s("hoglin", 100, 25, 3, 35, 1, 32, 0.34, Atk.NORMAL, 3.0, 26, 0, Arm.MEDIUM, 1);
        s("wither_skeleton", 125, 30, 3, 40, 2, 34, 0.28, Atk.NORMAL, 3.8, 28, 0, Arm.MEDIUM, 1);
        s("blaze", 90, 40, 2, 30, 1, 24, 0.28, Atk.MAGIC, 3.0, 26, 16, Arm.UNARMORED, 0);
        s("ghast", 170, 75, 4, 60, 2, 50, 0.16, Atk.MAGIC, 7.0, 60, 24, Arm.LIGHT, 0);
        s("marauder", 155, 70, 4, 40, 2, 140, 0.28, Atk.NORMAL, 7.0, 50, 0, Arm.HEAVY, 0);   // v823 RoN Marauder: 140 HP, 7 damage every 2.5 s, every third hit +3, knockback and 2 s stun (Cleaving Flails spreads it)       // RoN Marauder (140 hp, 7 dmg, 0.4 attacks/s), scaled like the other Nether units
        s("strider", 30, 0, 1, 15, 0, 30, 0.32, Atk.NORMAL, 0.5, 40, 0, Arm.LIGHT, 0);          // RoN Strider: cheap fast scout, walks on lava
        s("magma_cube", 85, 60, 2, 25, 1, 50, 0.25, Atk.NORMAL, 4.0, 40, 0, Arm.HEAVY, 0);   // v823 RoN MagmaCubeUnit (a SlimeUnit): same sizes / HP / damage as the Slime; sets targets on fire, burns melee attackers, immune to fire
        s("phantom",         55, 15, 1, 16, 1, 14, 0.38, Atk.NORMAL, 2.0, 20, 0,  Arm.LIGHT, 0);   // Horde air (Crypt): dives to melee, only ranged can hit
        s("cave_spider", 50, 20, 2, 25, 1, 17, 0.33, Atk.NORMAL, 1.5, 22, 0,  Arm.LIGHT, 0);      // + 3 s poison per hit
        s("creeper", 105, 0, 2, 35, 1, 20, 0.27, Atk.SIEGE,  0.5, 30, 0,  Arm.HEAVY, 0);      // closing in lights a 1.5 s fuse then explodes (HordeMonsters)
        // ---- siege (combat keeps siege's own mechanics; this table handles price / housing / age)
        s("bombard_cannon", 145, 70, 3, 45, 2, 44, 0.20, Atk.SIEGE, 12.0, 90, 28, Arm.FORTIFIED, 2);   // Human Cannon
        s("battering_ram",  170, 120, 4, 60, 2, 80, 0.25, Atk.SIEGE,  0.0, 100, 0, Arm.FORTIFIED, 3);   // Nomad Rhino Ram
        s("ravager",        230, 60, 5, 60, 2, 110, 0.25, Atk.NORMAL, 4.0, 33, 0, Arm.MEDIUM, 1);        // v909 RoN Ravager (250 HP, 7 dmg, 0.6 attacks/s, 400f+50w+150ore, 60 s, 7 pop) scaled to this mod
        s("corpse_wagon",   100, 70, 3, 40, 1, 30, 0.17, Atk.SIEGE,  8.0, 110, 22, Arm.FORTIFIED, 1);  // Horde: lobs zombie heads (small blast + poison), Age 2
        s("gilded_tusker",  150, 100, 3, 45, 2, 40, 0.2, Atk.SIEGE,  14.0, 90, 26, Arm.MEDIUM, 0);   // v797: Nether ballista (Stormbolt Ballista, Piglin version): direct-fire bolts at units and buildings
        s("nordic_troops",  130, 60, 3, 36, 1, 40, 0.28, Atk.NORMAL, 3.4, 26, 0, Arm.MEDIUM, 2);   // v907 Illager Woodland Mansion (unlimited): javelin 6 dmg every 20 s, then axe
        s("war_bear",       195, 120, 5, 50, 2, 220, 0.3, Atk.NORMAL, 14.0, 60, 0, Arm.HEAVY, 2);   // v904 Illager Woodland Mansion (max 5): paw swipe hits every foe in a 2.5-block arc for huge damage and stuns 1.5 s
        s("lava_tank",      170, 110, 4, 55, 2, 80, 0.2, Atk.MAGIC, 1.2, 12, 6, Arm.HEAVY, 2);   // v827: Nether flame tank: short-range fire cone (hits every foe in it, sets them on fire)
        s("mounted_catapult",       125, 70, 3, 43, 1, 19, 0.36, Atk.SIEGE,  9.7, 66, 28, Arm.MEDIUM, 0);     // Nomad Mounted Catapult
    }

    public static Stat of(String id) { return T.get(id); }

    /** Melee damage factor against buildings (default 1): the torch-wielding Raider x2.5. */
    public static double buildingMult(String id) {
        return switch (id) { case "raider" -> 2.5D; case "zombie_brute" -> 1.5D; default -> 1.0D; };
    }

    /** Unit's fire rate (ticks): table if present, else UnitType. */
    public static int interval(UnitType t) {
        Stat s = T.get(t.id);
        return s != null && s.range() > 0 && !t.isSiege() ? s.cd() : t.shootInterval;
    }

    /** Range (blocks): table if present, else UnitType. */
    public static float range(UnitType t) {
        Stat s = T.get(t.id);
        return s != null && s.range() > 0 && !t.isSiege() ? s.range() : t.range();
    }

    /** Wanted damage per hit (already divided by arrow velocity in CombatEvents) or -1 if not table based. */
    public static double damage(UnitType t) {
        Stat s = T.get(t.id);
        return s != null && !t.isSiege() ? s.dmg() : -1.0D;
    }

    public static Atk atkOf(UnitType t, boolean projectile) {
        Stat s = T.get(t.id);
        return s != null ? s.atk() : projectile ? Atk.PIERCE : Atk.NORMAL;
    }

    public static boolean has(String id) { return T.containsKey(id); }

    /** Villager price by faction (all 50 gold). */
    public static int villagerGold(String civId) {
        return 50;   // v674: every faction 50 gold
    }

    /** Villager armour type: Medium (like Peasant / Wisp). */
    public static final Arm VILLAGER_ARM = Arm.MEDIUM;
}

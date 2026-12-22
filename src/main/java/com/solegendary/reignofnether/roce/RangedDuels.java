package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.AttackerUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/** MEASURING only: squads of equal resource cost attack-move into each other on open ground, no techs, no player control (no kiting, no focus fire), at night so undead do not burn.
 *  Own namespace "rocebalance", so the normal GameTest run skips it: ./gradlew runGameTestServer -PgameTests=rocebalance (workflow "Balance duels").
 *  Each pairing is fought once from each side. Log: BALANCE|pairing|left units|right units|winner|share of the winner's health left|ticks */
@GameTestHolder("rocebalance")
@PrefixGameTestTemplate(false)
public class RangedDuels {
    private static final int BUDGET = 960, ARENAS = 8, SPACING = 64, LENGTH = 64, WIDTH = 24, MAX_TICKS = 3600;

    private record Kind(String name, Supplier<? extends EntityType<? extends Mob>> type, ResourceCost cost, java.util.function.Consumer<Mob> tweak) {}
    private record Army(String name, int[] counts, List<com.solegendary.reignofnether.building.production.ProductionItem> techs, Kind... kinds) { Army(String name, Kind... kinds) { this(name, null, List.of(), kinds); } }
    private record Duel(Army left, Army right) {}

    private static Kind k(String name, Supplier<? extends EntityType<? extends Mob>> type, ResourceCost cost) { return k(name, type, cost, m -> {}); }
    private static Kind k(String name, Supplier<? extends EntityType<? extends Mob>> type, ResourceCost cost, java.util.function.Consumer<Mob> tweak) { return new Kind(name, type, cost, tweak); }
    private static java.util.function.Consumer<Mob> stats(double damage, double range) {
        return m -> { m.getAttribute(AttributeRegistrar.ATTACK_DAMAGE.get()).setBaseValue(damage); m.getAttribute(AttributeRegistrar.ATTACK_RANGE.get()).setBaseValue(range); };
    }
    private static Army solo(Kind k) { return new Army(k.name(), k); }

    private static List<Duel> duels() {
        Kind musk = k("Musketeer", EntityRegistrar.ASHIGARU_UNIT, ResourceCosts.ASHIGARU);
        Kind techMusk = k("Musketeer-tech", EntityRegistrar.ASHIGARU_UNIT, ResourceCosts.ASHIGARU, stats(9, 20));   // Gunpowder, Imbued Gunpowder, Pressure Gauge
        Kind pill = k("Pillager", EntityRegistrar.PILLAGER_UNIT, ResourceCosts.PILLAGER);
        Kind skel = k("Skeleton", EntityRegistrar.SKELETON_UNIT, ResourceCosts.SKELETON);
        Kind head = k("Headhunter", EntityRegistrar.HEADHUNTER_UNIT, ResourceCosts.HEADHUNTER);
        Kind rocket = k("Rocket Soldier", EntityRegistrar.ROCKET_SOLDIER_UNIT, ResourceCosts.ROCKET_SOLDIER);
        Kind tusk = k("Gilded Tusker", EntityRegistrar.GILDED_TUSKER_UNIT, ResourceCosts.GILDED_TUSKER);
        Kind wagon = k("Corpse Wagon", EntityRegistrar.CORPSE_WAGON_UNIT, ResourceCosts.CORPSE_WAGON);
        List<Kind> ranged = List.of(musk, techMusk, pill, skel, head, rocket, tusk,
            k("Cannon", EntityRegistrar.BOMBARD_CANNON_UNIT, ResourceCosts.BOMBARD_CANNON),
            k("Mounted Catapult", EntityRegistrar.MOUNTED_CATAPULT_UNIT, ResourceCosts.MOUNTED_CATAPULT),
            wagon,
            k("Stray", EntityRegistrar.STRAY_UNIT, ResourceCosts.STRAY),
            k("Bogged", EntityRegistrar.BOGGED_UNIT, ResourceCosts.BOGGED),
            k("Mounted Crossbowman", EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT, ResourceCosts.MOUNTED_CROSSBOWMAN),
            k("Boomhand Gunner", EntityRegistrar.BOOMHAND_GUNNER_UNIT, ResourceCosts.BOOMHAND_GUNNER),
            k("Wizard", EntityRegistrar.WIZARD_UNIT, ResourceCosts.WIZARD),
            k("Acid Thrower", EntityRegistrar.ACID_THROWER_UNIT, ResourceCosts.ACID_THROWER),
            k("Blaze", EntityRegistrar.BLAZE_UNIT, ResourceCosts.BLAZE));
        Kind sword = k("Swordman", EntityRegistrar.SWORDMAN_UNIT, ResourceCosts.SWORDMAN);
        Kind knight = k("Knight", EntityRegistrar.KNIGHT_UNIT, ResourceCosts.KNIGHT), camel = k("Camel Rider", EntityRegistrar.CAMEL_RIDER_UNIT, ResourceCosts.CAMEL_RIDER);
        Kind nordic = k("Nordic Troops", EntityRegistrar.NORDIC_TROOPS_UNIT, ResourceCosts.NORDIC_TROOPS), zbrute = k("Zombie Brute", EntityRegistrar.ZOMBIE_BRUTE_UNIT, ResourceCosts.ZOMBIE_BRUTE);
        Kind tarkan = k("Piglin Tarkan", EntityRegistrar.PIGLIN_TARKAN_UNIT, ResourceCosts.PIGLIN_TARKAN);
        Kind vind = k("Vindicator", EntityRegistrar.VINDICATOR_UNIT, ResourceCosts.VINDICATOR);
        Kind raider = k("Raider", EntityRegistrar.RAIDER_UNIT, ResourceCosts.RAIDER);
        Kind zombie = k("Zombie", EntityRegistrar.ZOMBIE_UNIT, ResourceCosts.ZOMBIE);
        Kind brute = k("Brute", EntityRegistrar.BRUTE_UNIT, ResourceCosts.BRUTE);
        List<Kind> foes = List.of(sword, vind, raider, zombie, brute, knight, camel, tarkan, nordic, zbrute,
            musk, pill, skel, head);
        List<Army> mixed = List.of(new Army("Swordman+Musketeer", sword, musk), new Army("Swordman+Musketeer-tech", sword, techMusk), new Army("Swordman+Rocket Soldier", sword, rocket), new Army("Vindicator+Pillager", vind, pill),
            new Army("Raider+Pillager", raider, pill), new Army("Zombie+Skeleton", zombie, skel), new Army("Zombie Brute+Skeleton", zbrute, skel), new Army("Nordic Troops+Pillager", nordic, pill), new Army("Brute+Headhunter", brute, head), new Army("Brute+Gilded Tusker", brute, tusk), new Army("Zombie+Corpse Wagon", zombie, wagon), new Army("Swordman+Cannon", sword, k("Cannon", EntityRegistrar.BOMBARD_CANNON_UNIT, ResourceCosts.BOMBARD_CANNON)), new Army("Raider+Mounted Catapult", raider, k("Mounted Catapult", EntityRegistrar.MOUNTED_CATAPULT_UNIT, ResourceCosts.MOUNTED_CATAPULT)), new Army("Knight+Musketeer", knight, musk));
        List<Duel> all = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (Kind r : ranged) for (Kind f : foes)
            if (r != f && seen.add(r.name().compareTo(f.name()) < 0 ? r.name() + f.name() : f.name() + r.name())) both(all, solo(r), solo(f));
        for (int i = 0; i < mixed.size(); i++) for (int j = i + 1; j < mixed.size(); j++) both(all, mixed.get(i), mixed.get(j));
        List<Kind> melee = List.of(sword, vind, raider, zombie, brute, knight, camel, tarkan, nordic, zbrute);
        for (int i = 0; i < melee.size(); i++) for (int j = i + 1; j < melee.size(); j++) both(all, solo(melee.get(i)), solo(melee.get(j)));
        int shard = Integer.parseInt(System.getenv().getOrDefault("ROCE_SHARD", "0")), shards = Integer.parseInt(System.getenv().getOrDefault("ROCE_SHARDS", "1"));
        List<Duel> mine = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) if (i / 2 % shards == shard) mine.add(all.get(i));
        return mine;
    }

    private static Army army(String name, Object... kindsAndCounts) {
        Kind[] kinds = new Kind[kindsAndCounts.length / 2]; int[] counts = new int[kinds.length]; int cost = 0, pop = 0;
        for (int i = 0; i < kinds.length; i++) {
            kinds[i] = (Kind) kindsAndCounts[i * 2]; counts[i] = (Integer) kindsAndCounts[i * 2 + 1];
            cost += price(kinds[i].cost()) * counts[i]; pop += kinds[i].cost().population * counts[i];
        }
        com.mojang.logging.LogUtils.getLogger().info("ARMY|{}|{}|{}", name, cost, pop);
        return new Army(name, counts, List.of(), kinds);
    }

    /** ROCE_SET=factions: whole armies of the four factions at equal cost, by stage of the game, and the big units against each other. 8 fights a pairing. */
    private static List<Duel> factionDuels() {
        Kind musk = k("Musketeer", EntityRegistrar.ASHIGARU_UNIT, ResourceCosts.ASHIGARU), sword = k("Swordman", EntityRegistrar.SWORDMAN_UNIT, ResourceCosts.SWORDMAN), knight = k("Knight", EntityRegistrar.KNIGHT_UNIT, ResourceCosts.KNIGHT),
            cannon = k("Cannon", EntityRegistrar.BOMBARD_CANNON_UNIT, ResourceCosts.BOMBARD_CANNON), vanguard = k("Steam Vanguard", EntityRegistrar.STEAM_VANGUARD_UNIT, ResourceCosts.STEAM_VANGUARD), engine = k("Steam Engine", EntityRegistrar.STEAM_TANK_UNIT, ResourceCosts.STEAM_TANK),
            rocket = k("Rocket Soldier", EntityRegistrar.ROCKET_SOLDIER_UNIT, ResourceCosts.ROCKET_SOLDIER), golem = k("Iron Golem", EntityRegistrar.IRON_GOLEM_UNIT, ResourceCosts.IRON_GOLEM);
        Kind vind = k("Vindicator", EntityRegistrar.VINDICATOR_UNIT, ResourceCosts.VINDICATOR), pill = k("Pillager", EntityRegistrar.PILLAGER_UNIT, ResourceCosts.PILLAGER), raider = k("Raider", EntityRegistrar.RAIDER_UNIT, ResourceCosts.RAIDER),
            camel = k("Camel Rider", EntityRegistrar.CAMEL_RIDER_UNIT, ResourceCosts.CAMEL_RIDER), catapult = k("Mounted Catapult", EntityRegistrar.MOUNTED_CATAPULT_UNIT, ResourceCosts.MOUNTED_CATAPULT), nordic = k("Nordic Troops", EntityRegistrar.NORDIC_TROOPS_UNIT, ResourceCosts.NORDIC_TROOPS),
            ravager = k("Ravager", EntityRegistrar.RAVAGER_UNIT, ResourceCosts.RAVAGER), bear = k("War Bear", EntityRegistrar.WAR_BEAR_UNIT, ResourceCosts.WAR_BEAR);
        Kind zombie = k("Zombie", EntityRegistrar.ZOMBIE_UNIT, ResourceCosts.ZOMBIE), skel = k("Skeleton", EntityRegistrar.SKELETON_UNIT, ResourceCosts.SKELETON), zbrute = k("Zombie Brute", EntityRegistrar.ZOMBIE_BRUTE_UNIT, ResourceCosts.ZOMBIE_BRUTE),
            wagon = k("Corpse Wagon", EntityRegistrar.CORPSE_WAGON_UNIT, ResourceCosts.CORPSE_WAGON), stray = k("Stray", EntityRegistrar.STRAY_UNIT, ResourceCosts.STRAY), acid = k("Acid Thrower", EntityRegistrar.ACID_THROWER_UNIT, ResourceCosts.ACID_THROWER), crawler = k("Bonecrack Crawler", EntityRegistrar.BONECRACK_CRAWLER_UNIT, ResourceCosts.BONECRACK_CRAWLER)   /* no Warden: no Horde building trains it */;
        Kind brute = k("Brute", EntityRegistrar.BRUTE_UNIT, ResourceCosts.BRUTE), head = k("Headhunter", EntityRegistrar.HEADHUNTER_UNIT, ResourceCosts.HEADHUNTER), tarkan = k("Piglin Tarkan", EntityRegistrar.PIGLIN_TARKAN_UNIT, ResourceCosts.PIGLIN_TARKAN), tusker = k("Gilded Tusker", EntityRegistrar.GILDED_TUSKER_UNIT, ResourceCosts.GILDED_TUSKER),
            wither = k("Wither Skeleton", EntityRegistrar.WITHER_SKELETON_UNIT, ResourceCosts.WITHER_SKELETON), marauder = k("Marauder", EntityRegistrar.MARAUDER_UNIT, ResourceCosts.MARAUDER), hoglin = k("Hoglin", EntityRegistrar.HOGLIN_UNIT, ResourceCosts.HOGLIN), ghast = k("Ghast", EntityRegistrar.GHAST_UNIT, ResourceCosts.GHAST);
        List<List<Army>> stages = List.of(
            List.of(army("early V", sword, 8, musk, 5), army("early I", vind, 6, pill, 5), army("early H", zombie, 13, skel, 10), army("early N", brute, 8, head, 6)),
            List.of(army("mid V", sword, 10, knight, 3, musk, 4), army("mid I", raider, 11, camel, 4, pill, 4), army("mid H", zbrute, 9, zombie, 9, stray, 9), army("mid N", brute, 9, tarkan, 4, head, 5)),
            List.of(army("siege V", sword, 8, knight, 2, musk, 4, cannon, 2), army("siege V no Castle", sword, 8, knight, 2, musk, 4, rocket, 4), army("siege I", raider, 9, camel, 3, pill, 4, catapult, 2), army("siege H", zbrute, 6, zombie, 9, stray, 8, wagon, 4), army("siege N", brute, 7, tarkan, 3, head, 5, tusker, 2)),
            List.of(army("late V", engine, 1, vanguard, 4, sword, 6, musk, 4, cannon, 2), army("late I", ravager, 1, bear, 1, nordic, 8, pill, 4, catapult, 3), army("late H", crawler, 5, zbrute, 8, stray, 8, acid, 5, wagon, 4), army("late N", wither, 4, marauder, 2, head, 4, tusker, 3, ghast, 1)),
            List.of(army("Steam Vanguard", vanguard, 10), army("Iron Golem", golem, 10), army("Steam Engine", engine, 4), army("Knight", knight, 11), army("War Bear", bear, 6), army("Ravager", ravager, 5), army("Bonecrack Crawler", crawler, 19), army("Zombie Brute", zbrute, 21),
                army("Wither Skeleton", wither, 9), army("Marauder", marauder, 9), army("Hoglin", hoglin, 14)));
        List<Duel> all = new ArrayList<>();
        for (List<Army> st : stages) for (int i = 0; i < st.size(); i++) for (int j = i + 1; j < st.size(); j++) both(all, st.get(i), st.get(j));
        return part(all);
    }

    /** changed stats for a "what if" copy of a unit: damage and health (0 = as in the game) */
    private static Kind what(Kind k, String tag, double damage, double health) {
        return new Kind(k.name() + tag, k.type(), k.cost(), m -> {
            k.tweak().accept(m);
            if (damage > 0) m.getAttribute(AttributeRegistrar.ATTACK_DAMAGE.get()).setBaseValue(damage);
            if (health > 0) { m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(health); m.setHealth((float) health); }
        });
    }
    private static Kind blast(Kind k, String tag, float radius) { return new Kind(k.name() + tag, k.type(), k.cost(), m -> ((com.solegendary.reignofnether.unit.units.piglins.GildedTuskerUnit) m).blastRadius = radius); }
    private static Army tech(Army a, com.solegendary.reignofnether.building.production.ProductionItem... techs) { return new Army(a.name() + " +tech", a.counts(), List.of(techs), a.kinds()); }
    private static void cross(List<Duel> all, List<Army> as, List<Army> bs) { for (Army a : as) for (Army b : bs) both(all, a, b); }

    /** ROCE_SET=tune: candidate numbers for War Bear, the Nether soldiers, Vindicator and Bonecrack Crawler, alone and in the armies of their faction */
    private static List<Duel> tuneDuels() {
        Kind musk = k("Musketeer", EntityRegistrar.ASHIGARU_UNIT, ResourceCosts.ASHIGARU), sword = k("Swordman", EntityRegistrar.SWORDMAN_UNIT, ResourceCosts.SWORDMAN), knight = k("Knight", EntityRegistrar.KNIGHT_UNIT, ResourceCosts.KNIGHT),
            cannon = k("Cannon", EntityRegistrar.BOMBARD_CANNON_UNIT, ResourceCosts.BOMBARD_CANNON), vanguard = k("Steam Vanguard", EntityRegistrar.STEAM_VANGUARD_UNIT, ResourceCosts.STEAM_VANGUARD), engine = k("Steam Engine", EntityRegistrar.STEAM_TANK_UNIT, ResourceCosts.STEAM_TANK);
        Kind vind = k("Vindicator", EntityRegistrar.VINDICATOR_UNIT, ResourceCosts.VINDICATOR), pill = k("Pillager", EntityRegistrar.PILLAGER_UNIT, ResourceCosts.PILLAGER), raider = k("Raider", EntityRegistrar.RAIDER_UNIT, ResourceCosts.RAIDER),
            camel = k("Camel Rider", EntityRegistrar.CAMEL_RIDER_UNIT, ResourceCosts.CAMEL_RIDER), catapult = k("Mounted Catapult", EntityRegistrar.MOUNTED_CATAPULT_UNIT, ResourceCosts.MOUNTED_CATAPULT), nordic = k("Nordic Troops", EntityRegistrar.NORDIC_TROOPS_UNIT, ResourceCosts.NORDIC_TROOPS),
            ravager = k("Ravager", EntityRegistrar.RAVAGER_UNIT, ResourceCosts.RAVAGER);
        java.util.function.BiFunction<Float, Integer, Kind> bear = (share, max) -> k("War Bear " + share + "x" + max, EntityRegistrar.WAR_BEAR_UNIT, ResourceCosts.WAR_BEAR, m -> { var b = (com.solegendary.reignofnether.unit.units.illagers.WarBearUnit) m; b.swipeShare = share; b.swipeTargets = max; });
        Kind zombie = k("Zombie", EntityRegistrar.ZOMBIE_UNIT, ResourceCosts.ZOMBIE), skel = k("Skeleton", EntityRegistrar.SKELETON_UNIT, ResourceCosts.SKELETON), zbrute = k("Chainhook Brute", EntityRegistrar.ZOMBIE_BRUTE_UNIT, ResourceCosts.ZOMBIE_BRUTE),
            wagon = k("Corpse Wagon", EntityRegistrar.CORPSE_WAGON_UNIT, ResourceCosts.CORPSE_WAGON), stray = k("Stray", EntityRegistrar.STRAY_UNIT, ResourceCosts.STRAY), acid = k("Acid Thrower", EntityRegistrar.ACID_THROWER_UNIT, ResourceCosts.ACID_THROWER),
            crawler = k("Bonecrack Crawler", EntityRegistrar.BONECRACK_CRAWLER_UNIT, ResourceCosts.BONECRACK_CRAWLER);
        Kind brute = k("Brute", EntityRegistrar.BRUTE_UNIT, ResourceCosts.BRUTE), head = k("Headhunter", EntityRegistrar.HEADHUNTER_UNIT, ResourceCosts.HEADHUNTER), tarkan = k("Piglin Tarkan", EntityRegistrar.PIGLIN_TARKAN_UNIT, ResourceCosts.PIGLIN_TARKAN), tusker = k("Gilded Tusker", EntityRegistrar.GILDED_TUSKER_UNIT, ResourceCosts.GILDED_TUSKER),
            wither = k("Wither Skeleton", EntityRegistrar.WITHER_SKELETON_UNIT, ResourceCosts.WITHER_SKELETON), marauder = k("Marauder", EntityRegistrar.MARAUDER_UNIT, ResourceCosts.MARAUDER), hoglin = k("Hoglin", EntityRegistrar.HOGLIN_UNIT, ResourceCosts.HOGLIN), ghast = k("Ghast", EntityRegistrar.GHAST_UNIT, ResourceCosts.GHAST);
        Kind bruteA = what(brute, " A", 7, 60), bruteB = what(brute, " B", 7, 65), headA = what(head, " A", 7, 0), headB = what(head, " B", 7.5, 0), hogA = what(hoglin, " A", 8, 90), hogB = what(hoglin, " B", 8, 100), marA = what(marauder, " A", 10, 180), marB = what(marauder, " B", 11, 200),
            tarA = what(tarkan, " A", 7, 0), tarB = what(tarkan, " B", 8, 0), tusA = blast(tusker, " A", 1.8f), tusB = blast(tusker, " B", 2.4f);
        Kind vindA = what(vind, " A", 9, 70), vindB = what(vind, " B", 9, 80), crawlA = what(crawler, " A", 0, 60), crawlB = what(crawler, " B", 8, 70);
        List<Duel> all = new ArrayList<>();
        cross(all, List.of(solo(bruteA), solo(bruteB), solo(vindA), solo(vindB)), List.of(solo(sword), solo(raider), solo(zombie), solo(zbrute), solo(nordic), solo(knight)));
        cross(all, List.of(solo(headA), solo(headB)), List.of(solo(musk), solo(pill), solo(skel), solo(zombie)));
        cross(all, List.of(solo(tarA), solo(tarB)), List.of(solo(knight), solo(camel), solo(sword)));
        cross(all, List.of(solo(tusA), solo(tusB)), List.of(solo(sword), solo(musk), solo(zombie)));
        List<Army> big = List.of(army("Steam Vanguard ", vanguard, 7), army("Knight ", knight, 8), army("Chainhook Brute ", zbrute, 14), army("Wither Skeleton ", wither, 6));   // about 2000 each: War Bear is limited to 5, Bonecrack Crawler to 4
        cross(all, List.of(army("4 Bear 0.75x6", bear.apply(0.75f, 6), 4), army("4 Bear 0.4x3", bear.apply(0.4f, 3), 4), army("4 Bear 0.5x3 200hp", what(bear.apply(0.5f, 3), "", 0, 200), 4), army("Hoglin A ", hogA, 10), army("Hoglin B ", hogB, 10), army("Marauder A ", marA, 6), army("Marauder B ", marB, 6)), big);
        var V = new com.solegendary.reignofnether.building.production.ProductionItem[]{com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_BLADES, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_PLATING, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_GUNPOWDER, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_IMBUED_GUNPOWDER, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_PRESSURE_GAUGE, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_REINFORCED_FRAME, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_FORTIFYING};
        var I = new com.solegendary.reignofnether.building.production.ProductionItem[]{com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_HONED_AXES, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_HIDE_ARMOR, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_BEAST_PLATING, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_BOLT_TIPS, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_QUICK_CHARGE, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_MAIMING, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_FIRE_POTS, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_IRON_BINDINGS};
        var H = new com.solegendary.reignofnether.building.production.ProductionItem[]{com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_SERRATED_BONES, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_BONE_PLATING, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_BONE_ARROWHEADS, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_PLAGUE_CLOUD};
        var N = new com.solegendary.reignofnether.building.production.ProductionItem[]{com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_BRUTE_SHIELDS, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_GREEDY_TRIDENTS, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_CLEAVING_FLAILS, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_FUNGUS_FEED, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_SOUL_FIREBALLS};
        // whole armies: A / B are the candidate numbers
        Army eV = army("early V", sword, 8, musk, 5), eH = army("early H", zombie, 13, skel, 10), eI = army("early I", vind, 6, pill, 5), eIA = army("early I A", vindA, 6, pill, 5), eIB = army("early I B", vindB, 6, pill, 5), eNA = army("early N A", bruteA, 8, headA, 6), eNB = army("early N B", bruteB, 8, headB, 6);
        cross(all, List.of(eIA, eIB), List.of(eV, eH, eNA, eNB)); cross(all, List.of(eNA, eNB), List.of(eV, eH));
        Army mV = army("mid V", sword, 10, knight, 3, musk, 4), mI = army("mid I", raider, 11, camel, 4, pill, 4), mH = army("mid H", zbrute, 9, zombie, 9, stray, 9), mNA = army("mid N A", bruteA, 7, tarA, 3, headA, 5, hogA, 2), mNB = army("mid N B", bruteB, 7, tarB, 3, headB, 5, hogB, 2);
        cross(all, List.of(mNA, mNB), List.of(mV, mI, mH));
        cross(all, List.of(tech(mNA, N), tech(mNB, N)), List.of(tech(mV, V), tech(mI, I), tech(mH, H)));
        cross(all, List.of(tech(mV, V)), List.of(tech(mI, I), tech(mH, H))); cross(all, List.of(tech(mI, I)), List.of(tech(mH, H)));
        Army lV = army("late V", engine, 1, vanguard, 4, sword, 6, musk, 4, cannon, 2), lH = army("late H", crawler, 4, zbrute, 9, stray, 8, acid, 5, wagon, 4), lHB = army("late H B", crawlB, 4, zbrute, 9, stray, 8, acid, 5, wagon, 4),
            lIA = army("late I A", ravager, 1, bear.apply(0.4f, 3), 1, nordic, 8, pill, 4, catapult, 3), lI0 = army("late I no bear", ravager, 1, nordic, 11, pill, 4, catapult, 3), lNA = army("late N A", wither, 4, marA, 2, headA, 4, tusA, 3, ghast, 1), lNB = army("late N B", wither, 4, marB, 2, headB, 4, tusB, 3, ghast, 1);
        cross(all, List.of(lIA, lI0), List.of(lV, lH, lHB, lNA, lNB)); cross(all, List.of(lNA, lNB), List.of(lV, lH, lHB)); cross(all, List.of(lV), List.of(lHB));
        List<Army> t = List.of(tech(lV, V), tech(lIA, I), tech(lHB, H), tech(lNB, N));
        for (int i = 0; i < t.size(); i++) for (int j = i + 1; j < t.size(); j++) both(all, t.get(i), t.get(j));
        return part(all);
    }

    /** a quarter of the list per shard: every pairing is fought in 4 of the 16 shards, from both sides */
    private static List<Duel> part(List<Duel> all) {
        int shard = Integer.parseInt(System.getenv().getOrDefault("ROCE_SHARD", "0"));
        List<Duel> mine = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) if (i / 2 % 4 == shard % 4) mine.add(all.get(i));
        return mine;
    }

    private static void both(List<Duel> all, Army a, Army b) { all.add(new Duel(a, b)); all.add(new Duel(b, a)); }

    private static int price(ResourceCost c) { return c.food + c.wood + c.ore; }

    /** one patch of ground, high above the terrain, that hosts one duel after another */
    private static final class Arena {
        final ServerLevel lv; final BlockPos o; final int id;
        Duel duel; int age; float leftStart, rightStart;
        List<Mob> left = List.of(), right = List.of();

        Arena(ServerLevel lv, BlockPos o, int id) {
            this.lv = lv; this.o = o; this.id = id;
            for (int cx = (o.getX() >> 4) - 1; cx <= (o.getX() + LENGTH >> 4) + 1; cx++) for (int cz = (o.getZ() >> 4) - 1; cz <= (o.getZ() + WIDTH >> 4) + 1; cz++) lv.setChunkForced(cx, cz, true);
            for (int x = 0; x < LENGTH; x++) for (int z = 0; z < WIDTH; z++) {
                lv.setBlock(o.offset(x, 0, z), Blocks.BEDROCK.defaultBlockState(), 2);
                boolean edge = x == 0 || z == 0 || x == LENGTH - 1 || z == WIDTH - 1;
                for (int y = 1; y <= 8; y++) lv.setBlock(o.offset(x, y, z), (edge && y <= 3 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
            }
        }

        private List<Mob> spawn(Army a, boolean leftSide) {
            List<Mob> out = new ArrayList<>();
            String owner = "duel" + id + (leftSide ? "l" : "r");
            com.solegendary.reignofnether.research.ResearchServerEvents.removeAllResearchFor(owner);
            for (var tech : a.techs()) com.solegendary.reignofnether.research.ResearchServerEvents.addResearch(owner, tech);
            int row = 0, at = 0;
            for (Kind kind : a.kinds()) {      // front line first, shooters behind it
                int n = a.counts() != null ? a.counts()[at++] : Math.max(1, Math.round((float) BUDGET / a.kinds().length / price(kind.cost())));
                for (int i = 0; i < n; i++) {
                    int line = row + i / 8, inLine = Math.min(8, n - i / 8 * 8);
                    int z = WIDTH / 2 - inLine + i % 8 * 2, back = 14 - line * 2;
                    Entity e = UnitServerEvents.spawnMob(kind.type().get(), lv, o.offset(leftSide ? back : LENGTH - 1 - back, 1, z), "duel" + id + (leftSide ? "l" : "r"));
                    if (!(e instanceof Mob m)) continue;
                    kind.tweak().accept(m);
                    out.add(m);
                }
                row += (n + 7) / 8;
            }
            return out;
        }

        void start(Duel d) {
            duel = d; age = 0;
            left = spawn(d.left(), true); right = spawn(d.right(), false);
            leftStart = health(left); rightStart = health(right);
        }

        private static float health(List<Mob> l) { float s = 0; for (Mob m : l) if (m.isAlive()) s += m.getHealth(); return s; }
        private static int alive(List<Mob> l) { int n = 0; for (Mob m : l) if (m.isAlive()) n++; return n; }

        /** the attack-move order a player gives: towards the closest living enemy, repeated for units with nothing to do */
        private static void order(List<Mob> own, List<Mob> foes) {
            for (Mob m : own) {
                if (!m.isAlive() || !(m instanceof AttackerUnit au) || ((Unit) m).getTargetGoal().getTarget() != null) continue;
                Mob near = null;
                for (Mob f : foes) if (f.isAlive() && (near == null || m.distanceToSqr(f) < m.distanceToSqr(near))) near = f;
                if (near != null) au.setAttackMoveTarget(near.blockPosition());
            }
        }

        /** true when the duel is over */
        boolean tick() {
            age++;
            if (age >= 20 && age % 40 == 20) { order(left, right); order(right, left); }
            int l = alive(left), r = alive(right);
            if (l > 0 && r > 0 && age < MAX_TICKS) return false;
            float lh = health(left) / leftStart, rh = health(right) / rightStart;
            boolean leftWins = lh > rh;
            String winner = l == 0 && r == 0 ? "DRAW" : (leftWins ? duel.left() : duel.right()).name() + (l > 0 && r > 0 ? " (timeout)" : "");
            com.mojang.logging.LogUtils.getLogger().info(String.format(Locale.ROOT, "BALANCE|%s|%s|%d|%d|%s|%.2f|%.2f|%d", duel.left().name(), duel.right().name(), left.size(), right.size(), winner, lh, rh, age));
            for (Entity e : lv.getEntities((Entity) null, new AABB(o.offset(-8, -8, -8), o.offset(LENGTH + 8, 40, WIDTH + 8)))) e.discard();
            left = right = List.of();
            return true;
        }
    }

    @GameTest(templateNamespace = "rocebalance", template = "empty", batch = "duels", timeoutTicks = 200000)
    public static void rangedDuels(GameTestHelper h) {
        ServerLevel lv = h.getLevel();
        ArrayDeque<Duel> queue = new ArrayDeque<>("factions".equals(System.getenv("ROCE_SET")) ? factionDuels() : "tune".equals(System.getenv("ROCE_SET")) ? tuneDuels() : duels());
        BlockPos base = h.absolutePos(BlockPos.ZERO);
        List<Arena> arenas = new ArrayList<>();
        for (int i = 0; i < ARENAS; i++) arenas.add(new Arena(lv, new BlockPos(base.getX(), 200, base.getZ() + i * SPACING), i));
        int[] t = {0};
        h.onEachTick(() -> {
            if (++t[0] % 100 == 1) lv.setDayTime(18000);
            if (t[0] < 100) return;      // chunks come in
            boolean busy = false;
            for (Arena a : arenas) {
                if (a.duel != null && a.tick()) a.duel = null;
                else if (a.duel == null && !queue.isEmpty()) a.start(queue.poll());
                busy |= a.duel != null;
            }
            if (!busy && queue.isEmpty()) h.succeed();
        });
    }
}

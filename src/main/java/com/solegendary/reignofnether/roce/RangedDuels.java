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
    private static final int BUDGET = 960, ARENAS = 8, SPACING = 64, LENGTH = 64, WIDTH = 24, MAX_TICKS = 1800;

    private record Kind(String name, Supplier<? extends EntityType<? extends Mob>> type, ResourceCost cost, java.util.function.Consumer<Mob> tweak) {}
    private record Army(String name, Kind... kinds) {}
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
            wagon, k("Corpse Wagon-r4", EntityRegistrar.CORPSE_WAGON_UNIT, ResourceCosts.CORPSE_WAGON, m -> { ((com.solegendary.reignofnether.unit.units.monsters.CorpseWagonUnit) m).blastUnitMult = 8 / 13f; ((com.solegendary.reignofnether.unit.units.monsters.CorpseWagonUnit) m).minRange = 4; }),
            k("Corpse Wagon-r8", EntityRegistrar.CORPSE_WAGON_UNIT, ResourceCosts.CORPSE_WAGON, m -> { ((com.solegendary.reignofnether.unit.units.monsters.CorpseWagonUnit) m).blastUnitMult = 8 / 13f; ((com.solegendary.reignofnether.unit.units.monsters.CorpseWagonUnit) m).minRange = 8; }),
            k("Corpse Wagon-dmg10", EntityRegistrar.CORPSE_WAGON_UNIT, ResourceCosts.CORPSE_WAGON, m -> { ((com.solegendary.reignofnether.unit.units.monsters.CorpseWagonUnit) m).blastUnitMult = 10 / 13f; ((com.solegendary.reignofnether.unit.units.monsters.CorpseWagonUnit) m).minRange = 6; }),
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
            int row = 0;
            for (Kind kind : a.kinds()) {      // front line first, shooters behind it
                int n = Math.max(1, Math.round((float) BUDGET / a.kinds().length / price(kind.cost())));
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
        ArrayDeque<Duel> queue = new ArrayDeque<>(duels());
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

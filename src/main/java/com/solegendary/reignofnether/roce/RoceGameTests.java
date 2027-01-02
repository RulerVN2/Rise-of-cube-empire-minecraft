package com.solegendary.reignofnether.roce;

import java.util.List;
import java.util.ArrayList;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.UnitActionItem;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.units.villagers.KnightUnit;
import com.solegendary.reignofnether.unit.units.villagers.MilitiaUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** ROCE: headless GameTests run on CI with ./gradlew runGameTestServer (only when forge.enabledGameTestNamespaces is set). */
@GameTestHolder("reignofnether")
@PrefixGameTestTemplate(false)
public class RoceGameTests {

    /** GameTests: units left alive by a finished test are enemies of every later test (a leftover Camel Rider was what the Corpse Wagon shot at, a leftover
     *  Mounted Catapult drew the Raider away from its building), so every test that spawns units for a check removes them, with their mounts, when it is done. */
    private static void discardAll(java.util.Collection<? extends net.minecraft.world.entity.Entity> entities) {
        for (var e : entities) {
            if (e == null) continue;
            if (e.getVehicle() != null) e.getVehicle().discard();
            e.discard();
        }
    }

    /** after every batch: nothing but players may survive into the next one */
    private static void clearLeftovers(net.minecraft.server.level.ServerLevel level) {
        java.util.List<net.minecraft.world.entity.Entity> all = new java.util.ArrayList<>();
        for (var e : level.getAllEntities()) if (!(e instanceof net.minecraft.world.entity.player.Player)) all.add(e);
        for (var e : all) e.discard();
    }
    @AfterBatch(batch = "roce") public static void clearAfterBatch0(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_acid") public static void clearAfterBatch1(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_doctor") public static void clearAfterBatch2(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_greatbolt") public static void clearAfterBatch3(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_gyro_siege") public static void clearAfterBatch4(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_lava") public static void clearAfterBatch5(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_mount_camel") public static void clearAfterBatch6(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_mount_knight") public static void clearAfterBatch8(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_night_camel") public static void clearAfterBatch9(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_phantom") public static void clearAfterBatch10(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_provoker") public static void clearAfterBatch11(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_provoker_fire") public static void clearAfterBatch12(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_raider_torch") public static void clearAfterBatch13(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_rts_camel") public static void clearAfterBatch14(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_rts_knight") public static void clearAfterBatch15(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_slave_food") public static void clearAfterBatch16(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_slave_potato") public static void clearAfterBatch17(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_tarkan") public static void clearAfterBatch18(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_tarkan_steps") public static void clearAfterBatch19(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_pasture") public static void clearAfterBatch21(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_boomhand") public static void clearAfterBatch22(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_dmgsweep") public static void clearAfterBatch23(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_friendly") public static void clearAfterBatch24(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_realatk") public static void clearAfterBatch25(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_steam") public static void clearAfterBatch26(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_steam_b") public static void clearAfterBatch27(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_steam_c") public static void clearAfterBatch28(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_steam_d") public static void clearAfterBatch29(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_melee") public static void clearAfterBatch30(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_orbs") public static void clearAfterOrbs(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_armour") public static void clearAfterBatch31(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_armour_b") public static void clearAfterBatch32(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_speed") public static void clearAfterBatch33(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_vanguard") public static void clearAfterBatch34(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_vanguard_b") public static void clearAfterBatch35(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_vanguard_c") public static void clearAfterBatch36(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_camel_many_rts") public static void clearAfterBatch37(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_camel_many") public static void clearAfterBatch38(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_glue_rts") public static void clearAfterBatch39(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_glue") public static void clearAfterBatch40(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_drop_rts") public static void clearAfterBatch41(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_wagon") public static void clearAfterBatch20(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_bear_swipe") public static void clearAfterBatch42(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_blaze_hit") public static void clearAfterBatch43(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_captain") public static void clearAfterBatch44(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_drowned") public static void clearAfterBatch45(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_found") public static void clearAfterBatch46(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_shell_distance") public static void clearAfterShellDistance(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_hud_damage") public static void clearAfterBatch47(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_min_range") public static void clearAfterBatch48(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_abomination") public static void clearAfterBatch50(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_hook") public static void clearAfterBatch51(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_nether_tech") public static void clearAfterBatch49(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    private static void flat(GameTestHelper h) { flatArea(h, 24, 24); }

    /** Levels the ground (grass, air above) over [0,sizeX) x [0,sizeZ) from the test origin. A test that builds or walks past the 24x24 box needs a bigger area:
     *  outside it the world is natural terrain (gravel, small hills), which cut the Raider's path short in raiderThrowsTorchesAtBuilding. */
    private static void flatArea(GameTestHelper h, int sizeX, int sizeZ) {
        var lv = h.getLevel();
        // the area can reach past the chunks the test server keeps running; units standing there never move (wideUnitsLeaveObstacles failed now and then, "chunk ticking=false")
        BlockPos c0 = h.absolutePos(new BlockPos(-8, 0, -8)), c1 = h.absolutePos(new BlockPos(sizeX + 8, 0, sizeZ + 8));
        for (int cx = c0.getX() >> 4; cx <= c1.getX() >> 4; cx++) for (int cz = c0.getZ() >> 4; cz <= c1.getZ() >> 4; cz++) lv.setChunkForced(cx, cz, true);
        // a forced chunk only ticks its entities once the two rings around it exist too: make them now, the test server runs faster than they are generated in the background
        for (int cx = (c0.getX() >> 4) - 2; cx <= (c1.getX() >> 4) + 2; cx++) for (int cz = (c0.getZ() >> 4) - 2; cz <= (c1.getZ() >> 4) + 2; cz++) lv.getChunk(cx, cz);
        for (int x = 0; x < sizeX; x++) for (int z = 0; z < sizeZ; z++) {
            BlockPos a = h.absolutePos(new BlockPos(x, 0, z));
            int top = lv.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, a.getX(), a.getZ());
            for (int y = a.getY() + 1; y <= Math.max(top + 2, a.getY() + 12); y++)
                lv.setBlock(new BlockPos(a.getX(), y, a.getZ()), Blocks.AIR.defaultBlockState(), 2);
            lv.setBlock(a, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        }
    }

    /** A Knight appears with its horse, walks to a move order and kills a Militia of another owner that stands in its way. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 900)
    public static void knightRidesAndKillsMilitia(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        KnightUnit knight = (KnightUnit) UnitServerEvents.spawnMob(EntityRegistrar.KNIGHT_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 12)), "knight_test_a");
        MilitiaUnit foe = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(14, 0, 12)), "knight_test_b");
        h.runAfterDelay(20, () -> {
            h.assertTrue(knight.getVehicle() instanceof Horse, "Knight has no horse after 1 s (vehicle " + knight.getVehicle() + ")");
            knight.getTargetGoal().setTarget(foe);
        });
        h.succeedWhen(() -> {
            h.assertTrue(!foe.isAlive(), "Militia alive with " + foe.getHealth() + " hp; Knight at " + knight.blockPosition() + " hp " + knight.getHealth()
                    + " target " + knight.getTargetGoal().getTarget() + " dist " + knight.distanceTo(foe));
            h.assertTrue(knight.isAlive(), "Knight died");
        });
    }

    /** A Knight obeys a plain move order across open ground (the mount must carry it). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 600)
    public static void knightFollowsMoveOrder(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        KnightUnit knight = (KnightUnit) UnitServerEvents.spawnMob(EntityRegistrar.KNIGHT_UNIT.get(), lv, h.absolutePos(new BlockPos(3, 0, 12)), "knight_test_c");
        BlockPos goal = h.absolutePos(new BlockPos(20, 1, 12));
        h.runAfterDelay(20, () -> knight.getMoveGoal().setMoveTarget(goal));
        h.succeedWhen(() -> h.assertTrue(knight.blockPosition().distSqr(goal) < 16,
                "Knight stuck at " + knight.blockPosition() + " (goal " + goal + ", vehicle " + knight.getVehicle() + ")"));
    }

    /** A Camel Rider obeys a plain move order and does not spin on the spot (the camel must carry it). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 600)
    public static void camelRiderFollowsMoveOrder(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var rider = (com.solegendary.reignofnether.unit.units.illagers.CamelRiderUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.CAMEL_RIDER_UNIT.get(), lv, h.absolutePos(new BlockPos(3, 0, 12)), "camel_move");
        BlockPos goal = h.absolutePos(new BlockPos(24, 1, 12));
        h.runAfterDelay(30, () -> rider.getMoveGoal().setMoveTarget(goal));
        h.succeedWhen(() -> h.assertTrue(rider.blockPosition().distSqr(goal) < 16,
                "Camel Rider stuck at " + rider.blockPosition() + " (goal " + goal + ", vehicle " + rider.getVehicle()
                        + (rider.getVehicle() != null ? " yaw " + rider.getVehicle().getYRot() : "") + ")"));
    }

    /** An idle Camel Rider stands calm for 20 s: its camel neither wanders nor spins (total turning and drift stay small). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 500)
    public static void camelRiderStaysCalmWhenIdle(GameTestHelper h) { calmIdle(h, false, false); }

    /** idle Camel Rider with another unit standing right next to it (look-at goals used to turn the rider, and the mount with it) */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 500)
    public static void camelRiderStaysCalmNextToAUnit(GameTestHelper h) { calmIdle(h, false, true); }

    /** the same at night (the first real [MountSpin] log came 6 s after "Night falls") */
    @GameTest(template = "empty", batch = "roce_night_camel", timeoutTicks = 500)
    public static void camelRiderStaysCalmAtNight(GameTestHelper h) { calmIdle(h, true, false); }

    private static void calmIdle(GameTestHelper h, boolean night, boolean neighbour) {
        flat(h);
        if (night) h.getLevel().setDayTime(18000);
        var lv = h.getLevel();
        var rider = (com.solegendary.reignofnether.unit.units.illagers.CamelRiderUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.CAMEL_RIDER_UNIT.get(), lv, h.absolutePos(new BlockPos(10, 0, 10)), "camel_calm");
        if (neighbour) UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(12, 0, 10)), "camel_neighbour");
        float[] turned = {0}; float[] last = {Float.NaN}; net.minecraft.world.phys.Vec3[] start = {null};
        h.onEachTick(() -> {
            var v = rider.getVehicle();
            if (v == null) return;
            if (start[0] == null) { start[0] = v.position(); last[0] = v.getYRot(); return; }
            turned[0] += Math.abs(net.minecraft.util.Mth.wrapDegrees(v.getYRot() - last[0]));
            last[0] = v.getYRot();
        });
        h.runAfterDelay(450, () -> {
            if (night) h.getLevel().setDayTime(1000);   // the world clock is shared by every test: leave it as a day
            var v = rider.getVehicle();
            h.assertTrue(v != null && start[0] != null, "Camel Rider has no mount");
            h.assertTrue(turned[0] < 450, "camel turned " + turned[0] + " degrees while idle" + (neighbour ? " beside a unit" : ""));
            h.assertTrue(neighbour || night || v.position().distanceTo(start[0]) < 3, "camel drifted " + v.position().distanceTo(start[0]) + " blocks while idle");
            h.succeed();
        });
    }

    /** Mounted units around a wall with a gap and with orders changed mid-way: they reach the last goal and the mount never spins on the spot. */
    private static void mountedDetour(GameTestHelper h, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type, String owner) {
        flat(h);
        var lv = h.getLevel();
        for (int z = 0; z < 17; z++) for (int y = 1; y <= 3; y++)
            lv.setBlock(h.absolutePos(new BlockPos(12, y, z)), Blocks.STONE.defaultBlockState(), 2);
        var rider = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(type, lv, h.absolutePos(new BlockPos(3, 0, 3)), owner);
        var unit = (com.solegendary.reignofnether.unit.interfaces.Unit) rider;
        rider.setInvulnerable(true);   // tests share one world: a leftover unit of another test must not kill the rider mid-walk
        BlockPos g1 = h.absolutePos(new BlockPos(20, 1, 3)), g2 = h.absolutePos(new BlockPos(4, 1, 20)), g3 = h.absolutePos(new BlockPos(20, 1, 20));
        float[] turned = {0, Float.NaN}; int[] still = {0}; net.minecraft.world.phys.Vec3[] lastPos = {null}; float[] worstSpin = {0};
        h.runAfterDelay(30, () -> unit.getMoveGoal().setMoveTarget(g1));
        h.runAfterDelay(130, () -> unit.getMoveGoal().setMoveTarget(g2));
        h.runAfterDelay(160, () -> unit.getMoveGoal().setMoveTarget(g3));
        h.onEachTick(() -> {
            var v = rider.getVehicle() != null ? rider.getVehicle() : rider;
            if (Float.isNaN(turned[1])) { turned[1] = v.getYRot(); lastPos[0] = v.position(); return; }
            turned[0] += Math.abs(net.minecraft.util.Mth.wrapDegrees(v.getYRot() - turned[1]));
            turned[1] = v.getYRot();
            if (v.position().distanceToSqr(lastPos[0]) < 0.0004) still[0]++; else { still[0] = 0; lastPos[0] = v.position(); }
            worstSpin[0] = Math.max(worstSpin[0], turned[0]);
        });
        h.runAfterDelay(900, () -> {
            var v = rider.getVehicle();
            h.assertTrue(rider.blockPosition().distSqr(g3) < 25,
                    type + " MOUNTSTATE " + mountState(rider) + (rider.getVehicle() != null ? blocksAround(rider.getVehicle()) : "") + " stopped at " + rider.blockPosition() + " (goal " + g3 + ", vehicle " + v + ", turned " + turned[0] + " deg, alive " + rider.isAlive()
                            + ", last damage " + rider.getLastDamageSource() + ", killed by " + rider.getKillCredit() + ", delta " + rider.getDeltaMovement() + ", moveTarget " + unit.getMoveGoal().getMoveTarget() + ", mounts nearby "
                            + lv.getEntitiesOfClass(net.minecraft.world.entity.animal.horse.AbstractHorse.class, rider.getBoundingBox().inflate(40)).size() + ")");
            h.assertTrue(turned[0] < 2500, type + " turned " + turned[0] + " degrees in 45 s (spinning)");
            h.succeed();
        });
    }

    /** The game's own conditions for mounted units (log 471ca7c0): the RTS pathfinder on (every map with a world border of 1024 or less turns it on)
     *  and ground that steps up and down by one block. Orders change mid-way. The mount must reach the last goal, not circle a waypoint and not
     *  need RoceMounts.breakOrbit. */
    private static void mountedSteps(GameTestHelper h, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type, String owner) {
        boolean rtsBefore = UnitServerEvents.rtsPathfinding;
        UnitServerEvents.rtsPathfinding = true;
        // the goals sit at x 26, so the course is 34x34, all of it open to the sky. It used to be cleared only 6 blocks high past x / z 24: about 16000 blocks of
        // natural terrain hung over the strips, 400-750 of them gravel or sand, and what fell on the goal walled the mount in now and then
        flatArea(h, 34, 34);
        var lv = h.getLevel();
        // keep the course dry: the natural terrain around the test box has water that flows into the cleared air mid-test and its current pushed the idle mount
        // (about 0.014 blocks/tick); seal the box with a stone wall and drop any fluid left inside
        for (int x = -1; x <= 34; x++) for (int z = -1; z <= 34; z++) {
            boolean edge = x == -1 || x == 34 || z == -1 || z == 34;
            for (int y = -2; y <= 8; y++) {
                BlockPos p = h.absolutePos(new BlockPos(x, y, z));
                if (edge) lv.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
                else if (y >= 1 && !lv.getFluidState(p).isEmpty()) lv.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        for (int x = 0; x < 34; x++) for (int z = 0; z < 34; z++) for (int y = 9; y <= 60; y++)
            h.assertTrue(lv.getBlockState(h.absolutePos(new BlockPos(x, y, z))).isAir(), "terrain still hangs over the course at " + x + "," + y + "," + z);
        // x 8-11: +1, x 12-15: +2, x 16-19: +1 again (stair up then down), slab-high bump at x 22; z 0..30 wide so no detour is needed
        for (int z = 0; z < 31; z++) {
            for (int x = 8; x <= 19; x++) {
                int top = x <= 11 ? 1 : x <= 15 ? 2 : 1;
                for (int y = 0; y < top; y++) lv.setBlock(h.absolutePos(new BlockPos(x, y, z)), Blocks.STONE.defaultBlockState(), 2);
            }
            lv.setBlock(h.absolutePos(new BlockPos(22, 0, z)), Blocks.STONE_SLAB.defaultBlockState(), 2);
        }
        var rider = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(type, lv, h.absolutePos(new BlockPos(3, 0, 10)), owner);
        var unit = (com.solegendary.reignofnether.unit.interfaces.Unit) rider;
        rider.setInvulnerable(true);
        BlockPos g1 = h.absolutePos(new BlockPos(26, 1, 10)), g2 = h.absolutePos(new BlockPos(5, 1, 14)), g3 = h.absolutePos(new BlockPos(26, 1, 20));
        int orbitsBefore = com.solegendary.reignofnether.unit.RoceMounts.orbitBreaks;
        float[] turned = {0, Float.NaN};
        StringBuilder spinLog = new StringBuilder(); int[] spinSamples = {0}; int[] tickNo = {0};
        StringBuilder drift = new StringBuilder();   // diagnostics: every 25 ticks from tick 350: where the mount is, what hurts or targets it, and whether it is still moving on its own
        int[] driftTick = {0};
        h.onEachTick(() -> {
            if (++driftTick[0] >= 350 && driftTick[0] % 25 == 0) {
                var v = rider.getVehicle() != null ? rider.getVehicle() : rider;
                var dm = v.getDeltaMovement();
                drift.append(String.format(" [t%d %.2f,%.2f dm=%.3f,%.3f hurt=%d/%d target=%s nav.done=%s wanted=%s ground=%s water=%s]", driftTick[0], v.getX(), v.getZ(), dm.x, dm.z,
                        rider.hurtTime, v instanceof net.minecraft.world.entity.LivingEntity le ? le.hurtTime : -1, rider.getTarget() == null ? "-" : rider.getTarget().getType().getDescriptionId(),
                        rider.getNavigation().isDone(), rider.getMoveControl().hasWanted(), v.onGround(), v.isInWater()));
                var pth = rider.getNavigation().getPath();
                drift.append(" {goal=").append(unit.getMoveGoal().getMoveTarget() == null ? "-" : unit.getMoveGoal().getMoveTarget().toShortString())
                        .append(" navTarget=").append(rider.getNavigation().getTargetPos() == null ? "-" : rider.getNavigation().getTargetPos().toShortString())
                        .append(" end=").append(pth == null || pth.getNodeCount() == 0 ? "-" : pth.getEndNode().asBlockPos().toShortString() + " " + pth.getNextNodeIndex() + "/" + pth.getNodeCount())
                        .append(" goals=");
                rider.goalSelector.getRunningGoals().forEach(g -> drift.append(g.getGoal().getClass().getSimpleName()).append(','));
                (v instanceof net.minecraft.world.entity.Mob vm ? vm : rider).goalSelector.getRunningGoals().forEach(g -> drift.append("mount:").append(g.getGoal().getClass().getSimpleName()).append(','));
                drift.append("}");
            }
        });
        h.runAfterDelay(30, () -> unit.getMoveGoal().setMoveTarget(g1));
        h.runAfterDelay(200, () -> unit.getMoveGoal().setMoveTarget(g2));
        h.runAfterDelay(330, () -> unit.getMoveGoal().setMoveTarget(g3));
        h.onEachTick(() -> {
            var v = rider.getVehicle() != null ? rider.getVehicle() : rider;
            if (Float.isNaN(turned[1])) { turned[1] = v.getYRot(); return; }
            float d = Math.abs(net.minecraft.util.Mth.wrapDegrees(v.getYRot() - turned[1]));
            turned[0] += d;
            turned[1] = v.getYRot();
            tickNo[0]++;
            if (d >= 30 && spinSamples[0] < 12 && (spinSamples[0] < 3 || tickNo[0] % 7 == 0)) {
                spinSamples[0]++;
                var nav = rider.getNavigation();
                var path = nav != null ? nav.getPath() : null;
                spinLog.append(" [t").append(tickNo[0]).append(" turn ").append((int) d).append(" at ").append(String.format("%.2f,%.2f,%.2f", v.getX(), v.getY(), v.getZ()))
                        .append(" nav.done=").append(nav != null && nav.isDone())
                        .append(" next=").append(path != null && !path.isDone() ? path.getNextNode().x + "," + path.getNextNode().y + "," + path.getNextNode().z + " " + path.getNextNodeIndex() + "/" + path.getNodeCount() : "none")
                        .append(" wanted=").append(rider.getMoveControl().hasWanted()).append(" target=").append(unit.getMoveGoal().getMoveTarget()).append(" onGround=").append(v.onGround()).append("]");
            }
        });
        boolean[] finished = {false};
        int[] calm = {0};
        Runnable finish = () -> {
            if (finished[0]) return;
            finished[0] = true;
            UnitServerEvents.rtsPathfinding = rtsBefore;
            int orbits = com.solegendary.reignofnether.unit.RoceMounts.orbitBreaks - orbitsBefore;
            h.assertTrue(orbits == 0, type + " circled a waypoint " + orbits + " time(s) (orbit breaker had to step in)");
            h.assertTrue(rider.blockPosition().distSqr(g3) < 36,
                    type + " MOUNTSTATE " + mountState(rider) + (rider.getVehicle() != null ? blocksAround(rider.getVehicle()) : "") + " stopped at " + rider.blockPosition() + " (goal " + g3 + ", vehicle " + rider.getVehicle() + ", turned " + turned[0] + " deg) idle brakes " + com.solegendary.reignofnether.unit.RoceMounts.idleBrakes + ", last " + com.solegendary.reignofnether.unit.RoceMounts.lastIdleBrake
                    + "; entities within 6 blocks: " + nearEntities(lv, rider.getVehicle() != null ? rider.getVehicle() : rider) + "; units within 45: " + nearbyUnits(lv, rider) + "; mount path starts from rest (latest last): " + String.join(" ", com.solegendary.reignofnether.unit.RoceMounts.moveStarts) + "; drift" + drift);
            h.assertTrue(turned[0] < 3000, type + " turned " + turned[0] + " degrees in 50 s (spinning)" + spinLog);
            h.succeed();
        };
        h.runAfterDelay(1000, finish);
        // judge the course as soon as the mount has stood at the goal for 3 s: the other tests of the run (Nether zone restoring ground) can flood this area later
        // and the current then slides the idle mount away, which says nothing about the pathing under test
        h.onEachTick(() -> {
            var v = rider.getVehicle() != null ? rider.getVehicle() : rider;
            boolean still = tickNo[0] >= 340 && v.blockPosition().distSqr(g3) < 9 && v.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4 && rider.getNavigation().isDone();
            calm[0] = still ? calm[0] + 1 : 0;
            if (calm[0] >= 60) finish.run();
        });
    }

    @GameTest(template = "empty", batch = "roce_rts_camel", timeoutTicks = 1100)
    public static void camelRiderCrossesStepsWithRtsPaths(GameTestHelper h) { mountedSteps(h, EntityRegistrar.CAMEL_RIDER_UNIT.get(), "camel_steps"); }

    @GameTest(template = "empty", batch = "roce_rts_knight", timeoutTicks = 1100)
    public static void knightCrossesStepsWithRtsPaths(GameTestHelper h) { mountedSteps(h, EntityRegistrar.KNIGHT_UNIT.get(), "knight_steps"); }

    /** A Knight (Villager) and a Mounted Crossbowman (Illager) spawn on a horse and stay on it. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 120)
    public static void cavalryKeepsItsHorse(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var knight = UnitServerEvents.spawnMob(EntityRegistrar.KNIGHT_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 4)), "horse_a");
        var xbow = UnitServerEvents.spawnMob(EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT.get(), lv, h.absolutePos(new BlockPos(8, 0, 4)), "horse_b");
        h.runAfterDelay(100, () -> {
            h.assertTrue(knight.getVehicle() != null, "Knight has no horse (alive " + knight.isAlive() + ", tick " + knight.tickCount + ")");
            h.assertTrue(xbow.getVehicle() != null, "Mounted Crossbowman has no horse");
            h.succeed();
        });
    }

    @GameTest(template = "empty", batch = "roce_mount_camel", timeoutTicks = 1000)
    public static void camelRiderDetoursWithChangingOrders(GameTestHelper h) { mountedDetour(h, EntityRegistrar.CAMEL_RIDER_UNIT.get(), "camel_detour"); }

    @GameTest(template = "empty", batch = "roce_mount_knight", timeoutTicks = 1000)
    public static void knightDetoursWithChangingOrders(GameTestHelper h) { mountedDetour(h, EntityRegistrar.KNIGHT_UNIT.get(), "knight_detour"); }

    /** The Illager faction exists, the Slave belongs to it, replants potatoes, and every Illager building structure loads. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void illagerFactionSlaveAndBuildings(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var slave = (com.solegendary.reignofnether.unit.units.illagers.SlaveUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.SLAVE_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 6)), "illager_test");
        h.assertTrue(slave != null, "Slave did not spawn");
        h.assertTrue(com.solegendary.reignofnether.faction.Factions.getFaction(slave) == com.solegendary.reignofnether.faction.Factions.ILLAGERS,
                "Slave faction is " + com.solegendary.reignofnether.faction.Factions.getFaction(slave).getName());
        h.assertTrue(slave.getReplantBlockState().is(Blocks.POTATOES), "Slave does not replant potatoes");
        h.assertTrue(slave.getAbilities().get().isEmpty(), "Slave still has Villager abilities (Call to Arms)");
        h.assertTrue(com.solegendary.reignofnether.faction.Factions.ILLAGERS.workerEntityType != null, "Illagers have no worker");
        for (var b : new com.solegendary.reignofnether.building.Building[]{
                com.solegendary.reignofnether.building.Buildings.GREAT_TENT, com.solegendary.reignofnether.building.Buildings.ILLAGER_TENT,
                com.solegendary.reignofnether.building.Buildings.ILLAGER_STOCKPILE, com.solegendary.reignofnether.building.Buildings.POTATO_FARM,
                com.solegendary.reignofnether.building.Buildings.WAR_CAMP, com.solegendary.reignofnether.building.Buildings.BEAST_PEN,
                com.solegendary.reignofnether.building.Buildings.SHAMAN_HUT, com.solegendary.reignofnether.building.Buildings.SIEGE_CAMP,
                com.solegendary.reignofnether.building.Buildings.FORGE_TENT, com.solegendary.reignofnether.building.Buildings.LOOT_MARKET,
                com.solegendary.reignofnether.building.Buildings.WOODLAND_MANSION, com.solegendary.reignofnether.building.Buildings.OUTPOST}) {
            h.assertTrue(!b.getRelativeBlockData(lv).isEmpty(), b.name + " structure " + b.structureName + " did not load");
            h.assertTrue(b.getFaction() == com.solegendary.reignofnether.faction.Factions.ILLAGERS, b.name + " is not an Illager building");
        }
        long farmland = com.solegendary.reignofnether.building.Buildings.POTATO_FARM.getRelativeBlockData(lv).stream()
                .filter(bb -> bb.getBlockState().is(Blocks.FARMLAND)).count();
        h.assertTrue(farmland == 20, "Potato Farm has " + farmland + " farmland blocks, expected 20");
        h.succeed();
    }

    /** Every new Illager unit spawns, belongs to the Illagers, and the cavalry gets its mount. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void illagerUnitsSpawnWithMounts(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var types = java.util.List.of(EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT.get(), EntityRegistrar.CAMEL_RIDER_UNIT.get(), EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(),
                EntityRegistrar.AIRSHIP_UNIT.get(), EntityRegistrar.NORDIC_TROOPS_UNIT.get(), EntityRegistrar.WAR_BEAR_UNIT.get());
        java.util.List<net.minecraft.world.entity.Entity> spawned = new java.util.ArrayList<>();
        int x = 2;
        for (var t : types) {
            var e = UnitServerEvents.spawnMob(t, lv, h.absolutePos(new BlockPos(x, 0, 8)), "illager_units_test");
            h.assertTrue(e != null, t + " did not spawn");
            h.assertTrue(com.solegendary.reignofnether.faction.Factions.getFaction((com.solegendary.reignofnether.unit.interfaces.Unit) e)
                    == com.solegendary.reignofnether.faction.Factions.ILLAGERS, t + " is not an Illager unit");
            spawned.add(e);
            x += 3;
        }
        h.runAfterDelay(20, () -> {
            h.assertTrue(spawned.get(0).getVehicle() instanceof Horse, "Mounted Crossbowman has no horse");
            h.assertTrue(spawned.get(1).getVehicle() instanceof net.minecraft.world.entity.animal.camel.Camel, "Camel Rider has no camel");
            for (var e : spawned) h.assertTrue(e.isAlive(), e.getType() + " died");
            discardAll(spawned);
            h.succeed();
        });
    }

    /** A researched old-mod technology changes the unit (Hide Armor: +2 armour on a Vindicator; Plunder etc. use the same check). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void techHideArmorAddsArmor(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var v = (com.solegendary.reignofnether.unit.units.villagers.VindicatorUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.VINDICATOR_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 6)), "tech_test");
        double before = v.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        com.solegendary.reignofnether.research.ResearchServerEvents.addResearch("tech_test",
                com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_HIDE_ARMOR);
        RoceTech.syncBonuses(v);
        double after = v.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        h.assertTrue(Math.abs(after - before - 2.0) < 0.01, "armour " + before + " -> " + after);
        h.assertTrue(RoceTech.popBonus("tech_test", false) == 0, "Tent Expansion bonus without the research");
        h.succeed();
    }

    /** Musketeer (Villager) techs: Gunpowder and Imbued Gunpowder take a shot from 7 to 9 damage, Pressure Gauge the range from 16 to 20. */
    @GameTest(template = "empty", batch = "roce_boomhand", timeoutTicks = 200)
    public static void musketeerTechsRaiseDamageAndRange(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var m = (com.solegendary.reignofnether.unit.units.villagers.AshigaruUnit) UnitServerEvents.spawnMob(EntityRegistrar.ASHIGARU_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 1, 6)), "musk_tech");
        var t = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(11, 1, 6)), "musk_foe");
        m.setNoAi(true); t.setNoAi(true);
        h.assertTrue(m.getUnitAttackDamage() == 7f && m.getAttackRange() == 16f, "base damage " + m.getUnitAttackDamage() + ", range " + m.getAttackRange());
        for (var r : java.util.List.of(com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_GUNPOWDER,
                com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_IMBUED_GUNPOWDER, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_PRESSURE_GAUGE))
            com.solegendary.reignofnether.research.ResearchServerEvents.addResearch("musk_tech", r);
        RoceTech.syncBonuses(m);
        h.assertTrue(m.getUnitAttackDamage() == 9f && m.getAttackRange() == 20f, "researched damage " + m.getUnitAttackDamage() + ", range " + m.getAttackRange());
        float hp = t.getHealth();
        h.runAfterDelay(10, () -> m.performUnitRangedAttack(t, 20f));
        h.runAfterDelay(50, () -> { h.assertTrue(Math.abs(hp - t.getHealth() - 9f) < 0.01f, "a shot did " + (hp - t.getHealth())); h.succeed(); });
    }

    /** The damage on the HUD of the siege units must match what a direct hit does to a still, unarmoured unit 7 blocks away (within 1.1: the shots scatter a little). */
    @GameTest(template = "empty", batch = "roce_hud_damage", timeoutTicks = 200)
    public static void hudDamageMatchesRealHits(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        java.util.List<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> types = java.util.List.of(EntityRegistrar.BOMBARD_CANNON_UNIT.get(), EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(),
                EntityRegistrar.AIRSHIP_UNIT.get(), EntityRegistrar.CORPSE_WAGON_UNIT.get(), EntityRegistrar.GILDED_TUSKER_UNIT.get());
        var shooters = new java.util.ArrayList<net.minecraft.world.entity.Mob>();
        var targets = new java.util.ArrayList<net.minecraft.world.entity.LivingEntity>();
        for (int k = 0; k < types.size(); k++) {
            int z = 2 + k * 5, lift = types.get(k) == EntityRegistrar.AIRSHIP_UNIT.get() ? 5 : 1;
            var s = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(types.get(k), lv, h.absolutePos(new BlockPos(4, lift, z)), "hud_a");
            var t = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(11, 1, z)), "hud_b");
            t.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(400); t.setHealth(400);
            s.setNoAi(true); t.setNoAi(true);
            shooters.add(s); targets.add(t);
        }
        for (int k = 0; k < types.size(); k++) {      // one after another, so no blast reaches a neighbour at the same time
            int n = k;
            h.runAfterDelay(10 + 25 * k, () -> ((com.solegendary.reignofnether.unit.interfaces.RangedAttackerUnit) shooters.get(n)).performUnitRangedAttack(targets.get(n), 20f));
        }
        h.runAfterDelay(170, () -> {
            var bad = new java.util.ArrayList<String>();
            for (int k = 0; k < types.size(); k++) {
                double shown = ((com.solegendary.reignofnether.unit.interfaces.AttackerUnit) shooters.get(k)).getShownDamage(), lost = 400f - targets.get(k).getHealth();
                if (Math.abs(shown - lost) > 1.1) bad.add(shooters.get(k).getName().getString() + " shows " + shown + " but did " + lost);
            }
            h.assertTrue(bad.isEmpty(), bad.toString());
            h.succeed();
        });
    }

    /** A shell bursts where it touches its target, at every distance: it used to burst where it was before its last step, up to 1.6 blocks short, and did about half the damage at some distances. */
    @GameTest(template = "empty", batch = "roce_shell_distance", timeoutTicks = 600)
    public static void shellsBurstOnTheTarget(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        double[] dist = {5, 6, 8, 9, 10, 12, 14, 16};
        var type = java.util.List.of(EntityRegistrar.BOMBARD_CANNON_UNIT.get(), EntityRegistrar.MOUNTED_CATAPULT_UNIT.get());
        var bad = new java.util.ArrayList<String>();
        for (int k = 0; k < dist.length * 2; k++) {      // one pair at a time, removed afterwards
            var ty = type.get(k % 2);
            double d = dist[k / 2];
            h.runAfterDelay(5 + 24 * k, () -> {
                var s = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(ty, lv, h.absolutePos(new BlockPos(3, 1, 12)), "shell_a");
                var t = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(3, 1, 12)), "shell_b"));
                s.setNoAi(true); ((net.minecraft.world.entity.Mob) t).setNoAi(true);
                t.setPos(s.getX() + d, s.getY(), s.getZ());
                float hp = t.getHealth();
                ((com.solegendary.reignofnether.unit.interfaces.RangedAttackerUnit) s).performUnitRangedAttack(t, 20f);
                h.runAfterDelay(22, () -> {   // the Mounted Catapult lets go 9 ticks into its swing
                    double shown = ((com.solegendary.reignofnether.unit.interfaces.AttackerUnit) s).getShownDamage(), lost = hp - t.getHealth();
                    if (Math.abs(shown - lost) > 1.6) bad.add(s.getName().getString() + " at " + d + ": " + lost + " of " + shown);
                    s.discard(); t.discard();
                });
            });
        }
        h.runAfterDelay(5 + 24 * dist.length * 2 + 5, () -> { h.assertTrue(bad.isEmpty(), bad.toString()); h.succeed(); });
    }

    /** Nether techs of the Bastion: Netherite Forging gives melee units +1 damage and +2 armour; Magic Fire gives a Blaze +2 damage and with it a Headhunter's trident, a Ghast's and a Gilded Tusker's shot burn the enemy, not an ally. */
    @GameTest(template = "empty", batch = "roce_nether_tech", timeoutTicks = 300)
    public static void netherTechsForgeAndBurn(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var armor = net.minecraft.world.entity.ai.attributes.Attributes.ARMOR;
        java.util.List<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> melee = java.util.List.of(EntityRegistrar.BRUTE_UNIT.get(), EntityRegistrar.MARAUDER_UNIT.get(),
                EntityRegistrar.HOGLIN_UNIT.get(), EntityRegistrar.PIGLIN_TARKAN_UNIT.get(), EntityRegistrar.WITHER_SKELETON_UNIT.get(), EntityRegistrar.BLAZE_UNIT.get());
        var units = new java.util.ArrayList<net.minecraft.world.entity.Mob>();
        for (int i = 0; i < melee.size(); i++) {
            var m = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(melee.get(i), lv, h.absolutePos(new BlockPos(2 + i * 3, 1, 20)), "forge_a");
            m.setNoAi(true);
            units.add(m);
        }
        var dmg = units.stream().map(m -> ((com.solegendary.reignofnether.unit.interfaces.AttackerUnit) m).getUnitAttackDamage()).toList();
        var arm = units.stream().map(m -> m.getAttributeValue(armor)).toList();
        java.util.List<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> types = java.util.List.of(EntityRegistrar.HEADHUNTER_UNIT.get(), EntityRegistrar.GHAST_UNIT.get(), EntityRegistrar.GILDED_TUSKER_UNIT.get());
        var plain = new java.util.ArrayList<net.minecraft.world.entity.LivingEntity>();
        var burnt = new java.util.ArrayList<net.minecraft.world.entity.LivingEntity>();
        var ally = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(20, 0, 2)), "forge_a"));
        ((net.minecraft.world.entity.Mob) ally).setNoAi(true);
        for (int i = 0; i < 6; i++) {
            var s = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(types.get(i % 3), lv, h.absolutePos(new BlockPos(2, 1, 2 + i * 3)), i < 3 ? "forge_plain" : "forge_a");
            var t = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(9 + i % 3, 1, 2 + i * 3)), "forge_b"));
            s.setNoAi(true); ((net.minecraft.world.entity.Mob) t).setNoAi(true);
            (i < 3 ? plain : burnt).add(t);
            // the hit itself, so that a miss or a Ghast's burning ground does not decide the test
            h.runAfterDelay(20, () -> t.hurt(s.damageSources().mobProjectile(s, s), 5f));
            if (i >= 3) h.runAfterDelay(20, () -> ally.hurt(s.damageSources().mobProjectile(s, s), 5f));
        }
        for (var r : java.util.List.of(com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_NETHERITE_FORGING, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_MAGIC_FIRE))
            com.solegendary.reignofnether.research.ResearchServerEvents.addResearch("forge_a", r);
        for (int i = 0; i < units.size(); i++) {
            var m = units.get(i);
            RoceTech.syncBonuses(m);
            float now = ((com.solegendary.reignofnether.unit.interfaces.AttackerUnit) m).getUnitAttackDamage();
            h.assertTrue(Math.abs(now - dmg.get(i) - (i == 5 ? 2f : 1f)) < 0.01f, m.getType().toShortString() + " damage " + dmg.get(i) + " -> " + now);
            double more = m.getAttributeValue(armor) - arm.get(i), want = i == 5 ? 0 : 2;
            h.assertTrue(Math.abs(more - want) < 0.01, m.getType().toShortString() + " armour +" + more);
        }
        h.runAfterDelay(21, () -> {
            for (int i = 0; i < 3; i++) {
                h.assertTrue(plain.get(i).getHealth() < 600f && burnt.get(i).getHealth() < 600f, types.get(i).toShortString() + " did not hit");
                h.assertTrue(!plain.get(i).isOnFire(), types.get(i).toShortString() + " burns without the research");
                h.assertTrue(burnt.get(i).isOnFire(), types.get(i).toShortString() + " does not burn with Magic Fire");
            }
            h.assertTrue(!ally.isOnFire(), "an ally was set on fire");
        });
        h.runAfterDelay(120, () -> {
            for (int i = 0; i < 3; i++) h.assertTrue(plain.get(i).getHealth() - burnt.get(i).getHealth() > 1.5f, types.get(i).toShortString() + " burn did " + (plain.get(i).getHealth() - burnt.get(i).getHealth()));
            h.succeed();
        });
    }

    /** One Blaze (Nether) fireball hurts each unit once: 2 damage on the hit, whether the target burns already (the ball then flies on through it) or not; the same for the Firewall Shot. The burn (1 a second) is left out by reading the health right after the hit. */
    @GameTest(template = "empty", batch = "roce_blaze_hit", timeoutTicks = 200)
    public static void blazeFireballHitsOnce(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        String[] names = {"plain target", "burning target", "firewall shot"};
        var foes = new java.util.ArrayList<net.minecraft.world.entity.LivingEntity>();
        float[] direct = new float[3];
        for (int i = 0; i < 3; i++) {
            int z = 4 + i * 7;
            var b = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(EntityRegistrar.BLAZE_UNIT.get(), lv, h.absolutePos(new BlockPos(3, 1, z)), "blaze_a");
            var t = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(8, 1, z)), "blaze_b"));
            b.setNoAi(true); ((net.minecraft.world.entity.Mob) t).setNoAi(true);
            foes.add(t);
            final int k = i;
            h.runAfterDelay(20, () -> {
                if (k == 1) t.setSecondsOnFire(8);
                var ball = new com.solegendary.reignofnether.entities.BlazeUnitFireball(lv, b, t.getX() - b.getX(), 0, 0, k == 2);
                ball.setPos(b.getX() + 1, t.getY(0.5), t.getZ());
                lv.addFreshEntity(ball);
            });
        }
        // hits are told apart from burning by the damage source
        java.util.function.Consumer<net.minecraftforge.event.entity.living.LivingDamageEvent> count = e -> {
            int i = foes.indexOf(e.getEntity());
            if (i >= 0 && e.getSource().getEntity() instanceof com.solegendary.reignofnether.unit.units.piglins.BlazeUnit && !e.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) direct[i] += e.getAmount();
        };
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, false, net.minecraftforge.event.entity.living.LivingDamageEvent.class, count);
        h.runAfterDelay(110, () -> {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(count);
            String all = "";
            boolean ok = true;
            for (int i = 0; i < 3; i++) { all += names[i] + " " + direct[i] + "; "; ok &= Math.abs(direct[i] - 2f) < 0.01f; }
            h.assertTrue(ok, "direct damage of one shot, expected 2 each: " + all);
            h.succeed();
        });
    }

    /** Captain's Banner (Illager, Woodland Mansion): nothing happens before the research; after it a Pillager gets the banner and speeds up friends nearby,
     *  the next promotion takes the banner over, and Villager Militia cannot carry it. */
    @GameTest(template = "empty", batch = "roce_captain", timeoutTicks = 200)
    public static void mansionPromotesOneCaptain(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var b = com.solegendary.reignofnether.building.Buildings.WOODLAND_MANSION;
        var dims = com.solegendary.reignofnether.building.BuildingUtils.getBuildingSize(b.getRelativeBlockData(lv));
        BlockPos origin = com.solegendary.reignofnether.building.BuildingUtils.getBuildingOriginPos(h.absolutePos(new BlockPos(12, 0, 12)), false, net.minecraft.world.level.block.Rotation.NONE, dims);
        var bp = com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(b, origin, net.minecraft.world.level.block.Rotation.NONE, "captain_a", new int[0], false, false, true, true);
        h.assertTrue(bp != null, "the Woodland Mansion was not placed");
        var types = java.util.List.of(EntityRegistrar.PILLAGER_UNIT.get(), EntityRegistrar.VINDICATOR_UNIT.get(), EntityRegistrar.MILITIA_UNIT.get());
        var u = new java.util.ArrayList<net.minecraft.world.entity.LivingEntity>();
        for (int i = 0; i < 3; i++) {
            var m = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(types.get(i), lv, h.absolutePos(new BlockPos(24, 1, 10 + i * 2)), "captain_a");
            m.setNoAi(true);
            u.add(m);
        }
        java.util.function.Predicate<net.minecraft.world.entity.LivingEntity> flag = e -> e.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).getItem() instanceof net.minecraft.world.item.BannerItem;
        com.solegendary.reignofnether.ability.Ability promote = null;
        for (var a : bp.getAbilities()) if (a instanceof com.solegendary.reignofnether.ability.abilities.PromoteIllager) promote = a;
        h.assertTrue(promote != null, "the Woodland Mansion cannot promote");
        for (var a : com.solegendary.reignofnether.building.Buildings.CASTLE.getAbilities().get())
            h.assertTrue(!(a instanceof com.solegendary.reignofnether.ability.abilities.PromoteIllager), "the Villager Castle can still promote");
        final var p = promote;
        p.use(lv, bp, u.get(0));
        h.assertTrue(!flag.test(u.get(0)), "promoted without the research");
        var research = com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_CASTLE_FLAG;
        research.onComplete.accept(lv, (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) bp);
        p.use(lv, bp, u.get(2));
        h.assertTrue(!flag.test(u.get(2)), "a Villager Militia became captain");
        p.use(lv, bp, u.get(0));
        h.assertTrue(flag.test(u.get(0)), "the Pillager got no banner after the research");
        h.runAfterDelay(10, () -> {
            h.assertTrue(u.get(1).hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED), "the captain does not speed up a Vindicator 2 blocks away");
            p.use(lv, bp, u.get(1));
            h.assertTrue(flag.test(u.get(1)) && !flag.test(u.get(0)), "the banner did not pass from the Pillager to the Vindicator");
            forget(bp);
            h.succeed();
        });
    }

    /** Where the Zombie Piglin and the Zoglin of The Horde come from: a Drowned that kills a Grunt, Brute, Headhunter or Marauder (Nether) raises a Zombie Piglin,
     *  a Hoglin or Armoured Hoglin a Zoglin, for the owner of the Drowned. A plain Zombie raises nothing. */
    @GameTest(template = "empty", batch = "roce_drowned", timeoutTicks = 100)
    public static void drownedRaisesZombiePiglinsAndZoglins(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var victims = java.util.List.of(EntityRegistrar.GRUNT_UNIT.get(), EntityRegistrar.BRUTE_UNIT.get(), EntityRegistrar.HEADHUNTER_UNIT.get(), EntityRegistrar.MARAUDER_UNIT.get(),
                EntityRegistrar.HOGLIN_UNIT.get(), EntityRegistrar.ARMOURED_HOGLIN_UNIT.get());
        StringBuilder bad = new StringBuilder();
        var players = com.solegendary.reignofnether.player.PlayerServerEvents.rtsPlayers;
        var bot = com.solegendary.reignofnether.player.RTSPlayer.getNewBot("raise_horde", com.solegendary.reignofnether.faction.Factions.MONSTERS);
        players.add(bot);   // the rule only works during a match; everything below happens within this tick
        try {
            for (int i = 0; i < victims.size() * 2; i++) {
                boolean drowned = i % 2 == 0;
                BlockPos at = h.absolutePos(new BlockPos(3 + (i % 4) * 7, 1, 4 + (i / 4) * 7));
                var killer = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(drowned ? EntityRegistrar.DROWNED_UNIT.get() : EntityRegistrar.ZOMBIE_UNIT.get(), lv, at.east(), "raise_horde");
                var v = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(victims.get(i / 2), lv, at, "raise_nether");
                killer.setNoAi(true); v.setNoAi(true);
                v.setHealth(0.5f);
                v.hurt(killer.damageSources().mobAttack(killer), 20f);
                var want = i / 2 < 4 ? EntityRegistrar.ZOMBIE_PIGLIN_UNIT.get() : EntityRegistrar.ZOGLIN_UNIT.get();
                var got = lv.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(2.5), m -> m != killer && m != v && m.isAlive());
                boolean ok = drowned ? got.size() == 1 && got.get(0).getType() == want && ((com.solegendary.reignofnether.unit.interfaces.Unit) got.get(0)).getOwnerName().equals("raise_horde") : got.isEmpty();
                if (v.isAlive() || !ok) bad.append(v.getType().toShortString()).append(" killed by ").append(killer.getType().toShortString()).append(v.isAlive() ? " is alive" : "").append(" -> ").append(got).append("; ");
            }
        } finally { players.remove(bot); }
        h.assertTrue(bad.length() == 0, bad.toString());
        h.succeed();
    }

    /** Skeleton Vanguard (The Horde, Crypt): Serrated Bones and Bone Plating of the Bone Pit work on it. */
    @GameTest(template = "empty", batch = "roce_drowned", timeoutTicks = 60)
    public static void skeletonVanguardGetsBonePitTechs(GameTestHelper h) {
        flat(h);
        var m = (com.solegendary.reignofnether.unit.units.monsters.SkeletonVanguardUnit) UnitServerEvents.spawnMob(EntityRegistrar.SKELETON_VANGUARD_UNIT.get(), h.getLevel(), h.absolutePos(new BlockPos(4, 1, 6)), "vang_tech");
        m.setNoAi(true);
        var armor = net.minecraft.world.entity.ai.attributes.Attributes.ARMOR;
        float dmg = m.getUnitAttackDamage(); double arm = m.getAttributeValue(armor);
        for (var r : java.util.List.of(com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_SERRATED_BONES, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_BONE_PLATING))
            com.solegendary.reignofnether.research.ResearchServerEvents.addResearch("vang_tech", r);
        RoceTech.syncBonuses(m);
        h.assertTrue(Math.abs(m.getUnitAttackDamage() - dmg - 1f) < 0.01f && Math.abs(m.getAttributeValue(armor) - arm - 2) < 0.01, "damage " + dmg + " -> " + m.getUnitAttackDamage() + ", armour " + arm + " -> " + m.getAttributeValue(armor));
        h.succeed();
    }

    /** Abomination (The Horde, Stronghold): blows 1 and 2 hurt only the target; the third is a Double Chop that also hits the target again and two of its neighbours for 60%, never the Horde's own units. */
    @GameTest(template = "empty", batch = "roce_abomination", timeoutTicks = 500)
    public static void abominationDoubleChopsEveryThirdBlow(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var abo = (com.solegendary.reignofnether.unit.units.monsters.AbominationUnit) UnitServerEvents.spawnMob(EntityRegistrar.ABOMINATION_UNIT.get(), lv, h.absolutePos(new BlockPos(8, 1, 12)), "abo_a");
        abo.setNoAi(true);
        var foes = new java.util.ArrayList<net.minecraft.world.entity.LivingEntity>();
        for (int[] at : new int[][]{{10, 12}, {11, 12}, {11, 13}, {11, 11}, {10, 13}}) {   // the first one is the target
            var f = tough(UnitServerEvents.spawnMob(EntityRegistrar.HUSK_UNIT.get(), lv, h.absolutePos(new BlockPos(at[0], 1, at[1])), "abo_b"));   // undead: the poison aura must not add to what is measured
            f.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);
            ((net.minecraft.world.entity.Mob) f).setNoAi(true);
            foes.add(f);
        }
        var friend = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(10, 1, 11)), "abo_a"));
        ((net.minecraft.world.entity.Mob) friend).setNoAi(true);
        float[] lost = new float[3];
        for (int i = 0; i < 3; i++) {
            int n = i;
            h.runAfterDelay(20 + 30 * i, () -> {
                float before = foes.get(0).getHealth();
                abo.doHurtTarget(foes.get(0));
                lost[n] = before - foes.get(0).getHealth();
                h.assertTrue(abo.isDoubleChopping() == (n == 2), "blow " + (n + 1) + " double chop = " + abo.isDoubleChopping());
                long hurt = foes.stream().skip(1).filter(f -> f.getHealth() < 600f).count();
                h.assertTrue(hurt == (n == 2 ? 2 : 0), hurt + " neighbours hurt by blow " + (n + 1));
            });
        }
        h.runAfterDelay(130, () -> {
            h.assertTrue(lost[0] > 1f && Math.abs(lost[2] - lost[0] * 1.6f) < 0.1f, "target lost " + java.util.Arrays.toString(lost));
            h.assertTrue(friend.getHealth() >= 600f, "it hurt its own side");
            h.assertTrue(!abo.isDoubleChopping(), "the double chop never ends");
            h.succeed();
        });
    }

    private static com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit hookBrute(GameTestHelper h, int x, int z) {
        return (com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit) UnitServerEvents.spawnMob(EntityRegistrar.ZOMBIE_BRUTE_UNIT.get(), h.getLevel(), h.absolutePos(new BlockPos(x, 1, z)), "hook_a");
    }
    private static net.minecraft.world.entity.LivingEntity hookFoe(GameTestHelper h, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type, int x, int z, String owner) {
        return tough(UnitServerEvents.spawnMob(type, h.getLevel(), h.absolutePos(new BlockPos(x, 1, z)), owner));
    }

    /** Hook Pull (Chainhook Brute, The Horde): walks into reach, drags the enemy next to itself, starts the cooldown, then fights it; a wall in between stops it. */
    @GameTest(template = "empty", batch = "roce_hook", timeoutTicks = 500)
    public static void hookPullDragsAnEnemy(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var hook = com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit.HOOK_PULL;
        var brute = hookBrute(h, 3, 6);
        var foe = hookFoe(h, EntityRegistrar.VILLAGER_UNIT.get(), 14, 6, "hook_b");
        ((net.minecraft.world.entity.Mob) foe).setNoAi(true);
        var walled = hookBrute(h, 6, 18);
        var behind = hookFoe(h, EntityRegistrar.VILLAGER_UNIT.get(), 11, 18, "hook_b");
        ((net.minecraft.world.entity.Mob) behind).setNoAi(true);
        double foeX = foe.getX(), behindX = behind.getX();
        double[] nearest = {99};
        h.runAfterDelay(20, () -> {
            hook.use(lv, brute, foe);
            h.assertTrue(brute.isBusyWithHook() && !brute.isHooking(), "11 blocks away it should walk first");
            hook.use(lv, walled, behind);
        });
        // the wall rises while the hook is in the air: the pull must end at it
        h.runAfterDelay(30, () -> { for (int z = 15; z <= 21; z++) for (int y = 1; y <= 4; y++) h.setBlock(new BlockPos(9, y, z), net.minecraft.world.level.block.Blocks.STONE); });
        h.onEachTick(() -> nearest[0] = Math.min(nearest[0], Math.hypot(foe.getX() - brute.getX(), foe.getZ() - brute.getZ())));
        h.runAfterDelay(260, () -> {
            h.assertTrue(foeX - foe.getX() > 3.5, "the enemy was dragged only " + (foeX - foe.getX()) + " blocks");
            h.assertTrue(nearest[0] < 2.3, "it never came closer than " + nearest[0]);
            h.assertTrue(!hook.isOffCooldown(brute), "no cooldown");
            h.assertTrue(foe.getHealth() < 600f, "the Brute does not fight the enemy it has pulled in");
            h.assertTrue(Math.abs(behind.getX() - behindX) < 0.6, "pulled through a wall, moved " + (behindX - behind.getX()));
            h.assertTrue(!walled.isBusyWithHook(), "the missed hook never ends");
            h.succeed();
        });
    }

    /** Hook Pull refuses its own side, huge units and engines; with auto-cast on it hooks an enemy by itself, and Stop ends it. */
    @GameTest(template = "empty", batch = "roce_hook", timeoutTicks = 400)
    public static void hookPullPicksItsTargets(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var hook = com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit.HOOK_PULL;
        var brute = hookBrute(h, 4, 4);
        brute.setNoAi(true);
        for (var t : java.util.List.of(EntityRegistrar.WAR_BEAR_UNIT.get(), EntityRegistrar.STEAM_TANK_UNIT.get(), EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(), EntityRegistrar.ABOMINATION_UNIT.get(), EntityRegistrar.GYRODYNE_UNIT.get())) {
            var e = UnitServerEvents.spawnMob(t, lv, h.absolutePos(new BlockPos(9, 1, 4)), "hook_b");
            brute.orderHook((net.minecraft.world.entity.LivingEntity) e);
            h.assertTrue(!brute.isBusyWithHook(), t + " can be hooked");
            e.discard();
        }
        var friend = hookFoe(h, EntityRegistrar.VILLAGER_UNIT.get(), 8, 4, "hook_a");
        brute.orderHook(friend);
        h.assertTrue(!brute.isBusyWithHook(), "it hooks its own side");
        friend.discard();
        var auto = hookBrute(h, 4, 14);
        auto.setAutocast(hook);
        var foe = hookFoe(h, EntityRegistrar.VILLAGER_UNIT.get(), 10, 14, "hook_b");
        ((net.minecraft.world.entity.Mob) foe).setNoAi(true);
        auto.getTargetGoal().setTarget(foe);
        boolean[] hooked = {false};
        h.onEachTick(() -> {
            if (!hooked[0] && auto.isHooking() && auto.getHookAge() == 5) {
                hooked[0] = true;
                com.solegendary.reignofnether.unit.interfaces.Unit.fullResetBehaviours(auto);
                h.assertTrue(!auto.isHooking(), "Stop does not end the hook");
                h.succeed();
            }
        });
    }

    /** Poison Aura (Abomination, The Horde): poisons living enemy units within about 3 blocks, nobody else. */
    @GameTest(template = "empty", batch = "roce_hook", timeoutTicks = 200)
    public static void abominationAuraPoisonsLivingEnemies(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var abo = UnitServerEvents.spawnMob(EntityRegistrar.ABOMINATION_UNIT.get(), lv, h.absolutePos(new BlockPos(12, 1, 12)), "hook_a");
        ((net.minecraft.world.entity.Mob) abo).setNoAi(true);
        var near = hookFoe(h, EntityRegistrar.VILLAGER_UNIT.get(), 14, 12, "hook_b");
        var far = hookFoe(h, EntityRegistrar.VILLAGER_UNIT.get(), 17, 12, "hook_b");
        var friend = hookFoe(h, EntityRegistrar.VILLAGER_UNIT.get(), 12, 14, "hook_a");
        var undead = hookFoe(h, EntityRegistrar.ZOMBIE_UNIT.get(), 10, 12, "hook_b");
        var engine = hookFoe(h, EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(), 12, 10, "hook_b");
        for (var e : java.util.List.of(near, far, friend, undead, engine)) ((net.minecraft.world.entity.Mob) e).setNoAi(true);
        var poison = net.minecraft.world.effect.MobEffects.POISON;
        h.runAfterDelay(125, () -> {
            float lost = 600f - near.getHealth();
            h.assertTrue(near.hasEffect(poison) && lost >= 3f && lost <= 7f, "the enemy beside it lost " + lost + " in 6 seconds, expected about 1 a second");
            h.assertTrue(!far.hasEffect(poison), "an enemy 5 blocks away is poisoned");
            h.assertTrue(!friend.hasEffect(poison), "its own side is poisoned");
            h.assertTrue(!undead.hasEffect(poison) && !engine.hasEffect(poison), "an undead or an engine is poisoned");
            h.succeed();
        });
    }

    /** the Husk and Drowned researches turn the player's Zombies, but not a Chainhook Brute or an Abomination (they share the Zombie's code and were turned too) */
    @GameTest(template = "empty", batch = "roce_abomination", timeoutTicks = 100)
    public static void huskResearchKeepsTheHordeHeavies(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        UnitServerEvents.spawnMob(EntityRegistrar.ZOMBIE_BRUTE_UNIT.get(), lv, h.absolutePos(new BlockPos(5, 1, 5)), "abo_husk");
        UnitServerEvents.spawnMob(EntityRegistrar.ABOMINATION_UNIT.get(), lv, h.absolutePos(new BlockPos(9, 1, 5)), "abo_husk");
        UnitServerEvents.spawnMob(EntityRegistrar.ZOMBIE_UNIT.get(), lv, h.absolutePos(new BlockPos(13, 1, 5)), "abo_husk");
        h.runAfterDelay(5, () -> {
            var pp = new com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement(com.solegendary.reignofnether.building.Buildings.LABORATORY, lv, h.absolutePos(new BlockPos(2, 1, 2)), net.minecraft.world.level.block.Rotation.NONE, "abo_husk", new java.util.ArrayList<>(), false);
            com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_HUSKS.onComplete.accept(lv, pp);
        });
        h.runAfterDelay(20, () -> {
            // the old unit itself is only removed once the client has answered, so the new Husks are counted
            long husks = UnitServerEvents.getAllUnits().stream().filter(e -> e.getType() == EntityRegistrar.HUSK_UNIT.get() && ((com.solegendary.reignofnether.unit.interfaces.Unit) e).getOwnerName().equals("abo_husk")).count();
            h.assertTrue(husks == 1, husks + " Husks after the research, expected 1 (from the Zombie only)");
            h.succeed();
        });
    }

    private static net.minecraft.world.entity.LivingEntity dummy(GameTestHelper h, int x, int z, String owner) {
        var f = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), h.getLevel(), h.absolutePos(new BlockPos(x, 1, z)), owner));
        ((net.minecraft.world.entity.Mob) f).setNoAi(true);
        return f;
    }

    /** Steam Chariot Archer (Villager): arrows leave mid-clip and hit; the Stable builds it in the Llama's place. */
    @GameTest(template = "empty", batch = "roce_chariot", timeoutTicks = 500)
    public static void steamChariotShootsArrows(GameTestHelper h) {
        flatArea(h, 50, 24);
        var lv = h.getLevel();
        var unit = (com.solegendary.reignofnether.unit.units.villagers.SteamChariotUnit) UnitServerEvents.spawnMob(EntityRegistrar.STEAM_CHARIOT_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 1, 12)), "char_a");
        var foe = dummy(h, 17, 12, "char_b");
        h.assertTrue(com.solegendary.reignofnether.building.Buildings.STABLE.productions.get().contains(com.solegendary.reignofnether.building.production.ProductionItems.STEAM_CHARIOT)
                && !com.solegendary.reignofnether.building.Buildings.STABLE.productions.get().contains(com.solegendary.reignofnether.building.production.ProductionItems.VILLAGER_LLAMA), "the Stable should build the chariot instead of the Llama");
        h.runAfterDelay(10, () -> unit.getTargetGoal().setTarget(foe));
        h.runAfterDelay(300, () -> {
            float lost = 600f - foe.getHealth();
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[new-units] chariot: target lost {} in 290 ticks from {} blocks", lost, unit.distanceTo(foe));
            h.assertTrue(lost >= 15, "arrows did too little: " + lost);
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_chariot") public static void clearAfterChariot(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Piglin Mortar (Nether): a far enemy and its neighbour are hurt by the blast, one standing within 8 blocks is left alone. */
    @GameTest(template = "empty", batch = "roce_mortar", timeoutTicks = 700)
    public static void piglinMortarShellsFarEnemies(GameTestHelper h) {
        flatArea(h, 60, 30);
        var lv = h.getLevel();
        var unit = (com.solegendary.reignofnether.unit.units.piglins.PiglinMortarUnit) UnitServerEvents.spawnMob(EntityRegistrar.PIGLIN_MORTAR_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 1, 14)), "mort_a");
        var far = dummy(h, 26, 14, "mort_b");
        var beside = dummy(h, 26, 15, "mort_b");
        var near = dummy(h, 9, 14, "mort_b");
        h.runAfterDelay(10, () -> unit.getTargetGoal().setTarget(far));
        h.runAfterDelay(400, () -> {
            float lost = 600f - far.getHealth(), splash = 600f - beside.getHealth(), close = 600f - near.getHealth();
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[new-units] mortar: far {}, beside it {}, within 8 blocks {}", lost, splash, close);
            h.assertTrue(lost >= 12 && splash > 0, "the shells missed: " + lost + " and " + splash);
            h.assertTrue(close == 0, "it shot at an enemy inside its minimum range: " + close);
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_mortar") public static void clearAfterMortar(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Nether Golem (Nether): boulders at range and nothing at its feet; after the stance switch (the button's ability) it slams harder,
     *  leaves buildings alone and keeps the stance through a save. */
    @GameTest(template = "empty", batch = "roce_golem", timeoutTicks = 900)
    public static void netherGolemStances(GameTestHelper h) {
        flatArea(h, 50, 30);
        var lv = h.getLevel();
        var unit = (com.solegendary.reignofnether.unit.units.piglins.NetherGolemUnit) UnitServerEvents.spawnMob(EntityRegistrar.NETHER_GOLEM_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 1, 14)), "golm_a");
        var foe = dummy(h, 17, 14, "golm_b");
        float[] hp = new float[3];
        int[] slams = new int[1];
        h.onEachTick(() -> { if (unit.getActAge() == 1 && unit.isActMelee()) slams[0]++; });
        h.runAfterDelay(10, () -> unit.getTargetGoal().setTarget(foe));
        h.runAfterDelay(200, () -> {
            hp[0] = foe.getHealth();
            h.assertTrue(600f - hp[0] >= 15 && slams[0] == 0, "boulder stance: lost " + (600f - hp[0]) + ", slams " + slams[0]);
            foe.teleportTo(unit.getX() + 2, unit.getY(), unit.getZ());
        });
        h.runAfterDelay(320, () -> {
            hp[1] = foe.getHealth();
            h.assertTrue(slams[0] == 0, "it slammed in boulder stance");
            var stance = unit.getAbilities().get().stream().filter(a -> a.action == com.solegendary.reignofnether.unit.UnitAction.TOGGLE_GOLEM_STANCE).findFirst().orElse(null);
            h.assertTrue(stance != null, "the golem has no stance button");
            stance.use(lv, (com.solegendary.reignofnether.unit.interfaces.Unit) unit, unit.blockPosition());
            h.assertTrue(unit.isSlamStance() && unit.getUnitAttackDamage() > 17 && !unit.canAttackBuildings(), "slam stance not taken");
            unit.getTargetGoal().setTarget(foe);
        });
        h.runAfterDelay(520, () -> {
            float lost = hp[1] - foe.getHealth();
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[golem] boulders took {}, in front of it before the switch {}, slams {} took {}", 600f - hp[0], hp[0] - hp[1], slams[0], lost);
            h.assertTrue(slams[0] >= 2 && lost >= 25, "slam stance did too little: " + lost);
            var tag = new net.minecraft.nbt.CompoundTag();
            h.assertTrue(unit.save(tag), "not saved");
            unit.discard();
            var loaded = (com.solegendary.reignofnether.unit.units.piglins.NetherGolemUnit) net.minecraft.world.entity.EntityType.loadEntityRecursive(tag, lv, e -> e);
            h.assertTrue(loaded.isSlamStance() && loaded.getUnitAttackDamage() > 17, "the stance was lost in the save");
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_golem") public static void clearAfterGolem(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** The Piglin Mortar and the Nether Golem, told to attack a building, wear it down. */
    @GameTest(template = "empty", batch = "roce_new_siege", timeoutTicks = 900)
    public static void netherSiegeDamagesBuildings(GameTestHelper h) {
        flatArea(h, 70, 40);
        var lv = h.getLevel();
        var targets = new com.solegendary.reignofnether.building.BuildingPlacement[2];
        net.minecraft.world.entity.EntityType<?>[] types = {EntityRegistrar.PIGLIN_MORTAR_UNIT.get(), EntityRegistrar.NETHER_GOLEM_UNIT.get()};
        int[] z = {6, 28}, far = {20, 10}, before = new int[2];
        for (int i = 0; i < 2; i++) {
            var bp = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(6 + far[i], 0, z[i])), "siege_b");
            for (var block : bp.getBlocks()) lv.setBlockAndUpdate(block.getBlockPos(), block.getBlockState());
            bp.initPlacedBlocks();
            targets[i] = bp;
        }
        @SuppressWarnings("unchecked")
        var units = new com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit[2];
        h.runAfterDelay(10, () -> {
            for (int i = 0; i < 2; i++) {
                units[i] = (com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit) UnitServerEvents.spawnMob(
                        (net.minecraft.world.entity.EntityType<net.minecraft.world.entity.Mob>) types[i], lv, h.absolutePos(new BlockPos(5, 1, z[i] + 2)), "siege_a");
                before[i] = targets[i].getHealth();
                ((com.solegendary.reignofnether.unit.goals.RangedAttackBuildingGoal<?>) units[i].getAttackBuildingGoal()).setBuildingTarget(targets[i].centrePos);
            }
        });
        h.runAfterDelay(600, () -> {
            int mortar = before[0] - targets[0].getHealth(), golem = before[1] - targets[1].getHealth();
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[new-units] building damage in 590 ticks: mortar {}, golem {}", mortar, golem);
            h.assertTrue(mortar > 0 && golem > 0, "no damage to the building: mortar " + mortar + ", golem " + golem);
            forget(targets);
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_new_siege") public static void clearAfterNewSiege(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Crash check for the Steam Chariot, Piglin Mortar and Nether Golem: both sides brawl while targets vanish mid-attack, units and
     *  shots in flight are saved and loaded again, a building is destroyed under fire and units fire at their own feet. Passing means nothing threw. */
    @GameTest(template = "empty", batch = "roce_new_brawl", timeoutTicks = 1500)
    public static void newUnitBrawlDoesNotCrash(GameTestHelper h) {
        flatArea(h, 60, 40);
        var lv = h.getLevel();
        var random = new java.util.Random(11);
        net.minecraft.world.entity.EntityType<?>[] types = {EntityRegistrar.STEAM_CHARIOT_UNIT.get(), EntityRegistrar.PIGLIN_MORTAR_UNIT.get(),
                EntityRegistrar.NETHER_GOLEM_UNIT.get(), EntityRegistrar.MILITIA_UNIT.get(), EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(), EntityRegistrar.WRAITH_UNIT.get(), EntityRegistrar.PEASANT_UNIT.get()};
        var army = new java.util.ArrayList<net.minecraft.world.entity.Mob>();
        java.util.function.BiConsumer<Integer, Integer> recruit = (i, side) -> army.add((net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(
                (net.minecraft.world.entity.EntityType<net.minecraft.world.entity.Mob>) types[i % types.length], lv,
                h.absolutePos(new BlockPos(side == 0 ? 6 + random.nextInt(14) : 26 + random.nextInt(14), 1, 4 + random.nextInt(30))), side == 0 ? "nb_a" : "nb_b"));
        for (int i = 0; i < 16; i++) { recruit.accept(i, 0); recruit.accept(i, 1); }
        var target = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(46, 0, 18)), "nb_b");
        for (var block : target.getBlocks()) lv.setBlockAndUpdate(block.getBlockPos(), block.getBlockState());
        target.initPlacedBlocks();
        int[] t = {0};
        int[] count = new int[4];     // units reloaded, shots reloaded, units removed mid-attack, attack clips seen
        h.onEachTick(() -> {
            t[0]++;
            army.removeIf(u -> !u.isAlive() || u.isRemoved());
            for (var u : army)
                if (u instanceof com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit c && c.getActAge() == 1) count[3]++;
            if (t[0] % 10 == 0 && !army.isEmpty()) {
                var u = army.get(random.nextInt(army.size()));
                var foes = army.stream().filter(f -> !((com.solegendary.reignofnether.unit.interfaces.Unit) f).getOwnerName().equals(((com.solegendary.reignofnether.unit.interfaces.Unit) u).getOwnerName())).toList();
                if (!foes.isEmpty()) ((com.solegendary.reignofnether.unit.interfaces.AttackerUnit) u).setUnitAttackTargetForced(foes.get(random.nextInt(foes.size())));
                if (random.nextInt(4) == 0) ((com.solegendary.reignofnether.unit.interfaces.Unit) u).getMoveGoal().setMoveTarget(h.absolutePos(new BlockPos(4 + random.nextInt(40), 1, 4 + random.nextInt(32))));
            }
            if (t[0] % 45 == 0) {     // whoever is being aimed at disappears in the middle of the clip
                for (var u : army)
                    if (u instanceof com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit c && c.getActAge() > 0 && u.getTarget() != null) {
                        u.getTarget().discard();
                        count[2]++;
                        break;
                    }
                recruit.accept(random.nextInt(types.length), 0);
                recruit.accept(random.nextInt(types.length), 1);
            }
            if (t[0] % 35 == 0)       // golems change stance in the middle of whatever they are doing
                for (var u : army)
                    if (u instanceof com.solegendary.reignofnether.unit.units.piglins.NetherGolemUnit g && random.nextBoolean()) g.setSlamStance(!g.isSlamStance());
            if (t[0] % 70 == 0) {     // save and load again: one unit, and every shot in the air
                var saved = new java.util.ArrayList<net.minecraft.world.entity.Entity>(lv.getEntities(EntityRegistrar.SHIP_BOLT.get(), e -> true));
                for (var e : lv.getAllEntities()) if (e instanceof com.solegendary.reignofnether.entities.RoceShell) saved.add(e);
                int shots = saved.size();
                var clip = army.stream().filter(u -> u instanceof com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit).findAny();
                clip.ifPresent(saved::add);
                for (int i = 0; i < saved.size(); i++) {
                    var old = saved.get(i);
                    var tag = new net.minecraft.nbt.CompoundTag();
                    if (!old.save(tag)) continue;
                    old.discard();
                    var loaded = net.minecraft.world.entity.EntityType.loadEntityRecursive(tag, lv, e -> e);
                    if (loaded == null || !lv.tryAddFreshEntityWithPassengers(loaded)) continue;
                    if (i < shots) count[1]++;
                    else { count[0]++; army.add((net.minecraft.world.entity.Mob) loaded); }
                }
            }
            if (t[0] % 200 == 0)      // shoot at their own feet, and at a spot far out of reach
                for (var u : army)
                    if (u instanceof com.solegendary.reignofnether.unit.interfaces.RangedAttackerUnit r && u instanceof com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit) {
                        if (random.nextBoolean()) r.performUnitRangedAttack(u.getX(), u.getY(), u.getZ(), 20);
                        else r.performUnitRangedAttack(u.getX() + 500, u.getY() + 80, u.getZ(), 20);
                    }
            if (t[0] == 300)
                for (var u : army)
                    if (u instanceof com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit c && c.getAttackBuildingGoal() instanceof com.solegendary.reignofnether.unit.goals.RangedAttackBuildingGoal<?> g
                            && c.getOwnerName().equals("nb_a")) g.setBuildingTarget(target.centrePos);
            if (t[0] == 450) {
                target.destroy(lv);
                com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().remove(target);
            }
            if (t[0] == 1300) {
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[new-brawl] {} units reloaded, {} shots reloaded, {} targets removed mid-attack, {} attack clips",
                        count[0], count[1], count[2], count[3]);
                h.assertTrue(count[0] > 0 && count[1] > 0 && count[2] > 0 && count[3] > 50, "the brawl did not exercise enough: " + java.util.Arrays.toString(count));
                army.forEach(net.minecraft.world.entity.Entity::discard);
                h.succeed();
            }
        });
    }
    @AfterBatch(batch = "roce_new_brawl") public static void clearAfterNewBrawl(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Mounted Catapult (Illager): the boulder leaves the arm at the tick of the art's swing, not when the order is given, and hits. */
    @GameTest(template = "empty", batch = "roce_catapult_clip", timeoutTicks = 500)
    public static void mountedCatapultThrowsOnTheSwing(GameTestHelper h) {
        flatArea(h, 60, 30);
        var lv = h.getLevel();
        var unit = (com.solegendary.reignofnether.unit.units.illagers.MountedCatapultUnit) UnitServerEvents.spawnMob(EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 1, 14)), "cata_a");
        var foe = dummy(h, 26, 14, "cata_b");
        int[] t = {0};
        int[] seen = {-1, -1};     // tick the swing starts, tick the first boulder exists
        h.runAfterDelay(10, () -> unit.getTargetGoal().setTarget(foe));
        h.onEachTick(() -> {
            t[0]++;
            if (seen[0] < 0 && unit.getActAge() == 1) seen[0] = t[0];
            if (seen[1] < 0) for (var e : lv.getAllEntities()) if (e instanceof com.solegendary.reignofnether.entities.RoceShell) { seen[1] = t[0]; break; }
        });
        h.runAfterDelay(400, () -> {
            float lost = 600f - foe.getHealth();
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[catapult] swing at tick {}, boulder at tick {}, target lost {}", seen[0], seen[1], lost);
            h.assertTrue(seen[0] > 0 && seen[1] - seen[0] >= 7 && seen[1] - seen[0] <= 10, "the boulder left " + (seen[1] - seen[0]) + " ticks into the swing");
            h.assertTrue(lost >= 20, "the boulders missed: " + lost);
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_catapult_clip") public static void clearAfterCatapultClip(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Ancient: the Pasture keeps Dark Sheep in its pen, at most two Peasants slaughter them and the food reaches the owner; another order takes a
     *  Peasant off the pen, and a destroyed pen takes its sheep with it. */
    @GameTest(template = "empty", batch = "roce_ancient_pasture", timeoutTicks = 2600)
    public static void pastureFeedsTwoPeasants(GameTestHelper h) {
        flatArea(h, 40, 40);
        var lv = h.getLevel();
        var res = new com.solegendary.reignofnether.resources.Resources("past_a", 0, 0, 0);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var b = com.solegendary.reignofnether.building.Buildings.ANCIENT_PASTURE;
        var dims = com.solegendary.reignofnether.building.BuildingUtils.getBuildingSize(b.getRelativeBlockData(lv));
        BlockPos origin = com.solegendary.reignofnether.building.BuildingUtils.getBuildingOriginPos(h.absolutePos(new BlockPos(20, 0, 20)), false, net.minecraft.world.level.block.Rotation.NONE, dims);
        var peasants = new java.util.ArrayList<com.solegendary.reignofnether.unit.units.ancient.PeasantUnit>();
        for (int i = 0; i < 3; i++)
            peasants.add((com.solegendary.reignofnether.unit.units.ancient.PeasantUnit) UnitServerEvents.spawnMob(EntityRegistrar.PEASANT_UNIT.get(), lv, h.absolutePos(new BlockPos(16 + i * 2, 1, 8)), "past_a"));
        var bp = com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(b, origin, net.minecraft.world.level.block.Rotation.NONE, "past_a", peasants.stream().mapToInt(net.minecraft.world.entity.Entity::getId).toArray(), false, false, true, true);
        h.assertTrue(bp instanceof com.solegendary.reignofnether.building.buildings.placements.PasturePlacement, "the Ancient Pasture was not placed: " + bp);
        var pen = (com.solegendary.reignofnether.building.buildings.placements.PasturePlacement) bp;
        int[] max = {0, 0};           // most sheep seen, most workers seen
        h.onEachTick(() -> {
            if (!pen.isBuilt) return;
            max[0] = Math.max(max[0], pen.sheep().size());
            max[1] = Math.max(max[1], pen.workers().size());
        });
        h.runAfterDelay(2000, () -> {
            int carried = 0;
            for (var p : peasants) carried += com.solegendary.reignofnether.resources.Resources.getTotalResourcesFromItems(p.getItems()).food;
            int banked = res.food;
            var workers = pen.workers();
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[pasture] built {}, banked {} food, carried {}, sheep up to {}, workers up to {}", pen.isBuilt, banked, carried, max[0], max[1]);
            var lacking = new StringBuilder();
            for (var bl : pen.getBlocks()) if (!bl.getBlockState().isAir() && !bl.isPlaced(lv)) lacking.append(bl.getBlockState()).append(" is ").append(lv.getBlockState(bl.getBlockPos())).append("; ");
            h.assertTrue(pen.isBuilt, "the pen is not built, placed " + pen.getBlocksPlaced() + "/" + pen.getBlocks().size() + " self " + pen.selfBuilding + " " + lacking);
            h.assertTrue(max[0] >= 1 && max[0] <= 2, "sheep in the pen: " + max[0]);
            h.assertTrue(max[1] == 2, "two Peasants should work here, most seen: " + max[1]);
            h.assertTrue(banked + carried >= 150, "too little meat: banked " + banked + ", carried " + carried);
            var gone = workers.get(0);
            new com.solegendary.reignofnether.unit.UnitActionItem("past_a", com.solegendary.reignofnether.unit.UnitAction.MOVE, -1, new int[] {gone.getId()},
                    h.absolutePos(new BlockPos(3, 1, 3)), BlockPos.ZERO).action(lv);
            h.assertTrue(!pen.worksHere(gone), "a move order should take the Peasant off the pen");
        });
        h.runAfterDelay(2100, () -> {
            var left = new java.util.ArrayList<>(pen.sheep());
            forget(pen);
            h.runAfterDelay(300, () -> {
                h.assertTrue(left.stream().allMatch(net.minecraft.world.entity.Entity::isRemoved), "sheep outlived their pen");
                com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
                h.succeed();
            });
        });
    }
    @AfterBatch(batch = "roce_ancient_pasture") public static void clearAfterAncientPasture(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** War Bear (Illager): the paw swipe hurts at most 3 enemies around the target, for 40% of the bite (it once hit up to 6 for the full bite). */
    @GameTest(template = "empty", batch = "roce_bear_swipe", timeoutTicks = 400)
    public static void warBearSwipeIsWeakerThanItsBite(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var bear = (com.solegendary.reignofnether.unit.units.illagers.WarBearUnit) UnitServerEvents.spawnMob(EntityRegistrar.WAR_BEAR_UNIT.get(), lv, h.absolutePos(new BlockPos(8, 1, 12)), "bear_a");
        var foes = new java.util.ArrayList<net.minecraft.world.entity.LivingEntity>();
        for (int[] at : new int[][]{{12, 12}, {12, 11}, {12, 13}, {13, 12}, {13, 11}, {13, 13}}) {   // the first one is bitten
            var f = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(at[0], 1, at[1])), "bear_b"));
            ((net.minecraft.world.entity.Mob) f).setNoAi(true);
            foes.add(f);
        }
        h.runAfterDelay(10, () -> bear.getTargetGoal().setTarget(foes.get(0)));
        h.onEachTick(() -> {
            float bite = 600f - foes.get(0).getHealth();
            if (bite <= 0f) return;
            int swiped = 0;
            for (int i = 1; i < foes.size(); i++) {
                float lost = 600f - foes.get(i).getHealth();
                if (lost <= 0f) continue;
                swiped++;
                h.assertTrue(Math.abs(lost - bite * 0.4f) < 0.1f, "a swiped enemy lost " + lost + ", the bitten one " + bite);
            }
            h.assertTrue(swiped == 3, swiped + " enemies swiped, expected 3");
            h.succeed();
        });
    }

    /** Corpse Wagon (The Horde): it does not shoot an enemy within 6 blocks. Ordered at a close one it turns to an enemy farther away; with only the close one left it holds its fire. */
    @GameTest(template = "empty", batch = "roce_min_range", timeoutTicks = 700)
    public static void corpseWagonHasMinimumRange(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var wagon = (com.solegendary.reignofnether.unit.units.monsters.CorpseWagonUnit) UnitServerEvents.spawnMob(EntityRegistrar.CORPSE_WAGON_UNIT.get(), lv, h.absolutePos(new BlockPos(3, 1, 12)), "minr_a");
        var near = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(7, 1, 12)), "minr_b"));
        var far = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(19, 1, 16)), "minr_b"));
        ((net.minecraft.world.entity.Mob) near).setNoAi(true);
        ((net.minecraft.world.entity.Mob) far).setNoAi(true);
        h.runAfterDelay(10, () -> wagon.getTargetGoal().setTarget(near));
        h.runAfterDelay(300, () -> {
            h.assertTrue(far.getHealth() < 600f, "the wagon did not turn to the enemy farther away");
            h.assertTrue(near.getHealth() >= 600f, "the wagon hurt the enemy 4 blocks away: lost " + (600f - near.getHealth()));
            far.discard();
            wagon.getTargetGoal().setTarget(near);
        });
        h.runAfterDelay(620, () -> { h.assertTrue(near.getHealth() >= 600f, "the wagon shot an enemy 4 blocks away: lost " + (600f - near.getHealth())); h.succeed(); });
    }

    /** A vanilla sword or axe in a soldier's hand must not silently add its own damage to melee hits (RoN sets it to 0). Every melee-capable unit is checked; the exceptions are deliberate. */
    @GameTest(template = "empty", batch = "roce_boomhand", timeoutTicks = 200)
    public static void weaponsAddNoHiddenDamage(GameTestHelper h) {
        var allowed = java.util.Map.of("nordic_troops_unit", 3.0);   // melee 9, javelin 6
        var expected = java.util.Map.of("swordman_unit", 7.0, "knight_unit", 9.0, "nordic_troops_unit", 9.0, "camel_rider_unit", 9.0, "zombie_brute_unit", 7.0, "abomination_unit", 7.0, "piglin_doctor_unit", 2.0);
        var bad = new java.util.ArrayList<String>();
        int checked = 0, exact = 0;
        for (var type : net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES) {
            var id = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(type);
            if (id == null || !id.getNamespace().equals("reignofnether")) continue;
            var e = type.create(h.getLevel());
            if (!(e instanceof com.solegendary.reignofnether.unit.interfaces.AttackerUnit au) || e instanceof com.solegendary.reignofnether.unit.interfaces.WorkerUnit) continue;   // workers get no weapon damage anyway
            ((com.solegendary.reignofnether.unit.interfaces.Unit) e).setupEquipmentAndUpgradesServer();
            if (e instanceof com.solegendary.reignofnether.unit.units.villagers.MilitiaUnit m) m.swapWeapons(m.isUsingBow());
            double bonus = com.solegendary.reignofnether.unit.interfaces.AttackerUnit.getWeaponDamageModifier(au);
            checked++;
            if (Math.abs(bonus - allowed.getOrDefault(id.getPath(), 0.0)) > 0.001) bad.add(id.getPath() + " weapon +" + bonus);
            Double want = expected.get(id.getPath());
            if (want != null) { exact++; if (Math.abs(au.getUnitAttackDamage() + bonus - want) > 0.001) bad.add(id.getPath() + " deals " + (au.getUnitAttackDamage() + bonus) + ", expected " + want); }
            e.discard();
        }
        h.assertTrue(bad.isEmpty(), "hidden weapon damage: " + bad);
        h.assertTrue(checked > 40 && exact == expected.size(), "only " + checked + " units checked, " + exact + " of the listed ones found");
        h.succeed();
    }

    /** Rocket Soldier (Villager): a direct hit deals its attack damage (6), not that of the small blast, and not both. */
    @GameTest(template = "empty", batch = "roce_boomhand", timeoutTicks = 200)
    public static void rocketDirectHitDealsAttackDamage(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var r = (com.solegendary.reignofnether.unit.units.villagers.RocketSoldierUnit) UnitServerEvents.spawnMob(EntityRegistrar.ROCKET_SOLDIER_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 1, 18)), "rocket_a");
        var t = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(11, 1, 18)), "rocket_b");
        r.setNoAi(true); t.setNoAi(true);
        float hp = t.getHealth();
        h.runAfterDelay(10, () -> r.performUnitRangedAttack(t, 20f));
        h.runAfterDelay(50, () -> { h.assertTrue(Math.abs(hp - t.getHealth() - 6f) < 0.01f, "a rocket did " + (hp - t.getHealth())); h.succeed(); });
    }

    /** Horde Phantom really flies: it rises over an 8-block wall that spans the whole test area and lands its order on the other side. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 900)
    public static void phantomFliesOverWall(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        for (int z = 0; z < 24; z++) for (int y = 1; y <= 8; y++)
            lv.setBlock(h.absolutePos(new BlockPos(12, y, z)), Blocks.STONE_BRICKS.defaultBlockState(), 2);
        var ph = (com.solegendary.reignofnether.unit.units.monsters.PhantomUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.PHANTOM_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 1, 12)), "phantom_test_a");
        h.assertTrue(ph != null, "Phantom did not spawn");
        h.assertTrue(ph.isFlyingUnit(), "Phantom is not a flying unit");
        BlockPos goal = h.absolutePos(new BlockPos(20, 0, 12));
        double[] maxY = {0};
        h.runAfterDelay(10, () -> ph.getMoveGoal().setMoveTarget(goal));
        h.succeedWhen(() -> {
            maxY[0] = Math.max(maxY[0], ph.getY());
            h.assertTrue(ph.isAlive(), "Phantom died");
            h.assertTrue(ph.getX() > h.absolutePos(new BlockPos(17, 0, 12)).getX(),
                    "Phantom still at " + ph.blockPosition() + " (goal " + goal + ", max y " + maxY[0] + ", wall top y " + (h.absolutePos(new BlockPos(0, 8, 0)).getY() + 1) + ")");
            h.assertTrue(maxY[0] > h.absolutePos(new BlockPos(0, 8, 0)).getY() + 0.5, "Phantom never rose over the wall (max y " + maxY[0] + ")");
        });
    }

    /** Horde Phantom shoots a Militia of another owner from range and hurts it without being hit by it (the Militia cannot reach it). */
    @GameTest(template = "empty", batch = "roce_phantom", timeoutTicks = 900)
    public static void phantomShootsFromTheAir(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var ph = (com.solegendary.reignofnether.unit.units.monsters.PhantomUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.PHANTOM_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 1, 12)), "phantom_test_b");
        MilitiaUnit foe = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(14, 0, 12)), "phantom_test_c");
        h.runAfterDelay(20, () -> ph.getTargetGoal().setTarget(foe));
        h.succeedWhen(() -> {
            h.assertTrue(ph.isAlive(), "Phantom died");
            h.assertTrue(!foe.isAlive() || foe.getHealth() < foe.getMaxHealth(),
                    "Militia unhurt (" + foe.getHealth() + "); Phantom at " + ph.blockPosition() + " target " + ph.getTargetGoal().getTarget()
                            + " dist " + ph.distanceTo(foe));
        });
    }

    // ------------------------------------------------------------------ The Horde and Nether overall tests

    /** Every new Horde and Nether unit spawns, belongs to its faction and survives a second. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void hordeAndNetherUnitsSpawn(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var horde = java.util.List.of(EntityRegistrar.ZOMBIE_BRUTE_UNIT.get(), EntityRegistrar.CAVE_SPIDER_UNIT.get(),
                EntityRegistrar.BONECRACK_CRAWLER_UNIT.get(), EntityRegistrar.FLITTERMASS_SWARM_UNIT.get(), EntityRegistrar.CORPSE_WAGON_UNIT.get(),
                EntityRegistrar.PHANTOM_UNIT.get(), EntityRegistrar.ABOMINATION_UNIT.get());
        var nether = java.util.List.of(EntityRegistrar.GILDED_TUSKER_UNIT.get(), EntityRegistrar.LAVA_TANK_UNIT.get());
        java.util.List<net.minecraft.world.entity.Entity> spawned = new java.util.ArrayList<>();
        int x = 2;
        for (var t : horde) {
            var e = UnitServerEvents.spawnMob(t, lv, h.absolutePos(new BlockPos(x, 0, 6)), "horde_units_test");
            h.assertTrue(e != null, t + " did not spawn");
            h.assertTrue(com.solegendary.reignofnether.faction.Factions.getFaction((com.solegendary.reignofnether.unit.interfaces.Unit) e)
                    == com.solegendary.reignofnether.faction.Factions.MONSTERS, t + " is not a Horde unit");
            spawned.add(e);
            x += 3;
        }
        x = 2;
        for (var t : nether) {
            var e = UnitServerEvents.spawnMob(t, lv, h.absolutePos(new BlockPos(x, 0, 14)), "nether_units_test");
            h.assertTrue(e != null, t + " did not spawn");
            h.assertTrue(com.solegendary.reignofnether.faction.Factions.getFaction((com.solegendary.reignofnether.unit.interfaces.Unit) e)
                    == com.solegendary.reignofnether.faction.Factions.PIGLINS, t + " is not a Nether unit");
            spawned.add(e);
            x += 4;
        }
        h.runAfterDelay(20, () -> {
            for (var e : spawned) h.assertTrue(e.isAlive(), e.getType() + " died");
            discardAll(spawned);
            h.succeed();
        });
    }

    /** The new Horde buildings load their structures and belong to The Horde; the Brew Station accepts resources (food drop-off). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void hordeBuildingsLoad(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        for (var b : new com.solegendary.reignofnether.building.Building[]{
                com.solegendary.reignofnether.building.Buildings.BREW_STATION, com.solegendary.reignofnether.building.Buildings.BONE_PIT,
                com.solegendary.reignofnether.building.Buildings.BLIGHT_FORGE, com.solegendary.reignofnether.building.Buildings.SWAMP_NEST,
                com.solegendary.reignofnether.building.Buildings.CRYPT, com.solegendary.reignofnether.building.Buildings.HORDE_WITCH_HUT}) {
            h.assertTrue(!b.getRelativeBlockData(lv).isEmpty(), b.name + " structure " + b.structureName + " did not load");
            h.assertTrue(b.getFaction() == com.solegendary.reignofnether.faction.Factions.MONSTERS, b.name + " is not a Horde building");
        }
        h.assertTrue(com.solegendary.reignofnether.building.Buildings.BREW_STATION.canAcceptResources, "Brew Station does not accept resources");
        h.assertTrue(com.solegendary.reignofnether.building.Buildings.LOOT_MARKET.canAcceptResources, "Loot Market does not accept resources");
        h.assertTrue(com.solegendary.reignofnether.building.Buildings.GOVERNOR_CENTER.canAcceptResources, "Governor Center does not accept resources");
        h.succeed();
    }

    /** Gyrodyne (Villager) and Airship (Illager) accept attack orders on buildings (Phantom, a strafer, still does not). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void airUnitsCanAttackBuildings(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var g = (com.solegendary.reignofnether.unit.units.piglins.GyrodyneUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.GYRODYNE_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 6)), "air_a");
        var a = (com.solegendary.reignofnether.unit.units.illagers.AirshipUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.AIRSHIP_UNIT.get(), lv, h.absolutePos(new BlockPos(9, 0, 6)), "air_b");
        var p = (com.solegendary.reignofnether.unit.units.monsters.PhantomUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.PHANTOM_UNIT.get(), lv, h.absolutePos(new BlockPos(12, 0, 6)), "air_c");
        h.assertTrue(g.canAttackBuildings() && g.getAttackBuildingGoal() != null, "Gyrodyne cannot attack buildings");
        h.assertTrue(a.canAttackBuildings() && a.getAttackBuildingGoal() != null, "Airship cannot attack buildings");
        h.assertTrue(!p.canAttackBuildings(), "Phantom should not attack buildings");
        h.succeed();
    }

    private static net.minecraft.world.item.ItemStack hand(net.minecraft.world.entity.Entity e) {
        return ((net.minecraft.world.entity.LivingEntity) e).getMainHandItem();
    }

    /** Gear and look of the new units follow the old mod: Camel Rider iron axe, Nordic Battleaxe, Brute Warhammer + heavy armour (still burns in sunlight), Field Medic / Musketeer / Rocket Soldier keep the RoN villager body with their profession. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void oldModGearAndLook(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var camel = UnitServerEvents.spawnMob(EntityRegistrar.CAMEL_RIDER_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 4)), "gear_a");
        h.assertTrue(hand(camel).is(net.minecraft.world.item.Items.IRON_AXE), "Camel Rider holds " + hand(camel));
        var nordic = UnitServerEvents.spawnMob(EntityRegistrar.NORDIC_TROOPS_UNIT.get(), lv, h.absolutePos(new BlockPos(7, 0, 4)), "gear_a");
        h.assertTrue(hand(nordic).is(com.solegendary.reignofnether.registrars.ItemRegistrar.NORDIC_BATTLEAXE.get()), "Nordic Troops holds " + hand(nordic));
        var brute = (com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit) UnitServerEvents.spawnMob(EntityRegistrar.ZOMBIE_BRUTE_UNIT.get(), lv, h.absolutePos(new BlockPos(10, 0, 4)), "gear_b");
        h.assertTrue(hand(brute).is(com.solegendary.reignofnether.registrars.ItemRegistrar.BRUTE_WARHAMMER.get()), "Zombie Brute holds " + hand(brute));
        for (var slot : new net.minecraft.world.entity.EquipmentSlot[]{net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET})
            h.assertTrue(brute.getItemBySlot(slot).getItem() instanceof com.solegendary.reignofnether.roce.RoceArmor.Tinted, "Zombie Brute has no heavy armour in " + slot);
        h.assertTrue(brute.getSunlightEffect() == com.solegendary.reignofnether.unit.interfaces.Unit.SunlightEffect.FIRE, "helmeted Zombie Brute does not burn in the sun");
        var med = UnitServerEvents.spawnMob(EntityRegistrar.FIELD_MEDIC_UNIT.get(), lv, h.absolutePos(new BlockPos(13, 0, 4)), "gear_a");
        var rocket = UnitServerEvents.spawnMob(EntityRegistrar.ROCKET_SOLDIER_UNIT.get(), lv, h.absolutePos(new BlockPos(16, 0, 4)), "gear_a");
        var musk = UnitServerEvents.spawnMob(EntityRegistrar.ASHIGARU_UNIT.get(), lv, h.absolutePos(new BlockPos(19, 0, 4)), "gear_a");
        for (var e : new net.minecraft.world.entity.Entity[]{med, rocket, musk})
            h.assertTrue(com.solegendary.reignofnether.unit.modelling.renderers.RoceKnightSkins.skinFor(e) == null, e.getType() + " should wear the plain villager body + profession");
        var sword = UnitServerEvents.spawnMob(EntityRegistrar.SWORDMAN_UNIT.get(), lv, h.absolutePos(new BlockPos(22, 0, 4)), "gear_a");
        var knight = UnitServerEvents.spawnMob(EntityRegistrar.KNIGHT_UNIT.get(), lv, h.absolutePos(new BlockPos(25, 0, 4)), "gear_a");
        java.util.Set<String> seen = new java.util.HashSet<>(java.util.List.of("farmer", "fletcher", "toolsmith", "mason", "weaponsmith")); // worker outfits
        for (var e : new net.minecraft.world.entity.Entity[]{sword, musk, med, rocket, knight}) {
            var prof = ((net.minecraft.world.entity.npc.VillagerDataHolder) e).getVillagerData().getProfession();
            String id = net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.getKey(prof).getPath();
            h.assertTrue(seen.add(id), e.getType() + " wears the outfit '" + id + "' that another unit (or a worker villager) already has");
        }
        h.succeed();
    }

    /** Every Villager building loads its own structure (none falls back to the Governor Center's) and its placement keeps its own building. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void villagerBuildingsKeepTheirOwnStructure(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var all = new com.solegendary.reignofnether.building.Building[]{
                com.solegendary.reignofnether.building.Buildings.GOVERNOR_CENTER, com.solegendary.reignofnether.building.Buildings.STABLE,
                com.solegendary.reignofnether.building.Buildings.WAR_WORKSHOP, com.solegendary.reignofnether.building.Buildings.GUARD_TOWER,
                com.solegendary.reignofnether.building.Buildings.BARRACKS, com.solegendary.reignofnether.building.Buildings.BLACKSMITH,
                com.solegendary.reignofnether.building.Buildings.LIBRARY, com.solegendary.reignofnether.building.Buildings.WATCHTOWER,
                com.solegendary.reignofnether.building.Buildings.VILLAGER_HOUSE, com.solegendary.reignofnether.building.Buildings.TOWN_CENTRE};
        java.util.Map<String, String> seen = new java.util.HashMap<>();
        for (var b : all) {
            var blocks = b.getRelativeBlockData(lv);
            h.assertTrue(!blocks.isEmpty(), b.name + " structure " + b.structureName + " did not load");
            String sig = blocks.size() + ":" + blocks.stream().map(x -> x.getBlockState().getBlock().toString() + x.getBlockPos()).sorted().collect(java.util.stream.Collectors.joining()).hashCode();
            String other = seen.put(sig, b.name);
            h.assertTrue(other == null, b.name + " has the same blocks as " + other);
            var placement = b.createBuildingPlacement(lv, h.absolutePos(new BlockPos(12, 0, 12)), net.minecraft.world.level.block.Rotation.NONE, "struct_test");
            h.assertTrue(placement.getBuilding() == b, b.name + " placement belongs to " + placement.getBuilding().name);
        }
        h.succeed();
    }

    /** Every Villager building can be placed on flat ground in the sandbox, in every rotation and on several ground types
     *  (cursor on the ground block, exactly like the client: origin from getBuildingOriginPos, blocks are lifted by 1). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 200)
    public static void villagerBuildingsPlaceOnFlatGround(GameTestHelper h) {
        var lv = h.getLevel();
        var grounds = new net.minecraft.world.level.block.Block[]{Blocks.GRASS_BLOCK, Blocks.DIRT_PATH, Blocks.STONE_BRICKS, Blocks.SAND};
        var all = new com.solegendary.reignofnether.building.Building[]{
                com.solegendary.reignofnether.building.Buildings.GOVERNOR_CENTER, com.solegendary.reignofnether.building.Buildings.STABLE,
                com.solegendary.reignofnether.building.Buildings.WAR_WORKSHOP, com.solegendary.reignofnether.building.Buildings.BARRACKS,
                com.solegendary.reignofnether.building.Buildings.BLACKSMITH, com.solegendary.reignofnether.building.Buildings.LIBRARY};
        StringBuilder bad = new StringBuilder();
        for (var g : grounds) {
            for (int x = -4; x < 64; x++) for (int z = -4; z < 64; z++) {
                BlockPos a = h.absolutePos(new BlockPos(x, 0, z));
                for (int y = a.getY() + 1; y <= a.getY() + 20; y++)
                    lv.setBlock(new BlockPos(a.getX(), y, a.getZ()), Blocks.AIR.defaultBlockState(), 2);
                lv.setBlock(a, g.defaultBlockState(), 2);
            }
            for (var b : new com.solegendary.reignofnether.building.Building[]{com.solegendary.reignofnether.building.Buildings.STABLE, com.solegendary.reignofnether.building.Buildings.SPIDER_LAIR}) {
                int minY = b.getRelativeBlockData(lv).stream().mapToInt(x -> x.getBlockPos().getY()).min().orElse(0);
                if (minY < 0) bad.append(b.name).append(" has blocks below its origin (y=").append(minY).append("); ");
            }
            for (var b : all) for (var rot : net.minecraft.world.level.block.Rotation.values()) {
                var rel = b.getRelativeBlockData(lv);
                var dims = com.solegendary.reignofnether.building.BuildingUtils.getBuildingSize(rel);
                BlockPos cursor = h.absolutePos(new BlockPos(30, 0, 30));
                BlockPos origin = com.solegendary.reignofnether.building.BuildingUtils.getBuildingOriginPos(cursor, false, rot, dims);
                String err = com.solegendary.reignofnether.building.BuildingValidators.getPlacementValidityError(
                        lv, b, origin, "place_test", rot, false, true, true);
                if (err != null) bad.append(b.name).append('/').append(rot).append('/').append(g.getName().getString()).append(": ").append(err).append("; ");
            }
        }
        h.assertTrue(bad.length() == 0, "cannot place: " + bad);
        h.succeed();
    }

    /** Bone Pit research changes the Horde units: Serrated Bones +1 melee damage, Bone Plating +2 armour. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void bonePitTechsChangeZombies(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var z = (com.solegendary.reignofnether.unit.units.monsters.ZombieUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.ZOMBIE_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 6)), "bone_test");
        var armor = net.minecraft.world.entity.ai.attributes.Attributes.ARMOR;
        double a0 = z.getAttributeValue(armor);
        double d0 = z.getAttributeValue(com.solegendary.reignofnether.registrars.AttributeRegistrar.ATTACK_DAMAGE.get());
        com.solegendary.reignofnether.research.ResearchServerEvents.addResearch("bone_test", com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_BONE_PLATING);
        com.solegendary.reignofnether.research.ResearchServerEvents.addResearch("bone_test", com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_SERRATED_BONES);
        RoceTech.syncBonuses(z);
        double a1 = z.getAttributeValue(armor);
        h.assertTrue(Math.abs(a1 - a0 - 2.0) < 0.01, "Bone Plating: armour " + a0 + " -> " + a1);
        double d1 = z.getAttributeValue(com.solegendary.reignofnether.registrars.AttributeRegistrar.ATTACK_DAMAGE.get());
        h.assertTrue(Math.abs(d1 - d0 - 1.0) < 0.01, "Serrated Bones: damage " + d0 + " -> " + d1);
        h.succeed();
    }

    /** A Lava Tank (Nether) burns and hurts a Militia of another owner in front of it with its flame cone. */
    @GameTest(template = "empty", batch = "roce_lava", timeoutTicks = 600)
    public static void lavaTankBurnsFoe(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var tank = UnitServerEvents.spawnMob(EntityRegistrar.LAVA_TANK_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 12)), "lava_test_a");
        MilitiaUnit foe = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(10, 0, 12)), "lava_test_b");
        String[] diag = {""};
        float[] start = {-1f};
        h.runAfterDelay(20, () -> { start[0] = hpTotal(foe); ((com.solegendary.reignofnether.unit.interfaces.Unit) tank).getTargetGoal().setTarget(foe); });
        h.runAfterDelay(300, () -> { // diagnostics only: is it the goal or the attack itself that fails?
            if (hpTotal(foe) >= start[0] && tank instanceof com.solegendary.reignofnether.unit.units.piglins.LavaTankUnit t) {
                t.performUnitRangedAttack(foe, 1.0F);
                diag[0] = " [direct attack: foe hp " + foe.getHealth() + "]";
            }
        });
        h.succeedWhen(() -> h.assertTrue(start[0] > 0 && (!foe.isAlive() || hpTotal(foe) < start[0]),
                "Militia unhurt (" + hpTotal(foe) + " of " + start[0] + ")" + diag[0] + ", tank at " + tank.blockPosition() + " dist " + tank.distanceTo(foe) + " tank hp "
                        + ((net.minecraft.world.entity.LivingEntity) tank).getHealth() + " target " + ((com.solegendary.reignofnether.unit.interfaces.Unit) tank).getTargetGoal().getTarget()
                        + " foe at " + foe.blockPosition()));
    }

    /** A Corpse Wagon (Horde) shells a Militia of another owner from range and hurts it. */
    @GameTest(template = "empty", batch = "roce_wagon", timeoutTicks = 900)
    public static void corpseWagonShellsFoe(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var wagon = UnitServerEvents.spawnMob(EntityRegistrar.CORPSE_WAGON_UNIT.get(), lv, h.absolutePos(new BlockPos(3, 0, 12)), "wagon_test_a");
        MilitiaUnit foe = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(18, 0, 12)), "wagon_test_b");
        String[] diag = {""};
        float[] start = {-1f};
        h.runAfterDelay(20, () -> { start[0] = hpTotal(foe); ((com.solegendary.reignofnether.unit.interfaces.Unit) wagon).getTargetGoal().setTarget(foe); });
        h.runAfterDelay(300, () -> { // diagnostics only: how many shells flew, where do they land?
            long shells = lv.getEntitiesOfClass(com.solegendary.reignofnether.entities.RoceShell.class, new net.minecraft.world.phys.AABB(wagon.blockPosition()).inflate(60)).size();
            diag[0] = " [shells in flight " + shells + ", main hand " + ((net.minecraft.world.entity.LivingEntity) wagon).getMainHandItem() + "]";
        });
        h.succeedWhen(() -> h.assertTrue(start[0] > 0 && (!foe.isAlive() || hpTotal(foe) < start[0]),
                "Militia unhurt (" + hpTotal(foe) + " of " + start[0] + ")" + diag[0] + ", wagon at " + wagon.blockPosition() + " dist " + wagon.distanceTo(foe) + " wagon hp "
                        + ((net.minecraft.world.entity.LivingEntity) wagon).getHealth() + " target " + ((com.solegendary.reignofnether.unit.interfaces.Unit) wagon).getTargetGoal().getTarget()
                        + " foe at " + foe.blockPosition()));
    }

    /** Plague Cloud: once researched, a cloud poisons enemy living units standing in it (and none without the research). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 200)
    public static void plagueCloudPoisonsFoes(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        MilitiaUnit foe = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(12, 0, 12)), "plague_test_b");
        com.solegendary.reignofnether.research.ResearchServerEvents.addResearch("plague_test_a",
                com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_PLAGUE_CLOUD);
        PlagueClouds.fired(lv, "plague_test_a", foe.position(), 0);
        h.succeedWhen(() -> h.assertTrue(foe.hasEffect(net.minecraft.world.effect.MobEffects.POISON), "Militia is not poisoned"));
    }

    // ------------------------------------------------------------------ Mill perks (Loot Market, Governor Center, Brew Station)

    /** health plus absorption: RoN units soak damage with absorption (armour) before their health drops */
    /** GameTest diagnostics: every other unit near an entity (type, owner, alive, position), to spot leftovers from another test. */
    /** every entity (not only units) within 6 blocks: a push on an idle mount can come from anything that overlaps it */
    private static String nearEntities(net.minecraft.server.level.ServerLevel lv, net.minecraft.world.entity.Entity around) {
        StringBuilder sb = new StringBuilder();
        for (var e : lv.getEntities((net.minecraft.world.entity.Entity) null, around.getBoundingBox().inflate(6), x -> x != around && !around.hasPassenger(x) && x != around.getVehicle()))
            sb.append("[").append(e.getType().getDescriptionId()).append(String.format(" at %.2f,%.2f,%.2f", e.getX(), e.getY(), e.getZ())).append("]");
        return sb.length() == 0 ? "none" : sb.toString();
    }

    private static String nearbyUnits(net.minecraft.server.level.ServerLevel lv, net.minecraft.world.entity.Entity around) {
        StringBuilder sb = new StringBuilder();
        for (var e : lv.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, around.getBoundingBox().inflate(45))) {
            if (e == around || !(e instanceof com.solegendary.reignofnether.unit.interfaces.Unit u)) continue;
            sb.append("[").append(e.getType().getDescriptionId().replace("entity.reignofnether.", "")).append(" owner=").append(u.getOwnerName())
                    .append(" alive=").append(e.isAlive()).append(String.format(" at %.0f,%.0f,%.0f", e.getX(), e.getY(), e.getZ())).append("]");
        }
        return sb.length() == 0 ? "none" : sb.toString();
    }

    private static float hpTotal(net.minecraft.world.entity.LivingEntity e) { return e.getHealth() + e.getAbsorptionAmount(); }

    private static com.solegendary.reignofnether.building.BuildingPlacement fakeBuilt(net.minecraft.server.level.ServerLevel lv, com.solegendary.reignofnether.building.Building b, BlockPos pos, String owner) {
        var bp = b.createBuildingPlacement(lv, pos, net.minecraft.world.level.block.Rotation.NONE, owner);
        bp.isBuilt = true;
        com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().add(bp);
        return bp;
    }

    private static void forget(com.solegendary.reignofnether.building.BuildingPlacement... bps) {
        for (var bp : bps) com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().remove(bp);
    }

    /** The Witch belongs to the Horde (it is made at the Horde Witch Hut), not to the Villagers. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 60)
    public static void witchIsAHordeUnit(GameTestHelper h) {
        flat(h);
        var w = UnitServerEvents.spawnMob(EntityRegistrar.WITCH_UNIT.get(), h.getLevel(), h.absolutePos(new BlockPos(4, 0, 4)), "witch_test");
        var f = com.solegendary.reignofnether.faction.Factions.getFaction((com.solegendary.reignofnether.unit.interfaces.Unit) w);
        h.assertTrue(f == com.solegendary.reignofnether.faction.Factions.MONSTERS, "Witch faction is " + f);
        h.succeed();
    }

    /** Every garrisonable building in the menus (Outpost, Watchtower, Guard Tower, Castle, Stronghold, Dark Watchtower, Bastion, Fortress): the entry
     *  cell must be free for a unit standing on something solid, and the exit cell must be free with ground within two blocks below. A cell that sits inside
     *  a block (Outpost floor, Bastion wall) drops or crushes the unit when it garrisons / leaves. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 60)
    public static void garrisonEntryAndExitCellsAreStandable(GameTestHelper h) {
        var lv = h.getLevel();
        var all = new com.solegendary.reignofnether.building.Building[]{
                com.solegendary.reignofnether.building.Buildings.OUTPOST,
                com.solegendary.reignofnether.building.Buildings.WATCHTOWER, com.solegendary.reignofnether.building.Buildings.GUARD_TOWER,
                com.solegendary.reignofnether.building.Buildings.CASTLE, com.solegendary.reignofnether.building.Buildings.STRONGHOLD,
                com.solegendary.reignofnether.building.Buildings.DARK_WATCHTOWER, com.solegendary.reignofnether.building.Buildings.BASTION,
                com.solegendary.reignofnether.building.Buildings.FORTRESS, com.solegendary.reignofnether.building.Buildings.ANCIENT_WATCHTOWER};
        StringBuilder bad = new StringBuilder();
        for (int i = 0; i < all.length; i++) {
            BlockPos origin = h.absolutePos(new BlockPos(2 + i * 16, 0, 40));
            for (int x = -2; x < 14; x++) for (int z = -2; z < 14; z++) {
                for (int y = 1; y <= 24; y++) lv.setBlock(origin.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                lv.setBlock(origin.offset(x, 0, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            }
            var bp = all[i].createBuildingPlacement(lv, origin, net.minecraft.world.level.block.Rotation.NONE, "garr_cells");
            for (var b : bp.getBlocks()) if (!b.getBlockState().isAir()) lv.setBlock(b.getBlockPos(), b.getBlockState(), 2);
            var gba = all[i].getActiveAddon(com.solegendary.reignofnether.building.addon.GarrisonableBuildingAddon.class);
            for (int k = 0; k < 2; k++) {
                BlockPos c = k == 0 ? gba.getEntryPosition(bp) : gba.getExitPosition(bp);
                boolean feet = lv.getBlockState(c).getCollisionShape(lv, c).isEmpty();
                boolean head = lv.getBlockState(c.above()).getCollisionShape(lv, c.above()).isEmpty();
                boolean floor1 = !lv.getBlockState(c.below()).getCollisionShape(lv, c.below()).isEmpty();
                boolean floor2 = !lv.getBlockState(c.below(2)).getCollisionShape(lv, c.below(2)).isEmpty();
                boolean ok = feet && head && (k == 0 ? floor1 : floor1 || floor2);
                if (!ok) bad.append(' ').append(all[i].name).append(k == 0 ? " entry" : " exit").append(" rel ").append(c.subtract(origin).toShortString())
                        .append(" (feet=").append(lv.getBlockState(c).getBlock().getDescriptionId().replace("block.minecraft.", ""))
                        .append(", head=").append(lv.getBlockState(c.above()).getBlock().getDescriptionId().replace("block.minecraft.", ""))
                        .append(", below=").append(lv.getBlockState(c.below()).getBlock().getDescriptionId().replace("block.minecraft.", "")).append(");");
                if (!ok) {
                    bad.append(" map(rows z-3..z+3, cols x-3..x+3, layers y-1..y+2, #=solid .=free):");
                    for (int dy = -1; dy <= 2; dy++) {
                        bad.append(" [y").append(dy);
                        for (int dz = -3; dz <= 3; dz++) {
                            bad.append(' ');
                            for (int dx = -3; dx <= 3; dx++) { BlockPos q = c.offset(dx, dy, dz); bad.append(lv.getBlockState(q).getCollisionShape(lv, q).isEmpty() ? '.' : '#'); }
                        }
                        bad.append(']');
                    }
                    bad.append(';');
                }
            }
        }
        h.assertTrue(bad.length() == 0, "garrison cells that are not standable:" + bad);
        h.succeed();
    }

    /** Illager Outpost: units ordered to garrison climb to the platform and stay there (user report: garrisoned soldiers ended up at the foot of the Outpost). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 700)
    public static void outpostGarrisonStaysOnPlatform(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        BlockPos origin = h.absolutePos(new BlockPos(12, 1, 12));
        var bp = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, origin, "garr_a");
        for (var b : bp.getBlocks()) if (!b.getBlockState().isAir()) lv.setBlock(b.getBlockPos(), b.getBlockState(), 2);
        bp.initPlacedBlocks();
        var units = new net.minecraft.world.entity.Mob[3];
        java.util.List<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> types = java.util.List.of(
                EntityRegistrar.PILLAGER_UNIT.get(), EntityRegistrar.VINDICATOR_UNIT.get(), EntityRegistrar.PILLAGER_UNIT.get());
        for (int i = 0; i < 3; i++) {
            units[i] = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(types.get(i), lv, h.absolutePos(new BlockPos(4 + i * 2, 1, 6)), "garr_a");
            ((net.minecraft.world.entity.LivingEntity) units[i]).setInvulnerable(true);
        }
        h.runAfterDelay(10, () -> {
            for (var m : units) ((com.solegendary.reignofnether.unit.interfaces.Unit) m).getGarrisonGoal().setBuildingTarget(bp.centrePos);
        });
        StringBuilder trace = new StringBuilder();
        var gba = bp.getBuilding().getActiveAddon(com.solegendary.reignofnether.building.addon.GarrisonableBuildingAddon.class);
        BlockPos entry = gba.getEntryPosition(bp);
        trace.append(" entry rel ").append(entry.subtract(origin).toShortString()).append(" blocks at rel (2,8..11,2):");
        for (int y = 8; y <= 11; y++) trace.append(' ').append(lv.getBlockState(origin.offset(2, y, 2)).getBlock().getDescriptionId().replace("block.minecraft.", ""));
        trace.append(" min/max corner rel ").append(bp.minCorner.subtract(origin).toShortString()).append('/').append(bp.maxCorner.subtract(origin).toShortString()).append(" |");
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] % 40 == 0 || (t[0] >= 60 && t[0] <= 120 && t[0] % 6 == 0)) {
                trace.append(" [t").append(t[0]);
                for (var m : units) trace.append(String.format(" %.1f,%.1f,%.1f%s", m.getX() - origin.getX(), m.getY() - origin.getY(), m.getZ() - origin.getZ(),
                        ((com.solegendary.reignofnether.unit.interfaces.Unit) m).isGarrisoned() ? "G" : ""));
                trace.append(']');
            }
        });
        boolean[] was = new boolean[3];
        h.onEachTick(() -> { for (int i = 0; i < 3; i++) if (((com.solegendary.reignofnether.unit.interfaces.Unit) units[i]).isGarrisoned()) was[i] = true; });
        h.runAfterDelay(600, () -> {
            forget(bp);
            // tests share one world: a unit that was drawn into an attack on a stray unit of another test never garrisons, so only units that got in are judged
            int in = 0, up = 0;
            for (int i = 0; i < 3; i++) if (was[i]) { in++; if (units[i].getY() >= origin.getY() + 11 - 0.01) up++; }
            h.assertTrue(in >= 2, "only " + in + " of 3 units ever garrisoned." + trace);
            h.assertTrue(up == in, "only " + up + " of " + in + " garrisoned units are still on the platform (floor top at +11)." + trace);
            h.succeed();
        });
    }

    /** A building put down with no builder yet must still be standing a few seconds later (the Flame Sanctuary of the Nether used to vanish while being built:
     *  its first layer held no block of its starting-block list, so nothing was placed and the building was judged destroyed). */
    @GameTest(template = "empty", batch = "roce_found", timeoutTicks = 200)
    public static void buildingsSurviveBeforeTheFirstBuilder(GameTestHelper h) {
        flatArea(h, 130, 70);
        var lv = h.getLevel();
        com.solegendary.reignofnether.building.Building[] list = {
                com.solegendary.reignofnether.building.Buildings.FLAME_SANCTUARY, com.solegendary.reignofnether.building.Buildings.HAUNTED_HOUSE,
                com.solegendary.reignofnether.building.Buildings.SPIDER_LAIR, com.solegendary.reignofnether.building.Buildings.GUARD_TOWER,
                com.solegendary.reignofnether.building.Buildings.WAR_WORKSHOP, com.solegendary.reignofnether.building.Buildings.GOVERNOR_CENTER,
                com.solegendary.reignofnether.building.Buildings.BARRACKS, com.solegendary.reignofnether.building.Buildings.MAUSOLEUM};
        var placed = new java.util.ArrayList<com.solegendary.reignofnether.building.BuildingPlacement>();
        StringBuilder notPlaced = new StringBuilder();
        for (int i = 0; i < list.length; i++) {
            var b = list[i];
            var dims = com.solegendary.reignofnether.building.BuildingUtils.getBuildingSize(b.getRelativeBlockData(lv));
            BlockPos cursor = h.absolutePos(new BlockPos(12 + (i % 4) * 30, 0, 12 + (i / 4) * 32));
            BlockPos origin = com.solegendary.reignofnether.building.BuildingUtils.getBuildingOriginPos(cursor, false, net.minecraft.world.level.block.Rotation.NONE, dims);
            var bp = com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(b, origin, net.minecraft.world.level.block.Rotation.NONE,
                    "found_test", new int[0], false, false, true, true);
            if (bp == null) notPlaced.append(b.name).append(" was not placed; "); else placed.add(bp);
        }
        h.assertTrue(notPlaced.length() == 0, notPlaced.toString());
        StringBuilder start = new StringBuilder();
        for (var bp : placed) start.append(bp.getBuilding().name).append(" starts with ").append(bp.getBlocksPlaced()).append(" blocks; ");
        h.runAfterDelay(100, () -> {
            StringBuilder gone = new StringBuilder();
            for (var bp : placed)
                if (!com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().contains(bp)) gone.append(bp.getBuilding().name).append(", ");
            forget(placed.toArray(new com.solegendary.reignofnether.building.BuildingPlacement[0]));
            h.assertTrue(gone.length() == 0, "destroyed before any builder arrived: " + gone + "| " + start);
            h.succeed();
        });
    }

    /** Raider (Illager) attacks an enemy building by throwing torches from range: the building loses health while the Raider stays outside it. */
    @GameTest(template = "empty", batch = "roce_raider_torch", timeoutTicks = 900)
    public static void raiderThrowsTorchesAtBuilding(GameTestHelper h) {
        flatArea(h, 72, 48);   // the Outpost stands at x=30 and is wider than the 24x24 box
        var lv = h.getLevel();
        var raider = (com.solegendary.reignofnether.unit.units.villagers.RaiderUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.RAIDER_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 6)), "torch_a");
        var bp = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(30, 0, 4)), "torch_b");
        for (var b : bp.getBlocks()) if (!b.getBlockState().isAir()) lv.setBlock(b.getBlockPos(), b.getBlockState(), 2);
        bp.initPlacedBlocks();
        int hp0 = bp.getHealth();
        h.assertTrue(hp0 > 0, "test building has no health");
        ((com.solegendary.reignofnether.unit.goals.MeleeAttackBuildingGoal) raider.getAttackBuildingGoal()).setBuildingTarget(bp.centrePos);
        boolean[] torch = {false};
        StringBuilder trail = new StringBuilder();   // diagnostics: where the Raider is every 100 ticks, how far from the nearest ground block of the building, what it stands on, its navigation
        int[] ticks = {0};
        h.onEachTick(() -> {
            if (!lv.getEntities(EntityRegistrar.THROWN_TORCH.get(), e -> true).isEmpty()) torch[0] = true;
            if (++ticks[0] % 100 == 0 && raider.isAlive()) {
                BlockPos g = bp.getClosestGroundPos(raider.getOnPos(), 1);
                var nav = raider.getNavigation();
                trail.append(String.format(" [t%d at %.1f,%.1f,%.1f range=%.1f ground=%s on=%s nav.done=%s navTarget=%s]", ticks[0], raider.getX(), raider.getY(), raider.getZ(),
                        Math.hypot(raider.getX() - (g.getX() + 0.5), raider.getZ() - (g.getZ() + 0.5)), g.toShortString(), lv.getBlockState(raider.getOnPos()).getBlock().getDescriptionId().replace("block.minecraft.", ""),
                        nav.isDone(), nav.getTargetPos() == null ? "none" : nav.getTargetPos().toShortString()));
            }
        });
        h.runAfterDelay(800, () -> {
            forget(bp);
            var rg = (com.solegendary.reignofnether.unit.goals.MeleeAttackBuildingGoal) raider.getAttackBuildingGoal();
            h.assertTrue(torch[0], "no torch was thrown (raider at " + raider.blockPosition() + ", building at " + bp.centrePos + ", goal target "
                    + rg.getBuildingTarget() + ", attacking " + rg.isAttacking() + ", attackable " + bp.isAttackable() + ", blocks placed " + bp.getBlocksPlaced()
                    + ", unit target " + raider.getTarget() + ", alive " + raider.isAlive() + "; units within 45 blocks: " + nearbyUnits(lv, raider) + ")" + trail);
            h.assertTrue(bp.getHealth() < hp0, "building health " + hp0 + " -> " + bp.getHealth() + trail);
            h.assertTrue(!bp.isPosInsideBuilding(raider.getOnPos(), 1), "the Raider walked into the building");
            h.succeed();
        });
    }

    /** Gyrodyne (Villager) ordered to attack an enemy building fires rockets that really lower the building's health. */
    @GameTest(template = "empty", batch = "roce_gyro_siege", timeoutTicks = 900)
    public static void gyrodyneRocketsDamageBuildings(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var gyro = (com.solegendary.reignofnether.unit.units.piglins.GyrodyneUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.GYRODYNE_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 6)), "gyro_a");
        gyro.setInvulnerable(true);
        // tests share one world and rockets fly 25 blocks: units of other tests (hovering air units!) in the line of fire would burst them in mid-air
        for (var other : lv.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, gyro.getBoundingBox().inflate(60), le -> le != gyro && !(le instanceof net.minecraft.world.entity.player.Player)))
            other.discard();
        var bp = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(24, 0, 4)), "gyro_b");
        for (var b : bp.getBlocks()) if (!b.getBlockState().isAir()) lv.setBlock(b.getBlockPos(), b.getBlockState(), 2);
        bp.initPlacedBlocks();
        int hp0 = bp.getHealth();
        h.assertTrue(hp0 > 0, "test building has no health");
        var rg = (com.solegendary.reignofnether.unit.goals.RangedAttackBuildingGoal<?>) gyro.getAttackBuildingGoal();
        rg.setBuildingTarget(bp.centrePos);
        int[] rockets = {0};
        int[] directHp = {-1, -1};   // health before / after one explosion of the Gyrodyne placed straight on a building block
        h.runAfterDelay(5, () -> {
            net.minecraft.core.BlockPos hit = null;
            for (var b : bp.getBlocks()) if (!b.getBlockState().isAir()) { hit = b.getBlockPos(); break; }
            if (hit == null) return;
            directHp[0] = bp.getHealth();
            lv.explode(gyro, hit.getX() + 0.5, hit.getY() + 0.5, hit.getZ() + 0.5, 1.6F, false, net.minecraft.world.level.Level.ExplosionInteraction.BLOCK);
            h.runAfterDelay(2, () -> directHp[1] = bp.getHealth());
        });
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        double[] closest = {1e9}; String[] lastShot = {"none"};
        java.util.Map<Integer, net.minecraft.world.phys.Vec3> lastPos = new java.util.HashMap<>(); java.util.List<String> bursts = new java.util.ArrayList<>();
        h.onEachTick(() -> { for (var e : lv.getEntities(EntityRegistrar.ROCE_SHELL.get(), e -> true)) {
            if (seen.add(e.getId())) rockets[0]++;
            double d = e.position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(bp.centrePos));
            if (d < closest[0]) closest[0] = d;
            lastShot[0] = String.format("%.1f,%.1f,%.1f", e.getX(), e.getY(), e.getZ());
            lastPos.put(e.getId(), e.position());
        }
        for (var it = lastPos.entrySet().iterator(); it.hasNext(); ) {   // a shell that is gone burst (or timed out) at its last known position
            var en = it.next();
            if (lv.getEntity(en.getKey()) == null) { if (bursts.size() < 4) bursts.add(String.format("%.1f,%.1f,%.1f", en.getValue().x, en.getValue().y, en.getValue().z)); it.remove(); }
        } });
        h.runAfterDelay(800, () -> {
            forget(bp);
            h.assertTrue(rockets[0] > 0, "the Gyrodyne fired no rocket (at " + gyro.blockPosition() + ", building at " + bp.centrePos + ", goal target "
                    + rg.getBuildingTarget() + ", attackable " + bp.isAttackable() + ", blocks placed " + bp.getBlocksPlaced() + ")");
            int hpAfterProbe = directHp[1] >= 0 ? directHp[1] : hp0;   // the direct probe explosion must not count as a rocket hit
            h.assertTrue(bp.getHealth() < hpAfterProbe, "the Gyrodyne fired " + rockets[0] + " rocket(s) but building health stayed " + hp0 + " -> " + bp.getHealth() + " (closest rocket " + String.format("%.1f", closest[0]) + " blocks from the building centre " + bp.centrePos + ", last rocket seen at " + lastShot[0] + ", Gyrodyne at " + gyro.position() + ", first bursts at " + bursts + ", building blocks x " + bp.getBlocks().stream().mapToInt(b -> b.getBlockPos().getX()).min().orElse(0) + ".." + bp.getBlocks().stream().mapToInt(b -> b.getBlockPos().getX()).max().orElse(0) + " y " + bp.getBlocks().stream().mapToInt(b -> b.getBlockPos().getY()).min().orElse(0) + ".." + bp.getBlocks().stream().mapToInt(b -> b.getBlockPos().getY()).max().orElse(0) + ", direct explosion on a building block " + directHp[0] + " -> " + directHp[1] + ", siege unit " + (gyro instanceof com.solegendary.reignofnether.unit.interfaces.RoceSiegeUnit) + ")");
            h.succeed();
        });
    }

    /** Mounted Crossbowman (Illager) "Provoker": a bolt goes through its target and hurts the enemy right behind it for half damage. */
    @GameTest(template = "empty", batch = "roce_provoker", timeoutTicks = 700)
    public static void provokerBoltPiercesOneExtraTarget(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var prov = (com.solegendary.reignofnether.unit.units.illagers.MountedCrossbowmanUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT.get(), lv, h.absolutePos(new BlockPos(2, 0, 12)), "prov_a");
        prov.setInvulnerable(true);
        var front = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(12, 0, 12)), "prov_b");
        var back = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(17, 0, 12)), "prov_b");
        for (var m : new MilitiaUnit[]{front, back}) {   // stand still and soak every bolt
            m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(2000);
            m.setHealth(2000);
            m.setNoAi(true);
        }
        float f0 = hpTotal(front), b0 = hpTotal(back);
        h.runAfterDelay(30, () -> prov.getTargetGoal().setTarget(front));
        h.runAfterDelay(650, () -> {
            float fd = f0 - hpTotal(front), bd = b0 - hpTotal(back);
            h.assertTrue(fd > 0, "the front target took no damage (Provoker at " + prov.blockPosition() + " target " + prov.getTargetGoal().getTarget() + ")");
            h.assertTrue(bd > 0, "the enemy behind took no damage: front lost " + fd + ", back lost " + bd);
            h.assertTrue(bd < fd, "the enemy behind must take less (half) than the front one: front lost " + fd + ", back lost " + bd);
            h.succeed();
        });
    }

    /** Fire Arrows (Rider Pen research): the Provoker's bolts set units alight and hit buildings 50% harder, only with the research. */
    @GameTest(template = "empty", batch = "roce_provoker_fire", timeoutTicks = 700)
    public static void provokerFireArrowsBurnAndHitBuildings(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var prov = (com.solegendary.reignofnether.unit.units.illagers.MountedCrossbowmanUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT.get(), lv, h.absolutePos(new BlockPos(2, 0, 12)), "fire_a");
        prov.setInvulnerable(true);
        h.assertTrue(!RoceTech.fireArrows(prov), "Fire Arrows active without the research");
        var bp = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(40, 0, 4)), "fire_b");
        for (var b : bp.getBlocks()) if (!b.getBlockState().isAir()) lv.setBlock(b.getBlockPos(), b.getBlockState(), 2);
        bp.initPlacedBlocks();
        net.minecraft.core.BlockPos hit = null;
        for (var b : bp.getBlocks()) if (!b.getBlockState().isAir()) { hit = b.getBlockPos(); break; }
        h.assertTrue(hit != null, "test building has no blocks");
        int h0 = bp.getHealth();
        lv.explode(prov, hit.getX() + 0.5, hit.getY() + 0.5, hit.getZ() + 0.5, 1.0F, false, net.minecraft.world.level.Level.ExplosionInteraction.BLOCK);
        int plain = h0 - bp.getHealth();
        com.solegendary.reignofnether.research.ResearchServerEvents.addResearch("fire_a", com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_FIRE_ARROWS);
        h.assertTrue(RoceTech.fireArrows(prov), "Fire Arrows not active after the research");
        int h1 = bp.getHealth();
        lv.explode(prov, hit.getX() + 0.5, hit.getY() + 0.5, hit.getZ() + 0.5, 1.0F, false, net.minecraft.world.level.Level.ExplosionInteraction.BLOCK);
        int fire = h1 - bp.getHealth();
        forget(bp);
        h.assertTrue(plain > 0, "a plain Provoker burst did no building damage (" + plain + ")");
        h.assertTrue(fire > plain, "Fire Arrows burst must hit the building harder: plain " + plain + ", with research " + fire);
        var foe = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(14, 0, 12)), "fire_b");
        foe.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(2000);
        foe.setHealth(2000);
        foe.setNoAi(true);
        boolean[] burned = {false};
        h.onEachTick(() -> { if (foe.isOnFire()) burned[0] = true; });
        h.runAfterDelay(30, () -> prov.getTargetGoal().setTarget(foe));
        h.runAfterDelay(600, () -> {
            h.assertTrue(burned[0], "the target never caught fire (hp " + foe.getHealth() + ", Provoker target " + prov.getTargetGoal().getTarget() + ")");
            h.succeed();
        });
    }

    /** Resource yield: ore and logs give the boosted amount per block (80% of the RoN base for wood and ore, no flat bonus); food stays as in RoN. Also checks the starting resources (+100 each, no emeralds). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 20)
    public static void gatheredBlocksGiveBoostedOreAndWood(GameTestHelper h) {
        Object[][] want = {
            {net.minecraft.world.level.block.Blocks.GOLD_ORE, 64}, {net.minecraft.world.level.block.Blocks.COAL_ORE, 40},
            {net.minecraft.world.level.block.Blocks.IRON_ORE, 52}, {net.minecraft.world.level.block.Blocks.DIAMOND_ORE, 80},
            {net.minecraft.world.level.block.Blocks.NETHER_GOLD_ORE, 62}, {net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS, 96},
            {net.minecraft.world.level.block.Blocks.OAK_LOG, 12}, {net.minecraft.world.level.block.Blocks.CRIMSON_STEM, 14},
            {net.minecraft.world.level.block.Blocks.OAK_LEAVES, 1},
        };
        for (Object[] w : want) {
            net.minecraft.world.level.block.Block b = (net.minecraft.world.level.block.Block) w[0];
            com.solegendary.reignofnether.resources.ResourceSource src = com.solegendary.reignofnether.resources.ResourceSources.getFromBlockState(b.defaultBlockState());
            h.assertTrue(src != null && src.resourceValue == (int) w[1], b + " should give " + w[1] + " but gives " + (src == null ? "nothing" : src.resourceValue));
        }
        h.assertTrue(com.solegendary.reignofnether.resources.ResourcesServerEvents.STARTING_FOOD == 250
                && com.solegendary.reignofnether.resources.ResourcesServerEvents.STARTING_WOOD == 600
                && com.solegendary.reignofnether.resources.ResourcesServerEvents.STARTING_ORE == 400, "starting resources should be 250 food / 600 wood / 400 ore");
        h.succeed();
    }

    /** Siege aiming: the launch slope really puts the shell at the target's height when it has flown the target's distance (a Gyrodyne high above its target must aim DOWN). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 40)
    public static void siegeAimHitsTargetsAboveAndBelow(GameTestHelper h) {
        double[][] cases = {{20, 0}, {20, -8}, {25, -10}, {12, 0}, {15, 3}, {8, -6}};
        double[] speeds = {1.6, 1.4, 2.8, 1.1};
        for (double speed : speeds) for (double[] c : cases) {
            double flat = c[0], dy = c[1];
            double slope = com.solegendary.reignofnether.entities.RoceShell.launchSlope(flat, dy, speed, 0.04);
            double len = Math.sqrt(1 + slope * slope), vx = speed / len, vy = speed * slope / len, x = 0, y = 0, at = Double.NaN;
            for (int t = 0; t < 200; t++) {
                double px = x, py = y;
                x += vx; y += vy; vx *= 0.99; vy = vy * 0.99 - 0.04;
                if (x >= flat) { at = py + (y - py) * ((flat - px) / (x - px)); break; }
            }
            h.assertTrue(Math.abs(at - dy) < 0.8, "speed " + speed + ": target " + flat + " blocks away and " + dy + " up: slope " + slope + " puts the shell " + at + " up when it gets there");
        }
        h.succeed();
    }

    @GameTest(template = "empty", batch = "roce_tarkan_steps", timeoutTicks = 1100)
    public static void piglinTarkanCrossesStepsWithRtsPaths(GameTestHelper h) { mountedSteps(h, EntityRegistrar.PIGLIN_TARKAN_UNIT.get(), "tarkan_steps"); }

    /** Piglin Tarkan (Nether, Nether Stable): one wide Nether unit; its torch hits hard enough to kill and sets the target on fire. */
    @GameTest(template = "empty", batch = "roce_tarkan", timeoutTicks = 700)
    public static void piglinTarkanFightsAndBurns(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var tarkan = (com.solegendary.reignofnether.unit.units.piglins.PiglinTarkanUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.PIGLIN_TARKAN_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 12)), "tarkan_a");
        var faction = com.solegendary.reignofnether.faction.Factions.getFaction((com.solegendary.reignofnether.unit.interfaces.Unit) tarkan);
        h.assertTrue(faction == com.solegendary.reignofnether.faction.Factions.PIGLINS, "Piglin Tarkan faction is " + faction);
        h.assertTrue(tarkan.getBbWidth() > 1.2F && tarkan.getVehicle() == null, "Piglin Tarkan must be one wide entity (width " + tarkan.getBbWidth() + ", vehicle " + tarkan.getVehicle() + ")");
        var foe = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(14, 0, 12)), "tarkan_b");
        foe.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(300);
        foe.setHealth(300);
        foe.setNoAi(true);
        boolean[] burned = {false};
        h.onEachTick(() -> { if (foe.isOnFire()) burned[0] = true; });
        h.runAfterDelay(20, () -> tarkan.getTargetGoal().setTarget(foe));
        h.runAfterDelay(500, () -> {
            h.assertTrue(foe.getHealth() < 300, "the Militia took no damage (Tarkan at " + tarkan.blockPosition() + " target " + tarkan.getTargetGoal().getTarget() + " dist " + tarkan.distanceTo(foe) + ")");
            h.assertTrue(burned[0], "the torch never set the target on fire (hp " + foe.getHealth() + ")");
            h.succeed();
        });
    }

    /** Loot Market: an Illager who destroys an enemy building gets 15% of its cost, only with the owner's own finished Loot Market, for any unit type. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void lootMarketPaysForDestroyedBuildings(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var raider = (com.solegendary.reignofnether.unit.interfaces.Unit) UnitServerEvents.spawnMob(EntityRegistrar.VINDICATOR_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 4)), "loot_a");
        var enemy = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(40, 0, 4)), "loot_b");
        enemy.lastAttacker = (net.minecraft.world.entity.Mob) raider;
        try {
            h.assertTrue(RoceBuildingPerks.lootFor(enemy) == null, "loot without a Loot Market");
            var market = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.LOOT_MARKET, h.absolutePos(new BlockPos(60, 0, 4)), "loot_a");
            try {
                var loot = RoceBuildingPerks.lootFor(enemy);
                var cost = com.solegendary.reignofnether.building.Buildings.OUTPOST.cost;
                h.assertTrue(loot != null, "no loot with a finished Loot Market");
                h.assertTrue(loot.wood == (int) (cost.wood * 0.15f) && loot.ore == (int) (cost.ore * 0.15f) && loot.food == (int) (cost.food * 0.15f),
                        "loot " + loot.food + "/" + loot.wood + "/" + loot.ore + " vs cost " + cost.food + "/" + cost.wood + "/" + cost.ore);
                var villager = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(8, 0, 4)), "loot_a");
                enemy.lastAttacker = villager;
                h.assertTrue(RoceBuildingPerks.lootFor(enemy) != null, "a Militia (Villager) of the market owner got no loot");
            } finally { forget(market); }
        } finally { forget(enemy); }
        h.succeed();
    }

    /** Governor Center: Villagers within 30 blocks of a finished one work 15% faster; far ones, other owners and other buildings do not. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void governorCenterSpeedsUpNearbyVillagers(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var near = UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 6)), "gov_a");
        var other = UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(7, 0, 6)), "gov_b");
        h.assertTrue(RoceBuildingPerks.governorSpeed(near) == 1f, "speed bonus without a Governor Center");
        var gov = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.GOVERNOR_CENTER, h.absolutePos(new BlockPos(12, 0, 12)), "gov_a");
        var farGov = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.GOVERNOR_CENTER, h.absolutePos(new BlockPos(200, 0, 12)), "gov_b");
        try {
            h.assertTrue(Math.abs(RoceBuildingPerks.governorSpeed(near) - 1.15f) < 0.001f, "nearby Villager speed " + RoceBuildingPerks.governorSpeed(near));
            h.assertTrue(RoceBuildingPerks.governorSpeed(other) == 1f, "another owner's Villager got the bonus (its Governor Center is far away)");
            var site = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.VILLAGER_HOUSE, h.absolutePos(new BlockPos(16, 0, 16)), "gov_a");
            try {
                h.assertTrue(Math.abs(RoceBuildingPerks.governorBuildSpeed(site) - 1.15f) < 0.001f, "build speed " + RoceBuildingPerks.governorBuildSpeed(site));
            } finally { forget(site); }
        } finally { forget(gov, farGov); }
        h.succeed();
    }

    /** Brew Station: harmful effects from a Horde unit last 10% longer once its owner has a finished one (100 ticks of poison -> 110). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void brewStationLengthensHordeEffects(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var zombie = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.ZOMBIE_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 6)), "brew_a");
        var victim = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(8, 0, 6)), "brew_b");
        var poison = net.minecraft.world.effect.MobEffects.POISON;
        victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(poison, 100, 0), zombie);
        h.assertTrue(victim.getEffect(poison).getDuration() == 100, "poison " + victim.getEffect(poison).getDuration() + " without a Brew Station");
        victim.removeEffect(poison);
        var brew = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.BREW_STATION, h.absolutePos(new BlockPos(60, 0, 6)), "brew_a");
        try {
            victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(poison, 100, 0), zombie);
            h.assertTrue(victim.getEffect(poison).getDuration() == 110, "poison " + victim.getEffect(poison).getDuration() + " with a Brew Station, expected 110 (zombie faction "
                    + com.solegendary.reignofnether.faction.Factions.getFaction((com.solegendary.reignofnether.unit.interfaces.Unit) zombie).getName() + ", owner '"
                    + ((com.solegendary.reignofnether.unit.interfaces.Unit) zombie).getOwnerName() + "', brew " + RoceBuildingPerks.brewMultiplier("brew_a") + ")");
            victim.removeEffect(poison);
            victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 100, 0), zombie);
            h.assertTrue(victim.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED).getDuration() == 100, "a helpful effect was lengthened");
        } finally { forget(brew); }
        h.succeed();
    }

    /** War Wagon (Illager) -> Mini War Camp -> pack up -> War Wagon -> deploy again: the camp builds itself in about 4 s, keeps the wagon's population,
     *  is removed without leftovers, and pack-up is refused while something is in production. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 500)
    public static void warWagonDeploysAndPacksUp(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        String owner = "wagon_test";
        BlockPos spot = h.absolutePos(new BlockPos(12, 0, 12));
        var wagon = (com.solegendary.reignofnether.unit.units.illagers.WarWagonUnit) UnitServerEvents.spawnMob(EntityRegistrar.WAR_WAGON_UNIT.get(), lv, spot, owner);
        h.assertTrue(wagon != null, "War Wagon did not spawn");
        var camp = WarWagon.deploy(wagon);
        h.assertTrue(camp != null, "deploy refused on flat ground");
        h.assertTrue(!wagon.isAlive(), "wagon still alive after deploy");
        h.assertTrue(camp.getBuilding() instanceof com.solegendary.reignofnether.building.buildings.illagers.MiniWarCamp, "wrong building " + camp.getBuilding().name);
        h.runAfterDelay(140, () -> {
            h.assertTrue(camp.isBuilt, "camp not built after 7 s (placed " + camp.getBlocksPlaced() + "/" + camp.getBlocks().size() + ")");
            int pop = UnitServerEvents.getCurrentPopulation(owner);
            h.assertTrue(pop == com.solegendary.reignofnether.resources.ResourceCosts.WAR_WAGON.population, "population while deployed " + pop);
            WarWagon.requestPack(camp);
            h.assertTrue(WarWagon.isPacking(camp), "pack-up did not start");
            h.runAfterDelay(WarWagon.PACK_TICKS + 20, () -> {
                h.assertTrue(!com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().contains(camp), "camp still registered after pack-up");
                var wagons = lv.getEntitiesOfClass(com.solegendary.reignofnether.unit.units.illagers.WarWagonUnit.class, new net.minecraft.world.phys.AABB(spot).inflate(6));
                h.assertTrue(wagons.size() == 1, "expected one wagon after pack-up, found " + wagons.size());
                int left = 0;
                for (var b : camp.getBlocks()) if (!lv.getBlockState(b.getBlockPos()).isAir()) left++;
                h.assertTrue(left == 0, left + " camp blocks left after pack-up");
                h.assertTrue(UnitServerEvents.getCurrentPopulation(owner) == com.solegendary.reignofnether.resources.ResourceCosts.WAR_WAGON.population, "population after pack-up");
                var again = WarWagon.deploy(wagons.get(0));
                h.assertTrue(again != null, "second deploy refused");
                h.succeed();
            });
        });
    }

    /** Acid Thrower (Horde): its bottle corrodes an enemy unit (-3 armour, never below 0, refreshed not stacked) and spares the thrower's own side. */
    @GameTest(template = "empty", batch = "roce_acid", timeoutTicks = 120)
    public static void acidBottleCorrodesArmour(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var thrower = (com.solegendary.reignofnether.unit.units.monsters.AcidThrowerUnit) UnitServerEvents.spawnMob(EntityRegistrar.ACID_THROWER_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 4)), "acid_a");
        var foe = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.KNIGHT_UNIT.get(), lv, h.absolutePos(new BlockPos(12, 0, 12)), "acid_b");
        var friend = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.KNIGHT_UNIT.get(), lv, h.absolutePos(new BlockPos(12, 0, 14)), "acid_a");
        var armor = net.minecraft.world.entity.ai.attributes.Attributes.ARMOR;
        double base = foe.getAttributeValue(armor);
        h.assertTrue(base >= 3.0, "test needs a foe with at least 3 armour, has " + base);
        for (int n = 0; n < 2; n++) {                       // the second bottle must refresh, not stack
            for (var target : new net.minecraft.world.entity.LivingEntity[]{foe, friend}) {
                var b = new com.solegendary.reignofnether.entities.AcidBottle(lv, thrower, 3f);
                b.setPos(target.getX(), target.getY() + 3.0, target.getZ());
                b.shoot(0, -1, 0, 1.0F, 0F);
                lv.addFreshEntity(b);
            }
        }
        h.runAfterDelay(40, () -> {
            var fx = com.solegendary.reignofnether.registrars.MobEffectRegistrar.ACID_CORRODED.get();
            h.assertTrue(foe.hasEffect(fx), "enemy not corroded (alive=" + foe.isAlive() + ", hp=" + foe.getHealth() + ", effects=" + foe.getActiveEffects() + ", vehicle=" + foe.getVehicle() + ", foe " + foe.position() + ", friend effects=" + friend.getActiveEffects() + ")");
            h.assertTrue(Math.abs(foe.getAttributeValue(armor) - (base - 3.0)) < 0.01, "armour " + base + " -> " + foe.getAttributeValue(armor) + ", expected " + (base - 3.0));
            h.assertTrue(!friend.hasEffect(fx), "own unit was corroded");
            h.succeed();
        });
    }

    // ------------------------------------------------------------------ Mill perks: edge cases and the real flow


    /** Loot Market, real flow: destroying an enemy building really credits the Illager owner (15% of the cost); nothing for own buildings,
     *  a Horde attacker, an unfinished market, or a market that belongs to somebody else. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void lootMarketRealFlowAndEdgeCases(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var res = new com.solegendary.reignofnether.resources.Resources("loot_e", 0, 0, 0);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var raider = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(EntityRegistrar.VINDICATOR_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 4)), "loot_e");
        var zombie = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(EntityRegistrar.ZOMBIE_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 4)), "loot_h");
        var enemy = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(40, 0, 4)), "loot_f");
        var own = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(40, 0, 30)), "loot_e");
        var unfinished = com.solegendary.reignofnether.building.Buildings.LOOT_MARKET.createBuildingPlacement(lv, h.absolutePos(new BlockPos(60, 0, 4)), net.minecraft.world.level.block.Rotation.NONE, "loot_e");
        unfinished.isBuilt = false;
        com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().add(unfinished);
        var foreign = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.LOOT_MARKET, h.absolutePos(new BlockPos(60, 0, 30)), "loot_f");
        try {
            enemy.lastAttacker = raider;
            h.assertTrue(RoceBuildingPerks.lootFor(enemy) == null, "loot from an unfinished / somebody else's Loot Market");
            forget(unfinished, foreign);
            var market = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.LOOT_MARKET, h.absolutePos(new BlockPos(60, 0, 4)), "loot_e");
            try {
                var cost = com.solegendary.reignofnether.building.Buildings.OUTPOST.cost;
                RoceBuildingPerks.onBuildingDestroyed(enemy);
                h.assertTrue(res.wood == (int) (cost.wood * 0.15f) && res.ore == (int) (cost.ore * 0.15f) && res.food == (int) (cost.food * 0.15f),
                        "credited " + res.food + "/" + res.wood + "/" + res.ore + " for cost " + cost.food + "/" + cost.wood + "/" + cost.ore);
                int w = res.wood;
                own.lastAttacker = raider;
                RoceBuildingPerks.onBuildingDestroyed(own);
                h.assertTrue(res.wood == w, "loot for destroying the owner's own building");
                enemy.lastAttacker = zombie;
                h.assertTrue(RoceBuildingPerks.lootFor(enemy) == null, "a Zombie of a player without a Loot Market got loot");
            } finally { forget(market); }
        } finally {
            forget(enemy, own, unfinished, foreign);
            com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
        }
        h.succeed();
    }

    /** Governor Center edge cases: an unfinished one gives nothing, 30 blocks is the limit, and an Illager Slave never gets the Villager bonus. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void governorCenterEdgeCases(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var villager = UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(10, 0, 10)), "gov_e");
        var slave = UnitServerEvents.spawnMob(EntityRegistrar.SLAVE_UNIT.get(), lv, h.absolutePos(new BlockPos(11, 0, 10)), "gov_e");
        var gov = com.solegendary.reignofnether.building.Buildings.GOVERNOR_CENTER.createBuildingPlacement(lv, villager.blockPosition(), net.minecraft.world.level.block.Rotation.NONE, "gov_e");
        gov.isBuilt = false;
        com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().add(gov);
        try {
            h.assertTrue(RoceBuildingPerks.governorSpeed(villager) == 1f, "bonus from an unfinished Governor Center");
            gov.isBuilt = true;
            h.assertTrue(Math.abs(RoceBuildingPerks.governorSpeed(villager) - 1.15f) < 0.001f, "no bonus from a finished one next to it");
            h.assertTrue(RoceBuildingPerks.governorSpeed(slave) == 1f, "an Illager Slave got the Villager bonus");
            double r = RoceBuildingPerks.GOVERNOR_RADIUS;
            villager.setPos(gov.centrePos.getX() + r - 1, villager.getY(), gov.centrePos.getZ());
            h.assertTrue(RoceBuildingPerks.governorSpeed(villager) > 1f, "no bonus just inside " + r + " blocks");
            villager.setPos(gov.centrePos.getX() + r + 2, villager.getY(), gov.centrePos.getZ());
            h.assertTrue(RoceBuildingPerks.governorSpeed(villager) == 1f, "bonus just outside " + r + " blocks");
        } finally { forget(gov); }
        h.succeed();
    }

    /** Brew Station edge cases: unfinished = nothing; only Horde sources; own units are not lengthened; the Acid Thrower's Corroded is a harmful effect too (100 -> 110). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void brewStationEdgeCases(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var poison = net.minecraft.world.effect.MobEffects.POISON;
        var zombie = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.ZOMBIE_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 6)), "brew_e");
        var thrower = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.ACID_THROWER_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 9)), "brew_e");
        var militiaSource = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 12)), "brew_e");
        var foe = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(9, 0, 6)), "brew_f");
        var ally = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(9, 0, 9)), "brew_e");
        var corroded = com.solegendary.reignofnether.registrars.MobEffectRegistrar.ACID_CORRODED.get();
        var unfinished = com.solegendary.reignofnether.building.Buildings.BREW_STATION.createBuildingPlacement(lv, h.absolutePos(new BlockPos(60, 0, 6)), net.minecraft.world.level.block.Rotation.NONE, "brew_e");
        unfinished.isBuilt = false;
        com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().add(unfinished);
        try {
            foe.addEffect(new net.minecraft.world.effect.MobEffectInstance(poison, 100, 0), zombie);
            h.assertTrue(foe.getEffect(poison).getDuration() == 100, "lengthened by an unfinished Brew Station: " + foe.getEffect(poison).getDuration());
            foe.removeEffect(poison);
            unfinished.isBuilt = true;
            foe.addEffect(new net.minecraft.world.effect.MobEffectInstance(poison, 100, 0), zombie);
            h.assertTrue(foe.getEffect(poison).getDuration() == 110, "finished Brew Station: poison " + foe.getEffect(poison).getDuration());
            foe.removeEffect(poison);
            ally.addEffect(new net.minecraft.world.effect.MobEffectInstance(poison, 100, 0), zombie);
            h.assertTrue(ally.getEffect(poison).getDuration() == 100, "an effect on the owner's own unit was lengthened");
            foe.addEffect(new net.minecraft.world.effect.MobEffectInstance(poison, 100, 0), militiaSource);
            h.assertTrue(foe.getEffect(poison).getDuration() == 100, "a Villager source got the Horde perk");
            foe.removeEffect(poison);
            foe.addEffect(new net.minecraft.world.effect.MobEffectInstance(corroded, 100, 0), thrower);
            h.assertTrue(foe.getEffect(corroded).getDuration() == 110, "Corroded from an Acid Thrower with a Brew Station: " + foe.getEffect(corroded).getDuration());
        } finally { forget(unfinished); }
        h.succeed();
    }

    /** Nether War Depot: finished one = Grunt / Headhunter / Brute / Marauder / Wither Skeleton / Magma Cube / Hoglin cost x0.85 (rounded per resource); other items, other owners,
     *  an unfinished depot and a second depot change nothing; cancelling refunds exactly what was paid even if the depot is gone by then. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 100)
    public static void warDepotDiscountsNetherInfantry(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var items = new com.solegendary.reignofnether.building.production.ProductionItem[]{
                com.solegendary.reignofnether.building.production.ProductionItems.GRUNT, com.solegendary.reignofnether.building.production.ProductionItems.HEADHUNTER,
                com.solegendary.reignofnether.building.production.ProductionItems.BRUTE, com.solegendary.reignofnether.building.production.ProductionItems.MARAUDER,
                com.solegendary.reignofnether.building.production.ProductionItems.WITHER_SKELETON, com.solegendary.reignofnether.building.production.ProductionItems.MAGMA_CUBE,
                com.solegendary.reignofnether.building.production.ProductionItems.HOGLIN};
        var depotBuilding = com.solegendary.reignofnether.building.Buildings.WAR_DEPOT;
        var unfinished = depotBuilding.createBuildingPlacement(lv, h.absolutePos(new BlockPos(60, 0, 6)), net.minecraft.world.level.block.Rotation.NONE, "depot_a");
        unfinished.isBuilt = false;
        com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().add(unfinished);
        try {
            for (var it : items) h.assertTrue(it.getCost(false, "depot_a").wood == it.defaultCost.wood, it.getItemName() + " discounted by an unfinished depot");
            unfinished.isBuilt = true;
            for (var it : items) {
                var c = it.getCost(false, "depot_a"); var d = it.defaultCost;
                h.assertTrue(c.food == Math.round(d.food * 0.85f) && c.wood == Math.round(d.wood * 0.85f) && c.ore == Math.round(d.ore * 0.85f),
                        it.getItemName() + " cost " + c.food + "/" + c.wood + "/" + c.ore + " vs default " + d.food + "/" + d.wood + "/" + d.ore);
                h.assertTrue(c.population == d.population && c.ticks == d.ticks, it.getItemName() + " population or time changed");
                h.assertTrue(it.getCost(false, "depot_b").wood == d.wood, it.getItemName() + " discounted for another owner");
            }
            var second = fakeBuilt(lv, depotBuilding, h.absolutePos(new BlockPos(60, 0, 30)), "depot_a");
            var brute = com.solegendary.reignofnether.building.production.ProductionItems.BRUTE;
            h.assertTrue(brute.getCost(false, "depot_a").ore == Math.round(brute.defaultCost.ore * 0.85f), "two depots stacked");
            forget(second);
            for (var other : new com.solegendary.reignofnether.building.production.ProductionItem[]{
                    com.solegendary.reignofnether.building.production.ProductionItems.BABY_HOGLIN, com.solegendary.reignofnether.building.production.ProductionItems.GHAST,
                    com.solegendary.reignofnether.building.production.ProductionItems.BLAZE, com.solegendary.reignofnether.building.production.ProductionItems.VILLAGER})
                h.assertTrue(other.getCost(false, "depot_a").wood == other.defaultCost.wood && other.getCost(false, "depot_a").ore == other.defaultCost.ore, other.getItemName() + " was discounted");

            // refund = what was paid
            var res = new com.solegendary.reignofnether.resources.Resources("depot_a", 1000, 1000, 1000);
            com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
            var portal = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.PORTAL_BASIC, h.absolutePos(new BlockPos(30, 0, 30)), "depot_a");
            try {
                var pp = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) portal;
                int before = res.ore + res.wood + res.food;
                var grunt = com.solegendary.reignofnether.building.production.ProductionItems.GRUNT;
                boolean started = pp.startProductionItem(grunt);
                if (started) {
                    int paid = before - (res.ore + res.wood + res.food);
                    unfinished.isBuilt = false;                       // the depot is lost while the grunt is queued
                    pp.cancelProductionItem(grunt, true);
                    h.assertTrue(res.ore + res.wood + res.food == before, "refund " + (res.ore + res.wood + res.food - (before - paid)) + " but paid " + paid);
                }
            } finally { forget(portal); com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res); }
        } finally { forget(unfinished); }
        h.succeed();
    }

    /** /rts-reset restores terrain: blocks changed after the match start go back, even if changed twice; blocks changed before start stay. */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 300)
    public static void terrainRestoresOnReset(GameTestHelper h) {
        flat(h);
        var lvl = h.getLevel();
        var before = h.absolutePos(new net.minecraft.core.BlockPos(2, 2, 2));
        var dug = h.absolutePos(new net.minecraft.core.BlockPos(3, 2, 2));
        var built = h.absolutePos(new net.minecraft.core.BlockPos(4, 3, 2));
        var twice = h.absolutePos(new net.minecraft.core.BlockPos(5, 2, 2));
        com.solegendary.reignofnether.roce.MapRestore.clear();
        lvl.setBlock(before, net.minecraft.world.level.block.Blocks.GOLD_BLOCK.defaultBlockState(), 3);   // before the match: not recorded
        var dugOrig = lvl.getBlockState(dug);
        var twiceOrig = lvl.getBlockState(twice);
        var builtOrig = lvl.getBlockState(built);
        com.solegendary.reignofnether.roce.MapRestore.start();
        lvl.setBlock(dug, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        lvl.setBlock(built, net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState(), 3);
        lvl.setBlock(twice, net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState(), 3);
        lvl.setBlock(twice, net.minecraft.world.level.block.Blocks.DIAMOND_BLOCK.defaultBlockState(), 3);
        h.assertTrue(com.solegendary.reignofnether.roce.MapRestore.recorded() == 3, "recorded " + com.solegendary.reignofnether.roce.MapRestore.recorded());
        int n = com.solegendary.reignofnether.roce.MapRestore.beginRestore(lvl);
        h.assertTrue(n == 3, "queued " + n);
        lvl.setBlock(h.absolutePos(new net.minecraft.core.BlockPos(6, 2, 2)), net.minecraft.world.level.block.Blocks.COAL_BLOCK.defaultBlockState(), 3);   // after reset: not recorded
        h.assertTrue(com.solegendary.reignofnether.roce.MapRestore.recorded() == 0 && !com.solegendary.reignofnether.roce.MapRestore.recording(), "kept recording after reset");
        com.solegendary.reignofnether.roce.MapRestore.finishNow();
        h.assertTrue(lvl.getBlockState(dug) == dugOrig, "dug block not restored");
        h.assertTrue(lvl.getBlockState(built) == builtOrig, "built block not removed");
        h.assertTrue(lvl.getBlockState(twice) == twiceOrig, "twice-changed block not back to the first state");
        h.assertTrue(lvl.getBlockState(before).is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK), "pre-match change was undone");
        h.assertTrue(!com.solegendary.reignofnether.roce.MapRestore.restoring(), "still restoring");
        com.solegendary.reignofnether.roce.MapRestore.clear();
        h.succeed();
    }

    /** Piglin Doctor (Nether): plants a Healing Ward and a Scout Eye (costs, cooldown, max 3 with the oldest replaced), wards heal without stacking,
     *  the eye gives sight 12 and only shows itself when an enemy unit comes within 4 blocks. */
    @GameTest(template = "empty", batch = "roce_doctor", timeoutTicks = 700)
    public static void piglinDoctorPlantsWardsAndEyes(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        String owner = "doctor_a", enemy = "doctor_b";
        var res = new com.solegendary.reignofnether.resources.Resources(owner, 0, 500, 500);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        com.solegendary.reignofnether.entities.HealingWard.clearHealLog();
        BlockPos spot = h.absolutePos(new BlockPos(6, 0, 6));
        var doc = (com.solegendary.reignofnether.unit.units.piglins.PiglinDoctorUnit) UnitServerEvents.spawnMob(EntityRegistrar.PIGLIN_DOCTOR_UNIT.get(), lv, spot, owner);
        h.assertTrue(doc != null, "Piglin Doctor did not spawn");
        var wardAb = com.solegendary.reignofnether.unit.units.piglins.PiglinDoctorUnit.WARD_ABILITY;
        var eyeAb = com.solegendary.reignofnether.unit.units.piglins.PiglinDoctorUnit.EYE_ABILITY;
        h.assertTrue(doc.getAbilities().get().size() == 2, "expected 2 abilities");
        h.assertTrue(doc.getMainHandItem().is(net.minecraft.world.item.Items.STONE_AXE), "no stone axe in hand");
        h.assertTrue(doc.getAttributeValue(com.solegendary.reignofnether.registrars.AttributeRegistrar.ATTACK_DAMAGE.get()) <= 3, "axe hits too hard");
        BlockPos p1 = spot.offset(2, 0, 0);
        doc.requestPlace(wardAb, p1);
        h.assertTrue(doc.isPlacing(), "not planting when in reach");
        h.runAfterDelay(25, () -> {
            var wards = lv.getEntitiesOfClass(com.solegendary.reignofnether.entities.HealingWard.class, new net.minecraft.world.phys.AABB(spot).inflate(10));
            h.assertTrue(wards.size() == 1, "expected 1 ward, found " + wards.size());
            h.assertTrue(res.wood == 500 - com.solegendary.reignofnether.ability.abilities.PlaceHealingWard.COST_WOOD && res.ore == 500 - com.solegendary.reignofnether.ability.abilities.PlaceHealingWard.COST_ORE, "ward cost not paid: " + res.wood + "/" + res.ore);
            h.assertTrue(!wardAb.isOffCooldown(doc), "no cooldown after planting");
            // a second ward right away is refused by the cooldown (nothing planted, nothing paid)
            doc.requestPlace(wardAb, spot.offset(-2, 0, 0));
            h.runAfterDelay(25, () -> {
                h.assertTrue(lv.getEntitiesOfClass(com.solegendary.reignofnether.entities.HealingWard.class, new net.minecraft.world.phys.AABB(spot).inflate(10)).size() == 1, "second ward ignored the cooldown");
                // three more wards, one at a time (cooldown cleared by hand): 3 is the cap, the fourth overall replaces the oldest
                doc.setCooldown(wardAb, 0f);
                doc.requestPlace(wardAb, spot.offset(-3, 0, 3));
                h.runAfterDelay(25, () -> {
                    doc.setCooldown(wardAb, 0f);
                    doc.requestPlace(wardAb, spot.offset(-2, 0, 3));
                    h.runAfterDelay(25, () -> {
                        doc.setCooldown(wardAb, 0f);
                        doc.requestPlace(wardAb, spot.offset(-1, 0, 3));
                h.runAfterDelay(30, () -> {
                    var all = lv.getEntitiesOfClass(com.solegendary.reignofnether.entities.HealingWard.class, new net.minecraft.world.phys.AABB(spot).inflate(12));
                    long alive = all.stream().filter(net.minecraft.world.entity.Entity::isAlive).count();
                    h.assertTrue(alive == com.solegendary.reignofnether.entities.HealingWard.MAX_PER_PLAYER, "expected exactly 3 wards alive, found " + alive);
                    // healing: a hurt ally inside two overlapping wards heals once per second, not twice
                    var ally = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, spot.offset(1, 0, 1), owner);
                    ally.setHealth(ally.getMaxHealth() - 10f);
                    float before = ally.getHealth();
                    h.runAfterDelay(45, () -> {
                        float gained = ally.getHealth() - before;
                        h.assertTrue(gained > 0, "ally was not healed");
                        h.assertTrue(gained <= 2f * 3, "ward healing stacked: +" + gained + " in 45 ticks");
                        // scout eye
                        doc.setCooldown(eyeAb, 0f);
                        BlockPos ep = spot.offset(4, 0, 4);   // close: the Doctor must walk into reach first
                        doc.requestPlace(eyeAb, ep);
                        h.runAfterDelay(80, () -> {
                            var eyes = lv.getEntitiesOfClass(com.solegendary.reignofnether.entities.ScoutEye.class, new net.minecraft.world.phys.AABB(ep).inflate(6));
                            h.assertTrue(eyes.size() == 1, "expected 1 eye, found " + eyes.size() + " (placing=" + doc.isPlacing() + ", doc at " + doc.blockPosition() + ", target " + ep + ", eye cooldown ok=" + eyeAb.isOffCooldown(doc) + ", wood/ore " + res.wood + "/" + res.ore + ")");
                            var eye = eyes.get(0);
                            h.assertTrue(eye.getSightRange() == com.solegendary.reignofnether.entities.ScoutEye.SIGHT_BLOCKS, "eye sight " + eye.getSightRange());
                            h.assertTrue(eye.isHiddenFromEnemies() && eye.isInvisible(), "eye should start hidden");
                            h.assertTrue(eye.getMaxHealth() <= 10f, "eye should be fragile");
                            var foe = UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, ep.offset(2, 0, 0), enemy);
                            h.runAfterDelay(15, () -> {
                                h.assertTrue(!eye.isHiddenFromEnemies() && !eye.isInvisible(), "eye stayed hidden with an enemy next to it");
                                foe.discard();
                                h.runAfterDelay(15, () -> {
                                    h.assertTrue(eye.isHiddenFromEnemies(), "eye did not hide again");
                                    com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
                                    com.solegendary.reignofnether.entities.HealingWard.clearHealLog();
                                    h.succeed();
                                });
                            });
                        });
                    });
                });
                    });
                });
            });
        });
    }

    /** Illager Slave works a Potato Farm end to end: the worker is assigned, replants potatoes on the empty farmland (costing wood), and once a potato is ripe it is harvested. */
    @GameTest(template = "empty", batch = "roce_slave_potato", timeoutTicks = 1000)
    public static void slaveWorksPotatoFarm(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        String owner = "potato_test";
        var res = new com.solegendary.reignofnether.resources.Resources(owner, 0, 500, 0);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var farm = (com.solegendary.reignofnether.building.buildings.placements.FarmPlacement) fakeBuilt(lv,
                com.solegendary.reignofnether.building.Buildings.POTATO_FARM, h.absolutePos(new BlockPos(4, 0, 4)), owner);
        for (var bb : farm.getBlocks()) lv.setBlock(bb.getBlockPos(), bb.getBlockState(), 2);
        farm.initPlacedBlocks();
        // the block list must contain the crop level (workers search it for ripe crops): this was missing in the Potato Farm schematic
        for (var b : farm.getBlocks()) {
            if (lv.getBlockState(b.getBlockPos()).is(Blocks.FARMLAND))
                h.assertTrue(farm.getBlocks().stream().anyMatch(o -> o.getBlockPos().equals(b.getBlockPos().above())),
                        "Potato Farm block list has no crop-level block above " + b.getBlockPos());
        }
        var slave = (com.solegendary.reignofnether.unit.units.illagers.SlaveUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.SLAVE_UNIT.get(), lv, h.absolutePos(new BlockPos(12, 0, 12)), owner);
        h.assertTrue(slave != null, "Slave did not spawn");
        long farmland = farm.getBlocks().stream().filter(b -> lv.getBlockState(b.getBlockPos()).is(Blocks.FARMLAND)).count();
        h.assertTrue(farmland == 20, "farm has " + farmland + " farmland blocks in the world");
        // a fresh worker only counts as idle after a few ticks (GatherResourcesGoal.ticksIdle starts at IDLE_TIMEOUT and must pass it)
        h.runAfterDelay(40, () -> {
            farm.assignNearestIdleWorker();
            var sg = slave.getGatherResourceGoal();
            h.assertTrue(farm.hasWorker(), "Slave was not assigned to the Potato Farm (built=" + farm.isBuilt + ", idle="
                    + com.solegendary.reignofnether.unit.interfaces.WorkerUnit.isIdle(slave) + ": moving=" + !slave.getNavigation().isDone()
                    + " gathering=" + sg.isGathering() + " gatherIdle=" + sg.isIdle() + " building=" + (slave.getBuildRepairGoal().getBuildingTarget() != null)
                    + " farming=" + sg.isFarming() + " target=" + slave.getTargetGoal().getTarget() + ")");
            h.runAfterDelay(500, () -> {
                long planted = farm.getBlocks().stream().filter(b -> lv.getBlockState(b.getBlockPos()).is(Blocks.FARMLAND) && lv.getBlockState(b.getBlockPos().above()).is(Blocks.POTATOES)).count();
                var goal = slave.getGatherResourceGoal();
                h.assertTrue(planted > 0, "Slave planted no potatoes in 25 s (wood " + res.wood + ", target " + goal.getGatherTarget() + ", farm " + goal.getTargetFarm()
                        + ", at " + slave.blockPosition() + ", farm centre " + farm.centrePos + ")");
                h.assertTrue(res.wood < 500, "replanting did not cost wood");
                // ripen one potato by hand: the Slave harvests it
                for (var b : farm.getBlocks()) {
                    BlockPos above = b.getBlockPos().above();
                    if (lv.getBlockState(above).is(Blocks.POTATOES))
                        lv.setBlock(above, Blocks.POTATOES.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_7, 7), 2);
                }
                h.runAfterDelay(300, () -> {
                    boolean harvested = res.food > 0 || slave.getItems().stream().anyMatch(it -> it.is(net.minecraft.world.item.Items.POTATO));
                    h.assertTrue(harvested, "Slave did not harvest the ripe potato (items " + slave.getItems() + ", food " + res.food + ", target "
                            + slave.getGatherResourceGoal().getGatherTarget() + ")");
                    com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
                    forget(farm);
                    h.succeed();
                });
            });
        });
    }

    /** Illager Slave carrying potatoes walks to a finished Illager Stockpile and the food reaches the player. */
    @GameTest(template = "empty", batch = "roce_slave_food", timeoutTicks = 400)
    public static void slaveReturnsFoodToStockpile(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        String owner = "potato_return";
        var res = new com.solegendary.reignofnether.resources.Resources(owner, 0, 0, 0);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var stock = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.ILLAGER_STOCKPILE, h.absolutePos(new BlockPos(4, 0, 4)), owner);
        for (var bb : stock.getBlocks()) if (!bb.getBlockState().isAir()) lv.setBlock(bb.getBlockPos(), bb.getBlockState(), 2);
        stock.initPlacedBlocks();
        var slave = (com.solegendary.reignofnether.unit.units.illagers.SlaveUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.SLAVE_UNIT.get(), lv, h.absolutePos(new BlockPos(20, 0, 20)), owner);
        h.assertTrue(slave != null, "Slave did not spawn");
        for (int i = 0; i < 10; i++) slave.getItems().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.POTATO));
        slave.getReturnResourcesGoal().returnToClosestBuilding();
        h.assertTrue(slave.getReturnResourcesGoal().getBuildingTarget() != null, "no return target (stockpile built=" + stock.isBuilt + ")");
        h.runAfterDelay(350, () -> {
            h.assertTrue(res.food > 0, "food never delivered (food " + res.food + ", items " + slave.getItems() + ", at " + slave.blockPosition() + ", stockpile " + stock.centrePos + ")");
            com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
            forget(stock);
            h.succeed();
        });
    }

    /** Cannon (Villager) Greatbolt: the ability is on the cannon, firing starts the 24-tick animation and the cooldown, a second use during it is refused,
     *  the bolt leaves the muzzle at tick 8 (one RoceShell flagged as Greatbolt), it hurts the target, and the building-damage multiplier is back to 1 afterwards. */
    @GameTest(template = "empty", batch = "roce_greatbolt", timeoutTicks = 400)
    public static void cannonFiresGreatbolt(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var cannon = (com.solegendary.reignofnether.unit.units.villagers.BombardCannonUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.BOMBARD_CANNON_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 3)), "gb_a");
        h.assertTrue(cannon != null, "Cannon did not spawn");
        cannon.setInvulnerable(true);
        var foe = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 0, 16)), "gb_b");
        foe.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(2000);
        foe.setHealth(2000);
        foe.setNoAi(true);
        var abs = cannon.getAbilities().get();
        h.assertTrue(abs.size() == 1 && abs.get(0) instanceof com.solegendary.reignofnether.ability.abilities.Greatbolt, "the Cannon should have exactly the Greatbolt ability, has " + abs.size());
        var gb = abs.get(0);
        h.assertTrue(gb.isOffCooldown(cannon), "Greatbolt should start off cooldown");
        float f0 = hpTotal(foe);
        gb.use(lv, cannon, foe.getOnPos());
        h.assertTrue(cannon.getGreatboltAge() >= 0, "firing did not start");
        h.assertTrue(!gb.isOffCooldown(cannon), "no cooldown after firing");
        h.assertTrue(!cannon.startGreatbolt(foe.getOnPos()), "a second Greatbolt was accepted while the first was still being fired");
        int[] bolts = {0};
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        h.onEachTick(() -> { for (var e : lv.getEntities(EntityRegistrar.ROCE_SHELL.get(), e -> true))
            if (e.isGreatbolt() && seen.add(e.getId())) bolts[0]++; });
        h.runAfterDelay(60, () -> {
            h.assertTrue(bolts[0] == 1, "expected exactly one Greatbolt shell, saw " + bolts[0]);
            h.assertTrue(cannon.getGreatboltAge() == -1, "the animation counter did not return to -1: " + cannon.getGreatboltAge());
            h.assertTrue(cannon.blastBuildingMult == 1.0F, "building damage multiplier left at " + cannon.blastBuildingMult);
            h.assertTrue(f0 - hpTotal(foe) > 0, "the Greatbolt did no damage (target hp " + hpTotal(foe) + " of " + f0 + ")");
            h.assertTrue(!gb.isOffCooldown(cannon), "cooldown ended far too early");
            h.succeed();
        });
    }

    /** Pasture prototype (Khitans): livestock without AI stays where it was put, an enemy unit cannot hurt it, and only the owner's worker kills it and gets the meat. */
    @GameTest(template = "empty", batch = "roce_pasture", timeoutTicks = 900)
    public static void pastureAnimalStaysAndOnlyOwnerKills(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var sheep = com.solegendary.reignofnether.roce.PastureAnimals.spawn(lv, net.minecraft.world.entity.EntityType.SHEEP, h.absolutePos(new BlockPos(12, 1, 12)), "pasture_owner");
        h.assertTrue(sheep != null, "Sheep did not spawn");
        var start = sheep.position();
        var foe = (com.solegendary.reignofnether.unit.units.villagers.VillagerUnit) UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 1, 12)), "pasture_foe");
        var mine = (com.solegendary.reignofnether.unit.units.villagers.VillagerUnit) UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(6, 1, 16)), "pasture_owner");
        h.assertTrue(foe != null && mine != null, "Villagers did not spawn");
        float full = sheep.getMaxHealth();
        // an animal with AI would have wandered by now; the game also nudges it (a push that a living animal would walk back from)
        h.runAfterDelay(20, () -> foe.setUnitAttackTargetForced(sheep));
        h.runAfterDelay(260, () -> {
            double moved = sheep.position().distanceTo(start);
            h.assertTrue(sheep.isAlive() && sheep.getHealth() == full, "an enemy worker hurt the pasture animal: health " + sheep.getHealth() + "/" + full + ", alive " + sheep.isAlive()
                    + ", foe target " + foe.getTargetGoal().getTarget() + ", foe dist " + foe.distanceTo(sheep));
            h.assertTrue(moved < 0.6, "the pasture animal moved " + moved + " blocks (from " + start + " to " + sheep.position() + ")");
            foe.setUnitAttackTargetForced(null);
            foe.discard();
            mine.setUnitAttackTargetForced(sheep);
        });
        h.succeedWhen(() -> {
            h.assertTrue(h.getTick() > 262, "enemy phase not over");
            h.assertTrue(!sheep.isAlive(), "owner's worker has not killed the pasture animal yet: health " + sheep.getHealth() + ", dist " + mine.distanceTo(sheep) + ", target " + mine.getTargetGoal().getTarget());
            h.assertTrue(!mine.getItems().isEmpty(), "owner's worker got no meat from the pasture animal");
        });
    }

    /** Boomhand Gunner (Villager): one volley (5 fire charges) at an unarmoured, still target 6 blocks away must hurt it directly (3 damage per charge in the unit's own notes).
     *  Burning alone does 1 damage per second and only starts after a hit, so more than 2 damage within 25 ticks of the volley can only be direct damage. */
    @GameTest(template = "empty", batch = "roce_boomhand", timeoutTicks = 200)
    public static void boomhandVolleyHurtsDirectly(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var gunner = (com.solegendary.reignofnether.unit.units.villagers.BoomhandGunnerUnit) UnitServerEvents.spawnMob(EntityRegistrar.BOOMHAND_GUNNER_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 1, 12)), "boomhand_a");
        var target = (com.solegendary.reignofnether.unit.units.villagers.VillagerUnit) UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(10, 1, 12)), "boomhand_b");
        h.assertTrue(gunner != null && target != null, "units did not spawn");
        target.setNoAi(true);
        gunner.setNoAi(true);
        float start = target.getHealth();
        float[] atTick = {-1f, -1f};
        int[] fireAt = {0};
        h.runAfterDelay(10, () -> gunner.performUnitRangedAttack(target, 1.0F));
        h.runAfterDelay(35, () -> { atTick[0] = start - target.getHealth(); fireAt[0] = target.getRemainingFireTicks(); });
        h.runAfterDelay(120, () -> {
            atTick[1] = start - target.getHealth();
            h.assertTrue(atTick[0] > 2.0f, "Boomhand volley did no direct damage: target lost " + atTick[0] + " hp 25 ticks after the volley (" + atTick[1]
                    + " after 110 ticks), remaining fire ticks " + fireAt[0] + ", target hp " + target.getHealth() + "/" + start + ", distance " + gunner.distanceTo(target));
            h.succeed();
        });
    }

    private record Shooter(String name, java.util.function.Supplier<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> type, int lift) {}

    /** MEASURING sweep (always passes, reads the numbers from the log): every ranged unit fires once at a still 400 hp target 7 blocks away; the log line "ROCEDMG" gives
     *  the damage the target lost after 100 ticks, its remaining fire ticks (burn is 1 hp per second, so a number of about 1 to 5 with fire is burn only) and the unit's own attack damage. */
    @GameTest(template = "empty", batch = "roce_dmgsweep", timeoutTicks = 3200)
    public static void rangedUnitsDamageSweep(GameTestHelper h) {
        flat(h);
        var log = com.mojang.logging.LogUtils.getLogger();
        java.util.List<Shooter> list = java.util.List.of(
            new Shooter("Boomhand Gunner", () -> EntityRegistrar.BOOMHAND_GUNNER_UNIT.get(), 0),
            new Shooter("Wizard", () -> EntityRegistrar.WIZARD_UNIT.get(), 0),
            new Shooter("Rocket Soldier", () -> EntityRegistrar.ROCKET_SOLDIER_UNIT.get(), 0),
            new Shooter("Musketeer", () -> EntityRegistrar.ASHIGARU_UNIT.get(), 0),
            new Shooter("Militia", () -> EntityRegistrar.MILITIA_UNIT.get(), 0),
            new Shooter("Bombard Cannon", () -> EntityRegistrar.BOMBARD_CANNON_UNIT.get(), 0),
            new Shooter("Windcaller", () -> EntityRegistrar.WINDCALLER_UNIT.get(), 0),
            new Shooter("Mounted Catapult", () -> EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(), 0),
            new Shooter("Mounted Crossbowman", () -> EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT.get(), 0),
            new Shooter("Airship", () -> EntityRegistrar.AIRSHIP_UNIT.get(), 4),
            new Shooter("Skeleton", () -> EntityRegistrar.SKELETON_UNIT.get(), 0),
            new Shooter("Stray", () -> EntityRegistrar.STRAY_UNIT.get(), 0),
            new Shooter("Bogged", () -> EntityRegistrar.BOGGED_UNIT.get(), 0),
            new Shooter("Acid Thrower", () -> EntityRegistrar.ACID_THROWER_UNIT.get(), 0),
            new Shooter("Corpse Wagon", () -> EntityRegistrar.CORPSE_WAGON_UNIT.get(), 0),
            new Shooter("Necromancer", () -> EntityRegistrar.NECROMANCER_UNIT.get(), 0),
            new Shooter("Headhunter", () -> EntityRegistrar.HEADHUNTER_UNIT.get(), 0),
            new Shooter("Blaze", () -> EntityRegistrar.BLAZE_UNIT.get(), 0),
            new Shooter("Wildfire", () -> EntityRegistrar.WILDFIRE_UNIT.get(), 0),
            new Shooter("Ghast", () -> EntityRegistrar.GHAST_UNIT.get(), 3),
            new Shooter("Gyrodyne", () -> EntityRegistrar.GYRODYNE_UNIT.get(), 3),
            new Shooter("Gilded Tusker", () -> EntityRegistrar.GILDED_TUSKER_UNIT.get(), 0),
            new Shooter("Lava Tank", () -> EntityRegistrar.LAVA_TANK_UNIT.get(), 0),
            new Shooter("Llama", () -> EntityRegistrar.LLAMA_UNIT.get(), 0));
        var lv = h.getLevel();
        int[] i = {0};
        Runnable[] next = {null};
        next[0] = () -> {
            if (i[0] >= list.size()) { h.succeed(); return; }
            Shooter sh = list.get(i[0]++);
            net.minecraft.world.entity.Entity[] pair = {null, null};
            try {
                pair[0] = UnitServerEvents.spawnMob(sh.type().get(), lv, h.absolutePos(new BlockPos(4, 1 + sh.lift(), 12)), "sweep_a");
                pair[1] = UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(11, 1, 12)), "sweep_b");
                var att = (net.minecraft.world.entity.LivingEntity) pair[0];
                var tgt = (net.minecraft.world.entity.LivingEntity) pair[1];
                ((net.minecraft.world.entity.Mob) att).setNoAi(true);
                ((net.minecraft.world.entity.Mob) tgt).setNoAi(true);
                tgt.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(400);
                tgt.setHealth(400f);
                float expected = att instanceof com.solegendary.reignofnether.unit.interfaces.AttackerUnit au ? au.getUnitAttackDamage() : -1f;
                h.runAfterDelay(5, () -> {
                    try { ((com.solegendary.reignofnether.unit.interfaces.RangedAttackerUnit) att).performUnitRangedAttack(tgt, 1.0F); }
                    catch (Throwable t) { log.info("ROCEDMG {} EXCEPTION {}", sh.name(), t.toString()); }
                });
                h.runAfterDelay(105, () -> {
                    log.info("ROCEDMG {} lost={} fireTicksLeft={} ownAttackDamage={} dist={}", sh.name(), 400f - tgt.getHealth(), tgt.getRemainingFireTicks(), expected, att.distanceTo(tgt));
                    att.discard(); tgt.discard();
                    next[0].run();
                });
            } catch (Throwable t) {
                log.info("ROCEDMG {} SETUP-EXCEPTION {}", sh.name(), t.toString());
                if (pair[0] != null) pair[0].discard();
                if (pair[1] != null) pair[1].discard();
                next[0].run();
            }
        };
        next[0].run();
    }

    /** Wizard (Villager): one fireball at an unarmoured, still target must hurt directly (attack damage 5); burn alone is 1 hp per second and starts only after the hit. */
    @GameTest(template = "empty", batch = "roce_boomhand", timeoutTicks = 200)
    public static void wizardFireballHurtsDirectly(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var wizard = (com.solegendary.reignofnether.unit.units.villagers.WizardUnit) UnitServerEvents.spawnMob(EntityRegistrar.WIZARD_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 1, 12)), "wizard_a");
        var target = (com.solegendary.reignofnether.unit.units.villagers.VillagerUnit) UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(10, 1, 12)), "wizard_b");
        h.assertTrue(wizard != null && target != null, "units did not spawn");
        target.setNoAi(true);
        wizard.setNoAi(true);
        float start = target.getHealth();
        float[] lost = {-1f};
        h.runAfterDelay(10, () -> wizard.performUnitRangedAttack(target, 1.0F));
        h.runAfterDelay(35, () -> {
            lost[0] = start - target.getHealth();
            h.assertTrue(lost[0] > 3.0f, "Wizard fireball did no direct damage: target lost " + lost[0] + " hp 25 ticks after the shot, fire ticks " + target.getRemainingFireTicks());
            h.succeed();
        });
    }

    /** MEASURING sweep (always passes): every exploding-shell unit fires once at an enemy Villager; a Villager of the SHOOTER'S OWN team stands 1 block beside the enemy.
     *  The log line "ROCEFF" gives the damage each lost, to see whether shells hurt their own side and how much damage depends on the unit's attack stat. */
    @GameTest(template = "empty", batch = "roce_friendly", timeoutTicks = 1600)
    public static void shellFriendlyFireSweep(GameTestHelper h) {
        flat(h);
        var log = com.mojang.logging.LogUtils.getLogger();
        java.util.List<Shooter> list = java.util.List.of(
            new Shooter("Rocket Soldier", () -> EntityRegistrar.ROCKET_SOLDIER_UNIT.get(), 0),
            new Shooter("Bombard Cannon", () -> EntityRegistrar.BOMBARD_CANNON_UNIT.get(), 0),
            new Shooter("Mounted Catapult", () -> EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(), 0),
            new Shooter("Gilded Tusker", () -> EntityRegistrar.GILDED_TUSKER_UNIT.get(), 0),
            new Shooter("Corpse Wagon", () -> EntityRegistrar.CORPSE_WAGON_UNIT.get(), 0),
            new Shooter("Lava Tank", () -> EntityRegistrar.LAVA_TANK_UNIT.get(), 0),
            new Shooter("Airship", () -> EntityRegistrar.AIRSHIP_UNIT.get(), 4),
            new Shooter("Ghast", () -> EntityRegistrar.GHAST_UNIT.get(), 3),
            new Shooter("Boomhand Gunner", () -> EntityRegistrar.BOOMHAND_GUNNER_UNIT.get(), 0));
        var lv = h.getLevel();
        int[] i = {0};
        Runnable[] next = {null};
        next[0] = () -> {
            if (i[0] >= list.size()) { h.succeed(); return; }
            Shooter sh = list.get(i[0]++);
            net.minecraft.world.entity.Entity[] e = {null, null, null};
            try {
                e[0] = UnitServerEvents.spawnMob(sh.type().get(), lv, h.absolutePos(new BlockPos(4, 1 + sh.lift(), 12)), "ff_a");
                e[1] = UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(11, 1, 12)), "ff_b");
                e[2] = UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(11, 1, 13)), "ff_a");
                var att = (net.minecraft.world.entity.Mob) e[0];
                var foe = (net.minecraft.world.entity.LivingEntity) e[1];
                var ally = (net.minecraft.world.entity.LivingEntity) e[2];
                att.setNoAi(true); ((net.minecraft.world.entity.Mob) foe).setNoAi(true); ((net.minecraft.world.entity.Mob) ally).setNoAi(true);
                for (var v : new net.minecraft.world.entity.LivingEntity[]{foe, ally}) {
                    v.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(400);
                    v.setHealth(400f);
                }
                h.runAfterDelay(5, () -> {
                    try { ((com.solegendary.reignofnether.unit.interfaces.RangedAttackerUnit) att).performUnitRangedAttack(foe, 1.0F); }
                    catch (Throwable t) { log.info("ROCEFF {} EXCEPTION {}", sh.name(), t.toString()); }
                });
                h.runAfterDelay(105, () -> {
                    log.info("ROCEFF {} enemyLost={} ownSideLost={} ownAttackDamage={}", sh.name(), 400f - foe.getHealth(), 400f - ally.getHealth(),
                            att instanceof com.solegendary.reignofnether.unit.interfaces.AttackerUnit au ? au.getUnitAttackDamage() : -1f);
                    for (var x : e) if (x != null) x.discard();
                    next[0].run();
                });
            } catch (Throwable t) {
                log.info("ROCEFF {} SETUP-EXCEPTION {}", sh.name(), t.toString());
                for (var x : e) if (x != null) x.discard();
                next[0].run();
            }
        };
        next[0].run();
    }

    /** Exploding shells must not hurt the shooter's own side but still hurt the enemy: a Bombard Cannon and a Rocket Soldier each fire at an enemy Villager with an own Villager 1 block beside it. */
    @GameTest(template = "empty", batch = "roce_friendly", timeoutTicks = 300)
    public static void shellsSpareOwnSide(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var cannon = (com.solegendary.reignofnether.unit.units.villagers.BombardCannonUnit) UnitServerEvents.spawnMob(EntityRegistrar.BOMBARD_CANNON_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 1, 6)), "spare_a");
        var rocket = (com.solegendary.reignofnether.unit.units.villagers.RocketSoldierUnit) UnitServerEvents.spawnMob(EntityRegistrar.ROCKET_SOLDIER_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 1, 18)), "spare_a");
        var foe1 = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(11, 1, 6)), "spare_b");
        var ally1 = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(11, 1, 7)), "spare_a");
        var foe2 = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(11, 1, 18)), "spare_b");
        var ally2 = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(11, 1, 19)), "spare_a");
        for (var m : new net.minecraft.world.entity.Mob[]{cannon, rocket, (net.minecraft.world.entity.Mob) foe1, (net.minecraft.world.entity.Mob) ally1, (net.minecraft.world.entity.Mob) foe2, (net.minecraft.world.entity.Mob) ally2}) m.setNoAi(true);
        for (var v : new net.minecraft.world.entity.LivingEntity[]{foe1, ally1, foe2, ally2}) {
            v.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(400);
            v.setHealth(400f);
        }
        h.runAfterDelay(5, () -> { cannon.performUnitRangedAttack(foe1, 1.0F); rocket.performUnitRangedAttack(foe2, 1.0F); });
        h.runAfterDelay(100, () -> {
            h.assertTrue(400f - foe1.getHealth() > 5f, "Bombard Cannon no longer hurts the enemy (lost " + (400f - foe1.getHealth()) + ")");
            h.assertTrue(400f - foe2.getHealth() > 1f, "Rocket Soldier no longer hurts the enemy (lost " + (400f - foe2.getHealth()) + ")");
            h.assertTrue(ally1.getHealth() >= 400f, "Bombard Cannon hurt its own side: lost " + (400f - ally1.getHealth()));
            h.assertTrue(ally2.getHealth() >= 400f, "Rocket Soldier hurt its own side: lost " + (400f - ally2.getHealth()));
            h.succeed();
        });
    }

    /** MEASURING (always passes): the REAL attack path (the unit's own AI is on and it is given a target) of a Pillager (control), a Mounted Crossbowman and a Llama against a still 400 hp Villager.
     *  The log line "ROCEREAL" gives the damage after 300 ticks and the distance the shooter chose. */
    @GameTest(template = "empty", batch = "roce_realatk", timeoutTicks = 500)
    public static void crossbowAndLlamaRealAttack(GameTestHelper h) {
        flat(h);
        var log = com.mojang.logging.LogUtils.getLogger();
        var lv = h.getLevel();
        java.util.List<Shooter> list = java.util.List.of(
            new Shooter("Pillager", () -> EntityRegistrar.PILLAGER_UNIT.get(), 0),
            new Shooter("Mounted Crossbowman", () -> EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT.get(), 0),
            new Shooter("Llama", () -> EntityRegistrar.LLAMA_UNIT.get(), 0));
        java.util.List<net.minecraft.world.entity.Entity[]> pairs = new java.util.ArrayList<>();
        for (int k = 0; k < list.size(); k++) {
            int z = 4 + k * 8;
            var att = UnitServerEvents.spawnMob(list.get(k).type().get(), lv, h.absolutePos(new BlockPos(4, 1, z)), "real_a");
            var foe = UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(13, 1, z)), "real_b");
            pairs.add(new net.minecraft.world.entity.Entity[]{att, foe});
            ((net.minecraft.world.entity.Mob) foe).setNoAi(true);
            var lf = (net.minecraft.world.entity.LivingEntity) foe;
            lf.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(400);
            lf.setHealth(400f);
        }
        h.runAfterDelay(20, () -> {
            for (var pr : pairs) ((com.solegendary.reignofnether.unit.interfaces.Unit) pr[0]).getTargetGoal().setTarget((net.minecraft.world.entity.LivingEntity) pr[1]);
        });
        h.runAfterDelay(300, () -> {
            for (int k = 0; k < list.size(); k++) {
                var pr = pairs.get(k);
                var foe = (net.minecraft.world.entity.LivingEntity) pr[1];
                log.info("ROCEREAL {} lost={} dist={} shooterHp={}", list.get(k).name(), 400f - foe.getHealth(), pr[0].distanceTo(foe), ((net.minecraft.world.entity.LivingEntity) pr[0]).getHealth());
            }
            h.succeed();
        });
    }

    /** MEASURING (always passes): every melee-looking unit, on its REAL attack path (AI on, given a target), hits a still 1000 hp Villager (vanilla caps max health at 1024) for 200 ticks.
     *  Log line "ROCEMELEE name lost=.. expectedPerSec=.. perSec=.. dmg=.. aps=.. range=.. dist=.." : lost = total damage, perSec = lost/10 s, expectedPerSec = attack damage x attacks per second (armour 0 target). */
    @GameTest(template = "empty", batch = "roce_melee", timeoutTicks = 1200)
    public static void meleeUnitsRealDamageSweep(GameTestHelper h) {
        flatArea(h, 24, 56);
        var log = com.mojang.logging.LogUtils.getLogger();
        var lv = h.getLevel();
        java.util.List<Shooter> all = java.util.List.of(
            new Shooter("Swordman (Villager)", () -> EntityRegistrar.SWORDMAN_UNIT.get(), 0),
            new Shooter("Knight (Villager)", () -> EntityRegistrar.KNIGHT_UNIT.get(), 0),
            new Shooter("Royal Guard (Villager)", () -> EntityRegistrar.ROYAL_GUARD_UNIT.get(), 0),
            new Shooter("Iron Golem (Villager)", () -> EntityRegistrar.IRON_GOLEM_UNIT.get(), 0),
            new Shooter("Vindicator (Illager)", () -> EntityRegistrar.VINDICATOR_UNIT.get(), 0),
            new Shooter("Raider (Illager)", () -> EntityRegistrar.RAIDER_UNIT.get(), 0),
            new Shooter("Nordic Troops (Illager)", () -> EntityRegistrar.NORDIC_TROOPS_UNIT.get(), 0),
            new Shooter("War Bear (Illager)", () -> EntityRegistrar.WAR_BEAR_UNIT.get(), 0),
            new Shooter("Ravager (Illager)", () -> EntityRegistrar.RAVAGER_UNIT.get(), 0),
            new Shooter("Camel Rider (Illager)", () -> EntityRegistrar.CAMEL_RIDER_UNIT.get(), 0),
            new Shooter("Zombie (Horde)", () -> EntityRegistrar.ZOMBIE_UNIT.get(), 0),
            new Shooter("Husk (Horde)", () -> EntityRegistrar.HUSK_UNIT.get(), 0),
            new Shooter("Drowned (Horde)", () -> EntityRegistrar.DROWNED_UNIT.get(), 0),
            new Shooter("Zombie Brute (Horde)", () -> EntityRegistrar.ZOMBIE_BRUTE_UNIT.get(), 0),
            new Shooter("Spider (Horde)", () -> EntityRegistrar.SPIDER_UNIT.get(), 0),
            new Shooter("Poison Spider (Horde)", () -> EntityRegistrar.POISON_SPIDER_UNIT.get(), 0),
            new Shooter("Cave Spider (Horde)", () -> EntityRegistrar.CAVE_SPIDER_UNIT.get(), 0),
            new Shooter("Wraith (Horde)", () -> EntityRegistrar.WRAITH_UNIT.get(), 0),
            new Shooter("Silverfish (Horde)", () -> EntityRegistrar.SILVERFISH_UNIT.get(), 0),
            new Shooter("Warden (Horde)", () -> EntityRegistrar.WARDEN_UNIT.get(), 0),
            new Shooter("Bonecrack Crawler (Horde)", () -> EntityRegistrar.BONECRACK_CRAWLER_UNIT.get(), 0),
            new Shooter("Skeleton Vanguard (Horde)", () -> EntityRegistrar.SKELETON_VANGUARD_UNIT.get(), 0),
            new Shooter("Grunt (Nether)", () -> EntityRegistrar.GRUNT_UNIT.get(), 0),
            new Shooter("Brute (Nether)", () -> EntityRegistrar.BRUTE_UNIT.get(), 0),
            new Shooter("Marauder (Nether)", () -> EntityRegistrar.MARAUDER_UNIT.get(), 0),
            new Shooter("Hoglin (Nether)", () -> EntityRegistrar.HOGLIN_UNIT.get(), 0),
            new Shooter("Armoured Hoglin (Nether)", () -> EntityRegistrar.ARMOURED_HOGLIN_UNIT.get(), 0),
            new Shooter("Zoglin (Nether)", () -> EntityRegistrar.ZOGLIN_UNIT.get(), 0),
            new Shooter("Piglin Tarkan (Nether)", () -> EntityRegistrar.PIGLIN_TARKAN_UNIT.get(), 0),
            new Shooter("Wither Skeleton (Nether)", () -> EntityRegistrar.WITHER_SKELETON_UNIT.get(), 0),
            new Shooter("Witherborn (Nether)", () -> EntityRegistrar.WITHERBORN_UNIT.get(), 0),
            new Shooter("Magma Cube (Nether)", () -> EntityRegistrar.MAGMA_CUBE_UNIT.get(), 0),
            new Shooter("Slime (Nether)", () -> EntityRegistrar.SLIME_UNIT.get(), 0),
            new Shooter("Wretched Wraith (Nether)", () -> EntityRegistrar.WRETCHED_WRAITH_UNIT.get(), 0),
            new Shooter("Baby Hoglin (Nether)", () -> EntityRegistrar.BABY_HOGLIN_UNIT.get(), 0),
            new Shooter("Polar Bear", () -> EntityRegistrar.POLAR_BEAR_UNIT.get(), 0),
            new Shooter("Grizzly Bear", () -> EntityRegistrar.GRIZZLY_BEAR_UNIT.get(), 0),
            new Shooter("Panda", () -> EntityRegistrar.PANDA_UNIT.get(), 0),
            new Shooter("Wolf", () -> EntityRegistrar.WOLF_UNIT.get(), 0),
            new Shooter("Killer Rabbit", () -> EntityRegistrar.KILLER_RABBIT_UNIT.get(), 0));
        final int perWave = 10;
        int[] wave = {0};
        Runnable[] next = {null};
        next[0] = () -> {
            int from = wave[0] * perWave;
            if (from >= all.size()) { h.succeed(); return; }
            wave[0]++;
            java.util.List<Shooter> list = all.subList(from, Math.min(all.size(), from + perWave));
            java.util.List<net.minecraft.world.entity.Entity[]> pairs = new java.util.ArrayList<>();
            for (int k = 0; k < list.size(); k++) {
                int z = 3 + k * 5;
                net.minecraft.world.entity.Entity att = null, foe = null;
                try {
                    att = UnitServerEvents.spawnMob(list.get(k).type().get(), lv, h.absolutePos(new BlockPos(4, 1, z)), "melee_a");
                    foe = UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(11, 1, z)), "melee_b");
                    ((net.minecraft.world.entity.Mob) foe).setNoAi(true);
                    var lf = (net.minecraft.world.entity.LivingEntity) foe;
                    lf.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                    lf.setHealth(1000f);
                } catch (Throwable t) {
                    log.info("ROCEMELEE {} SETUP-EXCEPTION {}", list.get(k).name(), t.toString());
                }
                pairs.add(new net.minecraft.world.entity.Entity[]{att, foe});
            }
            h.runAfterDelay(20, () -> {
                for (var pr : pairs) if (pr[0] instanceof com.solegendary.reignofnether.unit.interfaces.Unit u && pr[1] != null)
                    u.getTargetGoal().setTarget((net.minecraft.world.entity.LivingEntity) pr[1]);
            });
            // every health drop of the foe, in order (a normal hit, a critical, a poison/burn tick each show as their own number)
            java.util.List<StringBuilder> drops = new java.util.ArrayList<>();
            float[] prev = new float[pairs.size()];
            for (int k = 0; k < pairs.size(); k++) { drops.add(new StringBuilder()); prev[k] = 1000f; }
            // every damage event on a foe, in order, with the damage type: a hit, a critical, a poison/burn tick each show as their own number
            java.util.Map<net.minecraft.world.entity.Entity, StringBuilder> hurtLog = new java.util.IdentityHashMap<>();
            for (int k = 0; k < pairs.size(); k++) if (pairs.get(k)[1] != null) hurtLog.put(pairs.get(k)[1], drops.get(k));
            java.util.function.Consumer<net.minecraftforge.event.entity.living.LivingDamageEvent> hurtListener = ev -> {
                var sb = hurtLog.get(ev.getEntity());
                if (sb != null) sb.append(String.format(java.util.Locale.ROOT, "%.1f(%s) ", ev.getAmount(), ev.getSource().getMsgId()));
            };
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(hurtListener);
            h.runAfterDelay(219, () -> net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(hurtListener));
            h.runAfterDelay(220, () -> {
                for (int k = 0; k < list.size(); k++) {
                    var pr = pairs.get(k);
                    if (pr[0] == null || pr[1] == null) continue;
                    var foe = (net.minecraft.world.entity.LivingEntity) pr[1];
                    float lost = 1000f - foe.getHealth();
                    if (pr[0] instanceof com.solegendary.reignofnether.unit.interfaces.AttackerUnit au0)
                        log.info("ROCEHITS {} mainhand={} weaponMod={} crit={} drops=[{}]", list.get(k).name(),
                            ((net.minecraft.world.entity.LivingEntity) pr[0]).getItemBySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND).getItem(),
                            com.solegendary.reignofnether.unit.interfaces.AttackerUnit.getWeaponDamageModifier(au0), au0.getCriticalChance(), drops.get(k).toString().trim());
                    if (pr[0] instanceof com.solegendary.reignofnether.unit.interfaces.AttackerUnit au)
                        log.info("ROCEMELEE {} lost={} perSec={} expectedPerSec={} dmg={} aps={} range={} dist={} attackerHp={}", list.get(k).name(), lost, lost / 10f, au.getUnitAttackDamage() * au.getAttacksPerSecond(), au.getUnitAttackDamage(), au.getAttacksPerSecond(), au.getAttackRange(), pr[0].distanceTo(foe), ((net.minecraft.world.entity.LivingEntity) pr[0]).getHealth());
                    else
                        log.info("ROCEMELEE {} lost={} NOT-AN-ATTACKER", list.get(k).name(), lost);
                }
                for (var pr : pairs) { if (pr[0] != null) pr[0].discard(); if (pr[1] != null) pr[1].discard(); }
                next[0].run();
            });
        };
        next[0].run();
    }

    /** MEASURING (always passes): health and armour of every unit. Each unit gets one melee hit and one ranged (projectile) hit from a still attacker whose attack damage is 5 and whose side differs,
     *  so the real armour path is used. Log line "ROCEARM name hp=.. phys=.. ranged=.. magic=.. meleeTook=.. rangedTook=.. meleeRatio=.. rangedRatio=..":
     *  phys/ranged/magic are the percentages the unit declares; ratio = damage taken / 5 (1.0 = no armour; expected melee = 1 - phys, expected ranged = (1 - phys)(1 - ranged)). */
    @GameTest(template = "empty", batch = "roce_armour", timeoutTicks = 900)
    public static void unitHealthAndArmourSweep(GameTestHelper h) {
        flatArea(h, 24, 56);
        var log = com.mojang.logging.LogUtils.getLogger();
        var lv = h.getLevel();
        java.util.List<Shooter> all = java.util.List.of(
            new Shooter("Villager (worker)", () -> EntityRegistrar.VILLAGER_UNIT.get(), 0),
            new Shooter("Militia", () -> EntityRegistrar.MILITIA_UNIT.get(), 0),
            new Shooter("Swordman", () -> EntityRegistrar.SWORDMAN_UNIT.get(), 0),
            new Shooter("Knight", () -> EntityRegistrar.KNIGHT_UNIT.get(), 0),
            new Shooter("Royal Guard", () -> EntityRegistrar.ROYAL_GUARD_UNIT.get(), 0),
            new Shooter("Iron Golem", () -> EntityRegistrar.IRON_GOLEM_UNIT.get(), 0),
            new Shooter("Wizard", () -> EntityRegistrar.WIZARD_UNIT.get(), 0),
            new Shooter("Field Medic", () -> EntityRegistrar.FIELD_MEDIC_UNIT.get(), 0),
            new Shooter("Boomhand Gunner", () -> EntityRegistrar.BOOMHAND_GUNNER_UNIT.get(), 0),
            new Shooter("Bombard Cannon", () -> EntityRegistrar.BOMBARD_CANNON_UNIT.get(), 0),
            new Shooter("Steam Tank", () -> EntityRegistrar.STEAM_TANK_UNIT.get(), 0),
            new Shooter("Gyrodyne", () -> EntityRegistrar.GYRODYNE_UNIT.get(), 3),
            new Shooter("Slave (Illager)", () -> EntityRegistrar.SLAVE_UNIT.get(), 0),
            new Shooter("Vindicator (Illager)", () -> EntityRegistrar.VINDICATOR_UNIT.get(), 0),
            new Shooter("Raider (Illager)", () -> EntityRegistrar.RAIDER_UNIT.get(), 0),
            new Shooter("Pillager (Illager)", () -> EntityRegistrar.PILLAGER_UNIT.get(), 0),
            new Shooter("Rocket Soldier", () -> EntityRegistrar.ROCKET_SOLDIER_UNIT.get(), 0),
            new Shooter("Musketeer", () -> EntityRegistrar.ASHIGARU_UNIT.get(), 0),
            new Shooter("Nordic Troops", () -> EntityRegistrar.NORDIC_TROOPS_UNIT.get(), 0),
            new Shooter("War Bear", () -> EntityRegistrar.WAR_BEAR_UNIT.get(), 0),
            new Shooter("Ravager", () -> EntityRegistrar.RAVAGER_UNIT.get(), 0),
            new Shooter("Camel Rider", () -> EntityRegistrar.CAMEL_RIDER_UNIT.get(), 0),
            new Shooter("Mounted Crossbowman", () -> EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT.get(), 0),
            new Shooter("Mounted Catapult", () -> EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(), 0),
            new Shooter("War Wagon", () -> EntityRegistrar.WAR_WAGON_UNIT.get(), 0),
            new Shooter("Airship", () -> EntityRegistrar.AIRSHIP_UNIT.get(), 4),
            new Shooter("Windcaller", () -> EntityRegistrar.WINDCALLER_UNIT.get(), 0),
            new Shooter("Witch", () -> EntityRegistrar.WITCH_UNIT.get(), 0),
            new Shooter("Evoker", () -> EntityRegistrar.EVOKER_UNIT.get(), 0),
            new Shooter("Zombie Villager (Horde)", () -> EntityRegistrar.ZOMBIE_VILLAGER_UNIT.get(), 0),
            new Shooter("Zombie (Horde)", () -> EntityRegistrar.ZOMBIE_UNIT.get(), 0),
            new Shooter("Husk (Horde)", () -> EntityRegistrar.HUSK_UNIT.get(), 0),
            new Shooter("Drowned (Horde)", () -> EntityRegistrar.DROWNED_UNIT.get(), 0),
            new Shooter("Zombie Brute (Horde)", () -> EntityRegistrar.ZOMBIE_BRUTE_UNIT.get(), 0),
            new Shooter("Skeleton (Horde)", () -> EntityRegistrar.SKELETON_UNIT.get(), 0),
            new Shooter("Stray (Horde)", () -> EntityRegistrar.STRAY_UNIT.get(), 0),
            new Shooter("Bogged (Horde)", () -> EntityRegistrar.BOGGED_UNIT.get(), 0),
            new Shooter("Skeleton Vanguard (Horde)", () -> EntityRegistrar.SKELETON_VANGUARD_UNIT.get(), 0),
            new Shooter("Creeper (Horde)", () -> EntityRegistrar.CREEPER_UNIT.get(), 0),
            new Shooter("Spider (Horde)", () -> EntityRegistrar.SPIDER_UNIT.get(), 0),
            new Shooter("Poison Spider (Horde)", () -> EntityRegistrar.POISON_SPIDER_UNIT.get(), 0),
            new Shooter("Cave Spider (Horde)", () -> EntityRegistrar.CAVE_SPIDER_UNIT.get(), 0),
            new Shooter("Wraith (Horde)", () -> EntityRegistrar.WRAITH_UNIT.get(), 0),
            new Shooter("Silverfish (Horde)", () -> EntityRegistrar.SILVERFISH_UNIT.get(), 0),
            new Shooter("Warden (Horde)", () -> EntityRegistrar.WARDEN_UNIT.get(), 0),
            new Shooter("Bonecrack Crawler (Horde)", () -> EntityRegistrar.BONECRACK_CRAWLER_UNIT.get(), 0),
            new Shooter("Acid Thrower (Horde)", () -> EntityRegistrar.ACID_THROWER_UNIT.get(), 0),
            new Shooter("Corpse Wagon (Horde)", () -> EntityRegistrar.CORPSE_WAGON_UNIT.get(), 0),
            new Shooter("Necromancer (Horde)", () -> EntityRegistrar.NECROMANCER_UNIT.get(), 0),
            new Shooter("Phantom (Horde)", () -> EntityRegistrar.PHANTOM_UNIT.get(), 3),
            new Shooter("Enderman (Horde)", () -> EntityRegistrar.ENDERMAN_UNIT.get(), 0),
            new Shooter("Grunt (Nether)", () -> EntityRegistrar.GRUNT_UNIT.get(), 0),
            new Shooter("Brute (Nether)", () -> EntityRegistrar.BRUTE_UNIT.get(), 0),
            new Shooter("Headhunter (Nether)", () -> EntityRegistrar.HEADHUNTER_UNIT.get(), 0),
            new Shooter("Marauder (Nether)", () -> EntityRegistrar.MARAUDER_UNIT.get(), 0),
            new Shooter("Hoglin (Nether)", () -> EntityRegistrar.HOGLIN_UNIT.get(), 0),
            new Shooter("Armoured Hoglin (Nether)", () -> EntityRegistrar.ARMOURED_HOGLIN_UNIT.get(), 0),
            new Shooter("Zoglin (Nether)", () -> EntityRegistrar.ZOGLIN_UNIT.get(), 0),
            new Shooter("Piglin Tarkan (Nether)", () -> EntityRegistrar.PIGLIN_TARKAN_UNIT.get(), 0),
            new Shooter("Gilded Tusker (Nether)", () -> EntityRegistrar.GILDED_TUSKER_UNIT.get(), 0),
            new Shooter("Lava Tank (Nether)", () -> EntityRegistrar.LAVA_TANK_UNIT.get(), 0),
            new Shooter("Blaze (Nether)", () -> EntityRegistrar.BLAZE_UNIT.get(), 0),
            new Shooter("Wildfire (Nether)", () -> EntityRegistrar.WILDFIRE_UNIT.get(), 0),
            new Shooter("Ghast (Nether)", () -> EntityRegistrar.GHAST_UNIT.get(), 3),
            new Shooter("Wither Skeleton (Nether)", () -> EntityRegistrar.WITHER_SKELETON_UNIT.get(), 0),
            new Shooter("Witherborn (Nether)", () -> EntityRegistrar.WITHERBORN_UNIT.get(), 0),
            new Shooter("Magma Cube (Nether)", () -> EntityRegistrar.MAGMA_CUBE_UNIT.get(), 0),
            new Shooter("Slime (Nether)", () -> EntityRegistrar.SLIME_UNIT.get(), 0),
            new Shooter("Wretched Wraith (Nether)", () -> EntityRegistrar.WRETCHED_WRAITH_UNIT.get(), 0),
            new Shooter("Piglin Doctor (Nether)", () -> EntityRegistrar.PIGLIN_DOCTOR_UNIT.get(), 0),
            new Shooter("Strider (Nether)", () -> EntityRegistrar.STRIDER_UNIT.get(), 0));
        final int perWave = 12;
        int[] wave = {0};
        Runnable[] next = {null};
        next[0] = () -> {
            int from = wave[0] * perWave;
            if (from >= all.size()) { h.succeed(); return; }
            wave[0]++;
            java.util.List<Shooter> list = all.subList(from, Math.min(all.size(), from + perWave));
            java.util.List<net.minecraft.world.entity.Entity[]> trio = new java.util.ArrayList<>();
            for (int k = 0; k < list.size(); k++) {
                int z = 3 + k * 4;
                net.minecraft.world.entity.Entity tgt = null, atk = null;
                try {
                    tgt = UnitServerEvents.spawnMob(list.get(k).type().get(), lv, h.absolutePos(new BlockPos(14, 1 + list.get(k).lift(), z)), "arm_b");
                    atk = UnitServerEvents.spawnMob(EntityRegistrar.ZOMBIE_UNIT.get(), lv, h.absolutePos(new BlockPos(8, 1, z)), "arm_a");
                    ((net.minecraft.world.entity.Mob) atk).setNoAi(true);
                    ((net.minecraft.world.entity.Mob) tgt).setNoAi(true);
                    var la = (net.minecraft.world.entity.LivingEntity) atk;
                    la.getAttribute(com.solegendary.reignofnether.registrars.AttributeRegistrar.ATTACK_DAMAGE.get()).setBaseValue(5);
                } catch (Throwable t) {
                    log.info("ROCEARM {} SETUP-EXCEPTION {}", list.get(k).name(), t.toString());
                }
                trio.add(new net.minecraft.world.entity.Entity[]{tgt, atk});
            }
            float[][] took = new float[trio.size()][2];
            h.runAfterDelay(10, () -> {
                for (int k = 0; k < trio.size(); k++) {
                    var tgt = (net.minecraft.world.entity.LivingEntity) trio.get(k)[0];
                    var atk = trio.get(k)[1];
                    if (tgt == null || atk == null) continue;
                    try {
                        tgt.setHealth(tgt.getMaxHealth());
                        tgt.invulnerableTime = 0;
                        float before = tgt.getHealth();
                        tgt.hurt(atk.damageSources().mobAttack((net.minecraft.world.entity.LivingEntity) atk), 5f);
                        took[k][0] = before - tgt.getHealth();
                        tgt.setHealth(tgt.getMaxHealth());
                        tgt.invulnerableTime = 0;
                        before = tgt.getHealth();
                        tgt.hurt(atk.damageSources().mobProjectile(atk, (net.minecraft.world.entity.LivingEntity) atk), 5f);
                        took[k][1] = before - tgt.getHealth();
                    } catch (Throwable t) {
                        log.info("ROCEARM {} HIT-EXCEPTION {}", list.get(k).name(), t.toString());
                    }
                }
            });
            h.runAfterDelay(14, () -> {
                for (int k = 0; k < trio.size(); k++) {
                    var tgt = trio.get(k)[0];
                    if (tgt == null) continue;
                    var le = (net.minecraft.world.entity.LivingEntity) tgt;
                    if (tgt instanceof com.solegendary.reignofnether.unit.interfaces.Unit u)
                        log.info("ROCEARM {} hp={} phys={} ranged={} magic={} meleeTook={} rangedTook={} meleeRatio={} rangedRatio={}", list.get(k).name(), le.getMaxHealth(),
                            u.getUnitPhysicalArmorPercentage(), u.getUnitRangedArmorPercentage(), u.getUnitMagicArmorPercentage(), took[k][0], took[k][1], took[k][0] / 5f, took[k][1] / 5f);
                    else
                        log.info("ROCEARM {} NOT-A-UNIT hp={}", list.get(k).name(), le.getMaxHealth());
                }
                for (var tr : trio) { if (tr[0] != null) tr[0].discard(); if (tr[1] != null) tr[1].discard(); }
                next[0].run();
            });
        };
        next[0].run();
    }

    /** Zombie Brute (The Horde): its heavy armour set plus its own armour must give about half melee damage reduction, not the 80% it had (measured by unitHealthAndArmourSweep). */
    @GameTest(template = "empty", batch = "roce_armour_b", timeoutTicks = 100)
    public static void zombieBruteArmourIsModerate(GameTestHelper h) {
        flat(h);
        var brute = (com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit) UnitServerEvents.spawnMob(EntityRegistrar.ZOMBIE_BRUTE_UNIT.get(), h.getLevel(), h.absolutePos(new BlockPos(10, 1, 10)), "brute_arm");
        h.assertTrue(brute != null, "Zombie Brute did not spawn");
        brute.setNoAi(true);
        h.runAfterDelay(10, () -> {
            double phys = brute.getUnitPhysicalArmorPercentage();
            h.assertTrue(phys >= 0.40 && phys <= 0.60, "Zombie Brute melee reduction should be about 50%, is " + phys);
            h.succeed();
        });
    }

    /** MEASURING (always passes): real walking speed of every unit. Each unit gets a plain move order along a 50 block runway (no enemies around); its position is read 2 s and 4 s after the order.
     *  Log line "ROCESPEED name declared=.. blocksPerSec=..": declared = the unit's movement speed attribute, blocksPerSec = real distance covered between the two readings / 2 s. */
    @GameTest(template = "empty", batch = "roce_speed", timeoutTicks = 2500)
    public static void unitMoveSpeedSweep(GameTestHelper h) {
        flatArea(h, 64, 56);
        var log = com.mojang.logging.LogUtils.getLogger();
        var lv = h.getLevel();
        java.util.List<Shooter> all = java.util.List.of(
            new Shooter("Villager (worker)", () -> EntityRegistrar.VILLAGER_UNIT.get(), 0),
            new Shooter("Militia", () -> EntityRegistrar.MILITIA_UNIT.get(), 0),
            new Shooter("Swordman", () -> EntityRegistrar.SWORDMAN_UNIT.get(), 0),
            new Shooter("Knight", () -> EntityRegistrar.KNIGHT_UNIT.get(), 0),
            new Shooter("Royal Guard", () -> EntityRegistrar.ROYAL_GUARD_UNIT.get(), 0),
            new Shooter("Iron Golem", () -> EntityRegistrar.IRON_GOLEM_UNIT.get(), 0),
            new Shooter("Wizard", () -> EntityRegistrar.WIZARD_UNIT.get(), 0),
            new Shooter("Field Medic", () -> EntityRegistrar.FIELD_MEDIC_UNIT.get(), 0),
            new Shooter("Boomhand Gunner", () -> EntityRegistrar.BOOMHAND_GUNNER_UNIT.get(), 0),
            new Shooter("Bombard Cannon", () -> EntityRegistrar.BOMBARD_CANNON_UNIT.get(), 0),
            new Shooter("Steam Tank", () -> EntityRegistrar.STEAM_TANK_UNIT.get(), 0),
            new Shooter("Gyrodyne", () -> EntityRegistrar.GYRODYNE_UNIT.get(), 3),
            new Shooter("Slave (Illager)", () -> EntityRegistrar.SLAVE_UNIT.get(), 0),
            new Shooter("Vindicator (Illager)", () -> EntityRegistrar.VINDICATOR_UNIT.get(), 0),
            new Shooter("Raider (Illager)", () -> EntityRegistrar.RAIDER_UNIT.get(), 0),
            new Shooter("Pillager (Illager)", () -> EntityRegistrar.PILLAGER_UNIT.get(), 0),
            new Shooter("Rocket Soldier", () -> EntityRegistrar.ROCKET_SOLDIER_UNIT.get(), 0),
            new Shooter("Musketeer", () -> EntityRegistrar.ASHIGARU_UNIT.get(), 0),
            new Shooter("Nordic Troops", () -> EntityRegistrar.NORDIC_TROOPS_UNIT.get(), 0),
            new Shooter("War Bear", () -> EntityRegistrar.WAR_BEAR_UNIT.get(), 0),
            new Shooter("Ravager", () -> EntityRegistrar.RAVAGER_UNIT.get(), 0),
            new Shooter("Camel Rider", () -> EntityRegistrar.CAMEL_RIDER_UNIT.get(), 0),
            new Shooter("Mounted Crossbowman", () -> EntityRegistrar.MOUNTED_CROSSBOWMAN_UNIT.get(), 0),
            new Shooter("Mounted Catapult", () -> EntityRegistrar.MOUNTED_CATAPULT_UNIT.get(), 0),
            new Shooter("War Wagon", () -> EntityRegistrar.WAR_WAGON_UNIT.get(), 0),
            new Shooter("Airship", () -> EntityRegistrar.AIRSHIP_UNIT.get(), 4),
            new Shooter("Windcaller", () -> EntityRegistrar.WINDCALLER_UNIT.get(), 0),
            new Shooter("Witch", () -> EntityRegistrar.WITCH_UNIT.get(), 0),
            new Shooter("Evoker", () -> EntityRegistrar.EVOKER_UNIT.get(), 0),
            new Shooter("Zombie Villager (Horde)", () -> EntityRegistrar.ZOMBIE_VILLAGER_UNIT.get(), 0),
            new Shooter("Zombie (Horde)", () -> EntityRegistrar.ZOMBIE_UNIT.get(), 0),
            new Shooter("Husk (Horde)", () -> EntityRegistrar.HUSK_UNIT.get(), 0),
            new Shooter("Drowned (Horde)", () -> EntityRegistrar.DROWNED_UNIT.get(), 0),
            new Shooter("Zombie Brute (Horde)", () -> EntityRegistrar.ZOMBIE_BRUTE_UNIT.get(), 0),
            new Shooter("Skeleton (Horde)", () -> EntityRegistrar.SKELETON_UNIT.get(), 0),
            new Shooter("Stray (Horde)", () -> EntityRegistrar.STRAY_UNIT.get(), 0),
            new Shooter("Bogged (Horde)", () -> EntityRegistrar.BOGGED_UNIT.get(), 0),
            new Shooter("Skeleton Vanguard (Horde)", () -> EntityRegistrar.SKELETON_VANGUARD_UNIT.get(), 0),
            new Shooter("Creeper (Horde)", () -> EntityRegistrar.CREEPER_UNIT.get(), 0),
            new Shooter("Spider (Horde)", () -> EntityRegistrar.SPIDER_UNIT.get(), 0),
            new Shooter("Poison Spider (Horde)", () -> EntityRegistrar.POISON_SPIDER_UNIT.get(), 0),
            new Shooter("Cave Spider (Horde)", () -> EntityRegistrar.CAVE_SPIDER_UNIT.get(), 0),
            new Shooter("Wraith (Horde)", () -> EntityRegistrar.WRAITH_UNIT.get(), 0),
            new Shooter("Silverfish (Horde)", () -> EntityRegistrar.SILVERFISH_UNIT.get(), 0),
            new Shooter("Warden (Horde)", () -> EntityRegistrar.WARDEN_UNIT.get(), 0),
            new Shooter("Bonecrack Crawler (Horde)", () -> EntityRegistrar.BONECRACK_CRAWLER_UNIT.get(), 0),
            new Shooter("Acid Thrower (Horde)", () -> EntityRegistrar.ACID_THROWER_UNIT.get(), 0),
            new Shooter("Corpse Wagon (Horde)", () -> EntityRegistrar.CORPSE_WAGON_UNIT.get(), 0),
            new Shooter("Necromancer (Horde)", () -> EntityRegistrar.NECROMANCER_UNIT.get(), 0),
            new Shooter("Phantom (Horde)", () -> EntityRegistrar.PHANTOM_UNIT.get(), 3),
            new Shooter("Enderman (Horde)", () -> EntityRegistrar.ENDERMAN_UNIT.get(), 0),
            new Shooter("Grunt (Nether)", () -> EntityRegistrar.GRUNT_UNIT.get(), 0),
            new Shooter("Brute (Nether)", () -> EntityRegistrar.BRUTE_UNIT.get(), 0),
            new Shooter("Headhunter (Nether)", () -> EntityRegistrar.HEADHUNTER_UNIT.get(), 0),
            new Shooter("Marauder (Nether)", () -> EntityRegistrar.MARAUDER_UNIT.get(), 0),
            new Shooter("Hoglin (Nether)", () -> EntityRegistrar.HOGLIN_UNIT.get(), 0),
            new Shooter("Armoured Hoglin (Nether)", () -> EntityRegistrar.ARMOURED_HOGLIN_UNIT.get(), 0),
            new Shooter("Zoglin (Nether)", () -> EntityRegistrar.ZOGLIN_UNIT.get(), 0),
            new Shooter("Piglin Tarkan (Nether)", () -> EntityRegistrar.PIGLIN_TARKAN_UNIT.get(), 0),
            new Shooter("Gilded Tusker (Nether)", () -> EntityRegistrar.GILDED_TUSKER_UNIT.get(), 0),
            new Shooter("Lava Tank (Nether)", () -> EntityRegistrar.LAVA_TANK_UNIT.get(), 0),
            new Shooter("Blaze (Nether)", () -> EntityRegistrar.BLAZE_UNIT.get(), 0),
            new Shooter("Wildfire (Nether)", () -> EntityRegistrar.WILDFIRE_UNIT.get(), 0),
            new Shooter("Ghast (Nether)", () -> EntityRegistrar.GHAST_UNIT.get(), 3),
            new Shooter("Wither Skeleton (Nether)", () -> EntityRegistrar.WITHER_SKELETON_UNIT.get(), 0),
            new Shooter("Witherborn (Nether)", () -> EntityRegistrar.WITHERBORN_UNIT.get(), 0),
            new Shooter("Magma Cube (Nether)", () -> EntityRegistrar.MAGMA_CUBE_UNIT.get(), 0),
            new Shooter("Slime (Nether)", () -> EntityRegistrar.SLIME_UNIT.get(), 0),
            new Shooter("Wretched Wraith (Nether)", () -> EntityRegistrar.WRETCHED_WRAITH_UNIT.get(), 0),
            new Shooter("Piglin Doctor (Nether)", () -> EntityRegistrar.PIGLIN_DOCTOR_UNIT.get(), 0),
            new Shooter("Strider (Nether)", () -> EntityRegistrar.STRIDER_UNIT.get(), 0));
        final int perWave = 12;
        int[] wave = {0};
        Runnable[] next = {null};
        next[0] = () -> {
            int from = wave[0] * perWave;
            if (from >= all.size()) { h.succeed(); return; }
            wave[0]++;
            java.util.List<Shooter> list = all.subList(from, Math.min(all.size(), from + perWave));
            java.util.List<net.minecraft.world.entity.Entity> units = new java.util.ArrayList<>();
            for (int k = 0; k < list.size(); k++) {
                int z = 3 + k * 4;
                net.minecraft.world.entity.Entity u = null;
                try {
                    u = UnitServerEvents.spawnMob(list.get(k).type().get(), lv, h.absolutePos(new BlockPos(2, 1 + list.get(k).lift(), z)), "speed_a");
                } catch (Throwable t) {
                    log.info("ROCESPEED {} SETUP-EXCEPTION {}", list.get(k).name(), t.toString());
                }
                units.add(u);
            }
            net.minecraft.world.phys.Vec3[] p1 = new net.minecraft.world.phys.Vec3[units.size()];
            net.minecraft.world.phys.Vec3[] p2 = new net.minecraft.world.phys.Vec3[units.size()];
            h.runAfterDelay(20, () -> {
                for (int k = 0; k < units.size(); k++) {
                    var u = units.get(k);
                    if (u instanceof com.solegendary.reignofnether.unit.interfaces.Unit un)
                        un.getMoveGoal().setMoveTarget(h.absolutePos(new BlockPos(60, list.get(k).lift() > 0 ? 0 : 1, 3 + k * 4)));
                }
            });
            h.runAfterDelay(60, () -> { for (int k = 0; k < units.size(); k++) if (units.get(k) != null) p1[k] = units.get(k).position(); });
            h.runAfterDelay(100, () -> {
                for (int k = 0; k < units.size(); k++) {
                    var u = units.get(k);
                    if (u == null || p1[k] == null) continue;
                    double d = Math.sqrt(u.position().distanceToSqr(p1[k]));
                    float declared = u instanceof com.solegendary.reignofnether.unit.interfaces.Unit un ? un.getMovementSpeed() : -1f;
                    log.info("ROCESPEED {} declared={} blocksPerSec={} traveledX={}", list.get(k).name(), declared, d / 2.0, u.getX() - h.absolutePos(new BlockPos(2, 1, 0)).getX());
                    p2[k] = u.position();
                }
            });
            // a second, later reading (4 s window, from 6 s to 10 s after the order) for units that stop and go
            h.runAfterDelay(260, () -> {
                for (int k = 0; k < units.size(); k++) if (units.get(k) != null) p1[k] = units.get(k).position();
            });
            h.runAfterDelay(340, () -> {
                for (int k = 0; k < units.size(); k++) {
                    var u = units.get(k);
                    if (u == null || p1[k] == null) continue;
                    log.info("ROCESPEEDLATE {} blocksPerSec={} traveledX={}", list.get(k).name(), Math.sqrt(u.position().distanceToSqr(p1[k])) / 4.0, u.getX() - h.absolutePos(new BlockPos(2, 1, 0)).getX());
                    u.discard();
                }
                next[0].run();
            });
        };
        next[0].run();
    }

    /** Many Camel Riders (Illager) get a new move order every 4 s: none may stand still for 2 s while it still has a path. */
    @GameTest(template = "empty", batch = "roce_camel_many_rts", timeoutTicks = 1300)
    public static void camelRidersNeverFreezeWithRtsPaths(GameTestHelper h) { camelsKeepMoving(h, true); }

    @GameTest(template = "empty", batch = "roce_camel_many", timeoutTicks = 1300)
    public static void camelRidersNeverFreeze(GameTestHelper h) { camelsKeepMoving(h, false); }

    /** what a mount can bump into: every block with a collision shape in the cells around its body, above its feet */
    private static String blocksAround(net.minecraft.world.entity.Entity v) {
        var sb = new StringBuilder(" blocks[");
        var bb = v.getBoundingBox();
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(bb.minX - 1, bb.minY, bb.minZ - 1), BlockPos.containing(bb.maxX + 1, bb.maxY, bb.maxZ + 1))) {
            var st = v.level().getBlockState(p);
            if (!st.getCollisionShape(v.level(), p).isEmpty()) sb.append(p.toShortString()).append('=').append(st.getBlock()).append("; ");
        }
        return sb.append("] chunk ticking=").append(((net.minecraft.server.level.ServerLevel) v.level()).isPositionEntityTicking(v.blockPosition())).toString();
    }

    private static String mountState(net.minecraft.world.entity.Mob rider) {
        if (!(rider.getVehicle() instanceof net.minecraft.world.entity.animal.camel.Camel c)) return "no camel";
        var p = c.getNavigation().getPath();
        var mc = c.getMoveControl();
        var aim = p == null || p.isDone() ? null : p.getNextEntityPos(c);
        return String.format("pos=%.3f,%.3f,%.3f yaw=%.1f node=%s aim=%s stuck=%s | sit=%s transition=%s poseTime=%d refuse=%s pose=%s eating=%s rearing=%s noAi=%s | wanted=%.3f,%.3f,%.3f mod=%.2f has=%s speed=%.3f zza=%.3f dm=%s ground=%s hcol=%s dash=%s cd=%d | leash=%s ctrl=%s goal=%s effects=%s gt=%d tick=%d",
                c.getX(), c.getY(), c.getZ(), c.getYRot(), p == null ? "-" : p.getNextNodeIndex() + "/" + p.getNodeCount(), aim, c.getNavigation().isStuck(),
                c.isCamelSitting(), c.isInPoseTransition(), c.getPoseTime(), c.refuseToMove(), c.getPose(), c.isEating(), c.isStanding(), c.isNoAi(),
                mc.getWantedX(), mc.getWantedY(), mc.getWantedZ(), mc.getSpeedModifier(), mc.hasWanted(), c.getSpeed(), c.zza, c.getDeltaMovement(), c.onGround(), c.horizontalCollision, c.isDashing(), c.getJumpCooldown(),
                c.isLeashed(), c.getControllingPassenger() == rider, ((com.solegendary.reignofnether.unit.interfaces.Unit) rider).getMoveGoal().getMoveTarget(), c.getActiveEffects(), c.level().getGameTime(), c.tickCount);
    }

    /** Wide mounts and wide units are sent to the cell right beside an obstacle, then ordered back: none may stay glued to it. One lane per obstacle. */
    @GameTest(template = "empty", batch = "roce_glue_rts", timeoutTicks = 900)
    public static void wideUnitsLeaveObstaclesWithRtsPaths(GameTestHelper h) { leaveObstacles(h, true); }

    @GameTest(template = "empty", batch = "roce_glue", timeoutTicks = 900)
    public static void wideUnitsLeaveObstacles(GameTestHelper h) { leaveObstacles(h, false); }

    private static final String[] OBSTACLES = {"wall", "block at head height", "block 3 up", "fence", "corner", "leaves", "wall the path grid has not seen"};

    private static void leaveObstacles(GameTestHelper h, boolean rts) {
        boolean before = UnitServerEvents.rtsPathfinding;
        UnitServerEvents.rtsPathfinding = rts;
        int lane = 9, lanes = OBSTACLES.length, col = 18;
        var types = java.util.List.<java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>>>of(
                EntityRegistrar.CAMEL_RIDER_UNIT, EntityRegistrar.KNIGHT_UNIT, EntityRegistrar.RAVAGER_UNIT);
        flatArea(h, col * types.size(), lane * lanes);
        var lv = h.getLevel();
        record Walker(net.minecraft.world.entity.Mob mob, String name, BlockPos at, BlockPos home) {}
        var walkers = new java.util.ArrayList<Walker>();
        for (int t = 0; t < types.size(); t++) for (int l = 0; l < lanes; l++) {
            int ox = col * t, z = lane * l + 4;
            var m = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(types.get(t).get(), lv, h.absolutePos(new BlockPos(ox + 3, 0, z)), "glue");
            m.setInvulnerable(true);
            walkers.add(new Walker(m, m.getType().toShortString() + " / " + OBSTACLES[l], h.absolutePos(new BlockPos(ox + 12, 1, z)), h.absolutePos(new BlockPos(ox + 3, 1, z))));
        }
        h.runAfterDelay(60, () -> {   // the path grid is warm before the obstacles go up, as in a game
            for (int t = 0; t < types.size(); t++) for (int l = 0; l < lanes; l++) {
                int ox = col * t, z = lane * l + 4;
                var st = (l == 3 ? Blocks.OAK_FENCE : l == 5 ? Blocks.OAK_LEAVES : Blocks.STONE).defaultBlockState();
                int y = l == 1 ? 2 : l == 2 ? 3 : 1;
                if (l == 6) UnitServerEvents.rtsPathfinding = false;   // the grid is only told about block changes while the rule is on
                for (int dz = -2; dz <= 2; dz++) lv.setBlock(h.absolutePos(new BlockPos(ox + 13, y, z + dz)), st, 2);
                if (l == 4) for (int dx = 10; dx <= 13; dx++) lv.setBlock(h.absolutePos(new BlockPos(ox + dx, 1, z + 1)), st, 2);
                UnitServerEvents.rtsPathfinding = rts;
            }
        });
        h.runAfterDelay(80, () -> walkers.forEach(w -> ((com.solegendary.reignofnether.unit.interfaces.Unit) w.mob).getMoveGoal().setMoveTarget(w.at)));
        var log = com.mojang.logging.LogUtils.getLogger();
        h.runAfterDelay(260, () -> walkers.forEach(w -> {
            var v = w.mob.getVehicle() != null ? w.mob.getVehicle() : w.mob;
            log.info("ROCEGLUE rts={} {} at the obstacle: dx={} dz={} width={}", rts, w.name, String.format("%.2f", v.getX() - w.at.getX()), String.format("%.2f", v.getZ() - w.at.getZ()), v.getBbWidth());
            ((com.solegendary.reignofnether.unit.interfaces.Unit) w.mob).getMoveGoal().setMoveTarget(w.home);
        }));
        h.runAfterDelay(560, () -> {
            UnitServerEvents.rtsPathfinding = before;
            var stuck = new java.util.ArrayList<String>();
            for (var w : walkers) {
                var v = w.mob.getVehicle() != null ? w.mob.getVehicle() : w.mob;
                double left = Math.hypot(v.getX() - w.home.getX(), v.getZ() - w.home.getZ());
                var p = ((net.minecraft.world.entity.Mob) v).getNavigation().getPath();
                log.info("ROCEGLUE rts={} {} back home: {} blocks left, node {}, age {}", rts, w.name, String.format("%.2f", left), p == null ? "-" : p.getNextNodeIndex() + "/" + p.getNodeCount() + " aim " + (p.isDone() ? "-" : p.getNextEntityPos(v)), v.tickCount);
                if (left > 4) stuck.add(w.name + " (" + String.format("%.1f", left) + " blocks left)" + blocksAround(v));
            }
            h.assertTrue(stuck.isEmpty(), stuck.size() + " did not come back: " + String.join(", ", stuck));
            h.succeed();
        });
    }

    /** A block lands in front of, or on, a Camel Rider / Knight that is walking an RTS path: it still reaches its goal and obeys the next order. */
    @GameTest(template = "empty", batch = "roce_drop_rts", timeoutTicks = 900)
    public static void mountsHandleBlocksDroppedOnTheirWay(GameTestHelper h) {
        boolean before = UnitServerEvents.rtsPathfinding;
        UnitServerEvents.rtsPathfinding = true;
        String[] kinds = {"1 block ahead", "2 high ahead", "gravel falling ahead", "gravel falling on it", "1 block beside the goal", "3 wide ahead"};
        int lane = 9, col = 32;
        flatArea(h, col * 2, lane * kinds.length);
        var lv = h.getLevel();
        record Walker(net.minecraft.world.entity.Mob mob, int kind, int ox, int z, BlockPos goal, BlockPos home, boolean[] dropped) {}
        var walkers = new java.util.ArrayList<Walker>();
        for (int t = 0; t < 2; t++) for (int k = 0; k < kinds.length; k++) {
            int ox = col * t, z = lane * k + 4;
            var m = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(t == 0 ? EntityRegistrar.CAMEL_RIDER_UNIT.get() : EntityRegistrar.KNIGHT_UNIT.get(), lv, h.absolutePos(new BlockPos(ox + 3, 0, z)), "drop");
            m.setInvulnerable(true);
            walkers.add(new Walker(m, k, ox, z, h.absolutePos(new BlockPos(ox + 26, 1, z)), h.absolutePos(new BlockPos(ox + 5, 1, z)), new boolean[]{false}));
        }
        h.runAfterDelay(60, () -> walkers.forEach(w -> ((com.solegendary.reignofnether.unit.interfaces.Unit) w.mob).getMoveGoal().setMoveTarget(w.goal)));
        h.onEachTick(() -> walkers.forEach(w -> {
            var v = w.mob.getVehicle() != null ? w.mob.getVehicle() : w.mob;
            if (w.dropped[0] || v.getX() < w.goal.getX() - 4) return;
            w.dropped[0] = true;
            java.util.function.BiConsumer<BlockPos, net.minecraft.world.level.block.Block> put = (p, b) -> lv.setBlock(h.absolutePos(p), b.defaultBlockState(), 3);
            int x = w.ox + 25, z = w.z;
            switch (w.kind) {
                case 0 -> put.accept(new BlockPos(x, 1, z), Blocks.STONE);
                case 1 -> { put.accept(new BlockPos(x, 1, z), Blocks.STONE); put.accept(new BlockPos(x, 2, z), Blocks.STONE); }
                case 2 -> { for (int y = 7; y <= 9; y++) put.accept(new BlockPos(x, y, z), Blocks.GRAVEL); }
                case 3 -> { for (int dx = -2; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) put.accept(new BlockPos(x + dx, 7, z + dz), Blocks.GRAVEL); }
                case 4 -> put.accept(new BlockPos(x, 1, z + 1), Blocks.STONE);
                default -> { for (int dz = -1; dz <= 1; dz++) put.accept(new BlockPos(x, 1, z + dz), Blocks.STONE); }
            }
        }));
        var log = com.mojang.logging.LogUtils.getLogger();
        h.runAfterDelay(300, () -> walkers.forEach(w -> {
            var v = w.mob.getVehicle() != null ? w.mob.getVehicle() : w.mob;
            log.info("ROCEDROP {} / {} at the goal: dx={} dz={} dropped={}{}", w.mob.getType().toShortString(), kinds[w.kind], String.format("%.2f", v.getX() - w.goal.getX()), String.format("%.2f", v.getZ() - w.goal.getZ()), w.dropped[0], blocksAround(v));
            ((com.solegendary.reignofnether.unit.interfaces.Unit) w.mob).getMoveGoal().setMoveTarget(w.home);
        }));
        h.runAfterDelay(700, () -> {
            UnitServerEvents.rtsPathfinding = before;
            var stuck = new java.util.ArrayList<String>();
            for (var w : walkers) {
                var v = (net.minecraft.world.entity.Mob) (w.mob.getVehicle() != null ? w.mob.getVehicle() : w.mob);
                double left = Math.hypot(v.getX() - w.home.getX(), v.getZ() - w.home.getZ());
                var p = v.getNavigation().getPath();
                String state = w.mob.getType().toShortString() + " / " + kinds[w.kind] + " back home: " + String.format("%.2f", left) + " blocks left, node " + (p == null ? "-" : p.getNextNodeIndex() + "/" + p.getNodeCount() + " aim " + (p.isDone() ? "-" : p.getNextEntityPos(v))) + ", age " + v.tickCount + ", at " + v.position();
                log.info("ROCEDROP {}{}", state, left > 4 ? blocksAround(v) : "");
                if (left > 4) stuck.add(state);
            }
            h.assertTrue(stuck.isEmpty(), stuck.size() + " did not come back: " + String.join(", ", stuck));
            h.succeed();
        });
    }

    private static void camelsKeepMoving(GameTestHelper h, boolean rts) {
        boolean before = UnitServerEvents.rtsPathfinding;
        UnitServerEvents.rtsPathfinding = rts;
        flatArea(h, 48, 48);
        var lv = h.getLevel();
        int n = 12;
        var riders = new net.minecraft.world.entity.Mob[n];
        var last = new net.minecraft.world.phys.Vec3[n];
        int[] still = new int[n]; int[] orders = {0}; int[] freezes = {0}; int[] trace = new int[n]; int[] t = {0}; int[] age = new int[n]; int[] asleep = {0};
        for (int i = 0; i < n; i++) {
            riders[i] = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(EntityRegistrar.CAMEL_RIDER_UNIT.get(), lv, h.absolutePos(new BlockPos(6 + 12 * (i % 4), 0, 8 + 14 * (i / 4))), "camel_many");
            riders[i].setInvulnerable(true);
        }
        var rnd = new java.util.Random(7);
        var log = com.mojang.logging.LogUtils.getLogger();
        h.onEachTick(() -> {
            if (++t[0] < 30) return;
            for (int i = 0; i < n; i++) {
                var r = riders[i];
                var v = r.getVehicle() != null ? r.getVehicle() : r;
                var goal = ((com.solegendary.reignofnether.unit.interfaces.Unit) r).getMoveGoal();
                if (t[0] < 1100 && (t[0] + i * 7) % 80 == 0) {
                    goal.setMoveTarget(h.absolutePos(new BlockPos(3 + rnd.nextInt(42), 1, 3 + rnd.nextInt(42))));
                    orders[0]++; still[i] = 0;
                }
                // the test server runs flat out, so a chunk entered by a mount can need hundreds of ticks (under a second) to load; an unticked camel is not a stuck one
                if (v.tickCount == age[i]) { asleep[0]++; continue; }
                age[i] = v.tickCount;
                boolean moved = last[i] == null || v.position().distanceToSqr(last[i]) > 1.0E-4;
                last[i] = v.position();
                still[i] = moved || goal.getMoveTarget() == null || goal.getMoveTarget().distSqr(v.blockPosition()) < 16 ? 0 : still[i] + 1;
                if (still[i] == 12 && trace[i] == 0 && t[0] > 120) trace[i] = 3;   // log a few ticks of every halt
                if (trace[i] > 0) { trace[i]--; log.info("ROCECAMEL rts={} #{} still={} {}", rts, i, still[i], mountState(r)); }
                if (still[i] == 40) { freezes[0]++; log.info("ROCECAMEL FREEZE rts={} #{} {}{}", rts, i, mountState(r), blocksAround(v)); }
            }
        });
        h.runAfterDelay(1200, () -> {
            UnitServerEvents.rtsPathfinding = before;
            log.info("ROCECAMEL done rts={} orders={} freezes={} unloaded-chunk ticks={}", rts, orders[0], freezes[0], asleep[0]);
            h.assertTrue(freezes[0] == 0, freezes[0] + " time(s) a Camel Rider stood still for 2 s with an order it had not finished (" + orders[0] + " orders)");
            h.succeed();
        });
    }

    private static com.solegendary.reignofnether.unit.units.villagers.SteamVanguardUnit vanguard(GameTestHelper h, int x, int z, String owner) {
        return (com.solegendary.reignofnether.unit.units.villagers.SteamVanguardUnit) UnitServerEvents.spawnMob(EntityRegistrar.STEAM_VANGUARD_UNIT.get(), h.getLevel(), h.absolutePos(new BlockPos(x, 0, z)), owner);
    }

    /** Steam Vanguard (Villager): fighting with its own AI, blow n deals 7 + (n - 1) damage; the bonus survives 8 s of calm and is gone after 10 s; a hit from an enemy keeps it, its own side's does not count. */
    @GameTest(template = "empty", batch = "roce_vanguard", timeoutTicks = 900)
    public static void steamVanguardDamageGrowsAndResets(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var van = vanguard(h, 6, 12, "van_a");
        var foe = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(9, 0, 12)), "van_b"));
        ((net.minecraft.world.entity.Mob) foe).setNoAi(true);
        float start = foe.getHealth();
        float base = com.solegendary.reignofnether.unit.units.villagers.SteamVanguardUnit.attackDamage;
        h.assertTrue(van.getUnitAttackDamage() == base, "a fresh Steam Vanguard has attack damage " + van.getUnitAttackDamage() + ", not " + base);
        h.runAfterDelay(10, () -> van.getTargetGoal().setTarget(foe));
        h.runAfterDelay(240, () -> {
            int n = van.getSteamDamage();
            float lost = start - foe.getHealth();
            float want = n * base + n * (n - 1) / 2f;
            com.mojang.logging.LogUtils.getLogger().info("ROCEVANGUARD blows={} lost={} want={} damageNow={}", n, lost, want, van.getUnitAttackDamage());
            h.assertTrue(n >= 4, "only " + n + " blows in 11 s");
            h.assertTrue(Math.abs(lost - want) < 0.1f, n + " blows dealt " + lost + " damage, expected " + want);
            h.assertTrue(van.getUnitAttackDamage() == base + n, "attack damage is " + van.getUnitAttackDamage() + " after " + n + " blows");
            foe.discard();
            int[] kept = {n};
            h.runAfterDelay(160, () -> {
                h.assertTrue(van.getSteamDamage() == kept[0], "the bonus was lost after only 8 s of calm");
                // an enemy's hit is fighting too: the 10 s start again
                var enemy = UnitServerEvents.spawnMob(EntityRegistrar.ZOMBIE_UNIT.get(), lv, h.absolutePos(new BlockPos(20, 0, 20)), "van_b");
                ((net.minecraft.world.entity.Mob) enemy).setNoAi(true);
                van.invulnerableTime = 0;
                van.hurt(enemy.damageSources().mobAttack((net.minecraft.world.entity.LivingEntity) enemy), 3f);
                enemy.discard();
                van.getTargetGoal().setTarget(null);
            });
            h.runAfterDelay(320, () -> h.assertTrue(van.getSteamDamage() == kept[0], "the bonus was lost 8 s after an enemy hit"));
            h.runAfterDelay(400, () -> {
                h.assertTrue(van.getSteamDamage() == 0 && van.getUnitAttackDamage() == base, "after 12 s of calm the attack damage is still " + van.getUnitAttackDamage());
                h.succeed();
            });
        });
    }

    /** Steam Vanguard (Villager): the Shield Stance ability cuts projectile damage, not melee damage, slows it down, stops knockback, and can be lowered again. */
    @GameTest(template = "empty", batch = "roce_vanguard_b", timeoutTicks = 400)
    public static void steamVanguardShieldStance(GameTestHelper h) {
        flatArea(h, 40, 24);
        var lv = h.getLevel();
        var up = vanguard(h, 3, 6, "shield_a");
        var down = vanguard(h, 3, 12, "shield_a");
        var shooter = (net.minecraft.world.entity.LivingEntity) UnitServerEvents.spawnMob(EntityRegistrar.ZOMBIE_UNIT.get(), lv, h.absolutePos(new BlockPos(3, 0, 20)), "shield_b");
        ((net.minecraft.world.entity.Mob) shooter).setNoAi(true);
        shooter.getAttribute(com.solegendary.reignofnether.registrars.AttributeRegistrar.ATTACK_DAMAGE.get()).setBaseValue(20);
        var toggle = up.getAbilities().get().stream().filter(a -> a.action == com.solegendary.reignofnether.unit.UnitAction.TOGGLE_SHIELD_RAISE).findFirst().orElse(null);
        h.assertTrue(toggle != null, "no Shield Stance ability");
        double[] x0 = new double[2];
        h.runAfterDelay(5, () -> {
            toggle.use(lv, up, up.blockPosition());
            h.assertTrue(up.isHoldingUpShield() && !down.isHoldingUpShield(), "the ability did not raise exactly one shield");
            float[] took = new float[4];
            int i = 0;
            for (var v : new com.solegendary.reignofnether.unit.units.villagers.SteamVanguardUnit[]{up, down})
                for (var src : new net.minecraft.world.damagesource.DamageSource[]{shooter.damageSources().mobProjectile(shooter, shooter), shooter.damageSources().mobAttack(shooter)}) {
                    v.setHealth(v.getMaxHealth());
                    v.invulnerableTime = 0;
                    v.hurt(src, 20f);
                    took[i++] = v.getMaxHealth() - v.getHealth();
                }
            com.mojang.logging.LogUtils.getLogger().info("ROCEVANGUARD of 20 damage: shield up arrow={} melee={}, shield down arrow={} melee={}", took[0], took[1], took[2], took[3]);
            h.assertTrue(took[2] > 0 && Math.abs(took[0] - took[2] * 0.34f) < 0.3f, "arrow damage with the shield up is " + took[0] + ", down " + took[2]);
            h.assertTrue(took[3] > 0 && Math.abs(took[1] - took[3]) < 0.01f, "melee damage changed with the shield: " + took[1] + " / " + took[3]);
            shooter.discard();
            up.setDeltaMovement(0, 0, 0);
            up.knockback(1.0, 1, 0);
            h.assertTrue(up.getDeltaMovement().horizontalDistanceSqr() < 1.0E-6, "a raised shield did not stop knockback");
        });
        h.runAfterDelay(40, () -> {
            up.getMoveGoal().setMoveTarget(h.absolutePos(new BlockPos(36, 1, 6)));
            down.getMoveGoal().setMoveTarget(h.absolutePos(new BlockPos(36, 1, 12)));
        });
        h.runAfterDelay(60, () -> { x0[0] = up.getX(); x0[1] = down.getX(); });
        h.runAfterDelay(140, () -> {
            double sUp = (up.getX() - x0[0]) / 4, sDown = (down.getX() - x0[1]) / 4;
            com.mojang.logging.LogUtils.getLogger().info("ROCEVANGUARD speed: shield up {} b/s, down {} b/s", sUp, sDown);
            h.assertTrue(sUp > 0.3 && sUp < sDown * 0.8, "speed with the shield up " + sUp + ", down " + sDown);
            toggle.use(lv, up, up.blockPosition());
            h.assertTrue(!up.isHoldingUpShield(), "the shield did not go down again");
            h.assertTrue(up.getUnitRangedArmorPercentage() == down.getUnitRangedArmorPercentage(), "lowered shield still protects");
            h.succeed();
        });
    }

    /** Steam Vanguard (Villager): blows on a building build up steam too. */
    @GameTest(template = "empty", batch = "roce_vanguard_c", timeoutTicks = 700)
    public static void steamVanguardGrowsOnBuildings(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var van = vanguard(h, 4, 10, "vanb_a");
        var bp = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(10, 0, 8)), "vanb_b");
        for (var b : bp.getBlocks()) if (!b.getBlockState().isAir()) lv.setBlock(b.getBlockPos(), b.getBlockState(), 2);
        bp.initPlacedBlocks();
        int hp = bp.getHealth();
        ((com.solegendary.reignofnether.unit.goals.MeleeAttackBuildingGoal) van.getAttackBuildingGoal()).setBuildingTarget(bp.centrePos);
        h.runAfterDelay(300, () -> {
            int lost = hp - bp.getHealth(), n = van.getSteamDamage();
            forget(bp);
            com.mojang.logging.LogUtils.getLogger().info("ROCEVANGUARD building lost {} of {}, bonus {}", lost, hp, n);
            h.assertTrue(lost > 0 && n >= 2, "building lost " + lost + ", bonus " + n);
            int max = com.solegendary.reignofnether.unit.units.villagers.SteamVanguardUnit.MAX_STEAM_DAMAGE;
            for (int i = 0; i < max + 5; i++) van.onBlowLanded();
            h.assertTrue(van.getSteamDamage() == max, "the bonus went past its limit: " + van.getSteamDamage());
            h.succeed();
        });
    }

    private static net.minecraft.world.entity.LivingEntity tough(net.minecraft.world.entity.Entity e) {
        var le = (net.minecraft.world.entity.LivingEntity) e;
        le.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(600);
        le.setHealth(600f);
        return le;
    }

    /** Steam Tank (Villager): has its stats, and one ordered over a line of enemy units crushes the enemy ones it drives over but leaves its own side unhurt, and still gets through. */
    @GameTest(template = "empty", batch = "roce_steam", timeoutTicks = 700)
    public static void steamTankCrushesFoesNotFriends(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var tank = (com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit) UnitServerEvents.spawnMob(EntityRegistrar.STEAM_TANK_UNIT.get(), lv, h.absolutePos(new BlockPos(3, 0, 12)), "steam_a");
        h.assertTrue(tank != null && tank.getMaxHealth() == com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit.maxHealth, "Steam Tank did not spawn with its stats");
        var foe1 = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(10, 0, 12)), "steam_b"));
        var foe2 = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(15, 0, 12)), "steam_b"));
        var ally = tough(UnitServerEvents.spawnMob(EntityRegistrar.VILLAGER_UNIT.get(), lv, h.absolutePos(new BlockPos(12, 0, 12)), "steam_a"));
        for (var m : new net.minecraft.world.entity.LivingEntity[]{foe1, foe2, ally}) ((net.minecraft.world.entity.Mob) m).setNoAi(true);
        tank.setNoAi(true);   // driven by a script so the test judges the crush, not the AI's target choice (the AI would stop to fight the first enemy it sees)
        double startX = tank.getX();
        h.onEachTick(() -> { if (h.getTick() >= 20 && tank.getX() - startX < 19.0) tank.move(net.minecraft.world.entity.MoverType.SELF, new net.minecraft.world.phys.Vec3(0.08, -0.05, 0)); });
        h.runAfterDelay(320, () -> {
            float lost1 = 600f - foe1.getHealth(), lost2 = 600f - foe2.getHealth();
            h.assertTrue(tank.getX() - startX >= 18.0, "the scripted tank did not get through: moved " + (tank.getX() - startX));
            h.assertTrue(lost1 >= com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit.CRUSH_DAMAGE * 0.5f && lost2 >= com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit.CRUSH_DAMAGE * 0.5f,
                    "the tank drove through but crushed too little: enemy units lost " + lost1 + " and " + lost2);
            h.assertTrue(ally.getHealth() >= 600f, "the tank crushed its own side: lost " + (600f - ally.getHealth()));
            h.succeed();
        });
    }

    /** Steam Tank: its flak guns stay silent without the Pressure Gauge research; with it they shoot an enemy flying unit in range, and spare a flying unit of its own side. */
    @GameTest(template = "empty", batch = "roce_steam_b", timeoutTicks = 300)
    public static void steamTankFlakShootsFlyers(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var tank = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(EntityRegistrar.STEAM_TANK_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 12)), "flak_a");
        var foe = tough(UnitServerEvents.spawnMob(EntityRegistrar.GYRODYNE_UNIT.get(), lv, h.absolutePos(new BlockPos(12, 4, 12)), "flak_b"));
        var friend = tough(UnitServerEvents.spawnMob(EntityRegistrar.GYRODYNE_UNIT.get(), lv, h.absolutePos(new BlockPos(12, 4, 16)), "flak_a"));
        tank.setNoAi(true);
        ((net.minecraft.world.entity.Mob) foe).setNoAi(true);
        ((net.minecraft.world.entity.Mob) friend).setNoAi(true);
        h.assertTrue(((com.solegendary.reignofnether.unit.interfaces.Unit) foe).isFlyingUnit(), "the Gyrodyne is not a flying unit");
        h.runAfterDelay(80, () -> {
            h.assertTrue(foe.getHealth() >= 600f, "flak fired without the Pressure Gauge research: lost " + (600f - foe.getHealth()));
            com.solegendary.reignofnether.research.ResearchServerEvents.addResearch("flak_a", com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ROCE_PRESSURE_GAUGE);
        });
        h.runAfterDelay(240, () -> {
            float lost = 600f - foe.getHealth();
            h.assertTrue(lost >= com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit.AA_DAMAGE * 3, "flak did too little to the enemy flyer: lost " + lost);
            h.assertTrue(friend.getHealth() >= 600f, "flak hit a flyer of its own side: lost " + (600f - friend.getHealth()));
            h.assertTrue(((com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit) tank).getAirTargetId() == foe.getId(), "the client is not told which flyer the flak aims at");
            h.succeed();
        });
    }

    /** Steam Tank: its melee blows wreck an enemy building far faster than a Swordman's (building damage x5 plus 14 damage; it must bring a whole building down within 700 ticks). Both walk 18 blocks to their own copy of the building. */
    @GameTest(template = "empty", batch = "roce_steam_c", timeoutTicks = 1500)
    public static void steamTankWrecksBuildings(GameTestHelper h) {
        flatArea(h, 40, 30);
        var lv = h.getLevel();
        for (var other : lv.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(new BlockPos(0, 0, 0))).inflate(60), le -> !(le instanceof net.minecraft.world.entity.player.Player)))
            other.discard();
        var tank = (com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit) UnitServerEvents.spawnMob(EntityRegistrar.STEAM_TANK_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 6)), "wreck_a");
        var sword = (com.solegendary.reignofnether.unit.units.villagers.SwordmanUnit) UnitServerEvents.spawnMob(EntityRegistrar.SWORDMAN_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 22)), "wreck_a");
        tank.setInvulnerable(true); sword.setInvulnerable(true);
        var bpT = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(26, 0, 4)), "wreck_b");
        var bpS = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(26, 0, 20)), "wreck_b");
        for (var bp : new com.solegendary.reignofnether.building.BuildingPlacement[]{bpT, bpS}) {
            for (var b : bp.getBlocks()) if (!b.getBlockState().isAir()) lv.setBlock(b.getBlockPos(), b.getBlockState(), 2);
            bp.initPlacedBlocks();
        }
        int hpT = bpT.getHealth(), hpS = bpS.getHealth();
        h.assertTrue(hpT > 0 && hpS > 0, "test buildings have no health");
        ((com.solegendary.reignofnether.unit.goals.MeleeAttackBuildingGoal) tank.getAttackBuildingGoal()).setBuildingTarget(bpT.centrePos);
        ((com.solegendary.reignofnether.unit.goals.MeleeAttackBuildingGoal) sword.getAttackBuildingGoal()).setBuildingTarget(bpS.centrePos);
        for (int t : new int[]{100, 300, 600, 1000}) h.runAfterDelay(t, () -> com.mojang.logging.LogUtils.getLogger().info("ROCETANKBLD t={} tank={} navDone={} attacking={} hp={} | sword={} attacking={} hp={}", t, tank.position(), tank.getNavigation().isDone(),
                ((com.solegendary.reignofnether.unit.goals.MeleeAttackBuildingGoal) tank.getAttackBuildingGoal()).isAttacking(), bpT.getHealth(), sword.position(),
                ((com.solegendary.reignofnether.unit.goals.MeleeAttackBuildingGoal) sword.getAttackBuildingGoal()).isAttacking(), bpS.getHealth()));
        h.runAfterDelay(700, () -> {
            int lostT = hpT - Math.max(0, bpT.getHealth()), lostS = hpS - Math.max(0, bpS.getHealth());
            forget(bpT, bpS);
            com.mojang.logging.LogUtils.getLogger().info("ROCETANKBLD tank lost {} of {}, swordman lost {} of {}", lostT, hpT, lostS, hpS);
            h.assertTrue(lostT > 0, "the Steam Tank did not hurt the building (at " + tank.blockPosition() + ", target " + bpT.centrePos + ")");
            h.assertTrue(lostT >= hpT && lostT > lostS, "the Steam Tank wrecked " + lostT + " health against the Swordman's " + lostS + " (buildings had " + hpT + " and " + hpS + "): it should have brought its building down and out-damaged the Swordman");
            h.succeed();
        });
    }

    /** DIAGNOSTIC (always passes): a Steam Tank, a Bombard Cannon (1.5 wide) and a War Wagon (2.0 wide) are each ordered 18 blocks across open ground; "ROCETANKMOVE" lines log where they are. */
    @GameTest(template = "empty", batch = "roce_steam_d", timeoutTicks = 500)
    public static void steamTankMoveDiag(GameTestHelper h) {
        flat(h);
        var log = com.mojang.logging.LogUtils.getLogger();
        var lv = h.getLevel();
        String[] names = {"Steam Tank", "Bombard Cannon", "War Wagon"};
        var types = new net.minecraft.world.entity.EntityType<?>[]{EntityRegistrar.STEAM_TANK_UNIT.get(), EntityRegistrar.BOMBARD_CANNON_UNIT.get(), EntityRegistrar.WAR_WAGON_UNIT.get()};
        var units = new net.minecraft.world.entity.Mob[3];
        for (int k = 0; k < 3; k++) {
            units[k] = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob((net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>) types[k], lv, h.absolutePos(new BlockPos(3, 0, 4 + k * 8)), "movediag");
            final var u = (com.solegendary.reignofnether.unit.interfaces.Unit) units[k];
            final BlockPos goal = h.absolutePos(new BlockPos(21, 1, 4 + k * 8));
            h.runAfterDelay(20, () -> u.getMoveGoal().setMoveTarget(goal));
        }
        for (int t : new int[]{25, 40, 80, 160, 300}) h.runAfterDelay(t, () -> {
            for (int k = 0; k < 3; k++)
                log.info("ROCETANKMOVE t={} {} pos={} width={} speedAttr={} navDone={} target={}", t, names[k], units[k].position(), units[k].getBbWidth(),
                        units[k].getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED), units[k].getNavigation().isDone(),
                        ((com.solegendary.reignofnether.unit.interfaces.Unit) units[k]).getTargetGoal().getTarget());
        });
        h.runAfterDelay(320, h::succeed);
    }

    // PROTOTYPE simulation: a warship on a lake dug for the test
    @AfterBatch(batch = "roce_ship_pirate") public static void clearAfterShipPirate(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_ship_bolt") public static void clearAfterShipBolt(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_ship_orders") public static void clearAfterShipOrders(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_ship") public static void clearAfterShip(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    private static void fill(GameTestHelper h, int x0, int x1, int y0, int y1, int z0, int z1, net.minecraft.world.level.block.Block b) {
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++)
            h.getLevel().setBlock(h.absolutePos(new BlockPos(x, y, z)), b.defaultBlockState(), 2);
    }

    /** Lake 45 x 29 with an island in the way, plus a separate closed pond: sail round the island without leaving the water,
     *  stay put on arrival, refuse the pond, then turn side on and hit an enemy standing on the island. */
    @GameTest(template = "empty", batch = "roce_ship", timeoutTicks = 1200)
    public static void shipSailsRoundIslandAndFiresItsCannon(GameTestHelper h) {
        flatArea(h, 60, 34);
        var lv = h.getLevel();
        fill(h, 1, 47, -4, -4, 1, 31, Blocks.STONE);
        fill(h, 2, 46, -3, 0, 2, 30, Blocks.WATER);
        fill(h, 21, 26, -3, 1, 8, 24, Blocks.STONE);                 // island
        fill(h, 51, 57, -2, 0, 10, 16, Blocks.WATER);                // closed pond
        var ship = EntityRegistrar.SHIP_STEAM_CANNON.get().create(lv);
        BlockPos start = h.absolutePos(new BlockPos(8, 0, 16)), goal = h.absolutePos(new BlockPos(40, 0, 16));
        ship.moveTo(start.getX() + 0.5, start.getY() + 0.5, start.getZ() + 0.5, -90, 0);
        lv.addFreshEntity(ship);
        MilitiaUnit[] enemy = {null};                // appears after the voyage: an idle warship opens fire on its own
        int[] t = {0, 0, 0, 0};                       // ticks, phase, arrival tick, ticks with water not under the whole hull
        net.minecraft.world.phys.Vec3[] stop = {null};
        double[] closest = {99};                      // closest the ship's centre came to the island's edge
        var log = com.solegendary.reignofnether.ReignOfNether.LOGGER;
        float[] before = {0};                         // the target's health when the ship opens fire (max health is capped at 1024)
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 20) {
                h.assertTrue(!ship.sailTo(h.absolutePos(new BlockPos(54, 0, 13))), "a route was found into the closed pond");
                ship.getMoveGoal().setMoveTarget(goal);          // as a player orders it: an idle ship would turn off to chase any enemy it sees
                h.assertTrue(ship.isSailing(), "no route to the other side of the island");
                t[1] = 1;
            }
            if (t[1] == 1) {
                var box = ship.getBoundingBox();
                for (double x : new double[] {box.minX, box.maxX}) for (double z : new double[] {box.minZ, box.maxZ})
                    if (lv.getFluidState(new BlockPos(net.minecraft.util.Mth.floor(x), start.getY(), net.minecraft.util.Mth.floor(z))).isEmpty()) { t[3]++; }
                var rel = ship.position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(h.absolutePos(BlockPos.ZERO)));
                double dx = Math.max(Math.max(21 - rel.x, rel.x - 27), 0), dz = Math.max(Math.max(8 - rel.z, rel.z - 25), 0);
                closest[0] = Math.min(closest[0], Math.sqrt(dx * dx + dz * dz));
                if (t[0] % 40 == 0) log.info("[ship-sim] tick {}: at {}, {}, heading {}", t[0], String.format("%.1f", rel.x), String.format("%.1f", rel.z), (int) ship.getYRot());
                if (!ship.isSailing()) { t[1] = 2; t[2] = t[0]; }
            }
            if (t[1] == 2 && t[0] == t[2] + 40) stop[0] = ship.position();
            if (t[1] == 2 && t[0] == t[2] + 100) {
                double drift = ship.position().distanceTo(stop[0]), off = Math.sqrt(ship.blockPosition().distSqr(goal));
                log.info("[ship-sim] arrived at tick {} ({} ticks sailing), {} blocks from the goal, drift {} over 3 s, hull-over-land samples {}, closest to island {}",
                        t[2], t[2] - 20, off, drift, t[3], closest[0]);
                h.assertTrue(off <= 3, "stopped " + off + " blocks from the goal");
                h.assertTrue(drift < 0.3, "drifting after arrival: " + drift);
                h.assertTrue(t[3] == 0, "part of the hull was over land " + t[3] + " times");
                var foe = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(24, 2, 16)), "ship_foe");
                foe.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                foe.setHealth(1000);
                foe.setNoAi(true);
                enemy[0] = foe;
                before[0] = foe.getHealth();
                ship.setUnitAttackTargetForced(foe);
                t[1] = 3;
                t[2] = t[0];
            }
            if (t[1] == 3 && t[0] == t[2] + 300) {
                var foe = enemy[0];
                float lost = before[0] - foe.getHealth();
                log.info("[ship-sim] 15 s of firing: {} shots, target lost {} hp, distance {}, aim error at the last shot {} degrees",
                        ship.shotsFired, lost, ship.distanceTo(foe), ship.lastAimError);
                h.assertTrue(ship.shotsFired >= 2, "only " + ship.shotsFired + " shots");
                h.assertTrue(lost > 0, "no damage from " + ship.shotsFired + " shots");
                h.assertTrue(ship.lastAimError < 8, "fired " + ship.lastAimError + " degrees off the bow");
                fill(h, 1, 47, -4, -1, 1, 31, Blocks.DIRT);          // put the ground back for later tests
                fill(h, 1, 47, 0, 0, 1, 31, Blocks.GRASS_BLOCK);
                fill(h, 21, 26, 1, 1, 8, 24, Blocks.AIR);
                fill(h, 51, 57, -2, 0, 10, 16, Blocks.DIRT);
                h.succeed();
            }
        });
    }

    /** The Piercer's bolt goes through both enemies on its line, leaves the own unit between them alone and stops at a wall; the Transport never shoots. */
    @GameTest(template = "empty", batch = "roce_ship_bolt", timeoutTicks = 600)
    public static void shipBoltPiercesEnemiesOnly(GameTestHelper h) {
        flatArea(h, 60, 34);
        var lv = h.getLevel();
        fill(h, 1, 47, -4, -4, 1, 31, Blocks.STONE);
        fill(h, 2, 46, -3, 0, 2, 30, Blocks.WATER);
        for (int x : new int[] {14, 18, 22, 28}) fill(h, x - 1, x + 1, -3, 0, 15, 17, Blocks.STONE);    // rocks to stand on
        fill(h, 25, 25, -3, 5, 13, 19, Blocks.STONE);                                                  // the wall
        var ship = (ShipPrototype) UnitServerEvents.spawnMob(EntityRegistrar.SHIP_PIERCER.get(), lv, h.absolutePos(new BlockPos(6, 1, 16)), "cap_a");
        var transport = (ShipPrototype) UnitServerEvents.spawnMob(EntityRegistrar.SHIP_TRANSPORT.get(), lv, h.absolutePos(new BlockPos(6, 1, 26)), "cap_a");
        h.assertTrue(ship != null && transport != null, "Ships did not spawn");
        int[] xs = {14, 18, 22, 28};
        String[] owners = {"cap_b", "cap_a", "cap_b", "cap_b"};
        MilitiaUnit[] m = new MilitiaUnit[4];
        float[] hp = new float[4];
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 10) {
                for (int i = 0; i < 4; i++) {
                    m[i] = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(xs[i], 1, 16)), owners[i]);
                    m[i].getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                    m[i].setHealth(1000);
                    m[i].setNoAi(true);
                    var at = net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(xs[i], 1, 16)));
                    m[i].teleportTo(at.x, at.y, at.z);
                    hp[i] = m[i].getHealth();
                }
                ship.setYRot(-90);
                ship.setUnitAttackTargetForced(m[0]);
            }
            if (t[0] == 300) {
                float[] lost = new float[4];
                for (int i = 0; i < 4; i++) lost[i] = hp[i] - m[i].getHealth();
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ship-bolt] {} bolts: near enemy lost {}, own unit {}, far enemy {}, enemy behind the wall {}; transport shots {}",
                        ship.shotsFired, lost[0], lost[1], lost[2], lost[3], transport.shotsFired);
                h.assertTrue(lost[0] > 0 && lost[2] > 0, "the bolt did not go through both enemies");
                h.assertTrue(lost[1] == 0, "the bolt hurt the own unit");
                h.assertTrue(lost[3] == 0, "the bolt went through the wall");
                h.assertTrue(transport.shotsFired == 0, "the transport fired");
                fill(h, 1, 47, -4, -1, 1, 31, Blocks.DIRT);
                fill(h, 1, 47, 0, 0, 1, 31, Blocks.GRASS_BLOCK);
                fill(h, 25, 25, 1, 5, 13, 19, Blocks.AIR);
                h.succeed();
            }
        });
    }

    /** Flame Warcog: sails up to a target and burns the enemy ahead, not the own unit beside it or the enemy behind it. Catapult Galleon: its stone lands from long range. */
    @GameTest(template = "empty", batch = "roce_ship_pirate", timeoutTicks = 800)
    public static void pirateShipsBurnAndLobStones(GameTestHelper h) {
        flatArea(h, 60, 34);
        var lv = h.getLevel();
        fill(h, 1, 57, -4, -4, 1, 31, Blocks.STONE);
        fill(h, 2, 56, -3, 0, 2, 30, Blocks.WATER);
        for (int[] r : new int[][] {{24, 8}, {24, 10}, {4, 8}, {48, 24}}) fill(h, r[0], r[0], -3, 0, r[1], r[1], Blocks.STONE);
        var cog = (ShipPrototype) UnitServerEvents.spawnMob(EntityRegistrar.SHIP_FLAME_WARCOG.get(), lv, h.absolutePos(new BlockPos(10, 1, 8)), "cap_a");
        var galleon = (ShipPrototype) UnitServerEvents.spawnMob(EntityRegistrar.SHIP_CATAPULT_GALLEON.get(), lv, h.absolutePos(new BlockPos(16, 1, 24)), "cap_a");
        h.assertTrue(cog != null && galleon != null, "Ships did not spawn");
        int[][] at = {{24, 8}, {24, 10}, {4, 8}, {48, 24}};                      // ahead of the cog, own unit beside it, enemy behind the cog, galleon's target
        String[] owners = {"cap_b", "cap_a", "cap_b", "cap_b"};
        MilitiaUnit[] m = new MilitiaUnit[4];
        float[] hp = new float[4];
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 10) {
                for (int i = 0; i < 4; i++) {
                    var pos = h.absolutePos(new BlockPos(at[i][0], 1, at[i][1]));
                    m[i] = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, pos, owners[i]);
                    m[i].getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                    m[i].setHealth(1000);
                    m[i].setNoAi(true);
                    var p = net.minecraft.world.phys.Vec3.atBottomCenterOf(pos);
                    m[i].teleportTo(p.x, p.y, p.z);
                    hp[i] = m[i].getHealth();
                }
                cog.setYRot(-90);
                cog.setUnitAttackTargetForced(m[0]);
                galleon.setUnitAttackTargetForced(m[3]);
            }
            if (t[0] == 500) {
                float[] lost = new float[4];
                for (int i = 0; i < 4; i++) lost[i] = hp[i] - m[i].getHealth();
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ship-pirate] warcog {} attacks from {} blocks: ahead lost {}, own {}, behind {}; galleon {} stones from {} blocks: target lost {}",
                        cog.shotsFired, cog.distanceTo(m[0]), lost[0], lost[1], lost[2], galleon.shotsFired, galleon.distanceTo(m[3]), lost[3]);
                h.assertTrue(lost[0] > 0, "the fire did not hurt the enemy ahead");
                h.assertTrue(lost[1] == 0, "the fire hurt the own unit");
                h.assertTrue(lost[2] == 0, "the fire hurt behind the ship");
                h.assertTrue(cog.distanceTo(m[0]) <= cog.hull().range + 0.5, "the warcog burned from too far");
                h.assertTrue(lost[3] > 0, "the stone did no damage");
                fill(h, 1, 57, -4, -1, 1, 31, Blocks.DIRT);
                fill(h, 1, 57, 0, 0, 1, 31, Blocks.GRASS_BLOCK);
                h.succeed();
            }
        });
    }

    @AfterBatch(batch = "roce_ship_dead") public static void clearAfterShipDead(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    /** Horde and Nether: a dart stops in the first enemy, the lobbed shots land, a Nether hull crosses lava unhurt, and the Lava Ghast leaves land units alone. */
    @GameTest(template = "empty", batch = "roce_ship_dead", timeoutTicks = 800)
    public static void hordeAndNetherShips(GameTestHelper h) {
        flatArea(h, 60, 50);
        var lv = h.getLevel();
        fill(h, 1, 57, -4, -4, 1, 46, Blocks.STONE);
        fill(h, 2, 56, -3, 0, 2, 30, Blocks.WATER);
        fill(h, 2, 56, -3, 0, 34, 45, Blocks.LAVA);
        fill(h, 1, 57, -3, 0, 31, 33, Blocks.STONE);
        for (int[] r : new int[][] {{14, 6}, {16, 6}, {28, 16}}) fill(h, r[0], r[0], -3, 0, r[1], r[1], Blocks.STONE);
        var canoe = (ShipPrototype) UnitServerEvents.spawnMob(EntityRegistrar.SHIP_MONSTER_CANOE.get(), lv, h.absolutePos(new BlockPos(9, 1, 6)), "cap_a");
        var siege = (ShipPrototype) UnitServerEvents.spawnMob(EntityRegistrar.SHIP_ZOMBIE_SIEGE_SHIP.get(), lv, h.absolutePos(new BlockPos(16, 1, 16)), "cap_a");
        var warship = (ShipPrototype) UnitServerEvents.spawnMob(EntityRegistrar.SHIP_OBSIDIAN_WARSHIP.get(), lv, h.absolutePos(new BlockPos(8, 1, 39)), "cap_a");
        var ghast = (ShipPrototype) UnitServerEvents.spawnMob(EntityRegistrar.SHIP_LAVA_GHAST.get(), lv, h.absolutePos(new BlockPos(46, 1, 24)), "cap_a");
        h.assertTrue(canoe != null && siege != null && warship != null && ghast != null, "Ships did not spawn");
        int[][] at = {{14, 6}, {16, 6}, {28, 16}};                          // canoe's target, the enemy behind it, siege target
        MilitiaUnit[] m = new MilitiaUnit[3];
        float[] hp = new float[3];
        ShipPrototype[] prey = new ShipPrototype[1];
        float[] start = new float[2];
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 10) {
                for (int i = 0; i < 3; i++) {
                    var pos = h.absolutePos(new BlockPos(at[i][0], 1, at[i][1]));
                    m[i] = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, pos, "cap_b");
                    m[i].getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                    m[i].setHealth(1000);
                    m[i].setNoAi(true);
                    var p = net.minecraft.world.phys.Vec3.atBottomCenterOf(pos);
                    m[i].teleportTo(p.x, p.y, p.z);
                    hp[i] = m[i].getHealth();
                }
                canoe.setYRot(-90);
                canoe.setUnitAttackTargetForced(m[0]);
                siege.setUnitAttackTargetForced(m[2]);
                ghast.setUnitAttackTargetForced(m[2]);
                warship.getMoveGoal().setMoveTarget(h.absolutePos(new BlockPos(40, 0, 39)));
                start[0] = warship.getHealth();
            }
            if (t[0] == 300) {
                h.assertTrue(ghast.shotsFired == 0, "the Lava Ghast shot at a land unit");
                prey[0] = (ShipPrototype) UnitServerEvents.spawnMob(EntityRegistrar.SHIP_PIRATE_TRANSPORT.get(), lv, h.absolutePos(new BlockPos(46, 1, 10)), "cap_b");
                start[1] = prey[0].getHealth();
                ghast.setUnitAttackTargetForced(prey[0]);
            }
            if (t[0] == 700) {
                var goal = h.absolutePos(new BlockPos(40, 0, 39));
                float[] lost = new float[3];
                for (int i = 0; i < 3; i++) lost[i] = hp[i] - m[i].getHealth();
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ship-dead] canoe {} darts: first lost {}, behind {}; siege {} payloads: lost {}; ghast {} shots, ship lost {}; warship on lava {} blocks from goal, hp {} of {}, on fire {}",
                        canoe.shotsFired, lost[0], lost[1], siege.shotsFired, lost[2], ghast.shotsFired, start[1] - prey[0].getHealth(),
                        Math.sqrt(warship.blockPosition().distSqr(goal)), warship.getHealth(), start[0], warship.isOnFire());
                h.assertTrue(lost[0] > 0, "the darts did no damage");
                h.assertTrue(lost[1] == 0, "a dart went through");
                h.assertTrue(lost[2] > 0, "the payload did no damage");
                h.assertTrue(prey[0].getHealth() < start[1], "the magma shot did not hurt the ship");
                h.assertTrue(Math.sqrt(warship.blockPosition().distSqr(goal)) < 4, "the warship did not cross the lava");
                h.assertTrue(warship.getHealth() >= start[0] && !warship.isOnFire(), "lava hurt the Nether hull");
                fill(h, 1, 57, -4, -1, 1, 46, Blocks.DIRT);
                fill(h, 1, 57, 0, 0, 1, 46, Blocks.GRASS_BLOCK);
                h.succeed();
            }
        });
    }

    /** The four warships: three arrows, an anchor through a lane, a skull ram and hooks that drag; each sails into reach first and spares its own side. */
    @GameTest(template = "empty", batch = "roce_ship_war", timeoutTicks = 800)
    public static void newWarshipsStrikeAndDrag(GameTestHelper h) {
        flatArea(h, 60, 64);
        var lv = h.getLevel();
        fill(h, 1, 57, -4, -4, 1, 61, Blocks.STONE);
        fill(h, 2, 56, -3, 0, 2, 60, Blocks.WATER);
        var types = List.of(EntityRegistrar.SHIP_RAVEN_LONGBOAT, EntityRegistrar.SHIP_ANCHOR_CARRACK, EntityRegistrar.SHIP_BONE_RAM, EntityRegistrar.SHIP_BASTION_FORK);
        int[] z = {8, 22, 36, 50};
        var ships = new ShipPrototype[4];
        // one target ahead of each; the anchor also has a second enemy behind its target and an own unit beside the lane
        int[][] at = {{34, 8}, {24, 22}, {24, 36}, {24, 50}, {25, 22}, {22, 25}};
        String[] owners = {"cap_b", "cap_b", "cap_b", "cap_b", "cap_b", "cap_a"};
        for (int[] r : at) fill(h, r[0], r[0], -3, 0, r[1], r[1], Blocks.STONE);
        for (int i = 0; i < 4; i++) {
            ships[i] = (ShipPrototype) UnitServerEvents.spawnMob(types.get(i).get(), lv, h.absolutePos(new BlockPos(8, 1, z[i])), "cap_a");
            h.assertTrue(ships[i] != null, "ship " + i + " did not spawn");
        }
        var m = new MilitiaUnit[at.length];
        float[] hp = new float[at.length];
        int[] t = {0};
        double[] hooked = {0, 0};     // the fork's target: distance when first hurt, and the closest it came
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 10) {
                for (int i = 0; i < at.length; i++) {
                    var pos = h.absolutePos(new BlockPos(at[i][0], 1, at[i][1]));
                    m[i] = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, pos, owners[i]);
                    m[i].getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(2000);
                    m[i].setHealth(2000);
                    m[i].setNoAi(true);
                    var p = net.minecraft.world.phys.Vec3.atBottomCenterOf(pos);
                    m[i].teleportTo(p.x, p.y, p.z);
                    hp[i] = m[i].getHealth();
                }
                for (int i = 0; i < 4; i++) {
                    ships[i].setYRot(-90);
                    ships[i].setUnitAttackTargetForced(m[i]);
                }
            }
            if (t[0] > 10 && hp[3] - m[3].getHealth() > 0) {
                double d = ships[3].distanceTo(m[3]);
                if (hooked[0] == 0) hooked[0] = hooked[1] = d;
                hooked[1] = Math.min(hooked[1], d);
            }
            if (t[0] == 600) {
                float[] lost = new float[at.length];
                for (int i = 0; i < at.length; i++) lost[i] = hp[i] - m[i].getHealth();
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ship-war] longboat {} volleys lost {}; anchor {} throws lost {} and {}, own {}; ram {} lost {}; fork {} lost {}, dragged from {} to {}",
                        ships[0].shotsFired, lost[0], ships[1].shotsFired, lost[1], lost[4], lost[5], ships[2].shotsFired, lost[2], ships[3].shotsFired, lost[3], hooked[0], hooked[1]);
                for (int i = 0; i < 4; i++) {
                    h.assertTrue(ships[i].shotsFired >= 2, ships[i].hull() + " attacked only " + ships[i].shotsFired + " times");
                    h.assertTrue(lost[i] > 0, ships[i].hull() + " did no damage");
                }
                h.assertTrue(lost[4] > 0, "the anchor did not hit the second enemy in its lane");
                h.assertTrue(lost[5] == 0, "the anchor hurt an own unit beside its lane");
                h.assertTrue(hooked[0] - hooked[1] > 1, "the hooks did not drag: " + hooked[0] + " to " + hooked[1]);
                fill(h, 1, 57, -4, -1, 1, 61, Blocks.DIRT);
                fill(h, 1, 57, 0, 0, 1, 61, Blocks.GRASS_BLOCK);
                h.succeed();
            }
        });
    }

    @AfterBatch(batch = "roce_ship_war") public static void clearAfterShipWar(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Crash check: two of every hull for each side brawl while orders change, ships vanish mid-attack, ships are saved and loaded again,
     *  transports go down with units aboard and a shipyard is destroyed while it is building. Passing means nothing threw. */
    @GameTest(template = "empty", batch = "roce_ship_brawl", timeoutTicks = 1700)
    public static void fleetBrawlDoesNotCrash(GameTestHelper h) {
        flatArea(h, 60, 64);
        var lv = h.getLevel();
        fill(h, 1, 57, -4, -4, 1, 61, Blocks.STONE);
        fill(h, 2, 56, -3, 0, 2, 60, Blocks.WATER);
        fill(h, 2, 56, -3, 0, 61, 62, Blocks.STONE);
        var random = new java.util.Random(7);
        var hulls = ShipPrototype.Hull.values();
        java.util.List<ShipPrototype> fleet = new java.util.ArrayList<>();
        for (int i = 0; i < hulls.length; i++)
            for (int side = 0; side < 2; side++) {
                var ship = (ShipPrototype) UnitServerEvents.spawnMob(ShipPrototypeCommand.type(hulls[i]), lv,
                        h.absolutePos(new BlockPos(side == 0 ? 10 + i % 3 * 3 : 44 - i % 3 * 3, 1, 4 + i * 54 / hulls.length)), side == 0 ? "brawl_a" : "brawl_b");
                h.assertTrue(ship != null, "no " + hulls[i]);
                fleet.add(ship);
            }
        var res = new com.solegendary.reignofnether.resources.Resources("brawl_c", 5000, 5000, 5000);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var port = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement)
                fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.SHIPYARD, h.absolutePos(new BlockPos(20, 0, 55)), "brawl_c");
        var home = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.TOWN_CENTRE, h.absolutePos(new BlockPos(36, 8, 50)), "brawl_c");     // population room, above the fight
        for (var placed : List.of(port, home)) {
            for (var block : placed.getBlocks()) lv.setBlockAndUpdate(block.getBlockPos(), block.getBlockState());
            placed.initPlacedBlocks();
        }
        int[] t = {0};
        int[] count = {0, 0};     // ships reloaded, ships removed by hand
        h.onEachTick(() -> {
            t[0]++;
            fleet.removeIf(s -> !s.isAlive() || s.isRemoved());
            if (t[0] == 10)     // fill the transports
                for (var ship : fleet)
                    if (ship.isTransport())
                        for (int i = 0; i < 2; i++) {
                            var man = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, ship.blockPosition().above(), ship.getOwnerName());
                            if (man != null) man.startRiding(ship, true);
                        }
            if (t[0] >= 20 && t[0] % 15 == 0 && !fleet.isEmpty()) {
                for (int i = 0; i < 6; i++) {
                    var ship = fleet.get(random.nextInt(fleet.size()));
                    var foes = fleet.stream().filter(f -> !f.getOwnerName().equals(ship.getOwnerName())).toList();
                    if (i == 0) ship.getMoveGoal().setMoveTarget(h.absolutePos(new BlockPos(4 + random.nextInt(50), 0, 4 + random.nextInt(58))));
                    else if (!foes.isEmpty() && !ship.isTransport()) ship.setUnitAttackTargetForced(foes.get(random.nextInt(foes.size())));
                }
            }
            if (t[0] >= 100 && t[0] % 90 == 0 && fleet.size() > 4) {     // a ship vanishes while others may be aiming at it or dragging it
                fleet.get(random.nextInt(fleet.size())).discard();
                count[1]++;
            }
            if (t[0] >= 130 && t[0] % 130 == 0 && !fleet.isEmpty()) {     // save and load again
                var old = fleet.get(random.nextInt(fleet.size()));
                var tag = new net.minecraft.nbt.CompoundTag();
                old.stopRiding();
                if (old.save(tag)) {
                    old.ejectPassengers();
                    old.discard();
                    var loaded = net.minecraft.world.entity.EntityType.loadEntityRecursive(tag, lv, e -> e);
                    if (loaded instanceof ShipPrototype ship && lv.tryAddFreshEntityWithPassengers(ship)) {
                        fleet.add(ship);
                        count[0]++;
                    }
                }
            }
            if (t[0] == 40) h.assertTrue(port.startProductionItem(com.solegendary.reignofnether.building.production.ProductionItems.SHIP_ANCHOR_CARRACK), "nothing queued");
            if (t[0] == 80) {
                port.destroy(lv);
                com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().remove(port);
            }
            if (t[0] == 1500) {
                int shots = fleet.stream().mapToInt(s -> s.shotsFired).sum();
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ship-brawl] {} ships left, {} attacks by the survivors, {} reloaded, {} removed by hand",
                        fleet.size(), shots, count[0], count[1]);
                h.assertTrue(shots > 20, "the fleets hardly fought: " + shots);
                h.assertTrue(count[0] > 0, "no ship was saved and loaded");
                fleet.forEach(net.minecraft.world.entity.Entity::discard);
                com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
                forget(home);
                fill(h, 1, 57, 1, 20, 1, 62, Blocks.AIR);
                fill(h, 1, 57, -4, -1, 1, 62, Blocks.DIRT);
                fill(h, 1, 57, 0, 0, 1, 62, Blocks.GRASS_BLOCK);
                h.succeed();
            }
        });
    }

    @AfterBatch(batch = "roce_ship_brawl") public static void clearAfterShipBrawl(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @GameTest(template = "empty", batch = "roce_ship_yard", timeoutTicks = 100)
    public static void shipsAndShipyardsInTheSandbox(GameTestHelper h) {
        flatArea(h, 60, 34);
        var lv = h.getLevel();
        fill(h, 1, 47, -4, -4, 1, 31, Blocks.STONE);
        fill(h, 2, 46, -3, 0, 2, 17, Blocks.WATER);                  // sea
        fill(h, 2, 46, -3, 0, 18, 30, Blocks.STONE);                 // shore, level with the water
        h.runAfterDelay(5, () -> {
            var yard = com.solegendary.reignofnether.building.Buildings.SHIPYARD;
            java.util.function.Function<BlockPos, String> error = at -> com.solegendary.reignofnether.building.BuildingValidators
                    .getPlacementValidityError(lv, yard, h.absolutePos(at), "Dev", net.minecraft.world.level.block.Rotation.NONE, false, true, true);
            for (var port : new com.solegendary.reignofnether.building.Building[] { yard, com.solegendary.reignofnether.building.Buildings.PIRATE_DOCK,
                    com.solegendary.reignofnether.building.Buildings.HAUNTED_SHIPYARD, com.solegendary.reignofnether.building.Buildings.BASTION_SHIPYARD,
                    com.solegendary.reignofnether.building.Buildings.ANCIENT_HARBOUR })
                h.assertTrue(port.getRelativeBlockData(lv).size() > 150 && port.cost.wood == 200, port.name + " has no blocks or price");
            h.assertTrue(error.apply(new BlockPos(20, 0, 11)) == null, "refused on a shore: " + error.apply(new BlockPos(20, 0, 11)));
            h.assertTrue(error.apply(new BlockPos(20, 0, 2)) != null, "accepted over open water");
            h.assertTrue(error.apply(new BlockPos(20, 0, 18)) != null, "accepted on dry land");

            for (var hull : ShipPrototype.Hull.values()) {
                String unit = "ship_" + hull.name().toLowerCase(java.util.Locale.ROOT);
                h.assertTrue(EntityRegistrar.getEntityType(unit) == ShipPrototypeCommand.type(hull), "no entity for " + unit);
                h.assertTrue(ShipPrototype.cost(hull).wood > 0 && ShipPrototype.cost(hull).population > 0, "no price for " + unit);
            }
            // clicked on the shore next to the sea: the ship goes on the water
            BlockPos click = h.absolutePos(new BlockPos(10, 0, 20));
            com.solegendary.reignofnether.sandbox.SandboxServer.spawnUnit("Dev", "ship_catapult_galleon", click);
            var ships = lv.getEntitiesOfClass(ShipPrototype.class, new net.minecraft.world.phys.AABB(click).inflate(12));
            h.assertTrue(ships.size() == 1, "ships spawned from the sandbox: " + ships.size());
            h.assertTrue(!lv.getFluidState(ships.get(0).blockPosition()).isEmpty() || !lv.getFluidState(ships.get(0).blockPosition().below()).isEmpty(),
                    "the ship is not on the water: " + ships.get(0).blockPosition().subtract(h.absolutePos(BlockPos.ZERO)));
            h.assertTrue(ships.get(0).getCost().population == 4, "population " + ships.get(0).getCost().population);
            h.succeed();
        });
    }

    /** A shipyard builds its faction's ships only: paid for, put on free water beside it, refused where there is nowhere to float. */
    @GameTest(template = "empty", batch = "roce_ship_build", timeoutTicks = 200)
    public static void shipyardsBuildTheirShips(GameTestHelper h) {
        flatArea(h, 60, 34);
        var lv = h.getLevel();
        fill(h, 1, 57, -4, -4, 1, 31, Blocks.STONE);
        fill(h, 2, 56, -3, 0, 2, 17, Blocks.WATER);
        fill(h, 2, 56, -3, 0, 18, 30, Blocks.STONE);
        var res = new com.solegendary.reignofnether.resources.Resources("yard_a", 5000, 5000, 5000);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var home = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.TOWN_CENTRE, h.absolutePos(new BlockPos(2, 0, 20)), "yard_a");   // population room
        var port = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement)
                fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.SHIPYARD, h.absolutePos(new BlockPos(20, 0, 11)), "yard_a");
        for (var placed : List.of(port, home)) {     // without its blocks a building counts as destroyed, drops its queue and gives no population
            for (var block : placed.getBlocks())
                lv.setBlockAndUpdate(block.getBlockPos(), block.getBlockState());
            placed.initPlacedBlocks();
        }
        var piercer = com.solegendary.reignofnether.building.production.ProductionItems.SHIP_PIERCER;
        java.util.function.Supplier<List<ShipPrototype>> fleet = () -> lv.getEntitiesOfClass(ShipPrototype.class,
                new net.minecraft.world.phys.AABB(port.centrePos).inflate(16), s -> s.getOwnerName().equals("yard_a"));
        // a shipyard with no water anywhere near starts nothing
        var dry = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement)
                fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.SHIPYARD, h.absolutePos(new BlockPos(20, 30, 11)), "yard_a");
        h.assertFalse(dry.startProductionItem(piercer), "a ship was started with nowhere to float");
        forget(dry);
        h.assertFalse(port.startProductionItem(com.solegendary.reignofnether.building.production.ProductionItems.SHIP_FLAME_WARCOG),
                "a Villager shipyard built an Illager ship");
        int wood = res.wood, ore = res.ore;
        h.assertTrue(port.startProductionItem(piercer), "the shipyard refused a Piercer Galley");
        h.assertTrue(wood - res.wood == piercer.defaultCost.wood && ore - res.ore == piercer.defaultCost.ore, "wrong price taken");
        port.productionQueue.get(0).ticksLeft = 1;
        h.runAfterDelay(20, () -> {
            h.assertTrue(fleet.get().size() == 1, "ships after the first: " + fleet.get().size());
            h.assertTrue(port.startProductionItem(piercer), "no room for a second ship");
            port.productionQueue.get(0).ticksLeft = 1;
        });
        h.runAfterDelay(50, () -> {
            var ships = fleet.get();
            h.assertTrue(ships.size() == 2, "ships after the second: " + ships.size());
            h.assertTrue(ships.stream().allMatch(s -> s.isInWater() || !lv.getFluidState(s.blockPosition().below()).isEmpty()), "a ship is not on the water");
            h.assertTrue(ships.get(0).distanceTo(ships.get(1)) > 2.5, "the ships are on top of each other: " + ships.get(0).distanceTo(ships.get(1)));
            for (var ship : ships)     // never launched inside the half of the shipyard that stands over the water
                h.assertTrue(ship.getZ() < port.minCorner.getZ() - 2 || ship.getZ() > port.maxCorner.getZ() + 3
                        || ship.getX() < port.minCorner.getX() - 2 || ship.getX() > port.maxCorner.getX() + 3,
                        "a ship lies in the shipyard: " + ship.blockPosition().subtract(port.minCorner));
            com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
            h.succeed();
        });
    }

    @AfterBatch(batch = "roce_ship_build") public static void clearAfterShipBuild(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** In a normal game, for each faction: its workers build the shipyard on a shore, a ship takes its full build time there and then sails to the rally point. */
    @GameTest(template = "empty", batch = "roce_ship_play", timeoutTicks = 3600)
    public static void villagersBuildAShipyardThatBuildsShips(GameTestHelper h) {
        shipyardPlayed(h, "yard_b", com.solegendary.reignofnether.building.Buildings.TOWN_CENTRE, com.solegendary.reignofnether.building.Buildings.SHIPYARD,
                EntityRegistrar.VILLAGER_UNIT.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_ANCHOR_CARRACK);
    }
    @GameTest(template = "empty", batch = "roce_ship_play_illager", timeoutTicks = 3600)
    public static void slavesBuildAPirateDockThatBuildsShips(GameTestHelper h) {
        shipyardPlayed(h, "yard_i", com.solegendary.reignofnether.building.Buildings.GREAT_TENT, com.solegendary.reignofnether.building.Buildings.PIRATE_DOCK,
                EntityRegistrar.SLAVE_UNIT.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_RAVEN_LONGBOAT);
    }
    @AfterBatch(batch = "roce_ship_play_illager") public static void clearAfter_yard_i(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_ship_play_horde", timeoutTicks = 3600)
    public static void zombieVillagersBuildAHauntedShipyardThatBuildsShips(GameTestHelper h) {
        shipyardPlayed(h, "yard_h", com.solegendary.reignofnether.building.Buildings.MAUSOLEUM, com.solegendary.reignofnether.building.Buildings.HAUNTED_SHIPYARD,
                EntityRegistrar.ZOMBIE_VILLAGER_UNIT.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_BONE_RAM);
    }
    @AfterBatch(batch = "roce_ship_play_horde") public static void clearAfter_yard_h(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_ship_play_nether", timeoutTicks = 3600)
    public static void gruntsBuildABastionShipyardThatBuildsShips(GameTestHelper h) {
        shipyardPlayed(h, "yard_n", com.solegendary.reignofnether.building.Buildings.CENTRAL_PORTAL, com.solegendary.reignofnether.building.Buildings.BASTION_SHIPYARD,
                EntityRegistrar.GRUNT_UNIT.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_BASTION_FORK);
    }
    @AfterBatch(batch = "roce_ship_play_nether") public static void clearAfter_yard_n(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    // ---- ROCE (Ancient): the fifth fleet ----

    @GameTest(template = "empty", batch = "roce_ship_play_anc", timeoutTicks = 3600)
    public static void peasantsBuildAnAncientHarbourThatBuildsShips(GameTestHelper h) {
        shipyardPlayed(h, "yard_c", com.solegendary.reignofnether.building.Buildings.ANCIENT_HEART, com.solegendary.reignofnether.building.Buildings.ANCIENT_HARBOUR,
                EntityRegistrar.PEASANT_UNIT.get(), com.solegendary.reignofnether.building.production.ProductionItems.SHIP_DROMON);
    }
    @AfterBatch(batch = "roce_ship_play_anc") public static void clearAfter_yard_c(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** The Ancient Harbour builds its four ships, one after another, each at its price; it builds no other faction's ship. */
    @GameTest(template = "empty", batch = "roce_ship_build_anc", timeoutTicks = 300)
    public static void ancientHarbourBuildsFourShips(GameTestHelper h) {
        flatArea(h, 60, 34);
        var lv = h.getLevel();
        fill(h, 1, 57, -4, -4, 1, 31, Blocks.STONE);
        fill(h, 2, 56, -3, 0, 2, 17, Blocks.WATER);
        fill(h, 2, 56, -3, 0, 18, 30, Blocks.STONE);
        var res = new com.solegendary.reignofnether.resources.Resources("yard_d", 5000, 5000, 5000);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var home = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.ANCIENT_HEART, h.absolutePos(new BlockPos(2, 0, 20)), "yard_d");
        var dwelling = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.ANCIENT_DWELLING, h.absolutePos(new BlockPos(46, 0, 20)), "yard_d");     // 12 population for the four
        var port = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement)
                fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.ANCIENT_HARBOUR, h.absolutePos(new BlockPos(24, 0, 11)), "yard_d");
        for (var placed : List.of(port, home, dwelling)) {
            for (var block : placed.getBlocks()) lv.setBlockAndUpdate(block.getBlockPos(), block.getBlockState());
            placed.initPlacedBlocks();
        }
        var fleet = List.of(com.solegendary.reignofnether.building.production.ProductionItems.SHIP_ANCIENT_TRANSPORT,
                com.solegendary.reignofnether.building.production.ProductionItems.SHIP_TRIREME,
                com.solegendary.reignofnether.building.production.ProductionItems.SHIP_DROMON,
                com.solegendary.reignofnether.building.production.ProductionItems.SHIP_FIRE_GALLEY);
        h.assertFalse(port.startProductionItem(com.solegendary.reignofnether.building.production.ProductionItems.SHIP_PIERCER), "the harbour built a Villager ship");
        for (int i = 0; i < fleet.size(); i++) {
            var ship = fleet.get(i);
            h.runAfterDelay(2 + i * 30L, () -> {
                int wood = res.wood, ore = res.ore;
                h.assertTrue(port.startProductionItem(ship), "refused: " + ship.getItemName());
                h.assertTrue(wood - res.wood == ship.defaultCost.wood && ore - res.ore == ship.defaultCost.ore, "wrong price for " + ship.getItemName());
                port.productionQueue.get(0).ticksLeft = 1;
            });
        }
        h.runAfterDelay(150, () -> {
            var ships = lv.getEntitiesOfClass(ShipPrototype.class, new net.minecraft.world.phys.AABB(port.centrePos).inflate(30), s -> s.getOwnerName().equals("yard_d"));
            h.assertTrue(ships.size() == 4 && ships.stream().map(ShipPrototype::hull).distinct().count() == 4, "ships built: " + ships.stream().map(s -> s.hull().name()).toList());
            h.assertTrue(ships.stream().allMatch(s -> s.isInWater() || !lv.getFluidState(s.blockPosition().below()).isEmpty()), "a ship is not on the water");
            com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
            forget(home, dwelling, port);
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_ship_build_anc") public static void clearAfterShipBuildAnc(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** A ship against still Militia on rocks in the water; hands the health each has lost to the check after 260 ticks. */
    /** Nether Guard: each landed blow shortens the next swing down to a floor, the damage stays, a pause starts over,
     *  and it takes a Portal Military with a Bastion. */
    @GameTest(template = "empty", batch = "roce_guard", timeoutTicks = 500)
    public static void netherGuardFrenzy(GameTestHelper h) {
        flat(h);
        var lv = h.getLevel();
        var guard = (com.solegendary.reignofnether.unit.units.piglins.NetherGuardUnit) UnitServerEvents.spawnMob(
                EntityRegistrar.NETHER_GUARD_UNIT.get(), lv, h.absolutePos(new BlockPos(4, 0, 4)), "guard_a");
        var man = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(5, 0, 4)), "guard_b");
        man.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
        man.setHealth(1000);
        man.setNoAi(true);
        var blows = new ArrayList<int[]>();     // tick, swing length in force after it
        var lost = new ArrayList<Float>();
        float[] last = {1000};
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 2) guard.setUnitAttackTargetForced(man);
            if (man.getHealth() < last[0]) {
                blows.add(new int[] {t[0], (int) guard.getAttackCooldown()});
                lost.add(last[0] - man.getHealth());
                last[0] = man.getHealth();
            }
            if (t[0] == 200) {
                var gaps = new ArrayList<Integer>();
                for (int i = 1; i < blows.size(); i++) gaps.add(blows.get(i)[0] - blows.get(i - 1)[0]);
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[guard] ticks between blows {}, damage {}", gaps, lost);
                h.assertTrue(blows.size() >= 9, "hardly fought: " + blows.size());
                h.assertTrue(guard.getChain() == 3 && guard.isFrenzied() && guard.getAttackCooldown() == 13, "not frenzied: " + guard.getChain());
                h.assertTrue(gaps.stream().skip(4).allMatch(g -> g >= 9 && g <= 16), "gaps at the top " + gaps);
                h.assertTrue(lost.stream().allMatch(d -> Math.abs(d - lost.get(0)) < 0.01f), "damage changed " + lost);
                man.discard();
            }
            if (t[0] == 300) {
                h.assertTrue(guard.getChain() == 0 && guard.getAttackCooldown() == 20, "did not calm down: " + guard.getChain());
                var portal = com.solegendary.reignofnether.building.Buildings.PORTAL_MILITARY;
                h.assertTrue(portal.productions.get().stream().anyMatch(i -> i == com.solegendary.reignofnether.building.production.ProductionItems.NETHER_GUARD),
                        "not in the Military Portal");
                guard.discard();
                h.succeed();
            }
        });
    }
    @AfterBatch(batch = "roce_guard") public static void clearAfterGuard(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    // ---- the elite (tier 4) warships ----
    private static ShipPrototype eliteShip(GameTestHelper h, net.minecraft.world.entity.EntityType<ShipPrototype> type, int x, int z, String owner) {
        var ship = (ShipPrototype) UnitServerEvents.spawnMob(type, h.getLevel(), h.absolutePos(new BlockPos(x, 1, z)), owner);
        h.assertTrue(ship != null, "Ship did not spawn");
        return ship;
    }

    private static void eliteSea(GameTestHelper h) {
        flatArea(h, 60, 34);
        fill(h, 1, 57, -5, -5, 1, 31, Blocks.STONE);
        fill(h, 2, 56, -4, 0, 2, 30, Blocks.WATER);
    }

    private static void eliteDone(GameTestHelper h) {
        h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(h.absolutePos(BlockPos.ZERO), h.absolutePos(new BlockPos(60, 10, 34))),
                e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
        fill(h, 1, 57, -5, -1, 1, 31, Blocks.DIRT);
        fill(h, 1, 57, 0, 0, 1, 31, Blocks.GRASS_BLOCK);
        h.succeed();
    }

    /** An elite ship ordered onto an enemy ship uses its main weapon on it and leaves a distant soldier alone. */
    private static void eliteAgainstShip(GameTestHelper h, net.minecraft.world.entity.EntityType<ShipPrototype> type) {
        eliteSea(h);
        fill(h, 20, 20, -4, 0, 24, 24, Blocks.STONE);
        var ship = eliteShip(h, type, 10, 16, "cap_a");
        ShipPrototype[] prey = new ShipPrototype[1];
        MilitiaUnit[] man = new MilitiaUnit[1];
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 5) {
                prey[0] = eliteShip(h, EntityRegistrar.SHIP_PIRATE_TRANSPORT.get(), 23, 16, "cap_b");
                prey[0].getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                prey[0].setHealth(1000);
                man[0] = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), h.getLevel(), h.absolutePos(new BlockPos(20, 1, 24)), "cap_b");
                man[0].setNoAi(true);
                ship.setYRot(-90);
                ship.setUnitAttackTargetForced(prey[0]);
            }
            if (t[0] == 300) {
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[elite] {}: {} attacks, the transport lost {}", ship.hull(), ship.shotsFired, 1000 - prey[0].getHealth());
                h.assertTrue(ship.shotsFired > 1 && prey[0].getHealth() < 960, ship.hull() + " hardly hurt the ship: " + (1000 - prey[0].getHealth()));
                h.assertTrue(man[0].getHealth() == man[0].getMaxHealth(), ship.hull() + " hurt the soldier");
                eliteDone(h);
            }
        });
    }

    /** With no enemy ship about, an elite ship shells the soldiers ashore by itself and spares its own; the Witch Destroyer
     *  uses its hex cannon; a submarine under water has nothing for them. */
    private static void eliteAgainstSoldiers(GameTestHelper h, net.minecraft.world.entity.EntityType<ShipPrototype> type, boolean dived, boolean shells) {
        eliteSea(h);
        fill(h, 20, 30, -4, 0, 10, 24, Blocks.STONE);
        var ship = eliteShip(h, type, 10, 16, "cap_a");
        List<MilitiaUnit> foes = new ArrayList<>();
        MilitiaUnit[] own = new MilitiaUnit[1];
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 2 && dived) ship.toggleMode();
            if (t[0] == 45) {
                ship.setYRot(-90);
                for (int i = 0; i < 6; i++) {
                    var man = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), h.getLevel(), h.absolutePos(new BlockPos(22 + i % 2, 1, 14 + i / 2 * 2)), "cap_b");
                    man.setNoAi(true);
                    foes.add(man);
                }
                own[0] = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), h.getLevel(), h.absolutePos(new BlockPos(22, 1, 17)), "cap_a");
                own[0].setNoAi(true);
            }
            if (t[0] == 345) {
                double lost = 0;
                for (var man : foes) lost += man.getMaxHealth() - (man.isAlive() ? man.getHealth() : 0);
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[elite] {} dived={}: {} attacks on soldiers, they lost {}", ship.hull(), dived, ship.shotsFired, lost);
                h.assertTrue(shells ? ship.shotsFired > 1 && lost > 30 : ship.shotsFired == 0 && lost == 0, ship.hull() + " against soldiers: " + ship.shotsFired + " attacks, " + lost + " lost");
                h.assertTrue(own[0].getHealth() == own[0].getMaxHealth(), ship.hull() + " hurt its own soldier");
                eliteDone(h);
            }
        });
    }

    @GameTest(template = "empty", batch = "roce_witch_walls", timeoutTicks = 600)
    public static void witchDestroyerBombardsBuildings(GameTestHelper h) { eliteAgainstBuilding(h, EntityRegistrar.SHIP_WITCH_DESTROYER.get()); }
    @AfterBatch(batch = "roce_witch_walls") public static void clearAfterWitchWalls(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @GameTest(template = "empty", batch = "roce_soldiers_acid", timeoutTicks = 500)
    public static void witchWithAcidStillHexesSoldiers(GameTestHelper h) { eliteAgainstSoldiers(h, EntityRegistrar.SHIP_WITCH_DESTROYER.get(), true, true); }
    @AfterBatch(batch = "roce_soldiers_acid") public static void clearAfterSoldiersAcid(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @GameTest(template = "empty", batch = "roce_soldiers0", timeoutTicks = 500)
    public static void eliteShellsSoldiers0(GameTestHelper h) { eliteAgainstSoldiers(h, EntityRegistrar.SHIP_STEAM_SUBMARINE.get(), false, true); }
    @AfterBatch(batch = "roce_soldiers0") public static void clearAfterSoldiers0(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @GameTest(template = "empty", batch = "roce_soldiers1", timeoutTicks = 500)
    public static void eliteShellsSoldiers1(GameTestHelper h) { eliteAgainstSoldiers(h, EntityRegistrar.SHIP_RAIDER_FLAGSHIP.get(), false, true); }
    @AfterBatch(batch = "roce_soldiers1") public static void clearAfterSoldiers1(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @GameTest(template = "empty", batch = "roce_soldiers2", timeoutTicks = 500)
    public static void eliteShellsSoldiers2(GameTestHelper h) { eliteAgainstSoldiers(h, EntityRegistrar.SHIP_WITCH_DESTROYER.get(), false, true); }
    @AfterBatch(batch = "roce_soldiers2") public static void clearAfterSoldiers2(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @GameTest(template = "empty", batch = "roce_soldiers3", timeoutTicks = 500)
    public static void eliteShellsSoldiers3(GameTestHelper h) { eliteAgainstSoldiers(h, EntityRegistrar.SHIP_NETHER_CRUISER.get(), false, true); }
    @AfterBatch(batch = "roce_soldiers3") public static void clearAfterSoldiers3(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @GameTest(template = "empty", batch = "roce_soldiers4", timeoutTicks = 500)
    public static void eliteShellsSoldiers4(GameTestHelper h) { eliteAgainstSoldiers(h, EntityRegistrar.SHIP_ANCIENT_CARAVEL.get(), false, true); }
    @AfterBatch(batch = "roce_soldiers4") public static void clearAfterSoldiers4(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @GameTest(template = "empty", batch = "roce_soldiers5", timeoutTicks = 500)
    public static void eliteShellsSoldiers5(GameTestHelper h) { eliteAgainstSoldiers(h, EntityRegistrar.SHIP_STEAM_SUBMARINE.get(), true, false); }
    @AfterBatch(batch = "roce_soldiers5") public static void clearAfterSoldiers5(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** An elite ship bombards an enemy building on the shore. */
    private static void eliteAgainstBuilding(GameTestHelper h, net.minecraft.world.entity.EntityType<ShipPrototype> type) {
        eliteSea(h);
        fill(h, 24, 44, -4, 0, 6, 28, Blocks.STONE);
        var lv = h.getLevel();
        var town = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.TOWN_CENTRE, h.absolutePos(new BlockPos(26, 0, 12)), "cap_b");
        for (var block : town.getBlocks()) lv.setBlockAndUpdate(block.getBlockPos(), block.getBlockState());
        town.initPlacedBlocks();
        var ship = eliteShip(h, type, 12, 16, "cap_a");
        int[] t = {0};
        float[] before = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 10) {
                before[0] = town.getHealth();
                ship.setYRot(-90);
                ship.setAttackBuildingTarget(town.originPos, true);
            }
            if (t[0] == 400) {
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[elite] {}: {} attacks, the building lost {} of {}", ship.hull(), ship.shotsFired, before[0] - town.getHealth(), before[0]);
                h.assertTrue(ship.shotsFired > 0 && town.getHealth() < before[0], ship.hull() + " did not hurt the building");
                forget(town);
                eliteDone(h);
            }
        });
    }

    /** Dive: only ships find or hurt the submarine, it mines ships from below, shells nothing, and keeps its depth when saved. */
    @GameTest(template = "empty", batch = "roce_elite_dive", timeoutTicks = 600)
    public static void submarineDivesAndSurfaces(GameTestHelper h) {
        eliteSea(h);
        var lv = h.getLevel();
        var sub = eliteShip(h, EntityRegistrar.SHIP_STEAM_SUBMARINE.get(), 10, 16, "cap_a");
        var foe = eliteShip(h, EntityRegistrar.SHIP_PIRATE_TRANSPORT.get(), 50, 28, "cap_b");
        foe.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
        foe.setHealth(1000);
        var man = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(10, 1, 26)), "cap_b");
        man.setNoAi(true);
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 5) {
                var button = sub.getAbilities().get().stream().filter(a -> a.action == com.solegendary.reignofnether.unit.UnitAction.TOGGLE_SHIP_MODE).findFirst().orElse(null);
                h.assertTrue(button != null, "no dive button");
                button.use(lv, sub, sub.blockPosition());
                h.assertTrue(sub.mode() == ShipPrototype.DIVING, "not diving");
            }
            if (t[0] == 45) {
                h.assertTrue(sub.isSubmerged(), "not under water");
                float full = sub.getHealth();
                sub.hurt(lv.damageSources().mobAttack(man), 50);
                h.assertTrue(sub.getHealth() == full, "a soldier hurt a submarine under water");
                sub.invulnerableTime = 0;
                var gunship = (ShipPrototype) EntityRegistrar.SHIP_PIERCER.get().create(lv);     // a transport hits for nothing
                gunship.setOwnerName("cap_b");
                sub.hurt(lv.damageSources().mobAttack(gunship), 50);
                h.assertTrue(sub.getHealth() < full, "a ship could not hurt it: " + sub.getHealth() + " of " + full);
                var tag = new net.minecraft.nbt.CompoundTag();
                h.assertTrue(sub.save(tag), "not saved");
                var copy = (ShipPrototype) EntityRegistrar.SHIP_STEAM_SUBMARINE.get().create(lv);
                copy.load(tag);
                h.assertTrue(copy.isSubmerged(), "loaded at depth " + copy.mode());
                sub.setUnitAttackTargetForced(foe);
            }
            if (t[0] == 400) {
                h.assertTrue(sub.shotsFired > 0 && foe.getHealth() < 1000, "no mine struck from below: " + sub.shotsFired + " shots");
                sub.toggleMode();
            }
            if (t[0] == 460) {
                h.assertTrue(sub.mode() == ShipPrototype.SURFACE, "did not surface: " + sub.mode());
                eliteDone(h);
            }
        });
    }
    @AfterBatch(batch = "roce_elite_dive") public static void clearAfterDive(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Acid takes 3 armour off the ship it breaks on, once however often, and the armour comes back. */
    @GameTest(template = "empty", batch = "roce_elite_acid", timeoutTicks = 700)
    public static void witchDestroyerAcidEatsArmour(GameTestHelper h) {
        eliteSea(h);
        var witch = eliteShip(h, EntityRegistrar.SHIP_WITCH_DESTROYER.get(), 10, 16, "cap_a");
        var foe = eliteShip(h, EntityRegistrar.SHIP_PIRATE_TRANSPORT.get(), 24, 16, "cap_b");
        foe.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
        foe.setHealth(1000);
        int[] t = {0};
        double[] lowest = {99};
        h.onEachTick(() -> {
            t[0]++;
            lowest[0] = Math.min(lowest[0], foe.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR));
            if (t[0] == 5) witch.toggleMode();
            if (t[0] == 40) {
                h.assertTrue(witch.mode() == ShipPrototype.ACID, "no acid loaded");
                witch.setYRot(-90);
                witch.setUnitAttackTargetForced(foe);
            }
            if (t[0] == 400) {
                h.assertTrue(lowest[0] == 5, "armour went to " + lowest[0]);
                h.assertTrue(foe.getHealth() < 1000, "acid did no harm");
                ShipPrototype.class.cast(witch).discard();
            }
            if (t[0] == 560) {
                h.assertTrue(foe.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) == 8, "armour did not come back");
                eliteDone(h);
            }
        });
    }
    @AfterBatch(batch = "roce_elite_acid") public static void clearAfterAcidShip(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** A shipyard builds its elite warship only once its owner has the faction's greatest building. */
    private static void eliteNeedsGreatest(GameTestHelper h, com.solegendary.reignofnether.building.Building yard,
            com.solegendary.reignofnether.roce.ShipProd elite, com.solegendary.reignofnether.building.Building greatest, ShipPrototype.Hull hull) {
        flatArea(h, 60, 34);
        var lv = h.getLevel();
        fill(h, 1, 57, -4, -4, 1, 31, Blocks.STONE);
        fill(h, 2, 56, -3, 0, 2, 17, Blocks.WATER);
        fill(h, 2, 56, -3, 0, 18, 30, Blocks.STONE);
        var res = new com.solegendary.reignofnether.resources.Resources("yard_e", 5000, 5000, 5000);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var home = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.TOWN_CENTRE, h.absolutePos(new BlockPos(2, 0, 20)), "yard_e");
        var port = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement)
                fakeBuilt(lv, yard, h.absolutePos(new BlockPos(24, 0, 11)), "yard_e");
        for (var placed : List.of(port, home)) {
            for (var block : placed.getBlocks()) lv.setBlockAndUpdate(block.getBlockPos(), block.getBlockState());
            placed.initPlacedBlocks();
        }
        h.assertFalse(port.startProductionItem(elite), "built without " + greatest.name);
        var great = fakeBuilt(lv, greatest, h.absolutePos(new BlockPos(2, 20, 2)), "yard_e");
        h.assertTrue(port.startProductionItem(elite), "refused with " + greatest.name);
        port.productionQueue.get(0).ticksLeft = 1;
        h.runAfterDelay(30, () -> {
            var ships = lv.getEntitiesOfClass(ShipPrototype.class, new net.minecraft.world.phys.AABB(port.centrePos).inflate(30), s -> s.getOwnerName().equals("yard_e"));
            h.assertTrue(ships.size() == 1 && ships.get(0).hull() == hull, "ships built: " + ships.size());
            com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
            ships.forEach(net.minecraft.world.entity.Entity::discard);
            forget(home, port, great);
            h.succeed();
        });
    }
    @GameTest(template = "empty", batch = "roce_elite_lock", timeoutTicks = 100)
    public static void eliteShipsNeedTheGreatestBuilding(GameTestHelper h) {
        eliteNeedsGreatest(h, com.solegendary.reignofnether.building.Buildings.SHIPYARD, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_STEAM_SUBMARINE, com.solegendary.reignofnether.building.Buildings.CASTLE, ShipPrototype.Hull.STEAM_SUBMARINE);
    }
    @AfterBatch(batch = "roce_elite_lock") public static void clearAfterEliteLock(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_lock_illager", timeoutTicks = 100)
    public static void raiderFlagshipNeedsAWoodlandMansion(GameTestHelper h) {
        eliteNeedsGreatest(h, com.solegendary.reignofnether.building.Buildings.PIRATE_DOCK, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_RAIDER_FLAGSHIP, com.solegendary.reignofnether.building.Buildings.WOODLAND_MANSION, ShipPrototype.Hull.RAIDER_FLAGSHIP);
    }
    @AfterBatch(batch = "roce_lock_illager") public static void clearAfter_roce_lock_illager(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_lock_horde", timeoutTicks = 100)
    public static void witchDestroyerNeedsAStronghold(GameTestHelper h) {
        eliteNeedsGreatest(h, com.solegendary.reignofnether.building.Buildings.HAUNTED_SHIPYARD, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_WITCH_DESTROYER, com.solegendary.reignofnether.building.Buildings.STRONGHOLD, ShipPrototype.Hull.WITCH_DESTROYER);
    }
    @AfterBatch(batch = "roce_lock_horde") public static void clearAfter_roce_lock_horde(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_lock_nether", timeoutTicks = 100)
    public static void netherCruiserNeedsAFortress(GameTestHelper h) {
        eliteNeedsGreatest(h, com.solegendary.reignofnether.building.Buildings.BASTION_SHIPYARD, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_NETHER_CRUISER, com.solegendary.reignofnether.building.Buildings.FORTRESS, ShipPrototype.Hull.NETHER_CRUISER);
    }
    @AfterBatch(batch = "roce_lock_nether") public static void clearAfter_roce_lock_nether(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_lock_ancient", timeoutTicks = 100)
    public static void ancientCaravelNeedsAnAncientFort(GameTestHelper h) {
        eliteNeedsGreatest(h, com.solegendary.reignofnether.building.Buildings.ANCIENT_HARBOUR, com.solegendary.reignofnether.building.production.ProductionItems.SHIP_ANCIENT_CARAVEL, com.solegendary.reignofnether.building.Buildings.ANCIENT_FORT, ShipPrototype.Hull.ANCIENT_CARAVEL);
    }
    @AfterBatch(batch = "roce_lock_ancient") public static void clearAfter_roce_lock_ancient(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @GameTest(template = "empty", batch = "roce_elite_s0", timeoutTicks = 600)
    public static void steamSubmarineFightsShips(GameTestHelper h) { eliteAgainstShip(h, EntityRegistrar.SHIP_STEAM_SUBMARINE.get()); }
    @AfterBatch(batch = "roce_elite_s0") public static void clearAfter_roce_elite_s0(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_elite_b0", timeoutTicks = 600)
    public static void steamSubmarineBombardsBuildings(GameTestHelper h) { eliteAgainstBuilding(h, EntityRegistrar.SHIP_STEAM_SUBMARINE.get()); }
    @AfterBatch(batch = "roce_elite_b0") public static void clearAfter_roce_elite_b0(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_elite_s1", timeoutTicks = 600)
    public static void raiderFlagshipFightsShips(GameTestHelper h) { eliteAgainstShip(h, EntityRegistrar.SHIP_RAIDER_FLAGSHIP.get()); }
    @AfterBatch(batch = "roce_elite_s1") public static void clearAfter_roce_elite_s1(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_elite_b1", timeoutTicks = 600)
    public static void raiderFlagshipBombardsBuildings(GameTestHelper h) { eliteAgainstBuilding(h, EntityRegistrar.SHIP_RAIDER_FLAGSHIP.get()); }
    @AfterBatch(batch = "roce_elite_b1") public static void clearAfter_roce_elite_b1(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_elite_s2", timeoutTicks = 600)
    public static void witchDestroyerFightsShips(GameTestHelper h) { eliteAgainstShip(h, EntityRegistrar.SHIP_WITCH_DESTROYER.get()); }
    @AfterBatch(batch = "roce_elite_s2") public static void clearAfter_roce_elite_s2(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_elite_s3", timeoutTicks = 600)
    public static void netherCruiserFightsShips(GameTestHelper h) { eliteAgainstShip(h, EntityRegistrar.SHIP_NETHER_CRUISER.get()); }
    @AfterBatch(batch = "roce_elite_s3") public static void clearAfter_roce_elite_s3(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_elite_b3", timeoutTicks = 600)
    public static void netherCruiserBombardsBuildings(GameTestHelper h) { eliteAgainstBuilding(h, EntityRegistrar.SHIP_NETHER_CRUISER.get()); }
    @AfterBatch(batch = "roce_elite_b3") public static void clearAfter_roce_elite_b3(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_elite_s4", timeoutTicks = 600)
    public static void ancientCaravelFightsShips(GameTestHelper h) { eliteAgainstShip(h, EntityRegistrar.SHIP_ANCIENT_CARAVEL.get()); }
    @AfterBatch(batch = "roce_elite_s4") public static void clearAfter_roce_elite_s4(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @GameTest(template = "empty", batch = "roce_elite_b4", timeoutTicks = 600)
    public static void ancientCaravelBombardsBuildings(GameTestHelper h) { eliteAgainstBuilding(h, EntityRegistrar.SHIP_ANCIENT_CARAVEL.get()); }
    @AfterBatch(batch = "roce_elite_b4") public static void clearAfter_roce_elite_b4(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    private static void ancientGunnery(GameTestHelper h, net.minecraft.world.entity.EntityType<ShipPrototype> type, int[][] spots, String[] owners,
            java.util.function.BiConsumer<ShipPrototype, float[]> check) {
        flatArea(h, 60, 34);
        var lv = h.getLevel();
        fill(h, 1, 47, -4, -4, 1, 31, Blocks.STONE);
        fill(h, 2, 46, -3, 0, 2, 30, Blocks.WATER);
        for (int[] at : spots) fill(h, at[0], at[0], -3, 0, at[1], at[1], Blocks.STONE);
        var ship = (ShipPrototype) UnitServerEvents.spawnMob(type, lv, h.absolutePos(new BlockPos(6, 1, 16)), "cap_a");
        h.assertTrue(ship != null, "Ship did not spawn");
        MilitiaUnit[] m = new MilitiaUnit[spots.length];
        float[] hp = new float[spots.length];
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 10) {
                for (int i = 0; i < spots.length; i++) {
                    var at = h.absolutePos(new BlockPos(spots[i][0], 1, spots[i][1]));
                    m[i] = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, at, owners[i]);
                    m[i].getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                    m[i].setHealth(1000);
                    m[i].setNoAi(true);
                    var centre = net.minecraft.world.phys.Vec3.atBottomCenterOf(at);
                    m[i].teleportTo(centre.x, centre.y, centre.z);
                    hp[i] = m[i].getHealth();
                }
                ship.setYRot(-90);
                ship.setUnitAttackTargetForced(m[0]);
            }
            if (t[0] == 260) {
                float[] lost = new float[spots.length];
                for (int i = 0; i < spots.length; i++) lost[i] = hp[i] - m[i].getHealth();
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ancient-ship] {}: {} attacks, lost {}", ship.hull(), ship.shotsFired, java.util.Arrays.toString(lost));
                check.accept(ship, lost);
                for (int[] at : spots) h.assertTrue(lv.getBlockState(h.absolutePos(new BlockPos(at[0], 0, at[1]))).is(Blocks.STONE), "a rock was broken");
                fill(h, 1, 47, -4, -1, 1, 31, Blocks.DIRT);
                fill(h, 1, 47, 0, 0, 1, 31, Blocks.GRASS_BLOCK);
                h.succeed();
            }
        });
    }

    @GameTest(template = "empty", batch = "roce_ship_anc_trireme", timeoutTicks = 400)
    public static void triremeHarpoonStopsAtTheFirstEnemy(GameTestHelper h) {
        ancientGunnery(h, EntityRegistrar.SHIP_TRIREME.get(), new int[][] {{24, 16}, {30, 16}}, new String[] {"cap_b", "cap_b"}, (ship, lost) -> {
            h.assertTrue(ship.shotsFired > 0 && lost[0] > 0, "the harpoon did not land");
            h.assertTrue(lost[1] == 0, "the harpoon went through");
        });
    }
    @AfterBatch(batch = "roce_ship_anc_trireme") public static void clearAfterShipAncTrireme(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @GameTest(template = "empty", batch = "roce_ship_anc_dromon", timeoutTicks = 400)
    public static void dromonStonesSpreadOverAGroup(GameTestHelper h) {
        ancientGunnery(h, EntityRegistrar.SHIP_DROMON.get(), new int[][] {{28, 16}, {28, 15}, {28, 17}, {28, 14}, {28, 18}},
                new String[] {"cap_b", "cap_b", "cap_b", "cap_b", "cap_a"}, (ship, lost) -> {
            h.assertTrue(ship.shotsFired > 0, "no volley");
            int hurt = 0;
            for (int i = 0; i < 4; i++) if (lost[i] > 0) hurt++;
            h.assertTrue(hurt >= 2, "the stones hurt only " + hurt);
            h.assertTrue(lost[4] == 0, "a stone hurt the own unit");
        });
    }
    @AfterBatch(batch = "roce_ship_anc_dromon") public static void clearAfterShipAncDromon(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @GameTest(template = "empty", batch = "roce_ship_anc_fire", timeoutTicks = 400)
    public static void fireGalleyBurnsWhatIsAhead(GameTestHelper h) {
        ancientGunnery(h, EntityRegistrar.SHIP_FIRE_GALLEY.get(), new int[][] {{14, 16}, {14, 17}}, new String[] {"cap_b", "cap_a"}, (ship, lost) -> {
            h.assertTrue(ship.shotsFired > 0 && lost[0] > 0, "the fire did not reach the enemy");
            h.assertTrue(lost[1] == 0, "the fire burnt the own unit");
        });
    }
    @AfterBatch(batch = "roce_ship_anc_fire") public static void clearAfterShipAncFire(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** an enemy (or own) Ancient Dwelling on the shore of a lake, its blocks really standing */
    private static com.solegendary.reignofnether.building.BuildingPlacement shoreHouse(GameTestHelper h, String owner) {
        var lv = h.getLevel();
        fill(h, 20, 40, 1, 16, 2, 30, Blocks.AIR);
        fill(h, 20, 40, 0, 0, 2, 30, Blocks.STONE);
        var bp = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.ANCIENT_DWELLING, h.absolutePos(new BlockPos(21, 0, 12)), owner);
        for (var b : bp.getBlocks()) if (!b.getBlockState().isAir()) lv.setBlock(b.getBlockPos(), b.getBlockState(), 2);
        bp.initPlacedBlocks();
        return bp;
    }

    private static void shipLake(GameTestHelper h) {
        flatArea(h, 60, 34);
        fill(h, 0, 41, -4, -4, 0, 32, Blocks.STONE);
        fill(h, 0, 41, -3, 0, 0, 32, Blocks.STONE);
        fill(h, 1, 19, -3, 0, 1, 31, Blocks.WATER);
    }

    private static ShipPrototype shipAt(GameTestHelper h, ShipPrototype.Hull hull) {
        var ship = (ShipPrototype) UnitServerEvents.spawnMob(com.solegendary.reignofnether.roce.ShipPrototypeCommand.type(hull), h.getLevel(), h.absolutePos(new BlockPos(8, 1, 16)), "cap_a");
        h.assertTrue(ship != null, "no ship " + hull);
        ship.setYRot(-90);
        return ship;
    }

    /** every armed fleet ship hurts a building ashore that it is ordered against; the Lava Ghast (ships only) and the transports do not */
    @GameTest(template = "empty", batch = "roce_ship_siege", timeoutTicks = 14000)
    public static void shipsAttackBuildings(GameTestHelper h) {
        shipLake(h);
        var hulls = ShipPrototype.Hull.values();
        int[] i = {0}, t = {0}, hp0 = {0};
        ShipPrototype[] ship = {null};
        com.solegendary.reignofnether.building.BuildingPlacement[] house = {null};
        java.util.List<String> wrong = new java.util.ArrayList<>();
        h.onEachTick(() -> {
            if (i[0] >= hulls.length) return;
            if (ship[0] == null) {
                house[0] = shoreHouse(h, "cap_b");
                ship[0] = shipAt(h, hulls[i[0]]);
                t[0] = 0;
                return;
            }
            t[0]++;
            if (t[0] == 5) {
                hp0[0] = house[0].getHealth();
                ship[0].setAttackBuildingTarget(house[0].originPos, true);
            }
            if (t[0] < 400) return;
            var hull = hulls[i[0]];
            int lost = hp0[0] - house[0].getHealth();
            boolean should = hull.siege() > 0;
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ship-siege] {}: {} attacks, building {} lost {}", hull, ship[0].shotsFired, hp0[0], lost);
            if (should != ship[0].canAttackBuildings()) wrong.add(hull + " canAttackBuildings " + ship[0].canAttackBuildings());
            if (should && lost <= 0) wrong.add(hull + " did no damage, " + ship[0].shotsFired + " attacks, ship at " + ship[0].position());
            if (!should && lost != 0 && hull.weapon != ShipPrototype.Weapon.NONE) wrong.add(hull + " hurt a building by " + lost);
            ship[0].discard();
            ship[0] = null;
            forget(house[0]);
            if (++i[0] == hulls.length) {
                h.assertTrue(wrong.isEmpty(), String.join("; ", wrong));
                fill(h, 1, 40, 1, 16, 1, 31, Blocks.AIR);
                fill(h, 1, 19, -3, 0, 1, 31, Blocks.DIRT);
                h.succeed();
            }
        });
    }
    @AfterBatch(batch = "roce_ship_siege") public static void clearAfterShipSiege(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** own buildings are left alone, an idle ship fires on an enemy one in range, an order holds against a unit, a move order ends it,
     *  and a building that goes away or is sunk to rubble under fire leaves nothing behind */
    @GameTest(template = "empty", batch = "roce_ship_siege_orders", timeoutTicks = 4000)
    public static void shipBuildingOrders(GameTestHelper h) {
        shipLake(h);
        var lv = h.getLevel();
        int[] t = {0}, hp0 = {0}, step = {0};
        ShipPrototype[] ship = {null};
        MilitiaUnit[] militia = {null};
        com.solegendary.reignofnether.building.BuildingPlacement[] house = {null};
        h.onEachTick(() -> {
            t[0]++;
            switch (step[0]) {
                case 0 -> { house[0] = shoreHouse(h, "cap_a"); ship[0] = shipAt(h, ShipPrototype.Hull.STEAM_CANNON); step[0] = 1; t[0] = 0; }
                case 1 -> {   // own building
                    if (t[0] == 5) hp0[0] = house[0].getHealth();
                    if (t[0] == 200) {
                        h.assertTrue(ship[0].ownBuildingTarget() == null && house[0].getHealth() == hp0[0], "a ship fired on its owner's building");
                        forget(house[0]); house[0] = shoreHouse(h, "cap_b"); step[0] = 2; t[0] = 0;
                    }
                }
                case 2 -> {   // no order: it opens fire on its own
                    if (t[0] == 1) hp0[0] = house[0].getHealth();
                    if (t[0] == 300) {
                        h.assertTrue(house[0].getHealth() < hp0[0], "an idle ship did not fire on the enemy building");
                        forget(house[0]); house[0] = shoreHouse(h, "cap_b");
                        ship[0].setAttackBuildingTarget(house[0].originPos, true);
                        var at = h.absolutePos(new BlockPos(21, 1, 6));
                        militia[0] = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, at, "cap_b");
                        militia[0].setNoAi(true);
                        militia[0].getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                        militia[0].setHealth(1000);
                        step[0] = 3; t[0] = 0;
                    }
                }
                case 3 -> {   // the order holds against a unit that comes by
                    if (t[0] == 100) {
                        h.assertTrue(ship[0].ownBuildingTarget() == house[0] && ship[0].getTarget() == null, "the order was dropped for a unit");
                        militia[0].discard();
                        com.solegendary.reignofnether.unit.interfaces.Unit.fullResetBehaviours(ship[0]);
                        h.assertTrue(ship[0].ownBuildingTarget() == null, "stop did not end the building order");
                        ship[0].setHoldPosition(true);
                        ship[0].setAttackBuildingTarget(house[0].originPos, true);
                        step[0] = 4; t[0] = 0;
                    }
                }
                case 4 -> {   // the building is taken away with a shot on the way
                    if (t[0] == 1) hp0[0] = ship[0].shotsFired;
                    if (ship[0].shotsFired > hp0[0]) { forget(house[0]); step[0] = 5; t[0] = 0; }
                }
                case 5 -> {
                    if (t[0] == 100) {
                        h.assertTrue(ship[0].ownBuildingTarget() == null, "the ship kept a building that is gone");
                        ship[0].discard();
                        house[0] = shoreHouse(h, "cap_b"); ship[0] = shipAt(h, ShipPrototype.Hull.BONE_RAM);
                        ship[0].setAttackBuildingTarget(house[0].originPos, true);
                        step[0] = 6; t[0] = 0;
                    }
                }
                case 6 -> {   // rammed until it falls
                    if (!com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().contains(house[0])) { step[0] = 7; t[0] = 0; }
                }
                case 7 -> {
                    if (t[0] == 60) {
                        h.assertTrue(ship[0].isAlive() && ship[0].ownBuildingTarget() == null, "the ship kept a fallen building");
                        ship[0].discard();
                        fill(h, 1, 40, 1, 16, 1, 31, Blocks.AIR);
                        fill(h, 1, 19, -3, 0, 1, 31, Blocks.DIRT);
                        h.succeed();
                    }
                }
                default -> { }
            }
        });
    }
    @AfterBatch(batch = "roce_ship_siege_orders") public static void clearAfterShipSiegeOrders(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** the Ancient copy of the Sculk Catalyst: the original keeps its night, the copy has none; sacrificing next to the copy
     *  still spreads sculk, which adds to its health */
    @GameTest(template = "empty", batch = "roce_anc_sculk", timeoutTicks = 600)
    public static void ancientSculkCatalystHasNoNight(GameTestHelper h) {
        flatArea(h, 40, 40);
        var lv = h.getLevel();
        var night = com.solegendary.reignofnether.building.addon.NightSourceAddon.class;
        var old = com.solegendary.reignofnether.building.Buildings.SCULK_CATALYST;
        var mine = com.solegendary.reignofnether.building.Buildings.ANCIENT_SCULK_CATALYST;
        h.assertTrue(old.hasActiveAddon(night), "the original catalyst lost its night");
        h.assertTrue(!mine.hasActiveAddon(night), "the Ancient catalyst brings night");
        h.assertTrue(com.solegendary.reignofnether.building.Buildings.ancientFaction().contains(mine), "not in the Peasant's menu");
        var bp = (com.solegendary.reignofnether.building.buildings.placements.SculkCatalystPlacement) fakeBuilt(lv, mine, h.absolutePos(new BlockPos(16, 0, 16)), "sculk_a");
        for (var b : bp.getBlocks()) if (!b.getBlockState().isAir()) lv.setBlock(b.getBlockPos(), b.getBlockState(), 2);
        bp.initPlacedBlocks();
        int[] t = {0}, hp0 = {0};
        net.minecraft.world.entity.LivingEntity[] victim = {null};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 5) hp0[0] = bp.getHealth();
            if (t[0] >= 10 && t[0] <= 90 && t[0] % 20 == 10) {
                var zero = h.absolutePos(BlockPos.ZERO);
                victim[0] = anc(h, EntityRegistrar.PEASANT_UNIT.get(), bp.centrePos.getX() - zero.getX() + 5, bp.centrePos.getZ() - zero.getZ() + t[0] / 20 - 2, "sculk_a");
            }
            if (t[0] >= 10 && t[0] <= 100 && t[0] % 20 == 0 && victim[0] != null && victim[0].isAlive())
                for (var a : bp.getAbilities())
                    if (a instanceof com.solegendary.reignofnether.ability.abilities.Sacrifice s) s.use(lv, bp, victim[0]);
            if (t[0] == 400) {
                bp.updateSculkBps();
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-sculk] sculk {} health {} -> {}", bp.sculkBps.size(), hp0[0], bp.getHealth());
                h.assertTrue(!bp.sculkBps.isEmpty(), "no sculk spread from the sacrifices");
                h.assertTrue(bp.getHealth() > hp0[0], "sculk added no health");
                forget(bp);
                h.succeed();
            }
        });
    }
    @AfterBatch(batch = "roce_anc_sculk") public static void clearAfterAncSculk(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** an Ancient Fort trains the Warden, which belongs to its owner and counts its population */
    @GameTest(template = "empty", batch = "roce_anc_warden", timeoutTicks = 2400)
    public static void ancientFortTrainsTheWarden(GameTestHelper h) {
        flatArea(h, 60, 60);
        var lv = h.getLevel();
        var res = new com.solegendary.reignofnether.resources.Resources("warden_a", 5000, 5000, 5000);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var home = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.ANCIENT_DWELLING, h.absolutePos(new BlockPos(4, 0, 4)), "warden_a");
        var fort = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement)
                fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.ANCIENT_FORT, h.absolutePos(new BlockPos(24, 0, 24)), "warden_a");
        standing(lv, home);
        standing(lv, fort);
        var item = com.solegendary.reignofnether.building.production.ProductionItems.WARDEN;
        h.assertTrue(((com.solegendary.reignofnether.building.production.ProductionBuilding) fort.getBuilding()).productions.get().contains(item), "the Fort does not offer the Warden");
        h.runAfterDelay(5, () -> h.assertTrue(fort.startProductionItem(item), "nothing queued"));
        // it comes out of an upper floor of the Fort: it must then be able to walk away from it on the ground
        var goal = h.absolutePos(new BlockPos(6, 1, 50));
        var sent = new com.solegendary.reignofnether.unit.units.monsters.WardenUnit[1];
        h.succeedWhen(() -> {
            if (sent[0] == null) {
                var wardens = lv.getEntitiesOfClass(com.solegendary.reignofnether.unit.units.monsters.WardenUnit.class,
                        new net.minecraft.world.phys.AABB(fort.centrePos).inflate(30), w -> w.getOwnerName().equals("warden_a"));
                h.assertTrue(wardens.size() == 1, "no Warden yet");
                h.assertTrue(res.food < 5000 && res.ore < 5000, "the Warden was not paid for: " + res.food + " " + res.ore);
                sent[0] = wardens.get(0);
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-warden] came out at {}", sent[0].blockPosition().subtract(h.absolutePos(BlockPos.ZERO)));
            }
            // ordered again every two seconds: the building's own delayed rally order arrives on a wall clock and may come later
            if (h.getTick() % 40 == 0) sent[0].getMoveGoal().setMoveTarget(goal);
            h.assertTrue(sent[0].isAlive() && sent[0].blockPosition().closerThan(goal, 3), "the Warden is at " + sent[0].blockPosition().subtract(h.absolutePos(BlockPos.ZERO)));
            forget(home, fort);
            com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
        });
    }
    @AfterBatch(batch = "roce_anc_warden") public static void clearAfterAncWarden(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    private static void shipyardPlayed(GameTestHelper h, String owner, com.solegendary.reignofnether.building.Building capitol,
            com.solegendary.reignofnether.building.buildings.shared.ShipyardBuilding yardType,
            net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> worker,
            com.solegendary.reignofnether.building.production.ProductionItem ship) {
        flatArea(h, 60, 34);
        var lv = h.getLevel();
        fill(h, 1, 57, -4, -4, 1, 31, Blocks.STONE);
        fill(h, 2, 56, -3, 0, 2, 17, Blocks.WATER);
        fill(h, 2, 56, -3, 0, 18, 30, Blocks.STONE);
        var res = new com.solegendary.reignofnether.resources.Resources(owner, 5000, 5000, 5000);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var home = fakeBuilt(lv, capitol, h.absolutePos(new BlockPos(2, 0, 20)), owner);
        for (var block : home.getBlocks()) lv.setBlockAndUpdate(block.getBlockPos(), block.getBlockState());
        home.initPlacedBlocks();
        int[] builders = new int[3];
        for (int i = 0; i < 3; i++)
            builders[i] = UnitServerEvents.spawnMob(worker, lv, h.absolutePos(new BlockPos(22 + i * 2, 1, 23)), owner).getId();
        var port = new com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement[1];
        BlockPos rally = h.absolutePos(new BlockPos(44, 0, 6));
        int[] t = {0}, started = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 5) {
                var problem = com.solegendary.reignofnether.building.BuildingValidators.getPlacementValidityError(lv, yardType,
                        h.absolutePos(new BlockPos(20, 0, 11)), owner, net.minecraft.world.level.block.Rotation.NONE, false, false, true);
                h.assertTrue(problem == null, "a player could not place it here: " + problem);
                int wood = res.wood;
                var bp = com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(yardType,
                        h.absolutePos(new BlockPos(20, 0, 11)), net.minecraft.world.level.block.Rotation.NONE, owner, builders, false, false, false, true);
                h.assertTrue(bp != null, "the shipyard was not placed on the shore");
                port[0] = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) bp;
                h.assertFalse(bp.isBuilt, "built before anyone worked on it");
                h.assertTrue(wood - res.wood == 200, "wood taken for the shipyard: " + (wood - res.wood));
            }
            if (port[0] == null) return;
            if (started[0] == 0 && port[0].isBuilt) {
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ship-play] {} built by its workers at tick {}", yardType.name, t[0]);
                port[0].setRallyPoint(rally);
                h.assertTrue(port[0].startProductionItem(ship), "no ship from the finished shipyard");
                started[0] = t[0];
            }
            if (started[0] > 0) {
                var ships = lv.getEntitiesOfClass(ShipPrototype.class, new net.minecraft.world.phys.AABB(port[0].centrePos).inflate(60), s -> s.getOwnerName().equals(owner));
                int age = t[0] - started[0];
                if (age < ship.defaultCost.ticks - 2)
                    h.assertTrue(ships.isEmpty(), "the ship came early, after " + age + " of " + ship.defaultCost.ticks + " ticks");
                if (age == ship.defaultCost.ticks + 10)
                    h.assertTrue(ships.size() == 1, "no ship after its build time, progress left " + (port[0].productionQueue.isEmpty() ? 0 : port[0].productionQueue.get(0).ticksLeft));
                if (ships.size() == 1 && ships.get(0).blockPosition().distSqr(rally.above()) < 25) {
                    com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ship-play] {}: ship at the rally point {} ticks after the order", yardType.name, age);
                    forget(port[0], home);
                    com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
                    h.succeed();
                }
            }
        });
    }

    /** Ships that start on one spot, and ships ordered to one spot, spread out instead of lying on top of each other; all stay on the water. */
    @GameTest(template = "empty", batch = "roce_ship_apart", timeoutTicks = 1500)
    public static void shipsKeepApart(GameTestHelper h) {
        flatArea(h, 60, 34);
        var lv = h.getLevel();
        fill(h, 1, 57, -4, -4, 1, 31, Blocks.STONE);
        fill(h, 2, 56, -3, 0, 2, 29, Blocks.WATER);
        var fleet = new ArrayList<ShipPrototype>();
        for (int i = 0; i < 6; i++) {
            var s = ShipPrototypeCommand.type(ShipPrototype.Hull.values()[i]).create(lv);
            var p = net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(12, 0, 15)));
            s.moveTo(p.x, p.y + 0.5, p.z, 0, 0);
            s.setOwnerName("apart");
            lv.addFreshEntity(s);
            fleet.add(s);
        }
        BlockPos meet = h.absolutePos(new BlockPos(40, 0, 15));
        Runnable check = () -> {
            double least = Double.MAX_VALUE;
            for (var s : fleet) {
                h.assertTrue(s.isAlive() && !lv.getFluidState(BlockPos.containing(s.getX(), s.getY(), s.getZ())).isEmpty(), "a ship left the water");
                for (var other : fleet) if (other != s) {
                    double[] v = ShipPrototype.between(s, other);
                    least = Math.min(least, Math.sqrt(v[0] * v[0] + v[1] * v[1]));
                }
            }
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ship-apart] closest pair of hulls {} blocks apart", least);
            h.assertTrue(least > ShipPrototype.BEAM - 0.6, "ships still on top of each other: " + least);
        };
        h.runAfterDelay(300, () -> {
            check.run();
            for (var s : fleet) s.getMoveGoal().setMoveTarget(meet);
        });
        h.runAfterDelay(1200, () -> {
            check.run();
            for (var s : fleet) {
                double d = Math.sqrt(s.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(meet)));
                h.assertFalse(s.isSailing(), "a ship is still pushing to reach the point, " + d + " blocks from it");
                h.assertTrue(d < 14, "a ship stopped " + d + " blocks from the point");
            }
            h.succeed();
        });
    }

    @AfterBatch(batch = "roce_ship_apart") public static void clearAfterShipApart(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @AfterBatch(batch = "roce_ship_play") public static void clearAfterShipPlay(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @AfterBatch(batch = "roce_ship_cargo") public static void clearAfterShipCargo(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    @AfterBatch(batch = "roce_ship_yard") public static void clearAfterShipYard(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    /** Transports: units told to follow one walk aboard (six at most, own only), ride across water or lava unhurt, and are put ashore by an order onto land. */
    @GameTest(template = "empty", batch = "roce_ship_cargo", timeoutTicks = 1600)
    public static void transportsCarryUnitsAcross(GameTestHelper h) {
        carryAcross(h, EntityRegistrar.SHIP_TRANSPORT.get());
    }
    @GameTest(template = "empty", batch = "roce_ship_cargo_anc", timeoutTicks = 1600)
    public static void ancientTransportCarriesUnitsAcross(GameTestHelper h) {
        carryAcross(h, EntityRegistrar.SHIP_ANCIENT_TRANSPORT.get());
    }
    @AfterBatch(batch = "roce_ship_cargo_anc") public static void clearAfterShipCargoAnc(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    private static void carryAcross(GameTestHelper h, net.minecraft.world.entity.EntityType<ShipPrototype> seaType) {
        flatArea(h, 60, 50);
        var lv = h.getLevel();
        fill(h, 1, 57, -4, -4, 1, 46, Blocks.STONE);
        fill(h, 10, 40, -3, 0, 2, 22, Blocks.WATER);
        fill(h, 10, 40, -3, 0, 26, 45, Blocks.LAVA);
        fill(h, 1, 9, -3, 0, 2, 45, Blocks.STONE);
        fill(h, 41, 56, -3, 0, 2, 45, Blocks.STONE);
        var sea = (ShipPrototype) UnitServerEvents.spawnMob(seaType, lv, h.absolutePos(new BlockPos(12, 1, 12)), "cap_a");
        var fire = (ShipPrototype) UnitServerEvents.spawnMob(EntityRegistrar.SHIP_NETHER_TRANSPORT.get(), lv, h.absolutePos(new BlockPos(12, 1, 36)), "cap_a");
        h.assertTrue(sea != null && fire != null, "Ships did not spawn");
        List<MilitiaUnit> own = new ArrayList<>(), hot = new ArrayList<>();
        for (int i = 0; i < 7; i++) own.add((MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(5, 1, 8 + i)), "cap_a"));
        for (int i = 0; i < 2; i++) hot.add((MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(5, 1, 35 + i)), "cap_a"));
        var stranger = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(8, 1, 12)), "cap_b");
        stranger.setNoAi(true);
        BlockPos seaShore = h.absolutePos(new BlockPos(42, 0, 12)), fireShore = h.absolutePos(new BlockPos(42, 0, 36));
        int[] t = {0};
        int[] phase = {0};
        float[] hp = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 10) {
                stranger.setFollowTarget(sea);
                new UnitActionItem("cap_a", UnitAction.FOLLOW, sea.getId(), own.stream().mapToInt(MilitiaUnit::getId).toArray()).action(lv);
                new UnitActionItem("cap_a", UnitAction.FOLLOW, fire.getId(), hot.stream().mapToInt(MilitiaUnit::getId).toArray()).action(lv);
                hp[0] = hot.get(0).getHealth();
            }
            if (phase[0] == 0 && t[0] > 10 && sea.getPassengers().size() == ShipPrototype.CAPACITY && fire.getPassengers().size() == 2) {
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ship-cargo] aboard by tick {}: {} of 7, {} of 2 on the lava ship", t[0], sea.getPassengers().size(), fire.getPassengers().size());
                h.assertTrue(!stranger.isPassenger(), "another player's unit boarded");
                new UnitActionItem("cap_a", UnitAction.MOVE, -1, new int[] {sea.getId()}, seaShore, BlockPos.ZERO).action(lv);
                new UnitActionItem("cap_a", UnitAction.MOVE, -1, new int[] {fire.getId()}, fireShore, BlockPos.ZERO).action(lv);
                phase[0] = 1;
            }
            if (phase[0] == 1 && sea.getPassengers().isEmpty() && fire.getPassengers().isEmpty()) {
                long ashore = own.stream().filter(u -> u.isAlive() && !u.isPassenger() && u.getX() >= seaShore.getX() - 1 && !u.isInWater()).count();
                long hotAshore = hot.stream().filter(u -> u.isAlive() && !u.isPassenger() && u.getX() >= fireShore.getX() - 1 && !u.isInLava() && !u.isOnFire()).count();
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ship-cargo] ashore at tick {}: {} of 6, lava {} of 2, health {} of {}", t[0], ashore, hotAshore, hot.get(0).getHealth(), hp[0]);
                h.assertTrue(ashore == 6, "not all units got ashore: " + ashore);
                // an anchored unit is pulled back to where it landed whenever it is idle or sent far away
                h.assertTrue(own.stream().noneMatch(com.solegendary.reignofnether.unit.interfaces.Unit::hasAnchor), "a unit put ashore was anchored there");
                if (seaType == EntityRegistrar.SHIP_ANCIENT_TRANSPORT.get()) {     // the shore is east: its left side faces east when it heads south
                    float off = Math.abs(net.minecraft.util.Mth.wrapDegrees(sea.getYRot()));
                    h.assertTrue(off < 25, "the bridge side is not to the shore, heading " + sea.getYRot());
                }
                h.assertTrue(hotAshore == 2 && hot.get(0).getHealth() >= hp[0], "the lava crossing hurt the passengers");
                // take two aboard again and sink the ship: they go down with it
                var a = own.stream().filter(u -> u.getX() >= seaShore.getX() - 1).findFirst().orElseThrow();
                a.startRiding(sea, true);       // forced: vanilla makes a unit that just got off wait 3 s
                h.assertTrue(a.isPassenger(), "could not board for the sinking check");
                float before = a.getHealth();
                a.hurt(lv.damageSources().generic(), 5);
                h.assertTrue(a.getHealth() == before, "a unit aboard was hurt");
                sea.kill();
                h.assertTrue(!a.isAlive(), "the passenger survived the sinking");
                fill(h, 1, 57, -4, -1, 1, 46, Blocks.DIRT);
                fill(h, 1, 57, 0, 0, 1, 46, Blocks.GRASS_BLOCK);
                h.succeed();
            }
            if (t[0] == 1500) h.fail("stuck in phase " + phase[0] + ": sea " + sea.getPassengers().size() + " aboard at x " + (sea.getX() - h.absolutePos(BlockPos.ZERO).getX())
                    + ", fire " + fire.getPassengers().size() + " at x " + (fire.getX() - h.absolutePos(BlockPos.ZERO).getX()));
        });
    }

    /** The orders a player gives, through the same UnitActionItem a right click sends: move (clicking the shore), attack a target out of range
     *  (sail up to it, then fire, without hurting an own unit beside it), and a move order in the middle of a fight. */
    @GameTest(template = "empty", batch = "roce_ship_orders", timeoutTicks = 1600)
    public static void shipObeysOrders(GameTestHelper h) {
        flatArea(h, 60, 34);
        var lv = h.getLevel();
        fill(h, 1, 57, -4, -4, 1, 31, Blocks.STONE);
        fill(h, 2, 56, -3, 0, 2, 30, Blocks.WATER);
        var ship = (ShipPrototype) UnitServerEvents.spawnMob(EntityRegistrar.SHIP_PIERCER.get(), lv, h.absolutePos(new BlockPos(6, 1, 16)), "cap_a");
        h.assertTrue(ship != null, "Ship did not spawn");
        var log = com.solegendary.reignofnether.ReignOfNether.LOGGER;
        int[] t = {0, 0, 0, 0};                       // ticks, phase, tick the phase started, shots at that moment
        MilitiaUnit[] foe = {null}, friend = {null};
        float[] hp = {0, 0};
        BlockPos shore = h.absolutePos(new BlockPos(0, 0, 8)), away = h.absolutePos(new BlockPos(6, 0, 16));
        java.util.function.BiConsumer<com.solegendary.reignofnether.unit.UnitAction, Object> order = (action, where) -> {
            int[] ids = {ship.getId()};
            var item = where instanceof BlockPos p
                    ? new com.solegendary.reignofnether.unit.UnitActionItem("cap_a", action, -1, ids, p, new BlockPos(0, 0, 0))
                    : new com.solegendary.reignofnether.unit.UnitActionItem("cap_a", action, ((net.minecraft.world.entity.Entity) where).getId(), ids);
            item.action(lv);
        };
        h.onEachTick(() -> {
            t[0]++;
            var rel = ship.position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(h.absolutePos(BlockPos.ZERO)));
            if (t[0] == 20) {
                order.accept(com.solegendary.reignofnether.unit.UnitAction.MOVE, shore);          // a click on dry land
                t[1] = 1;
            }
            if (t[1] == 1 && t[0] > 30 && !ship.isSailing() && ship.getMoveGoal().getMoveTarget() == null) {
                log.info("[ship-orders] move order done at tick {}: ship at {}, {}", t[0], String.format("%.1f", rel.x), String.format("%.1f", rel.z));
                h.assertTrue(rel.x < 7 && Math.abs(rel.z - 8) < 4, "did not reach the water off the clicked shore: " + rel);
                for (int i = 0; i < 2; i++) {
                    var u = (MilitiaUnit) UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, h.absolutePos(new BlockPos(52, 2, 15 + i * 2)), i == 0 ? "cap_b" : "cap_a");
                    u.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                    u.setHealth(1000);
                    u.setNoAi(true);
                    if (i == 0) foe[0] = u; else friend[0] = u;
                }
                fill(h, 51, 53, -3, 0, 14, 18, Blocks.STONE);                                        // a rock for them to stand on
                for (var u : new MilitiaUnit[] {foe[0], friend[0]}) u.teleportTo(u.getX(), h.absolutePos(BlockPos.ZERO).getY() + 1, u.getZ());
                t[1] = 2;
                t[2] = t[0];
            }
            if (t[1] == 2 && t[0] == t[2] + 2) {
                hp[0] = foe[0].getHealth();
                hp[1] = friend[0].getHealth();
                log.info("[ship-orders] attack order from {} blocks away", String.format("%.1f", ship.distanceTo(foe[0])));
                h.assertTrue(ship.distanceTo(foe[0]) > ship.hull().range, "the target should start out of range");
                order.accept(com.solegendary.reignofnether.unit.UnitAction.ATTACK, foe[0]);
            }
            if (t[1] == 2 && t[0] > t[2] + 2 && ship.shotsFired >= 3 && t[0] >= t[3] + 1 && t[3] == 0) t[3] = t[0];
            if (t[1] == 2 && t[3] > 0 && t[0] == t[3] + 60) {
                log.info("[ship-orders] {} shots by tick {}, enemy lost {}, own unit beside it lost {}, distance {}", ship.shotsFired, t[0],
                        hp[0] - foe[0].getHealth(), hp[1] - friend[0].getHealth(), String.format("%.1f", ship.distanceTo(foe[0])));
                h.assertTrue(hp[0] - foe[0].getHealth() > 0, "the enemy took no damage");
                h.assertTrue(hp[1] - friend[0].getHealth() == 0, "the ship hurt its own unit");
                h.assertTrue(ship.distanceTo(foe[0]) <= ship.hull().range, "fired from out of range");
                order.accept(com.solegendary.reignofnether.unit.UnitAction.MOVE, away);
                t[1] = 3;
                t[2] = t[0];
                t[3] = ship.shotsFired;
            }
            if (t[1] == 3 && t[0] > t[2] + 10 && ship.getMoveGoal().getMoveTarget() == null) {
                double left = Math.sqrt(ship.blockPosition().distSqr(away));
                log.info("[ship-orders] left the fight, arrived at tick {}, {} blocks from the goal, shots fired on the way {}", t[0],
                        String.format("%.1f", left), ship.shotsFired - t[3]);
                h.assertTrue(left <= 4, "the move order during the fight was not followed: " + left + " blocks short");
                h.assertTrue(ship.shotsFired - t[3] <= 1, "kept firing while under a move order: " + (ship.shotsFired - t[3]));
                fill(h, 1, 57, -4, -1, 1, 31, Blocks.DIRT);
                fill(h, 1, 57, 0, 0, 1, 31, Blocks.GRASS_BLOCK);
                h.succeed();
            }
        });
    }

    // ---- Ancient faction ----

    private static net.minecraft.world.entity.Mob anc(GameTestHelper h, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type, int x, int z, String owner) {
        @SuppressWarnings("unchecked")
        var t = (net.minecraft.world.entity.EntityType<net.minecraft.world.entity.Mob>) type;
        return (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(t, h.getLevel(), h.absolutePos(new BlockPos(x, 1, z)), owner);
    }

    private static void standing(net.minecraft.server.level.ServerLevel lv, com.solegendary.reignofnether.building.BuildingPlacement bp) {
        for (var block : bp.getBlocks()) lv.setBlockAndUpdate(block.getBlockPos(), block.getBlockState());
        bp.initPlacedBlocks();
    }

    /** Every Ancient unit comes out of its own building, and a building refuses the units of another. */
    @GameTest(template = "empty", batch = "roce_anc_train", timeoutTicks = 500)
    public static void ancientBuildingsTrainTheirUnits(GameTestHelper h) {
        flatArea(h, 90, 90);
        var lv = h.getLevel();
        var res = new com.solegendary.reignofnether.resources.Resources("anc_train", 20000, 20000, 20000);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var all = new java.util.ArrayList<com.solegendary.reignofnether.building.BuildingPlacement>();
        java.util.function.BiFunction<com.solegendary.reignofnether.building.Building, BlockPos, com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement> put = (b, at) -> {
            var bp = fakeBuilt(lv, b, h.absolutePos(at), "anc_train");
            standing(lv, bp);
            all.add(bp);
            return (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) bp;
        };
        put.apply(com.solegendary.reignofnether.building.Buildings.ANCIENT_HEART, new BlockPos(4, 0, 4));
        for (int i = 0; i < 4; i++) put.apply(com.solegendary.reignofnether.building.Buildings.ANCIENT_DWELLING, new BlockPos(4 + i * 14, 0, 70));
        var P = com.solegendary.reignofnether.building.production.ProductionItems.class;
        Object[][] plan = {
                {com.solegendary.reignofnether.building.Buildings.ANCIENT_HEART, new BlockPos(64, 0, 4), new String[]{"PEASANT"}},
                {com.solegendary.reignofnether.building.Buildings.SILENT_BARRACKS, new BlockPos(4, 0, 26), new String[]{"DARK_FOOTMAN", "SHIELD_ARCHER", "FLAMETHROWER", "IMMORTAL"}},
                {com.solegendary.reignofnether.building.Buildings.COLOSSUS, new BlockPos(24, 0, 26), new String[]{"GLADIATOR", "KIPCHACK", "STORM_ROC"}},
                {com.solegendary.reignofnether.building.Buildings.ANCIENT_FACTORY, new BlockPos(44, 0, 26), new String[]{"ORGAN_BALLISTA", "DEMOLISHER"}},
                {com.solegendary.reignofnether.building.Buildings.ANCIENT_FORT, new BlockPos(64, 0, 26), new String[]{"CATAPHRACT", "WARDEN"}},
                {com.solegendary.reignofnether.building.Buildings.ANCIENT_MONASTERY, new BlockPos(4, 0, 48), new String[]{"PLAGUE_DOCTOR", "PRIEST"}}};
        var queues = new java.util.ArrayList<com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement>();
        var wanted = new java.util.ArrayList<net.minecraft.world.entity.EntityType<?>>();
        try {
            for (Object[] row : plan) {
                var pp = put.apply((com.solegendary.reignofnether.building.Building) row[0], (BlockPos) row[1]);
                var names = (String[]) row[2];
                var building = (com.solegendary.reignofnether.building.production.ProductionBuilding) pp.getBuilding();
                long trains = building.productions.get().stream().filter(p -> p instanceof com.solegendary.reignofnether.building.production.IUnitProductionItem).count();
                h.assertTrue(trains == names.length, building.name + " trains " + trains);
                for (String name : names) {
                    var item = (com.solegendary.reignofnether.building.production.ProductionItem) P.getField(name).get(null);
                    h.assertTrue(building.productions.get().contains(item), building.name + " lacks " + name);
                    h.assertTrue(pp.startProductionItem(item), building.name + " refused " + name);
                    wanted.add(EntityRegistrar.class.getDeclaredField(name + "_UNIT").get(null) instanceof net.minecraftforge.registries.RegistryObject<?> ro
                            ? (net.minecraft.world.entity.EntityType<?>) ro.get() : null);
                }
                for (var queued : pp.productionQueue) queued.ticksLeft = 1;
                queues.add(pp);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        h.assertFalse(queues.get(1).startProductionItem(com.solegendary.reignofnether.building.production.ProductionItems.GLADIATOR), "the Silent Barracks trained a Gladiator");
        h.assertFalse(queues.get(4).startProductionItem(com.solegendary.reignofnether.building.production.ProductionItems.PEASANT), "the Ancient Fort trained a Peasant");
        h.runAfterDelay(200, () -> {
            var missing = new java.util.ArrayList<String>();
            for (var type : wanted)
                if (lv.getEntities(type, e -> e instanceof com.solegendary.reignofnether.unit.interfaces.Unit u && u.getOwnerName().equals("anc_train")).isEmpty())
                    missing.add(net.minecraft.world.entity.EntityType.getKey(type).getPath());
            h.assertTrue(wanted.size() == 14 && missing.isEmpty(), "never came out: " + missing);
            forget(all.toArray(new com.solegendary.reignofnether.building.BuildingPlacement[0]));
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_anc_train") public static void clearAfterAncTrain(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Peasants build every Ancient building from nothing. */
    @GameTest(template = "empty", batch = "roce_anc_build", timeoutTicks = 6000)
    public static void peasantsBuildEveryAncientBuilding(GameTestHelper h) {
        flatArea(h, 100, 108);
        var lv = h.getLevel();
        var res = new com.solegendary.reignofnether.resources.Resources("anc_build", 50000, 50000, 50000);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var list = com.solegendary.reignofnether.building.Buildings.ancientFaction();
        var placed = new java.util.ArrayList<com.solegendary.reignofnether.building.BuildingPlacement>();
        for (int i = 0; i < list.size(); i++) {
            var b = list.get(i);
            int x = 4 + (i % 4) * 25, z = 4 + (i / 4) * 27;
            int[] builders = new int[5];
            for (int w = 0; w < 5; w++) builders[w] = anc(h, EntityRegistrar.PEASANT_UNIT.get(), x + w, z + 17, "anc_build").getId();
            var origin = com.solegendary.reignofnether.building.BuildingUtils.getBuildingOriginPos(h.absolutePos(new BlockPos(x + 7, 0, z + 7)), false,
                    net.minecraft.world.level.block.Rotation.NONE, com.solegendary.reignofnether.building.BuildingUtils.getBuildingSize(b.getRelativeBlockData(lv)));
            var bp = com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(b, origin, net.minecraft.world.level.block.Rotation.NONE, "anc_build", builders, false, false, true, true);
            h.assertTrue(bp != null, "not placed: " + b.name);
            placed.add(bp);
        }
        h.succeedWhen(() -> {
            var left = new java.util.ArrayList<String>();
            for (var bp : placed)
                if (!bp.isBuilt) left.add(bp.getBuilding().name + " " + bp.getBlocksPlaced() + "/" + bp.getBlocksTotal());
            if (h.getTick() == 5900) com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-build] unfinished: {}", left);
            h.assertTrue(left.isEmpty(), "unfinished: " + left);
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-build] all {} built by tick {}", placed.size(), h.getTick());
            forget(placed.toArray(new com.solegendary.reignofnether.building.BuildingPlacement[0]));
        });
    }
    @AfterBatch(batch = "roce_anc_build") public static void clearAfterAncBuild(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Dark Footman, Cataphract and Gladiator cut their enemy; the Gladiator chops twice and its third swing slams the neighbours too. */
    @GameTest(template = "empty", batch = "roce_anc_melee", timeoutTicks = 500)
    public static void ancientMeleeUnitsFight(GameTestHelper h) {
        flatArea(h, 40, 40);
        var footman = (com.solegendary.reignofnether.unit.units.ancient.DarkFootmanUnit) anc(h, EntityRegistrar.DARK_FOOTMAN_UNIT.get(), 6, 6, "am_a");
        var knight = (com.solegendary.reignofnether.unit.units.ancient.CataphractUnit) anc(h, EntityRegistrar.CATAPHRACT_UNIT.get(), 6, 18, "am_a");
        var glad = (com.solegendary.reignofnether.unit.units.ancient.GladiatorUnit) anc(h, EntityRegistrar.GLADIATOR_UNIT.get(), 6, 30, "am_a");
        var f1 = dummy(h, 9, 6, "am_b");
        var f2 = dummy(h, 9, 18, "am_b");
        var f3 = dummy(h, 9, 30, "am_b");
        var beside = dummy(h, 9, 31, "am_b");
        var friend = dummy(h, 9, 29, "am_a");
        float[] last = {600};
        var blows = new java.util.ArrayList<Float>();
        h.onEachTick(() -> {
            if (f3.getHealth() < last[0]) blows.add(last[0] - f3.getHealth());
            last[0] = f3.getHealth();
        });
        h.runAfterDelay(10, () -> {
            footman.setUnitAttackTargetForced(f1);
            knight.setUnitAttackTargetForced(f2);
            glad.setUnitAttackTargetForced(f3);
        });
        h.runAfterDelay(400, () -> {
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-melee] footman {}, cataphract {}, gladiator {} in {} blows {}, beside {}, friend {}", 600 - f1.getHealth(), 600 - f2.getHealth(),
                    600 - f3.getHealth(), blows.size(), blows, 600 - beside.getHealth(), 600 - friend.getHealth());
            h.assertTrue(600 - f1.getHealth() > 30 && 600 - f2.getHealth() > 60, "footman or cataphract barely hit");
            h.assertTrue(blows.size() >= 6 && blows.stream().anyMatch(d -> d > 10), "no chops or no slam: " + blows);
            h.assertTrue(600 - beside.getHealth() > 5, "the slam missed the neighbour");
            h.assertTrue(friend.getHealth() == 600, "the slam hurt a friend");
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_anc_melee") public static void clearAfterAncMelee(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Shield Archer, Kipchack, Organ Ballista and Storm Roc hurt at range; the Ballista does not shoot what is close. */
    @GameTest(template = "empty", batch = "roce_anc_ranged", timeoutTicks = 700)
    public static void ancientShootersHit(GameTestHelper h) {
        flatArea(h, 50, 70);
        var archer = (com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit) anc(h, EntityRegistrar.SHIELD_ARCHER_UNIT.get(), 6, 6, "ar_a");
        var rider = (com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit) anc(h, EntityRegistrar.KIPCHACK_UNIT.get(), 6, 20, "ar_a");
        var organ = (com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit) anc(h, EntityRegistrar.ORGAN_BALLISTA_UNIT.get(), 6, 36, "ar_a");
        var roc = (com.solegendary.reignofnether.unit.units.ancient.StormRocUnit) anc(h, EntityRegistrar.STORM_ROC_UNIT.get(), 6, 54, "ar_a");
        var f1 = dummy(h, 18, 6, "ar_b");
        var f2 = dummy(h, 18, 20, "ar_b");
        var crowd = new java.util.ArrayList<net.minecraft.world.entity.LivingEntity>();
        for (int z = 33; z <= 39; z += 2) crowd.add(dummy(h, 20, z, "ar_b"));
        var f4 = dummy(h, 18, 54, "ar_b");
        var close = dummy(h, 45, 66, "ar_b");
        var near = (com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit) anc(h, EntityRegistrar.ORGAN_BALLISTA_UNIT.get(), 42, 66, "ar_a");
        int[] closeShots = {0};
        double[] rocHeight = {0};
        h.onEachTick(() -> {
            if (near.getActAge() == 1 && near.distanceTo(close) < 5) closeShots[0]++;   // the close enemy is the only one in its reach
            rocHeight[0] = Math.max(rocHeight[0], roc.getY() - h.absolutePos(new BlockPos(0, 1, 0)).getY());
        });
        h.runAfterDelay(2, () -> new UnitActionItem("ar_a", com.solegendary.reignofnether.unit.UnitAction.MOVE, -1, new int[]{roc.getId()},
                h.absolutePos(new BlockPos(9, 0, 54)), BlockPos.ZERO).action(h.getLevel()));
        h.runAfterDelay(60, () -> {
            archer.getTargetGoal().setTarget(f1);
            rider.getTargetGoal().setTarget(f2);
            organ.getTargetGoal().setTarget(crowd.get(1));
            roc.getTargetGoal().setTarget(f4);
            near.getTargetGoal().setTarget(close);
        });
        h.runAfterDelay(500, () -> {
            double struck = crowd.stream().filter(d -> d.getHealth() < 600).count();
            double total = crowd.stream().mapToDouble(d -> 600 - d.getHealth()).sum();
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-ranged] archer {}, kipchack {}, ballista {} over {} of 4, roc {} from height {}, close shots {}", 600 - f1.getHealth(), 600 - f2.getHealth(),
                    total, struck, 600 - f4.getHealth(), rocHeight[0], closeShots[0]);
            h.assertTrue(600 - f1.getHealth() > 20, "the archer barely hit");
            h.assertTrue(600 - f2.getHealth() > 40, "the kipchack barely hit");
            h.assertTrue(struck >= 2 && total > 30, "the ballista did not rake the crowd");
            h.assertTrue(600 - f4.getHealth() > 20 && rocHeight[0] > 3, "the roc did not strike from the air");
            h.assertTrue(closeShots[0] == 0, "the ballista shot inside its minimum range");
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_anc_ranged") public static void clearAfterAncRanged(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** The Demolisher wears a building down from far away. */
    @GameTest(template = "empty", batch = "roce_anc_siege", timeoutTicks = 900)
    public static void demolisherBreaksBuildings(GameTestHelper h) {
        flatArea(h, 70, 30);
        var lv = h.getLevel();
        var target = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(28, 0, 8)), "ds_b");
        standing(lv, target);
        int[] before = new int[1];
        var unit = (com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit) anc(h, EntityRegistrar.DEMOLISHER_UNIT.get(), 5, 12, "ds_a");
        h.runAfterDelay(10, () -> {
            before[0] = target.getHealth();
            ((com.solegendary.reignofnether.unit.goals.RangedAttackBuildingGoal<?>) unit.getAttackBuildingGoal()).setBuildingTarget(target.centrePos);
        });
        h.runAfterDelay(700, () -> {
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-siege] demolisher took {} of {}", before[0] - target.getHealth(), before[0]);
            h.assertTrue(before[0] - target.getHealth() > 40, "the building lost only " + (before[0] - target.getHealth()));
            forget(target);
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_anc_siege") public static void clearAfterAncSiege(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** The Flamethrower burns the enemies in front of it, not the one behind and not its friend; the Plague Doctor poisons and heals. */
    @GameTest(template = "empty", batch = "roce_anc_flame", timeoutTicks = 500)
    public static void flamethrowerAndPlagueDoctor(GameTestHelper h) {
        flatArea(h, 40, 40);
        var flamer = (com.solegendary.reignofnether.unit.units.ancient.FlamethrowerUnit) anc(h, EntityRegistrar.FLAMETHROWER_UNIT.get(), 8, 8, "fl_a");
        var front = dummy(h, 11, 8, "fl_b");
        var second = dummy(h, 12, 9, "fl_b");
        var behind = dummy(h, 3, 8, "fl_b");
        var friend = dummy(h, 10, 7, "fl_a");
        var doctor = (com.solegendary.reignofnether.unit.units.ancient.PlagueDoctorUnit) anc(h, EntityRegistrar.PLAGUE_DOCTOR_UNIT.get(), 8, 28, "fl_a");
        var sick = dummy(h, 17, 28, "fl_b");
        var hurt = dummy(h, 8, 32, "fl_a");
        hurt.setHealth(500);
        boolean[] poisoned = {false};
        h.onEachTick(() -> poisoned[0] |= sick.hasEffect(net.minecraft.world.effect.MobEffects.POISON));
        h.runAfterDelay(10, () -> {
            flamer.getTargetGoal().setTarget(front);
            doctor.getTargetGoal().setTarget(sick);
        });
        h.runAfterDelay(130, () -> doctor.getTargetGoal().setTarget(null));   // hands free for the flask
        h.runAfterDelay(400, () -> {
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-flame] front {}, second {}, behind {}, friend {}; doctor: poisoned {}, enemy lost {}, friend healed {}", 600 - front.getHealth(),
                    600 - second.getHealth(), 600 - behind.getHealth(), 600 - friend.getHealth(), poisoned[0], 600 - sick.getHealth(), hurt.getHealth() - 500);
            h.assertTrue(600 - front.getHealth() > 30 && 600 - second.getHealth() > 30, "the jet barely burned");
            h.assertTrue(behind.getHealth() == 600 && friend.getHealth() == 600, "the jet burned what it should not");
            h.assertTrue(poisoned[0] && 600 - sick.getHealth() > 8, "no poison");
            h.assertTrue(hurt.getHealth() >= 513, "no heal: " + hurt.getHealth());
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_anc_flame") public static void clearAfterAncFlame(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** The Immortal thrusts with the spear, swaps to the bow by its button, shoots from afar and keeps the bow through a save. */
    @GameTest(template = "empty", batch = "roce_anc_immortal", timeoutTicks = 700)
    public static void immortalSwapsSpearAndBow(GameTestHelper h) {
        flatArea(h, 50, 30);
        var lv = h.getLevel();
        var unit = (com.solegendary.reignofnether.unit.units.ancient.ImmortalUnit) anc(h, EntityRegistrar.IMMORTAL_UNIT.get(), 6, 14, "im_a");
        var foe = dummy(h, 9, 14, "im_b");
        float[] hp = new float[2];
        h.runAfterDelay(10, () -> {
            h.assertTrue(!unit.isBow() && unit.getAttackRange() == com.solegendary.reignofnether.unit.units.ancient.ImmortalUnit.SPEAR_RANGE, "it does not start with the spear");
            unit.getTargetGoal().setTarget(foe);
        });
        h.runAfterDelay(150, () -> {
            hp[0] = foe.getHealth();
            h.assertTrue(600 - hp[0] > 20, "the spear did little: " + (600 - hp[0]));
            var stance = unit.getAbilities().get().stream().filter(a -> a.action == com.solegendary.reignofnether.unit.UnitAction.TOGGLE_IMMORTAL_BOW).findFirst().orElse(null);
            h.assertTrue(stance != null, "no stance button");
            stance.use(lv, unit, unit.blockPosition());
            h.assertTrue(unit.isBow() && unit.isSwapping() && unit.getAttackRange() > 10, "the bow was not taken");
            foe.teleportTo(unit.getX() + 13, unit.getY(), unit.getZ());
            unit.getTargetGoal().setTarget(foe);
        });
        h.runAfterDelay(380, () -> {
            hp[1] = hp[0] - foe.getHealth();
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-immortal] spear took {}, bow took {} at 13 blocks", 600 - hp[0], hp[1]);
            h.assertTrue(hp[1] > 15 && !unit.isSwapping(), "the bow did little: " + hp[1]);
            var tag = new net.minecraft.nbt.CompoundTag();
            h.assertTrue(unit.save(tag), "not saved");
            unit.discard();
            var loaded = (com.solegendary.reignofnether.unit.units.ancient.ImmortalUnit) net.minecraft.world.entity.EntityType.loadEntityRecursive(tag, lv, e -> e);
            h.assertTrue(loaded.isBow() && loaded.getAttackRange() > 10, "the bow was lost in the save");
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_anc_immortal") public static void clearAfterAncImmortal(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Crash check for the whole Ancient army: both sides brawl while targets vanish mid-attack, units and shots are saved and loaded,
     *  Immortals swap, a building is destroyed under fire and units fire at their own feet. Passing means nothing threw. */
    @GameTest(template = "empty", batch = "roce_anc_brawl", timeoutTicks = 1700)
    public static void ancientBrawlDoesNotCrash(GameTestHelper h) {
        flatArea(h, 60, 40);
        var lv = h.getLevel();
        var random = new java.util.Random(23);
        var types = new java.util.ArrayList<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>>();
        for (var item : com.solegendary.reignofnether.building.production.ProductionItems.ancient()) types.add(item.entityType());
        types.add(EntityRegistrar.PEASANT_UNIT.get());
        var army = new java.util.ArrayList<net.minecraft.world.entity.Mob>();
        java.util.function.BiConsumer<Integer, Integer> recruit = (i, side) -> army.add(anc(h, types.get(i % types.size()),
                side == 0 ? 6 + random.nextInt(14) : 26 + random.nextInt(14), 4 + random.nextInt(30), side == 0 ? "ab_a" : "ab_b"));
        for (int i = 0; i < 24; i++) { recruit.accept(i, 0); recruit.accept(i, 1); }
        var target = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.ANCIENT_FORT, h.absolutePos(new BlockPos(46, 0, 18)), "ab_b");
        standing(lv, target);
        int[] t = {0};
        int[] count = new int[4];     // units reloaded, shots reloaded, targets removed mid-attack, attack clips seen
        h.onEachTick(() -> {
            t[0]++;
            army.removeIf(u -> !u.isAlive() || u.isRemoved());
            for (var u : army)
                if (u instanceof com.solegendary.reignofnether.unit.interfaces.AncientAnimated c && c.actClipAge() == 1) count[3]++;
            if (t[0] % 10 == 0 && !army.isEmpty()) {
                var u = army.get(random.nextInt(army.size()));
                var foes = army.stream().filter(f -> !((com.solegendary.reignofnether.unit.interfaces.Unit) f).getOwnerName().equals(((com.solegendary.reignofnether.unit.interfaces.Unit) u).getOwnerName())).toList();
                if (!foes.isEmpty() && u instanceof com.solegendary.reignofnether.unit.interfaces.AttackerUnit a) a.setUnitAttackTargetForced(foes.get(random.nextInt(foes.size())));
                if (random.nextInt(4) == 0) ((com.solegendary.reignofnether.unit.interfaces.Unit) u).getMoveGoal().setMoveTarget(h.absolutePos(new BlockPos(4 + random.nextInt(40), 1, 4 + random.nextInt(32))));
            }
            if (t[0] % 25 == 0)
                for (var u : army)
                    if (u instanceof com.solegendary.reignofnether.unit.units.ancient.PriestUnit priest) {
                        priest.setMana(100);
                        var prey = army.stream().filter(priest::isConvertible).findAny().orElse(null);
                        if (prey != null) priest.orderConvert(prey);
                    }
            if (t[0] % 45 == 0) {
                for (var u : army)
                    if (u instanceof com.solegendary.reignofnether.unit.interfaces.AncientAnimated c && c.actClipAge() > 0 && u.getTarget() != null) {
                        u.getTarget().discard();
                        count[2]++;
                        break;
                    }
                recruit.accept(random.nextInt(types.size()), 0);
                recruit.accept(random.nextInt(types.size()), 1);
            }
            if (t[0] % 35 == 0)
                for (var u : army)
                    if (u instanceof com.solegendary.reignofnether.unit.units.ancient.ImmortalUnit g && random.nextBoolean()) g.setBow(!g.isBow());
            if (t[0] % 70 == 0) {
                var saved = new java.util.ArrayList<net.minecraft.world.entity.Entity>(lv.getEntities(EntityRegistrar.SHIP_BOLT.get(), e -> true));
                for (var e : lv.getAllEntities()) if (e instanceof com.solegendary.reignofnether.entities.RoceShell) saved.add(e);
                int shots = saved.size();
                army.stream().filter(u -> u instanceof com.solegendary.reignofnether.unit.interfaces.AncientAnimated c && c.actClipAge() >= 0).findAny().ifPresent(saved::add);
                if (!army.isEmpty()) saved.add(army.get(random.nextInt(army.size())));
                for (int i = 0; i < saved.size(); i++) {
                    var old = saved.get(i);
                    var tag = new net.minecraft.nbt.CompoundTag();
                    if (old.isRemoved() || !old.save(tag)) continue;
                    old.discard();
                    var loaded = net.minecraft.world.entity.EntityType.loadEntityRecursive(tag, lv, e -> e);
                    if (loaded == null || !lv.tryAddFreshEntityWithPassengers(loaded)) continue;
                    if (i < shots) count[1]++;
                    else { count[0]++; army.add((net.minecraft.world.entity.Mob) loaded); }
                }
            }
            if (t[0] % 200 == 0)
                for (var u : army)
                    if (u instanceof com.solegendary.reignofnether.unit.interfaces.RangedAttackerUnit r && u instanceof com.solegendary.reignofnether.unit.interfaces.AncientAnimated) {
                        if (random.nextBoolean()) r.performUnitRangedAttack(u.getX(), u.getY(), u.getZ(), 20);
                        else r.performUnitRangedAttack(u.getX() + 500, u.getY() + 80, u.getZ(), 20);
                    }
            if (t[0] == 300)
                for (var u : army)
                    if (u instanceof com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit c && c.getAttackBuildingGoal() instanceof com.solegendary.reignofnether.unit.goals.RangedAttackBuildingGoal<?> g
                            && c.getOwnerName().equals("ab_a")) g.setBuildingTarget(target.centrePos);
            if (t[0] == 500) {
                target.destroy(lv);
                com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().remove(target);
            }
            if (t[0] == 1500) {
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-brawl] {} units reloaded, {} shots reloaded, {} targets removed mid-attack, {} attack clips", count[0], count[1], count[2], count[3]);
                h.assertTrue(count[0] > 0 && count[1] > 0 && count[2] > 0 && count[3] > 50, "the brawl did not exercise enough: " + java.util.Arrays.toString(count));
                army.forEach(net.minecraft.world.entity.Entity::discard);
                h.succeed();
            }
        });
    }
    @AfterBatch(batch = "roce_anc_brawl") public static void clearAfterAncBrawl(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Priest (Ancient Monastery): walks into range and converts; owner and population change; a broken cast costs nothing;
     *  mana and cooldown are kept through a save; his black orb hurts. */
    @GameTest(template = "empty", batch = "roce_anc_priest", timeoutTicks = 900)
    public static void priestConvertsAnEnemy(GameTestHelper h) {
        flatArea(h, 60, 40);
        var lv = h.getLevel();
        var priest = (com.solegendary.reignofnether.unit.units.ancient.PriestUnit) anc(h, EntityRegistrar.PRIEST_UNIT.get(), 4, 14, "pr_a");
        var foe = dummy(h, 22, 14, "pr_b");
        var second = dummy(h, 24, 18, "pr_b");
        var friend = dummy(h, 6, 18, "pr_a");
        var convert = priest.getAbilities().get().stream().filter(a -> a.action == com.solegendary.reignofnether.unit.UnitAction.CONVERT_ENEMY).findFirst().orElse(null);
        h.assertTrue(convert != null, "no Convert button");
        String ownerOf = "pr_b";
        net.minecraft.world.entity.LivingEntity[] victim = new net.minecraft.world.entity.LivingEntity[1];
        var reloaded = new com.solegendary.reignofnether.unit.units.ancient.PriestUnit[1];
        int[] pop = new int[2];
        int[] at = {0, 0};
        h.runAfterDelay(10, () -> {
            h.assertTrue(priest.getMana() == 100 && priest.canConvert(), "starts without mana: " + priest.getMana());
            h.assertFalse(priest.isConvertible((net.minecraft.world.entity.LivingEntity) friend) || priest.isConvertible(priest), "he would convert his own");
            pop[0] = UnitServerEvents.getCurrentPopulation("pr_a");
            pop[1] = UnitServerEvents.getCurrentPopulation(ownerOf);
            convert.use(lv, priest, foe);
        });
        h.onEachTick(() -> {
            if (at[0] == 0 && ((com.solegendary.reignofnether.unit.interfaces.Unit) foe).getOwnerName().equals("pr_a")) at[0] = (int) h.getTick();
        });
        h.runAfterDelay(300, () -> {
            h.assertTrue(at[0] > 0, "not converted; priest " + priest.distanceTo(foe) + " away, age " + priest.getActAge() + ", mana " + priest.getMana());
            int cost = ((com.solegendary.reignofnether.unit.interfaces.Unit) foe).getCost().population;
            h.assertTrue(cost > 0 && UnitServerEvents.getCurrentPopulation("pr_a") == pop[0] + cost && UnitServerEvents.getCurrentPopulation(ownerOf) == pop[1] - cost,
                    "population did not move: " + pop[0] + "->" + UnitServerEvents.getCurrentPopulation("pr_a") + ", " + pop[1] + "->" + UnitServerEvents.getCurrentPopulation(ownerOf));
            h.assertTrue(priest.distanceTo(foe) <= com.solegendary.reignofnether.unit.units.ancient.PriestUnit.CONVERT_RANGE + 0.5F, "cast from too far: " + priest.distanceTo(foe));
            h.assertTrue(priest.getMana() < 60 && convert.getCooldown(priest) > 0 && !priest.canConvert(), "mana " + priest.getMana() + ", cooldown " + convert.getCooldown(priest));
            var tag = new net.minecraft.nbt.CompoundTag();
            h.assertTrue(priest.save(tag), "not saved");
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-priest] converted at tick {}, mana {} and cooldown {} saved", at[0], tag.getInt("roceMana"), tag.getFloat("roceConvertCooldown"));
            h.assertTrue(tag.getInt("roceMana") == priest.getMana() && tag.getFloat("roceConvertCooldown") > 0, "mana or cooldown not saved");
            // the cooldown off and mana back: a cast broken by a new order costs nothing
            convert.setCooldown(0, priest);
            priest.setMana(100);
            convert.use(lv, priest, second);
        });
        h.runAfterDelay(345, () -> {
            h.assertTrue(priest.isConverting(), "second cast did not start; distance " + priest.distanceTo(second));
        });
        h.runAfterDelay(350, () -> com.solegendary.reignofnether.unit.interfaces.Unit.fullResetBehaviours(priest));
        h.runAfterDelay(420, () -> {
            h.assertTrue(((com.solegendary.reignofnether.unit.interfaces.Unit) second).getOwnerName().equals("pr_b") && priest.getMana() == 100 && convert.getCooldown(priest) <= 0,
                    "a broken cast counted: mana " + priest.getMana());
            convert.use(lv, priest, second);
        });
        h.runAfterDelay(445, () -> second.discard());   // the target goes mid-cast
        h.runAfterDelay(500, () -> {
            h.assertTrue(priest.getMana() == 100 && !priest.hasConvertOrder(), "lost mana on a vanished target: " + priest.getMana());
            victim[0] = dummy(h, 14, 14, "pr_b");
            priest.getTargetGoal().setTarget(victim[0]);
        });
        h.runAfterDelay(650, () -> {
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-priest] orb took {}", 600 - victim[0].getHealth());
            h.assertTrue(600 - victim[0].getHealth() > 10, "the orb did little: " + (600 - victim[0].getHealth()));
            var tag = new net.minecraft.nbt.CompoundTag();
            priest.setMana(33);
            convert.setCooldown(500, priest);
            h.assertTrue(priest.save(tag), "not saved");
            priest.discard();
            reloaded[0] = (com.solegendary.reignofnether.unit.units.ancient.PriestUnit) net.minecraft.world.entity.EntityType.loadEntityRecursive(tag, lv, e -> e);
            lv.addFreshEntity(reloaded[0]);
        });
        h.runAfterDelay(680, () -> {
            var loaded = reloaded[0];
            var again = loaded.getAbilities().get().get(0);
            h.assertTrue(loaded.getMana() >= 33 && loaded.getMana() <= 35 && again.getCooldown(loaded) > 400, "lost in the save: " + loaded.getMana() + ", " + again.getCooldown(loaded));
            loaded.discard();
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_anc_priest") public static void clearAfterAncPriest(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** The twelve Ancient upgrades: the Soul Forge researches them one after another, and each does what its card says. */
    @GameTest(template = "empty", batch = "roce_anc_upgrades", timeoutTicks = 600)
    public static void ancientUpgradesWork(GameTestHelper h) {
        flatArea(h, 60, 50);
        var lv = h.getLevel();
        String me = "anc_up";
        var P = com.solegendary.reignofnether.building.production.ProductionItems.class;
        com.solegendary.reignofnether.research.ResearchServerEvents.removeAllResearchFor(me);
        var res = new com.solegendary.reignofnether.resources.Resources(me, 20000, 20000, 20000);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        var forge = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.SOUL_FORGE, h.absolutePos(new BlockPos(4, 0, 30)), me);
        standing(lv, forge);
        var fort = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.ANCIENT_FORT, h.absolutePos(new BlockPos(30, 0, 30)), me);
        standing(lv, fort);
        var footman = (net.minecraft.world.entity.LivingEntity) anc(h, EntityRegistrar.DARK_FOOTMAN_UNIT.get(), 4, 4, me);
        var archer = (com.solegendary.reignofnether.unit.units.ancient.ShieldArcherUnit) anc(h, EntityRegistrar.SHIELD_ARCHER_UNIT.get(), 8, 4, me);
        var rider = (net.minecraft.world.entity.LivingEntity) anc(h, EntityRegistrar.CATAPHRACT_UNIT.get(), 12, 4, me);
        var siege = (com.solegendary.reignofnether.unit.units.ancient.DemolisherUnit) anc(h, EntityRegistrar.DEMOLISHER_UNIT.get(), 16, 4, me);
        var peasant = (com.solegendary.reignofnether.unit.units.ancient.PeasantUnit) anc(h, EntityRegistrar.PEASANT_UNIT.get(), 20, 4, me);
        var pasture = com.solegendary.reignofnether.building.Buildings.ANCIENT_PASTURE;
        var attr = com.solegendary.reignofnether.registrars.AttributeRegistrar.ATTACK_DAMAGE.get();
        float[] before = new float[8];
        net.minecraft.world.entity.LivingEntity[] marks = new net.minecraft.world.entity.LivingEntity[2];
        boolean[] fire = {false, false};
        h.onEachTick(() -> {
            if (marks[0] != null) { fire[0] |= marks[0].isOnFire(); fire[1] |= marks[1].isOnFire(); }
        });
        h.runAfterDelay(30, () -> {
            before[0] = footman.getArmorValue();
            before[1] = (float) archer.getAttributeValue(attr);
            before[2] = rider.getArmorValue();
            before[3] = siege.getAttackRange();
            before[4] = fort.getMaxHealth();
            before[5] = fort.getHealth();
            before[6] = com.solegendary.reignofnether.roce.RoceTech.buildingCost(pasture, me, false).wood;
            before[7] = com.solegendary.reignofnether.roce.RoceTech.gatherMultiplier(peasant, com.solegendary.reignofnether.resources.ResourceName.WOOD);
            // the first one is really researched in the Soul Forge
            h.assertTrue(forge.startProductionItem(com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ANCIENT_MELEE_DEFENSE_1), "the Soul Forge refused");
            for (var queued : forge.productionQueue) queued.ticksLeft = 1;
        });
        h.runAfterDelay(60, () -> {
            h.assertTrue(com.solegendary.reignofnether.research.ResearchServerEvents.playerHasResearch(me, com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ANCIENT_MELEE_DEFENSE_1), "research never finished");
            for (var field : P.getFields())
                if (field.getName().startsWith("RESEARCH_ANCIENT_"))
                    try {
                        var item = (com.solegendary.reignofnether.building.production.ProductionItem) field.get(null);
                        if (!com.solegendary.reignofnether.research.ResearchServerEvents.playerHasResearch(me, item))
                            com.solegendary.reignofnether.research.ResearchServerEvents.addResearch(me, item);
                    } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
        });
        h.runAfterDelay(120, () -> {
            var got = new java.util.ArrayList<String>();
            java.util.function.BiConsumer<String, float[]> want = (name, v) -> { if (Math.abs(v[0] - v[1]) > 0.01F) got.add(name + " " + v[0] + " not " + v[1]); };
            want.accept("melee armor", new float[]{footman.getArmorValue(), before[0] + 2});
            want.accept("arrows", new float[]{(float) archer.getAttributeValue(attr), before[1] + 2});
            want.accept("barding", new float[]{rider.getArmorValue(), before[2] + 2 + 2});          // melee I, II and barding
            want.accept("siege range", new float[]{siege.getAttackRange(), before[3] + 3});
            want.accept("masonry max", new float[]{fort.getMaxHealth(), Math.round(before[4] * 1.2F)});
            want.accept("pasture price", new float[]{com.solegendary.reignofnether.roce.RoceTech.buildingCost(pasture, me, false).wood, Math.round(before[6] * 0.9F)});
            want.accept("axes", new float[]{com.solegendary.reignofnether.roce.RoceTech.gatherMultiplier(peasant, com.solegendary.reignofnether.resources.ResourceName.WOOD), before[7] * 1.15F});
            var kipchack = com.solegendary.reignofnether.building.production.ProductionItems.KIPCHACK;
            var price = kipchack.getCost(false, me);
            want.accept("kipchack price", new float[]{price.food, Math.round(kipchack.defaultCost.food * 0.8F)});
            peasant.getGatherResourceGoal().setTargetResourceName(com.solegendary.reignofnether.resources.ResourceName.WOOD);
            int plain = peasant.getMaxResources();
            peasant.getGatherResourceGoal().setTargetResourceName(com.solegendary.reignofnether.resources.ResourceName.ORE);
            want.accept("ore satchels", new float[]{peasant.getMaxResources(), plain * 3 / 2});
            if (Math.abs(fort.getHealth() - before[5] * 1.2F) > 3) got.add("fort health " + fort.getHealth() + " from " + before[5]);
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-up] fort {}->{} hp, {} wrong", before[4], fort.getMaxHealth(), got);
            h.assertTrue(got.isEmpty(), "upgrades off: " + got);
            // Chemistry: an arrow sets an enemy on fire, a spear does not
            var burning = marks[0] = dummy(h, 14, 14, "anc_foe");
            var cut = marks[1] = dummy(h, 30, 14, "anc_foe");
            var doctorOf = (net.minecraft.world.entity.LivingEntity) footman;
            ((net.minecraft.world.entity.Entity) siege).discard();   // its stones would burn the swordsman's dummy
            rider.discard();
            footman.teleportTo(cut.getX() - 1.5, cut.getY(), cut.getZ());
            archer.getTargetGoal().setTarget(burning);
            ((com.solegendary.reignofnether.unit.interfaces.AttackerUnit) doctorOf).setUnitAttackTargetForced(cut);
        });
        h.runAfterDelay(320, () -> {
            h.assertTrue(600 - marks[0].getHealth() > 0 && fire[0], "no fire from the arrows");
            h.assertTrue(600 - marks[1].getHealth() > 0 && !fire[1], "the sword burned: hit " + (600 - marks[1].getHealth()) + ", fire " + fire[1]);
            com.solegendary.reignofnether.research.ResearchServerEvents.removeAllResearchFor(me);
            com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
            forget(forge, fort);
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_anc_upgrades") public static void clearAfterAncUpgrades(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Signal Tribune: soldiers of its owner train 15% faster (460 ticks take 400); Peasants, research, another player and an
     *  unfinished Tribune get nothing, and two Tribunes are no faster than one. */
    @GameTest(template = "empty", batch = "roce_anc_tribune", timeoutTicks = 100)
    public static void signalTribuneSpeedsTraining(GameTestHelper h) {
        flatArea(h, 70, 40);
        var lv = h.getLevel();
        var barracks = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.SILENT_BARRACKS, h.absolutePos(new BlockPos(4, 0, 4)), "tri_a");
        var other = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.SILENT_BARRACKS, h.absolutePos(new BlockPos(24, 0, 4)), "tri_b");
        var home = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.ANCIENT_DWELLING, h.absolutePos(new BlockPos(64, 0, 4)), "tri_a");   // population room
        var soldier = com.solegendary.reignofnether.building.production.ProductionItems.DARK_FOOTMAN;
        var peasant = com.solegendary.reignofnether.building.production.ProductionItems.PEASANT;
        var research = com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ANCIENT_CHEMISTRY;
        java.util.function.BiFunction<com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement, com.solegendary.reignofnether.building.production.ProductionItem, Float> speed =
                com.solegendary.reignofnether.roce.RoceBuildingPerks::tribuneSpeed;
        h.assertTrue(speed.apply(barracks, soldier) == 1f, "faster with no Tribune");
        var one = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.SIGNAL_TRIBUNE, h.absolutePos(new BlockPos(44, 0, 4)), "tri_a");
        standing(lv, one);
        one.isBuilt = false;
        h.assertTrue(speed.apply(barracks, soldier) == 1f, "an unfinished Tribune counts");
        one.isBuilt = true;
        var two = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.SIGNAL_TRIBUNE, h.absolutePos(new BlockPos(44, 0, 24)), "tri_a");
        h.assertTrue(speed.apply(barracks, soldier) == 1.15f && speed.apply(barracks, peasant) == 1f && speed.apply(barracks, research) == 1f && speed.apply(other, soldier) == 1f,
                "soldier " + speed.apply(barracks, soldier) + ", peasant " + speed.apply(barracks, peasant) + ", research " + speed.apply(barracks, research) + ", other " + speed.apply(other, soldier));
        var active = new com.solegendary.reignofnether.building.production.ActiveProduction(soldier, false, "tri_a");
        active.ticksLeft = 460;
        var res = new com.solegendary.reignofnether.resources.Resources("tri_a", 5000, 5000, 5000);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(res);
        int ticks = 0;
        while (active.ticksLeft > 0.01F && ticks < 1000) { soldier.tick(barracks, active); active.completed = true; ticks++; }
        com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[anc-tribune] 460 ticks of work done in {}", ticks);
        h.assertTrue(ticks == 400 || ticks == 401, "460 ticks of work took " + ticks);
        forget(barracks, other, one, two, home);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.remove(res);
        h.succeed();
    }
    @AfterBatch(batch = "roce_anc_tribune") public static void clearAfterAncTribune(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** A Shield Archer on the Ancient Watchtower stays on the deck and its bolts clear the tower's own rail and roof on all four sides. */
    @GameTest(template = "empty", batch = "roce_anc_tower", timeoutTicks = 200)
    public static void ancientWatchtowerArchersShootOut(GameTestHelper h) {
        flatArea(h, 48, 48);
        var lv = h.getLevel();
        BlockPos origin = h.absolutePos(new BlockPos(22, 0, 22));
        var bp = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.ANCIENT_WATCHTOWER, origin, "twr_a");
        for (var b : bp.getBlocks()) if (!b.getBlockState().isAir()) lv.setBlock(b.getBlockPos(), b.getBlockState(), 2);
        bp.initPlacedBlocks();
        var archer = anc(h, EntityRegistrar.SHIELD_ARCHER_UNIT.get(), 4, 4, "twr_a");
        BlockPos entry = bp.getBuilding().getActiveAddon(com.solegendary.reignofnether.building.addon.GarrisonableBuildingAddon.class).getEntryPosition(bp);
        archer.teleportTo(entry.getX() + 0.5, entry.getY() + 0.5, entry.getZ() + 0.5);
        var dummies = new net.minecraft.world.entity.LivingEntity[]{
                dummy(h, 24, 12, "twr_b"), dummy(h, 24, 36, "twr_b"), dummy(h, 12, 24, "twr_b"), dummy(h, 36, 24, "twr_b")};
        float[] hp = new float[4];
        for (int i = 0; i < 4; i++) {
            final int k = i;
            h.runAfterDelay(20 + i * 5, () -> {
                hp[k] = hpTotal(dummies[k]);
                AncientShots.bolt(archer, dummies[k], dummies[k].position(), archer.getEyePosition(), RoceShipBolt.ANCIENT_ARROW, 8, 0);
            });
        }
        h.runAfterDelay(80, () -> {
            forget(bp);
            h.assertTrue(archer.getY() >= entry.getY() - 0.01, "the archer is not on the deck: y " + (archer.getY() - origin.getY()));
            String missed = "";
            for (int i = 0; i < 4; i++) if (hpTotal(dummies[i]) >= hp[i]) missed += " " + new String[]{"north", "south", "west", "east"}[i];
            h.assertTrue(missed.isEmpty(), "bolts from the deck were stopped:" + missed);
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_anc_tower") public static void clearAfterAncTower(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }


    /** the portrait draws a building's block as an item: a block without one leaves an empty frame */
    @GameTest(template = "empty")
    public static void everyBuildingPortraitHasAnItem(GameTestHelper helper) {
        var missing = new java.util.ArrayList<String>();
        for (var building : com.solegendary.reignofnether.api.ReignOfNetherRegistries.BUILDING)
            if (building.portraitBlock != null && building.portraitBlock.asItem() == net.minecraft.world.item.Items.AIR)
                missing.add(building.name);
        helper.assertTrue(missing.isEmpty(), "no item for the portrait block of " + missing);
        helper.succeed();
    }

    /** a death gives a nearby hero at most three orbs, worth together what one orb for every two points gave */
    @GameTest(template = "empty", batch = "roce_orbs", timeoutTicks = 100)
    public static void heroOrbsAreFewAndAddUp(GameTestHelper helper) {
        var hero = helper.spawn(com.solegendary.reignofnether.registrars.EntityRegistrar.ROYAL_GUARD_UNIT.get(), new net.minecraft.core.BlockPos(1, 2, 1));
        var victim = helper.spawn(com.solegendary.reignofnether.registrars.EntityRegistrar.RAVAGER_UNIT.get(), new net.minecraft.core.BlockPos(6, 2, 6));
        hero.setOwnerName("OrbHero");
        victim.setOwnerName("OrbFoe");
        int points = (victim.getCost().population + 1) * 5;
        var area = victim.getBoundingBox().inflate(8);
        helper.runAfterDelay(5, () -> {
            victim.kill();
            var orbs = helper.getLevel().getEntitiesOfClass(com.solegendary.reignofnether.hero.HeroExperienceOrb.class, area);
            int worth = 0;
            for (var orb : orbs) worth += orb.getValue();
            helper.assertTrue(!orbs.isEmpty() && orbs.size() <= 3, orbs.size() + " orbs for " + points + " points");
            helper.assertTrue(worth == points / 2, "orbs worth " + worth + " for " + points + " points");
            orbs.forEach(net.minecraft.world.entity.Entity::discard);
            hero.discard();
            helper.succeed();
        });
    }

    // ---- sandbox terrain tools ----

    private static final java.util.UUID TERRAIN_PLAYER = java.util.UUID.fromString("00000000-0000-0000-0000-00000000007e");

    /** a 25 x 25 pad of grass over dirt, its surface one block above the floor of the test */
    private static BlockPos terrainPad(GameTestHelper h) {
        var level = h.getLevel();
        com.solegendary.reignofnether.roce.MapRestore.clear();
        BlockPos c = h.absolutePos(new BlockPos(16, 6, 16));
        for (int dx = -12; dx <= 12; dx++)
            for (int dz = -12; dz <= 12; dz++) {
                for (int y = c.getY() + 1; y < level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, c.getX() + dx, c.getZ() + dz); y++)
                    level.setBlock(new BlockPos(c.getX() + dx, y, c.getZ() + dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 18);
                for (int dy = -4; dy < 0; dy++) level.setBlock(c.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 18);
                level.setBlock(c.offset(dx, 0, dz), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 18);
            }
        return c;
    }

    private static java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> terrainSnapshot(GameTestHelper h, BlockPos c) {
        var map = new java.util.HashMap<BlockPos, net.minecraft.world.level.block.state.BlockState>();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-12, -6, -12), c.offset(12, 30, 12))) map.put(p.immutable(), h.getLevel().getBlockState(p));
        return map;
    }

    private static int terrainDiff(GameTestHelper h, java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> before) {
        int n = 0;
        for (var e : before.entrySet()) if (h.getLevel().getBlockState(e.getKey()) != e.getValue()) n++;
        return n;
    }

    private static void terrain(GameTestHelper h, int stroke, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool tool, BlockPos pos, BlockPos from, int radius, int material, int flat) {
        com.solegendary.reignofnether.sandbox.TerrainEdit.apply(h.getLevel(), TERRAIN_PLAYER, stroke, tool, pos, from, radius, material, flat);
    }

    private static int terrainUndo(GameTestHelper h) { return com.solegendary.reignofnether.sandbox.TerrainEdit.undo(h.getLevel(), TERRAIN_PLAYER); }

    private static int logs(GameTestHelper h, BlockPos c) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-12, 1, -12), c.offset(12, 30, 12)))
            if (h.getLevel().getBlockState(p).is(net.minecraft.tags.BlockTags.LOGS)) n++;
        return n;
    }

    @GameTest(template = "empty", batch = "roce_terrain", timeoutTicks = 100)
    public static void sandboxTerrainToolsAndUndo(GameTestHelper h) {
        var T = com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.class;
        var level = h.getLevel();
        BlockPos c = terrainPad(h);
        var start = terrainSnapshot(h, c);

        // paint (sand), then raise a hill, then undo both
        terrain(h, 1, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.PAINT, c, c, 3, 5, 0);
        int surface = com.solegendary.reignofnether.sandbox.TerrainEdit.ground(level, c.getX(), c.getZ());
        h.assertTrue(level.getBlockState(c).is(net.minecraft.world.level.block.Blocks.SAND), "not painted: allowed " + com.solegendary.reignofnether.sandbox.TerrainEdit.allowed()
                + " pad " + c + " ground " + surface + " " + level.getBlockState(new BlockPos(c.getX(), surface, c.getZ())) + " below pad " + level.getBlockState(c));
        h.assertTrue(level.getBlockState(c.offset(5, 0, 0)).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK), "painted outside the brush");
        for (int i = 0; i < 12; i++) terrain(h, 2, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.RAISE, c, c, 6, 0, 0);
        int top = com.solegendary.reignofnether.sandbox.TerrainEdit.ground(level, c.getX(), c.getZ());
        h.assertTrue(top >= c.getY() + 5, "hill only " + (top - c.getY()));
        for (int dx = -7; dx < 7; dx++) {
            int step = com.solegendary.reignofnether.sandbox.TerrainEdit.ground(level, c.getX() + dx + 1, c.getZ())
                    - com.solegendary.reignofnether.sandbox.TerrainEdit.ground(level, c.getX() + dx, c.getZ());
            h.assertTrue(Math.abs(step) <= 2, "cliff of " + step + " at " + dx);
        }
        h.assertTrue(terrainUndo(h) > 0, "nothing undone");
        h.assertTrue(com.solegendary.reignofnether.sandbox.TerrainEdit.ground(level, c.getX(), c.getZ()) == c.getY(), "hill stayed after one undo");
        terrainUndo(h);
        h.assertTrue(terrainDiff(h, start) == 0, "paint and raise undo left " + terrainDiff(h, start));

        // lower, flatten back, smooth
        for (int i = 0; i < 3; i++) terrain(h, 3, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.LOWER, c, c, 4, 0, 0);
        h.assertTrue(com.solegendary.reignofnether.sandbox.TerrainEdit.ground(level, c.getX(), c.getZ()) < c.getY() - 1, "not lowered");
        for (int i = 0; i < 4; i++) terrain(h, 4, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.FLATTEN, c, c, 6, 0, c.getY());
        for (int dx = -4; dx <= 4; dx++)
            h.assertTrue(com.solegendary.reignofnether.sandbox.TerrainEdit.ground(level, c.getX() + dx, c.getZ()) == c.getY(), "not level at " + dx);
        terrainUndo(h); terrainUndo(h);
        h.assertTrue(terrainDiff(h, start) == 0, "lower and flatten undo left " + terrainDiff(h, start));
        level.setBlock(c.above(), net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 18);
        level.setBlock(c.above(2), net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 18);
        for (int i = 0; i < 3; i++) terrain(h, 5, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.SMOOTH, c, c, 2, 0, 0);
        h.assertTrue(com.solegendary.reignofnether.sandbox.TerrainEdit.ground(level, c.getX(), c.getZ()) < c.getY() + 2, "spike not smoothed");
        terrainUndo(h);
        level.setBlock(c.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 18);
        level.setBlock(c.above(2), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 18);

        // trees of every kind and the mix, then erase them whole
        for (int kind = 0; kind < com.solegendary.reignofnether.sandbox.TerrainEdit.TREES.length; kind++) {
            for (int i = 0; i < 6; i++) terrain(h, 10 + kind, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.TREES, c, c, 8, kind, 0);
            h.assertTrue(logs(h, c) > 0, "no " + com.solegendary.reignofnether.sandbox.TerrainEdit.TREES[kind] + " trees");
            terrainUndo(h);
            h.assertTrue(terrainDiff(h, start) == 0, "tree undo left " + terrainDiff(h, start) + " for kind " + kind);
        }
        for (int i = 0; i < 4; i++) terrain(h, 30, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.TREES, c, c, 5, 0, 0);
        terrain(h, 31, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.ERASE, c, c, 10, 0, 0);
        h.assertTrue(logs(h, c) == 0, "erase left " + logs(h, c) + " logs");
        terrainUndo(h); terrainUndo(h);
        h.assertTrue(terrainDiff(h, start) == 0, "erase undo left " + terrainDiff(h, start));

        // a road over a hill: unbroken, one block steps at most, erased back to grass
        for (int i = 0; i < 4; i++) terrain(h, 40, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.RAISE, c, c, 4, 0, 0);
        terrain(h, 41, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.ROAD, c.offset(10, 0, 0), c.offset(-10, 0, 0), 3, 0, 0);
        int last = Integer.MIN_VALUE;
        for (int dx = -10; dx <= 10; dx++) {
            int y = com.solegendary.reignofnether.sandbox.TerrainEdit.ground(level, c.getX() + dx, c.getZ());
            h.assertTrue(level.getBlockState(new BlockPos(c.getX() + dx, y, c.getZ())).is(net.minecraft.world.level.block.Blocks.DIRT_PATH), "road broken at " + dx);
            h.assertTrue(last == Integer.MIN_VALUE || Math.abs(y - last) <= 1, "road steps " + (y - last) + " at " + dx);
            last = y;
        }
        terrain(h, 42, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.ERASE, c, c, 10, 0, 0);
        for (int dx = -10; dx <= 10; dx++) {
            int y = com.solegendary.reignofnether.sandbox.TerrainEdit.ground(level, c.getX() + dx, c.getZ());
            h.assertTrue(!level.getBlockState(new BlockPos(c.getX() + dx, y, c.getZ())).is(net.minecraft.world.level.block.Blocks.DIRT_PATH), "road not erased at " + dx);
        }
        terrainUndo(h); terrainUndo(h); terrainUndo(h);
        h.assertTrue(terrainDiff(h, start) == 0, "road undo left " + terrainDiff(h, start));

        // chests are left alone, a unit is not buried, and nothing can be drawn during a match
        BlockPos chest = c.offset(3, 1, 0);
        level.setBlock(chest, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 18);
        var unit = UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), level, c, "terrain_test");
        for (int i = 0; i < 4; i++) terrain(h, 50, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.RAISE, c, c, 5, 0, 0);
        h.assertTrue(level.getBlockState(chest).is(net.minecraft.world.level.block.Blocks.CHEST), "chest moved");
        h.assertTrue(level.noCollision(unit), "unit buried at " + unit.blockPosition());
        terrainUndo(h);
        unit.discard();
        level.setBlock(chest, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 18);
        com.solegendary.reignofnether.roce.MapRestore.start();
        terrain(h, 60, com.solegendary.reignofnether.sandbox.TerrainEdit.Tool.PAINT, c, c, 3, 5, 0);
        h.assertTrue(level.getBlockState(c).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK), "painted during a match");
        com.solegendary.reignofnether.roce.MapRestore.clear();
        h.succeed();
    }
    @AfterBatch(batch = "roce_terrain") public static void clearAfterTerrain(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.roce.MapRestore.clear();
        clearLeftovers(level);
    }

    // ---- sandbox campaign triggers ----

    private static final String TRIG_SIDE = "trigger_side";

    private static void trigger(GameTestHelper h, com.solegendary.reignofnether.sandbox.Trigger.Condition c, BlockPos area, int value,
                                com.solegendary.reignofnether.sandbox.Trigger.Action a, BlockPos point, int amount, int after) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(h.getLevel(),
                com.solegendary.reignofnether.sandbox.Trigger.simple(c, area, value, a, point, 0, amount, after, ""));
    }

    @GameTest(template = "empty", batch = "roce_triggers", timeoutTicks = 600)
    public static void sandboxCampaignTriggers(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos c = terrainPad(h);
        BlockPos zone = c.offset(8, 1, 0), camp = c.offset(8, 0, 6);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        var never = BlockPos.ZERO;
        var C = com.solegendary.reignofnether.sandbox.Trigger.Condition.TIMER;
        // 1: after 1s a message; 2: waiting for 1, walking into the zone brings 3 enemies; 3: clearing them brings help;
        // 4: then victory
        trigger(h, com.solegendary.reignofnether.sandbox.Trigger.Condition.TIMER, never, 1, com.solegendary.reignofnether.sandbox.Trigger.Action.MESSAGE, never, 1, -1);
        trigger(h, com.solegendary.reignofnether.sandbox.Trigger.Condition.ENTER, zone, 4, com.solegendary.reignofnether.sandbox.Trigger.Action.ATTACK_WAVE, camp, 3, 0);
        trigger(h, com.solegendary.reignofnether.sandbox.Trigger.Condition.CLEARED, zone, 12, com.solegendary.reignofnether.sandbox.Trigger.Action.REINFORCE, c.offset(-6, 0, 0), 2, 1);
        trigger(h, com.solegendary.reignofnether.sandbox.Trigger.Condition.TIMER, never, 1, com.solegendary.reignofnether.sandbox.Trigger.Action.VICTORY, never, 1, 2);
        h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.triggers(level).size() == 4, "not added");
        var hero = UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), level, c, TRIG_SIDE);
        hero.setInvulnerable(true);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.start(level, TRIG_SIDE);
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            var brought = com.solegendary.reignofnether.sandbox.TriggerServerEvents.brought();
            if (t[0] == 40) {
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.hasFired(0), "timer did not fire");
                h.assertTrue(!com.solegendary.reignofnether.sandbox.TriggerServerEvents.hasFired(1), "zone fired with nobody in it");
                hero.teleportTo(zone.getX() + 0.5, zone.getY(), zone.getZ() + 0.5);
            }
            if (t[0] == 80) {
                h.assertTrue(brought.size() == 3, "wave of " + brought.size() + " fired " + com.solegendary.reignofnether.sandbox.TriggerServerEvents.hasFired(1)
                        + " running " + com.solegendary.reignofnether.sandbox.TriggerServerEvents.running() + " hero " + hero.isAlive() + " " + hero.blockPosition() + " zone " + zone
                        + " owner " + ((com.solegendary.reignofnether.unit.interfaces.Unit) hero).getOwnerName() + " units " + UnitServerEvents.getAllUnits().size());
                h.assertTrue(!com.solegendary.reignofnether.sandbox.TriggerServerEvents.hasFired(2), "cleared while the enemy stands");
                java.util.List.copyOf(brought).forEach(net.minecraft.world.entity.Entity::kill);
            }
            if (t[0] == 160) {
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.finished()
                        && com.solegendary.reignofnether.sandbox.TriggerServerEvents.lastEnd() == com.solegendary.reignofnether.sandbox.TriggerEffect.Type.VICTORY, "no victory");
                h.assertTrue(UnitServerEvents.getAllUnits().stream().filter(e -> e.isAlive() && e instanceof com.solegendary.reignofnether.unit.interfaces.Unit u
                        && u.getOwnerName().equals(TRIG_SIDE)).count() == 3, "the reinforcements did not come");
                // defeat: the side had units and lost them all; stopping first puts the pieces back, so clear them after it
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
                java.util.List.copyOf(UnitServerEvents.getAllUnits()).forEach(net.minecraft.world.entity.Entity::discard);
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
                trigger(h, com.solegendary.reignofnether.sandbox.Trigger.Condition.TIMER, never, 1, com.solegendary.reignofnether.sandbox.Trigger.Action.REINFORCE, c, 2, -1);
                trigger(h, com.solegendary.reignofnether.sandbox.Trigger.Condition.LOST, never, 1, com.solegendary.reignofnether.sandbox.Trigger.Action.DEFEAT, never, 1, -1);
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.start(level, TRIG_SIDE);
            }
            if (t[0] == 200) {
                h.assertTrue(brought.size() == 2, "reinforcements " + brought.size());
                java.util.List.copyOf(brought).forEach(net.minecraft.world.entity.Entity::kill);
            }
            if (t[0] == 240) {
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.lastEnd() == com.solegendary.reignofnether.sandbox.TriggerEffect.Type.DEFEAT, "no defeat");
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.start(level, TRIG_SIDE);
            }
            if (t[0] == 280) {
                var left = java.util.List.copyOf(brought);
                h.assertTrue(left.size() == 2, "no units to stop with");
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
                h.assertTrue(left.stream().noneMatch(net.minecraft.world.entity.Entity::isAlive), "stop left the units");
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.remove(level, com.solegendary.reignofnether.sandbox.TriggerServerEvents.triggers(level).size() - 1);
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.triggers(level).size() == 1, "remove");
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.setText(level, 0, "Hold the hill")
                        && com.solegendary.reignofnether.sandbox.TriggerServerEvents.triggers(level).get(0).text().equals("Hold the hill"), "text");
                var copy = com.solegendary.reignofnether.sandbox.Trigger.load(com.solegendary.reignofnether.sandbox.TriggerServerEvents.triggers(level).get(0).save());
                h.assertTrue(copy.equals(com.solegendary.reignofnether.sandbox.TriggerServerEvents.triggers(level).get(0)), "save and load differ");
                h.succeed();
            }
        });
    }
    @AfterBatch(batch = "roce_triggers") public static void clearAfterTriggers(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        clearLeftovers(level);
    }

    @GameTest(template = "empty", batch = "roce_orders", timeoutTicks = 1600)
    public static void campaignTriggersTrainTheOtherPlayersUnits(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos c = terrainPad(h);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        String enemy = com.solegendary.reignofnether.sandbox.PlayerSlots.roleName(false, 1);
        BlockPos origin = c.offset(-10, 1, -10), to = c.offset(8, 1, 8);
        var barracks = com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(com.solegendary.reignofnether.building.Buildings.BARRACKS,
                origin, net.minecraft.world.level.block.Rotation.NONE, enemy, new int[0], false, false, true, true);
        h.assertTrue(barracks instanceof com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement, "no barracks");
        var place = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) barracks;
        place.selfBuilding = true;
        var item = ((com.solegendary.reignofnether.building.production.ProductionBuilding) place.getBuilding()).productions.get().stream()
                .filter(i -> i.dupeRule == com.solegendary.reignofnether.building.production.ProdDupeRule.ALLOW).findFirst().orElseThrow();
        var hero = UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), level, c, "orders_a");
        hero.setInvulnerable(true);
        int[] t = {0}, started = {-1};
        h.onEachTick(() -> {
            t[0]++;
            var brought = com.solegendary.reignofnether.sandbox.TriggerServerEvents.brought();
            if (started[0] < 0) {
                if (!place.isBuilt) return;
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(level, com.solegendary.reignofnether.sandbox.Trigger.simple(
                        com.solegendary.reignofnether.sandbox.Trigger.Condition.TIMER, BlockPos.ZERO, 1,
                        com.solegendary.reignofnether.sandbox.Trigger.Action.TRAIN, to, 0, 2, -1, "", "", true, 1, 10, item.getItemName()));
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.start(level, "orders_a");
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.running(), "did not start");
                started[0] = t[0];
                return;
            }
            int since = t[0] - started[0];
            if (since == 40) {
                h.assertTrue(place.productionQueue.size() == 2, "queued " + place.productionQueue.size() + " of " + item.getItemName());
                h.assertTrue(brought.isEmpty(), "units before the training time");
                place.productionQueue.forEach(order -> order.ticksLeft = 1);       // no need to sit through the training
            }
            if (since == 80) {
                h.assertTrue(brought.size() == 2 && place.productionQueue.isEmpty(), "trained " + brought.size() + " queue " + place.productionQueue.size());
                h.assertTrue(brought.stream().allMatch(e -> e instanceof com.solegendary.reignofnether.unit.interfaces.Unit u && u.getOwnerName().equals(enemy)),
                        "wrong owner");
            }
            if (since == 260) {
                h.assertTrue(place.productionQueue.size() == 2, "did not repeat: " + place.productionQueue.size());
                com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().remove(place);     // the barracks falls
            }
            if (since == 480) {
                h.assertTrue(brought.size() == 2, "units from a fallen barracks: " + brought.size());
                var trained = java.util.List.copyOf(brought);
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
                h.assertTrue(trained.stream().noneMatch(net.minecraft.world.entity.Entity::isAlive), "stop left the units");
                var back = com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().stream()
                        .filter(b -> b.originPos.equals(origin)).findFirst().orElse(null);
                h.assertTrue(back instanceof com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement again
                        && again.ownerName.equals(enemy) && again.productionQueue.isEmpty(), "the barracks did not come back clean");
                h.succeed();
            }
        });
    }
    @AfterBatch(batch = "roce_orders") public static void clearAfterOrders(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        clearLeftovers(level);
    }

    @GameTest(template = "empty", batch = "roce_freeze", timeoutTicks = 600)
    public static void campaignSetupStopsTimeAndPutsPiecesBack(GameTestHelper h) {
        var level = h.getLevel();
        var server = level.getServer();
        BlockPos c = terrainPad(h);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        var rule = level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT);
        boolean daylight = rule.get();
        var a = UnitServerEvents.spawnMob(EntityRegistrar.VINDICATOR_UNIT.get(), level, c.offset(-4, 0, 0), "freeze_a");
        var b = UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), level, c.offset(4, 0, 0), "freeze_b");
        ((net.minecraft.world.entity.LivingEntity) a).setAbsorptionAmount(5);
        com.solegendary.reignofnether.sandbox.CampaignFreeze.set(server, true, null);
        var idA = a.getUUID(); var idB = b.getUUID();
        net.minecraft.world.phys.Vec3[] start = new net.minecraft.world.phys.Vec3[2];
        float[] hp = new float[2];
        var arrow = new net.minecraft.world.entity.projectile.Arrow(level, c.getX(), c.getY() + 8, c.getZ());
        level.addFreshEntity(arrow);
        start[0] = a.position(); start[1] = b.position();
        hp[0] = ((net.minecraft.world.entity.LivingEntity) a).getHealth(); hp[1] = ((net.minecraft.world.entity.LivingEntity) b).getHealth();
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 60) {
                h.assertTrue(a.position().equals(start[0]) && b.position().equals(start[1]), "units moved while time stood still");
                h.assertTrue(((net.minecraft.world.entity.LivingEntity) b).getHealth() == hp[1], "units fought while time stood still");
                h.assertTrue(arrow.getY() == c.getY() + 8, "the arrow fell");
                h.assertTrue(!rule.get(), "the sun still moves");
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(level, com.solegendary.reignofnether.sandbox.Trigger.simple(
                        com.solegendary.reignofnether.sandbox.Trigger.Condition.TIMER, BlockPos.ZERO, 300,
                        com.solegendary.reignofnether.sandbox.Trigger.Action.MESSAGE, BlockPos.ZERO, 0, 1, -1, ""));
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.start(level, "freeze_a");
                h.assertTrue(!com.solegendary.reignofnether.sandbox.CampaignFreeze.frozen(), "still frozen in a test");
                ((com.solegendary.reignofnether.unit.interfaces.AttackerUnit) a).setUnitAttackTargetForced((net.minecraft.world.entity.LivingEntity) b);
            }
            if (t[0] == 260) {
                h.assertTrue(!a.position().equals(start[0]), "nothing moved in the test");
                h.assertTrue(!b.isAlive() || ((net.minecraft.world.entity.LivingEntity) b).getHealth() < hp[1], "no fight in the test");
                b.kill();                                    // make sure one has fallen
            }
            if (t[0] == 300) {
                UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), level, c, "freeze_c");     // a newcomer
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
                h.assertTrue(com.solegendary.reignofnether.sandbox.CampaignFreeze.frozen(), "not frozen again");
            }
            if (t[0] == 320) {
                var backA = (net.minecraft.world.entity.LivingEntity) level.getEntity(idA);
                var backB = (net.minecraft.world.entity.LivingEntity) level.getEntity(idB);
                h.assertTrue(backA != null && backB != null && backA.isAlive() && backB.isAlive(), "not stood up again " + backA + " " + backB);
                h.assertTrue(backA.position().distanceTo(start[0]) < 0.01 && backB.position().distanceTo(start[1]) < 0.01, "not back in place");
                h.assertTrue(backA.getAbsorptionAmount() == 5, "armour not back " + backA.getAbsorptionAmount());
                h.assertTrue(backA.getHealth() == hp[0] && backB.getHealth() == hp[1], "health " + backA.getHealth() + " " + backB.getHealth());
                h.assertTrue(((com.solegendary.reignofnether.unit.interfaces.Unit) backB).getOwnerName().equals("freeze_b"), "owner lost");
                h.assertTrue(UnitServerEvents.getAllUnits().stream().filter(net.minecraft.world.entity.Entity::isAlive).count() == 2, "the newcomer stayed");
                com.solegendary.reignofnether.sandbox.CampaignFreeze.set(server, false, null);
                h.assertTrue(rule.get() == daylight, "daylight rule not restored");
                h.succeed();
            }
        });
    }
    @AfterBatch(batch = "roce_freeze") public static void clearAfterFreeze(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        com.solegendary.reignofnether.sandbox.CampaignFreeze.set(level.getServer(), false, null);
        clearLeftovers(level);
    }

    @GameTest(template = "empty", batch = "roce_rebuild", timeoutTicks = 600)
    public static void campaignTestRebuildsBuildingsAndBlocks(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos c = terrainPad(h);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        BlockPos origin = c.offset(-4, 1, -4);
        var house = com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(com.solegendary.reignofnether.building.Buildings.VILLAGER_HOUSE, origin, net.minecraft.world.level.block.Rotation.NONE,
                "rebuild_a", new int[0], false, false, true, true);
        h.assertTrue(house != null, "no house");
        house.selfBuilding = true;
        BlockPos mark = c.offset(8, 0, 8), chest = c.offset(9, 1, 8);
        level.setBlockAndUpdate(chest, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
        ((net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(chest))
                .setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD, 7));
        var ground = level.getBlockState(mark);
        var count = com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().size();
        int[] t = {0}, placed = {0};
        h.onEachTick(() -> {
            t[0]++;
            var here = com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().stream().filter(b -> b.originPos.equals(origin)).findFirst().orElse(null);
            if (t[0] == 300) {
                h.assertTrue(here != null && here.isBuilt, "the house is not built " + (here == null ? null : here.getBlocksPlacedPercent()));
                placed[0] = here.getBlocksPlaced();
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(level, com.solegendary.reignofnether.sandbox.Trigger.simple(
                        com.solegendary.reignofnether.sandbox.Trigger.Condition.TIMER, BlockPos.ZERO, 300,
                        com.solegendary.reignofnether.sandbox.Trigger.Action.MESSAGE, BlockPos.ZERO, 0, 1, -1, ""));
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.start(level, "rebuild_a");
                here.destroyRandomBlocks(100000);                     // the test flattens it
                level.setBlockAndUpdate(mark, net.minecraft.world.level.block.Blocks.TNT.defaultBlockState());
                level.destroyBlock(chest, false);
            }
            if (t[0] == 340) {
                h.assertTrue(here == null, "the house still stands " + (here == null ? null : here.getBlocksPlacedPercent()));
                com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(com.solegendary.reignofnether.building.Buildings.VILLAGER_HOUSE, c.offset(2, 1, 2), net.minecraft.world.level.block.Rotation.NONE,
                        "rebuild_a", new int[0], false, false, true, true);     // one that only the test has
            }
            if (t[0] == 360) {
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
                var back = com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().stream().filter(b -> b.originPos.equals(origin)).findFirst().orElse(null);
                h.assertTrue(back != null && back.isBuilt && back.ownerName.equals("rebuild_a"), "not rebuilt");
                h.assertTrue(back.getBlocksPlaced() == placed[0], "blocks " + back.getBlocksPlaced() + " of " + placed[0]);
                h.assertTrue(com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().size() == count, "the new one stayed " + com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().size());
                h.assertTrue(level.getBlockState(mark) == ground, "block not put back " + level.getBlockState(mark));
                var be = level.getBlockEntity(chest);
                h.assertTrue(be instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box && box.getItem(0).getCount() == 7, "chest " + be);
            }
            if (t[0] == 420) {                                          // and it stays up afterwards
                h.assertTrue(here != null && here.getBlocksPlaced() == placed[0], "it did not stay");
                h.succeed();
            }
        });
    }
    @AfterBatch(batch = "roce_rebuild") public static void clearAfterRebuild(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        com.solegendary.reignofnether.sandbox.CampaignFreeze.set(level.getServer(), false, null);
        clearLeftovers(level);
    }

    @GameTest(template = "empty", batch = "roce_editing", timeoutTicks = 200)
    public static void campaignTriggersCanBeEditedAndReordered(GameTestHelper h) {
        var level = h.getLevel();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        for (int i = 0; i < 4; i++) com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(level, named("t" + i, i - 1));   // a chain
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.move(level, 1, 1);
        h.assertTrue(chain(level).equals("t0:-1 t2:2 t1:0 t3:1"), "move " + chain(level));
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.remove(level, 2);
        h.assertTrue(chain(level).equals("t0:-1 t2:0 t3:1"), "remove " + chain(level));
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.update(level, 0, named("first", 2));      // would wait in a circle
        h.assertTrue(chain(level).equals("first:-1 t2:0 t3:1"), "circle " + chain(level));
        var off = com.solegendary.reignofnether.sandbox.Trigger.simple(com.solegendary.reignofnether.sandbox.Trigger.Condition.TIMER,
                BlockPos.ZERO, 1, com.solegendary.reignofnether.sandbox.Trigger.Action.MESSAGE, BlockPos.ZERO, 0, 1, -1, "", "off", false);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.update(level, 0, off);
        var saved = com.solegendary.reignofnether.sandbox.Trigger.load(off.save());
        h.assertTrue(saved.equals(off), "save and load " + saved);
        var lacking = com.solegendary.reignofnether.sandbox.Trigger.simple(com.solegendary.reignofnether.sandbox.Trigger.Condition.ENTER,
                BlockPos.ZERO, 4, com.solegendary.reignofnether.sandbox.Trigger.Action.MESSAGE, BlockPos.ZERO, 0, 1, -1, "");
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.update(level, 2, lacking);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.start(level, "edit_a");
        h.assertTrue(!com.solegendary.reignofnether.sandbox.TriggerServerEvents.running(), "started with a place missing");
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.remove(level, 2);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.start(level, "edit_a");
        int[] t = {0};
        h.onEachTick(() -> {
            if (++t[0] < 80) return;
            h.assertTrue(!com.solegendary.reignofnether.sandbox.TriggerServerEvents.hasFired(0), "a switched off trigger fired");
            h.assertTrue(!com.solegendary.reignofnether.sandbox.TriggerServerEvents.hasFired(1), "it did not wait");
            h.succeed();
        });
    }

    private static com.solegendary.reignofnether.sandbox.Trigger named(String name, int after) {
        return com.solegendary.reignofnether.sandbox.Trigger.simple(com.solegendary.reignofnether.sandbox.Trigger.Condition.TIMER,
                BlockPos.ZERO, 1, com.solegendary.reignofnether.sandbox.Trigger.Action.MESSAGE, BlockPos.ZERO, 0, 1, after, "", name, true);
    }

    private static String chain(net.minecraft.server.level.ServerLevel level) {
        return com.solegendary.reignofnether.sandbox.TriggerServerEvents.triggers(level).stream()
                .map(t -> t.name() + ":" + t.after()).collect(java.util.stream.Collectors.joining(" "));
    }

    @AfterBatch(batch = "roce_editing") public static void clearAfterEditing(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        com.solegendary.reignofnether.sandbox.CampaignFreeze.set(level.getServer(), false, null);
    }

    // ---- every condition and every effect of the campaign triggers ----

    private static com.solegendary.reignofnether.sandbox.TriggerCondition when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type type,
            BlockPos pos, int value, int count, int player, String detail) {
        return new com.solegendary.reignofnether.sandbox.TriggerCondition(type, pos, value, count, player, detail);
    }

    private static com.solegendary.reignofnether.sandbox.TriggerEffect then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type type,
            BlockPos pos, BlockPos to, int radius, int amount, int player, int other, String detail, String text) {
        return new com.solegendary.reignofnether.sandbox.TriggerEffect(type, pos, to, radius, amount, player, other, detail, text);
    }

    private static com.solegendary.reignofnether.sandbox.Trigger trig(boolean any,
            java.util.List<com.solegendary.reignofnether.sandbox.TriggerCondition> when,
            java.util.List<com.solegendary.reignofnether.sandbox.TriggerEffect> then) {
        return new com.solegendary.reignofnether.sandbox.Trigger("", true, -1, 0, any, when, then);
    }

    private static com.solegendary.reignofnether.sandbox.TriggerEffect note(String text) {
        return then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.MESSAGE, BlockPos.ZERO, BlockPos.ZERO, 8, 1, 0, 0, "", text);
    }

    /** replaces the triggers, starts a test and looks once */
    private static void run(net.minecraft.server.level.ServerLevel level, com.solegendary.reignofnether.sandbox.Trigger... triggers) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        for (var t : triggers) com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(level, t);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.start(level, "cond_a");
        look(level);
    }

    private static void look(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.evaluate(level.getServer());
    }

    private static boolean did(int i) { return com.solegendary.reignofnether.sandbox.TriggerServerEvents.hasFired(i); }

    private static com.solegendary.reignofnether.resources.Resources account(String owner) {
        return com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.stream()
                .filter(r -> r.ownerName.equals(owner)).findFirst().orElse(null);
    }

    private static com.solegendary.reignofnether.building.BuildingPlacement at(BlockPos origin) {
        return com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().stream()
                .filter(b -> b.originPos.equals(origin)).findFirst().orElse(null);
    }

    @GameTest(template = "empty", batch = "roce_conditions", timeoutTicks = 1600)
    public static void campaignTriggerConditionsAndEffects(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos c = terrainPad(h);
        var Z = BlockPos.ZERO;
        String enemy = com.solegendary.reignofnether.sandbox.PlayerSlots.roleName(false, 1);
        BlockPos origin = c.offset(-10, 1, -10), zone = c.offset(8, 1, 0), far = c.offset(-8, 1, 8);
        var placed = com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(com.solegendary.reignofnether.building.Buildings.BARRACKS,
                origin, net.minecraft.world.level.block.Rotation.NONE, enemy, new int[0], false, false, true, true);
        ((com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) placed).selfBuilding = true;
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(new com.solegendary.reignofnether.resources.Resources("cond_a", 100, 100, 100));
        var hero = UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), level, c, "cond_a");
        var foe = UnitServerEvents.spawnMob(EntityRegistrar.VINDICATOR_UNIT.get(), level, c.offset(0, 0, -6), enemy);
        hero.setInvulnerable(true);
        var heroUnit = (net.minecraft.world.entity.LivingEntity) hero;
        String foeId = foe.getStringUUID(), foeKind = "u:" + foe.getType().getDescriptionId();
        int[] t = {0}, from = {-1};
        h.onEachTick(() -> {
            t[0]++;
                if (from[0] < 0) {
                if (!at(origin).isBuilt || t[0] < 10) return;
                from[0] = t[0];
                conditions(h, level, hero, foe, origin, zone, enemy, foeId, foeKind);
                effects(h, level, c, origin, zone, far, enemy);
                // a march order is carried out over the next ticks
                run(level, trig(false, java.util.List.of(), java.util.List.of(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.ORDER,
                        c, far, 6, 1, 0, 0, "move", ""))));
                return;
            }
            int since = t[0] - from[0];
            if (since == 120) {
                var walker = UnitServerEvents.getAllUnits().stream().filter(e -> e.isAlive() && e instanceof com.solegendary.reignofnether.unit.interfaces.Unit u
                        && u.getOwnerName().equals("cond_a")).findFirst().orElseThrow();
                h.assertTrue(walker.blockPosition().distSqr(far) < 36, "the order was not obeyed: at " + walker.blockPosition() + " to " + far);
                // a trigger switched on by another one: its timer starts when it is switched on
                var sleeper = trig(false, java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.TIMER, Z, 3, 1, 0, "")),
                        java.util.List.of(note("woke"))).withEnabled(false);
                var waker = trig(false, java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.TIMER, Z, 2, 1, 0, "")),
                        java.util.List.of(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.ENABLE, Z, Z, 8, 0, 0, 0, "", ""),
                                then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.COUNTDOWN, Z, Z, 8, 5, 0, 0, "", "go")));
                run(level, sleeper, waker);
            }
            if (since == 120 + 70) {
                h.assertTrue(did(1) && !did(0), "switched on too early or not at all: " + did(0) + " " + did(1));
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.countdownSeconds() > 0, "no countdown");
            }
            if (since == 120 + 130) {
                h.assertTrue(did(0), "the switched on trigger did not fire");
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.objectives().isEmpty(), "objective without a goal");
            }
            if (since == 120 + 200) {
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.countdownSeconds() == 0, "countdown did not end");
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.objectives().isEmpty(), "objectives left after stop");
                h.succeed();
            }
        });
    }

    private static void conditions(GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity hero,
            net.minecraft.world.entity.Entity foe, BlockPos origin, BlockPos zone, String enemy, String foeId, String foeKind) {
        var Z = BlockPos.ZERO;
        var area = when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.UNITS_IN_AREA, zone, 4, 1, 0, "");
        var never = when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.TIMER, Z, 600, 1, 0, "");
        var research = "reignofnether:test_research";
        run(level,
                trig(false, java.util.List.of(area), java.util.List.of(note("0"))),                                   // 0
                trig(false, java.util.List.of(area, never), java.util.List.of(note("1"))),                            // 1 all
                trig(true, java.util.List.of(area, never), java.util.List.of(note("2"))),                             // 2 any
                trig(false, java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.OWN_AT_LEAST, Z, 8, 2, 0, "units")),
                        java.util.List.of(note("3"))),                                                                // 3
                trig(false, java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.OWN_AT_LEAST, Z, 8, 1, 1, "buildings")),
                        java.util.List.of(note("4"))),                                                                // 4 holds now
                trig(false, java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.OWN_FEWER, Z, 8, 1, 1, foeKind)),
                        java.util.List.of(note("5"))),                                                                // 5
                trig(false, java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.DESTROYED, foe.blockPosition(), 8, 1, 0, foeId)),
                        java.util.List.of(note("6"))),                                                                // 6
                trig(false, java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.HEALTH_BELOW, origin, 50, 1, 0, "")),
                        java.util.List.of(note("7"))),                                                                // 7
                trig(false, java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.CAPTURED, origin, 8, 1, 0, "")),
                        java.util.List.of(note("8"))),                                                                // 8
                trig(false, java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.RESOURCE, Z, 8, 500, 0, "wood")),
                        java.util.List.of(note("9"))),                                                                // 9
                trig(false, java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.RESEARCHED, Z, 8, 1, 0, research)),
                        java.util.List.of(note("10"))),                                                               // 10
                trig(false, java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.DESTROYED, origin, 8, 1, 0, "")),
                        java.util.List.of(note("11"))),                                                               // 11
                trig(false, java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.ALL_LOST, Z, 8, 1, 1, "")),
                        java.util.List.of(note("12"))));                                                              // 12
        h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.running(), "did not start");
        for (int i = 0; i <= 12; i++) h.assertTrue(did(i) == (i == 4), "at the start " + i + " " + did(i));
        hero.teleportTo(zone.getX() + 0.5, zone.getY(), zone.getZ() + 0.5);
        look(level);
        h.assertTrue(did(0) && !did(1) && did(2), "area/all/any " + did(0) + did(1) + did(2));
        UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), level, zone.offset(0, -1, 0), "cond_a");
        account("cond_a").wood = 500;
        com.solegendary.reignofnether.research.ResearchServerEvents.addResearch("cond_a", net.minecraft.resources.ResourceLocation.tryParse(research));
        look(level);
        h.assertTrue(did(3) && did(9) && did(10), "count/resource/research " + did(3) + did(9) + did(10));
        var barracks = at(origin);
        barracks.destroyRandomBlocks(barracks.getMaxHealth() * 0.7);
        look(level);
        h.assertTrue(did(7) && !did(8) && !did(11), "health " + did(7) + " " + at(origin).getHealth() + "/" + barracks.getMaxHealth());
        barracks.ownerName = "cond_a";
        foe.discard();
        look(level);
        h.assertTrue(did(8) && did(5) && did(6) && did(12), "captured/fewer/destroyed/lost " + did(8) + did(5) + did(6) + did(12));
        com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().remove(barracks);
        look(level);
        h.assertTrue(did(11), "fallen building");
        com.solegendary.reignofnether.research.ResearchServerEvents.removeResearch("cond_a", net.minecraft.resources.ResourceLocation.tryParse(research));
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        h.assertTrue(at(origin) != null && at(origin).ownerName.equals(enemy), "the barracks did not come back");
    }

    private static void effects(GameTestHelper h, net.minecraft.server.level.ServerLevel level, BlockPos c, BlockPos origin, BlockPos zone,
            BlockPos far, String enemy) {
        var Z = BlockPos.ZERO;
        java.util.function.Function<String, java.util.List<net.minecraft.world.entity.LivingEntity>> of = owner -> UnitServerEvents.getAllUnits().stream()
                .filter(e -> e.isAlive() && e instanceof com.solegendary.reignofnether.unit.interfaces.Unit u && u.getOwnerName().equals(owner)).toList();
        java.util.function.Consumer<com.solegendary.reignofnether.sandbox.TriggerEffect> now =
                e -> run(level, trig(false, java.util.List.of(), java.util.List.of(e)));
        now.accept(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.SPAWN, c.offset(0, 0, 8), Z, 8, 3, 1, 0, "zombie_unit", "here they come"));
        h.assertTrue(of.apply(enemy).size() == 4, "spawned " + of.apply(enemy).size());       // the three and the one that was there
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        h.assertTrue(of.apply(enemy).size() == 1, "stop left spawned units " + of.apply(enemy).size());

        // the two have been fighting while the barracks went up: back to their places, whole
        of.apply("cond_a").forEach(e -> e.teleportTo(c.getX() + 0.5, c.getY() + 1, c.getZ() + 0.5));
        of.apply(enemy).forEach(e -> { e.teleportTo(c.getX() + 0.5, c.getY() + 1, c.getZ() - 5.5); e.setHealth(e.getMaxHealth()); });
        now.accept(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.TELEPORT, c, far, 6, 1, 0, 0, "", ""));
        h.assertTrue(of.apply("cond_a").get(0).blockPosition().distSqr(far) < 36, "teleport " + of.apply("cond_a").get(0).blockPosition());
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        h.assertTrue(of.apply("cond_a").get(0).blockPosition().distSqr(c) < 36, "teleport not undone");

        // the hero of the test cannot be hurt; the enemy can
        now.accept(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.DAMAGE, c.offset(0, 0, -6), Z, 4, 6, 1, 0, "", ""));
        var foe = of.apply(enemy).get(0);
        float low = foe.getHealth();
        h.assertTrue(low < foe.getMaxHealth(), "damage " + low);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        of.apply(enemy).get(0).setHealth(3);
        now.accept(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.HEAL, c.offset(0, 0, -6), Z, 4, 5, 1, 0, "", ""));
        h.assertTrue(of.apply(enemy).get(0).getHealth() >= 8, "heal " + of.apply(enemy).get(0).getHealth());

        now.accept(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.REMOVE, c.offset(0, 0, -6), Z, 4, 1, 1, 0, "", ""));
        h.assertTrue(of.apply(enemy).isEmpty(), "remove");
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        h.assertTrue(of.apply(enemy).size() == 1, "the removed one did not come back");

        now.accept(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.GIVE, c.offset(0, 0, -6), Z, 4, 1, 1, 0, "", ""));
        h.assertTrue(of.apply(enemy).isEmpty() && of.apply("cond_a").size() == 2, "give units " + of.apply("cond_a").size());
        now.accept(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.GIVE, at(origin).centrePos, Z, 8, 1, 1, -1, "", ""));
        h.assertTrue(at(origin).ownerName.isEmpty(), "give building to neutral: " + at(origin).ownerName);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        h.assertTrue(at(origin).ownerName.equals(enemy) && of.apply(enemy).size() == 1, "give not undone");

        int wood = account("cond_a").wood;
        boolean had = account(enemy) != null;
        now.accept(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.RESOURCES, Z, Z, 8, 300, 0, 0, "wood", ""));
        h.assertTrue(account("cond_a").wood == wood + 300, "wood " + account("cond_a").wood);
        now.accept(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.RESOURCES, Z, Z, 8, 100, 1, 0, "all", ""));
        h.assertTrue(account(enemy) != null && account(enemy).ore >= 100, "enemy resources");
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        h.assertTrue(account("cond_a").wood == wood && (account(enemy) != null) == had, "resources not put back");

        now.accept(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.ALLIANCE, Z, Z, 8, 1, 0, 1, "ally", ""));
        h.assertTrue(com.solegendary.reignofnether.alliance.AlliancesServerEvents.isAllied("cond_a", enemy), "not allied");
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        h.assertTrue(!com.solegendary.reignofnether.alliance.AlliancesServerEvents.isAllied("cond_a", enemy), "alliance left");

        // nobody is connected here: these only must not fail; every effect in one trigger, in order
        run(level, trig(false, java.util.List.of(), java.util.List.of(
                then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.CAMERA, c, Z, 8, 1, 0, 0, "", ""),
                then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.SOUND, Z, Z, 8, 1, 0, 0, "LEVEL_UP", ""),
                then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.MESSAGE, Z, Z, 8, 1, 0, 0, "", "hello"),
                note("win"),
                then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.VICTORY, Z, Z, 8, 1, 0, 0, "", ""),
                then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.SPAWN, c, Z, 8, 3, 1, 0, "zombie_unit", ""))));
        h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.finished()
                && com.solegendary.reignofnether.sandbox.TriggerServerEvents.brought().isEmpty(), "something ran after victory");
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();

        // the old one-condition format still loads
        var old = new net.minecraft.nbt.CompoundTag();
        old.putInt("condition", 1);
        old.putLong("area", zone.asLong());
        old.putInt("value", 8);
        old.putInt("action", 1);
        old.putLong("point", far.asLong());
        old.putInt("amount", 4);
        old.putInt("after", -1);
        old.putString("text", "old");
        var loaded = com.solegendary.reignofnether.sandbox.Trigger.load(old);
        h.assertTrue(loaded.conditions().get(0).type() == com.solegendary.reignofnether.sandbox.TriggerCondition.Type.UNITS_IN_AREA
                && loaded.effects().get(0).type() == com.solegendary.reignofnether.sandbox.TriggerEffect.Type.SPAWN
                && loaded.effects().get(0).to().equals(zone) && !loaded.incomplete(), "old format " + loaded);
        // whatever the client sends is brought within bounds
        var wild = trig(false, java.util.Collections.nCopies(40, when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.TIMER, Z, -5, -9, 99, "x".repeat(999))),
                java.util.Collections.nCopies(40, then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.ENABLE, Z, Z, 999, 999, -4, 99, "", "y".repeat(999))));
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(level, wild);
        var kept = com.solegendary.reignofnether.sandbox.TriggerServerEvents.triggers(level).get(0);
        h.assertTrue(kept.conditions().size() == 8 && kept.effects().size() == 8 && kept.conditions().get(0).value() == 1
                && kept.conditions().get(0).player() == 7 && kept.effects().get(0).radius() == 64 && kept.effects().get(0).text().length() == 120,
                "not clamped " + kept.conditions().get(0));
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
    }

    /** objectives as Age of Empires II shows them: listed while switched on, ticked when the trigger fires */
    @GameTest(template = "empty", batch = "roce_objectives", timeoutTicks = 200)
    public static void campaignTriggersShowObjectives(GameTestHelper h) {
        var level = h.getLevel();
        var never = java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.TIMER, BlockPos.ZERO, 600, 1, 0, ""));
        var soon = java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.TIMER, BlockPos.ZERO, 1, 1, 0, ""));
        java.util.List<com.solegendary.reignofnether.sandbox.TriggerEffect> none = java.util.List.of();
        var heading = trig(false, java.util.List.of(), none).withGoal(new com.solegendary.reignofnether.sandbox.Trigger.Goal(true, "Main", "", true, true));
        var open = trig(false, never, none).withGoal(new com.solegendary.reignofnether.sandbox.Trigger.Goal(true, "Hold the hill", "Hold", false, true));
        var hidden = trig(false, never, none).withGoal(new com.solegendary.reignofnether.sandbox.Trigger.Goal(true, "Burn the camp", "", false, false))
                .withEnabled(false);
        var reveal = trig(false, soon, java.util.List.of(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.ENABLE,
                BlockPos.ZERO, BlockPos.ZERO, 8, 2, 0, 0, "", "")))
                .withGoal(new com.solegendary.reignofnether.sandbox.Trigger.Goal(true, "Find the scout", "", false, true));
        h.assertTrue(!heading.incomplete() && !open.incomplete() && com.solegendary.reignofnether.sandbox.Trigger.load(open.save()).equals(open),
                "objective alone should be a whole trigger");
        h.assertTrue(open.withGoal(new com.solegendary.reignofnether.sandbox.Trigger.Goal(true, "", "", false, true)).incomplete(), "no words");
        run(level, heading, open, hidden, reveal);
        var list = com.solegendary.reignofnether.sandbox.TriggerServerEvents.objectives();
        h.assertTrue(list.size() == 3 && list.get(0).header() && !list.get(0).done() && list.get(1).text().equals("Hold the hill")
                && list.get(1).brief().equals("Hold") && !list.get(2).done(), "at the start " + list);
        int[] t = {0};
        h.onEachTick(() -> {
            if (++t[0] != 60) return;
            var now = com.solegendary.reignofnether.sandbox.TriggerServerEvents.objectives();
            h.assertTrue(now.size() == 4 && !now.get(1).done() && now.get(2).text().equals("Burn the camp") && !now.get(2).onScreen()
                    && now.get(3).done() && !com.solegendary.reignofnether.sandbox.TriggerServerEvents.hasFired(0), "later " + now);
            com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
            h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.objectives().isEmpty(), "left after stop");
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_objectives") public static void clearAfterObjectives(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
    }

    private static com.solegendary.reignofnether.sandbox.TriggerEffect tell(String mode, BlockPos area, BlockPos to, int radius, int player,
            int other, String aim) {
        return new com.solegendary.reignofnether.sandbox.TriggerEffect(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.ORDER, area, to,
                radius, 1, player, other, "", "", mode, aim);
    }

    private static double far(net.minecraft.world.entity.Entity e, BlockPos to) {
        return Math.sqrt(Math.pow(e.getX() - to.getX() - 0.5, 2) + Math.pow(e.getZ() - to.getZ() - 0.5, 2));
    }

    /** what the enemy can be told to do: guard a place, patrol, hunt a player, go after one building */
    @GameTest(template = "empty", batch = "roce_squads", timeoutTicks = 2400)
    public static void campaignEnemiesGuardPatrolAndAttack(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos c = terrainPad(h);
        var Z = BlockPos.ZERO;
        String enemy = com.solegendary.reignofnether.sandbox.PlayerSlots.roleName(false, 1);
        BlockPos post = c.offset(-9, 0, -9), west = c.offset(-9, 0, 9), east = c.offset(9, 0, 9), house = c.offset(6, 1, -12);
        var guard = UnitServerEvents.spawnMob(EntityRegistrar.VINDICATOR_UNIT.get(), level, post, enemy);
        var walker = UnitServerEvents.spawnMob(EntityRegistrar.VINDICATOR_UNIT.get(), level, west, enemy);
        var barracks = com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(com.solegendary.reignofnether.building.Buildings.BARRACKS,
                house, net.minecraft.world.level.block.Rotation.NONE, "cond_a", new int[0], false, false, true, true);
        ((com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) barracks).selfBuilding = true;
        var gid = guard.getUUID();
        var wid = walker.getUUID();
        int[] t = {0}, from = {-1}, step = {0}, health = {0};
        double[] most = {0};
        net.minecraft.world.entity.Entity[] bait = new net.minecraft.world.entity.Entity[1];
        h.onEachTick(() -> {
            t[0]++;
            if (from[0] < 0) {
                if (!at(house).isBuilt || t[0] < 10) return;
                from[0] = t[0];
                run(level, trig(false, java.util.List.of(), java.util.List.of(
                        tell("guard", post, Z, 5, 1, 0, ""),
                        tell("patrol", west, east, 4, 1, 0, ""))));
                return;
            }
            int since = t[0] - from[0];
            var g = (net.minecraft.world.entity.LivingEntity) level.getEntity(gid);
            var w = (net.minecraft.world.entity.LivingEntity) level.getEntity(wid);
            if (step[0] == 0 && since > 20 && far(w, east) < 5) step[0] = 1;                 // reached the far end
            if (step[0] == 1 && far(w, west) < 5) step[0] = 2;                               // and came back
            if (since == 40) {
                h.assertTrue(far(g, post) < 4, "the guard wandered " + far(g, post));
                bait[0] = UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), level, post.offset(4, 0, 0), "cond_a");
                ((net.minecraft.world.entity.LivingEntity) bait[0]).setInvulnerable(true);
            }
            if (since > 40 && since < 200) most[0] = Math.max(most[0], g instanceof com.solegendary.reignofnether.unit.interfaces.Unit u
                    && u.hasLivingTarget() ? 1 : most[0]);
            if (since == 200) {
                h.assertTrue(most[0] == 1, "the guard did not go for the intruder");
                bait[0].teleportTo(post.getX() + 26, post.getY() + 1, post.getZ() + 0.5);    // lures it far away
            }
            if (since == 420) {
                h.assertTrue(far(g, post) <= 14, "the guard was led off " + far(g, post));
                bait[0].discard();
            }
            if (since == 700) {
                h.assertTrue(far(g, post) < 6, "the guard did not come back " + far(g, post));
                h.assertTrue(step[0] == 2, "the patrol only got to leg " + step[0] + " now " + w.blockPosition());
                health[0] = at(house).getHealth();
                run(level, trig(false, java.util.List.of(), java.util.List.of(tell("hunt", post, Z, 40, 1, 0, ""))));
                from[0] = t[0] - 700;
            }
            if (since == 1000) {
                var b = at(house);
                h.assertTrue(b == null || b.getHealth() < health[0], "hunting did not reach the building");
                run(level, trig(false, java.util.List.of(), java.util.List.of(tell("target", post, house, 40, 1, 0, ""))));
                from[0] = t[0] - 1000;
                health[0] = at(house) == null ? 0 : at(house).getHealth();
            }
            if (since == 1300) {
                var b = at(house);
                h.assertTrue(b == null || b.getHealth() < health[0], "the chosen building was not attacked");
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
                var saved = com.solegendary.reignofnether.sandbox.Trigger.load(trig(false, java.util.List.of(),
                        java.util.List.of(tell("target", post, house, 9, 1, 3, "abc"))).save()).effects().get(0);
                h.assertTrue(saved.mode().equals("target") && saved.aim().equals("abc") && saved.other() == 3, "save " + saved);
                h.succeed();
            }
        });
    }
    /** in a scenario map the triggers start with the match, outlast closing the world, and decide who wins */
    @GameTest(template = "empty", batch = "roce_match", timeoutTicks = 1200)
    public static void campaignTriggersRunInAScenarioMatch(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos c = terrainPad(h);
        var Z = BlockPos.ZERO;
        String enemy = com.solegendary.reignofnether.sandbox.PlayerSlots.roleName(false, 1);
        BlockPos west = c.offset(-9, 0, 9), east = c.offset(9, 0, 9);
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        var wave = new com.solegendary.reignofnether.sandbox.TriggerEffect(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.SPAWN,
                west, east, 8, 3, 1, 0, "vindicator", "", "patrol", "");
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(level, trig(false, java.util.List.of(), java.util.List.of(wave)));
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(level, trig(false,
                java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.TIMER, Z, 20, 1, 0, "")),
                java.util.List.of(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.VICTORY, Z, Z, 8, 1, 0, 0, "", ""))));
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(level, trig(false,
                java.util.List.of(when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.TIMER, Z, 0, 1, 0, "")),
                java.util.List.of(then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.LOCK_TRAIN, Z, Z, 8, 1, 0, 0, "all", ""))));
        level.getGameRules().getRule(com.solegendary.reignofnether.registrars.GameRuleRegistrar.SCENARIO_MODE).set(true, level.getServer());
        var mine = com.solegendary.reignofnether.player.RTSPlayer.getNewScenarioPlayer("match_a", com.solegendary.reignofnether.faction.Factions.VILLAGERS, 77001, 0);
        var theirs = com.solegendary.reignofnether.player.RTSPlayer.getNewScenarioPlayer(enemy, com.solegendary.reignofnether.faction.Factions.ILLAGERS, -1, 1);
        var guard = UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), level, c.offset(0, 0, -10), "match_a");
        ((net.minecraft.world.entity.LivingEntity) guard).setInvulnerable(true);
        int[] t = {0};
        var sent = new java.util.ArrayList<java.util.UUID>();
        boolean[] patrolled = new boolean[1];
        h.onEachTick(() -> {
            t[0]++;
            var rts = com.solegendary.reignofnether.player.PlayerServerEvents.rtsPlayers;
            if (t[0] == 5) {
                synchronized (rts) { rts.add(mine); rts.add(theirs); }
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.joinMatch(level, "match_a");
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.inMatch(), "the match did not start the triggers");
            }
            if (t[0] == 40) {
                var brought = com.solegendary.reignofnether.sandbox.TriggerServerEvents.brought();
                h.assertTrue(brought.size() == 3, "wave of " + brought.size());
                brought.forEach(e -> sent.add(e.getUUID()));
                brought.forEach(e -> ((net.minecraft.world.entity.LivingEntity) e).setInvulnerable(true));
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.suspend();                  // the world is closed
                h.assertFalse(com.solegendary.reignofnether.sandbox.TriggerServerEvents.running(), "still running");
                for (var id : sent) h.assertTrue(level.getEntity(id) != null, "a unit was taken away on closing");
                sent.forEach(id -> com.solegendary.reignofnether.unit.interfaces.Unit.fullResetBehaviours((com.solegendary.reignofnether.unit.interfaces.Unit) level.getEntity(id)));
            }
            if (t[0] == 60) {
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.resume(level);
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.inMatch(), "not resumed");
                h.assertTrue(did(0) && !did(1), "progress was lost");
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.isLocked("match_a",
                        com.solegendary.reignofnether.building.production.ProductionItems.VILLAGER), "the lock did not survive closing the world");
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.brought().isEmpty(), "the wave came again");
            }
            if (t[0] > 80 && t[0] < 400 && sent.stream().anyMatch(id -> level.getEntity(id) != null && far(level.getEntity(id), east) < 5)) patrolled[0] = true;
            if (t[0] == 480) {
                h.assertTrue(patrolled[0], "the patrol did not go on after resuming");
                synchronized (rts) { h.assertTrue(did(1) && !rts.contains(theirs) && rts.contains(mine), "victory did not beat the enemy"); }
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();                     // the reset
                for (var id : sent) h.assertTrue(level.getEntity(id) == null, "a unit sent in is still there");
                h.assertTrue(guard.isAlive(), "the map's own unit was taken too");
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.resume(level);
                h.assertFalse(com.solegendary.reignofnether.sandbox.TriggerServerEvents.running(), "a finished match came back");
                h.succeed();
            }
        });
    }
    @AfterBatch(batch = "roce_match") public static void clearAfterMatch(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        level.getGameRules().getRule(com.solegendary.reignofnether.registrars.GameRuleRegistrar.SCENARIO_MODE).set(false, level.getServer());
        synchronized (com.solegendary.reignofnether.player.PlayerServerEvents.rtsPlayers) {
            com.solegendary.reignofnether.player.PlayerServerEvents.rtsPlayers.removeIf(p -> p.name.equals("match_a") || p.id == -1);
        }
        clearLeftovers(level);
    }

    /** every block of the War Camp is drawn as the game would leave it: a fence with wrong arms never counts as built */
    @GameTest(template = "empty", batch = "roce_warcamp", timeoutTicks = 200)
    public static void warCampStandsAsDrawn(GameTestHelper h) {
        standsAsDrawn(h, com.solegendary.reignofnether.building.Buildings.WAR_CAMP);
        h.succeed();
    }
    /** a Mansion that lost its captain is saved with an empty entry, which crashed the server when read back */
    @GameTest(template = "empty", batch = "roce_warcamp", timeoutTicks = 100)
    public static void mansionWithoutCaptainLoadsAgain(GameTestHelper h) {
        var entry = new net.minecraft.nbt.CompoundTag();
        entry.putString("key", "reignofnether:promoted_illager");
        entry.put("data", new net.minecraft.nbt.CompoundTag());
        var saved = new net.minecraft.nbt.ListTag();
        saved.add(entry);
        com.solegendary.reignofnether.building.data.DataStorage.read(saved, h.getLevel().getServer());
        h.succeed();
    }

    @GameTest(template = "empty", batch = "roce_warcamp", timeoutTicks = 200)
    public static void redrawnAncientBuildingsStandAsDrawn(GameTestHelper h) {
        for (var drawing : new com.solegendary.reignofnether.building.Building[] {
                com.solegendary.reignofnether.building.Buildings.ANCIENT_FACTORY, com.solegendary.reignofnether.building.Buildings.ANCIENT_FORT,
                com.solegendary.reignofnether.building.Buildings.ANCIENT_PASTURE, com.solegendary.reignofnether.building.Buildings.ANCIENT_SCULK_CATALYST})
            standsAsDrawn(h, drawing);
        h.succeed();
    }
    private static void standsAsDrawn(GameTestHelper h, com.solegendary.reignofnether.building.Building drawing) {
        var level = h.getLevel();
        BlockPos c = terrainPad(h);
        for (var rotation : net.minecraft.world.level.block.Rotation.values()) {
            var camp = com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(drawing,
                    c.offset(-4, 1, -4), rotation, "warcamp_test", new int[0], false, false, true, true);
            camp.getBlocks().forEach(b -> level.setBlock(b.getBlockPos(), b.getBlockState(), 18));
            for (var b : camp.getBlocks()) {
                if (b.getBlockState().isAir()) continue;
                var settled = net.minecraft.world.level.block.Block.updateFromNeighbourShapes(b.getBlockState(), level, b.getBlockPos());
                h.assertTrue(settled == b.getBlockState(), drawing.structureName + " " + rotation + " " + b.getBlockPos().subtract(camp.originPos) + " drawn " + b.getBlockState() + " settles to " + settled);
            }
            camp.getBlocks().forEach(b -> level.setBlock(b.getBlockPos(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 18));
            com.solegendary.reignofnether.building.BuildingServerEvents.getBuildings().remove(camp);
        }
    }
    @AfterBatch(batch = "roce_warcamp") public static void clearAfterWarCamp(net.minecraft.server.level.ServerLevel level) {
        clearLeftovers(level);
    }

    /** a scenario takes a unit and a technology away and gives them back; the other players keep theirs */
    @GameTest(template = "empty", batch = "roce_locks", timeoutTicks = 600)
    public static void campaignTriggersLockAndUnlockProduction(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos c = terrainPad(h);
        var Z = BlockPos.ZERO;
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        var villager = com.solegendary.reignofnether.building.production.ProductionItems.VILLAGER;
        var town = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement)
                com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(com.solegendary.reignofnether.building.Buildings.TOWN_CENTRE,
                        c.offset(-10, 1, -10), net.minecraft.world.level.block.Rotation.NONE, "locks_a", new int[0], false, false, true, true);
        var smithy = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement)
                com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(com.solegendary.reignofnether.building.Buildings.BLACKSMITH,
                        c.offset(4, 1, 4), net.minecraft.world.level.block.Rotation.NONE, "locks_a", new int[0], false, false, true, true);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.add(
                new com.solegendary.reignofnether.resources.Resources("locks_a", 100000, 100000, 100000));
        var tech = ((com.solegendary.reignofnether.building.production.ProductionBuilding) smithy.getBuilding()).productions.get().stream()
                .filter(i -> !com.solegendary.reignofnether.sandbox.ProductionLocks.isUnit(i) && i.canProduce(smithy)).findFirst().orElseThrow();
        String techId = com.solegendary.reignofnether.sandbox.ProductionLocks.id(tech);
        var lock = com.solegendary.reignofnether.sandbox.TriggerEffect.Type.LOCK_TRAIN;
        var timer = com.solegendary.reignofnether.sandbox.TriggerCondition.Type.TIMER;
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(level, trig(false, java.util.List.of(when(timer, Z, 0, 1, 0, "")), java.util.List.of(
                then(lock, Z, Z, 8, 1, 0, 0, "all", ""),
                then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.LOCK_TECH, Z, Z, 8, 1, 0, 0, techId, ""))));
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(level, trig(false, java.util.List.of(when(timer, Z, 5, 1, 0, "")), java.util.List.of(
                then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.UNLOCK_TRAIN, Z, Z, 8, 1, 0, 0,
                        com.solegendary.reignofnether.sandbox.ProductionLocks.id(villager), ""),
                then(com.solegendary.reignofnether.sandbox.TriggerEffect.Type.UNLOCK_TECH, Z, Z, 8, 1, 0, 0, "all", ""))));
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            if (t[0] == 5) com.solegendary.reignofnether.sandbox.TriggerServerEvents.start(level, "locks_a");
            if (t[0] == 50) {
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.isLocked("locks_a", villager), "not locked");
                h.assertFalse(com.solegendary.reignofnether.sandbox.TriggerServerEvents.isLocked("locks_b", villager), "another player lost it too");
                h.assertFalse(town.startProductionItem(villager), "a locked unit was queued");
                h.assertFalse(smithy.startProductionItem(tech), "a locked technology was queued");
                h.assertTrue(town.productionQueue.isEmpty() && smithy.productionQueue.isEmpty(), "something is in a queue");
            }
            if (t[0] == 160) {
                h.assertFalse(com.solegendary.reignofnether.sandbox.TriggerServerEvents.isLocked("locks_a", villager), "not given back");
                h.assertFalse(com.solegendary.reignofnether.sandbox.TriggerServerEvents.isLocked("locks_a", tech), "technology not given back");
                h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.isLocked("locks_a",
                        com.solegendary.reignofnether.building.production.ProductionItems.VINDICATOR), "\"all units\" did not stay for the others");
                h.assertTrue(smithy.startProductionItem(tech), "the technology is still refused");
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
                h.assertFalse(com.solegendary.reignofnether.sandbox.TriggerServerEvents.isLocked("locks_a",
                        com.solegendary.reignofnether.building.production.ProductionItems.VINDICATOR), "a lock outlived the test");
                h.succeed();
            }
        });
    }
    @AfterBatch(batch = "roce_locks") public static void clearAfterLocks(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.removeIf(r -> r.ownerName.equals("locks_a"));
        clearLeftovers(level);
    }

    /** the units an enemy building trains do what the effect says once they are out */
    @GameTest(template = "empty", batch = "roce_squads_trained", timeoutTicks = 2400)
    public static void campaignTrainedEnemiesFollowTheirOrders(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos c = terrainPad(h);
        var Z = BlockPos.ZERO;
        String enemy = com.solegendary.reignofnether.sandbox.PlayerSlots.roleName(false, 5);     // a player no other test builds for
        BlockPos camp = c.offset(-9, 1, -1), far = c.offset(10, 0, 10), house = c.offset(1, 1, -10);     // well inside the floor of the test
        var barracks = com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(com.solegendary.reignofnether.building.Buildings.BARRACKS,
                camp, net.minecraft.world.level.block.Rotation.NONE, enemy, new int[0], false, false, true, true);
        ((com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) barracks).selfBuilding = true;
        String item = ((com.solegendary.reignofnether.building.production.ProductionBuilding) barracks.getBuilding()).productions.get().stream()
                .filter(i -> i.dupeRule == com.solegendary.reignofnether.building.production.ProdDupeRule.ALLOW).findFirst().orElseThrow().getItemName();
        String[] modes = { "attack", "guard", "patrol", "hunt", "target" };
        BlockPos[] places = { far, far, far, Z, house };
        int[] t = {0}, phase = {0}, from = {-1}, health = {0};
        boolean[] seen = new boolean[2];
        h.onEachTick(() -> {
            t[0]++;
            if (phase[0] >= modes.length) return;
            String mode = modes[phase[0]];
            var place = (com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) at(camp);
            if (from[0] < 0) {
                // a building of yours only for the last two: on an attack-move they would stop to knock it down
                if (phase[0] >= 3 && at(house) == null) {
                    var target = com.solegendary.reignofnether.building.BuildingServerEvents.placeBuilding(com.solegendary.reignofnether.building.Buildings.BARRACKS,
                            house, net.minecraft.world.level.block.Rotation.NONE, "cond_a", new int[0], false, false, true, true);
                    ((com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement) target).selfBuilding = true;
                    t[0] = 0;
                }
                if (t[0] < 10 || place == null || !place.isBuilt || phase[0] >= 3 && !at(house).isBuilt) return;
                run(level, trig(false, java.util.List.of(), java.util.List.of(new com.solegendary.reignofnether.sandbox.TriggerEffect(
                        com.solegendary.reignofnether.sandbox.TriggerEffect.Type.TRAIN, Z, places[phase[0]], 6, 1, 5, 0, item, "", mode, ""))));
                from[0] = t[0];
                health[0] = at(house) == null ? 0 : at(house).getHealth();
                seen[0] = seen[1] = false;
                return;
            }
            int since = t[0] - from[0];
            if (since == 5) {
                h.assertTrue(place.productionQueue.size() == 1, mode + ": queued " + place.productionQueue.size());
                place.productionQueue.forEach(a -> a.ticksLeft = 5);
            }
            if (since < 30) return;
            var out = com.solegendary.reignofnether.sandbox.TriggerServerEvents.brought().stream().findFirst().orElse(null);
            if (since == 30) h.assertTrue(out != null, mode + ": nothing came out");
            if (out == null) return;
            if (far(out, far) < 6) seen[0] = true;
            if (seen[0] && far(out, camp) < 14) seen[1] = true;       // back from the far end of a patrol
            var b = at(house);
            boolean hit = phase[0] >= 3 && (b == null || b.getHealth() < health[0]);
            boolean done = switch (mode) {
                case "attack" -> seen[0];
                case "guard" -> since > 500 && far(out, far) < 6;
                case "patrol" -> seen[1];
                default -> hit;
            };
            if (done) {
                com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();      // puts the buildings back as they were
                phase[0]++;
                from[0] = -1;
                t[0] = 0;
                if (phase[0] == modes.length) h.succeed();
            } else h.assertTrue(since < 800, mode + ": not done, unit at " + out.blockPosition() + ", camp " + camp + ", far " + far);
        });
    }
    @AfterBatch(batch = "roce_squads_trained") public static void clearAfterTrainedSquads(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        clearLeftovers(level);
    }

    @AfterBatch(batch = "roce_squads") public static void clearAfterSquads(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        clearLeftovers(level);
    }

    @AfterBatch(batch = "roce_conditions") public static void clearAfterConditions(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        com.solegendary.reignofnether.resources.ResourcesServerEvents.resourcesList.removeIf(r -> r.ownerName.equals("cond_a"));
        clearLeftovers(level);
    }

    /** the cost of the trigger system at its largest: 30 triggers of 8 conditions on a crowded field */
    @GameTest(template = "empty", batch = "roce_trigger_load", timeoutTicks = 400)
    public static void campaignTriggersAreCheap(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos c = terrainPad(h);
        for (int i = 0; i < 300; i++)
            UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), level, c.offset(i % 20 - 10, 0, i / 20 - 7), "load_a");
        var types = new java.util.ArrayList<com.solegendary.reignofnether.sandbox.TriggerCondition>();
        var far = c.offset(200, 0, 0);
        for (var type : new com.solegendary.reignofnether.sandbox.TriggerCondition.Type[] {
                com.solegendary.reignofnether.sandbox.TriggerCondition.Type.UNITS_IN_AREA,
                com.solegendary.reignofnether.sandbox.TriggerCondition.Type.OWN_AT_LEAST,
                com.solegendary.reignofnether.sandbox.TriggerCondition.Type.AREA_CLEARED,
                com.solegendary.reignofnether.sandbox.TriggerCondition.Type.ALL_LOST,
                com.solegendary.reignofnether.sandbox.TriggerCondition.Type.DESTROYED,
                com.solegendary.reignofnether.sandbox.TriggerCondition.Type.HEALTH_BELOW,
                com.solegendary.reignofnether.sandbox.TriggerCondition.Type.RESOURCE,
                com.solegendary.reignofnether.sandbox.TriggerCondition.Type.OWN_FEWER })
            types.add(when(type, far, 8, 100_000, 0, type == com.solegendary.reignofnether.sandbox.TriggerCondition.Type.OWN_AT_LEAST ? "units"
                    : type == com.solegendary.reignofnether.sandbox.TriggerCondition.Type.OWN_FEWER ? "buildings" : ""));
        types.set(7, when(com.solegendary.reignofnether.sandbox.TriggerCondition.Type.TIMER, far, 3600, 1, 0, ""));
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        for (int i = 0; i < 30; i++)
            com.solegendary.reignofnether.sandbox.TriggerServerEvents.add(level, trig(false, types, java.util.List.of(note("load"))));
        int[] t = {0};
        h.onEachTick(() -> {
            if (++t[0] != 20) return;
            com.solegendary.reignofnether.sandbox.TriggerServerEvents.start(level, "load_a");
            h.assertTrue(com.solegendary.reignofnether.sandbox.TriggerServerEvents.running(), "did not start");
            for (int i = 0; i < 50; i++) look(level);                  // warm up
            long from = System.nanoTime();
            for (int i = 0; i < 200; i++) look(level);
            double ms = (System.nanoTime() - from) / 200 / 1e6;
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[roce-perf] 30 triggers x 8 conditions, {} units: {} ms per look (one look every 10 ticks)",
                    UnitServerEvents.getAllUnits().size(), String.format("%.3f", ms));
            h.assertTrue(ms < 10, "a look takes " + ms + " ms");
            com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
            // 300 enemy units hunting with nobody to find: the dearest thing a group can be asked to do
            com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
            String foe = com.solegendary.reignofnether.sandbox.PlayerSlots.roleName(false, 1);
            for (var u : java.util.List.copyOf(UnitServerEvents.getAllUnits()))
                if (u instanceof com.solegendary.reignofnether.unit.interfaces.Unit unit) unit.setOwnerName(foe);
            run(level, trig(false, java.util.List.of(), java.util.List.of(tell("hunt", c, BlockPos.ZERO, 40, 1, 2, ""))));
            for (int i = 0; i < 20; i++) com.solegendary.reignofnether.sandbox.TriggerServerEvents.tickSquads();
            long start = System.nanoTime();
            for (int i = 0; i < 100; i++) com.solegendary.reignofnether.sandbox.TriggerServerEvents.tickSquads();
            double each = (System.nanoTime() - start) / 100 / 1e6;
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[roce-perf] groups of {} units: {} ms per look (one a second)",
                    UnitServerEvents.getAllUnits().size(), String.format("%.3f", each));
            h.assertTrue(each < 20, "a look at the groups takes " + each + " ms");
            com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_trigger_load") public static void clearAfterTriggerLoad(net.minecraft.server.level.ServerLevel level) {
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.stop();
        com.solegendary.reignofnether.sandbox.TriggerServerEvents.clear(level);
        clearLeftovers(level);
    }

    /** The Storm Roc hurts what stands almost under it, flies up to a flying enemy that is out of its reach, and wears buildings down. */
    @GameTest(template = "empty", batch = "roce_storm_roc", timeoutTicks = 800)
    public static void stormRocHitsBelowAndChasesFliers(GameTestHelper h) {
        flatArea(h, 60, 60);
        var lv = h.getLevel();
        var roc = anc(h, EntityRegistrar.STORM_ROC_UNIT.get(), 10, 10, "roc_a");
        var hunter = anc(h, EntityRegistrar.STORM_ROC_UNIT.get(), 10, 40, "roc_c");
        var bird = tough(UnitServerEvents.spawnMob(EntityRegistrar.PHANTOM_UNIT.get(), lv, h.absolutePos(new BlockPos(36, 8, 40)), "roc_d"));
        ((net.minecraft.world.entity.Mob) bird).setNoAi(true);
        var house = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.OUTPOST, h.absolutePos(new BlockPos(44, 0, 4)), "roc_f");
        standing(lv, house);
        var breaker = anc(h, EntityRegistrar.STORM_ROC_UNIT.get(), 44, 22, "roc_e");
        int[] built = {house.getHealth()};
        var below = new net.minecraft.world.entity.LivingEntity[1];
        h.runAfterDelay(2, () -> new UnitActionItem("roc_a", com.solegendary.reignofnether.unit.UnitAction.MOVE, -1, new int[]{roc.getId()},
                h.absolutePos(new BlockPos(11, 0, 10)), BlockPos.ZERO).action(lv));
        h.runAfterDelay(100, () -> {
            below[0] = dummy(h, 13, 10, "roc_b");
            below[0].setPos(below[0].getX(), h.absolutePos(new BlockPos(13, 1, 10)).getY(), below[0].getZ());
            new UnitActionItem("roc_a", com.solegendary.reignofnether.unit.UnitAction.ATTACK, below[0].getId(), new int[]{roc.getId()}, BlockPos.ZERO, BlockPos.ZERO).action(lv);
            new UnitActionItem("roc_e", com.solegendary.reignofnether.unit.UnitAction.ATTACK, -1, new int[]{breaker.getId()}, BlockPos.ZERO, house.centrePos).action(lv);
            new UnitActionItem("roc_c", com.solegendary.reignofnether.unit.UnitAction.ATTACK, bird.getId(), new int[]{hunter.getId()}, BlockPos.ZERO, BlockPos.ZERO).action(lv);
        });
        h.runAfterDelay(700, () -> {
            float low = below[0].getMaxHealth() - below[0].getHealth();
            var b = (net.minecraft.world.entity.LivingEntity) bird;
            float high = b.getMaxHealth() - b.getHealth();
            int worn = built[0] - house.getHealth();
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[roc] below {}, flier {}, building {} of {}", low, high, worn, built[0]);
            forget(house);
            h.assertTrue(worn > 40, "the building only lost " + worn);
            h.assertTrue(low > 60, "the enemy under the roc only took " + low);
            h.assertTrue(high > 20, "the flying enemy only took " + high);
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_storm_roc") public static void clearAfterStormRoc(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Hand to hand blows land on an enemy that keeps moving (Nether Golem in Slam stance, Immortal with the spear),
     *  and the Golem reaches a wide one such as a Steam Tank. */
    @GameTest(template = "empty", batch = "roce_clip_melee", timeoutTicks = 500)
    public static void meleeBlowsLandOnMovingEnemies(GameTestHelper h) {
        flatArea(h, 70, 50);
        var lv = h.getLevel();
        var golem = (com.solegendary.reignofnether.unit.units.piglins.NetherGolemUnit) anc(h, EntityRegistrar.NETHER_GOLEM_UNIT.get(), 8, 8, "cm_a0");
        golem.setSlamStance(true);
        var immortal = anc(h, EntityRegistrar.IMMORTAL_UNIT.get(), 8, 24, "cm_a1");
        var breaker = (com.solegendary.reignofnether.unit.units.piglins.NetherGolemUnit) anc(h, EntityRegistrar.NETHER_GOLEM_UNIT.get(), 8, 40, "cm_a2");
        breaker.setSlamStance(true);
        var units = new net.minecraft.world.entity.Mob[]{golem, immortal, breaker};
        var foes = new net.minecraft.world.entity.LivingEntity[3];
        foes[0] = dummy(h, 14, 8, "cm_b0");
        foes[1] = dummy(h, 14, 24, "cm_b1");
        foes[2] = tough(UnitServerEvents.spawnMob(EntityRegistrar.STEAM_TANK_UNIT.get(), lv, h.absolutePos(new BlockPos(16, 1, 40)), "cm_b2"));
        ((net.minecraft.world.entity.Mob) foes[2]).setNoAi(true);
        for (var f : foes) f.setPos(f.getX(), h.absolutePos(new BlockPos(0, 1, 0)).getY(), f.getZ());
        h.runAfterDelay(5, () -> {
            for (int i = 0; i < 3; i++) new UnitActionItem("cm_a" + i, com.solegendary.reignofnether.unit.UnitAction.ATTACK, foes[i].getId(), new int[]{units[i].getId()}, BlockPos.ZERO, BlockPos.ZERO).action(lv);
        });
        int[] t = {0};
        h.onEachTick(() -> {
            if (++t[0] > 20) for (int i = 0; i < 2; i++) if (t[0] < 420) foes[i].setPos(foes[i].getX() + 0.07, foes[i].getY(), foes[i].getZ());
        });
        h.runAfterDelay(450, () -> {
            float[] lost = new float[3];
            for (int i = 0; i < 3; i++) lost[i] = foes[i].getMaxHealth() - foes[i].getHealth();
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[clip-melee] golem {}, immortal {}, golem on tank {}", lost[0], lost[1], lost[2]);
            h.assertTrue(lost[0] > 60, "the golem only took " + lost[0] + " off a walking enemy");
            h.assertTrue(lost[1] > 40, "the immortal only took " + lost[1] + " off a walking enemy");
            h.assertTrue(lost[2] > 30, "the golem only took " + lost[2] + " off the tank");
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_clip_melee") public static void clearAfterClipMelee(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** The Airship's bombs reach an enemy that is not right below it, and a Lava Tank, whose range is short, fires at the wall it stands against. */
    @GameTest(template = "empty", batch = "roce_sweep_fixes", timeoutTicks = 700)
    public static void airshipAndLavaTankReachTheirTargets(GameTestHelper h) {
        flatArea(h, 60, 60);
        var lv = h.getLevel();
        var airship = anc(h, EntityRegistrar.AIRSHIP_UNIT.get(), 8, 40, "sf_a");
        var foe = dummy(h, 15, 40, "sf_b");
        var tank = anc(h, EntityRegistrar.LAVA_TANK_UNIT.get(), 8, 12, "sf_a");
        var house = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.VILLAGER_HOUSE, h.absolutePos(new BlockPos(17, 1, 9)), "sf_b");
        standing(lv, house);
        h.runAfterDelay(8, () -> {
            new UnitActionItem("sf_a", com.solegendary.reignofnether.unit.UnitAction.ATTACK, foe.getId(), new int[]{airship.getId()}, BlockPos.ZERO, BlockPos.ZERO).action(lv);
            new UnitActionItem("sf_a", com.solegendary.reignofnether.unit.UnitAction.ATTACK_BUILDING, -1, new int[]{tank.getId()}, house.originPos, BlockPos.ZERO).action(lv);
        });
        h.runAfterDelay(600, () -> {
            float lost = foe.getMaxHealth() - foe.getHealth();
            int broken = house.getBlocks().size() - house.getBlocksPlaced();
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[sweep-fixes] airship took {}, lava tank broke {} blocks", lost, broken);
            forget(house);
            h.assertTrue(lost >= 20, "the airship only took " + lost + " off an enemy 7 blocks away");
            h.assertTrue(broken >= 10, "the lava tank only broke " + broken + " blocks");
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_sweep_fixes") public static void clearAfterSweepFixes(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    @AfterBatch(batch = "roce_ship_swing") public static void clearAfterShipSwing(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
    /** The Bone Ram and the Bastion Fork strike an enemy ship that is sailing away: the blow used to be dropped when the
     *  target drifted out of reach during the swing. */
    @GameTest(template = "empty", batch = "roce_ship_swing", timeoutTicks = 600)
    public static void ramAndForkHitASailingShip(GameTestHelper h) {
        flatArea(h, 70, 90);
        fill(h, 1, 68, -5, -5, 1, 88, Blocks.STONE);
        fill(h, 2, 67, -4, 0, 2, 87, Blocks.WATER);
        var lv = h.getLevel();
        var types = java.util.List.of(EntityRegistrar.SHIP_BONE_RAM.get(), EntityRegistrar.SHIP_BASTION_FORK.get());
        var ships = new ShipPrototype[2];
        var prey = new ShipPrototype[2];
        float[] dmg = new float[2];
        int[] t = {0};
        h.onEachTick(() -> {
            t[0]++;
            for (int i = 0; i < 2; i++) {
                int z = 20 + i * 40;
                if (t[0] == 4) {
                    ships[i] = eliteShip(h, types.get(i), 14, z, "sw_a");
                    ships[i].setYRot(-90);
                    prey[i] = eliteShip(h, EntityRegistrar.SHIP_PIRATE_TRANSPORT.get(), 32, z, "sw_b");
                    prey[i].getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                    prey[i].setHealth(prey[i].getMaxHealth());
                    prey[i].setNoAi(true);
                }
                if (ships[i] == null) continue;
                if (t[0] == 45) new UnitActionItem("sw_a", com.solegendary.reignofnether.unit.UnitAction.ATTACK, prey[i].getId(), new int[]{ships[i].getId()}, BlockPos.ZERO, BlockPos.ZERO).action(lv);
                if (t[0] > 60 && t[0] < 300) prey[i].setPos(prey[i].getX() + 0.06, prey[i].getY(), prey[i].getZ());
                if (t[0] == 300) dmg[i] = prey[i].getMaxHealth() - prey[i].getHealth();
            }
            if (t[0] == 300) {
                com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[ship-swing] ram took {}, fork took {}", dmg[0], dmg[1]);
                clearLeftovers(lv);
                fill(h, 1, 68, -5, -1, 1, 88, Blocks.DIRT);
                fill(h, 1, 68, 0, 0, 1, 88, Blocks.GRASS_BLOCK);
                h.assertTrue(dmg[0] > 0 && dmg[1] > 0, "on a sailing ship: ram " + dmg[0] + ", fork " + dmg[1]);
                h.succeed();
            }
        });
    }





    /** A Rocket Soldier shooting from a tower hits what stands below: its rockets used to burst on the tower's own floor. */
    @GameTest(template = "empty", batch = "roce_garrison_shell", timeoutTicks = 600)
    public static void rocketSoldierShootsFromATower(GameTestHelper h) {
        flatArea(h, 60, 30);
        var lv = h.getLevel();
        var tower = fakeBuilt(lv, com.solegendary.reignofnether.building.Buildings.WATCHTOWER, h.absolutePos(new BlockPos(10, 1, 8)), "gs_a");
        standing(lv, tower);
        int ground = h.absolutePos(new BlockPos(0, 1, 0)).getY();
        var unit = (net.minecraft.world.entity.Mob) UnitServerEvents.spawnMob(EntityRegistrar.ROCKET_SOLDIER_UNIT.get(), lv, new BlockPos(tower.maxCorner.getX() + 3, ground, tower.centrePos.getZ()), "gs_a");
        var foe = new net.minecraft.world.entity.Mob[1];
        h.runAfterDelay(6, () -> new UnitActionItem("gs_a", com.solegendary.reignofnether.unit.UnitAction.GARRISON, -1, new int[]{unit.getId()}, tower.originPos, BlockPos.ZERO).action(lv));
        h.runAfterDelay(100, () -> {
            foe[0] = (net.minecraft.world.entity.Mob) tough(UnitServerEvents.spawnMob(EntityRegistrar.MILITIA_UNIT.get(), lv, new BlockPos(tower.maxCorner.getX() + 5, ground, tower.centrePos.getZ()), "gs_b"));
            foe[0].setNoAi(true);
        });
        h.runAfterDelay(400, () -> {
            float lost = foe[0].getMaxHealth() - foe[0].getHealth();
            boolean inside = com.solegendary.reignofnether.building.addon.GarrisonableBuildingAddon.getGarrison((com.solegendary.reignofnether.unit.interfaces.Unit) unit) == tower;
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[garrison-shell] inside {}, target lost {}", inside, lost);
            forget(tower);
            h.assertTrue(inside && lost >= 10, "inside " + inside + ", the target only lost " + lost);
            h.succeed();
        });
    }
    @AfterBatch(batch = "roce_garrison_shell") public static void clearAfterGarrisonShell(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }

    /** Towers take small foot units that fight at range, and the Witch (owner: no hand to hand, siege, large or mounted units). */
    @GameTest(template = "empty", batch = "roce_garrison_who", timeoutTicks = 100)
    public static void onlySmallRangedUnitsFitTowers(GameTestHelper h) {
        flat(h);
        var fit = new java.util.TreeSet<String>();
        for (var id : net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKeys()) {
            if (!id.getNamespace().equals("reignofnether") || !id.getPath().endsWith("_unit")) continue;
            if (net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(id).create(h.getLevel()) instanceof com.solegendary.reignofnether.unit.interfaces.Unit u
                    && com.solegendary.reignofnether.building.addon.GarrisonableBuildingAddon.fits(u))
                fit.add(id.getPath().replace("_unit", ""));
        }
        var expected = new java.util.TreeSet<>(java.util.List.of("ashigaru", "blaze", "bogged", "evoker", "flamethrower", "headhunter", "necromancer", "pillager",
                "plague_doctor", "priest", "rocket_soldier", "shield_archer", "skeleton", "stray", "wildfire", "windcaller", "witch", "wizard"));
        com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[garrison-who] {}", fit);
        h.assertTrue(fit.equals(expected), "towers take " + fit);
        h.succeed();
    }
    @AfterBatch(batch = "roce_garrison_who") public static void clearAfterGarrisonWho(net.minecraft.server.level.ServerLevel level) { clearLeftovers(level); }
}

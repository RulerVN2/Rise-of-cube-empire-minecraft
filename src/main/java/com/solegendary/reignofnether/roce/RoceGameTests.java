package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.units.villagers.KnightUnit;
import com.solegendary.reignofnether.unit.units.villagers.MilitiaUnit;
import net.minecraft.core.BlockPos;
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

    private static void flat(GameTestHelper h) {
        var lv = h.getLevel();
        for (int x = 0; x < 24; x++) for (int z = 0; z < 24; z++) {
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
        h.onEachTick(() -> maxY[0] = Math.max(maxY[0], ph.getY()));
        h.succeedWhen(() -> {
            h.assertTrue(ph.isAlive(), "Phantom died");
            h.assertTrue(ph.getX() > h.absolutePos(new BlockPos(17, 0, 12)).getX(),
                    "Phantom still at " + ph.blockPosition() + " (goal " + goal + ", max y " + maxY[0] + ", wall top y " + (h.absolutePos(new BlockPos(0, 8, 0)).getY() + 1) + ")");
            h.assertTrue(maxY[0] > h.absolutePos(new BlockPos(0, 8, 0)).getY() + 0.5, "Phantom never rose over the wall (max y " + maxY[0] + ")");
        });
    }

    /** Horde Phantom shoots a Militia of another owner from range and hurts it without being hit by it (the Militia cannot reach it). */
    @GameTest(template = "empty", batch = "roce", timeoutTicks = 900)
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
}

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
}

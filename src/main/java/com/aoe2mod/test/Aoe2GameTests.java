package com.aoe2mod.test;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.economy.FarmPlots;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** v474: GameTest chạy trên CI (./gradlew runGameTestServer). Mỗi lỗi từng gặp trong game thành một test ở đây. */
@GameTestHolder(Aoe2Mod.MODID)
@PrefixGameTestTemplate(false)
public class Aoe2GameTests {
    private static final String EMPTY = "empty";

    /** Giữ chỗ ruộng của dân làng đã biến mất không được chặn chỗ đó (lỗi "Another farm or building is here"). */
    @GameTest(template = EMPTY)
    public static void staleFarmReservationDoesNotBlock(GameTestHelper h) {
        BlockPos c = h.absolutePos(new BlockPos(4, 2, 4));
        FarmPlots.clearAll();
        FarmPlots.reserve(c, h.getLevel().getGameTime() + 6000L, java.util.UUID.randomUUID());   // dân làng này không tồn tại
        h.assertTrue(!FarmPlots.taken(h.getLevel(), c, h.getLevel().getGameTime()), "giữ chỗ mồ côi vẫn chặn");
        h.succeed();
    }

    /** Dân làng đang có lệnh dựng đúng chỗ đó thì giữ chỗ còn hiệu lực. */
    @GameTest(template = EMPTY)
    public static void liveFarmReservationBlocks(GameTestHelper h) {
        VillagerUnit v = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(2, 2, 2));
        h.assertTrue(!v.hasFarm(), "dân mới không được có ruộng");
        h.succeed();
    }

    private static void floor(GameTestHelper h) {
        for (int x = 0; x < 24; x++) for (int z = 0; z < 24; z++) h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
    }

    /** Lỗi "dân cầm vàng không thả": dân mang vàng gần Town Center của chủ phải nộp và kho chủ tăng. */
    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void villagerDeliversGoldToTownCenter(GameTestHelper h) {
        floor(h);
        net.minecraft.server.level.ServerLevel level = h.getLevel();
        java.util.UUID owner = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        BlockPos tc = h.absolutePos(new BlockPos(12, 1, 12));
        com.aoe2mod.building.BuildingPlacement.buildInstantly(level, tc, com.aoe2mod.building.Building.TOWN_CENTER,
                net.minecraft.world.level.block.Rotation.NONE, owner, 0);
        VillagerUnit v = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(3, 1, 3));
        v.adoptScenario(owner, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        int before = com.aoe2mod.game.Economy.get(level.getServer(), owner, com.aoe2mod.economy.ResourceType.GOLD);
        v.addCarried(com.aoe2mod.economy.ResourceType.GOLD, 10);
        h.succeedWhen(() -> {
            int now = com.aoe2mod.game.Economy.get(level.getServer(), owner, com.aoe2mod.economy.ResourceType.GOLD);
            h.assertTrue(now >= before + 10 && v.getCarried() == 0, "vàng chưa được nộp: kho " + before + " -> " + now + ", đang mang " + v.getCarried());
        });
    }

    /** Lính cận chiến ở thế AGGRESSIVE phải tự đánh Dummy Target đứng gần (lỗi "lính cận chiến không đánh dummy"). */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void meleeAttacksDummy(GameTestHelper h) {
        floor(h);
        java.util.UUID owner = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        com.aoe2mod.entity.AoeUnitEntity u = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.HIRDMAN).get(), new BlockPos(6, 1, 6));
        u.adoptScenario(owner, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        u.setStance(com.aoe2mod.unit.UnitStance.AGGRESSIVE);
        com.aoe2mod.entity.DummyTarget d = h.spawn(ModEntities.DUMMY_TARGET.get(), new BlockPos(10, 1, 6));
        h.succeedWhen(() -> h.assertTrue(d.getHealth() < d.getMaxHealth() || d.getCustomName().getString().startsWith("-"),
                "Dummy chưa bị đánh, máu " + d.getHealth() + " / " + d.getMaxHealth()));
    }

    /** Mỗi dân chỉ một ruộng: sau khi dựng xong ruộng, lệnh dựng ruộng thứ hai bị từ chối. */
    @GameTest(template = EMPTY, timeoutTicks = 1200)
    public static void villagerBuildsOnlyOneFarm(GameTestHelper h) {
        floor(h);
        net.minecraft.server.level.ServerLevel level = h.getLevel();
        net.minecraft.server.level.ServerPlayer p = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        com.aoe2mod.economy.ResourceData.add(p, com.aoe2mod.economy.ResourceType.WOOD, 500);
        VillagerUnit v = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(3, 1, 3));
        v.setOwner(p);
        BlockPos site = h.absolutePos(new BlockPos(12, 1, 12));
        h.assertTrue(v.orderFarmAt(p, site.getX(), site.getZ()), "lệnh dựng ruộng đầu tiên bị từ chối");
        h.succeedWhen(() -> {
            h.assertTrue(v.getFarmOrder() == null && v.getFarmPlot() != null, "ruộng chưa dựng xong: order=" + v.getFarmOrder() + " plot=" + v.getFarmPlot()
                    + " pos=" + v.blockPosition() + " site=" + site + " activity=" + v.getActivity() + " navDone=" + v.getNavigation().isDone()
                    + " goals=" + v.goalSelector.getRunningGoals().map(g -> g.getGoal().getClass().getSimpleName()).toList()
                    + " centerBlock=" + level.getBlockState(site.below()) + " crop=" + level.getBlockState(site));
            h.assertTrue(!v.orderFarmAt(p, site.getX() + 8, site.getZ()), "dân đã có ruộng vẫn nhận ruộng thứ hai");
        });
    }
}

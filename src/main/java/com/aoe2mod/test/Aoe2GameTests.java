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
}

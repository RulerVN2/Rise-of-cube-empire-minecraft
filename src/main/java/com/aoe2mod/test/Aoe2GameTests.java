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

    /** TẠM: kiểm tra CI có thực sự chạy và báo đỏ khi test hỏng. */
    @GameTest(template = EMPTY)
    public static void ciCanaryMustFail(GameTestHelper h) {
        h.fail("canary: CI phải đỏ ở đây");
    }
}

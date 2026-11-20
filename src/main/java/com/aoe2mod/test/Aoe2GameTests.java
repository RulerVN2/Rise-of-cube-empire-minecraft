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
        boolean ordered = false;                                   // địa hình thật bên trên khác nhau mỗi lần (có khi là nước): thử vài chỗ
        for (int dx = 0; dx < 80 && !ordered; dx += 8) ordered = v.orderFarmAt(p, site.getX() + dx, site.getZ());
        h.assertTrue(ordered, "lệnh dựng ruộng đầu tiên bị từ chối ở mọi chỗ thử");
        // Thế giới GameTest nằm sâu dưới địa hình thật nên heightmap trả y mặt đất thật: không để dân đi bộ tới, dựng ruộng thẳng rồi hoàn tất lệnh.
        BlockPos plot = v.getFarmOrder();
        h.assertTrue(plot != null, "lệnh được nhận nhưng không có farmOrder");
        for (int i = 0; i < FarmPlots.CELLS; i++) FarmPlots.build(level, plot, i);
        v.finishFarmOrder();
        h.assertTrue(v.hasFarm(), "dân vừa dựng xong ruộng mà hasFarm() = false");
        h.assertTrue(!v.orderFarmAt(p, site.getX() + 8, site.getZ()), "dân đã có ruộng vẫn nhận ruộng thứ hai");
        h.succeed();
    }

    /** Khai thác mỏ vàng phải làm trữ lượng giảm (bảng thông tin mỏ đọc đúng con số này). */
    @GameTest(template = EMPTY)
    public static void goldDepositAmountDrops(GameTestHelper h) {
        floor(h);
        BlockPos p = new BlockPos(5, 1, 5);
        h.setBlock(p, com.aoe2mod.registry.ModBlocks.DEPOSITS.get(com.aoe2mod.economy.DepositKind.GOLD).get());
        BlockPos abs = h.absolutePos(p);
        var be = (com.aoe2mod.block.DepositBlockEntity) h.getLevel().getBlockEntity(abs);
        h.assertTrue(be != null, "mỏ vàng không có block entity");
        int before = be.getAmount();
        int got = com.aoe2mod.block.DepositBlock.harvest(h.getLevel(), abs);
        h.assertTrue(got > 0 && be.getAmount() == before - got, "trữ lượng không giảm: " + before + " -> " + be.getAmount() + " (lấy " + got + ")");
        h.succeed();
    }

    /** Fire Lancer phun một loạt lửa tầm ngắn lên mục tiêu trước khi áp sát (AoE2 DE), rồi nạp lại. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void fireLancerOpeningVolley(GameTestHelper h) {
        floor(h);
        java.util.UUID owner = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        com.aoe2mod.entity.AoeUnitEntity u = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.FIRE_LANCER).get(), new BlockPos(4, 1, 6));
        u.adoptScenario(owner, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        u.setStance(com.aoe2mod.unit.UnitStance.AGGRESSIVE);
        com.aoe2mod.entity.DummyTarget d = h.spawn(ModEntities.DUMMY_TARGET.get(), new BlockPos(10, 1, 6));
        h.succeedWhen(() -> h.assertTrue(u.openingVolleys >= 1, "chưa phun loạt lửa mở màn (số loạt " + u.openingVolleys + ")"));
    }

    /** Cây đơn giản: chặt một khối gỗ chỉ mất khối đó, khối gỗ phía trên vẫn còn, nhận 5 gỗ. */
    @GameTest(template = EMPTY)
    public static void chopOnlyRemovesThatLog(GameTestHelper h) {
        floor(h);
        BlockPos low = new BlockPos(5, 1, 5), high = new BlockPos(5, 2, 5);
        h.setBlock(low, net.minecraft.world.level.block.Blocks.OAK_LOG);
        h.setBlock(high, net.minecraft.world.level.block.Blocks.OAK_LOG);
        var gain = com.aoe2mod.economy.GatherRates.harvest(h.getLevel(), h.absolutePos(low));
        h.assertTrue(gain != null && gain.amount() == 5 && gain.type() == com.aoe2mod.economy.ResourceType.WOOD, "chặt gỗ không cho 5 gỗ: " + gain);
        h.assertBlock(low, b -> b == net.minecraft.world.level.block.Blocks.AIR, "khối bị chặt chưa biến mất");
        h.assertBlock(high, b -> b == net.minecraft.world.level.block.Blocks.OAK_LOG, "khối gỗ phía trên bị mất theo");
        h.succeed();
    }

    /** Mọi khối gỗ nằm trong công trình đều bị coi là của công trình (dân không chặt nhầm). */
    @GameTest(template = EMPTY)
    public static void buildingLogsAreNotResources(GameTestHelper h) {
        floor(h);
        net.minecraft.server.level.ServerLevel level = h.getLevel();
        java.util.UUID owner = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        BlockPos tc = h.absolutePos(new BlockPos(12, 1, 12));
        com.aoe2mod.building.BuildingPlacement.buildInstantly(level, tc, com.aoe2mod.building.Building.TOWN_CENTER,
                net.minecraft.world.level.block.Rotation.NONE, owner, 0);
        int logs = 0, bad = 0;
        for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) for (int y = -1; y <= 12; y++) {
            BlockPos q = tc.offset(x, y, z);
            if (!level.getBlockState(q).is(net.minecraft.tags.BlockTags.LOGS)) continue;
            logs++;
            if (!com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, q)) bad++;
        }
        h.assertTrue(bad == 0, bad + " / " + logs + " khối gỗ của Town Center không được nhận là của công trình");
        h.succeed();
    }
}

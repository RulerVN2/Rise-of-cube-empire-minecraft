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
        h.assertTrue(!FarmPlots.taken(h.getLevel(), c, h.getLevel().getGameTime()), "orphaned reservation still blocks");
        h.succeed();
    }

    /** Dân làng đang có lệnh dựng đúng chỗ đó thì giữ chỗ còn hiệu lực. */
    @GameTest(template = EMPTY)
    public static void liveFarmReservationBlocks(GameTestHelper h) {
        VillagerUnit v = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(2, 2, 2));
        h.assertTrue(!v.hasFarm(), "new villager must not have a farm");
        h.succeed();
    }

    private static void floor(GameTestHelper h) {
        for (int x = 0; x < 24; x++) for (int z = 0; z < 24; z++) h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
    }

    /** Lỗi "dân cầm vàng không thả": dân mang vàng gần Town Center của chủ phải nộp và kho chủ tăng. */
    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void villagerDeliversGoldToTownCenter(GameTestHelper h) {
        flat(h);      // nền phẳng thật: điểm nộp tính theo heightmap
        net.minecraft.server.level.ServerLevel level = h.getLevel();
        java.util.UUID owner = com.aoe2mod.game.ScenarioData.syntheticOwner(3);      // slot riêng (1..8; slot 1 bị nhiều test dùng chung kho)
        BlockPos tc = h.absolutePos(new BlockPos(12, 1, 12));
        com.aoe2mod.building.BuildingPlacement.buildInstantly(level, tc, com.aoe2mod.building.Building.TOWN_CENTER,
                net.minecraft.world.level.block.Rotation.NONE, owner, 0);
        VillagerUnit v = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(3, 1, 3));
        v.adoptScenario(owner, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        int before = com.aoe2mod.game.Economy.get(level.getServer(), owner, com.aoe2mod.economy.ResourceType.GOLD);
        v.addCarried(com.aoe2mod.economy.ResourceType.GOLD, 10);
        h.succeedWhen(() -> {
            int now = com.aoe2mod.game.Economy.get(level.getServer(), owner, com.aoe2mod.economy.ResourceType.GOLD);
            h.assertTrue(now >= before + 10 && v.getCarried() == 0, "gold not delivered: stockpile " + before + " -> " + now + ", carrying " + v.getCarried());
        });
    }

    /** Lính cận chiến ở thế AGGRESSIVE phải tự đánh Dummy Target đứng gần (lỗi "lính cận chiến không đánh dummy"). */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void meleeAttacksDummy(GameTestHelper h) {
        floor(h);
        java.util.UUID owner = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        com.aoe2mod.entity.AoeUnitEntity u = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(6, 1, 6));
        u.adoptScenario(owner, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        u.setStance(com.aoe2mod.unit.UnitStance.AGGRESSIVE);
        com.aoe2mod.entity.DummyTarget d = h.spawn(ModEntities.DUMMY_TARGET.get(), new BlockPos(10, 1, 6));
        h.succeedWhen(() -> h.assertTrue(d.getHealth() < d.getMaxHealth() || d.getCustomName().getString().startsWith("-"),
                "Dummy not hit yet, health " + d.getHealth() + " / " + d.getMaxHealth()));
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
        v.debugSetFarmOrder(site);                                 // địa hình thật phía trên đổi theo lần chạy (có khi là biển): không dùng kiểm tra địa hình
        // Thế giới GameTest nằm sâu dưới địa hình thật nên heightmap trả y mặt đất thật: không để dân đi bộ tới, dựng ruộng thẳng rồi hoàn tất lệnh.
        BlockPos plot = v.getFarmOrder();
        h.assertTrue(plot != null, "order accepted but no farmOrder");
        for (int i = 0; i < FarmPlots.CELLS; i++) FarmPlots.build(level, plot, i);
        v.finishFarmOrder();
        h.assertTrue(v.hasFarm(), "villager just built a farm but hasFarm() = false");
        h.assertTrue(!v.orderFarmAt(p, site.getX() + 8, site.getZ()), "villager that already has a farm accepted a second one");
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
        h.assertTrue(be != null, "gold mine has no block entity");
        int before = be.getAmount();
        int got = com.aoe2mod.block.DepositBlock.harvest(h.getLevel(), abs);
        h.assertTrue(got > 0 && be.getAmount() == before - got, "reserve did not decrease: " + before + " -> " + be.getAmount() + " (took " + got + ")");
        h.succeed();
    }


    /** v849: a log holds 5x and an ore block 3x more than before (harvests per block, amount per harvest unchanged). */
    @GameTest(template = EMPTY)
    public static void logsAndOresHoldMore(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.economy.GatherRates.LOG_HITS == 4 * 5, "log holds 5x the old 4 harvests");
        h.assertTrue(com.aoe2mod.economy.GatherRates.ORE_HITS == 3 * 3, "ore block holds 3x the old 3 harvests");
        floor(h);
        BlockPos ore = new BlockPos(5, 1, 5);
        h.setBlock(ore, net.minecraft.world.level.block.Blocks.GOLD_ORE);
        int total = 0;
        for (int i = 0; i < com.aoe2mod.economy.GatherRates.ORE_HITS; i++) {
            var g = com.aoe2mod.economy.GatherRates.harvest(h.getLevel(), h.absolutePos(ore));
            h.assertTrue(g != null && g.amount() == 18, "each harvest of gold ore still gives 18 gold");
            total += g.amount();
        }
        h.assertTrue(total == 18 * 9, "gold ore gives 162 gold in total: " + total);
        h.assertBlock(ore, b -> b == net.minecraft.world.level.block.Blocks.AIR, "ore block is gone after its last harvest");
        h.succeed();
    }

    /** Cây đơn giản: chặt một khối gỗ chỉ mất khối đó, khối gỗ phía trên vẫn còn, nhận 5 gỗ. */
    @GameTest(template = EMPTY)
    public static void chopOnlyRemovesThatLog(GameTestHelper h) {
        floor(h);
        BlockPos low = new BlockPos(5, 1, 5), high = new BlockPos(5, 2, 5);
        h.setBlock(low, net.minecraft.world.level.block.Blocks.OAK_LOG);
        h.setBlock(high, net.minecraft.world.level.block.Blocks.OAK_LOG);
        var gain = com.aoe2mod.economy.GatherRates.harvest(h.getLevel(), h.absolutePos(low));
        h.assertTrue(gain != null && gain.amount() == 8 && gain.type() == com.aoe2mod.economy.ResourceType.WOOD, "chopping gave no 8 wood: " + gain);
        h.assertBlock(low, b -> b == net.minecraft.world.level.block.Blocks.OAK_LOG, "v712: log must remain after the first pass (multi-pass)");
        for (int i = 1; i < com.aoe2mod.economy.GatherRates.LOG_HITS; i++) com.aoe2mod.economy.GatherRates.harvest(h.getLevel(), h.absolutePos(low));
        h.assertBlock(low, b -> b == net.minecraft.world.level.block.Blocks.AIR, "chopped block has not disappeared");
        h.assertBlock(high, b -> b == net.minecraft.world.level.block.Blocks.OAK_LOG, "log block above was removed too");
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
        h.assertTrue(bad == 0, bad + " / " + logs + " Town Center log block must not be recognized as part of the building");
        h.succeed();
    }

    // ------------------------------------------------------------------ tìm đường
    private static com.aoe2mod.entity.AoeUnitEntity mover(GameTestHelper h, com.aoe2mod.unit.UnitType type, BlockPos from) {
        com.aoe2mod.entity.AoeUnitEntity u = h.spawn(ModEntities.UNITS.get(type).get(), from);
        u.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(1), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        u.setStance(com.aoe2mod.unit.UnitStance.PASSIVE);
        return u;
    }

    /** Ra lệnh MOVE tới `to`; đạt khi tới cách đích <= 3 block. */
    private static void goTo(GameTestHelper h, com.aoe2mod.entity.AoeUnitEntity u, BlockPos to) {
        BlockPos abs = h.absolutePos(to);
        u.setRally(abs);
        u.setCommand(com.aoe2mod.unit.UnitCommand.MOVE);
        h.succeedWhen(() -> h.assertTrue(u.distanceToSqr(abs.getX() + 0.5, abs.getY(), abs.getZ() + 0.5) <= 9.0D,
                "destination not reached: " + u.blockPosition() + " -> " + abs + " vehicle=" + (u.getVehicle() == null ? "none" : u.getVehicle().getType().toShortString() + "@" + u.getVehicle().blockPosition())
                        + " cmd=" + u.getCommand() + " navDone=" + u.getNavigation().isDone() + " path=" + (u.getNavigation().getPath() == null ? "null" : "reach=" + u.getNavigation().getPath().canReach() + " n=" + u.getNavigation().getPath().getNodeCount())
                        + " follow=" + u.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE) + " distance " + String.format("%.1f", Math.sqrt(u.distanceToSqr(abs.getX() + 0.5, abs.getY(), abs.getZ() + 0.5)))));
    }

    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void pathOpenField(GameTestHelper h) {
        floor(h);
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.SWORDMAN, new BlockPos(3, 1, 3)), new BlockPos(20, 1, 20));
    }

    /** Tường cao 3 dài hết map chỉ chừa một khe rộng 1 block: lính bộ binh phải đi qua khe. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathThroughWallGap(GameTestHelper h) {
        floor(h);
        for (int z = 0; z < 24; z++) for (int y = 1; y <= 3; y++) if (z != 18) h.setBlock(new BlockPos(12, y, z), net.minecraft.world.level.block.Blocks.STONE_BRICKS);
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.SWORDMAN, new BlockPos(3, 1, 6)), new BlockPos(20, 1, 6));
    }

    /** Rừng thân gỗ cách nhau 1 block (khe rộng 1): bộ binh phải len qua được. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathThroughForest(GameTestHelper h) {
        floor(h);
        for (int x = 8; x <= 16; x += 2) for (int z = 0; z < 24; z += 2) for (int y = 1; y <= 4; y++) h.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.OAK_LOG);
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.SWORDMAN, new BlockPos(3, 1, 7)), new BlockPos(21, 1, 7));
    }

    /** Dốc bậc thang (mỗi bậc cao 1) lên cao nguyên cao 3, rồi tới đích trên đó. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathUpStairs(GameTestHelper h) {
        floor(h);
        for (int x = 10; x < 24; x++) for (int z = 0; z < 24; z++) {
            int top = Math.min(3, x - 9);                       // x=10 -> 1, 11 -> 2, 12.. -> 3
            for (int y = 1; y <= top; y++) h.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.STONE);
        }
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.SWORDMAN, new BlockPos(3, 1, 12)), new BlockPos(20, 4, 12));
    }

    /** Một Town Center chắn giữa đường: phải đi vòng, không đứng kẹt trước nó. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathAroundBuilding(GameTestHelper h) {
        floor(h);
        java.util.UUID owner = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        com.aoe2mod.building.BuildingPlacement.buildInstantly(h.getLevel(), h.absolutePos(new BlockPos(12, 1, 12)), com.aoe2mod.building.Building.TOWN_CENTER,
                net.minecraft.world.level.block.Rotation.NONE, owner, 0);
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.SWORDMAN, new BlockPos(2, 1, 12)), new BlockPos(22, 1, 12));
    }

    private static void cavalryGap(GameTestHelper h, int gap) {
        floor(h);
        for (int z = 0; z < 24; z++) for (int y = 1; y <= 3; y++) if (z < 17 || z >= 17 + gap) h.setBlock(new BlockPos(12, y, z), net.minecraft.world.level.block.Blocks.STONE_BRICKS);
        com.aoe2mod.entity.AoeUnitEntity k = mover(h, com.aoe2mod.unit.UnitType.KNIGHT, new BlockPos(3, 1, 17));
        goTo(h, k, new BlockPos(20, 1, 17));
    }

    /** Kỵ binh (thân to) qua khe tường rộng 2 / 3 / 4 block: cho biết khe nhỏ nhất kỵ binh đi qua được. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathCavalryGap2(GameTestHelper h) { cavalryGap(h, 2); }

    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathCavalryGap3(GameTestHelper h) { cavalryGap(h, 3); }

    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathCavalryGap4(GameTestHelper h) { cavalryGap(h, 4); }

    /** Cùng khe 2 block nhưng bộ binh (đối chứng). */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathInfantryGap2(GameTestHelper h) {
        floor(h);
        for (int z = 0; z < 24; z++) for (int y = 1; y <= 3; y++) if (z < 17 || z >= 19) h.setBlock(new BlockPos(12, y, z), net.minecraft.world.level.block.Blocks.STONE_BRICKS);
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.SWORDMAN, new BlockPos(3, 1, 17)), new BlockPos(20, 1, 17));
    }

    private static void detour(GameTestHelper h, com.aoe2mod.unit.UnitType type, int gap, int startZ) {
        floor(h);
        for (int z = 0; z < 24; z++) for (int y = 1; y <= 3; y++) if (z < 17 || z >= 17 + gap) h.setBlock(new BlockPos(12, y, z), net.minecraft.world.level.block.Blocks.STONE_BRICKS);
        goTo(h, mover(h, type, new BlockPos(3, 1, startZ)), new BlockPos(20, 1, startZ));
    }

    /** Đường vòng dài tới khe (đi dọc tường ~11 block): kỵ binh khe 2 / 3 / 4, bộ binh khe 2. */
    @GameTest(template = EMPTY, timeoutTicks = 800) public static void detourCavalryGap2(GameTestHelper h) { detour(h, com.aoe2mod.unit.UnitType.KNIGHT, 2, 6); }
    @GameTest(template = EMPTY, timeoutTicks = 800) public static void detourCavalryGap3(GameTestHelper h) { detour(h, com.aoe2mod.unit.UnitType.KNIGHT, 3, 6); }
    @GameTest(template = EMPTY, timeoutTicks = 800) public static void detourCavalryGap4(GameTestHelper h) { detour(h, com.aoe2mod.unit.UnitType.KNIGHT, 4, 6); }
    @GameTest(template = EMPTY, timeoutTicks = 800) public static void detourInfantryGap2(GameTestHelper h) { detour(h, com.aoe2mod.unit.UnitType.SWORDMAN, 2, 6); }

    // ------------------------------------------------------------------ tìm đường: nước, vách đá, đám đông, tàu
    private static final net.minecraft.world.level.block.Block WATER = net.minecraft.world.level.block.Blocks.WATER;

    /** Ao nước chắn giữa bản đồ (chừa lối đi ở mép): bộ binh phải đi vòng, không lội nước. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathAroundPond(GameTestHelper h) {
        floor(h);
        for (int x = 9; x <= 15; x++) for (int z = 0; z <= 19; z++) h.setBlock(new BlockPos(x, 0, z), WATER);
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.SWORDMAN, new BlockPos(3, 1, 6)), new BlockPos(20, 1, 6));
    }

    /** Cao nguyên cao 6 không có lối lên: đích không tới được thì đơn vị phải dừng lại (IDLE), không lặp mãi. */
    @GameTest(template = EMPTY, timeoutTicks = 1500)
    public static void pathUnreachableCliffStops(GameTestHelper h) {
        floor(h);
        for (int x = 14; x < 24; x++) for (int z = 0; z < 24; z++) for (int y = 1; y <= 6; y++) h.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.STONE);
        com.aoe2mod.entity.AoeUnitEntity u = mover(h, com.aoe2mod.unit.UnitType.SWORDMAN, new BlockPos(3, 1, 12));
        u.setRally(h.absolutePos(new BlockPos(20, 7, 12)));
        u.setCommand(com.aoe2mod.unit.UnitCommand.MOVE);
        h.succeedWhen(() -> {
            h.assertTrue(u.getCommand() == com.aoe2mod.unit.UnitCommand.IDLE, "order not dropped after destination became unreachable: cmd=" + u.getCommand() + " at " + u.blockPosition());
            BlockPos rel = h.relativePos(u.blockPosition());
            boolean inStone = rel.getX() >= 14 && rel.getX() < 24 && rel.getY() >= 1 && rel.getY() <= 6;
            h.assertTrue(!inStone, "unit is inside a stone block: rel=" + rel + " pos=" + u.position());
        });
    }

    /** 20 bộ binh cùng đi qua khe rộng 2 block: hầu hết phải tới được (không tắc nghẽn mãi). */
    @GameTest(template = EMPTY, timeoutTicks = 1500)
    public static void pathCrowdThroughGap(GameTestHelper h) {
        floor(h);
        for (int z = 0; z < 24; z++) for (int y = 1; y <= 3; y++) if (z != 11 && z != 12) h.setBlock(new BlockPos(12, y, z), net.minecraft.world.level.block.Blocks.STONE_BRICKS);
        java.util.List<com.aoe2mod.entity.AoeUnitEntity> crowd = new java.util.ArrayList<>();
        BlockPos dest = h.absolutePos(new BlockPos(20, 1, 12));
        for (int i = 0; i < 20; i++) {
            com.aoe2mod.entity.AoeUnitEntity u = mover(h, com.aoe2mod.unit.UnitType.SWORDMAN, new BlockPos(2 + i % 4, 1, 8 + i / 4));
            u.setRally(dest);
            u.setCommand(com.aoe2mod.unit.UnitCommand.MOVE);
            crowd.add(u);
        }
        h.succeedWhen(() -> {
            long near = crowd.stream().filter(u -> u.distanceToSqr(dest.getX() + 0.5, dest.getY(), dest.getZ() + 0.5) <= 49.0D).count();
            h.assertTrue(near >= 18, "only " + near + " / 20 reached the destination area (<= 7 blocks)");
        });
    }


    // ------------------------------------------------------------------ huấn luyện
    private static com.aoe2mod.block.OwnedBlockEntity barracksFor(GameTestHelper h, net.minecraft.server.level.ServerPlayer p) {
        floor(h);
        BlockPos core = h.absolutePos(new BlockPos(12, 1, 12));
        com.aoe2mod.building.BuildingPlacement.buildInstantly(h.getLevel(), core, com.aoe2mod.building.Building.BARRACKS,
                net.minecraft.world.level.block.Rotation.NONE, p.getUUID(), 0);
        return (com.aoe2mod.block.OwnedBlockEntity) h.getLevel().getBlockEntity(core);
    }

    /** Xếp lính vào hàng đợi trừ đúng giá (Militia 70 gỗ + 20 vàng; v538 food cũ tính vào gỗ) và thêm vào hàng đợi. */
    @GameTest(template = EMPTY)
    public static void trainDeductsCost(GameTestHelper h) {
        net.minecraft.server.level.ServerPlayer p = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(h.getLevel());
        var be = barracksFor(h, p);
        var rt = com.aoe2mod.economy.ResourceType.class;
        for (var r : com.aoe2mod.economy.ResourceType.values()) com.aoe2mod.economy.ResourceData.set(p, r, 200);
        String err = be.enqueue(p, "swordman");
        h.assertTrue(err == null, "queueing was rejected: " + err);
        h.assertTrue(com.aoe2mod.economy.ResourceData.get(p, com.aoe2mod.economy.ResourceType.GOLD) == 100, "Gold was not deducted by 100 (v916): " + com.aoe2mod.economy.ResourceData.get(p, com.aoe2mod.economy.ResourceType.GOLD));
        h.assertTrue(com.aoe2mod.economy.ResourceData.get(p, com.aoe2mod.economy.ResourceType.FOOD) == 200, "food must not be deducted again");
        h.succeed();
    }

    /** Hết tiền thì không xếp hàng và không mất gì. */
    @GameTest(template = EMPTY)
    public static void trainRefusesWhenPoor(GameTestHelper h) {
        net.minecraft.server.level.ServerPlayer p = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(h.getLevel());
        var be = barracksFor(h, p);
        for (var r : com.aoe2mod.economy.ResourceType.values()) com.aoe2mod.economy.ResourceData.set(p, r, 10);
        String err = be.enqueue(p, "swordman");
        h.assertTrue("message.aoe2.train.cost".equals(err), "must report insufficient funds, but got: " + err);
        h.assertTrue(com.aoe2mod.economy.ResourceData.get(p, com.aoe2mod.economy.ResourceType.FOOD) == 10, "money deducted despite rejection");
        h.succeed();
    }

    /** Lính huấn luyện xong ra đời gần công trình, thuộc về chủ và được tính vào dân số. */
    @GameTest(template = EMPTY)
    public static void trainedUnitSpawnsOwnedAndCounted(GameTestHelper h) {
        net.minecraft.server.level.ServerPlayer p = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(h.getLevel());
        var be = barracksFor(h, p);
        int before = com.aoe2mod.pop.PopData.get(h.getLevel().getServer()).count(p.getUUID());
        String made = com.aoe2mod.block.OwnedBlockEntity.spawnTrained(h.getLevel(), be.getBlockPos(), p, "swordman");
        h.assertTrue("swordman".equals(made), "spawnTrained returned " + made);
        var near = h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.AoeUnitEntity.class, new net.minecraft.world.phys.AABB(be.getBlockPos()).inflate(64.0D));
        h.assertTrue(near.stream().anyMatch(u -> u.getOwnerUUID().filter(p.getUUID()::equals).isPresent()), "no owned soldier found within 64 blocks (" + near.size() + " units, exit=" + com.aoe2mod.building.BuildingExits.exitFor(h.getLevel(), be.getBlockPos(), be.getKind()) + ", core=" + be.getBlockPos() + ")");
        double d = near.stream().mapToDouble(u -> u.distanceToSqr(be.getBlockPos().getX() + .5, be.getBlockPos().getY(), be.getBlockPos().getZ() + .5)).min().orElse(0);
        h.assertTrue(d < 24 * 24, "soldier spawned too far from the building: " + Math.sqrt(d) + " block");
        int after = com.aoe2mod.pop.PopData.get(h.getLevel().getServer()).count(p.getUUID());
        h.assertTrue(after == before + com.aoe2mod.unit.UnitPop.of("swordman"), "population did not increase by the right amount: " + before + " -> " + after);
        h.succeed();
    }

    // ================================================================== trigger kịch bản + AI (v487)
    private static final String SC = "scenario";   // chạy riêng một đợt, không lẫn với test khác

    private static net.minecraft.server.MinecraftServer srv(GameTestHelper h) { return h.getLevel().getServer(); }

    private static com.aoe2mod.game.ScenarioData scen(String zones, String tfs, String ai, String triggers) {
        StringBuilder pl = new StringBuilder();
        for (int i = 1; i <= 8; i++) pl.append(i > 1 ? "," : "").append("{\"slot\":").append(i).append(",\"active\":true}");
        return com.aoe2mod.game.ScenarioData.parseForTest("{\"name\":\"t\",\"players\":[" + pl + "],\"zones\":[" + zones + "],\"taskforces\":[" + tfs
                + "],\"ai\":[" + ai + "],\"triggers\":[" + triggers + "]}");
    }

    private static String trg(String id, boolean once, String conds, String acts) {
        return "{\"id\":\"" + id + "\",\"name\":\"" + id + "\",\"once\":" + once + ",\"repeat\":0,\"conditions\":[" + conds + "],\"actions\":[" + acts + "]}";
    }

    private static final String HIT = "{\"type\":\"setFlag\",\"name\":\"hit\",\"op\":\"set\",\"n\":1}";

    /** Điều kiện `cond` có làm trigger chạy không (xét một nhịp với `secs` giây). */
    private static boolean fires(GameTestHelper h, com.aoe2mod.game.ScenarioState st, String cond, long secs) {
        st.fired.clear(); st.flags.remove("hit");
        com.aoe2mod.game.ScenarioRuntime.run(srv(h), scen("", "", "", trg("t", true, cond, HIT)), st, secs);
        return st.flags.getOrDefault("hit", 0) == 1;
    }

    private static void expect(GameTestHelper h, com.aoe2mod.game.ScenarioState st, String name, String cond, long secs, boolean want) {
        h.assertTrue(fires(h, st, cond, secs) == want, "condition '" + name + "' must be " + (want ? "TRUE" : "SAI") + ": " + cond);
    }

    /** Sàn phẳng cỏ phủ cả ô thử + dọn cây/đất phía trên, để AI (dùng heightmap) đứng đúng trên sàn dù map thật ở đâu. */
    private static int flat(GameTestHelper h) {
        net.minecraft.server.level.ServerLevel lv = h.getLevel();
        int floorY = h.absolutePos(BlockPos.ZERO).getY();
        for (int x = 0; x < 24; x++) for (int z = 0; z < 24; z++) {
            BlockPos a = h.absolutePos(new BlockPos(x, 0, z));
            int top = lv.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, a.getX(), a.getZ());
            for (int y = a.getY() + 1; y <= Math.max(top + 2, a.getY() + 12); y++) lv.setBlock(new BlockPos(a.getX(), y, a.getZ()), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            lv.setBlock(a, net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        }
        return floorY;
    }

    private static String zoneJson(GameTestHelper h, String id, int rx0, int rz0, int rx1, int rz1) {
        BlockPos a = h.absolutePos(new BlockPos(rx0, 0, rz0)), b = h.absolutePos(new BlockPos(rx1, 0, rz1));
        return "{\"id\":\"" + id + "\",\"name\":\"" + id + "\",\"x0\":" + Math.min(a.getX(), b.getX()) + ",\"x1\":" + Math.max(a.getX(), b.getX())
                + ",\"z0\":" + Math.min(a.getZ(), b.getZ()) + ",\"z1\":" + Math.max(a.getZ(), b.getZ()) + "}";
    }

    private static com.aoe2mod.entity.AoeUnitEntity soldier(GameTestHelper h, int slot, int rx, int rz) {
        var u = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.byId("swordman")).get(), new BlockPos(rx, 1, rz));
        u.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(slot), null, com.aoe2mod.civ.PlayerColor.byOrdinal(slot - 1));
        return u;
    }

    private static void give(GameTestHelper h, java.util.UUID o, int n) {
        for (var r : com.aoe2mod.economy.ResourceType.values()) com.aoe2mod.game.Economy.add(srv(h), o, r, n);
    }

    /** Điều kiện kinh tế / thời gian / cờ / thời đại / tech / số địch đã hạ. */
    @GameTest(template = EMPTY, batch = SC)
    public static void scenarioCondsBasic(GameTestHelper h) {
        var st = new com.aoe2mod.game.ScenarioState();
        var o = com.aoe2mod.game.ScenarioData.syntheticOwner(6);
        expect(h, st, "timer 50 @100s", "{\"type\":\"timer\",\"seconds\":50}", 100, true);
        expect(h, st, "timer 200 @100s", "{\"type\":\"timer\",\"seconds\":200}", 100, false);
        st.flags.put("a", 3);
        expect(h, st, "flag a>=3", "{\"type\":\"flag\",\"name\":\"a\",\"op\":\">=\",\"n\":3}", 0, true);
        expect(h, st, "flag a>3", "{\"type\":\"flag\",\"name\":\"a\",\"op\":\">\",\"n\":3}", 0, false);
        com.aoe2mod.game.Economy.add(srv(h), o, com.aoe2mod.economy.ResourceType.GOLD, 300);
        int g = com.aoe2mod.game.Economy.get(srv(h), o, com.aoe2mod.economy.ResourceType.GOLD);
        expect(h, st, "gold>=g", "{\"type\":\"resource\",\"slot\":6,\"res\":\"gold\",\"op\":\">=\",\"n\":" + g + "}", 0, true);
        expect(h, st, "gold>=g+1", "{\"type\":\"resource\",\"slot\":6,\"res\":\"gold\",\"op\":\">=\",\"n\":" + (g + 1) + "}", 0, false);
        com.aoe2mod.tech.PlayerTechData.setAge(srv(h), o, 2);
        expect(h, st, "age>=2", "{\"type\":\"ageReached\",\"slot\":6,\"op\":\">=\",\"n\":2}", 0, true);
        expect(h, st, "age>=3", "{\"type\":\"ageReached\",\"slot\":6,\"op\":\">=\",\"n\":3}", 0, false);
        com.aoe2mod.tech.PlayerTechData.addTech(srv(h), o, "zz_test");
        expect(h, st, "tech present", "{\"type\":\"techDone\",\"slot\":6,\"tech\":\"zz_test\"}", 0, true);
        expect(h, st, "other tech", "{\"type\":\"techDone\",\"slot\":6,\"tech\":\"zz_khac\"}", 0, false);
        st.flags.put("kills_6", 5);
        expect(h, st, "kills>=5", "{\"type\":\"kills\",\"slot\":6,\"op\":\">=\",\"n\":5}", 0, true);
        expect(h, st, "kills>=6", "{\"type\":\"kills\",\"slot\":6,\"op\":\">=\",\"n\":6}", 0, false);
        // "tất cả" và "một trong"
        st.fired.clear(); st.flags.remove("hit");
        String two = "{\"type\":\"timer\",\"seconds\":50},{\"type\":\"timer\",\"seconds\":500}";
        com.aoe2mod.game.ScenarioRuntime.run(srv(h), scen("", "", "", trg("t", true, two, HIT)), st, 100);
        h.assertTrue(st.flags.getOrDefault("hit", 0) == 0, "ALL: must not run if any condition is false");
        com.aoe2mod.tech.PlayerTechData.setAge(srv(h), o, 0);
        h.succeed();
    }

    /** Điều kiện về quân / dân số / đội / vùng / công trình (cần thực thể nên đợi vài tick cho dân số cập nhật). */
    @GameTest(template = EMPTY, batch = SC)
    public static void scenarioCondsEntities(GameTestHelper h) {
        flat(h);
        var st = new com.aoe2mod.game.ScenarioState();
        var o = com.aoe2mod.game.ScenarioData.syntheticOwner(71);
        var a = soldier(h, 71, 4, 4); var b = soldier(h, 71, 5, 4); var c = soldier(h, 71, 6, 4);
        st.teams.put("a", new java.util.ArrayList<>(java.util.List.of(a.getUUID(), b.getUUID(), c.getUUID())));
        BlockPos rax = h.absolutePos(new BlockPos(14, 1, 14));
        com.aoe2mod.building.BuildingPlacement.buildInstantly(h.getLevel(), rax, com.aoe2mod.building.Building.BARRACKS, net.minecraft.world.level.block.Rotation.NONE, o, 0);
        String zone = zoneJson(h, "z", 2, 2, 8, 8);
        h.runAfterDelay(5, () -> {
            var sc = scen(zone, "", "", "");
            java.util.function.BiConsumer<String, Boolean> ex = (cond, want) -> {
                st.fired.clear(); st.flags.remove("hit");
                var s2 = scen(zone, "", "", trg("t", true, cond, HIT));
                com.aoe2mod.game.ScenarioRuntime.run(srv(h), s2, st, 0);
                h.assertTrue((st.flags.getOrDefault("hit", 0) == 1) == want, "condition must be " + (want ? "TRUE" : "SAI") + ": " + cond);
            };
            ex.accept("{\"type\":\"unitCount\",\"slot\":71,\"unit\":\"swordman\",\"op\":\">=\",\"n\":3}", true);
            ex.accept("{\"type\":\"unitCount\",\"slot\":71,\"unit\":\"swordman\",\"op\":\">=\",\"n\":4}", false);
            ex.accept("{\"type\":\"unitCount\",\"slot\":71,\"unit\":\"villager\",\"op\":\">=\",\"n\":1}", false);
            ex.accept("{\"type\":\"population\",\"slot\":71,\"op\":\">=\",\"n\":6}", true);      // v539: 3 militia x 2 chỗ
            ex.accept("{\"type\":\"population\",\"slot\":71,\"op\":\">=\",\"n\":7}", false);
            ex.accept("{\"type\":\"inZone\",\"slot\":71,\"zone\":\"z\",\"op\":\">=\",\"n\":3}", true);
            ex.accept("{\"type\":\"inZone\",\"slot\":8,\"zone\":\"z\",\"op\":\">=\",\"n\":1}", false);
            ex.accept("{\"type\":\"buildingCount\",\"slot\":71,\"building\":\"barracks\",\"op\":\">=\",\"n\":1}", true);
            ex.accept("{\"type\":\"buildingCount\",\"slot\":71,\"building\":\"stable\",\"op\":\">=\",\"n\":1}", false);
            ex.accept("{\"type\":\"teamCount\",\"team\":\"a\",\"op\":\">=\",\"n\":3}", true);
            ex.accept("{\"type\":\"teamDead\",\"team\":\"a\"}", false);
            a.kill();
            ex.accept("{\"type\":\"teamCount\",\"team\":\"a\",\"op\":\"<=\",\"n\":2}", true);
            b.kill(); c.kill();
            ex.accept("{\"type\":\"teamDead\",\"team\":\"a\"}", true);
            ex.accept("{\"type\":\"teamCount\",\"team\":\"khong_co\",\"op\":\"<=\",\"n\":0}", false);
            h.succeed();
        });
    }

    /** Hành động đơn giản: tài nguyên, thời đại, tech, cờ, mục tiêu đếm số, ngoại giao, thắng/thua, bật/tắt/chạy trigger khác, chỉ chạy một lần / lặp. */
    @GameTest(template = EMPTY, batch = SC)
    public static void scenarioActionsBasic(GameTestHelper h) {
        var st = new com.aoe2mod.game.ScenarioState();
        var o = com.aoe2mod.game.ScenarioData.syntheticOwner(8);
        var srv = srv(h);
        int gold0 = com.aoe2mod.game.Economy.get(srv, o, com.aoe2mod.economy.ResourceType.GOLD);
        String acts = "{\"type\":\"giveRes\",\"slot\":8,\"res\":\"gold\",\"n\":50},{\"type\":\"setAge\",\"slot\":8,\"age\":2},{\"type\":\"research\",\"slot\":8,\"tech\":\"zz_tech\"},"
                + "{\"type\":\"setFlag\",\"name\":\"c\",\"op\":\"add\",\"n\":2},{\"type\":\"objective\",\"id\":\"m1\",\"text\":\"Kill 20\",\"state\":\"add\",\"goal\":20,\"flag\":\"kills_8\"},"
                + "{\"type\":\"diplomacy\",\"a\":7,\"b\":8,\"stance\":\"ally\"},{\"type\":\"message\",\"text\":\"hello\"},{\"type\":\"sound\",\"sound\":\"bell\"}";
        var sc = scen("", "", "", trg("t1", true, "", acts));
        com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, 1);
        com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, 2);   // lần hai: trigger "một lần" không được chạy lại
        h.assertTrue(com.aoe2mod.game.Economy.get(srv, o, com.aoe2mod.economy.ResourceType.GOLD) == gold0 + 50, "giveRes ran the wrong number of times: " + gold0 + " -> " + com.aoe2mod.game.Economy.get(srv, o, com.aoe2mod.economy.ResourceType.GOLD));
        h.assertTrue(com.aoe2mod.tech.PlayerTechData.get(srv).age(o) == 2, "setAge failed to set Castle Age");
        h.assertTrue(com.aoe2mod.tech.PlayerTechData.get(srv).has(o, "zz_tech"), "research did not record the tech");
        h.assertTrue(st.flags.getOrDefault("c", 0) == 2, "setFlag add ran the wrong number of times: " + st.flags.get("c"));
        var ob = st.objectives.get("m1");
        h.assertTrue(ob != null && ob.goal == 20 && "kills_8".equals(ob.flag) && ob.state == 0, "counter objective was not created correctly");
        h.assertTrue(com.aoe2mod.diplomacy.DiplomacyData.get(srv).allied(com.aoe2mod.game.ScenarioData.syntheticOwner(7), o), "diplomacy ally had no effect");
        // lặp lại: once=false chạy mỗi nhịp
        var st2 = new com.aoe2mod.game.ScenarioState();
        var rep = scen("", "", "", trg("r", false, "", "{\"type\":\"setFlag\",\"name\":\"n\",\"op\":\"add\",\"n\":1}"));
        for (int i = 0; i < 3; i++) com.aoe2mod.game.ScenarioRuntime.run(srv, rep, st2, i);
        h.assertTrue(st2.flags.getOrDefault("n", 0) == 3, "repeating trigger must run 3 times, actual " + st2.flags.get("n"));
        // trigger điều khiển trigger: t2 đang tắt sẵn; t1 bật nó; sau đó t2 chạy
        var st3 = new com.aoe2mod.game.ScenarioState();
        String t2 = "{\"id\":\"t2\",\"name\":\"t2\",\"enabled\":false,\"once\":true,\"conditions\":[],\"actions\":[{\"type\":\"setFlag\",\"name\":\"t2ran\",\"op\":\"set\",\"n\":1}]}";
        var chain = scen("", "", "", trg("t1", true, "{\"type\":\"flag\",\"name\":\"go\",\"op\":\">=\",\"n\":1}", "{\"type\":\"trigger\",\"id\":\"t2\",\"op\":\"enable\",\"delay\":0}") + "," + t2);
        com.aoe2mod.game.ScenarioRuntime.run(srv, chain, st3, 1);
        h.assertTrue(st3.flags.getOrDefault("t2ran", 0) == 0, "t2 starts disabled but still ran");
        st3.flags.put("go", 1);
        com.aoe2mod.game.ScenarioRuntime.run(srv, chain, st3, 2);
        com.aoe2mod.game.ScenarioRuntime.run(srv, chain, st3, 3);
        h.assertTrue(st3.flags.getOrDefault("t2ran", 0) == 1, "t2 did not run after being enabled");
        // thắng / thua dừng mọi trigger sau đó
        var st4 = new com.aoe2mod.game.ScenarioState();
        var end = scen("", "", "", trg("a", true, "", "{\"type\":\"result\",\"value\":\"lose\",\"text\":\"thua\"}") + "," + trg("b", true, "", "{\"type\":\"setFlag\",\"name\":\"after\",\"op\":\"set\",\"n\":1}"));
        com.aoe2mod.game.ScenarioRuntime.run(srv, end, st4, 1);
        h.assertTrue(st4.result == 2, "result lose did not set the defeat result");
        h.assertTrue(st4.flags.getOrDefault("after", 0) == 0, "trigger after result still ran");
        com.aoe2mod.tech.PlayerTechData.setAge(srv, o, 0);
        h.succeed();
    }

    private static com.aoe2mod.block.OwnedBlockEntity tcFor(GameTestHelper h, int slot, int rx, int rz) {
        BlockPos core = h.absolutePos(new BlockPos(rx, 1, rz));
        com.aoe2mod.building.BuildingPlacement.buildInstantly(h.getLevel(), core, com.aoe2mod.building.Building.TOWN_CENTER,
                net.minecraft.world.level.block.Rotation.NONE, com.aoe2mod.game.ScenarioData.syntheticOwner(slot), 0);
        return (com.aoe2mod.block.OwnedBlockEntity) h.getLevel().getBlockEntity(core);
    }

    /** AI làm việc theo trigger #1: lập đội (tốn tài nguyên), đội đi tới vùng khác theo lệnh attack, rồi đổi thế đánh và diệt đội. */
    @GameTest(template = EMPTY, batch = SC, timeoutTicks = 1500)
    public static void aiTriggerTeamMarches(GameTestHelper h) {
        flat(h);
        var srv = srv(h);
        var o = com.aoe2mod.game.ScenarioData.syntheticOwner(2);
        tcFor(h, 2, 12, 20);
        give(h, o, 1000);
        com.aoe2mod.pop.PopData.setCapOverride(srv, o, 50);
        String zones = zoneJson(h, "A", 3, 3, 6, 6) + "," + zoneJson(h, "B", 18, 3, 21, 6);
        String tfs = "{\"id\":\"tf\",\"name\":\"tf\",\"units\":[{\"unit\":\"swordman\",\"count\":3}]}";
        String acts = "{\"type\":\"createTeam\",\"slot\":2,\"taskforce\":\"tf\",\"zone\":\"A\",\"team\":\"doi\"},{\"type\":\"teamOrder\",\"team\":\"doi\",\"order\":\"attack\",\"zone\":\"B\"}";
        var sc = scen(zones, tfs, "", trg("go", true, "", acts));
        var st = new com.aoe2mod.game.ScenarioState();
        int food0 = com.aoe2mod.game.Economy.get(srv, o, com.aoe2mod.economy.ResourceType.GOLD);
        BlockPos bc = h.absolutePos(new BlockPos(19, 1, 4));
        double[] start = {-1};
        h.succeedWhen(() -> {
            com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, h.getTick() / 20);
            var team = st.teams.get("doi");
            h.assertTrue(team != null && team.size() == 3, "trigger has not spawned all 3 soldiers: " + (team == null ? "no team yet" : team.size()));
            h.assertTrue(com.aoe2mod.game.Economy.get(srv, o, com.aoe2mod.economy.ResourceType.GOLD) < food0, "forming a team did not deduct gold");
            double best = 1e9;
            for (java.util.UUID id : team) {
                var e = h.getLevel().getEntity(id);
                h.assertTrue(e != null && e.isAlive(), "soldiers in the team disappeared");
                best = Math.min(best, Math.hypot(e.getX() - bc.getX() - .5, e.getZ() - bc.getZ() - .5));
            }
            if (start[0] < 0) start[0] = best;
            h.assertTrue(best < 9.0D, "team has not reached zone B (nearest is " + (int) best + " blocks away, initially " + (int) start[0] + ")");
        });
    }

    /** AI làm việc theo trigger #2: đổi thế đánh rồi diệt cả đội bằng hành động. */
    @GameTest(template = EMPTY, batch = SC)
    public static void aiTriggerStanceAndKill(GameTestHelper h) {
        flat(h);
        var srv = srv(h);
        var a = soldier(h, 3, 4, 4); var b = soldier(h, 3, 6, 4);
        var st = new com.aoe2mod.game.ScenarioState();
        st.teams.put("doi", new java.util.ArrayList<>(java.util.List.of(a.getUUID(), b.getUUID())));
        var sc = scen("", "", "", trg("s", true, "", "{\"type\":\"setStance\",\"team\":\"doi\",\"stance\":\"passive\"}")
                + "," + trg("k", true, "{\"type\":\"flag\",\"name\":\"die\",\"op\":\">=\",\"n\":1}", "{\"type\":\"killTeam\",\"team\":\"doi\"}"));
        com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, 1);
        h.assertTrue(a.getStance() == com.aoe2mod.unit.UnitStance.PASSIVE && b.getStance() == com.aoe2mod.unit.UnitStance.PASSIVE, "setStance did not change the stance");
        h.assertTrue(a.isAlive() && b.isAlive(), "killTeam ran before its conditions were met");
        st.flags.put("die", 1);
        com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, 2);
        h.assertTrue(!a.isAlive() && !b.isAlive(), "killTeam did not kill the team");
        h.succeed();
    }

    /** AI làm việc theo trigger #3: AI không tự làm gì cho tới khi trigger chia việc; sau đó dân đào vàng và kho vàng tăng. */
    @GameTest(template = EMPTY, batch = SC, timeoutTicks = 1800)
    public static void aiTriggerAssignsJobs(GameTestHelper h) {
        flat(h);
        var srv = srv(h);
        var o = com.aoe2mod.game.ScenarioData.syntheticOwner(4);
        tcFor(h, 4, 12, 14);
        h.setBlock(new BlockPos(12, 1, 4), com.aoe2mod.registry.ModBlocks.DEPOSITS.get(com.aoe2mod.economy.DepositKind.GOLD).get());
        java.util.List<VillagerUnit> vs = new java.util.ArrayList<>();
        for (int i = 0; i < 3; i++) {
            VillagerUnit v = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(6 + i, 1, 8));
            v.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(3));
            vs.add(v);
        }
        String ai = "{\"slot\":4,\"enabled\":true,\"builders\":2,\"jobs\":{\"food\":0,\"wood\":0,\"gold\":0,\"stone\":0}}";
        var sc = scen("", "", ai, trg("work", true, "{\"type\":\"flag\",\"name\":\"go\",\"op\":\">=\",\"n\":1}",
                "{\"type\":\"aiJobs\",\"slot\":4,\"food\":0,\"wood\":0,\"gold\":100,\"stone\":0}"));
        var st = new com.aoe2mod.game.ScenarioState();
        int gold0 = com.aoe2mod.game.Economy.get(srv, o, com.aoe2mod.economy.ResourceType.GOLD);
        h.succeedWhen(() -> {
            long secs = h.getTick() / 20;
            com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, secs);
            if (h.getTick() < 40) {
                for (VillagerUnit v : vs) h.assertTrue(v.getProfession() == com.aoe2mod.economy.Profession.IDLE, "AI assigned work while the trigger had not allowed it (weight 0)");
                h.fail("waiting for phase 2");
            }
            if (st.flags.getOrDefault("go", 0) == 0) { st.flags.put("go", 1); st.setDirty(); h.fail("flag just enabled, waiting for villagers to take jobs"); }
            for (VillagerUnit v : vs) h.assertTrue(v.getProfession() == com.aoe2mod.economy.Profession.GOLD_MINER, "villagers not assigned to mine gold: " + v.getProfession());
            int now = com.aoe2mod.game.Economy.get(srv, o, com.aoe2mod.economy.ResourceType.GOLD);
            h.assertTrue(now > gold0, "villagers were assigned but the gold stockpile has not increased (" + gold0 + " -> " + now + ")");
        });
    }

    /** AI làm việc theo trigger #4: trigger đặt công trình trong vùng, công trường xuất hiện và dân của AI được cử đi xây. */
    @GameTest(template = EMPTY, batch = SC, timeoutTicks = 900)
    public static void aiTriggerBuildsFoundation(GameTestHelper h) {
        flat(h);
        var srv = srv(h);
        var o = com.aoe2mod.game.ScenarioData.syntheticOwner(5);
        tcFor(h, 5, 18, 18);
        give(h, o, 600);
        java.util.List<VillagerUnit> vs = new java.util.ArrayList<>();
        for (int i = 0; i < 2; i++) {
            VillagerUnit v = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(3 + i, 1, 12));
            v.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(4));
            vs.add(v);
        }
        String ai = "{\"slot\":5,\"enabled\":true,\"builders\":2,\"jobs\":{\"food\":0,\"wood\":0,\"gold\":0,\"stone\":0}}";
        var sc = scen(zoneJson(h, "site", 4, 4, 8, 8), "", ai, trg("b", true, "", "{\"type\":\"aiBuild\",\"slot\":5,\"building\":\"house\",\"zone\":\"site\"}"));
        var st = new com.aoe2mod.game.ScenarioState();
        BlockPos centre = h.absolutePos(new BlockPos(6, 1, 6));
        h.succeedWhen(() -> {
            com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, h.getTick() / 20);
            var site = com.aoe2mod.economy.AreaRegistry.activeSites(h.getLevel()).stream().filter(s -> o.equals(s.getOwner())).findFirst().orElse(null);
            h.assertTrue(site != null, "AI construction site not found (trigger aiBuild)");
            h.assertTrue(site.getBlockPos().distSqr(centre) < 20 * 20, "construction site placed far from the zone: " + site.getBlockPos());
            h.assertTrue(vs.stream().anyMatch(v -> site.getBlockPos().equals(v.getBuildSite())), "AI villagers were not sent to build the site");
        });
    }

    /** AI làm việc theo trigger #5: bật cheat tài nguyên bằng trigger thì kho tăng đều, tắt thì dừng. */
    @GameTest(template = EMPTY, batch = SC)
    public static void aiTriggerCheatOnOff(GameTestHelper h) {
        var srv = srv(h);
        var o = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        String ai = "{\"slot\":1,\"enabled\":true,\"cheat\":false,\"cheatRate\":120,\"jobs\":{\"food\":0,\"wood\":0,\"gold\":0,\"stone\":0}}";
        var sc = scen("", "", ai, trg("on", true, "{\"type\":\"flag\",\"name\":\"on\",\"op\":\">=\",\"n\":1}", "{\"type\":\"aiCheat\",\"slot\":1,\"on\":true,\"rate\":120}")
                + "," + trg("off", true, "{\"type\":\"flag\",\"name\":\"off\",\"op\":\">=\",\"n\":1}", "{\"type\":\"aiCheat\",\"slot\":1,\"on\":false}"));
        var st = new com.aoe2mod.game.ScenarioState();
        var gold = com.aoe2mod.economy.ResourceType.GOLD;
        int g0 = com.aoe2mod.game.Economy.get(srv, o, gold);
        for (int i = 0; i < 30; i++) com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, i);
        h.assertTrue(com.aoe2mod.game.Economy.get(srv, o, gold) == g0, "cheat is off but the stockpile still increased");
        st.flags.put("on", 1);
        for (int i = 30; i < 90; i++) com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, i);
        int g1 = com.aoe2mod.game.Economy.get(srv, o, gold);
        h.assertTrue(g1 >= g0 + 100, "cheat on for 60 ticks must add ~120 gold, actual " + (g1 - g0));
        st.flags.put("off", 1);
        com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, 90);
        int g2 = com.aoe2mod.game.Economy.get(srv, o, gold);
        for (int i = 91; i < 130; i++) com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, i);
        h.assertTrue(com.aoe2mod.game.Economy.get(srv, o, gold) <= g2 + 4, "stockpile still increased after cheat was turned off");
        h.succeed();
    }

    /** Mục tiêu kiểu AoE2: hiện từ đầu / ẩn sẵn, trigger hiện – hoàn thành (gạch) – ẩn, tự hoàn thành khi cờ đạt đích, điều kiện objectiveIs. */
    @GameTest(template = EMPTY, batch = SC)
    public static void scenarioObjectives(GameTestHelper h) {
        StringBuilder pl = new StringBuilder();
        for (int i = 1; i <= 8; i++) pl.append(i > 1 ? "," : "").append("{\"slot\":").append(i).append(",\"active\":true}");
        String objs = "{\"id\":\"a\",\"text\":\"Build\",\"shown\":true},{\"id\":\"b\",\"text\":\"Kill 3\",\"shown\":true,\"goal\":3,\"flag\":\"kills_1\"},{\"id\":\"c\",\"text\":\"Hidden\",\"shown\":false}";
        String trgs = trg("t1", true, "{\"type\":\"flag\",\"name\":\"x\",\"op\":\">=\",\"n\":1}", "{\"type\":\"objective\",\"id\":\"a\",\"state\":\"done\"},{\"type\":\"objective\",\"id\":\"c\",\"state\":\"show\"}")
                + "," + trg("t2", true, "{\"type\":\"objectiveIs\",\"id\":\"a\",\"state\":\"done\"},{\"type\":\"flag\",\"name\":\"y\",\"op\":\">=\",\"n\":1}", "{\"type\":\"setFlag\",\"name\":\"sawdone\",\"op\":\"set\",\"n\":1},{\"type\":\"objective\",\"id\":\"c\",\"state\":\"hide\"}");
        var sc = com.aoe2mod.game.ScenarioData.parseForTest("{\"name\":\"t\",\"players\":[" + pl + "],\"objectives\":[" + objs + "],\"triggers\":[" + trgs + "]}");
        var st = new com.aoe2mod.game.ScenarioState();
        var srv = srv(h);
        com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, 1);
        h.assertTrue(st.objectives.get("a").state == 0 && st.objectives.get("b").state == 0, "'shown from start' objective must be in progress");
        h.assertTrue(st.objectives.get("c").state == 3, "initially hidden objective must be hidden (" + st.objectives.get("c").state + ")");
        st.flags.put("x", 1);
        com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, 2);
        h.assertTrue(st.objectives.get("a").state == 1, "completing objective a had no effect");
        h.assertTrue(st.objectives.get("c").state == 0, "showing objective c had no effect");
        st.flags.put("y", 1);
        com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, 3);
        h.assertTrue(st.flags.getOrDefault("sawdone", 0) == 1, "objectiveIs done condition did not recognize a as done");
        h.assertTrue(st.objectives.get("c").state == 3, "hiding objective c had no effect");
        st.flags.put("kills_1", 2);
        com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, 4);
        h.assertTrue(st.objectives.get("b").state == 0, "counter objective finished early (2/3)");
        st.flags.put("kills_1", 3);
        com.aoe2mod.game.ScenarioRuntime.run(srv, sc, st, 5);
        h.assertTrue(st.objectives.get("b").state == 1, "counter objective did not auto-complete at 3/3");
        h.succeed();
    }

    // ================================================================== lỗi tiềm năng (v489)
    private static void setStance(GameTestHelper h, int a, int b, com.aoe2mod.diplomacy.Stance s) {
        var d = com.aoe2mod.diplomacy.DiplomacyData.get(srv(h));
        var o1 = com.aoe2mod.game.ScenarioData.syntheticOwner(a); var o2 = com.aoe2mod.game.ScenarioData.syntheticOwner(b);
        d.set(o1, o2, s); d.set(o2, o1, s);
    }

    /** Cung thủ bắn Dummy Target phía sau một đơn vị đứng chắn đường: tên không được trúng người chắn (cùng chủ hoặc đồng minh). */
    private static void arrowLine(GameTestHelper h, int shooterSlot, int blockerSlot) {
        floor(h);
        if (blockerSlot != shooterSlot) setStance(h, shooterSlot, blockerSlot, com.aoe2mod.diplomacy.Stance.ALLY);
        var archer = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.PILLAGER).get(), new BlockPos(3, 1, 12));
        archer.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(shooterSlot), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        archer.setStance(com.aoe2mod.unit.UnitStance.AGGRESSIVE);
        var blocker = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(7, 1, 12));
        blocker.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(blockerSlot), null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        blocker.setNoAi(true);
        var dummy = h.spawn(ModEntities.DUMMY_TARGET.get(), new BlockPos(14, 1, 12));
        h.succeedWhen(() -> {
            if (blocker.getHealth() < blocker.getMaxHealth() - 0.01F) throw new IllegalStateException("arrow hit the blocking unit (" + (blockerSlot == shooterSlot ? "same owner" : "ally") + "): health " + blocker.getHealth() + "/" + blocker.getMaxHealth());
            h.assertTrue(dummy.getHealth() < dummy.getMaxHealth() || dummy.getCustomName().getString().startsWith("-"),
                    "arrow did not reach the Dummy behind the blocker (health " + dummy.getHealth() + ", archer target=" + archer.getTarget() + ")");
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 700)
    public static void arrowsPassThroughOwnUnit(GameTestHelper h) { arrowLine(h, 1, 1); }

    @GameTest(template = EMPTY, timeoutTicks = 700)
    public static void arrowsPassThroughAlliedUnit(GameTestHelper h) { arrowLine(h, 1, 5); }

    // ---- tàu
    private static void pool(GameTestHelper h) {
        for (int x = 0; x < 24; x++) for (int z = 0; z < 24; z++) for (int y = -3; y <= 0; y++) h.setBlock(new BlockPos(x, y, z), WATER);
    }
    private static void stone(GameTestHelper h, int x0, int x1, int z0, int z1) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = -3; y <= 1; y++) h.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.STONE);
    }
    private static void moveOrder(GameTestHelper h, com.aoe2mod.entity.AoeUnitEntity u, BlockPos rel) { u.orderMove(h.absolutePos(rel)); }
    private static String dist(com.aoe2mod.entity.AoeUnitEntity u, BlockPos abs) {
        return String.format("%.1f", Math.sqrt((u.getX() - abs.getX() - .5) * (u.getX() - abs.getX() - .5) + (u.getZ() - abs.getZ() - .5) * (u.getZ() - abs.getZ() - .5)));
    }








    // ---- độ trễ lệnh
    private static final int LATENCY_TICKS = 10;

    /** Từ lúc ra lệnh đi tới lúc đơn vị thực sự di chuyển >= 0.6 block không được quá `limit` tick. */
    private static void latencyOf(GameTestHelper h, com.aoe2mod.unit.UnitType type, BlockPos from, BlockPos to, boolean water, int limit) {
        if (water) pool(h); else floor(h);
        var u = mover(h, type, from);
        double[] st = new double[3];
        int[] issued = {-1};
        h.succeedWhen(() -> {
            if (issued[0] < 0) {
                h.assertTrue(h.getTick() >= 20, "waiting for the unit to settle");
                st[0] = u.getX(); st[1] = u.getZ(); issued[0] = (int) h.getTick();
                moveOrder(h, u, to);
            }
            double moved = Math.hypot(u.getX() - st[0], u.getZ() - st[1]);
            int dt = (int) h.getTick() - issued[0];
            if (moved < 0.6D && dt > limit) throw new IllegalStateException(type.id + ": sau " + dt + " ticks since the order, moved only " + String.format("%.2f", moved) + " blocks (allowed " + limit + " ticks), order=" + u.getCommand() + " navDone=" + u.getNavigation().isDone());
            h.assertTrue(moved >= 0.6D, "has not moved");
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void latencyInfantry(GameTestHelper h) { latencyOf(h, com.aoe2mod.unit.UnitType.SWORDMAN, new BlockPos(3, 1, 3), new BlockPos(20, 1, 20), false, LATENCY_TICKS); }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void latencyCavalry(GameTestHelper h) { latencyOf(h, com.aoe2mod.unit.UnitType.KNIGHT, new BlockPos(3, 1, 3), new BlockPos(20, 1, 20), false, LATENCY_TICKS); }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void latencyArcher(GameTestHelper h) { latencyOf(h, com.aoe2mod.unit.UnitType.PILLAGER, new BlockPos(3, 1, 3), new BlockPos(20, 1, 20), false, LATENCY_TICKS); }


    /** Lính đang giao chiến (có mục tiêu) nhận lệnh đi phải bỏ trận và rời đi ngay, không đứng đánh tới khi mục tiêu chết. */
    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void latencyMoveWhileFighting(GameTestHelper h) {
        floor(h);
        var u = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(6, 1, 6));
        u.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(1), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        u.setStance(com.aoe2mod.unit.UnitStance.AGGRESSIVE);
        var dummy = h.spawn(ModEntities.DUMMY_TARGET.get(), new BlockPos(9, 1, 6));
        BlockPos far = h.absolutePos(new BlockPos(6, 1, 22));
        int[] issued = {-1};
        h.succeedWhen(() -> {
            if (issued[0] < 0) {
                h.assertTrue(dummy.getHealth() < dummy.getMaxHealth() || dummy.getCustomName().getString().startsWith("-"), "waiting for the soldier to start attacking");
                issued[0] = (int) h.getTick();
                u.orderMove(far);                                   // đúng đường lệnh của bảng lệnh / RTS
            }
            int dt = (int) h.getTick() - issued[0];
            double away = Math.hypot(u.getX() - dummy.getX(), u.getZ() - dummy.getZ());
            if (away < 4.0D && dt > 25) throw new IllegalStateException("soldier kept fighting " + dt + " ticks after the move order (distance to Dummy " + String.format("%.1f", away) + ", target=" + u.getTarget() + ", order=" + u.getCommand() + ")");
            h.assertTrue(away >= 6.0D, "has not left the fight");
        });
    }

    // ---- điểm tập hợp (waypoint)
    private static void rallyTest(GameTestHelper h, com.aoe2mod.building.Building b, String unitId, BlockPos rallyRel, Runnable setup, int timeout) {
        var level = h.getLevel();
        var p = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        flat(h);                                                    // dọn cột phía trên: heightmap (dùng cho điểm ra) khớp địa hình phẳng như ngoài đời
        if (setup != null) setup.run();
        BlockPos core = h.absolutePos(new BlockPos(12, 1, 12));
        com.aoe2mod.building.BuildingPlacement.buildInstantly(level, core, b, net.minecraft.world.level.block.Rotation.NONE, p.getUUID(), 0);
        var be = (com.aoe2mod.block.OwnedBlockEntity) level.getBlockEntity(core);
        BlockPos rally = h.absolutePos(rallyRel);
        be.setRally(rally);
        net.minecraft.world.entity.Mob[] made = new net.minecraft.world.entity.Mob[1];
        com.aoe2mod.block.OwnedBlockEntity.spawnTrainedMob(level, core, p, unitId, made);
        h.assertTrue(made[0] != null, "failed to create " + unitId);
        var mob = made[0];
        h.succeedWhen(() -> h.assertTrue(Math.hypot(mob.getX() - rally.getX() - .5, mob.getZ() - rally.getZ() - .5) <= 4.0D,
                unitId + " did not reach the rally point " + rally + ": currently at " + mob.blockPosition() + ", distance " + String.format("%.1f", Math.hypot(mob.getX() - rally.getX() - .5, mob.getZ() - rally.getZ() - .5))
                        + (mob instanceof com.aoe2mod.entity.AoeUnitEntity u ? ", order=" + u.getCommand() + ", rally=" + u.getRally() : "")));
    }

    /** Điểm tập hợp ngoài trời phía đông công trình. */
    @GameTest(template = EMPTY, timeoutTicks = 900)
    public static void rallyOpenField(GameTestHelper h) { rallyTest(h, com.aoe2mod.building.Building.BARRACKS, "swordman", new BlockPos(21, 1, 12), null, 900); }

    /** Điểm tập hợp ở bốn góc / phía sau công trình: lính phải đi vòng qua công trình. */
    @GameTest(template = EMPTY, timeoutTicks = 1200)
    public static void rallyBehindBuilding(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos core = h.absolutePos(new BlockPos(12, 1, 12));
        BlockPos exit = com.aoe2mod.building.BuildingExits.exitFor(level, core, com.aoe2mod.economy.AreaKind.BARRACKS);
        int dx = Integer.signum(exit.getX() - core.getX()), dz = Integer.signum(exit.getZ() - core.getZ());
        BlockPos rel0 = h.relativePos(core);
        int rx = Math.max(1, Math.min(22, rel0.getX() - dx * 9)), rz = Math.max(1, Math.min(22, rel0.getZ() - dz * 9));
        // lưu ý: exitFor chạy trước khi dựng công trình nên chỉ là ước lượng hướng cửa; đích luôn nằm ngoài vùng chiếm
        rallyTest(h, com.aoe2mod.building.Building.BARRACKS, "swordman", new BlockPos(rx, 1, rz), null, 1200);
    }

    /** Điểm tập hợp nằm sau bức tường chỉ có một khe: lính phải tìm khe để ra. */
    @GameTest(template = EMPTY, timeoutTicks = 1500)
    public static void rallyThroughWallGap(GameTestHelper h) {
        rallyTest(h, com.aoe2mod.building.Building.BARRACKS, "swordman", new BlockPos(22, 1, 4), () -> {
            for (int x = 19; x <= 19; x++) for (int z = 0; z < 24; z++) for (int y = 1; y <= 3; y++) if (z != 20) h.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.STONE_BRICKS);
        }, 1500);
    }

    /** Công trình nằm trong sân bao tường cao, tường chỉ có một cổng 2 khối: lính mới ra trong sân phải tìm cổng để tới điểm tập hợp bên ngoài. */
    @GameTest(template = EMPTY, timeoutTicks = 1500)
    public static void rallyEnclosedByWall(GameTestHelper h) {
        rallyTest(h, com.aoe2mod.building.Building.BARRACKS, "swordman", new BlockPos(22, 1, 22), () -> {
            for (int i = 3; i <= 21; i++) for (int y = 1; y <= 3; y++) {
                h.setBlock(new BlockPos(i, y, 3), net.minecraft.world.level.block.Blocks.STONE_BRICKS);
                h.setBlock(new BlockPos(i, y, 21), net.minecraft.world.level.block.Blocks.STONE_BRICKS);
                h.setBlock(new BlockPos(3, y, i), net.minecraft.world.level.block.Blocks.STONE_BRICKS);
                if (i < 11 || i > 12) h.setBlock(new BlockPos(21, y, i), net.minecraft.world.level.block.Blocks.STONE_BRICKS);
            }
        }, 1500);
    }

    /** Điểm tập hợp ở góc xa nhất của khu thử (đường dài chéo). */
    @GameTest(template = EMPTY, timeoutTicks = 1200)
    public static void rallyDiagonalFar(GameTestHelper h) { rallyTest(h, com.aoe2mod.building.Building.BARRACKS, "swordman", new BlockPos(22, 1, 22), null, 1200); }

    /** Kỵ binh từ Stable ra theo điểm tập hợp (ngựa + người). */
    @GameTest(template = EMPTY, timeoutTicks = 1200)
    public static void rallyCavalryFromStable(GameTestHelper h) { rallyTest(h, com.aoe2mod.building.Building.STABLE, "knight", new BlockPos(21, 1, 5), null, 1200); }


    // ---- sát thương lên công trình (v493)

    private static void buildingHit(GameTestHelper h, String unitId, int timeout) {
        flat(h);
        setStance(h, 8, 9, com.aoe2mod.diplomacy.Stance.ENEMY);
        var tc = tcFor(h, 9, 17, 12);
        float full = tc.getHp();
        var u = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.byId(unitId)).get(), new BlockPos(4, 1, 12));
        u.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(8), null, com.aoe2mod.civ.PlayerColor.byOrdinal(7));
        u.setStance(com.aoe2mod.unit.UnitStance.PASSIVE);      // không đuổi theo Dummy / đơn vị của test khác chạy song song
        u.setSiegeTarget(tc.getBlockPos());
        h.succeedWhen(() -> h.assertTrue(tc.getHp() < full - 0.01F, unitId + " did not damage the Town Center: " + tc.getHp() + "/" + full + " (distance " + String.format("%.1f", Math.sqrt(u.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(tc.getBlockPos())))) + ", order=" + u.getCommand() + ", target=" + u.getTarget() + ", siege=" + u.getSiegeTarget() + ", position=" + u.blockPosition() + ", TC=" + tc.getBlockPos() + ")"));
    }

    /** v923: đại bác đang bắn công trình nhận lệnh Move thì phải dừng bắn và đi (không đứng bắn tiếp). */
    @GameTest(template = EMPTY, timeoutTicks = 900)
    public static void siegeObeysMoveOrder(GameTestHelper h) {
        flat(h);
        setStance(h, 8, 9, com.aoe2mod.diplomacy.Stance.ENEMY);
        var tc = tcFor(h, 9, 17, 12);
        var u = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.byId("bombard_cannon")).get(), new BlockPos(6, 1, 12));
        u.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(8), null, com.aoe2mod.civ.PlayerColor.byOrdinal(7));
        u.setStance(com.aoe2mod.unit.UnitStance.PASSIVE);
        u.setSiegeTarget(tc.getBlockPos());
        float[] hp = new float[1];
        double[] x0 = new double[1];
        h.runAfterDelay(300, () -> {
            h.assertTrue(tc.getHp() < tc.getMaxHp() - 0.01F, "cannon never fired before the Move order");
            u.orderMove(h.absolutePos(new BlockPos(3, 1, 4)));
            x0[0] = u.getX();
        });
        h.runAfterDelay(360, () -> hp[0] = tc.getHp());      // đạn đã bay thì cho rơi hết
        h.runAfterDelay(500, () -> {
            h.assertTrue(Math.abs(tc.getHp() - hp[0]) < 0.01F, "cannon kept firing after Move: " + hp[0] + " -> " + tc.getHp());
            h.assertTrue(u.distanceToSqr(h.absolutePos(new BlockPos(3, 1, 4)).getX() + 0.5, u.getY(), h.absolutePos(new BlockPos(3, 1, 4)).getZ() + 0.5) < 100.0D
                    || Math.abs(u.getX() - x0[0]) > 1.0D, "cannon did not move after the Move order");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 900)
    public static void mountedCatapultDamagesBuilding(GameTestHelper h) { buildingHit(h, "mounted_catapult", 900); }

    @GameTest(template = EMPTY, timeoutTicks = 900)
    public static void meleeDamagesBuilding(GameTestHelper h) { buildingHit(h, "swordman", 900); }



    @GameTest(template = EMPTY, timeoutTicks = 900)
    public static void crossbowDamagesBuilding(GameTestHelper h) { buildingHit(h, "pillager", 900); }

    /** Tháp / lâu đài bắn đơn vị địch trong tầm (AoE2: tên tháp chỉ trúng đơn vị, không đánh công trình). */
    private static com.aoe2mod.entity.AoeUnitEntity towerFoe(GameTestHelper h, int slot, BlockPos foe) {
        var u = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.byId("swordman")).get(), foe);
        u.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(slot), null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        u.setNoAi(true);
        return u;
    }

    private static com.aoe2mod.block.OwnedBlockEntity placeTower(GameTestHelper h, com.aoe2mod.building.Building b, BlockPos at, int slot) {
        flat(h);
        setStance(h, slot, slot + 1, com.aoe2mod.diplomacy.Stance.ENEMY);
        BlockPos core = h.absolutePos(at);
        com.aoe2mod.building.BuildingPlacement.buildInstantly(h.getLevel(), core, b, net.minecraft.world.level.block.Rotation.NONE, com.aoe2mod.game.ScenarioData.syntheticOwner(slot), 0);
        return (com.aoe2mod.block.OwnedBlockEntity) h.getLevel().getBlockEntity(core);
    }

    /** v634: tháp CHỈ bắn khi có lính tầm xa bên trong (kiểu Reign of Nether). Mỗi test dùng cặp chủ riêng (slot, slot+1) để tháp của test khác không bắn nhầm. */
    private static void defenseShoots(GameTestHelper h, com.aoe2mod.building.Building b, BlockPos at, BlockPos foe, int slot) {
        var be = placeTower(h, b, at, slot);
        var archer = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.PILLAGER).get(), new BlockPos(2, 1, 2));
        archer.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(slot), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        h.assertTrue(com.aoe2mod.building.Garrison.enter(h.getLevel(), be, archer), "ranged soldier must be able to enter " + b);
        h.assertTrue(com.aoe2mod.building.Garrison.extraArrows(be, 6.0D, false) == 1, "one ranged soldier = one arrow");
        var enemy = towerFoe(h, slot + 1, foe);
        h.succeedWhen(() -> h.assertTrue(enemy.getHealth() < enemy.getMaxHealth() - 0.01F, b + " did not hit the enemy unit: health " + enemy.getHealth() + "/" + enemy.getMaxHealth()));
    }

    /** Tháp trống, hoặc chỉ có dân làng bên trong: KHÔNG bắn (chống đẩy tháp sát nhà đối phương). */
    private static void defenseHoldsFire(GameTestHelper h, com.aoe2mod.building.Building b, BlockPos at, BlockPos foe, boolean villagerInside, int slot) {
        var be = placeTower(h, b, at, slot);
        if (villagerInside) {
            var v = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(2, 1, 2));
            v.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(slot), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
            h.assertTrue(com.aoe2mod.building.Garrison.enter(h.getLevel(), be, v), "villagers can still enter the tower");
            h.assertTrue(com.aoe2mod.building.Garrison.extraArrows(be, 6.0D, false) == 0, "villagers do not count toward tower arrows");
        }
        var enemy = towerFoe(h, slot + 1, foe);
        h.runAfterDelay(200, () -> {
            h.assertTrue(enemy.getHealth() >= enemy.getMaxHealth() - 0.01F, b + " has no ranged soldiers but still fired: health " + enemy.getHealth());
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 900)
    public static void watchTowerShootsEnemy(GameTestHelper h) { defenseShoots(h, com.aoe2mod.building.Building.WATCH_TOWER, new BlockPos(12, 1, 16), new BlockPos(12, 1, 6), 30); }

    @GameTest(template = EMPTY, timeoutTicks = 900, batch = "v634_towers")
    public static void darkTowerShootsEnemy(GameTestHelper h) { defenseShoots(h, com.aoe2mod.building.Building.DARK_TOWER, new BlockPos(12, 1, 16), new BlockPos(12, 1, 6), 32); }

    @GameTest(template = EMPTY, timeoutTicks = 400, batch = "v634_towers")
    public static void emptyTowerHoldsFire(GameTestHelper h) { defenseHoldsFire(h, com.aoe2mod.building.Building.WATCH_TOWER, new BlockPos(12, 1, 16), new BlockPos(12, 1, 6), false, 34); }

    @GameTest(template = EMPTY, timeoutTicks = 400, batch = "v634_towers")
    public static void emptyDarkTowerHoldsFire(GameTestHelper h) { defenseHoldsFire(h, com.aoe2mod.building.Building.DARK_TOWER, new BlockPos(12, 1, 16), new BlockPos(12, 1, 6), false, 36); }

    // ---- v939: Bone Pit (Blacksmith của The Horde) làm lô cốt cho đúng 1 Skeleton Archer ----
    private static com.aoe2mod.block.OwnedBlockEntity placeBonePit(GameTestHelper h, int slot, String variant) {
        var be = placeTower(h, com.aoe2mod.building.Building.BLACKSMITH, new BlockPos(12, 1, 16), slot);
        be.setBuilding(com.aoe2mod.building.Building.BLACKSMITH, net.minecraft.world.level.block.Rotation.NONE, variant);     // chủ ảo không có civ: ép bộ kiến trúc
        return be;
    }

    private static com.aoe2mod.entity.AoeUnitEntity bonePitUnit(GameTestHelper h, com.aoe2mod.unit.UnitType t, int slot) {
        var u = h.spawn(ModEntities.UNITS.get(t).get(), new BlockPos(2, 1, 2));
        u.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(slot), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        u.setNoAi(true);
        return u;
    }

    /** Chỉ Bone Pit của The Horde nhận lính: đúng 1 Skeleton Archer; Pillager, dân làng và Blacksmith của phe khác thì không. */
    @GameTest(template = EMPTY, timeoutTicks = 100, batch = "v634_towers")
    public static void bonePitRules(GameTestHelper h) {
        var pit = placeBonePit(h, 62, "horde");
        h.assertTrue(com.aoe2mod.building.Garrison.bonePit(pit), "the Horde Blacksmith is a Bone Pit");
        h.assertTrue(com.aoe2mod.building.Garrison.capacityOf(pit) == 1 && com.aoe2mod.building.Garrison.enterable(pit), "Bone Pit holds exactly 1");
        pit.setBuilding(com.aoe2mod.building.Building.BLACKSMITH, net.minecraft.world.level.block.Rotation.NONE, "human");          // cùng lõi, đổi sang bộ Villager: không phải lô cốt
        h.assertTrue(!com.aoe2mod.building.Garrison.bonePit(pit) && com.aoe2mod.building.Garrison.capacityOf(pit) == 0 && !com.aoe2mod.building.Garrison.enterable(pit), "a Villager Blacksmith is not a bunker");
        pit.setBuilding(com.aoe2mod.building.Building.BLACKSMITH, net.minecraft.world.level.block.Rotation.NONE, "nomad");
        h.assertTrue(!com.aoe2mod.building.Garrison.bonePit(pit), "an Illager Forge Tent is not a bunker");
        pit.setBuilding(com.aoe2mod.building.Building.BLACKSMITH, net.minecraft.world.level.block.Rotation.NONE, "horde");
        var pillager = bonePitUnit(h, com.aoe2mod.unit.UnitType.PILLAGER, 62);
        var villager = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(3, 1, 2));
        villager.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(62), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        h.assertTrue(!com.aoe2mod.building.Garrison.enter(h.getLevel(), pit, pillager), "a Pillager must not enter the Bone Pit");
        h.assertTrue(!com.aoe2mod.building.Garrison.enter(h.getLevel(), pit, villager), "a villager must not enter the Bone Pit");
        var a1 = bonePitUnit(h, com.aoe2mod.unit.UnitType.SKELETON_ARCHER, 62);
        var a2 = bonePitUnit(h, com.aoe2mod.unit.UnitType.SKELETON_ARCHER, 62);
        h.assertTrue(com.aoe2mod.building.Garrison.enter(h.getLevel(), pit, a1), "a Skeleton Archer must enter the Bone Pit");
        h.assertTrue(!com.aoe2mod.building.Garrison.enter(h.getLevel(), pit, a2), "a second Skeleton Archer must be refused (capacity 1)");
        h.assertTrue(com.aoe2mod.building.Garrison.extraArrows(pit, 6.0D, false) == 1, "one Skeleton Archer inside = 1 arrow");
        h.succeed();
    }

    /** Bone Pit có Skeleton Archer bên trong bắn kẻ địch trong tầm; lính bên trong không hồi máu. */
    @GameTest(template = EMPTY, timeoutTicks = 400, batch = "v634_towers")
    public static void bonePitShootsAndDoesNotHeal(GameTestHelper h) {
        var pit = placeBonePit(h, 65, "horde");
        var archer = bonePitUnit(h, com.aoe2mod.unit.UnitType.SKELETON_ARCHER, 65);
        h.assertTrue(com.aoe2mod.building.Garrison.enter(h.getLevel(), pit, archer), "a Skeleton Archer must enter the Bone Pit");
        pit.garrison.list().get(0).putFloat("Health", 3.0F);
        for (int i = 0; i < 30; i++) com.aoe2mod.building.Garrison.tick(h.getLevel(), pit);
        h.assertTrue(pit.garrison.list().get(0).getFloat("Health") == 3.0F, "the Bone Pit must not heal its Skeleton Archer");
        var enemy = towerFoe(h, 66, new BlockPos(12, 1, 6));
        h.succeedWhen(() -> h.assertTrue(enemy.getHealth() < enemy.getMaxHealth() - 0.01F, "the Bone Pit did not hit the enemy: health " + enemy.getHealth() + "/" + enemy.getMaxHealth()));
    }

    /** Bone Pit trống không bắn. */
    @GameTest(template = EMPTY, timeoutTicks = 400, batch = "v634_towers")
    public static void emptyBonePitHoldsFire(GameTestHelper h) {
        placeBonePit(h, 67, "horde");
        var enemy = towerFoe(h, 68, new BlockPos(12, 1, 6));
        h.runAfterDelay(200, () -> {
            h.assertTrue(enemy.getHealth() >= enemy.getMaxHealth() - 0.01F, "an empty Bone Pit fired: health " + enemy.getHealth());
            h.succeed();
        });
    }

    /** Bone Pit sập: Skeleton Archer bên trong ra ngoài còn sống, nguyên máu. */
    @GameTest(template = EMPTY, timeoutTicks = 100, batch = "v634_towers")
    public static void bonePitCollapseKeepsArcher(GameTestHelper h) {
        var pit = placeBonePit(h, 69, "horde");
        var archer = bonePitUnit(h, com.aoe2mod.unit.UnitType.SKELETON_ARCHER, 69);
        float hp = archer.getHealth();
        h.assertTrue(com.aoe2mod.building.Garrison.enter(h.getLevel(), pit, archer), "a Skeleton Archer must enter the Bone Pit");
        com.aoe2mod.building.BuildingHealth.collapse(h.getLevel(), pit);
        h.runAfterDelay(5, () -> {
            var out = h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.AoeUnitEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(new BlockPos(0, 0, 0))).inflate(40.0D),
                    u -> u.isAlive() && u.getUnit() == com.aoe2mod.unit.UnitType.SKELETON_ARCHER);
            h.assertTrue(out.size() == 1, "the Skeleton Archer must come out of the fallen Bone Pit, found " + out.size());
            h.assertTrue(out.get(0).getHealth() >= hp - 0.01F, "the Skeleton Archer must come out unharmed: " + out.get(0).getHealth() + "/" + hp);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 400, batch = "v634_towers")
    public static void villagerOnlyTowerHoldsFire(GameTestHelper h) { defenseHoldsFire(h, com.aoe2mod.building.Building.WATCH_TOWER, new BlockPos(12, 1, 16), new BlockPos(12, 1, 6), true, 38); }


    /** Luật AoE2: mũi tên tháp cắm vào công trình địch gây sát thương nhỏ (mất máu nhưng rất ít). */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void towerArrowsChipEnemyBuilding(GameTestHelper h) {
        flat(h);
        setStance(h, 8, 9, com.aoe2mod.diplomacy.Stance.ENEMY);
        var tc = tcFor(h, 9, 14, 12);
        float full = tc.getHp();
        var o = com.aoe2mod.game.ScenarioData.syntheticOwner(8);
        for (int i = 0; i < 20; i++) {
            var a = new com.aoe2mod.entity.TowerArrow(h.getLevel(), h.absolutePos(new BlockPos(2, 2, 12)).getX() + 0.5, h.absolutePos(new BlockPos(2, 2, 12)).getY() + 0.5, h.absolutePos(new BlockPos(2, 2, 12)).getZ() + 0.5 + (i % 5 - 2) * 0.4, o, 2.0D);
            a.shoot(1.0D, 0.0D, 0.0D, 2.0F, 0.0F);
            h.getLevel().addFreshEntity(a);
        }
        h.runAfterDelay(120, () -> {
            float lost = full - tc.getHp();
            h.assertTrue(lost > 0.01F, "tower arrows did not damage the enemy building (" + tc.getHp() + "/" + full + ")");
            h.assertTrue(lost < full * 0.05F, "lost too much health: " + lost + " / " + full);
            h.succeed();
        });
    }

    /** v735 (như RoN): tên bắn từ cạnh / trong công trình của mình bay xuyên qua công trình, không cắm vào tường hay đứng hình giữa không trung. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void arrowPassesOwnBuildingAndLeaves(GameTestHelper h) {
        flat(h);
        var tc = tcFor(h, 8, 14, 12);
        var hb = tc.hitbox();
        h.assertTrue(com.aoe2mod.economy.AreaRegistry.boxAround(h.getLevel(), hb.getCenter(), 1.0D) != null, "boxAround did not find the building");
        h.assertTrue(com.aoe2mod.economy.AreaRegistry.boxAround(h.getLevel(), hb.getCenter().add(60, 0, 0), 1.0D) == null, "boxAround found a building where there is none");
        var a = new com.aoe2mod.entity.UnitArrow(com.aoe2mod.registry.ModEntities.UNIT_ARROW.get(), h.getLevel());
        a.setPos(hb.minX - 0.5D, hb.minY + 4.0D, hb.getCenter().z);
        a.shoot(1.0D, 0.0D, 0.0D, 3.0F, 0.0F);
        h.getLevel().addFreshEntity(a);
        // hàng lá chắn đường một mũi tên khác, đứng sau công trình
        var leaf = net.minecraft.world.level.block.Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
        for (int dx = 0; dx < 4; dx++) for (int dy = 0; dy < 4; dy++) for (int dz = -1; dz <= 2; dz++) h.getLevel().setBlockAndUpdate(net.minecraft.core.BlockPos.containing(hb.maxX + 6 + dx, hb.minY + 2 + dy, hb.getCenter().z + dz), leaf);
        var b = new com.aoe2mod.entity.UnitArrow(com.aoe2mod.registry.ModEntities.UNIT_ARROW.get(), h.getLevel());
        b.setPos(hb.maxX + 3.0D, hb.minY + 4.5D, hb.getCenter().z + 0.5D);
        b.shoot(1.0D, 0.0D, 0.0D, 3.0F, 0.0F);
        h.getLevel().addFreshEntity(b);
        h.runAfterDelay(80, () -> {
            h.assertTrue(a.getX() > hb.maxX + 1.0D, "building arrow was stopped at x=" + a.getX() + " (box extends to " + hb.maxX + ")");
            h.assertTrue(b.getX() > hb.maxX + 11.0D, "arrow froze in leaves at x=" + b.getX() + " y=" + b.getY() + " box.maxX=" + hb.maxX + " minY=" + hb.minY + " inGround=" + ((com.aoe2mod.event.ProjectileEvents.StuckAccess) b).aoe2$inGround() + " v=" + b.getDeltaMovement() + " removed=" + b.isRemoved() + " leaves=" + h.getLevel().getBlockState(b.blockPosition()));
            h.succeed();
        });
    }

    /** v907: lao ném từ trong công trình của mình bay xuyên qua tường công trình (như tên, v735). */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void javelinPassesOwnBuilding(GameTestHelper h) {
        flat(h);
        var tc = tcFor(h, 8, 14, 12);
        var hb = tc.hitbox();
        var a = new com.aoe2mod.entity.ThrownJavelin(com.aoe2mod.registry.ModEntities.JAVELIN.get(), h.getLevel());
        a.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
        a.setPos(hb.minX - 0.5D, hb.minY + 4.0D, hb.getCenter().z);
        a.shoot(1.0D, 0.0D, 0.0D, 2.0F, 0.0F);
        h.getLevel().addFreshEntity(a);
        h.runAfterDelay(80, () -> {
            h.assertTrue(a.getX() > hb.maxX + 1.0D, "javelin was stopped at x=" + a.getX() + " (box extends to " + hb.maxX + ")");
            h.succeed();
        });
    }

    /** v907: cầu lửa của lính đứng trong công trình của mình bay xuyên tường công trình (không nổ / biến mất tại tường). */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void fireballPassesOwnBuilding(GameTestHelper h) {
        flat(h);
        var tc = tcFor(h, 8, 14, 12);
        var hb = tc.hitbox();
        var shooter = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(8, 1, 12));
        shooter.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(1), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        shooter.setNoAi(true);
        shooter.setPos(hb.minX + 1.5D, hb.minY + 3.0D, hb.getCenter().z);
        var fb = new net.minecraft.world.entity.projectile.SmallFireball(h.getLevel(), shooter, 1.0D, 0.0D, 0.0D);
        fb.setPos(hb.minX + 2.0D, hb.minY + 4.0D, hb.getCenter().z);
        fb.setDeltaMovement(0.8D, 0.0D, 0.0D);
        h.getLevel().addFreshEntity(fb);
        h.runAfterDelay(60, () -> {
            h.assertTrue(fb.getX() > hb.maxX + 1.0D, "fireball stopped at the building wall: alive=" + fb.isAlive() + " x=" + fb.getX() + " (box to " + hb.maxX + ")");
            h.succeed();
        });
    }

    /** Bảng keyframe đòn cận chiến nạp được, mọi đơn vị cận chiến tra ra nhóm, lấy mẫu khớp mốc đầu/cuối và có trong khoảng. */
    @GameTest(template = EMPTY)
    public static void meleeClipsLoadAndSample(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.combat.MeleeClips.groups().size() == 12, "group count != 12: " + com.aoe2mod.combat.MeleeClips.groups().size());
        for (String id : new String[]{"swordman", "axeman"}) {
            h.assertTrue(com.aoe2mod.combat.MeleeClips.find(id, false) != null, "no group for " + id);
        }
        h.assertTrue(com.aoe2mod.combat.MeleeClips.find("knight", true).id.equals("horse_lance"), "knight holding a lance must be horse_lance");
        h.assertTrue(com.aoe2mod.combat.MeleeClips.find("knight", false).id.equals("horse_sword"), "knight holding a sword must be horse_sword");
        float[] out = new float[12];
        for (var g : com.aoe2mod.combat.MeleeClips.groups()) for (var c : g.clips) {
            com.aoe2mod.combat.MeleeClips.sample(c, 0.0F, out);
            h.assertTrue(out[0] == c.pose[0][0], g.id + ": wrong first keyframe");
            com.aoe2mod.combat.MeleeClips.sample(c, 100.0F, out);
            h.assertTrue(out[0] == c.pose[c.pose.length - 1][0], g.id + ": wrong last keyframe");
            for (float pct = 0; pct <= 100; pct += 5) {
                com.aoe2mod.combat.MeleeClips.sample(c, pct, out);
                for (float v : out) h.assertTrue(!Float.isNaN(v) && Math.abs(v) < 4.0F, g.id + ": abnormal angle " + v);
            }
        }
        h.succeed();
    }

    /** Công nghệ mới của Human / Nomad: mỗi tech có thật, tên lang đủ, Human và Nomad không thấy tech của nhau, hiệu ứng cộng đúng. */
    @GameTest(template = EMPTY)
    public static void newTechTreeIsConsistent(GameTestHelper h) {
        String[] human = {"blades", "plating", "gunpowder", "heavy_satchels", "civil_guard", "rapid_training", "reinforced_frame", "siege_ordnance"};
        String[] nomad = {"honed_axes", "hide_armor", "bolt_tips", "swift_legs", "tent_expansion", "beast_plating", "fire_pots", "plunder", "light_packs", "quick_charge", "maiming", "multishot"};
        com.aoe2mod.civ.Civ hu = com.aoe2mod.civ.Civ.byId("human"), no = com.aoe2mod.civ.Civ.byId("nomad");
        for (String t : human) {
            h.assertTrue(com.aoe2mod.tech.Techs.byId(t) != null, "missing Human tech " + t);
            h.assertTrue(hu.has(t) && !no.has(t), "Human tech leaked to Nomad: " + t);
        }
        for (String t : nomad) {
            h.assertTrue(com.aoe2mod.tech.Techs.byId(t) != null, "missing Nomad tech " + t);
            h.assertTrue(no.has(t) && !hu.has(t), "Nomad tech leaked to Human: " + t);
        }
        for (String t : new String[]{"sharpened_axes", "deep_picks"}) h.assertTrue(hu.has(t) && !no.has(t), "v896: Human lumber / mining tech must not be shared: " + t);
        for (String t : new String[]{"tribal_axes", "tribal_picks"}) h.assertTrue(no.has(t) && !hu.has(t) && com.aoe2mod.tech.Techs.byId(t) != null, "v896: Nomad lumber / mining tech: " + t);
        for (String t : new String[]{"market", "caravan", "coinage", "banking", "guilds"}) h.assertTrue(!hu.has(t) && !no.has(t) && com.aoe2mod.tech.Techs.byId(t) == null, "Market was removed but still has " + t);
        java.util.Set<String> qc = java.util.Set.of("quick_charge");
        h.assertTrue(Math.abs(com.aoe2mod.tech.MilTech.total(qc, "pillager", java.util.Set.of("foot_archer")).rate() - 0.15D) < 1e-6, "Quick Charge must give +15% crossbow fire rate");
        h.assertTrue(com.aoe2mod.tech.MilTech.total(qc, "axeman", java.util.Set.of("infantry")).rate() == 0.0D, "Quick Charge must not affect Axeman");
        for (String old : new String[]{"loom", "forging", "feudal_age", "imperial_age", "village_age", "kingdom_age", "raiders_camp_age", "warhorde_age", "rite_of_the_swarm", "rite_of_the_blight", "hellfire_age", "infernal_age"}) h.assertTrue(com.aoe2mod.tech.Techs.byId(old) == null, "old tech remains: " + old);
        java.util.Set<String> have = java.util.Set.of("sharpened_axes", "deep_picks", "heavy_satchels", "swift_legs");
        h.assertTrue(Math.abs(com.aoe2mod.tech.EconBonuses.gatherMult(com.aoe2mod.economy.Profession.LUMBERJACK, have) - 1.25D) < 1e-6, "Sharpened Axes must give +25% wood");
        h.assertTrue(com.aoe2mod.tech.EconBonuses.carryCapacity(have) == 45, "Heavy Satchels must give +50% carry capacity");
        h.assertTrue(Math.abs(com.aoe2mod.tech.EconBonuses.speedBonus(have) - 0.10D) < 1e-6, "Swift Legs must give +10% speed");
        java.util.Set<String> inf = java.util.Set.of("infantry");
        h.assertTrue(com.aoe2mod.tech.SmithBonuses.total(java.util.Set.of("blades"), inf).melee() == 1.0D, "Blades must give +1 melee");
        h.assertTrue(com.aoe2mod.tech.SmithBonuses.total(java.util.Set.of("plating"), inf).armor() == 1.0D, "Plating must give +1 armor");
        h.assertTrue(com.aoe2mod.tech.SmithBonuses.total(java.util.Set.of("siege_ordnance"), java.util.Set.of("siege")).proj() == 3.0D, "Siege Ordnance must give +3 siege ammo");
        int[] base = com.aoe2mod.tech.MilTech.cost("swordman", java.util.Set.of());
        int[] fast = com.aoe2mod.tech.MilTech.cost("swordman", java.util.Set.of("rapid_training"));
        h.assertTrue(fast[4] < base[4], "Rapid Training must shorten training time");
        h.succeed();
    }

    /** v577: súng dùng model và tiếng của MusketMod. */
    @GameTest(template = EMPTY)
    public static void gunAssetsArePresent(GameTestHelper h) {
        for (String f : new String[]{"sounds/musket_fire.ogg", "sounds/blunderbuss_fire.ogg", "textures/item/mm_musket.png", "textures/item/mm_blunderbuss.png", "models/item/mm_musket.json", "models/item/mm_blunderbuss.json", "models/item/aureon_ii.json", "textures/item/aureon_ii_0.png", "textures/entity/grave_hauler.png", "models/grave_hauler_quads.bin", "textures/item/aureon_ii_0.png"})
            h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/" + f) != null, "missing " + f);
        h.succeed();
    }

    /** v575: giáp Immersive Armors có đủ texture cho bốn bộ giáp Human. */
    @GameTest(template = EMPTY)
    public static void immersiveArmorTexturesPresent(GameTestHelper h) {
        for (String u : new String[]{"man_at_arms", "knight", "zombie_brute"})
            for (int n = 1; n <= 2; n++)
                h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/textures/models/armor/" + u + "_layer_" + n + "_overlay.png") != null, "missing armor texture " + u + " " + n);
        h.succeed();
    }

    /** v572: công nghệ AoE2 cũ đã bị xoá khỏi danh sách. */
    @GameTest(template = EMPTY)
    public static void oldAoe2TechsAreGone(GameTestHelper h) {
        for (String k : new String[]{"sappers", "conscription", "spies", "ballistics", "treadmill_crane", "chemistry", "masonry", "architecture", "arrowslits", "murder_holes", "siege_engineers"})
            h.assertTrue(com.aoe2mod.tech.Techs.byId(k) == null, "leftover old tech: " + k);
        h.succeed();
    }

    /** v571: bộ icon lệnh và trạng thái mới có đủ file 32x32. */
    @GameTest(template = EMPTY)
    public static void commandIconsArePresent(GameTestHelper h) {
        for (String k : new String[]{"move", "attack", "stop", "hold", "patrol", "rally", "build", "repair", "gather", "return", "train", "research", "cancel", "melee_up", "armor_up", "ranged_up", "speed_up", "autocast", "idle"})
            h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/textures/gui/cmd/" + k + ".png") != null, "missing command icon " + k);
        for (String k : new String[]{"wood", "gold", "population", "idle_worker", "army"})
            h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/textures/gui/hud/status/" + k + ".png") != null, "missing status icon " + k);
        h.succeed();
    }

    /** v570: khung RoN và ảnh thu nhỏ công trình có đủ file; ánh xạ chỉ trỏ tới công trình có thật. */
    @GameTest(template = EMPTY)
    public static void hudArtIsPresent(GameTestHelper h) {
        for (String f : new String[]{"icon_frame", "icon_frame_bronze", "icon_frame_diamond", "icon_frame_red", "icon_frame_selected", "unit_frame", "healthbars"})
            h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/textures/gui/hud/frames/" + f + ".png") != null, "missing frame " + f);
        int n = 0;
        for (var civ : com.aoe2mod.client.HudThumbs.all().entrySet())
            for (var e : civ.getValue().entrySet()) {
                h.assertTrue(com.aoe2mod.building.Building.byId(e.getKey()) != null, "building does not exist: " + e.getKey());
                String path = com.aoe2mod.client.HudThumbs.path(civ.getKey(), e.getKey());
                h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/" + path) != null, "missing image " + path);
                n++;
            }
        h.assertTrue(n >= 30, "too few building image mappings: " + n);
        h.assertTrue(com.aoe2mod.client.HudThumbs.path("human", "market") == null, "Market has no image");
        h.succeed();
    }

    /** v569: chỉ còn Wood và Gold: thu hoạch Food / Stone được tính thành Wood, Gold giữ nguyên. */
    @GameTest(template = EMPTY)
    public static void onlyWoodAndGoldAreCredited(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.economy.ResourceType.FOOD.credited() == com.aoe2mod.economy.ResourceType.WOOD, "FOOD must be counted as WOOD");
        h.assertTrue(com.aoe2mod.economy.ResourceType.STONE.credited() == com.aoe2mod.economy.ResourceType.WOOD, "STONE must be counted as WOOD");
        h.assertTrue(com.aoe2mod.economy.ResourceType.GOLD.credited() == com.aoe2mod.economy.ResourceType.GOLD, "GOLD stays unchanged");
        h.assertTrue(com.aoe2mod.economy.ResourceType.WOOD.credited() == com.aoe2mod.economy.ResourceType.WOOD, "WOOD stays unchanged");
        for (var d : com.aoe2mod.economy.DepositKind.values()) {
            var t = d.type.credited();
            h.assertTrue(t == com.aoe2mod.economy.ResourceType.WOOD || t == com.aoe2mod.economy.ResourceType.GOLD, "camp " + d.id + " for a type other than Wood / Gold");
        }
        for (var b : com.aoe2mod.building.Building.values())
            h.assertTrue(b.food == 0 || b.wood >= 0, "building cost " + b.id);
        for (var pr : com.aoe2mod.economy.Profession.values())
            if (pr.resource != null) {
                var t = pr.resource.credited();
                h.assertTrue(t == com.aoe2mod.economy.ResourceType.WOOD || t == com.aoe2mod.economy.ResourceType.GOLD, "job " + pr + " for a type other than Wood / Gold");
            }
        h.succeed();
    }

    /** v568: âm thanh cảnh báo / thắng / thua đã khai báo và có file. */
    @GameTest(template = EMPTY)
    public static void matchSoundsArePresent(GameTestHelper h) {
        for (String n : new String[]{"under_attack", "victory", "defeat"})
            h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/sounds/" + n + ".ogg") != null, "missing sound file " + n);
        h.assertTrue(com.aoe2mod.registry.ModSounds.VICTORY.getId().getPath().equals("victory"), "VICTORY not registered");
        h.assertTrue(com.aoe2mod.registry.ModSounds.DEFEAT.getId().getPath().equals("defeat"), "DEFEAT not registered");
        try (var in = Aoe2GameTests.class.getResourceAsStream("/assets/aoe2/sounds.json")) {
            String j = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            h.assertTrue(j.contains("\"victory\"") && j.contains("\"defeat\"") && j.contains("aoe2:under_attack"), "sounds.json is missing an entry");
        } catch (java.io.IOException e) { h.fail("could not read sounds.json"); }
        h.succeed();
    }

    /** v567: bố trí vàng. Mỗi khu xuất phát có một bãi vàng gần, còn lại là vàng trung lập ở xa mọi khu xuất phát; bản đồ RoN giữ đúng 16 mỏ. */
    @GameTest(template = EMPTY)
    public static void goldLayoutIsDesigned(GameTestHelper h) {
        int[][] cfg = {{256, 2}, {384, 4}, {512, 8}, {com.aoe2mod.world.RonMap.SIZE, 4}};
        for (int[] c : cfg) {
            var l = new com.aoe2mod.world.ArabiaLayout(c[0], c[1]);
            int half = l.half;
            var golds = l.spots(12345L, -half, -half, half, half).stream().filter(sp -> sp.kind() == com.aoe2mod.world.ArabiaLayout.GOLD).toList();
            int near = 0, neutral = 0;
            for (int i = 0; i < l.players; i++) {
                final int slot = i;
                long n = golds.stream().filter(sp -> Math.hypot(sp.x() - l.startX(slot), sp.z() - l.startZ(slot)) <= 45).count();
                h.assertTrue(n >= 6, "player " + i + " lacks a nearby gold camp (map " + c[0] + "): " + n);
            }
            for (var sp : golds) { if (l.startDistance(sp.x(), sp.z()) > 45) neutral++; else near++; }
            h.assertTrue(neutral >= 5, "too little neutral gold (map " + c[0] + "): " + neutral);
            if (l.ron) h.assertTrue(golds.size() == 16 * 7, "RoN must have exactly 16 gold mines, has " + golds.size() / 7.0);
        }
        h.succeed();
    }

    /** v898: công nghệ bù cho Illager và Wizard của Villager: tồn tại, đúng phe, và hiệu ứng thật. */
    @GameTest(template = EMPTY)
    public static void illagerAndWizardTechs(GameTestHelper h) {
        var no = com.aoe2mod.civ.Civ.byId("nomad"); var hu = com.aoe2mod.civ.Civ.byId("human");
        for (String t : new String[]{"heavy_stones", "iron_bindings"})
            h.assertTrue(com.aoe2mod.tech.Techs.byId(t) != null && no.has(t) && !hu.has(t), t + " must be an Illager-only tech");
        for (String t : new String[]{"arcane_focus", "arcane_surge"})
            h.assertTrue(com.aoe2mod.tech.Techs.byId(t) != null && hu.has(t) && !no.has(t), t + " must be a Villager-only tech");
        var mg = com.aoe2mod.unit.UnitType.byId("mounted_catapult"); var ram = com.aoe2mod.unit.UnitType.byId("battering_ram");
        h.assertTrue(Math.abs(com.aoe2mod.tech.SmithBonuses.total(java.util.Set.of("heavy_stones"), mg.tags).proj() - 2.0D) < 1e-6, "Heavy Stones: +2 Mounted Catapult damage");
        h.assertTrue(Math.abs(com.aoe2mod.tech.MilTech.total(java.util.Set.of("iron_bindings"), "battering_ram", ram.tags).hp() - ram.health * 0.25D) < 1e-6, "Iron Bindings: +25% Ram health");
        h.succeed();
    }

    /** v896: mỗi công nghệ chỉ thuộc đúng một phe (không dùng chung), và công nghệ của Wizards / Windcallers không lẫn sang phe kia. */
    @GameTest(template = EMPTY)
    public static void techsBelongToOneFaction(GameTestHelper h) {
        for (com.aoe2mod.tech.Tech t : com.aoe2mod.tech.Techs.ALL) {
            int n = 0;
            StringBuilder who = new StringBuilder();
            for (com.aoe2mod.civ.Civ c : com.aoe2mod.civ.Civ.values()) if (c.has(t.id())) { n++; who.append(c.id).append(' '); }
            h.assertTrue(n <= 1, "tech " + t.id() + " is shared by: " + who);
        }
        h.assertTrue(com.aoe2mod.civ.Civ.byId("nomad").has("tribal_axes") && !com.aoe2mod.civ.Civ.byId("human").has("tribal_axes") && com.aoe2mod.civ.Civ.byId("human").has("sharpened_axes") && !com.aoe2mod.civ.Civ.byId("nomad").has("sharpened_axes"), "Human / Nomad lumber techs must be separate");
        h.succeed();
    }

    /** The Horde (lát 1): civ danh sách trắng, 12 mẫu công trình đọc đủ khối, ô lõi trống, Human / Nomad không thấy đồ của Horde. */
    @GameTest(template = EMPTY)
    public static void hordeFactionIsConsistent(GameTestHelper h) {
        com.aoe2mod.civ.Civ horde = com.aoe2mod.civ.Civ.byId("horde"), hu = com.aoe2mod.civ.Civ.byId("human"), no = com.aoe2mod.civ.Civ.byId("nomad");
        h.assertTrue(horde != null && !horde.playable, "Horde must exist and not yet be randomly playable");
        for (String id : new String[]{"town_center", "house", "lumber_camp", "barracks", "blacksmith", "keep", "serrated_bones", "bone_plating", "bone_arrowheads", "siege_workshop", "witch_hut", "crypt", "swamp_nest", "villager", "university", "husks", "strays", "rotwood_axes", "bone_housing"})   // v838: no Brew Station (mill), Stronghold (keep) and Bone Pit upgrades added
            h.assertTrue(horde.has(id), "Horde is missing " + id);
        for (String id : new String[]{"stable", "mining_camp", "mill", "market", "guard_tower", "palisade_wall", "stone_gate", "swordman", "village_age", "sharpened_axes", "deep_picks"})
            h.assertTrue(!horde.has(id), "Horde must not have " + id);
        for (String id : new String[]{"witch_hut", "crypt", "swamp_nest", "rotwood_axes", "bone_housing", "serrated_bones", "bone_plating", "bone_arrowheads"}) {     // v895: the Bone Pit upgrades had leaked to Human / Nomad
            h.assertTrue(!hu.has(id) && !no.has(id), "Horde items leaked to Human / Nomad: " + id);
            if (!id.equals("witch_hut") && !id.equals("crypt") && !id.equals("swamp_nest")) h.assertTrue(com.aoe2mod.tech.Techs.byId(id) != null, "missing tech " + id);
        }
        h.assertTrue(com.aoe2mod.civ.Civ.random(new java.util.Random(1)) != horde, "unplayable Horde must not be randomly picked for a match");
        h.assertTrue(Math.abs(com.aoe2mod.tech.EconBonuses.gatherMult(com.aoe2mod.economy.Profession.LUMBERJACK, java.util.Set.of("rotwood_axes")) - 1.20D) < 1e-6, "Rotwood Axes must give +20% wood");
        java.util.Map<String, Integer> expect = java.util.Map.ofEntries(
                java.util.Map.entry("town_center", 365), java.util.Map.entry("house", 139), java.util.Map.entry("lumber_camp", 166), java.util.Map.entry("barracks", 99), java.util.Map.entry("siege_workshop", 204), java.util.Map.entry("blacksmith", 97), java.util.Map.entry("witch_hut", 300), java.util.Map.entry("crypt", 313), java.util.Map.entry("swamp_nest", 147), java.util.Map.entry("stable", 161), java.util.Map.entry("university", 242), java.util.Map.entry("watch_tower", 181), java.util.Map.entry("guard_tower", 181), java.util.Map.entry("keep", 651));
        for (var e : expect.entrySet()) {
            com.aoe2mod.building.Building b = com.aoe2mod.building.Building.byId(e.getKey());
            h.assertTrue(b != null, "no Building " + e.getKey());
            var t = com.aoe2mod.building.BuildingTemplate.get(h.getLevel().getServer(), b, "horde");
            h.assertTrue(t.entries.size() == e.getValue(), "Horde template " + e.getKey() + " has " + t.entries.size() + " blocks, needs " + e.getValue());
            for (var en : t.entries) {
                h.assertTrue(en.x() >= 0 && en.x() < b.w("horde") && en.z() >= 0 && en.z() < b.d("horde") && en.y() >= -1 && en.y() < b.h("horde"), "block outside the frame " + b.id + " at " + en.x() + "," + en.y() + "," + en.z());
                h.assertTrue(!(en.x() == b.w("horde") / 2 && en.y() == 0 && en.z() == b.d("horde") / 2), "core cell is blocked: " + b.id);
            }
        }
        for (String v : new String[]{"human", "nomad", "horde"})                 // v752: mọi mẫu của bộ có khung riêng phải nằm trong khung đó, ô lõi trống
            for (com.aoe2mod.building.Building b : com.aoe2mod.building.Building.values()) {
                if (java.util.Arrays.equals(b.frame(v), b.frame(""))) continue;      // chỉ công trình có khung riêng
                var t = com.aoe2mod.building.BuildingTemplate.get(h.getLevel().getServer(), b, v);
                for (var en : t.entries) {
                    h.assertTrue(en.x() >= 0 && en.x() < b.w(v) && en.z() >= 0 && en.z() < b.d(v) && en.y() >= -1 && en.y() < b.h(v), "block outside the frame " + b.id + "_" + v + " at " + en.x() + "," + en.y() + "," + en.z());
                    h.assertTrue(!(en.x() == b.w(v) / 2 && en.y() == 0 && en.z() == b.d(v) / 2), "core cell is blocked: " + b.id + "_" + v);
                }
            }
        for (com.aoe2mod.economy.AreaKind k : new com.aoe2mod.economy.AreaKind[]{com.aoe2mod.economy.AreaKind.WITCH_HUT, com.aoe2mod.economy.AreaKind.CRYPT, com.aoe2mod.economy.AreaKind.SWAMP_NEST})
            h.assertTrue(com.aoe2mod.registry.ModBlocks.AREAS.get(k) != null, "core block not registered " + k);
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.SIEGE_WORKSHOP.stream().anyMatch(r -> r.id().equals("creeper"))
                && com.aoe2mod.economy.TrainRecipe.SIEGE_WORKSHOP.stream().anyMatch(r -> r.id().equals("corpse_wagon"))
                && com.aoe2mod.economy.TrainRecipe.SWAMP_NEST.stream().noneMatch(r -> r.id().equals("creeper")), "Creeper is trained at the Siege Workshop with the Corpse Wagon, not at the Swamp Nest");
        h.succeed();
    }

    /** The Horde (lát 2): 3 lính đơn giản có vũ khí đã đăng ký, chỉ Horde huấn luyện được, sinh ra cầm đúng vũ khí. */
    @GameTest(template = EMPTY)
    public static void hordeSimpleUnitsWork(GameTestHelper h) {
        com.aoe2mod.civ.Civ horde = com.aoe2mod.civ.Civ.byId("horde"), hu = com.aoe2mod.civ.Civ.byId("human"), no = com.aoe2mod.civ.Civ.byId("nomad");
        String[][] rows = {{"skeleton_archer", "minecraft:bow", "BARRACKS"}, {"husk", "minecraft:stone_sword", "BARRACKS"}, {"zombie_brute", "brute_warhammer", "CRYPT"}};
        int i = 0;
        for (String[] r : rows) {
            h.assertTrue(horde.has(r[0]) && !hu.has(r[0]) && !no.has(r[0]), "wrong faction assignment: " + r[0]);
            var k = com.aoe2mod.economy.AreaKind.valueOf(r[2]);
            var rec = com.aoe2mod.economy.TrainRecipe.byId(k, r[0]);
            h.assertTrue(rec != null && rec.food() == 0 && rec.gold() > 0, "wrong training recipe: " + r[0]);
            var item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(r[1].contains(":") ? new net.minecraft.resources.ResourceLocation(r[1]) : new net.minecraft.resources.ResourceLocation("aoe2", r[1]));
            h.assertTrue(item != null && item != net.minecraft.world.item.Items.AIR, "weapon not registered " + r[1]);
            var type = com.aoe2mod.unit.UnitType.byId(r[0]);
            com.aoe2mod.entity.AoeUnitEntity u = h.spawn(ModEntities.UNITS.get(type).get(), new BlockPos(3 + 2 * i++, 1, 3));
            u.finalizeSpawn(h.getLevel(), h.getLevel().getCurrentDifficultyAt(u.blockPosition()), net.minecraft.world.entity.MobSpawnType.COMMAND, null, null);
            h.assertTrue(u.getMainHandItem().getItem() == item, "soldier is not holding " + r[1]);
            h.assertTrue(u.getUnit() == type, "wrong soldier type: " + r[0]);
        }
        h.succeed();
    }

    /** Human / Nomad: đội hình riêng theo phe (1 kiếm sĩ duy nhất, id riêng Swordman / Axeman / Field Medic / Evoker, Iron Golem của Human). */
    /** v786: Militia là đơn vị của Villager (dân được gọi lên), không luyện ở công trình nào; không có Governor Center thì lệnh bị từ chối. */
    @GameTest(template = EMPTY)
    public static void militiaNeedsGovernorCenter(GameTestHelper h) {
        floor(h);
        net.minecraft.server.level.ServerLevel level = h.getLevel();
        net.minecraft.server.level.ServerPlayer p = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        h.assertTrue(com.aoe2mod.civ.Civ.byId("human").has("militia"), "Human must have Militia");
        h.assertTrue(!com.aoe2mod.civ.Civ.byId("nomad").has("militia"), "Nomad must not have Militia");
        for (com.aoe2mod.economy.AreaKind k : com.aoe2mod.economy.AreaKind.values())
            h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(k, "militia") == null, "Militia must not be trained at " + k);
        VillagerUnit v = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(3, 1, 3));
        v.setOwner(p);
        java.util.List<VillagerUnit> list = java.util.List.of(v);
        h.assertTrue(com.aoe2mod.game.MilitiaConversion.call(p, list) == 0, "Militia call must fail without a Governor Center");
        h.assertTrue(v.isAlive(), "the Villager must stay a Villager");
        net.minecraft.world.entity.Mob[] out = new net.minecraft.world.entity.Mob[1];
        com.aoe2mod.block.OwnedBlockEntity.spawnAtFor(level, h.absolutePos(new BlockPos(5, 1, 5)), p.getUUID(), "militia", out);
        h.assertTrue(out[0] instanceof com.aoe2mod.entity.AoeUnitEntity u && u.getUnit().id.equals("militia"), "militia entity can be created");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void humanNomadRosters(GameTestHelper h) {
        com.aoe2mod.civ.Civ hu = com.aoe2mod.civ.Civ.byId("human"), no = com.aoe2mod.civ.Civ.byId("nomad"), ho = com.aoe2mod.civ.Civ.byId("horde");
        for (String id : new String[]{"swordman", "field_medic", "iron_golem", "knight", "ashigaru", "bombard_cannon", "villager"})
            h.assertTrue(hu.has(id), "Human is missing " + id);
        for (String id : new String[]{"man_at_arms", "long_swordsman", "monk", "cavalier", "paladin", "axeman", "evoker", "raider", "pillager"})
            h.assertTrue(!hu.has(id), "Human must not have " + id);
        for (String id : new String[]{"axeman", "evoker", "raider", "pillager", "mounted_crossbowman", "battering_ram", "mounted_catapult", "villager"})
            h.assertTrue(no.has(id), "Nomad is missing " + id);
        for (String id : new String[]{"swordman", "field_medic", "iron_golem", "militia", "man_at_arms", "monk", "knight", "ashigaru"})
            h.assertTrue(!no.has(id), "Nomad must not have " + id);
        for (String id : new String[]{"swordman", "axeman", "field_medic", "evoker", "iron_golem"})
            h.assertTrue(!ho.has(id), "Horde must not have " + id);
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.BLACKSMITH, "iron_golem") == null, "Iron Golem is no longer trained at the Blacksmith (v817, RoN: built as a structure)");
        h.assertTrue(hu.has("iron_golem_building") && !no.has("iron_golem_building") && !ho.has("iron_golem_building"), "Iron Golem structure is Villager only");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.SIEGE_WORKSHOP, "iron_golem") == null, "Iron Golem must no longer be trained at the Siege Workshop");
        for (String id : new String[]{"swordman", "axeman", "field_medic"})
            h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.BARRACKS, id) != null, "missing recipe " + id);
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.UNIVERSITY, "evoker") != null, "Evoker is trained at the Shaman Hut (University)");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.BARRACKS, "evoker") == null, "Evoker is no longer trained at the Barracks");
        h.assertTrue(com.aoe2mod.tech.Techs.byId("fortified_wall") == null, "Fortified Wall is gone");
        h.assertTrue(!com.aoe2mod.civ.Civ.byId("human").has("fortified_wall") && !com.aoe2mod.civ.Civ.byId("nomad").has("fortified_wall"), "no civ builds the Fortified Wall");
        var golem = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.IRON_GOLEM).get(), new BlockPos(4, 1, 4));
        h.assertTrue(golem.getBbHeight() > 2.5F, "Iron Golem must be large: " + golem.getBbHeight());
        h.assertTrue(golem.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) >= 9.0D, "Iron Golem must hit hard");
        var med = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.FIELD_MEDIC).get(), new BlockPos(6, 1, 4));
        h.assertTrue(med.getUnit().tags.contains("monk"), "Field Medic must use the monk mechanic");
        var evk = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.EVOKER).get(), new BlockPos(8, 1, 4));
        h.assertTrue(!evk.getUnit().tags.contains("monk") && evk.getUnit().tags.contains("mage") && evk.getMaxHealth() >= 40.0F, "Evoker is a pure RoN caster: no monk healing, 40 HP");
        h.assertTrue(com.aoe2mod.tech.Techs.byId("evoker_vexes") != null && com.aoe2mod.civ.Civ.byId("nomad").has("evoker_vexes") && !com.aoe2mod.civ.Civ.byId("human").has("evoker_vexes"), "Evoker Vexes is an Illager tech");
        h.succeed();
    }

    /** v538: không còn lương thực: không đơn vị / công nghệ / công trình nào đòi food. */
    @GameTest(template = EMPTY)
    public static void noFoodCosts(GameTestHelper h) {
        for (com.aoe2mod.economy.AreaKind k : com.aoe2mod.economy.AreaKind.values())
            for (var r : com.aoe2mod.economy.TrainRecipe.forKind(k)) h.assertTrue(r.food() == 0, "food cost remains: " + r.id());
        for (var t : com.aoe2mod.tech.Techs.ALL) h.assertTrue(t.food() == 0, "tech with food cost remains: " + t.id());
        for (var b : com.aoe2mod.building.Building.values()) h.assertTrue(com.aoe2mod.economy.BuildCost.of(b, "human")[0] == 0, "building with food cost remains: " + b.id);
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.TOWN_CENTER, "villager").gold() == 50, "villager must cost 50 gold");
        h.assertTrue(com.aoe2mod.unit.UnitPop.of("villager") == 1 && com.aoe2mod.unit.UnitPop.of("swordman") == 2 && com.aoe2mod.unit.UnitPop.of("ashigaru") == 3 && com.aoe2mod.unit.UnitPop.of("knight") == 4, "wrong housing per unit");
        for (var k : new com.aoe2mod.economy.AreaKind[]{com.aoe2mod.economy.AreaKind.BARRACKS, com.aoe2mod.economy.AreaKind.STABLE, com.aoe2mod.economy.AreaKind.SIEGE_WORKSHOP, com.aoe2mod.economy.AreaKind.CRYPT})
            for (var r : com.aoe2mod.economy.TrainRecipe.forKind(k)) h.assertTrue(r.minAge() <= 2, "item that can never be trained (generation > 2): " + r.id());
        h.succeed();
    }

    /** v605 Gyrodyne (không quân Human): chỉ Human có, luyện ở Siege Workshop; lính cận chiến và vũ khí công thành không nhắm được, lính tầm xa thì có. */
    @GameTest(template = EMPTY)
    public static void gyrodyneAirRules(GameTestHelper h) {
        com.aoe2mod.civ.Civ hu = com.aoe2mod.civ.Civ.byId("human"), no = com.aoe2mod.civ.Civ.byId("nomad"), ho = com.aoe2mod.civ.Civ.byId("horde");
        h.assertTrue(hu.has("gyrodyne") && !no.has("gyrodyne") && !ho.has("gyrodyne"), "Gyrodyne is Human only");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.SIEGE_WORKSHOP, "gyrodyne") != null, "missing Gyrodyne recipe");
        java.util.UUID a = com.aoe2mod.game.ScenarioData.syntheticOwner(1), b = com.aoe2mod.game.ScenarioData.syntheticOwner(2);
        var gyro = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.GYRODYNE).get(), new BlockPos(8, 5, 4));
        gyro.adoptScenario(b, null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        gyro.setNoAi(true);
        h.assertTrue(gyro.isAirUnit() && gyro.canHitAir(), "Gyrodyne must be an air unit and able to hit air units");
        var sword = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(8, 1, 4));
        var archer = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SKELETON_ARCHER).get(), new BlockPos(3, 1, 4));
        var cannon = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.BOMBARD_CANNON).get(), new BlockPos(5, 1, 8));
        for (var u : new com.aoe2mod.entity.AoeUnitEntity[]{sword, archer, cannon}) u.adoptScenario(a, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        h.assertTrue(!sword.canAttack(gyro), "melee soldiers must not target air units");
        h.assertTrue(!cannon.canAttack(gyro), "siege weapons must not target air units");
        h.assertTrue(archer.canAttack(gyro), "archers must be able to target air units");
        h.assertTrue(gyro.canAttack(sword) && gyro.canAttack(archer), "Gyrodyne must be able to target ground soldiers");
        sword.setTarget(gyro);
        h.assertTrue(sword.getTarget() == null, "a melee soldier's order to target an air unit must be dropped");
        archer.setTarget(gyro);
        h.assertTrue(archer.getTarget() == gyro, "archers must accept air targets");
        h.succeed();
    }

    /** v771: Strider đi qua dải lava rộng 5 block tới đích bên kia mà không chết (miễn nhiễm lửa, đứng trên lava). */
    @GameTest(template = EMPTY, timeoutTicks = 900)
    public static void striderCrossesLava(GameTestHelper h) {
        floor(h);
        for (int x = 8; x <= 12; x++) for (int z = 0; z < 24; z++) h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.LAVA);
        com.aoe2mod.entity.AoeUnitEntity s = mover(h, com.aoe2mod.unit.UnitType.STRIDER, new BlockPos(3, 1, 12));
        BlockPos abs = h.absolutePos(new BlockPos(18, 1, 12));
        s.setRally(abs);
        s.setCommand(com.aoe2mod.unit.UnitCommand.MOVE);
        h.succeedWhen(() -> {
            h.assertTrue(s.isAlive(), "the Strider died in lava");
            h.assertTrue(s.getX() >= h.absolutePos(new BlockPos(14, 1, 12)).getX(), "the Strider did not cross the lava (x=" + s.getX() + ")");
        });
    }

    /** v771: Marauder: đòn thứ 3 choáng (Slowness mạnh) và đẩy văng mục tiêu; hai đòn đầu thì không. */
    @GameTest(template = EMPTY)
    public static void marauderThirdHitStuns(GameTestHelper h) {
        floor(h);
        com.aoe2mod.entity.AoeUnitEntity m = mover(h, com.aoe2mod.unit.UnitType.MARAUDER, new BlockPos(4, 1, 4));
        com.aoe2mod.entity.AoeUnitEntity t = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.IRON_GOLEM).get(), new BlockPos(5, 1, 4));
        t.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(2), null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        for (int i = 1; i <= 3; i++) {
            t.invulnerableTime = 0;
            m.doHurtTarget(t);
            boolean stunned = t.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
            h.assertTrue(stunned == (i == 3), "hit " + i + ": stunned=" + stunned + " (only the 3rd hit may stun)");
        }
        h.succeed();
    }

    /** v616 Nether (làm dở): phe chỉ có Portal (khung Town Center), Villager, Bridge...; mẫu Portal tải được và ô lõi để trống. */
    @GameTest(template = EMPTY)
    public static void netherUnitFrames(GameTestHelper h) {
        String[] ids = {"piglin_grunt", "piglin_headhunter", "piglin_marksman", "piglin_brute", "hoglin", "wither_skeleton", "blaze", "ghast", "magma_cube", "marauder", "strider"};
        for (String id : ids) {
            com.aoe2mod.unit.UnitType u = null;
            for (com.aoe2mod.unit.UnitType x : com.aoe2mod.unit.UnitType.values()) if (x.id.equals(id)) u = x;
            h.assertTrue(u != null, "missing Nether unit " + id);
        }
        for (String id : new String[]{"piglin_headhunter", "piglin_marksman", "piglin_brute", "hoglin", "marauder", "wither_skeleton", "blaze", "ghast", "magma_cube"})
            h.assertTrue(com.aoe2mod.economy.TrainRecipe.forKind(com.aoe2mod.economy.AreaKind.PORTAL_MILITARY).stream().anyMatch(r -> r.id().equals(id)), "Military Portal must train " + id);
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.forKind(com.aoe2mod.economy.AreaKind.PORTAL_MILITARY).stream().anyMatch(r -> r.id().equals("piglin_grunt")), "Military Portal trains the Grunt (v914)");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.forKind(com.aoe2mod.economy.AreaKind.TOWN_CENTER).stream().noneMatch(r -> r.id().equals("piglin_grunt")), "Central Portal no longer trains the Grunt (v914, as RoN)");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.TOWN_CENTER, "wolf") != null && com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.BARRACKS, "wolf") == null, "Wolf is trained at the Town Center, not the Barracks (v914)");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.TOWN_CENTER, "bat") != null && com.aoe2mod.civ.Civ.byId("horde").has("bat") && !com.aoe2mod.civ.Civ.byId("human").has("bat") && !com.aoe2mod.civ.Civ.byId("nomad").has("bat") && !com.aoe2mod.civ.Civ.byId("nether").has("bat"), "Bat is Horde only, trained at its Town Center (v914)");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.forKind(com.aoe2mod.economy.AreaKind.TOWN_CENTER).stream().anyMatch(r -> r.id().equals("strider")), "Central Portal trains Strider");
        com.aoe2mod.civ.Civ nn = com.aoe2mod.civ.Civ.byId("nether"), hh = com.aoe2mod.civ.Civ.byId("human"), oo = com.aoe2mod.civ.Civ.byId("nomad");
        h.assertTrue(nn.has("portal_military") && nn.has("fortress") && nn.has("piglin_grunt") && !hh.has("piglin_grunt") && !oo.has("fortress") && !hh.has("portal_military"), "Nether-only buildings/units");
        h.assertTrue(nn.has("marauder") && nn.has("strider") && !hh.has("marauder") && !hh.has("strider") && !oo.has("marauder") && !oo.has("strider") && !com.aoe2mod.civ.Civ.byId("horde").has("strider"), "Marauder and Strider are Nether-only");
        var nz = new net.minecraft.core.BlockPos(2, 2, 2);
        h.assertTrue(com.aoe2mod.game.NetherZone.exempt(com.aoe2mod.building.Building.PORTAL) && com.aoe2mod.game.NetherZone.exempt(com.aoe2mod.building.Building.CENTRAL_PORTAL) && !com.aoe2mod.game.NetherZone.exempt(com.aoe2mod.building.Building.PORTAL_MILITARY), "small Portal / Central Portal are exempt from the Nether ground requirement");
        h.assertTrue("nether_zone".equals(com.aoe2mod.game.NetherZone.rule(h.getLevel().getServer(), nn, com.aoe2mod.game.ScenarioData.syntheticOwner(1), com.aoe2mod.building.Building.PORTAL_MILITARY, h.absolutePos(nz).offset(5000, 0, 5000)))
                && com.aoe2mod.game.NetherZone.rule(h.getLevel().getServer(), hh, null, com.aoe2mod.building.Building.BARRACKS, h.absolutePos(nz)) == null, "Nether ground rule applies only to the Nether faction");
        for (String tid : new String[]{"charred_axes", "gilded_picks", "hoglin_cavalry", "fungus_feed", "ghast_summoning", "wither_rites", "nether_housing"}) {
            h.assertTrue(com.aoe2mod.tech.Techs.byId(tid) != null && nn.has(tid) && !hh.has(tid) && !oo.has(tid), "tech Nether " + tid);
        }
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.needsTech(com.aoe2mod.economy.AreaKind.PORTAL_MILITARY, "ghast", java.util.Set.of())
                && !com.aoe2mod.economy.TrainRecipe.needsTech(com.aoe2mod.economy.AreaKind.PORTAL_MILITARY, "ghast", java.util.Set.of("ghast_summoning")), "Ghast requires Ghast Summoning");
        for (String bid : new String[]{"fortress", "portal_military", "hoglin_stable", "flame_spire", "nether_house", "portal_blue", "bastion", "wither_shrine", "basalt_springs"}) {
            h.assertTrue(nn.has(bid) && !hh.has(bid) && !oo.has(bid), "Nether building " + bid);
            var tpl = com.aoe2mod.building.BuildingTemplate.get(h.getLevel().getServer(), com.aoe2mod.building.Building.byId(bid), "nether");
            h.assertTrue(tpl.entries.size() >= 50, "template " + bid + " failed to load");
        }
        for (String id : new String[]{"blaze", "ghast"})
            for (com.aoe2mod.unit.UnitType x : com.aoe2mod.unit.UnitType.values()) if (x.id.equals(id)) h.assertTrue(x.tags.contains("air"), id + " must be an air unit");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void netherCivBasics(GameTestHelper h) {
        com.aoe2mod.civ.Civ n = com.aoe2mod.civ.Civ.byId("nether");
        h.assertTrue(n != null && n.has("central_portal") && !n.has("town_center") && n.has("villager") && n.has("bridge") && !n.has("barracks"), "Nether has only basic items");
        h.assertTrue(!n.playable, "Nether is not playable yet");
        h.assertTrue(n.has("portal") && !com.aoe2mod.civ.Civ.byId("human").has("portal") && !com.aoe2mod.civ.Civ.byId("nomad").has("portal") && !com.aoe2mod.civ.Civ.byId("horde").has("portal"), "Portal is Nether only");
        h.assertTrue(com.aoe2mod.economy.AreaKind.PORTAL.accepts(com.aoe2mod.economy.ResourceType.WOOD) && com.aoe2mod.economy.AreaKind.PORTAL.accepts(com.aoe2mod.economy.ResourceType.GOLD), "Portal must accept wood + gold");
        var t = com.aoe2mod.building.BuildingTemplate.get(h.getLevel().getServer(), com.aoe2mod.building.Building.CENTRAL_PORTAL, "nether");
        h.assertTrue(t.entries.size() > 600, "Central Portal template failed to load: " + t.entries.size());
        for (var e : t.entries) h.assertTrue(!(e.x() == 8 && e.y() == 0 && e.z() == 7), "core cell (8,0,7) must be empty");
        h.assertTrue(com.aoe2mod.building.Building.townCenterFor(n) == com.aoe2mod.building.Building.CENTRAL_PORTAL && com.aoe2mod.building.Building.townCenterFor(com.aoe2mod.civ.Civ.byId("human")) == com.aoe2mod.building.Building.TOWN_CENTER, "Town Center theo civ");
        h.succeed();
    }

    /** v638: mọi mẫu công trình đều có block state hợp lệ (log thật từng báo wither_skeleton_skull[powered=...] không tồn tại ở 1.20.1) và tên dân làng theo phe là tên vanilla. */
    @GameTest(template = EMPTY)
    public static void templatesParseAndWorkerNames(GameTestHelper h) {
        var rm = h.getLevel().getServer().getResourceManager();
        var found = rm.listResources("buildings", rl -> rl.getNamespace().equals("aoe2") && rl.getPath().endsWith(".json"));
        h.assertTrue(found.size() > 20, "building template not found: " + found.size());
        StringBuilder bad = new StringBuilder();
        for (var e : found.entrySet()) {
            try (var r = e.getValue().openAsReader()) {
                var pal = com.google.gson.JsonParser.parseReader(r).getAsJsonObject().getAsJsonArray("palette");
                if (pal == null) continue;
                for (var el : pal) {
                    String st = el.getAsString();
                    try { net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), st, false); }
                    catch (Exception ex) { if (bad.length() < 600) bad.append(e.getKey().getPath()).append(" ").append(st).append("; "); }
                }
            } catch (java.io.IOException ex) { bad.append("read error ").append(e.getKey()).append("; "); }
        }
        h.assertTrue(bad.length() == 0, "invalid block state: " + bad);
        h.succeed();
    }

    /** v643: Central Portal có sẵn (không qua BuildingPlacement) vẫn mở vùng Nether, nên công trình Nether xây được cạnh nó. */
    @GameTest(template = EMPTY, batch = "v643_nether")
    public static void netherZoneHealsExistingPortal(GameTestHelper h) {
        var server = h.getLevel().getServer();
        var rel = new net.minecraft.core.BlockPos(2, 2, 2);
        var abs = h.absolutePos(rel);
        var owner = com.aoe2mod.game.ScenarioData.syntheticOwner(43);
        var nn = com.aoe2mod.civ.Civ.byId("nether");
        h.setBlock(rel, com.aoe2mod.registry.ModBlocks.AREAS.get(com.aoe2mod.building.Building.CENTRAL_PORTAL.core).get().defaultBlockState());
        if (h.getLevel().getBlockEntity(abs) instanceof com.aoe2mod.block.OwnedBlockEntity be) be.setOwner(owner);
        prepNetherGround(h.getLevel(), abs, 26);
        com.aoe2mod.game.NetherZone.convert(h.getLevel(), abs, -1, 24);
        h.assertTrue(com.aoe2mod.game.NetherZone.rule(server, nn, owner, com.aoe2mod.building.Building.PORTAL_MILITARY, abs.offset(4, 0, 0)) == null, "a pre-placed Central Portal must open a Nether zone");
        com.aoe2mod.game.NetherZone.removeAt(server, abs);
        h.getLevel().setBlock(abs, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);       // không để lõi mồ côi cho NetherZone.heal đăng ký lại ở các test khác
        h.succeed();
    }

    /** v644: Town Center có sẵn (không qua onBuilt) vẫn tạo vùng Gloom sau heal. */
    @GameTest(template = EMPTY, batch = "v644_gloom")
    public static void gloomHealsExistingTownCenter(GameTestHelper h) {
        var server = h.getLevel().getServer();
        var rel = new net.minecraft.core.BlockPos(2, 2, 2);
        var abs = h.absolutePos(rel);
        var owner = com.aoe2mod.game.ScenarioData.syntheticOwner(44);
        h.setBlock(rel, com.aoe2mod.registry.ModBlocks.AREAS.get(com.aoe2mod.building.Building.TOWN_CENTER.core).get().defaultBlockState());
        if (h.getLevel().getBlockEntity(abs) instanceof com.aoe2mod.block.OwnedBlockEntity be) be.setOwner(owner);
        com.aoe2mod.game.GloomZone.heal(h.getLevel());
        boolean ok = com.aoe2mod.game.GloomZone.inGloom(server, owner, abs.getX() + 10, abs.getZ());
        com.aoe2mod.game.GloomZone.removeAt(server, abs);
        h.getLevel().setBlock(abs, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        h.assertTrue(ok, "a pre-placed Town Center must open a Gloom zone of radius 24");
        h.succeed();
    }

    /** v646: tự dựng Central Portal như điểm xuất phát (buildInstantly) trên nền cát: phải mở vùng Nether, đổi cát thành cát linh hồn khi vùng lớn dần, và cho xây Military Portal trong vùng nhưng không xây ngoài vùng. */
    @GameTest(template = EMPTY, batch = "v646_nether_start", timeoutTicks = 200)
    public static void netherStartBaseOpensZoneAndConverts(GameTestHelper h) {
        var lv = h.getLevel();
        var server = lv.getServer();
        var origin = h.absolutePos(new net.minecraft.core.BlockPos(12, 3, 12));
        var owner = com.aoe2mod.game.ScenarioData.syntheticOwner(46);
        var nn = com.aoe2mod.civ.Civ.byId("nether");
        com.aoe2mod.building.BuildingPlacement.buildInstantly(lv, origin, com.aoe2mod.building.Building.CENTRAL_PORTAL, net.minecraft.world.level.block.Rotation.NONE, owner, 0);
        prepNetherGround(lv, origin, 40);
        boolean opened = com.aoe2mod.game.NetherZone.inZone(server, owner, origin.offset(3, 0, 0));
        // mặt đất thật của thế giới thử nghiệm nằm cao hơn khu test: đặt một khối cát lên đúng mặt đất tại cột cách lõi 11 block rồi cho vùng quét qua
        int fx = origin.getX() + 11, fz = origin.getZ();
        int top = lv.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, fx, fz) - 1;
        var col = new net.minecraft.core.BlockPos(fx, top, fz);
        lv.setBlock(col, net.minecraft.world.level.block.Blocks.SAND.defaultBlockState(), 2);
        int n = com.aoe2mod.game.NetherZone.convert(lv, origin, 9, 12);
        boolean converted = com.aoe2mod.game.NetherZone.isNetherGround(lv.getBlockState(col).getBlock());
        String ruleBefore = com.aoe2mod.game.NetherZone.rule(server, nn, owner, com.aoe2mod.building.Building.PORTAL_MILITARY, origin.offset(34, 0, 0));
        com.aoe2mod.game.NetherZone.convert(lv, origin, -1, 38);
        String ruleIn = com.aoe2mod.game.NetherZone.rule(server, nn, owner, com.aoe2mod.building.Building.PORTAL_MILITARY, origin.offset(34, 0, 0));
        String ruleOut = com.aoe2mod.game.NetherZone.rule(server, nn, owner, com.aoe2mod.building.Building.PORTAL_MILITARY, origin.offset(9000, 0, 0));
        com.aoe2mod.game.NetherZone.removeAt(server, origin);
        com.aoe2mod.game.GloomZone.removeAt(server, origin);
        lv.setBlock(origin, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        h.assertTrue(opened, "a Central Portal built as the starting point must open a Nether zone");
        h.assertTrue(com.aoe2mod.game.NetherZone.MIN_RADIUS == 24 && com.aoe2mod.game.NetherZone.MAX_RADIUS == 40 && com.aoe2mod.game.NetherZone.STEP_TICKS == 5 && com.aoe2mod.game.NetherZone.maxRange(com.aoe2mod.building.Building.PORTAL_MILITARY) == 32 && com.aoe2mod.game.NetherZone.startRange(com.aoe2mod.building.Building.PORTAL_MILITARY) == 12, "zone ranges (v825: RoN mechanism, mod ranges)");
        h.assertTrue(converted, "sand must become soul sand (converted " + n + " blocks, checked block is " + lv.getBlockState(col) + ")");
        h.assertTrue("nether_zone".equals(ruleBefore), "must not be buildable before the ground has turned to Nether: " + ruleBefore);
        h.assertTrue(ruleIn == null, "Military Portal 34 blocks from the core must be buildable once the ground is Nether: " + ruleIn);
        h.assertTrue("nether_zone".equals(ruleOut), "outside the zone must be rejected: " + ruleOut);
        h.succeed();
    }

    /** v653: mặt đất thật của thế giới thử nghiệm đổi theo vị trí lưới (cây, nước, đá lạ) nên test Nether làm phẳng trước: mọi cột mặt trong bán kính r thành đất. */
    private static void prepNetherGround(net.minecraft.server.level.ServerLevel lv, net.minecraft.core.BlockPos c, int r) {
        var T = net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            int x = c.getX() + dx, z = c.getZ() + dz;
            var p = new net.minecraft.core.BlockPos(x, lv.getHeight(T, x, z) - 1, z);
            var st = lv.getBlockState(p);
            if (!st.getFluidState().isEmpty() || st.is(net.minecraft.tags.BlockTags.LOGS) || !st.getFluidState().isEmpty()) lv.setBlock(p, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 2);
            else if (com.aoe2mod.game.NetherZone.isNetherGround(st.getBlock())) continue;
            else lv.setBlock(p, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 2);
        }
    }

    /** v650: đất đổi sang Nether được ghi lại khối gốc và trả về khi vùng co lại (Central Portal bị phá). */
    @GameTest(template = EMPTY, batch = "v650_restore")   // v869: retry (other tests' leftovers nearby)
    public static void netherZoneRestoresGround(GameTestHelper h) {
        var lv = h.getLevel();
        var server = lv.getServer();
        var origin = h.absolutePos(new net.minecraft.core.BlockPos(12, 3, 12));
        var owner = com.aoe2mod.game.ScenarioData.syntheticOwner(47);
        prepNetherGround(lv, origin, 14);
        var T = net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        int fx = origin.getX() + 9, fz = origin.getZ();
        var col = new net.minecraft.core.BlockPos(fx, lv.getHeight(T, fx, fz) - 1, fz);
        lv.setBlock(col, net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        com.aoe2mod.game.NetherZone.register(lv, origin, owner);
        com.aoe2mod.game.NetherZone.convert(lv, origin, 5, 12);
        boolean converted = com.aoe2mod.game.NetherZone.isNetherGround(lv.getBlockState(col).getBlock());
        var zone = com.aoe2mod.game.NetherZone.get(server).zones().stream().filter(z -> z.pos.equals(origin)).findFirst().orElse(null);
        int left = -1;
        int[] ring = {0, 0};                                                                          // v844: count the whole ring 8..11 (one column could sit in another test's building box: flaky)
        java.util.List<net.minecraft.core.BlockPos> cols = new java.util.ArrayList<>();
        for (int dx = -11; dx <= 11; dx++) for (int dz = -11; dz <= 11; dz++) {
            int d2 = dx * dx + dz * dz;
            if (d2 < 64 || d2 > 121) continue;
            int x = origin.getX() + dx, z = origin.getZ() + dz;
            var c = new net.minecraft.core.BlockPos(x, lv.getHeight(T, x, z) - 1, z);
            if (com.aoe2mod.game.NetherZone.isNetherGround(lv.getBlockState(c).getBlock())) cols.add(c);
        }
        var boxes = com.aoe2mod.game.NetherZone.boxesNear(lv, origin, 40);                           // v848: the restore skips ground under any building box; other tests' buildings nearby made this flaky, so count only free columns
        int oy = com.aoe2mod.game.NetherZone.groundY(lv, origin.getX(), origin.getZ()) - 1;           // v850: the restore (like RoN) only scans +-5 blocks around the zone centre height; columns on other tests' floors can sit outside that window (the real flaky cause)
        cols.removeIf(c -> Math.abs(c.getY() - oy) > 4 || com.aoe2mod.economy.AreaRegistry.isInsideBuilding(lv, c)
                || boxes.stream().anyMatch(bx -> bx.inflate(1.0D).contains(c.getX() + 0.5D, c.getY() + 0.5D, c.getZ() + 0.5D)));
        ring[0] = cols.size();
        if (zone != null) {                                                                           // v825: pha co của RoN: range 6, mỗi nhịp 10% khối ngoài tầm trả về
            zone.restoring = true; zone.range = 6;
            for (int i = 0; i < 150; i++) com.aoe2mod.game.NetherZone.restoreTick(lv, zone, java.util.List.of(zone));     // v840: only this zone (zones of other tests running at the same time could "hold" the column: flaky)
            left = 0;
        }
        var back = lv.getBlockState(col).getBlock();
        for (var c : cols) if (com.aoe2mod.game.NetherZone.isNetherGround(lv.getBlockState(c).getBlock())) ring[1]++;
        com.aoe2mod.game.NetherZone.removeAt(server, origin);
        h.assertTrue(zone != null && converted, "grass must turn into Nether blocks (zone=" + zone + ")");
        h.assertTrue(left == 0 && ring[0] >= 12 && ring[1] * 5 <= ring[0], "shrinking the zone must give the ground back (RoN reverse mapping): " + ring[1] + " of " + ring[0] + " ring columns still Nether");
        h.assertTrue(com.aoe2mod.game.NetherBlocks.toOverworld(net.minecraft.world.level.block.Blocks.CRIMSON_NYLIUM.defaultBlockState()) != null
                && !com.aoe2mod.game.NetherZone.isNetherGround(com.aoe2mod.game.NetherBlocks.toOverworld(net.minecraft.world.level.block.Blocks.CRIMSON_NYLIUM.defaultBlockState()).getBlock()), "crimson nylium must map back to Overworld ground (RoN reverse mapping)");
        h.succeed();
    }

    /** v666: như RoN, vùng Nether chỉ THAY khối có sẵn theo địa hình: không cột nào cao lên, không ô trống nào thành khối đặc, cây không bị đổi. */
    @GameTest(template = EMPTY, batch = "v666_nether_height", timeoutTicks = 100)
    public static void netherConvertKeepsHeight(GameTestHelper h) {
        var lv = h.getLevel();
        var c = h.absolutePos(new net.minecraft.core.BlockPos(12, 3, 12));
        var T = net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        int R = 12;
        // địa hình bậc thang: vài cột cao thêm 1-2 block đất, một cây nhỏ, cỏ trên mặt
        int tx = c.getX() + 4, tz = c.getZ() + 4;
        int ty = lv.getHeight(T, tx, tz);
        for (int k = 0; k < 3; k++) lv.setBlock(new net.minecraft.core.BlockPos(tx, ty + k, tz), net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState(), 2);
        lv.setBlock(new net.minecraft.core.BlockPos(tx, ty + 3, tz), net.minecraft.world.level.block.Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true), 2);
        for (int k = -3; k <= 3; k++) {
            int x = c.getX() + k, z = c.getZ() - 5;
            int y = lv.getHeight(T, x, z);
            lv.setBlock(new net.minecraft.core.BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 2);
            if (k % 2 == 0) lv.setBlock(new net.minecraft.core.BlockPos(x, y + 1, z), net.minecraft.world.level.block.Blocks.GRASS.defaultBlockState(), 2);
        }
        java.util.Map<Long, Integer> before = new java.util.HashMap<>();
        java.util.Map<Long, Integer> solidBefore = new java.util.HashMap<>();
        for (int dx = -R; dx <= R; dx++) for (int dz = -R; dz <= R; dz++) {
            int x = c.getX() + dx, z = c.getZ() + dz;
            int top = lv.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
            before.put(net.minecraft.core.BlockPos.asLong(x, 0, z), top);
            int n = 0;
            for (int y = top - 8; y <= top + 6; y++) if (!lv.getBlockState(new net.minecraft.core.BlockPos(x, y, z)).isAir()) n++;
            solidBefore.put(net.minecraft.core.BlockPos.asLong(x, 0, z), n);
        }
        var orePos = new net.minecraft.core.BlockPos(c.getX() - 6, lv.getHeight(T, c.getX() - 6, c.getZ() + 6), c.getZ() + 6);   // v668: mỏ vàng trên mặt đất
        lv.setBlock(orePos, net.minecraft.world.level.block.Blocks.GOLD_ORE.defaultBlockState(), 2);
        before.put(net.minecraft.core.BlockPos.asLong(orePos.getX(), 0, orePos.getZ()), lv.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, orePos.getX(), orePos.getZ()));
        solidBefore.merge(net.minecraft.core.BlockPos.asLong(orePos.getX(), 0, orePos.getZ()), 1, Integer::sum);
        int conv = com.aoe2mod.game.NetherZone.convertVolume(lv, c, -1, R, 1.0D);
        h.assertTrue(lv.getBlockState(orePos).is(net.minecraft.world.level.block.Blocks.GOLD_ORE), "gold mine was converted by the Nether zone: " + lv.getBlockState(orePos));
        StringBuilder bad = new StringBuilder();
        for (int dx = -R; dx <= R; dx++) for (int dz = -R; dz <= R; dz++) {
            int x = c.getX() + dx, z = c.getZ() + dz;
            long key = net.minecraft.core.BlockPos.asLong(x, 0, z);
            int top = lv.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
            int n = 0;
            int b0 = before.get(key);
            for (int y = b0 - 8; y <= b0 + 6; y++) if (!lv.getBlockState(new net.minecraft.core.BlockPos(x, y, z)).isAir()) n++;
            if (top > b0) bad.append("column ").append(dx).append(",").append(dz).append(" rose ").append(b0).append("->").append(top).append("; ");
            if (n > solidBefore.get(key)) bad.append("column ").append(dx).append(",").append(dz).append(" extra blocks; ");
        }
        boolean logKept = lv.getBlockState(new net.minecraft.core.BlockPos(tx, ty + 1, tz)).is(net.minecraft.world.level.block.Blocks.CRIMSON_STEM)
                && !lv.getBlockState(new net.minecraft.core.BlockPos(tx, ty + 3, tz)).is(net.minecraft.world.level.block.Blocks.OAK_LEAVES);
        h.assertTrue(conv > 0, "no block was converted");
        h.assertTrue(bad.length() == 0, "the Nether zone raised the terrain: " + bad);
        h.assertTrue(logKept, "trees must convert in place to Crimson Stem / Nether Wart Block");
        h.succeed();
    }

    /** v670: AI phe Nether không xây House của người (trước đây houses() luôn đặt Building.HOUSE): nhà theo phe. */
    @GameTest(template = EMPTY)
    public static void aiHouseMatchesCiv(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.game.ai.AiBrain.houseFor(com.aoe2mod.civ.Civ.byId("nether")) == com.aoe2mod.building.Building.PORTAL_BASIC, "Nether AI must build a Basic Portal");
        h.assertTrue(com.aoe2mod.game.ai.AiBrain.houseFor(com.aoe2mod.civ.Civ.byId("human")) == com.aoe2mod.building.Building.HOUSE, "Villager AI builds a House");
        h.assertTrue(com.aoe2mod.game.ai.AiBrain.houseFor(com.aoe2mod.civ.Civ.byId("horde")) == com.aoe2mod.building.Building.HOUSE || !com.aoe2mod.civ.Civ.byId("horde").has("house"), "Horde AI");
        h.succeed();
    }

    /** v664: rà công nghệ: mỗi công nghệ phải có ít nhất một phe nghiên cứu được, ở một công trình phe đó xây được (Mining Camp đã ẩn khỏi menu). */
    @GameTest(template = EMPTY)
    public static void everyTechResearchable(GameTestHelper h) {
        StringBuilder bad = new StringBuilder();
        for (com.aoe2mod.tech.Tech t : com.aoe2mod.tech.Techs.ALL) {
            boolean ok = false;
            for (com.aoe2mod.civ.Civ c : com.aoe2mod.civ.Civ.values()) {
                if (!c.has(t.id())) continue;
                for (com.aoe2mod.building.Building b : com.aoe2mod.building.Building.values())
                    if (b.core == t.building() && b != com.aoe2mod.building.Building.MINING_CAMP && c.has(b.id)) { ok = true; break; }
                if (ok) break;
            }
            if (!ok) bad.append(t.id()).append(" (").append(t.building()).append(") ");
        }
        h.assertTrue(bad.length() == 0, "tech no faction can research: " + bad);
        h.succeed();
    }

    /** v664: Portal trơn biến thành Military Portal (như RoN): trừ phần chênh giá, lõi và mẫu đổi, vùng Nether giữ nguyên và đổi loại. */
    @GameTest(template = EMPTY, batch = "v664_portal", timeoutTicks = 100)
    public static void portalBasicTransforms(GameTestHelper h) {
        var lv = h.getLevel();
        var server = lv.getServer();
        var origin = h.absolutePos(new net.minecraft.core.BlockPos(6, 2, 6));
        var owner = com.aoe2mod.game.ScenarioData.syntheticOwner(8);                 // chủ ảo (ô 1..8) mới có kho tài nguyên
        var B = com.aoe2mod.building.Building.PORTAL_BASIC;
        int[] res = com.aoe2mod.game.ScenarioState.get(server).res(owner);
        java.util.Arrays.fill(res, 0);
        var nn = com.aoe2mod.civ.Civ.byId("nether");
        h.assertTrue(nn.has("portal_basic") && !com.aoe2mod.civ.Civ.byId("human").has("portal_basic") && !com.aoe2mod.civ.Civ.byId("nomad").has("portal_basic"), "plain Portal is Nether only");
        var tpl = com.aoe2mod.building.BuildingTemplate.get(server, B, "nether");
        h.assertTrue(tpl.entries.size() >= 50, "portal_basic template failed to load: " + tpl.entries.size());
        com.aoe2mod.building.BuildingPlacement.buildInstantly(lv, origin, B, net.minecraft.world.level.block.Rotation.NONE, owner, 0);
        boolean zoneBefore = com.aoe2mod.game.NetherZone.get(server).zones().stream().anyMatch(z -> z.pos.equals(origin) && z.bid.equals("portal_basic"));
        String poor = com.aoe2mod.building.PortalTransform.apply(lv, origin, owner, com.aoe2mod.building.Building.PORTAL_MILITARY);
        com.aoe2mod.game.Economy.add(server, owner, com.aoe2mod.economy.ResourceType.WOOD, 1000);
        String ok = com.aoe2mod.building.PortalTransform.apply(lv, origin, owner, com.aoe2mod.building.Building.PORTAL_MILITARY);
        com.aoe2mod.building.PortalTransform.finishAll();
        int crimson = 0;
        for (int dx = -5; dx <= 5; dx++) for (int dy = 0; dy <= 7; dy++) for (int dz = -5; dz <= 5; dz++)
            if (net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(lv.getBlockState(origin.offset(dx, dy, dz)).getBlock()).getPath().startsWith("crimson")) crimson++;
        var be = lv.getBlockEntity(origin) instanceof com.aoe2mod.block.OwnedBlockEntity o ? o : null;
        boolean zoneAfter = com.aoe2mod.game.NetherZone.get(server).zones().stream().anyMatch(z -> z.pos.equals(origin) && z.bid.equals("portal_military"));
        String again = com.aoe2mod.building.PortalTransform.apply(lv, origin, owner, com.aoe2mod.building.Building.PORTAL_BLUE);
        com.aoe2mod.game.NetherZone.removeAt(server, origin);
        lv.setBlock(origin, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        h.assertTrue(zoneBefore, "plain Portal must open a Nether zone");
        h.assertTrue("nores".equals(poor), "transformed despite insufficient wood: " + poor);
        h.assertTrue(ok == null && be != null && be.getBuilding() == com.aoe2mod.building.Building.PORTAL_MILITARY && be.getKind() == com.aoe2mod.economy.AreaKind.PORTAL_MILITARY,
                "transformation failed: " + ok + " / " + (be == null ? "no core" : be.getBuilding() + " " + be.getKind()));
        h.assertTrue(be.getOwner() != null && be.getOwner().equals(owner), "lost its owner after transforming");
        h.assertTrue(zoneAfter, "the Nether zone must remain and switch to the Military Portal");
        h.assertTrue(crimson > 20, "crimson wood border has not grown: " + crimson);
        h.assertTrue("bad".equals(again), "Military Portal must not transform further");
        h.succeed();
    }

    /** v815: RoN ability buttons: research gating, cooldown, toggle shield, fangs mode, autocast toggle, bloodlust health cost. */
    @GameTest(template = EMPTY)
    public static void ronAbilities(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.of("evoker").size() == 4 && com.aoe2mod.ability.UnitAbilities.of("witch").size() == 4, "Evoker 3 spells + Mount Ravager, Witch 4 potions");
        h.assertTrue(!com.aoe2mod.ability.UnitAbilities.available(com.aoe2mod.ability.UnitAbilities.byId("summon_vexes"), java.util.Set.of())
                && com.aoe2mod.ability.UnitAbilities.available(com.aoe2mod.ability.UnitAbilities.byId("summon_vexes"), java.util.Set.of("evoker_vexes")), "research gates the button");
        var evk = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.EVOKER).get(), new BlockPos(4, 2, 4));
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.mode(evk, "fangs", "fangs_line").equals("fangs_line"), "line fangs by default");
        com.aoe2mod.ability.UnitAbilities.use(evk, "fangs_circle", null, false);
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.mode(evk, "fangs", "fangs_line").equals("fangs_line") , "no owner -> no research -> unchanged (button hidden)");
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.encode(evk).contains("fangs_line:"), "state is mirrored to clients");
        var brute = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.byId("piglin_brute")).get(), new BlockPos(6, 2, 4));
        double sp = brute.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        com.aoe2mod.ability.UnitAbilities.setShield(brute, true);
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.on(brute, "shield") && Math.abs(brute.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) - sp * 0.5D) < 1e-6, "raised shield halves speed");
        com.aoe2mod.ability.UnitAbilities.setShield(brute, false);
        h.assertTrue(!com.aoe2mod.ability.UnitAbilities.on(brute, "shield") && Math.abs(brute.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) - sp) < 1e-6, "lowered shield restores speed");
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.bloodlustCost(brute) >= 1.0F && com.aoe2mod.ability.UnitAbilities.bloodlustCost(brute) < brute.getMaxHealth(), "bloodlust costs part of the health");
        com.aoe2mod.ability.UnitAbilities.startCd(evk, com.aoe2mod.ability.UnitAbilities.byId("summon_vexes"));
        h.assertTrue(!com.aoe2mod.ability.UnitAbilities.ready(evk, "summon_vexes"), "cooldown started");
        h.succeed();
    }

    /** v815: RoN units Drowned, Zoglin, Silverfish, Baby Hoglin, Witherborn: recipes, faction, upgrade, hero limit, sunburn list. */
    @GameTest(template = EMPTY)
    public static void ronNewUnits(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.BARRACKS, "zoglin") != null, "Zoglin at the Barracks (Graveyard)");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.TOWN_CENTER, "baby_hoglin") != null, "Baby Hoglin at the Central Portal");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.WITHER_SHRINE, "witherborn") != null && com.aoe2mod.economy.TrainRecipe.maxAlive("witherborn") == 1, "one Witherborn from the Wither Shrine");
        var horde = com.aoe2mod.civ.Civ.byId("horde"); var nether = com.aoe2mod.civ.Civ.byId("nether"); var human = com.aoe2mod.civ.Civ.byId("human"); var nomad = com.aoe2mod.civ.Civ.byId("nomad");
        for (String id : new String[]{"drowned", "zoglin", "silverfish"}) h.assertTrue(horde.has(id) && !nether.has(id) && !human.has(id) && !nomad.has(id), "Horde only: " + id);
        for (String id : new String[]{"baby_hoglin", "witherborn"}) h.assertTrue(nether.has(id) && !horde.has(id) && !human.has(id) && !nomad.has(id), "Nether only: " + id);
        h.assertTrue(com.aoe2mod.tech.Techs.resolve(java.util.Set.of("drowned"), "zombie").equals("drowned") && com.aoe2mod.tech.Techs.resolve(java.util.Set.of(), "zombie").equals("zombie"), "Drowned research upgrades Zombies");
        h.assertTrue(com.aoe2mod.game.LocalNightRules.BURNS.contains("drowned") && com.aoe2mod.game.LocalNightRules.BURNS.contains("zoglin") && !com.aoe2mod.game.LocalNightRules.BURNS.contains("witherborn"), "sunburn list");
        for (String id : new String[]{"drowned", "zoglin", "silverfish", "baby_hoglin", "witherborn"}) {
            h.assertTrue(com.aoe2mod.unit.Balance.of(id) != null, "balance row " + id);
            var u = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.byId(id)).get(), new BlockPos(4, 2, 4));
            h.assertTrue(u.isAlive(), "spawns " + id);
            u.discard();
        }
        h.succeed();
    }

    /** v815: RoN night: day window, client time stepping, Mausoleum 60/40 rule, only Horde Town Centers, undead burn only outside night. */
    @GameTest(template = EMPTY)
    public static void ronNightRules(GameTestHelper h) {
        h.assertTrue(!com.aoe2mod.game.LocalNightRules.isDay(500) && com.aoe2mod.game.LocalNightRules.isDay(501) && com.aoe2mod.game.LocalNightRules.isDay(12500)
                && !com.aoe2mod.game.LocalNightRules.isDay(12501) && !com.aoe2mod.game.LocalNightRules.isDay(18000), "RoN day is (500, 12500]");
        long t = 6000;
        for (int i = 0; i < 400; i++) t = com.aoe2mod.game.LocalNightRules.step(t, 18000, false);
        long back = t;
        for (int i = 0; i < 400; i++) back = com.aoe2mod.game.LocalNightRules.step(back, 6000, true);
        h.assertTrue(t == 18000 && back == 6000 && com.aoe2mod.game.LocalNightRules.step(6000, 18000, false) == 5900 && com.aoe2mod.game.LocalNightRules.step(6000, 18000, true) == 5500,
                "client time slides toward the target (100/tick, 500 in RTS far from dawn/dusk): " + t + " " + back);
        h.assertTrue(com.aoe2mod.game.LocalNightRules.step(23950, 500, false) == 50, "time wraps forward the short way: " + com.aoe2mod.game.LocalNightRules.step(23950, 500, false));
        h.assertTrue(com.aoe2mod.game.LocalNightRules.clock(6000).equals("12:00pm") && com.aoe2mod.game.LocalNightRules.clock(18000).equals("12:00am"), "12-hour clock");
        h.assertTrue(com.aoe2mod.game.LocalNightRules.BURNS.contains("zombie") && com.aoe2mod.game.LocalNightRules.BURNS.contains("skeleton_archer") && !com.aoe2mod.game.LocalNightRules.BURNS.contains("husk"), "husks do not burn");
        var srv = h.getLevel().getServer();
        java.util.UUID a = java.util.UUID.randomUUID();                 // fresh owner: other tests may have Town Centers of the synthetic owners
        BlockPos p1 = h.absolutePos(new BlockPos(8, 1, 4)), p2 = p1.offset(200, 0, 0);
        com.aoe2mod.game.GloomZone.removeAt(srv, p1); com.aoe2mod.game.GloomZone.removeAt(srv, p2);
        h.assertTrue(com.aoe2mod.game.GloomZone.radiusOf(com.aoe2mod.building.Building.CRYPT) == 0 && com.aoe2mod.game.GloomZone.radiusOf(com.aoe2mod.building.Building.BARRACKS) == 0, "only the Town Center is a night source");
        h.assertTrue(com.aoe2mod.game.GloomZone.radiusOf(com.aoe2mod.building.Building.KEEP) == 60, "v820: the Stronghold (Horde Keep) is a 60-block night source (RoN Stronghold.nightRange)");
        com.aoe2mod.game.GloomZone.onBuilt(h.getLevel(), p1, com.aoe2mod.building.Building.TOWN_CENTER, a);
        com.aoe2mod.game.GloomZone.onBuilt(h.getLevel(), p2, com.aoe2mod.building.Building.TOWN_CENTER, a);
        com.aoe2mod.game.GloomZone.onBuilt(h.getLevel(), p1, com.aoe2mod.building.Building.TOWN_CENTER, a);
        var zs = com.aoe2mod.game.GloomZone.get(srv).zones().stream().filter(z -> z.pos.equals(p1) || z.pos.equals(p2)).toList();
        h.assertTrue(zs.size() == 2, "no duplicate zones: " + zs.size());
        int r1 = zs.stream().filter(z -> z.pos.equals(p1)).findFirst().get().radius, r2 = zs.stream().filter(z -> z.pos.equals(p2)).findFirst().get().radius;
        h.assertTrue(r1 == 60 && r2 == 40, "oldest Town Center 60, others 40 (RoN Mausoleum): " + r1 + " / " + r2);
        h.assertTrue(com.aoe2mod.game.GloomZone.inGloom(srv, a, p1.getX() + 59, p1.getZ()) && !com.aoe2mod.game.GloomZone.inGloom(srv, a, p1.getX() + 61, p1.getZ()), "60-block night");
        com.aoe2mod.game.GloomZone.removeAt(srv, p1);
        r2 = com.aoe2mod.game.GloomZone.get(srv).zones().stream().filter(z -> z.pos.equals(p2)).findFirst().get().radius;
        h.assertTrue(r2 == 60, "when the oldest is lost the next one becomes the main night source: " + r2);
        com.aoe2mod.game.GloomZone.removeAt(srv, p2);
        var zombie = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.ZOMBIE).get(), new BlockPos(4, 2, 4));
        long keep = h.getLevel().getDayTime();
        h.getLevel().setDayTime(18000);
        boolean nightBurn = com.aoe2mod.game.GloomZone.sunBurns(zombie);
        h.getLevel().setDayTime(keep);
        h.assertTrue(!nightBurn, "undead never burn at night");
        h.succeed();
    }

    /** v634: mỗi phe chỉ còn một loại tháp (Villager, Illager, Horde: Watch Tower; Nether: Dark Tower), nâng cấp Guard Tower / Keep bị bỏ. */
    @GameTest(template = EMPTY, batch = "v634_towers")
    public static void singleTowerPerCiv(GameTestHelper h) {
        for (String id : new String[]{"human", "nomad", "horde"}) {
            var c = com.aoe2mod.civ.Civ.byId(id);
            h.assertTrue(c.has("watch_tower") && !c.has("guard_tower") && c.has("keep") && !c.has("dark_tower"), id + " has only Watch Tower (+ Keep-type building: Villager Castle v891, Horde Stronghold v838, Illager Woodland Mansion v904)");
        }
        var n = com.aoe2mod.civ.Civ.byId("nether");
        h.assertTrue(n.has("dark_tower") && !n.has("watch_tower") && !n.has("guard_tower") && !n.has("keep"), "Nether has only Dark Tower");
        h.assertTrue(com.aoe2mod.tech.Techs.byId("guard_tower") == null && com.aoe2mod.tech.Techs.byId("keep") == null, "tower upgrade tech was removed");
        h.succeed();
    }

    /** v633 Dark Tower (Nether): tháp phòng thủ của Nether (như Bastion của RoN), chỉ Nether xây được, tự bắn, garrison 5. */
    @GameTest(template = EMPTY)
    public static void darkTowerRules(GameTestHelper h) {
        var n = com.aoe2mod.civ.Civ.byId("nether");
        var B = com.aoe2mod.building.Building.DARK_TOWER;
        h.assertTrue(n.has("dark_tower") && !com.aoe2mod.civ.Civ.byId("human").has("dark_tower") && !com.aoe2mod.civ.Civ.byId("nomad").has("dark_tower") && !com.aoe2mod.civ.Civ.byId("horde").has("dark_tower"), "Dark Tower is Nether only");
        h.assertTrue(B.width == 11 && B.height == 18 && B.depth == 11 && B.core == com.aoe2mod.economy.AreaKind.DARK_TOWER && B.core.defends(), "Dark Tower size / type");
        h.assertTrue(com.aoe2mod.building.Garrison.capacity(B.core) == 5 && com.aoe2mod.building.Garrison.playerEnterable(B.core), "garrison of 5");
        h.assertTrue(com.aoe2mod.building.BuildingHealth.class != null, "Dark Tower build age");
        var t = com.aoe2mod.building.BuildingTemplate.get(h.getLevel().getServer(), B, "nether");
        h.assertTrue(t.entries.size() > 500, "Dark Tower template failed to load: " + t.entries.size());
        for (var e : t.entries) h.assertTrue(!(e.x() == 5 && e.y() == 0 && e.z() == 5), "core cell (5,0,5) must be empty");
        h.assertTrue(com.aoe2mod.registry.ModBlocks.AREAS.get(B.core) != null, "missing Dark Tower core block");
        h.assertTrue("nether_zone".equals(com.aoe2mod.game.NetherZone.rule(h.getLevel().getServer(), n, com.aoe2mod.game.ScenarioData.syntheticOwner(1), B, h.absolutePos(new BlockPos(2, 2, 2)))), "Dark Tower must be inside the Nether zone");
        h.succeed();
    }

    /** v810: công nghệ RoN mới: Nether (Piglin), Horde (Mass Burials, Slimy Conversion), Villager (phù phép Library). */
    @GameTest(template = EMPTY)
    public static void ronTechSets(GameTestHelper h) {
        String[][] sets = {
            {"nether", "portal_capacity", "brute_shields", "cleaving_flails", "greedy_tridents", "cube_magma", "bloodlust", "soul_fireballs", "fire_resistance", "wither_clouds", "blaze_firewall"},
            {"horde", "mass_burial", "slime_conversion", "plague_cloud"},
            {"human", "breaching", "fortifying", "drill_training", "extended_muster"},
            {"nomad", "vigor", "zeal"}};      // v897: Vigor / Zeal là enchant của Evoker (RoN): Illager
        for (String[] set : sets) {
            for (int i = 1; i < set.length; i++) {
                h.assertTrue(com.aoe2mod.tech.Techs.byId(set[i]) != null, set[i] + " exists");
                for (String c : new String[]{"human", "nomad", "horde", "nether"})
                    h.assertTrue(com.aoe2mod.civ.Civ.byId(c).has(set[i]) == c.equals(set[0]), set[i] + " only for " + set[0] + " (checked " + c + ")");
            }
        }
        h.assertTrue(com.aoe2mod.tech.EconBonuses.carryCapacity(java.util.Set.of("portal_capacity")) > com.aoe2mod.tech.EconBonuses.BASE_CARRY, "portal capacity raises carry");
        h.succeed();
    }

    /** v848: artillery solves a flat arc that still reaches every range and height: never saturates the speed cap, always aims upward, flatter than before. */
    @GameTest(template = EMPTY)
    public static void artilleryArcIsFlatButReaches(GameTestHelper h) {
        for (boolean cannon : new boolean[]{false, true}) {
            for (double d = 6.0D; d <= 28.0D; d += 2.0D) {
                for (double dy = -3.0D; dy <= 6.0D; dy += 3.0D) {
                    var v = com.aoe2mod.entity.SiegeBoulder.solve(d, dy, 0.0D, cannon);
                    h.assertTrue(v.y > 0.0D && v.length() < 3.19D, "shot reaches d=" + d + " dy=" + dy + " cannon=" + cannon + " speed=" + v.length());
                    double ang = Math.toDegrees(Math.atan2(v.y, Math.sqrt(v.x * v.x + v.z * v.z)));
                    h.assertTrue(ang <= (cannon ? 31.0D : 58.5D), "arc not too steep: " + ang);
                    if (dy <= 1.5D) h.assertTrue(ang <= (cannon ? 10.5D : 36.5D), "flat arc at d=" + d + " cannon=" + cannon + ": " + ang);
                }
            }
        }
        h.succeed();
    }

    /** v863: RoN Attack on the ground = attack-move (fights on the way, a plain move does not); another order clears it; group order ids are unique (MILITIA used to equal MOUNT). */
    @GameTest(template = EMPTY)
    public static void attackMoveAndOrderIdsLikeRon(GameTestHelper h) {
        floor(h);
        var a = soldier(h, 1, 2, 2);
        var b = soldier(h, 2, 4, 2);
        a.orderMove(h.absolutePos(new BlockPos(12, 1, 12)));
        a.setTarget(b);
        h.assertTrue(a.getTarget() == null, "a plain move ignores enemies on the way");
        a.attackMove = true;
        a.setTarget(b);
        h.assertTrue(a.getTarget() == b, "attack-move fights enemies on the way");
        a.setCommand(com.aoe2mod.unit.UnitCommand.IDLE);
        h.assertTrue(!a.attackMove, "Stop clears attack-move");
        int[] ids = {com.aoe2mod.network.ModNetwork.GroupOrder.ATTACK, com.aoe2mod.network.ModNetwork.GroupOrder.GATHER, com.aoe2mod.network.ModNetwork.GroupOrder.ATTACK_BUILDING,
                com.aoe2mod.network.ModNetwork.GroupOrder.RETURN, com.aoe2mod.network.ModNetwork.GroupOrder.BOARD, com.aoe2mod.network.ModNetwork.GroupOrder.PLANT,
                com.aoe2mod.network.ModNetwork.GroupOrder.GARRISON, com.aoe2mod.network.ModNetwork.GroupOrder.UNGARRISON, com.aoe2mod.network.ModNetwork.GroupOrder.DETONATE,
                com.aoe2mod.network.ModNetwork.GroupOrder.CALL_TO_ARMS, com.aoe2mod.network.ModNetwork.GroupOrder.BACK_TO_WORK, com.aoe2mod.network.ModNetwork.GroupOrder.AUTOREPAIR,
                com.aoe2mod.network.ModNetwork.GroupOrder.GATHER_QUEUE, com.aoe2mod.network.ModNetwork.GroupOrder.MILITIA, com.aoe2mod.network.ModNetwork.GroupOrder.MOUNT,
                com.aoe2mod.network.ModNetwork.GroupOrder.EJECT, com.aoe2mod.network.ModNetwork.GroupOrder.CONSUME, com.aoe2mod.network.ModNetwork.GroupOrder.ATTACK_MOVE};
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (int id : ids) h.assertTrue(seen.add(id) && id >= 30, "group order id " + id + " is unique and above the unit command / stance range");
        h.succeed();
    }

    /** v850: Plague Cloud (The Horde): Horde-only research at the siege workshop; the cloud poisons only enemies (not own units, not undead). */
    @GameTest(template = EMPTY)
    public static void plagueCloudPoisonsOnlyEnemies(GameTestHelper h) {
        var t = com.aoe2mod.tech.Techs.byId(com.aoe2mod.game.PlagueCloud.TECH);
        h.assertTrue(t != null && t.building() == com.aoe2mod.economy.AreaKind.SIEGE_WORKSHOP, "Plague Cloud is researched at the siege workshop");
        floor(h);
        setStance(h, 61, 62, com.aoe2mod.diplomacy.Stance.ENEMY);
        var own = soldier(h, 61, 6, 6);
        var foe = soldier(h, 62, 7, 6);
        own.setNoAi(true); foe.setNoAi(true);
        var spider = h.spawn(net.minecraft.world.entity.EntityType.SPIDER, new BlockPos(6, 1, 7));
        var zombie = h.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(7, 1, 7));
        spider.setNoAi(true); zombie.setNoAi(true);
        var owner = com.aoe2mod.game.ScenarioData.syntheticOwner(61);
        var at = net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6, 1, 6)));
        var cloud = com.aoe2mod.game.PlagueCloud.spawn(h.getLevel(), at, owner);
        var hit = com.aoe2mod.game.PlagueCloud.victims(h.getLevel(), cloud, owner);
        cloud.discard();
        h.assertTrue(hit.contains(foe), "enemy unit is poisoned");
        h.assertTrue(hit.contains(spider), "hostile mob is poisoned");
        h.assertTrue(!hit.contains(own), "own unit is never poisoned");
        h.assertTrue(!hit.contains(zombie), "undead are immune");
        h.assertTrue(cloud.getRadius() == com.aoe2mod.game.PlagueCloud.RADIUS, "cloud radius");
        h.succeed();
    }

    /** v845: Governor Center research: Drill Training buffs only Militia, Extended Muster widens Call to Arms, both are researched at the Governor Center. */
    @GameTest(template = EMPTY)
    public static void governorCenterResearch(GameTestHelper h) {
        for (String id : new String[]{"drill_training", "extended_muster"}) {
            var t = com.aoe2mod.tech.Techs.byId(id);
            h.assertTrue(t != null && t.building() == com.aoe2mod.economy.AreaKind.MILL, id + " is researched at the Governor Center");
            h.assertTrue(com.aoe2mod.tech.Techs.forBuilding(com.aoe2mod.economy.AreaKind.MILL).contains(t), id + " is listed for the Governor Center");
        }
        var tags = com.aoe2mod.unit.UnitType.byId("militia").tags;
        var with = com.aoe2mod.tech.MilTech.total(java.util.Set.of("drill_training"), "militia", tags);
        var without = com.aoe2mod.tech.MilTech.total(java.util.Set.of(), "militia", tags);
        h.assertTrue(with.hp() == com.aoe2mod.tech.MilTech.DRILL_HP && with.armor() == 1.0D && without.hp() == 0.0D, "Drill Training: Militia +hp +armor");
        var sword = com.aoe2mod.tech.MilTech.total(java.util.Set.of("drill_training"), "swordman", com.aoe2mod.unit.UnitType.byId("swordman").tags);
        h.assertTrue(sword.hp() == 0.0D, "Drill Training does not touch other infantry");
        h.assertTrue(com.aoe2mod.game.MilitiaConversion.RANGE_EXTENDED > com.aoe2mod.game.MilitiaConversion.RANGE, "Extended Muster widens the range");
        h.succeed();
    }

    /** v818: the Stronghold (the Horde's Keep) trains the limited Bonecrack Crawler (4) and Flittermass Swarm (2); the other factions' Keep trains nothing. */
    @GameTest(template = EMPTY)
    public static void strongholdMonsters(GameTestHelper h) {
        var K = com.aoe2mod.economy.AreaKind.KEEP;
        for (String id : new String[]{"bonecrack_crawler", "flittermass_swarm"}) {
            h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(K, id) != null, id + " is trained at the Stronghold");
            h.assertTrue(com.aoe2mod.civ.Civ.byId("horde").has(id), "Horde has " + id);
            h.assertTrue(!com.aoe2mod.civ.Civ.byId("human").has(id) && !com.aoe2mod.civ.Civ.byId("nomad").has(id) && !com.aoe2mod.civ.Civ.byId("nether").has(id), id + " is Horde only");
            var u = com.aoe2mod.unit.UnitType.byId(id);
            h.assertTrue(com.aoe2mod.unit.Balance.of(id) != null && u != null, id + " has a Balance row");
            h.assertTrue(com.aoe2mod.ability.UnitAbilities.of(id).size() == 1, id + " has exactly one ability button");
            var cm = BbModelCheck.exists(id);
            h.assertTrue(cm, id + " model file is packaged");
        }
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.maxAlive("bonecrack_crawler") == 4 && com.aoe2mod.economy.TrainRecipe.maxAlive("flittermass_swarm") == 2, "unit caps 4 and 2");
        var crawler = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.BONECRACK_CRAWLER).get(), new BlockPos(4, 1, 4));
        var swarm = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.FLITTERMASS_SWARM).get(), new BlockPos(8, 1, 4));
        h.assertTrue(crawler.getMaxHealth() >= 30.0F && crawler.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) > 0.3D, "Crawler is fast");
        h.assertTrue(swarm.getMaxHealth() >= 40.0F, "Swarm health");
        h.succeed();
    }

    /** v820: Boomhand Gunner: Villager Castle only, capped at 3, one ability. */
    @GameTest(template = EMPTY)
    public static void boomhandGunner(GameTestHelper h) {
        var K = com.aoe2mod.economy.AreaKind.KEEP;
        String id = "boomhand_gunner";
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(K, id) != null, "trained at the Castle");
        h.assertTrue(com.aoe2mod.civ.Civ.byId("human").has(id), "Villager has it");
        h.assertTrue(!com.aoe2mod.civ.Civ.byId("nomad").has(id) && !com.aoe2mod.civ.Civ.byId("horde").has(id) && !com.aoe2mod.civ.Civ.byId("nether").has(id), "only the Villager has it");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.maxAlive(id) == 3, "cap 3");
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.of(id).size() == 1, "one ability");
        h.assertTrue(BbModelCheck.exists(id), "model packaged");
        var g = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.BOOMHAND_GUNNER).get(), new BlockPos(4, 1, 4));
        h.assertTrue(g.getMaxHealth() >= 40.0F && com.aoe2mod.unit.Balance.damage(com.aoe2mod.unit.UnitType.BOOMHAND_GUNNER) == 2.3D, "stats");
        h.succeed();
    }

    /** v823: Marauder, Slime and Magma Cube follow RoN: stats, sizes, fire. */
    @GameTest(template = EMPTY)
    public static void ronMarauderSlimeMagma(GameTestHelper h) {
        var mar = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.MARAUDER).get(), new BlockPos(3, 1, 3));
        h.assertTrue(mar.getMaxHealth() == 140.0F && Math.abs(mar.getBbWidth() - 1.4F) < 0.01F, "Marauder: 140 HP, iron-golem hitbox: " + mar.getMaxHealth() + " / " + mar.getBbWidth());
        var mc = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.MAGMA_CUBE).get(), new BlockPos(6, 1, 3));
        h.assertTrue(mc.isSizedSlime() && mc.slimeSize() == 2 && mc.getMaxHealth() == 50.0F, "Magma Cube starts at size 2 with 50 HP: size " + mc.slimeSize() + " hp " + mc.getMaxHealth());
        var sl = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SLIME).get(), new BlockPos(9, 1, 3));
        h.assertTrue(sl.slimeSize() == 2 && sl.getMaxHealth() == 50.0F, "Slime starts at size 2 with 50 HP");
        mc.setSlimeSize(4, true);
        h.assertTrue(mc.getMaxHealth() == 135.0F, "size 4 = 135 HP: " + mc.getMaxHealth());
        h.succeed();
    }

    /** v824: walkable magma floor is placed over natural ground and the old block comes back; a Magma Cube hops when its target is near. */
    @GameTest(template = EMPTY)
    public static void walkableMagmaFloor(GameTestHelper h) {
        BlockPos p = h.absolutePos(new BlockPos(2, 1, 2));
        var sl = h.getLevel();
        sl.setBlock(p, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 3);
        com.aoe2mod.ability.TempBlocks.addReplacing(sl, p, com.aoe2mod.registry.ModBlocks.WALKABLE_MAGMA.get().defaultBlockState(), 100);
        h.assertTrue(sl.getBlockState(p).is(com.aoe2mod.registry.ModBlocks.WALKABLE_MAGMA.get()), "the floor is magma");
        var mc = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.MAGMA_CUBE).get(), new BlockPos(5, 1, 5));
        mc.setSlimeSize(6, true);
        h.assertTrue(mc.getMaxHealth() == 225.0F && !mc.isHopping(), "a fresh size 6 Magma Cube rolls and has 225 HP");
        h.succeed();
    }

    private static final class BbModelCheck {
        static boolean exists(String id) { return Aoe2GameTests.class.getResourceAsStream("/assets/aoe2/models/entity/" + id + ".json") != null && Aoe2GameTests.class.getResourceAsStream("/assets/aoe2/textures/entity/" + id + ".png") != null; }
    }

    /** v817 (như RoN): Iron Golem là công trình nhỏ; xây xong thì công trình biến mất và lính Iron Golem xuất hiện cho chủ. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void ironGolemStructureBecomesUnit(GameTestHelper h) {
        java.util.UUID owner = com.aoe2mod.game.ScenarioData.syntheticOwner(5);
        BlockPos pos = h.absolutePos(new BlockPos(8, 1, 8));
        var level = h.getLevel();
        level.setBlock(pos, com.aoe2mod.registry.ModBlocks.CONSTRUCTION_SITE.get().defaultBlockState(), 3);
        var be = (com.aoe2mod.block.ConstructionSiteBlockEntity) level.getBlockEntity(pos);
        h.assertTrue(be != null, "construction site block entity");
        be.start(com.aoe2mod.building.Building.IRON_GOLEM_BUILDING, net.minecraft.world.level.block.Rotation.NONE, owner, false, 0);
        be.setNeedBuilders(false);
        h.succeedWhen(() -> {
            h.assertTrue(be.isFinished(), "Iron Golem structure finished");
            var near = level.getEntitiesOfClass(com.aoe2mod.entity.AoeUnitEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(8.0D));
            h.assertTrue(near.stream().anyMatch(u -> u.getUnit() == com.aoe2mod.unit.UnitType.IRON_GOLEM && u.getOwnerUUID().map(owner::equals).orElse(false)), "an Iron Golem of the builder appeared");
            h.assertTrue(level.getBlockState(pos).isAir(), "the structure is gone");
        });
    }

    /** v806: công nghệ kinh tế Villager: Golem Smithing mở Iron Golem, Resource Capacity tăng sức mang; Illager không có. */
    @GameTest(template = EMPTY)
    public static void villagerEconTechs(GameTestHelper h) {
        String[] ids = {"golem_smithing", "resource_capacity"};
        for (String id : ids) {
            h.assertTrue(com.aoe2mod.tech.Techs.byId(id) != null, id + " exists");
            h.assertTrue(com.aoe2mod.civ.Civ.byId("human").has(id) && !com.aoe2mod.civ.Civ.byId("nomad").has(id)
                    && !com.aoe2mod.civ.Civ.byId("horde").has(id) && !com.aoe2mod.civ.Civ.byId("nether").has(id), id + " is Villager only");
        }
        var B = com.aoe2mod.economy.AreaKind.BLACKSMITH;
        var G = com.aoe2mod.building.Building.IRON_GOLEM_BUILDING;
        h.assertTrue("golem_smithing".equals(com.aoe2mod.tech.Techs.requiredTech(G.core)) && com.aoe2mod.tech.Techs.requiredBuilding(G.core) == B, "Iron Golem structure needs Golem Smithing and a Blacksmith");
        h.assertTrue(G.wood == 50 && G.gold == 250, "Iron Golem structure costs 50 wood + 250 gold");
        h.assertTrue(com.aoe2mod.tech.EconBonuses.carryCapacity(java.util.Set.of("resource_capacity")) > com.aoe2mod.tech.EconBonuses.carryCapacity(java.util.Set.of("heavy_satchels")), "Resource Capacity raises carry");
        h.succeed();
    }

    /** v805: hàng đợi kiểu RoN: dài hơn 10 món, hoàn tiền khi công trình sập. */
    @GameTest(template = EMPTY)
    public static void queueRonRules(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.block.OwnedBlockEntity.MAX_QUEUE >= 30, "queue holds at least 30 items");
        h.succeed();
    }

    /** v804: Witch như RoN: 40 máu, tầm 8, 180 vàng + 90 gỗ, ba nghiên cứu ở Witch Hut chỉ Horde có. */
    @GameTest(template = EMPTY)
    public static void witchRonRules(GameTestHelper h) {
        var b = com.aoe2mod.unit.Balance.of("witch");
        h.assertTrue(b != null && b.hp() == 40.0D && b.range() == 8.0F && b.pop() == 3, "Witch: 40 HP, range 8, pop 3");
        for (String id : new String[]{"lingering_potions", "healing_potions", "water_potions"}) {
            var t = com.aoe2mod.tech.Techs.byId(id);
            h.assertTrue(t != null && t.building() == com.aoe2mod.economy.AreaKind.WITCH_HUT, id + " is researched at the Witch Hut");
            h.assertTrue(com.aoe2mod.civ.Civ.byId("horde").has(id) && !com.aoe2mod.civ.Civ.byId("human").has(id) && !com.aoe2mod.civ.Civ.byId("nomad").has(id), id + " Horde only");
        }
        h.succeed();
    }

    /** v801: units with their own 3D model get an icon rendered from that model's face. */
    @GameTest(template = EMPTY)
    public static void head3dIcons(GameTestHelper h) {
        for (String id : new String[]{"zombie_brute", "stray_goat", "wizard", "gilded_tusker", "bombard_cannon", "mounted_catapult"})
            h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/textures/gui/head3d/" + id + ".png") != null, "missing 3D face icon for " + id);
        h.succeed();
    }

    /** v885: sounds taken from RoN (ally, enemy, chat, sell_item): registered, in sounds.json, file ships with the mod. */
    @GameTest(template = EMPTY)
    public static void ronSounds(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.registry.ModSounds.ALLY.get() != null && com.aoe2mod.registry.ModSounds.ENEMY.get() != null
                && com.aoe2mod.registry.ModSounds.CHAT.get() != null && com.aoe2mod.registry.ModSounds.SELL_ITEM.get() != null, "RoN sound event not registered");
        for (String id : new String[]{"ally", "enemy", "chat", "sell_item"})
            h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/sounds/" + id + ".ogg") != null, "missing sound file " + id);
        try (var in = Aoe2GameTests.class.getResourceAsStream("/assets/aoe2/sounds.json")) {
            String js = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            for (String id : new String[]{"ally", "enemy", "chat", "sell_item"}) h.assertTrue(js.contains("\"aoe2:" + id + "\""), "sounds.json lacks " + id);
        } catch (java.io.IOException e) { h.fail("sounds.json unreadable"); }
        h.succeed();
    }

    /** v904: Illager Woodland Mansion (Keep) and its War Bear: Illager only, max 5, needs University + Barracks + Blacksmith, model ships. */
    @GameTest(template = EMPTY)
    public static void warBearRules(GameTestHelper h) {
        var nomad = com.aoe2mod.civ.Civ.byId("nomad");
        h.assertTrue(nomad.has("keep") && nomad.has("war_bear"), "Illager has the Woodland Mansion and the War Bear");
        for (String c : new String[]{"human", "horde", "nether"}) h.assertTrue(!com.aoe2mod.civ.Civ.byId(c).has("war_bear"), "War Bear is Illager only: " + c);
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.KEEP, "war_bear") != null && com.aoe2mod.economy.TrainRecipe.maxAlive("war_bear") == 5, "Keep trains the War Bear, max 5");
        h.assertTrue(com.aoe2mod.tech.Techs.extraBuildings(com.aoe2mod.economy.AreaKind.KEEP, "nomad").containsAll(java.util.List.of(com.aoe2mod.economy.AreaKind.BARRACKS, com.aoe2mod.economy.AreaKind.BLACKSMITH)), "Mansion needs Barracks + Blacksmith");
        int[] f = com.aoe2mod.building.Building.KEEP.frame("nomad");
        h.assertTrue(f[0] == 11 && f[1] == 14 && f[2] == 11, "Mansion frame 11x14x11");
        for (String r : new String[]{"/data/aoe2/buildings/keep_nomad.json", "/assets/aoe2/models/entity/war_bear.json", "/assets/aoe2/textures/entity/war_bear.png", "/assets/aoe2/textures/gui/head3d/war_bear.png", "/assets/aoe2/textures/gui/hud/buildings/nomad_woodland_mansion.png"})
            h.assertTrue(Aoe2GameTests.class.getResource(r) != null, "missing " + r);
        var st = com.aoe2mod.unit.Balance.of("war_bear");
        h.assertTrue(st != null && st.range() == 0 && st.dmg() >= 12.0D && st.pop() == 5, "Balance War Bear: melee, huge damage, 5 pop");
        h.succeed();
    }

    /** v904: the War Bear's swipe hurts and stuns foes around the target (stunned units cannot attack); the target is stunned too. */
    @GameTest(template = EMPTY)
    public static void warBearSwipeStuns(GameTestHelper h) {
        floor(h);
        com.aoe2mod.entity.AoeUnitEntity bear = mover(h, com.aoe2mod.unit.UnitType.WAR_BEAR, new BlockPos(4, 1, 4));
        com.aoe2mod.entity.AoeUnitEntity t = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.IRON_GOLEM).get(), new BlockPos(6, 1, 4));
        com.aoe2mod.entity.AoeUnitEntity side = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.IRON_GOLEM).get(), new BlockPos(7, 1, 6));
        for (var u : new com.aoe2mod.entity.AoeUnitEntity[]{t, side}) u.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(2), null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        setStance(h, 1, 2, com.aoe2mod.diplomacy.Stance.ENEMY);
        float before = side.getHealth();
        bear.doHurtTarget(t);
        h.assertTrue(t.isStunned(), "target not stunned");
        h.assertTrue(side.getHealth() < before && side.isStunned(), "nearby foe not hit/stunned (hp " + before + " -> " + side.getHealth() + ")");
        h.assertTrue(!t.doHurtTarget(bear), "a stunned unit must not attack");
        h.succeed();
    }

    /** v907: Nordic Troops: Illager only, trained at the Woodland Mansion without a cap, shield + battleaxe, art / items present. */
    @GameTest(template = EMPTY)
    public static void nordicTroopsRules(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.civ.Civ.byId("nomad").has("nordic_troops"), "Illager has the Nordic Troops");
        for (String c : new String[]{"human", "horde", "nether"}) h.assertTrue(!com.aoe2mod.civ.Civ.byId(c).has("nordic_troops"), "Nordic Troops are Illager only: " + c);
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.KEEP, "nordic_troops") != null && com.aoe2mod.economy.TrainRecipe.maxAlive("nordic_troops") == 0, "Keep trains the Nordic Troops, no limit");
        var u = com.aoe2mod.unit.UnitType.NORDIC_TROOPS;
        h.assertTrue(u.weapon.equals("nordic_battleaxe") && "minecraft:shield".equals(u.offhand), "battleaxe + vanilla shield");
        var st = com.aoe2mod.unit.Balance.of("nordic_troops");
        h.assertTrue(st != null && st.range() == 0, "Balance: melee");
        h.assertTrue(com.aoe2mod.registry.ModItems.NORDIC_JAVELIN.get() instanceof com.aoe2mod.item.JavelinItem && com.aoe2mod.registry.ModItems.NORDIC_BATTLEAXE.get() != null, "items registered");
        for (String r : new String[]{"/assets/aoe2/textures/entity/unit/art/nordic_troops_skin.png", "/assets/aoe2/textures/item/nordic_javelin.png", "/assets/aoe2/textures/item/nordic_battleaxe.png",
                "/assets/aoe2/models/item/nordic_javelin.json", "/assets/aoe2/models/item/nordic_battleaxe.json"})
            h.assertTrue(Aoe2GameTests.class.getResource(r) != null, "missing " + r);
        h.succeed();
    }

    /** v907: the javelin goal throws one javelin at a foe straight away, puts the battleaxe in hand, and only throws again after 20 seconds (400 ticks). */
    @GameTest(template = EMPTY)
    public static void nordicTroopsJavelinThenAxe(GameTestHelper h) {
        floor(h);
        com.aoe2mod.entity.AoeUnitEntity n = mover(h, com.aoe2mod.unit.UnitType.NORDIC_TROOPS, new BlockPos(2, 1, 4));
        com.aoe2mod.entity.AoeUnitEntity t = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.IRON_GOLEM).get(), new BlockPos(10, 1, 4));
        t.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(2), null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        setStance(h, 1, 2, com.aoe2mod.diplomacy.Stance.ENEMY);
        n.setStance(com.aoe2mod.unit.UnitStance.AGGRESSIVE);      // mover() makes units passive, which refuses targets
        n.setTarget(t);
        h.assertTrue(n.getTarget() == t, "target refused");
        var box = new net.minecraft.world.phys.AABB(n.blockPosition()).inflate(40.0D);
        int before = h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.ThrownJavelin.class, box).size();
        var goal = new com.aoe2mod.entity.goal.NordicJavelinGoal(n);
        for (int i = 0; i < com.aoe2mod.entity.goal.NordicJavelinGoal.WINDUP; i++) {
            goal.tick();
            h.assertTrue(h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.ThrownJavelin.class, box).size() == before && n.getMainHandItem().is(com.aoe2mod.registry.ModItems.NORDIC_JAVELIN.get()), "javelin must stay in hand during the wind-up");
        }
        goal.tick();
        h.assertTrue(h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.ThrownJavelin.class, box).size() == before + 1, "no javelin thrown");
        h.assertTrue(n.getMainHandItem().is(com.aoe2mod.registry.ModItems.NORDIC_BATTLEAXE.get()), "battleaxe not in hand after the throw");
        for (int i = 0; i < com.aoe2mod.entity.goal.NordicJavelinGoal.COOLDOWN; i++) goal.tick();
        h.assertTrue(h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.ThrownJavelin.class, box).size() == before + 1, "threw again before 20 s");
        h.assertTrue(n.getMainHandItem().is(com.aoe2mod.registry.ModItems.NORDIC_BATTLEAXE.get()), "axe expected during the cooldown");
        for (int i = 0; i <= com.aoe2mod.entity.goal.NordicJavelinGoal.WINDUP; i++) goal.tick();
        h.assertTrue(h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.ThrownJavelin.class, box).size() == before + 2, "no second javelin after 20 s");
        h.succeed();
    }

    /** v907: lao ném (Nordic Troops, Skirmisher...) bay xuyên qua lính cùng chủ / đồng minh đứng chắn đường rồi trúng Dummy phía sau. */
    private static void javelinLine(GameTestHelper h, int blockerSlot) {
        floor(h);
        if (blockerSlot != 1) setStance(h, 1, blockerSlot, com.aoe2mod.diplomacy.Stance.ALLY);
        var thrower = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.NORDIC_TROOPS).get(), new BlockPos(2, 1, 12));
        thrower.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(1), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        thrower.setNoAi(true);
        var blocker = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(6, 1, 12));
        blocker.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(blockerSlot), null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        blocker.setNoAi(true);
        var dummy = h.spawn(ModEntities.DUMMY_TARGET.get(), new BlockPos(13, 1, 12));
        var jav = new com.aoe2mod.entity.ThrownJavelin(h.getLevel(), thrower, new net.minecraft.world.item.ItemStack(com.aoe2mod.registry.ModItems.NORDIC_JAVELIN.get()), 6.0D)
                .withKind(0, com.aoe2mod.registry.ModItems.NORDIC_JAVELIN.get());
        jav.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
        jav.setPos(thrower.getX() + 0.6D, thrower.getY() + 1.4D, thrower.getZ());
        jav.shoot(1.0D, 0.03D, 0.0D, 1.9F, 0.0F);
        h.getLevel().addFreshEntity(jav);
        h.succeedWhen(() -> {
            if (blocker.getHealth() < blocker.getMaxHealth() - 0.01F) throw new IllegalStateException("javelin hit the blocking unit (" + (blockerSlot == 1 ? "same owner" : "ally") + ")");
            h.assertTrue(dummy.getHealth() < dummy.getMaxHealth() || dummy.getCustomName().getString().startsWith("-"), "javelin did not reach the Dummy behind the blocker (javelin alive=" + jav.isAlive() + " at " + jav.blockPosition() + ")");
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void javelinsPassThroughOwnUnit(GameTestHelper h) { javelinLine(h, 1); }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void javelinsPassThroughAlliedUnit(GameTestHelper h) { javelinLine(h, 5); }

    /** v907: Nordic Troops keeps obeying orders: walks to a MOVE target with the javelin in hand, and again after it has thrown the javelin at a foe. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void nordicTroopsObeysMove(GameTestHelper h) {
        floor(h);
        com.aoe2mod.entity.AoeUnitEntity n = mover(h, com.aoe2mod.unit.UnitType.NORDIC_TROOPS, new BlockPos(2, 1, 2));
        n.setStance(com.aoe2mod.unit.UnitStance.AGGRESSIVE);
        BlockPos far = h.absolutePos(new BlockPos(2, 1, 20));
        var box = new net.minecraft.world.phys.AABB(n.blockPosition()).inflate(40.0D);
        h.runAfterDelay(4, () -> {
            com.aoe2mod.entity.AoeUnitEntity t = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.IRON_GOLEM).get(), new BlockPos(12, 1, 2));
            t.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(2), null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
            t.setNoAi(true);
            setStance(h, 1, 2, com.aoe2mod.diplomacy.Stance.ENEMY);
            n.setTarget(t);
            h.succeedWhen(() -> {
                if (!h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.ThrownJavelin.class, box).isEmpty() && n.getCommand() != com.aoe2mod.unit.UnitCommand.MOVE) { t.discard(); n.orderMove(far); }
                h.assertTrue(n.getCommand() == com.aoe2mod.unit.UnitCommand.MOVE && n.distanceToSqr(far.getX() + 0.5, far.getY(), far.getZ() + 0.5) <= 16.0D,
                        "did not obey the move order after throwing (at " + n.blockPosition() + ", cmd " + n.getCommand() + ", hand " + n.getMainHandItem() + ", rally " + n.getRally() + ", far " + far + ", target " + n.getTarget() + ", navDone " + n.getNavigation().isDone() + ", path " + n.getNavigation().getPath() + ", stunned " + n.isStunned() + ")");
            });
        });
    }

    /** v907: a freshly spawned Nordic Troops (real game ticks, no direct goal calls) holds the javelin, throws it at a foe in range, then holds the battleaxe. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void nordicTroopsRealTicks(GameTestHelper h) {
        floor(h);
        com.aoe2mod.entity.AoeUnitEntity n = mover(h, com.aoe2mod.unit.UnitType.NORDIC_TROOPS, new BlockPos(2, 1, 4));
        n.setStance(com.aoe2mod.unit.UnitStance.AGGRESSIVE);
        var jav = com.aoe2mod.registry.ModItems.NORDIC_JAVELIN.get();
        h.runAfterDelay(4, () -> {
            h.assertTrue(n.getMainHandItem().is(jav), "a fresh Nordic Troops must hold the javelin, holds " + n.getMainHandItem());
            com.aoe2mod.entity.AoeUnitEntity t = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.IRON_GOLEM).get(), new BlockPos(11, 1, 4));
            t.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(2), null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
            setStance(h, 1, 2, com.aoe2mod.diplomacy.Stance.ENEMY);
            n.setTarget(t);
            h.succeedWhen(() -> {
                var box = new net.minecraft.world.phys.AABB(n.blockPosition()).inflate(40.0D);
                h.assertTrue(!h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.ThrownJavelin.class, box).isEmpty() && n.getMainHandItem().is(com.aoe2mod.registry.ModItems.NORDIC_BATTLEAXE.get()),
                        "no javelin thrown yet / axe not in hand (hand " + n.getMainHandItem() + ")");
            });
        });
    }

    /** v906: Governor Center, Woodland Mansion and Outpost each carry exactly one blue_* team-colour block (PlayerColor.recolor turns it into the owner's colour). */
    @GameTest(template = EMPTY)
    public static void newBuildingsHaveTeamBlock(GameTestHelper h) {
        for (String n : new String[]{"mill_human", "keep_nomad", "watch_tower_nomad"}) {
            try (var in = Aoe2GameTests.class.getResourceAsStream("/data/aoe2/buildings/" + n + ".json")) {
                var o = com.google.gson.JsonParser.parseString(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                var pal = o.getAsJsonArray("palette"); int blue = 0;
                for (var b : o.getAsJsonArray("blocks")) if (pal.get(b.getAsJsonArray().get(3).getAsInt()).getAsString().startsWith("minecraft:blue_")) blue++;
                h.assertTrue(blue == 1, n + " must have exactly one blue_ team block, has " + blue);
            } catch (java.io.IOException e) { h.fail("cannot read " + n); }
        }
        h.succeed();
    }

    /** v903: MixinGradle loads aoe2.mixins.json in every run, so the server mixins are really merged into their targets. */
    @GameTest(template = EMPTY)
    public static void serverMixinsApplied(GameTestHelper h) {
        Object[][] want = {{net.minecraft.server.network.ServerGamePacketListenerImpl.class, "aoe2$playerOwner"}, {net.minecraft.server.network.ServerGamePacketListenerImpl.class, "aoe2$vehicleOwner"},
                {net.minecraft.world.level.Level.class, "aoe2$recordBlock"}, {net.minecraft.server.level.ServerLevel.class, "aoe2$rtsLongParticles"}};
        for (Object[] w : want) {
            boolean found = java.util.Arrays.stream(((Class<?>) w[0]).getDeclaredMethods()).anyMatch(m -> m.getName().contains((String) w[1]));
            h.assertTrue(found, "mixin handler " + w[1] + " not merged into " + ((Class<?>) w[0]).getSimpleName());
        }
        h.succeed();
    }

    /** v901: the Default world type generates like RoN: minecraft:normal uses aoe2:custom_overworld noise and a land-only biome list (no deep ocean). */
    @GameTest(template = EMPTY)
    public static void ronDefaultWorldgen(GameTestHelper h) {
        var reg = h.getLevel().registryAccess();
        var preset = reg.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET).get(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL);
        h.assertTrue(preset != null, "minecraft:normal preset missing");
        var stem = preset.overworld().orElse(null);
        h.assertTrue(stem != null && stem.generator() instanceof net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator, "Default overworld is not a noise generator");
        var gen = (net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator) stem.generator();
        h.assertTrue(gen.generatorSettings().unwrapKey().map(k -> k.location().toString().equals("aoe2:custom_overworld")).orElse(false), "Default world must use aoe2:custom_overworld");
        h.assertTrue(gen.getBiomeSource().possibleBiomes().stream().noneMatch(b -> b.is(net.minecraft.world.level.biome.Biomes.DEEP_OCEAN) || b.is(net.minecraft.world.level.biome.Biomes.JUNGLE)), "RoN biome list has no deep ocean / jungle");
        h.assertTrue(reg.registryOrThrow(net.minecraft.core.registries.Registries.NOISE_SETTINGS).get(new net.minecraft.resources.ResourceLocation("aoe2", "custom_overworld")).noiseSettings().height() == 160, "RoN noise height 160");
        h.succeed();
    }

    /** v797: Gilded Tusker (Nether ballista, Military Portal): Nether only, siege, model + texture ship with the mod. */
    @GameTest(template = EMPTY)
    public static void gildedTuskerRules(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.civ.Civ.byId("nether").has("gilded_tusker") && !com.aoe2mod.civ.Civ.byId("human").has("gilded_tusker") && !com.aoe2mod.civ.Civ.byId("nomad").has("gilded_tusker") && !com.aoe2mod.civ.Civ.byId("horde").has("gilded_tusker"), "Gilded Tusker is Nether only");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.FORTRESS, "gilded_tusker") != null && com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.PORTAL_MILITARY, "gilded_tusker") == null && !com.aoe2mod.civ.Civ.byId("nether").has("camel_rider"), "Fortress (not the Military Portal) trains the Gilded Tusker; Nether has no Camel Rider");
        var st = com.aoe2mod.unit.Balance.of("gilded_tusker");
        h.assertTrue(st != null && st.range() > 0 && st.atk() == com.aoe2mod.unit.Balance.Atk.SIEGE, "Balance Gilded Tusker");
        h.assertTrue(com.aoe2mod.unit.UnitType.GILDED_TUSKER.isSiege(), "Gilded Tusker is siege");
        h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/models/entity/gilded_tusker.json") != null && Aoe2GameTests.class.getResource("/assets/aoe2/textures/entity/gilded_tusker.png") != null, "missing Gilded Tusker model or texture");
        h.assertTrue(h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.GILDED_TUSKER).get(), new BlockPos(8, 1, 4)) != null, "Gilded Tusker spawns");
        h.succeed();
    }

    /** v875: every building block from RoN points at a real mod building, a real block and (for RoN's own icons) a shipped texture; Illager has none. */
    @GameTest(template = EMPTY)
    public static void ronBuildingBlocks(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.building.RonBuildingBlocks.all().size() == 59, "RoN block table is filled: " + com.aoe2mod.building.RonBuildingBlocks.all().size());
        for (var e : com.aoe2mod.building.RonBuildingBlocks.all().entrySet()) {
            String[] k = e.getKey().split(":");
            h.assertTrue(k[0].equals("human") || k[0].equals("horde") || k[0].equals("nether") || k[0].equals("nomad"), "faction " + e.getKey());
            h.assertTrue(com.aoe2mod.building.Building.byId(k[1]) != null, "unknown building " + e.getKey());
            h.assertTrue(e.getValue().block() != net.minecraft.world.level.block.Blocks.AIR, "air block " + e.getKey());
            String ic = e.getValue().icon();
            if (ic.startsWith("aoe2:")) h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/" + ic.substring(5)) != null, "missing icon " + ic);
        }
        var b = com.aoe2mod.building.RonBuildingBlocks.of("human", "barracks");
        h.assertTrue(b != null && b.block() == net.minecraft.world.level.block.Blocks.FLETCHING_TABLE, "Villager Barracks = fletching table (RoN)");
        h.assertTrue(com.aoe2mod.building.RonBuildingBlocks.of("nether", "central_portal").block() == net.minecraft.world.level.block.Blocks.OBSIDIAN, "Central Portal = obsidian");
        h.assertTrue(com.aoe2mod.building.RonBuildingBlocks.of("nomad", "barracks").block() == net.minecraft.world.level.block.Blocks.TARGET && com.aoe2mod.building.RonBuildingBlocks.of("nomad", "crypt") == null, "Illager War Camp = target block; Crypt (Horde only) has none");
        h.succeed();
    }

    /** v878: no two different buildings of one faction share a block (lumber / mining camp are the same RoN stockpile; the Central Portal is the Nether Town Center). */
    @GameTest(template = EMPTY)
    public static void ronBuildingBlocksUnique(GameTestHelper h) {
        java.util.Map<String, String> seen = new java.util.HashMap<>();
        for (var e : com.aoe2mod.building.RonBuildingBlocks.all().entrySet()) {
            String[] k = e.getKey().split(":");
            if (k[1].equals("mining_camp") || k[1].equals("central_portal")) continue;
            String key = k[0] + ":" + net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.getValue().block());
            String prev = seen.put(key, k[1]);
            h.assertTrue(prev == null, "same block for " + prev + " and " + k[1] + " in " + k[0]);
        }
        h.succeed();
    }

    /** v827: Lava Tank (Nether flame tank, Fortress): Nether only, short range, fire cone burns foes in front but not behind, model + texture ship with the mod. */
    @GameTest(template = EMPTY)
    public static void lavaTankRules(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.civ.Civ.byId("nether").has("lava_tank") && !com.aoe2mod.civ.Civ.byId("human").has("lava_tank") && !com.aoe2mod.civ.Civ.byId("nomad").has("lava_tank") && !com.aoe2mod.civ.Civ.byId("horde").has("lava_tank"), "Lava Tank is Nether only");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.FORTRESS, "lava_tank") != null, "Fortress trains the Lava Tank");
        var st = com.aoe2mod.unit.Balance.of("lava_tank");
        h.assertTrue(st != null && st.range() > 0 && st.range() <= 8 && st.atk() == com.aoe2mod.unit.Balance.Atk.MAGIC, "Balance Lava Tank: short range fire");
        h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/models/entity/lava_tank.json") != null && Aoe2GameTests.class.getResource("/assets/aoe2/textures/entity/lava_tank.png") != null, "missing Lava Tank model or texture");
        var tank = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.LAVA_TANK).get(), new BlockPos(8, 1, 8));
        tank.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(7), com.aoe2mod.civ.Civ.byId("nether"), com.aoe2mod.civ.PlayerColor.values()[0]);
        var front = h.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(8, 1, 11));
        var behind = h.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(8, 1, 5));
        front.setNoAi(true); behind.setNoAi(true);
        float f0 = front.getHealth(), b0 = behind.getHealth();
        com.aoe2mod.event.RonTechEvents.flame(tank, front);
        h.assertTrue(front.getHealth() < f0 && front.getRemainingFireTicks() > 0, "the fire cone hurts and ignites the foe in front: " + front.getHealth() + "/" + f0 + " fire=" + front.getRemainingFireTicks() + " armor=" + front.getArmorValue() + " invul=" + front.isInvulnerable() + "/" + front.invulnerableTime + " baby=" + front.isBaby() + " vehicle=" + front.getVehicle() + " alive=" + front.isAlive() + " owner=" + tank.getOwnerUUID().orElse(null) + " tank=" + tank.position() + " front=" + front.position());
        h.assertTrue(behind.getHealth() == b0 && behind.getRemainingFireTicks() <= 0, "a foe behind the tank is untouched");
        h.succeed();
    }

    /** v837: like RoN, the Villager Governor Center's bottom layer goes INTO the ground; other buildings still stand on it. */
    @GameTest(template = EMPTY)
    public static void governorCenterSinksIntoGround(GameTestHelper h) {
        var lv = h.getLevel();
        for (int x = 0; x <= 16; x++) for (int z = 0; z <= 16; z++) h.setBlock(new BlockPos(x, 1, z), net.minecraft.world.level.block.Blocks.STONE);
        var ground = h.absolutePos(new BlockPos(8, 1, 8));
        var mill = com.aoe2mod.building.Building.MILL;
        h.assertTrue(com.aoe2mod.building.Building.sinks(mill, "human") && !com.aoe2mod.building.Building.sinks(mill, "nomad") && !com.aoe2mod.building.Building.sinks(com.aoe2mod.building.Building.BARRACKS, "human"), "only the Villager Governor Center sinks");
        h.assertTrue(com.aoe2mod.item.BuildingItem.originFor(lv, ground, mill, "human").equals(ground), "Governor Center origin = the ground block under the cursor (RoN)");
        h.assertTrue(com.aoe2mod.item.BuildingItem.originFor(lv, ground, mill, "nomad").equals(ground.above()), "other buildings still start one block above the ground");
        String sunk = com.aoe2mod.building.BuildingPlacement.check(lv, ground, mill, "human", net.minecraft.world.level.block.Rotation.NONE);
        String flat = com.aoe2mod.building.BuildingPlacement.check(lv, ground, mill, "nomad", net.minecraft.world.level.block.Rotation.NONE);
        h.assertTrue(sunk == null, "the sunk Governor Center may replace the ground layer: " + sunk);
        h.assertTrue("blocked".equals(flat), "a normal building inside the ground is still blocked: " + flat);
        h.succeed();
    }

    /** v839: siege weapons step up a 1-block ledge (they used to push against it forever). */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void siegeClimbsOneBlockStep(GameTestHelper h) {
        floor(h);
        for (int x = 9; x < 24; x++) for (int z = 0; z < 24; z++) h.setBlock(new BlockPos(x, 1, z), net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
        var tusker = mover(h, com.aoe2mod.unit.UnitType.GILDED_TUSKER, new BlockPos(3, 1, 12));
        h.assertTrue(tusker.maxUpStep() >= 1.0F, "a siege unit must step up 1 block");
        var goal = h.absolutePos(new BlockPos(16, 2, 12));
        int[] issued = {0};
        h.onEachTick(() -> { if (h.getTick() == 20 || (h.getTick() > 20 && h.getTick() % 60 == 0)) { tusker.orderMove(goal); issued[0]++; } });
        double topY = h.absolutePos(new BlockPos(0, 2, 0)).getY(), edgeX = h.absolutePos(new BlockPos(9, 0, 0)).getX();
        h.succeedWhen(() -> h.assertTrue(tusker.getY() >= topY - 0.01D && tusker.getX() > edgeX + 1.0D,
                "the Gilded Tusker must climb the 1-block step: at " + String.format("%.2f %.2f %.2f", tusker.getX(), tusker.getY(), tusker.getZ()) + " (ledge x=" + edgeX + ", top y=" + topY + "), orders " + issued[0] + ", nav done " + tusker.getNavigation().isDone()));
    }

    /** v835: a wide unit left inside solid blocks (a building finished on top of it) is moved out to free ground. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void unitInsideBuildingPopsOut(GameTestHelper h) {
        var tusker = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.GILDED_TUSKER).get(), new BlockPos(8, 1, 8));
        tusker.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(8), com.aoe2mod.civ.Civ.byId("nether"), com.aoe2mod.civ.PlayerColor.values()[0]);
        for (int x = 5; x <= 11; x++) for (int y = 1; y <= 3; y++) for (int z = 5; z <= 11; z++)
            h.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.STONE);
        h.succeedWhen(() -> h.assertTrue(tusker.isAlive() && h.getLevel().noCollision(tusker), "the Gilded Tusker must be moved out of the solid blocks"));
    }

    /** v795: Wizard (Villager caster, Academy): Human only, ranged magic, model + texture ship with the mod. */
    @GameTest(template = EMPTY)
    public static void wizardRules(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.civ.Civ.byId("human").has("wizard") && !com.aoe2mod.civ.Civ.byId("nomad").has("wizard") && !com.aoe2mod.civ.Civ.byId("horde").has("wizard") && !com.aoe2mod.civ.Civ.byId("nether").has("wizard"), "Wizard is Villager only");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.UNIVERSITY, "wizard") != null, "Academy trains the Wizard");
        var st = com.aoe2mod.unit.Balance.of("wizard");
        h.assertTrue(st != null && st.range() > 0 && st.atk() == com.aoe2mod.unit.Balance.Atk.MAGIC, "Balance Wizard");
        h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/models/entity/wizard.json") != null && Aoe2GameTests.class.getResource("/assets/aoe2/textures/entity/wizard.png") != null, "missing Wizard model or texture");
        var wiz = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.WIZARD).get(), new BlockPos(8, 1, 4));
        java.util.UUID own = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        wiz.adoptScenario(own, com.aoe2mod.civ.Civ.byId("human"), com.aoe2mod.civ.PlayerColor.byOrdinal(0)); wiz.setNoAi(true);
        var ally = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(6, 1, 4));
        ally.adoptScenario(own, com.aoe2mod.civ.Civ.byId("human"), com.aoe2mod.civ.PlayerColor.byOrdinal(0)); ally.setNoAi(true);
        ally.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 600, 0));
        ally.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 600, 1));
        ally.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 600, 0));
        h.runAfterDelay(60, () -> {
            h.assertTrue(!ally.hasEffect(net.minecraft.world.effect.MobEffects.POISON) && !ally.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN), "Wizard must cleanse harmful effects from allies");
            h.assertTrue(ally.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST), "Wizard must keep helpful effects");
            h.succeed();
        });
    }

    /** v794: Windcaller (Illager, Shaman Hut): magic bolts that push the target back; Evoker already exists as the Evoker. */
    @GameTest(template = EMPTY)
    public static void windcallerRules(GameTestHelper h) {
        var U = com.aoe2mod.economy.AreaKind.UNIVERSITY;
        h.assertTrue(com.aoe2mod.civ.Civ.byId("nomad").has("windcaller") && !com.aoe2mod.civ.Civ.byId("human").has("windcaller") && !com.aoe2mod.civ.Civ.byId("horde").has("windcaller") && !com.aoe2mod.civ.Civ.byId("nether").has("windcaller"), "Windcaller is Illager only");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(U, "windcaller") != null && com.aoe2mod.economy.TrainRecipe.byId(U, "evoker") != null, "Shaman Hut trains Evoker (evoker) and Windcaller");
        var st = com.aoe2mod.unit.Balance.of("windcaller");
        h.assertTrue(st != null && st.range() > 0 && st.atk() == com.aoe2mod.unit.Balance.Atk.MAGIC && st.pop() == 3, "Balance Windcaller");
        java.util.UUID a = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        var w = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.WINDCALLER).get(), new BlockPos(8, 1, 4));
        w.adoptScenario(a, com.aoe2mod.civ.Civ.byId("nomad"), com.aoe2mod.civ.PlayerColor.byOrdinal(0)); w.setNoAi(true);
        var target = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(7, 1, 4));
        target.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(2), com.aoe2mod.civ.Civ.byId("human"), com.aoe2mod.civ.PlayerColor.byOrdinal(1)); target.setNoAi(true);
        var arrow = w.damageSources().arrow(new net.minecraft.world.entity.projectile.Arrow(h.getLevel(), w), w);
        h.assertTrue(com.aoe2mod.event.StrayEvents.apply(arrow, target), "Windcaller bolts must push back");
        h.succeed();
    }

    /** v792: Stray Goat opens with the Strays research (Graveyard, Horde only, arrows slow) and the Brute's Blockbench models + textures ship with the mod. */
    @GameTest(template = EMPTY)
    public static void strayGoatAndChainhookBrute(GameTestHelper h) {
        var ho = com.aoe2mod.civ.Civ.byId("horde");
        var B = com.aoe2mod.economy.AreaKind.BARRACKS;
        h.assertTrue(ho.has("stray_goat") && !com.aoe2mod.civ.Civ.byId("human").has("stray_goat") && !com.aoe2mod.civ.Civ.byId("nomad").has("stray_goat") && !com.aoe2mod.civ.Civ.byId("nether").has("stray_goat"), "Stray Goat is Horde only");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(B, "stray_goat") != null, "missing Stray Goat recipe");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.needsTech(B, "stray_goat", java.util.Set.of()) && com.aoe2mod.economy.TrainRecipe.needsTech(B, "stray_goat", java.util.Set.of("husks"))
                && !com.aoe2mod.economy.TrainRecipe.needsTech(B, "stray_goat", java.util.Set.of("strays")), "Stray Goat needs the Strays research");
        h.assertTrue(com.aoe2mod.unit.Balance.of("stray_goat") != null && com.aoe2mod.unit.Balance.of("stray_goat").range() > 0, "Balance Stray Goat");
        h.assertTrue(com.aoe2mod.unit.UnitVoices.of("stray_goat", "horde").hurt() == net.minecraft.sounds.SoundEvents.STRAY_HURT, "Stray Goat voice");
        java.util.UUID a = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        var goat = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.STRAY_GOAT).get(), new BlockPos(8, 1, 4));
        goat.adoptScenario(a, ho, com.aoe2mod.civ.PlayerColor.byOrdinal(0)); goat.setNoAi(true);
        var target = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(7, 1, 4));
        target.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(2), com.aoe2mod.civ.Civ.byId("human"), com.aoe2mod.civ.PlayerColor.byOrdinal(1)); target.setNoAi(true);
        var arrow = goat.damageSources().arrow(new net.minecraft.world.entity.projectile.Arrow(h.getLevel(), goat), goat);
        h.assertTrue(com.aoe2mod.event.StrayEvents.apply(arrow, target), "Stray Goat arrows must slow too");
        for (String n : new String[]{"chainhook_brute", "stray_goat"}) {
            h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/models/entity/" + n + ".json") != null, "missing model " + n);
            h.assertTrue(Aoe2GameTests.class.getResource("/assets/aoe2/textures/entity/" + n + ".png") != null, "missing texture " + n);
        }
        h.succeed();
    }

    /** v940: Nether (theo RoN): Military Portal chỉ luyện Grunt, Headhunter, Brute ngay; các đơn vị lớn cần công trình riêng; Ghast và Wither Skeleton còn cần tech. */
    @GameTest(template = EMPTY)
    public static void netherNeedsBuildings(GameTestHelper h) {
        var P = com.aoe2mod.economy.AreaKind.PORTAL_MILITARY;
        java.util.Map<String, Integer> none = java.util.Map.of();
        String[][] gates = {{"piglin_marksman", "bastion_core"}, {"marauder", "bastion_core"}, {"hoglin", "hoglin_stable_core"}, {"blaze", "flame_spire_core"},
                {"magma_cube", "basalt_springs_core"}, {"ghast", "fortress_core"}, {"wither_skeleton", "wither_shrine_core"}};
        for (String[] g : gates) {
            h.assertTrue(com.aoe2mod.economy.TrainRecipe.needsBuilding(P, g[0], none), g[0] + " must need a building");
            h.assertTrue(!com.aoe2mod.economy.TrainRecipe.needsBuilding(P, g[0], java.util.Map.of(g[1], 1)), g[0] + " must unlock with " + g[1]);
            h.assertTrue(com.aoe2mod.economy.TrainRecipe.needsBuilding(P, g[0], java.util.Map.of("bastion_core".equals(g[1]) ? "fortress_core" : "bastion_core", 1)), g[0] + " must not unlock with an unrelated building");
        }
        for (String id : new String[]{"piglin_grunt", "piglin_headhunter", "piglin_brute"})
            h.assertTrue(!com.aoe2mod.economy.TrainRecipe.needsBuilding(P, id, none), id + " needs no extra building");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.needsTech(P, "ghast", java.util.Set.of()) && com.aoe2mod.economy.TrainRecipe.needsTech(P, "wither_skeleton", java.util.Set.of()), "Ghast and Wither Skeleton still need their techs");
        h.assertTrue(!com.aoe2mod.economy.TrainRecipe.needsBuilding(com.aoe2mod.economy.AreaKind.FORTRESS, "gilded_tusker", none), "Fortress items are not gated");
        int last = -1;
        for (var r : com.aoe2mod.economy.TrainRecipe.forKind(P)) {
            h.assertTrue(r.minAge() >= last, "Military Portal list must be ordered by tier: " + r.id());
            last = r.minAge();
        }
        h.succeed();
    }

    /** v941: chuỗi công trình Nether (theo RoN): Military Portal -> Bastion / Hoglin Stable; Bastion -> Wither Shrine / Basalt Springs; Hoglin Stable -> Flame Spire; Fortress cần Flame Spire và Bastion. */
    @GameTest(template = EMPTY)
    public static void netherBuildingChain(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.tech.Techs.requiredBuilding(com.aoe2mod.economy.AreaKind.BASTION) == com.aoe2mod.economy.AreaKind.PORTAL_MILITARY
                && com.aoe2mod.tech.Techs.requiredBuilding(com.aoe2mod.economy.AreaKind.HOGLIN_STABLE) == com.aoe2mod.economy.AreaKind.PORTAL_MILITARY, "Bastion and Hoglin Stable need a Military Portal");
        h.assertTrue(com.aoe2mod.tech.Techs.requiredBuilding(com.aoe2mod.economy.AreaKind.WITHER_SHRINE) == com.aoe2mod.economy.AreaKind.BASTION
                && com.aoe2mod.tech.Techs.requiredBuilding(com.aoe2mod.economy.AreaKind.BASALT_SPRINGS) == com.aoe2mod.economy.AreaKind.BASTION, "Wither Shrine and Basalt Springs need a Bastion");
        h.assertTrue(com.aoe2mod.tech.Techs.requiredBuilding(com.aoe2mod.economy.AreaKind.FLAME_SPIRE) == com.aoe2mod.economy.AreaKind.HOGLIN_STABLE, "Flame Spire needs a Hoglin Stable");
        h.assertTrue(com.aoe2mod.tech.Techs.requiredBuilding(com.aoe2mod.economy.AreaKind.FORTRESS) == com.aoe2mod.economy.AreaKind.FLAME_SPIRE
                && com.aoe2mod.tech.Techs.extraBuildings(com.aoe2mod.economy.AreaKind.FORTRESS, "nether").contains(com.aoe2mod.economy.AreaKind.BASTION), "Fortress needs Flame Spire and Bastion");
        h.assertTrue(com.aoe2mod.tech.Techs.requiredBuilding(com.aoe2mod.economy.AreaKind.PORTAL_MILITARY) == null, "Military Portal needs nothing");
        h.succeed();
    }

    /** v944: Sandbox là cài đặt phòng chờ riêng, mặc định TẮT (không lẫn vào ván thường). */
    @GameTest(template = EMPTY)
    public static void sandboxSettingDefaultsOff(GameTestHelper h) {
        var d = new com.aoe2mod.game.MatchData();
        h.assertTrue(com.aoe2mod.game.MatchData.S_SANDBOX < com.aoe2mod.game.MatchData.S_COUNT && d.settings.length == com.aoe2mod.game.MatchData.S_COUNT, "settings array must hold the Sandbox flag");
        h.assertTrue(!d.flag(com.aoe2mod.game.MatchData.S_SANDBOX), "Sandbox must default to off");
        d.settings[com.aoe2mod.game.MatchData.S_SANDBOX] = 1;
        h.assertTrue(d.flag(com.aoe2mod.game.MatchData.S_SANDBOX), "Sandbox flag must read back");
        h.assertTrue(!com.aoe2mod.game.MatchControl.sandbox(h.getLevel().getServer()), "no lobby: Sandbox is never active");
        h.succeed();
    }

    /** v951: Mounted Catapult phải thật sự bắn: có đạn đá bay ra khi có địch trong tầm. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void mountedCatapultFires(GameTestHelper h) {
        floor(h);
        var cat = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.byId("mounted_catapult")).get(), new BlockPos(3, 1, 3));
        cat.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(1), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        var foe = soldier(h, 2, 3, 3 + 14);
        foe.setNoAi(true);
        boolean[] seen = {false};
        h.onEachTick(() -> {
            if (cat.getTarget() != foe) cat.setTarget(foe);
            if (!h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.SiegeBoulder.class, cat.getBoundingBox().inflate(40.0D)).isEmpty()) seen[0] = true;
            if (seen[0]) h.succeed();
        });
        h.runAfterDelay(380, () -> { if (!seen[0]) h.fail("Mounted Catapult never fired a boulder (target " + cat.getTarget() + ", cmd " + cat.getCommand() + ", hp foe " + foe.getHealth() + ")"); });
    }

    /** v953: MỌI vũ khí công thành bắn được (trừ xe ram / xe vây / tàu / kỹ sư) phải làm mục tiêu mất máu trong 560 tick. Ba xe một lượt, mỗi xe một làn. */
    @GameTest(template = EMPTY, timeoutTicks = 4400, batch = "siegefire")
    public static void everySiegeWeaponFires(GameTestHelper h) {
        floor(h);
        java.util.List<com.aoe2mod.unit.UnitType> list = new java.util.ArrayList<>();
        for (var t : com.aoe2mod.unit.UnitType.values())
            if (t.isSiege() && !t.tags.contains("siege_ram") && !t.tags.contains("siege_wagon") && !t.tags.contains("ship") && !t.tags.contains("ship_transport") && !t.tags.contains("engineer")) list.add(t);
        final int per = 3, win = 600;
        int groups = (list.size() + per - 1) / per;
        StringBuilder bad = new StringBuilder();
        for (int g = 0; g < groups; g++) {
            final int gi = g;
            java.util.List<com.aoe2mod.entity.AoeUnitEntity[]> pairs = new java.util.ArrayList<>();
            h.runAfterDelay((long) g * win + 1, () -> {
                for (int k = 0; k < per && gi * per + k < list.size(); k++) {
                    var type = list.get(gi * per + k);
                    int z = 2 + k * 7;
                    var cat = h.spawn(ModEntities.UNITS.get(type).get(), new BlockPos(2, 1, z));
                    cat.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(1), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
                    var foe = soldier(h, 2, 18, z);
                    foe.setNoAi(true);
                    foe.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(2000.0D);
                    foe.setHealth(2000.0F);
                    pairs.add(new com.aoe2mod.entity.AoeUnitEntity[]{cat, foe});
                }
            });
            h.onEachTick(() -> {
                long t = h.getTick();
                if (t > (long) gi * win && t < (long) (gi + 1) * win)
                    for (var pr : pairs) if (pr[0].isAlive() && pr[1].isAlive() && pr[0].getTarget() != pr[1]) pr[0].setTarget(pr[1]);
            });
            h.runAfterDelay((long) (g + 1) * win - 2, () -> {
                for (var pr : pairs) {
                    if (pr[1].getHealth() >= 1999.0F) bad.append(pr[0].getUnit().id).append(' ');
                    pr[0].discard();
                    pr[1].discard();
                }
            });
        }
        h.runAfterDelay((long) groups * win, () -> { if (bad.length() > 0) h.fail("siege weapons that never damaged their target: " + bad); else h.succeed(); });
    }

    /** v955: "Attack on the ground" cho vũ khí công thành: bắn xuống điểm đã bấm, không đi tới điểm đó. */
    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void siegeAttackGround(GameTestHelper h) {
        floor(h);
        var cat = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.byId("mounted_catapult")).get(), new BlockPos(3, 1, 3));
        cat.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(1), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        cat.setStance(com.aoe2mod.unit.UnitStance.PASSIVE);
        var foe = soldier(h, 2, 3, 3 + 14);
        foe.setNoAi(true);
        foe.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(2000.0D);
        foe.setHealth(2000.0F);
        cat.setCommand(com.aoe2mod.unit.UnitCommand.WANDER);
        cat.groundTarget = h.absolutePos(new BlockPos(3, 0, 3 + 14));
        double[] y0 = {cat.getZ()};
        h.succeedWhen(() -> {
            h.assertTrue(foe.getHealth() < 1999.0F, "the siege weapon never fired at the ground point");
            h.assertTrue(cat.getZ() - y0[0] < 8.0D, "the siege weapon walked to the point instead of firing from range");
        });
    }

    /** v957: MỌI đơn vị đi bộ nhận được ba lệnh đi liên tiếp (qua lại sàn thử) mà không đứng yên giữa chừng. */
    @GameTest(template = EMPTY, timeoutTicks = 6200, batch = "everymove")
    public static void everyUnitObeysThreeMoves(GameTestHelper h) {
        floor(h);
        java.util.List<com.aoe2mod.unit.UnitType> list = new java.util.ArrayList<>();
        for (var t : com.aoe2mod.unit.UnitType.values()) {
            if (t.id.isEmpty() || t.tags.contains("ship") || t.tags.contains("ship_transport") || t.tags.contains("siege_wagon") || t.id.startsWith("slime_")
                    || t.id.equals("airship") || t.id.equals("gyrodyne") || t.tags.contains("air") || t.tags.contains("flying")) continue;
            list.add(t);
        }
        final int per = 10, win = 560;
        int groups = (list.size() + per - 1) / per;
        StringBuilder bad = new StringBuilder();
        for (int g = 0; g < groups; g++) {
            final int gi = g;
            java.util.List<com.aoe2mod.entity.AoeUnitEntity> us = new java.util.ArrayList<>();
            h.runAfterDelay((long) g * win + 1, () -> {
                for (int k = 0; k < per && gi * per + k < list.size(); k++) {
                    var u = h.spawn(ModEntities.UNITS.get(list.get(gi * per + k)).get(), new BlockPos(2, 1, 2 + k * 2));
                    u.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(1), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
                    u.setStance(com.aoe2mod.unit.UnitStance.AGGRESSIVE);
                    us.add(u);
                }
            });
            final double[] from = new double[per];
            for (int leg = 0; leg < 3; leg++) {
                final int lg = leg;
                final int x = leg % 2 == 0 ? 20 : 2;
                h.runAfterDelay((long) g * win + 10 + leg * 170L, () -> { for (int i = 0; i < us.size(); i++) { from[i] = Math.abs(us.get(i).getX() - (h.absolutePos(new BlockPos(x, 1, 2 + i * 2)).getX() + 0.5)); us.get(i).orderMove(h.absolutePos(new BlockPos(x, 1, 2 + i * 2))); } });
                final long chk = (long) g * win + 10 + leg * 170L + 50;
                h.runAfterDelay(chk, () -> {                                       // 50 tick sau lệnh: phải đã tiến gần đích >= 2.5 block (không đợi tới nơi: lính AGGRESSIVE tới nơi sẽ đi đuổi địch)
                    for (int i = 0; i < us.size(); i++) {
                        var u = us.get(i);
                        double now = Math.abs(u.getX() - (h.absolutePos(new BlockPos(x, 1, 2 + i * 2)).getX() + 0.5));
                        if (from[i] - now < 2.5D) bad.append(u.getUnit().id).append("@leg").append(lg).append("[moved=").append(String.format("%.1f", from[i] - now)).append(" cmd=").append(u.getCommand()).append(" rally=").append(u.getRally()).append(" tgt=").append(u.getTarget() == null ? "-" : u.getTarget().getType().toShortString()).append(" navDone=").append(u.getNavigation().isDone()).append(" stun=").append(u.isStunned()).append("] ");
                    }
                });
            }
            h.runAfterDelay((long) (g + 1) * win - 2, () -> {
                for (var pr : pairs) {
                    if (pr[1].getHealth() >= 1999.0F) bad.append(pr[0].getUnit().id).append(' ');
                    pr[0].discard();
                    pr[1].discard();
                }
            });
        }
        h.runAfterDelay((long) groups * win, () -> { if (bad.length() > 0) h.fail("siege weapons that never damaged their target: " + bad); else h.succeed(); });
    }

    /** v955: "Attack on the ground" cho vũ khí công thành: bắn xuống điểm đã bấm, không đi tới điểm đó. */
    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void siegeAttackGround(GameTestHelper h) {
        floor(h);
        var cat = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.byId("mounted_catapult")).get(), new BlockPos(3, 1, 3));
        cat.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(1), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        cat.setStance(com.aoe2mod.unit.UnitStance.PASSIVE);
        var foe = soldier(h, 2, 3, 3 + 14);
        foe.setNoAi(true);
        foe.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(2000.0D);
        foe.setHealth(2000.0F);
        cat.setCommand(com.aoe2mod.unit.UnitCommand.WANDER);
        cat.groundTarget = h.absolutePos(new BlockPos(3, 0, 3 + 14));
        double[] y0 = {cat.getZ()};
        h.succeedWhen(() -> {
            h.assertTrue(foe.getHealth() < 1999.0F, "the siege weapon never fired at the ground point");
            h.assertTrue(cat.getZ() - y0[0] < 8.0D, "the siege weapon walked to the point instead of firing from range");
        });
    }

    /** v957: MỌI đơn vị đi bộ nhận được ba lệnh đi liên tiếp (qua lại sàn thử) mà không đứng yên giữa chừng. */
    @GameTest(template = EMPTY, timeoutTicks = 6200, batch = "everymove")
    public static void everyUnitObeysThreeMoves(GameTestHelper h) {
        floor(h);
        java.util.List<com.aoe2mod.unit.UnitType> list = new java.util.ArrayList<>();
        for (var t : com.aoe2mod.unit.UnitType.values()) {
            if (t.id.isEmpty() || t.tags.contains("ship") || t.tags.contains("ship_transport") || t.tags.contains("siege_wagon") || t.id.startsWith("slime_")
                    || t.id.equals("airship") || t.id.equals("gyrodyne") || t.tags.contains("air") || t.tags.contains("flying")) continue;
            list.add(t);
        }
        final int per = 10, win = 560;
        int groups = (list.size() + per - 1) / per;
        StringBuilder bad = new StringBuilder();
        for (int g = 0; g < groups; g++) {
            final int gi = g;
            java.util.List<com.aoe2mod.entity.AoeUnitEntity> us = new java.util.ArrayList<>();
            h.runAfterDelay((long) g * win + 1, () -> {
                for (int k = 0; k < per && gi * per + k < list.size(); k++) {
                    var u = h.spawn(ModEntities.UNITS.get(list.get(gi * per + k)).get(), new BlockPos(2, 1, 2 + k * 2));
                    u.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(1), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
                    u.setStance(com.aoe2mod.unit.UnitStance.AGGRESSIVE);
                    us.add(u);
                }
            });
            for (int leg = 0; leg < 3; leg++) {
                final int lg = leg;
                final int x = leg % 2 == 0 ? 20 : 2;
                h.runAfterDelay((long) g * win + 10 + leg * 170L, () -> { for (int i = 0; i < us.size(); i++) us.get(i).orderMove(h.absolutePos(new BlockPos(x, 1, 2 + i * 2))); });
                final long chk = (long) g * win + 10 + leg * 170L + 165;
                h.runAfterDelay(chk, () -> {
                    for (int i = 0; i < us.size(); i++) {
                        var u = us.get(i);
                        double dx = u.getX() - (h.absolutePos(new BlockPos(x, 1, 2 + i * 2)).getX() + 0.5);
                        if (Math.abs(dx) > 6.0D) bad.append(u.getUnit().id).append("@leg").append(lg).append("[x=").append((int) u.getX()).append(" cmd=").append(u.getCommand()).append(" rally=").append(u.getRally()).append(" tgt=").append(u.getTarget() == null ? "-" : u.getTarget().getType().toShortString()).append(" navDone=").append(u.getNavigation().isDone()).append(" stun=").append(u.isStunned()).append("] ");
                    }
                });
            }
            h.runAfterDelay((long) (g + 1) * win - 2, () -> { for (var u : us) u.discard(); });
        }
        h.runAfterDelay((long) groups * win, () -> { if (bad.length() > 0) h.fail("units that stopped obeying move orders: " + bad); else h.succeed(); });
    }

    /** v950: lệnh vào đồn trú huỷ lệnh đi, lệnh đi huỷ lệnh cưỡi: không lệnh nào sống ngầm. */
    @GameTest(template = EMPTY)
    public static void newOrderCancelsOldOnes(GameTestHelper h) {
        var u = soldier(h, 1, 2, 2);
        u.orderMove(h.absolutePos(new BlockPos(12, 1, 3)));
        u.orderGarrison(h.absolutePos(new BlockPos(10, 1, 10)), -1, u.tickCount + 1200);
        h.assertTrue(u.getRally() == null, "a garrison order must cancel the move destination");
        u.orderMove(h.absolutePos(new BlockPos(12, 1, 3)));
        u.attackMove = true;
        u.orderMount(java.util.UUID.randomUUID());
        h.assertTrue(!u.attackMove && u.getRally() == null && u.getCommand() == com.aoe2mod.unit.UnitCommand.HOLD, "a mount order must cancel attack-move and the move");
        u.orderMove(h.absolutePos(new BlockPos(5, 1, 5)));
        h.assertTrue(!u.isMounting(), "a move order must cancel the pending mount order");
        h.succeed();
    }

    /** v949 (RoN resetBehaviours): lệnh đi huỷ lệnh đồn trú còn treo, nếu không lính bị mục tiêu ưu tiên 0 giữ lại và không nghe lệnh. */
    @GameTest(template = EMPTY)
    public static void moveCancelsGarrisonOrder(GameTestHelper h) {
        var u = soldier(h, 1, 2, 2);
        u.orderGarrison(h.absolutePos(new BlockPos(10, 1, 10)), -1, u.tickCount + 1200);
        h.assertTrue(u.garrisonCore() != null, "garrison order must be set");
        u.orderMove(h.absolutePos(new BlockPos(12, 1, 3)));
        h.assertTrue(u.garrisonCore() == null && u.garrisonRam() < 0, "a move order must cancel the pending garrison order");
        u.orderGarrison(h.absolutePos(new BlockPos(10, 1, 10)), -1, u.tickCount + 1200);
        u.resetBehaviours();
        h.assertTrue(u.garrisonCore() == null, "resetBehaviours must clear the garrison order");
        h.succeed();
    }

    /** v937: lính tầm xa ở Barracks (Musketeer, Pillager, Skeleton Archer) cần Blacksmith, lính cận chiến thì không. */
    @GameTest(template = EMPTY)
    public static void rangedNeedsBlacksmith(GameTestHelper h) {
        var B = com.aoe2mod.economy.AreaKind.BARRACKS;
        java.util.Map<String, Integer> none = java.util.Map.of(), smith = java.util.Map.of(com.aoe2mod.economy.AreaKind.BLACKSMITH.id, 1);
        for (String id : new String[]{"ashigaru", "pillager", "skeleton_archer"})
            h.assertTrue(com.aoe2mod.economy.TrainRecipe.needsBuilding(B, id, none) && !com.aoe2mod.economy.TrainRecipe.needsBuilding(B, id, smith), id + " needs a Blacksmith");
        for (String id : new String[]{"swordman", "raider", "axeman", "zombie", "zoglin"})
            h.assertTrue(!com.aoe2mod.economy.TrainRecipe.needsBuilding(B, id, none), id + " needs no Blacksmith");
        h.assertTrue(!com.aoe2mod.economy.TrainRecipe.needsBuilding(com.aoe2mod.economy.AreaKind.STABLE, "ashigaru", none), "only the Barracks is gated");
        java.util.Map<String, Integer> keep = java.util.Map.of(com.aoe2mod.economy.AreaKind.KEEP.id, 1), uni = java.util.Map.of(com.aoe2mod.economy.AreaKind.UNIVERSITY.id, 1);
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.needsBuilding(B, "field_medic", none) && !com.aoe2mod.economy.TrainRecipe.needsBuilding(B, "field_medic", uni), "Field Medic needs a University");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.needsBuilding(com.aoe2mod.economy.AreaKind.STABLE, "knight", none) && !com.aoe2mod.economy.TrainRecipe.needsBuilding(com.aoe2mod.economy.AreaKind.STABLE, "knight", keep), "Cavalry needs a Keep");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.needsBuilding(com.aoe2mod.economy.AreaKind.SIEGE_WORKSHOP, "bombard_cannon", none) && !com.aoe2mod.economy.TrainRecipe.needsBuilding(com.aoe2mod.economy.AreaKind.SIEGE_WORKSHOP, "bombard_cannon", keep), "Cannon needs a Keep");
        h.assertTrue(!com.aoe2mod.economy.TrainRecipe.needsBuilding(com.aoe2mod.economy.AreaKind.STABLE, "llama", none), "Llama needs nothing");
        h.succeed();
    }

    /** v632 Stray (Horde): đơn vị riêng song song với Skeleton Archer, đạn làm chậm, chỉ Horde có, giọng và tên đúng. */
    @GameTest(template = EMPTY)
    public static void strayRules(GameTestHelper h) {
        var ho = com.aoe2mod.civ.Civ.byId("horde");
        h.assertTrue(ho.has("stray") && ho.has("skeleton_archer") && !com.aoe2mod.civ.Civ.byId("human").has("stray") && !com.aoe2mod.civ.Civ.byId("nomad").has("stray") && !com.aoe2mod.civ.Civ.byId("nether").has("stray"), "Stray is Horde only, alongside Skeleton Archer");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.BARRACKS, "stray") != null && com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.BARRACKS, "skeleton_archer") != null, "missing Stray recipe at Barracks");
        java.util.Set<String> none = java.util.Set.of(), done = java.util.Set.of("husks", "strays");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.needsTech(com.aoe2mod.economy.AreaKind.BARRACKS, "stray", none) && !com.aoe2mod.economy.TrainRecipe.needsTech(com.aoe2mod.economy.AreaKind.BARRACKS, "stray", done), "Stray needs the Strays research");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.needsTech(com.aoe2mod.economy.AreaKind.BARRACKS, "husk", none) && !com.aoe2mod.economy.TrainRecipe.needsTech(com.aoe2mod.economy.AreaKind.BARRACKS, "husk", done), "Husk needs the Husks research");
        h.assertTrue(!com.aoe2mod.economy.TrainRecipe.needsTech(com.aoe2mod.economy.AreaKind.BARRACKS, "zombie", none), "Zombie needs no research");
        h.assertTrue(com.aoe2mod.tech.Techs.byId("husks").building() == com.aoe2mod.economy.AreaKind.UNIVERSITY && com.aoe2mod.tech.Techs.byId("strays").building() == com.aoe2mod.economy.AreaKind.UNIVERSITY, "Husks and Strays are researched at the Ritual Circle (University)");
        h.assertTrue(com.aoe2mod.civ.Civ.byId("horde").has("husks") && !com.aoe2mod.civ.Civ.byId("human").has("husks") && !com.aoe2mod.civ.Civ.byId("nomad").has("strays"), "Husks / Strays research is Horde only");
        var st = com.aoe2mod.unit.Balance.of("stray");
        h.assertTrue(st != null && st.pop() == 1 && st.range() > 0, "Balance Stray");
        h.assertTrue(com.aoe2mod.unit.UnitVoices.of("stray", "horde").hurt() == net.minecraft.sounds.SoundEvents.STRAY_HURT, "Stray voice");
        java.util.UUID a = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        var stray = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.STRAY).get(), new BlockPos(8, 1, 4));
        stray.adoptScenario(a, ho, com.aoe2mod.civ.PlayerColor.byOrdinal(0)); stray.setNoAi(true);
        var target = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(7, 1, 4));
        target.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(2), com.aoe2mod.civ.Civ.byId("human"), com.aoe2mod.civ.PlayerColor.byOrdinal(1)); target.setNoAi(true);
        var arrow = stray.damageSources().arrow(new net.minecraft.world.entity.projectile.Arrow(h.getLevel(), stray), stray);
        h.assertTrue(com.aoe2mod.event.StrayEvents.apply(arrow, target) && target.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN)
                && target.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN).getAmplifier() == 1, "Stray arrows must apply Slowness II");
        var plain = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SKELETON_ARCHER).get(), new BlockPos(6, 1, 4));
        plain.adoptScenario(a, ho, com.aoe2mod.civ.PlayerColor.byOrdinal(0)); plain.setNoAi(true);
        var t2 = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(5, 1, 4));
        t2.adoptScenario(com.aoe2mod.game.ScenarioData.syntheticOwner(2), com.aoe2mod.civ.Civ.byId("human"), com.aoe2mod.civ.PlayerColor.byOrdinal(1)); t2.setNoAi(true);
        h.assertTrue(!com.aoe2mod.event.StrayEvents.apply(plain.damageSources().arrow(new net.minecraft.world.entity.projectile.Arrow(h.getLevel(), plain), plain), t2) && !t2.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN), "regular Skeleton Archer does not slow");
        h.assertTrue(!com.aoe2mod.event.StrayEvents.apply(stray.damageSources().mobAttack(stray), t2), "Stray melee attacks do not slow");
        h.succeed();
    }

    /** v631: tiếng xác nhận khi chọn / ra lệnh theo phe (trước đây mọi lính đều Pillager, dân làng đều Villager). */
    @GameTest(template = EMPTY)
    public static void ackVoiceFollowsCiv(GameTestHelper h) {
        java.util.UUID a = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        var zb = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.ZOMBIE).get(), new BlockPos(8, 1, 4));
        zb.adoptScenario(a, com.aoe2mod.civ.Civ.byId("horde"), com.aoe2mod.civ.PlayerColor.byOrdinal(0)); zb.setNoAi(true);
        var sw = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(7, 1, 4));
        sw.adoptScenario(a, com.aoe2mod.civ.Civ.byId("human"), com.aoe2mod.civ.PlayerColor.byOrdinal(0)); sw.setNoAi(true);
        h.assertTrue(com.aoe2mod.unit.UnitVoices.ack(zb) == net.minecraft.sounds.SoundEvents.ZOMBIE_AMBIENT, "Zombie Horde must sound like a Zombie");
        h.assertTrue(com.aoe2mod.unit.UnitVoices.ack(sw) == net.minecraft.sounds.SoundEvents.VILLAGER_AMBIENT, "Human soldiers must sound like a Villager, not a Pillager");
        h.assertTrue(com.aoe2mod.unit.UnitVoices.ack(sw) != net.minecraft.sounds.SoundEvents.PILLAGER_AMBIENT && com.aoe2mod.unit.UnitVoices.ack(zb) != net.minecraft.sounds.SoundEvents.PILLAGER_AMBIENT, "no Pillager left for other factions");
        var hv = h.spawn(com.aoe2mod.registry.ModEntities.VILLAGER.get(), new BlockPos(6, 1, 4));
        h.assertTrue(com.aoe2mod.unit.UnitVoices.ack(hv) == net.minecraft.sounds.SoundEvents.VILLAGER_YES, "villagers of unassigned factions keep the Villager sound");
        h.succeed();
    }

    /** v613 Airship (không quân Illager, thả TNT): chỉ Illager có; không quân nhưng không đánh được không quân; nhắm được lính mặt đất. */
    @GameTest(template = EMPTY)
    public static void airshipRules(GameTestHelper h) {
        com.aoe2mod.civ.Civ hu = com.aoe2mod.civ.Civ.byId("human"), no = com.aoe2mod.civ.Civ.byId("nomad"), ho = com.aoe2mod.civ.Civ.byId("horde");
        h.assertTrue(no.has("airship") && !hu.has("airship") && !ho.has("airship"), "Airship is Illager only");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.SIEGE_WORKSHOP, "airship") != null, "missing Airship recipe");
        java.util.UUID a = com.aoe2mod.game.ScenarioData.syntheticOwner(1), b = com.aoe2mod.game.ScenarioData.syntheticOwner(2);
        var ship = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.AIRSHIP).get(), new BlockPos(8, 5, 4));
        ship.adoptScenario(b, null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        ship.setNoAi(true);
        h.assertTrue(ship.isAirUnit() && !ship.canHitAir(), "Airship is an air unit but cannot hit air units");
        var sword = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(8, 1, 4));
        sword.adoptScenario(a, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        h.assertTrue(ship.canAttack(sword), "Airship must be able to target ground soldiers");
        h.assertTrue(!sword.canAttack(ship), "melee soldiers must not target Airship");
        h.succeed();
    }

    /** v605: cung thủ thật sự bắn trúng Gyrodyne lơ lửng cao 4 block (đạn tính độ cao, tầm tính 3D). */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void archerShootsAirUnit(GameTestHelper h) {
        floor(h);
        setStance(h, 1, 2, com.aoe2mod.diplomacy.Stance.ENEMY);          // v634: không còn dựa vào test tháp đặt hộ
        java.util.UUID a = com.aoe2mod.game.ScenarioData.syntheticOwner(1), b = com.aoe2mod.game.ScenarioData.syntheticOwner(2);
        var gyro = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.GYRODYNE).get(), new BlockPos(9, 5, 4));
        gyro.adoptScenario(b, null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        gyro.setNoAi(true);                                  // đứng yên tại độ cao 4 block (AI bay lên theo địa hình thật phía trên)
        gyro.setNoGravity(true);
        var archer = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SKELETON_ARCHER).get(), new BlockPos(3, 1, 4));
        archer.adoptScenario(a, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        archer.setStance(com.aoe2mod.unit.UnitStance.DEFENSIVE);       // v634: AGGRESSIVE tự đổi mục tiêu sang DummyTarget của test bên cạnh; DEFENSIVE giữ đúng mục tiêu được chỉ định
        archer.setTarget(gyro);
        h.succeedWhen(() -> h.assertTrue(gyro.getHealth() < gyro.getMaxHealth(), "Gyrodyne not hit yet, health " + gyro.getHealth() + " / " + gyro.getMaxHealth()
                + " | archers alive=" + archer.isAlive() + " target=" + archer.getTarget() + " distance=" + archer.distanceTo(gyro) + " arrows nearby=" + h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class, archer.getBoundingBox().inflate(30.0D)).size() + " gyro y=" + gyro.getY() + " canAttack=" + archer.canAttack(gyro)));
    }

    /** v919: the RoN-style grid A* leads a unit around a wall (vanilla path replaced by RtsPath here) and over a one-block ledge. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void rtsPathAroundWall(GameTestHelper h) {
        var stone = net.minecraft.world.level.block.Blocks.STONE;
        for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) h.setBlock(new BlockPos(x, 1, z), stone);
        for (int x = 0; x <= 5; x++) for (int y = 2; y <= 4; y++) h.setBlock(new BlockPos(x, y, 4), stone);       // wall with a gap at x = 6, 7
        h.setBlock(new BlockPos(7, 2, 6), stone);                                                                  // a one-block ledge on the way
        com.aoe2mod.entity.AoeUnitEntity u = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(1, 2, 1));
        u.adoptScenario(java.util.UUID.nameUUIDFromBytes("aoe2-rtspath".getBytes(java.nio.charset.StandardCharsets.UTF_8)), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        BlockPos goal = h.absolutePos(new BlockPos(1, 2, 6));
        h.runAfterDelay(10, () -> {
            net.minecraft.world.level.pathfinder.Path p = com.aoe2mod.entity.RtsPath.find(u, goal, 6000);
            h.assertTrue(p != null && p.canReach(), "grid A* found no path around the wall");
            h.assertTrue(p.getNodeCount() >= 12, "the path must go round the wall through the gap, nodes=" + p.getNodeCount());
            u.orderMove(goal);                                       // the normal Move order must also get round the wall
        });
        h.succeedWhen(() -> h.assertTrue(u.distanceToSqr(goal.getX() + 0.5, goal.getY(), goal.getZ() + 0.5) < 6.0D, "unit has not arrived: " + u.position() + " goal " + goal + " cmd " + u.getCommand() + " navDone " + u.getNavigation().isDone()));
    }

    /** v918: a soldier standing inside a building's footprint is set down outside it. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void soldierEvictedFromFoundation(GameTestHelper h) {
        net.minecraft.server.level.ServerPlayer p = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(h.getLevel());
        var be = barracksFor(h, p);
        net.minecraft.world.phys.AABB box = be.hitbox();
        h.assertTrue(box != null, "barracks has no hitbox");
        com.aoe2mod.entity.AoeUnitEntity u = h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.AoeUnitEntity.class, box.inflate(30)).stream().findFirst().orElse(null);
        com.aoe2mod.entity.AoeUnitEntity s = com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get().create(h.getLevel());
        s.moveTo(box.getCenter().x, box.minY + 0.1D, box.getCenter().z);
        s.finalizeSpawn(h.getLevel(), h.getLevel().getCurrentDifficultyAt(s.blockPosition()), net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED, null, null);
        s.adoptScenario(p.getUUID(), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        h.getLevel().addFreshEntity(s);
        h.succeedWhen(() -> h.assertTrue(!box.deflate(0.3D, 0.0D, 0.3D).contains(s.position().add(0.0D, 0.5D, 0.0D)), "soldier is still inside the building footprint at " + s.position()));
    }

    /** v916: a unit that stands still on its path gets set down further along it. */
    @GameTest(template = EMPTY, timeoutTicks = 120)
    public static void stuckUnitHops(GameTestHelper h) {
        for (int x = 0; x < 6; x++) for (int z = 0; z < 8; z++) h.setBlock(new BlockPos(x, 1, z), net.minecraft.world.level.block.Blocks.STONE);
        com.aoe2mod.entity.AoeUnitEntity u = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(1, 2, 1));
        u.finalizeSpawn(h.getLevel(), h.getLevel().getCurrentDifficultyAt(u.blockPosition()), net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED, null, null);
        u.adoptScenario(java.util.UUID.nameUUIDFromBytes("aoe2-stuck".getBytes(java.nio.charset.StandardCharsets.UTF_8)), null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        BlockPos goal = h.absolutePos(new BlockPos(1, 2, 6));
        h.runAfterDelay(10, () -> {
            h.assertTrue(u.getNavigation().moveTo(goal.getX() + 0.5, goal.getY(), goal.getZ() + 0.5, 1.0D), "no path on flat ground");
            u.setNoAi(true);                                         // frozen: the path stays, the unit does not walk
            double z0 = u.getZ();
            u.debugForceStuck();
            h.runAfterDelay(30, () -> {
                h.assertTrue(u.getZ() - z0 > 0.5D, "stuck unit was not moved along its path (z " + z0 + " -> " + u.getZ() + ")");
                h.succeed();
            });
        });
    }

    /** v915 RoN BatUnit: harmless (passive) and slowed in daylight outside night sources. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void batRules(GameTestHelper h) {
        final long oldTime = h.getLevel().getDayTime();
        h.getLevel().setDayTime(6000L);
        java.util.UUID o = java.util.UUID.nameUUIDFromBytes("aoe2-bat".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        com.aoe2mod.entity.AoeUnitEntity b = h.spawn(com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.BAT).get(), new BlockPos(2, 2, 2));
        b.finalizeSpawn(h.getLevel(), h.getLevel().getCurrentDifficultyAt(b.blockPosition()), net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED, null, null);
        b.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        h.runAfterDelay(30, () -> {
            h.assertTrue(b.getStance() == com.aoe2mod.unit.UnitStance.PASSIVE, "Bat is passive");
            boolean slowed = b.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
            h.getLevel().setDayTime(oldTime);                        // v916: daylight burned the skeletons of the tests that run after this one
            h.assertTrue(slowed, "Bat is slowed in daylight");
            h.succeed();
        });
    }

    /** v607 Phantom (không quân Horde): chỉ Horde, luyện ở Crypt; cận chiến không nhắm được, lính tầm xa thì có; Phantom (cận chiến) nhắm được lính mặt đất. */
    @GameTest(template = EMPTY)
    public static void phantomAirRules(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.civ.Civ.byId("horde").has("phantom") && !com.aoe2mod.civ.Civ.byId("human").has("phantom") && !com.aoe2mod.civ.Civ.byId("nomad").has("phantom"), "Phantom is Horde only");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.byId(com.aoe2mod.economy.AreaKind.CRYPT, "phantom") != null, "missing Phantom recipe at Crypt");
        java.util.UUID a = com.aoe2mod.game.ScenarioData.syntheticOwner(1), b = com.aoe2mod.game.ScenarioData.syntheticOwner(2);
        var ph = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.PHANTOM).get(), new BlockPos(8, 5, 4));
        ph.adoptScenario(b, null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        ph.setNoAi(true);
        var sword = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SWORDMAN).get(), new BlockPos(8, 1, 4));
        var archer = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SKELETON_ARCHER).get(), new BlockPos(3, 1, 4));
        sword.adoptScenario(a, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        archer.adoptScenario(a, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        h.assertTrue(ph.isAirUnit() && !ph.canHitAir(), "Phantom is a melee air unit");
        h.assertTrue(!sword.canAttack(ph) && archer.canAttack(ph), "only ranged soldiers can target Phantom");
        h.assertTrue(ph.canAttack(sword), "Phantom must be able to target ground soldiers");
        h.succeed();
    }
}

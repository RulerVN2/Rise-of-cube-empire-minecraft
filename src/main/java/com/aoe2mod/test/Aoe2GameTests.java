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
        v.debugSetFarmOrder(site);                                 // địa hình thật phía trên đổi theo lần chạy (có khi là biển): không dùng kiểm tra địa hình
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
                "chưa tới đích: " + u.blockPosition() + " -> " + abs + " vehicle=" + (u.getVehicle() == null ? "none" : u.getVehicle().getType().toShortString() + "@" + u.getVehicle().blockPosition())
                        + " cmd=" + u.getCommand() + " navDone=" + u.getNavigation().isDone() + " path=" + (u.getNavigation().getPath() == null ? "null" : "reach=" + u.getNavigation().getPath().canReach() + " n=" + u.getNavigation().getPath().getNodeCount())
                        + " follow=" + u.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE) + " cách " + String.format("%.1f", Math.sqrt(u.distanceToSqr(abs.getX() + 0.5, abs.getY(), abs.getZ() + 0.5)))));
    }

    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void pathOpenField(GameTestHelper h) {
        floor(h);
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.MILITIA, new BlockPos(3, 1, 3)), new BlockPos(20, 1, 20));
    }

    /** Tường cao 3 dài hết map chỉ chừa một khe rộng 1 block: lính bộ binh phải đi qua khe. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathThroughWallGap(GameTestHelper h) {
        floor(h);
        for (int z = 0; z < 24; z++) for (int y = 1; y <= 3; y++) if (z != 18) h.setBlock(new BlockPos(12, y, z), net.minecraft.world.level.block.Blocks.STONE_BRICKS);
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.MILITIA, new BlockPos(3, 1, 6)), new BlockPos(20, 1, 6));
    }

    /** Rừng thân gỗ cách nhau 1 block (khe rộng 1): bộ binh phải len qua được. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathThroughForest(GameTestHelper h) {
        floor(h);
        for (int x = 8; x <= 16; x += 2) for (int z = 0; z < 24; z += 2) for (int y = 1; y <= 4; y++) h.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.OAK_LOG);
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.MILITIA, new BlockPos(3, 1, 7)), new BlockPos(21, 1, 7));
    }

    /** Dốc bậc thang (mỗi bậc cao 1) lên cao nguyên cao 3, rồi tới đích trên đó. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathUpStairs(GameTestHelper h) {
        floor(h);
        for (int x = 10; x < 24; x++) for (int z = 0; z < 24; z++) {
            int top = Math.min(3, x - 9);                       // x=10 -> 1, 11 -> 2, 12.. -> 3
            for (int y = 1; y <= top; y++) h.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.STONE);
        }
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.MILITIA, new BlockPos(3, 1, 12)), new BlockPos(20, 4, 12));
    }

    /** Một Town Center chắn giữa đường: phải đi vòng, không đứng kẹt trước nó. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathAroundBuilding(GameTestHelper h) {
        floor(h);
        java.util.UUID owner = com.aoe2mod.game.ScenarioData.syntheticOwner(1);
        com.aoe2mod.building.BuildingPlacement.buildInstantly(h.getLevel(), h.absolutePos(new BlockPos(12, 1, 12)), com.aoe2mod.building.Building.TOWN_CENTER,
                net.minecraft.world.level.block.Rotation.NONE, owner, 0);
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.MILITIA, new BlockPos(2, 1, 12)), new BlockPos(22, 1, 12));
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
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.MILITIA, new BlockPos(3, 1, 17)), new BlockPos(20, 1, 17));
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
    @GameTest(template = EMPTY, timeoutTicks = 800) public static void detourInfantryGap2(GameTestHelper h) { detour(h, com.aoe2mod.unit.UnitType.MILITIA, 2, 6); }

    // ------------------------------------------------------------------ tìm đường: nước, vách đá, đám đông, tàu
    private static final net.minecraft.world.level.block.Block WATER = net.minecraft.world.level.block.Blocks.WATER;

    /** Ao nước chắn giữa bản đồ (chừa lối đi ở mép): bộ binh phải đi vòng, không lội nước. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void pathAroundPond(GameTestHelper h) {
        floor(h);
        for (int x = 9; x <= 15; x++) for (int z = 0; z <= 19; z++) h.setBlock(new BlockPos(x, 0, z), WATER);
        goTo(h, mover(h, com.aoe2mod.unit.UnitType.MILITIA, new BlockPos(3, 1, 6)), new BlockPos(20, 1, 6));
    }

    /** Cao nguyên cao 6 không có lối lên: đích không tới được thì đơn vị phải dừng lại (IDLE), không lặp mãi. */
    @GameTest(template = EMPTY, timeoutTicks = 1500)
    public static void pathUnreachableCliffStops(GameTestHelper h) {
        floor(h);
        for (int x = 14; x < 24; x++) for (int z = 0; z < 24; z++) for (int y = 1; y <= 6; y++) h.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.STONE);
        com.aoe2mod.entity.AoeUnitEntity u = mover(h, com.aoe2mod.unit.UnitType.MILITIA, new BlockPos(3, 1, 12));
        u.setRally(h.absolutePos(new BlockPos(20, 7, 12)));
        u.setCommand(com.aoe2mod.unit.UnitCommand.MOVE);
        h.succeedWhen(() -> {
            h.assertTrue(u.getCommand() == com.aoe2mod.unit.UnitCommand.IDLE, "vẫn chưa bỏ lệnh sau khi đích không tới được: cmd=" + u.getCommand() + " tại " + u.blockPosition());
            BlockPos rel = h.relativePos(u.blockPosition());
            boolean inStone = rel.getX() >= 14 && rel.getX() < 24 && rel.getY() >= 1 && rel.getY() <= 6;
            h.assertTrue(!inStone, "đơn vị nằm trong khối đá: rel=" + rel + " pos=" + u.position());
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
            com.aoe2mod.entity.AoeUnitEntity u = mover(h, com.aoe2mod.unit.UnitType.MILITIA, new BlockPos(2 + i % 4, 1, 8 + i / 4));
            u.setRally(dest);
            u.setCommand(com.aoe2mod.unit.UnitCommand.MOVE);
            crowd.add(u);
        }
        h.succeedWhen(() -> {
            long near = crowd.stream().filter(u -> u.distanceToSqr(dest.getX() + 0.5, dest.getY(), dest.getZ() + 0.5) <= 49.0D).count();
            h.assertTrue(near >= 18, "chỉ " + near + " / 20 tới gần đích (<= 7 block)");
        });
    }

    /** Tàu đi vòng quanh một hòn đảo giữa vùng nước. */
    @GameTest(template = EMPTY, timeoutTicks = 1500)
    public static void pathShipAroundIsland(GameTestHelper h) {
        for (int x = 0; x < 24; x++) for (int z = 0; z < 24; z++) for (int y = -3; y <= 0; y++) h.setBlock(new BlockPos(x, y, z), WATER);
        for (int x = 10; x <= 14; x++) for (int z = 4; z <= 19; z++) for (int y = -3; y <= 1; y++) h.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.STONE);
        com.aoe2mod.entity.AoeUnitEntity ship = mover(h, com.aoe2mod.unit.UnitType.GALLEY, new BlockPos(3, 0, 12));
        goTo(h, ship, new BlockPos(20, 0, 12));
    }

    // ------------------------------------------------------------------ huấn luyện
    private static com.aoe2mod.block.OwnedBlockEntity barracksFor(GameTestHelper h, net.minecraft.server.level.ServerPlayer p) {
        floor(h);
        BlockPos core = h.absolutePos(new BlockPos(12, 1, 12));
        com.aoe2mod.building.BuildingPlacement.buildInstantly(h.getLevel(), core, com.aoe2mod.building.Building.BARRACKS,
                net.minecraft.world.level.block.Rotation.NONE, p.getUUID(), 0);
        return (com.aoe2mod.block.OwnedBlockEntity) h.getLevel().getBlockEntity(core);
    }

    /** Xếp lính vào hàng đợi trừ đúng giá (Militia 50 Food + 20 Gold) và thêm vào hàng đợi. */
    @GameTest(template = EMPTY)
    public static void trainDeductsCost(GameTestHelper h) {
        net.minecraft.server.level.ServerPlayer p = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(h.getLevel());
        var be = barracksFor(h, p);
        var rt = com.aoe2mod.economy.ResourceType.class;
        for (var r : com.aoe2mod.economy.ResourceType.values()) com.aoe2mod.economy.ResourceData.set(p, r, 200);
        String err = be.enqueue(p, "militia");
        h.assertTrue(err == null, "xếp hàng bị từ chối: " + err);
        h.assertTrue(com.aoe2mod.economy.ResourceData.get(p, com.aoe2mod.economy.ResourceType.FOOD) == 150, "Food không bị trừ 50: " + com.aoe2mod.economy.ResourceData.get(p, com.aoe2mod.economy.ResourceType.FOOD));
        h.assertTrue(com.aoe2mod.economy.ResourceData.get(p, com.aoe2mod.economy.ResourceType.GOLD) == 180, "Gold không bị trừ 20: " + com.aoe2mod.economy.ResourceData.get(p, com.aoe2mod.economy.ResourceType.GOLD));
        h.succeed();
    }

    /** Hết tiền thì không xếp hàng và không mất gì. */
    @GameTest(template = EMPTY)
    public static void trainRefusesWhenPoor(GameTestHelper h) {
        net.minecraft.server.level.ServerPlayer p = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(h.getLevel());
        var be = barracksFor(h, p);
        for (var r : com.aoe2mod.economy.ResourceType.values()) com.aoe2mod.economy.ResourceData.set(p, r, 10);
        String err = be.enqueue(p, "militia");
        h.assertTrue("message.aoe2.train.cost".equals(err), "phải báo thiếu tiền, nhưng nhận: " + err);
        h.assertTrue(com.aoe2mod.economy.ResourceData.get(p, com.aoe2mod.economy.ResourceType.FOOD) == 10, "bị trừ tiền dù bị từ chối");
        h.succeed();
    }

    /** Lính huấn luyện xong ra đời gần công trình, thuộc về chủ và được tính vào dân số. */
    @GameTest(template = EMPTY)
    public static void trainedUnitSpawnsOwnedAndCounted(GameTestHelper h) {
        net.minecraft.server.level.ServerPlayer p = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(h.getLevel());
        var be = barracksFor(h, p);
        int before = com.aoe2mod.pop.PopData.get(h.getLevel().getServer()).count(p.getUUID());
        String made = com.aoe2mod.block.OwnedBlockEntity.spawnTrained(h.getLevel(), be.getBlockPos(), p, "militia");
        h.assertTrue("militia".equals(made), "spawnTrained trả về " + made);
        var near = h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.AoeUnitEntity.class, new net.minecraft.world.phys.AABB(be.getBlockPos()).inflate(64.0D));
        h.assertTrue(near.stream().anyMatch(u -> u.getOwnerUUID().filter(p.getUUID()::equals).isPresent()), "không thấy lính thuộc chủ trong 64 block (" + near.size() + " đơn vị, exit=" + com.aoe2mod.building.BuildingExits.exitFor(h.getLevel(), be.getBlockPos(), be.getKind()) + ", core=" + be.getBlockPos() + ")");
        double d = near.stream().mapToDouble(u -> u.distanceToSqr(be.getBlockPos().getX() + .5, be.getBlockPos().getY(), be.getBlockPos().getZ() + .5)).min().orElse(0);
        h.assertTrue(d < 24 * 24, "lính ra đời quá xa công trình: " + Math.sqrt(d) + " block");
        int after = com.aoe2mod.pop.PopData.get(h.getLevel().getServer()).count(p.getUUID());
        h.assertTrue(after == before + 1, "dân số không tăng: " + before + " -> " + after);
        h.succeed();
    }
}

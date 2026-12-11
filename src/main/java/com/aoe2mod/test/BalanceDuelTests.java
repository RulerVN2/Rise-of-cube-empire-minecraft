package com.aoe2mod.test;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.diplomacy.Stance;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.registry.ModEntities;
import com.aoe2mod.unit.Balance;
import com.aoe2mod.unit.UnitStance;
import com.aoe2mod.unit.UnitType;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * v864: đo cân bằng bằng trận thật. Mỗi trận cho hai đội cùng giá (gold + wood) đánh nhau, kỹ năng chạy thật.
 * Test KHÔNG bắt buộc: ghi dòng "BALANCE|..." (mức ERROR) vào log rồi báo thành công (xem TESTING.md, mục v864).
 */
@GameTestHolder(Aoe2Mod.MODID)
@PrefixGameTestTemplate(false)
public class BalanceDuelTests {
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final int BUDGET = 800;

    private static void flat(GameTestHelper h) {
        var lv = h.getLevel();
        for (int x = 0; x < 24; x++) for (int z = 0; z < 24; z++) {
            BlockPos a = h.absolutePos(new BlockPos(x, 0, z));
            int top = lv.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, a.getX(), a.getZ());
            for (int y = a.getY() + 1; y <= Math.max(top + 2, a.getY() + 12); y++) lv.setBlock(new BlockPos(a.getX(), y, a.getZ()), Blocks.AIR.defaultBlockState(), 2);
            lv.setBlock(a, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        }
        for (var d : lv.getEntitiesOfClass(com.aoe2mod.entity.DummyTarget.class, new net.minecraft.world.phys.AABB(h.absolutePos(new BlockPos(12, 1, 12))).inflate(96.0D))) d.discard();
    }

    private static int cost(String id) { var s = Balance.of(id); return s.gold() + s.wood(); }

    private static List<AoeUnitEntity> spawnTeam(GameTestHelper h, String id, int n, UUID owner, int color, int x) {
        List<AoeUnitEntity> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            BlockPos at = new BlockPos(x + i / 10, 1, 3 + 2 * (i % 10));
            AoeUnitEntity u = h.spawn(ModEntities.UNITS.get(UnitType.byId(id)).get(), at);
            u.finalizeSpawn(h.getLevel(), h.getLevel().getCurrentDifficultyAt(u.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
            u.adoptScenario(owner, null, com.aoe2mod.civ.PlayerColor.byOrdinal(color));
            u.setStance(UnitStance.AGGRESSIVE);
            out.add(u);
        }
        return out;
    }

    private static void duel(GameTestHelper h, String a, String b) {
        if (System.getenv("AOE2_BALANCE") == null) { h.succeed(); return; }   // chỉ chạy trong workflow "Balance duels" (không làm nhiễu CI chính)
        flat(h);
        UUID oa = UUID.nameUUIDFromBytes(("aoe2-duel-a-" + a + b).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        UUID ob = UUID.nameUUIDFromBytes(("aoe2-duel-b-" + a + b).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        DiplomacyData d = DiplomacyData.get(h.getLevel().getServer());
        d.set(oa, ob, Stance.ENEMY);
        d.set(ob, oa, Stance.ENEMY);
        int na = Math.max(1, Math.round(BUDGET / (float) cost(a))), nb = Math.max(1, Math.round(BUDGET / (float) cost(b)));
        List<AoeUnitEntity> ta = spawnTeam(h, a, na, oa, 0, 3), tb = spawnTeam(h, b, nb, ob, 1, 18);
        h.onEachTick(() -> {
            boolean da = ta.stream().noneMatch(AoeUnitEntity::isAlive), db = tb.stream().noneMatch(AoeUnitEntity::isAlive);
            if (!da && !db && h.getTick() < 1400) return;
            String win = da && db ? "draw" : db ? a : da ? b : "timeout";
            LOG.error(String.format("BALANCE|%s x%d (%d) vs %s x%d (%d)|winner=%s|%s left %d/%d hp %.0f%%|%s left %d/%d hp %.0f%%|tick %d",
                    a, na, na * cost(a), b, nb, nb * cost(b), win,
                    a, ta.stream().filter(AoeUnitEntity::isAlive).count(), na, hpPct(ta),
                    b, tb.stream().filter(AoeUnitEntity::isAlive).count(), nb, hpPct(tb), h.getTick()));
            h.succeed();
        });
    }

    private static double hpPct(List<AoeUnitEntity> t) {
        double hp = 0, max = 0;
        for (AoeUnitEntity u : t) { max += u.getMaxHealth(); if (u.isAlive()) hp += u.getHealth(); }
        return max <= 0 ? 0 : 100.0D * hp / max;
    }

    private static final String B = "balance";
    private static final int T = 1600;

    // Evoker (Evoker) và Boomhand: kỹ năng thật
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelEvokerVsSwordman(GameTestHelper h) { duel(h, "evoker", "swordman"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelEvokerVsPillager(GameTestHelper h) { duel(h, "evoker", "pillager"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelBoomhandVsSwordman(GameTestHelper h) { duel(h, "boomhand_gunner", "swordman"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelBoomhandVsHusk(GameTestHelper h) { duel(h, "boomhand_gunner", "husk"); }
    // Nether đứng top trong mô phỏng thô
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelGruntVsSwordman(GameTestHelper h) { duel(h, "piglin_grunt", "swordman"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelBruteVsKnight(GameTestHelper h) { duel(h, "piglin_brute", "knight"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelHoglinRiderVsKnight(GameTestHelper h) { duel(h, "hoglin_rider", "knight"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelGruntVsHusk(GameTestHelper h) { duel(h, "piglin_grunt", "husk"); }
    // Iron Golem, Human đắt
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelGolemVsKnight(GameTestHelper h) { duel(h, "iron_golem", "knight"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelGolemVsZombieBrute(GameTestHelper h) { duel(h, "iron_golem", "zombie_brute"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelKnightVsPillager(GameTestHelper h) { duel(h, "knight", "pillager"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelRocketSoldierVsSwordman(GameTestHelper h) { duel(h, "rocket_soldier", "swordman"); }
    // cân bằng 3 phe cơ bản
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelSwordmanVsAxeman(GameTestHelper h) { duel(h, "swordman", "axeman"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelAshigaruVsPillager(GameTestHelper h) { duel(h, "ashigaru", "pillager"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelWitchVsSwordman(GameTestHelper h) { duel(h, "witch", "swordman"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelMilitiaVsHusk(GameTestHelper h) { duel(h, "militia", "husk"); }
    // v870: more matchups after the first nerfs
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelBoomhandVsKnight(GameTestHelper h) { duel(h, "boomhand_gunner", "knight"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelBoomhandVsPillager(GameTestHelper h) { duel(h, "boomhand_gunner", "pillager"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelRocketSoldierVsKnight(GameTestHelper h) { duel(h, "rocket_soldier", "knight"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelRocketSoldierVsPillager(GameTestHelper h) { duel(h, "rocket_soldier", "pillager"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelRocketSoldierVsHusk(GameTestHelper h) { duel(h, "rocket_soldier", "husk"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelEvokerVsHusk(GameTestHelper h) { duel(h, "evoker", "husk"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelEvokerVsZombieBrute(GameTestHelper h) { duel(h, "evoker", "zombie_brute"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelWitchVsHusk(GameTestHelper h) { duel(h, "witch", "husk"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelMarauderVsKnight(GameTestHelper h) { duel(h, "marauder", "knight"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelMarauderVsIronGolem(GameTestHelper h) { duel(h, "marauder", "iron_golem"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelPillagerVsHusk(GameTestHelper h) { duel(h, "pillager", "husk"); }
    @GameTest(template = "empty", batch = B, timeoutTicks = T, required = false) public static void duelMilitiaVsAxeman(GameTestHelper h) { duel(h, "militia", "axeman"); }
}

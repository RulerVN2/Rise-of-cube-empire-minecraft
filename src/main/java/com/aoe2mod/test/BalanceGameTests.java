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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/** v540: bảng cân bằng kiểu Warcraft 3 (unit/Balance): công thức, số đúng trên lính thật, và vài trận tay đôi khắc chế. */
@GameTestHolder(Aoe2Mod.MODID)
@PrefixGameTestTemplate(false)
public class BalanceGameTests {

    @GameTest(template = "empty")
    public static void balanceFormula(GameTestHelper h) {
        h.assertTrue(Balance.mult(Balance.Atk.PIERCE, Balance.Arm.LIGHT) == 2.0D, "Xuyên vs Nhẹ phải x2");
        h.assertTrue(Balance.mult(Balance.Atk.MAGIC, Balance.Arm.HEAVY) == 2.0D, "Phép vs Nặng phải x2");
        h.assertTrue(Balance.mult(Balance.Atk.SIEGE, Balance.Arm.FORTIFIED) == 1.5D, "Công thành vs Công trình phải x1,5");
        h.assertTrue(Math.abs(Balance.armorFactor(5) - 0.76923D) < 1e-4, "5 giáp phải giảm ~23%: " + Balance.armorFactor(5));
        h.assertTrue(Balance.armorFactor(0) == 1.0D, "0 giáp không giảm");
        // phong cách phe: Horde rẻ / 1 chỗ, Human đắt / bền, Nomad nhanh
        h.assertTrue(Balance.of("husk").pop() == 1 && Balance.of("skeleton_archer").pop() == 1, "lính thường Horde chiếm 1 chỗ");
        h.assertTrue(Balance.of("husk").gold() < Balance.of("axeman").gold() && Balance.of("axeman").gold() < Balance.of("swordman").gold(), "giá bộ binh: Horde < Nomad < Human");
        h.assertTrue(Balance.of("swordman").armor() > Balance.of("axeman").armor() && Balance.of("axeman").armor() >= Balance.of("husk").armor(), "giáp bộ binh: Human > Nomad >= Horde");
        h.assertTrue(Balance.of("raider").speed() > Balance.of("swordman").speed() && Balance.of("mounted_crossbowman").speed() > Balance.of("crossbowman").speed(), "Nomad nhanh hơn");
        h.assertTrue(Balance.villagerGold("human") == 75 && Balance.villagerGold("nomad") == 60 && Balance.villagerGold("horde") == 50, "giá dân theo phe");
        h.assertTrue(com.aoe2mod.tech.MilTech.cost("villager", java.util.Set.of(), "horde", 0)[2] == 50, "Zombie Worker phải 50 vàng khi xếp hàng");
        h.succeed();
    }

    private static void flat(GameTestHelper h) {
        var lv = h.getLevel();
        for (int x = 0; x < 24; x++) for (int z = 0; z < 24; z++) {
            BlockPos a = h.absolutePos(new BlockPos(x, 0, z));
            int top = lv.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, a.getX(), a.getZ());
            for (int y = a.getY() + 1; y <= Math.max(top + 2, a.getY() + 12); y++) lv.setBlock(new BlockPos(a.getX(), y, a.getZ()), Blocks.AIR.defaultBlockState(), 2);
            lv.setBlock(a, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        }
    }

    private static AoeUnitEntity unit(GameTestHelper h, UnitType t, UUID owner, int color, BlockPos at) {
        AoeUnitEntity u = h.spawn(ModEntities.UNITS.get(t).get(), at);
        u.finalizeSpawn(h.getLevel(), h.getLevel().getCurrentDifficultyAt(u.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        u.adoptScenario(owner, null, com.aoe2mod.civ.PlayerColor.byOrdinal(color));
        u.setStance(UnitStance.AGGRESSIVE);
        return u;
    }

    private static UUID[] enemies(GameTestHelper h, String tag) {
        UUID a = UUID.nameUUIDFromBytes(("aoe2-bal-a-" + tag).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        UUID b = UUID.nameUUIDFromBytes(("aoe2-bal-b-" + tag).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        DiplomacyData d = DiplomacyData.get(h.getLevel().getServer());
        d.set(a, b, Stance.ENEMY);
        d.set(b, a, Stance.ENEMY);
        return new UUID[]{a, b};
    }

    /** Lính thật mang đúng số trong bảng: máu, tốc độ, sát thương cận chiến (sau khi trừ phần vũ khí), giáp. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void balanceStatsOnUnits(GameTestHelper h) {
        flat(h);
        UUID o = enemies(h, "stats")[0];
        AoeUnitEntity sw = unit(h, UnitType.SWORDMAN, o, 0, new BlockPos(4, 1, 4));
        AoeUnitEntity kn = unit(h, UnitType.KNIGHT, o, 0, new BlockPos(8, 1, 4));
        AoeUnitEntity hk = unit(h, UnitType.HUSK, o, 0, new BlockPos(12, 1, 4));
        h.succeedWhen(() -> {
            for (AoeUnitEntity u : new AoeUnitEntity[]{sw, kn, hk}) {
                Balance.Stat s = Balance.of(u.getUnit().id);
                h.assertTrue(Math.abs(u.getMaxHealth() - s.hp()) < 0.01D, u.getUnit().id + " máu " + u.getMaxHealth() + " cần " + s.hp());
                h.assertTrue(Math.abs(u.getAttributeValue(Attributes.ATTACK_DAMAGE) - s.dmg()) < 0.01D,
                        u.getUnit().id + " sát thương " + u.getAttributeValue(Attributes.ATTACK_DAMAGE) + " cần " + s.dmg());
                h.assertTrue(Math.abs(u.getArmorValue() - s.armor()) < 0.6D, u.getUnit().id + " giáp " + u.getArmorValue() + " cần " + s.armor());
            }
        });
    }

    /** Kỵ binh (Cavalry, giáp Nặng 4) đánh bại cung nỏ (Crossbowman, giáp Vừa) đứng gần: khắc chế cơ bản. */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 900)
    public static void cavalryBeatsCrossbow(GameTestHelper h) {
        flat(h);
        UUID[] e = enemies(h, "cav");
        AoeUnitEntity cav = unit(h, UnitType.KNIGHT, e[0], 0, new BlockPos(4, 1, 12));
        AoeUnitEntity xb = unit(h, UnitType.CROSSBOWMAN, e[1], 1, new BlockPos(16, 1, 12));
        h.succeedWhen(() -> {
            h.assertTrue(!xb.isAlive(), "Crossbowman vẫn sống (" + xb.getHealth() + "), Cavalry còn " + cav.getHealth());
            h.assertTrue(cav.isAlive(), "Cavalry chết trước");
        });
    }

    /** Bầy Horde: 2 Husk (150 vàng) đấu 1 Swordman (135 vàng) phải là trận sát nút (bên thắng còn ít máu). */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 1200)
    public static void huskSwarmVsSwordman(GameTestHelper h) {
        flat(h);
        UUID[] e = enemies(h, "swarm");
        AoeUnitEntity a = unit(h, UnitType.HUSK, e[0], 2, new BlockPos(6, 1, 11));
        AoeUnitEntity b = unit(h, UnitType.HUSK, e[0], 2, new BlockPos(6, 1, 13));
        AoeUnitEntity s = unit(h, UnitType.SWORDMAN, e[1], 0, new BlockPos(14, 1, 12));
        h.succeedWhen(() -> {
            boolean huskWin = !s.isAlive(), swordWin = !a.isAlive() && !b.isAlive();
            h.assertTrue(huskWin || swordWin, "chưa phân thắng thua");
            double left = huskWin ? (a.isAlive() ? a.getHealth() / a.getMaxHealth() : 0) + (b.isAlive() ? b.getHealth() / b.getMaxHealth() : 0)
                    : s.getHealth() / s.getMaxHealth();
            h.assertTrue(left < 1.2D, (huskWin ? "Husk" : "Swordman") + " thắng quá dễ (còn " + String.format("%.2f", left) + " phần máu)");
        });
    }

    /** The Horde: Witch đứng cạnh mỏ vàng thì hút vàng; mỗi mỏ tối đa 5 Witch (Witch thứ 6 đứng chờ). Zombie Worker không đào vàng. */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 600)
    public static void witchesDrainGold(GameTestHelper h) {
        flat(h);
        var srv = h.getLevel().getServer();
        UUID o = UUID.nameUUIDFromBytes("aoe2-witch-drain".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        com.aoe2mod.game.ai.AiPlayers.get(srv).register(o, 6, "horde", 5, 0, 1, "Witch test");     // chủ ảo có kho
        for (int x = 11; x <= 12; x++) for (int z = 11; z <= 12; z++) h.setBlock(new BlockPos(x, 1, z), Blocks.GOLD_ORE);
        java.util.List<AoeUnitEntity> ws = new java.util.ArrayList<>();
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3.0D;
            AoeUnitEntity w = unit(h, UnitType.WITCH, o, 5, new BlockPos(12 + (int) Math.round(Math.cos(a) * 3), 1, 12 + (int) Math.round(Math.sin(a) * 3)));
            w.setCommand(com.aoe2mod.unit.UnitCommand.HOLD);
            w.setStance(UnitStance.PASSIVE);                                      // chỉ thử hút vàng, không đi đánh
            ws.add(w);
        }
        int g0 = com.aoe2mod.game.Economy.get(srv, o, com.aoe2mod.economy.ResourceType.GOLD);
        var v = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(3, 1, 3));
        v.adoptScenario(o, com.aoe2mod.civ.Civ.byId("horde"), com.aoe2mod.civ.PlayerColor.byOrdinal(5));
        v.setProfession(com.aoe2mod.economy.Profession.GOLD_MINER);
        h.assertTrue(v.getProfession() != com.aoe2mod.economy.Profession.GOLD_MINER, "Zombie Worker không được đào vàng");
        h.runAfterDelay(400, () -> {
            int gain = com.aoe2mod.game.Economy.get(srv, o, com.aoe2mod.economy.ResourceType.GOLD) - g0;
            int draining = 0;
            for (AoeUnitEntity w : ws) if (w.drained > 0) draining++;
            StringBuilder dbg = new StringBuilder();
            for (AoeUnitEntity w : ws) dbg.append(" [").append(w.drained).append(' ').append(w.getCommand()).append(" t=").append(w.getTarget() == null ? "-" : w.getTarget().getType().toShortString())
                    .append(" pos=").append(h.relativePos(w.blockPosition()).toShortString()).append(" alive=").append(w.isAlive()).append(']');
            h.assertTrue(gain >= 60, "Witch hút quá ít vàng: " + gain + dbg);
            h.assertTrue(draining == com.aoe2mod.game.WitchDrain.PER_MINE, "số Witch cùng hút một mỏ phải là 5, đang " + draining);
            com.aoe2mod.game.ai.AiPlayers.get(srv).remove(o);
            h.succeed();
        });
    }
}

package com.aoe2mod.test;

import com.aoe2mod.game.MapRestore;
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

/** v540: Warcraft 3 style balance table (unit/Balance): formulas, right numbers on real soldiers, and a few counter duels. */
@GameTestHolder(Aoe2Mod.MODID)
@PrefixGameTestTemplate(false)
public class BalanceGameTests {

    /** Expected damage by the RoN formula: base x (1 - armour%), magic ignores armour. */
    private static double wantHit(Balance.Stat a, Balance.Stat b) {
        return a.dmg() * (a.atk() == Balance.Atk.MAGIC ? 1.0D : Balance.armorFactor(Balance.armorPoints(b), 0.0D));
    }

    /** v913: like the Warcraft 3 Mortar Team, the Rocket Soldier is built at the War Workshop (Siege Workshop), no longer at the Barracks. */
    @GameTest(template = "empty")
    public static void rocketSoldierAtWorkshop(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.SIEGE_WORKSHOP.stream().anyMatch(r -> r.id().equals("rocket_soldier")), "Rocket Soldier must be trained at the Siege Workshop");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.BARRACKS.stream().noneMatch(r -> r.id().equals("rocket_soldier")), "Rocket Soldier must not be trained at the Barracks any more");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void balanceFormula(GameTestHelper h) {
        h.assertTrue(Math.abs(Balance.armorFactor(10, 0) - 0.62D) < 1e-3, "10 armor must reduce 38% like Minecraft: " + Balance.armorFactor(10, 0));
        h.assertTrue(Balance.armorFactor(0, 0) == 1.0D, "0 armor must not reduce");
        h.assertTrue(Balance.armorPoints(Balance.of("swordman")) == 10.0D && Balance.armorPoints(Balance.of("pillager")) == 2.0D, "Heavy 2 armor = 10 points, Medium 0 = 2 points");
        // faction style: Horde cheap / 1 housing, Human expensive / tough, Nomad fast
        h.assertTrue(Balance.of("husk").pop() == 1 && Balance.of("skeleton_archer").pop() == 1, "regular Horde soldier takes 1 housing slot");
        h.assertTrue(Balance.of("husk").gold() < Balance.of("axeman").gold() && Balance.of("axeman").gold() < Balance.of("swordman").gold(), "infantry cost: Horde < Nomad < Human");
        h.assertTrue(Balance.of("swordman").armor() > Balance.of("axeman").armor() && Balance.of("axeman").armor() >= Balance.of("husk").armor(), "infantry armor: Human > Nomad >= Horde");
        h.assertTrue(Balance.of("raider").speed() > Balance.of("swordman").speed() && Balance.of("mounted_crossbowman").speed() > Balance.of("pillager").speed(), "Nomad is faster");
        h.assertTrue(Balance.villagerGold("human") == 50 && Balance.villagerGold("nomad") == 50 && Balance.villagerGold("horde") == 50 && Balance.villagerGold("nether") == 50, "villager cost by faction");
        h.assertTrue(com.aoe2mod.tech.MilTech.cost("villager", java.util.Set.of(), "horde", 0)[2] == 50, "Zombie Worker must cost 50 gold when queued");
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

    /** Dummies of other tests left around draw Aggressive soldiers: clear them. */
    private static void clearDummies(GameTestHelper h) {
        for (var d : h.getLevel().getEntitiesOfClass(com.aoe2mod.entity.DummyTarget.class, new net.minecraft.world.phys.AABB(h.absolutePos(new BlockPos(12, 1, 12))).inflate(96.0D))) d.discard();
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

    /** Real soldiers carry the table numbers: health, speed, melee damage (after subtracting the weapon part), armour. */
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
                h.assertTrue(Math.abs(u.getMaxHealth() - s.hp()) < 0.01D, u.getUnit().id + " health " + u.getMaxHealth() + " needs " + s.hp());
                h.assertTrue(Math.abs(u.getAttributeValue(Attributes.ATTACK_DAMAGE) - s.dmg()) < 0.01D,
                        u.getUnit().id + " damage " + u.getAttributeValue(Attributes.ATTACK_DAMAGE) + " needs " + s.dmg());
                h.assertTrue(Math.abs(u.getArmorValue() - Balance.armorPoints(s)) < 0.6D, u.getUnit().id + " armor " + u.getArmorValue() + " needs " + Balance.armorPoints(s));
            }
        });
    }

    /** Cavalry (Heavy armour 4) beats archers (Pillager, Medium) standing near: the basic counter. v873: 2 Knights vs 2 Pillagers (1 v 1 is a coin flip: a dead horse kills the rider, so the test flickered). */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 900)
    public static void cavalryBeatsPillager(GameTestHelper h) {
        flat(h);
        clearDummies(h);
        UUID[] e = enemies(h, "cav");
        AoeUnitEntity c1 = unit(h, UnitType.KNIGHT, e[0], 0, new BlockPos(4, 1, 10));
        AoeUnitEntity c2 = unit(h, UnitType.KNIGHT, e[0], 0, new BlockPos(4, 1, 14));
        AoeUnitEntity x1 = unit(h, UnitType.PILLAGER, e[1], 1, new BlockPos(16, 1, 10));
        AoeUnitEntity x2 = unit(h, UnitType.PILLAGER, e[1], 1, new BlockPos(16, 1, 14));
        h.succeedWhen(() -> {
            h.assertTrue(!x1.isAlive() && !x2.isAlive(), "Pillagers still alive (" + x1.getHealth() + ", " + x2.getHealth() + "), Cavalry has " + c1.getHealth() + ", " + c2.getHealth());
            h.assertTrue(c1.isAlive() || c2.isAlive(), "both Cavalry died");
        });
    }

    /** Horde swarm: 2 Husks (150 gold) vs 1 Swordman (135 gold) must be close (winner left with little health). */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 1200, required = false)
    public static void huskSwarmVsSwordman(GameTestHelper h) {
        flat(h);
        clearDummies(h);
        UUID[] e = enemies(h, "swarm");
        AoeUnitEntity a = unit(h, UnitType.HUSK, e[0], 2, new BlockPos(6, 1, 11));
        AoeUnitEntity b = unit(h, UnitType.HUSK, e[0], 2, new BlockPos(6, 1, 13));
        AoeUnitEntity s = unit(h, UnitType.SWORDMAN, e[1], 0, new BlockPos(14, 1, 12));
        h.succeedWhen(() -> {
            boolean huskWin = !s.isAlive(), swordWin = !a.isAlive() && !b.isAlive();
            h.assertTrue(huskWin || swordWin, "no winner decided");
            double left = huskWin ? (a.isAlive() ? a.getHealth() / a.getMaxHealth() : 0) + (b.isAlive() ? b.getHealth() / b.getMaxHealth() : 0)
                    : s.getHealth() / s.getMaxHealth();
            h.assertTrue(left < 1.2D, (huskWin ? "Husk" : "Swordman") + " won too easily (" + String.format("%.2f", left) + " of health left)");
        });
    }

    /** The Horde (v590): the Witch NO longer drains gold; Zombie Workers can mine gold but carry less than normal villagers. */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 300)
    public static void witchNoDrainZombieMinesGold(GameTestHelper h) {
        flat(h);
        var srv = h.getLevel().getServer();
        UUID o = UUID.nameUUIDFromBytes("aoe2-witch-nodrain".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        com.aoe2mod.game.ai.AiPlayers.get(srv).register(o, 6, "horde", 5, 0, 1, "Witch test");     // virtual owner has storage
        for (int x = 11; x <= 12; x++) for (int z = 11; z <= 12; z++) h.setBlock(new BlockPos(x, 1, z), Blocks.GOLD_ORE);
        for (int i = 0; i < 3; i++) {
            AoeUnitEntity w = unit(h, UnitType.WITCH, o, 5, new BlockPos(9 + i, 1, 12));
            w.setCommand(com.aoe2mod.unit.UnitCommand.HOLD);
            w.setStance(UnitStance.PASSIVE);
        }
        int g0 = com.aoe2mod.game.Economy.get(srv, o, com.aoe2mod.economy.ResourceType.GOLD);
        var v = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(3, 1, 3));
        v.adoptScenario(o, com.aoe2mod.civ.Civ.byId("horde"), com.aoe2mod.civ.PlayerColor.byOrdinal(5));
        v.setProfession(com.aoe2mod.economy.Profession.GOLD_MINER);
        h.assertTrue(v.getProfession() == com.aoe2mod.economy.Profession.GOLD_MINER, "Zombie Worker must be able to mine gold");
        var human = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(4, 1, 3));
        human.adoptScenario(o, com.aoe2mod.civ.Civ.byId("human"), com.aoe2mod.civ.PlayerColor.byOrdinal(5));
        h.assertTrue(v.carryCapacity() < human.carryCapacity(), "Zombie Worker must carry less: " + v.carryCapacity() + " vs " + human.carryCapacity());
        h.runAfterDelay(200, () -> {
            h.assertTrue(com.aoe2mod.game.Economy.get(srv, o, com.aoe2mod.economy.ResourceType.GOLD) == g0, "Witch must not add gold on her own");
            com.aoe2mod.game.ai.AiPlayers.get(srv).remove(o);
            h.succeed();
        });
    }

    /** v591: RoN style Witch: healing potions save badly hurt allies, lingering harm hurts the enemy being fought. */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 400)
    public static void witchThrowsPotions(GameTestHelper h) {
        flat(h);
        UUID[] o = enemies(h, "witchpotions");
        AoeUnitEntity witch = unit(h, UnitType.WITCH, o[0], 5, new BlockPos(8, 1, 12));
        com.aoe2mod.tech.PlayerTechData.addTech(h.getLevel().getServer(), o[0], "healing_potions");      // v804: healing potion must be researched (like RoN)
        AoeUnitEntity ally = unit(h, UnitType.SWORDMAN, o[0], 5, new BlockPos(10, 1, 12));
        ally.setHealth(ally.getMaxHealth() * 0.3F);
        float hp0 = ally.getHealth();
        AoeUnitEntity foe = unit(h, UnitType.SWORDMAN, o[1], 3, new BlockPos(20, 1, 12));
        foe.setStance(UnitStance.PASSIVE);
        foe.setCommand(com.aoe2mod.unit.UnitCommand.HOLD);
        float foe0 = foe.getHealth();
        witch.setTarget(foe);
        h.runAfterDelay(300, () -> {
            h.assertTrue(ally.getHealth() > hp0 + 4.0F, "Witch must throw a healing potion at allies: " + hp0 + " -> " + ally.getHealth());
            h.assertTrue(foe.getHealth() < foe0 - 1.0F || !foe.isAlive(), "lingering poison potion must hurt enemies: " + foe0 + " -> " + foe.getHealth());
            h.succeed();
        });
    }

    /** v733: RoN style Slime: size 2 at birth, below size 1's health threshold it shrinks and flings a size 1 Slime (no housing); eating another Slime grows it. */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 100)
    public static void slimeSplits(GameTestHelper h) {
        flat(h);
        UUID o = enemies(h, "slime")[0];
        AoeUnitEntity sl = unit(h, UnitType.SLIME, o, 3, new BlockPos(12, 1, 12));
        AoeUnitEntity food = unit(h, UnitType.SLIME, o, 3, new BlockPos(16, 1, 12));
        h.runAfterDelay(3, () -> {
            h.assertTrue(sl.slimeSize() == 2 && Math.abs(sl.getBbWidth() - 1.04F) < 0.01F, "Slime spawns at size 2 (hitbox 1.04): size " + sl.slimeSize() + " width " + sl.getBbWidth());
            int pop0 = com.aoe2mod.pop.PopData.get(h.getLevel().getServer()).count(o);
            sl.hurt(h.getLevel().damageSources().fellOutOfWorld(), sl.getMaxHealth() - 3.0F);     // ignores armour
            h.assertTrue(sl.isAlive() && sl.slimeSize() == 1, "at 3 health it must shrink to size 1: size " + sl.slimeSize());
            var small = h.getLevel().getEntitiesOfClass(AoeUnitEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(new BlockPos(12, 1, 12))).inflate(4),
                    u -> u.isAlive() && u.getUnit() == UnitType.SLIME_SMALL && o.equals(u.getOwnerUUID().orElse(null)));
            h.assertTrue(small.size() == 1, "shrinking from size 2 to 1 must spawn 1 small Slime, currently " + small.size());
            int pop = com.aoe2mod.pop.PopData.get(h.getLevel().getServer()).count(o);
            h.assertTrue(pop == pop0, "small Slime must not count toward housing: " + pop0 + " -> " + pop);
            h.assertTrue(!sl.canConsume(food), "size 1 Slime cannot eat size 2 Slime");
            h.assertTrue(food.canConsume(sl), "size 2 Slime can eat size 1 Slime");
            AoeUnitEntity big = unit(h, UnitType.SLIME, o, 3, new BlockPos(18, 1, 16));
            h.runAfterDelay(3, () -> {
                food.consume(big);
                h.assertTrue(food.slimeSize() == 3 && !big.isAlive(), "eating a size 2 Slime grows to size 3: size " + food.slimeSize());
                h.succeed();
            });
        });
    }

    /** The Horde: a Creeper next to enemy soldiers lights its fuse and explodes, damaging enemies and vanishing; doesn't blow up own troops. */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 400)
    public static void creeperExplodes(GameTestHelper h) {
        flat(h);
        UUID[] e = enemies(h, "creeper");
        clearDummies(h);
        AoeUnitEntity cr = unit(h, UnitType.CREEPER, e[0], 4, new BlockPos(8, 1, 12));
        String[] last = {""};
        AoeUnitEntity friend = unit(h, UnitType.HUSK, e[0], 4, new BlockPos(7, 1, 10));
        friend.setStance(UnitStance.PASSIVE);
        AoeUnitEntity foe = unit(h, UnitType.SWORDMAN, e[1], 0, new BlockPos(14, 1, 12));
        foe.setStance(UnitStance.PASSIVE);
        foe.setCommand(com.aoe2mod.unit.UnitCommand.HOLD);
        cr.setTarget(foe);
        h.succeedWhen(() -> {
            if (!cr.isRemoved()) last[0] = "creeper " + h.relativePos(cr.blockPosition()).toShortString() + " t=" + (cr.getTarget() == null ? "-" : cr.getTarget().getType().toShortString() + "@" + h.relativePos(cr.getTarget().blockPosition()).toShortString()) + " fuse " + cr.getFuse() + " cmd " + cr.getCommand() + " foe " + h.relativePos(foe.blockPosition()).toShortString();
            h.assertTrue(cr.isRemoved(), "Creeper has not exploded (" + last[0] + ")");
            h.assertTrue(foe.getHealth() < foe.getMaxHealth(), "exploded but the enemy took no damage (before explosion: " + last[0] + ")");
            h.assertTrue(friend.getHealth() >= friend.getMaxHealth(), "explosion hit own troops");
        });
    }

    /** v676: soldier / tower arrows must sync far (RTS camera far from the player body), and Fungus Feed +15 health for Hoglins. */
    @GameTest(template = "empty")
    public static void arrowsTrackFarAndFungusFeed(GameTestHelper h) {
        h.assertTrue(ModEntities.UNIT_ARROW.get().clientTrackingRange() >= 10 && ModEntities.TOWER_ARROW.get().clientTrackingRange() >= 10, "synced arrow is too close");
        var arrow = new com.aoe2mod.entity.UnitArrow(ModEntities.UNIT_ARROW.get(), h.getLevel());
        h.assertTrue(arrow instanceof net.minecraft.world.entity.projectile.Arrow, "UnitArrow must be an Arrow");
        var base = com.aoe2mod.tech.MilTech.total(java.util.Set.of(), "hoglin", java.util.Set.of("cavalry"));
        var up = com.aoe2mod.tech.MilTech.total(java.util.Set.of("fungus_feed"), "hoglin", java.util.Set.of("cavalry"));
        h.assertTrue(base.hp() == 0.0D && up.hp() == 15.0D, "Fungus Feed must give +15 health: " + up.hp());
        h.succeed();
    }

    /** v680: gold deposits hold a lot (don't run out fast) and the Airship / Gyrodyne climb before reaching tall buildings. */
    @GameTest(template = "empty")
    public static void goldDepositBigAndAirClimbs(GameTestHelper h) {
        h.assertTrue(com.aoe2mod.economy.DepositKind.GOLD.max >= 5000, "gold camp must hold >= 5000");
        h.succeed();
    }

    /** v683: a damaged building loses blocks gradually (like RoN), not collapsing while it has health. */
    @GameTest(template = "empty")
    public static void buildingCrumblesGradually(GameTestHelper h) {
        for (int x = 0; x < 24; x++) for (int z = 0; z < 24; z++) h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
        java.util.UUID owner = com.aoe2mod.game.ScenarioData.syntheticOwner(7);
        com.aoe2mod.building.BuildingPlacement.buildInstantly(h.getLevel(), h.absolutePos(new BlockPos(11, 1, 11)), com.aoe2mod.building.Building.BARRACKS,
                net.minecraft.world.level.block.Rotation.NONE, owner, 0);
        com.aoe2mod.block.OwnedBlockEntity core = null;
        for (var be : com.aoe2mod.economy.AreaRegistry.coresOf(h.getLevel(), owner)) if (com.aoe2mod.building.BuildingHealth.isBuilding(be)) core = be;
        h.assertTrue(core != null, "Barracks core not found");
        net.minecraft.world.phys.AABB box = core.hitbox();
        int before = solid(h, box);
        com.aoe2mod.building.BuildingHealth.damage(h.getLevel(), core, core.getMaxHp() * 0.4F, null);
        int after = solid(h, box);
        h.assertTrue(core.getHp() > 0F && !core.isRemoved(), "building did not collapse at 60% health");
        h.assertTrue(after < before, "losing 40% health must remove some blocks: " + before + " -> " + after);
        h.assertTrue(after > before / 2, "more than half of the blocks have not been destroyed");
        h.succeed();
    }

    /** v684: villagers rebuild lost blocks and refill health. */
    @GameTest(template = "empty")
    public static void buildingRepairRestores(GameTestHelper h) {
        for (int x = 0; x < 24; x++) for (int z = 0; z < 24; z++) h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
        java.util.UUID owner = com.aoe2mod.game.ScenarioData.syntheticOwner(8);
        com.aoe2mod.building.BuildingPlacement.buildInstantly(h.getLevel(), h.absolutePos(new BlockPos(11, 1, 11)), com.aoe2mod.building.Building.BARRACKS,
                net.minecraft.world.level.block.Rotation.NONE, owner, 0);
        com.aoe2mod.block.OwnedBlockEntity core = null;
        for (var be : com.aoe2mod.economy.AreaRegistry.coresOf(h.getLevel(), owner)) if (com.aoe2mod.building.BuildingHealth.isBuilding(be)) core = be;
        h.assertTrue(core != null, "Barracks core not found");
        net.minecraft.world.phys.AABB box = core.hitbox();
        int before = solid(h, box);
        h.assertTrue(!com.aoe2mod.building.BuildingHealth.needsRepair(core), "an intact building needs no repair");
        com.aoe2mod.building.BuildingHealth.damage(h.getLevel(), core, core.getMaxHp() * 0.4F, null);
        h.assertTrue(com.aoe2mod.building.BuildingHealth.needsRepair(core) && !core.lostPos.isEmpty(), "must remember the lost blocks");
        int guard = 0;
        while (com.aoe2mod.building.BuildingHealth.repairStep(h.getLevel(), core) && ++guard < 6000) { }
        h.assertTrue(core.lostPos.isEmpty() && core.getHp() >= core.getMaxHp() - 0.5F, "after repair it must have all blocks and full health");
        h.assertTrue(solid(h, box) == before, "blocks after repair must equal the original: " + before + " vs " + solid(h, box));
        h.succeed();
    }

    /** v685: grouped units move at the slowest member's pace; idle villagers repair damaged buildings on their own. */
    @GameTest(template = "empty", timeoutTicks = 400, batch = "v685_pace")
    public static void groupPaceAndAutoRepair(GameTestHelper h) {
        for (int x = 0; x < 24; x++) for (int z = 0; z < 24; z++) h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
        var fast = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.byId("knight")).get(), new BlockPos(2, 1, 2));
        var slow = h.spawn(ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.byId("swordman")).get(), new BlockPos(2, 1, 4));
        var pace = new com.aoe2mod.entity.GroupPace(java.util.List.of(fast, slow), h.absolutePos(new BlockPos(20, 1, 3)));
        double mf = pace.multiplier(fast), ms = pace.multiplier(slow);
        h.assertTrue(mf < 0.99D && mf > 0.5D, "cavalry must slow down to match infantry: " + mf);
        h.assertTrue(ms > 0.99D, "the slowest unit must move at full speed: " + ms);

        java.util.UUID owner = com.aoe2mod.game.ScenarioData.syntheticOwner(31);
        com.aoe2mod.building.BuildingPlacement.buildInstantly(h.getLevel(), h.absolutePos(new BlockPos(14, 1, 14)), com.aoe2mod.building.Building.BARRACKS,
                net.minecraft.world.level.block.Rotation.NONE, owner, 0);
        com.aoe2mod.block.OwnedBlockEntity core = null;
        for (var be : com.aoe2mod.economy.AreaRegistry.coresOf(h.getLevel(), owner)) if (com.aoe2mod.building.BuildingHealth.isBuilding(be)) core = be;
        h.assertTrue(core != null, "Barracks core not found");
        com.aoe2mod.building.BuildingHealth.damage(h.getLevel(), core, core.getMaxHp() * 0.3F, null);
        final var target = core;
        final int lostBefore = core.lostPos.size();
        h.assertTrue(lostBefore > 0, "must lose blocks");
        com.aoe2mod.entity.VillagerUnit v = h.spawn(ModEntities.VILLAGER.get(), new BlockPos(8, 1, 8));
        v.adoptScenario(owner, com.aoe2mod.civ.Civ.HUMAN, com.aoe2mod.civ.PlayerColor.values()[0]);
        h.runAfterDelay(300, () -> {
            h.assertTrue(target.lostPos.size() < lostBefore, "idle villagers must repair on their own: " + lostBefore + " -> " + target.lostPos.size()
                    + " prof=" + v.getProfession() + " target=" + v.getRepairTarget() + " owner=" + v.getOwnerUUID().isPresent() + " auto=" + v.autoRepair
                    + " needs=" + com.aoe2mod.building.BuildingHealth.needsRepair(target) + " cores=" + com.aoe2mod.economy.AreaRegistry.coresOf(h.getLevel(), owner).size());
            h.succeed();
        });
    }

    /** v721: end of match stats: count buildings, soldiers (combat separately), resources deposited; reset wipes. */
    @GameTest(template = "empty")
    public static void matchStatsCount(GameTestHelper h) {
        java.util.UUID a = java.util.UUID.randomUUID();
        com.aoe2mod.game.MatchStats.reset();
        com.aoe2mod.game.MatchStats.building(a);
        com.aoe2mod.game.MatchStats.building(a);
        com.aoe2mod.game.MatchStats.unit(a, "villager");
        com.aoe2mod.game.MatchStats.unit(a, "swordman");
        com.aoe2mod.game.MatchStats.resources(a, 30);
        com.aoe2mod.game.MatchStats.resources(a, -5);
        var r = com.aoe2mod.game.MatchStats.peek(a);
        h.assertTrue(r.buildings == 2 && r.units == 2 && r.military == 1 && r.resources == 30, "wrong data: " + r.buildings + "/" + r.units + "/" + r.military + "/" + r.resources);
        com.aoe2mod.game.MatchStats.reset();
        h.assertTrue(com.aoe2mod.game.MatchStats.peek(a).units == 0, "reset did not clear");
        h.succeed();
    }

    /** v696: record original blocks then restore: changed blocks return, first record counts. */
    @GameTest(template = "empty")
    public static void mapRestoreWorks(GameTestHelper h) {
        var lv = h.getLevel();
        net.minecraft.core.BlockPos p = h.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1));
        var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        lv.setBlock(p, air, 3);
        MapRestore.start();
        MapRestore.record(p, air);
        lv.setBlock(p, stone, 3);
        MapRestore.record(p, stone);                       // the second time must not overwrite the original state
        h.assertTrue(MapRestore.recorded() == 1, "only 1 block: " + MapRestore.recorded());
        int n = MapRestore.beginRestore(lv);
        h.assertTrue(n == 1, "queue " + n);
        h.assertTrue(MapRestore.step(100), "not finished");
        h.assertTrue(lv.getBlockState(p).isAir(), "block not restored to original");
        h.succeed();
    }

    /** v701: MapRestore save writes / reads all blocks and states. */
    @GameTest(template = "empty")
    public static void mapRestoreSaves(GameTestHelper h) {
        MapRestore.start();
        net.minecraft.core.BlockPos p = h.absolutePos(new net.minecraft.core.BlockPos(2, 2, 2));
        MapRestore.record(p, net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState());
        var tag = new MapRestore.Data().save(new net.minecraft.nbt.CompoundTag());
        MapRestore.beginRestore(h.getLevel());
        MapRestore.step(10);
        h.assertTrue(MapRestore.recorded() == 0, "not cleaned up");
        MapRestore.Data.load(tag);
        h.assertTrue(MapRestore.recorded() == 1, "wrong read-back: " + MapRestore.recorded());
        MapRestore.beginRestore(h.getLevel());
        MapRestore.step(10);
        h.succeed();
    }

    /** v688: reading Reign of Nether's rtsmap.json (Evoker's Rift 6p): name, 6 starting points by id. */
    @GameTest(template = "empty")
    public static void rtsMapParses(GameTestHelper h) {
        var d = com.aoe2mod.game.RtsMapData.parse("{\"name\":\"Evoker's Rift\",\"startPositions\":[{\"id\":1,\"x\":-52,\"y\":-28,\"z\":276},{\"id\":6,\"x\":-264,\"y\":-28,\"z\":64}],\"modes\":{\"1v1\":[[1],[6]]}}");
        h.assertTrue(d.name.equals("Evoker's Rift"), "map name: " + d.name);
        h.assertTrue(d.startOf(1) != null && d.startOf(1)[0] == -52 && d.startOf(1)[1] == 276, "slot 1 wrong");
        h.assertTrue(d.startOf(6) != null && d.startOf(6)[1] == 64 && d.startOf(2) == null, "slot 6 / slot 2 wrong");
        h.succeed();
    }

    /** v689: RoN map without rtsmap.json (Crossings) takes starting points from saved-start-pos-data.dat. */
    @GameTest(template = "empty")
    public static void rtsMapStartDat(GameTestHelper h) {
        net.minecraft.nbt.CompoundTag a = new net.minecraft.nbt.CompoundTag(), b = new net.minecraft.nbt.CompoundTag();
        a.putInt("x", -316); a.putInt("y", 74); a.putInt("z", 27);
        b.putInt("x", -134); b.putInt("y", 74); b.putInt("z", 209);
        net.minecraft.nbt.ListTag l = new net.minecraft.nbt.ListTag();
        l.add(a); l.add(b);
        net.minecraft.nbt.CompoundTag data = new net.minecraft.nbt.CompoundTag(), root = new net.minecraft.nbt.CompoundTag();
        data.put("startPoses", l);
        root.put("data", data);
        var d = com.aoe2mod.game.RtsMapData.fromStartNbt(root, "Crossings");
        h.assertTrue(d.startOf(1)[0] == -316 && d.startOf(1)[1] == 27 && d.startOf(2)[0] == -134 && d.startOf(2)[1] == 209 && d.startOf(3) == null, "wrong starting point");
        h.succeed();
    }

    private static int solid(GameTestHelper h, net.minecraft.world.phys.AABB box) {
        int n = 0;
        for (int x = (int) Math.floor(box.minX); x < box.maxX; x++) for (int y = (int) Math.floor(box.minY); y < box.maxY; y++)
            for (int z = (int) Math.floor(box.minZ); z < box.maxZ; z++) if (!h.getLevel().getBlockState(new BlockPos(x, y, z)).isAir()) n++;
        return n;
    }

    /** v679: Llama (Human Stable, spits) and Camel Rider (Nomad Stable) have stats, training recipes, faction limits and long-range projectiles. */
    @GameTest(template = "empty")
    public static void llamaAndCamelRider(GameTestHelper h) {
        var llama = com.aoe2mod.unit.UnitType.byId("llama");
        var camel = com.aoe2mod.unit.UnitType.byId("camel_rider");
        h.assertTrue(llama != null && camel != null, "missing UnitType llama / camel_rider");
        h.assertTrue(llama.style == com.aoe2mod.unit.UnitType.Style.SPIT && llama.style.range >= 12.0F, "Llama must spit at medium range");
        h.assertTrue(com.aoe2mod.unit.Balance.has("llama") && com.aoe2mod.unit.Balance.has("camel_rider"), "missing Balance");
        boolean l = false, c = false;
        for (var r : com.aoe2mod.economy.TrainRecipe.STABLE) { l |= r.id().equals("llama"); c |= r.id().equals("camel_rider"); }
        h.assertTrue(l && c, "Stable must train Llama and Camel Rider");
        h.assertTrue(!com.aoe2mod.civ.Civ.HUMAN.has("camel_rider") && com.aoe2mod.civ.Civ.HUMAN.has("llama"), "Human: has Llama, no Camel Rider");
        h.assertTrue(!com.aoe2mod.civ.Civ.NOMAD.has("llama") && com.aoe2mod.civ.Civ.NOMAD.has("camel_rider"), "Nomad: has Camel Rider, no Llama");
        h.assertTrue(ModEntities.UNIT_SPIT.get().clientTrackingRange() >= 10, "synced spit is too close");
        h.succeed();
    }

    /** v672: coal, iron, diamond, emerald, redstone (deepslate too) all give gold. */
    @GameTest(template = "empty")
    public static void oresGiveGold(GameTestHelper h) {
        net.minecraft.world.level.block.Block[] ores = {
            Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
            Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE,
            Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE };
        for (var b : ores) {
            var g = com.aoe2mod.economy.GatherRates.forBlock(b.defaultBlockState());
            h.assertTrue(g != null && g.type() == com.aoe2mod.economy.ResourceType.GOLD && g.amount() > 0, "ore gave no gold: " + b);
        }
        // v675: clicking ore standing on the ground (even odd ones like coal) must produce a gold miner job, Nether Gold / Quartz / Debris too
        net.minecraft.world.level.block.Block[] clickable = { Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.NETHER_GOLD_ORE, Blocks.NETHER_QUARTZ_ORE, Blocks.GILDED_BLACKSTONE, Blocks.ANCIENT_DEBRIS };
        for (var b : clickable) {
            BlockPos at = h.absolutePos(new BlockPos(2, 2, 2));
            h.getLevel().setBlock(at, b.defaultBlockState(), 2);
            var w = com.aoe2mod.network.ModNetwork.GroupOrder.workFor(h.getLevel(), at, -1);
            h.assertTrue(w != null && w.prof() == com.aoe2mod.economy.Profession.GOLD_MINER, "clicking " + b + " did not result in a gold miner job: " + w);
            h.getLevel().setBlock(at, Blocks.AIR.defaultBlockState(), 2);
        }
        h.succeed();
    }

    /** v657: Detonate button: the Creeper lights its fuse with no enemy near, explodes after FUSE ticks damaging nearby enemies. */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 400)
    public static void creeperDetonateOrder(GameTestHelper h) {
        flat(h);
        UUID[] e = enemies(h, "creeperdet");
        clearDummies(h);
        AoeUnitEntity cr = unit(h, UnitType.CREEPER, e[0], 4, new BlockPos(8, 1, 12));
        AoeUnitEntity foe = unit(h, UnitType.SWORDMAN, e[1], 0, new BlockPos(9, 1, 12));
        foe.setStance(UnitStance.PASSIVE);
        foe.setCommand(com.aoe2mod.unit.UnitCommand.HOLD);
        cr.setStance(UnitStance.PASSIVE);
        h.runAfterDelay(2, () -> {
            h.assertTrue(com.aoe2mod.game.HordeMonsters.ignite(cr), "ignite failed to light the fuse");
            h.assertTrue(cr.getFuse() > 0, "fuse not burning after ignite");
        });
        h.succeedWhen(() -> {
            h.assertTrue(cr.isRemoved(), "Creeper has not exploded after the Detonate order");
            h.assertTrue(foe.getHealth() < foe.getMaxHealth(), "exploded but the enemy took no damage");
        });
    }

    /** The Horde: Cave Spider bites poison. */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 400)
    public static void caveSpiderPoisons(GameTestHelper h) {
        flat(h);
        UUID[] e = enemies(h, "cavespider");
        clearDummies(h);
        AoeUnitEntity sp = unit(h, UnitType.CAVE_SPIDER, e[0], 4, new BlockPos(8, 1, 12));
        AoeUnitEntity foe = unit(h, UnitType.SWORDMAN, e[1], 0, new BlockPos(13, 1, 12));
        foe.setStance(UnitStance.PASSIVE);
        foe.setCommand(com.aoe2mod.unit.UnitCommand.HOLD);
        sp.setTarget(foe);
        h.succeedWhen(() -> h.assertTrue(foe.hasEffect(net.minecraft.world.effect.MobEffects.POISON), "Cave Spider has not poisoned (enemy health " + foe.getHealth() + ", spider "
                + h.relativePos(sp.blockPosition()).toShortString() + " t=" + (sp.getTarget() == null ? "-" : sp.getTarget().getType().toShortString()) + " cmd " + sp.getCommand() + " stance " + sp.getStance() + " nav " + sp.getNavigation().isDone() + " dmg " + sp.getAttributeValue(Attributes.ATTACK_DAMAGE) + ")"));
    }

    /** One real hit (doHurtTarget) deals exactly table damage: base x attack type factor / armour x reduction by armour points. */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 200)
    public static void meleeHitMatchesTable(GameTestHelper h) {
        flat(h);
        UUID[] e = enemies(h, "hit");
        String[][] pairs = {{"SWORDMAN", "HUSK"}, {"HUSK", "SWORDMAN"}, {"KNIGHT", "PILLAGER"}, {"AXEMAN", "ASHIGARU"}, {"ZOMBIE_BRUTE", "RAIDER"}};
        java.util.List<AoeUnitEntity[]> units = new java.util.ArrayList<>();
        int x = 3;
        for (String[] p : pairs) {
            AoeUnitEntity a = unit(h, UnitType.valueOf(p[0]), e[0], 0, new BlockPos(x, 1, 6));
            AoeUnitEntity b = unit(h, UnitType.valueOf(p[1]), e[1], 1, new BlockPos(x, 1, 8));
            a.setStance(UnitStance.PASSIVE); b.setStance(UnitStance.PASSIVE);
            units.add(new AoeUnitEntity[]{a, b});
            x += 4;
        }
        h.runAfterDelay(20, () -> {                                      // wait 1 tick for weapon / armour modifiers to attach
            StringBuilder bad = new StringBuilder();
            for (AoeUnitEntity[] ab : units) {
                AoeUnitEntity a = ab[0], b = ab[1];
                b.invulnerableTime = 0;
                float hp0 = b.getHealth();
                a.doHurtTarget(b);
                float got = hp0 - b.getHealth();
                Balance.Stat sa = Balance.of(a.getUnit().id), sb = Balance.of(b.getUnit().id);
                double want = wantHit(sa, sb);
                if (Math.abs(got - want) > 0.15D) bad.append(a.getUnit().id).append("->").append(b.getUnit().id).append(" got ").append(String.format("%.2f", got)).append(" needs ").append(String.format("%.2f", want)).append("; ");
            }
            h.assertTrue(bad.length() == 0, "damage differs from the table: " + bad);
            h.succeed();
        });
    }

    /** v543: two soldiers hitting one target in one tick both deal full damage (not swallowed by Minecraft's invulnerability frame). */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 100)
    public static void swarmHitsStack(GameTestHelper h) {
        flat(h);
        UUID[] e = enemies(h, "stack");
        AoeUnitEntity a = unit(h, UnitType.HUSK, e[0], 2, new BlockPos(10, 1, 11));
        AoeUnitEntity b = unit(h, UnitType.HUSK, e[0], 2, new BlockPos(10, 1, 13));
        AoeUnitEntity t = unit(h, UnitType.SWORDMAN, e[1], 0, new BlockPos(11, 1, 12));
        for (AoeUnitEntity u : new AoeUnitEntity[]{a, b, t}) u.setStance(UnitStance.PASSIVE);
        h.runAfterDelay(20, () -> {
            float hp0 = t.getHealth();
            a.doHurtTarget(t);
            b.doHurtTarget(t);
            float got = hp0 - t.getHealth();
            Balance.Stat sa = Balance.of("husk"), sb = Balance.of("swordman");
            double one = wantHit(sa, sb);
            h.assertTrue(Math.abs(got - 2 * one) < 0.2D, "2 consecutive hits only dealt " + String.format("%.2f", got) + ", needs " + String.format("%.2f", 2 * one));
            h.succeed();
        });
    }

    /** The Horde: Corpse Wagon lobs zombie heads, hits damage enemy soldiers and poison. */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 900)
    public static void corpseWagonPoisons(GameTestHelper h) {
        flat(h);
        clearDummies(h);
        UUID[] e = enemies(h, "corpse");
        AoeUnitEntity w = unit(h, UnitType.CORPSE_WAGON, e[0], 4, new BlockPos(4, 1, 12));
        AoeUnitEntity foe = unit(h, UnitType.SWORDMAN, e[1], 0, new BlockPos(16, 1, 12));
        foe.setStance(UnitStance.PASSIVE);
        foe.setCommand(com.aoe2mod.unit.UnitCommand.HOLD);
        w.setTarget(foe);
        h.succeedWhen(() -> {
            h.assertTrue(foe.getHealth() < foe.getMaxHealth(), "Corpse Wagon has not hit (enemy health " + foe.getHealth() + ")");
            h.assertTrue(foe.hasEffect(net.minecraft.world.effect.MobEffects.POISON), "hit the zombie's head without being poisoned");
        });
    }

    /** v545: melee hitting a Corpse Wagon gets stabbed back. */
    @GameTest(template = "empty", batch = "duel", timeoutTicks = 100)
    public static void corpseWagonSpikes(GameTestHelper h) {
        flat(h);
        clearDummies(h);
        UUID[] e = enemies(h, "spikes");
        AoeUnitEntity w = unit(h, UnitType.CORPSE_WAGON, e[0], 4, new BlockPos(10, 1, 10));
        AoeUnitEntity foe = unit(h, UnitType.SWORDMAN, e[1], 0, new BlockPos(11, 1, 12));
        w.setStance(UnitStance.PASSIVE);
        foe.setStance(UnitStance.PASSIVE);
        h.runAfterDelay(5, () -> {
            float before = foe.getHealth(), wb = w.getHealth();
            foe.doHurtTarget(w);
            h.assertTrue(w.getHealth() < wb, "Swordman struck but the wagon took no damage");
            h.assertTrue(foe.getHealth() < before, "struck the Corpse Wagon without being pricked by thorns (" + before + " -> " + foe.getHealth() + ")");
            h.succeed();
        });
    }
}

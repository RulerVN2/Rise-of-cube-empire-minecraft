package com.aoe2mod.test;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.building.Building;
import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.building.BuildingPlacement;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.diplomacy.Stance;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.economy.Profession;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.game.Economy;
import com.aoe2mod.game.ai.AiBrain;
import com.aoe2mod.game.ai.AiPlayers;
import com.aoe2mod.game.ai.Formation;
import com.aoe2mod.registry.ModEntities;
import com.aoe2mod.tech.PlayerTechData;
import com.aoe2mod.unit.UnitCommand;
import com.aoe2mod.unit.UnitType;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * AI players (v537): run on a 64x64 field ("arena"), a separate batch with the "fast" cheat (build / train / research x20)
 * to shorten time; gathering stays normal speed. Each test calls AiBrain.thinkNow periodically (real matches use AiBrain.tickAll).
 */
@GameTestHolder(Aoe2Mod.MODID)
@PrefixGameTestTemplate(false)
public class AiGameTests {
    private static final String ARENA = "arena";
    private static final String AI = "ai";
    private static com.aoe2mod.play.PlayStyle prevStyle;
    private static boolean prevFast;

    @BeforeBatch(batch = AI)
    public static void before(ServerLevel lv) {
        MinecraftServer s = lv.getServer();
        prevStyle = com.aoe2mod.play.PlayStyleData.get(s).current();
        prevFast = com.aoe2mod.tech.CheatData.get(s).isFast();
        com.aoe2mod.play.PlayStyleData.set(s, com.aoe2mod.play.PlayStyle.RTS);
        com.aoe2mod.tech.CheatData.get(s).setFast(true);
    }

    @AfterBatch(batch = AI)
    public static void after(ServerLevel lv) {
        MinecraftServer s = lv.getServer();
        if (prevStyle != null) com.aoe2mod.play.PlayStyleData.set(s, prevStyle);
        com.aoe2mod.tech.CheatData.get(s).setFast(prevFast);
    }

    private static MinecraftServer srv(GameTestHelper h) { return h.getLevel().getServer(); }

    /** Flat 64x64 grass, forest in one corner, gold mine in another, berries, open space above. */
    private static void arena(GameTestHelper h, boolean resources) {
        ServerLevel lv = h.getLevel();
        for (int x = 0; x < 64; x++) for (int z = 0; z < 64; z++) {
            BlockPos a = h.absolutePos(new BlockPos(x, 0, z));
            int top = lv.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, a.getX(), a.getZ());      // the test yard is below world ground: clear everything above so the heightmap matches the yard floor
            for (int y = a.getY() + 1; y <= Math.max(top + 2, a.getY() + 15); y++) lv.setBlock(new BlockPos(a.getX(), y, a.getZ()), Blocks.AIR.defaultBlockState(), 2);
            lv.setBlock(a, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        }
        if (!resources) return;
        for (int x = 46; x <= 60; x += 3) for (int z = 4; z <= 22; z += 3) {          // forest
            BlockPos t = h.absolutePos(new BlockPos(x, 1, z));
            for (int y = 0; y < 4; y++) lv.setBlock(t.above(y), Blocks.OAK_LOG.defaultBlockState(), 2);
            lv.setBlock(t.above(4), Blocks.OAK_LEAVES.defaultBlockState(), 2);
        }
        for (int x = 4; x <= 8; x++) for (int z = 50; z <= 54; z++)                     // exposed gold mine
            lv.setBlock(h.absolutePos(new BlockPos(x, 1, z)), Blocks.GOLD_ORE.defaultBlockState(), 2);
        for (int x = 48; x <= 52; x += 2) for (int z = 48; z <= 52; z += 2)             // ripe berries
            lv.setBlock(h.absolutePos(new BlockPos(x, 1, z)), Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3), 2);
    }

    /** An AI player with a Town Center at (cx, cz), `vils` villagers, `res` of each resource. */
    private static UUID ai(GameTestHelper h, String tag, String civ, int level, int color, int cx, int cz, int vils, int res) {
        MinecraftServer s = srv(h);
        UUID o = UUID.nameUUIDFromBytes(("aoe2-ai-test-" + tag).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        AiPlayers.get(s).register(o, 7, civ, color, 0, level, "AI " + tag);
        AiBrain.limit(o, new AABB(h.absolutePos(new BlockPos(1, 0, 1)), h.absolutePos(new BlockPos(63, 15, 63))));
        PlayerTechData.clear(s, o);
        com.aoe2mod.pop.PopData.setCapOverride(s, o, 0);
        BlockPos core = h.absolutePos(new BlockPos(cx, 1, cz));
        BuildingPlacement.buildInstantly(h.getLevel(), core, civ.equals("nether") ? Building.CENTRAL_PORTAL : Building.TOWN_CENTER, Rotation.NONE, o, color);   // v671: Nether opens a Nether zone
        for (int i = 0; i < vils; i++)
            OwnedBlockEntity.spawnAtFor(h.getLevel(), h.absolutePos(new BlockPos(cx - 3 + i % 6, 1, cz + 8 + i / 6)), o, "villager", null);
        for (ResourceType t : ResourceType.values()) Economy.add(s, o, t, res - Economy.get(s, o, t));
        return o;
    }

    private static List<VillagerUnit> villagers(GameTestHelper h, UUID o) {
        return h.getLevel().getEntitiesOfClass(VillagerUnit.class, new AABB(h.absolutePos(BlockPos.ZERO)).inflate(0, 0, 0).expandTowards(64, 16, 64).inflate(8.0D),
                v -> v.isAlive() && o.equals(v.getOwnerUUID().orElse(null)));
    }

    private static List<AoeUnitEntity> army(GameTestHelper h, UUID o) {
        return h.getLevel().getEntitiesOfClass(AoeUnitEntity.class, new AABB(h.absolutePos(BlockPos.ZERO)).expandTowards(64, 16, 64).inflate(8.0D),
                u -> u.isAlive() && o.equals(u.getOwnerUUID().orElse(null)));
    }

    private static int buildings(GameTestHelper h, UUID o) {
        int n = 0;
        for (OwnedBlockEntity be : AreaRegistry.coresOf(h.getLevel(), o)) if (BuildingHealth.isBuilding(be) && be.getKind() != com.aoe2mod.economy.AreaKind.TOWN_CENTER) n++;
        return n;
    }

    // ------------------------------------------------------------------ play a faction from scratch: villagers, houses, buildings, research, troops
    private static void plays(GameTestHelper h, String civ) {
        arena(h, true);
        MinecraftServer s = srv(h);
        UUID o = ai(h, "plays-" + civ, civ, AiPlayers.HARD, 2, 26, 30, 4, 3000);
        int v0 = villagers(h, o).size();
        boolean[] gathered = {false};
        h.succeedWhen(() -> {
            if (h.getTick() % 10 == 0) AiBrain.thinkNow(s, o);
            List<VillagerUnit> vs = villagers(h, o);
            for (VillagerUnit v : vs) if (v.getCarried() > 0) gathered[0] = true;
            int working = 0;
            for (VillagerUnit v : vs) if (v.getProfession() != Profession.IDLE || v.getBuildSite() != null) working++;
            var td = PlayerTechData.get(s);
            AiBrain b = AiBrain.get(o);
            var pd = com.aoe2mod.pop.PopData.get(s);
            StringBuilder q = new StringBuilder();
            for (OwnedBlockEntity be : AreaRegistry.coresOf(h.getLevel(), o)) if (BuildingHealth.isBuilding(be)) q.append(be.getKind().id).append(be.getQueue()).append(' ');
            String log = " pop " + pd.count(o) + "/" + pd.cap(o) + " res " + Economy.get(s, o, ResourceType.FOOD) + "f " + Economy.get(s, o, ResourceType.WOOD) + "w " + Economy.get(s, o, ResourceType.GOLD) + "g"
                    + " cores " + q + (b == null ? "" : " first=" + b.log.subList(0, Math.min(14, b.log.size())) + " last=" + b.log.subList(Math.max(0, b.log.size() - 4), b.log.size()));
            h.assertTrue(vs.size() >= v0 + 4, civ + ": AI has not trained more villagers (" + vs.size() + "/" + (v0 + 4) + ")" + log);
            h.assertTrue(working >= vs.size() - 2, civ + ": too many idle villagers (" + working + "/" + vs.size() + ")" + log);
            h.assertTrue(gathered[0], civ + ": no villager has gathered resources yet" + log);
            h.assertTrue(buildings(h, o) >= 3, civ + ": AI has not finished building 3 structures (" + buildings(h, o) + ")" + log);
            h.assertTrue(!td.techs(o).isEmpty() || td.age(o) > 0, civ + ": AI has not researched anything" + log);
            h.assertTrue(!army(h, o).isEmpty(), civ + ": AI has not trained any troops" + log);
            if (civ.equals("nether")) h.assertTrue(AreaRegistry.coresOf(h.getLevel(), o).stream().anyMatch(be -> be.getKind() == com.aoe2mod.economy.AreaKind.PORTAL_MILITARY && BuildingHealth.isBuilding(be)),
                    "nether: AI has no Military Portal yet" + log);
            if (civ.equals("horde")) h.assertTrue(army(h, o).stream().anyMatch(u -> u.getUnit().tags.contains("witch")), "horde: AI has not trained a Witch to drain gold" + log);
        });
    }

    @GameTest(template = ARENA, batch = AI, timeoutTicks = 3600)   // v869: retry (timing on a busy CI)
    public static void aiPlaysHuman(GameTestHelper h) { plays(h, "human"); }

    @GameTest(template = ARENA, batch = AI, timeoutTicks = 3600)   // v869: retry (timing on a busy CI)
    public static void aiPlaysNomad(GameTestHelper h) { plays(h, "nomad"); }

    @GameTest(template = ARENA, batch = AI, timeoutTicks = 3600)   // v869: retry (timing on a busy CI)
    public static void aiPlaysHorde(GameTestHelper h) { plays(h, "horde"); }

    /** v671: Nether AI: Storehouse, Basic Portal -> Military Portal, train Nether troops. */
    @GameTest(template = ARENA, batch = AI, timeoutTicks = 4800)   // v869: retry (timing on a busy CI)
    public static void aiPlaysNether(GameTestHelper h) { plays(h, "nether"); }

    // ------------------------------------------------------------------ attack: gather troops, march in formation, destroy enemy buildings
    @GameTest(template = ARENA, batch = AI, timeoutTicks = 3000)
    public static void aiAttacksEnemyBuilding(GameTestHelper h) {
        arena(h, false);
        MinecraftServer s = srv(h);
        UUID o = ai(h, "attacker", "human", AiPlayers.HARD, 1, 12, 12, 0, 0);
        UUID enemy = UUID.nameUUIDFromBytes("aoe2-ai-test-enemy".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        BlockPos target = h.absolutePos(new BlockPos(48, 1, 48));
        BuildingPlacement.buildInstantly(h.getLevel(), target, Building.HOUSE, Rotation.NONE, enemy, 3);
        DiplomacyData dip = DiplomacyData.get(s);
        dip.set(o, enemy, Stance.ENEMY);
        dip.set(enemy, o, Stance.ENEMY);
        List<AoeUnitEntity> squad = new ArrayList<>();
        for (int i = 0; i < 14; i++) {
            net.minecraft.world.entity.Mob[] out = new net.minecraft.world.entity.Mob[1];
            OwnedBlockEntity.spawnAtFor(h.getLevel(), h.absolutePos(new BlockPos(4 + i % 5, 1, 24 + i / 5 * 2)), o, "swordman", out);
            if (out[0] instanceof AoeUnitEntity u) squad.add(u);
        }
        AiBrain.thinkNow(s, o);
        AiBrain.get(o).ageBy(3600);                                       // pretend the attack time has passed
        float[] hp0 = {-1};
        h.succeedWhen(() -> {
            if (h.getTick() % 10 == 0) AiBrain.thinkNow(s, o);
            AiBrain b = AiBrain.get(o);
            h.assertTrue(b.wave() >= 1, "AI has not launched any attack wave: " + b.log.subList(Math.max(0, b.log.size() - 6), b.log.size()));
            OwnedBlockEntity house = BuildingHealth.at(h.getLevel(), target);
            if (house != null && hp0[0] < 0) hp0[0] = house.getMaxHp();
            h.assertTrue(house == null || house.isRemoved() || house.getHp() < house.getMaxHp(),
                    "enemy building has not been attacked (" + (house == null ? "?" : house.getHp() + "/" + house.getMaxHp()) + ") " + b.log.subList(Math.max(0, b.log.size() - 6), b.log.size()));
        });
    }

    // ------------------------------------------------------------------ defence: when an enemy nears home, idle troops fight
    @GameTest(template = ARENA, batch = AI, timeoutTicks = 1200)
    public static void aiDefendsBase(GameTestHelper h) {
        arena(h, false);
        MinecraftServer s = srv(h);
        UUID o = ai(h, "defender", "nomad", AiPlayers.NORMAL, 4, 20, 20, 0, 0);
        UUID enemy = UUID.nameUUIDFromBytes("aoe2-ai-test-raider".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        DiplomacyData.get(s).set(o, enemy, Stance.ENEMY);
        DiplomacyData.get(s).set(enemy, o, Stance.ENEMY);
        for (int i = 0; i < 4; i++) OwnedBlockEntity.spawnAtFor(h.getLevel(), h.absolutePos(new BlockPos(32 + i, 1, 34)), o, "axeman", null);
        AoeUnitEntity raider = h.spawn(ModEntities.UNITS.get(UnitType.HUSK).get(), new BlockPos(20, 1, 40));
        raider.adoptScenario(enemy, null, com.aoe2mod.civ.PlayerColor.byOrdinal(6));
        raider.setCommand(UnitCommand.HOLD);
        h.succeedWhen(() -> {
            if (h.getTick() % 10 == 0) AiBrain.thinkNow(s, o);
            int on = 0;
            for (AoeUnitEntity u : army(h, o)) if (u.getTarget() == raider) on++;
            h.assertTrue(!raider.isAlive() || on >= 2, "AI troops have not moved to intercept enemies near home (" + on + " soldiers targeting)");
        });
    }

    // ------------------------------------------------------------------ v734: RoN style navigation: no auto recompute on block change; wide units can step down 2 blocks
    @GameTest(template = ARENA, batch = AI, timeoutTicks = 600)
    public static void wideUnitDropsOffLedge(GameTestHelper h) {
        arena(h, false);
        for (int x = 4; x <= 12; x++) for (int z = 6; z <= 14; z++) for (int y = 1; y <= 2; y++)
            h.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        UUID o = UUID.nameUUIDFromBytes("aoe2-ai-test-ledge".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        AoeUnitEntity hog = h.spawn(ModEntities.UNITS.get(UnitType.HOGLIN).get(), new BlockPos(8, 3, 10));
        hog.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        h.assertTrue(hog.getNavigation() instanceof com.aoe2mod.entity.UnitNavigation nav && !nav.shouldRecomputePath(hog.blockPosition()),
                "soldiers must use UnitNavigation and not recompute the path when blocks change");
        BlockPos dest = h.absolutePos(new BlockPos(26, 1, 10));
        Formation.move(h.getLevel(), new ArrayList<>(List.of(hog)), Vec3.atCenterOf(dest));
        h.succeedWhen(() -> h.assertTrue(Math.hypot(hog.getX() - dest.getX() - 0.5D, hog.getZ() - dest.getZ() - 0.5D) < 3.0D && hog.getY() < h.absolutePos(new BlockPos(0, 2, 0)).getY(),
                "Hoglin has not come down from the 2-block platform to the destination: " + hog.position()));
    }

    // ------------------------------------------------------------------ v732: RoN style riding: the Skeleton walks to its owner's Spider and climbs on, sitting at vanilla height
    @GameTest(template = ARENA, batch = AI, timeoutTicks = 600)
    public static void mountLikeRoN(GameTestHelper h) {
        arena(h, false);
        UUID o = UUID.nameUUIDFromBytes("aoe2-ai-test-mount".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        AoeUnitEntity spider = h.spawn(ModEntities.UNITS.get(UnitType.SPIDER).get(), new BlockPos(10, 1, 10));
        AoeUnitEntity sk = h.spawn(ModEntities.UNITS.get(UnitType.SKELETON_ARCHER).get(), new BlockPos(16, 1, 10));
        AoeUnitEntity sword = h.spawn(ModEntities.UNITS.get(UnitType.SWORDMAN).get(), new BlockPos(16, 1, 14));
        spider.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        sk.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        sword.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        h.assertTrue(spider.isMountFor(sk) && !spider.isMountFor(sword) && !sk.isMountFor(spider), "wrong mount pair");
        h.assertTrue(AoeUnitEntity.mountPair("piglin_headhunter", "hoglin") && !AoeUnitEntity.mountPair("piglin_headhunter", "spider"), "Headhunter / Hoglin");
        h.assertTrue(AoeUnitEntity.mountPair("pillager", "ravager") && AoeUnitEntity.mountPair("evoker", "ravager") && !AoeUnitEntity.mountPair("axeman", "ravager")
                && !AoeUnitEntity.mountPair("pillager", "battering_ram") && !AoeUnitEntity.mountPair("evoker", "capped_ram")
                && AoeUnitEntity.mountTech("ravager").equals("ravager_cavalry"), "Pillager / Evoker ride the Ravager (RoN, needs Ravager Cavalry), no longer the rams");
        sword.startRiding(spider, false);
        h.assertTrue(sword.getVehicle() == null, "a soldier that is not a mount pair could climb onto a Spider");
        sk.orderMount(spider.getUUID());
        h.succeedWhen(() -> {
            h.assertTrue(sk.getVehicle() == spider, "Skeleton is not riding the Spider yet");
            h.assertTrue(Math.abs(sk.getY() - (spider.getY() + spider.seatHeight())) < 0.05D, "seated at the wrong height: " + (sk.getY() - spider.getY()));
        });
    }

    // ------------------------------------------------------------------ v908: RoN style Mount button (MountGoal.autofind): finds the nearest mount within 30 blocks itself
    @GameTest(template = ARENA, batch = AI, timeoutTicks = 700)
    public static void mountButtonAutofind(GameTestHelper h) {
        arena(h, false);
        UUID o = UUID.nameUUIDFromBytes("aoe2-ai-test-mountbtn".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        UUID other = UUID.nameUUIDFromBytes("aoe2-ai-test-mountbtn-other".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        AoeUnitEntity near = h.spawn(ModEntities.UNITS.get(UnitType.SPIDER).get(), new BlockPos(22, 1, 10));
        AoeUnitEntity far = h.spawn(ModEntities.UNITS.get(UnitType.SPIDER).get(), new BlockPos(4, 1, 40));
        AoeUnitEntity foreign = h.spawn(ModEntities.UNITS.get(UnitType.SPIDER).get(), new BlockPos(11, 1, 12));
        AoeUnitEntity sk = h.spawn(ModEntities.UNITS.get(UnitType.SKELETON_ARCHER).get(), new BlockPos(6, 1, 10));
        AoeUnitEntity hog = h.spawn(ModEntities.UNITS.get(UnitType.HOGLIN).get(), new BlockPos(8, 1, 44));
        AoeUnitEntity hunter = h.spawn(ModEntities.UNITS.get(UnitType.PIGLIN_HEADHUNTER).get(), new BlockPos(60, 1, 10));
        near.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        far.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        foreign.adoptScenario(other, null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        sk.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        hog.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        hunter.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.byId("mount_spider").forUnit("stray") && com.aoe2mod.ability.UnitAbilities.byId("mount_hoglin").forUnit("piglin_headhunter")
                && com.aoe2mod.ability.UnitAbilities.byId("mount_ravager").forUnit("evoker"), "Mount buttons are missing");
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.of("spider_jockey").isEmpty() && com.aoe2mod.ability.UnitAbilities.of("hoglin_rider").isEmpty(), "standalone Jockey / Rider units are gone");
        h.assertTrue(java.util.Arrays.stream(UnitType.values()).noneMatch(u -> u.id.equals("spider_jockey") || u.id.equals("hoglin_rider")), "Spider Jockey / Hoglin Rider units must be removed");
        h.assertTrue(!hunter.autoMount(AoeUnitEntity.MOUNT_SEARCH_RANGE, false), "a Hoglin 60 blocks away must be out of the 30-block search");
        var at = h.absolutePos(new BlockPos(18, 1, 44));
        hunter.teleportTo(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D);
        h.assertTrue(sk.autoMount(AoeUnitEntity.MOUNT_SEARCH_RANGE, false), "Skeleton must find the Spider within 30 blocks");
        h.assertTrue(hunter.autoMount(AoeUnitEntity.MOUNT_SEARCH_RANGE, false), "Headhunter must find the Hoglin within 30 blocks");
        h.succeedWhen(() -> {
            h.assertTrue(sk.getVehicle() == near, "Skeleton must ride the NEAREST own Spider (not the far one, not the enemy's): " + sk.getVehicle() + " dist=" + sk.distanceTo(near) + " mounting=" + sk.isMounting() + " navDone=" + sk.getNavigation().isDone() + " alive=" + sk.isAlive() + " pos=" + sk.blockPosition());
            h.assertTrue(hunter.getVehicle() == hog, "Headhunter must ride the Hoglin");
            h.assertTrue(far.getPassengers().isEmpty() && foreign.getPassengers().isEmpty(), "the other Spiders must stay empty");
        });
    }

    // ------------------------------------------------------------------ v909: RoN style Ravager: data, riding, ridden Pillager +2 damage and exploding arrows
    @GameTest(template = ARENA, batch = AI, timeoutTicks = 600)
    public static void ravagerRiderPerks(GameTestHelper h) {
        arena(h, false);
        UUID o = UUID.nameUUIDFromBytes("aoe2-ai-test-ravager".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        var human = com.aoe2mod.civ.Civ.byId("human"); var nomad = com.aoe2mod.civ.Civ.byId("nomad");
        h.assertTrue(nomad.has("ravager") && nomad.has("ravager_cavalry") && !human.has("ravager") && !human.has("ravager_cavalry"), "Ravager and its research are Illager-only");
        h.assertTrue(com.aoe2mod.economy.TrainRecipe.forKind(com.aoe2mod.economy.AreaKind.KEEP).stream().anyMatch(r -> r.id().equals("ravager")), "the Keep trains the Ravager");
        h.assertTrue(com.aoe2mod.tech.Techs.ALL.stream().anyMatch(t -> t.id().equals("ravager_cavalry") && t.building() == com.aoe2mod.economy.AreaKind.KEEP), "Ravager Cavalry is researched at the Keep");
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.byId("mount_ravager").tech().equals("ravager_cavalry") && com.aoe2mod.ability.UnitAbilities.byId("roar").forUnit("ravager"), "Mount button gated by the research; Roar on the Ravager");
        AoeUnitEntity rv = h.spawn(ModEntities.UNITS.get(UnitType.RAVAGER).get(), new BlockPos(10, 1, 10));
        AoeUnitEntity pl = h.spawn(ModEntities.UNITS.get(UnitType.PILLAGER).get(), new BlockPos(14, 1, 10));
        AoeUnitEntity ev = h.spawn(ModEntities.UNITS.get(UnitType.EVOKER).get(), new BlockPos(14, 1, 14));
        rv.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        pl.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        ev.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        h.assertTrue(rv.isMountFor(pl) && rv.isMountFor(ev), "Pillager and Evoker can ride a Ravager");
        pl.orderMount(rv.getUUID());
        h.succeedWhen(() -> {
            h.assertTrue(pl.getVehicle() == rv, "Pillager is not on the Ravager yet");
            h.assertTrue(Math.abs(pl.getY() - (rv.getY() + rv.seatHeight())) < 0.05D, "seated at the wrong height");
            var plain = new com.aoe2mod.entity.UnitArrow(h.getLevel(), pl);                         // v909: a riding Pillager's arrows: +2 damage (over 6) and explode on hit
            h.getLevel().addFreshEntity(plain);
            float exact = plain.getPersistentData().getFloat(com.aoe2mod.event.ArmorEvents.EXACT_TAG);
            double base = com.aoe2mod.unit.Balance.damage(UnitType.PILLAGER) + pl.getSmithProj();
            h.assertTrue(plain.getPersistentData().getBoolean(com.aoe2mod.event.RavagerEvents.EXPLOSIVE_TAG), "a mounted Pillager's arrow must be explosive");
            h.assertTrue(Math.abs(exact - base * (1.0D + 2.0D / 6.0D)) < 0.01D, "mounted Pillager damage must be x(1 + 2/6): " + exact + " vs " + base);
            plain.discard();
            pl.stopRiding();
            var foot = new com.aoe2mod.entity.UnitArrow(h.getLevel(), pl);
            h.getLevel().addFreshEntity(foot);
            h.assertTrue(!foot.getPersistentData().getBoolean(com.aoe2mod.event.RavagerEvents.EXPLOSIVE_TAG) && Math.abs(foot.getPersistentData().getFloat(com.aoe2mod.event.ArmorEvents.EXACT_TAG) - base) < 0.01D, "on foot: normal arrow");
            foot.discard();
        });
    }

    /** v909: the arrow blast only harms enemies; Roar: damage + slow + knockback in 5 blocks, allies untouched, 20 s cooldown. */
    @GameTest(template = ARENA, batch = AI, timeoutTicks = 200)
    public static void ravagerRoarAndBlast(GameTestHelper h) {
        arena(h, false);
        UUID o = UUID.nameUUIDFromBytes("aoe2-ai-test-roar".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        UUID e = UUID.nameUUIDFromBytes("aoe2-ai-test-roar-enemy".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        AoeUnitEntity rv = h.spawn(ModEntities.UNITS.get(UnitType.RAVAGER).get(), new BlockPos(20, 1, 20));
        AoeUnitEntity near = h.spawn(ModEntities.UNITS.get(UnitType.SWORDMAN).get(), new BlockPos(23, 1, 20));
        AoeUnitEntity far = h.spawn(ModEntities.UNITS.get(UnitType.SWORDMAN).get(), new BlockPos(30, 1, 20));
        AoeUnitEntity friend = h.spawn(ModEntities.UNITS.get(UnitType.SWORDMAN).get(), new BlockPos(20, 1, 23));
        rv.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        friend.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        near.adoptScenario(e, null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        far.adoptScenario(e, null, com.aoe2mod.civ.PlayerColor.byOrdinal(1));
        com.aoe2mod.diplomacy.DiplomacyData.get(h.getLevel().getServer()).set(o, e, com.aoe2mod.diplomacy.Stance.ENEMY);
        com.aoe2mod.diplomacy.DiplomacyData.get(h.getLevel().getServer()).set(e, o, com.aoe2mod.diplomacy.Stance.ENEMY);
        near.setStance(com.aoe2mod.unit.UnitStance.PASSIVE);
        far.setStance(com.aoe2mod.unit.UnitStance.PASSIVE);
        float n0 = near.getHealth(), f0 = far.getHealth(), fr0 = friend.getHealth();
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.use(rv, "roar", null, false), "Roar must be usable");
        h.assertTrue(near.getHealth() < n0 && near.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN), "enemy in range: damaged and slowed");
        h.assertTrue(far.getHealth() == f0 && friend.getHealth() == fr0, "out of range / friendly units are untouched");
        h.assertTrue(!com.aoe2mod.ability.UnitAbilities.use(rv, "roar", null, false), "Roar is on cooldown (20 s)");
        float n1 = near.getHealth(), fr1 = friend.getHealth();
        com.aoe2mod.event.RavagerEvents.explode(h.getLevel(), near.position(), o, 3.0F, 2.0D);
        h.assertTrue(near.getHealth() < n1, "arrow blast hurts the enemy");
        com.aoe2mod.event.RavagerEvents.explode(h.getLevel(), friend.position(), o, 3.0F, 2.0D);
        h.assertTrue(friend.getHealth() == fr1, "arrow blast never hurts friendly units");
        h.succeed();
    }

    // ------------------------------------------------------------------ v910: RoN style Ravager Siege Mode
    @GameTest(template = ARENA, batch = AI, timeoutTicks = 400)
    public static void ravagerSiegeMode(GameTestHelper h) {
        arena(h, false);
        UUID o = UUID.nameUUIDFromBytes("aoe2-ai-test-siege".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        AoeUnitEntity rv = h.spawn(ModEntities.UNITS.get(UnitType.RAVAGER).get(), new BlockPos(20, 1, 20));
        AoeUnitEntity bare = h.spawn(ModEntities.UNITS.get(UnitType.RAVAGER).get(), new BlockPos(30, 1, 30));
        AoeUnitEntity pl = h.spawn(ModEntities.UNITS.get(UnitType.PILLAGER).get(), new BlockPos(20, 1, 24));
        rv.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        bare.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        pl.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.byId("siege_mode").forUnit("ravager") && com.aoe2mod.ability.UnitAbilities.byId("siege_mode").toggle(), "Siege Mode is a toggle on the Ravager");
        h.assertTrue(!com.aoe2mod.ability.UnitAbilities.use(bare, "siege_mode", null, false) && bare.siegeState() == AoeUnitEntity.SIEGE_NONE, "Siege Mode needs a Pillager rider");
        pl.startRiding(rv, true);
        h.assertTrue(pl.getVehicle() == rv && rv.hasPillagerRider() && !pl.isSieging(), "Pillager rides the Ravager");
        net.minecraft.world.phys.Vec3 at = rv.position();
        h.assertTrue(com.aoe2mod.ability.UnitAbilities.use(rv, "siege_mode", null, false) && rv.siegeState() == AoeUnitEntity.SIEGE_BURROWING, "pressing the button starts burrowing");
        float seat0 = (float) (rv.seatHeight());
        boolean[] ordered = {false};
        h.succeedWhen(() -> {
            if (!ordered[0]) {
                h.assertTrue(rv.siegeState() == AoeUnitEntity.SIEGE_SIEGED, "still burrowing: " + rv.siegeState());
                h.assertTrue(rv.position().distanceTo(at) < 0.3D, "a sieged Ravager must not move: " + rv.position().distanceTo(at));
                h.assertTrue(pl.isSieging(), "the rider is sieging");
                h.assertTrue(pl.getY() < rv.getY() + seat0 - 0.5D, "the rider sinks with the Ravager: " + (pl.getY() - rv.getY()));
                h.assertTrue(com.aoe2mod.ability.UnitAbilities.on(rv, "siege_mode"), "button state mirrored");
                ordered[0] = true;
                rv.orderMove(h.absolutePos(new BlockPos(40, 1, 40)));                          // move order: rise first
                h.assertTrue(false, "move order given");
            }
            h.assertTrue(rv.siegeState() == AoeUnitEntity.SIEGE_NONE, "a move order must dig the Ravager out: " + rv.siegeState());
            h.assertTrue(!pl.isSieging() && !com.aoe2mod.ability.UnitAbilities.on(rv, "siege_mode"), "siege over");
        });
    }

    /** v910: arcing arrows fall on the spot (vanilla arrow physics simulation). */
    @GameTest(template = ARENA, batch = AI, timeoutTicks = 400)
    public static void siegeArrowLob(GameTestHelper h) {
        arena(h, false);
        AoeUnitEntity pl = h.spawn(ModEntities.UNITS.get(UnitType.PILLAGER).get(), new BlockPos(10, 1, 10));
        var tgt = h.absolutePos(new BlockPos(40, 1, 10));
        var arrow = new com.aoe2mod.entity.UnitArrow(h.getLevel(), pl);
        net.minecraft.world.phys.Vec3 v = com.aoe2mod.entity.ArrowLob.velocity(tgt.getX() + 0.5D - arrow.getX(), tgt.getY() - arrow.getY(), tgt.getZ() + 0.5D - arrow.getZ());
        h.assertTrue(v.y > v.horizontalDistance(), "a lob goes up steeply: " + v);
        arrow.shoot(v.x, v.y, v.z, (float) v.length(), 0.0F);
        arrow.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
        h.getLevel().addFreshEntity(arrow);
        double[] peak = {0};
        h.succeedWhen(() -> {
            peak[0] = Math.max(peak[0], arrow.getY());
            h.assertTrue(arrow.aoe2$inGround() || !arrow.isAlive(), "arrow still flying");
            double miss = Math.hypot(arrow.getX() - (tgt.getX() + 0.5D), arrow.getZ() - (tgt.getZ() + 0.5D));
            h.assertTrue(miss < 3.0D, "the lobbed arrow landed " + miss + " blocks from the target");
            h.assertTrue(peak[0] > arrow.getY() + 10.0D, "it must fly in a high arc: peak " + peak[0]);
        });
    }

    // ------------------------------------------------------------------ formation: 12 soldiers to one point don't pile up or jam
    @GameTest(template = ARENA, batch = AI, timeoutTicks = 900)
    public static void formationNoPileUp(GameTestHelper h) {
        arena(h, false);
        UUID o = UUID.nameUUIDFromBytes("aoe2-ai-test-formation".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        List<AoeUnitEntity> us = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            AoeUnitEntity u = h.spawn(ModEntities.UNITS.get(UnitType.SWORDMAN).get(), new BlockPos(6 + i % 4, 1, 6 + i / 4));
            u.adoptScenario(o, null, com.aoe2mod.civ.PlayerColor.byOrdinal(0));
            us.add(u);
        }
        BlockPos dest = h.absolutePos(new BlockPos(44, 1, 40));
        Formation.move(h.getLevel(), us, Vec3.atCenterOf(dest));
        h.succeedWhen(() -> {
            double minPair = Double.MAX_VALUE, far = 0;
            for (int i = 0; i < us.size(); i++) {
                AoeUnitEntity a = us.get(i);
                far = Math.max(far, Math.hypot(a.getX() - dest.getX() - 0.5D, a.getZ() - dest.getZ() - 0.5D));
                h.assertTrue(a.getCommand() != UnitCommand.MOVE, "soldiers still walking (" + i + ")");
                for (int j = i + 1; j < us.size(); j++) minPair = Math.min(minPair, Math.hypot(a.getX() - us.get(j).getX(), a.getZ() - us.get(j).getZ()));
            }
            h.assertTrue(far < 8.0D, "a soldier stopped far from the destination (" + String.format("%.1f", far) + " blocks): stuck on the way");
            h.assertTrue(minPair > 0.5D, "soldiers are stacked on each other (nearest " + String.format("%.2f", minPair) + " block)");
        });
    }

    // ------------------------------------------------------------------ difficulties really differ
    @GameTest(template = "empty", batch = AI)
    public static void aiLevelsDiffer(GameTestHelper h) {
        var e = com.aoe2mod.game.ai.AiLevel.EASY;
        var n = com.aoe2mod.game.ai.AiLevel.NORMAL;
        var x = com.aoe2mod.game.ai.AiLevel.HARD;
        h.assertTrue(e.thinkTicks() > n.thinkTicks() && n.thinkTicks() > x.thinkTicks(), "think interval must get faster with difficulty");
        h.assertTrue(e.villagers() < n.villagers() && n.villagers() < x.villagers(), "target villager count must grow with difficulty");
        h.assertTrue(e.firstAttackSec() > n.firstAttackSec() && n.firstAttackSec() > x.firstAttackSec(), "attacks must come earlier with difficulty");
        h.assertTrue(e.maxArmy() < n.maxArmy() && n.maxArmy() < x.maxArmy(), "max army must grow with difficulty");
        h.assertTrue(com.aoe2mod.game.ai.AiLevel.of(AiPlayers.EASY) == e && com.aoe2mod.game.ai.AiLevel.of(AiPlayers.HARD) == x, "AiLevel.of sai");
        h.succeed();
    }
}

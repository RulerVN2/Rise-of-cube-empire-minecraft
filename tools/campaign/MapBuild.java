package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.Building;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingServerEvents;
import com.solegendary.reignofnether.building.Buildings;
import com.solegendary.reignofnether.faction.Factions;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.registrars.GameRuleRegistrar;
import com.solegendary.reignofnether.resources.Resources;
import com.solegendary.reignofnether.sandbox.*;
import com.solegendary.reignofnether.scenario.ScenarioRole;
import com.solegendary.reignofnether.scenario.ScenarioServerEvents;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

/**
 * Builder of the campaign map "The Burning Fields". Not part of the mod: to rebuild the map, copy this file into
 * src/main/java/com/solegendary/reignofnether/roce/ of a scratch copy, start a server on a flat world with 25 layers
 * (bedrock, 20 stone, 3 dirt, grass), run "/forceload add -120 -114 119 113" and then "/rocemap".
 * "/rocego x z", "/rocearmy" and "/rocestate" only serve to play the mission through in testing.
 */
@Mod.EventBusSubscriber(modid = ReignOfNether.MOD_ID)
public class MapBuild {
    static final int G = -40;                       // the grass of the flat world
    static final int X0 = -112, X1 = 111, Z0 = -80, Z1 = 79;
    static ServerLevel lv;
    static final Random R = new Random(20270101L);
    static final String HERO = "Player 1", FOE = "Illager Raiders", ALLY = "Villagers";

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("rocemap").requires(s -> s.hasPermission(2)).executes(c -> {
            lv = c.getSource().getServer().overworld();
            try { build(); } catch (Throwable t) { ReignOfNether.LOGGER.error("[map] failed", t); return 0; }
            ReignOfNether.LOGGER.info("[map] done");
            return 1;
        }));
    }

    // test driver only: order the player's army about and report the state
    @SubscribeEvent
    public static void drive(RegisterCommandsEvent e) {
        var arg = com.mojang.brigadier.arguments.IntegerArgumentType.integer();
        e.getDispatcher().register(Commands.literal("rocego").requires(s -> s.hasPermission(2))
                .then(Commands.argument("x", arg).then(Commands.argument("z", arg).executes(c -> {
                    var ids = new ArrayList<Integer>();
                    for (var u : UnitServerEvents.getAllUnits())
                        if (u.isAlive() && u instanceof Unit un && un.getOwnerName().equals("Dev") && !(u instanceof com.solegendary.reignofnether.unit.interfaces.WorkerUnit)) ids.add(u.getId());
                    UnitServerEvents.addActionItem("Dev", com.solegendary.reignofnether.unit.UnitAction.ATTACK_MOVE, -1, ids.stream().mapToInt(Integer::intValue).toArray(),
                            new BlockPos(c.getArgument("x", Integer.class), G + 1, c.getArgument("z", Integer.class)), BlockPos.ZERO);
                    return 1;
                }))));
        e.getDispatcher().register(Commands.literal("rocearmy").requires(s -> s.hasPermission(2)).executes(c -> {
            lv = c.getSource().getServer().overworld();
            units("swordman_unit", 24, 44, -16, G, "Dev", 0);
            units("ashigaru_unit", 12, 36, -12, G, "Dev", 0);
            return 1;
        }));
        e.getDispatcher().register(Commands.literal("rocestate").requires(s -> s.hasPermission(2)).executes(c -> {
            var count = new TreeMap<String, Integer>();
            for (var u : UnitServerEvents.getAllUnits()) if (u.isAlive() && u instanceof Unit un) count.merge(un.getOwnerName() + "/" + u.getType().getDescriptionId().replaceAll(".*\\.", "").replace("_unit", ""), 1, Integer::sum);
            var fired = new ArrayList<Integer>();
            for (int i = 0; i < 12; i++) if (TriggerServerEvents.hasFired(i)) fired.add(i);
            var bs = new ArrayList<String>();
            for (var b : BuildingServerEvents.getBuildings()) bs.add(b.getBuilding().name + "@" + b.originPos.getX() + "," + b.originPos.getZ() + ":" + b.ownerName + ":" + b.getHealth());
            ReignOfNether.LOGGER.info("[state] fired {} running {} last {} units {} buildings {}", fired, TriggerServerEvents.running(), TriggerServerEvents.lastEnd(), count, bs);
            return 1;
        }));
    }

    // ---- small helpers ----
    static void set(int x, int y, int z, BlockState s) { lv.setBlock(new BlockPos(x, y, z), s, 2); }
    static void set(int x, int y, int z, Block b) { set(x, y, z, b.defaultBlockState()); }
    static Block get(int x, int y, int z) { return lv.getBlockState(new BlockPos(x, y, z)).getBlock(); }
    static void box(int x1, int y1, int z1, int x2, int y2, int z2, Block b) {
        for (int x = x1; x <= x2; x++) for (int y = y1; y <= y2; y++) for (int z = z1; z <= z2; z++) set(x, y, z, b);
    }
    static double noise(double x, double z) {       // smooth value noise, 0 to 1
        int ix = (int) Math.floor(x), iz = (int) Math.floor(z);
        double fx = x - ix, fz = z - iz;
        fx = fx * fx * (3 - 2 * fx); fz = fz * fz * (3 - 2 * fz);
        double a = hash(ix, iz), b = hash(ix + 1, iz), cc = hash(ix, iz + 1), d = hash(ix + 1, iz + 1);
        return (a + (b - a) * fx) * (1 - fz) + (cc + (d - cc) * fx) * fz;
    }
    static double hash(int x, int z) {
        long h = x * 374761393L + z * 668265263L + 1234567L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        return ((h ^ (h >>> 16)) & 0xffff) / 65535.0;
    }

    static final List<int[]> ROUTES = new ArrayList<>();    // x,z pairs of path points
    static final List<int[]> KEEP = new ArrayList<>();      // x,z,radius: no trees or rocks

    static double river(int z) { return 2 + 7 * Math.sin(z / 27.0) + 3 * Math.sin(z / 11.0); }

    static boolean near(int x, int z, int extra) {
        for (int[] k : KEEP) if ((x - k[0]) * (x - k[0]) + (z - k[1]) * (z - k[1]) < (k[2] + extra) * (k[2] + extra)) return true;
        for (int i = 0; i + 1 < ROUTES.size(); i++) {
            int[] a = ROUTES.get(i), b = ROUTES.get(i + 1);
            if (a == null || b == null) continue;
            double dx = b[0] - a[0], dz = b[1] - a[1], t = Math.max(0, Math.min(1, ((x - a[0]) * dx + (z - a[1]) * dz) / (dx * dx + dz * dz)));
            if (Math.hypot(x - a[0] - t * dx, z - a[1] - t * dz) < 6 + extra) return true;
        }
        return false;
    }

    static void route(int... p) {
        for (int i = 0; i < p.length; i += 2) ROUTES.add(new int[]{p[i], p[i + 1]});
        ROUTES.add(null);
    }

    static void paths() {
        for (int i = 0; i + 1 < ROUTES.size(); i++) {
            int[] a = ROUTES.get(i), b = ROUTES.get(i + 1);
            if (a == null || b == null) continue;
            int n = (int) Math.hypot(b[0] - a[0], b[1] - a[1]) * 2 + 1;
            for (int s = 0; s <= n; s++) {
                double t = s / (double) n;
                int x = (int) Math.round(a[0] + (b[0] - a[0]) * t + (noise(s / 9.0, i) - 0.5) * 4);
                int z = (int) Math.round(a[1] + (b[1] - a[1]) * t + (noise(i, s / 9.0) - 0.5) * 4);
                for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                    if (dx * dx + dz * dz > 5 || get(x + dx, G, z + dz) != Blocks.GRASS_BLOCK) continue;
                    double r = R.nextDouble();
                    if (dx * dx + dz * dz > 2 && r < 0.6) continue;
                    set(x + dx, G, z + dz, r < 0.5 ? Blocks.DIRT_PATH : r < 0.8 ? Blocks.COARSE_DIRT : Blocks.GRAVEL);
                }
            }
        }
    }

    static void tree(int x, int z, boolean dark) {
        if (get(x, G, z) != Blocks.GRASS_BLOCK) return;
        int y = G; while (get(x, y + 1, z) == Blocks.GRASS_BLOCK || get(x, y + 1, z) == Blocks.DIRT || get(x, y + 1, z) == Blocks.STONE) y++;
        Block log = dark ? Blocks.SPRUCE_LOG : R.nextInt(4) == 0 ? Blocks.BIRCH_LOG : Blocks.OAK_LOG;
        BlockState leaf = (dark ? Blocks.SPRUCE_LEAVES : log == Blocks.BIRCH_LOG ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES)
                .defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
        int h = (dark ? 6 : 4) + R.nextInt(3);
        for (int dy = (dark ? 2 : h - 2); dy <= h + 1; dy++) {
            int r = dark ? Math.max(0, (h + 1 - dy + 1) / 2 - (dy % 2 == 0 ? 1 : 0)) : dy >= h ? 1 : 2;
            if (dark && dy >= h) r = 1;
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++)
                if (Math.abs(dx) + Math.abs(dz) <= r + (dark ? 0 : 1) && get(x + dx, y + dy, z + dz) == Blocks.AIR) set(x + dx, y + dy, z + dz, leaf);
        }
        set(x, y + h + 1, z, leaf);
        for (int dy = 1; dy <= h; dy++) set(x, y + dy, z, log);
        set(x, y, z, Blocks.DIRT);
    }

    static void forest(int cx, int cz, int rx, int rz, boolean dark, int spacing) {
        for (int x = cx - rx; x <= cx + rx; x += spacing) for (int z = cz - rz; z <= cz + rz; z += spacing) {
            int px = x + R.nextInt(3) - 1, pz = z + R.nextInt(3) - 1;
            double d = Math.pow((px - cx) / (double) rx, 2) + Math.pow((pz - cz) / (double) rz, 2);
            if (d < 1 && !near(px, pz, 1)) tree(px, pz, dark);
        }
    }

    /** a low rocky rise in steps, so that it reads as terrain and blocks the way */
    static void hill(int cx, int cz, int rx, int rz, int height) {
        for (int x = cx - rx - 3; x <= cx + rx + 3; x++) for (int z = cz - rz - 3; z <= cz + rz + 3; z++) {
            if (near(x, z, 0) || x < X0 || x > X1 || z < Z0 || z > Z1) continue;
            double d = Math.sqrt(Math.pow((x - cx) / (double) rx, 2) + Math.pow((z - cz) / (double) rz, 2)) + (noise(x / 5.0, z / 5.0) - 0.5) * 0.6;
            if (d >= 1) continue;
            int h = (int) Math.ceil((1 - d) * height * 1.6); h = Math.min(h, height);
            for (int y = 1; y <= h; y++) set(x, G + y, z, y == h && h < height - 1 ? Blocks.GRASS_BLOCK : R.nextInt(5) == 0 ? Blocks.ANDESITE : Blocks.STONE);
            if (h >= height - 1 && R.nextInt(3) != 0) set(x, G + h, z, Blocks.GRASS_BLOCK);
        }
    }

    static void house(int x, int z, boolean burned) {     // a plain cottage, 7 by 6; burned ones are open ruins
        box(x, G, z, x + 6, G, z + 5, burned ? Blocks.COARSE_DIRT : Blocks.COBBLESTONE);
        for (int y = 1; y <= 3; y++)
            for (int dx = 0; dx <= 6; dx++) for (int dz = 0; dz <= 5; dz++) {
                boolean wall = dx == 0 || dx == 6 || dz == 0 || dz == 5, corner = (dx == 0 || dx == 6) && (dz == 0 || dz == 5);
                if (!wall || (dx == 3 && dz == 5 && y <= 2)) continue;
                if (burned && !corner && R.nextInt(4) < y) continue;
                Block b = corner ? (burned ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.OAK_LOG) : y == 1 ? Blocks.COBBLESTONE
                        : burned ? (R.nextBoolean() ? Blocks.BLACKSTONE : Blocks.DARK_OAK_PLANKS) : y == 2 && (dx == 2 || dx == 4 || dz == 2) ? Blocks.GLASS_PANE : Blocks.OAK_PLANKS;
                set(x + dx, G + y, z + dz, b);
            }
        if (burned) {
            set(x + 2, G + 1, z + 2, Blocks.CAMPFIRE); set(x + 4, G + 1, z + 3, Blocks.COBWEB);
            return;
        }
        for (int i = 0; i <= 3; i++) {                    // a pitched roof
            for (int dx = -1; dx <= 7; dx++) {
                set(x + dx, G + 4 + i, z - 1 + i, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, net.minecraft.core.Direction.SOUTH));
                set(x + dx, G + 4 + i, z + 6 - i, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, net.minecraft.core.Direction.NORTH));
            }
            if (i < 3) for (int dz = i; dz <= 5 - i; dz++) { set(x, G + 4 + i, z + dz, Blocks.OAK_PLANKS); set(x + 6, G + 4 + i, z + dz, Blocks.OAK_PLANKS); }
        }
    }

    static void lamp(int x, int z) {
        set(x, G + 1, z, Blocks.OAK_FENCE); set(x, G + 2, z, Blocks.OAK_FENCE); set(x, G + 3, z, Blocks.LANTERN);
    }

    static void well(int x, int z) {
        box(x - 1, G + 1, z - 1, x + 1, G + 1, z + 1, Blocks.COBBLESTONE); set(x, G + 1, z, Blocks.WATER); set(x, G, z, Blocks.WATER);
        for (int dx : new int[]{-1, 1}) for (int dz : new int[]{-1, 1}) { set(x + dx, G + 2, z + dz, Blocks.OAK_FENCE); set(x + dx, G + 3, z + dz, Blocks.OAK_FENCE); }
        box(x - 1, G + 4, z - 1, x + 1, G + 4, z + 1, Blocks.SPRUCE_SLAB);
    }

    static void field(int x1, int z1, int x2, int z2) {
        for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) {
            if ((x - x1) % 5 == 2) { set(x, G, z, Blocks.WATER); continue; }
            set(x, G, z, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
            set(x, G + 1, z, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7));
        }
    }

    static void ore(int x, int z, Block b, int n) {
        for (int i = 0; i < n; i++) {
            int px = x + R.nextInt(5) - 2, pz = z + R.nextInt(5) - 2;
            set(px, G + 1, pz, b);
            if (R.nextInt(3) == 0) set(px, G + 2, pz, b);
        }
    }

    // ---- buildings and units ----
    static BuildingPlacement place(Building b, int x, int z, int y, String owner, int role) {
        BuildingPlacement bp = b.createBuildingPlacement(lv, new BlockPos(x, y, z), Rotation.NONE, owner);
        bp.isBuilt = true;
        bp.scenarioRoleIndex = role;
        BuildingServerEvents.getBuildings().add(bp);
        for (var block : bp.getBlocks()) lv.setBlockAndUpdate(block.getBlockPos(), block.getBlockState());
        bp.initPlacedBlocks();
        ReignOfNether.LOGGER.info("[map] {} at {} {} {} size {} to {}", b.name, x, y, z, bp.minCorner, bp.maxCorner);
        return bp;
    }

    static void units(String id, int n, int x, int z, int y, String owner, int role) {
        @SuppressWarnings("unchecked") var type = (EntityType<? extends Mob>) net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES
                .getValue(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, id));
        for (int i = 0; i < n; i++) {
            BlockPos p = new BlockPos(x + (i % 4) * 2, y, z + (i / 4) * 2);
            var e = UnitServerEvents.spawnMob(type, lv, p, owner);
            if (e instanceof Unit u) {
                if (role != 0) u.setAnchor(p);
                u.setScenarioRoleIndex(role);
            }
            if (e instanceof Mob m) m.setPersistenceRequired();
        }
    }

    // ---- triggers ----
    static TriggerCondition cond(TriggerCondition.Type t, int x, int z, int value, int count, int player) {
        return new TriggerCondition(t, x == 0 && z == 0 ? BlockPos.ZERO : new BlockPos(x, G, z), value, count, player, "");
    }
    static TriggerCondition gone(BuildingPlacement b) { return new TriggerCondition(TriggerCondition.Type.DESTROYED, b.originPos, 1, 1, 0, ""); }
    static TriggerCondition after(int seconds) { return cond(TriggerCondition.Type.TIMER, 0, 0, seconds, 1, 0); }
    static TriggerEffect eff(TriggerEffect.Type t, BlockPos pos, BlockPos to, int radius, int amount, int player, int other, String detail, String text, String mode) {
        if (text.length() > 120) throw new IllegalStateException("text too long: " + text);
        return new TriggerEffect(t, pos, to, radius, amount, player, other, detail, text, mode, "");
    }
    static BlockPos at(int x, int z) { return new BlockPos(x, G + 1, z); }
    static TriggerEffect say(String s) { return eff(TriggerEffect.Type.MESSAGE, BlockPos.ZERO, BlockPos.ZERO, 8, 1, 0, -1, "", s, "attack"); }
    static TriggerEffect look(int x, int z) { return eff(TriggerEffect.Type.CAMERA, at(x, z), BlockPos.ZERO, 8, 1, 0, -1, "", "", "attack"); }
    static TriggerEffect spawn(String unit, int n, int x, int z, int player, int tx, int tz, String mode) {
        return eff(TriggerEffect.Type.SPAWN, new BlockPos(x, G, z), tx == 0 && tz == 0 ? BlockPos.ZERO : at(tx, tz), 10, n, player, -1, unit, "", mode);
    }
    static TriggerEffect give(int x, int z, int radius) { return eff(TriggerEffect.Type.GIVE, at(x, z), BlockPos.ZERO, radius, 1, 2, 0, "", "", "attack"); }
    static TriggerEffect res(String which, int n) { return eff(TriggerEffect.Type.RESOURCES, BlockPos.ZERO, BlockPos.ZERO, 8, n, 0, -1, which, "", "attack"); }
    static Trigger.Goal goal(String text, String brief) { return new Trigger.Goal(true, text, brief, false, true); }

    static Trigger t(String name, int after, int repeat, List<TriggerCondition> when, List<TriggerEffect> then, Trigger.Goal goal) {
        return new Trigger(name, true, after, repeat, false, when, then, goal);
    }

    static void build() throws Exception {
        var server = lv.getServer();
        var rules = lv.getGameRules();
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
        rules.getRule(GameRules.RULE_DOFIRETICK).set(false, server);
        rules.getRule(GameRuleRegistrar.SCENARIO_MODE).set(true, server);
        lv.setDayTime(5000);

        KEEP.add(new int[]{-88, 44, 10});                  // landing of the relief column
        KEEP.add(new int[]{-58, 4, 32});                  // Oakfield
        KEEP.add(new int[]{36, 44, 20});                   // Riverside
        KEEP.add(new int[]{30, -52, 14});                  // raiders' pen in the north
        KEEP.add(new int[]{76, -12, 30});                  // the war camp
        route(-98, 50, -88, 44, -74, 28, -55, 14);
        route(-55, 14, -30, 30, -10, 38, 2, 38, 18, 40, 36, 44);
        route(-55, 14, -36, -14, -18, -34, -2, -36, 14, -38, 30, -50);
        route(14, -38, 34, -20, 46, -12, 58, -12, 72, -12);
        route(36, 44, 44, 18, 46, -12);

        // the rim: hills that close the map, higher the farther out
        for (int x = X0 - 8; x <= X1 + 8; x++) for (int z = -114; z <= 113; z++) {
            int edge = Math.max(0, Math.min(Math.min(x - X0, X1 - x), Math.min(z - Z0, Z1 - z)));
            double in = 11 + noise(x / 9.0, z / 9.0) * 8 - edge;
            if (in <= 0) continue;
            int h = (int) Math.min(14, in * 0.9 + noise(x / 4.0, z / 4.0) * 3);
            for (int y = 1; y <= h; y++) set(x, G + y, z, y == h ? (h > 9 && R.nextInt(3) == 0 ? Blocks.STONE : Blocks.GRASS_BLOCK) : y > h - 3 ? Blocks.DIRT : Blocks.STONE);
        }
        // the river, with a shelf of sand and gravel
        for (int z = -114; z <= 113; z++) {
            int mid = (int) Math.round(river(z));
            for (int x = mid - 9; x <= mid + 9; x++) {
                int d = Math.abs(x - mid);
                if (d <= 5) {
                    for (int y = G; y <= G + 16; y++) set(x, y, z, Blocks.AIR);
                    set(x, G - 1, z, Blocks.WATER);
                    set(x, G - 2, z, d <= 3 ? Blocks.WATER : Blocks.SAND);
                    set(x, G - 3, z, R.nextBoolean() ? Blocks.GRAVEL : Blocks.SAND);
                } else if (d <= 7 && get(x, G, z) == Blocks.GRASS_BLOCK && R.nextInt(3) > 0)
                    set(x, G, z, R.nextBoolean() ? Blocks.SAND : R.nextBoolean() ? Blocks.COARSE_DIRT : Blocks.GRAVEL);
            }
        }
        // two stone crossings, 7 wide, flush with the banks
        for (int bz : new int[]{-36, 38}) {
            int mid = (int) Math.round(river(bz));
            for (int x = mid - 7; x <= mid + 7; x++) for (int z = bz - 3; z <= bz + 3; z++) {
                set(x, G, z, R.nextInt(5) == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
                if (Math.abs(z - bz) == 3 && Math.abs(x - mid) <= 6) {
                    set(x, G + 1, z, Blocks.STONE_BRICK_WALL);
                    if ((x - mid) % 6 == 0) { set(x, G + 2, z, Blocks.STONE_BRICK_WALL); set(x, G + 3, z, Blocks.LANTERN); }
                }
            }
        }
        paths();

        // ridges that split the land into two ways
        hill(-22, 4, 14, 13, 5);
        hill(27, 8, 11, 17, 6);
        hill(-64, -40, 16, 12, 6);
        hill(62, 40, 15, 11, 5);
        hill(-30, 58, 13, 7, 4);

        // Oakfield: a looted village with the town centre still standing
        house(-80, 4, true); house(-40, -2, true); house(-74, 26, false);
        well(-55, 14); field(-44, 22, -32, 32); lamp(-60, 14); lamp(-50, 14); lamp(-55, 24);
        set(-62, G + 1, 20, Blocks.HAY_BLOCK); set(-61, G + 1, 20, Blocks.HAY_BLOCK); set(-62, G + 2, 20, Blocks.HAY_BLOCK);
        var town = place(Buildings.TOWN_CENTRE, -62, -24, G, ALLY, 2);
        place(Buildings.VILLAGER_HOUSE, -44, -16, G, ALLY, 2);
        place(Buildings.VILLAGER_HOUSE, -78, -14, G, ALLY, 2);
        ore(-74, -24, Blocks.GOLD_ORE, 16); ore(-34, -20, Blocks.IRON_ORE, 14);

        // Riverside
        house(22, 50, false); house(46, 50, false); house(44, 30, true);
        well(34, 44); field(16, 58, 30, 68); lamp(30, 40); lamp(42, 44);
        var mill = place(Buildings.VILLAGER_HOUSE, 30, 30, G, ALLY, 2);
        var ferry = place(Buildings.VILLAGER_HOUSE, 46, 40, G, ALLY, 2);
        ore(52, 58, Blocks.GOLD_ORE, 14);

        // the raiders' pen in the north, where the iron golem is held
        for (int a = 0; a < 360; a += 6) {
            if (a > 150 && a < 215) continue;
            int x = 30 + (int) Math.round(9 * Math.cos(Math.toRadians(a))), z = -52 + (int) Math.round(9 * Math.sin(Math.toRadians(a)));
            set(x, G + 1, z, Blocks.SPRUCE_LOG); set(x, G + 2, z, Blocks.SPRUCE_FENCE);
        }
        set(30, G + 1, -57, Blocks.CAMPFIRE); set(35, G + 1, -50, Blocks.BARREL); set(24, G + 1, -48, Blocks.HAY_BLOCK);

        // the war camp: a raised fort of three steps with one wide ramp from the west
        int y0 = G;
        for (int step = 1; step <= 3; step++)
            box(55 + step, G + step, -36 + step, 99 - step, G + step, 12 - step, Blocks.DIRT);
        for (int x = 55; x <= 99; x++) for (int z = -36; z <= 12; z++)
            for (int y = 3; y >= 1; y--) if (get(x, G + y, z) == Blocks.DIRT) { set(x, G + y, z, y == 3 && R.nextInt(3) == 0 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK); break; }
        for (int step = 1; step <= 3; step++)              // the ramp, 9 wide
            box(53 + step, G + step, -16, 59, G + step, -8, step == 3 ? Blocks.COARSE_DIRT : Blocks.DIRT);
        for (int x = 55; x <= 59; x++) for (int z = -16; z <= -8; z++) {
            int top = x <= 54 ? 0 : Math.min(3, x - 54);
            for (int y = 1; y <= 3; y++) set(x, G + y, z, y <= top ? (y == top ? Blocks.COARSE_DIRT : Blocks.DIRT) : Blocks.AIR);
        }
        for (int x = 58; x <= 96; x++) for (int z = -33; z <= 9; z++) {    // the palisade
            if (x != 58 && x != 96 && z != -33 && z != 9) continue;
            if (x == 58 && z >= -16 && z <= -8) continue;
            int h = (x + z) % 2 == 0 ? 3 : 2;
            for (int y = 1; y <= h; y++) set(x, G + 3 + y, z, Blocks.SPRUCE_LOG);
        }
        for (int z : new int[]{-17, -7}) { box(57, G + 4, z, 58, G + 8, z, Blocks.DARK_OAK_LOG); set(57, G + 9, z, Blocks.CAMPFIRE); }
        var greatTent = place(Buildings.GREAT_TENT, 82, -28, G + 3, FOE, 1);
        var warCamp = place(Buildings.WAR_CAMP, 64, -30, G + 3, FOE, 1);
        place(Buildings.OUTPOST, 64, -2, G + 3, FOE, 1);
        set(74, G + 4, -12, Blocks.CAMPFIRE); set(78, G + 4, -4, Blocks.BARREL); set(79, G + 4, -4, Blocks.CHEST);

        // woods last, away from the paths and the villages
        for (int x = X0 - 6; x <= X1 + 6; x += 5) for (int z = -112; z <= 111; z += 5)        // and over the hills beyond
            if ((x < X0 + 2 || x > X1 - 2 || z < Z0 + 2 || z > Z1 - 2) && Math.abs(x - river(z)) > 12 && R.nextInt(3) > 0)
                tree(x + R.nextInt(3), z + R.nextInt(3), noise(x / 30.0, z / 30.0) > 0.5);
        forest(-88, -20, 14, 34, false, 4);
        forest(-70, 58, 22, 12, false, 4);
        forest(-24, -58, 22, 13, true, 4);
        forest(-24, 14, 10, 9, false, 4);
        forest(-14, 60, 12, 12, false, 4);
        forest(54, -52, 18, 16, true, 4);
        forest(74, 58, 26, 14, true, 4);
        forest(20, -14, 8, 14, false, 4);
        forest(92, 30, 12, 18, true, 4);
        for (int x = X0; x <= X1; x += 5) for (int z = Z0; z <= Z1; z += 5)   // trees on the rim
            if (Math.min(Math.min(x - X0, X1 - x), Math.min(z - Z0, Z1 - z)) < 14 && R.nextInt(3) > 0) tree(x + R.nextInt(3), z + R.nextInt(3), noise(x / 30.0, z / 30.0) > 0.5);
        for (int i = 0; i < 2600; i++) {                  // tufts and flowers; neither gets in the way
            int x = X0 + R.nextInt(X1 - X0), z = Z0 + R.nextInt(Z1 - Z0);
            if (get(x, G, z) != Blocks.GRASS_BLOCK || get(x, G + 1, z) != Blocks.AIR) continue;
            set(x, G + 1, z, R.nextInt(9) > 1 ? Blocks.GRASS : R.nextBoolean() ? Blocks.DANDELION : Blocks.POPPY);
        }

        // who plays
        String[] names = {HERO, FOE, ALLY};
        for (int i = 0; i < 3; i++) {
            ScenarioRole role = ScenarioServerEvents.scenarioRoles.get(i);
            role.name = names[i];
            role.faction = i == 1 ? Factions.ILLAGERS : Factions.VILLAGERS;
            role.teamNumber = i == 1 ? 2 : 1;
            role.isNpc = i != 0;
            role.startingResources = new Resources("", 0, 0, 0);
            role.packNbt();
        }
        ScenarioServerEvents.saveScenarioRoles(lv);

        // the relief column
        units("swordman_unit", 6, -92, 44, G, HERO, 0);
        units("ashigaru_unit", 5, -92, 50, G, HERO, 0);
        units("field_medic_unit", 1, -84, 50, G, HERO, 0);
        // raiders looting Oakfield
        units("pillager_unit", 3, -58, 18, G, FOE, 1);
        units("vindicator_unit", 2, -50, 24, G, FOE, 1);
        units("vindicator_unit", 2, -68, 20, G, FOE, 1);
        // the pen
        units("pillager_unit", 4, 26, -54, G, FOE, 1);
        units("raider_unit", 3, 24, -48, G, FOE, 1);
        // the crossing by the war camp and the camp itself
        units("pillager_unit", 3, 44, -16, G, FOE, 1);
        units("pillager_unit", 4, 66, -18, G + 3, FOE, 1);
        units("vindicator_unit", 5, 70, -8, G + 3, FOE, 1);
        units("mounted_crossbowman_unit", 2, 78, -14, G + 3, FOE, 1);

        // the story
        TriggerServerEvents.stop();
        TriggerServerEvents.clear(lv);
        List<Trigger> all = new ArrayList<>();
        all.add(t("chapter", -1, 0, List.of(), List.of(), new Trigger.Goal(true, "Chapter 1: The Burning Fields", "", true, true)));   // 0
        all.add(t("intro", -1, 0, List.of(after(3)), List.of(look(-55, 12),
                say("Captain, Illager raiders are sacking Oakfield. Drive them out before nothing is left!")), Trigger.Goal.NONE));        // 1
        all.add(t("free oakfield", -1, 0, List.of(cond(TriggerCondition.Type.AREA_CLEARED, -58, 20, 24, 1, 0)), List.of(               // 2
                give(-60, -14, 34), res("food", 400), res("wood", 500), res("ore", 250),
                spawn("villager_unit", 5, -57, -6, 0, -55, -4, "move"),
                say("Oakfield is free! The town is yours: gather, build a barracks and raise an army."),
                say("The raiders came from a war camp across the river. Burn its Great Tent.")),
                goal("Drive the raiders out of Oakfield", "Free Oakfield")));
        all.add(t("town lost", 2, 0, List.of(gone(town)), List.of(eff(TriggerEffect.Type.DEFEAT, BlockPos.ZERO, BlockPos.ZERO, 8, 1, 0, -1, "",
                "Oakfield has burned.", "attack")), Trigger.Goal.NONE));                                                              // 3
        all.add(t("riverside raid", 2, 0, List.of(after(150)), List.of(
                say("Smoke over Riverside! Another band is raiding it. Cross the southern bridge."),
                spawn("vindicator_unit", 4, 48, 26, 1, 36, 42, "move"), spawn("pillager_unit", 3, 52, 30, 1, 40, 42, "move")),
                Trigger.Goal.NONE));                                                                                                  // 4
        all.add(t("save riverside", 4, 0, List.of(cond(TriggerCondition.Type.AREA_CLEARED, 36, 40, 22, 1, 0)), List.of(               // 5
                give(36, 40, 26), res("food", 250), res("wood", 300), res("ore", 200),
                spawn("swordman_unit", 4, 34, 46, 0, 36, 44, "move"),
                say("Riverside is saved. Its people join you, with their houses and their stores.")),
                goal("Side: save the village of Riverside", "Save Riverside")));
        all.add(t("free golem", 2, 0, List.of(cond(TriggerCondition.Type.AREA_CLEARED, 30, -52, 14, 1, 0)), List.of(                  // 6
                spawn("iron_golem_unit", 1, 30, -52, 0, 30, -52, "move"),
                say("The raiders had chained an Iron Golem. It fights for you now.")),
                goal("Side: free the Iron Golem held in the north", "Free the Iron Golem")));
        all.add(t("raid waves", 2, 150, List.of(after(270)), List.of(                                                                // 7
                say("Raiders from the war camp have slipped over the north bridge. They make for Oakfield!"),
                spawn("vindicator_unit", 3, -22, -26, 1, -52, -6, "attack")), Trigger.Goal.NONE));
        all.add(t("camp broken", -1, 0, List.of(gone(warCamp)), List.of(
                eff(TriggerEffect.Type.DISABLE, BlockPos.ZERO, BlockPos.ZERO, 8, 7, 0, -1, "", "", "attack"),
                say("Their war camp is rubble. No more raids will come.")), Trigger.Goal.NONE));                                      // 8
        all.add(t("captain", -1, 0, List.of(cond(TriggerCondition.Type.UNITS_IN_AREA, 54, -12, 14, 3, 0)), List.of(
                say("The raid captain rides out with a Ravager. Hold the ramp!"),
                spawn("ravager_unit", 1, 82, -12, 1, 56, -12, "move"), spawn("pillager_unit", 4, 84, -8, 1, 60, -12, "move")),
                Trigger.Goal.NONE));                                                                                                  // 9
        all.add(t("victory", -1, 0, List.of(gone(greatTent)), List.of(eff(TriggerEffect.Type.VICTORY, BlockPos.ZERO, BlockPos.ZERO, 8, 1, 0, -1,
                "", "The war camp burns. The villages can sleep again.", "attack")),
                goal("Destroy the Great Tent in the Illager war camp", "Destroy the Great Tent")));                                   // 10
        all.add(t("riverside burned", 4, 0, List.of(gone(mill), gone(ferry)), List.of(                                                  // 11
                eff(TriggerEffect.Type.DISABLE, BlockPos.ZERO, BlockPos.ZERO, 8, 5, 0, -1, "", "", "attack"),
                say("Riverside has burned. There is no one left there to save.")), Trigger.Goal.NONE));
        for (Trigger each : all) TriggerServerEvents.add(lv, each);
        ReignOfNether.LOGGER.info("[map] triggers {} ready {}", TriggerServerEvents.triggers(lv).size(), TriggerServerEvents.ready(TriggerServerEvents.triggers(lv)));
        var items = new ArrayList<String>();
        for (var i : ((com.solegendary.reignofnether.building.production.ProductionBuilding) Buildings.WAR_CAMP).productions.get()) items.add(i.getItemName());
        ReignOfNether.LOGGER.info("[map] war camp items {}", items);

        lv.setDefaultSpawnPos(new BlockPos(-88, G + 1, 46), 0);
        var border = lv.getWorldBorder();
        border.setCenter(0, 0);
        border.setSize(226);
    }
}

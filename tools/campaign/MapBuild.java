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
 * "/rocetop" writes a top view of the map to map_top.ppm in the server's folder.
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

    static int logsBefore;
    static int logs() {
        int n = 0;
        for (int x = -106; x <= -70; x++) for (int z = -56; z <= 16; z++) for (int y = G + 1; y <= G + 14; y++)
            if (lv.getBlockState(new BlockPos(x, y, z)).is(net.minecraft.tags.BlockTags.LOGS)) n++;
        return n;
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
        e.getDispatcher().register(Commands.literal("rocetop").requires(s -> s.hasPermission(2)).executes(c -> {
            lv = c.getSource().getServer().overworld();
            try (var out = new java.io.FileOutputStream("map_top.ppm")) {
                out.write("P6\n240 228\n255\n".getBytes());
                for (int z = -114; z < 114; z++) for (int x = -120; x < 120; x++) {
                    int y = G + 24;
                    while (y > G - 6 && (lv.getBlockState(new BlockPos(x, y, z)).getMapColor(lv, new BlockPos(x, y, z)).col == 0)) y--;
                    var pos = new BlockPos(x, y, z);
                    var st = lv.getBlockState(pos);
                    var biome = lv.getBiome(pos).value();
                    int col = st.is(Blocks.GRASS_BLOCK) || st.is(Blocks.GRASS) || st.is(Blocks.TALL_GRASS) || st.is(Blocks.FERN) || st.is(Blocks.LARGE_FERN)
                            ? grassTint(lv.getBiome(pos)) : st.getMapColor(lv, pos).col;
                    double shade = Math.max(0.6, Math.min(1.3, 0.92 + (y - G) * 0.025));
                    for (int shift : new int[]{16, 8, 0}) out.write((int) Math.min(255, ((col >> shift) & 255) * shade));
                }
            } catch (java.io.IOException x) { return 0; }
            return 1;
        }));
        e.getDispatcher().register(Commands.literal("rocewalk").requires(s -> s.hasPermission(2))
                .then(Commands.argument("x1", arg).then(Commands.argument("z1", arg).then(Commands.argument("x2", arg).then(Commands.argument("z2", arg).executes(c -> {
                    lv = c.getSource().getServer().overworld();
                    for (var u : new ArrayList<>(UnitServerEvents.getAllUnits())) u.discard();
                    units("swordman_unit", 12, c.getArgument("x1", Integer.class), c.getArgument("z1", Integer.class), G + 1, "Dev", 0);
                    var ids = new ArrayList<Integer>();
                    for (var u : UnitServerEvents.getAllUnits()) if (u.isAlive() && u instanceof Unit un && un.getOwnerName().equals("Dev")) ids.add(u.getId());
                    UnitServerEvents.addActionItem("Dev", com.solegendary.reignofnether.unit.UnitAction.MOVE, -1, ids.stream().mapToInt(Integer::intValue).toArray(),
                            new BlockPos(c.getArgument("x2", Integer.class), G + 1, c.getArgument("z2", Integer.class)), BlockPos.ZERO);
                    return 1;
                }))))));
        e.getDispatcher().register(Commands.literal("rocewalked").requires(s -> s.hasPermission(2))
                .then(Commands.argument("x", arg).then(Commands.argument("z", arg).executes(c -> {
                    int there = 0, all = 0;
                    for (var u : UnitServerEvents.getAllUnits()) if (u.isAlive() && u instanceof Unit un && un.getOwnerName().equals("Dev")) {
                        all++;
                        if (Math.hypot(u.getX() - c.getArgument("x", Integer.class), u.getZ() - c.getArgument("z", Integer.class)) < 10) there++;
                    }
                    ReignOfNether.LOGGER.info("[walk] {} of {}", there, all);
                    return 1;
                }))));
        e.getDispatcher().register(Commands.literal("rocechop").requires(s -> s.hasPermission(2)).executes(c -> {
            lv = c.getSource().getServer().overworld();
            for (var u : new ArrayList<>(UnitServerEvents.getAllUnits())) u.discard();
            for (var b : BuildingServerEvents.getBuildings()) if (b.originPos.getX() == -62) b.ownerName = "Dev";      // somewhere to carry it to
            units("villager_unit", 6, -68, -22, G + 1, "Dev", 0);
            for (var u : UnitServerEvents.getAllUnits()) if (u.isAlive() && u instanceof com.solegendary.reignofnether.unit.interfaces.WorkerUnit w) {
                w.getGatherResourceGoal().setTargetResourceName(com.solegendary.reignofnether.resources.ResourceName.WOOD);
                w.getGatherResourceGoal().setMoveTarget(new BlockPos(-76, G + 1, -20));
            }
            logsBefore = logs();
            return 1;
        }));
        e.getDispatcher().register(Commands.literal("rocevill").requires(s -> s.hasPermission(2)).executes(c -> {
            var out = new StringBuilder();
            lv = c.getSource().getServer().overworld();
            for (var u : UnitServerEvents.getAllUnits()) if (u.isAlive() && u instanceof com.solegendary.reignofnether.unit.interfaces.WorkerUnit w && u instanceof Unit un) {
                var t = w.getGatherResourceGoal().getGatherTarget();
                int carried = 0;
                for (var item : un.getItems()) carried += item.getCount();
                out.append(" | at ").append(u.blockPosition().toShortString()).append(" on ").append(lv.getBlockState(u.blockPosition().below()).getBlock().getDescriptionId().replaceAll(".*\\.", "")).append(" target ").append(t == null ? "none" : t.toShortString()).append(" carries ").append(carried);
            }
            ReignOfNether.LOGGER.info("[vill] {}", out);
            return 1;
        }));
        e.getDispatcher().register(Commands.literal("rocestrip").requires(s -> s.hasPermission(2)).executes(c -> {       // experiment: the wood without leaves
            lv = c.getSource().getServer().overworld();
            for (int x = -108; x <= -68; x++) for (int z = -58; z <= 18; z++) for (int y = G + 1; y <= G + 16; y++)
                if (get(x, y, z) instanceof LeavesBlock) set(x, y, z, Blocks.AIR);
            return 1;
        }));
        e.getDispatcher().register(Commands.literal("rocechopped").requires(s -> s.hasPermission(2)).executes(c -> {
            ReignOfNether.LOGGER.info("[chop] {} logs", logsBefore - logs());
            return 1;
        }));
        e.getDispatcher().register(Commands.literal("rocestate").requires(s -> s.hasPermission(2)).executes(c -> {
            var count = new TreeMap<String, Integer>();
            for (var u : UnitServerEvents.getAllUnits()) if (u.isAlive() && u instanceof Unit un) count.merge(un.getOwnerName() + "/" + u.getType().getDescriptionId().replaceAll(".*\\.", "").replace("_unit", ""), 1, Integer::sum);
            var fired = new ArrayList<Integer>();
            for (int i = 0; i < 20; i++) if (TriggerServerEvents.hasFired(i)) fired.add(i);
            var bs = new ArrayList<String>();
            for (var b : BuildingServerEvents.getBuildings()) bs.add(b.getBuilding().name + "@" + b.originPos.getX() + "," + b.originPos.getZ() + ":" + b.ownerName + ":" + b.getHealth());
            var foes = new ArrayList<String>();
            for (var u : UnitServerEvents.getAllUnits()) if (u.isAlive() && u instanceof Unit un && un.getOwnerName().equals(FOE)) foes.add(u.getBlockX() + "," + u.getBlockZ());
            ReignOfNether.LOGGER.info("[foes] {}", foes);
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
        return onRoute(x, z, extra);
    }

    /** within 6 + extra of a road */
    static boolean onRoute(int x, int z, int extra) {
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
        int h = (dark ? 9 : 7) + R.nextInt(2);          // the lowest leaves at 5 or more: lower ones let villagers climb into the crowns
        for (int dy = (dark ? 5 : h - 2); dy <= h + 1; dy++) {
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


    // ---- dressing: nothing here stands on a road (anything raised keeps 5 blocks from a road's middle line) ----
    static BlockState leafy(Block b) { return b.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true); }
    static boolean air(int x, int y, int z) { return lv.getBlockState(new BlockPos(x, y, z)).isAir(); }
    static boolean plant(int x, int y, int z) {
        Block b = get(x, y, z);
        return b == Blocks.AIR || b == Blocks.GRASS || b == Blocks.DANDELION || b == Blocks.POPPY;
    }

    /** the height of the ground under anything growing or standing on it */
    static int top(int x, int z) {
        for (int y = G + 16; y >= G - 1; y--) {
            BlockState st = lv.getBlockState(new BlockPos(x, y, z));
            if (st.is(Blocks.GRASS_BLOCK) || st.is(Blocks.MOSS_BLOCK) || st.is(Blocks.COARSE_DIRT) || st.is(Blocks.PODZOL)
                    || st.is(Blocks.ROOTED_DIRT) || st.is(Blocks.DIRT) || st.is(Blocks.STONE) || st.is(Blocks.ANDESITE)) return y;
        }
        return G - 100;
    }

    /** right against a rise, where units do not march anyway. Not against woods: villagers stand there to chop. */
    static boolean edge(int x, int z) {
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
            if (Math.abs(dx) + Math.abs(dz) <= 2 && top(x + dx, z + dz) > G) {
                for (int tx = -4; tx <= 4; tx++) for (int tz = -4; tz <= 4; tz++)
                    if (get(x + tx, G + 2, z + tz).defaultBlockState().is(net.minecraft.tags.BlockTags.LOGS)) return false;
                return true;
            }
        return false;
    }

    static boolean free(int x, int z) { return !onRoute(x, z, -1) && top(x, z) == G && plant(x, G + 1, z) && air(x, G + 2, z); }
    /** a prop on the flat ground, dy above the grass; left out if something is there */
    static void prop(int x, int z, int dy, BlockState st) {
        if (!onRoute(x, z, -1) && plant(x, G + dy, z)) set(x, G + dy, z, st);
    }
    static void prop(int x, int z, int dy, Block b) { prop(x, z, dy, b.defaultBlockState()); }

    static void patch(int cx, int cz, int r, Block... blocks) {      // a ragged flush patch on the ground
        for (int x = cx - r; x <= cx + r; x++) for (int z = cz - r; z <= cz + r; z++) {
            if (Math.hypot(x - cx, z - cz) + (noise(x / 2.5, z / 2.5) - 0.5) * 3 > r) continue;
            Block old = get(x, G, z);
            if (old == Blocks.GRASS_BLOCK || old == Blocks.MOSS_BLOCK || old == Blocks.PODZOL || old == Blocks.COARSE_DIRT) {
                set(x, G, z, blocks[R.nextInt(blocks.length)]);
                if (plant(x, G + 1, z)) set(x, G + 1, z, Blocks.AIR);
            }
        }
    }

    /** grass and leaf colours differ by region, which the game blends into soft gradients */
    static void biomes() {
        var server = lv.getServer();
        var source = server.createCommandSourceStack().withSuppressedOutput();
        for (int x = -120; x < 120; x += 4) for (int z = -112; z < 112; z += 4) {
            double n = noise(x / 34.0 + 7, z / 34.0 + 3), m = noise(x / 13.0, z / 13.0);
            String biome = Math.hypot(x - 76, (z + 12) * 1.1) + (m - 0.5) * 30 < 46 ? "savanna"            // dry land around the war camp
                    : Math.abs(x - river(z)) + (m - 0.5) * 14 < 14 ? "meadow"                              // fresh along the river
                    : n > 0.62 ? "forest" : n < 0.34 ? "birch_forest" : m > 0.72 ? "sunflower_plains" : "plains";
            if (z < -40 && x < 70 && n > 0.45) biome = "taiga";
            if (z > 40 && x > 56) biome = "dark_forest";
            server.getCommands().performPrefixedCommand(source, "fillbiome " + x + " " + (G - 4) + " " + z + " " + (x + 3) + " " + (G + 23) + " " + (z + 3) + " minecraft:" + biome);
        }
    }

    /** two turned layers of noise, so that patches do not line up with the block grid */
    static double soft(double x, double z, double size) {
        double u = (x * 0.8 - z * 0.6) / size, v = (x * 0.6 + z * 0.8) / size;
        return 0.65 * noise(u, v) + 0.35 * noise(v * 2.3 + 31, u * 2.3 + 17);
    }

    static void ground() {
        for (int x = X0 - 8; x <= X1 + 8; x++) for (int z = -114; z <= 113; z++) {
            int y = top(x, z);
            if (y < G) continue;
            Block b = get(x, y, z);
            double n = soft(x, z, 11), m = soft(x + 300, z, 4);
            if (b == Blocks.GRASS_BLOCK) {
                boolean shade = false;
                for (int dy = 3; dy <= 9 && !shade; dy++) shade = lv.getBlockState(new BlockPos(x, y + dy, z)).getBlock() instanceof LeavesBlock;
                Block to = shade ? (m > 0.55 ? Blocks.PODZOL : m < 0.25 ? Blocks.ROOTED_DIRT : null)
                        : n > 0.62 && m > 0.44 ? Blocks.MOSS_BLOCK : n < 0.3 && m > 0.64 ? Blocks.COARSE_DIRT : m > 0.83 ? Blocks.ROOTED_DIRT : null;
                if (to != null) {
                    set(x, y, z, to);
                    Block over = get(x, y + 1, z);                   // flowers do not stay on bare soil
                    if ((over == Blocks.DANDELION || over == Blocks.POPPY || over == Blocks.GRASS) && to == Blocks.COARSE_DIRT) set(x, y + 1, z, Blocks.AIR);
                }
            } else if (y > G && (b == Blocks.STONE || b == Blocks.ANDESITE)) {          // bands and moss on the rocks
                double band = noise(x / 6.0 + 50, z / 6.0);
                Block to = m > 0.75 ? Blocks.MOSSY_COBBLESTONE : m < 0.2 ? Blocks.COBBLESTONE : band > 0.62 ? Blocks.TUFF : band < 0.3 ? Blocks.ANDESITE : null;
                if (to != null) set(x, y, z, to);
            }
        }
    }

    static void plants() {
        Block[] blooms = {Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.AZURE_BLUET, Blocks.ALLIUM, Blocks.DANDELION, Blocks.POPPY, Blocks.LILY_OF_THE_VALLEY};
        for (int i = 0; i < 260; i++) {                  // flowers grow in drifts of one kind
            int cx = X0 + R.nextInt(X1 - X0), cz = Z0 + R.nextInt(Z1 - Z0);
            if (Math.hypot(cx - 76, cz + 12) < 44) continue;                                // the war camp is trampled
            Block bloom = blooms[R.nextInt(blooms.length)];
            for (int k = 0; k < 9; k++) {
                int x = cx + R.nextInt(5) - 2, z = cz + R.nextInt(5) - 2;
                if (get(x, G, z) == Blocks.GRASS_BLOCK && air(x, G + 1, z)) set(x, G + 1, z, bloom);
            }
        }
        for (int i = 0; i < 5200; i++) {                 // tufts, ferns and high grass; units walk through all of them
            int x = X0 - 6 + R.nextInt(X1 - X0 + 12), z = Z0 - 20 + R.nextInt(Z1 - Z0 + 40), y = top(x, z);
            if (y < G || onRoute(x, z, -3) || !air(x, y + 1, z)) continue;
            Block on = get(x, y, z);
            if (on != Blocks.GRASS_BLOCK && on != Blocks.MOSS_BLOCK && on != Blocks.PODZOL) continue;
            int roll = R.nextInt(12);
            if (on == Blocks.PODZOL) set(x, y + 1, z, roll < 4 ? Blocks.FERN : roll == 4 ? Blocks.BROWN_MUSHROOM : roll == 5 ? Blocks.RED_MUSHROOM : Blocks.GRASS);
            else if (roll == 0 && air(x, y + 2, z) && !near(x, z, 0)) {
                Block tall = noise(x / 8.0, z / 8.0) > 0.5 ? Blocks.TALL_GRASS : Blocks.LARGE_FERN;
                set(x, y + 1, z, tall.defaultBlockState());
                set(x, y + 2, z, tall.defaultBlockState().setValue(DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
            } else set(x, y + 1, z, on == Blocks.MOSS_BLOCK && roll < 3 ? Blocks.MOSS_CARPET : roll < 3 ? Blocks.FERN : Blocks.GRASS);
        }
        for (int i = 0; i < 2400; i++) {                 // bushes, boulders, fallen trunks and stumps, only along the edges of woods and rises
            int x = X0 + 4 + R.nextInt(X1 - X0 - 8), z = Z0 + 4 + R.nextInt(Z1 - Z0 - 8);
            if (near(x, z, 2) || !free(x, z) || !edge(x, z) || Math.abs(x - river(z)) < 9 || R.nextInt(3) > 0) continue;
            int kind = R.nextInt(10);
            if (kind < 5) {                              // a bush
                Block leaf = kind == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : kind == 1 ? Blocks.AZALEA_LEAVES : kind == 2 ? Blocks.SPRUCE_LEAVES : Blocks.OAK_LEAVES;
                for (int k = 0; k < 2 + R.nextInt(3); k++) { int px = x + R.nextInt(3) - 1, pz = z + R.nextInt(3) - 1; if (free(px, pz) && edge(px, pz)) set(px, G + 1, pz, leafy(leaf)); }
                if (R.nextBoolean() && air(x, G + 2, z) && !air(x, G + 1, z)) set(x, G + 2, z, leafy(leaf));
            } else if (kind < 7) {                       // a boulder
                for (int k = 0; k < 3 + R.nextInt(4); k++) {
                    int px = x + R.nextInt(3) - 1, pz = z + R.nextInt(3) - 1;
                    Block rock = R.nextInt(3) == 0 ? Blocks.MOSSY_COBBLESTONE : R.nextBoolean() ? Blocks.ANDESITE : Blocks.STONE;
                    if (free(px, pz) && edge(px, pz)) set(px, G + 1, pz, rock);
                }
                if (air(x, G + 2, z) && !air(x, G + 1, z)) set(x, G + 2, z, Blocks.MOSSY_COBBLESTONE);
            } else if (kind == 7) {                      // a fallen trunk
                boolean east = R.nextBoolean();
                Block log = R.nextBoolean() ? Blocks.OAK_LOG : Blocks.SPRUCE_LOG;
                for (int k = 0; k < 3 + R.nextInt(3); k++) {
                    int px = x + (east ? k : 0), pz = z + (east ? 0 : k);
                    if (!free(px, pz) || !edge(px, pz)) break;
                    set(px, G + 1, pz, log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, east ? net.minecraft.core.Direction.Axis.X : net.minecraft.core.Direction.Axis.Z));
                }
            } else set(x, G + 1, z, R.nextBoolean() ? Blocks.OAK_LOG : Blocks.STRIPPED_SPRUCE_LOG);          // a stump
        }
    }

    static void riverLife() {
        for (int z = -112; z <= 111; z++) {
            int mid = (int) Math.round(river(z));
            if (Math.abs(z - 38) < 5 || Math.abs(z + 36) < 5) continue;                      // not under the bridges
            for (int x = mid - 9; x <= mid + 9; x++) {
                int d = Math.abs(x - mid);
                if (d >= 2 && d <= 5 && get(x, G - 1, z) == Blocks.WATER) {
                    if (d >= 4 && noise(x / 3.0, z / 5.0) > 0.62 && R.nextInt(3) == 0) set(x, G, z, Blocks.LILY_PAD);
                    if (get(x, G - 2, z) == Blocks.SAND) { set(x, G - 2, z, R.nextInt(3) == 0 ? Blocks.CLAY : Blocks.SAND); }
                    else if (R.nextInt(5) == 0 && get(x, G - 3, z) != Blocks.AIR) set(x, G - 2, z, Blocks.SEAGRASS);
                    if (d == 5 && R.nextInt(23) == 0) { set(x, G - 1, z, Blocks.MOSSY_COBBLESTONE); set(x, G - 2, z, Blocks.STONE); }
                } else if (d >= 6 && d <= 8 && !onRoute(x, z, 0) && top(x, z) == G && air(x, G + 1, z) && R.nextInt(14) == 0)
                    set(x, G + 1, z, R.nextBoolean() ? Blocks.MOSSY_COBBLESTONE_SLAB : Blocks.FERN);
            }
        }
    }

    static void cart(int x, int z, Block load) {          // a hand cart: bed, wheels, shafts and what it carries
        for (int dx = 0; dx < 3; dx++) prop(x + dx, z, 1, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP));
        for (int side : new int[]{-1, 1}) prop(x + 1, z + side, 1, Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
                .setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, side < 0 ? net.minecraft.core.Direction.NORTH : net.minecraft.core.Direction.SOUTH));
        prop(x + 3, z, 1, Blocks.OAK_FENCE);
        prop(x, z, 2, load); prop(x + 1, z, 2, load);
    }

    static void stall(int x, int z, Block a, Block b) {   // a market stall with a striped awning
        for (int dx : new int[]{0, 3}) for (int dz : new int[]{0, 2}) for (int y = 1; y <= 2; y++) prop(x + dx, z + dz, y, Blocks.OAK_FENCE);
        prop(x + 1, z, 1, Blocks.BARREL); prop(x + 2, z, 1, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP));
        prop(x + 2, z + 1, 1, Blocks.COMPOSTER);
        for (int dx = 0; dx <= 3; dx++) for (int dz = 0; dz <= 2; dz++) prop(x + dx, z + dz, 3, dx % 2 == 0 ? a : b);
    }

    static void signpost(int x, int z) {
        prop(x, z, 1, Blocks.OAK_FENCE); prop(x, z, 2, Blocks.OAK_FENCE); prop(x, z, 3, Blocks.OAK_PLANKS);
        prop(x + 1, z, 3, Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, net.minecraft.core.Direction.EAST));
        prop(x, z, 4, Blocks.LANTERN);
    }

    static void scarecrow(int x, int z) {
        set(x, G, z, Blocks.COARSE_DIRT); set(x, G + 1, z, Blocks.OAK_FENCE); set(x, G + 2, z, Blocks.HAY_BLOCK);
        set(x - 1, G + 2, z, Blocks.OAK_FENCE); set(x + 1, G + 2, z, Blocks.OAK_FENCE); set(x, G + 3, z, Blocks.CARVED_PUMPKIN);
    }

    static void fenceRound(int x1, int z1, int x2, int z2, boolean broken) {
        for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) {
            if (x != x1 && x != x2 && z != z1 && z != z2) continue;
            if ((x == (x1 + x2) / 2 || x == (x1 + x2) / 2 + 1) && (z == z1 || z == z2)) continue;          // gaps to walk in by
            if (broken && R.nextInt(3) == 0) continue;
            prop(x, z, 1, Blocks.OAK_FENCE);
        }
    }

    static void tent(int x, int z, int y, Block cloth) {   // a ridge tent, 5 wide and 4 long, open at both ends
        for (int dz = 0; dz < 4; dz++) {
            for (int dx = 0; dx < 5; dx++) {
                int h = 1 + Math.min(dx, 4 - dx);
                if (get(x + dx, y + h, z + dz) == Blocks.AIR) set(x + dx, y + h, z + dz, cloth);
            }
        }
    }

    static void villages() {
        // Oakfield has just been raided
        patch(-77, 7, 7, Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.GRAVEL, Blocks.BLACKSTONE);
        patch(-37, 1, 7, Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.GRAVEL, Blocks.BLACKSTONE);
        patch(-55, 14, 6, Blocks.COBBLESTONE, Blocks.GRAVEL, Blocks.COARSE_DIRT);           // the square around the well
        stall(-68, 6, Blocks.RED_WOOL, Blocks.WHITE_WOOL);
        stall(-48, 4, Blocks.YELLOW_WOOL, Blocks.WHITE_WOOL);
        cart(-66, 30, Blocks.HAY_BLOCK); cart(-46, 8, Blocks.BARREL);
        for (int[] c : new int[][]{{-46, 20}, {-45, 20}, {-46, 21}, {-30, 34}, {-31, 34}, {-30, 33}}) prop(c[0], c[1], 1, Blocks.OAK_FENCE);   // what is left of the fence
        scarecrow(-40, 27);
        int[][] litter = {{-71, 9}, {-34, 4}, {-72, 3}};   // close to the ruins only
        for (int[] l : litter) prop(l[0], l[1], 1, R.nextBoolean() ? Blocks.BARREL : R.nextBoolean() ? Blocks.HAY_BLOCK : Blocks.CRAFTING_TABLE);
        for (int[] c : new int[][]{{-68, 16}, {-42, 12}, {-75, 8}}) { set(c[0], G, c[1], Blocks.NETHERRACK); prop(c[0], c[1], 1, Blocks.COBWEB); }
        prop(-34, 10, 1, Blocks.CAMPFIRE); prop(-80, 12, 1, Blocks.CAMPFIRE);
        signpost(-68, 23);

        // Riverside lives off the water and its fields
        patch(34, 44, 6, Blocks.COBBLESTONE, Blocks.GRAVEL, Blocks.COARSE_DIRT);
        stall(18, 44, Blocks.BLUE_WOOL, Blocks.WHITE_WOOL);
        cart(38, 60, Blocks.HAY_BLOCK);
        for (int[] c : new int[][]{{14, 56}, {15, 56}, {14, 57}, {32, 56}, {31, 56}, {32, 57}, {14, 70}, {32, 70}}) prop(c[0], c[1], 1, Blocks.OAK_FENCE);
        scarecrow(22, 63);
        for (int[] l : new int[][]{{17, 34}, {18, 34}, {18, 35}, {52, 46}, {53, 46}}) prop(l[0], l[1], 1, Blocks.BARREL);
        prop(17, 34, 2, Blocks.BARREL);
        for (int z : new int[]{26, 52}) {                  // two jetties and a boat
            int mid = (int) Math.round(river(z));
            for (int x = mid + 2; x <= mid + 8; x++) for (int dz = 0; dz <= 1; dz++)
                set(x, G, z + dz, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.BOTTOM));
            set(mid + 2, G + 1, z, Blocks.OAK_FENCE); set(mid + 2, G + 2, z, Blocks.LANTERN);
            for (int dx = -1; dx <= 2; dx++) set(mid + dx, G - 1, z + 4, Blocks.DARK_OAK_PLANKS);
            set(mid, G, z + 4, Blocks.BARREL); set(mid - 1, G, z + 4, Blocks.DARK_OAK_FENCE);
        }
        signpost(26, 34);
        for (int[] f : new int[][]{{24, 49}, {25, 49}, {48, 49}, {49, 49}}) prop(f[0], f[1], 1, leafy(Blocks.FLOWERING_AZALEA_LEAVES));
    }

    static void raiders() {
        // felled woods and churned earth around the war camp
        patch(52, -12, 9, Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.GRAVEL, Blocks.ROOTED_DIRT);
        patch(76, 22, 8, Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT, Blocks.PODZOL);
        for (int i = 0; i < 38; i++) {                     // stumps, some with their trunk still beside them
            int x = 48 + R.nextInt(56), z = 16 + R.nextInt(22);
            if (!free(x, z) || !edge(x, z)) continue;
            set(x, G + 1, z, R.nextBoolean() ? Blocks.OAK_LOG : Blocks.SPRUCE_LOG);
            if (R.nextInt(3) == 0) for (int k = 2; k < 5 && free(x + k, z) && edge(x + k, z); k++)
                set(x + k, G + 1, z, Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.X));
        }
        for (int z = -32; z <= 10; z += 5) {               // sharpened stakes before the wall, the ramp left clear
            if (z >= -20 && z <= -4) continue;
            prop(53, z, 1, Blocks.SPRUCE_FENCE);
        }
        for (int[] b : new int[][]{{51, -20}, {51, -4}, {62, -40}, {46, -22}}) {            // war banners
            for (int y = 1; y <= 3; y++) prop(b[0], b[1], y, Blocks.DARK_OAK_FENCE);
            prop(b[0], b[1], 4, Blocks.BLACK_BANNER);
        }
        tent(68, -6, G + 3, Blocks.GRAY_WOOL); tent(88, -10, G + 3, Blocks.BROWN_WOOL); tent(88, 0, G + 3, Blocks.GRAY_WOOL);
        for (int[] c : new int[][]{{86, -18}, {72, 2}}) if (air(c[0], G + 4, c[1])) set(c[0], G + 4, c[1], Blocks.CAMPFIRE);
        for (int[] c : new int[][]{{93, -18}, {94, -18}, {93, -17}, {61, 4}, {61, 5}}) if (air(c[0], G + 4, c[1])) set(c[0], G + 4, c[1], R.nextBoolean() ? Blocks.BARREL : Blocks.HAY_BLOCK);
        // the cage beside the pen, and what the band took from Oakfield
        for (int x = 20; x <= 23; x++) for (int z = -60; z <= -57; z++) {
            if ((x == 20 || x == 23 || z == -60 || z == -57)) for (int y = 1; y <= 2; y++) prop(x, z, y, Blocks.IRON_BARS);
            prop(x, z, 3, Blocks.DARK_OAK_SLAB);
        }
        cart(36, -60, Blocks.BARREL);
        for (int[] l : new int[][]{{40, -54}, {40, -53}, {41, -54}}) prop(l[0], l[1], 1, Blocks.HAY_BLOCK);
        patch(30, -52, 8, Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.ROOTED_DIRT);
    }

    static void landmarks() {
        // a fallen watch tower on the middle hill
        int cx = -22, cz = 4, y = top(cx, cz);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (Math.max(Math.abs(dx), Math.abs(dz)) != 2) continue;
            int h = Math.max(1, 5 - (dx + 2) - R.nextInt(2));
            for (int i = 1; i <= h; i++) set(cx + dx, y + i, cz + dz, R.nextInt(3) == 0 ? Blocks.MOSSY_STONE_BRICKS : R.nextInt(4) == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS);
        }
        // an old standing circle on the eastern ridge
        int sx = 27, sz = 8;
        for (int a = 0; a < 360; a += 60) {
            int x = sx + (int) Math.round(4 * Math.cos(Math.toRadians(a))), z = sz + (int) Math.round(4 * Math.sin(Math.toRadians(a))), base = top(x, z);
            if (base < G) continue;
            for (int i = 1; i <= 2 + R.nextInt(2); i++) set(x, base + i, z, R.nextBoolean() ? Blocks.MOSSY_COBBLESTONE : Blocks.TUFF);
        }
        // the ambush on the north road
        cart(6, -30, Blocks.BARREL);
        prop(9, -29, 1, Blocks.COBWEB); prop(5, -31, 1, Blocks.BARREL);
        signpost(-88, 34); signpost(52, -4);
    }

    static int grassTint(net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biome) {       // the server has no grass colours
        String name = biome.unwrapKey().map(k -> k.location().getPath()).orElse("plains");
        return switch (name) {
            case "forest" -> 0x79C05A; case "birch_forest" -> 0x88BB67; case "dark_forest" -> 0x507A32; case "savanna" -> 0xBFB755;
            case "meadow" -> 0x83BB6D; case "taiga" -> 0x86B783; default -> 0x91BD59;
        };
    }

    static void dress() {
        biomes();
        ground();
        riverLife();
        villages();
        raiders();
        landmarks();
        plants();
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
    /** queued at the raiders' own War Camp; they walk from its door to (x, z) */
    static TriggerEffect train(String unit, int n, int x, int z) {
        return eff(TriggerEffect.Type.TRAIN, BlockPos.ZERO, at(x, z), 8, n, 1, -1, unit, "", "attack");
    }
    /** once "enough" raiders stand within 10 of (x, z), send them on to (tx, tz): a long order loses its way at the river */
    static Trigger leg(String name, int x, int z, int enough, int tx, int tz) {
        return t(name, -1, 3, List.of(cond(TriggerCondition.Type.UNITS_IN_AREA, x, z, 10, enough, 1)),
                List.of(eff(TriggerEffect.Type.ORDER, at(x, z), at(tx, tz), 10, 1, 1, -1, "", "", "attack")), Trigger.Goal.NONE);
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
        // where the river cuts through the rim its sides step down to it, not a sheer face
        for (int z = -114; z <= 113; z++) {
            int mid = (int) Math.round(river(z));
            for (int x = mid - 22; x <= mid + 22; x++) {
                int d = Math.abs(x - mid);
                if (d < 6) continue;
                int cap = G + Math.max(0, (int) Math.round((d - 5) * 0.8 + (noise(x / 4.0, z / 4.0) - 0.5) * 3));
                if (get(x, cap + 1, z) == Blocks.AIR) continue;
                for (int y = cap + 1; y <= G + 16; y++) set(x, y, z, Blocks.AIR);
                if (cap > G) set(x, cap, z, Blocks.GRASS_BLOCK);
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
        forest(-88, -20, 14, 34, false, 5);
        forest(-70, 58, 22, 12, false, 5);
        forest(-24, -58, 22, 13, true, 5);
        forest(-24, 14, 10, 9, false, 5);
        forest(-14, 60, 12, 12, false, 5);
        forest(54, -52, 18, 16, true, 5);
        forest(74, 58, 26, 14, true, 5);
        forest(20, -14, 8, 14, false, 5);
        forest(92, 30, 12, 18, true, 5);
        for (int x = X0; x <= X1; x += 5) for (int z = Z0; z <= Z1; z += 5)   // trees on the rim
            if (Math.min(Math.min(x - X0, X1 - x), Math.min(z - Z0, Z1 - z)) < 14 && R.nextInt(3) > 0) tree(x + R.nextInt(3), z + R.nextInt(3), noise(x / 30.0, z / 30.0) > 0.5);
        for (int i = 0; i < 2600; i++) {                  // tufts and flowers; neither gets in the way
            int x = X0 + R.nextInt(X1 - X0), z = Z0 + R.nextInt(Z1 - Z0);
            if (get(x, G, z) != Blocks.GRASS_BLOCK || get(x, G + 1, z) != Blocks.AIR) continue;
            set(x, G + 1, z, R.nextInt(9) > 1 ? Blocks.GRASS : R.nextBoolean() ? Blocks.DANDELION : Blocks.POPPY);
        }

        dress();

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
        units("ravager_unit", 1, 82, -12, G + 3, FOE, 1);
        units("pillager_unit", 4, 84, -8, G + 3, FOE, 1);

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
                train("Vindicator", 4, 44, 18), train("Pillager", 3, 44, 18)),
                Trigger.Goal.NONE));                                                                                                  // 4
        all.add(t("save riverside", 12, 0, List.of(cond(TriggerCondition.Type.AREA_CLEARED, 36, 40, 22, 1, 0)), List.of(               // 5
                give(36, 40, 26), res("food", 250), res("wood", 300), res("ore", 200),
                spawn("swordman_unit", 4, 34, 46, 0, 36, 44, "move"),
                say("Riverside is saved. Its people join you, with their houses and their stores.")),
                goal("Side: save the village of Riverside", "Save Riverside")));
        all.add(t("free golem", 2, 0, List.of(cond(TriggerCondition.Type.AREA_CLEARED, 30, -52, 14, 1, 0)), List.of(                  // 6
                spawn("iron_golem_unit", 1, 30, -52, 0, 30, -52, "move"),
                say("The raiders had chained an Iron Golem. It fights for you now.")),
                goal("Side: free the Iron Golem held in the north", "Free the Iron Golem")));
        all.add(t("raid waves", 2, 150, List.of(after(270)), List.of(                                                                // 7
                say("The war camp is arming another band. They will come for Oakfield by the north bridge!"),
                train("Vindicator", 3, 50, 2)), Trigger.Goal.NONE));
        all.add(t("camp broken", -1, 0, List.of(gone(warCamp)), List.of(
                eff(TriggerEffect.Type.DISABLE, BlockPos.ZERO, BlockPos.ZERO, 8, 7, 0, -1, "", "", "attack"),
                say("Their war camp is rubble. No more raids will come.")), Trigger.Goal.NONE));                                      // 8
        all.add(t("captain", -1, 0, List.of(cond(TriggerCondition.Type.UNITS_IN_AREA, 54, -12, 14, 3, 0)), List.of(
                say("The raid captain rides out with a Ravager. Hold the ramp!"),
                eff(TriggerEffect.Type.ORDER, at(84, -10).above(3), at(56, -12), 8, 1, 1, -1, "", "", "attack")),
                Trigger.Goal.NONE));                                                                                                  // 9
        all.add(t("victory", -1, 0, List.of(gone(greatTent)), List.of(eff(TriggerEffect.Type.VICTORY, BlockPos.ZERO, BlockPos.ZERO, 8, 1, 0, -1,
                "", "The war camp burns. The villages can sleep again.", "attack")),
                goal("Destroy the Great Tent in the Illager war camp", "Destroy the Great Tent")));                                   // 10
        all.add(t("riverside burned", 4, 0, List.of(gone(mill), gone(ferry)), List.of(                                                  // 11
                eff(TriggerEffect.Type.DISABLE, BlockPos.ZERO, BlockPos.ZERO, 8, 5, 0, -1, "", "", "attack"),
                say("Riverside has burned. There is no one left there to save.")), Trigger.Goal.NONE));
        // 12: the Riverside band has arrived, or has had time enough to (it may be cut down on the road)
        all.add(new Trigger("riverside reached", true, 4, 0, true, List.of(cond(TriggerCondition.Type.UNITS_IN_AREA, 36, 40, 22, 1, 1), after(150)),
                List.of(say("Riverside needs you. Leave no raider standing there!")), Trigger.Goal.NONE));
        all.add(leg("riverside march", 44, 18, 4, 36, 42));
        all.add(leg("north muster", 50, 2, 3, 10, -37));
        all.add(leg("north bridge", 10, -37, 1, -18, -35));
        all.add(leg("north road", -18, -35, 1, -40, -10));
        all.add(leg("north village", -40, -10, 1, -55, 8));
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

package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.alliance.AlliancesServerEvents;
import com.solegendary.reignofnether.api.ReignOfNetherRegistries;
import com.solegendary.reignofnether.building.*;
import com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement;
import com.solegendary.reignofnether.building.production.ProductionItem;
import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.faction.Factions;
import com.solegendary.reignofnether.player.PlayerServerEvents;
import com.solegendary.reignofnether.player.RTSPlayer;
import com.solegendary.reignofnether.resources.ResourceName;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.AttackerUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.interfaces.WorkerUnit;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

/**
 * PROTOTYPE: a computer opponent for the Villagers. "/roce-bot add" next to where it should start.
 * It only does what a player can do, through the same server calls, so prices, population and placement rules apply.
 * It keeps no memory of its own: everything is read from the game each time, so it goes on after a reload.
 */
@Mod.EventBusSubscriber(modid = ReignOfNether.MOD_ID)
public class VillagerBot {

    private static final String PREFIX = "RoceBot";
    private static final int THINK_TICKS = 40;
    private static final int WANTED_WORKERS = 14;
    private static final int ATTACK_SIZE = 8;      // fighters needed before it marches
    private static final int HOME_RADIUS = 40;     // an enemy this close to the town centre is defended against
    private static final int SPOTS_PER_THINK = 60; // placement candidates tried at once

    private static final Map<String, Integer> searchFrom = new HashMap<>();
    private static int ticks = 0;

    @SubscribeEvent
    public static void register(RegisterCommandsEvent evt) {
        evt.getDispatcher().register(Commands.literal("roce-bot").requires(s -> s.hasPermission(2))
                .then(Commands.literal("add").executes(c -> {
                    int n = 1;
                    while (nameTaken(PREFIX + n))
                        n++;
                    String name = PREFIX + n;
                    Vec3 pos = c.getSource().getPosition();
                    PlayerServerEvents.startRTSBot(name, pos, Factions.VILLAGERS);
                    boolean added = nameTaken(name);
                    c.getSource().sendSuccess(() -> Component.literal(added ? name + " joined here" : "No bot added"), true);
                    return added ? 1 : 0;
                }))
                .then(Commands.literal("remove").executes(c -> {
                    List<String> names = botNames();
                    names.forEach(name -> PlayerServerEvents.defeat(name, "removed"));
                    c.getSource().sendSuccess(() -> Component.literal("Removed " + names.size() + " bot(s)"), true);
                    return names.size();
                })));
    }

    private static boolean nameTaken(String name) {
        return botNames().contains(name);
    }

    private static List<String> botNames() {
        List<String> names = new ArrayList<>();
        synchronized (PlayerServerEvents.rtsPlayers) {
            for (RTSPlayer p : PlayerServerEvents.rtsPlayers)
                if (p.isBot() && p.name.startsWith(PREFIX))
                    names.add(p.name);
        }
        return names;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent evt) {
        if (evt.phase != TickEvent.Phase.END || ++ticks % THINK_TICKS != 0)
            return;
        ServerLevel level = evt.getServer().overworld();
        for (String name : botNames())
            think(level, name);
    }

    private static void think(ServerLevel level, String me) {
        List<LivingEntity> workers = new ArrayList<>(), army = new ArrayList<>(), enemies = new ArrayList<>();
        for (LivingEntity e : UnitServerEvents.getAllUnits()) {
            if (!(e instanceof Unit unit) || !e.isAlive())
                continue;
            String owner = unit.getOwnerName();
            if (owner.equals(me)) {
                if (e instanceof WorkerUnit)
                    workers.add(e);
                else if (e instanceof AttackerUnit)
                    army.add(e);
            } else if (!owner.isEmpty() && !AlliancesServerEvents.isAllied(me, owner))
                enemies.add(e);
        }
        List<BuildingPlacement> mine = new ArrayList<>();
        for (BuildingPlacement b : BuildingServerEvents.getBuildings())
            if (b.ownerName.equals(me))
                mine.add(b);

        BuildingPlacement centre = mine.stream().filter(b -> b.getBuilding() == Buildings.TOWN_CENTRE).findFirst().orElse(null);
        BlockPos home = centre != null ? centre.centrePos
                : !workers.isEmpty() ? workers.get(0).blockPosition()
                : !mine.isEmpty() ? mine.get(0).centrePos : null;
        if (home == null)
            return;

        BuildingPlacement site = mine.stream().filter(b -> !b.isBuilt).findFirst().orElse(null);
        if (site == null && !workers.isEmpty())
            site = build(level, me, home, mine, workers);
        int builders = assignBuilders(site, workers);
        assignGatherers(mine, workers, site, builders);
        train(me, centre, mine, workers.size());
        command(me, home, army, enemies);
    }

    /** The next building the plan is missing, placed near home if it can be paid for. */
    private static BuildingPlacement build(ServerLevel level, String me, BlockPos home, List<BuildingPlacement> mine, List<LivingEntity> workers) {
        long houses = count(mine, Buildings.VILLAGER_HOUSE);
        long farms = count(mine, Buildings.WHEAT_FARM);
        int free = BuildingServerEvents.getTotalPopulationSupply(me) - UnitServerEvents.getCurrentPopulation(me);
        Building next;
        if (count(mine, Buildings.TOWN_CENTRE) == 0) next = Buildings.TOWN_CENTRE;
        else if (farms < 1) next = Buildings.WHEAT_FARM;
        else if (free <= 3 && houses < 8) next = Buildings.VILLAGER_HOUSE;
        else if (count(mine, Buildings.BARRACKS) < 1) next = Buildings.BARRACKS;
        else if (farms < 3) next = Buildings.WHEAT_FARM;
        else if (count(mine, Buildings.BARRACKS) < 2) next = Buildings.BARRACKS;
        else return null;

        BlockPos spot = findSpot(level, me, next, home);
        if (spot == null)
            return null;
        int[] ids = workers.stream().limit(3).mapToInt(LivingEntity::getId).toArray();
        return BuildingServerEvents.placeBuilding(next, spot, Rotation.NONE, me, ids, false, false, false, true);
    }

    private static long count(List<BuildingPlacement> mine, Building b) {
        return mine.stream().filter(p -> p.getBuilding() == b).count();
    }

    /** Rings of growing size round home; a few candidates each time, so a rough map does not stall the server. */
    private static BlockPos findSpot(ServerLevel level, String me, Building building, BlockPos home) {
        if (!canPay(me, building))
            return null;
        var size = BuildingUtils.getBuildingSize(building.getRelativeBlockData(level));
        List<int[]> spots = new ArrayList<>();
        for (int r = building == Buildings.TOWN_CENTRE ? 0 : 10; r <= 40; r += 4)
            for (int dx = -r; dx <= r; dx += 4)
                for (int dz = -r; dz <= r; dz += 4)
                    if (Math.max(Math.abs(dx), Math.abs(dz)) == r)
                        spots.add(new int[]{dx, dz});
        String key = me + building.structureName;
        int start = searchFrom.getOrDefault(key, 0);
        for (int i = start; i < Math.min(spots.size(), start + SPOTS_PER_THINK); i++) {
            int x = home.getX() + spots.get(i)[0] - size.getX() / 2;
            int z = home.getZ() + spots.get(i)[1] - size.getZ() / 2;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + size.getX() / 2, z + size.getZ() / 2) - 1;
            BlockPos origin = new BlockPos(x, y, z);
            if (hasRoom(origin, size.getX(), size.getZ())
                    && BuildingValidators.getPlacementValidityError(level, building, origin, me, Rotation.NONE, false, false, true) == null) {
                searchFrom.remove(key);
                return origin;
            }
        }
        searchFrom.put(key, start + SPOTS_PER_THINK >= spots.size() ? 0 : start + SPOTS_PER_THINK);
        return null;
    }

    private static boolean canPay(String me, Building b) {
        return com.solegendary.reignofnether.resources.ResourcesServerEvents.canAfford(me, ResourceName.FOOD, b.cost.food)
                && com.solegendary.reignofnether.resources.ResourcesServerEvents.canAfford(me, ResourceName.WOOD, b.cost.wood)
                && com.solegendary.reignofnether.resources.ResourcesServerEvents.canAfford(me, ResourceName.ORE, b.cost.ore);
    }

    /** Keeps a path of 3 blocks between buildings. */
    private static boolean hasRoom(BlockPos origin, int sx, int sz) {
        for (BuildingPlacement b : BuildingServerEvents.getBuildings())
            if (origin.getX() - 3 <= b.maxCorner.getX() && origin.getX() + sx + 3 >= b.minCorner.getX()
                    && origin.getZ() - 3 <= b.maxCorner.getZ() && origin.getZ() + sz + 3 >= b.minCorner.getZ())
                return false;
        return true;
    }

    private static int assignBuilders(BuildingPlacement site, List<LivingEntity> workers) {
        if (site == null)
            return 0;
        int busy = (int) workers.stream()
                .filter(w -> ((WorkerUnit) w).getBuildRepairGoal().getBuildingTarget() == site).count();
        for (LivingEntity w : workers) {
            if (busy >= 3)
                break;
            WorkerUnit worker = (WorkerUnit) w;
            if (worker.getBuildRepairGoal().getBuildingTarget() == site)
                continue;
            Unit.fullResetBehaviours((Unit) w);
            worker.getBuildRepairGoal().setBuildingTarget(site);
            busy++;
        }
        return busy;
    }

    /** Idle workers go to the resource that is furthest below its share. */
    private static void assignGatherers(List<BuildingPlacement> mine, List<LivingEntity> workers, BuildingPlacement site, int builders) {
        ResourceName[] kinds = {ResourceName.FOOD, ResourceName.WOOD, ResourceName.ORE};
        double[] share = {0.4, 0.4, 0.2};
        int[] have = new int[3];
        List<LivingEntity> idle = new ArrayList<>();
        for (LivingEntity w : workers) {
            WorkerUnit worker = (WorkerUnit) w;
            if (site != null && worker.getBuildRepairGoal().getBuildingTarget() == site)
                continue;
            ResourceName doing = worker.getGatherResourceGoal().getTargetResourceName();
            if (doing == ResourceName.FOOD) have[0]++;
            else if (doing == ResourceName.WOOD) have[1]++;
            else if (doing == ResourceName.ORE) have[2]++;
            else idle.add(w);
        }
        for (LivingEntity w : idle) {
            int pick = 0;
            double worst = Double.MAX_VALUE;
            for (int i = 0; i < 3; i++) {
                double filled = have[i] / share[i];
                if (filled < worst) {
                    worst = filled;
                    pick = i;
                }
            }
            have[pick]++;
            WorkerUnit worker = (WorkerUnit) w;
            Unit.fullResetBehaviours((Unit) w);
            var goal = worker.getGatherResourceGoal();
            goal.setTargetResourceName(kinds[pick]);
            if (kinds[pick] == ResourceName.FOOD) {
                BuildingPlacement farm = mine.stream()
                        .filter(b -> b.getBuilding() == Buildings.WHEAT_FARM && b.isBuilt)
                        .min(Comparator.comparingDouble(b -> b.centrePos.distSqr(w.blockPosition()))).orElse(null);
                if (farm != null) {
                    goal.setTargetFarm(farm);
                    goal.setMoveTarget(farm.centrePos);
                }
            }
        }
    }

    private static void train(String me, BuildingPlacement centre, List<BuildingPlacement> mine, int workers) {
        if (centre != null && workers < WANTED_WORKERS)
            queue(centre, ProductionItems.VILLAGER);
        if (workers < 6)
            return;   // economy first
        int i = 0;
        for (BuildingPlacement b : mine)
            if (b.getBuilding() == Buildings.BARRACKS)
                queue(b, (ticks / 1200 + i++) % 2 == 0 ? ProductionItems.SWORDMAN : ProductionItems.ASHIGARU);
    }

    private static void queue(BuildingPlacement building, ProductionItem item) {
        if (building instanceof ProductionPlacement pp && pp.isBuilt && pp.productionQueue.isEmpty()
                && item.canAfford(pp) && pp.startProductionItem(item))
            BuildingProductionClientboundPacket.startProduction(pp.ownerName, pp.originPos,
                    ReignOfNetherRegistries.PRODUCTION_ITEM.getKey(item).toString());
    }

    /** Defend home first; otherwise march on the nearest enemy building once there are enough fighters. */
    private static void command(String me, BlockPos home, List<LivingEntity> army, List<LivingEntity> enemies) {
        if (army.isEmpty())
            return;
        BlockPos target = enemies.stream()
                .filter(e -> e.blockPosition().closerThan(home, HOME_RADIUS))
                .map(LivingEntity::blockPosition).findFirst().orElse(null);
        List<LivingEntity> send = army;
        if (target == null) {
            if (army.size() < ATTACK_SIZE)
                return;
            target = BuildingServerEvents.getBuildings().stream()
                    .filter(b -> !b.ownerName.isEmpty() && !b.ownerName.equals(me) && !AlliancesServerEvents.isAllied(me, b.ownerName))
                    .map(b -> b.centrePos)
                    .min(Comparator.comparingDouble(p -> p.distSqr(home))).orElse(null);
            if (target == null && !enemies.isEmpty())
                target = enemies.get(0).blockPosition();
            // only those standing around, so a fight under way is not interrupted
            send = army.stream().filter(e -> ((net.minecraft.world.entity.Mob) e).getTarget() == null
                    && ((net.minecraft.world.entity.Mob) e).getNavigation().isDone()).toList();
        }
        if (target == null || send.isEmpty())
            return;
        int[] ids = send.stream().mapToInt(LivingEntity::getId).toArray();
        UnitServerEvents.addActionItem(me, UnitAction.ATTACK_MOVE, -1, ids, target, BlockPos.ZERO);
    }
}

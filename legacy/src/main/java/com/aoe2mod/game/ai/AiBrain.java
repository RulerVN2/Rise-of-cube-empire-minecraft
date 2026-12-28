package com.aoe2mod.game.ai;

import com.aoe2mod.block.ConstructionSiteBlockEntity;
import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.building.AutoWork;
import com.aoe2mod.building.Building;
import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.building.BuildingPlacement;
import com.aoe2mod.civ.Civ;
import com.aoe2mod.civ.Owners;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.diplomacy.Stance;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.economy.BuildCost;
import com.aoe2mod.economy.GatherRates;
import com.aoe2mod.economy.Profession;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.economy.TrainRecipe;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.game.DefeatData;
import com.aoe2mod.game.Economy;
import com.aoe2mod.pop.PopData;
import com.aoe2mod.tech.PlayerTechData;
import com.aoe2mod.tech.QueueItems;
import com.aoe2mod.tech.Tech;
import com.aoe2mod.tech.Techs;
import com.aoe2mod.unit.UnitCommand;
import com.aoe2mod.unit.UnitStance;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * The brain of one AI player (normal match, not scenario). Every {@link AiLevel#thinkTicks()} ticks:
 *  1. economy: split idle villagers by the short resource (hunting / berries / farms, wood, gold, stone), send builders to sites;
 *  2. population: train villagers to the target, build houses near the cap;
 *  3. build in order (lumber / mining camp / Mill, military, tech buildings...), at least 2 cells from other buildings to leave paths;
 *  4. research: age up when enough villagers + buildings, economy / military techs;
 *  5. military: train a mixed army, defend when the enemy nears home, attack in waves (in formation, not all to one point).
 * Everything follows the player's rules (price, age, required buildings, civ) via OwnedBlockEntity.enqueueFor / BuildingPlacement.check.
 */
public final class AiBrain {
    private static final Map<UUID, AiBrain> BRAINS = new HashMap<>();

    public static void forget(UUID id) { BRAINS.remove(id); LIMITS.remove(id); }

    /** Allowed operating area (GameTest: keeps the AI in its test yard, not invading others). Unset = no limit. */
    private static final Map<UUID, AABB> LIMITS = new HashMap<>();

    public static void limit(UUID id, AABB box) { LIMITS.put(id, box); }

    private boolean inside(BlockPos p) {
        AABB b = LIMITS.get(id);
        return b == null || b.contains(p.getX() + 0.5D, b.minY + 0.5D, p.getZ() + 0.5D);
    }

    private boolean inside(AABB box) {
        AABB b = LIMITS.get(id);
        return b == null || box.minX >= b.minX && box.minZ >= b.minZ && box.maxX <= b.maxX && box.maxZ <= b.maxZ;
    }

    public static void forgetAll() { BRAINS.clear(); }

    @Nullable
    public static AiBrain get(UUID id) { return BRAINS.get(id); }

    /** Called every server tick: an AI whose turn it is thinks once (phase-shifted by slot so they don't bunch in one tick). */
    public static void tickAll(MinecraftServer server) {
        AiPlayers ap = AiPlayers.get(server);
        if (ap.all().isEmpty()) return;
        long t = server.overworld().getGameTime();
        for (AiPlayers.Entry e : new ArrayList<>(ap.all())) {
            AiBrain b = BRAINS.computeIfAbsent(e.id, k -> new AiBrain(e));
            b.level = AiLevel.of(e.level);
            if ((t + e.slot * 7L) % b.level.thinkTicks() != 0) continue;
            try {
                b.think(server);
            } catch (RuntimeException ex) {
                org.slf4j.LoggerFactory.getLogger("aoe2").warn("[aoe2] AI {} error while thinking: {}", e.name, ex.toString());
            }
        }
    }

    // ------------------------------------------------------------------ state
    public final UUID id;
    private final AiPlayers.Entry entry;
    AiLevel level;
    private final Random rnd;
    private long born;
    private boolean started;
    @Nullable BlockPos home;
    private final List<UUID> attackers = new ArrayList<>();
    @Nullable private BlockPos attackTarget;
    private int wave;
    private long lastResearch = -100000L, lastRebalance;
    private final Map<String, Long> placeFail = new HashMap<>();
    /** Short log for tests / debugging: the latest thing done. */
    public final List<String> log = new ArrayList<>();
    public int thinks;

    private AiBrain(AiPlayers.Entry e) {
        this.id = e.id;
        this.entry = e;
        this.level = AiLevel.of(e.level);
        this.rnd = new Random(e.id.getLeastSignificantBits());
    }

    private void note(String s) {
        log.add(s);
        if (log.size() > 60) log.remove(0);
    }

    // ------------------------------------------------------------------ think loop
    void think(MinecraftServer server) {
        ServerLevel lv = server.overworld();
        if (DefeatData.isDefeated(server, id)) return;
        long now = lv.getGameTime();
        if (!started) { started = true; born = now; }
        long secs = (now - born) / 20L;
        thinks++;
        Civ civ = Owners.civ(server, id);
        List<OwnedBlockEntity> mine = new ArrayList<>();
        for (OwnedBlockEntity be : AreaRegistry.coresOf(lv, id)) if (BuildingHealth.isBuilding(be)) mine.add(be);
        OwnedBlockEntity tc = null;
        for (OwnedBlockEntity be : mine) if (be.getKind() == AreaKind.TOWN_CENTER && (tc == null || home != null && be.getBlockPos().equals(home))) tc = be;
        if (tc != null) home = tc.getBlockPos();
        if (home == null) return;
        AABB area = new AABB(home).inflate(160.0D, 64.0D, 160.0D);
        List<VillagerUnit> vils = lv.getEntitiesOfClass(VillagerUnit.class, area, v -> v.isAlive() && id.equals(v.getOwnerUUID().orElse(null)));
        List<AoeUnitEntity> all = lv.getEntitiesOfClass(AoeUnitEntity.class, area, u -> u.isAlive() && id.equals(u.getOwnerUUID().orElse(null)));
        List<AoeUnitEntity> army = new ArrayList<>(), witches = new ArrayList<>();
        for (AoeUnitEntity u : all) { army.add(u); if (u.getUnit().tags.contains("witch")) witches.add(u); }     // v590: Witches are fighting troops (potion throwers), counted separately only for training
        List<ConstructionSiteBlockEntity> sites = new ArrayList<>();
        for (ConstructionSiteBlockEntity s : AreaRegistry.activeSites(lv)) if (id.equals(s.getOwner())) sites.add(s);
        Map<String, Integer> have = AreaRegistry.countByOwner(lv, id);
        int age = PlayerTechData.get(server).age(id);

        if (thinks % 20 == 2) {                                               // debug: site and villager status
            StringBuilder sb = new StringBuilder("sites:");
            for (ConstructionSiteBlockEntity cs : sites) sb.append(" [").append(cs.debug()).append("]");
            sb.append(" vils:");
            for (VillagerUnit v : vils) sb.append(" ").append(v.getProfession()).append(v.getBuildSite() != null ? "@b" + (int) Math.sqrt(v.blockPosition().distSqr(v.getBuildSite())) + (v.isBuildingNow() ? "!" : "") : "").append("/a").append(v.getActivity());
            note(sb.toString());
        }
        assignBuilders(lv, vils, sites);
        assignJobs(server, lv, vils, now);
        trainVillagers(server, tc, vils, mine);
        houses(server, lv, civ, vils, army, sites, mine);
        buildOrder(server, lv, civ, age, have, sites, vils, mine, secs);
        netherPortals(server, lv, civ, mine, vils.size());
        research(server, civ, age, have, vils, mine, secs, now);
        witches(server, lv, mine, witches);
        military(server, lv, civ, age, mine, army, secs, vils.size());
    }

    // ------------------------------------------------------------------ villagers
    private void assignBuilders(ServerLevel lv, List<VillagerUnit> vils, List<ConstructionSiteBlockEntity> sites) {
        for (ConstructionSiteBlockEntity s : sites) {
            BlockPos p = s.getBlockPos();
            int need = level.buildersPerSite() + (s.building().core == com.aoe2mod.economy.AreaKind.TOWN_CENTER ? 1 : 0);
            int have = 0;
            for (VillagerUnit v : vils) if (p.equals(v.getBuildSite())) have++;
            while (have < need) {
                VillagerUnit best = null;
                double bd = Double.MAX_VALUE;
                for (VillagerUnit v : vils) {
                    if (v.getBuildSite() != null || v.getFarmOrder() != null) continue;
                    double d = v.blockPosition().distSqr(p);
                    if (v.getProfession() == Profession.FARMER && v.hasFarm()) d += 4000.0D;     // rarely take farmers
                    if (d < bd) { bd = d; best = v; }
                }
                if (best == null) break;
                best.setWorkSite(null);
                best.setProfession(Profession.IDLE);
                best.setBuildSite(p);
                best.getNavigation().stop();
                have++;
            }
        }
    }

    private static final ResourceType[] RES = {ResourceType.FOOD, ResourceType.WOOD, ResourceType.GOLD, ResourceType.STONE};

    /** Desired weights by phase: early heavy food + wood, later more gold. No stone (the AI builds no towers / walls). */
    private int[] wantedJobs(MinecraftServer server, int villagers) {
        int age = PlayerTechData.get(server).age(id);
        if (age == 0 && villagers < 8) return new int[]{0, 40, 60, 0};        // v539: Warcraft 3 style prices, gold is primary (villager 50 gold)
        if (age == 0) return new int[]{0, 42, 58, 0};
        if (age == 1) return new int[]{0, 38, 62, 0};
        return new int[]{0, 35, 65, 0};
    }

    private void assignJobs(MinecraftServer server, ServerLevel lv, List<VillagerUnit> vils, long now) {
        List<VillagerUnit> workers = new ArrayList<>();
        for (VillagerUnit v : vils) if (v.getBuildSite() == null && v.getFarmOrder() == null) workers.add(v);
        if (workers.isEmpty()) return;
        int[] jobs = "horde".equals(entry.civ) ? new int[]{0, 60, 40, 0} : wantedJobs(server, vils.size());   // v590: Horde: Zombie Workers chop wood and mine gold
        Map<ResourceType, Integer> have = new EnumMap<>(ResourceType.class);
        List<VillagerUnit> idle = new ArrayList<>();
        for (VillagerUnit v : workers) {
            Profession p = v.getProfession();
            if (p == Profession.IDLE || p.resource == null || (v.getWorkSite() == null && !(p == Profession.FARMER && v.hasFarm()))) idle.add(v);
            else have.merge(p.resource, 1, Integer::sum);
        }
        // big surplus of one (>= 600) while another is empty: move 1 worker every 15 s
        if (now - lastRebalance > 300L && idle.isEmpty()) {
            lastRebalance = now;
            int rich = -1, poor = -1;
            for (int i = 0; i < 3; i++) {
                int amt = Economy.get(server, id, RES[i]);
                if (amt >= 600 && (rich < 0 || amt > Economy.get(server, id, RES[rich]))) rich = i;
                if (jobs[i] > 0 && amt < 100 && (poor < 0 || amt < Economy.get(server, id, RES[poor]))) poor = i;
            }
            if (rich >= 0 && poor >= 0 && rich != poor) {
                for (VillagerUnit v : workers) {
                    if (v.getProfession().resource == RES[rich] && !(v.getProfession() == Profession.FARMER && v.hasFarm())) {
                        v.setProfession(Profession.IDLE);
                        v.setWorkSite(null);
                        idle.add(v);
                        have.merge(RES[rich], -1, Integer::sum);
                        break;
                    }
                }
            }
        }
        int total = workers.size();
        int sum = 0;
        for (int j : jobs) sum += j;
        int given = 0;
        for (VillagerUnit v : idle) {
            if (given >= 3) break;
            ResourceType pick = null;
            double bestGap = -1e9;
            for (int i = 0; i < 4; i++) {
                if (jobs[i] <= 0) continue;
                double gap = total * (double) jobs[i] / sum - have.getOrDefault(RES[i], 0);
                if (gap > bestGap) { bestGap = gap; pick = RES[i]; }
            }
            if (pick == null) return;
            if (giveWork(server, lv, v, pick) || pick != ResourceType.WOOD && giveWork(server, lv, v, ResourceType.WOOD)) {
                have.merge(v.getProfession().resource == null ? pick : v.getProfession().resource, 1, Integer::sum);
                given++;
            }
        }
    }

    /** Assign villager v a job gathering `t`; true if assigned. */
    private boolean giveWork(MinecraftServer server, ServerLevel lv, VillagerUnit v, ResourceType t) {
        BlockPos drop = AreaRegistry.nearestDrop(lv, v.blockPosition(), id, t, 160.0D);
        if (drop == null) drop = home;
        if (t == ResourceType.FOOD) {
            LivingEntity prey = nearestPrey(lv, drop, 36.0D);
            if (prey != null) {
                v.setBuildSite(null);
                v.setProfession(Profession.HUNTER);
                v.setWorkSite(prey.blockPosition());
                v.huntTargetId = prey.getId();
                return true;
            }
            BlockPos berry = AutoWork.nearestDeposit(lv, drop, ResourceType.FOOD);
            if (berry != null && inside(berry)) {
                v.setProfession(Profession.FARMER);
                v.setWorkSite(berry);
                return true;
            }
            if (v.orderFarmFor(id)) { note("farm"); return true; }
            return false;
        }
        BlockPos site = AutoWork.nearestDeposit(lv, drop, t);
        if (site != null && !inside(site)) site = null;
        if (site == null && !drop.equals(home)) site = AutoWork.nearestDeposit(lv, home, t);
        if (site != null && !inside(site)) site = null;
        if (site == null) site = farDeposit(lv, t);
        if (site == null) return false;
        v.setProfession(t == ResourceType.WOOD ? Profession.LUMBERJACK : t == ResourceType.GOLD ? Profession.GOLD_MINER : Profession.FARMER);
        v.setWorkSite(site);
        return true;
    }

    @Nullable
    private LivingEntity nearestPrey(ServerLevel lv, BlockPos from, double r) {
        LivingEntity best = null;
        double bd = r * r;
        for (LivingEntity e : lv.getEntitiesOfClass(LivingEntity.class, new AABB(from).inflate(r, 12.0D, r),
                x -> x.isAlive() && !(x instanceof Player) && GatherRates.forKill(x.getType()) != null)) {
            UUID owner = e.getPersistentData().hasUUID(com.aoe2mod.event.LivestockEvents.OWNER_TAG) ? e.getPersistentData().getUUID(com.aoe2mod.event.LivestockEvents.OWNER_TAG) : null;
            if (owner != null && !owner.equals(id)) continue;                         // someone else's sheep
            if (!inside(e.blockPosition())) continue;
            double d = e.distanceToSqr(from.getX() + 0.5D, from.getY(), from.getZ() + 0.5D);
            if (d < bd) { bd = d; best = e; }
        }
        return best;
    }

    private final Map<ResourceType, BlockPos> farCache = new EnumMap<>(ResourceType.class);
    private final Map<ResourceType, Long> farAt = new EnumMap<>(ResourceType.class);

    /** Deposits / forests near home within radius ~56 (sparse scan, remembered 60 s). */
    @Nullable
    private BlockPos farDeposit(ServerLevel lv, ResourceType t) {
        long now = lv.getGameTime();
        BlockPos c = farCache.get(t);
        if (c != null && now - farAt.getOrDefault(t, 0L) < 1200L && GatherRates.forBlock(lv.getBlockState(c)) != null) return c;
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -56; dx <= 56; dx += 2) for (int dz = -56; dz <= 56; dz += 2) {
            int x = home.getX() + dx, z = home.getZ() + dz;
            if (!lv.hasChunkAt(p.set(x, home.getY(), z)) || !inside(p)) continue;
            int top = lv.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            for (int y = top - 6; y <= top + 8; y++) {
                var g = GatherRates.forBlock(lv.getBlockState(p.set(x, y, z)));
                if (g == null || g.type() != t || AreaRegistry.isInsideBuilding(lv, p)) continue;
                double d = p.distSqr(home);
                if (d < bd) { bd = d; best = p.immutable(); }
                break;
            }
        }
        farCache.put(t, best);
        farAt.put(t, now);
        return best;
    }

    private void trainVillagers(MinecraftServer server, @Nullable OwnedBlockEntity tc, List<VillagerUnit> vils, List<OwnedBlockEntity> mine) {
        if (tc == null) return;
        int queued = 0;
        for (OwnedBlockEntity be : mine) if (be.getKind() == AreaKind.TOWN_CENTER) for (String q : be.getQueue()) if (q.equals("villager")) queued++;
        if (vils.size() + queued >= level.villagers() || tc.getQueue().size() >= 2) return;
        if (savingForAge(server, vils.size()) && vils.size() >= level.age1Villagers()) return;
        if (tc.enqueueFor(server, id, "villager") == null) note("train villager");
    }

    // ------------------------------------------------------------------ houses / buildings
    private void houses(MinecraftServer server, ServerLevel lv, @Nullable Civ civ, List<VillagerUnit> vils, List<AoeUnitEntity> army,
                        List<ConstructionSiteBlockEntity> sites, List<OwnedBlockEntity> mine) {
        if (!PopData.enabled(lv)) return;
        PopData pd = PopData.get(server);
        int queued = 0;
        for (OwnedBlockEntity be : mine) for (String q : be.getQueue()) if (!QueueItems.isTech(q)) queued += com.aoe2mod.unit.UnitPop.of(q);
        int cap = pd.cap(id), used = pd.count(id) + queued;
        Building house = houseFor(civ);                                          // v670: houses per faction (Nether used to build the human House -> the mod's oldest house model)
        if (house == null) return;
        int building = 0;
        for (ConstructionSiteBlockEntity s : sites) if (s.building() == house) building++;
        if (cap >= 200 || cap - used > level.houseMargin() + building * 8) return;
        if (building >= (level == AiLevel.HARD ? 2 : 1)) return;
        place(server, lv, civ, house, home, 9, 30);
    }

    /** The faction's population building: House, or Basic Portal for Nether. */
    @Nullable
    public static Building houseFor(@Nullable Civ civ) {
        if (civ == null || civ.has(Building.HOUSE.id)) return Building.HOUSE;
        if (civ.has(Building.PORTAL_BASIC.id)) return Building.PORTAL_BASIC;
        if (civ.has(Building.NETHER_HOUSE.id)) return Building.NETHER_HOUSE;
        return null;
    }

    /** Shared build order; buildings the civ lacks / not yet available / missing a required building are skipped this turn. */
    private void buildOrder(MinecraftServer server, ServerLevel lv, @Nullable Civ civ, int age, Map<String, Integer> have,
                            List<ConstructionSiteBlockEntity> sites, List<VillagerUnit> vils, List<OwnedBlockEntity> mine, long secs) {
        if (sites.size() >= (level == AiLevel.HARD ? 3 : 2)) return;           // enough already under construction
        record Step(Building b, int count, int minVillagers) {}
        List<Step> order = new ArrayList<>();
        order.add(new Step(Building.LUMBER_CAMP, 1, 4));
        order.add(new Step(Building.WITCH_HUT, 1, 4));                         // The Horde: gold drained by Witches
        order.add(new Step(Building.MINING_CAMP, 1, 9));
        order.add(new Step(Building.BARRACKS, 1, 10));
        order.add(new Step(Building.LUMBER_CAMP, 2, 14));
        order.add(new Step(Building.BLACKSMITH, 1, 14));
        order.add(new Step(Building.STABLE, 1, 15));
        order.add(new Step(Building.CRYPT, 1, 15));
        order.add(new Step(Building.SWAMP_NEST, 1, 16));
        order.add(new Step(Building.BARRACKS, level.barracks(), 18));
        order.add(new Step(Building.SIEGE_WORKSHOP, level.maxSiege() > 0 ? 1 : 0, 20));
        order.add(new Step(Building.UNIVERSITY, level == AiLevel.EASY ? 0 : 1, 22));
        order.add(new Step(Building.STABLE, level == AiLevel.HARD ? 2 : 1, 26));
        order.add(new Step(Building.KEEP, level == AiLevel.EASY ? 0 : 1, 28));      // v938: Keep unlocks tier 3 troops (Cavalry, Cannon, Zombie Brute...)
        // v671: Nether faction (filtered by civ.has so others skip): Storehouse by wood then by gold, Military Portal (build a Basic Portal then convert),
        // unit unlock buildings (Hoglin Stable, Flame Spire, Fortress), Nether House (population research), Dark Tower defence.
        order.add(new Step(Building.PORTAL, 1, 4));
        order.add(new Step(Building.PORTAL, 2, 8));
        order.add(new Step(Building.PORTAL_MILITARY, 1, 9));
        order.add(new Step(Building.HOGLIN_STABLE, 1, 14));
        order.add(new Step(Building.FLAME_SPIRE, 1, 16));
        order.add(new Step(Building.BASTION, 1, 17));                                  // v940: Bastion unlocks Marksman and Marauder
        order.add(new Step(Building.NETHER_HOUSE, level == AiLevel.EASY ? 0 : 1, 16));
        order.add(new Step(Building.PORTAL_MILITARY, level.barracks(), 18));
        order.add(new Step(Building.DARK_TOWER, level == AiLevel.HARD ? 2 : level == AiLevel.NORMAL ? 1 : 0, 20));
        order.add(new Step(Building.BASALT_SPRINGS, level == AiLevel.HARD ? 1 : 0, 21));       // v940: unlocks Magma Cube (hard AI only)
        order.add(new Step(Building.FORTRESS, level == AiLevel.EASY ? 0 : 1, 22));
        for (Step s : order) {
            if (s.count() <= 0 || vils.size() < s.minVillagers()) continue;
            Building b = s.b();
            if (civ != null && !civ.has(b.id)) continue;
            if (Techs.buildingAge(b.core) > age) continue;
            AreaKind req = Techs.requiredBuilding(b.core);
            if (req != null && have.getOrDefault(req.id, 0) <= 0) continue;
            boolean missing = false;
            for (AreaKind x : Techs.extraBuildings(b.core, civ == null ? "" : civ.id)) if (have.getOrDefault(x.id, 0) <= 0) missing = true;
            if (missing) continue;
            int count = have.getOrDefault(b.core.id, 0);
            for (ConstructionSiteBlockEntity cs : sites) if (cs.building() == b) count++;
            if (b == Building.PORTAL_MILITARY) {                                // Nether: Military Portal = a converted Basic Portal; a pending Basic Portal counts too
                count += have.getOrDefault(Building.PORTAL_BASIC.core.id, 0);
                for (ConstructionSiteBlockEntity cs : sites) if (cs.building() == Building.PORTAL_BASIC) count++;
                if (count >= s.count()) continue;
                if (place(server, lv, civ, Building.PORTAL_BASIC, home, 9, 30)) return;
                return;
            }
            if (count >= s.count()) continue;
            if (b == Building.STABLE && !trainsAnything(civ, AreaKind.STABLE) && have.getOrDefault(AreaKind.BLACKSMITH.id, 0) > 0) continue;  // Horde: the Stable makes no troops
            BlockPos near = home;
            int minR = 12, maxR = 34;
            if (b == Building.LUMBER_CAMP) { BlockPos w = farDeposit(lv, ResourceType.WOOD); if (w != null) { near = w; minR = 4; maxR = 14; } }
            if (b == Building.MINING_CAMP) {
                BlockPos g = farDeposit(lv, ResourceType.GOLD);
                if (g == null) continue;
                near = g; minR = 4; maxR = 12;
            }
            if (b == Building.PORTAL) {                                          // Nether Storehouse: first by forest, second by gold mine
                BlockPos d = farDeposit(lv, count == 0 ? ResourceType.WOOD : ResourceType.GOLD);
                if (d == null) continue;
                near = d; minR = 4; maxR = 12;
            }
            if (b == Building.MILL) { BlockPos f = AutoWork.nearestDeposit(lv, home, ResourceType.FOOD); if (f != null) { near = f; minR = 4; maxR = 12; } }
            if (place(server, lv, civ, b, near, minR, maxR)) return;             // one building per turn
            return;                                                             // not enough money / no spot: keep the order, wait for next turn
        }
    }

    /** v671 (Nether): a finished Basic Portal converts: first enough Military Portals for the population (needs extra wood), the rest Civilian Portals (+8 population instead of +4). */
    private void netherPortals(MinecraftServer server, ServerLevel lv, @Nullable Civ civ, List<OwnedBlockEntity> mine, int vils) {
        if (civ == null || !civ.has(Building.PORTAL_BASIC.id)) return;
        int military = 0;
        for (OwnedBlockEntity be : mine) if (be.getKind() == AreaKind.PORTAL_MILITARY) military++;
        int wantMil = vils < 9 ? 0 : vils < 18 ? 1 : level.barracks();
        for (OwnedBlockEntity be : mine) {
            if (be.getBuilding() != Building.PORTAL_BASIC) continue;
            Building to = military < wantMil ? Building.PORTAL_MILITARY : Building.PORTAL_BLUE;
            String err = com.aoe2mod.building.PortalTransform.apply(lv, be.getBlockPos(), id, to);
            if (err == null) { note("portal -> " + to.id); if (to == Building.PORTAL_MILITARY) military++; }
            return;                                                             // one portal per turn (short of wood: wait, don't switch to Civilian)
        }
    }

    private static boolean trainsAnything(@Nullable Civ civ, AreaKind k) {
        for (TrainRecipe r : TrainRecipe.forKind(k)) if ((civ == null || civ.has(r.id())) && !TrainRecipe.civBlocked(k, r.id(), civ == null ? "" : civ.id)) return true;
        return false;
    }

    /** Find a valid spot around `near` (ring minR..maxR), leaving 2-cell lanes around all buildings, pay and start the site. */
    boolean place(MinecraftServer server, ServerLevel lv, @Nullable Civ civ, Building b, BlockPos near, int minR, int maxR) {
        String key = b.id + "@" + near.asLong();
        long now = lv.getGameTime();
        if (now - placeFail.getOrDefault(key, -100000L) < 400L) return false;     // just failed to find: don't rescan at once
        if (civ != null && !civ.has(b.id)) return false;                          // v670: never build another faction's buildings
        int[] cost = BuildCost.of(b, civ == null ? "" : civ.id);
        if (!Economy.has(server, id, cost[0], cost[1], cost[2], cost[3])) return false;
        final String fv = com.aoe2mod.building.BuildingTemplate.variantOfCiv(civ);   // v751: Horde's own set
        Map<String, Integer> why = new HashMap<>();
        Rotation[] rots = {Rotation.NONE, Rotation.CLOCKWISE_90, Rotation.CLOCKWISE_180, Rotation.COUNTERCLOCKWISE_90};
        double a0 = rnd.nextDouble() * Math.PI * 2.0D;
        for (int r = minR; r <= maxR; r += 2) {
            int steps = Math.max(8, (int) (r * 1.2D));
            for (int k = 0; k < steps; k++) {
                double a = a0 + k * Math.PI * 2.0D / steps;
                int x = near.getX() + (int) Math.round(Math.cos(a) * r), z = near.getZ() + (int) Math.round(Math.sin(a) * r);
                if (!lv.hasChunkAt(new BlockPos(x, near.getY(), z))) { why.merge("chunk", 1, Integer::sum); continue; }
                if (home != null && b.core != com.aoe2mod.economy.AreaKind.TOWN_CENTER && Math.abs(x - home.getX()) < 9 && Math.abs(z - home.getZ()) < 9) { why.merge("yard", 1, Integer::sum); continue; }   // keep the yard before the Town Center clear
                int y = lv.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                Rotation rot = rots[Math.floorMod((int) Math.round((Math.atan2(home.getZ() - z, home.getX() - x) / (Math.PI / 2.0D))), 4)];
                for (int dy : com.aoe2mod.building.Building.sinks(b, fv) ? new int[]{-1, 0, 1} : new int[]{0, -1, 1}) {   // v837: a sinking building (RoN) wants its bottom layer in the ground
                    BlockPos origin = new BlockPos(x, y + dy, z);
                    if (!inside(BuildingPlacement.footprint(origin, b, fv, rot).inflate(1.0D, 0.0D, 1.0D))) { why.merge("limit", 1, Integer::sum); continue; }
                    String err = BuildingPlacement.check(lv, origin, b, fv, rot);
                    if (err != null) { why.merge(err, 1, Integer::sum); continue; }
                    if (com.aoe2mod.game.NetherZone.rule(server, civ, id, b, origin) != null) { why.merge("nether", 1, Integer::sum); continue; }   // v670: Nether builds only on Nether floor
                    if (AreaRegistry.overlapsBuilding(lv, BuildingPlacement.columnOf(BuildingPlacement.footprint(origin, b, fv, rot).inflate(2.0D, 0.0D, 2.0D), b))) { why.merge("lane", 1, Integer::sum); continue; }   // path
                    if (overlapsSite(lv, BuildingPlacement.columnOf(BuildingPlacement.footprint(origin, b, fv, rot).inflate(2.0D, 0.0D, 2.0D), b))) { why.merge("site", 1, Integer::sum); continue; }
                    if (oreIn(lv, BuildingPlacement.footprint(origin, b, fv, rot))) { why.merge("ore", 1, Integer::sum); continue; }     // v918: don't build over ore piles / gold deposits
                    if (treeNear(lv, BuildingPlacement.footprint(origin, b, fv, rot).inflate(1.0D, 0.0D, 1.0D))) { why.merge("tree", 1, Integer::sum); continue; }   // v614: the AI doesn't place buildings on / against trees (trunk or leaves)
                    if (!Economy.spend(server, id, cost[0], cost[1], cost[2], cost[3])) return false;
                    BuildingPlacement.fillBase(lv, origin, b, fv, rot);
                    lv.setBlock(origin, com.aoe2mod.registry.ModBlocks.CONSTRUCTION_SITE.get().defaultBlockState(), 3);
                    if (lv.getBlockEntity(origin) instanceof ConstructionSiteBlockEntity site) {
                        site.start(b, rot, id, true, Owners.color(server, id).ordinal());
                        site.setNeedBuilders(true);
                    }
                    note("place " + b.id);
                    return true;
                }
            }
        }
        placeFail.put(key, now);
        note("nospot " + b.id + " " + why);
        return false;
    }

    /** Trunk / leaves in the footprint (widened 1 cell, from 4 below the floor to the top) -> don't place here. */
    /** v918: ore (coal, iron, gold...) or a resource deposit in (or just below / above) the placement area: the AI picks another spot. */
    private static boolean oreIn(ServerLevel lv, AABB fp) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = (int) Math.floor(fp.minX); x < fp.maxX; x++)
            for (int z = (int) Math.floor(fp.minZ); z < fp.maxZ; z++)
                for (int y = (int) fp.minY - 3; y < fp.maxY + 1; y++) {
                    net.minecraft.world.level.block.state.BlockState s = lv.getBlockState(p.set(x, y, z));
                    if (com.aoe2mod.economy.GatherRates.isOre(s) || s.getBlock() instanceof com.aoe2mod.block.DepositBlock) return true;
                }
        return false;
    }

    private static boolean treeNear(ServerLevel lv, AABB fp) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = (int) Math.floor(fp.minX); x < fp.maxX; x++)
            for (int z = (int) Math.floor(fp.minZ); z < fp.maxZ; z++)
                for (int y = (int) fp.minY - 4; y < fp.maxY + 1; y++) {
                    net.minecraft.world.level.block.state.BlockState s = lv.getBlockState(p.set(x, y, z));
                    if (s.is(net.minecraft.tags.BlockTags.LOGS) || s.is(net.minecraft.tags.BlockTags.LEAVES)) return true;
                }
        return false;
    }

    private boolean overlapsSite(ServerLevel lv, AABB box) {
        for (ConstructionSiteBlockEntity s : AreaRegistry.activeSites(lv)) {
            Building b = s.building();
            if (b != null && BuildingPlacement.footprint(s.getBlockPos(), b, s.variant(), s.rotation()).intersects(box)) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ research
    private boolean savingForAge(MinecraftServer server, int villagers) {
        return false;                                  // v791: Age system removed, no more saving to age up
    }

    private void research(MinecraftServer server, @Nullable Civ civ, int age, Map<String, Integer> have, List<VillagerUnit> vils,
                          List<OwnedBlockEntity> mine, long secs, long now) {
        PlayerTechData td = PlayerTechData.get(server);
        if (now - lastResearch < level.researchGapSec() * 20L) return;
        // 2) normal techs: economy first, military after (Easy: economy only)
        Tech pick = null;
        int pickScore = Integer.MIN_VALUE;
        for (Tech t : Techs.ALL) {
            if (t.isAge() || t.isUpgrade() && !level.researchMilitary()) continue;
            if (civ != null && !civ.has(t.id())) continue;
            if (td.has(id, t.id()) || t.minAge() > age || t.requires() != null && !td.has(id, t.requires())) continue;
            if (have.getOrDefault(t.building().id, 0) <= 0) continue;
            boolean eco = isEco(t);
            if (!eco && !level.researchMilitary()) continue;
            int score = (eco ? 100 : 40) - (t.wood() + t.gold() + t.food()) / 20 + rnd.nextInt(10);
            if (score > pickScore) { pickScore = score; pick = t; }
        }
        if (pick == null) return;
        for (OwnedBlockEntity be : mine) {
            if (be.getKind() != pick.building()) continue;
            boolean busy = false;
            for (String q : be.getQueue()) if (QueueItems.isTech(q)) busy = true;
            if (busy) continue;
            if (be.enqueueFor(server, id, Techs.PREFIX + pick.id()) == null) { lastResearch = now; note("research " + pick.id()); return; }
        }
    }

    private static boolean isEco(Tech t) {
        AreaKind k = t.building();
        return k == AreaKind.LUMBER_CAMP || k == AreaKind.MINING_CAMP || k == AreaKind.MILL || k == AreaKind.TOWN_CENTER || k == AreaKind.MARKET
                || k == AreaKind.PORTAL || k == AreaKind.NETHER_HOUSE;                      // v671: Nether economy
    }

    // ------------------------------------------------------------------ Witch (The Horde)
    /** Train Witches up to the level for the difficulty (Witches go with the army, no longer drain gold). */
    private void witches(MinecraftServer server, ServerLevel lv, List<OwnedBlockEntity> mine, List<AoeUnitEntity> witches) {
        int want = level == AiLevel.EASY ? 3 : level == AiLevel.NORMAL ? 5 : 8;
        int queued = 0;
        OwnedBlockEntity hut = null;
        for (OwnedBlockEntity be : mine) if (be.getKind() == AreaKind.WITCH_HUT) { hut = be; for (String q : be.getQueue()) if (q.equals("witch")) queued++; }
        if (hut != null && witches.size() + queued < want && hut.getQueue().size() < 2 && hut.enqueueFor(server, id, "witch") == null) note("train witch");
    }

    // ------------------------------------------------------------------ military
    private void military(MinecraftServer server, ServerLevel lv, @Nullable Civ civ, int age, List<OwnedBlockEntity> mine,
                          List<AoeUnitEntity> army, long secs, int vilCount) {
        // rally point: in front of the Town Center, toward the map centre
        BlockPos rally = rallyPoint(lv);
        for (OwnedBlockEntity be : mine) {
            if (be.getKind() == AreaKind.TOWN_CENTER || !TrainRecipe.trains(be.getKind())) continue;
            if (be.getRally() == null || be.getRally().distSqr(rally) > 64.0D) be.setRally(rally);
        }
        // train
        int queued = 0;
        for (OwnedBlockEntity be : mine) if (be.getKind() != AreaKind.TOWN_CENTER) for (String q : be.getQueue()) if (!QueueItems.isTech(q)) queued++;
        boolean saving = savingForAge(server, vilCount) && age < 2;              // saving to age up: keep only a minimum army
        int cap = saving ? Math.min(level.maxArmy(), 4) : level.maxArmy();
        if (army.size() + queued < cap) {
            int siege = 0;
            Map<String, Integer> byTag = new HashMap<>();
            for (AoeUnitEntity u : army) { if (u.getUnit().isSiege()) siege++; for (String tg : u.getUnit().tags) byTag.merge(tg, 1, Integer::sum); }
            for (OwnedBlockEntity be : mine) {
                if (be.getKind() == AreaKind.TOWN_CENTER || be.getKind() == AreaKind.WITCH_HUT || be.getQueue().size() >= 2) continue;
                List<TrainRecipe> opts = new ArrayList<>();
                for (TrainRecipe r : TrainRecipe.forKind(be.getKind())) {
                    if (r.id().equals("villager") || r.id().equals("trade_cart")) continue;
                    if (civ != null && !civ.has(r.id()) || r.minAge() > age) continue;
                    if (TrainRecipe.civBlocked(be.getKind(), r.id(), civ == null ? "" : civ.id)) continue;
                    if (TrainRecipe.needsTech(be.getKind(), r.id(), PlayerTechData.get(server).techs(id))) continue;   // v671: locked units (Ghast, Wither Skeleton, Hoglin Rider, Spider Jockey)
                    if (TrainRecipe.needsBuilding(be.getKind(), r.id(), AreaRegistry.countByOwner(lv, id))) continue;      // v937: ranged troops need a Blacksmith
                    boolean isSiege = isSiegeId(r.id());
                    if (isSiege && siege >= level.maxSiege()) continue;
                    opts.add(r);
                }
                if (opts.isEmpty()) continue;
                TrainRecipe choice = null;
                double best = Double.MAX_VALUE;
                for (TrainRecipe r : opts) {                                       // at least in groups: a mixed army
                    double w = weight(r.id());
                    double score = (byTag.getOrDefault(mainTag(r.id()), 0) + 1) / w + rnd.nextDouble() * 0.3D;
                    if (score < best) { best = score; choice = r; }
                }
                if (choice != null && be.enqueueFor(server, id, choice.id()) == null) {
                    byTag.merge(mainTag(choice.id()), 1, Integer::sum);
                    note("train " + choice.id());
                }
            }
        }
        // defence: enemy near home -> idle troops go fight
        LivingEntity threat = threatNear(lv);
        attackers.removeIf(u -> !(lv.getEntity(u) instanceof AoeUnitEntity a) || !a.isAlive());
        if (threat != null) {
            for (AoeUnitEntity u : army) {
                if (attackers.contains(u.getUUID()) && attackTarget != null) continue;
                if (u.getTarget() != null && u.getTarget().isAlive()) continue;
                if (u.getUnit().tags.contains("monk")) continue;
                u.setRally(null);
                u.setSiegeTarget(null);
                u.setStance(UnitStance.AGGRESSIVE);
                u.setCommand(UnitCommand.WANDER);
                u.setTarget(threat);
            }
        }
        // attack in waves
        if (attackTarget != null) {
            OwnedBlockEntity tb = BuildingHealth.at(lv, attackTarget);
            if (tb == null || tb.isRemoved() || !BuildingHealth.isBuilding(tb)) attackTarget = null;
        }
        if (attackTarget == null && !attackers.isEmpty()) {
            BlockPos next = enemyTarget(lv, centroid(lv, attackers));
            if (next != null && attackers.size() >= 3) { attackTarget = next; sendAttack(lv); }
            else { retreat(lv, rally); }
        } else if (attackTarget != null) {
            if (attackers.size() < Math.max(2, (level.attackSize() + wave * level.attackGrow()) / 4)) { retreat(lv, rally); return; }
            pressAttack(lv);
        }
        int want = level.attackSize() + wave * level.attackGrow();
        if (thinks % 20 == 1) note("army " + army.size() + "/" + want + " secs " + secs + " threat " + (threat != null) + " target " + enemyTarget(lv, home));
        if (attackTarget == null && secs >= level.firstAttackSec() && threat == null) {
            List<AoeUnitEntity> ready = new ArrayList<>();
            for (AoeUnitEntity u : army) if (!attackers.contains(u.getUUID()) && !u.getUnit().tags.contains("monk")) ready.add(u);
            if (ready.size() >= want) {
                BlockPos tgt = enemyTarget(lv, home);
                if (tgt != null) {
                    for (AoeUnitEntity u : ready) attackers.add(u.getUUID());
                    for (AoeUnitEntity u : army) if (u.getUnit().tags.contains("monk") && attackers.size() < want + 2) attackers.add(u.getUUID());
                    attackTarget = tgt;
                    wave++;
                    note("attack wave " + wave + " -> " + tgt.toShortString() + " with " + attackers.size());
                    sendAttack(lv);
                }
            }
        }
    }

    private static boolean isSiegeId(String id) {
        try { return com.aoe2mod.unit.UnitType.byId(id).isSiege() || com.aoe2mod.unit.UnitType.byId(id).tags.contains("golem"); }
        catch (IllegalArgumentException e) { return false; }
    }

    private static String mainTag(String id) {
        try {
            var t = com.aoe2mod.unit.UnitType.byId(id);
            for (String g : new String[]{"siege", "golem", "monk", "cavalry", "cavalry_archer", "foot_archer", "cannoneer", "infantry"}) if (t.tags.contains(g)) return g;
            return t.tags.isEmpty() ? id : t.tags.iterator().next();
        } catch (IllegalArgumentException e) { return id; }
    }

    private static double weight(String id) {
        return switch (mainTag(id)) {
            case "infantry" -> 3.0D;
            case "foot_archer", "cannoneer" -> 3.0D;
            case "cavalry", "cavalry_archer" -> 2.0D;
            case "monk" -> 0.5D;
            default -> 1.0D;
        };
    }

    private BlockPos rallyPoint(ServerLevel lv) {
        BlockPos c = lv.getSharedSpawnPos();
        double dx = c.getX() - home.getX(), dz = c.getZ() - home.getZ();
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0D) { dx = 0; dz = 1; len = 1; }
        int x = home.getX() + (int) Math.round(dx / len * 14.0D), z = home.getZ() + (int) Math.round(dz / len * 14.0D);
        AABB lim = LIMITS.get(id);
        if (lim != null) { x = (int) Math.max(lim.minX + 3, Math.min(lim.maxX - 3, x)); z = (int) Math.max(lim.minZ + 3, Math.min(lim.maxZ - 3, z)); }
        return new BlockPos(x, lv.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    @Nullable
    private LivingEntity threatNear(ServerLevel lv) {
        double r = level.defendRadius();
        DiplomacyData dip = DiplomacyData.get(lv.getServer());
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        for (LivingEntity e : lv.getEntitiesOfClass(LivingEntity.class, new AABB(home).inflate(r, 24.0D, r), x -> x.isAlive())) {
            UUID o = DiplomacyData.ownerOf(e);
            if (o == null || o.equals(id) || dip.stance(id, o) != Stance.ENEMY) continue;
            if (e instanceof Player p && (p.isSpectator() || p.isCreative())) continue;
            double d = e.distanceToSqr(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D);
            if (d < bd) { bd = d; best = e; }
        }
        return best;
    }

    /** The enemy building nearest `from` (military buildings / Town Center preferred). */
    @Nullable
    private BlockPos enemyTarget(ServerLevel lv, BlockPos from) {
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (OwnedBlockEntity be : AreaRegistry.all(lv)) {
            if (!BuildingHealth.isBuilding(be) || be.getOwner() == null || !BuildingHealth.isEnemy(lv, id, be) || !inside(be.getBlockPos())) continue;
            double d = be.getBlockPos().distSqr(from);
            if (!DefeatData.isKeyKind(be.getKind())) d *= 1.4D;
            if (d < bd) { bd = d; best = be.getBlockPos(); }
        }
        return best;
    }

    private BlockPos centroid(ServerLevel lv, List<UUID> ids) {
        double x = 0, z = 0;
        int n = 0;
        for (UUID u : ids) if (lv.getEntity(u) instanceof AoeUnitEntity a) { x += a.getX(); z += a.getZ(); n++; }
        return n == 0 ? home : BlockPos.containing(x / n, home.getY(), z / n);
    }

    private List<AoeUnitEntity> attackUnits(ServerLevel lv) {
        List<AoeUnitEntity> out = new ArrayList<>();
        for (UUID u : attackers) if (lv.getEntity(u) instanceof AoeUnitEntity a && a.isAlive()) out.add(a);
        return out;
    }

    /** March to a staging point ~18 cells from the target in formation. */
    private void sendAttack(ServerLevel lv) {
        List<AoeUnitEntity> us = attackUnits(lv);
        if (us.isEmpty() || attackTarget == null) return;
        BlockPos c = centroid(lv, attackers);
        double dx = attackTarget.getX() - c.getX(), dz = attackTarget.getZ() - c.getZ();
        double len = Math.max(1.0D, Math.sqrt(dx * dx + dz * dz));
        double stop = Math.min(18.0D, len * 0.5D);
        Vec3 stage = new Vec3(attackTarget.getX() - dx / len * stop, 0, attackTarget.getZ() - dz / len * stop);
        for (AoeUnitEntity u : us) u.setStance(UnitStance.AGGRESSIVE);
        Formation.move(lv, us, stage);
    }

    /** Arrived: troops able to hit buildings attack the target; the rest fight nearby enemies (Aggressive), idle ones close on buildings. */
    private void pressAttack(ServerLevel lv) {
        List<AoeUnitEntity> us = attackUnits(lv);
        OwnedBlockEntity tb = BuildingHealth.at(lv, attackTarget);
        if (tb == null) return;
        Vec3 core = Vec3.atCenterOf(attackTarget);
        List<AoeUnitEntity> close = new ArrayList<>(), far = new ArrayList<>();
        for (AoeUnitEntity u : us) {
            if (u.getTarget() != null && u.getTarget().isAlive()) continue;      // fighting: leave alone
            boolean moving = u.getCommand() == UnitCommand.MOVE;
            if (u.position().distanceToSqr(core) < 30.0D * 30.0D) close.add(u);
            else if (!moving) far.add(u);
        }
        if (!far.isEmpty()) Formation.move(lv, far, core);
        int i = 0;
        for (AoeUnitEntity u : close) {
            if (u.getUnit().tags.contains("monk")) continue;
            if (u.getUnit().isSiege() || com.aoe2mod.entity.goal.UnitBuildingAttackGoal.canAttackBuildings(u)) {
                u.setRally(null);
                u.setTarget(null);
                u.setCommand(UnitCommand.WANDER);
                u.setSiegeTarget(attackTarget);
            } else if (u.getCommand() != UnitCommand.MOVE) {
                Vec3 cp = BuildingHealth.closestPoint(tb, u.position());
                Vec3 away = u.position().subtract(cp);
                away = away.lengthSqr() < 1.0E-4D ? new Vec3(0, 0, -1) : away.normalize();
                double ang = (i++ - close.size() / 2.0D) * 0.35D;                   // spread around the building faces, not bunched
                Vec3 side = new Vec3(away.x * Math.cos(ang) - away.z * Math.sin(ang), 0, away.x * Math.sin(ang) + away.z * Math.cos(ang));
                BlockPos at = BlockPos.containing(cp.add(side.scale(3.0D)));
                u.orderMove(new BlockPos(at.getX(), lv.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()), at.getZ()));
            }
        }
    }

    private void retreat(ServerLevel lv, BlockPos rally) {
        List<AoeUnitEntity> us = attackUnits(lv);
        attackers.clear();
        attackTarget = null;
        if (!us.isEmpty()) { Formation.move(lv, us, Vec3.atCenterOf(rally)); note("retreat " + us.size()); }
    }

    // ------------------------------------------------------------------ cho test
    public int wave() { return wave; }

    @Nullable public BlockPos attackTarget() { return attackTarget; }

    public Set<UUID> attackers() { return new HashSet<>(attackers); }

    /** Think now (GameTest). */
    public static AiBrain thinkNow(MinecraftServer server, UUID id) {
        AiPlayers.Entry e = AiPlayers.entry(server, id);
        if (e == null) return null;
        AiBrain b = BRAINS.computeIfAbsent(id, k -> new AiBrain(e));
        b.level = AiLevel.of(e.level);
        b.think(server);
        return b;
    }

    /** GameTest: pretend `secs` seconds have passed since the AI started (to test attacks / aging up without waiting). */
    public void ageBy(long secs) { born -= secs * 20L; }

    public static Entity entity(ServerLevel lv, UUID u) { return lv.getEntity(u); }
}

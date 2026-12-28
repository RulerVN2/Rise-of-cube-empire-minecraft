package com.aoe2mod.entity.goal;

import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.economy.FarmPlots;
import com.aoe2mod.economy.GatherRates;
import net.minecraft.world.level.block.CropBlock;
import com.aoe2mod.economy.Profession;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.block.DepositBlock;
import com.aoe2mod.economy.DepositKind;
import com.aoe2mod.entity.GameKind;
import com.aoe2mod.entity.WildGameEntity;
import com.aoe2mod.event.LivestockEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;

import java.util.EnumSet;
import java.util.UUID;

/**
 * Work cycle: find the owner's matching Work Area → find harvestable blocks around → break/harvest,
 * carry resources → when full (or out of work) return to the nearest Drop-off and add to the owner's balance.
 */
public class VillagerGatherGoal extends Goal {
    private static final int WORK_RADIUS = 10;
    private static final double AREA_SEARCH = 64.0D;
    private static final double DROP_SEARCH = 128.0D;
    private static final int WORK_TICKS = 24;

    private enum Phase { GATHER, DELIVER }

    private final VillagerUnit villager;
    private Phase phase = Phase.GATHER;
    private BlockPos target;
    private int workTicks;
    private int repath;
    private int searchCooldown;
    private LivingEntity prey;
    private int attackCooldown;
    private int fleeTicks;
    private int stuckTicks;
    private final Map<BlockPos, Long> blacklist = new HashMap<>();
    private BlockPos crackPos;                 // block showing crack marks (breaking effect)

    public VillagerGatherGoal(VillagerUnit villager) {
        this.villager = villager;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!villager.getOwnerUUID().isPresent() || villager.getBuildSite() != null) return false;
        if (villager.getProfession() != Profession.IDLE) return true;
        // work finished (resource out, building done, set idle) while carrying: go to the nearest drop-off like AoE2
        return villager.getCarried() > 0 && !villager.manualMove && villager.getFarmOrder() == null && villager.getNavigation().isDone();
    }

    @Override
    public boolean canContinueToUse() {
        if (!villager.getOwnerUUID().isPresent() || villager.getBuildSite() != null) return false;
        if (villager.getProfession() != Profession.IDLE) return true;
        return villager.getCarried() > 0 && !villager.manualMove && villager.getFarmOrder() == null;
    }

    @Override
    public void stop() {
        tendCenter = null;
        clearCrack();
        target = null;
        prey = null;
        workTicks = 0;
        villager.setActivity(VillagerUnit.ACT_IDLE, 0);      // don't stop the path: the player's new move order just set one, stopping here would freeze them
    }

    @Override
    public void tick() {
        Profession job = villager.getProfession();
        UUID owner = villager.getOwnerUUID().orElse(null);
        if (owner == null) return;
        if (job.resource == null) {                                   // idle but carrying: just deposit
            if (villager.getCarried() > 0) { phase = Phase.DELIVER; deliver(owner); }
            return;
        }

        if (villager.forceDeliver) { villager.forceDeliver = false; if (villager.getCarried() > 0) { phase = Phase.DELIVER; prey = null; target = null; clearCrack(); workTicks = 0; } }
        if (villager.getCarried() >= villager.carryCapacity()) phase = Phase.DELIVER;
        villager.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);      // villagers stand on the bank, don't wade (even fishing)
        if (phase == Phase.DELIVER) {
            deliver(owner);
        } else if (job == Profession.HUNTER) {
            hunt(owner);
        } else {
            gather(job, owner);
        }
    }

    // ------------------------------------------------------------------ gathering
    /** v680 (like RoN "not targeted by another nearby worker"): the block each worker targets, so others pick another instead of crowding one and jamming. */
    private static final java.util.Map<VillagerUnit, BlockPos> CLAIMS = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private boolean ignoreClaims;
    private net.minecraft.world.phys.Vec3 lastPos0;
    private int stillTicks;

    private int claimsOn(BlockPos pos) {
        int n = 0;
        synchronized (CLAIMS) {
            for (var e : CLAIMS.entrySet()) if (e.getKey() != villager && pos.equals(e.getValue()) && e.getKey().isAlive()) n++;
        }
        return n;
    }

    private void gather(Profession job, UUID owner) {
        gather0(job, owner);
        if (target == null) CLAIMS.remove(villager); else CLAIMS.put(villager, target);
    }

    private BlockPos findFree(BlockPos area, Profession job, int radius) {
        ignoreClaims = false;
        BlockPos r = findResource(area, job, radius);
        if (r == null) { ignoreClaims = true; r = findResource(area, job, radius); ignoreClaims = false; }   // no free block: accept sharing rather than idle
        return r;
    }

    private void gather0(Profession job, UUID owner) {
        if (target != null && !isValid(target, job)) { clearCrack(); target = null; workTicks = 0; }
        if (target == null) {
            if (job == Profession.FARMER && tendCenter != null) {                // tending wheat: keep working, don't wait for the search tick
                if (tend(tendCenter, tendRadius)) return;
                tendCenter = null;
                searchCooldown = 0;
            }
            if (--searchCooldown > 0) return;
            searchCooldown = 30;
            BlockPos plot = job == Profession.FARMER ? villager.getFarmPlot() : null;
            BlockPos area = plot != null ? plot : villager.getWorkSite() != null ? villager.getWorkSite()
                    : AreaRegistry.nearest(villager.level(), villager.blockPosition(), job.area, owner, AREA_SEARCH);
            if (area == null) {                       // no Work Area: if carrying, go deposit
                idleLog(job, "no Work Area in " + AREA_SEARCH + " block");
                if (villager.getCarried() > 0) phase = Phase.DELIVER;
                return;
            }
            target = null;
            if (plot == null && job != Profession.FARMER && job != Profession.FISHER && villager.blockPosition().distSqr(area) > 36.0D)
                target = findFree(villager.blockPosition(), job, 8);              // v924 (like RoN: nearest block to the PERSON, not around the work area): standing far from the area, chop the tree beside them, don't walk past it to the area's middle
            if (target == null) target = findFree(area, job, plot != null ? FarmPlots.HALF + 1 : WORK_RADIUS);
            if (target == null && plot == null && job != Profession.FARMER) {      // v614 (like RoN): resources around the work area exhausted: search for the nearest same block, widening
                target = findFree(villager.blockPosition(), job, 20);
                if (target == null) target = findFree(area, job, 32);
                failedSearches = target == null ? Math.min(failedSearches + 1, 8) : 0;       // v700 (like RoN MAX_FAILED_SEARCHES): search less often when nothing is found, to avoid lag
                searchCooldown = target == null ? 60 + 30 * failedSearches : 30;
            }
            if (target == null) {
                idleLog(job, "no resources left in " + (plot != null ? FarmPlots.HALF + 1 : WORK_RADIUS) + " block quanh " + area + " (temporarily banned: " + blacklist.size() + " blocks)");
                if (villager.getCarried() > 0) { phase = Phase.DELIVER; return; }   // out of work here (or wheat not ripe): deposit what is carried first
                if (job == Profession.FARMER) {                    // own farm or clicked farm: tend young wheat until ripe
                    tendCenter = plot != null ? plot : area;
                    tendRadius = plot != null ? FarmPlots.HALF : 4;
                    if (tend(tendCenter, tendRadius)) return;
                    tendCenter = null;
                }
                return;
            }
        }
        double distSq = villager.distanceToSqr(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        double reach = 25.0D;   // v917: like RoN, every job works within 5 blocks (each villager has own standing cell so no crowding)
           // v321: miners stand against gold / stone deposits (2.5 blocks)   // like RoN: work within 5 blocks around the block (standing outside a forest's canopy)
        if (distSq > reach) {
            moveNear(target);
            workTicks = 0;
            villager.setActivity(VillagerUnit.ACT_MOVING, 0);
            if (lastPos0 != null && villager.position().distanceToSqr(lastPos0) < 0.01D) {
                if (++stillTicks > 80) {                             // v680: still ~4 s without arriving (crowded / stuck): skip this block for a while, pick another (like RoN ticksStationaryWithTarget)
                    blacklist.put(target, villager.level().getGameTime() + 300L);
                    clearCrack(); target = null; stillTicks = 0; workTicks = 0; searchCooldown = 0;
                    return;
                }
            } else stillTicks = 0;
            lastPos0 = villager.position();
            if (villager.getNavigation().isDone() && ++stuckTicks > 40) {   // unreachable (e.g. fish too far from shore): skip for a while
                blacklist.put(target, villager.level().getGameTime() + 600L);
                com.mojang.logging.LogUtils.getLogger().info("[aoe2 v675] villager #{} ({}) cannot reach {} ({}) from {}: skipping for 30 seconds", villager.getId(), job, target, villager.level().getBlockState(target).getBlock(), villager.blockPosition());
                clearCrack();
                target = null;
                stuckTicks = 0;
            }
            return;
        }
        stuckTicks = 0;
        villager.getNavigation().stop();
        villager.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        if (workTicks == 0) arriveEffect(job, target);
        ++workTicks;
        final int need = Math.max(6, (int) Math.round(GatherRates.workTicks(villager.level().getBlockState(target)) / villager.gatherMult(job)));   // v793: time by block type (RoN pace)   // economy techs shorten it
        villager.setActivity(VillagerUnit.ACT_WORKING, Math.min(100, workTicks * 100 / need));
        villager.setWorkBlock(target);
        if (workTicks % 8 == 0) {
            villager.swing(InteractionHand.MAIN_HAND);
            workEffect(job, target, workTicks / 8);
        }
        if (job != Profession.FISHER && job != Profession.FARMER && villager.level() instanceof ServerLevel sl) {
            crackPos = target;                                   // crack grows as if breaking the block
            sl.destroyBlockProgress(villager.getId(), target, Math.min(9, workTicks * 10 / need));
        }
        if (workTicks >= need) {
            clearCrack();
            BlockState before = villager.level().getBlockState(target);
            harvest(target);
            finishEffect(job, target, before);
            target = null;
            workTicks = 0;
            searchCooldown = 0;                               // v672: find the next block at once, no 1.5 s pause after each
        }
    }

    private void clearCrack() {
        if (crackPos != null && villager.level() instanceof ServerLevel sl) sl.destroyBlockProgress(villager.getId(), crackPos, -1);
        crackPos = null;
    }

    private static final net.minecraft.world.level.block.state.BlockState PLANKS = net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState();

    /** Just arrived at work: a small dust puff underfoot (and drop a float when fishing). */
    private void arriveEffect(Profession job, BlockPos pos) {
        if (!(villager.level() instanceof ServerLevel sl)) return;
        sl.sendParticles(ParticleTypes.POOF, villager.getX(), villager.getY() + 0.1, villager.getZ(), 3, 0.2, 0.0, 0.2, 0.01);
        if (job == Profession.FISHER) {
            sl.playSound(null, villager.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL, 0.6F, 1.0F);
            sl.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 10, 0.3, 0.05, 0.3, 0.1);
        }
    }

    /** Leaf block on top of the trunk (to drop leaves when chopping), or null. */
    private BlockState leavesAbove(BlockPos pos) {
        for (int dy = 1; dy <= 9; dy++) {
            BlockState st = villager.level().getBlockState(pos.above(dy));
            if (st.is(net.minecraft.tags.BlockTags.LEAVES)) return st;
        }
        return null;
    }

    /** Sound + particles each work beat (hit = beats since start): chopping, mining stone/gold, hoeing/picking, fishing. */
    private void workEffect(Profession job, BlockPos pos, int hit) {
        if (!(villager.level() instanceof ServerLevel sl)) return;
        BlockState st = sl.getBlockState(pos);
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
        float pitch = 0.85F + sl.random.nextFloat() * 0.3F;
        // impact point: nudged toward the villager so particles fly toward them
        double hx = x + (villager.getX() - x) * 0.45, hz = z + (villager.getZ() - z) * 0.45;
        if (GatherRates.isForage(st)) {                                                         // v323: pumpkins / melons = berry patch: picked, rind flies
            sl.playSound(null, pos, hit % 2 == 0 ? SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES : SoundEvents.SWEET_BERRY_BUSH_BREAK, SoundSource.NEUTRAL, 0.7F, pitch);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), x, y + 0.3, z, 7, 0.45, 0.3, 0.45, 0.05);
            if (hit % 2 == 0) sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 0.8, z, 2, 0.4, 0.3, 0.4, 0.0);
            return;
        }
        if (st.getBlock() instanceof DepositBlock dep && dep.kind == DepositKind.BERRIES) {     // picking berries: rustling leaves, berries flying, happy sparkles
            sl.playSound(null, pos, hit % 2 == 0 ? SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES : SoundEvents.SWEET_BERRY_BUSH_BREAK, SoundSource.NEUTRAL, 0.7F, pitch);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH.defaultBlockState()), x, y + 0.3, z, 7, 0.45, 0.3, 0.45, 0.05);
            sl.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SWEET_BERRIES)),
                    hx, y + 0.4, hz, 4, 0.25, 0.25, 0.25, 0.08);
            if (hit % 2 == 0) sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 0.8, z, 2, 0.4, 0.3, 0.4, 0.0);
            return;
        }
        switch (job) {
            case LUMBERJACK -> {
                sl.playSound(null, pos, st.getSoundType().getHitSound(), SoundSource.NEUTRAL, 0.9F, pitch);
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), hx, y, hz, 7, 0.18, 0.25, 0.18, 0.06);
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), x, y + 0.9, z, 2, 0.15, 0.1, 0.15, 0.0);
                BlockState leaves = leavesAbove(pos);
                if (leaves != null && hit % 2 == 0) {                // shake the tree: leaves fall from the canopy
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, leaves), x, pos.getY() + 4.5, z, 8, 1.2, 0.8, 1.2, 0.0);
                    sl.playSound(null, pos, SoundEvents.GRASS_BREAK, SoundSource.NEUTRAL, 0.35F, 1.3F);
                }
            }
            case GOLD_MINER, STONE_MINER -> {
                boolean gold = job == Profession.GOLD_MINER;
                sl.playSound(null, pos, st.getSoundType().getHitSound(), SoundSource.NEUTRAL, 1.0F, pitch);
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), hx, y, hz, 7, 0.2, 0.25, 0.2, 0.06);
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, hx, y, hz, 4, 0.2, 0.2, 0.2, 0.15);
                if (gold) {
                    sl.sendParticles(ParticleTypes.WAX_ON, x, y + 0.2, z, 4, 0.35, 0.3, 0.35, 0.0);
                    sl.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.25F, 1.6F);
                }
                if (hit % 3 == 0) sl.sendParticles(ParticleTypes.CLOUD, hx, y - 0.3, hz, 3, 0.25, 0.05, 0.25, 0.01);
            }
            case FARMER -> {                                          // tilling, sprinkling, rustling wheat: gentle, natural
                BlockState soil = sl.getBlockState(pos.below());
                if (soil.isAir()) soil = net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState();
                if (hit % 2 == 0) {
                    sl.playSound(null, pos, SoundEvents.HOE_TILL, SoundSource.NEUTRAL, 0.55F, pitch);
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, soil), hx, pos.getY() + 0.1, hz, 6, 0.18, 0.05, 0.18, 0.04);        // soil flies where the hoe lands
                    sl.sendParticles(ParticleTypes.POOF, hx, pos.getY() + 0.05, hz, 1, 0.12, 0.0, 0.12, 0.005);
                } else {
                    sl.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.NEUTRAL, 0.4F, pitch + 0.2F);
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), x, y, z, 4, 0.22, 0.12, 0.22, 0.02);                          // wheat leaves shake
                    sl.sendParticles(ParticleTypes.COMPOSTER, x, y + 0.3, z, 2, 0.25, 0.15, 0.25, 0.0);
                    sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 0.5, z, 1, 0.25, 0.15, 0.25, 0.0);
                }
            }
            case FISHER -> {
                sl.playSound(null, pos, hit % 2 == 0 ? SoundEvents.FISHING_BOBBER_SPLASH : SoundEvents.PLAYER_SPLASH, SoundSource.NEUTRAL, 0.4F, pitch);
                sl.sendParticles(ParticleTypes.FISHING, x, y + 0.3, z, 5, 0.4, 0.1, 0.4, 0.02);
                sl.sendParticles(ParticleTypes.BUBBLE, x, y, z, 3, 0.3, 0.1, 0.3, 0.02);
                if (hit % 3 == 0) sl.sendParticles(ParticleTypes.SPLASH, x, y + 0.6, z, 8, 0.25, 0.1, 0.25, 0.15);
            }
            default -> { }
        }
    }

    /** A harvest finished: block break sound, big particles, the drop flies toward the villager. */
    private void finishEffect(Profession job, BlockPos pos, BlockState before) {
        if (!(villager.level() instanceof ServerLevel sl)) return;
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
        if (job == Profession.FISHER) {
            sl.playSound(null, pos, SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL, 0.7F, 1.0F);
            sl.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COD)),
                    x, y + 0.6, z, 6, 0.2, 0.3, 0.2, 0.12);
            return;
        }
        sl.playSound(null, pos, before.getSoundType().getBreakSound(), SoundSource.NEUTRAL, 1.0F, 0.9F);
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, before), x, y, z, 16, 0.35, 0.35, 0.35, 0.08);
        net.minecraft.world.item.Item drop = switch (job) {
            case LUMBERJACK -> net.minecraft.world.item.Items.OAK_LOG;
            case GOLD_MINER -> net.minecraft.world.item.Items.RAW_GOLD;
            case STONE_MINER -> net.minecraft.world.item.Items.COBBLESTONE;
            default -> net.minecraft.world.item.Items.WHEAT;
        };
        sl.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(drop)),
                x, y + 0.2, z, 5, 0.15, 0.2, 0.15, 0.1);
        if (job == Profession.FARMER) {                            // harvest done: a sheaf flies up, grains flutter
            sl.sendParticles(ParticleTypes.COMPOSTER, x, y + 0.3, z, 6, 0.3, 0.3, 0.3, 0.0);
            sl.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WHEAT_SEEDS)),
                    x, y + 0.2, z, 5, 0.25, 0.1, 0.25, 0.08);
            sl.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.NEUTRAL, 0.8F, 1.0F);
        }
        if (job == Profession.LUMBERJACK) {                        // tree "falls": leaves drop
            BlockState leaves = leavesAbove(pos);
            if (leaves != null) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, leaves), x, pos.getY() + 4.0, z, 24, 1.5, 1.0, 1.5, 0.0);
        }
    }

    private boolean isValid(BlockPos pos, Profession job) {
        BlockState state = villager.level().getBlockState(pos);
        GatherRates.Gain g = GatherRates.forBlock(state);
        if (g == null || g.type() != job.resource) return false;
        boolean ore = GatherRates.isOre(state);
        if (ore ? AreaRegistry.isInsideBuildingStrict(villager.level(), pos) : AreaRegistry.isInsideBuilding(villager.level(), pos)) return false;       // the wood / stone of buildings (Lumber Camp...) is not a resource
        boolean fish = state.getBlock() instanceof DepositBlock d && d.kind == DepositKind.FISH;
        if (job == Profession.FISHER) return fish;
        if (job == Profession.FARMER) return !fish;
        if (g.type() == ResourceType.GOLD && !(state.getBlock() instanceof DepositBlock) && !exposed(pos)) return false;   // v672: ore (coal, iron, diamond...) buried with no access: skip, no wandering
        return true;
    }

    /** Ore needs at least one open face (not enclosed by solid blocks) for villagers to stand and mine it. */
    private boolean exposed(BlockPos pos) {
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            BlockPos n = pos.relative(d);
            if (!villager.level().getBlockState(n).isSolidRender(villager.level(), n)) return true;
        }
        return false;
    }

    /** Nearest harvestable block to the Villager within WORK_RADIUS around the Work Area block. */
    private BlockPos findResource(BlockPos area, Profession job, int radius) {
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -4; dy <= 8; dy++) {
                    p.set(area.getX() + dx, area.getY() + dy, area.getZ() + dz);
                    if (!isValid(p, job)) continue;
                    Long until = blacklist.get(p);
                    if (until != null && until > villager.level().getGameTime()) continue;
                    if (!ignoreClaims && claimsOn(p) >= (villager.level().getBlockState(p).getBlock() instanceof DepositBlock ? 2 : 1)) continue;   // v680: one worker per block (gold deposits 2)
                    double d = p.distSqr(villager.blockPosition());
                    if (d < bestD) {
                        if ((job.resource == ResourceType.WOOD || (job.resource == ResourceType.GOLD || job.resource == ResourceType.STONE) && !(villager.level().getBlockState(p).getBlock() instanceof DepositBlock)) && !hasStandSpot(p)) continue;
                        bestD = d;
                        best = p.immutable();
                    }
                }
            }
        }
        return best;
    }

    private int failedSearches;

    /** v700 (like RoN hasReachableStandSpot): wood / ore must have a standing spot (solid floor, 2 clear) within reach; drops logs hanging high in the canopy. */
    private boolean hasStandSpot(BlockPos pos) {
        var lv = villager.level();
        boolean open = false;                                                                  // v711: skip fully buried logs (log: spruce_log underground)
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            BlockPos n = pos.relative(d);
            if (lv.getBlockState(n).getCollisionShape(lv, n).isEmpty()) { open = true; break; }
        }
        if (!open) return false;
        BlockPos.MutableBlockPos f = new BlockPos.MutableBlockPos();
        for (int dy = -3; dy <= 1; dy++)
            for (int dx = -3; dx <= 3; dx++)
                for (int dz = -3; dz <= 3; dz++) {
                    f.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (!lv.getBlockState(f).getCollisionShape(lv, f).isEmpty()) continue;
                    BlockPos below = f.below(), head = f.above();
                    if (lv.getBlockState(below).getCollisionShape(lv, below).isEmpty()) continue;
                    if (lv.getBlockState(below).is(net.minecraft.tags.BlockTags.LEAVES)) continue;                    // v711: standing on canopy leaves doesn't count (log showed workers unable to reach logs 7 blocks up)
                    if (!lv.getBlockState(head).getCollisionShape(lv, head).isEmpty()) continue;
                    return true;
                }
        return false;
    }

    private int tendTicks;
    private BlockPos tendCenter;
    private int tendRadius;

    /** A farmer with own farm: goes to unripe wheat and tends it (every 2 s the wheat grows a stage). */
    private boolean tend(BlockPos plot, int radius) {
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    p.set(plot.getX() + dx, plot.getY() + dy, plot.getZ() + dz);
                    BlockState st = villager.level().getBlockState(p);
                    if (st.getBlock() instanceof com.aoe2mod.block.FieldCropBlock c) {
                        if (c.isMaxAge(st)) { if (!AreaRegistry.isInsideBuilding(villager.level(), p)) return false; continue; }   // ripe wheat: stop tending, go reap
                        double d = p.distSqr(villager.blockPosition());
                        if (d < bestD) { bestD = d; best = p.immutable(); }
                    }
                }
            }
        }
        if (best == null) return false;
        if (bestD > 6.0D) {
            moveNear(best);
            tendTicks = 0;
            return true;
        }
        villager.getNavigation().stop();
        villager.getLookControl().setLookAt(best.getX() + 0.5, best.getY() + 0.3, best.getZ() + 0.5);
        villager.setActivity(VillagerUnit.ACT_WORKING, Math.min(100, tendTicks * 5));      // shown working (before it looked like standing still)
        villager.setWorkBlock(best);
        ++tendTicks;
        if (tendTicks % 8 == 4) {
            villager.swing(InteractionHand.MAIN_HAND);
            workEffect(Profession.FARMER, best, tendTicks / 10);
        }
        if (tendTicks >= 20) {                                     // wheat grows a stage every second
            tendTicks = 0;
            BlockState st = villager.level().getBlockState(best);
            if (st.getBlock() instanceof CropBlock c) {
                villager.level().setBlock(best, c.getStateForAge(Math.min(c.getMaxAge(), c.getAge(st) + 1)), 3);
                if (villager.level() instanceof net.minecraft.server.level.ServerLevel sl)
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, best.getX() + 0.5, best.getY() + 0.4, best.getZ() + 0.5, 4, 0.2, 0.1, 0.2, 0.0);
            }
        }
        return true;
    }

    private void harvest(BlockPos pos) {
        if (AreaRegistry.isInsideBuilding(villager.level(), pos)) return;                  // last guard: never break a building's blocks
        GatherRates.Gain gain = GatherRates.harvest(villager.level(), pos);
        if (gain != null) villager.addCarried(gain.type(), gain.amount());
    }

    // ------------------------------------------------------------------ hunting
    private void hunt(UUID owner) {
        if (fleeTicks > 0) {                                   // wounded: run back to the hunting area
            fleeTicks--;
            BlockPos area = villager.getWorkSite() != null ? villager.getWorkSite()
                    : AreaRegistry.nearest(villager.level(), villager.blockPosition(), AreaKind.HUNT, owner, AREA_SEARCH);
            if (area != null) moveNear(area);
            return;
        }
        if (prey != null && (!prey.isAlive() || prey.isRemoved() || !huntable(prey, owner))) prey = null;
        if (villager.getHealth() < 9.0F && prey instanceof WildGameEntity g && g.getKind().fightsBack) {
            prey = null;
            fleeTicks = 100;
            return;
        }
        if (prey == null) {
            if (--searchCooldown > 0) return;
            searchCooldown = 30;
            BlockPos area = villager.getWorkSite() != null ? villager.getWorkSite()
                    : AreaRegistry.nearest(villager.level(), villager.blockPosition(), AreaKind.HUNT, owner, AREA_SEARCH);
            if (area == null) {
                if (villager.getCarried() > 0) phase = Phase.DELIVER;
                return;
            }
            if (villager.huntTargetId >= 0 && villager.level().getEntity(villager.huntTargetId) instanceof LivingEntity chosen
                    && chosen.isAlive() && huntable(chosen, owner)) prey = chosen;     // the animal the player clicked
            else { villager.huntTargetId = -1; prey = findPrey(area, owner); }
            if (prey == null) {
                if (villager.getCarried() > 0) phase = Phase.DELIVER;
                return;
            }
        }
        villager.getLookControl().setLookAt(prey);
        if (villager.distanceToSqr(prey) > 4.0D) {
            villager.setActivity(VillagerUnit.ACT_MOVING, 0);
            villager.moveToSmart(prey.blockPosition(), 1.2D, 1);
            return;
        }
        villager.getNavigation().stop();
        if (--attackCooldown > 0) return;
        double huntRate = 1.0D;                                              // civ bonus: Mongol hunters 40% faster; Britons herding (livestock) 25% faster
        boolean wild = isWildGame(prey);
        if ("mongols".equals(villager.civId())) huntRate = 1.40D;
        else if ("britons".equals(villager.civId()) && !wild) huntRate = 1.25D;
        attackCooldown = Math.max(4, (int) Math.round(14.0D / huntRate));
        villager.setActivity(VillagerUnit.ACT_WORKING, Math.round(100.0F - 100.0F * prey.getHealth() / Math.max(1.0F, prey.getMaxHealth())));
        villager.swing(InteractionHand.MAIN_HAND);
        prey.hurt(villager.damageSources().mobAttack(villager), 5.0F);
        com.aoe2mod.event.HitEvents.ensureMeleeFx(villager, prey, 5.0F);                                   // v448: hunting always shows hit effects
        if (villager.level() instanceof ServerLevel sl) {
            sl.playSound(null, prey.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.NEUTRAL, 0.8F, 1.0F);
            sl.sendParticles(ParticleTypes.CRIT, prey.getX(), prey.getY() + prey.getBbHeight() * 0.6, prey.getZ(), 6, 0.3, 0.2, 0.3, 0.2);
            sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, prey.getX(), prey.getY() + prey.getBbHeight() * 0.7, prey.getZ(), 2, 0.2, 0.1, 0.2, 0.0);
        }
        if (prey.isDeadOrDying()) {
            if (villager.level() instanceof ServerLevel kl) {
                kl.sendParticles(ParticleTypes.POOF, prey.getX(), prey.getY() + 0.4, prey.getZ(), 10, 0.3, 0.2, 0.3, 0.03);
                kl.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BEEF)),
                        prey.getX(), prey.getY() + 0.6, prey.getZ(), 6, 0.2, 0.2, 0.2, 0.1);
            }
            LivingEntity deadPrey = prey;
            GatherRates.Gain gain = GatherRates.forKill(prey.getType());
            int meat = gain == null ? 0 : gain.amount();
            if (gain != null && "goths".equals(villager.civId()) && isWildGame(deadPrey)) meat = Math.round(meat * 1.2F);   // Goths: game gives 20% more meat (hunting lasts 20% longer)
            if (gain != null) villager.addCarried(gain.type(), meat);   // may exceed carry capacity: deposit right after
            prey = null;
            villager.huntTargetId = -1;
            phase = Phase.DELIVER;
        }
    }

    /** Wild game (GameKind: deer, boar...) differs from livestock (sheep, cow, pig, chicken). */
    private static boolean isWildGame(LivingEntity e) {
        for (com.aoe2mod.entity.GameKind kind : com.aoe2mod.entity.GameKind.values())
            if (e.getType() == com.aoe2mod.registry.ModEntities.GAME.get(kind).get()) return true;
        return false;
    }

    private boolean huntable(LivingEntity e, UUID owner) {
        if (e instanceof AgeableMob a && a.isBaby()) return false;
        if (e instanceof WildGameEntity g) return !(g.getKind() == GameKind.ELEPHANT && villager.getHealth() < 14.0F);
        if (e instanceof Sheep || e instanceof Pig) {
            UUID o = LivestockEvents.getOwner(e);
            return o == null || o.equals(owner);               // only kill own or unowned livestock
        }
        return false;
    }

    private LivingEntity findPrey(BlockPos area, UUID owner) {
        AABB box = new AABB(area).inflate(16.0D, 6.0D, 16.0D);
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : villager.level().getEntitiesOfClass(LivingEntity.class, box, x -> x.isAlive() && huntable(x, owner))) {
            double d = e.distanceToSqr(villager);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------ deposit
    private final java.util.Map<BlockPos, Long> badDrops = new HashMap<>();        // unreachable drop-off: skip for a while
    private int deliverStall;
    private long lastIdleLog;

    /** v477: diagnostic "villagers stop working on their own": log the reason (at most 1 line / 10 s / villager). */
    private void idleLog(Profession job, String why) {
        long now = villager.level().getGameTime();
        if (now - lastIdleLog < 200L) return;
        lastIdleLog = now;
        com.mojang.logging.LogUtils.getLogger().info("[aoe2 v477] villager #{} ({}) stopped working: {} (pos={}, carrying={})", villager.getId(), job, why, villager.blockPosition(), villager.getCarried());
    }
    private long lastNoDropMsg;
    private long lastNoDropLog;

    private void deliver(UUID owner) {
        if (villager.getCarried() <= 0) { phase = Phase.GATHER; deliverStall = 0; return; }
        ResourceType carriedType = villager.getCarriedType();
        if (carriedType == null) { phase = Phase.GATHER; return; }
        long now = villager.level().getGameTime();
        badDrops.values().removeIf(t -> t < now);
        BlockPos drop = AreaRegistry.nearestDrop(villager.level(), villager.blockPosition(), owner, carriedType, DROP_SEARCH, badDrops.keySet());
        if (drop == null) {                            // no Drop-off (or none reachable): wait, keep the load, but tell the player
            if (now - lastNoDropLog > 200L) {                   // v469: diagnostic "holding resources without depositing" (owner mismatch? drop-off excluded?)
                lastNoDropLog = now;
                BlockPos any = AreaRegistry.nearestDrop(villager.level(), villager.blockPosition(), null, carriedType, DROP_SEARCH);
                com.mojang.logging.LogUtils.getLogger().info("[aoe2 v469] villager #{} carries {} {} but has no drop-off: owner={} badDrops={} drop-offs of any owner={} of its owner={}",
                        villager.getId(), villager.getCarried(), carriedType.key(), owner, badDrops.size(), any,
                        any != null && villager.level().getBlockEntity(any) instanceof com.aoe2mod.block.OwnedBlockEntity ob0 ? ob0.getOwner() : null);
            }
            villager.setActivity(VillagerUnit.ACT_IDLE, 0);
            if (now - lastNoDropMsg > 300L && villager.getServer() != null) {
                lastNoDropMsg = now;
                ServerPlayer op = villager.getServer().getPlayerList().getPlayer(owner);
                if (op != null) op.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.aoe2.villager.nodrop",
                        net.minecraft.network.chat.Component.translatable("resource.aoe2." + carriedType.key())), true);
            }
            badDrops.clear();                          // retry them all next time
            return;
        }
        AreaKind dropKind = villager.level().getBlockEntity(drop) instanceof com.aoe2mod.block.OwnedBlockEntity ob ? ob.getKind() : AreaKind.DROP_OFF;
        if (!com.aoe2mod.building.BuildingExits.atEdge(drop, dropKind, villager.position())) {
            villager.setActivity(VillagerUnit.ACT_DELIVERING, 0);
            // deposit at the building edge, don't go inside (avoid getting stuck in the hall)
            moveNear(com.aoe2mod.building.BuildingExits.approachPoint(villager.level(), drop, dropKind, villager.blockPosition()));
            if (villager.getNavigation().isDone()) {            // path ended short of the edge: don't stand forever
                if (++deliverStall > 30) {
                    deliverStall = 0;
                    int half = com.aoe2mod.building.BuildingExits.half(dropKind);
                    double dx = Math.abs(villager.getX() - (drop.getX() + 0.5D)), dz = Math.abs(villager.getZ() - (drop.getZ() + 0.5D));
                    if (Math.max(dx, dz) <= half + 7.0D && Math.abs(villager.getY() - drop.getY()) <= 8.0D) {
                        // already against the building (detour blocked): count as arrived
                    } else {
                        com.mojang.logging.LogUtils.getLogger().info("[aoe2 v469] villager #{} cannot reach drop-off {} (path blocked), trying another", villager.getId(), drop);
                        badDrops.put(drop, now + 600L);        // try another drop-off
                        return;
                    }
                } else {
                    return;
                }
            } else {
                deliverStall = 0;
                return;
            }
        }
        deliverStall = 0;
        ServerPlayer player = villager.getServer() == null ? null : villager.getServer().getPlayerList().getPlayer(owner);
        if (villager.getCarriedType() == null) return;
        if (player != null) ResourceData.add(player, villager.getCarriedType().credited(), villager.getCarried());
        else if (villager.getServer() != null && com.aoe2mod.game.Economy.virtual(villager.getServer(), owner))
            com.aoe2mod.game.Economy.add(villager.getServer(), owner, villager.getCarriedType().credited(), villager.getCarried());   // unseated scenario slot: deposit into the scenario storage
        else return;   // owner offline: keep, deposit later
        com.aoe2mod.game.MatchStats.resources(owner, villager.getCarried());
        if (player != null)                       // v846 (like RoN): the owner sees "+N" with an icon float up at the drop-off (drawn by the client, DropText)
            com.aoe2mod.network.ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player),
                    new com.aoe2mod.network.ModNetwork.DropText(drop, villager.getCarriedType().credited().ordinal(), villager.getCarried()));
        if (villager.level() instanceof ServerLevel sl) {
            sl.playSound(null, drop, SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.8F, 1.1F);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, villager.getX(), villager.getY() + 1.6, villager.getZ(), 6, 0.3, 0.3, 0.3, 0.0);
            sl.sendParticles(ParticleTypes.COMPOSTER, drop.getX() + 0.5, drop.getY() + 1.2, drop.getZ() + 0.5, 8, 0.4, 0.3, 0.4, 0.0);
        }
        villager.clearCarried();
        phase = Phase.GATHER;
    }

    private void moveNear(BlockPos pos) {
        if (pos == null) return;
        BlockPos st = standFor(pos);
        if (st != null) villager.moveToSmart(st, 1.0D, 0);
        else villager.moveToSmart(pos, 1.0D, 1);
    }

    private BlockPos standTarget, standPos;
    private long standUntil;

    /**
     * v917 (like RoN hasReachableStandSpot): walk to a specific STANDABLE CELL within reach of the block (solid floor, 2 clear, nobody there), not just "next to the block".
     * Each villager picks a different cell so several on one ore pile / trunk don't crowd, and blocks on ledges still have a place to stand.
     */
    private BlockPos standFor(BlockPos target) {
        long now = villager.level().getGameTime();
        if (target.equals(standTarget) && standPos != null && now < standUntil) return standPos;
        var lv = villager.level();
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        BlockPos.MutableBlockPos f = new BlockPos.MutableBlockPos();
        for (int dy = -3; dy <= 1; dy++)
            for (int dx = -4; dx <= 4; dx++)
                for (int dz = -4; dz <= 4; dz++) {
                    f.set(target.getX() + dx, target.getY() + dy, target.getZ() + dz);
                    double hx = dx, hz = dz, hy = (dy + 1.6D) - 0.5D;                                              // from the eyes to the block centre
                    if (hx * hx + hz * hz + hy * hy > 16.0D) continue;
                    if (!lv.getBlockState(f).getCollisionShape(lv, f).isEmpty()) continue;
                    BlockPos below = f.below(), head = f.above();
                    if (lv.getBlockState(below).getCollisionShape(lv, below).isEmpty() || lv.getBlockState(below).is(net.minecraft.tags.BlockTags.LEAVES)) continue;
                    if (!lv.getBlockState(head).getCollisionShape(lv, head).isEmpty()) continue;
                    if (lv.getBlockState(f).liquid() || lv.getBlockState(below).liquid()) continue;
                    BlockPos c = f.immutable();
                    boolean taken = false;
                    for (net.minecraft.world.entity.Mob m : lv.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new AABB(c).inflate(0.4D, 0.0D, 0.4D), x -> x != villager))
                        if (m instanceof com.aoe2mod.entity.AoeUnitEntity || m instanceof VillagerUnit) { taken = true; break; }
                    double d = c.distSqr(villager.blockPosition()) + (taken ? 400.0D : 0.0D) + (hx * hx + hz * hz + hy * hy) * 0.5D;
                    if (d < bd) { bd = d; best = c; }
                }
        standTarget = target; standPos = best; standUntil = now + 100L;
        return best;
    }
}

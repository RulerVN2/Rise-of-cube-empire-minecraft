package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.building.*;
import com.solegendary.reignofnether.building.buildings.illagers.MiniWarCamp;
import com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement;
import com.solegendary.reignofnether.hud.HudClientboundPacket;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.sandbox.SandboxServer;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.illagers.WarWagonUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Rotation;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * ROCE (Illager): War Wagon <-> Mini War Camp. Server side only, all on the server thread.
 *
 * Anti-lag design:
 *  - Deploy places the camp with the normal placement code (same validation as the build menu, no bypass), then queues all its blocks once
 *    and builds {@link #DEPLOY_BLOCKS_PER_TICK} blocks per tick (about 4 s for the 164-block camp). The walkability grid only marks chunks dirty and
 *    coalesces them, so there is no per-block pathfinder work.
 *  - Pack-up takes {@link #PACK_TICKS} ticks (3 s) of waiting with a few particles, then removes the blocks in one pass without explosions.
 *  - Nothing here runs per tick unless a camp is currently packing (the tick handler returns at once when the map is empty).
 */
@Mod.EventBusSubscriber(modid = "reignofnether")
public final class WarWagon {
    public static final int DEPLOY_BLOCKS_PER_TICK = 2;
    public static final int PACK_TICKS = 60;

    private record Pack(BuildingPlacement camp, long finish) {}
    private static final Map<BlockPos, Pack> PACKING = new HashMap<>();
    /** wagon health fraction at deploy time, so pack-up cannot heal it (lost on restart: then it comes back at the camp's health) */
    private static final Map<BlockPos, Float> HEALTH = new HashMap<>();

    private WarWagon() {}

    public static Rotation rotationFor(float yBodyRot) {
        return switch (Direction.fromYRot(yBodyRot)) {      // the door (+Z at NONE) ends up behind the wagon
            case EAST -> Rotation.CLOCKWISE_90;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    private static float yawFor(Rotation rot) {
        return switch (rot) {
            case CLOCKWISE_90 -> 270f;
            case CLOCKWISE_180 -> 0f;
            case COUNTERCLOCKWISE_90 -> 90f;
            default -> 180f;
        };
    }

    /** Wagon -> camp. Returns the placement, or null when it could not be placed (the owner is told why). */
    public static BuildingPlacement deploy(WarWagonUnit wagon) {
        if (!(wagon.level() instanceof ServerLevel sl) || !wagon.isAlive()) return null;
        String owner = wagon.getOwnerName();
        if (owner == null || owner.isEmpty()) return null;

        Rotation rot = rotationFor(wagon.yBodyRot);
        var rel = Buildings.MINI_WAR_CAMP.getRelativeBlockData(sl);
        var dims = BuildingUtils.getBuildingSize(rel);
        BlockPos origin = BuildingUtils.getBuildingOriginPos(wagon.getOnPos(), false, rot, dims);

        String err = BuildingValidators.getPlacementValidityError(sl, Buildings.MINI_WAR_CAMP, origin, owner, rot, false,
                SandboxServer.isAnyoneASandboxPlayer(), true);
        if (err != null) {
            HudClientboundPacket.showTempMessageI18n(owner, err);
            return null;
        }
        BuildingPlacement camp = BuildingServerEvents.placeBuilding(Buildings.MINI_WAR_CAMP, origin, rot, owner, new int[0], false, false, true, true);
        if (camp == null) {
            HudClientboundPacket.showTempMessageI18n(owner, "abilities.reignofnether.war_wagon.cannot_deploy");
            return null;
        }
        camp.selfBuilding = true;
        camp.maxBlocksPerTick = DEPLOY_BLOCKS_PER_TICK;
        camp.queueAllBlocks(sl);
        HEALTH.put(camp.originPos, Math.max(0.05f, wagon.getHealth() / wagon.getMaxHealth()));
        sl.playSound(null, wagon.blockPosition(), SoundEvents.WOOD_PLACE, SoundSource.NEUTRAL, 1.5f, 0.7f);
        sl.sendParticles(ParticleTypes.POOF, wagon.getX(), wagon.getY() + 0.5, wagon.getZ(), 12, 1.0, 0.4, 1.0, 0.02);
        wagon.discard();
        return camp;
    }

    /** Camp -> wagon, after {@link #PACK_TICKS}. Refused while units are in production. */
    public static void requestPack(BuildingPlacement camp) {
        if (camp == null || !(camp.getBuilding() instanceof MiniWarCamp) || !(camp.getLevel() instanceof ServerLevel sl)) return;
        if (PACKING.containsKey(camp.originPos)) return;
        if (!camp.isBuilt) {
            HudClientboundPacket.showTempMessageI18n(camp.ownerName, "abilities.reignofnether.war_wagon.still_building");
            return;
        }
        if (camp instanceof ProductionPlacement pp && !pp.productionQueue.isEmpty()) {
            HudClientboundPacket.showTempMessageI18n(camp.ownerName, "abilities.reignofnether.war_wagon.queue_busy");
            return;
        }
        PACKING.put(camp.originPos, new Pack(camp, sl.getGameTime() + PACK_TICKS));
        sl.playSound(null, camp.centrePos, SoundEvents.WOOD_BREAK, SoundSource.NEUTRAL, 1.5f, 0.8f);
    }

    public static boolean isPacking(BuildingPlacement camp) { return PACKING.containsKey(camp.originPos); }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent evt) {
        if (evt.phase != TickEvent.Phase.END || PACKING.isEmpty()) return;
        if (com.solegendary.reignofnether.sandbox.CampaignFreeze.frozen()) return;     // campaign setup
        Iterator<Map.Entry<BlockPos, Pack>> it = PACKING.entrySet().iterator();
        while (it.hasNext()) {
            Pack p = it.next().getValue();
            BuildingPlacement camp = p.camp();
            if (!(camp.getLevel() instanceof ServerLevel sl) || !BuildingServerEvents.getBuildings().contains(camp)) { it.remove(); continue; }
            long now = sl.getGameTime();
            if (now < p.finish()) {
                if (now % 10 == 0)
                    sl.sendParticles(ParticleTypes.CLOUD, camp.centrePos.getX() + 0.5, camp.centrePos.getY() + 1.0, camp.centrePos.getZ() + 0.5, 6, 2.0, 0.6, 2.0, 0.01);
                continue;
            }
            it.remove();
            if (camp instanceof ProductionPlacement pp && !pp.productionQueue.isEmpty()) {   // something was queued while packing: stay a camp
                HudClientboundPacket.showTempMessageI18n(camp.ownerName, "abilities.reignofnether.war_wagon.queue_busy");
                continue;
            }
            finishPack(sl, camp);
        }
    }

    private static void finishPack(ServerLevel sl, BuildingPlacement camp) {
        String owner = camp.ownerName;
        float hpFraction = Math.min(camp.getBlocksPlacedPercent(), HEALTH.getOrDefault(camp.originPos, 1f));
        int minY = BuildingUtils.getMinCorner(camp.getBlocks()).getY();
        BlockPos spot = new BlockPos(camp.centrePos.getX(), minY - 1, camp.centrePos.getZ());   // spawnMob puts the unit on top of this block
        Rotation rot = camp.rotation;

        BuildingServerEvents.getBuildings().remove(camp);
        com.solegendary.reignofnether.fogofwar.FrozenChunkClientboundPacket.setBuildingDestroyedServerside(camp.originPos);
        camp.removeSilently(sl);
        BuildingClientboundPacket.removeBuilding(camp.originPos);
        HEALTH.remove(camp.originPos);

        Entity e = UnitServerEvents.spawnMob(EntityRegistrar.WAR_WAGON_UNIT.get(), sl, spot, owner);
        if (e instanceof LivingEntity le) {
            le.setHealth(Math.max(1f, le.getMaxHealth() * Math.min(1f, hpFraction)));
            float yaw = yawFor(rot);
            le.setYRot(yaw); le.yBodyRot = yaw; le.yHeadRot = yaw;
        }
        sl.playSound(null, spot, SoundEvents.WOOD_PLACE, SoundSource.NEUTRAL, 1.5f, 0.6f);
        sl.sendParticles(ParticleTypes.POOF, spot.getX() + 0.5, spot.getY() + 1.0, spot.getZ() + 0.5, 16, 1.2, 0.5, 1.2, 0.02);
    }
}

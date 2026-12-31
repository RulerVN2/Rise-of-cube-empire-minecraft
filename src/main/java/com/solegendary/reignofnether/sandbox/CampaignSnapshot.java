package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.building.BuildingServerEvents;
import com.solegendary.reignofnether.roce.MapRestore;
import com.solegendary.reignofnether.resources.Resources;
import com.solegendary.reignofnether.resources.ResourcesServerEvents;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

/**
 * ROCE: every unit as it stood when a campaign test began, so that stopping the test puts the pieces back: each one
 * is rebuilt as it was, the fallen among them, and whoever arrived since is taken away.
 * Buildings are rebuilt too, and every block changed during the test is put back.
 */
public class CampaignSnapshot {
    private record Piece(EntityType<?> type, CompoundTag data, UUID vehicle) {}

    private record Cell(BlockState state, CompoundTag blockEntity) {}

    private static CampaignSnapshot recording = null;        // the test whose block changes are being noted
    private final Map<BlockPos, Cell> blocks = new LinkedHashMap<>();
    private final Set<UUID> items = new HashSet<>();
    private BuildingServerEvents.Layout layout;
    private final Map<UUID, Piece> pieces = new LinkedHashMap<>();
    private final String side;
    private final Map<String, int[]> resources = new HashMap<>();      // every player's: triggers change them too

    private CampaignSnapshot(String side) {
        this.side = side;
        for (Resources r : ResourcesServerEvents.resourcesList) resources.put(r.ownerName, new int[]{ r.food, r.wood, r.ore });
    }

    /** called by the mixin before any block changes: the first state seen is the one to put back */
    public static void record(Level level, BlockPos pos) {
        if (recording == null || !(level instanceof ServerLevel) || level.dimension() != Level.OVERWORLD
                || recording.blocks.size() >= MapRestore.CAP || level.isOutsideBuildHeight(pos) || recording.blocks.containsKey(pos))
            return;
        BlockEntity be = level.getBlockEntity(pos);
        recording.blocks.put(pos.immutable(), new Cell(level.getBlockState(pos), be == null ? null : be.saveWithFullMetadata()));
    }

    /** drops the block notes without putting anything back (the world is going away) */
    public static void forgetRecording() { recording = null; }

    public static CampaignSnapshot take(ServerLevel level, String side) {
        BuildingServerEvents.Layout layout = BuildingServerEvents.captureLayout(level);     // first: it refunds training queues
        CampaignSnapshot shot = new CampaignSnapshot(side);
        shot.layout = layout;
        for (Entity e : level.getAllEntities())
            if (e instanceof ItemEntity) shot.items.add(e.getUUID());
        recording = shot;
        for (LivingEntity e : UnitServerEvents.getAllUnits())
            if (e.isAlive() && e instanceof Unit)
                shot.pieces.put(e.getUUID(), new Piece(e.getType(), e.saveWithoutId(new CompoundTag()),
                        e.getVehicle() == null ? null : e.getVehicle().getUUID()));
        return shot;
    }

    public void restore(ServerLevel level) {
        recording = null;
        BuildingServerEvents.removeAllSilently();
        blocks.forEach((pos, cell) -> {
            level.setBlock(pos, cell.state, 2 | 16 | 32);     // send to clients, no neighbour reactions, no drops
            BlockEntity be = cell.blockEntity == null ? null : level.getBlockEntity(pos);
            if (be != null) be.load(cell.blockEntity);
        });
        BuildingServerEvents.rebuild(level, layout);
        // every unit is rebuilt from its saved data, so armour, mana, effects and cooldowns come back too
        for (LivingEntity e : new ArrayList<>(UnitServerEvents.getAllUnits()))
            e.discard();
        List<Entity> shots = new ArrayList<>();
        for (Entity e : level.getAllEntities())
            if (e instanceof Projectile || e instanceof com.solegendary.reignofnether.roce.RoceShipBolt
                    || e instanceof FallingBlockEntity || e instanceof ItemEntity && !items.contains(e.getUUID())) shots.add(e);
        shots.forEach(Entity::discard);

        pieces.forEach((id, p) -> {
            Entity old = level.getEntity(id);
            if (old != null) old.discard();
            Entity back = p.type.create(level);
            if (back == null) return;
            back.load(p.data.copy());
            level.addFreshEntity(back);
        });
        pieces.forEach((id, p) -> {                             // riders mount again once everyone is back
            if (p.vehicle == null) return;
            Entity rider = level.getEntity(id), mount = level.getEntity(p.vehicle);
            if (rider != null && mount != null) rider.startRiding(mount, true);
        });

        for (Resources r : new ArrayList<>(ResourcesServerEvents.resourcesList)) {
            int[] then = resources.get(r.ownerName);
            if (then != null && (then[0] != r.food || then[1] != r.wood || then[2] != r.ore))
                ResourcesServerEvents.addSubtractResources(new Resources(r.ownerName, then[0] - r.food, then[1] - r.wood, then[2] - r.ore));
        }
    }
}

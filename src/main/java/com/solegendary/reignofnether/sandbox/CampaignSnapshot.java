package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.resources.Resources;
import com.solegendary.reignofnether.resources.ResourcesServerEvents;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.*;

/**
 * ROCE: every unit as it stood when a campaign test began, so that stopping the test puts the pieces back: each one
 * is rebuilt as it was, the fallen among them, and whoever arrived since is taken away.
 * Buildings and blocks are not part of it.
 */
public class CampaignSnapshot {
    private record Piece(EntityType<?> type, CompoundTag data, UUID vehicle) {}

    private final Map<UUID, Piece> pieces = new LinkedHashMap<>();
    private final String side;
    private final int[] resources;

    private CampaignSnapshot(String side) {
        this.side = side;
        this.resources = resourcesOf(side);
    }

    public static CampaignSnapshot take(String side) {
        CampaignSnapshot shot = new CampaignSnapshot(side);
        for (LivingEntity e : UnitServerEvents.getAllUnits())
            if (e.isAlive() && e instanceof Unit)
                shot.pieces.put(e.getUUID(), new Piece(e.getType(), e.saveWithoutId(new CompoundTag()),
                        e.getVehicle() == null ? null : e.getVehicle().getUUID()));
        return shot;
    }

    public void restore(ServerLevel level) {
        // every unit is rebuilt from its saved data, so armour, mana, effects and cooldowns come back too
        for (LivingEntity e : new ArrayList<>(UnitServerEvents.getAllUnits()))
            e.discard();
        List<Entity> shots = new ArrayList<>();
        for (Entity e : level.getAllEntities())
            if (e instanceof Projectile || e instanceof com.solegendary.reignofnether.roce.RoceShipBolt) shots.add(e);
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

        int[] now = resourcesOf(side);
        if (resources != null && now != null)
            ResourcesServerEvents.addSubtractResources(new Resources(side, resources[0] - now[0], resources[1] - now[1], resources[2] - now[2]));
    }

    private static int[] resourcesOf(String owner) {
        for (Resources r : ResourcesServerEvents.resourcesList)
            if (r.ownerName.equals(owner)) return new int[]{ r.food, r.wood, r.ore };
        return null;
    }
}

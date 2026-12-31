package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.alliance.AlliancesServerEvents;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingServerEvents;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.AttackerUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.*;

/**
 * ROCE: the groups a running campaign test keeps giving orders to: guard a place, patrol, march, hunt a player or go
 * after one target. An effect's units form one group, so a repeating wave and trained units join those already there.
 */
public class TriggerSquads {
    private static final int LEASH = 8;            // how far past its radius a guard may chase

    private static class Squad {
        final Set<LivingEntity> units = new LinkedHashSet<>();
        final Set<UUID> away = new HashSet<>();            // members from before the world was closed, not found yet
        final TriggerEffect order;
        final BlockPos from, to;
        boolean outward = true, done = false;

        Squad(TriggerEffect order, BlockPos from, BlockPos to) {
            this.order = order;
            this.from = from;
            this.to = to;
        }
    }

    private static final Map<TriggerEffect, Squad> squads = new LinkedHashMap<>();

    public static void clear() { squads.clear(); }

    /** these units take orders from no group any more */
    static void leave(Collection<? extends Entity> units) {
        for (Squad s : squads.values()) {
            s.units.removeAll(units);
            units.forEach(u -> s.away.remove(u.getUUID()));
        }
    }

    /** puts the units in the effect's group and sends them off */
    static void join(TriggerEffect e, Collection<? extends Entity> joining) {
        leave(joining);
        if (joining.isEmpty()) return;
        // trained units have no place in the effect: a patrol of theirs starts where the first one came out
        BlockPos start = e.pos().equals(BlockPos.ZERO) ? joining.iterator().next().blockPosition() : e.pos();
        Squad s = squads.computeIfAbsent(e, k -> form(k, start));
        s.done = false;
        for (Entity entity : joining)
            if (entity instanceof LivingEntity unit && entity instanceof Unit u) {
                s.units.add(unit);
                Unit.fullResetBehaviours(u);
                drive(s, unit, true);
            }
    }

    /** @param start where the units set out from; a guard with no post chosen stays there */
    private static Squad form(TriggerEffect e, BlockPos start) {
        boolean stay = e.mode().equals("guard") && e.to().equals(BlockPos.ZERO);
        return new Squad(e, start, stay ? start : e.to());
    }

    static ListTag save() {
        ListTag list = new ListTag();
        squads.values().forEach(s -> {
            CompoundTag tag = new CompoundTag();
            tag.put("order", s.order.save());
            tag.putLong("from", s.from.asLong());
            tag.putLong("to", s.to.asLong());
            tag.putBoolean("outward", s.outward);
            tag.putBoolean("done", s.done);
            Set<UUID> ids = new HashSet<>(s.away);
            s.units.forEach(u -> ids.add(u.getUUID()));
            ListTag units = new ListTag();
            ids.forEach(id -> units.add(NbtUtils.createUUID(id)));
            tag.put("units", units);
            list.add(tag);
        });
        return list;
    }

    static void load(ListTag list) {
        squads.clear();
        for (Tag t : list) {
            CompoundTag tag = (CompoundTag) t;
            TriggerEffect order = TriggerEffect.load(tag.getCompound("order"));
            if (order == null) continue;
            Squad s = new Squad(order, BlockPos.of(tag.getLong("from")), BlockPos.of(tag.getLong("to")));
            s.outward = tag.getBoolean("outward");
            s.done = tag.getBoolean("done");
            for (Tag id : tag.getList("units", Tag.TAG_INT_ARRAY)) s.away.add(NbtUtils.loadUUID(id));
            squads.put(order, s);
        }
    }

    /** one look at every group, once a second */
    static void tick(ServerLevel level) {
        for (Squad s : squads.values()) {
            s.away.removeIf(id -> {
                if (!(level.getEntity(id) instanceof LivingEntity unit && unit instanceof Unit)) return false;
                s.units.add(unit);
                return true;
            });
            s.units.removeIf(u -> !u.isAlive() || u.isRemoved());
            if (s.units.isEmpty()) continue;
            if (s.order.mode().equals("patrol")) {
                BlockPos end = s.outward ? s.to : s.from;
                if (s.units.stream().filter(u -> flat(u.blockPosition(), end) <= 36).count() * 2 >= s.units.size()) {
                    s.outward = !s.outward;
                    for (LivingEntity u : s.units)
                        if (!fighting(u)) go(u, s.outward ? s.to : s.from, true);
                    continue;
                }
            }
            LivingEntity intruder = s.order.mode().equals("guard") ? intruder(s) : null;
            for (LivingEntity u : s.units) {
                if (s.order.mode().equals("guard")) guard(s, u, intruder);
                else drive(s, u, false);
            }
        }
    }

    /** @param fresh the order is new to this unit, not a check on how it is doing */
    private static void drive(Squad s, LivingEntity u, boolean fresh) {
        if (!fresh && (!(((Unit) u).isIdle()) || fighting(u))) return;
        switch (s.order.mode()) {
            case "guard" -> go(u, s.to, false);
            case "patrol" -> {
                BlockPos end = s.outward ? s.to : s.from;
                if (fresh || flat(u.blockPosition(), end) > 16) go(u, end, true);
            }
            case "hunt" -> hunt(s, u);
            case "target" -> strike(s, u);
            default -> {                                    // march: on until they are there
                if (!s.to.equals(BlockPos.ZERO) && (fresh || flat(u.blockPosition(), s.to) > 36)) go(u, s.to, true);
            }
        }
    }

    private static void guard(Squad s, LivingEntity u, LivingEntity intruder) {
        long away = flat(u.blockPosition(), s.to);
        long leash = s.order.radius() + LEASH;
        if (away > leash * leash) {
            if (!s.to.equals(((Unit) u).getMoveGoal().getMoveTarget())) go(u, s.to, false);   // led too far off: come back
        } else if (intruder != null) {
            if (!fighting(u) && u instanceof AttackerUnit) go(u, intruder.blockPosition(), true);
        } else if (away > 16 && !fighting(u) && !s.to.equals(((Unit) u).getMoveGoal().getMoveTarget())) {
            go(u, s.to, false);          // nobody left to chase: back, even if still marching to where they were
        }
    }

    /** an enemy inside the guarded circle */
    private static LivingEntity intruder(Squad s) {
        String owner = ((Unit) s.units.iterator().next()).getOwnerName();
        long radius = s.order.radius();
        for (LivingEntity e : UnitServerEvents.getAllUnits())
            if (e.isAlive() && e instanceof Unit u && hostile(owner, u.getOwnerName()) && flat(e.blockPosition(), s.to) <= radius * radius)
                return e;
        return null;
    }

    private static void hunt(Squad s, LivingEntity u) {
        String owner = ((Unit) u).getOwnerName();
        BuildingPlacement building = null;
        for (BuildingPlacement b : BuildingServerEvents.getBuildings())
            if (TriggerServerEvents.owns(s.order.other(), b.ownerName) && hostile(owner, b.ownerName)
                    && (building == null || flat(b.centrePos, u.blockPosition()) < flat(building.centrePos, u.blockPosition())))
                building = b;
        if (building != null) {
            attack(u, building);
            return;
        }
        LivingEntity prey = null;
        for (LivingEntity e : UnitServerEvents.getAllUnits())
            if (e.isAlive() && e instanceof Unit other && TriggerServerEvents.owns(s.order.other(), other.getOwnerName())
                    && hostile(owner, other.getOwnerName()) && (prey == null || e.distanceToSqr(u) < prey.distanceToSqr(u)))
                prey = e;
        if (prey != null) go(u, prey.blockPosition(), true);
    }

    /** the one building or unit chosen; once it is gone the group has nothing left to do */
    private static void strike(Squad s, LivingEntity u) {
        if (s.done) return;
        if (s.order.aim().isEmpty()) {
            for (BuildingPlacement b : BuildingServerEvents.getBuildings())
                if (b.originPos.equals(s.to)) {
                    if (hostile(((Unit) u).getOwnerName(), b.ownerName)) attack(u, b);
                    return;
                }
        } else {
            for (LivingEntity e : UnitServerEvents.getAllUnits())
                if (e.isAlive() && e.getStringUUID().equals(s.order.aim())) {
                    if (u instanceof AttackerUnit attacker) attacker.setUnitAttackTarget(e);
                    else go(u, e.blockPosition(), false);
                    return;
                }
        }
        s.done = true;
    }

    private static void attack(LivingEntity u, BuildingPlacement building) {
        if (u instanceof AttackerUnit attacker && attacker.canAttackBuildings()) attacker.setAttackBuildingTarget(building.originPos);
        else go(u, building.centrePos, true);
    }

    private static void go(LivingEntity u, BlockPos to, boolean fighting) {
        Unit.fullResetBehaviours((Unit) u);
        if (fighting && u instanceof AttackerUnit attacker) attacker.setAttackMoveTarget(to);
        else ((Unit) u).setMoveTarget(to);
    }

    private static boolean fighting(LivingEntity u) {
        return ((Unit) u).hasLivingTarget() || u instanceof AttackerUnit a && AttackerUnit.isAttackingBuilding(a);
    }

    private static boolean hostile(String owner, String other) {
        return !other.isEmpty() && !AlliancesServerEvents.isAlliedOrOwned(owner, other);
    }

    private static long flat(BlockPos a, BlockPos b) {
        long dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz;
    }
}

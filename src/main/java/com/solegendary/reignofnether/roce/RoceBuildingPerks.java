package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.building.Building;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingServerEvents;
import com.solegendary.reignofnether.building.Buildings;
import com.solegendary.reignofnether.faction.Factions;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.Resources;
import com.solegendary.reignofnether.resources.ResourcesClientboundPacket;
import com.solegendary.reignofnether.resources.ResourcesServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** ROCE: perks of the old mod's "Mill" building of each faction (a finished one owned by the player is enough).
 *  Loot Market (Illager): destroying an enemy building pays back 15% of its cost.
 *  Governor Center (Villager): villagers within {@link #GOVERNOR_RADIUS} blocks gather and build 15% faster.
 *  Brew Station (The Horde): harmful effects caused by Horde units last 10% longer. */
@Mod.EventBusSubscriber(modid = "reignofnether")
public final class RoceBuildingPerks {
    private RoceBuildingPerks() {}

    public static final float LOOT_PERCENT = 0.15f;
    public static final float GOVERNOR_SPEED = 1.15f;
    public static final double GOVERNOR_RADIUS = 30;
    public static final float BREW_EFFECT = 1.10f;

    /** server side: does the owner have a finished building of this kind (within radius of pos if pos != null)? */
    public static boolean hasFinished(String owner, Building building, BlockPos pos, double radius) {
        if (owner == null || owner.isEmpty()) return false;
        for (BuildingPlacement p : BuildingServerEvents.getBuildings())
            if (p.isBuilt && p.getBuilding() == building && p.ownerName.equals(owner)
                    && (pos == null || p.centrePos.distSqr(pos) <= radius * radius))
                return true;
        return false;
    }

    // ------------------------------------------------------------------ Loot Market

    /** the loot an Illager player gets for destroying this building (null if none): 15% of its cost, needs a finished Loot Market */
    public static Resources lootFor(BuildingPlacement destroyed) {
        if (destroyed.getLevel().isClientSide() || !(destroyed.lastAttacker instanceof Unit attacker)) return null;
        String owner = attacker.getOwnerName();
        if (owner.isEmpty() || owner.equals(destroyed.ownerName)) return null;
        if (Factions.getFaction(attacker) != Factions.ILLAGERS) return null;
        if (!hasFinished(owner, Buildings.LOOT_MARKET, null, 0)) return null;
        ResourceCost cost = destroyed.getBuilding().cost;
        Resources loot = new Resources(owner, (int) (cost.food * LOOT_PERCENT), (int) (cost.wood * LOOT_PERCENT), (int) (cost.ore * LOOT_PERCENT));
        return loot.getTotalValue() > 0 ? loot : null;
    }

    /** called when a building with an owner is destroyed (BuildingPlacement.destroy) */
    public static void onBuildingDestroyed(BuildingPlacement destroyed) {
        Resources loot = lootFor(destroyed);
        if (loot == null) return;
        ResourcesClientboundPacket.showFloatingText(loot, destroyed.centrePos);
        ResourcesServerEvents.addSubtractResources(loot);
    }

    // ------------------------------------------------------------------ Governor Center

    /** work speed multiplier for a Villager unit at a position (gathering) */
    public static float governorSpeed(Entity worker) {
        if (worker.level().isClientSide() || !(worker instanceof Unit u) || Factions.getFaction(u) != Factions.VILLAGERS) return 1f;
        return hasFinished(u.getOwnerName(), Buildings.GOVERNOR_CENTER, worker.blockPosition(), GOVERNOR_RADIUS) ? GOVERNOR_SPEED : 1f;
    }

    /** build / repair speed multiplier for a building of a Villager player (BuildingPlacement.tick) */
    public static float governorBuildSpeed(BuildingPlacement building) {
        if (building.getLevel().isClientSide() || building.getFaction() != Factions.VILLAGERS) return 1f;
        return hasFinished(building.ownerName, Buildings.GOVERNOR_CENTER, building.centrePos, GOVERNOR_RADIUS) ? GOVERNOR_SPEED : 1f;
    }

    // ------------------------------------------------------------------ Brew Station

    /** 1.1 if the Horde owner has a finished Brew Station, else 1 */
    public static float brewMultiplier(String owner) {
        return hasFinished(owner, Buildings.BREW_STATION, null, 0) ? BREW_EFFECT : 1f;
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added evt) {
        LivingEntity victim = evt.getEntity();
        if (victim.level().isClientSide()) return;
        MobEffectInstance added = evt.getEffectInstance();
        if (added.getEffect().getCategory() != MobEffectCategory.HARMFUL) return;
        if (!(evt.getEffectSource() instanceof Unit source) || Factions.getFaction(source) != Factions.MONSTERS) return;
        if (victim instanceof Unit vu && vu.getOwnerName().equals(source.getOwnerName())) return;
        float mult = brewMultiplier(source.getOwnerName());
        if (mult <= 1f) return;
        boost(victim, added, mult);
    }

    /** lengthen the active instance of the effect by mult (MobEffectInstance.update keeps the longer duration) */
    public static void boost(LivingEntity victim, MobEffectInstance added, float mult) {
        MobEffectInstance active = victim.getEffect(added.getEffect());
        if (active == null) return;
        active.update(new MobEffectInstance(active.getEffect(), Math.round(active.getDuration() * mult), active.getAmplifier(),
                active.isAmbient(), active.isVisible(), active.showIcon()));
    }
}

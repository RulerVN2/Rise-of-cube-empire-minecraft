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

    /** the loot a player gets for destroying this building (null if none): 15% of its cost, needs the player's own finished Loot Market; any unit of the owner counts */
    public static Resources lootFor(BuildingPlacement destroyed) {
        if (destroyed.getLevel().isClientSide() || !(destroyed.lastAttacker instanceof Unit attacker)) return null;
        String owner = attacker.getOwnerName();
        if (owner.isEmpty() || owner.equals(destroyed.ownerName)) return null;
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

    // ------------------------------------------------------------------ Signal Tribune (Ancient)

    public static final float TRIBUNE_SPEED = 1.15f;

    /** how fast a training order advances (ProductionItem.tick): soldiers and ships 15% faster while their owner has a finished
     *  Signal Tribune. Workers, research and building work are not touched, and a second Tribune adds nothing. */
    public static float tribuneSpeed(BuildingPlacement placement, com.solegendary.reignofnether.building.production.ProductionItem item) {
        var P = com.solegendary.reignofnether.building.production.ProductionItems.class;
        if (!(item instanceof com.solegendary.reignofnether.building.production.IUnitProductionItem) || placement.ownerName.isEmpty()
                || item == com.solegendary.reignofnether.building.production.ProductionItems.VILLAGER || item == com.solegendary.reignofnether.building.production.ProductionItems.ZOMBIE_VILLAGER
                || item == com.solegendary.reignofnether.building.production.ProductionItems.GRUNT || item == com.solegendary.reignofnether.building.production.ProductionItems.SLAVE
                || item == com.solegendary.reignofnether.building.production.ProductionItems.PEASANT) return 1f;
        var buildings = placement.getLevel().isClientSide()
                ? com.solegendary.reignofnether.building.BuildingClientEvents.getBuildings() : BuildingServerEvents.getBuildings();
        for (BuildingPlacement p : buildings)
            if (p.isBuilt && p.getBuilding() == Buildings.SIGNAL_TRIBUNE && p.ownerName.equals(placement.ownerName)) return TRIBUNE_SPEED;
        return 1f;
    }

    // ------------------------------------------------------------------ War Depot (Nether)

    public static final float DEPOT_DISCOUNT = 0.85f;

    /** Nether infantry and the adult Hoglin: new training costs 15% less with a finished War Depot (Marksman-type ranged units, Baby Hoglin and everything else are excluded) */
    public static boolean depotApplies(com.solegendary.reignofnether.building.production.ProductionItem item) {
        return item == com.solegendary.reignofnether.building.production.ProductionItems.GRUNT || item == com.solegendary.reignofnether.building.production.ProductionItems.HEADHUNTER || item == com.solegendary.reignofnether.building.production.ProductionItems.BRUTE || item == com.solegendary.reignofnether.building.production.ProductionItems.MARAUDER
                || item == com.solegendary.reignofnether.building.production.ProductionItems.WITHER_SKELETON || item == com.solegendary.reignofnether.building.production.ProductionItems.MAGMA_CUBE || item == com.solegendary.reignofnether.building.production.ProductionItems.HOGLIN;
    }

    /** client and server: does the owner have a finished War Depot? One is enough, several do not stack. */
    public static boolean hasDepot(String owner, boolean client) {
        if (owner == null || owner.isEmpty()) return false;
        for (BuildingPlacement p : com.solegendary.reignofnether.building.BuildingUtils.getBuildingsList(client))
            if (p.isBuilt && p.getBuilding() == Buildings.WAR_DEPOT && p.ownerName.equals(owner)) return true;
        return false;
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
        boost(added, mult); // the event fires before the effect is applied, so changing the incoming instance is enough
    }

    /** lengthen an effect instance by mult (MobEffectInstance.update keeps the longer duration at equal amplifier) */
    public static void boost(MobEffectInstance effect, float mult) {
        effect.update(new MobEffectInstance(effect.getEffect(), Math.round(effect.getDuration() * mult), effect.getAmplifier(),
                effect.isAmbient(), effect.isVisible(), effect.showIcon()));
    }
}

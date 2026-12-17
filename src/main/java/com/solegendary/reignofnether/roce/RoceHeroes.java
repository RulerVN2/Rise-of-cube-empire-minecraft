package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.building.Building;
import com.solegendary.reignofnether.building.production.ProductionItem;
import net.minecraft.world.entity.EntityType;

import java.util.Set;

/**
 * ROCE: Heroes are switched off for now (design decision: "chưa làm Heroes"). While {@link #ENABLED} is false:
 *  - hero production items (and their revives) cannot be queued (ProductionPlacement.startProductionItem, which the AI uses too),
 *  - the three hero buildings (Shrine of Prosperity, Altar of Darkness, Infernal Portal) cannot be placed (BuildingServerEvents.placeBuilding),
 *  - hero units cannot be spawned from the sandbox menu.
 * They were already out of every build menu; this closes the remaining routes. Flip the flag to bring them back.
 */
public final class RoceHeroes {
    public static final boolean ENABLED = false;

    private static final Set<String> PROD_CLASSES = Set.of("RoyalGuardProd", "RoyalGuardReviveProd", "EnchanterProd", "EnchanterReviveProd",
            "NecromancerProd", "NecromancerReviveProd", "WretchedWraithProd", "WretchedWraithReviveProd",
            "PiglinMerchantProd", "PiglinMerchantReviveProd", "WildfireProd", "WildfireReviveProd", "WitherbornProd");
    private static final Set<String> BUILDING_CLASSES = Set.of("ShrineOfProsperity", "AltarOfDarkness", "InfernalPortal");
    private static final Set<String> UNIT_PATHS = Set.of("royal_guard_unit", "enchanter_unit", "necromancer_unit", "wretched_wraith_unit",
            "piglin_merchant_unit", "wildfire_unit", "witherborn_unit");

    private RoceHeroes() {}

    public static boolean isHeroProduction(ProductionItem item) {
        return !ENABLED && item != null && PROD_CLASSES.contains(item.getClass().getSimpleName());
    }

    public static boolean isHeroBuilding(Building b) {
        return !ENABLED && b != null && BUILDING_CLASSES.contains(b.getClass().getSimpleName());
    }

    public static boolean isHeroUnitType(EntityType<?> type) {
        if (ENABLED || type == null) return false;
        var key = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(type);
        return key != null && UNIT_PATHS.contains(key.getPath());
    }
}

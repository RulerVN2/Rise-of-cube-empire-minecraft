package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.api.ReignOfNetherRegistries;
import com.solegendary.reignofnether.building.production.ProdDupeRule;
import com.solegendary.reignofnether.building.production.ProductionBuilding;
import com.solegendary.reignofnether.building.production.ProductionItem;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ROCE: units and technology a scenario has taken away from a player, for now. The server's list lives with the other
 * state of the running triggers (TriggerServerEvents); this holds what both sides need to know about it. A unit and a
 * technology are both a ProductionItem: units may be queued any number of times, technology may not.
 */
public final class ProductionLocks {
    /** "detail" of an effect that takes or gives back everything of a kind */
    public static final String ALL = "all";

    private ProductionLocks() {}

    public static boolean isUnit(ProductionItem item) { return item.dupeRule == ProdDupeRule.ALLOW; }

    public static String id(ProductionItem item) {
        ResourceLocation key = ReignOfNetherRegistries.PRODUCTION_ITEM.getKey(item);
        return key == null ? "" : key.toString();
    }

    /** every unit, or every technology, that any building can produce, by id */
    public static Map<String, ProductionItem> catalogue(boolean units) {
        Map<String, ProductionItem> found = new LinkedHashMap<>();
        for (var building : ReignOfNetherRegistries.BUILDING)
            if (building instanceof ProductionBuilding kind)
                for (ProductionItem item : kind.productions.get())
                    if (isUnit(item) == units && !id(item).isEmpty() && !com.solegendary.reignofnether.roce.RoceHeroes.isHeroProduction(item))
                        found.put(id(item), item);
        return found;
    }

    // ---- what this client has been told it may not make ----

    private static final Set<String> mine = new HashSet<>();

    public static boolean lockedHere(ProductionItem item) { return !mine.isEmpty() && mine.contains(id(item)); }

    static void receive(List<String> locked) {
        mine.clear();
        mine.addAll(locked);
    }

    public static List<String> here() { return new ArrayList<>(mine); }
}

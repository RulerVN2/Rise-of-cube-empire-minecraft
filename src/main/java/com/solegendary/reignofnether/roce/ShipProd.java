package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement;
import com.solegendary.reignofnether.building.production.IUnitProductionItem;
import com.solegendary.reignofnether.building.production.ProductionItem;
import com.solegendary.reignofnether.building.production.StartProductionButton;
import com.solegendary.reignofnether.building.production.StopProductionButton;
import com.solegendary.reignofnether.hud.buttons.UnitSpawnButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.hud.HudClientboundPacket;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.resources.Resources;
import com.solegendary.reignofnether.resources.ResourcesServerEvents;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** A ship as a unit with a price: the sandbox spawn button, and what its faction's shipyard builds. */
public class ShipProd extends ProductionItem implements IUnitProductionItem {

    private static final String PREFIX = "ship_";
    private static final String NO_BERTH = "building.reignofnether.no_water_for_ship";
    private final ShipPrototype.Hull hull;
    private final String itemName;
    private final ResourceLocation icon;

    public ShipProd(ShipPrototype.Hull hull) {
        super(ShipPrototype.cost(hull));
        this.hull = hull;
        this.itemName = PREFIX + hull.name().toLowerCase(Locale.ROOT);
        this.icon = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/roce_" + itemName + ".png");
        this.onComplete = (level, shipyard) -> {
            if (level instanceof ServerLevel server)
                launch(server, shipyard);
        };
    }

    /** open water (a Nether ship also takes lava) beside the shipyard with no ship already on it, or null */
    private BlockPos berth(ServerLevel level, ProductionPlacement shipyard) {
        ShipPrototype probe = ShipPrototypeCommand.type(hull).create(level);     // a throwaway ship answers where a hull fits
        BlockPos from = new BlockPos(shipyard.centrePos.getX(), shipyard.originPos.getY(), shipyard.centrePos.getZ());
        return probe.freeWater(from);
    }

    private void launch(ServerLevel level, ProductionPlacement shipyard) {
        BlockPos water = berth(level, shipyard);
        if (water == null) {     // the berth filled up while it was being built: give the price back
            ResourceCost paid = getCost(false, shipyard.ownerName);
            ResourcesServerEvents.addSubtractResources(new Resources(shipyard.ownerName, paid.food, paid.wood, paid.ore));
            HudClientboundPacket.showTempMessageI18n(shipyard.ownerName, NO_BERTH);
            return;
        }
        var ship = UnitServerEvents.spawnMob(ShipPrototypeCommand.type(hull), level, water, shipyard.ownerName);   // spawnMob puts it one above
        // only a rally point the player set: the default one is on dry land
        if (ship instanceof Unit unit && (shipyard.getFinalRallyPoint() != null || shipyard.getRallyPointEntity() != null))
            shipyard.setDelayedRally(unit);
    }

    @Override
    public String getProduceErrorMsg(ProductionPlacement shipyard) {
        return shipyard.getLevel() instanceof ServerLevel server && berth(server, shipyard) == null ? NO_BERTH : null;
    }

    /** the hull a unit name stands for, or null */
    public static ShipPrototype.Hull hullOf(String unitName) {
        for (var hull : ShipPrototype.Hull.values())
            if (unitName.equals(PREFIX + hull.name().toLowerCase(Locale.ROOT))) return hull;
        return null;
    }

    public String getItemName() { return itemName; }

    private List<FormattedCharSequence> tooltip() {
        List<FormattedCharSequence> lines = new ArrayList<>();
        String key = "entity.reignofnether." + itemName;
        lines.add(Component.translatable(key).withStyle(Style.EMPTY.withBold(true)).getVisualOrderText());
        lines.add(ResourceCosts.getFormattedCost(ShipPrototype.cost(hull)));
        lines.add(ResourceCosts.getFormattedPopAndTime(ShipPrototype.cost(hull)));
        lines.add(fcs(""));
        lines.add(Component.translatable(key + ".tooltip1").getVisualOrderText());
        return lines;
    }

    /** what the shipyard's queue shows: a production button's name is its label there */
    private String shipName() {
        return Component.translatable("entity.reignofnether." + itemName).getString();
    }

    public UnitSpawnButton getPlaceButton() {
        return new UnitSpawnButton(itemName, icon, tooltip());
    }

    public StartProductionButton getStartButton(ProductionPlacement prodBuilding, Keybinding hotkey) {
        return new StartProductionButton(shipName(), icon, hotkey, () -> false, () -> true, tooltip(), this);
    }

    public StopProductionButton getCancelButton(ProductionPlacement prodBuilding, boolean first) {
        return new StopProductionButton(shipName(), icon, prodBuilding, this, first);
    }
}

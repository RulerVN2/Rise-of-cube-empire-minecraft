package com.solegendary.reignofnether.unit.units.villagers;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingServerEvents;
import com.solegendary.reignofnether.building.Buildings;
import com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement;
import com.solegendary.reignofnether.building.production.ActiveProduction;
import com.solegendary.reignofnether.building.production.IUnitProductionItem;
import com.solegendary.reignofnether.building.production.ProductionItem;
import com.solegendary.reignofnether.building.production.StartProductionButton;
import com.solegendary.reignofnether.building.production.StopProductionButton;
import com.solegendary.reignofnether.hud.buttons.UnitSpawnButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.research.ResearchClient;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE (Villager): production item for the Steam Engine (first called Steam Tank; internal id steam_tank_unit) (hand-written, not generated). */
public class SteamTankProd extends ProductionItem implements IUnitProductionItem {

    public final static String itemName = "Steam Engine";
    public final static ResourceCost cost = ResourceCosts.STEAM_TANK;
    private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/roce_steam_tank.png");

    public SteamTankProd() {
        super(cost);
        this.onComplete = (Level level, ProductionPlacement placement) -> {
            if (!level.isClientSide())
                placement.produceUnit((ServerLevel) level, EntityRegistrar.STEAM_TANK_UNIT.get(), placement.ownerName, true);
        };
    }

    public String getItemName() {
        return SteamTankProd.itemName;
    }

    private List<FormattedCharSequence> tooltip(boolean withCost) {
        List<FormattedCharSequence> lines = new ArrayList<>();
        lines.add(Component.translatable("entity.reignofnether.steam_tank_unit").withStyle(Style.EMPTY.withBold(true)).getVisualOrderText());
        if (withCost) {
            lines.add(ResourceCosts.getFormattedCost(cost));
            lines.add(ResourceCosts.getFormattedPopAndTime(cost));
        } else {
            lines.add(FormattedCharSequence.EMPTY);
        }
        lines.add(fcs(""));
        lines.add(Component.translatable("entity.reignofnether.steam_tank_unit.tooltip1").getVisualOrderText());
        lines.add(Component.translatable("entity.reignofnether.steam_tank_unit.tooltip2").getVisualOrderText());
        return lines;
    }

    public UnitSpawnButton getPlaceButton() {
        return new UnitSpawnButton(itemName, ICON, tooltip(false));
    }

    public StartProductionButton getStartButton(ProductionPlacement prodBuilding, Keybinding hotkey) {
        return new StartProductionButton(
            SteamTankProd.itemName,
            ICON,
            hotkey,
            () -> false,
            () -> BuildingClientEvents.hasFinishedBuilding(Buildings.CASTLE) || ResearchClient.hasCheat("modifythephasevariance"),
            tooltip(true),
            this
        );
    }

    public StopProductionButton getCancelButton(ProductionPlacement prodBuilding, boolean first) {
        return new StopProductionButton(SteamTankProd.itemName, ICON, prodBuilding, this, first);
    }
}

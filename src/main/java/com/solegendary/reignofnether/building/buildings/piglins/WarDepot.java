package com.solegendary.reignofnether.building.buildings.piglins;

import com.solegendary.reignofnether.api.ReignOfNetherRegistries;
import com.solegendary.reignofnether.building.*;
import com.solegendary.reignofnether.building.addon.GarrisonableBuildingAddon;
import com.solegendary.reignofnether.building.buildings.shared.AbstractFarm;
import com.solegendary.reignofnether.building.buildings.shared.AbstractStockpile;
import com.solegendary.reignofnether.building.production.ProductionBuilding;
import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.keybinds.Keybindings;
import com.solegendary.reignofnether.research.ResearchClient;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.util.MyRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE (Nether): War Depot, the Nether "mill": while one is finished, new Nether infantry and adult Hoglins cost 15% less (RoceBuildingPerks.depotApplies, RoceTech.adjustCost). Schematic roce_war_depot_nether. */
public class WarDepot extends ProductionBuilding {

    public final static String buildingName = "War Depot";
    public final static String structureName = "roce_war_depot_nether";
    public final static ResourceCost cost = ResourceCosts.WAR_DEPOT;

    public WarDepot() {
        super(structureName, cost, false);
        this.name = buildingName;
        this.portraitBlock = Blocks.GILDED_BLACKSTONE;
        this.icon = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/gilded_blackstone.png");
        this.maxHealth = 200.0d;
        this.startingBlockTypes.add(Blocks.POLISHED_BLACKSTONE_BRICKS);
        this.startingBlockTypes.add(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS);
        this.startingBlockTypes.add(Blocks.CRIMSON_PLANKS);
    }

    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        return new BuildingPlaceButton(
                Component.translatable("buildings.reignofnether.war_depot").getString(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/gilded_blackstone.png"),
                hotkey,
                () -> BuildingClientEvents.getBuildingToPlace() == Buildings.WAR_DEPOT,
                () -> false,
                () -> BuildingClientEvents.hasFinishedBuilding(Buildings.BASTION) ||
                        ResearchClient.hasCheat("modifythephasevariance"),
                List.of(
                        Component.translatable("buildings.reignofnether.war_depot").withStyle(Style.EMPTY.withBold(true)).getVisualOrderText(),
                        ResourceCosts.getFormattedCost(cost),
                        fcs(""),
                        Component.translatable("buildings.reignofnether.war_depot.tooltip1").getVisualOrderText(),
                        Component.translatable("buildings.reignofnether.war_depot.tooltip2").getVisualOrderText()
                ),
                this
        );
    }
}

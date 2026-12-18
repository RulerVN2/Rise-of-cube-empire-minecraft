package com.solegendary.reignofnether.building.buildings.villagers;

import com.solegendary.reignofnether.api.ReignOfNetherRegistries;
import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.building.BuildingPlaceButton;
import com.solegendary.reignofnether.building.Buildings;
import com.solegendary.reignofnether.building.production.ProductionBuilding;
import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.keybinds.Keybindings;
import com.solegendary.reignofnether.research.ResearchClient;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.tutorial.TutorialClientEvents;
import com.solegendary.reignofnether.tutorial.TutorialStage;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;

public class GovernorCenter extends ProductionBuilding {

    public final static String buildingName = "Governor Center";
    public final static String structureName = "roce_mill_human";
    public final static ResourceCost cost = ResourceCosts.GOVERNOR_CENTER;

    public GovernorCenter() {
        super(structureName, cost, false);
        this.name = buildingName;
        this.portraitBlock = Blocks.LECTERN;
        this.icon = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/lectern_sides.png");

        this.startingBlockTypes.add(Blocks.OAK_PLANKS);

        this.explodeChance = 0.2f;
        this.maxHealth = 200d;
        this.canAcceptResources = true; // old mod Mill: workers drop off food here
        this.productions.add(ProductionItems.RESEARCH_ROCE_DRILL_TRAINING, Keybindings.abilitySlot1); // ROCE tech (tools/gen_roce_techs.py)

    }


    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        ResourceLocation key = ReignOfNetherRegistries.BUILDING.getKey(this);
        String name = key != null ? Component.translatable("buildings." + getFaction().getName() + "." + key.getNamespace() + "." + key.getPath()).getString() : buildingName;
        return new BuildingPlaceButton(
                name,
                ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/lectern_sides.png"),
                hotkey,
                () -> BuildingClientEvents.getBuildingToPlace() == Buildings.GOVERNOR_CENTER,
                () -> !TutorialClientEvents.isAtOrPastStage(TutorialStage.EXPLAIN_BUILDINGS),
                () -> BuildingClientEvents.hasFinishedBuilding(Buildings.BARRACKS) ||
                        ResearchClient.hasCheat("modifythephasevariance"),
                List.of(
                        Component.translatable("buildings.reignofnether.governor_center").withStyle(Style.EMPTY.withBold(true)).getVisualOrderText(),
                        ResourceCosts.getFormattedCost(cost),
                        fcs(""),
                        Component.translatable("buildings.reignofnether.governor_center.tooltip1").getVisualOrderText(),
                        Component.translatable("buildings.reignofnether.governor_center.tooltip2").getVisualOrderText(),
                        Component.translatable("buildings.reignofnether.governor_center.tooltip3").getVisualOrderText(),
                        fcs(""),
                        Component.translatable("buildings.reignofnether.governor_center.tooltip4").getVisualOrderText()
                ),
                this
        );
    }
}

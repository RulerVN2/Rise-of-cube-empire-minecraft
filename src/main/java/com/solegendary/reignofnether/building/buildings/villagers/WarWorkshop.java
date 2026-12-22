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

public class WarWorkshop extends ProductionBuilding {

    public final static String buildingName = "War Workshop";
    public final static String structureName = "roce_siege_workshop_human";
    public final static ResourceCost cost = ResourceCosts.WAR_WORKSHOP;

    public WarWorkshop() {
        super(structureName, cost, false);
        this.name = buildingName;
        this.portraitBlock = Blocks.SMITHING_TABLE;
        this.icon = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/dispenser_front.png");

        this.startingBlockTypes.add(Blocks.POLISHED_ANDESITE);

        this.explodeChance = 0.2f;
        this.maxHealth = 200d;

        this.productions.add(ProductionItems.ROCKET_SOLDIER, Keybindings.abilitySlot1);
        this.productions.add(ProductionItems.GYRODYNE, Keybindings.abilitySlot2);
        this.productions.add(ProductionItems.BOMBARD_CANNON, Keybindings.abilitySlot3);
        this.productions.add(ProductionItems.STEAM_TANK, Keybindings.abilitySlot6);   // needs a Castle
        this.productions.add(ProductionItems.RESEARCH_ROCE_SIEGE_ORDNANCE, Keybindings.abilitySlot4); // ROCE tech (tools/gen_roce_techs.py)
        this.productions.add(ProductionItems.RESEARCH_ROCE_REINFORCED_FRAME, Keybindings.abilitySlot5); // ROCE tech (tools/gen_roce_techs.py)
        this.productions.add(ProductionItems.RESEARCH_ROCE_PRESSURE_GAUGE, Keybindings.abilitySlot7);   // Musketeer range
    }


    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        ResourceLocation key = ReignOfNetherRegistries.BUILDING.getKey(this);
        String name = key != null ? Component.translatable("buildings." + getFaction().getName() + "." + key.getNamespace() + "." + key.getPath()).getString() : buildingName;
        return new BuildingPlaceButton(
                name,
                ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/dispenser_front.png"),
                hotkey,
                () -> BuildingClientEvents.getBuildingToPlace() == Buildings.WAR_WORKSHOP,
                () -> !TutorialClientEvents.isAtOrPastStage(TutorialStage.EXPLAIN_BUILDINGS),
                () -> BuildingClientEvents.hasFinishedBuilding(Buildings.BARRACKS) ||
                        ResearchClient.hasCheat("modifythephasevariance"),
                List.of(
                        Component.translatable("buildings.reignofnether.war_workshop").withStyle(Style.EMPTY.withBold(true)).getVisualOrderText(),
                        ResourceCosts.getFormattedCost(cost),
                        fcs(""),
                        Component.translatable("buildings.reignofnether.war_workshop.tooltip1").getVisualOrderText(),
                        Component.translatable("buildings.reignofnether.war_workshop.tooltip2").getVisualOrderText(),
                        Component.translatable("buildings.reignofnether.war_workshop.tooltip3").getVisualOrderText(),
                        fcs(""),
                        Component.translatable("buildings.reignofnether.war_workshop.tooltip4").getVisualOrderText()
                ),
                this
        );
    }
}

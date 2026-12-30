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

public class Stable extends ProductionBuilding {

    public final static String buildingName = "Stable";
    public final static String structureName = "roce_stable_human";
    public final static ResourceCost cost = ResourceCosts.STABLE;

    public Stable() {
        super(structureName, cost, false);
        this.name = buildingName;
        this.portraitBlock = Blocks.HAY_BLOCK;
        this.icon = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/saddle.png");

        this.startingBlockTypes.add(Blocks.SPRUCE_PLANKS);

        this.explodeChance = 0.2f;
        this.maxHealth = 150d;

        this.productions.add(ProductionItems.STEAM_CHARIOT, Keybindings.abilitySlot1);   // ROCE: in the Llama's place
        this.productions.add(ProductionItems.KNIGHT, Keybindings.abilitySlot2);
    }


    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        ResourceLocation key = ReignOfNetherRegistries.BUILDING.getKey(this);
        String name = key != null ? Component.translatable("buildings." + getFaction().getName() + "." + key.getNamespace() + "." + key.getPath()).getString() : buildingName;
        return new BuildingPlaceButton(
                name,
                ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/saddle.png"),
                hotkey,
                () -> BuildingClientEvents.getBuildingToPlace() == Buildings.STABLE,
                () -> !TutorialClientEvents.isAtOrPastStage(TutorialStage.EXPLAIN_BUILDINGS),
                () -> BuildingClientEvents.hasFinishedBuilding(Buildings.TOWN_CENTRE) ||
                        ResearchClient.hasCheat("modifythephasevariance"),
                List.of(
                        Component.translatable("buildings.reignofnether.stable").withStyle(Style.EMPTY.withBold(true)).getVisualOrderText(),
                        ResourceCosts.getFormattedCost(cost),
                        fcs(""),
                        Component.translatable("buildings.reignofnether.stable.tooltip1").getVisualOrderText(),
                        Component.translatable("buildings.reignofnether.stable.tooltip2").getVisualOrderText(),
                        fcs(""),
                        Component.translatable("buildings.reignofnether.stable.tooltip3").getVisualOrderText()
                ),
                this
        );
    }
}

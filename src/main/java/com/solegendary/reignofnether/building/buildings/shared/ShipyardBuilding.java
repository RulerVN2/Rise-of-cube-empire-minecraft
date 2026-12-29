package com.solegendary.reignofnether.building.buildings.shared;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.Building;
import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.building.BuildingPlaceButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.resources.ResourceCosts;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.util.List;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE: the four shipyards. Built half over water (see BuildingValidators), sandbox only, they train nothing yet. */
public class ShipyardBuilding extends Building {

    private final String id;

    public ShipyardBuilding(String id, String name, String structure, Block portrait, Block... startingBlocks) {
        super(structure, ResourceCosts.SHIPYARD, false);
        this.id = id;
        this.name = name;
        this.portraitBlock = portrait;
        this.icon = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/blocks/roce_" + id + ".png");
        this.startingBlockTypes.addAll(List.of(startingBlocks));
        this.explodeChance = 0.2f;
        this.maxHealth = 200d;
    }

    @Override
    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        String key = "buildings.reignofnether." + id;
        return new BuildingPlaceButton(
                Component.translatable(key).getString(), icon, hotkey,
                () -> BuildingClientEvents.getBuildingToPlace() == this,
                () -> false,
                () -> true,
                List.of(
                        Component.translatable(key).withStyle(Style.EMPTY.withBold(true)).getVisualOrderText(),
                        ResourceCosts.getFormattedCost(cost),
                        fcs(""),
                        Component.translatable("buildings.reignofnether.shipyard_common.tooltip1").getVisualOrderText(),
                        Component.translatable("buildings.reignofnether.shipyard_common.tooltip2").getVisualOrderText()
                ),
                this
        );
    }
}

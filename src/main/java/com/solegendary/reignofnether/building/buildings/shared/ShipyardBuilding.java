package com.solegendary.reignofnether.building.buildings.shared;

import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.building.Building;
import com.solegendary.reignofnether.building.BuildingPlaceButton;
import com.solegendary.reignofnether.building.Buildings;
import com.solegendary.reignofnether.faction.Factions;
import com.solegendary.reignofnether.research.ResearchClient;
import com.solegendary.reignofnether.building.production.ProductionBuilding;
import com.solegendary.reignofnether.building.production.ProductionItem;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.keybinds.Keybindings;
import com.solegendary.reignofnether.resources.ResourceCosts;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.util.List;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE: the four shipyards. Built half over water (see BuildingValidators), built by workers; each builds its faction's four ships and, once its greatest building stands, an elite warship. */
public class ShipyardBuilding extends ProductionBuilding {

    private final String id;

    public ShipyardBuilding(String id, String name, String structure, Block portrait, String iconBlock, List<ProductionItem> ships, Block... startingBlocks) {
        super(structure, ResourceCosts.SHIPYARD, false);
        this.id = id;
        this.name = name;
        this.portraitBlock = portrait;
        // "side" of a vanilla block, or "reignofnether:side" of one of the mod's own
        String[] face = iconBlock.contains(":") ? iconBlock.split(":") : new String[] {"minecraft", iconBlock};
        this.icon = ResourceLocation.fromNamespaceAndPath(face[0], "textures/block/" + face[1] + ".png");
        this.startingBlockTypes.addAll(List.of(startingBlocks));
        this.explodeChance = 0.2f;
        this.maxHealth = 200d;
        Keybinding[] slots = {Keybindings.abilitySlot1, Keybindings.abilitySlot2, Keybindings.abilitySlot3, Keybindings.abilitySlot4, Keybindings.abilitySlot5};
        for (int i = 0; i < ships.size(); i++)
            this.productions.add(ships.get(i), slots[i]);
    }

    protected boolean unlocked() {
        return BuildingClientEvents.hasFinishedBuilding(capitol()) || ResearchClient.hasCheat("modifythephasevariance");
    }

    /** like the other worker buildings, a shipyard needs its faction's first building */
    private Building capitol() {
        var faction = getFaction();
        if (faction.equals(Factions.MONSTERS)) return Buildings.MAUSOLEUM;
        if (faction.equals(Factions.PIGLINS)) return Buildings.CENTRAL_PORTAL;
        return faction.equals(Factions.ILLAGERS) ? Buildings.GREAT_TENT : Buildings.TOWN_CENTRE;
    }

    @Override
    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        String key = "buildings.reignofnether." + id;
        return new BuildingPlaceButton(
                Component.translatable(key).getString(), icon, hotkey,
                () -> BuildingClientEvents.getBuildingToPlace() == this,
                () -> false,
                this::unlocked,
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

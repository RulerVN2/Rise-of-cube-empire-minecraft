package com.solegendary.reignofnether.building.buildings.illagers;

import com.solegendary.reignofnether.ability.abilities.PackUpWarCamp;
import com.solegendary.reignofnether.building.BuildingPlaceButton;
import com.solegendary.reignofnether.building.production.ProductionBuilding;
import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.keybinds.Keybindings;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/** ROCE (Illager): Mini War Camp, the deployed form of the War Wagon. Never built from the menu (no place button);
 *  it trains Raider / Vindicator / Pillager and can be packed back into a wagon (see roce/WarWagon). Schematic: roce_mini_war_camp_nomad. */
public class MiniWarCamp extends ProductionBuilding {

    public final static String buildingName = "Mini War Camp";
    public final static String structureName = "roce_mini_war_camp_nomad";
    public final static ResourceCost cost = ResourceCosts.WAR_CAMP;   // never charged: placed by the wagon, not bought

    public MiniWarCamp() {
        super(structureName, cost, false);
        this.name = buildingName;
        this.portraitBlock = Blocks.SPRUCE_PLANKS;
        this.icon = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/spruce_planks.png");
        this.maxHealth = 120.0d;
        this.startingBlockTypes.add(Blocks.SPRUCE_PLANKS);
        this.startingBlockTypes.add(Blocks.DARK_OAK_PLANKS);
        this.startingBlockTypes.add(Blocks.STONE_BRICKS);
        this.abilities.add(new PackUpWarCamp(), Keybindings.hotkey1);
        this.productions.add(ProductionItems.RAIDER, Keybindings.abilitySlot1);
        this.productions.add(ProductionItems.VINDICATOR, Keybindings.abilitySlot2);
        this.productions.add(ProductionItems.PILLAGER, Keybindings.abilitySlot3);
    }

    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        return new BuildingPlaceButton(
                buildingName,
                ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/spruce_planks.png"),
                hotkey,
                () -> false,
                () -> false,
                () -> false,
                List.of(Component.translatable("buildings.reignofnether.mini_war_camp").getVisualOrderText()),
                this
        );
    }
}

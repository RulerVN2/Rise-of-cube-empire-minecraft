package com.solegendary.reignofnether.building.buildings.villagers;

import com.solegendary.reignofnether.api.ReignOfNetherRegistries;
import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.building.BuildingPlaceButton;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingUtils;
import com.solegendary.reignofnether.building.Buildings;
import com.solegendary.reignofnether.building.addon.GarrisonableBuildingAddon;
import com.solegendary.reignofnether.building.production.ProductionBuilding;
import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.keybinds.Keybindings;
import com.solegendary.reignofnether.research.ResearchClient;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.tutorial.TutorialClientEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;

public class Castle extends ProductionBuilding implements GarrisonableBuildingAddon {
    public final static int MAX_OCCUPANTS = 7;

    public final static String buildingName = "Castle";
    public final static String structureName = "roce_keep_human";
    public final static ResourceCost cost = ResourceCosts.CASTLE;

    public Castle() {
        super(structureName, cost, false);
        this.name = buildingName;
        this.portraitBlock = Blocks.COBBLESTONE;
        this.icon = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/cobblestone.png");

        this.buildTimeModifier = 0.5f;
        this.maxHealth = 800d;

        this.startingBlockTypes.add(Blocks.STONE_BRICKS);
        this.startingBlockTypes.add(Blocks.STONE_BRICK_WALL);
        this.startingBlockTypes.add(Blocks.SPRUCE_SLAB);
        this.startingBlockTypes.add(Blocks.SPRUCE_PLANKS);
        this.startingBlockTypes.add(Blocks.DARK_OAK_PLANKS);

        this.productions.add(ProductionItems.BOOMHAND_GUNNER, Keybindings.abilitySlot1);

        setActiveAddon(GarrisonableBuildingAddon.class, this, true);
    }

    

    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        ResourceLocation key = ReignOfNetherRegistries.BUILDING.getKey(this);
        String name = key != null ? Component.translatable("buildings." + getFaction().getName() + "." + key.getNamespace() + "." + key.getPath()).getString() : buildingName;
        return new BuildingPlaceButton(name,
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/cobblestone.png"),
            hotkey,
            () -> BuildingClientEvents.getBuildingToPlace() == Buildings.CASTLE,
            TutorialClientEvents::isEnabled,
            () -> (
                BuildingClientEvents.hasFinishedBuilding(Buildings.LIBRARY)
                    && BuildingClientEvents.hasFinishedBuilding(Buildings.BARRACKS)
                    && BuildingClientEvents.hasFinishedBuilding(Buildings.BLACKSMITH)
            ) || ResearchClient.hasCheat("modifythephasevariance"),
            List.of(Component.translatable("buildings.reignofnether.castle").withStyle(Style.EMPTY.withBold(true)).getVisualOrderText(),
                ResourceCosts.getFormattedCost(cost),
                fcs(""),
                Component.translatable("buildings.reignofnether.castle.tooltip1").getVisualOrderText(),
                Component.translatable("buildings.reignofnether.castle.tooltip2").getVisualOrderText(),
                Component.translatable("buildings.reignofnether.castle.tooltip4", MAX_OCCUPANTS).getVisualOrderText(),
                fcs(""),
                Component.translatable("buildings.reignofnether.castle.tooltip5").getVisualOrderText()
            ),
            this
        );
    }

    public int getAttackRange() {
        return 30;
    }

    // bonus for units attacking garrisoned units
    public int getExternalAttackRangeBonus() {
        return 15;
    }

    @Override
    public boolean canDestroyBlock(BlockPos relativeBp, BuildingPlacement placement) {
        return relativeBp.getY() != 15 && relativeBp.getY() != 17;
    }

    @Override
    public BlockPos getEntryPosition(BuildingPlacement placement) {
        return placement.originPos.offset(BuildingUtils.rotatePos(new BlockPos(5, 16, 5), placement.rotation));
    }

    @Override
    public BlockPos getExitPosition(BuildingPlacement placement) {
        return placement.originPos.offset(BuildingUtils.rotatePos(new BlockPos(5, 2, 5), placement.rotation));
    }

    @Override
    public int getCapacity() { return MAX_OCCUPANTS; }

    @Override
    public BlockPos getIndoorSpawnPoint(ServerLevel level, BuildingPlacement placement) {
        return getExitPosition(placement);
    }
}

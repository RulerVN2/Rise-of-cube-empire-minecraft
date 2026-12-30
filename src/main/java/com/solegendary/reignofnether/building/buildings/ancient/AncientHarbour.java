package com.solegendary.reignofnether.building.buildings.ancient;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.BuildingPlaceButton;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.buildings.shared.ShipyardBuilding;
import com.solegendary.reignofnether.building.production.ProductionItem;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.registrars.BlockRegistrar;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;

import java.util.List;

/** ROCE (Ancient): the shipyard of the Ancient faction, a shore building like the other four. Schematic, core block and icon of the project owner.
 *  Like the other Ancient buildings it asks for no first building. */
public class AncientHarbour extends ShipyardBuilding {

    public AncientHarbour(List<ProductionItem> ships) {
        super("ancient_harbour", "Ancient Harbour", "roce_ancient_harbour", Blocks.POLISHED_DEEPSLATE, "stone", ships,
                Blocks.DEEPSLATE_BRICKS, Blocks.SPRUCE_PLANKS);
        this.icon = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/ancient_harbour.png");
    }

    /** the core block of the pack is the portrait; blocks are only there once the registry has run */
    private void usePortraitCore() {
        if (BlockRegistrar.ANCIENT_HARBOUR_CORE.isPresent())
            this.portraitBlock = BlockRegistrar.ANCIENT_HARBOUR_CORE.get();
    }

    @Override
    public BuildingPlacement createBuildingPlacement(Level level, BlockPos pos, Rotation rotation, String ownerName) {
        usePortraitCore();
        return super.createBuildingPlacement(level, pos, rotation, ownerName);
    }

    @Override
    protected boolean unlocked() { return true; }

    @Override
    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        usePortraitCore();
        return super.getBuildButton(hotkey);
    }
}

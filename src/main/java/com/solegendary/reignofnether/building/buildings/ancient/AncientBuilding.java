package com.solegendary.reignofnether.building.buildings.ancient;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.*;
import com.solegendary.reignofnether.building.production.ProductionBuilding;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE (Ancient): a building of the Ancient faction. Schematics, core blocks and icons of the project owner
 *  (custom_buildings/ancient/). What it trains is added where it is registered (Buildings). */
public class AncientBuilding extends ProductionBuilding {
    private final String id;
    private final Supplier<RegistryObject<Block>> core;
    private final ResourceLocation buttonIcon;

    public AncientBuilding(String id, String name, ResourceCost cost, boolean capitol, double health, Supplier<RegistryObject<Block>> core, Block... starting) {
        super(id, cost, capitol);
        this.id = id;
        this.core = core;
        this.name = name;
        this.maxHealth = health;
        this.explodeChance = 0.1f;
        this.portraitBlock = Blocks.POLISHED_DEEPSLATE;
        this.buttonIcon = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/" + id + ".png");
        this.icon = buttonIcon;
        for (Block block : starting)
            this.startingBlockTypes.add(block);
    }

    /** keeps the time to put one up where it was when its drawing changed to more or fewer blocks */
    public AncientBuilding buildTime(float modifier) {
        this.buildTimeModifier = modifier;
        return this;
    }

    /** the core block of the pack is the building's portrait; blocks are only there once the registry has run */
    private void usePortraitCore() {
        if (core.get().isPresent())
            this.portraitBlock = core.get().get();
    }

    @Override
    public BuildingPlacement createBuildingPlacement(Level level, BlockPos pos, Rotation rotation, String ownerName) {
        usePortraitCore();
        return super.createBuildingPlacement(level, pos, rotation, ownerName);
    }

    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        usePortraitCore();
        String key = "buildings.reignofnether." + id;
        List<FormattedCharSequence> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable(key).withStyle(Style.EMPTY.withBold(true)).getVisualOrderText());
        tooltip.add(ResourceCosts.getFormattedCost(cost));
        if (cost.population > 0)
            tooltip.add(ResourceCosts.getFormattedPop(cost));
        tooltip.add(fcs(""));
        tooltip.add(Component.translatable(key + ".tooltip1").getVisualOrderText());
        return new BuildingPlaceButton(
                Component.translatable(key).getString(),
                buttonIcon,
                hotkey,
                () -> BuildingClientEvents.getBuildingToPlace() == this,
                () -> false,
                () -> true,
                tooltip,
                this
        );
    }
}

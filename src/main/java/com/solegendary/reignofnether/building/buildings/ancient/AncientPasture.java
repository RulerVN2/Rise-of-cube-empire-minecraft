package com.solegendary.reignofnether.building.buildings.ancient;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.*;
import com.solegendary.reignofnether.building.buildings.placements.PasturePlacement;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.util.MyRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;

import java.util.List;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE (Ancient): the Pasture, the faction's food building. Twice the price of a Farm, for two workers instead of one.
 *  Schematic of the project owner (custom_buildings/ancient/Ancient_Pasture.schem). */
public class AncientPasture extends Building {

    public final static String buildingName = "Ancient Pasture";
    public final static String structureName = "ancient_pasture";
    public final static ResourceCost cost = ResourceCosts.PASTURE;
    private final static ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/ancient/ancient_pasture.png");

    public AncientPasture() {
        super(structureName, cost, false);
        this.name = buildingName;
        this.portraitBlock = Blocks.HAY_BLOCK;      // the core block of the pack once the registry has run (createBuildingPlacement)
        this.icon = ICON;
        this.maxHealth = 130.0d;
        this.explodeChance = 0;
        this.buildTimeModifier = 1.08f;         // 93 blocks, 100 before the redraw
        this.startingBlockTypes.add(Blocks.DARK_OAK_FENCE);
        this.startingBlockTypes.add(Blocks.POLISHED_DEEPSLATE);
    }

    @Override
    public BuildingPlacement createBuildingPlacement(Level level, BlockPos pos, Rotation rotation, String ownerName) {
        if (com.solegendary.reignofnether.registrars.BlockRegistrar.ANCIENT_PASTURE_CORE.isPresent())
            this.portraitBlock = com.solegendary.reignofnether.registrars.BlockRegistrar.ANCIENT_PASTURE_CORE.get();
        return new PasturePlacement(this, level, pos, rotation, ownerName, BuildingUtils.getAbsoluteBlockData(getRelativeBlockData(level), level, pos, rotation), isCapitol);
    }

    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        return new BuildingPlaceButton(
                Component.translatable("buildings.reignofnether.ancient_pasture").getString(),
                ICON,
                hotkey,
                () -> BuildingClientEvents.getBuildingToPlace() == Buildings.ANCIENT_PASTURE,
                () -> false,
                () -> true,
                List.of(
                        Component.translatable("buildings.reignofnether.ancient_pasture").withStyle(Style.EMPTY.withBold(true)).getVisualOrderText(),
                        Component.translatable("buildings.reignofnether.ancient_pasture.tooltip0",
                                (com.solegendary.reignofnether.research.ResearchClient.hasResearch(com.solegendary.reignofnether.building.production.ProductionItems.RESEARCH_ANCIENT_PASTURE_DISCOUNT)
                                        ? Math.round(cost.wood * com.solegendary.reignofnether.roce.RoceTech.ANCIENT_PASTURE_DISCOUNT) : cost.wood)).withStyle(MyRenderer.iconStyle).getVisualOrderText(),
                        fcs(""),
                        Component.translatable("buildings.reignofnether.ancient_pasture.tooltip1").getVisualOrderText(),
                        Component.translatable("buildings.reignofnether.ancient_pasture.tooltip2").getVisualOrderText()
                ),
                this
        );
    }
}

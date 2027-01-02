package com.solegendary.reignofnether.building.buildings.ancient;

import com.solegendary.reignofnether.ability.abilities.Sacrifice;
import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.building.BuildingPlaceButton;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.addon.NightSourceAddon;
import com.solegendary.reignofnether.building.addon.RangeIndicatorAddon;
import com.solegendary.reignofnether.building.buildings.monsters.SculkCatalyst;
import com.solegendary.reignofnether.building.buildings.placements.SculkCatalystPlacement;
import com.solegendary.reignofnether.cursor.CursorClientEvents;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.util.MiscUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/** ROCE (Ancient): the Sculk Catalyst of the Ancient faction. Its own structure; the same cost, sculk, health and Sacrifice
 *  as the original, but it does not turn the surroundings to night. The original stays with its own faction. */
public class AncientSculkCatalyst extends SculkCatalyst {
    public final static String buildingName = "Ancient Sculk Catalyst";

    public AncientSculkCatalyst() {
        super();
        ((com.solegendary.reignofnether.building.Building) this).structureName = "ancient_sculk_catalyst";   // SculkCatalyst's static field hides it
        this.buildTimeModifier = 0.9f;          // 40 blocks, 36 in the shared drawing
        this.name = buildingName;
        setActiveAddon(NightSourceAddon.class, this, false);
    }

    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        String key = "buildings.reignofnether.ancient_sculk_catalyst";
        return new BuildingPlaceButton(
                Component.translatable(key).getString(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/sculk_catalyst_side.png"),
                hotkey,
                () -> BuildingClientEvents.getBuildingToPlace() == this,
                () -> false,
                () -> true,
                List.of(Component.translatable(key).withStyle(Style.EMPTY.withBold(true)).getVisualOrderText(),
                        ResourceCosts.getFormattedCost(cost),
                        ResourceCosts.getFormattedPop(cost),
                        FormattedCharSequence.EMPTY,
                        Component.translatable(key + ".tooltip1").getVisualOrderText(),
                        Component.translatable(key + ".tooltip2").getVisualOrderText()),
                this
        );
    }

    /** with no night to show, only the sacrifice ring is drawn, while a sacrifice is being picked */
    @Override
    public void updateHighlightBps(BuildingPlacement placement) {
        if (!placement.level.isClientSide())
            return;
        if (placement instanceof SculkCatalystPlacement scp)
            scp.updateSculkBps();
        var highlight = placement.getDataStorage().getData(RangeIndicatorAddon.HIGHLIGHT_BPS_CACHE);
        highlight.clear();
        if (CursorClientEvents.getLeftClickAction() == UnitAction.SACRIFICE)
            highlight.addAll(MiscUtil.getRangeIndicatorCircleBlocks(placement.centrePos, Sacrifice.RANGE - 1, placement.level));
    }
}

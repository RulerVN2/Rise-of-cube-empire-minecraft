package com.solegendary.reignofnether.unit.units.ancient;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement;
import com.solegendary.reignofnether.building.production.IUnitProductionItem;
import com.solegendary.reignofnether.building.production.ProductionItem;
import com.solegendary.reignofnether.building.production.StartProductionButton;
import com.solegendary.reignofnether.building.production.StopProductionButton;
import com.solegendary.reignofnether.hud.buttons.UnitSpawnButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE (Ancient): the training item of one Ancient unit. */
public class AncientProd extends ProductionItem implements IUnitProductionItem {
    private final String itemName, id;
    private final Supplier<? extends EntityType<? extends Mob>> type;

    public AncientProd(String id, String itemName, ResourceCost cost, Supplier<? extends EntityType<? extends Mob>> type) {
        super(cost);
        this.id = id;
        this.itemName = itemName;
        this.type = type;
        this.onComplete = (Level level, ProductionPlacement placement) -> {
            if (!level.isClientSide())
                placement.produceUnit((ServerLevel) level, (EntityType) type.get(), placement.ownerName, true);
        };
    }

    public String getItemName() { return itemName; }
    public EntityType<? extends Mob> entityType() { return type.get(); }

    private ResourceLocation icon() {
        return ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/" + id + ".png");
    }

    private List<FormattedCharSequence> tooltip(boolean withCost) {
        List<FormattedCharSequence> lines = new ArrayList<>();
        String key = "entity.reignofnether." + id + "_unit";
        lines.add(Component.translatable(key).withStyle(Style.EMPTY.withBold(true)).getVisualOrderText());
        if (withCost) {
            lines.add(ResourceCosts.getFormattedCost(defaultCost));
            lines.add(ResourceCosts.getFormattedPopAndTime(defaultCost));
        }
        lines.add(fcs(""));
        lines.add(Component.translatable(key + ".tooltip1").getVisualOrderText());
        lines.add(Component.translatable(key + ".tooltip2").getVisualOrderText());
        return lines;
    }

    public UnitSpawnButton getPlaceButton() { return new UnitSpawnButton(itemName, icon(), tooltip(false)); }

    public StartProductionButton getStartButton(ProductionPlacement prodBuilding, Keybinding hotkey) {
        return new StartProductionButton(itemName, icon(), hotkey, () -> false, () -> true, tooltip(true), this);
    }

    public StopProductionButton getCancelButton(ProductionPlacement prodBuilding, boolean first) {
        return new StopProductionButton(itemName, icon(), prodBuilding, this, first);
    }
}

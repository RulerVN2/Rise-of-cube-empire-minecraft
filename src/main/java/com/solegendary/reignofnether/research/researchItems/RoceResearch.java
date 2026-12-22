package com.solegendary.reignofnether.research.researchItems;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement;
import com.solegendary.reignofnether.building.production.ProdDupeRule;
import com.solegendary.reignofnether.building.production.ProductionItem;
import com.solegendary.reignofnether.building.production.StartProductionButton;
import com.solegendary.reignofnether.building.production.StopProductionButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.research.ResearchClient;
import com.solegendary.reignofnether.research.ResearchServerEvents;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE: a technology of the old mod as a RoN research (one class for all of them; effects in roce/RoceTech.java).
 *  Lang keys: research.reignofnether.&lt;id&gt; and .tooltip1. */
public class RoceResearch extends ProductionItem {
    public final String id;
    public final String itemName;
    private final ResourceLocation icon;
    @Nullable private final Supplier<ProductionItem> requires;

    public RoceResearch(String id, String itemName, ResourceCost cost, ResourceLocation icon, @Nullable Supplier<ProductionItem> requires) {
        super(cost, ProdDupeRule.DISALLOW);
        this.id = id;
        this.itemName = itemName;
        this.icon = icon;
        this.requires = requires;
        this.onComplete = (Level level, ProductionPlacement placement) -> {
            if (!level.isClientSide())
                ResearchServerEvents.addResearch(placement.ownerName, this);
        };
    }

    public String getItemName() { return itemName; }

    public StartProductionButton getStartButton(ProductionPlacement prodBuilding, Keybinding hotkey) {
        return new StartProductionButton(itemName, icon,
            ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/hud/icon_frame_bronze.png"),
            hotkey,
            () -> itemIsBeingProduced(prodBuilding.ownerName) || ResearchClient.hasResearch(this)
                || (requires != null && !ResearchClient.hasResearch(requires.get())),   // a follow-up shows up once the first one is done
            () -> requires == null || ResearchClient.hasResearch(requires.get()),
            List.of(fcs(I18n.get("research.reignofnether." + id), true),
                ResourceCosts.getFormattedCost(defaultCost),
                ResourceCosts.getFormattedTime(defaultCost),
                fcs(""),
                fcs(I18n.get("research.reignofnether." + id + ".tooltip1"))
            ),
            this
        );
    }

    public StopProductionButton getCancelButton(ProductionPlacement prodBuilding, boolean first) {
        return new StopProductionButton(itemName, icon,
            ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/hud/icon_frame_bronze.png"),
            prodBuilding, this, first);
    }
}

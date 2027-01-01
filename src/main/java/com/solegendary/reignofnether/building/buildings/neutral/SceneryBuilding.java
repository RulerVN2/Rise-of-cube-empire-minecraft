package com.solegendary.reignofnether.building.buildings.neutral;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.Building;
import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.building.BuildingPlaceButton;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.faction.Factions;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.resources.ResourceCost;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/**
 * ROCE: a building that is only there to be looked at (and knocked down). The sandbox building panel offers them to
 * map authors; no faction can build them. The list is data/reignofnether/scenery.json, written by
 * tools/import_scenery.py from the owner's building packs.
 */
public class SceneryBuilding extends Building {
    /** the tabs of the building panel, in order */
    public static final List<String> SETS = List.of("outposts", "village", "crown", "command");

    public record Entry(String id, String name, String set, List<String> floor, String portrait) {}

    public final String set;
    private final ResourceLocation iconPath;

    public SceneryBuilding(Entry entry) {
        super(entry.id(), ResourceCost.Building(0, 0, 0, 0), false);
        this.name = entry.name();
        this.set = entry.set();
        this.portraitBlock = block(entry.portrait());
        this.iconPath = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/hud/scenery/" + entry.id() + ".png");
        this.icon = iconPath;
        for (String id : entry.floor())
            this.startingBlockTypes.add(block(id));
    }

    @Override
    public BuildingPlacement createBuildingPlacement(Level level, BlockPos pos, Rotation rotation, String ownerName) {
        BuildingPlacement placement = super.createBuildingPlacement(level, pos, rotation, ownerName);
        placement.selfBuilding = true;          // an author places it, for whichever player: no workers are involved
        return placement;
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.tryParse(id));
    }

    public static List<Entry> catalogue() {
        var stream = SceneryBuilding.class.getResourceAsStream("/data/reignofnether/scenery.json");
        if (stream == null) throw new IllegalStateException("data/reignofnether/scenery.json is missing");
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            List<Entry> entries = new ArrayList<>();
            for (var element : JsonParser.parseReader(reader).getAsJsonArray()) {
                JsonObject o = element.getAsJsonObject();
                List<String> floor = new ArrayList<>();
                JsonArray array = o.getAsJsonArray("floor");
                array.forEach(b -> floor.add(b.getAsString()));
                entries.add(new Entry(o.get("id").getAsString(), o.get("name").getAsString(), o.get("set").getAsString(), floor, o.get("portrait").getAsString()));
            }
            return entries;
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        return new BuildingPlaceButton(name, iconPath, hotkey,
                () -> BuildingClientEvents.getBuildingToPlace() == this,
                () -> false,
                () -> true,
                List.of(
                        Component.translatable("buildings.reignofnether." + structureName).withStyle(Style.EMPTY.withBold(true)).getVisualOrderText(),
                        fcs(""),
                        Component.translatable("buildings.reignofnether.scenery.tooltip").getVisualOrderText()
                ),
                this);
    }
}

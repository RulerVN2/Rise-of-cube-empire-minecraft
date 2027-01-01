package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.building.Building;
import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.building.BuildingUtils;
import com.solegendary.reignofnether.building.Buildings;
import com.solegendary.reignofnether.building.buildings.neutral.SceneryBuilding;
import com.solegendary.reignofnether.building.custombuilding.CustomBuilding;
import com.solegendary.reignofnether.building.custombuilding.CustomBuildingClientEvents;
import com.solegendary.reignofnether.faction.Faction;
import com.solegendary.reignofnether.unit.UnitClientEvents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * ROCE: every building a sandbox author can place, on one panel: a tab per faction, the neutral ones and the author's
 * own, a search box over all of them, who the building will belong to, and the last few used.
 */
public class BuildingPickerScreen extends Screen {
    private static final String KEY = "sandbox.reignofnether.picker.";
    private static final int WIDTH = 410, HEIGHT = 230, COLUMNS = 6, ROWS = 3, CELL_W = 66, CELL_H = 40, RECENT = 8;

    /** one thing that can be placed */
    private record Entry(Building building, com.solegendary.reignofnether.hud.buttons.Button button, String name) {}

    private static final List<Building> recent = new ArrayList<>();
    private static int tab = 0;

    private final List<String> tabNames = new ArrayList<>();
    private final List<List<Entry>> tabs = new ArrayList<>();
    private final Map<Building, String> sizes = new HashMap<>();
    private List<Entry> shown = List.of();
    private String search = "";
    private EditBox box;
    private final List<Button> tabButtons = new ArrayList<>();
    private int left, top, scroll = 0, factionTabs;

    public BuildingPickerScreen() {
        super(Component.translatable(KEY + "title"));
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private void load() {
        tabNames.clear();
        tabs.clear();
        for (Faction faction : SandboxClientEvents.buildingFactions()) {
            List<Entry> entries = new ArrayList<>();
            for (var place : SandboxClientEvents.buildingsOf(faction))
                if (!place.isHidden.get() && !(place.building instanceof CustomBuilding))      // the author's own have their tab
                    entries.add(new Entry(place.building, place, nameOf(place, place.building)));
            if (entries.isEmpty()) continue;
            tabNames.add(I18n.get(KEY + "faction." + faction.key.getPath()));
            tabs.add(entries);
        }
        List<Entry> own = new ArrayList<>();
        for (CustomBuilding cb : CustomBuildingClientEvents.customBuildings)
            own.add(new Entry(cb, cb.getBuildButton(null), cb.name));
        own.sort(java.util.Comparator.comparing(e -> e.name));
        tabNames.add(I18n.get(KEY + "own"));
        tabs.add(own);
        factionTabs = tabs.size();
        for (String set : SceneryBuilding.SETS) {                       // second row of tabs
            List<Entry> entries = new ArrayList<>();
            for (SceneryBuilding b : Buildings.SCENERY)
                if (b.set.equals(set)) {
                    var button = b.getBuildButton(null);
                    entries.add(new Entry(b, button, nameOf(button, b)));
                }
            tabNames.add(I18n.get(KEY + "scenery." + set) + " (" + entries.size() + ")");
            tabs.add(entries);
        }
        tab = Math.min(tab, tabs.size() - 1);
    }

    /** the title of the button's tooltip is the name the player knows */
    private static String nameOf(com.solegendary.reignofnether.hud.buttons.Button button, Building building) {
        if (button.tooltipLines == null || button.tooltipLines.isEmpty()) return building.name;
        String text = plain(button.tooltipLines.get(0)).trim();
        return text.isEmpty() ? building.name : text;
    }

    private static String plain(FormattedCharSequence line) {
        StringBuilder out = new StringBuilder();
        line.accept((i, style, code) -> {
            out.appendCodePoint(code);
            return true;
        });
        return out.toString();
    }

    @Override
    protected void init() {
        load();
        left = (width - WIDTH) / 2;
        top = Math.max(2, (height - HEIGHT) / 2);

        box = new EditBox(font, left + 6, top + 5, 130, 14, Component.empty());
        box.setMaxLength(40);
        box.setValue(search);
        box.setHint(Component.translatable(KEY + "search"));
        box.setResponder(s -> {
            search = s;
            scroll = 0;
            filter();
            markTab();
        });
        addRenderableWidget(box);

        addRenderableWidget(new TurnButton(left + 222, top + 4, 140, 16, SandboxClientEvents.slotLabel(SandboxClientEvents.slot),
                () -> turnOwner(1), () -> turnOwner(-1)));
        addRenderableWidget(Button.builder(Component.literal("✕"), b -> onClose()).bounds(left + WIDTH - 20, top + 4, 16, 16).build());

        tabButtons.clear();

        for (int i = 0; i < tabs.size(); i++) {
            int index = i;
            boolean scenery = i >= factionTabs;
            int w = (WIDTH - 8) / (scenery ? tabs.size() - factionTabs : factionTabs);
            int column = scenery ? i - factionTabs : i;
            Button b = Button.builder(Component.literal(font.plainSubstrByWidth(tabNames.get(i), w - 5)), p -> {
                tab = index;
                scroll = 0;
                search = "";
                rebuildWidgets();
            }).bounds(left + 4 + column * w, top + (scenery ? 40 : 23), w - 1, 16).build();
            tabButtons.add(b);
            addRenderableWidget(b);
        }

        if (tabs.get(tab).isEmpty() && tab == factionTabs - 1)          // no own buildings yet: hand over the tool that makes them
            addRenderableWidget(Button.builder(Component.translatable(KEY + "get_block"), p -> {
                var list = SandboxClientEvents.getCustomBuildingButtons();
                if (!list.isEmpty()) list.get(0).onLeftClick.run();
                onClose();
            }).bounds(left + WIDTH / 2 - 80, top + 110, 160, 20).build());
        filter();
        markTab();
    }

    /** the open tab is greyed, but not while a search is showing all of them */
    private void markTab() {
        for (int i = 0; i < tabButtons.size(); i++)
            tabButtons.get(i).active = i != tab || !search.isEmpty();
    }

    private void turnOwner(int by) {
        SandboxClientEvents.slot = SandboxClientEvents.nextSlot(SandboxClientEvents.slot, by);
        rebuildWidgets();
    }

    private void filter() {
        String wanted = search.toLowerCase(Locale.ROOT).trim();
        if (wanted.isEmpty()) {
            shown = tabs.get(tab);
            return;
        }
        List<Entry> found = new ArrayList<>();
        for (List<Entry> entries : tabs)
            for (Entry e : entries)
                if (e.name.toLowerCase(Locale.ROOT).contains(wanted) && found.stream().noneMatch(f -> f.building == e.building))
                    found.add(e);
        shown = found;
    }

    private List<Entry> recentEntries() {
        List<Entry> out = new ArrayList<>();
        for (Building b : recent)
            tabs.stream().flatMap(List::stream).filter(e -> e.building == b).findFirst().ifPresent(out::add);
        return out;
    }

    private void choose(Entry e) {
        recent.remove(e.building);
        recent.add(0, e.building);
        while (recent.size() > RECENT) recent.remove(recent.size() - 1);
        onClose();
        BuildingClientEvents.setBuildingToPlace(e.building);
    }

    private Entry cellAt(double x, double y) {
        int column = (int) Math.floor((x - left - 7) / CELL_W), row = (int) Math.floor((y - top - 59) / CELL_H);
        if (column < 0 || column >= COLUMNS || row < 0 || row >= ROWS) return null;
        int i = (scroll + row) * COLUMNS + column;
        return i < shown.size() ? shown.get(i) : null;
    }

    private Entry recentAt(double x, double y) {
        int i = (int) Math.floor((x - left - 58) / 22);
        if (i < 0 || y < top + 181 || y >= top + 201) return null;
        List<Entry> list = recentEntries();
        return i < list.size() ? list.get(i) : null;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        Entry e = cellAt(x, y);
        if (e == null) e = recentAt(x, y);
        if (e != null && button == 0) {
            choose(e);
            return true;
        }
        if (e != null && button == 1 && e.building instanceof CustomBuilding && e.button.onRightClick != null) {
            onClose();                              // the author's own building: its settings
            e.button.onRightClick.run();
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double by) {
        int rows = (shown.size() + COLUMNS - 1) / COLUMNS;
        scroll = Math.max(0, Math.min(scroll - (int) Math.signum(by), Math.max(0, rows - ROWS)));
        return true;
    }

    private void icon(GuiGraphics g, Entry e, int x, int y) {
        if (e.building instanceof SceneryBuilding)                      // a picture of the building: worth more room
            g.blit(e.button.iconResource, x - 2, y - 2, 20, 20, 0, 0, 64, 64, 64, 64);
        else
            g.blit(e.button.iconResource, x, y, 0, 0, 16, 16, 16, 16);
    }

    private String size(Building b) {
        return sizes.computeIfAbsent(b, k -> {
            try {
                Vec3i s = BuildingUtils.getBuildingSize(k.getRelativeBlockData(minecraft.level));
                return (s.getX() + 1) + " × " + (s.getY() + 1) + " × " + (s.getZ() + 1);       // corner to corner, both counted
            } catch (Exception ex) {
                return "";
            }
        });
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(left, top, left + WIDTH, top + HEIGHT, 0xF0101010);
        g.drawString(font, I18n.get(KEY + "owner"), left + 218 - font.width(I18n.get(KEY + "owner")), top + 8, 0xC0C0C0);
        Entry over = cellAt(mouseX, mouseY);
        for (int row = 0; row < ROWS; row++)
            for (int column = 0; column < COLUMNS; column++) {
                int i = (scroll + row) * COLUMNS + column;
                if (i >= shown.size()) continue;
                Entry e = shown.get(i);
                int x = left + 7 + column * CELL_W, y = top + 59 + row * CELL_H;
                g.fill(x, y, x + CELL_W - 2, y + CELL_H - 2, e == over ? 0xFF4A4A4A : 0xFF262626);
                icon(g, e, x + CELL_W / 2 - 9, y + 3);
                g.pose().pushPose();
                g.pose().translate(x + CELL_W / 2f - 1, y + 21, 0);
                g.pose().scale(0.7f, 0.7f, 1);
                List<FormattedCharSequence> lines = font.split(Component.literal(e.name), (int) ((CELL_W - 4) / 0.7f));
                for (int line = 0; line < Math.min(2, lines.size()); line++)
                    g.drawString(font, lines.get(line), -font.width(lines.get(line)) / 2, line * 10, 0xFFFFFF);
                g.pose().popPose();
            }
        if (shown.isEmpty())
            g.drawCenteredString(font, I18n.get(KEY + (search.isEmpty() ? "no_own" : "nothing")), left + WIDTH / 2, top + 92, 0xAAAAAA);
        int rows = (shown.size() + COLUMNS - 1) / COLUMNS;
        if (rows > ROWS) {                                                     // where in the list we are
            int track = ROWS * CELL_H - 2, bar = track * ROWS / rows;
            int y = top + 59 + (track - bar) * scroll / (rows - ROWS);
            g.fill(left + WIDTH - 6, y, left + WIDTH - 4, y + bar, 0xFFAAAAAA);
        }

        g.drawString(font, I18n.get(KEY + "recent"), left + 7, top + 187, 0xC0C0C0);
        List<Entry> last = recentEntries();
        for (int i = 0; i < last.size(); i++) {
            g.fill(left + 58 + i * 22, top + 181, left + 78 + i * 22, top + 201, 0xFF262626);
            icon(g, last.get(i), left + 60 + i * 22, top + 183);
        }
        Entry pointed = over != null ? over : recentAt(mouseX, mouseY);
        String about = pointed == null ? I18n.get(KEY + "how") : pointed.name + "   " + size(pointed.building);
        g.drawString(font, font.plainSubstrByWidth(about, WIDTH - 12), left + 7, top + 206, pointed == null ? 0x909090 : 0xFFD83D);
        g.drawString(font, font.plainSubstrByWidth(I18n.get(KEY + (pointed != null && pointed.building instanceof CustomBuilding
                ? "how_own" : "how_place")), WIDTH - 12), left + 7, top + 218, 0x909090);
        super.render(g, mouseX, mouseY, partial);
    }

    /** opens the panel with nothing selected, so that keys typed into it act on nothing */
    static void open(net.minecraft.client.Minecraft mc) {
        BuildingClientEvents.setBuildingToPlace(null);
        BuildingClientEvents.clearSelectedBuildings();
        UnitClientEvents.clearSelectedUnits();
        mc.setScreen(new BuildingPickerScreen());
    }
}

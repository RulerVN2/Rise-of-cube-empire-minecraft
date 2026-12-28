package com.aoe2mod.client;

import com.aoe2mod.building.Building;
import com.aoe2mod.building.BuildingPlacement;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.TrainRecipe;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.entity.WildGameEntity;
import com.aoe2mod.item.BuildingItem;
import com.aoe2mod.network.ModNetwork;
import com.aoe2mod.tech.Age;
import com.aoe2mod.tech.ClientTech;
import com.aoe2mod.tech.QueueItems;
import com.aoe2mod.tech.Tech;
import com.aoe2mod.tech.Techs;
import com.aoe2mod.unit.UnitCommand;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Command mode (G key). In an RTS world this is the RTS camera interface: left drag selects soldiers/villagers, right click orders
 * (move / attack / chop, mine, hunt for villagers), click a building to train, the bottom bar has commands and the build menu
 * (pick a building then click the ground to place, R rotates). In Adventure it is still the old command mode (WASD to move, arrows to rotate).
 */
public class CommandScreen extends Screen {
    /** Selected soldiers / villagers (kept between openings). */
    private static final Set<Integer> SELECTED = new LinkedHashSet<>();
    private static final int GREEN = 0xFF55FF55;
    private static final int PANEL_H = 80;
    private static final int MINIMAP_W = 110;            // leave room for the minimap at bottom right

    private boolean dragging;
    private double dragX0, dragY0, mouseX, mouseY;
    private long lastClickTime;
    private int lastClickId = -1;
    private Vec3 marker;
    private boolean markerAttack;
    private int markerEntity = -1;          // v287: live attack target => the red arrow follows it
    private long markerTime;
    private boolean confirmDisband;
    private Button disbandButton;
    private Button farmButton, plantButton, detonateButton, ejectButton;                          // same cell: Plant shows when an unplanted Wagon Laager is selected, otherwise Farm
    private long plantConfirmUntil;
    /** v443: pixels to raise the vanilla chat box above the bottom-left HUD (0 when not on the RTS command screen). */
    public static int chatLift;
    private static int primaryId = -1;                              // v859: unit id whose portrait shows when several are selected
    private net.minecraft.world.entity.EntityType<?> primaryType;
    private final List<int[]> selCells = new ArrayList<>();        // v451: small cell per selected soldier {x, y, w, h, id}
    private boolean buildOpen;
    /** Build menu tab: 0 = civilian, 1 = military (like AoE2). */
    private static int buildTab;

    private void toggleBuild(int tab) {
        if (buildOpen && buildTab == tab) buildOpen = false;
        else { buildOpen = true; buildTab = tab; }
        RtsPlacement.stop();
        rebuildWidgets();
    }

    private static boolean military(Building b) {
        return switch (b.core) {
            case BARRACKS, STABLE, SIEGE_WORKSHOP, IRON_GOLEM, PORTAL_MILITARY, FORTRESS, WATCH_TOWER, GUARD_TOWER, KEEP, DARK_TOWER, WITCH_HUT, CRYPT, SWAMP_NEST,
                 PALISADE_WALL, STONE_WALL, FORTIFIED_WALL, PALISADE_GATE, STONE_GATE -> true;
            case BRIDGE -> false;
            default -> false;
        };
    }

    /** v754: cell order in the build menu follows RTS / RoN logic (Factions.registerBuildings): main house -> housing -> storage / economy
     *  -> defence towers -> military buildings by progression -> technology -> final building -> market, bridge. Each civ only sees its own. */
    private static final List<Building> BUILD_ORDER = List.of(
            Building.TOWN_CENTER, Building.CENTRAL_PORTAL,                                   // Q: main house (RoN: Town Centre / Mausoleum / Central Portal)
            Building.LUMBER_CAMP, Building.MINING_CAMP, Building.PORTAL,                     // W: kho (RoN: Stockpile)
            Building.HOUSE, Building.PORTAL_BASIC, Building.NETHER_HOUSE,                     // E: housing
            Building.MILL,                                                                    // R: farm / Mill (RoN: Farm)
            Building.WATCH_TOWER, Building.GUARD_TOWER, Building.KEEP, Building.DARK_TOWER,  // T: towers
            Building.BARRACKS, Building.STABLE, Building.HOGLIN_STABLE, Building.SWAMP_NEST, Building.WITCH_HUT,
            Building.FLAME_SPIRE, Building.BASALT_SPRINGS, Building.WITHER_SHRINE, Building.BASTION, Building.CRYPT, Building.SIEGE_WORKSHOP,                   // Y..: military (early -> late)
            Building.BLACKSMITH, Building.IRON_GOLEM_BUILDING, Building.UNIVERSITY,                                          // technology (RoN: Library)
            Building.FORTRESS,                                                                // final building (RoN: Castle / Stronghold / Fortress)
            Building.BRIDGE, Building.MARKET);                                                // RoN: Bridge, Market last

    /** v879: RoN Factions.registerBuildings order per faction (slots 1..10 = Q..P, then L F C X H). Buildings not listed fall back to BUILD_ORDER. */
    private static final java.util.Map<String, List<Building>> RON_ORDER = java.util.Map.of(
            "human", List.of(Building.TOWN_CENTER, Building.LUMBER_CAMP, Building.HOUSE, Building.MILL, Building.WATCH_TOWER, Building.GUARD_TOWER,
                    Building.BARRACKS, Building.BLACKSMITH, Building.WITCH_HUT, Building.UNIVERSITY, Building.KEEP, Building.IRON_GOLEM_BUILDING,
                    Building.BRIDGE, Building.MARKET),
            "horde", List.of(Building.TOWN_CENTER, Building.LUMBER_CAMP, Building.HOUSE, Building.MILL, Building.WATCH_TOWER, Building.GUARD_TOWER,
                    Building.BARRACKS, Building.CRYPT, Building.SWAMP_NEST, Building.BLACKSMITH, Building.KEEP, Building.BRIDGE, Building.MARKET),
            "nomad", List.of(Building.TOWN_CENTER, Building.LUMBER_CAMP, Building.HOUSE, Building.MILL, Building.WATCH_TOWER, Building.GUARD_TOWER,
                    Building.BARRACKS, Building.BLACKSMITH, Building.WITCH_HUT, Building.UNIVERSITY, Building.KEEP, Building.IRON_GOLEM_BUILDING,
                    Building.BRIDGE, Building.MARKET),
            "nether", List.of(Building.CENTRAL_PORTAL, Building.PORTAL, Building.PORTAL_BASIC, Building.NETHER_HOUSE, Building.MILL, Building.DARK_TOWER,
                    Building.BASTION, Building.HOGLIN_STABLE, Building.FLAME_SPIRE, Building.WITHER_SHRINE, Building.BASALT_SPRINGS,
                    Building.FORTRESS, Building.BRIDGE, Building.MARKET));

    private static int orderOf(Building b) {
        List<Building> ron = RON_ORDER.get(ClientTech.civ);
        if (ron != null) { int k = ron.indexOf(b); if (k >= 0) return k; return ron.size() + BUILD_ORDER.indexOf(b) + 1 + (BUILD_ORDER.indexOf(b) < 0 ? b.ordinal() + 100 : 0); }
        int i = BUILD_ORDER.indexOf(b);
        return i < 0 ? BUILD_ORDER.size() + b.ordinal() : i;
    }

    private static Building[] tabList() {
        return java.util.Arrays.stream(Building.values()).filter(b -> !b.isWall() && !b.core.isGate() && !superseded(b) && !civLacks(b))
                .sorted(java.util.Comparator.comparingInt(CommandScreen::orderOf)).toArray(Building[]::new);
    }

    /** Upgraded old buildings are hidden from the build menu (built ones remain): Watch Tower -> Guard Tower -> Keep, Stone Wall -> Fortified Wall. */
    /** Buildings exclusive to another civ (e.g. Xenon Hospital Byzantines only) are hidden from the build menu. */
    private static boolean civLacks(Building b) {
        com.aoe2mod.civ.Civ c = com.aoe2mod.civ.Civ.byId(ClientTech.civ);
        return b == Building.MINING_CAMP || b == Building.PORTAL_MILITARY || b == Building.PORTAL_BLUE    // v664: these two portals only come from converting a plain Portal (like RoN)
                || c != null && !c.has(b.id);   // v548: Mining Camp merged into Storage Pit (Lumber Camp)
    }

    private static boolean superseded(Building b) {
        return switch (b) {
            case WATCH_TOWER -> ClientTech.techs.contains("guard_tower");      // v595: towers share 1 cell, only the researched tier shows
            case GUARD_TOWER -> !ClientTech.techs.contains("guard_tower") || ClientTech.techs.contains("keep");
            case STONE_WALL -> ClientTech.techs.contains("fortified_wall");
            default -> false;
        };
    }

    /** ONE button toggles between civilian and military buildings (like AoE2): the label is the page it goes to, the tooltip says which page is shown. */
    private void addTabButtons(int x, int y, int w, int h, List<net.minecraft.client.gui.components.AbstractWidget> into, boolean shortLabel) {
        int other = 1 - buildTab;
        String key = other == 0 ? "gui.aoe2.build.tab.civil" : "gui.aoe2.build.tab.military";
        Component label = Component.literal("<> ").append(Component.translatable(key + (shortLabel ? ".short" : ""))).withStyle(net.minecraft.ChatFormatting.YELLOW);
        Button bt = Button.builder(label, b -> { buildTab = 1 - buildTab; rebuildWidgets(); })
                .bounds(x, y, w * 2 + 2, h)
                .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("gui.aoe2.build.tab.switch",
                        Component.translatable(key),
                        Component.translatable(buildTab == 0 ? "gui.aoe2.build.tab.civil" : "gui.aoe2.build.tab.military")))).build();
        addRenderableWidget(bt);
        if (into != null) into.add(bt);
    }
    private boolean minimapDrag;
    private LivingEntity hoverEntity;
    private int camDrag;                          // 0 none; 1 = Alt+left drags the map; 2 = rotates the camera
    private static final java.util.List<Set<Integer>> GROUPS = new ArrayList<>();
    private int lastGroupKey;
    private long lastGroupTime;
    private static final int POP_COLS = 6;
    private Button idleButton;
    private int idleCount;
    private boolean builtForBuilding;            // whether the command panel is built for building mode or soldier mode
    private List<Component> hoverTip;            // tooltips drawn last (above everything)
    private final List<net.minecraft.client.gui.components.AbstractWidget> villagerWidgets = new ArrayList<>();   // separate button when only villagers are selected (Stop, Farm)
    private Button buildButton, milButton;
    private int bgCell = 26, bgCols = 7;                                                                      // building icon grid when villagers are selected
    private final List<net.minecraft.client.gui.components.AbstractWidget> panelWidgets = new ArrayList<>();   // bottom panel buttons: hidden when nothing selected
    private final long openedAt = System.currentTimeMillis();                                                  // key hints only show the first few seconds

    public CommandScreen() {
        super(Component.translatable("gui.aoe2.command.title"));
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void renderBackground(GuiGraphics g) {}          // don't darken the screen

    public static boolean isSelected(int id) { return SELECTED.contains(id); }

    public static void clearSelection() { SELECTED.clear(); }

    /** The RTS camera is being dragged by mouse (Alt+left/right, middle): disable screen edge scrolling. */
    public boolean cameraDragging() { return camDrag != 0; }

    private static boolean rts() { return com.aoe2mod.play.PlayStyle.client == com.aoe2mod.play.PlayStyle.RTS; }

    private int panelTop() { return height - PANEL_H; }
    private int panelRight() { return width - MINIMAP_W; }

    // ---- RoN-style layout: 24px icon grid card at bottom left, info frame right of the card, button column at the right edge
    private static final int BC = 16;                   // v413: building cells (build menu + villager grid) 16px, icon 14px; training cells keep GC since items draw 16px
    private static final int GC = 18;                    // v404: grid cell the size of an inventory slot (was 24)
    private static final int CARD_H = 72;                // card frame height unchanged (the info frame on the right needs 72px)
    private int entryCount;                                  // number of training / research cells of the selected building (cached from buildingEntries)
    private int cardX() { return 4; }                                                                          // v454: command grid always bottom left; the two build buttons right below
    private boolean bbShown() { return rts() && !builtForBuilding && selectedHasVillager(); }
    /** v454: top of the soldiers' 3x3 command grid: at the bottom; with the two build buttons (villagers selected) shift up a row. */
    private boolean extraRow() { return bbShown() || (rts() && !builtForBuilding && (selectedHasPlantableWagon() || selectedHasCreeper() || selectedHasMounted())); }      // v862: Detonate / Eject also need the extra button row, not covering the command grid      // v456: extra button row (shovel / sword / Farm, or the Wagon's Plant)
    private int cmdY() { return rts() ? height - 4 - 2 * GC - (extraRow() ? BTN + 2 : 0) : cardY(); }
    private int ronGridTop = Integer.MAX_VALUE;                                                                  // v883: top of the RoN button grid, tooltips sit above this line
    private int hudTop = Integer.MAX_VALUE, hudRight;                                                           // the just drawn info frame (to block the mouse + place the message line)
    private void hudBg(GuiGraphics g, int x0, int y0, int x1) { HudSkin.panel(g, x0, y0, x1, height - 1); hudTop = y0; hudRight = x1; }
    private final Map<net.minecraft.client.gui.components.AbstractWidget, Integer> cmdRow = new java.util.HashMap<>();
    private int cardY() { return height - 4 - CARD_H; }
    private int cardCols() {
        if (rts() && builtForBuilding && ClientBuilding.active()) return Math.max(6, Math.min(Math.max(9, (panelRight() - 8 - 180) / GC), (entryCount + 2) / 3));     // v302: University has many techs: max width by screen
        return villagerMode() ? 6 : 3;
    }
    private int infoX() {
        if (rts() && !(builtForBuilding && ClientBuilding.active())) return RF * 6 + RF / 2;      // v863: RoN hudStartingXPos = 22 * 6 + 11 (the left part is the action / ability grid)
        return cardX() + cardCols() * GC + 4 + (villagerMode() ? 26 : 0);
    }
    private int uiRight() { return Math.min(panelRight(), infoX() + 176); }
    /** Small horizontal button row at top right (16px, 2px apart): Build, Diplomacy, Idle, Civ info, (Rally). i = 0 is the rightmost. */
    private static final int BTN = 16, BTN_GAP = 2, BTN_COUNT = 5;
    private int rowX(int i) { return width - 4 - BTN - i * (BTN + BTN_GAP); }

    /**
     * RoN style: the bottom command panel only shows when soldiers / buildings are selected (or the build menu, placement or rally point setting is active).
     * With nothing selected only a small three-button strip (Build, Diplomacy, Idle) next to the minimap remains, so the bottom-left chat isn't covered.
     */
    private boolean panelShown() {
        return !rts() || !SELECTED.isEmpty() || ClientBuilding.active() || RtsPlacement.active() || RtsRally.armed || (rts() && BuildingBars.selected != null);           // v412: opening the build menu no longer opens the whole bottom panel
    }

    /** v412: two build buttons (shovel / sword) bottom left: right above the command panel when there is one, at the bottom when nothing is selected. */
    /** v443: false = don't pre-show the building grid under the villager card (the build menu only opens via the build button). */
    private static final boolean VILLAGER_GRID = false;
    private static final int BW = 2 * 16 + 2;                                   // v452: the two build buttons are icon only, side by side
    /** v443: Military button at the bottom, Civilian button above; the command card shifts right of the two buttons. */
    private boolean selectedHasCreeper() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (int id : SELECTED) if (mc.level.getEntity(id) instanceof AoeUnitEntity u && u.getUnit().id.equals("creeper") && u.getFuse() == 0) return true;
        return false;
    }
    private int milY() { return height - 4 - BTN; }
    private int civY() { return milY(); }
    /** Bottom of the popup build menu: right above the command card when present, right above the two buttons when nothing is selected. */
    private int popBottom() { return rts() && panelShown() && !builtForBuilding ? cmdY() - 2 : civY() - 2; }      // v755: like RoN, the building grid sits ABOVE the command grid (commands still show)                                  // v454: build menu fits the bottom-left corner, right above the two build buttons (in place of the command grid)
    private int bbY() { return civY(); }

    /** v754: like RoN, selecting villagers opens the building menu (no shovel button). Only auto-opens when the selection just changed
     *  to all villagers, or a placement just finished / was cancelled; closed by the player with X / Esc it stays closed until the next selection. */
    private java.util.Set<Integer> lastSel = java.util.Set.of();
    private boolean wasPlacing;

    private void autoBuildMenu(Minecraft mc) {
        if (rts()) return;                                                    // v863: RoN: building buttons are the villager ability grid, no popup
        boolean placing = RtsPlacement.active();
        boolean changed = !SELECTED.equals(lastSel);
        if (changed) lastSel = java.util.Set.copyOf(SELECTED);
        boolean justPlaced = wasPlacing && !placing;
        wasPlacing = placing;
        if (!rts() || builtForBuilding || placing || buildOpen || SELECTED.isEmpty() || mc.level == null) return;
        if (!changed && !justPlaced) return;
        for (int id : SELECTED) if (!(mc.level.getEntity(id) instanceof VillagerUnit)) return;
        buildOpen = true;
        rebuildWidgets();
    }

    /** Only villagers selected (no soldiers): the bottom panel shows the building icon grid (like RoN's build bar) instead of soldier command buttons. */
    private boolean villagerMode() {
        Minecraft mc = Minecraft.getInstance();
        if (!VILLAGER_GRID || !rts() || mc.level == null || builtForBuilding || SELECTED.isEmpty()) return false;     // v443: the building grid no longer pre-shows; only opens via the two build buttons (popup menu)
        for (int id : SELECTED) if (!(mc.level.getEntity(id) instanceof VillagerUnit)) return false;
        return true;
    }

    /** Chat opened from the command screen: drop the chat key's own character (T, /) leaking into the input box right after opening. */
    private static class RtsChatScreen extends net.minecraft.client.gui.screens.ChatScreen {
        private final long openedAt = System.currentTimeMillis();

        private final net.minecraft.client.gui.screens.Screen parent;

        RtsChatScreen(String initial, net.minecraft.client.gui.screens.Screen parent) { super(initial); this.parent = parent; }

        /** v287: closing chat (Enter / Esc) returns IMMEDIATELY to the old command screen, with no screenless tick (cursor grabbed, clicks don't register). */
        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            boolean r = super.keyPressed(key, scan, mods);
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen == null && parent != null && RtsCamera.active) {
                org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] chat closed: back to the command screen at once", com.aoe2mod.Aoe2Mod.BUILD);
                mc.setScreen(parent);
            }
            return r;
        }

        @Override
        public boolean charTyped(char c, int mods) {
            if (System.currentTimeMillis() - openedAt < 60L) return true;
            return super.charTyped(c, mods);
        }
    }

    private int bgRows = 2;

    private void layoutBuildGrid() {
        bgCell = BC;
        bgCols = 6;
        bgRows = (tabList().length + bgCols - 1) / bgCols;
    }

    private int bgY() { return cardY(); }

    /** 32x32 building icon (isometric render of the building itself), scaled to size x size. */
    private static final java.util.Map<String, Boolean> THUMB_OK = new java.util.HashMap<>();
    private static final ResourceLocation FRAME = new ResourceLocation("aoe2", "textures/gui/hud/frames/icon_frame.png");
    private static final ResourceLocation FRAME_SEL = new ResourceLocation("aoe2", "textures/gui/hud/frames/icon_frame_selected.png");

    /** v570: Reign of Nether's button cell frame (GPL-3.0): 16/22 icon centred; selected / hovered uses the lit frame (96/88, 1 pixel overflow each side). */
    private static void drawFrame(GuiGraphics g, int x, int y, int size, boolean selected) {
        HudSkin.slot(g, x, y, size, selected);
    }

    /** Building cell with the RoN frame: state background, frame, then the inset icon. */
    private static void drawBuildCell(GuiGraphics g, Building bd, int x, int y, int size, boolean hover, boolean cur) {
        int in = Math.round(size * 3F / 22F);
        HudSkin.slot(g, x, y, size, hover || cur);
        drawBuildingIcon(g, bd, x + in, y + in, size - 2 * in);
    }

    private static boolean thumbExists(ResourceLocation rl) {
        return THUMB_OK.computeIfAbsent(rl.toString(), k -> net.minecraft.client.Minecraft.getInstance().getResourceManager().getResource(rl).isPresent());
    }

    /** v875 (RoN): the big portrait of a building is its portraitBlock (3D block item); buildings RoN does not have keep the icon. */
    private static void drawBuildingPortraitBlock(GuiGraphics g, Building bd, int x, int top) {
        if (bd == null) return;
        var ron = com.aoe2mod.building.RonBuildingBlocks.of(ClientTech.civ, bd.id);
        if (ron != null) VanillaIcons.item(g, new net.minecraft.world.item.ItemStack(ron.block()), x + 8, top + 4, 44, 0.0F);
        else drawBuildingIcon(g, bd, x + 9, top + 3, 42);
    }

    private static void drawBuildingIcon(GuiGraphics g, Building bd, int x, int y, int size) {
        var ron = com.aoe2mod.building.RonBuildingBlocks.of(ClientTech.civ, bd.id);              // v875: RoN's own icon texture for this faction's building
        if (ron != null) { g.blit(new ResourceLocation(ron.icon()), x, y, size, size, 0, 0, 16, 16, 16, 16); return; }
        String tp = null;                                                                  // v655: the HUD uses vanilla block icons, not thumbnails (hard to see)
        if (tp != null) {                                                                  // v570: faction building thumbnails (Human / Nomad / Horde)
            ResourceLocation rl = new ResourceLocation("aoe2", tp);
            if (thumbExists(rl)) { g.blit(rl, x, y, size, size, 0, 0, 32, 32, 32, 32); return; }
        }
        if (VanillaIcons.drawBuilding(g, bd.id, x, y, size)) return;                      // v523: building icons from vanilla items
        g.blit(new ResourceLocation("aoe2", "textures/gui/bicon/" + bd.id + ".png"), x, y, size, size, 0, 0, 64, 64, 64, 64);
    }

    private Building gridAt(double mx, double my) {
        int cx = (int) Math.floor((mx - gridX()) / bgCell), cy = (int) Math.floor((my - bgY()) / bgCell);
        if (cx < 0 || cx >= bgCols || cy < 0) return null;
        int i = cy * bgCols + cx;
        Building[] all = tabList();
        return i < all.length ? all[i] : null;
    }

    /** Why the building can't be built yet (Age, civ lacks it, University tech not researched); empty if buildable. */
    private static List<Component> lockLines(Building bd) {
        List<Component> out = new ArrayList<>();
        int need = Techs.buildingAge(bd.core);
        if (ClientTech.age < need) {
            out.add(Component.translatable("gui.aoe2.tech.need_age", Component.translatable("age.aoe2." + Age.byOrdinal(need).key)).withStyle(net.minecraft.ChatFormatting.RED));
        }
        if (!ClientTech.civHas(bd.id)) out.add(Component.translatable("gui.aoe2.civ.unavailable").withStyle(net.minecraft.ChatFormatting.RED));
        com.aoe2mod.economy.AreaKind needB = ClientMatch.sandbox() ? null : Techs.requiredBuilding(bd.core);
        if (needB != null && ClientTech.buildings.getOrDefault(needB.id, 0) <= 0) {
            out.add(Component.translatable("gui.aoe2.build.need_building", com.aoe2mod.building.BuildingNames.of(needB.id.replace("_core", ""), ClientTech.civ)).withStyle(net.minecraft.ChatFormatting.RED));
        }
        for (com.aoe2mod.economy.AreaKind x : ClientMatch.sandbox() ? java.util.List.<com.aoe2mod.economy.AreaKind>of() : Techs.extraBuildings(bd.core, ClientTech.civ)) {
            if (ClientTech.buildings.getOrDefault(x.id, 0) <= 0)
                out.add(Component.translatable("gui.aoe2.build.need_building", com.aoe2mod.building.BuildingNames.of(x.id.replace("_core", ""), ClientTech.civ)).withStyle(net.minecraft.ChatFormatting.RED));
        }
        String req = Techs.requiredTech(bd.core);
        if (req != null && !ClientMatch.sandbox() && !ClientTech.techs.contains(req)) {
            out.add(Component.translatable("gui.aoe2.build.need_tech", Component.translatable("tech.aoe2." + req)).withStyle(net.minecraft.ChatFormatting.RED));
        }
        return out;
    }

    private void drawBuildGrid(GuiGraphics g, int mx, int my) {
        Building[] all = tabList();
        Building hover = gridAt(mx, my);
        for (int i = 0; i < all.length; i++) {
            Building bd = all[i];
            int cx = gridX() + (i % bgCols) * bgCell, cy = bgY() + (i / bgCols) * bgCell;
            boolean locked = !lockLines(bd).isEmpty(), poor = !canAfford(bd);
            boolean cur = RtsPlacement.building == bd;
            drawBuildCell(g, bd, cx, cy, bgCell - 2, bd == hover, cur);
            if (locked || poor) g.fill(cx + 1, cy + 1, cx + bgCell - 3, cy + bgCell - 3, locked ? 0xAA000000 : 0x66400000);
            if (locked) g.drawCenteredString(font, "x", cx + bgCell / 2 - 1, cy + bgCell / 2 - 4, 0xFFFF6060);
            if (bd == hover) {
                List<Component> tip = new ArrayList<>();
                tip.add(com.aoe2mod.building.BuildingNames.of(bd.id, ClientTech.civ).withStyle(net.minecraft.ChatFormatting.GOLD));
                tip.add(Component.translatable("gui.aoe2.build.cost", BuildingItem.costText(bd)).withStyle(poor ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.GRAY));
                tip.add(Component.translatable("gui.aoe2.build.size", bd.width, bd.depth).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
                tip.addAll(UnitStats.buildingInfo(bd.id));
                tip.addAll(lockLines(bd));
                hoverTip = tip;
            }
        }
    }

    private static final int GQ_X = 4;
    private static int gqY() { return ResourceHud.bottomY() + 6; }      // v842 (RoN): global production queue starts 6 px under the resource panel

    /** v815: RoN "Go to alert" button, just below the idle-villager button (and its count). */
    private int alertX() { return idleButton.getX(); }
    private int alertY() { return idleButton.getY() + idleButton.getHeight() + 14; }
    /** v815: RoN ability bar, one row above the command grid. */
    private int abX() { return cardX(); }
    private int abY() {
        int y = cmdY() - AbilityBar.SIZE - 4;
        if (!SELECTED.isEmpty() && 4 + AbilityBar.width(abSlots().size()) > infoX() - 6) y = Math.min(y, height - 64 - 12 - AbilityBar.SIZE);   // v859: a long ability row doesn't cover the portrait / group frame
        return y;
    }
    private java.util.List<AbilityBar.Slot> abSlots() { return rts() && !builtForBuilding && !SELECTED.isEmpty() ? AbilityBar.slots(SELECTED) : java.util.List.of(); }
    private boolean overAbility(double mx, double my) { return overRon(mx, my); }

    private void fireAbilityAt(double mx, double my) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 o = CommandView.origin(mx, my);
        BlockHitResult hit = clipThroughLeaves(mc, o, o.add(CommandView.ray(mx, my).scale(200.0D)));
        if (hit.getType() == HitResult.Type.MISS) return;
        AbilityBar.fire(hit.getBlockPos().above());
    }

    private boolean overAlert(double mx, double my) {
        return idleButton != null && AlertClient.buttonShown() && mx >= alertX() && mx < alertX() + 20 && my >= alertY() && my < alertY() + 20;
    }

    private boolean overUi(double mx, double my) {
        if (rts() && GlobalQueue.over(GQ_X, gqY(), (int) mx, (int) my)) return true;
        if (rts() && overAlert(mx, my)) return true;
        if (rts() && overAbility(mx, my)) return true;
        if (panelShown()) {
            if (!rts() || (builtForBuilding && ClientBuilding.active())) { if (my >= cardY() - 2 && mx <= uiRight()) return true; }
            else if (!SELECTED.isEmpty()) {                                  // v454: only block the command grid + compact info frame area
                if (mx <= hudRight && my >= hudTop) return true;
            }
        }
        if (rts() && mx >= rowX(BTN_COUNT - 1) - 2 && my <= 4 + BTN + 2) return true;
        if (rts() && !builtForBuilding && selectedHasVillager() && mx <= 4 + BW + BTN + BTN_GAP + 2 && my >= civY() - 2 && my <= milY() + BTN + 2) return true;      // two build buttons bottom left                  // small button row top right
        if (Minimap.contains(mx, my, width, height)) return true;
        if (buildOpen) return mx >= popX() && mx <= popX() + popW() && my >= popY() && my < popBottom();
        return false;
    }

    // ------------------------------------------------------------------ command buttons
    @Override
    protected void init() {
        if (rts() && !RtsCamera.active) RtsCamera.enter();
        int top = panelTop();
        int gap = 2;
        int x0 = cardX();
        builtForBuilding = ClientBuilding.active();
        int y0 = cmdY();
        cmdRow.clear();
        panelWidgets.clear();
        int widgetsBefore = children().size();
        // 3 columns x 3 rows command grid: [Follow Hold Roam] [Stop Disband Farm] [Aggro Defend Passive]
        // v456: RTS keeps only 4 basic commands (2x2): Stop, Disband / Attack, Defend. No more Follow, Roam, Passive; Farm / Plant become extra buttons beside shovel + sword.
        String[][] cmd = rts() ? new String[][]{{"stop", "disband"}, {"aggressive", "defensive"}}
                : new String[][]{{"follow", "hold", "wander"}, {"stop", "disband", "farm"}, {"aggressive", "defensive", "passive"}};
        final int cs = GC - 2;                              // v404: command buttons the size of grid cells
        for (int r = 0; r < cmd.length && !builtForBuilding && !rts(); r++) {      // v863: RTS uses the RoN action row (Attack, Hold, Stop...) instead
            for (int c = 0; c < cmd[r].length; c++) {
                String key = cmd[r][c];
                int bx = x0 + c * (cs + gap), by = y0 + r * (cs + gap);
                Component label = Component.translatable("gui.aoe2.panel." + key);
                Component desc = Component.translatable("gui.aoe2.panel." + key + ".tip");
                switch (key) {
                    case "follow", "hold", "wander" -> {
                        final int act = UnitCommand.valueOf(key.equals("follow") ? "FOLLOW" : key.equals("hold") ? "HOLD" : "WANDER").ordinal();
                        addRenderableWidget(new IconButton(bx, by, cs, key, label, desc, b -> send(act, BlockPos.ZERO, -1)));
                    }
                    case "stop" -> addRenderableWidget(new IconButton(bx, by, cs, key, label, desc, b -> send(UnitCommand.HOLD.ordinal(), BlockPos.ZERO, -1)));
                    case "disband" -> disbandButton = addRenderableWidget(new IconButton(bx, by, cs, key, label, desc, b -> {
                        if (!confirmDisband) {
                            confirmDisband = true;
                            b.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.panel.disband_confirm", SELECTED.size()).withStyle(net.minecraft.ChatFormatting.RED)));
                        } else {
                            send(ModNetwork.UnitOrder.DISBAND, BlockPos.ZERO, -1);
                            SELECTED.clear();
                            confirmDisband = false;
                            b.setTooltip(Tooltip.create(label));
                        }
                    }));
                    case "farm" -> {
                        if (rts() && com.aoe2mod.economy.FarmPlots.ENABLED) farmButton = addRenderableWidget(new IconButton(bx, by, cs, key, label, Component.translatable("gui.aoe2.command.farm_tip"), b -> buildFarm()));
                        plantButton = addRenderableWidget(new IconButton(bx, by, cs, "plant", Component.translatable("gui.aoe2.panel.plant"),
                                Component.translatable("gui.aoe2.panel.plant.tip"), b -> {
                            long now = System.currentTimeMillis();
                            if (now > plantConfirmUntil) {
                                plantConfirmUntil = now + 4000L;
                                Minecraft.getInstance().player.displayClientMessage(Component.translatable("gui.aoe2.panel.plant.confirm"), true);
                            } else {
                                plantConfirmUntil = 0L;
                                send(ModNetwork.GroupOrder.PLANT, BlockPos.ZERO, -1);
                            }
                        }));
                        plantButton.visible = false;
                    }
                    default -> {
                        final int act = ModNetwork.UnitOrder.STANCE_BASE + (key.equals("aggressive") ? 0 : key.equals("defensive") ? 1 : 2);
                        addRenderableWidget(new IconButton(bx, by, cs, key, label, desc, b -> send(act, BlockPos.ZERO, -1)));
                    }
                }
            }
        }
        for (int i = widgetsBefore; i < children().size(); i++) {
            if (children().get(i) instanceof net.minecraft.client.gui.components.AbstractWidget w) { panelWidgets.add(w); cmdRow.put(w, (w.getY() - y0) / (cs + gap)); }
        }
        villagerWidgets.clear();
        if (rts() && !builtForBuilding) {
            layoutBuildGrid();
            int vx = gridX() + bgCols * bgCell + 3;
            {
                villagerWidgets.add(addRenderableWidget(new IconButton(vx, y0, 22, "stop", Component.translatable("gui.aoe2.panel.stop"),
                        Component.translatable("gui.aoe2.panel.stop.tip"), b -> send(UnitCommand.HOLD.ordinal(), BlockPos.ZERO, -1))));
                // v685 (like RoN): Call to Arms, Back to Work, auto-repair toggle
                Object[][] extra = {
                        {Items.IRON_SWORD, "calltoarms", ModNetwork.GroupOrder.CALL_TO_ARMS},
                        {com.aoe2mod.registry.ModItems.MILITIA_MACE.get(), "militia", ModNetwork.GroupOrder.MILITIA},
                        {Items.IRON_PICKAXE, "backtowork", ModNetwork.GroupOrder.BACK_TO_WORK},
                        {Items.ANVIL, "autorepair", ModNetwork.GroupOrder.AUTOREPAIR}};
                int ey = y0 + 24;
                for (Object[] ex : extra) {
                    final int act = (Integer) ex[2];
                    villagerWidgets.add(addRenderableWidget(new IconButton(vx, ey, 22, 22, new ItemStack((net.minecraft.world.item.Item) ex[0]),
                            Component.translatable("gui.aoe2.panel." + ex[1]), Component.translatable("gui.aoe2.panel." + ex[1]),
                            Component.translatable("gui.aoe2.panel." + ex[1] + ".tip"), b -> send(act, BlockPos.ZERO, -1))));
                    ey += 24;
                }
            }
        }
        // v863: Farm, Detonate, Eject, Plant are RoN ability buttons now (abilityButtons)
        if (rts()) {
            // v411: two buttons: civilian (iron shovel) and military (iron sword) buildings; pressing the open one closes the menu
            // v440: command block at the far top right: back to the lobby (view map, chat); the match keeps running, closing returns here
            addRenderableWidget(new IconButton(rowX(0), 4, BTN, "lobby", Component.translatable("gui.aoe2.lobby.button"),
                    Component.translatable("gui.aoe2.lobby.button_tip"), b -> ClientMatch.openLobbyPeek(this)));
            addRenderableWidget(new IconButton(rowX(1), 4, BTN, "diplomacy", Component.translatable("gui.aoe2.diplomacy.name"),
                    Component.translatable("gui.aoe2.diplomacy.button_tip"), b -> CivKeys.ForgeBus.requestDiplomacy()));
            addRenderableWidget(new IconButton(rowX(2), 4, BTN, "civinfo", Component.translatable("gui.aoe2.civinfo.button"),
                    Component.translatable("gui.aoe2.civinfo.button_tip"), b -> minecraft.setScreen(new CivInfoScreen(this))));
            idleCount = idleVillagers().size();
            // v841: RoN idle workers button (right side, y 130, 22 px frame; hidden when nobody is idle)
            idleButton = addRenderableWidget(new IconButton(width - 28, 130, 22, "idle", Component.translatable("gui.aoe2.command.idle", idleVillagers().size()),
                    Component.translatable("gui.aoe2.command.idle_tip"), b -> selectIdle()));
            idleButton.visible = idleCount > 0;
            if (builtForBuilding && ClientBuilding.kind == com.aoe2mod.economy.AreaKind.PORTAL_BASIC) {      // v664: plain Portal -> Military / Civilian Portal (like RoN)
                int py = cardY() - BTN - 6, px = infoX();
                IconButton mil = addRenderableWidget(new IconButton(px, py, BTN, BTN, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CRIMSON_PLANKS),
                        Component.translatable("gui.aoe2.portal.to_military"), Component.translatable("gui.aoe2.portal.to_military"), Component.translatable("gui.aoe2.portal.to_military.tip",
                        com.aoe2mod.building.PortalTransform.woodCost(Building.PORTAL_MILITARY)), b -> ModNetwork.CHANNEL.sendToServer(new ModNetwork.PortalChange(ClientBuilding.pos, true))));
                IconButton civ = addRenderableWidget(new IconButton(px + BTN + BTN_GAP, py, BTN, BTN, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WARPED_PLANKS),
                        Component.translatable("gui.aoe2.portal.to_civilian"), Component.translatable("gui.aoe2.portal.to_civilian"), Component.translatable("gui.aoe2.portal.to_civilian.tip",
                        com.aoe2mod.building.PortalTransform.woodCost(Building.PORTAL_BLUE)), b -> ModNetwork.CHANNEL.sendToServer(new ModNetwork.PortalChange(ClientBuilding.pos, false))));
                panelWidgets.add(mil);
                panelWidgets.add(civ);
            }
            if (builtForBuilding && TrainRecipe.trains(ClientBuilding.kind) && (ClientBuilding.kind != AreaKind.KEEP || "horde".equals(ClientTech.civ))) {
                // rally point of the selected building (Shift + click = clear)
                IconButton rb = addRenderableWidget(new IconButton(rowX(4), 4, BTN, "rally", Component.translatable("gui.aoe2.rally.button"),
                        Component.translatable("gui.aoe2.rally.button_tip"), b -> {
                    if (hasShiftDown()) ModNetwork.CHANNEL.sendToServer(new ModNetwork.SetRally(ClientBuilding.pos, true, BlockPos.ZERO));
                    else RtsRally.armed = true;
                }));
                panelWidgets.add(rb);
            }
        }
    }

    /** Server resent the selected building's info: rebuild the bottom bar if just entering / leaving building mode. */
    public void onBuildingChanged() {
        if (builtForBuilding != ClientBuilding.active()) rebuildWidgets();
    }

    // ------------------------------------------------------------------ the building's training panel (on the bottom bar)
    private record Entry(String order, String unit, ItemStack icon, List<Component> tip, boolean locked, boolean poor, String badge, int badgeColor) {
        Entry(String order, String unit, ItemStack icon, List<Component> tip, boolean locked, boolean poor) { this(order, unit, icon, tip, locked, poor, null, 0); }
    }

    private static final String[] MKT_RES = {"food", "wood", "stone"};
    private static final net.minecraft.world.item.Item[] MKT_ITEM = {Items.WHEAT, Items.OAK_LOG, Items.COBBLESTONE};

    /** Market cells: buy, sell 100 resources (tribute is in the diplomacy panel, O key). */
    private void marketEntries(List<Entry> out) {
        final net.minecraft.ChatFormatting g = net.minecraft.ChatFormatting.GRAY;
        for (int i = 0; i < 3; i++) {
            int base = ClientMarket.base(i);
            int cost = com.aoe2mod.market.MarketData.buyPrice(base, ClientMarket.tradeFee);
            boolean poor = ClientResources.get(2) < cost;
            List<Component> tip = new ArrayList<>();
            Component res = Component.translatable("gui.aoe2.res." + MKT_RES[i]);
            tip.add(Component.translatable("gui.aoe2.market.buy", res, cost).withStyle(net.minecraft.ChatFormatting.GOLD));
            tip.add(Component.translatable("gui.aoe2.market.base", base).withStyle(poor ? net.minecraft.ChatFormatting.RED : g));
            out.add(new Entry("mkt:b:" + MKT_RES[i], null, new ItemStack(MKT_ITEM[i]), tip, false, poor, "+", 0xFF7CFC00));
        }
        for (int i = 0; i < 3; i++) {
            int base = ClientMarket.base(i);
            int gain = com.aoe2mod.market.MarketData.sellPrice(base, ClientMarket.tradeFee);
            boolean poor = ClientResources.get(i == 0 ? 0 : i == 1 ? 1 : 3) < 100;
            List<Component> tip = new ArrayList<>();
            Component res = Component.translatable("gui.aoe2.res." + MKT_RES[i]);
            tip.add(Component.translatable("gui.aoe2.market.sell", res, gain).withStyle(net.minecraft.ChatFormatting.GOLD));
            tip.add(Component.translatable("gui.aoe2.market.base", base).withStyle(poor ? net.minecraft.ChatFormatting.RED : g));
            out.add(new Entry("mkt:s:" + MKT_RES[i], null, new ItemStack(MKT_ITEM[i]), tip, false, poor, "-", 0xFFFF6060));
        }
    }

    private static boolean affordable(int food, int wood, int gold, int stone) {
        return ClientResources.get(0) >= food && ClientResources.get(1) >= wood && ClientResources.get(2) >= gold && ClientResources.get(3) >= stone;
    }

    private List<Entry> buildingEntries() {
        List<Entry> out = new ArrayList<>();
        AreaKind kind = ClientBuilding.kind;
        for (TrainRecipe r : TrainRecipe.forKind(kind)) {
            String unit = r.id().equals("villager") ? r.id() : Techs.resolve(ClientTech.techs, r.id());
            boolean noCiv = !ClientTech.civHas(r.id());
            if (noCiv || !ClientMatch.sandbox() && (TrainRecipe.needsTech(kind, r.id(), ClientTech.techs) || TrainRecipe.needsBuilding(kind, r.id(), ClientTech.buildings)) || TrainRecipe.civBlocked(kind, r.id(), ClientTech.civ)) continue;     // unit this civ lacks (or not unlocked, e.g. Huskarl at Barracks needs Anarchy): fully hidden
            boolean locked = ClientTech.age < r.minAge() || noCiv;
            int[] rc = com.aoe2mod.tech.MilTech.shown(r.id(), ClientTech.techs, ClientTech.civ, ClientTech.age);      // real price after all discounts (civ, tech), exactly what the server charges
            if (rc == null) rc = new int[]{r.food(), r.wood(), r.gold(), r.stone(), r.ticks()};
            boolean poor = !affordable(rc[0], rc[1], rc[2], rc[3]);
            List<Component> tip = new ArrayList<>();
            tip.add(com.aoe2mod.unit.UnitNames.of(unit, com.aoe2mod.tech.ClientTech.civ).withStyle(net.minecraft.ChatFormatting.GOLD));
            tip.add(Component.literal(TrainScreen.costText(new int[]{rc[0], rc[1], rc[2], rc[3]}) + "  -  " + (Math.max(1, rc[4]) / 20) + "s")
                    .withStyle(poor ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.GRAY));
            if (noCiv) tip.add(Component.translatable("gui.aoe2.civ.unavailable").withStyle(net.minecraft.ChatFormatting.RED));
            else if (locked) tip.add(Component.translatable("gui.aoe2.tech.need_age", TrainScreen.ageName(r.minAge())).withStyle(net.minecraft.ChatFormatting.RED));
            tip.addAll(UnitStats.recipeStats(unit));
            out.add(new Entry(r.id(), UnitStats.hasIcon(unit) ? unit : null, UnitStats.iconOfUnit(unit), tip, locked, poor));
        }
        if (kind == AreaKind.MARKET) marketEntries(out);
        for (Tech t : TrainScreen.visibleTechs(kind)) {
            String lock = TrainScreen.lockReason(t);
            int[] tc = com.aoe2mod.tech.MilTech.shown(Techs.PREFIX + t.id(), ClientTech.techs, ClientTech.civ, ClientTech.age);
            if (tc == null) tc = new int[]{t.food(), t.wood(), t.gold(), t.stone(), t.ticks()};
            boolean poor = !affordable(tc[0], tc[1], tc[2], tc[3]);
            List<Component> tip = new ArrayList<>();
            tip.add(QueueItems.techName(t).copy().withStyle(net.minecraft.ChatFormatting.AQUA));
            tip.add(Component.literal(TrainScreen.costText(new int[]{tc[0], tc[1], tc[2], tc[3]}) + "  -  " + (Math.max(1, tc[4]) / 20) + "s")
                    .withStyle(poor ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.GRAY));
            Component desc = QueueItems.techDesc(t);
            if (desc != null) tip.add(desc.copy().withStyle(net.minecraft.ChatFormatting.GRAY));
            if (lock != null) tip.add(Component.literal(lock).withStyle(net.minecraft.ChatFormatting.RED));
            out.add(new Entry(Techs.PREFIX + t.id(), "tech/" + t.id(), techIcon(t), tip, lock != null, poor));
        }
        entryCount = out.size();
        return out;
    }

    private int gridX() { return cardX(); }
    private int gridY() { return cardY(); }
    /** Too many cells for 3 rows: shrink cells (min 14px) and add columns so every tech shows and is clickable (v302). */
    private int gridCell(int n) {
        int need = (n + 2) / 3, cols = cardCols();
        return need <= cols ? GC : Math.max(14, cols * GC / need);
    }
    private int gridCols(int n) { return Math.max(cardCols(), (n + 2) / 3); }

    private int entryAt(double mx, double my, int n) {
        int cell = gridCell(n), cols = gridCols(n);
        int cx = (int) Math.floor((mx - gridX()) / cell), cy = (int) Math.floor((my - gridY()) / cell);
        if (cx < 0 || cx >= cols || cy < 0 || cy >= 3) return -1;
        int i = cy * cols + cx;
        return i < n ? i : -1;
    }

    /** Queue cell (small icon in the left info frame) under the cursor, or -1. */
    private static final int QS = 18;
    private int bTop() { return height - 60; }                                       // v858 (RoN): 60x60 building portrait frame at the bottom like the unit frame
    private int queueX() { return infoX() + 60 + 5; }                                    // queue frame sits right beside the portrait frame
    private int queueY() { return bTop() + 7; }
    private int queueFrameW() { return 7 * QS + 10; }
    private int queueSlots() { return Math.min(ClientBuilding.queue.size(), 8); }     // v841 (RoN): 1 in progress (top row) + up to 7 waiting (bottom row)

    /** v841: RoN production queue layout: slot 0 = top row (in progress), slots 1.. = bottom row. */
    private int queueSlotX(int k) { return k == 0 ? queueX() : queueX() + (k - 1) * QS; }
    private int queueSlotY(int k) { return k == 0 ? queueY() : queueY() + QS + 2; }

    private int queueSlotAt(double mx, double my) {
        for (int k = 0; k < queueSlots(); k++)
            if (mx >= queueSlotX(k) && mx < queueSlotX(k) + QS - 2 && my >= queueSlotY(k) && my < queueSlotY(k) + QS - 2) return k;
        return -1;
    }

    /** Unit id of a queue entry (null if research). */
    static String queueUnit(String item) {
        if (QueueItems.isTech(item)) {
            Tech t = QueueItems.tech(item);
            return t == null ? null : "tech/" + t.id();
        }
        String u = item.equals("villager") ? item : Techs.resolve(ClientTech.techs, item);
        return UnitStats.hasIcon(u) ? u : null;
    }

    /** Tech icon: clock = Age up, item by type for Blacksmith techs, book = soldier upgrade. */
    private static ItemStack techIcon(Tech t) {
        if (t.isAge()) return new ItemStack(Items.CLOCK);
        net.minecraft.world.item.Item it = com.aoe2mod.tech.SmithBonuses.icon(t.id());
        if (it == null && t.building() == AreaKind.MARKET) {
            it = switch (t.id()) {
                case "caravan" -> Items.MINECART;
                case "coinage" -> Items.GOLD_NUGGET;
                case "banking" -> Items.GOLD_BLOCK;
                default -> Items.EMERALD;
            };
        }
        return new ItemStack(it != null ? it : Items.BOOK);
    }

    static ItemStack iconOfQueue(String item) {
        if (QueueItems.isTech(item)) {
            Tech t = QueueItems.tech(item);
            return t == null ? new ItemStack(Items.BOOK) : techIcon(t);
        }
        return UnitStats.iconOfUnit(item.equals("villager") ? item : Techs.resolve(ClientTech.techs, item));
    }

    private static final int GATE_BTN_W = 120;

    private boolean overGateButton(double mx, double my) {
        int qx = queueX(), qy = queueY();
        return mx >= qx && mx < qx + GATE_BTN_W && my >= qy + 2 && my < qy + 20;
    }

    /** v939: capacity and soldier entry of the selected building (includes The Horde's Bone Pit, sharing the Blacksmith type). */
    private static int selCapacity() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && ClientBuilding.pos != null && mc.level.getBlockEntity(ClientBuilding.pos) instanceof com.aoe2mod.block.OwnedBlockEntity be
                ? com.aoe2mod.building.Garrison.capacityOf(be) : com.aoe2mod.building.Garrison.capacity(ClientBuilding.kind);
    }

    private static boolean selEnterable() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && ClientBuilding.pos != null && mc.level.getBlockEntity(ClientBuilding.pos) instanceof com.aoe2mod.block.OwnedBlockEntity be
                ? com.aoe2mod.building.Garrison.enterable(be) : com.aoe2mod.building.Garrison.playerEnterable(ClientBuilding.kind);
    }

    /** Garrison line under the building info (count / capacity; click to release all). */
    private boolean overGarrisonLine(double mx, double my) {
        if (selCapacity() <= 0 || !selEnterable()) return false;
        int qx = queueX(), qy = queueY();
        return mx >= qx && mx < qx + 170 && my >= qy + 42 && my < qy + 53;
    }

    private static int garrisonCountAt(BlockPos core) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && core != null && mc.level.getBlockEntity(core) instanceof com.aoe2mod.block.OwnedBlockEntity be ? be.getGarrisonCount() : 0;
    }

    private boolean clickBuildingPanel(double mx, double my, int button) {
        if (button == 0 && overGarrisonLine(mx, my)) {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.GarrisonRelease(ClientBuilding.pos));
            return true;
        }
        if (ClientBuilding.kind.isGate() && button == 0 && overGateButton(mx, my)) {            // v300: auto -> held open -> held closed
            int next = (Math.floorMod(ClientBuilding.progress, 3) + 1) % 3;
            ClientBuilding.progress = next;
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.GateMode(ClientBuilding.pos, next));
            return true;
        }
        int q = queueSlotAt(mx, my);
        if (q >= 0) {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.TrainOrder(ClientBuilding.pos, "", q));
            return true;
        }
        List<Entry> entries = buildingEntries();
        int i = entryAt(mx, my, entries.size());
        if (i < 0) return false;
        Entry e = entries.get(i);
        if (button == 1) {                                         // right click: cancel the last same-type entry in the queue
            for (int k = ClientBuilding.queue.size() - 1; k >= 0; k--) {
                if (ClientBuilding.queue.get(k).equals(e.order())) {
                    ModNetwork.CHANNEL.sendToServer(new ModNetwork.TrainOrder(ClientBuilding.pos, "", k));
                    break;
                }
            }
            return true;
        }
        if (e.locked()) {                                          // give the reason instead of silence (red last tooltip line)
            if (!e.tip().isEmpty()) Minecraft.getInstance().player.displayClientMessage(e.tip().get(e.tip().size() - 1), true);
            return true;
        }
        if (e.poor()) Minecraft.getInstance().player.displayClientMessage(Component.translatable("message.aoe2.train.cost"), true);
        String order = e.order();
        int times = hasShiftDown() && !e.order().startsWith(Techs.PREFIX) ? 5 : 1;
        for (int k = 0; k < times; k++) ModNetwork.CHANNEL.sendToServer(new ModNetwork.TrainOrder(ClientBuilding.pos, order, -1));
        return true;
    }

    private static Building buildingOfKind(AreaKind k) {
        for (Building b : Building.values()) if (b.core == k) return b;
        return null;
    }

    /** v858 (RoN): name above the frame, 42px building icon, health bar inside the frame; stats (health, armour) on hover. */
    private void drawBuildingPortrait(GuiGraphics g, int mx, int my, int x, int top, Building bd, net.minecraft.core.BlockPos pos) {
        String name = bd != null ? com.aoe2mod.building.BuildingNames.of(bd.id, ClientTech.civ).getString()
                : com.aoe2mod.building.BuildingNames.title(ClientBuilding.kind.id, ClientTech.civ).getString();
        g.drawString(font, font.plainSubstrByWidth(name, 170), x + 2, top - 10, 0xFFE9C46A, true);
        g.fill(x + 2, top + 2, x + 58, top + 58, RonHud.ICON_BG);
        drawBuildingPortraitBlock(g, bd, x, top);
        drawBuildingHp(g, pos, x + 5, top + 47, 51);
        if (mx >= x && mx <= x + 60 && my >= top && my <= top + 60 && ClientBuilding.kind != null && ClientBuilding.active()) {
            int[] arm = com.aoe2mod.building.BuildingHealth.armor(ClientBuilding.kind, ClientTech.techs);
            hoverTip = new ArrayList<>();
            hoverTip.add(Component.literal(name).withStyle(net.minecraft.ChatFormatting.GOLD));
            hoverTip.add(Component.translatable("gui.aoe2.building.stats",
                    Math.round(com.aoe2mod.building.BuildingHealth.maxHp(ClientBuilding.kind, ClientTech.techs) * com.aoe2mod.building.BuildingHealth.civMul(ClientTech.civ, ClientTech.age)), arm[0], arm[1]).withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }

    private void drawBuildingPanel(GuiGraphics g, int mx, int my) {
        int ix = infoX(), cy = cardY();
        int qx = queueX(), qy = queueY();
        if (selEnterable()) {
            boolean hovG = overGarrisonLine(mx, my);
            String gl = font.plainSubstrByWidth(Component.translatable("gui.aoe2.garrison.line", garrisonCountAt(ClientBuilding.pos), selCapacity()).getString(), Math.max(40, Math.min(panelRight(), infoX() + 60 + queueFrameW()) - 8 - qx));   // v705: don't overflow the frame
            g.drawString(font, gl, qx, qy + 43, hovG ? 0xFFFFE9A0 : 0xFF9FD18B, true);
            if (hovG) { hoverTip = new ArrayList<>(); hoverTip.add(Component.translatable("gui.aoe2.garrison.tip").withStyle(net.minecraft.ChatFormatting.GRAY)); }
        }
        if (ClientBuilding.kind.isGate() || ClientBuilding.kind.isWall()) {                  // v300: gates / walls: no queue; gates have a mode button
            if (ClientBuilding.kind.isGate()) {
                boolean hov = overGateButton(mx, my);
                g.fill(qx, qy + 2, qx + GATE_BTN_W, qy + 20, hov ? 0xFF7A5A28 : 0xFF4A3820);
                outline(g, qx, qy + 2, qx + GATE_BTN_W - 1, qy + 19, 0xFFE9C46A);
                g.drawString(font, Component.translatable("gui.aoe2.gate.mode", Component.translatable("gui.aoe2.gate.mode." + Math.floorMod(ClientBuilding.progress, 3))), qx + 5, qy + 7, 0xFFF4E4BC, true);
                g.drawString(font, Component.translatable("gui.aoe2.gate.hint"), qx, qy + 26, 0xFFC9B79C, true);
                if (hov) { hoverTip = new ArrayList<>(); hoverTip.add(Component.translatable("gui.aoe2.gate.tip").withStyle(net.minecraft.ChatFormatting.GRAY)); }
            }
            return;
        }
        int slots = queueSlots();
        int hq = queueSlotAt(mx, my);
        for (int k = 0; k < slots; k++) {                                         // v841 (RoN): top row = in progress, bottom row = waiting
            int x = queueSlotX(k), y = queueSlotY(k);
            RonHud.iconFrame(g, x, y, QS - 2, k == hq);
            String qu = queueUnit(ClientBuilding.queue.get(k));
            if (qu != null) UnitStats.drawIcon(g, qu, x + 1, y + 1, QS - 4);
            else { g.pose().pushPose(); g.pose().translate(x + 1, y + 1, 0); g.pose().scale((QS - 4) / 16F, (QS - 4) / 16F, 1F); g.renderItem(iconOfQueue(ClientBuilding.queue.get(k)), 0, 0); g.pose().popPose(); }
        }
        if (ClientBuilding.queue.size() > slots) g.drawString(font, "+" + (ClientBuilding.queue.size() - slots), queueSlotX(slots - 1) + QS, queueSlotY(slots - 1) + 4, 0xFFFFFFFF, true);
        if (!ClientBuilding.queue.isEmpty()) {
            int[] c = QueueItems.cost(ClientBuilding.queue.get(0));
            float f = c == null ? 0F : Math.min(1F, ClientBuilding.progress / (float) c[4]);
            int x0 = queueSlotX(0), y0 = queueSlotY(0);
            g.pose().pushPose();                                                  // RoN greyPercent: the part not yet done is greyed
            g.pose().translate(0, 0, 250);
            g.fill(x0 + 1, y0 + 1 + (int) ((QS - 4) * f), x0 + QS - 3, y0 + QS - 3, 0x99000000);
            g.pose().popPose();
            String nm = Math.round(f * 100F) + "% " + QueueItems.name(ClientBuilding.queue.get(0)).getString();
            g.drawString(font, font.plainSubstrByWidth(nm, 7 * QS - QS - 6), x0 + QS + 3, y0 + 5, 0xFFFFFFFF, true);
        }
        if (hq >= 0) {
            hoverTip = new ArrayList<>();
            hoverTip.add(QueueItems.name(ClientBuilding.queue.get(hq)).copy().withStyle(net.minecraft.ChatFormatting.GOLD));
            hoverTip.add(Component.translatable("gui.aoe2.train.q_cancel").withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        // training / research icon grid (3-row card)
        List<Entry> entries = buildingEntries();
        int n = entries.size(), cell = gridCell(n), cols = gridCols(n), hover = entryAt(mx, my, n);
        for (int i = 0; i < n && i < cols * 3; i++) {
            Entry e = entries.get(i);
            int x = gridX() + (i % cols) * cell, y = gridY() + (i / cols) * cell;
            RonHud.iconFrame(g, x, y, cell - 2, i == hover);                  // v842: RoN icon frame (was a brown AoE2-style box)
            if (e.unit() != null) UnitStats.drawIcon(g, e.unit(), x + 1, y + 1, cell - 4);
            else g.renderItem(e.icon(), x + (cell - 2 - 16) / 2, y + (cell - 2 - 16) / 2);
            if (e.badge() != null) g.drawString(font, e.badge(), x + cell - 9, y + 1, e.badgeColor(), true);
            if (e.locked() || e.poor()) g.fill(x + 1, y + 1, x + cell - 3, y + cell - 3, e.locked() ? 0xAA000000 : 0x66400000);
            if (i == hover) {
                hoverTip = new ArrayList<>(e.tip());
                hoverTip.add(Component.translatable("gui.aoe2.train.grid_tip").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
            }
        }
    }

    // ------------------------------------------------------------------ icon build menu
    private int popRows() { return (tabList().length + POP_COLS - 1) / POP_COLS; }
    private int popW() { return POP_COLS * BC + 6; }
    private static final int TAB_H = 12;
    private int popH() { return popRows() * BC + 6 + TAB_H; }
    private int popX() { return 4; }
    private int popY() { return popBottom() - popH(); }

    private static ItemStack iconOf(Building bd) {
        var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("aoe2", bd.id));
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    private static boolean canAfford(Building bd) {
        int[] bc = com.aoe2mod.economy.BuildCost.client(bd);
        return ClientResources.get(0) >= bc[0] && ClientResources.get(1) >= bc[1] && ClientResources.get(2) >= bc[2] && ClientResources.get(3) >= bc[3];
    }

    /** Building in the popup cell under the cursor, or null. */
    private Building popupAt(double mx, double my) {
        int cx = (int) Math.floor((mx - (popX() + 3)) / BC), cy = (int) Math.floor((my - (popY() + 3 + TAB_H)) / BC);
        if (cx < 0 || cx >= POP_COLS || cy < 0 || cy >= popRows()) return null;
        int i = cy * POP_COLS + cx;
        Building[] all = tabList();
        return i < all.length ? all[i] : null;
    }

    /** v457: X button at top right of the build menu: closes it. */
    private boolean overPopClose(double mx, double my) {
        int x1 = popX() + popW() - 3;
        return mx >= x1 - 11 && mx < x1 && my >= popY() + 1 && my < popY() + 12;
    }

    private void drawPopup(GuiGraphics g, int mx, int my) {
        int x0 = popX(), y0 = popY();
        g.fill(x0, y0, x0 + popW(), y0 + popH(), 0xB0140C06);
        g.drawString(font, Component.translatable("gui.aoe2.build.tab.civil"), x0 + 4, y0 + 3, 0xFFE9C46A, true);
        boolean hx = overPopClose(mx, my);
        int xr = x0 + popW() - 3;
        g.fill(xr - 11, y0 + 1, xr, y0 + 12, hx ? 0xFFB03030 : 0xFF4A2020);
        g.drawCenteredString(font, "x", xr - 6, y0 + 3, 0xFFFFFFFF);
        Building[] all = tabList();
        Building hover = hx ? null : popupAt(mx, my);
        java.util.List<Component> tip = null;
        for (int i = 0; i < all.length; i++) {
            Building bd = all[i];
            int cx = x0 + 3 + (i % POP_COLS) * BC, cy = y0 + 3 + TAB_H + (i / POP_COLS) * BC;
            boolean locked = !lockLines(bd).isEmpty();
            boolean poor = !canAfford(bd);
            drawBuildCell(g, bd, cx, cy, BC - 2, bd == hover, false);
            if (locked || poor) g.fill(cx + 1, cy + 1, cx + BC - 3, cy + BC - 3, locked ? 0xAA000000 : 0x66400000);
            if (bd == hover) {
                tip = new ArrayList<>();
                tip.add(com.aoe2mod.building.BuildingNames.of(bd.id, ClientTech.civ).withStyle(net.minecraft.ChatFormatting.GOLD));
                tip.add(Component.translatable("gui.aoe2.build.cost", BuildingItem.costText(bd)).withStyle(poor ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.GRAY));
                tip.add(Component.translatable("gui.aoe2.build.size", bd.width, bd.depth).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
                tip.addAll(UnitStats.buildingInfo(bd.id));
                tip.addAll(lockLines(bd));
            }
        }
        if (tip != null) ScrollTip.render(g, font, tip, mx, my, width, height);
    }

    /** Picking a building in the menu: enter placement mode (needs villagers selected, except Creative). */
    private void startBuilding(Building bd) {
        Minecraft mc = Minecraft.getInstance();
        if (!lockLines(bd).isEmpty() && (rts() || !mc.player.getAbilities().instabuild)) {
            mc.player.displayClientMessage(lockLines(bd).get(0), true);
            return;
        }
        boolean wallOk = bd.core == com.aoe2mod.economy.AreaKind.PALISADE_WALL || bd.core == com.aoe2mod.economy.AreaKind.STONE_WALL;
        if (!selectedHasVillager() && !(selectedHasEngineer() && wallOk) && (rts() || !mc.player.getAbilities().instabuild)) {
            mc.player.displayClientMessage(Component.translatable("message.aoe2.building.select_villager"), true);
            return;
        }
        buildOpen = false;
        RtsPlacement.start(bd, BuildingPlacement.rotationFor(Direction.fromYRot(RtsCamera.yaw())).ordinal());
        rebuildWidgets();
    }

    /** Selected villagers + War Engineers (engineers only build walls; the server filters again). */
    private int[] builderIds() {
        Minecraft mc = Minecraft.getInstance();
        List<Integer> ids = new ArrayList<>();
        if (mc.level != null) for (int id : SELECTED) {
            var en = mc.level.getEntity(id);
            if (en instanceof VillagerUnit || en instanceof AoeUnitEntity u && u.isEngineer()) ids.add(id);
        }
        return ids.stream().mapToInt(Integer::intValue).toArray();
    }

    private boolean selectedHasEngineer() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (int id : SELECTED) if (mc.level.getEntity(id) instanceof AoeUnitEntity u && u.isEngineer()) return true;
        return false;
    }

    private int[] villagerIds() {
        Minecraft mc = Minecraft.getInstance();
        List<Integer> ids = new ArrayList<>();
        if (mc.level != null) for (int id : SELECTED) if (mc.level.getEntity(id) instanceof VillagerUnit) ids.add(id);
        return ids.stream().mapToInt(Integer::intValue).toArray();
    }

    private void send(int action, BlockPos pos, int target) {
        if (SELECTED.isEmpty()) {
            Minecraft.getInstance().player.displayClientMessage(Component.translatable("gui.aoe2.command.none"), true);
            return;
        }
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.GroupOrder(SELECTED.stream().mapToInt(Integer::intValue).toArray(), action, pos, target));
    }

    /** The first villager in the selection goes to lay a farm next to the Mill / Town Center. */
    /** Own building hitbox containing point `p`, or null. The server re-checks it is a Mill / Town Center. */
    private static com.aoe2mod.network.HitboxSync.Box hostBoxAt(BlockPos p) {
        java.util.UUID me = Minecraft.getInstance().player == null ? null : Minecraft.getInstance().player.getUUID();
        for (com.aoe2mod.network.HitboxSync.Box b : com.aoe2mod.client.ClientHitboxes.all()) {
            if (b.site() || (b.owner() != null && !b.owner().equals(me))) continue;
            if (com.aoe2mod.client.ClientHitboxes.pickBox(b).inflate(1.0D, 2.0D, 1.0D).contains(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D)) return b;
        }
        return null;
    }

    private void buildFarm() {
        if (!com.aoe2mod.economy.FarmPlots.ENABLED) return;
        Minecraft mc = Minecraft.getInstance();
        if (rts() && RtsCamera.active) {                             // RTS: pick the farm spot with the cursor (anywhere)
            if (!selectedHasVillager() && (rts() || !mc.player.getAbilities().instabuild)) {
                mc.player.displayClientMessage(Component.translatable("gui.aoe2.command.no_villager"), true);
                return;
            }
            buildOpen = false;
            RtsPlacement.startFarm();
            rebuildWidgets();
            return;
        }
        for (int id : SELECTED) {
            if (mc.level != null && mc.level.getEntity(id) instanceof VillagerUnit) {
                ModNetwork.CHANNEL.sendToServer(new ModNetwork.VillagerOrder(id, ModNetwork.VillagerOrder.BUILD_FARM));
                return;
            }
        }
        mc.player.displayClientMessage(Component.translatable("gui.aoe2.command.no_villager"), true);
    }

    // ------------------------------------------------------------------ own soldiers / villagers
    private static java.util.Optional<java.util.UUID> ownerOf(net.minecraft.world.entity.Entity e) {
        if (e instanceof AoeUnitEntity u) return u.getOwnerUUID();
        if (e instanceof VillagerUnit v) return v.getOwnerUUID();
        if (e instanceof com.aoe2mod.entity.TradeCartEntity t) return t.getOwnerUUID();          // v303: trade carts can be selected / controlled too
        return java.util.Optional.empty();
    }

    private static boolean mine(net.minecraft.world.entity.Entity e) {
        Minecraft mc = Minecraft.getInstance();
        return ownerOf(e).filter(mc.player.getUUID()::equals).isPresent();
    }

    private List<Mob> myUnits() {
        Minecraft mc = Minecraft.getInstance();
        List<Mob> out = new ArrayList<>();
        if (mc.level == null || mc.player == null) return out;
        for (Mob u : mc.level.getEntitiesOfClass(Mob.class, mc.player.getBoundingBox().inflate(400.0D),
                e -> (e instanceof AoeUnitEntity || e instanceof VillagerUnit || e instanceof com.aoe2mod.entity.TradeCartEntity) && e.isAlive() && mine(e))) {
            out.add(u);
        }
        return out;
    }

    /** Own idle villagers (Idle job). */
    private List<VillagerUnit> idleVillagers() {
        List<VillagerUnit> out = new ArrayList<>();
        for (Mob m : myUnits()) {
            if (m instanceof VillagerUnit v && v.getProfession() == com.aoe2mod.economy.Profession.IDLE) out.add(v);
        }
        return out;
    }

    /** Select all idle villagers and move the camera to the nearest. */
    private void selectIdle() {
        Minecraft mc = Minecraft.getInstance();
        List<VillagerUnit> idle = idleVillagers();
        SELECTED.clear();
        if (idle.isEmpty() || mc.player == null) {
            if (mc.player != null) mc.player.displayClientMessage(Component.translatable("gui.aoe2.command.no_idle"), true);
            return;
        }
        VillagerUnit first = idle.get(0);
        for (VillagerUnit v : idle) {
            SELECTED.add(v.getId());
            if (v.distanceToSqr(mc.player) < first.distanceToSqr(mc.player)) first = v;
        }
        if (RtsCamera.active) RtsCamera.focusOn(first.getX(), first.getZ());
        playSelectVoice();
    }

    private boolean selectedHasSiege() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (int id : SELECTED) if (mc.level.getEntity(id) instanceof AoeUnitEntity u && (u.getUnit().isSiege() || com.aoe2mod.entity.goal.UnitBuildingAttackGoal.canAttackBuildings(u))) return true;
        return false;
    }

    /** Another player's building (owned, not a construction site) under the mouse ray, not occluded. */
    private static com.aoe2mod.network.HitboxSync.Box enemyBuildingAt(Vec3 o, Vec3 end, double blockDist) {
        Minecraft mc = Minecraft.getInstance();
        com.aoe2mod.network.HitboxSync.Box best = null;
        double bd = Double.MAX_VALUE;
        for (com.aoe2mod.network.HitboxSync.Box b : com.aoe2mod.client.ClientHitboxes.all()) {
            if (b.site() || b.owner() == null || b.owner().equals(mc.player.getUUID())) continue;
            var c = com.aoe2mod.client.ClientHitboxes.pickBox(b).inflate(0.3D).clip(o, end);
            if (c.isPresent()) {
                double d = c.get().distanceTo(o);
                if (d < bd && d < blockDist + 2.0D) { bd = d; best = b; }
            }
        }
        return best;
    }

    private boolean selectedHasVillager() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (int id : SELECTED) if (mc.level.getEntity(id) instanceof VillagerUnit) return true;
        return false;
    }

    private static Vec3 center(LivingEntity e) { return e.position().add(0.0D, e.getBbHeight() * 0.5D, 0.0D); }

    // ------------------------------------------------------------------ mouse
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (DummyCarryClient.active) {                              // v449: the practice dummy follows the mouse: left = place, right = cancel
            if (button == 0 && !overUi(mx, my)) DummyCarryClient.drop();
            else if (button == 1) DummyCarryClient.cancel();
            return true;
        }
        if (super.mouseClicked(mx, my, button)) return true;
        if (rts() && button == 0 && GlobalQueue.click(GQ_X, gqY(), mx, my)) return true;
        if (rts() && overAlert(mx, my)) { if (button == 0) AlertClient.goTo(); else AlertClient.ignore(); return true; }
        if (rts()) {                                                           // v815: RoN ability buttons
            if (clickRon(mx, my, button)) return true;                         // v863: RoN action + ability buttons
            if (AbilityBar.armed != null) {
                if (button == 1) { AbilityBar.cancel(); return true; }
                if (button == 0 && !overUi(mx, my)) { fireAbilityAt(mx, my); return true; }
            }
        }
        if (rts() && button == 0 && !selCells.isEmpty()) {          // v451: click the small cell of one soldier in the selection
            for (int[] c : selCells) {
                if (mx >= c[0] && mx < c[0] + c[2] && my >= c[1] && my < c[1] + c[3]) {
                    if (hasShiftDown()) SELECTED.remove(c[4]);
                    else {
                        var ce = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(c[4]);
                        if (ce != null && primaryType != null && ce.getType() != primaryType) { primaryId = c[4]; return true; }   // RoN: clicking another type switches the portrait to it
                        SELECTED.clear(); SELECTED.add(c[4]);
                    }
                    rebuildWidgets();
                    return true;
                }
            }
        }
        if (rts() && RtsCamera.active && (button == 2 || (hasAltDown() && (button == 0 || button == 1)))) {   // RoN: Alt+left drags the map, Alt+right / middle rotates
            camDrag = button == 0 ? 1 : 2;
            return true;
        }
        if (rts() && button == 0 && carryBox != null && mx >= carryBox[0] && mx < carryBox[0] + carryBox[2] && my >= carryBox[1] && my < carryBox[1] + carryBox[3]) {
            send(ModNetwork.GroupOrder.RETURN, BlockPos.ZERO, -1);                  // chest: villagers take resources to storage
            return true;
        }
        if (rts() && button == 0 && !buildOpen && my >= cardY() - 2 && mx <= uiRight() && villagerMode()) {   // villagers' building icon grid
            Building bd = gridAt(mx, my);
            if (bd != null) { startBuilding(bd); return true; }
        }
        if (rts() && ClientBuilding.active() && button <= 1 && my >= cardY() - 2 && mx <= uiRight() && !buildOpen) {
            if (clickBuildingPanel(mx, my, button)) return true;
        }
        if (rts() && buildOpen && button == 0 && mx >= popX() && mx <= popX() + popW() && my >= popY() && my < popBottom()) {
            if (overPopClose(mx, my)) { buildOpen = false; rebuildWidgets(); return true; }
            Building bd = popupAt(mx, my);
            if (bd != null) startBuilding(bd);
            return true;
        }
        if (rts() && RtsRally.armed) {                              // setting the rally point for the selected building
            if (button == 1) { RtsRally.armed = false; return true; }
            if (button == 0 && !overUi(mx, my)) {
                setRallyAt(mx, my);
                RtsRally.armed = false;
                return true;
            }
        }
        if (RtsPlacement.farm) {                                   // picking the farm spot (anywhere)
            if (button == 0 && !overUi(mx, my)) {
                if (hasShiftDown() && RtsPlacement.origin != null && hostBoxAt(RtsPlacement.origin) != null) {          // Shift + Mill / Town Center: farms around it
                    ModNetwork.CHANNEL.sendToServer(new ModNetwork.RtsFarmAround(RtsPlacement.origin, villagerIds()));
                } else if (RtsPlacement.origin != null && RtsPlacement.ok) {
                    ModNetwork.CHANNEL.sendToServer(new ModNetwork.RtsFarm(RtsPlacement.origin.getX(), RtsPlacement.origin.getZ(), villagerIds()));
                    RtsPlacement.stop();
                } else {
                    Minecraft.getInstance().player.displayClientMessage(Component.translatable("gui.aoe2.command.cannot_place"), true);
                }
                return true;
            }
            if (button == 1) RtsPlacement.stop();
            return true;
        }
        if (RtsPlacement.building != null && RtsPlacement.building.isWall()) {       // walls: first click = start point, second = place the row
            if (button == 0 && !overUi(mx, my)) {
                if (RtsPlacement.wallStart == null) {
                    if (!RtsPlacement.wall.isEmpty()) RtsPlacement.wallStart = RtsPlacement.wall.get(0);
                } else if (RtsPlacement.ok) {
                    List<Long> ps = new ArrayList<>();
                    for (int i = 0; i < RtsPlacement.wall.size(); i++) if (RtsPlacement.wallOk.get(i)) ps.add(RtsPlacement.wall.get(i).asLong());
                    long[] arr = new long[ps.size()];
                    for (int i = 0; i < arr.length; i++) arr[i] = ps.get(i);
                    ModNetwork.CHANNEL.sendToServer(new ModNetwork.RtsWall(RtsPlacement.building.id, arr, builderIds()));
                    if (hasShiftDown()) RtsPlacement.wallStart = RtsPlacement.wall.get(RtsPlacement.wall.size() - 1);   // Shift: chain the next segment
                    else RtsPlacement.stop();
                } else {
                    Minecraft.getInstance().player.displayClientMessage(Component.translatable("gui.aoe2.command.cannot_place"), true);
                }
                return true;
            }
            if (button == 1) {
                if (RtsPlacement.wallStart != null) RtsPlacement.wallStart = null;   // right click: drop the start point, click again to cancel
                else RtsPlacement.stop();
                return true;
            }
            return true;
        }
        if (RtsPlacement.building != null) {                       // picking the building spot
            if (button == 0 && !overUi(mx, my)) {
                if (RtsPlacement.origin != null && RtsPlacement.ok) {
                    if (ClientMatch.pendingTc) {                               // Custom map: starting Town Center, free, no villagers needed
                        ModNetwork.CHANNEL.sendToServer(new ModNetwork.FoundCapital(RtsPlacement.origin, RtsPlacement.rot));
                        return true;
                    }
                    ModNetwork.CHANNEL.sendToServer(new ModNetwork.RtsPlace(RtsPlacement.building.id, RtsPlacement.origin, RtsPlacement.rot, villagerIds()));
                    if (!hasShiftDown()) RtsPlacement.stop();
                } else {
                    Minecraft.getInstance().player.displayClientMessage(Component.translatable("gui.aoe2.command.cannot_place"), true);
                }
                return true;
            }
            if (button == 1) {
                if (!ClientMatch.pendingTc) RtsPlacement.stop();         // Custom map: can't cancel before the Town Center is placed
                return true;
            }
            return true;
        }
        if (rts() && Minimap.contains(mx, my, width, height)) {          // minimap: left = move camera, right = order move
            double[] w = Minimap.screenToWorld(mx, my, width, height);
            Minecraft mc = Minecraft.getInstance();
            if (w != null && mc.level != null) {
                if (button == 0) {
                    if (Screen.hasShiftDown()) Minimap.recentre(w[0], w[1]);      // v884 RoN: Shift + left click = set the minimap centre there
                    RtsCamera.focusOn(w[0], w[1]); minimapDrag = true;
                }
                else if (button == 1 && !SELECTED.isEmpty()) {
                    int y = mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(w[0]), (int) Math.floor(w[1]));
                    send(UnitCommand.MOVE.ordinal(), new BlockPos((int) Math.floor(w[0]), y, (int) Math.floor(w[1])), -1);
                }
            }
            return true;
        }
        if (rts() && leftAction != null && !overUi(mx, my)) {             // v863: RoN left-click action (Attack / Build-Repair / Garrison); right click cancels
            if (button == 0) doLeftAction(mx, my);
            else leftAction = null;
            return true;
        }
        if (overUi(mx, my)) return true;
        if (button == 0) {
            dragging = true;
            dragX0 = mx; dragY0 = my;
            confirmDisband = false;
            if (disbandButton != null) disbandButton.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.panel.disband")));
            return true;
        }
        if (button == 1) {
            if (SELECTED.isEmpty() && RtsRally.selected != null && ClientBuilding.active() && ClientBuilding.kind.defends() && focusTowerAt(mx, my)) return true;   // v291: tower / Castle: right click an enemy = focus fire
            if (SELECTED.isEmpty() && RtsRally.selected != null) { if (!ClientBuilding.active() || com.aoe2mod.economy.TrainRecipe.trains(ClientBuilding.kind)) setRallyAt(mx, my); }       // RoN: select building then right click = rally point
            else issueCommand(mx, my);
            return true;
        }
        return false;
    }

    /** v291: selected tower / Castle + right click on an enemy under the cursor => TowerFocus. Returns true if ordered. */
    private boolean focusTowerAt(double mx, double my) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || RtsRally.selected == null) return false;
        Vec3 o = CommandView.origin(mx, my);
        Vec3 dir = CommandView.ray(mx, my);
        Vec3 end = o.add(dir.scale(200.0D));
        BlockHitResult hit = clipThroughLeaves(mc, o, end);
        double blockDist = hit.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : hit.getLocation().distanceTo(o);
        LivingEntity target = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity e : mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(o, end).inflate(2.0D), x -> x.isAlive() && x != mc.player)) {
            if (!(e instanceof Enemy) && !(e instanceof AoeUnitEntity) || mine(e)) continue;
            var c = e.getBoundingBox().inflate(0.35D).clip(o, end);
            if (c.isEmpty() || c.get().distanceTo(o) >= blockDist + 1.0D) continue;
            Vec3 cen = center(e);
            double along = cen.subtract(o).dot(dir);
            double off = cen.subtract(o.add(dir.scale(along))).length();
            if (off < best) { best = off; target = e; }
        }
        if (target == null) return false;
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.TowerFocus(RtsRally.selected, target.getId()));
        marker = target.position(); markerAttack = true; markerEntity = target.getId(); markerTime = System.currentTimeMillis();
        return true;
    }

    /** Set the selected building's rally point at the ground under the cursor. */
    private void setRallyAt(double mx, double my) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || RtsRally.selected == null) return;
        Vec3 o = CommandView.origin(mx, my);
        Vec3 end = o.add(CommandView.ray(mx, my).scale(200.0D));
        BlockHitResult hit = clipThroughLeaves(mc, o, end);
        if (hit.getType() == HitResult.Type.MISS) return;
        BlockPos at = hit.getBlockPos();
        if (RtsRally.selected.equals(ownBuildingAt(o, end)) && selCapacity() > 0) {     // v344: rally point on the building itself = new soldiers garrison
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.SetRally(RtsRally.selected, false, RtsRally.selected));
            RtsRally.rally = RtsRally.selected;
            marker = Vec3.atBottomCenterOf(RtsRally.selected.above()); markerAttack = false; markerTime = System.currentTimeMillis();
            return;
        }
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.SetRally(RtsRally.selected, false, at));
        RtsRally.rally = at;
        marker = Vec3.atBottomCenterOf(at.above()); markerAttack = false; markerTime = System.currentTimeMillis();
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (button == 0 && minimapDrag) { minimapDrag = false; return true; }
        if (camDrag != 0 && (button == 0 || button == 1 || button == 2)) {
            camDrag = 0;
            return true;
        }
        if (button == 0 && dragging) {
            dragging = false;
            finishSelect(mx, my);
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        mouseX = mx; mouseY = my;
        if (camDrag == 1) {                                       // Alt + left mouse: drag the map
            double gs = Minecraft.getInstance().getWindow().getGuiScale();
            RtsCamera.dragPan(dx * gs, dy * gs);
            return true;
        }
        if (minimapDrag && button == 0) {                         // drag on the minimap: camera follows the cursor
            double[] w = Minimap.screenToWorld(mx, my, width, height);
            if (w != null) RtsCamera.focusOn(w[0], w[1]);
            return true;
        }
        if (camDrag == 2) {                                       // Alt + right / middle mouse: rotate
            RtsCamera.rotate((float) (-dx * 0.35D));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    /** Selecting units: play the Pillager "hmm" as the soldier's reply (only when the selection changes). */
    private void finishSelect(double mx, double my) {
        Set<Integer> before = new LinkedHashSet<>(SELECTED);
        doFinishSelect(mx, my);
        if (!SELECTED.isEmpty() && !SELECTED.equals(before)) playSelectVoice();
    }

    private static void playSelectVoice() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        net.minecraft.world.entity.Entity first = null;
        for (int id : SELECTED) { var en = mc.level.getEntity(id); if (en != null) { first = en; if (en instanceof com.aoe2mod.entity.VillagerUnit) break; } }
        if (first == null) return;
        boolean vil = first instanceof com.aoe2mod.entity.VillagerUnit;
        var ev = com.aoe2mod.unit.UnitVoices.ack(first);          // v631: voice by the selected unit's faction
        mc.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(ev, 0.9F + mc.level.random.nextFloat() * 0.25F, vil ? 1.0F : 0.8F));
    }

    private void doFinishSelect(double mx, double my) {
        boolean click = Math.abs(mx - dragX0) < 4 && Math.abs(my - dragY0) < 4;
        ResourceInfo.clear();
        List<Mob> mine = myUnits();
        if (!hasShiftDown()) SELECTED.clear();
        RtsRally.clear();
        if (click) {
            Mob best = null;
            double bd = 22.0D * 22.0D;
            for (Mob u : mine) {
                double[] a = CommandView.project(center(u));
                if (a == null) continue;
                double d = (a[0] - mx) * (a[0] - mx) + (a[1] - my) * (a[1] - my);
                if (d < bd) { bd = d; best = u; }
            }
            if (best == null && rts()) openBuildingUnderCursor(mx, my);
            else RtsRally.clear();
            if (best != null) {
                long now = System.currentTimeMillis();
                if (hasControlDown() || (best.getId() == lastClickId && now - lastClickTime < 350L)) {      // double click: select all visible units of the same type
                    for (Mob u : mine) {
                        double[] a = CommandView.project(center(u));
                        if (u.getType() == best.getType() && a != null && a[0] >= 0 && a[0] <= width && a[1] >= 0 && a[1] <= height) SELECTED.add(u.getId());
                    }
                } else if (hasShiftDown() && SELECTED.contains(best.getId())) {
                    SELECTED.remove(best.getId());
                } else {
                    SELECTED.add(best.getId());
                }
                lastClickId = best.getId();
                lastClickTime = now;
            }
            return;
        }
        double x1 = Math.min(dragX0, mx), x2 = Math.max(dragX0, mx), y1 = Math.min(dragY0, my), y2 = Math.max(dragY0, my);
        for (Mob u : mine) {
            double[] a = CommandView.project(center(u));
            if (a != null && a[0] >= x1 && a[0] <= x2 && a[1] >= y1 && a[1] <= y2) SELECTED.add(u.getId());
        }
        Minecraft mcs = Minecraft.getInstance();                       // like RoN / AoE2: a box mixing soldiers and villagers takes only soldiers
        if (!hasShiftDown() && mcs.level != null) {
            boolean soldier = false;
            for (int id : SELECTED) if (mcs.level.getEntity(id) instanceof AoeUnitEntity) { soldier = true; break; }
            if (soldier) SELECTED.removeIf(id -> mcs.level.getEntity(id) instanceof VillagerUnit);
        }
    }


    /** RTS camera selection ray: passes through leaves / bushes (not hiding logs, deposits, buildings behind). */
    static BlockHitResult clipThroughLeaves(Minecraft mc, Vec3 o, Vec3 end) {
        Vec3 from = o;
        Vec3 dir = end.subtract(o).normalize();
        BlockHitResult hit = mc.level.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        for (int i = 0; i < 24 && hit.getType() != HitResult.Type.MISS; i++) {
            net.minecraft.world.level.block.state.BlockState st = mc.level.getBlockState(hit.getBlockPos());
            if (!(st.is(net.minecraft.tags.BlockTags.LEAVES) || st.getBlock() instanceof net.minecraft.world.level.block.BushBlock
                    && !(st.getBlock() instanceof com.aoe2mod.block.DepositBlock))) break;
            from = hit.getLocation().add(dir.scale(0.02D));
            BlockHitResult next = mc.level.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
            if (next.getType() == HitResult.Type.MISS) return hit;      // only sky behind the leaves: keep the leaf hit point
            hit = next;
        }
        return hit;
    }

    /** Own construction site under the mouse ray; returns its core block, or null. */
    private static BlockPos ownSiteAt(Vec3 o, Vec3 end, double blockDist) {
        Minecraft mc = Minecraft.getInstance();
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (com.aoe2mod.network.HitboxSync.Box b : com.aoe2mod.client.ClientHitboxes.all()) {
            if (!b.site() || b.owner() == null || !b.owner().equals(mc.player.getUUID())) continue;
            var c = com.aoe2mod.client.ClientHitboxes.pickBox(b).inflate(0.6D).clip(o, end);
            if (c.isPresent()) {
                double d = c.get().distanceTo(o);
                if (d < bd && d < blockDist + 3.0D) { bd = d; best = b.core(); }
            }
        }
        return best;
    }

    /** v840: any foundation (building under construction) under the mouse ray, nearest; null if none. */
    private static BlockPos siteAt(Vec3 o, Vec3 end) {
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (com.aoe2mod.network.HitboxSync.Box b : com.aoe2mod.client.ClientHitboxes.all()) {
            if (!b.site()) continue;
            var c = com.aoe2mod.client.ClientHitboxes.pickBox(b).inflate(0.6D).clip(o, end);
            if (c.isPresent()) {
                double d = c.get().distanceTo(o);
                if (d < bd) { bd = d; best = b.core(); }
            }
        }
        return best;
    }

    /** Own damaged building (health < 100%) under the mouse ray; null if none. */
    private static BlockPos damagedOwnAt(Vec3 o, Vec3 end) {
        BlockPos own = ownBuildingAt(o, end);
        if (own == null) return null;
        for (com.aoe2mod.network.HitboxSync.Box b : com.aoe2mod.client.ClientHitboxes.all()) if (b.core().equals(own)) return b.frac() < 0.999F ? own : null;
        return null;
    }

    /** Nearest finished building of any owner under the mouse ray; null if none. */
    private static BlockPos anyBuildingAt(Vec3 o, Vec3 end) {
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (com.aoe2mod.network.HitboxSync.Box b : com.aoe2mod.client.ClientHitboxes.all()) {
            if (b.site() || b.owner() == null) continue;
            var c = com.aoe2mod.client.ClientHitboxes.pickBox(b).inflate(0.4D).clip(o, end);
            if (c.isPresent()) {
                double d = c.get().distanceTo(o);
                if (d < bd) { bd = d; best = b.core(); }
            }
        }
        return best;
    }

    /** Nearest own building (with hitbox) under the mouse ray; null if none. */
    private static BlockPos ownBuildingAt(Vec3 o, Vec3 end) {
        Minecraft mc = Minecraft.getInstance();
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (com.aoe2mod.network.HitboxSync.Box b : com.aoe2mod.client.ClientHitboxes.all()) {
            if (b.site() || b.owner() == null || !b.owner().equals(mc.player.getUUID())) continue;
            var c = com.aoe2mod.client.ClientHitboxes.pickBox(b).inflate(0.4D).clip(o, end);
            if (c.isPresent()) {
                double d = c.get().distanceTo(o);
                if (d < bd) { bd = d; best = b.core(); }
            }
        }
        return best;
    }

    /** RTS: clicking own building (wall, roof, yard...) asks the server to open its training panel. */
    private void openBuildingUnderCursor(double mx, double my) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        Vec3 o = CommandView.origin(mx, my);
        Vec3 end = o.add(CommandView.ray(mx, my).scale(200.0D));
        BlockHitResult hit = clipThroughLeaves(mc, o, end);
        BlockPos own = ownBuildingAt(o, end);
        BuildingBars.selected = own != null ? own : anyBuildingAt(o, end);   // v681: clicking enemy buildings shows health too
        if (BuildingBars.selected == null) BuildingBars.selected = siteAt(o, end);      // v840 (RoN): click a foundation to see its build progress
        //                                               // v681: clicking any building selects it (health bar + info panel), even houses / camps without a menu
        if (own != null) { ModNetwork.CHANNEL.sendToServer(new ModNetwork.RtsUse(own)); return; }
        net.minecraft.world.entity.Entity game = null;                              // game under the cursor: show the Food amount
        double gd = 24.0D * 24.0D;
        for (net.minecraft.world.entity.Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof com.aoe2mod.entity.WildGameEntity) || !e.isAlive()) continue;
            double[] a = CommandView.project(e.getBoundingBox().getCenter());
            if (a == null) continue;
            double d = (a[0] - mx) * (a[0] - mx) + (a[1] - my) * (a[1] - my);
            if (d < gd) { gd = d; game = e; }
        }
        if (game != null && ResourceInfo.showGame(game)) return;
        BlockPos res = ResourceInfo.pick(mc, o, end);                                  // v202: OUTLINE ray (berry bushes / fish have no collision)
        if (res != null && ResourceInfo.showBlock(mc, res)) return;
        if (hit.getType() != HitResult.Type.MISS && ResourceInfo.showBlock(mc, hit.getBlockPos())) return;   // tree / deposit / berry bush: show remaining reserve
        if (hit.getType() != HitResult.Type.MISS) ModNetwork.CHANNEL.sendToServer(new ModNetwork.RtsUse(hit.getBlockPos()));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (ScrollTip.active()) { ScrollTip.scroll(delta); return true; }               // v356: a long tooltip showing: the wheel scrolls it, no camera zoom
        if (rts() && RtsCamera.active) {
            if (buildOpen && mx >= popX() && mx <= popX() + popW() && my >= popY() && my < popBottom()) return true;
            if (RtsPlacement.building != null && !RtsPlacement.building.isWall() && !hasControlDown() && delta != 0.0D) {   // v602: like RoN, while placing a building the wheel rotates 90° (Ctrl + wheel still zooms)
                RtsPlacement.rot = Math.floorMod(RtsPlacement.rot + (delta > 0 ? 1 : -1), 4);
                return true;
            }
            Vec3 zo = CommandView.origin(mx, my), zr = CommandView.ray(mx, my);
            if (!overUi(mx, my) && zr.y < -0.05D) {                                          // zoom toward the cursor (the ground point under it stays still)
                double zt = (RtsCamera.focusY() - zo.y) / zr.y;
                RtsCamera.zoomAt(delta, zo.x + zr.x * zt, zo.z + zr.z * zt);
            } else RtsCamera.zoom(delta);
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
    }

    /**
     * Right click: enemy under cursor → attack; animal with villagers → hunt; otherwise go to the ground point
     * (villagers: chop trees / mine / pick berries / farm / fish there).
     */
    private void issueCommand(double mx, double my) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (SELECTED.isEmpty()) {
            mc.player.displayClientMessage(Component.translatable("gui.aoe2.command.none"), true);
            return;
        }
        boolean villagers = selectedHasVillager();
        Vec3 o = CommandView.origin(mx, my);
        Vec3 dir = CommandView.ray(mx, my);
        Vec3 end = o.add(dir.scale(200.0D));
        BlockHitResult hit = clipThroughLeaves(mc, o, end);
        double blockDist = hit.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : hit.getLocation().distanceTo(o);
        if (!villagers && selectedHasFootArcher()) {                      // v205: right click own Wagon Laager = selected foot archers board
            for (AoeUnitEntity w : mc.level.getEntitiesOfClass(AoeUnitEntity.class, new AABB(o, end).inflate(2.0D),
                    x -> x.isAlive() && mine(x) && x.getUnit().tags.contains("siege_wagon") && !SELECTED.contains(x.getId()))) {
                var wc = w.getBoundingBox().inflate(0.35D).clip(o, end);
                if (wc.isPresent() && wc.get().distanceTo(o) < blockDist + 1.0D) {
                    send(ModNetwork.GroupOrder.BOARD, BlockPos.ZERO, w.getId());
                    marker = w.position(); markerAttack = false; markerTime = System.currentTimeMillis();
                    return;
                }
            }
        }
        if (!villagers && selectedHasSlime()) {                           // v733: right click own Slime = the selected Slime eats it (RoN Consume)
            for (AoeUnitEntity w : mc.level.getEntitiesOfClass(AoeUnitEntity.class, new AABB(o, end).inflate(2.0D),
                    x -> x.isAlive() && mine(x) && x.isSizedSlime() && !SELECTED.contains(x.getId()))) {
                var wc = w.getBoundingBox().inflate(0.35D).clip(o, end);
                if (wc.isPresent() && wc.get().distanceTo(o) < blockDist + 1.0D) {
                    send(ModNetwork.GroupOrder.CONSUME, BlockPos.ZERO, w.getId());
                    marker = w.position(); markerAttack = false; markerTime = System.currentTimeMillis();
                    return;
                }
            }
        }
        if (!villagers) {                                                 // v732: right click own Spider / Hoglin = riders climb on (RoN Mount)
            for (AoeUnitEntity w : mc.level.getEntitiesOfClass(AoeUnitEntity.class, new AABB(o, end).inflate(2.0D),
                    x -> x.isAlive() && mine(x) && !x.isVehicle() && !SELECTED.contains(x.getId()) && selectedCanMount(x))) {
                var wc = w.getBoundingBox().inflate(0.35D).clip(o, end);
                if (wc.isPresent() && wc.get().distanceTo(o) < blockDist + 1.0D) {
                    send(ModNetwork.GroupOrder.MOUNT, BlockPos.ZERO, w.getId());
                    marker = w.position(); markerAttack = false; markerTime = System.currentTimeMillis();
                    return;
                }
            }
        }
        if (selectedHasRider()) {                                         // v344: right click own ram = selected infantry / villagers / foot archers board
            for (AoeUnitEntity w : mc.level.getEntitiesOfClass(AoeUnitEntity.class, new AABB(o, end).inflate(2.0D),
                    x -> x.isAlive() && mine(x) && com.aoe2mod.building.Garrison.ramCapacity(x.getUnit().id) > 0 && !SELECTED.contains(x.getId()))) {
                var wc = w.getBoundingBox().inflate(0.35D).clip(o, end);
                if (wc.isPresent() && wc.get().distanceTo(o) < blockDist + 1.0D) {
                    send(ModNetwork.GroupOrder.GARRISON, BlockPos.ZERO, w.getId());
                    marker = w.position(); markerAttack = false; markerTime = System.currentTimeMillis();
                    return;
                }
            }
        }
        LivingEntity target = null;
        double best = Double.MAX_VALUE;
        final boolean seeThrough = true;       // v962 (RoN CursorClientEvents): the mouse ray only needs to cut the unit's selection box, building blocks do NOT occlude; units always beat buildings
        for (LivingEntity e : mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(o, end).inflate(2.0D), x -> x.isAlive() && x != mc.player)) {
            boolean game = e instanceof Animal || e instanceof WildGameEntity;
            if (!(e instanceof Enemy) && !(e instanceof AoeUnitEntity) && !game || mine(e) || SELECTED.contains(e.getId())) continue;
            var c = e.getBoundingBox().inflate(0.35D).clip(o, end);
            if (c.isPresent()) {
                double d = c.get().distanceTo(o);
                if (d >= blockDist + 1.0D && !seeThrough) continue;
                Vec3 cen = center(e);                                        // pick the one closest to the mouse ray (not closest to the camera)
                double along = cen.subtract(o).dot(dir);
                double off = cen.subtract(o.add(dir.scale(along))).length();
                if (off < best) { best = off; target = e; }
            }
        }
        if (target != null) {
            boolean game = target instanceof Animal || target instanceof WildGameEntity;
            if (game && villagers) send(ModNetwork.GroupOrder.GATHER, target.blockPosition(), target.getId());
            else send(ModNetwork.GroupOrder.ATTACK, BlockPos.ZERO, target.getId());
            marker = target.position(); markerAttack = !game; markerTime = System.currentTimeMillis();
            markerEntity = markerAttack ? target.getId() : -1;
        } else if ((!villagers || hasControlDown()) && garrisonCoreAt(o, end) != null) {
            BlockPos core = garrisonCoreAt(o, end);                       // v344: right click own Town Center / Castle / tower = garrison (villagers: Ctrl + right click)
            send(ModNetwork.GroupOrder.GARRISON, core, -1);
            marker = Vec3.atBottomCenterOf(core); markerAttack = false; markerTime = System.currentTimeMillis();
        } else if (villagers && damagedOwnAt(o, end) != null) {
            BlockPos core = damagedOwnAt(o, end);                          // v684: right click own damaged building: villagers repair (like RoN)
            send(ModNetwork.GroupOrder.GATHER, core, -1);
            marker = Vec3.atBottomCenterOf(core); markerAttack = false; markerTime = System.currentTimeMillis();
        } else if (villagers && ownSiteAt(o, end, blockDist) != null) {
            BlockPos core = ownSiteAt(o, end, blockDist);                 // clicking a construction floor: villagers come to build (Shift = queue for later)
            send(hasShiftDown() ? ModNetwork.GroupOrder.GATHER_QUEUE : ModNetwork.GroupOrder.GATHER, core, -1);
            marker = Vec3.atBottomCenterOf(core); markerAttack = false; markerTime = System.currentTimeMillis();
        } else if (!villagers && (selectedHasSiege() || selectedHasEngineer()) && enemyBuildingAt(o, end, blockDist) != null) {
            com.aoe2mod.network.HitboxSync.Box bx = enemyBuildingAt(o, end, blockDist);
            send(ModNetwork.GroupOrder.ATTACK_BUILDING, bx.core(), -1);          // siege weapons attack enemy buildings
            marker = bx.box().getCenter(); markerAttack = true; markerTime = System.currentTimeMillis();
            markerEntity = -1;
        } else if (hit.getType() != HitResult.Type.MISS) {
            BlockPos pos = hit.getBlockPos();
            if (villagers) send(ModNetwork.GroupOrder.GATHER, pos, -1);
            else send(UnitCommand.MOVE.ordinal(), pos.above(), -1);
            marker = Vec3.atBottomCenterOf(pos.above()); markerAttack = false; markerTime = System.currentTimeMillis();
        }
    }

    /** Core of own garrisonable building (Town Center, Castle, tower) under the mouse ray, or null. */
    private static BlockPos garrisonCoreAt(Vec3 o, Vec3 end) {
        Minecraft mc = Minecraft.getInstance();
        BlockPos core = ownBuildingAt(o, end);
        if (core == null || mc.level == null) return null;
        return mc.level.getBlockEntity(core) instanceof com.aoe2mod.block.OwnedBlockEntity be && com.aoe2mod.building.Garrison.enterable(be) ? core : null;
    }

    /** Whether anyone in the selection can board a ram (villagers, infantry, foot archers). */
    private boolean selectedHasRider() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (int id : SELECTED) if (com.aoe2mod.building.Garrison.canRide(mc.level.getEntity(id)) || com.aoe2mod.building.Garrison.canRideShip(mc.level.getEntity(id))) return true;
        return false;
    }

    private boolean selectedHasLoadedRam() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (int id : SELECTED) if (mc.level.getEntity(id) instanceof AoeUnitEntity u && com.aoe2mod.building.Garrison.ramCapacity(u.getUnit().id) > 0) return true;
        return false;
    }

    private boolean selectedHasPlantableWagon() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (int id : SELECTED) if (mc.level.getEntity(id) instanceof AoeUnitEntity u && u.canPlant()) return true;
        return false;
    }

    /** v732: the selection contains a RoN-style riding pair (a mount carrying someone, or a rider). */
    private boolean selectedHasMounted() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (int id : SELECTED) {
            if (!(mc.level.getEntity(id) instanceof AoeUnitEntity u)) continue;
            if (u.getVehicle() instanceof AoeUnitEntity m && m.isMountFor(u)) return true;
            for (net.minecraft.world.entity.Entity r : u.getPassengers()) if (r instanceof AoeUnitEntity a && u.isMountFor(a)) return true;
        }
        return false;
    }

    private boolean selectedHasSlime() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (int id : SELECTED) if (mc.level.getEntity(id) instanceof AoeUnitEntity u && u.isSizedSlime()) return true;
        return false;
    }

    /** v732: the selection contains a soldier who can ride this mount. */
    private boolean selectedCanMount(AoeUnitEntity mount) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (int id : SELECTED) if (mc.level.getEntity(id) instanceof AoeUnitEntity u && !u.isPassenger() && mount.isMountFor(u)) return true;
        return false;
    }

    private boolean selectedHasFootArcher() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (int id : SELECTED) if (mc.level.getEntity(id) instanceof AoeUnitEntity u && u.getUnit().tags.contains("foot_archer")) return true;
        return false;
    }

    // ------------------------------------------------------------------ & movement keys
    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (rts() && CivKeys.OPEN_SANDBOX.matches(key, scan) && ClientMatch.sandbox()) { Minecraft.getInstance().setScreen(new SandboxScreen()); return true; }      // v950
        if (rts() && CivKeys.OPEN_LOBBY.matches(key, scan) && ClientMatch.known && !ClientMatch.inLobby()) { ClientMatch.openLobbyPeek(this); return true; }      // v748: F9 opens the lobby mid-match
        if (rts() && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || Minecraft.getInstance().options.keyCommand.matches(key, scan))) {   // v863 (RoN): chat = Enter (T is an ability key), / = command
            Minecraft mc = Minecraft.getInstance();
            RtsCamera.returnAfterChat = true;
            mc.setScreen(new RtsChatScreen(mc.options.keyCommand.matches(key, scan) ? "/" : "", this));
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && leftAction != null) { leftAction = null; return true; }
        if (rts() && RtsCamera.active && !hasControlDown() && !hasAltDown() && !(key == GLFW.GLFW_KEY_R && RtsPlacement.building != null) && ronHotkey(key)) return true;   // v863: RoN hotkeys
        if (CivKeys.OPEN_DIPLOMACY.matches(key, scan)) {
            CivKeys.ForgeBus.requestDiplomacy();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && DummyCarryClient.active) { DummyCarryClient.cancel(); return true; }
        if (key == GLFW.GLFW_KEY_ESCAPE && (RtsPlacement.active() || buildOpen)) {      // Esc: cancel placement / close build menu, don't exit yet
            RtsPlacement.stop();
            buildOpen = false;
            rebuildWidgets();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && rts() && (!SELECTED.isEmpty() || ClientBuilding.active())) {       // Esc: deselect first, press again to exit
            SELECTED.clear();
            RtsRally.clear();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && AbilityBar.armed != null) { AbilityBar.cancel(); return true; }
        if (key == GLFW.GLFW_KEY_ESCAPE && RtsRally.armed) {
            RtsRally.armed = false;
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && rts() && RtsCamera.active) {   // v364: once set to RTS style you stay in RTS for the match; Esc opens the pause menu then returns
            Minecraft mcp = Minecraft.getInstance();
            RtsCamera.returnAfterChat = true;
            mcp.setScreen(new net.minecraft.client.gui.screens.PauseScreen(true));
            return true;
        }
        if (rts() && RtsCamera.active && hasAltDown() && (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT)) {   // RoN: Alt + arrows = rotate 90 degrees
            RtsCamera.snapRotate(key == GLFW.GLFW_KEY_RIGHT ? 1 : -1);
            return true;
        }
        if (rts() && key == GLFW.GLFW_KEY_GRAVE_ACCENT) { SELECTED.clear(); RtsRally.clear(); rebuildWidgets(); return true; }     // v943 (RoN): ~ = deselect all
        if (rts() && key == GLFW.GLFW_KEY_TAB && !SELECTED.isEmpty()) { cycleSubgroup(hasShiftDown() ? -1 : 1); return true; }       // v943 (RoN): Tab / Shift+Tab cycles the portrait's unit type
        if (rts() && RtsCamera.active && key >= GLFW.GLFW_KEY_F4 && key <= GLFW.GLFW_KEY_F7) {                                   // v943 (RoN): Shift+F4..F7 saves a camera position, F4..F7 jumps to it
            int slot = key - GLFW.GLFW_KEY_F4;
            if (hasShiftDown()) {
                CAM_SLOTS[slot] = new double[]{RtsCamera.focusX(), RtsCamera.focusZ()};
                Minecraft.getInstance().player.displayClientMessage(Component.translatable("gui.aoe2.camera.saved", slot + 4), true);
            } else if (CAM_SLOTS[slot] != null) RtsCamera.focusOn(CAM_SLOTS[slot][0], CAM_SLOTS[slot][1]);
            return true;
        }
        if (rts() && key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9) {                          // control groups: Ctrl+number saves, Shift+number adds, Alt+number moves, number recalls (double press = go there)
            controlGroup(key - GLFW.GLFW_KEY_0);
            return true;
        }
        if (rts() && key == GLFW.GLFW_KEY_SPACE && RtsCamera.active) {                             // Space: camera to the selected group
            centerOnSelection();
            return true;
        }
        if (CivKeys.OPEN_COMMAND_MODE.matches(key, scan)) {
            if (rts() && RtsCamera.active) return true;               // v364: RTS style can't be exited with G
            onClose();
            return true;
        }
        if (rts() && key == GLFW.GLFW_KEY_U) {                          // v344: U = release all garrisoned soldiers (selected building, or selected ram)
            if (SELECTED.isEmpty() && ClientBuilding.active() && selEnterable()) ModNetwork.CHANNEL.sendToServer(new ModNetwork.GarrisonRelease(ClientBuilding.pos));
            else if (selectedHasLoadedRam()) send(ModNetwork.GroupOrder.UNGARRISON, BlockPos.ZERO, -1);
            return true;
        }
        if (rts() && key == GLFW.GLFW_KEY_H && hasControlDown()) {     // v863: Ctrl+H (H = Hold like RoN)                          // H: toggle 3D hitbox boxes of all buildings
            HitboxRenderer.showAll = !HitboxRenderer.showAll;
            Minecraft.getInstance().player.displayClientMessage(Component.translatable(HitboxRenderer.showAll ? "message.aoe2.hitbox.on" : "message.aoe2.hitbox.off"), true);
            return true;
        }
        if (rts() && key == GLFW.GLFW_KEY_L && hasControlDown()) {     // v863: Ctrl+L (L = a building hotkey like RoN)                          // L: hide / show leaves (like RoN's leaf hiding option)
            RtsCamera.toggleLeaves();
            Minecraft.getInstance().player.displayClientMessage(Component.literal(RtsCamera.hideLeaves ? "Leaves hidden (press L to show again)" : "Leaves shown"), true);
            return true;
        }
        if (rts() && key == GLFW.GLFW_KEY_BACKSPACE) {                 // RoN: Backspace = deselect all
            SELECTED.clear();
            RtsRally.clear();
            return true;
        }
        if (rts() && RtsCamera.active && (key == GLFW.GLFW_KEY_COMMA || key == GLFW.GLFW_KEY_PERIOD)) {   // RoN: < and > rotate the camera 90 degrees
            RtsCamera.snapRotate(key == GLFW.GLFW_KEY_PERIOD ? 1 : -1);
            return true;
        }
        if (rts() && key == GLFW.GLFW_KEY_D && hasControlDown() && selectedHasVillager()) {   // Ctrl+D: villagers return resources to storage
            send(ModNetwork.GroupOrder.RETURN, BlockPos.ZERO, -1);
            return true;
        }
        if (RtsPlacement.building != null && key == GLFW.GLFW_KEY_R) {
            RtsPlacement.rot = (RtsPlacement.rot + 1) % 4;
            return true;
        }
        if (key == GLFW.GLFW_KEY_A && hasControlDown()) {            // Ctrl+A: select all own soldiers / villagers
            SELECTED.clear();
            for (Mob u : myUnits()) SELECTED.add(u.getId());
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    private static final double[][] CAM_SLOTS = new double[4][];

    /** RoN cycleUnitSubgroups: switch the portrait to the next (or previous) unit type among the selected. */
    private void cycleSubgroup(int dir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        java.util.LinkedHashMap<Object, Integer> firstOfType = new java.util.LinkedHashMap<>();
        List<LivingEntity> sel = new ArrayList<>();
        for (int id : SELECTED) if (mc.level.getEntity(id) instanceof LivingEntity e && e.isAlive()) sel.add(e);
        sel.sort(java.util.Comparator.comparing((LivingEntity e) -> e.getType().toString()).thenComparingInt(LivingEntity::getId));
        for (LivingEntity e : sel) firstOfType.putIfAbsent(e.getType(), e.getId());
        if (firstOfType.size() <= 1) return;
        List<Integer> firsts = new ArrayList<>(firstOfType.values());
        LivingEntity cur = primaryEntity();
        int at = 0;
        if (cur != null) for (int k = 0; k < firsts.size(); k++) if (mc.level.getEntity(firsts.get(k)) instanceof LivingEntity f && f.getType() == cur.getType()) at = k;
        primaryId = firsts.get(Math.floorMod(at + dir, firsts.size()));
        rebuildWidgets();
    }

    private void controlGroup(int n) {
        Minecraft mc = Minecraft.getInstance();
        while (GROUPS.size() <= n) GROUPS.add(new LinkedHashSet<>());
        if (hasShiftDown()) {                                                                        // v943 (RoN): Shift+number = add to group
            GROUPS.get(n).addAll(SELECTED);
            mc.player.displayClientMessage(Component.translatable("gui.aoe2.group.saved", n, GROUPS.get(n).size()), true);
            return;
        }
        if (hasAltDown()) {                                                                          // v943 (RoN): Alt+number = move wholly to this group (remove from others)
            for (Set<Integer> other : GROUPS) other.removeAll(SELECTED);
            GROUPS.set(n, new LinkedHashSet<>(SELECTED));
            mc.player.displayClientMessage(Component.translatable("gui.aoe2.group.saved", n, SELECTED.size()), true);
            return;
        }
        if (hasControlDown()) {
            GROUPS.set(n, new LinkedHashSet<>(SELECTED));
            mc.player.displayClientMessage(Component.translatable("gui.aoe2.group.saved", n, SELECTED.size()), true);
            return;
        }
        Set<Integer> g = GROUPS.get(n);
        long now = System.currentTimeMillis();
        boolean twice = lastGroupKey == n && now - lastGroupTime < 400L;
        lastGroupKey = n;
        lastGroupTime = now;
        SELECTED.clear();
        RtsRally.clear();
        for (int id : g) if (mc.level != null && mc.level.getEntity(id) instanceof LivingEntity u && u.isAlive()) SELECTED.add(id);
        if (twice) centerOnSelection();
    }

    private void centerOnSelection() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !RtsCamera.active) return;
        double x = 0, z = 0;
        int n = 0;
        for (int id : SELECTED) {
            var e = mc.level.getEntity(id);
            if (e != null) { x += e.getX(); z += e.getZ(); n++; }
        }
        if (n > 0) RtsCamera.focusOn(x / n, z / n);
        else if (RtsRally.selected != null) RtsCamera.focusOn(RtsRally.selected.getX() + 0.5D, RtsRally.selected.getZ() + 0.5D);
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        SELECTED.removeIf(id -> mc.level == null || !(mc.level.getEntity(id) instanceof LivingEntity u) || !u.isAlive());
        autoBuildMenu(mc);
        if (idleButton != null && mc.level != null && mc.level.getGameTime() % 10 == 0) {
            idleCount = idleVillagers().size();
            idleButton.visible = idleCount > 0;                                     // v841: RoN hides the idle workers button when nobody is idle
        }
        if (rts() && builtForBuilding != ClientBuilding.active()) rebuildWidgets();
        if (ClientMatch.pendingTc && RtsPlacement.building != com.aoe2mod.building.Building.TOWN_CENTER)      // Custom map: the starting Town Center must be placed first
            RtsPlacement.start(com.aoe2mod.building.Building.TOWN_CENTER, BuildingPlacement.rotationFor(Direction.fromYRot(RtsCamera.yaw())).ordinal());
        if (RtsCamera.active) return;                 // the RTS camera handles movement; the player stands still
        long win = mc.getWindow().getWindow();
        var o = mc.options;
        for (KeyMapping k : new KeyMapping[]{o.keyUp, o.keyDown, o.keyLeft, o.keyRight, o.keyJump}) {
            if (k.getKey().getType() == InputConstants.Type.KEYSYM) k.setDown(InputConstants.isKeyDown(win, k.getKey().getValue()));
        }
        float yaw = mc.player.getYRot(), pitch = mc.player.getXRot();
        if (InputConstants.isKeyDown(win, GLFW.GLFW_KEY_LEFT)) yaw -= 5.0F;
        if (InputConstants.isKeyDown(win, GLFW.GLFW_KEY_RIGHT)) yaw += 5.0F;
        if (InputConstants.isKeyDown(win, GLFW.GLFW_KEY_UP)) pitch -= 3.0F;
        if (InputConstants.isKeyDown(win, GLFW.GLFW_KEY_DOWN)) pitch += 3.0F;
        mc.player.setYRot(yaw);
        mc.player.setXRot(Math.max(-89.0F, Math.min(89.0F, pitch)));
    }

    @Override
    public void onClose() {
        RtsCamera.userExited = true;
        RtsCamera.exit();
        KeyMapping.releaseAll();
        super.onClose();
    }

    // ------------------------------------------------------------------ draw
    private static void outline(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        g.fill(x1, y1, x2 + 1, y1 + 1, color);
        g.fill(x1, y2, x2 + 1, y2 + 1, color);
        g.fill(x1, y1, x1 + 1, y2 + 1, color);
        g.fill(x2, y1, x2 + 1, y2 + 1, color);
    }

    /** Update the building placement position by the cursor (on the ground, not on the UI bar). */
    private void updatePlacement(int mx, int my) {
        Minecraft mc = Minecraft.getInstance();
        Building b = RtsPlacement.building;
        if ((b == null && !RtsPlacement.farm) || mc.level == null || mc.player == null) return;
        if (overUi(mx, my)) { RtsPlacement.origin = null; return; }
        Vec3 o = CommandView.origin(mx, my);
        Vec3 end = o.add(CommandView.ray(mx, my).scale(200.0D));
        BlockHitResult hit = clipThroughLeaves(mc, o, end);
        if (hit.getType() == HitResult.Type.MISS) { RtsPlacement.origin = null; return; }
        if (RtsPlacement.farm) {                                    // farm: centre = block under the cursor
            BlockPos hp = hit.getBlockPos();
            com.aoe2mod.economy.FarmPlots.Check chk = com.aoe2mod.economy.FarmPlots.check(mc.level, hp.getX(), hp.getZ());
            RtsPlacement.origin = new BlockPos(hp.getX(), chk.ok() || chk.y() > 0 ? chk.y() : hp.getY() + 1, hp.getZ());
            RtsPlacement.farmY = RtsPlacement.origin.getY();
            RtsPlacement.ok = chk.ok();
            RtsPlacement.why = chk.bad();
            if (hasShiftDown() && hostBoxAt(hp) != null) { RtsPlacement.ok = true; RtsPlacement.why = null; }      // Shift on Mill / TC: allow the click
            return;
        }
        boolean faceOk = hit.getDirection() == Direction.UP || mc.level.getBlockState(hit.getBlockPos()).canBeReplaced();
        BlockPos origin = BuildingItem.originFor(mc.level, hit.getBlockPos(), b, com.aoe2mod.building.BuildingTemplate.variantOfCiv(com.aoe2mod.civ.Civ.byId(com.aoe2mod.tech.ClientTech.civ)));
        if (b.isWall()) {                                           // walls: 2x2 segments from the start point to the cursor (AoE2 drag)
            RtsPlacement.rot = 0;
            RtsPlacement.wall.clear();
            RtsPlacement.wallOk.clear();
            BlockPos s = RtsPlacement.wallStart != null ? RtsPlacement.wallStart : origin;
            int gx = Math.round((origin.getX() - s.getX()) / 2.0F), gz = Math.round((origin.getZ() - s.getZ()) / 2.0F);
            int n = Math.min(Math.max(Math.abs(gx), Math.abs(gz)), RtsPlacement.MAX_WALL - 1);
            java.util.Set<Long> seen = new java.util.HashSet<>();
            for (int i = 0; i <= n; i++) {
                int cx = s.getX() + 2 * Math.round(gx * i / (float) Math.max(1, n)), cz = s.getZ() + 2 * Math.round(gz * i / (float) Math.max(1, n));
                int y = Integer.MIN_VALUE;
                for (int dx = -1; dx <= 0; dx++) for (int dz = -1; dz <= 0; dz++)
                    y = Math.max(y, com.aoe2mod.economy.FarmPlots.groundTop(mc.level, cx + dx, cz + dz));
                BlockPos p = new BlockPos(cx, y, cz);
                if (!seen.add(((long) cx << 32) ^ (cz & 0xFFFFFFFFL))) continue;
                RtsPlacement.wall.add(p);
                RtsPlacement.wallOk.add(BuildingPlacement.check(mc.level, p, b, com.aoe2mod.building.BuildingTemplate.variantOfCiv(com.aoe2mod.civ.Civ.byId(com.aoe2mod.tech.ClientTech.civ)), Rotation.NONE) == null);
            }
            RtsPlacement.origin = RtsPlacement.wall.isEmpty() ? null : RtsPlacement.wall.get(RtsPlacement.wall.size() - 1);
            RtsPlacement.ok = RtsPlacement.wallOkCount() > 0;
            return;
        }
        RtsPlacement.origin = origin;
        RtsPlacement.ok = faceOk && BuildingPlacement.check(mc.level, origin, b, com.aoe2mod.building.BuildingTemplate.variantOfCiv(com.aoe2mod.civ.Civ.byId(com.aoe2mod.tech.ClientTech.civ)), Rotation.values()[RtsPlacement.rot]) == null;
    }

    /** Compact RoN-style stat cell: icon + number in a small box; hover shows the stat name. */
    private void statBox(GuiGraphics g, String icon, String value, String labelKey, int x, int y, int w, int mx, int my) {
        RonHud.frameWithBg(g, x, y, w, 14);                                       // v842: RoN frame
        IconButton.draw(g, icon, x + 2, y + 2, 10);
        g.drawString(font, value, x + 14, y + 3, 0xFFFFFFFF, true);
        if (mx >= x && mx < x + w && my >= y && my < y + 14) {
            hoverTip = List.of(Component.translatable(labelKey).withStyle(net.minecraft.ChatFormatting.GOLD), Component.literal(value).withStyle(net.minecraft.ChatFormatting.WHITE));
        }
    }

    // ------------------------------------------------------------------ v863: RoN action + ability buttons (HudClientEvents, ActionButtons, Button.render)
    /** RoN CursorClientEvents.leftClickAction: the next left click in the world is an Attack / Build-Repair / Garrison order. */
    private static String leftAction;
    private static final int RF = 22;                                                     // RoN Button.DEFAULT_ICON_FRAME_SIZE
    private static final int[] AB_KEYS = {GLFW.GLFW_KEY_Q, GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_E, GLFW.GLFW_KEY_R, GLFW.GLFW_KEY_T,
            GLFW.GLFW_KEY_Y, GLFW.GLFW_KEY_U, GLFW.GLFW_KEY_I, GLFW.GLFW_KEY_O, GLFW.GLFW_KEY_P};
    /** RoN Factions.registerBuildings: abilitySlot1..10, then hotkey2 (L), hotkey3 (F), hotkey4 (C), hotkey9 (X), hotkey10 (H). */
    private static final int[] BUILD_KEYS = {GLFW.GLFW_KEY_Q, GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_E, GLFW.GLFW_KEY_R, GLFW.GLFW_KEY_T,
            GLFW.GLFW_KEY_Y, GLFW.GLFW_KEY_U, GLFW.GLFW_KEY_I, GLFW.GLFW_KEY_O, GLFW.GLFW_KEY_P,
            GLFW.GLFW_KEY_L, GLFW.GLFW_KEY_F, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_H};
    private static ResourceLocation ronIcon(String n) { return new ResourceLocation("aoe2", "textures/gui/hud/ron_icons/" + n + ".png"); }
    private static final ResourceLocation LADDER = new ResourceLocation("minecraft", "textures/block/ladder.png"),
            TRAPDOOR = new ResourceLocation("minecraft", "textures/block/oak_trapdoor.png");

    /** One RoN button: icon (texture, item, mod icon or building), hotkey, tooltip, selected frame, enabled, cooldown grey, left / right click. */
    private record RonBtn(ItemStack item, ResourceLocation tex, int texSize, String iconName, Building building, int key, List<Component> tip,
                          boolean selected, boolean enabled, float grey, boolean poor, Runnable left, Runnable right) {}
    private final List<Object[]> ronRects = new ArrayList<>();                            // {x, y, RonBtn} drawn this frame

    private static RonBtn texBtn(ResourceLocation tex, int texSize, int key, List<Component> tip, boolean selected, Runnable left, Runnable right) {
        return new RonBtn(null, tex, texSize, null, null, key, tip, selected, true, 0F, false, left, right);
    }

    private static RonBtn itemBtn(ItemStack item, int key, List<Component> tip, boolean selected, Runnable left) {
        return new RonBtn(item, null, 0, null, null, key, tip, selected, true, 0F, false, left, null);
    }

    private static List<Component> ronTips(String key) {
        return List.of(Component.translatable("gui.aoe2.ron." + key).withStyle(net.minecraft.ChatFormatting.GOLD),
                Component.translatable("gui.aoe2.ron." + key + ".tip").withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    private static List<Component> panelTips(String key) {
        return List.of(Component.translatable("gui.aoe2.panel." + key).withStyle(net.minecraft.ChatFormatting.GOLD),
                Component.translatable("gui.aoe2.panel." + key + ".tip").withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    private static void setLeftAction(String a) { leftAction = a; AbilityBar.cancel(); }

    /** RoN hudSelectedEntity: the unit whose portrait is shown (the clicked type in the group frame, else the first of the sorted selection). */
    private LivingEntity primaryEntity() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        List<LivingEntity> sel = new ArrayList<>();
        for (int id : SELECTED) {
            if (!(mc.level.getEntity(id) instanceof LivingEntity e) || !e.isAlive()) continue;
            if (id == primaryId) return e;
            sel.add(e);
        }
        sel.sort(java.util.Comparator.comparing((LivingEntity e) -> e.getType().toString()).thenComparingInt(LivingEntity::getId));
        return sel.isEmpty() ? null : sel.get(0);
    }

    /** RoN HudClientEvents action row: Attack, Build/Repair + Gather (workers), Garrison / Ungarrison, Hold (not workers), Stop, Call to Arms (villagers). */
    private List<RonBtn> actionButtons() {
        List<RonBtn> out = new ArrayList<>();
        LivingEntity p = primaryEntity();
        if (p == null || builtForBuilding || !mine(p)) return out;
        boolean worker = p instanceof VillagerUnit;
        if (p instanceof AoeUnitEntity)
            out.add(texBtn(ronIcon("sword"), 32, GLFW.GLFW_KEY_A, ronTips("attack"), "attack".equals(leftAction), () -> setLeftAction("attack"), null));
        if (p instanceof AoeUnitEntity ra && ra.getUnit().isRanged() && !ra.getUnit().isSiege())
            out.add(texBtn(ronIcon("sword"), 32, GLFW.GLFW_KEY_G, ronTips("attack_ground"), "attack_ground".equals(leftAction), () -> setLeftAction("attack_ground"), null));
        if (worker) {
            out.add(texBtn(ronIcon("shovel"), 32, GLFW.GLFW_KEY_B, List.of(Component.translatable("gui.aoe2.ron.build").withStyle(net.minecraft.ChatFormatting.GOLD),
                    Component.translatable("gui.aoe2.ron.build.tip").withStyle(net.minecraft.ChatFormatting.GRAY),
                    Component.translatable("gui.aoe2.ron.build.auto").withStyle(net.minecraft.ChatFormatting.DARK_GRAY)),
                    "build".equals(leftAction), () -> setLeftAction("build"), () -> send(ModNetwork.GroupOrder.AUTOREPAIR, BlockPos.ZERO, -1)));
            var res = ((VillagerUnit) p).getProfession().resource;
            String ic = res == com.aoe2mod.economy.ResourceType.WOOD ? "axe" : res == com.aoe2mod.economy.ResourceType.GOLD ? "pickaxe" : "no_gather";
            Component rn = Component.translatable(res == com.aoe2mod.economy.ResourceType.WOOD ? "gui.aoe2.ron.res.wood"
                    : res == com.aoe2mod.economy.ResourceType.GOLD ? "gui.aoe2.ron.res.gold" : "gui.aoe2.ron.res.none");
            out.add(texBtn(ronIcon(ic), 32, GLFW.GLFW_KEY_G, List.of(Component.translatable("gui.aoe2.ron.gather", rn).withStyle(net.minecraft.ChatFormatting.GOLD),
                    Component.translatable("gui.aoe2.ron.gather.tip").withStyle(net.minecraft.ChatFormatting.GRAY)), res != null, this::cycleGather, null));
        }
        boolean canGarrison = !(p instanceof AoeUnitEntity u) || !(u.getUnit().isSiege() || u.isShip() || u.isAirUnit());
        if (selectedHasLoadedRam())
            out.add(texBtn(TRAPDOOR, 16, GLFW.GLFW_KEY_N, ronTips("ungarrison"), false, () -> send(ModNetwork.GroupOrder.UNGARRISON, BlockPos.ZERO, -1), null));
        else if (canGarrison)
            out.add(texBtn(LADDER, 16, GLFW.GLFW_KEY_N, ronTips("garrison"), "garrison".equals(leftAction), () -> setLeftAction("garrison"), null));
        if (!worker)
            out.add(texBtn(ronIcon("chestplate"), 32, GLFW.GLFW_KEY_H, ronTips("hold"), p instanceof AoeUnitEntity u && u.getCommand() == UnitCommand.HOLD,
                    () -> { leftAction = null; send(UnitCommand.HOLD.ordinal(), BlockPos.ZERO, -1); }, null));
        out.add(texBtn(ronIcon("barrier"), 32, GLFW.GLFW_KEY_S, ronTips("stop"), false, () -> { leftAction = null; send(UnitCommand.IDLE.ordinal(), BlockPos.ZERO, -1); }, null));
        if (worker) out.add(itemBtn(new ItemStack(Items.BELL), GLFW.GLFW_KEY_V, ronTips("call_to_arms"), false, () -> send(ModNetwork.GroupOrder.CALL_TO_ARMS, BlockPos.ZERO, -1)));
        return out;
    }

    /** RoN TOGGLE_GATHER_TARGET: the selected villagers switch between wood and gold. */
    private void cycleGather() {
        LivingEntity p = primaryEntity();
        var cur = p instanceof VillagerUnit v ? v.getProfession().resource : null;
        var next = cur == com.aoe2mod.economy.ResourceType.WOOD ? com.aoe2mod.economy.Profession.GOLD_MINER : com.aoe2mod.economy.Profession.LUMBERJACK;
        for (int id : villagerIds()) ModNetwork.CHANNEL.sendToServer(new ModNetwork.VillagerOrder(id, next.ordinal()));
    }

    /** RoN ability rows: workers = their faction's building buttons (6 per row, hotkeys like Factions.registerBuildings); others = unit abilities. */
    private List<RonBtn> abilityButtons() {
        List<RonBtn> out = new ArrayList<>();
        Minecraft mc = Minecraft.getInstance();
        LivingEntity p = primaryEntity();
        if (p == null || builtForBuilding || mc.level == null || !mine(p)) return out;
        if (p instanceof VillagerUnit) {
            Building[] all = tabList();
            for (int i = 0; i < all.length; i++) {
                Building bd = all[i];
                List<Component> lock = lockLines(bd);
                boolean poor = !canAfford(bd);
                List<Component> tip = new ArrayList<>();
                tip.add(com.aoe2mod.building.BuildingNames.of(bd.id, ClientTech.civ).withStyle(net.minecraft.ChatFormatting.GOLD));
                tip.add(Component.translatable("gui.aoe2.build.cost", BuildingItem.costText(bd)).withStyle(poor ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.GRAY));
                tip.add(Component.translatable("gui.aoe2.build.size", bd.width, bd.depth).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
                tip.addAll(UnitStats.buildingInfo(bd.id));
                tip.addAll(lock);
                out.add(new RonBtn(null, null, 0, null, bd, i < BUILD_KEYS.length ? BUILD_KEYS[i] : 0, tip, RtsPlacement.building == bd,
                        lock.isEmpty(), 0F, poor, () -> startBuilding(bd), null));
            }
            // v881: RoN has only the faction building buttons here (no Farm / Militia / Back to Work cells); Call to Arms (V) covers militia
            return out;
        }
        int[] ids = SELECTED.stream().mapToInt(Integer::intValue).toArray();
        long now = mc.level.getGameTime();
        int k = 0;
        for (AbilityBar.Slot s : AbilityBar.slots(SELECTED)) {
            List<Component> tip = new ArrayList<>();
            tip.add(Component.translatable("ability.aoe2." + s.ab().id()).withStyle(net.minecraft.ChatFormatting.GOLD));
            tip.add(Component.translatable("ability.aoe2." + s.ab().id() + ".desc").withStyle(net.minecraft.ChatFormatting.GRAY));
            if (s.ab().cd() > 0) tip.add(Component.translatable("gui.aoe2.ability.cooldown", s.ab().cd() / 20).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
            if (s.ab().canAuto()) tip.add(Component.translatable(s.auto() ? "gui.aoe2.ability.auto_on" : "gui.aoe2.ability.auto_off").withStyle(net.minecraft.ChatFormatting.GREEN));
            long left = s.cdUntil() - now;
            float grey = left > 0 && s.ab().cd() > 0 ? (float) Math.min(1.0D, (double) left / s.ab().cd()) : 0F;
            boolean sel = s.ab().id().equals(AbilityBar.armed) || s.active() || s.auto();
            out.add(new RonBtn(new ItemStack(s.ab().icon()), null, 0, null, null, k < AB_KEYS.length ? AB_KEYS[k] : 0, tip, sel, true, grey, false,
                    () -> { leftAction = null; AbilityBar.click(s, ids, 0); }, () -> AbilityBar.click(s, ids, 1)));
            k++;
        }
        if (selectedHasCreeper())
            out.add(new RonBtn(null, null, 0, "detonate", null, k < AB_KEYS.length ? AB_KEYS[k++] : 0, panelTips("detonate"), false, true, 0F, false,
                    () -> send(ModNetwork.GroupOrder.DETONATE, BlockPos.ZERO, -1), null));
        if (selectedHasMounted())
            out.add(itemBtn(new ItemStack(Items.SADDLE), k < AB_KEYS.length ? AB_KEYS[k++] : 0, panelTips("eject"), false, () -> send(ModNetwork.GroupOrder.EJECT, BlockPos.ZERO, -1)));
        if (selectedHasPlantableWagon())
            out.add(new RonBtn(null, null, 0, "plant", null, k < AB_KEYS.length ? AB_KEYS[k++] : 0, panelTips("plant"), false, true, 0F, false, this::plantClick, null));
        return out;
    }

    private void plantClick() {
        long now = System.currentTimeMillis();
        if (now > plantConfirmUntil) {
            plantConfirmUntil = now + 4000L;
            Minecraft.getInstance().player.displayClientMessage(Component.translatable("gui.aoe2.panel.plant.confirm"), true);
        } else {
            plantConfirmUntil = 0L;
            send(ModNetwork.GroupOrder.PLANT, BlockPos.ZERO, -1);
        }
    }

    /** RoN layout: action row at (0, screenHeight - 22); ability rows above it at screenHeight - 48, 6 per row, extra rows going up. */
    private void drawRonButtons(GuiGraphics g, int mx, int my) {
        ronRects.clear();
        ronGridTop = Integer.MAX_VALUE;
        if (!rts() || builtForBuilding || SELECTED.isEmpty()) return;
        List<RonBtn> acts = actionButtons(), abs = abilityButtons();
        int x = 0, y = height - RF;
        for (RonBtn b : acts) { drawRon(g, b, x, y, mx, my); x += RF; }
        int rowsUp = Math.max(0, (abs.size() - 1) / 6);
        int ay = height - RF * 2 - 4 - RF * rowsUp, i = 0;
        ronGridTop = abs.isEmpty() ? height - RF : ay;
        x = 0;
        for (RonBtn b : abs) {
            drawRon(g, b, x, ay, mx, my);
            x += RF;
            if (++i % 6 == 0) { x = 0; ay += RF; }
        }
    }

    /** RoN Button.render: icon frame + background, 14 px icon at +4, selected frame, hotkey letter bottom right, hover light, grey part. */
    private void drawRon(GuiGraphics g, RonBtn b, int x, int y, int mx, int my) {
        boolean hov = mx >= x && mx < x + RF && my >= y && my < y + RF;
        RonHud.iconFrame(g, x, y, RF, b.selected() && b.enabled());
        if (b.building() != null) drawBuildingIcon(g, b.building(), x + 3, y + 3, 16);
        else if (b.tex() != null) g.blit(b.tex(), x + 4, y + 4, 14, 14, 0, 0, b.texSize(), b.texSize(), b.texSize(), b.texSize());
        else if (b.item() != null) g.renderItem(b.item(), x + 3, y + 3);
        else if (b.iconName() != null) IconButton.draw(g, b.iconName(), x + 4, y + 4, 14);
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        if (b.key() > 0) {
            String s = String.valueOf((char) b.key());
            g.drawCenteredString(font, s, x + 14 + 8 - s.length() * 4, y + 14 - 1, 0xFFFFFFFF);
        }
        if (hov && b.enabled()) g.fill(x, y, x + RF, y + RF, 0x32FFFFFF);
        if (!b.enabled()) g.fill(x, y, x + RF, y + RF, 0x99000000);
        else if (b.grey() > 0F) g.fill(x, y + Math.round(b.grey() * RF), x + RF, y + RF, 0x99000000);
        else if (b.poor()) g.fill(x + 1, y + 1, x + RF - 1, y + RF - 1, 0x66400000);
        g.pose().popPose();
        ronRects.add(new Object[]{x, y, b});
        if (hov) hoverTip = new ArrayList<>(b.tip());
    }

    private boolean overRon(double mx, double my) {
        for (Object[] r : ronRects) if (mx >= (int) r[0] && mx < (int) r[0] + RF && my >= (int) r[1] && my < (int) r[1] + RF) return true;
        return false;
    }

    private boolean clickRon(double mx, double my, int button) {
        for (Object[] r : ronRects) {
            int x = (int) r[0], y = (int) r[1];
            if (mx < x || mx >= x + RF || my < y || my >= y + RF) continue;
            RonBtn b = (RonBtn) r[2];
            if (b.enabled() && ((button == 0 && b.left() != null) || (button == 1 && b.right() != null)))
                Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.get(), 1.0F, 0.2F));   // v885 RoN: Button click (volume 0.2)
            if (button == 0 && b.left() != null) b.left().run();
            else if (button == 1 && b.right() != null) b.right().run();
            return true;
        }
        return false;
    }

    /** RoN Keybindings: action / ability letters, J = idle workers, K = all military, D = return resources. */
    private boolean ronHotkey(int key) {
        if (key == GLFW.GLFW_KEY_J) { selectIdle(); return true; }
        if (key == GLFW.GLFW_KEY_K) { selectArmy(); return true; }
        if (SELECTED.isEmpty() || builtForBuilding) return false;
        if (key == GLFW.GLFW_KEY_D && selectedHasVillager()) { send(ModNetwork.GroupOrder.RETURN, BlockPos.ZERO, -1); return true; }
        for (RonBtn b : abilityButtons()) if (b.key() == key && b.left() != null) { b.left().run(); return true; }
        for (RonBtn b : actionButtons()) if (b.key() == key && b.left() != null) { b.left().run(); return true; }
        return false;
    }

    /** RoN armyButton: select every own military unit. */
    private void selectArmy() {
        SELECTED.clear();
        for (Mob u : myUnits()) if (u instanceof AoeUnitEntity) SELECTED.add(u.getId());
        rebuildWidgets();
    }

    /** RoN left-click actions: Attack (enemy, enemy building, or ground = attack-move), Build/Repair (own site / damaged building), Garrison. */
    private void doLeftAction(double mx, double my) {
        Minecraft mc = Minecraft.getInstance();
        String a = leftAction;
        if (!hasShiftDown()) leftAction = null;
        if (a == null || mc.level == null || mc.player == null || SELECTED.isEmpty()) return;
        Vec3 o = CommandView.origin(mx, my);
        Vec3 dir = CommandView.ray(mx, my);
        Vec3 end = o.add(dir.scale(200.0D));
        BlockHitResult hit = clipThroughLeaves(mc, o, end);
        double blockDist = hit.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : hit.getLocation().distanceTo(o);
        long now = System.currentTimeMillis();
        if (a.equals("attack_ground")) {
            if (hit.getType() != HitResult.Type.MISS) {
                BlockPos pos = hit.getBlockPos();
                send(ModNetwork.GroupOrder.ATTACK_GROUND, pos, -1);
                marker = Vec3.atBottomCenterOf(pos.above()); markerAttack = true; markerEntity = -1; markerTime = now;
            }
            return;
        }
        if (a.equals("attack")) {
            LivingEntity target = null;
            double best = Double.MAX_VALUE;
            final boolean seeThrough = true;       // v962: as above (RoN)
            for (LivingEntity e : mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(o, end).inflate(2.0D), x -> x.isAlive() && x != mc.player)) {
                if (mine(e) || SELECTED.contains(e.getId())) continue;
                var c = e.getBoundingBox().inflate(0.35D).clip(o, end);
                if (c.isEmpty() || (c.get().distanceTo(o) >= blockDist + 1.0D && !seeThrough)) continue;
                Vec3 cen = center(e);
                double along = cen.subtract(o).dot(dir);
                double off = cen.subtract(o.add(dir.scale(along))).length();
                if (off < best) { best = off; target = e; }
            }
            if (target != null) {
                send(ModNetwork.GroupOrder.ATTACK, BlockPos.ZERO, target.getId());
                marker = target.position(); markerAttack = true; markerEntity = target.getId(); markerTime = now;
                return;
            }
            com.aoe2mod.network.HitboxSync.Box bx = enemyBuildingAt(o, end, blockDist);
            if (bx != null) {
                send(ModNetwork.GroupOrder.ATTACK_BUILDING, bx.core(), -1);
                marker = bx.box().getCenter(); markerAttack = true; markerEntity = -1; markerTime = now;
                return;
            }
            if (hit.getType() != HitResult.Type.MISS) {                              // RoN: attack-move to the ground point
                BlockPos pos = hit.getBlockPos().above();
                send(ModNetwork.GroupOrder.ATTACK_MOVE, pos, -1);
                marker = Vec3.atBottomCenterOf(pos); markerAttack = true; markerEntity = -1; markerTime = now;
            }
            return;
        }
        if (a.equals("build")) {
            BlockPos core = damagedOwnAt(o, end);
            if (core == null) core = ownSiteAt(o, end, blockDist);
            if (core == null) { mc.player.displayClientMessage(Component.translatable("gui.aoe2.ron.build.none"), true); return; }
            send(ModNetwork.GroupOrder.GATHER, core, -1);
            marker = Vec3.atBottomCenterOf(core); markerAttack = false; markerTime = now;
            return;
        }
        BlockPos core = garrisonCoreAt(o, end);                                       // garrison
        if (core != null) {
            send(ModNetwork.GroupOrder.GARRISON, core, -1);
            marker = Vec3.atBottomCenterOf(core); markerAttack = false; markerTime = now;
            return;
        }
        for (AoeUnitEntity w : mc.level.getEntitiesOfClass(AoeUnitEntity.class, new AABB(o, end).inflate(2.0D),
                x -> x.isAlive() && mine(x) && com.aoe2mod.building.Garrison.ramCapacity(x.getUnit().id) > 0 && !SELECTED.contains(x.getId()))) {
            var wc = w.getBoundingBox().inflate(0.35D).clip(o, end);
            if (wc.isPresent() && wc.get().distanceTo(o) < blockDist + 1.0D) {
                send(ModNetwork.GroupOrder.GARRISON, BlockPos.ZERO, w.getId());
                marker = w.position(); markerAttack = false; markerTime = now;
                return;
            }
        }
        mc.player.displayClientMessage(Component.translatable("gui.aoe2.ron.garrison.none"), true);
    }

    private int[] carryBox;                       // {x, y, w, h} of the chest "return to storage" button (or null)

    /** v859: a unit's 60x60 portrait frame + stat frame (+ villager carried items cell); returns the right edge to place the group frame (RoN: multi-select still shows the first unit's portrait). */
    private int drawUnitPanel(GuiGraphics g, int mx, int my, LivingEntity e, int ix) {
        int top;
        String nm = e.getName().getString();
        boolean vil = e instanceof VillagerUnit;
        int w = Math.min(Math.max(36 + 32 + (vil ? 26 : 0), Math.min(font.width(nm), 130)), Math.max(70, panelRight() - ix - 4));
        top = height - 60;                                                         // v859: RoN: portrait frame at the bottom of the screen (blitY = screenHeight - frameHeight); v738: exact RoN sizes: portrait 60x60, stat 44x60, carried items 44x60 (flush, no gaps)
        int fx = ix, sx = ix + 60 + 6, sr = ix + 60 + 44, fb = top + 60;
        HudSkin.panel(g, fx, top, fx + 60, fb);
        HudSkin.panel(g, ix + 60, top, sr, fb);
        hudTop = top; hudRight = vil ? sr + 44 : sr;
        g.drawString(font, font.plainSubstrByWidth(nm, 130), ix + 2, top - 10, GREEN, true);
        int py = top + 7;
        String iid = UnitStats.infoId(e);
        g.fill(fx + 2, top + 2, fx + 58, fb - 2, RonHud.ICON_BG);                          // v842: RoN icon background
        if (!UnitPortrait.draw(g, e, fx + 9, top + 3, 42) && UnitStats.hasIcon(iid)) UnitStats.drawIcon(g, iid, fx + 9, top + 3, 42);   // v536: portrait built with the renderer, otherwise the old icon
        float f = Math.max(0F, Math.min(1F, e.getHealth() / Math.max(1F, e.getMaxHealth())));
        int by = top + 47;                                                           // health bar INSIDE the portrait cell (RoN: width frame-9)
        g.fill(fx + 5, by, fx + 56, by + 10, 0xFF000000);
        g.fill(fx + 6, by + 1, fx + 6 + (int) (49 * f), by + 9, f > 0.5F ? 0xFF2E9E2E : f > 0.25F ? 0xFFB89A20 : 0xFFB02828);
        drawFit(g, Math.round(e.getHealth()) + "/" + Math.round(e.getMaxHealth()), fx + 30, by + 1, 49);      // health number right on the bar
        if (mx >= fx && mx <= fx + 60 && my >= top && my <= fb) hoverTip = UnitStats.tooltip(e, true);     // portrait: full description like AoE2
        int ry = py;
        statRow(g, "attack", UnitStats.fmt(UnitStats.attack(e)), "gui.aoe2.stat.attack", sx, ry, mx, my); ry += 10;
        if (UnitStats.range(e) > 0) { statRow(g, "range", UnitStats.fmt(UnitStats.range(e)), "gui.aoe2.stat.range", sx, ry, mx, my); ry += 10; }
        statRow(g, "armor_melee", UnitStats.fmt(UnitStats.armorValue(e)), "gui.aoe2.stat.melee_armor", sx, ry, mx, my); ry += 10;
        statRow(g, "armor_pierce", UnitStats.fmt(UnitStats.pierceValue(e)), "gui.aoe2.stat.pierce_armor", sx, ry, mx, my); ry += 10;
        statRow(g, "speed", UnitStats.fmt(UnitStats.speedBps(e)), "gui.aoe2.stat.speed", sx, ry, mx, my);
        if (e instanceof VillagerUnit v) {                                  // carried cell: resource + amount, chest = return to storage (Ctrl+D)
            HudSkin.panel(g, sr, top, sr + 44, fb);                                     // separate 44x60 carried cell (like RoN renderResourcesHeld)
            int cx = sr + 6;
            var ct = v.shownCarriedType();
            if (ct != null) {
                ResourceHud.draw(g, ct.ordinal(), cx, py, 10);
                g.drawString(font, Integer.toString(v.shownCarried()), cx + 13, py + 1, 0xFFFFFFFF, true);
            }
            boolean hov = mx >= cx + 10 && mx < cx + 28 && my >= top + 38 && my < top + 56;
            HudSkin.slot(g, cx + 10, top + 38, 18, hov);
            g.pose().pushPose();                                                          // v708: draw the game's chest block instead of a flat icon
            g.pose().translate(cx + 12, top + 40, 0);
            g.pose().scale(14 / 16.0F, 14 / 16.0F, 1.0F);
            g.renderItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CHEST), 0, 0);
            g.pose().popPose();
            carryBox = new int[]{cx + 10, top + 38, 18, 18};
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.drawCenteredString(font, "D", cx + 10 + 14, top + 38 + 10, 0xFFFFFFFF);          // v863: RoN hotkey5 = D
            g.pose().popPose();
            if (hov) hoverTip = List.of(Component.translatable("gui.aoe2.panel.return").withStyle(net.minecraft.ChatFormatting.GOLD),
                    Component.translatable("gui.aoe2.panel.return.tip").withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        return hudRight;
    }

    private void drawPanel(GuiGraphics g, int mx, int my) {
        carryBox = null;
        hudTop = Integer.MAX_VALUE;
        selCells.clear();
        if (!panelShown()) return;                                           // nothing selected: clean screen, only the right button column
        Minecraft mc = Minecraft.getInstance();
        if (builtForBuilding && ClientBuilding.active()) {
            int bx = infoX(), bt = bTop();
            HudSkin.panel(g, bx, bt, bx + 60, bt + 60);                                    // v858 (RoN): frame 1 = portrait, frame 2 = queue
            HudSkin.panel(g, bx + 60, bt, Math.min(panelRight(), bx + 60 + queueFrameW()), bt + 60);
            hudTop = bt; hudRight = Math.min(panelRight(), bx + 60 + queueFrameW());
            drawBuildingPortrait(g, mx, my, bx, bt, buildingOfKind(ClientBuilding.kind), BuildingBars.selected != null ? BuildingBars.selected : ClientBuilding.pos);
            drawBuildingPanel(g, mx, my);
            return;
        }
        int ix = infoX(), top = cardY();
        if (SELECTED.isEmpty() && rts() && BuildingBars.selected != null) { drawBuildingOnlyPanel(g, BuildingBars.selected); return; }
        if (SELECTED.isEmpty()) {
            if (!rts()) g.drawWordWrap(font, Component.translatable("gui.aoe2.panel.none"), ix, top + 4, 160, 0xFF9C8C70);
            return;
        }
        List<LivingEntity> sel = new ArrayList<>();
        Map<EntityType<?>, LivingEntity> sample = new LinkedHashMap<>();
        Map<EntityType<?>, Integer> counts = new LinkedHashMap<>();
        for (int id : SELECTED) {
            if (mc.level != null && mc.level.getEntity(id) instanceof LivingEntity e) {
                sel.add(e);
                counts.merge(e.getType(), 1, Integer::sum);
                sample.putIfAbsent(e.getType(), e);
            }
        }
        sel.sort(java.util.Comparator.comparing((LivingEntity e) -> e.getType().toString()).thenComparingInt(LivingEntity::getId));
        if (sel.isEmpty()) return;
        LivingEntity primary = sel.get(0);
        for (LivingEntity e : sel) if (e.getId() == primaryId) { primary = e; break; }          // RoN hudSelectedEntity: unit type whose portrait shows (click another type's icon to switch)
        primaryType = primary.getType();
        int gx = drawUnitPanel(g, mx, my, primary, ix);
        gx = primary instanceof VillagerUnit ? gx - 1 : gx + 9;                             // RoN: icons start after the stat frame +14 (group frame indented 5), after the carried frame +4          // v859 (RoN): multi-select still shows the first unit's portrait + stats
        if (sel.size() == 1) return;
        // v454: many units: one inventory-sized cell (18px) each, translucent black background, 2px health bar at the bottom; click = select alone, Shift+click = remove from group
        float hp = 0, max = 0;
        for (LivingEntity e : sel) { hp += e.getHealth(); max += e.getMaxHealth(); }
        // v859 (RoN HudClientEvents): background frame + 2 rows of 22px icon cells, rows 28px apart, small health bar above the icon, last cell becomes "+N"; no "Selected" text
        final int F = 22;
        int n = sel.size();
        int bpr = Math.max(4, Math.min(8, (int) Math.ceil((width - 340) / (float) F)));
        int cap = bpr * 2;
        int fx0 = gx, fy0 = height - 64, fw = F * bpr + 10;
        HudSkin.panel(g, fx0, fy0, Math.min(panelRight(), fx0 + fw), height);
        hudTop = fy0; hudRight = Math.min(panelRight(), fx0 + fw);
        selCells.clear();
        boolean over = n > cap;
        int shownCells = over ? cap - 1 : n;
        int baseY = height - 54;
        for (int k = 0; k < shownCells; k++) {
            LivingEntity e = sel.get(k);
            int cx = gx + 5 + (k % bpr) * F, cy = baseY + (k / bpr) * (F + 6);
            boolean hov = mx >= cx && mx < cx + F && my >= cy && my < cy + F;
            RonHud.iconFrame(g, cx, cy, F, hov || e.getType() == primaryType);       // RoN isSelected: every unit of the portrait's type gets a selection box
            String iid = UnitStats.infoId(e);
            if (UnitStats.hasIcon(iid)) UnitStats.drawIcon(g, iid, cx + 3, cy + 3, 16);
            float f = Math.max(0F, Math.min(1F, e.getHealth() / Math.max(1F, e.getMaxHealth())));
            g.fill(cx, cy - 5, cx + F, cy - 1, 0xFF000000);                                  // health bar above the cell
            g.fill(cx + 1, cy - 4, cx + 1 + Math.round((F - 2) * f), cy - 2, f > 0.5F ? 0xFF3CCB3C : f > 0.25F ? 0xFFE0C030 : 0xFFD83030);
            selCells.add(new int[]{cx, cy, F, F, e.getId()});
            if (hov) hoverTip = List.of(e.getName().copy().withStyle(net.minecraft.ChatFormatting.GOLD),
                    Component.literal(Math.round(e.getHealth()) + "/" + Math.round(e.getMaxHealth())).withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        if (over) {
            int cx = gx + 5 + (shownCells % bpr) * F, cy = baseY + (shownCells / bpr) * (F + 6);
            RonHud.iconFrame(g, cx, cy, F, false);
            g.drawCenteredString(font, "+" + (n - shownCells), cx + F / 2, cy + 8, 0xFFFFFFFF);
            if (mx >= cx && mx < cx + F && my >= cy && my < cy + F) {                                  // tooltip: hidden types, "xN name" like RoN
                Map<String, Integer> extra = new LinkedHashMap<>();
                for (int k = shownCells; k < n; k++) extra.merge(sel.get(k).getName().getString(), 1, Integer::sum);
                hoverTip = new ArrayList<>();
                extra.forEach((nm2, c2) -> hoverTip.add(Component.literal("x" + c2 + " " + nm2).withStyle(net.minecraft.ChatFormatting.GRAY)));
            }
        }
    }

    /** A narrow stat row: 8px icon + number; hover shows the stat name. */
    private static net.minecraft.world.item.Item statItem(String icon) {
        return switch (icon) {
            case "attack" -> net.minecraft.world.item.Items.IRON_SWORD;
            case "range" -> net.minecraft.world.item.Items.BOW;
            case "armor_melee" -> net.minecraft.world.item.Items.IRON_CHESTPLATE;
            case "armor_pierce" -> net.minecraft.world.item.Items.SHIELD;
            case "speed" -> net.minecraft.world.item.Items.LEATHER_BOOTS;
            default -> null;
        };
    }

    private void drawStatItem(GuiGraphics g, String icon, int x, int y, int size) {
        var it = statItem(icon);
        if (it == null) { IconButton.draw(g, icon, x, y, 8); return; }
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size / 16.0F, size / 16.0F, 1.0F);
        g.renderItem(new net.minecraft.world.item.ItemStack(it), 0, 0);
        g.pose().popPose();
    }

    private void statRow(GuiGraphics g, String icon, String value, String labelKey, int x, int y, int mx, int my) {
        drawStatItem(g, icon, x, y, 9);                                                    // v699: stat icons are game items (like RoN), no more own images
        g.drawString(font, value, x + 11, y, 0xFFFFFFFF, true);
        if (mx >= x && mx < x + 32 && my >= y && my < y + 9) {
            hoverTip = List.of(Component.translatable(labelKey).withStyle(net.minecraft.ChatFormatting.GOLD), Component.literal(value).withStyle(net.minecraft.ChatFormatting.WHITE));
        }
    }

    /** Text centred at cx, shrinks itself if wider than maxW. */
    private void drawFit(GuiGraphics g, String str, int cx, int y, int maxW) {
        int w = font.width(str);
        if (w <= maxW) { g.drawString(font, str, cx - w / 2, y, 0xFFFFFFFF, true); return; }
        float k = maxW / (float) w;
        g.pose().pushPose();
        g.pose().translate(cx, y + 4, 0);
        g.pose().scale(k, k, 1.0F);
        g.drawString(font, str, -w / 2, -4, 0xFFFFFFFF, true);
        g.pose().popPose();
    }

    // ------------------------------------------------------------------ health bars and labels above units
    private static boolean tracked(LivingEntity e) {
        return e.isAlive() && (e instanceof AoeUnitEntity || e instanceof VillagerUnit || e instanceof com.aoe2mod.entity.TradeCartEntity || e instanceof WildGameEntity || e instanceof Enemy);
    }

    /** Large health bar: black border, dark red background, a tick every 25%, easier to see than the 2px bar of resources / progress. */
    private static void hpBar(GuiGraphics g, int x, int y, int w, float frac, int color) {
        frac = Math.max(0F, Math.min(1F, frac));
        g.fill(x - 1, y - 1, x + w + 1, y + 4, 0xFF000000);            // small 3px bar, no number, no ticks
        g.fill(x, y, x + w, y + 3, 0xFF4A1414);
        int fw = frac <= 0F ? 0 : Math.max(1, (int) (w * frac));
        g.fill(x, y, x + fw, y + 3, color);
    }

    private static void bar(GuiGraphics g, int x, int y, int w, float frac, int color) {
        g.fill(x - 1, y - 1, x + w + 1, y + 2, 0xCC000000);
        g.fill(x, y, x + Math.max(1, (int) (w * Math.max(0F, Math.min(1F, frac)))), y + 1, color);
    }

    /** One compact row: 8x8 icon + 1px bar (instead of a long bar + text). */
    private static void iconBar(GuiGraphics g, net.minecraft.resources.ResourceLocation icon, int x, int y, int w, float frac, int color) {
        if (icon != null) g.blit(icon, x - 1, y - 4, 0, 0, 8, 8, 8, 8);
        bar(g, x + 8, y, Math.max(6, w - 8), frac, color);
    }

    private static int resourceColor(com.aoe2mod.economy.ResourceType t) {
        return switch (t) {
            case FOOD -> 0xFFE06060;
            case WOOD -> 0xFFA9743C;
            case GOLD -> 0xFFE8C030;
            case STONE -> 0xFFB0B0B0;
        };
    }

    /** Selection boxes, health bars (selected / hovered / hurt), villagers' carry and work progress bars, stat labels. */
    private void drawUnitBars(GuiGraphics g, int mx, int my) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        boolean canHover = !dragging && camDrag == 0 && !RtsPlacement.active() && !overUi(mx, my);
        double acx = RtsCamera.active ? RtsCamera.focusX() : mc.player.getX(), acz = RtsCamera.active ? RtsCamera.focusZ() : mc.player.getZ();     // v357: around the camera LOOK point (not the player's body, which may be far)
        AABB area = new AABB(acx - 90.0D, mc.level.getMinBuildHeight(), acz - 90.0D, acx + 90.0D, mc.level.getMaxBuildHeight(), acz + 90.0D);
        List<LivingEntity> list = new ArrayList<>(mc.level.getEntitiesOfClass(LivingEntity.class, area, CommandScreen::tracked));
        for (int sid : SELECTED) if (mc.level.getEntity(sid) instanceof LivingEntity sle && tracked(sle) && !list.contains(sle)) list.add(sle);     // selected units always have a green box, even far away
        List<int[]> boxes = new ArrayList<>();                                // {cx, top, bottom, halfWidth} in GUI coordinates
        LivingEntity hover = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity u : list) {
            double[] feet = CommandView.project(u.position());
            double[] head = CommandView.project(u.position().add(0.0D, u.getBbHeight() + 0.1D, 0.0D));
            if (feet == null || head == null || feet[0] < -30 || feet[0] > width + 30 || feet[1] < -10 || head[1] > height + 10) { boxes.add(null); continue; }
            int h = (int) Math.max(8, feet[1] - head[1]);
            int[] b = {(int) feet[0], (int) head[1], (int) feet[1], Math.max(4, h / 4)};
            boxes.add(b);
            if (canHover && mx >= b[0] - b[3] - 3 && mx <= b[0] + b[3] + 3 && my >= b[1] - 4 && my <= b[2] + 2) {
                double d = Math.abs(mx - b[0]) + Math.abs(my - (b[1] + b[2]) / 2.0D);
                if (d < best) { best = d; hover = u; }
            }
        }
        for (int i = 0; i < list.size(); i++) {
            int[] b = boxes.get(i);
            if (b == null) continue;
            LivingEntity u = list.get(i);
            boolean mineU = mine(u), sel = SELECTED.contains(u.getId()), hov = u == hover;
            boolean hostile = !mineU && (u instanceof Enemy || u instanceof AoeUnitEntity);
            boolean damaged = u.getHealth() < u.getMaxHealth() - 0.01F;
            VillagerUnit vil = mineU && u instanceof VillagerUnit v ? v : null;
            boolean busy = vil != null && (vil.getActivity() == VillagerUnit.ACT_WORKING || vil.getActivity() == VillagerUnit.ACT_BUILDING);
            int cx = b[0], top = b[1], bot = b[2], hw = b[3];
            boolean crowd = SELECTED.size() > 12;                                   // v859: crowds: no box + health bar per unit (RoN only draws foot circles)
            if (sel && !crowd) outline(g, cx - hw, top, cx + hw, bot, GREEN);
            else if (hov) outline(g, cx - hw, top, cx + hw, bot, mineU ? 0xFF9AE59A : hostile ? 0xFFFF6A6A : 0xFFFFE070);
            int bw = Math.max(16, Math.min(26, hw * 2 + 6)), bx = cx - bw / 2, by = top - 6;
            if ((sel && !crowd) || hov || damaged) {
                float hp = u.getHealth() / Math.max(1.0F, u.getMaxHealth());
                int col = mineU ? (hp > 0.5F ? 0xFF3CCB3C : hp > 0.25F ? 0xFFE0C030 : 0xFFD83030) : hostile ? 0xFFD83030 : 0xFFE0A030;
                hpBar(g, bx, by, bw, hp, col);                                      // health numbers only in the info panel / hover tooltip
                by -= 6;
            }
            // v125: removed resource / progress bars over villagers' heads (carried amount still in the info panel)
        }
        hoverEntity = hover;
        if (hover != null) hoverTip = UnitStats.tooltip(hover, mine(hover));
    }

    /** Small icon beside the cursor showing what right click will do (RoN: sword = attack, shovel = build, tool = gather). */
    private void drawContextCursor(GuiGraphics g, int mx, int my) {
        Minecraft mc = Minecraft.getInstance();
        if (!rts() || !RtsCamera.active || SELECTED.isEmpty() || mc.level == null || mc.player == null || overUi(mx, my)
                || RtsPlacement.active() || dragging || camDrag != 0) return;
        if (leftAction != null) {                                                    // v863: RoN cursor for the armed action
            boolean lad = "garrison".equals(leftAction);
            int ts = lad ? 16 : 32;
            g.pose().pushPose();
            g.pose().translate(0, 0, 400);
            g.blit(lad ? LADDER : ronIcon("attack".equals(leftAction) || "attack_ground".equals(leftAction) ? "sword" : "shovel"), mx + 8, my + 8, 12, 12, 0, 0, ts, ts, ts, ts);
            g.pose().popPose();
            return;
        }
        boolean villagers = selectedHasVillager();
        Vec3 o = CommandView.origin(mx, my);
        Vec3 dir = CommandView.ray(mx, my);
        Vec3 end = o.add(dir.scale(200.0D));
        String icon = null;
        ItemStack item = ItemStack.EMPTY;
        LivingEntity e = hoverEntity;
        BlockHitResult hit = clipThroughLeaves(mc, o, end);
        double blockDist = hit.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : hit.getLocation().distanceTo(o);
        if (e != null && !mine(e) && !SELECTED.contains(e.getId())) {
            boolean game = e instanceof Animal || e instanceof WildGameEntity;
            if (game) { if (villagers) item = new ItemStack(Items.BOW); }
            else icon = "attack";
        } else if (villagers && ownSiteAt(o, end, blockDist) != null) {
            icon = "build";
        } else if (villagers && hit.getType() != HitResult.Type.MISS) {
            var st = mc.level.getBlockState(hit.getBlockPos());
            var gain = com.aoe2mod.economy.GatherRates.forBlock(st);
            if (gain != null && !(gain.type() == com.aoe2mod.economy.ResourceType.STONE && st.is(net.minecraft.tags.BlockTags.DIRT))) {
                boolean fish = st.getBlock() instanceof com.aoe2mod.block.DepositBlock d && d.kind == com.aoe2mod.economy.DepositKind.FISH;
                item = new ItemStack(switch (gain.type()) {
                    case WOOD -> Items.IRON_AXE;
                    case GOLD, STONE -> Items.IRON_PICKAXE;
                    default -> fish ? Items.FISHING_ROD : Items.IRON_HOE;
                });
            }
        }
        if (icon != null) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 400);
            IconButton.draw(g, icon, mx + 8, my + 8, 14);
            g.pose().popPose();
        } else if (!item.isEmpty()) {
            g.pose().pushPose();
            g.pose().translate(mx + 8, my + 8, 400);
            g.pose().scale(0.8F, 0.8F, 1.0F);
            g.renderItem(item, 0, 0);
            g.pose().popPose();
        }
    }

    /** v694: building health bar in the HUD frame, right under the icon cell (like the bar under a unit portrait). */
    private void drawBuildingHp(GuiGraphics g, net.minecraft.core.BlockPos sel, int x, int y, int w) {
        if (sel == null) return;
        for (com.aoe2mod.network.HitboxSync.Box b : com.aoe2mod.client.ClientHitboxes.all()) {
            if (b.site() || !b.core().equals(sel)) continue;
            float f = Math.max(0F, Math.min(1F, b.frac()));
            g.fill(x, y, x + w, y + 10, 0xFF000000);
            g.fill(x + 1, y + 1, x + 1 + (int) ((w - 2) * f), y + 9, 0xFF000000 | BuildingBars.gradient(f));
            String t = Math.round(b.hp()) + "/" + Math.round(b.max());
            float sc = Math.min(1F, (w - 2) / (float) Math.max(1, font.width(t)));
            g.pose().pushPose();
            g.pose().translate(x + w / 2F, y + 5.5F - 4F * sc, 0);
            g.pose().scale(sc, sc, 1F);
            g.drawString(font, t, -font.width(t) / 2, 0, 0xFFFFFFFF, true);
            g.pose().popPose();
            return;
        }
    }

    /** v694: selectable buildings without a menu (enemy houses, walls...): HUD frame with name, icon and health bar. */
    private void drawBuildingOnlyPanel(GuiGraphics g, net.minecraft.core.BlockPos sel) {
        for (com.aoe2mod.network.HitboxSync.Box b : com.aoe2mod.client.ClientHitboxes.all()) {
            if (!b.core().equals(sel)) continue;
            int ix = infoX(), bt = bTop();
            Building bd = Building.byId(b.id());
            HudSkin.panel(g, ix, bt, ix + 60, bt + 60);                                    // v858 (RoN): 60x60 portrait frame like units
            hudTop = bt; hudRight = ix + 60;
            g.drawString(font, font.plainSubstrByWidth(com.aoe2mod.building.BuildingNames.of(b.id(), ClientTech.civ).getString(), 170), ix + 2, bt - 10, 0xFFE9C46A, true);
            g.fill(ix + 2, bt + 2, ix + 58, bt + 58, RonHud.ICON_BG);
            drawBuildingPortraitBlock(g, bd, ix, bt);
            if (b.site()) {                                                               // v840 (RoN): foundation under construction: progress bar in the portrait frame
                float f = Math.max(0F, Math.min(1F, b.frac()));
                g.fill(ix + 5, bt + 47, ix + 56, bt + 57, 0xFF000000);
                g.fill(ix + 6, bt + 48, ix + 6 + (int) (49 * f), bt + 56, 0xFF3FA9F5);
                drawFit(g, Math.round(f * 100F) + "%", ix + 30, bt + 48, 49);
            } else {
                drawBuildingHp(g, sel, ix + 5, bt + 47, 51);
            }
            return;
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        mouseX = mx; mouseY = my;
        Minecraft mc = Minecraft.getInstance();
        if (RtsPlacement.active()) updatePlacement(mx, my);
        HitboxRenderer.hover = null;
        BuildingBars.hovered = null;
        if (rts() && RtsCamera.active && !dragging && camDrag == 0 && !RtsPlacement.active() && !overUi(mx, my) && mc.level != null && mc.player != null) {
            Vec3 ho2 = CommandView.origin(mx, my);
            BuildingBars.hovered = anyBuildingAt(ho2, ho2.add(CommandView.ray(mx, my).scale(200.0D)));      // v681: enemy buildings too
        }
        if (rts() && RtsCamera.active && !dragging && camDrag == 0 && !RtsPlacement.active() && !overUi(mx, my) && mc.level != null && mc.player != null) {
            Vec3 ho = CommandView.origin(mx, my);
            HitboxRenderer.hover = ownBuildingAt(ho, ho.add(CommandView.ray(mx, my).scale(200.0D)));      // building under the cursor gets an outline
        }
        hoverTip = null;
        boolean shown = panelShown(), vm = shown && villagerMode();
        chatLift = rts() ? (buildOpen ? height - popY() + 6 : shown ? CARD_H + 8 : BTN + 10) : 0;                   // v443: chat box raised above the bottom-left HUD, no overlapped text
        boolean bbShow = rts() && !builtForBuilding && selectedHasVillager();                  // v452: the two build buttons show only when villagers are selected
        if (!bbShow && buildOpen) buildOpen = false;
        if (buildButton != null) { buildButton.setY(bbY()); buildButton.visible = bbShow; }
        if (milButton != null) { milButton.setY(milY()); milButton.visible = bbShow; }
        for (net.minecraft.client.gui.components.AbstractWidget w : panelWidgets) {
            w.visible = shown && !vm;                                                          // v755: build menu above the command grid, commands still show (like RoN)
            Integer row = cmdRow.get(w);
            if (row != null) w.setY(cmdY() + row * GC);
        }
        for (net.minecraft.client.gui.components.AbstractWidget w : villagerWidgets) w.visible = vm;
        if (ejectButton != null) {                                          // v732: only shows when a mounted beast (or a rider) is selected
            ejectButton.visible = rts() && !builtForBuilding && !vm && selectedHasMounted();
            ejectButton.setY(milY());
        }
        if (detonateButton != null) {                                       // v657: Detonate button only when an unprimed Creeper is selected
            detonateButton.visible = rts() && !builtForBuilding && !vm && selectedHasCreeper();
            detonateButton.setY(milY());
        }
        if (plantButton != null) {                                          // v456: Plant (unplanted Wagon Laager) or Farm (with villagers) on the bottom button row
            boolean pl = rts() && !builtForBuilding && !vm && selectedHasPlantableWagon();
            plantButton.visible = pl;
            plantButton.setY(milY());
            if (farmButton != null) {
                farmButton.visible = rts() ? bbShow : shown && !vm && !pl && !buildOpen;
                if (rts()) farmButton.setY(milY());
            }
     }
        drawUnitBars(g, mx, my);
        if (rts() && RtsCamera.active && RtsCamera.terrainLoading) {                 // v352: small label in the left corner, not blocking the screen middle
            Component lt = Component.translatable("gui.aoe2.terrain.loading");
            int lw = font.width(lt);
            g.fill(4, 30, 4 + lw + 6, 30 + 12, 0xA0000000);
            g.drawString(font, lt, 7, 32, 0xFFCCCCCC, false);
        }
        ResourceInfo.draw(g, font, width);                         // info on the resource just clicked (tree, deposit, berry bush, game)
        // destination / target just ordered (simple like RoN): solid green square on the ground + thin green lines from soldiers; off on arrival
        if (marker != null) {
            long age = System.currentTimeMillis() - markerTime;
            boolean arrived = !markerAttack && mc.level != null && arrivedAtMarker(mc);
            if (age > (markerAttack ? 2200L : 9000L) || (arrived && age > 600L)) marker = null;
        }
        if (marker != null && markerAttack && markerEntity >= 0 && mc.level != null && mc.level.getEntity(markerEntity) instanceof LivingEntity te && te.isAlive()) {
            marker = te.position();                                          // v287: red arrow follows the moving target
        }
        if (marker != null && markerAttack && mc.level != null) {            // v287: attack orders = red lines from each soldier to the target + pulsing red ring
            long age = System.currentTimeMillis() - markerTime;
            int a = (int) (0xDD * Math.max(0.0D, Math.min(1.0D, (2200.0D - age) / 700.0D)));      // fade out in the last 0.7 s
            int red = (a << 24) | 0xE02020;
            double[] to = CommandView.project(marker.add(0.0D, 0.9D, 0.0D));
            if (to != null) {
                for (int id : SELECTED) {
                    if (!(mc.level.getEntity(id) instanceof LivingEntity u)) continue;
                    double[] from = CommandView.project(u.position().add(0.0D, 0.9D, 0.0D));
                    if (from != null) {
                        solidLine(g, from[0], from[1], to[0], to[1], red);
                        solidLine(g, from[0] + 1, from[1], to[0] + 1, to[1], red);          // 2 px thick
                    }
                }                if (SELECTED.isEmpty() && RtsRally.selected != null) {                              // v291: selected tower / Castle: red line from the top of the building
                    double[] from = CommandView.project(Vec3.atCenterOf(RtsRally.selected).add(0.0D, 6.0D, 0.0D));
                    if (from != null) {
                        solidLine(g, from[0], from[1], to[0], to[1], red);
                        solidLine(g, from[0] + 1, from[1], to[0] + 1, to[1], red);
                    }
                }
            }
            double pulse = 0.55D + 0.35D * Math.abs(Math.sin(age / 130.0D));
            double[][] ring = new double[4][];
            double[][] rc = {{-pulse, -pulse}, {pulse, -pulse}, {pulse, pulse}, {-pulse, pulse}};
            boolean okr = true;
            for (int i = 0; i < 4 && okr; i++) { ring[i] = CommandView.project(marker.add(rc[i][0], 0.03D, rc[i][1])); okr = ring[i] != null; }
            if (okr) for (int i = 0; i < 4; i++) {
                double[] r0 = ring[i], r1 = ring[(i + 1) % 4];
                solidLine(g, r0[0], r0[1], r1[0], r1[1], red);
                solidLine(g, r0[0], r0[1] + 1, r1[0], r1[1] + 1, red);
            }
        }
        if (marker != null) {
            int fill = markerAttack ? 0xFFE04040 : 0xFF3CD040;
            double[][] q = new double[4][];
            double[][] corner = {{-0.28, -0.28}, {0.28, -0.28}, {0.28, 0.28}, {-0.28, 0.28}};
            boolean okq = true;
            for (int i = 0; i < 4 && okq; i++) {
                q[i] = CommandView.project(marker.add(corner[i][0], 0.02D, corner[i][1]));
                okq = q[i] != null;
            }
            if (okq) fillQuad(g, q, fill);
            if (!markerAttack && mc.level != null) {
                double[] to = CommandView.project(marker);
                if (to != null) {
                    for (int id : SELECTED) {
                        if (!(mc.level.getEntity(id) instanceof LivingEntity u)) continue;
                        double[] from = CommandView.project(u.position());
                        if (from != null) solidLine(g, from[0], from[1], to[0], to[1], 0xCC3CD040);
                    }
                }
            }
        }
        // selected building: green ring, rally point (flag) and connecting line
        if (rts() && RtsRally.selected != null && mc.level != null) {
            double[] b = CommandView.project(Vec3.atCenterOf(RtsRally.selected).add(0.0D, 2.0D, 0.0D));
            if (b != null) {
                g.drawCenteredString(font, "v", (int) b[0], (int) b[1] - 10, GREEN);
                if (RtsRally.rally != null) {
                    double[] r = CommandView.project(Vec3.atBottomCenterOf(RtsRally.rally.above()));
                    if (r != null) {
                        dotLine(g, b[0], b[1], r[0], r[1], 0xCCFFE070);
                        g.fill((int) r[0], (int) r[1] - 14, (int) r[0] + 2, (int) r[1], 0xFFE8E8E8);
                        g.fill((int) r[0] + 2, (int) r[1] - 14, (int) r[0] + 10, (int) r[1] - 8, 0xFFE03030);
                    }
                }
            }
        }
        // drag selection box
        if (dragging && (Math.abs(mx - dragX0) >= 4 || Math.abs(my - dragY0) >= 4)) {
            int x1 = (int) Math.min(dragX0, mx), x2 = (int) Math.max(dragX0, mx), y1 = (int) Math.min(dragY0, my), y2 = (int) Math.max(dragY0, my);
            g.fill(x1, y1, x2, y2, 0x2255FF55);
            outline(g, x1, y1, x2, y2, GREEN);
        }
        if (rts()) drawPanel(g, mx, my);
        if (rts() && HudNotice.text != null) {                                 // v454: one message line (research done / age up) between the info frame and minimap
            long left = HudNotice.until - System.currentTimeMillis();
            if (left <= 0) HudNotice.text = null;
            else {
                int l = hudTop != Integer.MAX_VALUE ? hudRight + 6 : 4 + BW + 6, r = panelRight() - 6, w = font.width(HudNotice.text);
                int ny = height - 16, nx = (l + r - w) / 2;
                if (w > r - l) { nx = Math.max(4, Math.min((width - w) / 2, r - w)); ny = Math.min(hudTop, height - 4 - CARD_H) - 28; }   // v883: -28 leaves the unit name line (top-10) uncovered
                int a = (int) (255 * Math.min(1.0D, left / 800.0D));
                if (a > 8) {
                    g.fill(nx - 4, ny - 3, nx + w + 4, ny + 11, ((a * 0x90 / 255) << 24));
                    g.drawString(font, HudNotice.text, nx, ny, (a << 24) | 0xFFE070, true);
                }
            }
        }
        if (vm) drawBuildGrid(g, mx, my);
        String hint = RtsPlacement.active() ? "gui.aoe2.command.place" : RtsCamera.active ? "gui.aoe2.command.hint_rts" : "gui.aoe2.command.hint";
        if (rts()) {
            // hint right of the resource bar, wraps by screen width
            if (RtsPlacement.active()) {
                Component line = RtsPlacement.farm ? Component.translatable("gui.aoe2.command.place_farm")
                        : RtsPlacement.building != null && RtsPlacement.building.isWall()
                        ? (RtsPlacement.wallStart == null ? Component.translatable("gui.aoe2.command.place_wall")
                           : Component.translatable("gui.aoe2.command.wall_end", RtsPlacement.wallOkCount()))
                        : Component.translatable("gui.aoe2.command.place_short");
                g.drawCenteredString(font, line, width / 2, 4, 0xFFE8E8E8);    // one short line instead of the long help line
            }
        } else {
            g.drawCenteredString(font, Component.translatable(hint), width / 2, 6, 0xFFE8E8E8);
            g.drawCenteredString(font, Component.translatable("gui.aoe2.command.selected", SELECTED.size()), width / 2, 18, GREEN);
        }
        if (DummyCarryClient.active && !overUi(mx, my)) {            // v449: send the ground position under the cursor for the practice dummy
            Minecraft mcd = Minecraft.getInstance();
            if (mcd.level != null) {
                Vec3 od = CommandView.origin(mx, my);
                BlockHitResult hd = clipThroughLeaves(mcd, od, od.add(CommandView.ray(mx, my).scale(200.0D)));
                if (hd.getType() != HitResult.Type.MISS) DummyCarryClient.follow(hd.getLocation());
            }
        }
        if (DummyCarryClient.active) g.drawCenteredString(font, Component.translatable("gui.aoe2.dummy.hint"), width / 2, 4, 0xFFFFE070);
        super.render(g, mx, my, partial);
        drawContextCursor(g, mx, my);
        if (rts() && RtsPlacement.active() && !overUi(mx, my)) drawPlacementChip(g, mx, my);
        if (idleButton != null && idleButton.visible && idleCount > 0) {                  // idle villager count: badge on the Idle button corner
            String n = Integer.toString(idleCount);
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.drawString(font, n, idleButton.getX() + 2, idleButton.getY() + 13, 0xFFFFFFFF, true);     // v841: RoN draws the idle count at (x + 2, y + iconSize - 1)
            g.pose().popPose();
        }
        if (rts() && RtsCamera.active) {                                             // v863: RoN action row + ability rows (HudClientEvents)
            if (abSlots().isEmpty()) AbilityBar.armed = null;
            drawRonButtons(g, mx, my);
        }
        if (rts() && RtsCamera.active && Minimap.shown() && LocalNight.realTime() >= 0) {           // v815: RoN clock above the minimap
            int cx = Minimap.clockX(width, height), cy = Minimap.clockY(height);
            g.renderItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CLOCK), cx, cy);
            if (mx > cx && mx <= cx + 16 && my > cy && my <= cy + 16) {
                long real = LocalNight.realTime();
                String t = com.aoe2mod.game.LocalNightRules.clock(real);
                java.util.List<Component> tip = new ArrayList<>();
                if (LocalNight.distorted) { tip.add(Component.translatable("gui.aoe2.clock.distorted")); tip.add(Component.translatable("gui.aoe2.clock.real", t)); }
                else tip.add(Component.translatable("gui.aoe2.clock.time", t));
                boolean day = com.aoe2mod.game.LocalNightRules.isDay(real);
                tip.add(Component.translatable(day ? "gui.aoe2.clock.until_night" : "gui.aoe2.clock.until_day",
                        com.aoe2mod.game.LocalNightRules.mmss(com.aoe2mod.game.LocalNightRules.until(real, day ? com.aoe2mod.game.LocalNightRules.DUSK : com.aoe2mod.game.LocalNightRules.DAWN))));
                hoverTip = new ArrayList<>(tip);
            }
        }
        if (rts() && RtsCamera.active && idleButton != null && AlertClient.buttonShown()) {      // v815: RoN attack warning button
            int ax = alertX(), ay = alertY();
            g.fill(ax, ay, ax + 20, ay + 20, AlertClient.buttonLit() ? 0xFFC01818 : 0xFF501010);
            g.renderOutline(ax, ay, 20, 20, 0xFF000000);
            g.drawCenteredString(font, "!", ax + 10, ay + 6, 0xFFFFFFFF);
            if (overAlert(mx, my)) hoverTip = new ArrayList<>(java.util.List.of(Component.translatable("gui.aoe2.alert.go"), Component.translatable("gui.aoe2.alert.ignore")));
        }
        if (rts() && RtsCamera.active) {                                              // v805: shared queue panel (RoN)
            java.util.List<Component> gt = GlobalQueue.draw(g, font, GQ_X, gqY(), mx, my);
            if (gt != null) hoverTip = new ArrayList<>(gt);
        }
        if (rts() && buildOpen) drawPopup(g, mx, my);
        else if (hoverTip != null && !hoverTip.isEmpty()) {
            int lim = height;                                                         // v883: tooltips of the bottom HUD buttons / cards always sit ABOVE the unit HUD frame (like RoN), not covering portrait, stats, carry cell
            if (rts()) {
                int top = Math.min(hudTop, ronGridTop);
                if (top < height && (overRon(mx, my) || my >= hudTop)) lim = top - 2;
            }
            ScrollTip.render(g, font, hoverTip, mx, my, width, height, lim);
        }
        if (rts() && RtsRally.armed) {
            g.drawCenteredString(font, Component.translatable("gui.aoe2.rally.armed"), width / 2, cardY() - 24, 0xFFFFE070);
        }
    }

    /** Compact chip beside the cursor while placing: icon + price per resource (red if short), green / red border by placeability. */
    private void drawPlacementChip(GuiGraphics g, int mx, int my) {
        Building bd = RtsPlacement.building;
        if (bd == null) {                                            // farm: farm icon + 60 wood
            String t = Integer.toString(com.aoe2mod.economy.FarmPlots.COST_WOOD);
            int w = 22 + 13 + font.width(t) + 3;
            int x = Math.min(mx + 16, width - w - 30), y = Math.min(my + 12, height - 24);
            g.fill(x, y, x + w, y + 20, 0xC0140C06);
            outline(g, x, y, x + w - 1, y + 19, RtsPlacement.ok ? GREEN : 0xFFFF5555);
            IconButton.draw(g, "farm", x + 2, y + 2, 16);
            ResourceHud.draw(g, 1, x + 22, y + 5, 10);
            g.drawString(font, t, x + 34, y + 6, ClientResources.get(1) >= com.aoe2mod.economy.FarmPlots.COST_WOOD ? 0xFFFFFFFF : 0xFFFF6060, true);
            if (!RtsPlacement.ok && RtsPlacement.why != null)
                g.drawString(font, Component.translatable("gui.aoe2.farm.bad." + RtsPlacement.why), x, y + 23, 0xFFFF6060, true);
            return;
        }
        int mul = bd.isWall() ? Math.max(1, RtsPlacement.wallOkCount()) : 1;       // walls: price of the whole row
        int[] bcc = com.aoe2mod.economy.BuildCost.client(bd);
        int[] amt = {bcc[0] * mul, bcc[1] * mul, bcc[2] * mul, bcc[3] * mul};
        final boolean freeTc = ClientMatch.pendingTc && (bd == Building.TOWN_CENTER || bd == Building.CENTRAL_PORTAL);    // Custom map: starting Town Center free → no red price
        if (freeTc) java.util.Arrays.fill(amt, 0);
        final String freeTxt = Component.translatable("gui.aoe2.command.free").getString();
        int w = 22;
        if (freeTc) w += font.width(freeTxt) + 3;
        for (int i = 0; i < 4; i++) if (amt[i] > 0) w += 13 + font.width(Integer.toString(amt[i])) + 3;
        int x = Math.min(mx + 16, width - w - 30), y = Math.min(my + 12, height - 24);
        g.fill(x, y, x + w, y + 20, 0xC0140C06);
        outline(g, x, y, x + w - 1, y + 19, RtsPlacement.ok ? GREEN : 0xFFFF5555);
        drawBuildingIcon(g, bd, x + 2, y + 2, 16);
        int cx = x + 22;
        if (freeTc) g.drawString(font, freeTxt, cx, y + 6, 0xFF7CFF7C, true);
        for (int i = 0; i < 4; i++) {
            if (amt[i] <= 0) continue;
            ResourceHud.draw(g, i, cx, y + 5, 10);
            String t = Integer.toString(amt[i]);
            g.drawString(font, t, cx + 12, y + 6, ClientResources.get(i) >= amt[i] ? 0xFFFFFFFF : 0xFFFF6060, true);
            cx += 13 + font.width(t) + 3;
        }
    }

    /** Dotted line from (x0, y0) to (x1, y1) (GUI coordinates). */
    /** Whether all selected soldiers are already near the destination (≤ 2 blocks, about the same height). */
    private boolean arrivedAtMarker(Minecraft mc) {
        if (marker == null || SELECTED.isEmpty()) return true;
        for (int id : SELECTED) {
            if (!(mc.level.getEntity(id) instanceof LivingEntity u)) continue;
            double dx = u.getX() - marker.x, dz = u.getZ() - marker.z;
            if (dx * dx + dz * dz > 4.0D) return false;
        }
        return true;
    }

    /** Solid fill of a convex quad (GUI coordinates) with horizontal lines. */
    private static void fillQuad(GuiGraphics g, double[][] q, int color) {
        double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (double[] p : q) { minY = Math.min(minY, p[1]); maxY = Math.max(maxY, p[1]); }
        for (int y = (int) Math.floor(minY); y <= (int) Math.ceil(maxY); y++) {
            double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
            double yc = y + 0.5D;
            for (int i = 0; i < 4; i++) {
                double[] p = q[i], r = q[(i + 1) % 4];
                if ((p[1] <= yc && r[1] > yc) || (r[1] <= yc && p[1] > yc)) {
                    double x = p[0] + (yc - p[1]) / (r[1] - p[1]) * (r[0] - p[0]);
                    lo = Math.min(lo, x); hi = Math.max(hi, x);
                }
            }
            if (hi >= lo) g.fill((int) Math.round(lo), y, Math.max((int) Math.round(lo) + 1, (int) Math.round(hi)), y + 1, color);
        }
    }

    /** Solid 1-pixel line. */
    private static void solidLine(GuiGraphics g, double x0, double y0, double x1, double y1, int color) {
        double dx = x1 - x0, dy = y1 - y0;
        int n = (int) Math.min(900, Math.max(1, Math.max(Math.abs(dx), Math.abs(dy))));
        for (int i = 0; i <= n; i++) {
            int x = (int) Math.round(x0 + dx * i / n), y = (int) Math.round(y0 + dy * i / n);
            g.fill(x, y, x + 1, y + 1, color);
        }
    }

    private static void dotLine(GuiGraphics g, double x0, double y0, double x1, double y1, int color) {
        double dx = x1 - x0, dy = y1 - y0;
        double len = Math.sqrt(dx * dx + dy * dy);
        int n = (int) Math.min(120, len / 4.0D);
        for (int i = 0; i <= n; i++) {
            int x = (int) Math.round(x0 + dx * i / Math.max(1, n)), y = (int) Math.round(y0 + dy * i / Math.max(1, n));
            g.fill(x, y, x + 2, y + 2, color);
        }
    }
}

package com.aoe2mod.client;

import com.aoe2mod.civ.Civ;
import com.aoe2mod.civ.PlayerColor;
import com.aoe2mod.network.ModNetwork;
import com.aoe2mod.tech.Age;
import com.aoe2mod.world.ArabiaLayout;
import com.aoe2mod.world.ArabiaMapPreview;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * v744: layout like RoN (MatchStartScreen): title on top (ready count / countdown), map with position buttons left, player list right
 * with civ and ready cells, hint bar, bottom button bar; when everyone is ready the server counts down 5 seconds.
 * Old: AoE2-style lobby: one row per starting position (sit, civ, colour, team, ready), numbered preview map,
 * host settings and a Start button. Every change is sent to the server (ModNetwork.LobbyAction); the server sends state back to everyone.
 * Close with Esc, reopen with /aoe2 lobby.
 * v440: mid-match, the command block button at the command screen's top right reopens this panel in VIEW mode (preview map, player list, chat; all setting
 * buttons locked), "Back to match" / Esc returns to the command screen. Chat with T or / like on the command screen, both while waiting and mid-match.
 */
public class LobbyScreen extends Screen {
    private static final int A_SIT = 0, A_LEAVE = 1, A_CIV = 2, A_COLOR = 3, A_TEAM = 4, A_READY = 5, A_SETTING = 6,
            A_START = 7, A_CANCEL = 8, A_RANDOM_SLOTS = 9, A_AI = 10, A_AI_CIV = 11, A_AI_COLOR = 12, A_AI_TEAM = 13;
    private static final int PREVIEW = 224;
    private static final int M = 12, HEADER = 32, BAR = 28, TILE = 20, HINT = 18, SPEC = -2;
    private static final int PANEL_BG = 0xCC15110D, TILE_BG = 0xFF15110D, TILE_LINE = 0xFF5B4B33, GOLD = 0xFFE9C46A;

    private final Screen back;                       // v440: screen to return to when closing in mid-match view mode (null = really close)
    private DynamicTexture texture;
    private ResourceLocation textureLoc;
    private long texSeed = Long.MIN_VALUE;
    private int texSize, texPlayers;
    // v901 (RoN MatchStartScreen.renderMap): Custom map / Default world: the preview is the real terrain around the starting points
    private static final int LIVE = 240, LIVE_SPAN = 480;          // RoN large map: 480 blocks, 2 blocks / pixel
    private DynamicTexture live;
    private ResourceLocation liveLoc;
    private long liveAt;
    private boolean liveAny;
    private int liveX0 = Integer.MIN_VALUE, liveZ0;

    private boolean settingsOpen, showMap;
    private int mapX, mapY, mapS, rosterX, rosterY, rosterW, rosterH, scroll, rowH = 26;
    private int bodyTop, bodyBottom, listH, chatY, chatH, chatScroll;
    private static boolean chatOpen = true;
    private EditBox chatBox;

    /** Clickable areas are rebuilt every frame (rectangle + action + hint). */
    private record Hit(int x, int y, int w, int h, Runnable act, Component tip) {
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }
    private final java.util.List<Hit> hits = new java.util.ArrayList<>();
    // v943: faction picked with one button that opens a scrolling list (like the old lobby), replacing 6 small cells
    private static final int CIV_BTN_W = 88, POP_ROW = 18, POP_MAX_ROWS = 6;
    private int popSlot = -1, popX, popY, popW, popScroll;       // row with the open list (-1 = closed) and the source button frame
    private boolean popAi;
    private int[] popEntries = new int[0];

    public LobbyScreen() { this(null); }

    public LobbyScreen(Screen back) {
        super(Component.translatable("gui.aoe2.lobby.title"));
        this.back = back;
    }

    private boolean view() { return ClientMatch.lobbyPeek && !ClientMatch.inLobby(); }

    public void refresh() { rebuildWidgets(); }

    private static void send(int action, int a, int b) {
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.LobbyAction(action, a, b));
    }

    private int slots() { return ClientMatch.names.length; }

    private boolean locked() { return ClientMatch.countdown > 0; }

    private boolean canAct() { return !locked() && !view(); }

    @Override
    protected void init() {
        bodyTop = M + HEADER + 4;
        bodyBottom = height - M - BAR - 4;
        int bodyH = bodyBottom - bodyTop;
        int full = width - 2 * M;
        mapS = Math.min(bodyH - HINT - 4, (int) (full * 0.40F));
        showMap = mapS >= 110 && full - mapS - 4 >= 330;
        if (showMap) {
            mapX = M; mapY = bodyTop;
            rosterX = M + mapS + 4;
        } else {
            rosterX = M;
        }
        rosterY = bodyTop;
        rosterW = width - M - rosterX;
        boolean roomy = bodyH >= 230;
        chatH = !chatOpen ? 16 : roomy ? Math.min(110, bodyH / 3) : 16;
        boolean chatShown = chatOpen && roomy;
        rosterH = bodyH;
        listH = rosterH - chatH - 4;
        chatY = rosterY + listH + 4;
        chatBox = null;
        rowH = Math.max(20, Math.min(26, (listH - 8) / Math.max(1, slots())));
        if (chatShown) {
            chatBox = new EditBox(font, rosterX + 6, chatY + chatH - 18, rosterW - 12, 14, Component.translatable("gui.aoe2.lobby.chat_hint"));
            chatBox.setMaxLength(256);
            chatBox.setHint(Component.translatable("gui.aoe2.lobby.chat_hint"));
            addRenderableWidget(chatBox);
        }
        ensureTexture();

        // bottom bar: settings / LAN (host), shuffle positions, Start now, cancel, close
        int by = height - M - BAR + 4, x = M;
        Button set = Button.builder(Component.translatable("gui.aoe2.lobby.settings_btn"), b -> { settingsOpen = !settingsOpen; rebuildWidgets(); }).bounds(x, by, 80, 20).build();
        addRenderableWidget(set);
        x += 84;
        var sp = minecraft.getSingleplayerServer();
        if (sp != null) {
            boolean open = sp.isPublished();
            Button lan = Button.builder(Component.translatable(open ? "gui.aoe2.lobby.lan_open" : "gui.aoe2.lobby.lan", sp.getPort()), b -> {
                ClientMatch.reopenLobbyAfterLan = true;
                minecraft.setScreen(new net.minecraft.client.gui.screens.ShareToLanScreen(this));
            }).bounds(x, by, 100, 20).build();
            lan.active = !open;
            lan.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.lobby.lan_tip")));
            addRenderableWidget(lan);
            x += 104;
        }
        if (ClientMatch.host && !view()) {
            if (locked()) {
                addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.lobby.cancel"), b -> send(A_CANCEL, 0, 0)).bounds(x, by, 100, 20).build());
            } else {
                addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.lobby.random_slots"), b -> send(A_RANDOM_SLOTS, 0, 0)).bounds(x, by, 96, 20).build());
                Button now = Button.builder(Component.translatable("gui.aoe2.lobby.start_now"), b -> send(A_START, 0, 1)).bounds(x + 100, by, 80, 20).build();
                now.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.lobby.start_now_tip")));
                addRenderableWidget(now);
            }
        }
        if (view()) addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.lobby.back_to_game"), b -> onClose()).bounds(width - M - 120, by, 120, 20).build());
        else addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose()).bounds(width - M - 60, by, 60, 20).build());

        if (settingsOpen) {                                         // settings panel over the map column (host changes, others only view)
            int px = M + 6, pw = Math.min(width - 2 * M - 12, 250), py = bodyTop + 22;
            int row = 0;
            for (int s = 0; s < 10; s++) {
                if (s == 1) continue;                               // v807: removed the starting Age option
                final int id = s;
                Button b = Button.builder(settingLabel(s), xx -> send(A_SETTING, id, nextSetting(id))).bounds(px, py + (row++) * 22, pw, 20).build();
                b.active = ClientMatch.host && canAct() && id != ClientMatch.S_STYLE && (id != ClientMatch.S_BORDER || ClientMatch.state == 0);
                addRenderableWidget(b);
            }
        }
    }

    @Override
    public void onClose() {
        if (view()) {
            ClientMatch.lobbyPeek = false;
            minecraft.setScreen(back);
            return;
        }
        super.onClose();
    }

    private static Component civName(int c) {
        if (c == SPEC) return Component.translatable("gui.aoe2.lobby.spectator");
        return c < 0 || c >= Civ.values().length ? Component.translatable("gui.aoe2.lobby.random")
                : Component.translatable("civ.aoe2." + Civ.values()[c].id);
    }

    private static Component teamName(int t) { return Component.literal(t == 0 ? "-" : "T" + t); }

    private static int nextColor(int slot) {
        int n = PlayerColor.values().length, cur = Math.max(0, ClientMatch.color[slot]);
        for (int k = 1; k <= n; k++) {
            int c = (cur + k) % n;
            boolean used = false;
            for (int i = 0; i < ClientMatch.names.length; i++) if (i != slot && ClientMatch.taken[i] && ClientMatch.color[i] == c) used = true;
            if (!used) return c;
        }
        return cur;
    }

    private static int rgbOf(int c) { return c >= 0 && c < PlayerColor.values().length ? PlayerColor.values()[c].rgb : 0x808080; }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (popSlot >= 0 && key == 256) { popSlot = -1; return true; }                                                           // Esc: close the list first
        if (CivKeys.OPEN_LOBBY.matches(key, scan) && !(chatBox != null && chatBox.isFocused())) { onClose(); return true; }      // F9 toggles
        if (chatBox != null && chatBox.isFocused()) {
            if (key == 257 || key == 335) { sendChatLine(); return true; }
            if (key == 256) { chatBox.setFocused(false); setFocused(null); return true; }
            return chatBox.keyPressed(key, scan, mods) || true;
        }
        if (minecraft.options.keyChat.matches(key, scan) || minecraft.options.keyCommand.matches(key, scan)) {
            minecraft.setScreen(new LobbyChatScreen(minecraft.options.keyCommand.matches(key, scan) ? "/" : "", this));
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (popSlot >= 0) {                                           // list open: only handle it
            int idx = popIndexAt(mx, my);
            if (idx >= 0 && idx < popEntries.length && button == 0 && !locked()) {
                int val = popEntries[idx];
                send(popAi ? A_AI_CIV : A_CIV, popAi ? popSlot : 0, val);
                minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }
            popSlot = -1;
            return true;
        }
        if (super.mouseClicked(mx, my, button)) return true;
        if (button != 0) return false;
        for (int k = hits.size() - 1; k >= 0; k--) {
            Hit h = hits.get(k);
            if (h.act != null && h.in(mx, my)) { h.act.run(); minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F)); return true; }
        }
        return false;
    }

    private void sendChatLine() {
        String t = chatBox.getValue().trim();
        chatBox.setValue("");
        if (t.isEmpty() || minecraft.player == null) return;
        if (t.startsWith("/")) minecraft.player.connection.sendCommand(t.substring(1));
        else minecraft.player.connection.sendChat(t);
        chatScroll = 0;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (popSlot >= 0) {
            popScroll = Math.max(0, Math.min(popEntries.length - popVisible(), popScroll - (int) Math.signum(delta)));
            return true;
        }
        if (chatBox != null && my >= chatY) { chatScroll = Math.max(0, chatScroll + (int) delta); return true; }
        int total = slots() * rowH, view = listH - 8;
        if (total > view) scroll = Math.max(0, Math.min(total - view, scroll - (int) (delta * 14)));
        return true;
    }

    private static final int[] SETTING_MAX = {2, 3, 4, 1, 1, 1, 1, 1, 1, 1};
    private static final int[] RES = {200, 500, 1000};
    private static final int[] POP = {75, 100, 125, 150, 200};

    private static int nextSetting(int id) { return (ClientMatch.setting(id) + 1) % (SETTING_MAX[id] + 1); }

    private static Component settingLabel(int id) {
        int v = ClientMatch.setting(id);
        Component value = switch (id) {
            case 0 -> Component.literal(String.valueOf(RES[Math.min(v, 2)]));
            case 1 -> Component.translatable("age.aoe2." + Age.byOrdinal(v).key);
            case 2 -> Component.literal(String.valueOf(POP[Math.min(v, 4)]));
            case 7 -> Component.translatable("style.aoe2.rts");      // v507: only RTS left, can't change
            default -> Component.translatable(v != 0 ? "gui.aoe2.lobby.on" : "gui.aoe2.lobby.off");
        };
        return Component.translatable("gui.aoe2.lobby.setting." + id, value);
    }

    private void openCivPopup(int slot, boolean ai, int bx, int by) {
        if (popSlot == slot) { popSlot = -1; return; }
        popSlot = slot; popAi = ai; popX = bx; popY = by; popW = CIV_BTN_W + 24; popScroll = 0;
        int n = Civ.values().length;
        popEntries = new int[n + 1 + (ai ? 0 : 1)];
        popEntries[0] = -1;
        for (int k = 0; k < n; k++) popEntries[k + 1] = k;
        if (!ai) popEntries[n + 1] = SPEC;
    }

    private int popVisible() { return Math.min(popEntries.length, POP_MAX_ROWS); }

    /** Top left of the list: below the button, or above if no room. */
    private int[] popPos() {
        int h = popVisible() * POP_ROW + 4, x = Math.min(popX, width - M - popW), y = popY + TILE + 1;
        if (y + h > height - 4) y = Math.max(4, popY - h - 1);
        return new int[]{x, y};
    }

    /** Index of the entry (in popEntries) under the cursor, or -1. */
    private int popIndexAt(double mx, double my) {
        if (popSlot < 0) return -1;
        int[] p = popPos();
        int vis = popVisible();
        if (mx < p[0] || mx >= p[0] + popW || my < p[1] + 2 || my >= p[1] + 2 + vis * POP_ROW) return -1;
        return popScroll + (int) ((my - p[1] - 2) / POP_ROW);
    }

    private void renderCivPopup(GuiGraphics g, int mx, int my) {
        if (popSlot < 0) return;
        int[] p = popPos();
        int vis = popVisible(), h = vis * POP_ROW + 4, hov = popIndexAt(mx, my), cur = ClientMatch.civ[popSlot];
        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, 400.0F);                       // covers all buttons
        HudSkin.panel(g, p[0], p[1], p[0] + popW, p[1] + h, 0xF0000000);
        g.renderOutline(p[0], p[1], popW, h, 0xFFB8A070);
        for (int r = 0; r < vis; r++) {
            int idx = popScroll + r, val = popEntries[idx], ry = p[1] + 2 + r * POP_ROW;
            if (idx == hov) g.fill(p[0] + 1, ry, p[0] + popW - 1, ry + POP_ROW, 0xFF3A3A60);
            else if (val == cur) g.fill(p[0] + 1, ry, p[0] + popW - 1, ry + POP_ROW, 0xFF24402A);
            if (val >= 0) VanillaIcons.drawCivIcon(g, Civ.values()[val], p[0] + 4, ry + 2, 14);
            else g.drawString(font, val == -1 ? "?" : "S", p[0] + 8, ry + 5, 0xFFFFFFFF, false);
            Component nm = val == SPEC ? Component.translatable("gui.aoe2.lobby.spectator") : civName(val);
            g.drawString(font, nm, p[0] + 22, ry + 5, val == cur ? 0xFF7CFC00 : 0xFFFFFFFF, false);
        }
        if (popEntries.length > vis) {                                // scrollbar
            int trackH = vis * POP_ROW, thumbH = Math.max(10, trackH * vis / popEntries.length);
            int thumbY = p[1] + 2 + (trackH - thumbH) * popScroll / (popEntries.length - vis);
            g.fill(p[0] + popW - 4, p[1] + 2, p[0] + popW - 1, p[1] + 2 + trackH, 0xFF202020);
            g.fill(p[0] + popW - 4, thumbY, p[0] + popW - 1, thumbY + thumbH, 0xFFB8A070);
        }
        g.pose().popPose();
    }

    private void tile(GuiGraphics g, int x, int y, int w, int h, boolean sel, boolean hover) {
        g.fill(x, y, x + w, y + h, TILE_BG);
        g.renderOutline(x, y, w, h, sel ? 0xFFFFD42A : hover ? 0xFFB8A070 : TILE_LINE);
    }

    private void addHit(int x, int y, int w, int h, boolean enabled, Runnable act, Component tip) {
        hits.add(new Hit(x, y, w, h, enabled ? act : null, tip));
    }

    private int readyCount() {
        int r = 0;
        for (int i = 0; i < slots(); i++) if (ClientMatch.taken[i] && ClientMatch.civ[i] != SPEC && (ClientMatch.isAi(i) || ClientMatch.ready[i])) r++;
        return r;
    }

    private int seatedCount() {
        int n = 0;
        for (int i = 0; i < slots(); i++) if (ClientMatch.taken[i] && ClientMatch.civ[i] != SPEC) n++;
        return n;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        hits.clear();
        // ---- title: left = name + role, middle = map, right = countdown or ready count
        HudSkin.panel(g, M, M, width - M, M + HEADER, 0xDC000000);
        g.drawString(font, title, M + 8, M + 6, GOLD, false);
        g.drawString(font, Component.translatable(ClientMatch.host ? "gui.aoe2.lobby.you_host" : "gui.aoe2.lobby.you_guest"), M + 8, M + 18, 0xFFB8B8C8, false);
        Component mid = Component.translatable(ClientMatch.size > 0 ? "gui.aoe2.lobby.map_arabia" : "gui.aoe2.lobby.map_custom");
        g.drawCenteredString(font, mid, width / 2, M + 12, 0xFFFFFFFF);
        Component right = locked()
                ? Component.translatable("gui.aoe2.lobby.starting_in", (ClientMatch.countdown + 19) / 20)
                : Component.translatable("gui.aoe2.lobby.ready_count", readyCount(), seatedCount());
        g.drawString(font, right, width - M - 8 - font.width(right), M + 12, locked() ? 0xFFFFD42A : 0xFFE0E0E0, false);

        // ---- map (left)
        if (showMap) renderMap(g, mx, my);
        // ---- list (right)
        renderRoster(g, mx, my);
        // ---- bottom bar
        HudSkin.panel(g, M, height - M - BAR, width - M, height - M, 0xDC000000);
        if (settingsOpen) renderSettingsBack(g);
        super.render(g, mx, my, pt);
        if (popSlot >= 0 && popSlot >= slots()) popSlot = -1;
        for (int k = hits.size() - 1; k >= 0 && popSlot < 0; k--) {
            Hit h = hits.get(k);
            if (h.tip != null && h.in(mx, my)) { g.renderTooltip(font, h.tip, mx, my); break; }
        }
        renderCivPopup(g, mx, my);
    }

    private void renderSettingsBack(GuiGraphics g) {
        int pw = Math.min(width - 2 * M - 12, 250);
        HudSkin.panel(g, M, bodyTop, M + pw + 12, bodyTop + 22 + 9 * 22 + 4, 0xDC000000);
        g.drawString(font, Component.translatable("gui.aoe2.lobby.settings"), M + 6, bodyTop + 8, GOLD, false);
    }

    /**
     * v920 (like RoN: the preview draws the same way as the minimap, rotated to match the camera): preview rotated 45 degrees to match the RTS camera's default view
     * (yaw 135: screen "up" is northwest), shrunk to fit so the whole map shows. Before, north was always up so starting positions looked reversed compared with in game.
     */
    private static final double PV_PHI = Math.toRadians(180.0D - 135.0D);
    private static final double PV_K = 1.0D / (Math.abs(Math.cos(PV_PHI)) + Math.abs(Math.sin(PV_PHI)));

    private static int[] rotPx(int ox, int oy, int inner, double fu, double fv) {
        double u = fu - 0.5D, v = fv - 0.5D, c = Math.cos(PV_PHI), sn = Math.sin(PV_PHI);
        return new int[]{(int) Math.round(ox + (0.5D + (u * c - v * sn) * PV_K) * inner), (int) Math.round(oy + (0.5D + (u * sn + v * c) * PV_K) * inner)};
    }

    private void blitRotated(GuiGraphics g, ResourceLocation tex, int ox, int oy, int inner, int ts) {
        g.fill(ox, oy, ox + inner, oy + inner, 0xFF0A0E12);
        g.pose().pushPose();
        g.pose().translate(ox + inner / 2.0F, oy + inner / 2.0F, 0.0F);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotation((float) PV_PHI));
        g.pose().scale((float) PV_K, (float) PV_K, 1.0F);
        g.blit(tex, -inner / 2, -inner / 2, inner, inner, 0.0F, 0.0F, ts, ts, ts, ts);
        g.pose().popPose();
    }

    private void renderMap(GuiGraphics g, int mx, int my) {
        HudSkin.panel(g, mapX, mapY, mapX + mapS, mapY + mapS, 0xDC000000);
        int inner = mapS - 8, ox = mapX + 4, oy = mapY + 4;
        if (textureLoc != null) {
            blitRotated(g, textureLoc, ox, oy, inner, PREVIEW);
            ArabiaLayout l = new ArabiaLayout(ClientMatch.size, ClientMatch.players);
            for (int i = 0; i < Math.min(slots(), l.players); i++) {
                int[] pm = rotPx(ox, oy, inner, ArabiaMapPreview.markerX(l, i, inner) / (double) inner, ArabiaMapPreview.markerY(l, i, inner) / (double) inner);
                int cx = pm[0], cy = pm[1];
                boolean free = !ClientMatch.taken[i];
                int c = ClientMatch.taken[i] ? rgbOf(ClientMatch.color[i]) : 0xF4F4F4;
                boolean hov = mx >= cx - 7 && mx < cx + 8 && my >= cy - 7 && my < cy + 8;
                g.fill(cx - 7, cy - 7, cx + 8, cy + 8, hov && free ? 0xFFFFD42A : 0xFF202020);
                g.fill(cx - 6, cy - 6, cx + 7, cy + 7, 0xFF000000 | c);
                String s = String.valueOf(i + 1);
                g.drawString(font, s, cx - font.width(s) / 2 + 1, cy - 3, 0xFF000000, false);
                final int slot = i;
                addHit(cx - 7, cy - 7, 15, 15, free && canAct(), () -> send(A_SIT, slot, 0), Component.translatable("gui.aoe2.lobby.sit"));
            }
        } else {
            updateLive();
            if (liveLoc != null && liveAny) {
                blitRotated(g, liveLoc, ox, oy, inner, LIVE);
                int[] st = ClientMatch.starts;
                for (int k = 0; k + 2 < st.length; k += 3) {
                    int i = st[k];
                    if (i < 0 || i >= slots()) continue;
                    double fu = (st[k + 1] - liveX0) / (double) LIVE_SPAN, fv = (st[k + 2] - liveZ0) / (double) LIVE_SPAN;
                    if (fu < 0 || fu >= 1 || fv < 0 || fv >= 1) continue;
                    int[] pm = rotPx(ox, oy, inner, fu, fv);
                    int cx = pm[0], cy = pm[1];
                    boolean free = !ClientMatch.taken[i];
                    int c = ClientMatch.taken[i] ? rgbOf(ClientMatch.color[i]) : 0xF4F4F4;
                    boolean hov = mx >= cx - 7 && mx < cx + 8 && my >= cy - 7 && my < cy + 8;
                    g.fill(cx - 7, cy - 7, cx + 8, cy + 8, hov && free ? 0xFFFFD42A : 0xFF202020);
                    g.fill(cx - 6, cy - 6, cx + 7, cy + 7, 0xFF000000 | c);
                    String s = String.valueOf(i + 1);
                    g.drawString(font, s, cx - font.width(s) / 2 + 1, cy - 3, 0xFF000000, false);
                    final int slot = i;
                    addHit(cx - 7, cy - 7, 15, 15, free && canAct(), () -> send(A_SIT, slot, 0), Component.translatable("gui.aoe2.lobby.sit"));
                }
            } else {
                g.fill(ox, oy, ox + inner, oy + inner, 0xFF0A0E12);
                g.drawCenteredString(font, Component.translatable("gui.aoe2.lobby.map_loading"), mapX + mapS / 2, mapY + mapS / 2 - 4, 0xFFB0B8C0);
            }
        }
        // hint bar: pick position -> pick civ -> ready -> wait
        int hy = mapY + mapS + 4;
        HudSkin.panel(g, mapX, hy, mapX + mapS, hy + HINT, 0xDC000000);
        int me = ClientMatch.mySlot;
        String key = view() ? "gui.aoe2.lobby.in_match" : locked() ? "gui.aoe2.lobby.hint.starting" : me < 0 ? "gui.aoe2.lobby.hint.pick"
                : ClientMatch.civ[me] == -1 && !ClientMatch.ready[me] ? "gui.aoe2.lobby.hint.faction" : !ClientMatch.ready[me] ? "gui.aoe2.lobby.hint.ready" : "gui.aoe2.lobby.hint.wait";
        Component hint = Component.translatable(key);
        g.drawString(font, font.plainSubstrByWidth(hint.getString(), mapS - 8), mapX + 5, hy + 5, 0xFFE0E0E0, false);
    }

    private void renderRoster(GuiGraphics g, int mx, int my) {
        HudSkin.panel(g, rosterX, rosterY, rosterX + rosterW, rosterY + listH, 0xDC000000);
        int vy0 = rosterY + 4, vy1 = rosterY + listH - 4;
        g.enableScissor(rosterX + 2, vy0, rosterX + rosterW - 2, vy1);
        int right = rosterX + rosterW - 8;
        for (int i = 0; i < slots(); i++) {
            int y = vy0 + i * rowH - scroll;
            if (y + rowH < vy0 || y > vy1) continue;
            renderRow(g, i, y, right, mx, my);
        }
        g.disableScissor();
        // hits outside the scroll area are cut
        hits.removeIf(h -> h.y + h.h <= vy0 || h.y >= vy1);
        renderChat(g);
    }

    private void renderChat(GuiGraphics g) {
        HudSkin.panel(g, rosterX, chatY, rosterX + rosterW, chatY + chatH, 0xDC000000);
        Component title = Component.translatable("gui.aoe2.lobby.chat_title");
        g.drawString(font, title, rosterX + 8, chatY + 4, GOLD, false);
        int bx = rosterX + rosterW - 18;
        g.drawString(font, chatOpen ? "-" : "+", bx + 5, chatY + 4, 0xFFFFFFFF, false);
        addHit(bx, chatY + 1, 14, 14, true, () -> { chatOpen = !chatOpen; chatScroll = 0; rebuildWidgets(); }, Component.translatable("gui.aoe2.lobby.chat_toggle"));
        if (chatBox == null) return;
        int top = chatY + 16, bottom = chatY + chatH - 20, w = rosterW - 16;
        java.util.List<net.minecraft.util.FormattedCharSequence> out = new java.util.ArrayList<>();
        for (Component c : ChatLog.lines()) out.addAll(font.split(c, w));
        int fit = Math.max(1, (bottom - top) / 9);
        int max = Math.max(0, out.size() - fit);
        chatScroll = Math.min(chatScroll, max);
        int end = out.size() - chatScroll, start = Math.max(0, end - fit);
        int y = bottom - (end - start) * 9;
        g.enableScissor(rosterX + 2, top, rosterX + rosterW - 2, bottom);
        for (int k = start; k < end; k++, y += 9) g.drawString(font, out.get(k), rosterX + 8, y, 0xFFFFFFFF, false);
        g.disableScissor();
    }

    private void renderRow(GuiGraphics g, int i, int y, int right, int mx, int my) {
        int h = rowH - 2, ty = y + (h - TILE) / 2;
        boolean mine = ClientMatch.mySlot == i, ai = ClientMatch.isAi(i), taken = ClientMatch.taken[i];
        int x0 = rosterX + 6;
        boolean rowHover = mx >= x0 && mx < right && my >= y && my < y + h;
        g.fill(x0, y, right, y + h, mine ? 0x40407028 : rowHover && !taken ? 0x30FFFFFF : 0x20000000);
        // row head cell: colour swatch + position number
        int c = taken ? rgbOf(ClientMatch.color[i]) : 0x606060;
        g.fill(x0 + 2, y + 2, x0 + 5, y + h - 2, 0xFF000000 | c);
        g.drawString(font, "#" + (i + 1), x0 + 8, y + (h - 8) / 2, GOLD, false);
        int nameX = x0 + 28;

        if (!taken) {
            g.drawString(font, Component.translatable("gui.aoe2.lobby.open"), nameX + 12, y + (h - 8) / 2, 0xFF808080, false);
            tile(g, nameX - 2, ty, TILE, TILE, false, rowHover);
            g.drawCenteredString(font, "+", nameX + 8, ty + 6, 0xFFFFFFFF);
            final int slot = i;
            int hostW = 0;
            if (ClientMatch.host) {
                hostW = 34;
                boolean ahov = mx >= right - 36 && mx < right - 2 && my >= ty && my < ty + TILE;
                tile(g, right - 36, ty, 34, TILE, false, ahov);
                g.drawCenteredString(font, Component.translatable("gui.aoe2.lobby.add_ai"), right - 19, ty + 6, 0xFFFFFFFF);
                addHit(right - 36, ty, 34, TILE, canAct(), () -> send(A_AI, slot, 1), Component.translatable("gui.aoe2.lobby.add_ai_tip"));
            }
            addHit(x0, y, right - x0 - hostW - 2, h, canAct(), () -> send(A_SIT, slot, 0), Component.translatable("gui.aoe2.lobby.sit"));
            return;
        }

        boolean editable = canAct() && (mine || (ai && ClientMatch.host));
        // right to left: [x] [ready / AI level] [team] [colour] [faction button]
        int rx = right - 2;
        final int slot = i;
        if (mine || (ai && ClientMatch.host)) {
            rx -= 18;
            boolean hov = mx >= rx && mx < rx + 16 && my >= ty && my < ty + TILE;
            tile(g, rx, ty, 16, TILE, false, hov);
            g.drawCenteredString(font, "x", rx + 8, ty + 6, 0xFFE06060);
            addHit(rx, ty, 16, TILE, editable, () -> { if (ai) send(A_AI, slot, -1); else send(A_LEAVE, 0, 0); },
                    Component.translatable(ai ? "gui.aoe2.lobby.remove_ai" : "gui.aoe2.lobby.leave"));
            rx -= 2;
        }
        if (ai) {
            rx -= 52;
            boolean hov = mx >= rx && mx < rx + 52 && my >= ty && my < ty + TILE;
            tile(g, rx, ty, 52, TILE, false, hov);
            g.drawCenteredString(font, Component.translatable("gui.aoe2.lobby.ai." + Math.max(0, Math.min(2, ClientMatch.ai[i]))), rx + 26, ty + 6, 0xFFFFFFFF);
            addHit(rx, ty, 52, TILE, editable, () -> send(A_AI, slot, (ClientMatch.ai[slot] + 1) % 3), Component.translatable("gui.aoe2.lobby.ai_level_tip"));
        } else {
            rx -= TILE;
            boolean rd = ClientMatch.ready[i];
            tile(g, rx, ty, TILE, TILE, rd, mx >= rx && mx < rx + TILE && my >= ty && my < ty + TILE);
            g.drawCenteredString(font, rd ? "\u2714" : "\u2718", rx + TILE / 2, ty + 6, rd ? 0xFF55FF55 : 0xFFFF5555);
            addHit(rx, ty, TILE, TILE, canAct() && mine, () -> send(A_READY, 0, 0), Component.translatable(rd ? "gui.aoe2.lobby.ready" : "gui.aoe2.lobby.not_ready"));
        }
        rx -= 2 + 28;
        {
            boolean hov = mx >= rx && mx < rx + 28 && my >= ty && my < ty + TILE;
            tile(g, rx, ty, 28, TILE, false, hov);
            g.drawCenteredString(font, teamName(ClientMatch.team[i]), rx + 14, ty + 6, 0xFFFFFFFF);
            addHit(rx, ty, 28, TILE, editable, () -> send(ai ? A_AI_TEAM : A_TEAM, ai ? slot : 0, (ClientMatch.team[slot] + 1) % 9), Component.translatable("gui.aoe2.lobby.team_tip"));
        }
        rx -= 2 + TILE;
        {
            boolean hov = mx >= rx && mx < rx + TILE && my >= ty && my < ty + TILE;
            tile(g, rx, ty, TILE, TILE, false, hov);
            g.fill(rx + 4, ty + 4, rx + TILE - 4, ty + TILE - 4, 0xFF000000 | rgbOf(ClientMatch.color[i]));
            addHit(rx, ty, TILE, TILE, editable, () -> send(ai ? A_AI_COLOR : A_COLOR, ai ? slot : 0, nextColor(slot)), Component.translatable("gui.aoe2.lobby.color_tip"));
        }
        // faction button: opens a scrolling list (Random, each faction, and Spectator for real players)
        rx -= 4 + CIV_BTN_W;
        int cur = ClientMatch.civ[i];
        boolean open = popSlot == slot, bhov = mx >= rx && mx < rx + CIV_BTN_W && my >= ty && my < ty + TILE;
        tile(g, rx, ty, CIV_BTN_W, TILE, open, bhov);
        int textX = rx + 5;
        if (cur >= 0 && cur < Civ.values().length) { VanillaIcons.drawCivIcon(g, Civ.values()[cur], rx + 3, ty + 3, 14); textX = rx + 20; }
        Component cn = cur == SPEC ? Component.translatable("gui.aoe2.lobby.spectator") : civName(cur);
        String cs = font.plainSubstrByWidth(cn.getString(), CIV_BTN_W - (textX - rx) - 12);
        g.drawString(font, cs, textX, ty + 6, 0xFFFFFFFF, false);
        g.drawString(font, "\u25BE", rx + CIV_BTN_W - 10, ty + 6, 0xFFB8B8C8, false);
        final int bx = rx, by2 = ty;
        addHit(rx, ty, CIV_BTN_W, TILE, editable, () -> openCivPopup(slot, ai, bx, by2), civName(cur));
        // name
        String nm = ClientMatch.names[i];
        int maxW = rx - nameX - 4;
        if (font.width(nm) > maxW) nm = font.plainSubstrByWidth(nm, Math.max(0, maxW - 8)) + "\u2026";
        int col = ClientMatch.online[i] || ai ? 0xFFFFFFFF : 0xFF808080;
        g.drawString(font, nm, nameX, y + (h - 8) / 2, mine ? 0xFF7CFC00 : col, false);
    }

    // ---- preview map
    private void ensureTexture() {
        if (ClientMatch.size <= 0) { releaseTexture(); return; }       // Custom map: no layout preview
        if (texture != null && texSeed == ClientMatch.seed && texSize == ClientMatch.size && texPlayers == ClientMatch.players) return;
        releaseTexture();
        texture = new DynamicTexture(new NativeImage(PREVIEW, PREVIEW, false));
        textureLoc = minecraft.getTextureManager().register("aoe2_lobby_preview", texture);
        int[] argb = ArabiaMapPreview.render(new ArabiaLayout(ClientMatch.size, ClientMatch.players), ClientMatch.seed, PREVIEW);
        NativeImage img = texture.getPixels();
        for (int y = 0; y < PREVIEW; y++)
            for (int x = 0; x < PREVIEW; x++) {
                int c = argb[y * PREVIEW + x];
                img.setPixelRGBA(x, y, (c & 0xFF00FF00) | ((c >> 16) & 0xFF) | ((c & 0xFF) << 16));   // ARGB -> ABGR
            }
        texture.upload();
        texSeed = ClientMatch.seed;
        texSize = ClientMatch.size;
        texPlayers = ClientMatch.players;
    }

    /** v901: rebuild the terrain image every second from the client's loaded chunks (like the RoN minimap), centre = middle of the starting points or the player. */
    private void updateLive() {
        if (minecraft == null || minecraft.level == null) return;
        long now = System.currentTimeMillis();
        if (live != null && now - liveAt < 1000L) return;
        liveAt = now;
        if (live == null) {
            live = new DynamicTexture(new NativeImage(LIVE, LIVE, false));
            liveLoc = minecraft.getTextureManager().register("aoe2_lobby_live", live);
        }
        int[] st = ClientMatch.starts;
        int cx, cz;
        if (st.length >= 3) {
            int x0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z0 = Integer.MAX_VALUE, z1 = Integer.MIN_VALUE;
            for (int k = 0; k + 2 < st.length; k += 3) { x0 = Math.min(x0, st[k + 1]); x1 = Math.max(x1, st[k + 1]); z0 = Math.min(z0, st[k + 2]); z1 = Math.max(z1, st[k + 2]); }
            cx = (x0 + x1) / 2; cz = (z0 + z1) / 2;
        } else if (liveX0 != Integer.MIN_VALUE) {
            cx = liveX0 + LIVE_SPAN / 2; cz = liveZ0 + LIVE_SPAN / 2;          // keep the old centre, don't follow the player
        } else if (minecraft.player != null) {
            cx = minecraft.player.getBlockX(); cz = minecraft.player.getBlockZ();
        } else return;
        liveX0 = cx - LIVE_SPAN / 2;
        liveZ0 = cz - LIVE_SPAN / 2;
        int step = LIVE_SPAN / LIVE;
        boolean any = false;
        NativeImage img = live.getPixels();
        for (int pz = 0; pz < LIVE; pz++)
            for (int px = 0; px < LIVE; px++) {
                int c = Minimap.sampleColor(minecraft.level, liveX0 + px * step, liveZ0 + pz * step, step);
                if (c >= 0) any = true;
                int rgb = c >= 0 ? c : unloadedColor(liveX0 + px * step, liveZ0 + pz * step);
                img.setPixelRGBA(px, pz, 0xFF000000 | ((rgb & 0xFF) << 16) | (rgb & 0xFF00) | ((rgb >> 16) & 0xFF));
            }
        live.upload();
        liveAny = any;
    }

    private int[] genFill;
    private long genFillKey = Long.MIN_VALUE;

    /**
     * v930: chunks beyond the client's load range (480 blocks is wider than view distance) used to be blank so starting positions sat in a featureless grey area.
     * The Arabia map is computed from layout + seed (the prebuilt preview itself) so unloaded areas take colour from it, slightly darkened to show they are unloaded.
     */
    private int unloadedColor(int wx, int wz) {
        int size = ClientMatch.size;
        if (size <= 0) {                                                // Custom map: background built by the server from the save (LobbyFill), slightly darkened like Arabia
            int rgb = ClientMatch.fillColor(wx, wz);
            if (rgb < 0 || (rgb & 0xFFFFFF) == 0x14110D) return 0x0A0E12;
            return ((rgb >> 16 & 0xFF) * 88 / 100) << 16 | ((rgb >> 8 & 0xFF) * 88 / 100) << 8 | (rgb & 0xFF) * 88 / 100;
        }
        if (ClientMatch.players <= 0) return 0x0A0E12;
        long key = ((long) size * 31 + ClientMatch.players) * 1000003L + ClientMatch.seed;
        if (genFill == null || genFillKey != key) {
            genFillKey = key;
            genFill = ArabiaMapPreview.render(new ArabiaLayout(size, ClientMatch.players), ClientMatch.seed, PREVIEW);
        }
        int half = size / 2;
        if (wx < -half || wx >= half || wz < -half || wz >= half) return 0x0A0E12;
        int fx = Math.min(PREVIEW - 1, (wx + half) * PREVIEW / size), fz = Math.min(PREVIEW - 1, (wz + half) * PREVIEW / size);
        int rgb = genFill[fz * PREVIEW + fx] & 0xFFFFFF;
        return ((rgb >> 16 & 0xFF) * 80 / 100) << 16 | ((rgb >> 8 & 0xFF) * 80 / 100) << 8 | (rgb & 0xFF) * 80 / 100;
    }

    private void releaseTexture() {
        if (textureLoc != null) minecraft.getTextureManager().release(textureLoc);
        texture = null;
        textureLoc = null;
    }

    @Override
    public void removed() {
        releaseTexture();
        if (liveLoc != null && minecraft != null) minecraft.getTextureManager().release(liveLoc);
        live = null;
        liveLoc = null;
    }

    /** Chat from the lobby: closing chat returns to the lobby panel. Drops the chat key's own character leaking into the input. */
    private static class LobbyChatScreen extends net.minecraft.client.gui.screens.ChatScreen {
        private final long openedAt = System.currentTimeMillis();
        private final Screen parent;

        LobbyChatScreen(String initial, Screen parent) { super(initial); this.parent = parent; }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            boolean r = super.keyPressed(key, scan, mods);
            if (minecraft.screen == null) minecraft.setScreen(parent);
            return r;
        }

        @Override
        public boolean charTyped(char c, int mods) {
            if (System.currentTimeMillis() - openedAt < 60L) return true;
            return super.charTyped(c, mods);
        }
    }

}

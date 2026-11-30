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
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Phòng chờ kiểu AoE2: mỗi hàng một vị trí xuất phát (ngồi vào, civ, màu, đội, sẵn sàng), bản đồ xem trước có đánh số vị trí,
 * cài đặt của chủ phòng và nút Start. Mọi thay đổi gửi lên server (ModNetwork.LobbyAction); server gửi lại trạng thái cho mọi người.
 * Đóng bằng Esc, mở lại bằng /aoe2 lobby.
 * v440: giữa trận, nút command block ở góc trên phải màn chỉ huy mở lại bảng này ở chế độ XEM (bản đồ xem trước, danh sách người chơi, chat; mọi nút đổi
 * cài đặt bị khóa), nút "Về trận" / Esc quay lại màn chỉ huy. Chat bằng T hoặc / như trong màn chỉ huy, cả lúc chờ lẫn giữa trận.
 */
public class LobbyScreen extends Screen {
    private static final int A_SIT = 0, A_LEAVE = 1, A_CIV = 2, A_COLOR = 3, A_TEAM = 4, A_READY = 5, A_SETTING = 6,
            A_START = 7, A_CANCEL = 8, A_RANDOM_SLOTS = 9, A_AI = 10, A_AI_CIV = 11, A_AI_COLOR = 12, A_AI_TEAM = 13;
    private static final int PREVIEW = 112;
    private int rowH = 26, setCols = 3, setRowH = 22;
    private boolean showPreview = true;

    private int civPopupSlot = -1;                   // hàng đang mở danh sách chọn civ (-1 = đóng)
    private static final int POP_ROW = 14, POP_W = 104;

    private DynamicTexture texture;
    private ResourceLocation textureLoc;
    private long texSeed = Long.MIN_VALUE;
    private int texSize, texPlayers;
    private int left, top, panelW, panelH, rowsX, previewX, previewY, settingsY, lanY;

    private final Screen back;                       // v440: màn quay lại khi đóng ở chế độ xem giữa trận (null = đóng hẳn)

    public LobbyScreen() { this(null); }

    public LobbyScreen(Screen back) {
        super(Component.translatable("gui.aoe2.lobby.title"));
        this.back = back;
    }

    /** Đang xem phòng chờ giữa trận (trận đã bắt đầu): chỉ xem, không đổi được gì. */
    private boolean view() { return ClientMatch.lobbyPeek && !ClientMatch.inLobby(); }

    /** Server vừa gửi trạng thái mới. */
    public void refresh() { rebuildWidgets(); }

    private static void send(int action, int a, int b) {
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.LobbyAction(action, a, b));
    }

    private int slots() { return ClientMatch.names.length; }

    private boolean locked() { return ClientMatch.countdown > 0; }

    @Override
    protected void init() {
        // Bố cục tự co theo cỡ cửa sổ (GUI scale lớn thì bỏ bản đồ xem trước và nén hàng) để các nút không đè lên nhau.
        int avail = height - 16;
        rowH = 26; setCols = 3; setRowH = 22;
        showPreview = ClientMatch.size > 0 && width - 16 >= 452 && avail >= 30 + Math.max(slots() * rowH, PREVIEW + 4) + 3 * 22 + 26 + 30;
        panelW = showPreview ? 452 : Math.min(width - 16, 340);
        if (!showPreview && avail < 30 + slots() * rowH + 3 * 22 + 26 + 30) { rowH = 22; setCols = 4; setRowH = 22; }
        if (slots() > 4 && avail < 30 + slots() * rowH + 3 * 22 + 26 + 30) { rowH = 20; setRowH = 20; }      // v464: 8 slot, GUI scale lớn: nén thêm hàng
        boolean hasLan = minecraft.getSingleplayerServer() != null;      // v318: nút LAN là một ô cùng cỡ trong lưới cài đặt (không còn hàng riêng đè các nút)
        int setRows = ((hasLan ? 10 : 9) + setCols - 1) / setCols;
        int settingsOff = 30 + (showPreview ? Math.max(slots() * rowH, PREVIEW + 4) : slots() * rowH);
        panelH = Math.min(avail, settingsOff + setRows * setRowH + 30);      // hàng vị trí / bản đồ, các hàng cài đặt, hàng LAN, hàng nút
        left = (width - panelW) / 2;
        top = Math.max(8, (height - panelH) / 2);
        rowsX = left + 8;
        previewX = left + panelW - PREVIEW - 8;
        previewY = top + 24;
        ensureTexture();

        // ---- hàng vị trí
        for (int i = 0; i < slots(); i++) {
            final int slot = i;
            int y = top + 24 + i * rowH;
            boolean mine = ClientMatch.mySlot == i;
            if (!ClientMatch.taken[i]) {
                Button sit = Button.builder(Component.translatable("gui.aoe2.lobby.sit"), b -> send(A_SIT, slot, 0)).bounds(rowsX + 112, y, ClientMatch.host ? 60 : 92, 20).build();
                sit.active = !locked() && !view();
                addRenderableWidget(sit);
                if (ClientMatch.host) {                                                     // chủ phòng: thêm người chơi máy vào ô trống
                    Button ai = Button.builder(Component.translatable("gui.aoe2.lobby.add_ai"), b -> send(A_AI, slot, 1)).bounds(rowsX + 112 + 62, y, 30, 20).build();
                    ai.active = !locked() && !view();
                    ai.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.lobby.add_ai_tip")));
                    addRenderableWidget(ai);
                }
                continue;
            }
            if (ClientMatch.isAi(i)) {                                                      // ô người chơi máy: chỉ chủ phòng chỉnh
                int ax = rowsX + 112;
                boolean can = ClientMatch.host && !locked() && !view();
                Button civ = Button.builder(civName(ClientMatch.civ[i]), b -> civPopupSlot = civPopupSlot == slot ? -1 : slot).bounds(ax, y, 72, 20).build();
                Button col = Button.builder(Component.literal(" "), b -> send(A_AI_COLOR, slot, nextColor(slot))).bounds(ax + 74, y, 22, 20).build();
                Button team = Button.builder(teamName(ClientMatch.team[i]), b -> send(A_AI_TEAM, slot, (ClientMatch.team[slot] + 1) % 9)).bounds(ax + 98, y, 30, 20).build();
                Button lvl = Button.builder(Component.translatable("gui.aoe2.lobby.ai." + ClientMatch.ai[i]), b -> send(A_AI, slot, (ClientMatch.ai[slot] + 1) % 3)).bounds(ax + 130, y, 56, 20).build();
                Button del = Button.builder(Component.literal("x"), b -> send(A_AI, slot, -1)).bounds(ax + 188, y, 16, 20).build();
                civ.active = col.active = team.active = lvl.active = del.active = can;
                lvl.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.lobby.ai_level_tip")));
                del.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.lobby.remove_ai")));
                addRenderableWidget(civ);
                addRenderableWidget(col);
                addRenderableWidget(team);
                addRenderableWidget(lvl);
                addRenderableWidget(del);
                continue;
            }
            int cx = rowsX + 112;
            Button civ = Button.builder(civName(ClientMatch.civ[i]), b -> civPopupSlot = civPopupSlot == slot ? -1 : slot).bounds(cx, y, 72, 20).build();         // bấm: mở danh sách civ
            Button col = Button.builder(Component.literal(" "), b -> send(A_COLOR, 0, nextColor(slot))).bounds(cx + 74, y, 22, 20).build();
            Button team = Button.builder(teamName(ClientMatch.team[i]), b -> send(A_TEAM, 0, (ClientMatch.team[slot] + 1) % 9)).bounds(cx + 98, y, 30, 20).build();
            Button rdy = Button.builder(Component.translatable(ClientMatch.ready[i] ? "gui.aoe2.lobby.ready" : "gui.aoe2.lobby.not_ready"),
                    b -> send(A_READY, 0, 0)).bounds(cx + 130, y, 56, 20).build();
            civ.active = col.active = team.active = rdy.active = mine && !locked() && !view();
            col.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.lobby.color_tip")));
            team.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.lobby.team_tip")));
            addRenderableWidget(civ);
            addRenderableWidget(col);
            addRenderableWidget(team);
            addRenderableWidget(rdy);
            if (mine) {
                Button leave = Button.builder(Component.literal("x"), b -> send(A_LEAVE, 0, 0)).bounds(cx + 188, y, 16, 20).build();
                leave.active = !locked() && !view();
                leave.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.lobby.leave")));
                addRenderableWidget(leave);
            }
        }

        // ---- cài đặt (chủ phòng bấm để đổi, người khác chỉ xem)
        settingsY = top + settingsOff;
        int sw = (panelW - 16 - (setCols - 1) * 4) / setCols;
        for (int s = 0; s < 9; s++) {
            final int id = s;
            int sx = left + 8 + (s % setCols) * (sw + 4), sy = settingsY + (s / setCols) * setRowH;
            Button b = Button.builder(settingLabel(s), x -> send(A_SETTING, id, nextSetting(id))).bounds(sx, sy, sw, 20).build();
            b.active = ClientMatch.host && !locked() && !view() && id != ClientMatch.S_STYLE && (id != ClientMatch.S_BORDER || ClientMatch.state == 0);
            addRenderableWidget(b);
        }

        // ---- mở cho bạn bè: chỉ hiện ở máy đang chạy thế giới (chủ phòng chơi đơn rồi Open to LAN; e4mc / Essential... gắn vào bước này)
        lanY = settingsY + ((9) / setCols) * setRowH;
        var sp = minecraft.getSingleplayerServer();
        if (sp != null) {
            boolean open = sp.isPublished();
            int lx = left + 8 + (9 % setCols) * (sw + 4);
            Button lan = Button.builder(Component.translatable(open ? "gui.aoe2.lobby.lan_open" : "gui.aoe2.lobby.lan", sp.getPort()), b -> {
                ClientMatch.reopenLobbyAfterLan = true;
                minecraft.setScreen(new net.minecraft.client.gui.screens.ShareToLanScreen(this));
            }).bounds(lx, lanY, sw, 20).build();
            lan.active = !open;
            lan.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.lobby.lan_tip")));
            addRenderableWidget(lan);
        }

        // ---- nút cuối
        int by = top + panelH - 26;
        if (ClientMatch.host && !view()) {
            if (locked()) {
                addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.lobby.cancel"), b -> send(A_CANCEL, 0, 0)).bounds(left + 8, by, 100, 20).build());
            } else {
                addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.lobby.random_slots"), b -> send(A_RANDOM_SLOTS, 0, 0)).bounds(left + 8, by, 96, 20).build());
                Button start = Button.builder(Component.translatable("gui.aoe2.lobby.start"), b -> send(A_START, 0, 0)).bounds(left + 108, by, 80, 20).build();
                start.active = canStart();
                start.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.lobby.start_tip")));
                addRenderableWidget(start);
                Button now = Button.builder(Component.translatable("gui.aoe2.lobby.start_now"), b -> send(A_START, 0, 1)).bounds(left + 192, by, 80, 20).build();
                now.setTooltip(Tooltip.create(Component.translatable("gui.aoe2.lobby.start_now_tip")));
                addRenderableWidget(now);
            }
        }
        if (view()) {
            addRenderableWidget(Button.builder(Component.translatable("gui.aoe2.lobby.back_to_game"), b -> onClose()).bounds(left + panelW - 128, by, 120, 20).build());
        } else {
            addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose()).bounds(left + panelW - 68, by, 60, 20).build());
        }
    }

    /** Đóng: giữa trận thì quay lại đúng màn chỉ huy cũ (camera RTS không bị thoát); ngoài ra như cũ. */
    @Override
    public void onClose() {
        if (view()) {
            ClientMatch.lobbyPeek = false;
            minecraft.setScreen(back);
            return;
        }
        super.onClose();
    }

    /** Chat từ phòng chờ: đóng chat thì quay lại đúng bảng phòng chờ. Bỏ ký tự của chính phím mở chat lọt vào ô nhập. */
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

    private boolean canStart() {
        int seated = 0, ready = 0;
        for (int i = 0; i < slots(); i++) {
            if (!ClientMatch.taken[i] || !ClientMatch.online[i]) continue;
            seated++;
            if (ClientMatch.ready[i]) ready++;
        }
        return seated >= 2 && ready == seated;
    }

    private static final int SPEC = -2, NONE = -99;           // SPEC = Spectator (MatchData.SPECTATOR); NONE = không trúng mục nào

    private static Component civName(int c) {
        if (c == SPEC) return Component.translatable("gui.aoe2.lobby.spectator");
        return c < 0 || c >= Civ.values().length ? Component.translatable("gui.aoe2.lobby.random")
                : Component.translatable("civ.aoe2." + Civ.values()[c].id);
    }

    /** Danh sách chọn civ: mục 0 = Random (-1), các mục sau là từng civ. Trả về {x, y} góc trên trái của danh sách. */
    private int[] civPopupPos() {
        int n = Civ.values().length + 2, h = n * POP_ROW + 4;
        int x = rowsX + 112, y = top + 24 + civPopupSlot * rowH + 20;
        if (y + h > height - 4) y = Math.max(4, top + 24 + civPopupSlot * rowH - h);      // hết chỗ phía dưới: mở lên trên
        return new int[]{x, y};
    }

    private int civPopupIndexAt(double mx, double my) {
        if (civPopupSlot < 0) return NONE;
        int[] p = civPopupPos();
        int n = Civ.values().length + 2;
        if (mx < p[0] || mx >= p[0] + POP_W || my < p[1] + 2 || my >= p[1] + 2 + n * POP_ROW) return NONE;
        int k = (int) ((my - p[1] - 2) / POP_ROW) - 1;                                    // -1 = Random, cuối danh sách = Spectator
        return k == Civ.values().length ? SPEC : k;
    }

    private void renderCivPopup(GuiGraphics g, int mx, int my) {
        if (civPopupSlot < 0) return;
        int[] p = civPopupPos();
        int n = Civ.values().length + 2, h = n * POP_ROW + 4;
        int hover = civPopupIndexAt(mx, my), cur = ClientMatch.civ[civPopupSlot];
        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, 400.0F);                                           // phủ lên mọi nút
        g.fill(p[0], p[1], p[0] + POP_W, p[1] + h, 0xF0140C06);
        g.renderOutline(p[0], p[1], POP_W, h, 0xFFE9C46A);
        for (int row = -1; row <= Civ.values().length; row++) {
            int k = row == Civ.values().length ? SPEC : row;
            int ry = p[1] + 2 + (row + 1) * POP_ROW;
            if (k == hover) g.fill(p[0] + 1, ry, p[0] + POP_W - 1, ry + POP_ROW, 0xFF5A4424);
            else if (k == cur) g.fill(p[0] + 1, ry, p[0] + POP_W - 1, ry + POP_ROW, 0xFF2E3A18);
            if (k >= 0) g.blit(new ResourceLocation("aoe2", "textures/gui/civ/" + Civ.values()[k].id + ".png"), p[0] + 3, ry + 2, 10, 10, 0, 0, 32, 32, 32, 32);
            g.drawString(font, civName(k), p[0] + 16, ry + 3, k == cur ? 0xFF7CFC00 : 0xFFFFFFFF, false);
        }
        g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (civPopupSlot >= 0) {                                                            // danh sách đang mở: chỉ xử lý nó
            int idx = civPopupIndexAt(mx, my);
            if (idx != NONE && button == 0 && ClientMatch.mySlot == civPopupSlot && !locked()) send(A_CIV, 0, idx);
            else if (idx != NONE && idx != SPEC && button == 0 && ClientMatch.isAi(civPopupSlot) && ClientMatch.host && !locked()) send(A_AI_CIV, civPopupSlot, idx);
            civPopupSlot = -1;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (civPopupSlot >= 0 && key == 256) { civPopupSlot = -1; return true; }          // Esc: đóng danh sách trước
        if (civPopupSlot < 0 && (minecraft.options.keyChat.matches(key, scan) || minecraft.options.keyCommand.matches(key, scan))) {
            minecraft.setScreen(new LobbyChatScreen(minecraft.options.keyCommand.matches(key, scan) ? "/" : "", this));      // v440: chat ngay trong phòng chờ
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    private static Component teamName(int t) { return Component.literal(t == 0 ? "-" : "T" + t); }

    /** Màu kế tiếp chưa ai dùng. */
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

    private static final int[] SETTING_MAX = {2, 3, 4, 1, 1, 1, 1, 1, 1};
    private static final int[] RES = {200, 500, 1000};
    private static final int[] POP = {75, 100, 125, 150, 200};

    private static int nextSetting(int id) { return (ClientMatch.setting(id) + 1) % (SETTING_MAX[id] + 1); }

    private static Component settingLabel(int id) {
        int v = ClientMatch.setting(id);
        Component value = switch (id) {
            case 0 -> Component.literal(String.valueOf(RES[Math.min(v, 2)]));
            case 1 -> Component.translatable("age.aoe2." + Age.byOrdinal(v).key);
            case 2 -> Component.literal(String.valueOf(POP[Math.min(v, 4)]));
            case 7 -> Component.translatable("style.aoe2.rts");      // v507: chỉ còn RTS, không đổi được
            default -> Component.translatable(v != 0 ? "gui.aoe2.lobby.on" : "gui.aoe2.lobby.off");
        };
        return Component.translatable("gui.aoe2.lobby.setting." + id, value);
    }

    // ---- bản đồ xem trước
    private void ensureTexture() {
        if (ClientMatch.size <= 0) { releaseTexture(); return; }       // Custom map: không có bố cục xem trước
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

    private void releaseTexture() {
        if (textureLoc != null) minecraft.getTextureManager().release(textureLoc);
        texture = null;
        textureLoc = null;
    }

    @Override
    public void removed() { releaseTexture(); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.fill(left, top, left + panelW, top + panelH, 0xE0201A14);
        g.renderOutline(left, top, panelW, panelH, 0xFF8A6A3A);
        g.drawString(font, title, left + 8, top + 8, 0xFFE9C46A, false);
        Component role = Component.translatable(ClientMatch.host ? "gui.aoe2.lobby.you_host" : "gui.aoe2.lobby.you_guest");
        g.drawString(font, role, left + panelW - 8 - font.width(role), top + 8, 0xFFC9B79C, false);

        for (int i = 0; i < slots(); i++) {
            int y = top + 24 + i * rowH;
            g.drawString(font, "#" + (i + 1), rowsX, y + 6, 0xFFE9C46A, false);
            if (ClientMatch.taken[i]) {
                String n = ClientMatch.names[i];
                if (font.width(n) > 84) n = font.plainSubstrByWidth(n, 80) + "…";
                int col = ClientMatch.online[i] ? 0xFFFFFFFF : 0xFF808080;
                g.drawString(font, n, rowsX + 18, y + 6, ClientMatch.mySlot == i ? 0xFF7CFC00 : col, false);
                int c = ClientMatch.color[i];
                int rgb = c >= 0 && c < PlayerColor.values().length ? PlayerColor.values()[c].rgb : 0x808080;
                g.fill(rowsX + 112 + 74 + 4, y + 4, rowsX + 112 + 74 + 18, y + 16, 0xFF000000 | rgb);   // ô màu trên nút
            } else {
                g.drawString(font, Component.translatable("gui.aoe2.lobby.open"), rowsX + 18, y + 6, 0xFF808080, false);
            }
        }
        super.render(g, mx, my, pt);
        for (int i = 0; i < slots(); i++) {                       // vẽ lại ô màu lên trên nút (nút vẽ sau phủ mất)
            if (!ClientMatch.taken[i]) continue;
            int y = top + 24 + i * rowH, c = ClientMatch.color[i];
            int rgb = c >= 0 && c < PlayerColor.values().length ? PlayerColor.values()[c].rgb : 0x808080;
            g.fill(rowsX + 112 + 74 + 5, y + 5, rowsX + 112 + 74 + 17, y + 15, 0xFF000000 | rgb);
        }

        if (showPreview && textureLoc != null) {
            g.blit(textureLoc, previewX, previewY, 0, 0, PREVIEW, PREVIEW, PREVIEW, PREVIEW);
            g.renderOutline(previewX - 1, previewY - 1, PREVIEW + 2, PREVIEW + 2, 0xFF8A6A3A);
            ArabiaLayout l = new ArabiaLayout(ClientMatch.size, ClientMatch.players);
            for (int i = 0; i < Math.min(slots(), l.players); i++) {
                int cx = previewX + ArabiaMapPreview.markerX(l, i, PREVIEW), cy = previewY + ArabiaMapPreview.markerY(l, i, PREVIEW);
                int c = ClientMatch.taken[i] && ClientMatch.color[i] >= 0 ? PlayerColor.values()[ClientMatch.color[i]].rgb : 0xF4F4F4;
                g.fill(cx - 6, cy - 6, cx + 7, cy + 7, 0xFF202020);
                g.fill(cx - 5, cy - 5, cx + 6, cy + 6, 0xFF000000 | c);
                String s = String.valueOf(i + 1);
                g.drawString(font, s, cx - font.width(s) / 2 + 1, cy - 3, 0xFF000000, false);
            }
        }
        g.drawString(font, Component.translatable("gui.aoe2.lobby.settings"), left + 8, settingsY - 11, 0xFFE9C46A, false);
        if (locked()) {
            Component c = Component.translatable("gui.aoe2.lobby.starting");
            g.drawCenteredString(font, c, width / 2, top + 8, 0xFFFFD42A);
        } else if (view()) {
            g.drawString(font, Component.translatable("gui.aoe2.lobby.in_match"), left + 8, top + panelH - 20, 0xFF9CD08A, false);
        } else if (!ClientMatch.host) {
            g.drawString(font, Component.translatable("gui.aoe2.lobby.wait_host"), left + 8, top + panelH - 20, 0xFFC9B79C, false);
        }
        renderCivPopup(g, mx, my);
    }
}

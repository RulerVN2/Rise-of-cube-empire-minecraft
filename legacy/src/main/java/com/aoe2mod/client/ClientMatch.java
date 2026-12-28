package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client copy of the lobby / match state (server sends it with ModNetwork.SyncMatch). */
public final class ClientMatch {
    public static final int S_RES = 0, S_AGE = 1, S_POP = 2, S_CHEATS = 3, S_FOG = 4, S_LOCK = 5, S_REVEAL = 6, S_STYLE = 7, S_BORDER = 8;

    public static boolean known;
    public static int state = 1, countdown, mySlot = -1, size = 512, players = 2, generation = -1;
    public static boolean host;
    /** Custom map: starting Town Center not placed yet (CommandScreen enters Town Center placement by itself). */
    public static boolean pendingTc;
    /** Just opened the Open to LAN screen from the lobby: reopen the lobby after closing. */
    public static boolean reopenLobbyAfterLan;
    /** v440: the player is viewing the lobby MID-MATCH (command block button top right); the match keeps running, the panel is view + chat only. */
    public static boolean lobbyPeek;
    public static long seed;
    public static int[] settings = new int[0];
    public static String[] names = new String[0];
    public static int[] civ = new int[0], color = new int[0], team = new int[0], tcs = new int[0];
    public static boolean[] taken = new boolean[0], ready = new boolean[0], online = new boolean[0];
    /** AI player per slot: -1 none, 0 Easy, 1 Medium, 2 Hard. */
    public static int[] ai = new int[0];
    /** v690: RoN map starting points (slot, x, z repeated) for clicking in the world. */
    public static int[] starts = new int[0];

    public static boolean isAi(int i) { return i >= 0 && i < ai.length && ai[i] >= 0; }

    private ClientMatch() {}

    public static void setPendingTc(boolean v) {
        pendingTc = v;
        if (!v) RtsPlacement.stop();
    }

    public static boolean inLobby() { return known && state == 0; }

    /** Open the lobby in mid-match view mode; closing returns to screen {@code back} (the RTS command screen). */
    public static void openLobbyPeek(net.minecraft.client.gui.screens.Screen back) {
        if (!known || inLobby()) return;
        lobbyPeek = true;
        Minecraft.getInstance().setScreen(new LobbyScreen(back));
    }

    // v945: preview background image for Custom maps sent by the server (2 blocks / pixel), drawn under the real chunks
    private static int fillX0, fillZ0, fillSpan, fillPx;
    private static byte[] fill;

    public static void setFill(int x0, int z0, int span, int px, byte[] rgb) {
        if (px <= 0 || rgb.length < px * px * 3) { fill = null; return; }
        fillX0 = x0; fillZ0 = z0; fillSpan = span; fillPx = px; fill = rgb;
    }

    /** RGB of the background image at world coordinates, or -1 if none / outside. */
    public static int fillColor(int wx, int wz) {
        byte[] f = fill;
        if (f == null) return -1;
        int ix = (int) ((long) (wx - fillX0) * fillPx / fillSpan), iz = (int) ((long) (wz - fillZ0) * fillPx / fillSpan);
        if (wx < fillX0 || wz < fillZ0 || ix >= fillPx || iz >= fillPx) return -1;
        int o = (iz * fillPx + ix) * 3;
        return ((f[o] & 255) << 16) | ((f[o + 1] & 255) << 8) | (f[o + 2] & 255);
    }

    /** v943: the lobby is in Sandbox mode (everything unlocked). */
    public static boolean sandbox() { return known && setting(com.aoe2mod.game.MatchData.S_SANDBOX) != 0; }

    public static int setting(int id) { return id < settings.length ? settings[id] : 0; }

    /** Fog of war: can be turned off in the lobby (always on outside the Arabia map). */
    /** Whether the map border effect shows (lobby setting + client option hideBorderEffect). */
    public static boolean borderEffectOn() {
        if (com.aoe2mod.ClientConfig.HIDE_BORDER_EFFECT.get()) return false;
        return !known || settings.length <= S_BORDER || settings[S_BORDER] != 0;
    }

    public static boolean fogOn() { return !known || settings.length <= S_FOG || settings[S_FOG] != 0; }

    public static void apply(ModNetwork.SyncMatch m) {
        boolean wasLobby = inLobby();
        boolean firstSync = !known;                                                        // v693: the first sync packet after entering the world
        if (m.state() == 0) lobbyPeek = false;                                              // new match / really back to the lobby: leave view mode
        if (generation >= 0 && m.generation() != generation) Minimap.resetExplored();     // /aoe2 newgame: forget the map explored in the previous match
        known = true;
        state = m.state(); countdown = m.countdown(); host = m.host(); mySlot = m.mySlot();
        size = m.size(); players = m.players(); seed = m.seed(); settings = m.settings();
        names = m.names(); civ = m.civ(); color = m.color(); team = m.team();
        taken = m.taken(); ready = m.ready(); online = m.online(); tcs = m.tcs(); generation = m.generation(); ai = m.ai();
        Minecraft mc = Minecraft.getInstance();
        if (inLobby()) {
            if (m.open()) {
                if (RtsCamera.active) RtsCamera.exit();
                mc.setScreen(new LobbyScreen());
            } else if (mc.screen instanceof LobbyScreen ls) {
                ls.refresh();
            }
        } else {
            if (mc.screen instanceof LobbyScreen ls) {
                if (lobbyPeek) ls.refresh();                                                    // v440: viewing the lobby mid-match: keep as is, only update numbers
                else mc.setScreen(null);
            }
            if (wasLobby) RtsCamera.resetAuto();                                            // just started: enter the RTS camera as usual
            if (firstSync && state == 1 && mySlot >= 0) {                                   // v693: re-entering a running world (old save): enter the RTS camera by itself, no G press
                org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] rejoined a running match (slot {}): opening the RTS camera", Aoe2Mod.BUILD, mySlot);
                com.aoe2mod.play.PlayStyle.client = com.aoe2mod.play.PlayStyle.RTS;
                RtsCamera.resetAuto();
                if (mc.player != null && mc.screen == null) mc.setScreen(new CommandScreen());
            }
            // In a match: take the play style straight from the lobby settings (don't wait for a separate SyncPlayStyle packet, avoiding packet order issues at match start)
            if (state == 1 && settings.length > S_STYLE) {
                com.aoe2mod.play.PlayStyle want = com.aoe2mod.play.PlayStyle.RTS;
                if (com.aoe2mod.play.PlayStyle.client != want) {
                    org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] play style fixed from room settings: {} -> {}", Aoe2Mod.BUILD, com.aoe2mod.play.PlayStyle.client, want);
                    com.aoe2mod.play.PlayStyle.client = want;
                    RtsCamera.resetAuto();
                }
            }
            if (wasLobby && state == 1 && com.aoe2mod.play.PlayStyle.client == com.aoe2mod.play.PlayStyle.RTS && mc.player != null) {     // v287: enter the RTS camera straight from here, not depending on RtsCamera's tick loop
                org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] match started: opening the RTS command screen directly (screen={})", Aoe2Mod.BUILD, mc.screen);
                mc.setScreen(new CommandScreen());
            }
        }
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class Events {
        @SubscribeEvent
        public static void onClientTick(net.minecraftforge.event.TickEvent.ClientTickEvent event) {
            if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.tutorialStep != net.minecraft.client.tutorial.TutorialSteps.NONE) {      // v320: turn off Minecraft's "Find a tree / Punch it" tutorial
                mc.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
                mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
                mc.options.save();
            }
            if (!reopenLobbyAfterLan) return;
            if (mc.screen instanceof net.minecraft.client.gui.screens.ShareToLanScreen) return;
            reopenLobbyAfterLan = false;
            if (mc.screen == null && inLobby()) mc.setScreen(new LobbyScreen());          // after Open to LAN: back to the lobby
        }

        /** v690 (like RoN): in the RoN-map lobby, click a starting point's light beam to sit in that slot. */
        @SubscribeEvent
        public static void onClick(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
            Minecraft mc = Minecraft.getInstance();
            if (starts.length == 0 || !inLobby() || mc.screen != null || mc.player == null || !(event.isAttack() || event.isUseItem())) return;
            net.minecraft.world.phys.Vec3 eye = mc.player.getEyePosition(), dir = mc.player.getLookAngle();
            int best = -1;
            double bd = 6.0D;
            for (int i = 0; i + 2 < starts.length; i += 3) {
                double px = starts[i + 1] + 0.5D - eye.x, pz = starts[i + 2] + 0.5D - eye.z;
                double hl = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
                if (hl < 1.0E-4D) continue;
                double t = (px * dir.x + pz * dir.z) / hl;                      // distance along the view direction on the horizontal plane
                if (t <= 0.0D) continue;
                double off = Math.abs(px * dir.z - pz * dir.x) / hl;           // sideways offset from the ray
                double dy = Math.abs(eye.y + dir.y / hl * t - eye.y);
                double dist = off * (1.0D + t / 200.0D);                       // farther allows more offset
                if (dist < bd && eye.y + dir.y / hl * t > -64.0D) { bd = dist; best = starts[i]; }
            }
            if (best < 0) return;
            event.setCanceled(true);
            event.setSwingHand(false);
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.LobbyAction(com.aoe2mod.game.MatchControl.A_SIT, best, 0));
            mc.player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.aoe2.lobby.pick_start", best + 1), true);
        }

        @SubscribeEvent
        public static void onLogout(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
            known = false;
            lobbyPeek = false;
            pendingTc = false;
            state = 1;
            generation = -1;
            settings = new int[0];
            tcs = new int[0];
            starts = new int[0];
        }
    }
}

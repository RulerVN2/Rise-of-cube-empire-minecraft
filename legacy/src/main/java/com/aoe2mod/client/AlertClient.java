package com.aoe2mod.client;

import com.aoe2mod.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Báo bị tấn công (client): phát tù và, thông báo, và giữ các điểm nhấp nháy đỏ cho minimap (6 giây). */
public final class AlertClient {
    private static final long LIFE_MS = 6000L;
    private record Ping(double x, double z, long at) {}
    private static final List<Ping> PINGS = new ArrayList<>();

    private AlertClient() {}

    // v815: RoN AttackWarning rules: warn only when the attack is off-screen (farther than 2x the view), 15 s cooldown, a flickering
    // "Go to alert" button for 30 s (left click = move the camera there, right click = ignore for 30 s); the position keeps updating.
    private static final long WARN_CD_MS = 15000L, WARN_LIFE_MS = 30000L;
    private static long cdUntil, warnUntil;
    private static double lastX = Double.NaN, lastZ;

    public static void alert(float x, float z) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        synchronized (PINGS) {
            PINGS.removeIf(p -> now - p.at > LIFE_MS);
            PINGS.add(new Ping(x, z, now));
        }
        if (!Double.isNaN(lastX)) { lastX = x; lastZ = z; }
        if (onScreen(x, z) || now < cdUntil) return;
        lastX = x; lastZ = z;
        cdUntil = now + WARN_CD_MS;
        warnUntil = now + WARN_LIFE_MS;
        mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.ALERT.get(), 1.0F, 0.6F));
        if (mc.player != null) mc.player.displayClientMessage(Component.translatable("message.aoe2.alert.attacked"), true);
    }

    /** Pure rule (also used by tests): an attack is "on screen" when within 2x the camera's half view of the focus point. */
    public static boolean onScreenRule(double fx, double fz, double halfView, double x, double z) {
        double r = halfView * 2.0D, dx = x - fx, dz = z - fz;
        return dx * dx + dz * dz <= r * r;
    }

    private static boolean onScreen(double x, double z) {
        return RtsCamera.active && onScreenRule(RtsCamera.focusX(), RtsCamera.focusZ(), RtsCamera.orthoHalfH(), x, z);
    }

    /** The "Go to alert" button is shown (flickers every 0.5 s while shown). */
    public static boolean buttonShown() { return !Double.isNaN(lastX) && System.currentTimeMillis() < warnUntil; }
    public static boolean buttonLit() { return (System.currentTimeMillis() / 500L) % 2L == 0L; }

    public static void goTo() {
        if (!buttonShown()) return;
        RtsCamera.focusOn(lastX, lastZ);
        cdUntil = System.currentTimeMillis() + WARN_CD_MS;
        lastX = Double.NaN;
    }

    public static void ignore() {
        cdUntil = System.currentTimeMillis() + WARN_CD_MS * 2;
        lastX = Double.NaN;
    }

    /** v815: RoN dawn / dusk: centre message + rooster (dawn, 0.9 volume) or wolf howl (dusk). */
    public static void dayNight(boolean dawn) {
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().play(SimpleSoundInstance.forUI((dawn ? ModSounds.DAWN_ROOSTER : ModSounds.DUSK_WOLF).get(), 1.0F, dawn ? 0.9F : 1.0F));
        if (mc.player != null) mc.player.displayClientMessage(Component.translatable(dawn ? "message.aoe2.dawn" : "message.aoe2.dusk"), true);
    }

    /** Âm thắng / thua (âm UI, nghe rõ dù camera ở xa). */
    public static void resultSound(boolean win) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI((win ? ModSounds.VICTORY : ModSounds.DEFEAT).get(), 1.0F, 0.7F));
    }

    /** Hình vuông thu nhỏ: {x, z, t} với t 0..1 (0 = to nhất, 1 = nhỏ nhất), lặp mỗi 1 giây trong suốt thời gian báo. */
    public static List<double[]> rings() {
        List<double[]> out = new ArrayList<>();
        long now = System.currentTimeMillis();
        synchronized (PINGS) {
            PINGS.removeIf(p -> now - p.at > LIFE_MS);
            for (Ping p : PINGS) out.add(new double[]{p.x, p.z, ((now - p.at) % 1000L) / 1000.0});
        }
        return out;
    }

    /** true ở pha "sáng" của nhấp nháy khi còn báo động (dùng để tô đỏ viền minimap). */
    public static boolean flashing() {
        long now = System.currentTimeMillis();
        if ((now / 300L) % 2L != 0L) return false;
        synchronized (PINGS) {
            for (Ping p : PINGS) if (now - p.at <= LIFE_MS) return true;
        }
        return false;
    }

    /** Các điểm đang nhấp nháy {x, z} (trả danh sách rỗng ở pha "tắt" của nhấp nháy). */
    public static List<double[]> active() {
        List<double[]> out = new ArrayList<>();
        long now = System.currentTimeMillis();
        if ((now / 300L) % 2L != 0L) return out;
        synchronized (PINGS) {
            PINGS.removeIf(p -> now - p.at > LIFE_MS);
            for (Ping p : PINGS) out.add(new double[]{p.x, p.z});
        }
        return out;
    }
}

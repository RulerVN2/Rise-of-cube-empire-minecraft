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

    public static void alert(float x, float z) {
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.ALERT.get(), 1.0F, 0.6F));
        if (mc.player != null) mc.player.displayClientMessage(Component.translatable("message.aoe2.alert.attacked"), true);
        synchronized (PINGS) {
            PINGS.removeIf(p -> System.currentTimeMillis() - p.at > LIFE_MS);
            PINGS.add(new Ping(x, z, System.currentTimeMillis()));
        }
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

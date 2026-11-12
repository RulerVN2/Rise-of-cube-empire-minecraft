package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * v353: tải sẵn CẢ MAP khi chơi bằng camera RTS (như Reign of Nether khuyến nghị view-distance 25).
 * Server nội bộ (chơi một mình / mở LAN) lấy khoảng nhìn và khoảng mô phỏng từ tuỳ chọn của client mỗi tick,
 * nên chỉ cần nâng hai tuỳ chọn này tới mức phủ hết biên map từ bất kỳ chỗ nào người chơi đứng:
 *  - chunk của cả map nằm sẵn ở client => hết màn hình trống / "Loading terrain..." khi camera nhảy xa (minimap, Scout);
 *  - khoảng mô phỏng phủ cả map => quân, ruộng, dân làng ở xa người chơi vẫn chạy bình thường.
 * Giá trị gốc của người chơi được trả lại khi thoát khỏi thế giới. Không động tới tệp options.txt ngoài việc game tự lưu.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
public final class MapPreload {
    private static final Logger LOG = LoggerFactory.getLogger("aoe2");
    private static Integer origView, origSim;

    private MapPreload() {}

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !RtsCamera.active) return;
        if (mc.player.tickCount % 20 != 0) return;
        if (!com.aoe2mod.ClientConfig.MAP_PRELOAD.get()) {                    // tắt trong Settings: trả lại khoảng nhìn gốc
            if (origView != null) { mc.options.renderDistance().set(origView); origView = null; }
            if (origSim != null) { mc.options.simulationDistance().set(origSim); origSim = null; }
            return;
        }
        double size = mc.level.getWorldBorder().getSize();
        if (size > 2000.0D) return;                                          // biên thế giới thường (không phải map trận): thôi
        int need = Math.min(com.aoe2mod.ClientConfig.PRELOAD_CAP.get(), Mth.clamp((int) Math.ceil(size / 16.0D) + 2, 12, 32));     // người chơi có thể đứng ở góc: phủ cả cạnh map + 2 chunk dư
        var view = mc.options.renderDistance();
        if (view.get() < need) {
            if (origView == null) origView = view.get();
            view.set(need);
            LOG.info("[aoe2 {}] map preload: view distance {} -> {} (map {} blocks)", Aoe2Mod.BUILD, origView, view.get(), (int) size);
        }
        var sim = mc.options.simulationDistance();
        if (sim.get() < need) {
            if (origSim == null) origSim = sim.get();
            sim.set(need);
            LOG.info("[aoe2 {}] map preload: simulation distance {} -> {}", Aoe2Mod.BUILD, origSim, sim.get());
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        Minecraft mc = Minecraft.getInstance();
        if (origView != null) { mc.options.renderDistance().set(origView); origView = null; }
        if (origSim != null) { mc.options.simulationDistance().set(origSim); origSim = null; }
    }
}

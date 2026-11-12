package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Gắn AoE2 vào màn hình "Create New World": nút "Age of Empires II..." ở góc trên trái và tự mở menu khi chọn mục AoE2 ở World Type.
 * Các map thật (aoe2:arabia_*) nằm ở danh sách phụ của World Type nên menu tra ra từ getAltPresetList.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class Aoe2CreateHooks {
    private static final String MENU_ID = "age_of_empires";
    private static final Set<WorldCreationUiState> HOOKED = Collections.newSetFromMap(new WeakHashMap<>());

    private Aoe2CreateHooks() {}

    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof CreateWorldScreen screen)) return;
        WorldCreationUiState state = screen.getUiState();
        Button[] holder = new Button[1];
        // Nằm dưới thanh tab Game/World/More (cao 24px, căn giữa) và trong lề trái của cột nội dung (rộng ~210px), thu hẹp khi cửa sổ nhỏ
        int bw = Math.max(54, Math.min(150, (screen.width - 210) / 2 - 10));
        holder[0] = Button.builder(Aoe2WorldScreen.buttonLabel(state), b ->
                        Minecraft.getInstance().setScreen(new Aoe2WorldScreen(screen, () -> holder[0].setMessage(Aoe2WorldScreen.buttonLabel(state)))))
                .bounds(6, 30, bw, 20).build();
        event.addListener(holder[0]);
        if (HOOKED.add(state)) {
            boolean[] wasMenu = {isMenuEntry(state)};
            state.addListener(s -> {
                boolean menu = isMenuEntry(s);
                boolean open = menu && !wasMenu[0];
                wasMenu[0] = menu;
                if (open) Minecraft.getInstance().tell(() ->
                        Minecraft.getInstance().setScreen(new Aoe2WorldScreen(screen, () -> {})));
            });
        }
    }

    private static boolean is(WorldCreationUiState.WorldTypeEntry e, ResourceLocation id) {
        return e != null && e.preset() != null && e.preset().is(id);
    }

    public static boolean isMenuEntry(WorldCreationUiState s) {
        return is(s.getWorldType(), new ResourceLocation(Aoe2Mod.MODID, MENU_ID));
    }

    /** Map AoE2 đang chọn ở màn hình tạo thế giới (null nếu không phải map AoE2). */
    public static Aoe2WorldScreen.MapDef currentMap(WorldCreationUiState s) {
        for (Aoe2WorldScreen.MapDef m : Aoe2WorldScreen.MAPS) {
            if (is(s.getWorldType(), new ResourceLocation(Aoe2Mod.MODID, m.id()))) return m;
        }
        return null;
    }

    private static WorldCreationUiState.WorldTypeEntry find(WorldCreationUiState s, ResourceLocation id) {
        List<WorldCreationUiState.WorldTypeEntry> all = new ArrayList<>(s.getNormalPresetList());
        all.addAll(s.getAltPresetList());
        for (WorldCreationUiState.WorldTypeEntry e : all) if (is(e, id)) return e;
        return null;
    }

    public static void setMap(WorldCreationUiState s, String id) {
        WorldCreationUiState.WorldTypeEntry e = find(s, new ResourceLocation(Aoe2Mod.MODID, id));
        if (e != null) s.setWorldType(e);
    }

    public static void setNormal(WorldCreationUiState s) {
        WorldCreationUiState.WorldTypeEntry e = find(s, new ResourceLocation("minecraft", "normal"));
        if (e != null) s.setWorldType(e);
    }
}

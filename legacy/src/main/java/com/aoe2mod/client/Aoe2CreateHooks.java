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
 * Hooks AoE2 into the "Create New World" screen: an "Age of Empires II..." button top left, and opens the menu when an AoE2 World Type entry is picked.
 * The real maps (aoe2:arabia_*) are in the World Type's secondary list, so the menu looks them up through getAltPresetList.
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
        // Sits below the Game/World/More tab bar (24px high, centred) and in the left margin of the content column (~210px wide), narrowing on small windows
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

    /** The AoE2 map selected on the world creation screen (null if not an AoE2 map). */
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

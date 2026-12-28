package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.network.ModNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** The K key opens the civilization picker (changeable in Controls). */
public final class CivKeys {
    public static final KeyMapping OPEN_CIV_MENU = new KeyMapping("key.aoe2.civ_menu",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.aoe2");

    public static final KeyMapping OPEN_UNIT_MENU = new KeyMapping("key.aoe2.unit_menu",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.aoe2");

    public static final KeyMapping OPEN_COMMAND_MODE = new KeyMapping("key.aoe2.command_mode",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.aoe2");

    public static final KeyMapping OPEN_DIPLOMACY = new KeyMapping("key.aoe2.diplomacy",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, "key.categories.aoe2");

    /** v748: F9 (like RoN) toggles the lobby: before the match reopens the lobby, during the match views the map + players + chat. */
    public static final KeyMapping OPEN_LOBBY = new KeyMapping("key.aoe2.lobby",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F9, "key.categories.aoe2");

    /** v950: F10 opens the Sandbox panel (only when the lobby enables Sandbox mode). */
    public static final KeyMapping OPEN_SANDBOX = new KeyMapping("key.aoe2.sandbox",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F10, "key.categories.aoe2");

    private CivKeys() {}

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBus {
        @SubscribeEvent
        public static void onRegister(RegisterKeyMappingsEvent event) {
            event.register(OPEN_CIV_MENU);
            event.register(OPEN_UNIT_MENU);
            event.register(OPEN_COMMAND_MODE);
            event.register(OPEN_DIPLOMACY);
            event.register(OPEN_LOBBY);
            event.register(OPEN_SANDBOX);
        }
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class ForgeBus {
        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            while (OPEN_CIV_MENU.consumeClick()) {
                if (Minecraft.getInstance().player != null) {
                    ModNetwork.CHANNEL.sendToServer(new ModNetwork.RequestCivScreen());
                }
            }
            while (OPEN_UNIT_MENU.consumeClick()) openLookedAtUnit();
            while (OPEN_DIPLOMACY.consumeClick()) {
                if (Minecraft.getInstance().player != null && Minecraft.getInstance().screen == null) requestDiplomacy();
            }
            while (OPEN_LOBBY.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player == null || mc.screen != null || !ClientMatch.known) continue;
                if (ClientMatch.inLobby()) mc.setScreen(new LobbyScreen());
                else ClientMatch.openLobbyPeek(null);
            }
            while (OPEN_SANDBOX.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null && mc.screen == null && ClientMatch.sandbox()) mc.setScreen(new SandboxScreen());
            }
            while (OPEN_COMMAND_MODE.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null && mc.screen == null) mc.setScreen(new CommandScreen());
            }
        }

        public static void requestDiplomacy() {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.DiplomacyAction(0, new java.util.UUID(0L, 0L), 1));
        }

        /** V key: opens the command panel of the soldier looked at (up to 30 blocks). */
        private static void openLookedAtUnit() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            net.minecraft.world.phys.Vec3 eye = mc.player.getEyePosition();
            net.minecraft.world.phys.Vec3 end = eye.add(mc.player.getLookAngle().scale(30.0D));
            var hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(mc.player, eye, end,
                    mc.player.getBoundingBox().expandTowards(mc.player.getLookAngle().scale(30.0D)).inflate(1.0D),
                    e -> e instanceof com.aoe2mod.entity.AoeUnitEntity, 30.0D * 30.0D);
            if (hit != null) {
                ModNetwork.CHANNEL.sendToServer(new ModNetwork.RequestUnitMenu(hit.getEntity().getId()));
            } else {
                mc.player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.aoe2.unit.look_at"), true);
            }
        }
    }
}

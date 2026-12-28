package com.aoe2mod.civ;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/** Save the player's civilization (persistent data, survives death / relog) and apply bonuses. */
public final class CivData {
    public static final String KEY = "aoe2_civ";
    private static final String COLOR_KEY = "aoe2_color";
    private static final String KIT_KEY = "aoe2_civ_kit";
    private static final List<String> ATTRIBUTES = List.of("max_health", "armor", "movement_speed");

    private CivData() {}

    private static CompoundTag data(Player player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG, 10)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    @Nullable
    public static Civ getCiv(Player player) {
        return Civ.byId(data(player).getString(KEY));
    }

    /** Whether the player (by chosen civ) may train / research `id`; no civ chosen means everything. */
    public static boolean allows(Player player, String id) {
        Civ civ = getCiv(player);
        return civ == null || civ.has(id);
    }

    public static PlayerColor getColor(Player player) {
        return PlayerColor.byOrdinal(data(player).getInt(COLOR_KEY));
    }

    /** v447: whether the player has been given a colour (chosen in the lobby or on joining a match); if not, the chat name keeps the default colour. */
    public static boolean hasColor(Player player) { return data(player).contains(COLOR_KEY); }

    public static void setColor(Player player, PlayerColor color) {
        data(player).putInt(COLOR_KEY, color.ordinal());
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) TeamColors.apply(sp);
    }

    /** Set the civ, apply bonuses; the first choice also gives a starter item set. */
    public static void setCiv(Player player, Civ civ) {
        CompoundTag d = data(player);
        d.putString(KEY, civ.id);
        TeamBonus.remember(player.getUUID(), civ.id);
        applyPlayerBonuses(player);
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) com.aoe2mod.tech.PlayerTechData.sync(sp);
        if (!d.getBoolean(KIT_KEY)) {
            d.putBoolean(KIT_KEY, true);
            for (Civ.KitItem k : civ.kit) {
                Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(k.item()));
                if (item == null) continue;
                ItemStack stack = new ItemStack(item, k.count());
                if (!player.getInventory().add(stack)) player.drop(stack, false);
            }
        }
    }

    public static void reset(Player player) {
        CompoundTag d = data(player);
        d.remove(KEY);
        d.remove(KIT_KEY);
        applyPlayerBonuses(player);
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) com.aoe2mod.tech.PlayerTechData.sync(sp);
    }

    /** Copy data to the new player copy (after death). */
    public static void copy(Player from, Player to) {
        CompoundTag src = data(from), dst = data(to);
        if (src.contains(KEY)) dst.putString(KEY, src.getString(KEY));
        if (src.contains(COLOR_KEY)) dst.putInt(COLOR_KEY, src.getInt(COLOR_KEY));
        if (src.contains(KIT_KEY)) dst.putBoolean(KIT_KEY, src.getBoolean(KIT_KEY));
    }

    public static void applyPlayerBonuses(Player player) {
        for (String name : ATTRIBUTES) {
            AttributeInstance inst = player.getAttribute(attribute(name));
            if (inst != null) inst.removeModifier(modifierId(name));
        }
        Civ civ = getCiv(player);
        if (civ != null) {
            for (Civ.PlayerBonus b : civ.player) {
                AttributeInstance inst = player.getAttribute(attribute(b.attribute()));
                if (inst == null) continue;
                inst.addPermanentModifier(new AttributeModifier(modifierId(b.attribute()), "aoe2 civ " + civ.id,
                        b.amount(), b.multiplier() ? AttributeModifier.Operation.MULTIPLY_BASE
                                : AttributeModifier.Operation.ADDITION));
            }
        }
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    private static Attribute attribute(String name) {
        return switch (name) {
            case "max_health" -> Attributes.MAX_HEALTH;
            case "armor" -> Attributes.ARMOR;
            default -> Attributes.MOVEMENT_SPEED;
        };
    }

    private static UUID modifierId(String name) {
        return UUID.nameUUIDFromBytes(("aoe2:civ_player_" + name).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}

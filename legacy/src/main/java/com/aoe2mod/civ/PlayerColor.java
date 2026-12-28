package com.aoe2mod.civ;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/** 8 AoE2-style player colours. */
public enum PlayerColor {
    BLUE("blue", 0x2F5FD0, ChatFormatting.BLUE),
    RED("red", 0xD03030, ChatFormatting.RED),
    GREEN("green", 0x2FA02F, ChatFormatting.DARK_GREEN),
    YELLOW("yellow", 0xE8D030, ChatFormatting.YELLOW),
    CYAN("cyan", 0x30C8D0, ChatFormatting.AQUA),
    PURPLE("purple", 0x9040C0, ChatFormatting.DARK_PURPLE),
    GRAY("gray", 0x909090, ChatFormatting.GRAY),
    ORANGE("orange", 0xE88020, ChatFormatting.GOLD);

    public final String id;
    public final int rgb;
    public final ChatFormatting chat;
    public net.minecraft.world.item.DyeColor dye() { return net.minecraft.world.item.DyeColor.byName(id, net.minecraft.world.item.DyeColor.BLUE); }

    PlayerColor(String id, int rgb, ChatFormatting chat) {
        this.id = id;
        this.rgb = rgb;
        this.chat = chat;
    }

    public String teamName() { return "aoe2_" + id; }

    public static PlayerColor byOrdinal(int i) {
        PlayerColor[] v = values();
        return v[Math.floorMod(i, v.length)];
    }

    /** Recolour "blue_*" blocks (wool, carpet, stained glass...) in building templates to this colour. */
    public BlockState recolor(BlockState state) {
        if (this == BLUE) return state;
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!key.getNamespace().equals("minecraft") || !key.getPath().startsWith("blue_")) return state;
        Block to = BuiltInRegistries.BLOCK.get(new ResourceLocation("minecraft", id + key.getPath().substring(4)));
        if (to == state.getBlock()) return state;
        BlockState out = to.defaultBlockState();
        for (Property<?> p : state.getProperties()) out = copy(state, out, p);
        return out;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> p) {
        return to.hasProperty(p) ? to.setValue(p, from.getValue(p)) : to;
    }
}

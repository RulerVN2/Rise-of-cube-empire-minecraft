package com.solegendary.reignofnether.unit.modelling.renderers;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.player.PlayerColors;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.KnightUnit;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;

/** ROCE (old mod v615): Swordman and Cavalry wear the Villager Knight armour (Annoying Villagers, GPL-3.0) in their owner's colour
 *  (blue / red / green / purple); other colours keep the plain villager + profession outfit. */
public final class RoceKnightSkins {
    private RoceKnightSkins() {}

    private static ResourceLocation rl(String c) {
        return ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/vk_" + c + ".png");
    }
    private static final ResourceLocation BLUE = rl("blue"), RED = rl("red"), GREEN = rl("green"), PURPLE = rl("purple");

    @Nullable
    public static ResourceLocation skinFor(Entity e) {
        if (!(e instanceof KnightUnit) || !(e instanceof Unit u)) return null;
        String owner = u.getOwnerName();
        if (owner == null || owner.isBlank()) return null;
        int hex = PlayerColors.getPlayerDisplayColorHex(owner);
        if (!com.solegendary.reignofnether.roce.RoceTeamColor.hasTeamColor(hex)) return null;   // grey / white (unknown owner): plain villager outfit
        return switch (com.solegendary.reignofnether.roce.RoceTeamColor.classify(hex)) {
            case RED -> RED;
            case GREEN -> GREEN;
            case PURPLE -> PURPLE;
            default -> BLUE;
        };
    }
}

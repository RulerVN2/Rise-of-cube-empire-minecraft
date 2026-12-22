package com.solegendary.reignofnether.unit.modelling.renderers;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.player.PlayerColors;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.modelling.models.RoceBbModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** ROCE: a {@link RoceBbRenderer} with one texture per player colour (textures/entities/roce/&lt;name&gt;/&lt;colour&gt;.png). The art has nine colours; the other player colours use the nearest one. */
public class RoceTeamBbRenderer<T extends Mob> extends RoceBbRenderer<T> {
    private final String folder;
    /** the art's own colour: used for units without a player */
    private final String own;

    public RoceTeamBbRenderer(EntityRendererProvider.Context ctx, RoceBbModel<T> model, String name, float scale, float shadow, boolean tipOnDeath) {
        this(ctx, model, name, scale, shadow, tipOnDeath, "blue");
    }

    /** art whose own colour is purple also has a purple.png for purple and magenta players */
    public RoceTeamBbRenderer(EntityRendererProvider.Context ctx, RoceBbModel<T> model, String name, float scale, float shadow, boolean tipOnDeath, String own) {
        super(ctx, model, name, scale, shadow, tipOnDeath);
        this.folder = "textures/entities/roce/" + name + "/";
        this.own = own;
    }

    private String nearest(String playerColor) {
        return switch (playerColor) {
            case "red", "cyan", "yellow", "orange", "pink", "green", "brown", "gray" -> playerColor;
            case "light_blue" -> "cyan";
            case "lime" -> "green";
            case "purple", "magenta" -> own.equals("purple") ? "purple" : "pink";
            case "light_gray", "black" -> "gray";
            default -> "blue";
        };
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        String color = own;
        if (entity instanceof Unit unit) {
            int id = PlayerColors.getPlayerColorId(unit.getOwnerName());
            if (id >= 0 && id < PlayerColors.colors.length) color = nearest(PlayerColors.colors[id].name);
        }
        return ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, folder + color + ".png");
    }
}

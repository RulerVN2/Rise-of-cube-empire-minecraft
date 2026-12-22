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

    public RoceTeamBbRenderer(EntityRendererProvider.Context ctx, RoceBbModel<T> model, String name, float scale, float shadow, boolean tipOnDeath) {
        super(ctx, model, name, scale, shadow, tipOnDeath);
        this.folder = "textures/entities/roce/" + name + "/";
    }

    private static String nearest(String playerColor) {
        return switch (playerColor) {
            case "red", "cyan", "yellow", "orange", "pink", "green", "brown", "gray" -> playerColor;
            case "light_blue" -> "cyan";
            case "lime" -> "green";
            case "purple", "magenta" -> "pink";
            case "light_gray", "black" -> "gray";
            default -> "blue";   // blue, and units without a player
        };
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        String color = "blue";
        if (entity instanceof Unit unit) {
            int id = PlayerColors.getPlayerColorId(unit.getOwnerName());
            if (id >= 0 && id < PlayerColors.colors.length) color = nearest(PlayerColors.colors[id].name);
        }
        return ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, folder + color + ".png");
    }
}

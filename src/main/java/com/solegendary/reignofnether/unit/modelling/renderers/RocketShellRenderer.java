package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.entities.RoceShell;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

/** The cannon shell renderer, except that a Rocket Soldier's rocket is drawn as an ember round with a streak (see RoceGunSprite). */
public class RocketShellRenderer extends ThrownItemRenderer<RoceShell> {
    public RocketShellRenderer(EntityRendererProvider.Context ctx) { super(ctx, 1.5F, true); }

    @Override
    public void render(RoceShell shell, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        if (RoceGunSprite.draw(shell, shell.getOwner(), pt, ps, buf)) return;
        super.render(shell, yaw, pt, ps, buf, light);
    }
}

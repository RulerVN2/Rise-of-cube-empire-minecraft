package com.solegendary.reignofnether.roce;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.unit.modelling.models.RoceBbModel;
import com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** PROTOTYPE: the Villager fleet models, lifted so that their waterline sits on the water. */
public class ShipPrototypeRenderer extends RoceBbRenderer<ShipPrototype> {
    public ShipPrototypeRenderer(EntityRendererProvider.Context ctx, String model) {
        super(ctx, new RoceBbModel<>(model, RoceBbModel.Kind.SHIP), model, ShipPrototype.SIZE, 1.2F * ShipPrototype.SIZE, false);
    }

    @Override
    protected void setupRotations(ShipPrototype ship, PoseStack pose, float ageInTicks, float yaw, float partialTick) {
        pose.translate(0.0F, ShipPrototype.WATERLINE, 0.0F);
        super.setupRotations(ship, pose, ageInTicks, yaw, partialTick);
    }
}

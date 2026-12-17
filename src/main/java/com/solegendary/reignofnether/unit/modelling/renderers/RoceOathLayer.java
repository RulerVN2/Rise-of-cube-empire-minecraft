package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.unit.modelling.models.VillagerUnitModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.monster.AbstractIllager;

/** Draws the Villager armour body (Swordman / Musketeer / Knight / Field Medic) with the pose of the base model; the base model only draws the head. */
public class RoceOathLayer<T extends AbstractIllager> extends RenderLayer<T, VillagerUnitModel<T>> {
    private final ModelPart[] roots = {null, RoceOath.swordman(), RoceOath.musketeer(), RoceOath.knight(), RoceOath.field_medic(), RoceOath.rocket_soldier(), RoceOath.raider(), RoceOath.provoker()};

    public RoceOathLayer(RenderLayerParent<T, VillagerUnitModel<T>> parent) { super(parent); }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T e, float swing, float swingAmount,
                       float partial, float age, float yaw, float pitch) {
        int role = RoceOath.role(e);
        if (role == 0 || e.isInvisible()) return;
        VillagerUnitModel<T> base = getParentModel();
        ModelPart root = roots[role];
        root.getChild("head").copyFrom(base.head);
        root.getChild("body").copyFrom(base.body);
        root.getChild("right_arm").copyFrom(base.rightArm);
        root.getChild("left_arm").copyFrom(base.leftArm);
        root.getChild("right_leg").copyFrom(base.rightLeg);
        root.getChild("left_leg").copyFrom(base.leftLeg);
        root.getChild("right_arm").visible = true;
        root.getChild("left_arm").visible = true;
        int overlay = net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        root.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(RoceOath.skin(e, role))), light, overlay);
    }
}

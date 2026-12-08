package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.util.Mth;

/** v792: Stray Goat (@elma_taburlas, CC BY): no animations in the file, so legs swing with the walk and the skeleton's head follows the look direction. */
public class StrayGoatModel extends BbEntityModel {
    public StrayGoatModel() { super("stray_goat"); }

    @Override
    protected void animate(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float swing = (float) Math.toDegrees(Math.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount);   // vanilla quadruped; Blockbench x is the opposite of the y-down model x
        turn("leg1", -swing, 0, 0);
        turn("leg4", -swing, 0, 0);
        turn("leg2", swing, 0, 0);
        turn("leg3", swing, 0, 0);
        turn("head3", -Mth.clamp(headPitch, -40.0F, 40.0F), Mth.clamp(netHeadYaw, -60.0F, 60.0F), 0);
    }
}

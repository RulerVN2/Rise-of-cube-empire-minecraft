package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;

/** v827: Piglin Lava Tank (owner-supplied AI-made model, no animation clips in the file): the four wheel groups roll while it moves, the cannon follows the pitch of the look direction. */
public class LavaTankModel extends BbEntityModel {
    public LavaTankModel() { super("lava_tank"); }

    @Override
    protected void animate(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float roll = -limbSwing * 40.0F;                                                  // front is -z: a forward roll is a negative turn about x
        for (String w : new String[]{"wheel_L_1", "wheel_R_1", "wheel_L_2", "wheel_R_2"}) turn(w, roll, 0.0F, 0.0F);
        turn("canon", -Math.max(-20.0F, Math.min(20.0F, headPitch)) * 0.6F, 0.0F, 0.0F);
    }
}

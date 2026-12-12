package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;

/** v904: War Bear (Illager, Woodland Mansion): model "Bramblehide Bear" by @yair (CC BY, AI-used). Plays death / paw_swipe / hit / gallop / walk / stand_roar / idle from the file. */
public class WarBearModel extends BbEntityModel {
    public WarBearModel() { super("war_bear"); }

    @Override
    protected void animate(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (e.deathTime > 0) play("death", Math.min(len("death"), e.deathTime / 20.0F * len("death")));
        else if (this.attackTime > 0.0F) play("paw_swipe", this.attackTime * len("paw_swipe"));                    // the area swipe
        else if (e.hurtTime > 0 && e.hurtDuration > 0) play("hit", (1.0F - e.hurtTime / (float) e.hurtDuration) * len("hit"));
        else if (limbSwingAmount > 0.45F) play("gallop", limbSwing / 10.0F * len("gallop"));                       // charging
        else if (limbSwingAmount > 0.05F) play("walk", limbSwing / 14.0F * len("walk"));
        else if (e.isAggressive()) play("stand_roar", (ageInTicks / 20.0F) % len("stand_roar"));
        else play("idle", (ageInTicks / 20.0F) % len("idle"));
    }
}

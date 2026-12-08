package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;

/** v797: Gilded Tusker (Piglin version of "Stormbolt Ballista" by @yair, CC BY, AI-used): idle / roll_out / aim / loose clips from the file. */
public class GildedTuskerModel extends BbEntityModel {
    public GildedTuskerModel() { super("gilded_tusker"); }

    @Override
    protected void animate(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (this.attackTime > 0.0F) play("loose", this.attackTime * len("loose"));                    // the shot: arms snap, string and winch release
        else if (limbSwingAmount > 0.05F) play("roll_out", limbSwing / 6.0F * len("roll_out"));       // wheels roll while it moves
        else if (e.isAggressive()) play("aim", (ageInTicks / 20.0F) % len("aim"));                    // has a target: crew aims
        else play("loaded_idle", (ageInTicks / 20.0F) % len("loaded_idle"));
    }
}

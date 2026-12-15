package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;

/** v792: Chainhook Brute (@yair, CC BY): plays the Blockbench clips idle / walk / attack / hurt / death. */
public class ChainhookBruteModel extends BbEntityModel {
    public ChainhookBruteModel() { super("chainhook_brute"); }

    @Override
    protected void animate(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (e.deathTime > 0) play("death", e.deathTime / 20.0F * len("death"));
        else if (this.attackTime > 0.0F) play("attack", this.attackTime * len("attack"));
        else if (e.hurtTime > 0 && e.hurtDuration > 0) play("hurt", (1.0F - e.hurtTime / (float) e.hurtDuration) * len("hurt"));
        else if (limbSwingAmount > 0.05F) play("walk", limbSwing / 12.0F * len("walk"));
        else play("idle", ageInTicks / 20.0F);
    }
}

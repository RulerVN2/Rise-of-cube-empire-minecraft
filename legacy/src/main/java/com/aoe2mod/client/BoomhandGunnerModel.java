package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;

/** v820: Boomhand Gunner (@yair, CC BY): clips idle / march (walk) / fire (attack) / aim_sweep; the blast flash is a scale track on the "blast" bone. */
public class BoomhandGunnerModel extends BbEntityModel {
    public BoomhandGunnerModel() { super("boomhand_gunner"); }

    @Override
    protected void animate(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (this.attackTime > 0.0F) play("fire", this.attackTime * len("fire"));
        else if (limbSwingAmount > 0.05F) play("march", limbSwing / 12.0F * len("march"));
        else play("idle", ageInTicks / 20.0F);
    }
}

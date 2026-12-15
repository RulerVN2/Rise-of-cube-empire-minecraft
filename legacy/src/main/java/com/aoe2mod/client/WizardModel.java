package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;

/** v795: Wizard NPC (@phillay, CC BY, AI-used): plays the file's clips idle / walk / attack / cast / death. */
public class WizardModel extends BbEntityModel {
    public WizardModel() { super("wizard"); }

    @Override
    protected void animate(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (e.deathTime > 0) play("death", e.deathTime / 20.0F * len("death"));
        else if (this.attackTime > 0.0F) play("attack", this.attackTime * len("attack"));
        else if (limbSwingAmount > 0.05F) play("walk", limbSwing / 9.4F * len("walk"));
        else if (e.isAggressive()) play("cast", (ageInTicks / 20.0F) % len("cast"));      // has a target in range: keeps casting
        else play("idle", ageInTicks / 20.0F);
    }
}

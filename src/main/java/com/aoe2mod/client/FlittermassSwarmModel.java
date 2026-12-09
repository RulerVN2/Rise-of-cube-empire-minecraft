package com.aoe2mod.client;

import com.aoe2mod.ability.UnitAbilities;
import com.aoe2mod.entity.AoeUnitEntity;

/** v818: Flittermass Swarm (@yair, CC BY): plays the Blockbench clips idle / walk / attack / scream (the Bat Swarm ability) / death. */
public class FlittermassSwarmModel extends BbEntityModel {
    public FlittermassSwarmModel() { super("flittermass_swarm"); }

    @Override
    protected void animate(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        long age = UnitAbilities.castAge(e.getAbilitySync(), "bat_swarm", e.level().getGameTime());
        if (e.deathTime > 0) play("death", e.deathTime / 20.0F * len("death"));
        else if (age >= 0 && age < len("scream") * 20.0F) play("scream", age / 20.0F);
        else if (this.attackTime > 0.0F) play("attack", this.attackTime * len("attack"));
        else if (limbSwingAmount > 0.05F) play("walk", limbSwing / 12.0F * len("walk"));
        else play("idle", ageInTicks / 20.0F);
    }
}

package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * v939: Illager Mounted Catapult = "Rook" (Blockbench model drawn by GPT, tools/art_nomad/mounted_catapult_rook/Rook.bbmodel, sample horse and stone trail removed):
 * cart body + throwing sweep + stone (vanishes on throw) + two wheels + dust and debris on firing. Clips: idle (loop), move (loop, by distance), attack (1.8 s, once).
 * The draught horse is a vanilla horse drawn separately by {@link MountedCatapultRenderer}.
 */
public class MountedCatapultModel extends BbEntityModel {
    /** When each cart's attack clip started (entity age in ticks, with fraction). */
    private static final Map<AoeUnitEntity, Float> ATTACK_START = new WeakHashMap<>();

    public MountedCatapultModel() { super("mounted_catapult_rook"); }

    @Override
    protected void animate(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float atkLen = len("attack");
        Float st = ATTACK_START.get(e);
        if (this.attackTime > 0.0F && (st == null || ageInTicks - st >= atkLen * 20.0F || ageInTicks < st)) { ATTACK_START.put(e, ageInTicks); st = ageInTicks; }
        if (st != null && ageInTicks >= st && ageInTicks - st < atkLen * 20.0F) play("attack", (ageInTicks - st) / 20.0F);          // stone leaves the bucket at 0.45 s, when the server creates the projectile
        else if (limbSwingAmount > 0.05F) play("move", limbSwing / 9.4F * len("move"));
        else play("idle", (ageInTicks / 20.0F) % len("idle"));
    }
}

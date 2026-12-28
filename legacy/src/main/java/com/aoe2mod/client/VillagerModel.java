package com.aoe2mod.client;

import com.aoe2mod.economy.Profession;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Commoner-clothed person. When working / building: the tool rises slowly then strikes fast (pickaxe, shovel, axe, hoe), body slightly bent.
 * All poses transition smoothly (AnimBlend) instead of snapping; slight shoulder sway walking; when carrying, the left arm hugs the bundle to the chest.
 */
public class VillagerModel extends HumanoidModel<VillagerUnit> {
    public VillagerModel(ModelPart root) { super(root); }

    @Override
    public void setupAnim(VillagerUnit e, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        super.setupAnim(e, limbSwing, limbSwingAmount, age, headYaw, headPitch);
        float walk = Math.min(1.0F, limbSwingAmount);
        this.body.yRot = Mth.sin(limbSwing * 0.6662F) * 0.06F * walk;              // shoulders sway with steps
        this.rightArm.xRot *= 0.8F;                                                   // moderate arm swing (less parade-soldier)
        this.leftArm.xRot *= 0.8F;
        int act = e.getActivity();
        boolean building = act == VillagerUnit.ACT_BUILDING;
        Profession job = e.getProfession();
        boolean working = act == VillagerUnit.ACT_WORKING && job != Profession.HUNTER && job != Profession.FISHER && job != Profession.IDLE;
        float w = AnimBlend.step(e, 0, building || working, age, 5.0F);
        float c = AnimBlend.step(e, 1, e.shownCarried() > 0 && !building && !working, age, 6.0F);

        if (c > 0.0F) {                                                               // hugging the carried bundle
            float[] l = AnimBlend.save(this.leftArm);
            this.leftArm.xRot = -0.75F + Mth.cos(limbSwing * 0.6662F) * 0.08F * walk;
            this.leftArm.yRot = 0.35F;
            this.leftArm.zRot = -0.1F;
            AnimBlend.mix(this.leftArm, l, c);
        }
        if (w <= 0.0F) return;
        float[] ra = AnimBlend.save(this.rightArm), la = AnimBlend.save(this.leftArm), bo = AnimBlend.save(this.body),
                he = AnimBlend.save(this.head), rl = AnimBlend.save(this.rightLeg), ll = AnimBlend.save(this.leftLeg);
        if (job == Profession.FARMER && !building) {                   // farmer: bent over, both hands tilling / pulling rhythmically, slight sway, not striking from high like a lumberjack
            float ph = ((age + e.getId() * 5) % 16.0F) / 16.0F * Mth.TWO_PI;
            float dig = Mth.sin(ph);                                                    // -1: lift the hoe, +1: dig into the ground
            this.body.xRot = 0.62F + 0.10F * dig;
            this.body.yRot = 0.07F * Mth.sin(ph * 0.5F);
            this.head.xRot = Math.max(this.head.xRot, 0.0F) + 0.15F - 0.1F * dig;
            this.rightArm.xRot = -1.05F + 0.75F * dig;
            this.rightArm.yRot = -0.12F;
            this.rightArm.zRot = 0.06F;
            this.leftArm.xRot = -1.0F + 0.6F * Mth.sin(ph - 0.7F);
            this.leftArm.yRot = 0.3F;
            this.leftArm.zRot = 0.0F;
            this.rightLeg.xRot = -0.25F; this.leftLeg.xRot = 0.15F;                     // slightly bent knees
            AnimBlend.mix(this.rightArm, ra, w);
            AnimBlend.mix(this.leftArm, la, w);
            AnimBlend.mix(this.body, bo, w);
            AnimBlend.mix(this.head, he, w);
            AnimBlend.mix(this.rightLeg, rl, w);
            AnimBlend.mix(this.leftLeg, ll, w);
            return;
        }
        float period = building ? 12.0F : 8.0F;                        // matches the server's sound and particle rhythm (a tap every 6-8 ticks)
        float f = ((age + e.getId() * 3) % period) / period;
        float raise = 0.65F;
        float swing;
        if (f < raise) {                                               // raise slowly (ease-out)
            float t = f / raise;
            swing = -0.5F - 1.7F * Mth.sin(t * Mth.HALF_PI);
        } else {                                                       // strike down fast (ease-in)
            float t = (f - raise) / (1.0F - raise);
            swing = -2.2F + 2.0F * t * t;
        }
        this.rightArm.xRot = swing;
        this.rightArm.yRot = -0.15F;
        this.rightArm.zRot = 0.05F;
        this.leftArm.xRot = swing * 0.55F - 0.35F;                     // both hands on the handle
        this.leftArm.yRot = 0.35F;
        this.leftArm.zRot = 0.0F;
        float lean = job == Profession.FARMER ? 0.30F : 0.18F;
        float hit = f >= raise ? 0.12F * ((f - raise) / (1.0F - raise)) : 0.0F;   // lean into the stroke (gradual, no jerk)
        this.body.xRot = lean + hit;
        this.body.yRot = 0.0F;
        this.head.xRot = Math.max(this.head.xRot, 0.0F) + 0.25F;
        this.rightLeg.xRot *= 0.3F;
        this.leftLeg.xRot *= 0.3F;
        AnimBlend.mix(this.rightArm, ra, w);
        AnimBlend.mix(this.leftArm, la, w);
        AnimBlend.mix(this.body, bo, w);
        AnimBlend.mix(this.head, he, w);
        AnimBlend.mix(this.rightLeg, rl, w);
        AnimBlend.mix(this.leftLeg, ll, w);
    }
}

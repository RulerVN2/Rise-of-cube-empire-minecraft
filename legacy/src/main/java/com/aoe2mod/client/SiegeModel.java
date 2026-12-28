package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared model of nine siege weapons (Battering/Capped/Siege Ram, Mangonel/Onager/Siege Onager, Scorpion/Heavy Scorpion, Bombard Cannon).
 * Shapes generated in SiegeModels (tools/siege_models.py); texture textures/entity/siege.png (128x216).
 * Specially named root parts: wheel_* / wheel_s_* (wheels spin by distance), swing (ram log / throwing arm), string_l + string_r (crossbow string),
 * bolt (bolt, hidden on firing), recoil (cannon barrel recoil), cloth_* (team-dyed cloth). Front is -z.
 */
public class SiegeModel extends EntityModel<AoeUnitEntity> {
    public static ModelLayerLocation layer(String id) { return new ModelLayerLocation(new ResourceLocation(Aoe2Mod.MODID, id), "main"); }

    private final String id;
    private final ModelPart root;
    private final List<ModelPart> wheels = new ArrayList<>();
    private final List<ModelPart> smallWheels = new ArrayList<>();
    private final List<ModelPart> cloth = new ArrayList<>();
    private ModelPart lantern;
    private ModelPart base, swing, rock, stringL, stringR, bolt, recoil, tilt, postLf, postRf, postLb, postRb;
    private float recoilZ, boltY;
    private static final java.util.Map<AoeUnitEntity, Float> FORK_START = new java.util.WeakHashMap<>();
    private int teamColor = 0xB8322A;
    private final ModelPart[] horseLegs = new ModelPart[8];     // Mounted Catapult: the two horses' legs (l0..l3, r0..r3)

    public SiegeModel(ModelPart root, String id) {
        this.root = root;
        this.id = id;
        for (String w : SiegeModels.wheels(id)) (w.startsWith("wheel_s_") ? smallWheels : wheels).add(root.getChild(w));
        for (String c : SiegeModels.cloth(id)) cloth.add(root.getChild(c));
        if (id.endsWith("fork_cart") && root.hasChild("base")) base = root.getChild("base");
        if (root.hasChild("swing")) { swing = root.getChild("swing"); if (swing.hasChild("rock")) rock = swing.getChild("rock"); }
        if (root.hasChild("string_l")) { stringL = root.getChild("string_l"); stringR = root.getChild("string_r"); }
        if (root.hasChild("bolt")) bolt = root.getChild("bolt");
        if (root.hasChild("lantern")) lantern = root.getChild("lantern");
        if (root.hasChild("tilt")) tilt = root.getChild("tilt");
        if (root.hasChild("post_lf")) { postLf = root.getChild("post_lf"); postRf = root.getChild("post_rf"); postLb = root.getChild("post_lb"); postRb = root.getChild("post_rb"); }
        if (root.hasChild("recoil")) { recoil = root.getChild("recoil"); recoilZ = recoil.z; }
        if (bolt != null) boltY = bolt.y;
        if (id.equals("mounted_catapult")) {
            for (int i = 0; i < 4; i++) { horseLegs[i] = root.getChild("horse_l").getChild("horse_l_leg_" + i); horseLegs[4 + i] = root.getChild("horse_r").getChild("horse_r_leg_" + i); }
        }
    }

    @Override
    public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float spin = limbSwing * 1.1F;                              // wheels spin by distance travelled
        for (ModelPart w : wheels) w.xRot = spin;
        for (ModelPart w : smallWheels) w.xRot = spin * 1.9F;
        float atk = this.attackTime;                                // 0..1 for a few ticks after each attack (LivingEntity.swing)
        float pulse = (float) Math.sin(atk * Math.PI);
        if (horseLegs[0] != null) {                                 // horses: diagonal leg swing by distance, the two horses in step
            float a = (float) Math.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
            for (int i = 0; i < 8; i++) horseLegs[i].xRot = (i % 4 == 0 || i % 4 == 3) ? a : -a;
        }
        if (id.equals("corpse_wagon") && swing != null) {             // Corpse Wagon: bucket rest / fling (per the JSON poses), zombie head leaves the bucket on throw, tray recoil
            swing.xRot = CorpseWagon.SWING_REST + (CorpseWagon.SWING_FIRE - CorpseWagon.SWING_REST) * pulse;
            if (rock != null) rock.visible = atk <= 0.0F;
            if (recoil != null) recoil.z = recoilZ + CorpseWagon.RECOIL * pulse;
        } else if (id.equals("mounted_catapult") && swing != null) {         // throwing arm rest 0.25 rad, flings to 1.9 rad (angle converted to ModelPart system); stone leaves the bucket on firing
            swing.xRot = 0.25F + 1.65F * pulse;
            if (rock != null) rock.visible = atk <= 0.0F;
            if (recoil != null) recoil.z = recoilZ + 1.0F * pulse;
        } else if (swing != null) {
            if (id.endsWith("fork_cart")) {                         // iron blade: held raised, slams onto the building, holds a beat then raises again (16 ticks)
                Float st = FORK_START.get(e);
                if (atk > 0.0F && atk < 0.5F && (st == null || ageInTicks - st >= 16.0F || ageInTicks < st)) { FORK_START.put(e, ageInTicks); st = ageInTicks; }
                float tt = st == null ? 99.0F : ageInTicks - st;
                float k;                                              // 0 = raised, 1 = slammed down
                if (tt < 2.5F) { float x = tt / 2.5F; k = x * x; }
                else if (tt < 5.0F) k = 1.0F;
                else if (tt < 16.0F) { float x = (tt - 5.0F) / 11.0F; k = (1.0F - x) * (1.0F - x); }
                else k = 0.0F;
                swing.xRot = -0.62F + 0.74F * k;
                if (base != null) {                                   // cart body dips when the blade hits (damped)
                    float q = tt - 2.5F;
                    base.xRot = q > 0.0F && q < 10.0F ? 0.03F * (float) (Math.exp(-0.5F * q) * Math.cos(2.4F * q)) : 0.0F;
                }
            } else if (id.endsWith("ram")) {                               // slung log: slides back and forth, slight tilt
                float t = e.isAggressive() ? (float) Math.sin(ageInTicks * 0.32F) : 0.0F;
                swing.z = 7.0F * t;
                swing.xRot = -0.07F * t;
            } else {
                float u = postLf != null ? e.getUnpackFraction() : 1.0F;      // Trebuchet: 0 = folded (moving), 1 = set up (can fire)
                swing.xRot = -1.3F - 0.5F * (1.0F - u) + 2.0F * pulse;       // throwing arm: lies back, whips up before firing; lower when folded
                if (postLf != null) {                                         // A-frame collapses when folded
                    float k = 0.5F + 0.45F * (1.0F - u);
                    postLf.xRot = -k; postRf.xRot = -k; postLb.xRot = k; postRb.xRot = k;
                }
                if (rock != null) rock.visible = atk <= 0.0F;       // stone leaves the sling on throw
            }
        }
        if (stringL != null) {                                      // crossbow string: drawn back, snaps forward on firing
            float k = 0.68F * (1.0F - 0.78F * pulse);
            stringL.yRot = -k;
            stringR.yRot = k;
            if (bolt != null) bolt.visible = atk <= 0.0F;           // bolt vanishes on firing then reappears when reloading
        }
        if (tilt != null) tilt.xRot = 1.05F * pulse;                // oil pot: tips forward to splash oil then rights itself
        if (recoil != null && !id.equals("mounted_catapult") && !id.equals("corpse_wagon")) recoil.z = recoilZ + 5.0F * pulse;     // cannon barrel recoil
        this.teamColor = e.getTeamColor();
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        for (ModelPart c : cloth) c.visible = false;
        if (lantern != null) lantern.visible = false;
        root.render(ps, vc, light, overlay, r, g, b, a);
        if (lantern != null) {                                      // v545: the Corpse Wagon lantern glows (full bright) even at night
            lantern.visible = true;
            lantern.render(ps, vc, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, overlay, r, g, b, a);
            lantern.visible = false;
        }
        if (!cloth.isEmpty()) {                                     // cloth: drawn separately in team colour
            int col = teamColor == 0xFFFFFF || teamColor == -1 ? 0xB8322A : teamColor;
            float cr = ((col >> 16) & 255) / 255.0F, cg = ((col >> 8) & 255) / 255.0F, cb = (col & 255) / 255.0F;
            for (ModelPart c : cloth) c.visible = true;
            for (ModelPart c : cloth) c.render(ps, vc, light, overlay, cr * r, cg * g, cb * b, a);
            for (ModelPart c : cloth) c.visible = false;
        }
    }
}

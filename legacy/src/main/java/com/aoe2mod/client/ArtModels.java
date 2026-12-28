package com.aoe2mod.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

import java.util.List;
import java.util.Map;

/**
 * Assemble the vanilla mob frame (already baked, so original geometry and UV) into parts named like HumanoidModel
 * (head, hat, body, right_arm, left_arm, right_leg, left_leg) to share the AoeUnitModel / VillagerModel poses.
 * Illager: take the Pillager's own arms (crossed arms hidden). Villager: has no separate arms so add two 4x8x4 arms with the Villager arm UV.
 */
public final class ArtModels {
    private ArtModels() {}

    /** Illager-style root from the baked root of ModelLayers.PILLAGER (or VINDICATOR / EVOKER). */
    public static ModelPart illagerRoot(ModelPart baked) {
        try {
            return illagerRoot0(baked);
        } catch (RuntimeException ex) {
            System.err.println("[aoe2] could not build the Illager frame, using the old skin: " + ex);
            return null;
        }
    }

    private static ModelPart illagerRoot0(ModelPart baked) {
        ModelPart head = baked.getChild("head");
        ModelPart hat = head.getChild("hat");
        hat.visible = true;
        return new ModelPart(List.of(), Map.of(
                "head", head, "hat", hat, "body", baked.getChild("body"),
                "right_arm", baked.getChild("right_arm"), "left_arm", baked.getChild("left_arm"),
                "right_leg", baked.getChild("right_leg"), "left_leg", baked.getChild("left_leg")));
    }

    /** Villager-style root from the baked root of ModelLayers.VILLAGER, with two straight arms on the Villager arm UV (44,22). */
    public static ModelPart villagerRoot(ModelPart baked) {
        try {
            return villagerRoot0(baked);
        } catch (RuntimeException ex) {
            System.err.println("[aoe2] could not build the Villager frame, using the old skin: " + ex);
            return null;
        }
    }

    private static ModelPart villagerRoot0(ModelPart baked) {
        ModelPart head = baked.getChild("head");
        ModelPart hat = head.getChild("hat");
        hat.visible = true;
        if (hat.hasChild("hat_rim")) hat.getChild("hat_rim").visible = false;       // vanilla Villager flat hat brim: hidden
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(44, 22).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        mesh.getRoot().addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(44, 22).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        ModelPart arms = LayerDefinition.create(mesh, 64, 64).bakeRoot();
        return new ModelPart(List.of(), Map.of(
                "head", head, "hat", hat, "body", baked.getChild("body"),
                "right_arm", arms.getChild("right_arm"), "left_arm", arms.getChild("left_arm"),
                "right_leg", baked.getChild("right_leg"), "left_leg", baked.getChild("left_leg")));
    }

    /**
     * v924: Slave (Illager) frame built from the Wild Pillager (Blockbench, @octopuslab, CC BY): 8x10x8 head + conical hat + nose, body + robe,
     * straight arms / legs. Blockbench coordinates (y up, x negated) converted to ModelPart: y_java = 24 - y, x_java = -x; texOffs kept from the file.
     * Still a full-part HumanoidModel so tools and the VillagerModel working poses work as before.
     */
    public static ModelPart slaveRoot() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F)
                .texOffs(21, 7).addBox(-6.0F, -7.0F, -6.0F, 12.0F, 1.0F, 12.0F)
                .texOffs(24, 0).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(16, 20).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F)
                .texOffs(0, 38).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 18.0F, 6.0F, new CubeDeformation(0.5F)), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 46).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 46).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(2.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    /** Iron Golem-style root from the baked root of ModelLayers.IRON_GOLEM (no "hat": add an empty part for HumanoidModel). */
    public static ModelPart golemRoot(ModelPart baked) {
        try {
            return new ModelPart(List.of(), Map.of(
                    "head", baked.getChild("head"), "hat", new ModelPart(List.of(), Map.of()), "body", baked.getChild("body"),
                    "right_arm", baked.getChild("right_arm"), "left_arm", baked.getChild("left_arm"),
                    "right_leg", baked.getChild("right_leg"), "left_leg", baked.getChild("left_leg")));
        } catch (RuntimeException ex) {
            System.err.println("[aoe2] could not build the Iron Golem frame, using the old skin: " + ex);
            return null;
        }
    }

    /**
     * Witch-style root from the baked root of ModelLayers.WITCH, exactly like the vanilla Witch: head, hat, nose, body, legs and arms crossed on the chest ("arms").
     * AoeUnitModel still needs right_arm / left_arm so two hidden dummy arms are added (not drawn); "arms" is attached to the body node to be drawn with it.
     */
    public static ModelPart witchRoot(ModelPart baked) {
        try {
            ModelPart head = baked.getChild("head");
            ModelPart hat = head.getChild("hat");
            hat.visible = true;
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(44, 22).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                    PartPose.offset(-5.0F, 2.0F, 0.0F));
            mesh.getRoot().addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(44, 22).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                    PartPose.offset(5.0F, 2.0F, 0.0F));
            ModelPart arms = LayerDefinition.create(mesh, 64, 128).bakeRoot();
            ModelPart ra = arms.getChild("right_arm"), la = arms.getChild("left_arm");
            ra.visible = false;
            la.visible = false;
            Map<String, ModelPart> bodyKids = baked.hasChild("arms") ? Map.of("torso", baked.getChild("body"), "arms", baked.getChild("arms")) : Map.of("torso", baked.getChild("body"));
            ModelPart body = new ModelPart(List.of(), bodyKids);
            return new ModelPart(List.of(), Map.of(
                    "head", head, "hat", new ModelPart(List.of(), Map.of()), "body", body,
                    "right_arm", ra, "left_arm", la,
                    "right_leg", baked.getChild("right_leg"), "left_leg", baked.getChild("left_leg")));
        } catch (RuntimeException ex) {
            System.err.println("[aoe2] could not build the Witch frame, using the old skin: " + ex);
            return null;
        }
    }
}

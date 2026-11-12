package com.aoe2mod.client;

import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;

/** SINH TỰ ĐỘNG bởi tools/gen_game.py - đừng sửa tay. Model thú săn (boar, deer, elephant). */
public final class GameModels {
    private GameModels() {}

    public static LayerDefinition createBoar() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -4.0F, -6.5F, 7.0F, 8.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_hump = p_body.addOrReplaceChild("hump", CubeListBuilder.create().texOffs(0, 35).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -2.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_mane = p_body.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(0, 21).addBox(-1.0F, -2.0F, -7.0F, 2.0F, 2.0F, 12.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(12, 44).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 6.5F, 0.5F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(28, 21).addBox(-3.0F, -3.0F, -6.0F, 6.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 14.5F, -6.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_brow = p_head.addOrReplaceChild("brow", CubeListBuilder.create().texOffs(16, 44).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -3.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_jowl = p_head.addOrReplaceChild("jowl", CubeListBuilder.create().texOffs(24, 35).addBox(-2.5F, 0.0F, -4.0F, 5.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 2.5F, -2.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_snout = p_head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(42, 35).addBox(-1.5F, 0.0F, -3.0F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_tusk_l = p_head.addOrReplaceChild("tusk_l", CubeListBuilder.create().texOffs(34, 44).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(2.0F, 2.5F, -7.5F, 0.2F, 0.0F, -0.1F));
        PartDefinition p_tusk_r = p_head.addOrReplaceChild("tusk_r", CubeListBuilder.create().texOffs(34, 44).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, 2.5F, -7.5F, 0.2F, 0.0F, 0.1F));
        PartDefinition p_tip_l = p_tusk_l.addOrReplaceChild("tip_l", CubeListBuilder.create().texOffs(52, 44).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.55F));
        PartDefinition p_tip_r = p_tusk_r.addOrReplaceChild("tip_r", CubeListBuilder.create().texOffs(52, 44).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, -0.55F));
        PartDefinition p_ear_l = p_head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(38, 44).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(2.5F, -3.0F, -1.5F, 0.0F, 0.0F, 0.35F));
        PartDefinition p_ear_r = p_head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(38, 44).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-2.5F, -3.0F, -1.5F, 0.0F, 0.0F, -0.35F));
        PartDefinition p_right_hind_leg = root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(0, 44).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-2.3F, 19.0F, 4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_hind_lower = p_right_hind_leg.addOrReplaceChild("right_hind_lower", CubeListBuilder.create().texOffs(44, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_front_leg = root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(0, 44).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-2.3F, 19.0F, -4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_front_lower = p_right_front_leg.addOrReplaceChild("right_front_lower", CubeListBuilder.create().texOffs(44, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_hind_leg = root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(0, 44).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(2.3F, 19.0F, 4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_hind_lower = p_left_hind_leg.addOrReplaceChild("left_hind_lower", CubeListBuilder.create().texOffs(44, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_front_leg = root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(0, 44).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(2.3F, 19.0F, -4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_front_lower = p_left_front_leg.addOrReplaceChild("left_front_lower", CubeListBuilder.create().texOffs(44, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createDeer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.5F, -7.0F, 6.0F, 7.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 9.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_chest = p_body.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(20, 21).addBox(-2.5F, -3.0F, -3.0F, 5.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(52, 21).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 7.0F, -0.3F, 0.0F, 0.0F));
        PartDefinition p_neck = root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(40, 0).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, -6.5F, 0.45F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 21).addBox(-2.0F, -2.5F, -6.0F, 4.0F, 5.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -10.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_nose = p_head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(20, 32).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -6.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_ear_l = p_head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(0, 32).addBox(0.0F, -3.0F, -1.0F, 1.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(2.0F, -2.5F, -1.0F, 0.0F, 0.0F, 0.6F));
        PartDefinition p_ear_r = p_head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(6, 32).addBox(-1.0F, -3.0F, -1.0F, 1.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(-2.0F, -2.5F, -1.0F, 0.0F, 0.0F, -0.6F));
        PartDefinition p_antler_l = p_head.addOrReplaceChild("antler_l", CubeListBuilder.create().texOffs(36, 21).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(1.0F, -2.5F, -1.5F, 0.0F, 0.0F, 0.35F));
        PartDefinition p_antler_r = p_head.addOrReplaceChild("antler_r", CubeListBuilder.create().texOffs(36, 21).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(-1.0F, -2.5F, -1.5F, 0.0F, 0.0F, -0.35F));
        PartDefinition p_tine_l = p_antler_l.addOrReplaceChild("tine_l", CubeListBuilder.create().texOffs(12, 32).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.6F, 0.0F, 0.0F));
        PartDefinition p_tine_r = p_antler_r.addOrReplaceChild("tine_r", CubeListBuilder.create().texOffs(12, 32).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.6F, 0.0F, 0.0F));
        PartDefinition p_tine2_l = p_antler_l.addOrReplaceChild("tine2_l", CubeListBuilder.create().texOffs(16, 32).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, -0.55F, 0.0F, 0.0F));
        PartDefinition p_tine2_r = p_antler_r.addOrReplaceChild("tine2_r", CubeListBuilder.create().texOffs(16, 32).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, -0.55F, 0.0F, 0.0F));
        PartDefinition p_right_hind_leg = root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(40, 21).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(-1.8F, 13.0F, 5.3F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_hind_lower = p_right_hind_leg.addOrReplaceChild("right_hind_lower", CubeListBuilder.create().texOffs(48, 21).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.18F, 0.0F, 0.0F));
        PartDefinition p_right_front_leg = root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(40, 21).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(-1.8F, 13.0F, -5.3F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_front_lower = p_right_front_leg.addOrReplaceChild("right_front_lower", CubeListBuilder.create().texOffs(48, 21).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_hind_leg = root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(40, 21).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(1.8F, 13.0F, 5.3F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_hind_lower = p_left_hind_leg.addOrReplaceChild("left_hind_lower", CubeListBuilder.create().texOffs(48, 21).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.18F, 0.0F, 0.0F));
        PartDefinition p_left_front_leg = root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(40, 21).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(1.8F, 13.0F, -5.3F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_front_lower = p_left_front_leg.addOrReplaceChild("left_front_lower", CubeListBuilder.create().texOffs(48, 21).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createElephant() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -12.0F, 16.0F, 16.0F, 24.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(112, 40).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 9.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 12.0F, 0.15F, 0.0F, 0.0F));
        PartDefinition p_tuft = p_tail.addOrReplaceChild("tuft", CubeListBuilder.create().texOffs(16, 74).addBox(-1.5F, 0.0F, -0.5F, 3.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(26, 40).addBox(-5.0F, -5.0F, -8.0F, 10.0F, 10.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -12.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_forehead = p_head.addOrReplaceChild("forehead", CubeListBuilder.create().texOffs(94, 64).addBox(-4.0F, -2.0F, -3.0F, 8.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -5.0F, -4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_ear_l = p_head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(80, 0).addBox(0.0F, 0.0F, 0.0F, 1.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(5.5F, -4.0F, -5.0F, 0.0F, 0.3F, 0.0F));
        PartDefinition p_ear_r = p_head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(0, 40).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(-5.5F, -4.0F, -5.0F, 0.0F, -0.3F, 0.0F));
        PartDefinition p_trunk1 = p_head.addOrReplaceChild("trunk1", CubeListBuilder.create().texOffs(90, 40).addBox(-3.0F, 0.0F, -2.5F, 6.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -8.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_trunk2 = p_trunk1.addOrReplaceChild("trunk2", CubeListBuilder.create().texOffs(0, 64).addBox(-2.5F, 0.0F, -2.0F, 5.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.04F, 0.0F, 0.0F));
        PartDefinition p_trunk3 = p_trunk2.addOrReplaceChild("trunk3", CubeListBuilder.create().texOffs(46, 64).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.08F, 0.0F, 0.0F));
        PartDefinition p_tip = p_trunk3.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(0, 74).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.12F, 0.0F, 0.0F));
        PartDefinition p_tusk_l = p_head.addOrReplaceChild("tusk_l", CubeListBuilder.create().texOffs(62, 64).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(4.0F, 3.0F, -8.0F, -0.2F, 0.0F, 0.0F));
        PartDefinition p_tusk_r = p_head.addOrReplaceChild("tusk_r", CubeListBuilder.create().texOffs(62, 64).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(-4.0F, 3.0F, -8.0F, -0.2F, 0.0F, 0.0F));
        PartDefinition p_tusktip_l = p_tusk_l.addOrReplaceChild("tusktip_l", CubeListBuilder.create().texOffs(26, 74).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.25F, 0.0F, 0.0F));
        PartDefinition p_tusktip_r = p_tusk_r.addOrReplaceChild("tusktip_r", CubeListBuilder.create().texOffs(26, 74).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.25F, 0.0F, 0.0F));
        PartDefinition p_right_hind_leg = root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(62, 40).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 9.0F, 7.0F), PartPose.offsetAndRotation(-5.0F, 10.0F, 7.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_hind_lower = p_right_hind_leg.addOrReplaceChild("right_hind_lower", CubeListBuilder.create().texOffs(70, 64).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_hind_foot = p_right_hind_lower.addOrReplaceChild("right_hind_foot", CubeListBuilder.create().texOffs(18, 64).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_front_leg = root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(62, 40).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 9.0F, 7.0F), PartPose.offsetAndRotation(-5.0F, 10.0F, -7.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_front_lower = p_right_front_leg.addOrReplaceChild("right_front_lower", CubeListBuilder.create().texOffs(70, 64).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_front_foot = p_right_front_lower.addOrReplaceChild("right_front_foot", CubeListBuilder.create().texOffs(18, 64).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_hind_leg = root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(62, 40).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 9.0F, 7.0F), PartPose.offsetAndRotation(5.0F, 10.0F, 7.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_hind_lower = p_left_hind_leg.addOrReplaceChild("left_hind_lower", CubeListBuilder.create().texOffs(70, 64).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_hind_foot = p_left_hind_lower.addOrReplaceChild("left_hind_foot", CubeListBuilder.create().texOffs(18, 64).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_front_leg = root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(62, 40).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 9.0F, 7.0F), PartPose.offsetAndRotation(5.0F, 10.0F, -7.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_front_lower = p_left_front_leg.addOrReplaceChild("left_front_lower", CubeListBuilder.create().texOffs(70, 64).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_front_foot = p_left_front_lower.addOrReplaceChild("left_front_foot", CubeListBuilder.create().texOffs(18, 64).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}

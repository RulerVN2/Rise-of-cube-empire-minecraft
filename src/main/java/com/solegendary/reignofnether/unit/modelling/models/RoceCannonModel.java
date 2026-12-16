package com.solegendary.reignofnether.unit.modelling.models;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.solegendary.reignofnether.ReignOfNether;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** ROCE (Villager): Cannon model, the old mod's Wagon Cannon (Mr.Chilly, Sketchfab; see CREDITS). Wheels roll with distance, the barrel recoils on a shot. */
public class RoceCannonModel<T extends Mob> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "roce_cannon"), "main");
    private final ModelPart root, wheelL, wheelR, recoil;
    private final float recoilZ;

    public RoceCannonModel(ModelPart root) {
        this.root = root;
        this.wheelL = root.getChild("wheel_l");
        this.wheelR = root.getChild("wheel_r");
        this.recoil = root.getChild("recoil");
        this.recoilZ = recoil.z;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p1_base = root.addOrReplaceChild("base", CubeListBuilder.create(), PartPose.offset(0F, 18F, -2F));
        PartDefinition p2_base_woodenCart = p1_base.addOrReplaceChild("base_woodenCart", CubeListBuilder.create().texOffs(0, 42).addBox(5F, -10.1364F, -7.0909F, 2F, 10F, 12F).texOffs(27, 30).addBox(-7F, -10.1364F, -7.0909F, 2F, 10F, 12F).texOffs(7, 42).addBox(-6.5F, -9.1364F, -7.3909F, 1F, 1F, 1F).texOffs(7, 42).addBox(-7.5F, -9.6364F, -6.0909F, 1F, 1F, 1F).texOffs(7, 42).addBox(6.5F, -9.6364F, -6.0909F, 1F, 1F, 1F).texOffs(7, 42).addBox(-6.5F, -0.1364F, -7.3909F, 1F, 1F, 1F).texOffs(7, 42).addBox(-6.5F, 1.3636F, 8.4091F, 1F, 1F, 1F).texOffs(7, 42).addBox(5.5F, 1.3636F, 8.4091F, 1F, 1F, 1F).texOffs(7, 42).addBox(5.5F, 1.3636F, 11.4091F, 1F, 1F, 1F).texOffs(5, 94).addBox(5F, -0.1364F, 12.9091F, 2F, 1F, 1F).texOffs(5, 94).addBox(-7F, -0.1364F, 12.9091F, 2F, 1F, 1F).texOffs(7, 42).addBox(-6.5F, 1.3636F, 11.4091F, 1F, 1F, 1F).texOffs(7, 42).addBox(5.5F, -9.1364F, -7.3909F, 1F, 1F, 1F).texOffs(7, 42).addBox(-6.5F, -4.5364F, -7.3909F, 1F, 1F, 1F).texOffs(7, 42).addBox(5.5F, -4.5364F, -7.3909F, 1F, 1F, 1F).texOffs(7, 42).addBox(5.5F, -0.1364F, -7.3909F, 1F, 1F, 1F).texOffs(13, 82).addBox(-7F, -6.1364F, 4.9091F, 2F, 6F, 4F).texOffs(39, 82).addBox(-7F, -3.1364F, 8.9091F, 2F, 3F, 4F).texOffs(26, 82).addBox(5F, -3.1364F, 8.9091F, 2F, 3F, 4F).texOffs(71, 78).addBox(5F, -6.1364F, 4.9091F, 2F, 6F, 4F).texOffs(70, 0).addBox(-5F, -3.1364F, 11.9091F, 10F, 3F, 1F).texOffs(0, 0).addBox(-7F, -0.1364F, -7.0909F, 14F, 1F, 20F).texOffs(43, 40).addBox(-1F, 0.8636F, -5.0909F, 2F, 1F, 13F).texOffs(65, 26).addBox(-7F, 0.8636F, 7.9091F, 14F, 1F, 2F).texOffs(65, 22).addBox(-7F, 0.8636F, -7.0909F, 14F, 1F, 2F).texOffs(47, 60).addBox(-2F, 0.3636F, -2.0909F, 4F, 2F, 4F).texOffs(48, 69).addBox(-7F, 0.8636F, 9.9091F, 2F, 1F, 11F).texOffs(0, 65).addBox(5F, 0.8636F, 9.9091F, 2F, 1F, 11F).texOffs(27, 22).addBox(-5F, -4.1364F, -6.0909F, 10F, 4F, 1F).texOffs(0, 8).addBox(4F, -6.1364F, -6.0909F, 1F, 2F, 1F).texOffs(0, 0).addBox(-5F, -6.1364F, -6.0909F, 1F, 2F, 1F).texOffs(7, 31).addBox(-4F, -5.1364F, -6.0909F, 1F, 1F, 1F).texOffs(7, 22).addBox(3F, -5.1364F, -6.0909F, 1F, 1F, 1F).texOffs(82, 16).addBox(-7F, -11.1364F, -2.0909F, 2F, 1F, 4F).texOffs(76, 44).addBox(5F, -11.1364F, -2.0909F, 2F, 1F, 4F).texOffs(29, 55).addBox(-8F, -10.1364F, -1.0909F, 16F, 2F, 2F).texOffs(49, 15).addBox(-8F, -0.1314F, -1.0909F, 16F, 2F, 2F), PartPose.offset(0F, -0.8636F, 0.0909F));
        PartDefinition p3_base_cannonBalls = p1_base.addOrReplaceChild("base_cannonBalls", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition p4_cannon_leftball = p3_base_cannonBalls.addOrReplaceChild("cannon_leftball", CubeListBuilder.create().texOffs(83, 52).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F).texOffs(0, 65).addBox(-1F, -2F, -1F, 2F, 4F, 2F).texOffs(84, 70).addBox(-2F, -1F, -1F, 4F, 2F, 2F).texOffs(52, 82).addBox(-1F, -1F, -2F, 2F, 2F, 4F), PartPose.offsetAndRotation(-2.5F, -3.0619F, 9.2085F, 0F, -0.7854F, 0F));
        PartDefinition p5_cannon_rightball = p3_base_cannonBalls.addOrReplaceChild("cannon_rightball", CubeListBuilder.create().texOffs(64, 69).addBox(-1.5F, -2.5F, -1.5F, 3F, 3F, 3F).texOffs(17, 42).addBox(-1F, -3F, -1F, 2F, 4F, 2F).texOffs(16, 65).addBox(-1F, -2F, -2F, 2F, 2F, 4F).texOffs(84, 65).addBox(-2F, -2F, -1F, 4F, 2F, 2F), PartPose.offsetAndRotation(2.7F, -2.1619F, 8.8085F, -0.7418F, -0.7854F, 0F));
        PartDefinition p6_recoil = root.addOrReplaceChild("recoil", CubeListBuilder.create(), PartPose.offset(0F, 7F, -2F));
        PartDefinition p7_cannon_body = p6_recoil.addOrReplaceChild("cannon_body", CubeListBuilder.create().texOffs(44, 22).addBox(-3F, -2F, -19.8333F, 5F, 5F, 10F).texOffs(0, 22).addBox(-4F, -3F, -2.8333F, 7F, 7F, 12F).texOffs(0, 42).addBox(-5F, -1F, -1.8333F, 1F, 4F, 4F).texOffs(0, 22).addBox(3F, -1F, -1.8333F, 1F, 4F, 4F).texOffs(49, 0).addBox(-3.5F, -2.5F, -9.8333F, 6F, 6F, 8F).texOffs(24, 76).addBox(-4F, 2F, -22.8333F, 7F, 2F, 3F).texOffs(61, 38).addBox(1F, -1F, -22.8333F, 2F, 3F, 3F).texOffs(32, 60).addBox(-4F, -1F, -22.8333F, 2F, 3F, 3F).texOffs(75, 30).addBox(-4F, -3F, -22.8333F, 7F, 2F, 3F).texOffs(52, 76).addBox(0F, -4F, 4.1667F, 1F, 1F, 2F).texOffs(0, 51).addBox(-1F, -4F, 6.1667F, 2F, 1F, 1F).texOffs(0, 31).addBox(-2F, -4F, 4.1667F, 2F, 1F, 1F).texOffs(52, 70).addBox(-2F, -4F, 5.1667F, 1F, 1F, 2F), PartPose.offset(0.5F, 0F, -0.1667F));
        PartDefinition p8_cannon_hatch = p6_recoil.addOrReplaceChild("cannon_hatch", CubeListBuilder.create().texOffs(78, 5).addBox(0F, -2.5F, 0F, 5F, 5F, 2F).texOffs(11, 78).addBox(1.5F, -1F, 2F, 2F, 2F, 1F), PartPose.offset(-2.5F, 0.5F, 9F));
        PartDefinition p9_cannon_wick = p6_recoil.addOrReplaceChild("cannon_wick", CubeListBuilder.create(), PartPose.offset(0.2F, -4.5F, 5.6F));
        PartDefinition p10_cube = p9_cannon_wick.addOrReplaceChild("rot_10", CubeListBuilder.create().texOffs(17, 13).addBox(-0.0612F, -1F, -0.415F, 0F, 2F, 1F), PartPose.offsetAndRotation(-0.1948F, 0.5F, -0.185F, 0F, 0.7854F, 0F));
        PartDefinition p11_cube = p9_cannon_wick.addOrReplaceChild("rot_11", CubeListBuilder.create().texOffs(17, 13).addBox(0.0388F, -1F, -0.415F, 0F, 2F, 1F), PartPose.offsetAndRotation(-0.1948F, 0.5F, -0.185F, 0F, -0.7854F, 0F));
        PartDefinition p12_wheel_l = root.addOrReplaceChild("wheel_l", CubeListBuilder.create().texOffs(11, 8).addBox(-1F, -1F, -1F, 2F, 2F, 2F).texOffs(0, 94).addBox(-1.5F, -0.5F, -0.5F, 1F, 1F, 1F).texOffs(32, 67).addBox(-1F, -5F, 2F, 2F, 1F, 2F).texOffs(45, 76).addBox(-1F, 2F, 4F, 2F, 2F, 1F).texOffs(61, 45).addBox(-1F, 4F, 2F, 2F, 1F, 3F).texOffs(77, 89).addBox(-1F, -5F, -5F, 2F, 3F, 1F).texOffs(17, 49).addBox(-1F, -5F, -4F, 2F, 1F, 2F).texOffs(70, 89).addBox(-1F, 2F, -5F, 2F, 3F, 1F).texOffs(44, 38).addBox(-1F, 4F, -4F, 2F, 1F, 2F).texOffs(89, 44).addBox(-1F, -3F, -6F, 2F, 6F, 1F).texOffs(0, 78).addBox(-1F, -6F, -3F, 2F, 1F, 6F).texOffs(0, 86).addBox(-1F, -3F, 5F, 2F, 6F, 1F).texOffs(76, 36).addBox(-1F, 5F, -3F, 2F, 1F, 6F).texOffs(84, 78).addBox(-0.5F, -5.5F, -0.5F, 1F, 11F, 1F).texOffs(70, 65).addBox(-0.5F, -0.5F, -5.5F, 1F, 1F, 11F).texOffs(58, 89).addBox(-1F, -5F, 4F, 2F, 3F, 1F), PartPose.offset(-9F, 18F, -2F));
        PartDefinition p13_cube = p12_wheel_l.addOrReplaceChild("rot_13", CubeListBuilder.create().texOffs(32, 62).addBox(-0.5F, 0.2F, -8.9F, 1F, 1F, 12F), PartPose.offsetAndRotation(0F, -2.5F, 1.5F, 0.7854F, 0F, 0F));
        PartDefinition p14_cube = p12_wheel_l.addOrReplaceChild("rot_14", CubeListBuilder.create().texOffs(61, 38).addBox(-0.5F, 2.3F, -5.2F, 1F, 1F, 12F), PartPose.offsetAndRotation(0F, -2.5F, 1.5F, -0.7854F, 0F, 0F));
        PartDefinition p15_wheel_r = root.addOrReplaceChild("wheel_r", CubeListBuilder.create().texOffs(51, 89).addBox(-1F, -5F, 4F, 2F, 3F, 1F).texOffs(44, 28).addBox(-1F, -5F, 2F, 2F, 1F, 2F).texOffs(0, 72).addBox(-1F, 2F, 4F, 2F, 2F, 1F).texOffs(27, 28).addBox(-1F, 4F, 2F, 2F, 1F, 3F).texOffs(87, 36).addBox(-1F, -5F, -5F, 2F, 3F, 1F).texOffs(9, 16).addBox(-1F, -5F, -4F, 2F, 1F, 2F).texOffs(47, 67).addBox(-1F, 2F, -5F, 2F, 3F, 1F).texOffs(0, 16).addBox(-1F, 4F, -4F, 2F, 1F, 2F).texOffs(69, 55).addBox(-1F, -3F, -6F, 2F, 6F, 1F).texOffs(0, 8).addBox(-1F, -6F, -3F, 2F, 1F, 6F).texOffs(49, 0).addBox(-1F, -3F, 5F, 2F, 6F, 1F).texOffs(0, 0).addBox(-1F, 5F, -3F, 2F, 1F, 6F).texOffs(11, 0).addBox(-1F, -1F, -1F, 2F, 2F, 2F).texOffs(65, 82).addBox(-0.5F, -5.5F, -0.5F, 1F, 11F, 1F).texOffs(69, 52).addBox(-0.5F, -0.5F, -5.5F, 1F, 1F, 11F).texOffs(0, 94).addBox(0.5F, -0.5F, -0.5F, 1F, 1F, 1F), PartPose.offset(9F, 18F, -2F));
        PartDefinition p16_cube = p15_wheel_r.addOrReplaceChild("rot_16", CubeListBuilder.create().texOffs(17, 60).addBox(-0.5F, 0.2F, -8.9F, 1F, 1F, 12F), PartPose.offsetAndRotation(0F, -2.5F, 1.5F, 0.7854F, 0F, 0F));
        PartDefinition p17_cube = p15_wheel_r.addOrReplaceChild("rot_17", CubeListBuilder.create().texOffs(54, 55).addBox(-0.5F, 2.3F, -5.2F, 1F, 1F, 12F), PartPose.offsetAndRotation(0F, -2.5F, 1.5F, -0.7854F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        wheelL.xRot = limbSwing * 0.6F;
        wheelR.xRot = limbSwing * 0.6F;
        recoil.z = recoilZ + 5.0F * this.attackTime;
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        root.render(ps, vc, light, overlay, r, g, b, a);
    }
}

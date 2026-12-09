package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.ability.UnitAbilities;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.joml.Vector3f;

import java.util.WeakHashMap;

/**
 * v823: the Marauder model and animations of Reign of Nether (GPL-3.0, SoLegendary; Blockbench export, class MarauderModel + MarauderAnimations),
 * restored as in RoN: idle / walk / run (Bloodlust) / slam attack / swing attack (the big hit, every third attack).
 */
public class MarauderModel<T extends Entity> extends HierarchicalModel<T> {
	// This layer location is baked in MarauderRenderer
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(Aoe2Mod.MODID, "marauder"), "main");
	private final ModelPart body;
	private final ModelPart chest;
	private final ModelPart frontleftskirt;
	private final ModelPart frontrightskirt;
	private final ModelPart backrightskirt;
	private final ModelPart backleftskirt;
	private final ModelPart rightskirt;
	private final ModelPart leftskirt;
	private final ModelPart head;
	private final ModelPart left_ear;
	private final ModelPart right_ear;
	private final ModelPart left_arm;
	private final ModelPart flail;
	private final ModelPart chain1;
	private final ModelPart chain2;
	private final ModelPart chain3;
	private final ModelPart chain4;
	private final ModelPart chain5;
	private final ModelPart chain6;
	private final ModelPart chain7;
	private final ModelPart flail_end;
	private final ModelPart right_arm;
	private final ModelPart left_leg;
	private final ModelPart right_leg;

	public MarauderModel(ModelPart root) {
		this.body = root.getChild("body");
		this.chest = this.body.getChild("chest");
		this.frontleftskirt = this.chest.getChild("frontleftskirt");
		this.frontrightskirt = this.chest.getChild("frontrightskirt");
		this.backrightskirt = this.chest.getChild("backrightskirt");
		this.backleftskirt = this.chest.getChild("backleftskirt");
		this.rightskirt = this.chest.getChild("rightskirt");
		this.leftskirt = this.chest.getChild("leftskirt");
		this.head = this.chest.getChild("head");
		this.left_ear = this.head.getChild("left_ear");
		this.right_ear = this.head.getChild("right_ear");
		this.left_arm = this.chest.getChild("left_arm");
		this.flail = this.left_arm.getChild("flail");
		this.chain1 = this.flail.getChild("chain1");
		this.chain2 = this.chain1.getChild("chain2");
		this.chain3 = this.chain2.getChild("chain3");
		this.chain4 = this.chain3.getChild("chain4");
		this.chain5 = this.chain4.getChild("chain5");
		this.chain6 = this.chain5.getChild("chain6");
		this.chain7 = this.chain6.getChild("chain7");
		this.flail_end = this.chain7.getChild("flail_end");
		this.right_arm = this.chest.getChild("right_arm");
		this.left_leg = this.body.getChild("left_leg");
		this.right_leg = this.body.getChild("right_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, -23.0F, -6.0F, 20.0F, 23.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(0, 35).addBox(-10.0F, -23.0F, -6.0F, 20.0F, 13.0F, 12.0F, new CubeDeformation(0.4F))
		.texOffs(118, 110).addBox(-4.0F, -8.0F, -7.0F, 8.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.0873F, -0.1134F, -0.0436F));

		PartDefinition frontleftskirt = chest.addOrReplaceChild("frontleftskirt", CubeListBuilder.create(), PartPose.offset(5.0F, 0.0F, -6.0F));

		PartDefinition frontleftskirt_r1 = frontleftskirt.addOrReplaceChild("frontleftskirt_r1", CubeListBuilder.create().texOffs(116, 22).addBox(-5.0F, 0.0F, 0.0F, 10.0F, 6.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0873F, 0.0F, 0.0F));

		PartDefinition frontrightskirt = chest.addOrReplaceChild("frontrightskirt", CubeListBuilder.create().texOffs(96, 22).addBox(-5.0F, 0.0F, 0.0F, 10.0F, 6.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 0.0F, -6.0F, -0.1745F, 0.0F, 0.0F));

		PartDefinition backrightskirt = chest.addOrReplaceChild("backrightskirt", CubeListBuilder.create(), PartPose.offset(-5.0F, 0.0F, 6.0F));

		PartDefinition backrightskirt_r1 = backrightskirt.addOrReplaceChild("backrightskirt_r1", CubeListBuilder.create().texOffs(116, 28).addBox(-5.0F, 0.0F, 0.0F, 10.0F, 6.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0436F, 0.0F, 0.0F));

		PartDefinition backleftskirt = chest.addOrReplaceChild("backleftskirt", CubeListBuilder.create(), PartPose.offset(5.0F, 0.0F, 6.0F));

		PartDefinition backleftskirt_r1 = backleftskirt.addOrReplaceChild("backleftskirt_r1", CubeListBuilder.create().texOffs(96, 28).addBox(-5.0F, 0.0F, 0.0F, 10.0F, 6.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0436F, 0.0F, 0.0F));

		PartDefinition rightskirt = chest.addOrReplaceChild("rightskirt", CubeListBuilder.create().texOffs(70, 109).addBox(0.0F, 0.0F, -6.0F, 0.0F, 3.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

		PartDefinition leftskirt = chest.addOrReplaceChild("leftskirt", CubeListBuilder.create().texOffs(94, 109).addBox(0.0F, 0.0F, -6.0F, 0.0F, 3.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(10.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

		PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 60).addBox(-6.0F, -9.0F, -5.0F, 12.0F, 9.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(0, 97).addBox(-6.0F, -9.0F, -5.0F, 12.0F, 7.0F, 6.0F, new CubeDeformation(0.4F))
		.texOffs(110, 50).addBox(-1.5F, -11.0F, -7.1F, 3.0F, 5.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(50, 110).addBox(-3.0F, -6.0F, -9.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(110, 63).addBox(3.0F, -4.0F, -10.0F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(110, 89).addBox(-7.0F, -4.0F, -10.0F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -23.0F, -4.0F, -0.0873F, 0.0873F, 0.0436F));

		PartDefinition left_ear = head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(116, 73).addBox(0.0F, 0.0F, -2.0F, 1.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.5F, -7.0F, 0.0F, 0.0F, 0.0F, -0.6109F));

		PartDefinition right_ear = head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(118, 99).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, -7.0F, 0.0F, 0.0F, 0.0F, 0.6109F));

		PartDefinition left_arm = chest.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(44, 60).addBox(-1.0F, -4.0F, -4.0F, 8.0F, 22.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(98, 34).addBox(3.0F, 9.0F, -5.0F, 5.0F, 5.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(76, 74).addBox(-2.0F, 14.0F, -5.0F, 10.0F, 5.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(76, 89).addBox(1.0F, -5.0F, -5.0F, 7.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(12.0F, -19.0F, 1.0F, -0.1745F, -0.3491F, -0.1745F));

		PartDefinition flail = left_arm.addOrReplaceChild("flail", CubeListBuilder.create(), PartPose.offset(2.9F, -4.0F, 0.0F));

		PartDefinition chain1 = flail.addOrReplaceChild("chain1", CubeListBuilder.create().texOffs(70, 52).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.1F, 0.0F, 0.0F));

		PartDefinition chain2 = chain1.addOrReplaceChild("chain2", CubeListBuilder.create().texOffs(64, 52).addBox(0.0F, 0.0F, -1.5F, 0.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.0F, 0.0F));

		PartDefinition chain3 = chain2.addOrReplaceChild("chain3", CubeListBuilder.create().texOffs(70, 52).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.0F, 0.0F));

		PartDefinition chain4 = chain3.addOrReplaceChild("chain4", CubeListBuilder.create().texOffs(64, 52).addBox(0.0F, 0.0F, -1.5F, 0.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.0F, 0.0F));

		PartDefinition chain5 = chain4.addOrReplaceChild("chain5", CubeListBuilder.create().texOffs(70, 52).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.0F, 0.0F));

		PartDefinition chain6 = chain5.addOrReplaceChild("chain6", CubeListBuilder.create().texOffs(64, 52).addBox(0.0F, 0.0F, -1.5F, 0.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.0F, 0.0F));

		PartDefinition chain7 = chain6.addOrReplaceChild("chain7", CubeListBuilder.create().texOffs(70, 52).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.0F, 0.0F));

		PartDefinition flail_end = chain7.addOrReplaceChild("flail_end", CubeListBuilder.create().texOffs(0, 79).addBox(-4.5F, 3.0F, -4.5F, 9.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, 0.0F));

		PartDefinition spike2_r1 = flail_end.addOrReplaceChild("spike2_r1", CubeListBuilder.create().texOffs(96, 0).addBox(-1.5F, -5.5F, -5.5F, 3.0F, 11.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, -0.7854F, 0.0F, 0.0F));

		PartDefinition spike1_r1 = flail_end.addOrReplaceChild("spike1_r1", CubeListBuilder.create().texOffs(0, 110).addBox(-5.5F, -5.5F, -1.5F, 11.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.0F, 0.0F, 0.7854F));

		PartDefinition right_arm = chest.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(64, 0).addBox(-7.0F, -4.0F, -4.0F, 8.0F, 22.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(36, 90).addBox(-8.0F, -5.0F, -5.0F, 7.0F, 10.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(28, 110).addBox(-7.0F, 6.0F, -4.0F, 3.0F, 9.0F, 8.0F, new CubeDeformation(0.4F)), PartPose.offsetAndRotation(-11.0F, -17.0F, -2.0F, -0.2618F, -0.0873F, 0.1745F));

		PartDefinition left_leg = body.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(64, 30).addBox(-4.6F, -2.0F, -2.0F, 9.0F, 14.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.2F, -12.0F, 0.0F, 0.0F, -0.3054F, 0.0F));

		PartDefinition right_leg = body.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(76, 52).addBox(-4.2691F, -2.0F, -2.0029F, 9.0F, 14.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.2F, -12.0F, -3.0F, 0.0F, -0.0436F, 0.0F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	private static final Vector3f CACHE = new Vector3f();

	/** Client-only attack state of one unit (the model instance is shared by every Marauder). */
	private static final class St { float[] lastPose, from; AnimationDefinition lastSource; float blendStart; boolean blending; boolean wasSwinging; float attackStart = -1000F; float offset; float speed = 1.2F; float len; AnimationDefinition def; int swings; }
	private final WeakHashMap<Entity, St> states = new WeakHashMap<>();

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (!(entity instanceof AoeUnitEntity m)) return;
		St st = states.computeIfAbsent(entity, e -> new St());
		boolean lust = UnitAbilities.bloodlusting(m);
		boolean swinging = m.swinging;
		if (swinging && !st.wasSwinging) {                                  // a new attack: every third one is the big swing (RoN isNextHitBig)
			st.def = st.swings % 3 == 2 ? MarauderAnimations.ATTACK_SWING : MarauderAnimations.ATTACK_SLAM;
			st.swings++;
			st.speed = lust ? 2.0F : 1.2F;
			float windup = lust ? 10.0F : 16.0F;                            // RoN attack windup (ticks): the hit lands at this point of the clip, so start just before it
			st.offset = Math.max(0.0F, windup / 20.0F * st.speed - 0.1F * st.speed);
			st.len = (st.def.lengthInSeconds() - st.offset) / st.speed * 20.0F;
			st.attackStart = ageInTicks;
		}
		st.wasSwinging = swinging;
		float speed = (float) m.getAttributeValue(Attributes.MOVEMENT_SPEED) * 10.0F;
		AnimationDefinition source;
		if (st.def != null && ageInTicks - st.attackStart >= 0.0F && ageInTicks - st.attackStart < st.len) {
			long ms = (long) ((st.offset + (ageInTicks - st.attackStart) / 20.0F * st.speed) * 1000.0F);
			KeyframeAnimations.animate(this, st.def, ms, 1.0F, CACHE);
			source = st.def;
		} else if (limbSwingAmount > 0.001F && !entity.isInWaterOrBubble()) {
			float s = lust ? speed * 0.4F : speed;
			KeyframeAnimations.animate(this, lust ? MarauderAnimations.RUN : MarauderAnimations.WALK, (long) (limbSwing * 50.0F * s), Math.min(limbSwingAmount * s, 1.0F), CACHE);
			source = lust ? MarauderAnimations.RUN : MarauderAnimations.WALK;
		} else {
			KeyframeAnimations.animate(this, MarauderAnimations.IDLE, (long) (ageInTicks / 20.0F * 1000.0F), 1.0F, CACHE);
			source = MarauderAnimations.IDLE;
		}
		finishPose(st, source, ageInTicks);
	}

	// ---- RoN KeyframeHierarchicalModel.finishPose: animations are offsets from the default pose, so changing clip crossfades from the last rendered pose (8 ticks, a third of that into the attacks)
	private static final int BLEND_TICKS = 8, FLOATS = 9;

	private void finishPose(St st, AnimationDefinition source, float ageInTicks) {
		java.util.List<ModelPart> parts = this.root().getAllParts().toList();
		int size = parts.size() * FLOATS;
		if (st.lastPose == null || st.lastPose.length != size) {
			st.lastPose = new float[size]; st.from = new float[size]; st.lastSource = source; st.blending = false;
			capture(parts, st.lastPose);
			return;
		}
		if (source != st.lastSource) {
			System.arraycopy(st.lastPose, 0, st.from, 0, size);
			st.blendStart = ageInTicks; st.blending = true; st.lastSource = source;
		}
		if (st.blending) {
			int ticks = source != null && !source.looping() ? Math.max(1, BLEND_TICKS / 3) : BLEND_TICKS;
			float t = (ageInTicks - st.blendStart) / ticks;
			if (t >= 1.0F || t < 0.0F) st.blending = false;
			else blend(parts, st.from, t * t * (3.0F - 2.0F * t));
		}
		capture(parts, st.lastPose);
	}

	private static void capture(java.util.List<ModelPart> parts, float[] out) {
		for (int i = 0; i < parts.size(); i++) {
			ModelPart p = parts.get(i); int o = i * FLOATS;
			out[o] = p.x; out[o + 1] = p.y; out[o + 2] = p.z; out[o + 3] = p.xRot; out[o + 4] = p.yRot; out[o + 5] = p.zRot; out[o + 6] = p.xScale; out[o + 7] = p.yScale; out[o + 8] = p.zScale;
		}
	}

	private static void blend(java.util.List<ModelPart> parts, float[] from, float a) {
		for (int i = 0; i < parts.size(); i++) {
			ModelPart p = parts.get(i); int o = i * FLOATS;
			p.x = net.minecraft.util.Mth.lerp(a, from[o], p.x); p.y = net.minecraft.util.Mth.lerp(a, from[o + 1], p.y); p.z = net.minecraft.util.Mth.lerp(a, from[o + 2], p.z);
			p.xRot = net.minecraft.util.Mth.lerp(a, from[o + 3], p.xRot); p.yRot = net.minecraft.util.Mth.lerp(a, from[o + 4], p.yRot); p.zRot = net.minecraft.util.Mth.lerp(a, from[o + 5], p.zRot);
			p.xScale = net.minecraft.util.Mth.lerp(a, from[o + 6], p.xScale); p.yScale = net.minecraft.util.Mth.lerp(a, from[o + 7], p.yScale); p.zScale = net.minecraft.util.Mth.lerp(a, from[o + 8], p.zScale);
		}
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		body.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	@Override
	public ModelPart root() {
		return body;
	}
}

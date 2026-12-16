package com.solegendary.reignofnether.unit.modelling.renderers;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.player.PlayerColors;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.AshigaruUnit;
import com.solegendary.reignofnether.unit.units.villagers.FieldMedicUnit;
import com.solegendary.reignofnether.unit.units.villagers.KnightUnit;
import com.solegendary.reignofnether.unit.units.villagers.SwordmanUnit;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** ROCE (Villager armour V3, ported from the old mod): Swordman, Musketeer, Knight and Field Medic wear a full armour body on the
 *  villager head. The head and face stay the villager's own (drawn by the base model); only the armour is drawn here, so there is no second face.
 *  Models: Blockbench exports as Java cubes on a 256x256 atlas (textures/entities/roce/oath_*.png, team colours red / green / purple). */
public final class RoceOath {
    private RoceOath() {}

    /** 0 = none, 1 Swordman, 2 Musketeer, 3 Knight, 4 Field Medic. */
    public static int role(Entity e) {
        if (e instanceof SwordmanUnit) return 1;
        if (e instanceof AshigaruUnit) return 2;
        if (e instanceof KnightUnit) return 3;
        if (e instanceof FieldMedicUnit) return 4;
        return 0;
    }

    private static final java.util.Map<String, ResourceLocation> CACHE = new java.util.HashMap<>();

    public static ResourceLocation skin(Entity e, int role) {
        String suffix = "";
        if (e instanceof Unit u) {
            int id = PlayerColors.getPlayerColorId(u.getOwnerName());
            if (id == PlayerColors.COLOR_RED.id) suffix = "_red";
            else if (id == PlayerColors.COLOR_GREEN.id || id == PlayerColors.COLOR_LIME.id) suffix = "_green";
            else if (id == PlayerColors.COLOR_PURPLE.id || id == PlayerColors.COLOR_MAGENTA.id) suffix = "_purple";
        }
        String key = (role == 1 ? "swordman" : role == 2 ? "musketeer" : role == 3 ? "knight" : "field_medic") + suffix;
        return CACHE.computeIfAbsent(key, k -> ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/oath_" + k + ".png"));
    }

    static ModelPart swordman() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(42, 0).addBox(-4.5F, -10.15F, -4.5F, 9F, 4F, 9F, new CubeDeformation(0.027F))
            .texOffs(79, 0).addBox(-3.5F, -11.15F, -3.5F, 7F, 1F, 7F, new CubeDeformation(0.036F))
            .texOffs(108, 0).addBox(-5.0F, -7.1F, -5.0F, 10F, 1F, 10F, new CubeDeformation(0.045F))
            .texOffs(149, 0).addBox(-4.5F, -8.1F, -4.7F, 9F, 1F, 1F, new CubeDeformation(0.054F))
            .texOffs(170, 0).addBox(-1.0F, -8.2F, -5.4F, 2F, 2F, 1F, new CubeDeformation(0.063F))
            .texOffs(177, 0).addBox(-0.5F, -10.15F, -4.6F, 1F, 2F, 1F, new CubeDeformation(0.072F))
            .texOffs(182, 0).addBox(-1.0F, -12.15F, -2.0F, 2F, 1F, 6F, new CubeDeformation(0.081F))
            .texOffs(199, 0).addBox(-1.0F, -13.15F, -1.0F, 2F, 1F, 5F, new CubeDeformation(0.09F))
            .texOffs(214, 0).addBox(-1.0F, -14.15F, 0.0F, 2F, 1F, 4F, new CubeDeformation(0.099F))
            .texOffs(227, 0).addBox(-1.0F, -12.3F, 4.0F, 2F, 2F, 1F, new CubeDeformation(0.108F))
            .texOffs(234, 0).addBox(-4.5F, -6.3F, 3.65F, 9F, 6F, 1F, new CubeDeformation(0.117F))
            .texOffs(0, 19).addBox(3.82F, -6F, -4.0F, 1F, 5F, 8F, new CubeDeformation(0.126F))
            .texOffs(19, 19).addBox(3.65F, -1F, -2.0F, 1F, 1F, 6F, new CubeDeformation(0.135F))
            .texOffs(34, 19).addBox(4.25F, -5F, -2.5F, 1F, 1F, 1F, new CubeDeformation(0.144F))
            .texOffs(39, 19).addBox(-4.82F, -6F, -4.0F, 1F, 5F, 8F, new CubeDeformation(0.153F))
            .texOffs(58, 19).addBox(-4.65F, -1F, -2.0F, 1F, 1F, 6F, new CubeDeformation(0.162F))
            .texOffs(73, 19).addBox(-5.25F, -5F, -2.5F, 1F, 1F, 1F, new CubeDeformation(0.171F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(78, 19).addBox(-4.0F, 0F, -3.0F, 8F, 12F, 6F, new CubeDeformation(0.009F))
            .texOffs(107, 19).addBox(-4.0F, 1F, -3.5F, 8F, 8F, 7F, new CubeDeformation(0.018F))
            .texOffs(138, 19).addBox(-4.5F, 8.7F, -4.0F, 9F, 2F, 8F, new CubeDeformation(0.027F))
            .texOffs(173, 19).addBox(-1.0F, 8.7F, -4.5F, 2F, 2F, 1F, new CubeDeformation(0.036F))
            .texOffs(180, 19).addBox(-0.5F, 9.2F, -5.15F, 1F, 1F, 1F, new CubeDeformation(0.045F))
            .texOffs(185, 19).addBox(-4.5F, 11F, -3.5F, 9F, 3F, 7F, new CubeDeformation(0.054F))
            .texOffs(218, 19).addBox(-3.0F, 1.8F, -4.3F, 6F, 7F, 1F, new CubeDeformation(0.063F))
            .texOffs(0, 38).addBox(-4.5F, 0.85F, -4.0F, 9F, 1F, 8F, new CubeDeformation(0.072F))
            .texOffs(35, 38).addBox(-3.0F, 10.75F, -3.85F, 6F, 5F, 1F, new CubeDeformation(0.081F))
            .texOffs(50, 38).addBox(-3.0F, 15F, -3.9F, 6F, 1F, 1F, new CubeDeformation(0.09F))
            .texOffs(65, 38).addBox(-4.0F, 2F, 3.85F, 8F, 12F, 1F, new CubeDeformation(0.099F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(178, 38).addBox(-3.0F, -2F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.011000000000000001F))
            .texOffs(195, 38).addBox(-3.0F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.0020000000000000018F))
            .texOffs(214, 38).addBox(-3.0F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.006999999999999999F))
            .texOffs(233, 38).addBox(-3.0F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.015999999999999997F))
            .texOffs(0, 55).addBox(-4.0F, -1.5F, -3.0F, 5F, 4F, 6F, new CubeDeformation(0.024999999999999998F))
            .texOffs(23, 55).addBox(-4.0F, -2.4F, -3.5F, 5F, 2F, 7F, new CubeDeformation(0.034F))
            .texOffs(48, 55).addBox(-4.0F, 1.65F, -3.0F, 5F, 1F, 6F, new CubeDeformation(0.043F))
            .texOffs(71, 55).addBox(-2.0F, -0.2F, -3.65F, 1F, 1F, 1F, new CubeDeformation(0.05199999999999999F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(170, 55).addBox(-1.0F, -2F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.011000000000000001F))
            .texOffs(187, 55).addBox(-1.0F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.0020000000000000018F))
            .texOffs(206, 55).addBox(-1.0F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.006999999999999999F))
            .texOffs(225, 55).addBox(-1.0F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.015999999999999997F))
            .texOffs(0, 72).addBox(-1.0F, -1.5F, -3.0F, 5F, 4F, 6F, new CubeDeformation(0.024999999999999998F))
            .texOffs(23, 72).addBox(-1.0F, -2.4F, -3.5F, 5F, 2F, 7F, new CubeDeformation(0.034F))
            .texOffs(48, 72).addBox(-1.0F, 1.65F, -3.0F, 5F, 1F, 6F, new CubeDeformation(0.043F))
            .texOffs(71, 72).addBox(1.0F, -0.2F, -3.65F, 1F, 1F, 1F, new CubeDeformation(0.05199999999999999F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(84, 38).addBox(-2.0F, 0F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(101, 38).addBox(-2.0F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037000000000000005F))
            .texOffs(120, 38).addBox(-2.0F, 10F, -3.5F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(141, 38).addBox(-2.0F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019000000000000003F))
            .texOffs(160, 38).addBox(-1.0F, 6F, -2.75F, 2F, 4F, 1F, new CubeDeformation(-0.010000000000000002F))
            .texOffs(167, 38).addBox(-2.0F, 11F, -3.65F, 4F, 1F, 1F, new CubeDeformation(-0.0010000000000000009F)), PartPose.offset(-2F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(76, 55).addBox(-2.0F, 0F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(93, 55).addBox(-2.0F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037000000000000005F))
            .texOffs(112, 55).addBox(-2.0F, 10F, -3.5F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(133, 55).addBox(-2.0F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019000000000000003F))
            .texOffs(152, 55).addBox(-1.0F, 6F, -2.75F, 2F, 4F, 1F, new CubeDeformation(-0.010000000000000002F))
            .texOffs(159, 55).addBox(-2.0F, 11F, -3.65F, 4F, 1F, 1F, new CubeDeformation(-0.0010000000000000009F)), PartPose.offset(2F, 12F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }
    static ModelPart musketeer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(42, 0).addBox(-5.0F, -10.15F, -5.0F, 10F, 4F, 10F, new CubeDeformation(0.027F))
            .texOffs(83, 0).addBox(-4.0F, -11F, -4.0F, 8F, 1F, 9F, new CubeDeformation(0.036F))
            .texOffs(118, 0).addBox(-5.0F, -8.3F, -6.0F, 10F, 2F, 2F, new CubeDeformation(0.045F))
            .texOffs(143, 0).addBox(-1.0F, -7.3F, -6.5F, 2F, 1F, 1F, new CubeDeformation(0.054F))
            .texOffs(150, 0).addBox(-5.0F, -6F, 3.5F, 10F, 6F, 2F, new CubeDeformation(0.063F))
            .texOffs(175, 0).addBox(-3.0F, -9F, -5.5F, 6F, 1F, 1F, new CubeDeformation(0.072F))
            .texOffs(190, 0).addBox(4.0F, -6.1F, -4.5F, 1F, 6F, 9F, new CubeDeformation(0.081F))
            .texOffs(211, 0).addBox(4.0F, -6F, -4.7F, 1F, 6F, 1F, new CubeDeformation(0.09F))
            .texOffs(216, 0).addBox(4.0F, -2F, -5.35F, 1F, 1F, 1F, new CubeDeformation(0.099F))
            .texOffs(221, 0).addBox(-5.0F, -6.1F, -4.5F, 1F, 6F, 9F, new CubeDeformation(0.108F))
            .texOffs(242, 0).addBox(-5.0F, -6F, -4.7F, 1F, 6F, 1F, new CubeDeformation(0.117F))
            .texOffs(247, 0).addBox(-5.0F, -2F, -5.35F, 1F, 1F, 1F, new CubeDeformation(0.126F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 19).addBox(-4.0F, 0F, -3.0F, 8F, 12F, 6F, new CubeDeformation(0.009F))
            .texOffs(29, 19).addBox(-4.0F, 1F, -3.5F, 8F, 8F, 7F, new CubeDeformation(0.018F))
            .texOffs(60, 19).addBox(-4.5F, 8.7F, -4.0F, 9F, 2F, 8F, new CubeDeformation(0.027F))
            .texOffs(95, 19).addBox(-1.0F, 8.7F, -4.5F, 2F, 2F, 1F, new CubeDeformation(0.036F))
            .texOffs(102, 19).addBox(-0.5F, 9.2F, -5.15F, 1F, 1F, 1F, new CubeDeformation(0.045F))
            .texOffs(107, 19).addBox(-4.5F, 11F, -3.5F, 9F, 3F, 7F, new CubeDeformation(0.054F))
            .texOffs(140, 19).addBox(-5.0F, 0.2F, -4.5F, 10F, 2F, 9F, new CubeDeformation(0.063F))
            .texOffs(179, 19).addBox(-3.5F, 2.1F, -4.0F, 7F, 1F, 1F, new CubeDeformation(0.072F))
            .texOffs(196, 19).addBox(-3.5F, 0.2F, -4.9F, 2F, 2F, 1F, new CubeDeformation(0.081F))
            .texOffs(203, 19).addBox(-4.0F, 3F, 3.8F, 8F, 8F, 4F, new CubeDeformation(0.09F))
            .texOffs(228, 19).addBox(-5.0F, 0.1F, 4.5F, 10F, 3F, 3F, new CubeDeformation(0.099F))
            .texOffs(0, 38).addBox(2.5F, -0.6F, 4.0F, 1F, 4F, 4F, new CubeDeformation(0.108F))
            .texOffs(11, 38).addBox(2.0F, 8.1F, -4.65F, 2F, 3F, 1F, new CubeDeformation(0.117F))
            .texOffs(18, 38).addBox(2.5F, 8.5F, -5.25F, 1F, 1F, 1F, new CubeDeformation(0.126F))
            .texOffs(23, 38).addBox(-3.5F, -0.6F, 4.0F, 1F, 4F, 4F, new CubeDeformation(0.135F))
            .texOffs(34, 38).addBox(-4.0F, 8.1F, -4.65F, 2F, 3F, 1F, new CubeDeformation(0.144F))
            .texOffs(41, 38).addBox(-3.5F, 8.5F, -5.25F, 1F, 1F, 1F, new CubeDeformation(0.153F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(140, 38).addBox(-3.0F, -2F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.011000000000000001F))
            .texOffs(157, 38).addBox(-3.0F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.0020000000000000018F))
            .texOffs(176, 38).addBox(-3.0F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.006999999999999999F))
            .texOffs(195, 38).addBox(-3.0F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.015999999999999997F))
            .texOffs(214, 38).addBox(-4.0F, -1.5F, -3.0F, 5F, 4F, 6F, new CubeDeformation(0.024999999999999998F))
            .texOffs(0, 55).addBox(-4.0F, -2.4F, -3.5F, 5F, 2F, 7F, new CubeDeformation(0.034F))
            .texOffs(25, 55).addBox(-4.0F, 1.65F, -3.0F, 5F, 1F, 6F, new CubeDeformation(0.043F))
            .texOffs(48, 55).addBox(-2.0F, -0.2F, -3.65F, 1F, 1F, 1F, new CubeDeformation(0.05199999999999999F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(147, 55).addBox(-1.0F, -2F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.011000000000000001F))
            .texOffs(164, 55).addBox(-1.0F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.0020000000000000018F))
            .texOffs(183, 55).addBox(-1.0F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.006999999999999999F))
            .texOffs(202, 55).addBox(-1.0F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.015999999999999997F))
            .texOffs(221, 55).addBox(-1.0F, -1.5F, -3.0F, 5F, 4F, 6F, new CubeDeformation(0.024999999999999998F))
            .texOffs(0, 72).addBox(-1.0F, -2.4F, -3.5F, 5F, 2F, 7F, new CubeDeformation(0.034F))
            .texOffs(25, 72).addBox(-1.0F, 1.65F, -3.0F, 5F, 1F, 6F, new CubeDeformation(0.043F))
            .texOffs(48, 72).addBox(1.0F, -0.2F, -3.65F, 1F, 1F, 1F, new CubeDeformation(0.05199999999999999F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(46, 38).addBox(-2.0F, 0F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(63, 38).addBox(-2.0F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037000000000000005F))
            .texOffs(82, 38).addBox(-2.0F, 10F, -3.5F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(103, 38).addBox(-2.0F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019000000000000003F))
            .texOffs(122, 38).addBox(-1.0F, 6F, -2.75F, 2F, 4F, 1F, new CubeDeformation(-0.010000000000000002F))
            .texOffs(129, 38).addBox(-2.0F, 11F, -3.65F, 4F, 1F, 1F, new CubeDeformation(-0.0010000000000000009F)), PartPose.offset(-2F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(53, 55).addBox(-2.0F, 0F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(70, 55).addBox(-2.0F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037000000000000005F))
            .texOffs(89, 55).addBox(-2.0F, 10F, -3.5F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(110, 55).addBox(-2.0F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019000000000000003F))
            .texOffs(129, 55).addBox(-1.0F, 6F, -2.75F, 2F, 4F, 1F, new CubeDeformation(-0.010000000000000002F))
            .texOffs(136, 55).addBox(-2.0F, 11F, -3.65F, 4F, 1F, 1F, new CubeDeformation(-0.0010000000000000009F)), PartPose.offset(2F, 12F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }
    static ModelPart knight() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(42, 0).addBox(-4.5F, -10.15F, -4.5F, 9F, 4F, 9F, new CubeDeformation(0.027F))
            .texOffs(79, 0).addBox(-4.0F, -11.8F, -4.0F, 8F, 2F, 8F, new CubeDeformation(0.036F))
            .texOffs(112, 0).addBox(-5.0F, -7.15F, -5.0F, 10F, 1F, 10F, new CubeDeformation(0.045F))
            .texOffs(153, 0).addBox(-4.0F, -8.2F, -4.75F, 8F, 1F, 1F, new CubeDeformation(0.054F))
            .texOffs(172, 0).addBox(-1.0F, -11F, -5.2F, 2F, 4F, 1F, new CubeDeformation(0.063F))
            .texOffs(179, 0).addBox(-0.5F, -8.55F, -5.7F, 1F, 2F, 1F, new CubeDeformation(0.072F))
            .texOffs(184, 0).addBox(-1.0F, -12.6F, -3.5F, 2F, 1F, 7F, new CubeDeformation(0.081F))
            .texOffs(203, 0).addBox(-4.5F, -6F, 3.7F, 9F, 6F, 1F, new CubeDeformation(0.09F))
            .texOffs(224, 0).addBox(3.8F, -6.8F, -4.0F, 1F, 6F, 8F, new CubeDeformation(0.099F))
            .texOffs(243, 0).addBox(3.9F, -5.3F, -4.23F, 1F, 5F, 2F, new CubeDeformation(0.108F))
            .texOffs(0, 19).addBox(4.3F, -8F, -1.5F, 1F, 3F, 3F, new CubeDeformation(0.117F))
            .texOffs(9, 19).addBox(4.8F, -8F, -1.0F, 1F, 2F, 2F, new CubeDeformation(0.126F))
            .texOffs(16, 19).addBox(5.1F, -10F, -1.3F, 1F, 2F, 3F, new CubeDeformation(0.135F))
            .texOffs(25, 19).addBox(5.1F, -12F, 0.0F, 1F, 2F, 2F, new CubeDeformation(0.144F))
            .texOffs(32, 19).addBox(5.1F, -13F, 1.0F, 1F, 1F, 1F, new CubeDeformation(0.153F))
            .texOffs(37, 19).addBox(-4.8F, -6.8F, -4.0F, 1F, 6F, 8F, new CubeDeformation(0.162F))
            .texOffs(56, 19).addBox(-4.9F, -5.3F, -4.23F, 1F, 5F, 2F, new CubeDeformation(0.171F))
            .texOffs(63, 19).addBox(-5.3F, -8F, -1.5F, 1F, 3F, 3F, new CubeDeformation(0.18F))
            .texOffs(72, 19).addBox(-5.8F, -8F, -1.0F, 1F, 2F, 2F, new CubeDeformation(0.189F))
            .texOffs(79, 19).addBox(-6.1F, -10F, -1.3F, 1F, 2F, 3F, new CubeDeformation(0.198F))
            .texOffs(88, 19).addBox(-6.1F, -12F, 0.0F, 1F, 2F, 2F, new CubeDeformation(0.207F))
            .texOffs(95, 19).addBox(-6.1F, -13F, 1.0F, 1F, 1F, 1F, new CubeDeformation(0.216F))
            .texOffs(100, 19).addBox(-1.0F, -14.35F, -1.0F, 2F, 2F, 6F, new CubeDeformation(0.225F))
            .texOffs(117, 19).addBox(-1.0F, -15.25F, 1.0F, 2F, 2F, 4F, new CubeDeformation(0.234F))
            .texOffs(130, 19).addBox(-1.0F, -13.5F, 4.0F, 2F, 4F, 2F, new CubeDeformation(0.243F))
            .texOffs(139, 19).addBox(-1.0F, -10.2F, 5.0F, 2F, 3F, 1F, new CubeDeformation(0.252F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(146, 19).addBox(-4.0F, 0F, -3.0F, 8F, 12F, 6F, new CubeDeformation(0.009F))
            .texOffs(175, 19).addBox(-4.0F, 1F, -3.5F, 8F, 8F, 7F, new CubeDeformation(0.018F))
            .texOffs(206, 19).addBox(-3.0F, 2F, -4.1F, 6F, 7F, 1F, new CubeDeformation(0.027F))
            .texOffs(221, 19).addBox(-4.5F, 1F, -4.0F, 9F, 1F, 8F, new CubeDeformation(0.036F))
            .texOffs(0, 38).addBox(-2.0F, 1.8F, -4.5F, 4F, 1F, 1F, new CubeDeformation(0.045F))
            .texOffs(11, 38).addBox(-4.5F, 8.8F, -4.0F, 9F, 2F, 8F, new CubeDeformation(0.054F))
            .texOffs(46, 38).addBox(-1.5F, 8.9F, -4.65F, 3F, 2F, 1F, new CubeDeformation(0.063F))
            .texOffs(55, 38).addBox(-0.5F, 9.45F, -5.15F, 1F, 1F, 1F, new CubeDeformation(0.072F))
            .texOffs(60, 38).addBox(-4.0F, 10.7F, -3.5F, 8F, 2F, 7F, new CubeDeformation(0.081F))
            .texOffs(91, 38).addBox(0.6F, 10.4F, -4.0F, 3F, 4F, 1F, new CubeDeformation(0.09F))
            .texOffs(100, 38).addBox(0.6F, 14F, -4.0F, 3F, 1F, 1F, new CubeDeformation(0.099F))
            .texOffs(109, 38).addBox(-3.6F, 10.4F, -4.0F, 3F, 4F, 1F, new CubeDeformation(0.108F))
            .texOffs(118, 38).addBox(-3.6F, 14F, -4.0F, 3F, 1F, 1F, new CubeDeformation(0.117F))
            .texOffs(127, 38).addBox(-4.0F, 1F, 4.0F, 8F, 12F, 1F, new CubeDeformation(0.126F))
            .texOffs(146, 38).addBox(-4.0F, 13F, 4.0F, 8F, 1F, 1F, new CubeDeformation(0.135F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(0, 55).addBox(-3.0F, -2F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.011000000000000001F))
            .texOffs(17, 55).addBox(-3.0F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.0020000000000000018F))
            .texOffs(36, 55).addBox(-3.0F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.006999999999999999F))
            .texOffs(55, 55).addBox(-3.0F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.015999999999999997F))
            .texOffs(74, 55).addBox(-4.1F, -1F, -3.0F, 5F, 4F, 6F, new CubeDeformation(0.024999999999999998F))
            .texOffs(97, 55).addBox(-4.2F, -1F, -3.5F, 5F, 3F, 7F, new CubeDeformation(0.034F))
            .texOffs(122, 55).addBox(-4.8F, -1F, -3.5F, 6F, 1F, 7F, new CubeDeformation(0.043F))
            .texOffs(149, 55).addBox(-4.8F, -3F, -3.5F, 6F, 2F, 7F, new CubeDeformation(0.05199999999999999F))
            .texOffs(176, 55).addBox(-3.8F, -3.8F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.061F))
            .texOffs(195, 55).addBox(-2.2F, 0.5F, -4.1F, 1F, 1F, 1F, new CubeDeformation(0.06999999999999999F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(33, 72).addBox(-1.0F, -2F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.011000000000000001F))
            .texOffs(50, 72).addBox(-1.0F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.0020000000000000018F))
            .texOffs(69, 72).addBox(-1.0F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.006999999999999999F))
            .texOffs(88, 72).addBox(-1.0F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.015999999999999997F))
            .texOffs(107, 72).addBox(-0.9F, -1F, -3.0F, 5F, 4F, 6F, new CubeDeformation(0.024999999999999998F))
            .texOffs(130, 72).addBox(-0.8F, -1F, -3.5F, 5F, 3F, 7F, new CubeDeformation(0.034F))
            .texOffs(155, 72).addBox(-1.2F, -1F, -3.5F, 6F, 1F, 7F, new CubeDeformation(0.043F))
            .texOffs(182, 72).addBox(-1.2F, -3F, -3.5F, 6F, 2F, 7F, new CubeDeformation(0.05199999999999999F))
            .texOffs(209, 72).addBox(-0.2F, -3.8F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.061F))
            .texOffs(228, 72).addBox(1.2F, 0.5F, -4.1F, 1F, 1F, 1F, new CubeDeformation(0.06999999999999999F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(165, 38).addBox(-2.0F, 0F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(182, 38).addBox(-2.0F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037000000000000005F))
            .texOffs(201, 38).addBox(-2.0F, 10F, -3.6F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(222, 38).addBox(-2.0F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019000000000000003F))
            .texOffs(241, 38).addBox(-1.0F, 7F, -2.85F, 2F, 1F, 1F, new CubeDeformation(-0.010000000000000002F))
            .texOffs(248, 38).addBox(-1.0F, 8F, -2.75F, 2F, 2F, 1F, new CubeDeformation(-0.0010000000000000009F)), PartPose.offset(-2F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(200, 55).addBox(-2.0F, 0F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(217, 55).addBox(-2.0F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037000000000000005F))
            .texOffs(236, 55).addBox(-2.0F, 10F, -3.6F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(0, 72).addBox(-2.0F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019000000000000003F))
            .texOffs(19, 72).addBox(-1.0F, 7F, -2.85F, 2F, 1F, 1F, new CubeDeformation(-0.010000000000000002F))
            .texOffs(26, 72).addBox(-1.0F, 8F, -2.75F, 2F, 2F, 1F, new CubeDeformation(-0.0010000000000000009F)), PartPose.offset(2F, 12F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }
    static ModelPart field_medic() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(42, 0).addBox(-4.5F, -10.15F, -4.5F, 9F, 4F, 9F, new CubeDeformation(0.027F))
            .texOffs(79, 0).addBox(-4.0F, -11.1F, -3.65F, 8F, 1F, 8F, new CubeDeformation(0.036F))
            .texOffs(112, 0).addBox(-4.5F, -6.2F, 3.15F, 9F, 6F, 2F, new CubeDeformation(0.045F))
            .texOffs(135, 0).addBox(-5.0F, -7.1F, -5.0F, 10F, 1F, 10F, new CubeDeformation(0.054F))
            .texOffs(176, 0).addBox(-2.5F, -10.25F, -5.15F, 5F, 4F, 1F, new CubeDeformation(0.063F))
            .texOffs(189, 0).addBox(-1.5F, -8.1F, 4.0F, 3F, 2F, 2F, new CubeDeformation(0.072F))
            .texOffs(200, 0).addBox(3.72F, -6.2F, -3.0F, 1F, 6F, 7F, new CubeDeformation(0.081F))
            .texOffs(217, 0).addBox(4.08F, -5F, -3.0F, 1F, 1F, 1F, new CubeDeformation(0.09F))
            .texOffs(222, 0).addBox(3.8F, -6.2F, 2.9F, 1F, 6F, 1F, new CubeDeformation(0.099F))
            .texOffs(227, 0).addBox(-4.72F, -6.2F, -3.0F, 1F, 6F, 7F, new CubeDeformation(0.108F))
            .texOffs(244, 0).addBox(-5.08F, -5F, -3.0F, 1F, 1F, 1F, new CubeDeformation(0.117F))
            .texOffs(249, 0).addBox(-4.8F, -6.2F, 2.9F, 1F, 6F, 1F, new CubeDeformation(0.126F))
            .texOffs(0, 19).addBox(-1.5F, -7F, 4.75F, 1F, 5F, 1F, new CubeDeformation(0.135F))
            .texOffs(5, 19).addBox(0.5F, -7F, 4.75F, 1F, 4F, 1F, new CubeDeformation(0.144F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(10, 19).addBox(-4.0F, 0F, -3.0F, 8F, 12F, 6F, new CubeDeformation(0.009F))
            .texOffs(39, 19).addBox(-3.0F, 2F, -3.5F, 6F, 11F, 1F, new CubeDeformation(0.018F))
            .texOffs(54, 19).addBox(-4.5F, 0F, -3.5F, 9F, 2F, 7F, new CubeDeformation(0.027F))
            .texOffs(87, 19).addBox(-2.5F, 2F, -3.92F, 5F, 1F, 1F, new CubeDeformation(0.036F))
            .texOffs(100, 19).addBox(-4.5F, 7.9F, -4.0F, 9F, 2F, 8F, new CubeDeformation(0.045F))
            .texOffs(135, 19).addBox(-1.0F, 7.8F, -4.65F, 2F, 2F, 1F, new CubeDeformation(0.054F))
            .texOffs(142, 19).addBox(-4.0F, 3F, 3.0F, 8F, 8F, 4F, new CubeDeformation(0.063F))
            .texOffs(167, 19).addBox(-4.0F, 1.3F, 4.0F, 8F, 2F, 3F, new CubeDeformation(0.072F))
            .texOffs(190, 19).addBox(2.0F, 0.6F, 3.5F, 1F, 3F, 4F, new CubeDeformation(0.081F))
            .texOffs(201, 19).addBox(2.0F, 3F, -4.1F, 1F, 5F, 1F, new CubeDeformation(0.09F))
            .texOffs(206, 19).addBox(2.0F, 6F, -4.45F, 1F, 1F, 1F, new CubeDeformation(0.099F))
            .texOffs(211, 19).addBox(-3.0F, 0.6F, 3.5F, 1F, 3F, 4F, new CubeDeformation(0.108F))
            .texOffs(222, 19).addBox(-3.0F, 3F, -4.1F, 1F, 5F, 1F, new CubeDeformation(0.117F))
            .texOffs(227, 19).addBox(-3.0F, 6F, -4.45F, 1F, 1F, 1F, new CubeDeformation(0.126F))
            .texOffs(232, 19).addBox(1.5F, 8.2F, -5.0F, 3F, 3F, 2F, new CubeDeformation(0.135F))
            .texOffs(243, 19).addBox(1.5F, 8.35F, -5.5F, 3F, 1F, 1F, new CubeDeformation(0.144F))
            .texOffs(0, 38).addBox(-4.5F, 11F, -3.5F, 9F, 4F, 7F, new CubeDeformation(0.153F))
            .texOffs(33, 38).addBox(-3.0F, 11F, -4.2F, 6F, 4F, 1F, new CubeDeformation(0.162F))
            .texOffs(48, 38).addBox(-3.0F, 14F, -4.75F, 6F, 1F, 1F, new CubeDeformation(0.171F))
            .texOffs(63, 38).addBox(3.0F, 4F, 4.0F, 2F, 5F, 2F, new CubeDeformation(0.18F))
            .texOffs(72, 38).addBox(3.0F, 6F, 4.0F, 2F, 1F, 2F, new CubeDeformation(0.189F))
            .texOffs(81, 38).addBox(-5.0F, 4F, 4.0F, 2F, 5F, 2F, new CubeDeformation(0.198F))
            .texOffs(90, 38).addBox(-5.0F, 6F, 4.0F, 2F, 1F, 2F, new CubeDeformation(0.207F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(182, 38).addBox(-3.0F, -2F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.011000000000000001F))
            .texOffs(199, 38).addBox(-3.0F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.0020000000000000018F))
            .texOffs(218, 38).addBox(-3.0F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.006999999999999999F))
            .texOffs(237, 38).addBox(-3.0F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.015999999999999997F))
            .texOffs(0, 55).addBox(-3.0F, -1F, -2.5F, 4F, 4F, 5F, new CubeDeformation(0.024999999999999998F))
            .texOffs(19, 55).addBox(-3.0F, -2F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.034F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(121, 55).addBox(-1.0F, -2F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.011000000000000001F))
            .texOffs(138, 55).addBox(-1.0F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.0020000000000000018F))
            .texOffs(157, 55).addBox(-1.0F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.006999999999999999F))
            .texOffs(176, 55).addBox(-1.0F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.015999999999999997F))
            .texOffs(195, 55).addBox(-1.0F, -1F, -2.5F, 4F, 4F, 5F, new CubeDeformation(0.024999999999999998F))
            .texOffs(214, 55).addBox(-1.0F, -2F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.034F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(99, 38).addBox(-2.0F, 0F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(116, 38).addBox(-2.0F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037000000000000005F))
            .texOffs(135, 38).addBox(-2.0F, 10F, -3.6F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(156, 38).addBox(-2.0F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019000000000000003F))
            .texOffs(175, 38).addBox(-1.0F, 7F, -2.85F, 2F, 1F, 1F, new CubeDeformation(-0.010000000000000002F)), PartPose.offset(-2F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(38, 55).addBox(-2.0F, 0F, -2.0F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(55, 55).addBox(-2.0F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037000000000000005F))
            .texOffs(74, 55).addBox(-2.0F, 10F, -3.6F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(95, 55).addBox(-2.0F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019000000000000003F))
            .texOffs(114, 55).addBox(-1.0F, 7F, -2.85F, 2F, 1F, 1F, new CubeDeformation(-0.010000000000000002F)), PartPose.offset(2F, 12F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }
}

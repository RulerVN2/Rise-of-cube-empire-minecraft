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

    /** 0 = none, 1 Swordman, 2 Musketeer, 3 Knight, 4 Field Medic, 5 Rocket Soldier, 6 Raider and 7 Provoker (Mounted Crossbowman; these two are full-body models that include their own head). */
    public static int role(Entity e) {
        if (e instanceof SwordmanUnit) return 1;
        if (e instanceof AshigaruUnit) return 2;
        if (e instanceof KnightUnit) return 3;
        if (e instanceof FieldMedicUnit) return 4;
        if (e instanceof com.solegendary.reignofnether.unit.units.villagers.RocketSoldierUnit) return 5;
        if (e instanceof com.solegendary.reignofnether.unit.units.villagers.RaiderUnit) return 6;
        if (e instanceof com.solegendary.reignofnether.unit.units.illagers.MountedCrossbowmanUnit) return 7;
        return 0;
    }

    /** Roles whose model includes its own head (the base model then draws nothing). */
    public static boolean fullBody(int role) { return role >= 6; }

    private static final java.util.Map<String, ResourceLocation> CACHE = new java.util.HashMap<>();

    public static ResourceLocation skin(Entity e, int role) {
        String suffix = "";
        if (e instanceof Unit u) {
            // follow the colour the player SEES (alliance or player colours), not the owner's internal colour id
            switch (com.solegendary.reignofnether.roce.RoceTeamColor.classify(PlayerColors.getPlayerDisplayColorHex(u.getOwnerName()))) {
                case RED -> suffix = "_red";
                case GREEN -> suffix = "_green";
                case PURPLE -> suffix = "_purple";
                default -> { }
            }
        }
        String key = (role == 1 ? "swordman" : role == 2 ? "musketeer" : role == 3 ? "knight" : role == 5 ? "rocket_soldier" : role == 6 ? "raider" : role == 7 ? "provoker" : "field_medic") + suffix;
        return CACHE.computeIfAbsent(key, k -> ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/oath_" + k + ".png"));
    }

    static ModelPart swordman() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(42, 0).addBox(-4.5F, -10.15F, -4.5F, 9F, 4F, 9F, new CubeDeformation(0.027F))
            .texOffs(79, 0).addBox(-3.5F, -11.15F, -3.5F, 7F, 1F, 7F, new CubeDeformation(0.036F))
            .texOffs(108, 0).addBox(-5F, -7.1F, -5F, 10F, 1F, 10F, new CubeDeformation(0.045F))
            .texOffs(149, 0).addBox(-4.5F, -8.1F, -4.7F, 9F, 1F, 1F, new CubeDeformation(0.054F))
            .texOffs(170, 0).addBox(-1F, -8.2F, -5.4F, 2F, 2F, 1F, new CubeDeformation(0.063F))
            .texOffs(177, 0).addBox(-0.5F, -10.15F, -4.6F, 1F, 2F, 1F, new CubeDeformation(0.072F))
            .texOffs(182, 0).addBox(-1F, -12.15F, -2F, 2F, 1F, 6F, new CubeDeformation(0.081F))
            .texOffs(199, 0).addBox(-1F, -13.15F, -1F, 2F, 1F, 5F, new CubeDeformation(0.09F))
            .texOffs(214, 0).addBox(-1F, -14.15F, 0F, 2F, 1F, 4F, new CubeDeformation(0.099F))
            .texOffs(227, 0).addBox(-1F, -12.3F, 4F, 2F, 2F, 1F, new CubeDeformation(0.108F))
            .texOffs(234, 0).addBox(-4.5F, -6.3F, 3.65F, 9F, 6F, 1F, new CubeDeformation(0.117F))
            .texOffs(0, 19).addBox(3.82F, -6F, -4F, 1F, 5F, 8F, new CubeDeformation(0.126F))
            .texOffs(19, 19).addBox(3.65F, -1F, -2F, 1F, 1F, 6F, new CubeDeformation(0.135F))
            .texOffs(34, 19).addBox(4.25F, -5F, -2.5F, 1F, 1F, 1F, new CubeDeformation(0.144F))
            .texOffs(39, 19).addBox(-4.82F, -6F, -4F, 1F, 5F, 8F, new CubeDeformation(0.153F))
            .texOffs(58, 19).addBox(-4.65F, -1F, -2F, 1F, 1F, 6F, new CubeDeformation(0.162F))
            .texOffs(73, 19).addBox(-5.25F, -5F, -2.5F, 1F, 1F, 1F, new CubeDeformation(0.171F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(78, 19).addBox(-4F, 0F, -3F, 8F, 12F, 6F, new CubeDeformation(0.009F))
            .texOffs(107, 19).addBox(-4F, 1F, -3.5F, 8F, 8F, 7F, new CubeDeformation(0.018F))
            .texOffs(138, 19).addBox(-4.5F, 8.7F, -4F, 9F, 2F, 8F, new CubeDeformation(0.027F))
            .texOffs(173, 19).addBox(-1F, 8.7F, -4.5F, 2F, 2F, 1F, new CubeDeformation(0.036F))
            .texOffs(180, 19).addBox(-0.5F, 9.2F, -5.15F, 1F, 1F, 1F, new CubeDeformation(0.045F))
            .texOffs(185, 19).addBox(-4.5F, 11F, -3.5F, 9F, 3F, 7F, new CubeDeformation(0.054F))
            .texOffs(218, 19).addBox(-3F, 1.8F, -4.3F, 6F, 7F, 1F, new CubeDeformation(0.063F))
            .texOffs(0, 38).addBox(-4.5F, 0.85F, -4F, 9F, 1F, 8F, new CubeDeformation(0.072F))
            .texOffs(35, 38).addBox(-3F, 10.75F, -3.85F, 6F, 5F, 1F, new CubeDeformation(0.081F))
            .texOffs(50, 38).addBox(-3F, 15F, -3.9F, 6F, 1F, 1F, new CubeDeformation(0.09F))
            .texOffs(65, 38).addBox(-4F, 2F, 3.85F, 8F, 12F, 1F, new CubeDeformation(0.099F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(178, 38).addBox(-3F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.011F))
            .texOffs(195, 38).addBox(-3F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.002F))
            .texOffs(214, 38).addBox(-3F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.007F))
            .texOffs(233, 38).addBox(-3F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.016F))
            .texOffs(0, 55).addBox(-4F, -1.5F, -3F, 5F, 4F, 6F, new CubeDeformation(0.025F))
            .texOffs(23, 55).addBox(-4F, -2.4F, -3.5F, 5F, 2F, 7F, new CubeDeformation(0.034F))
            .texOffs(48, 55).addBox(-4F, 1.65F, -3F, 5F, 1F, 6F, new CubeDeformation(0.043F))
            .texOffs(71, 55).addBox(-2F, -0.2F, -3.65F, 1F, 1F, 1F, new CubeDeformation(0.052F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(170, 55).addBox(-1F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.011F))
            .texOffs(187, 55).addBox(-1F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.002F))
            .texOffs(206, 55).addBox(-1F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.007F))
            .texOffs(225, 55).addBox(-1F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.016F))
            .texOffs(0, 72).addBox(-1F, -1.5F, -3F, 5F, 4F, 6F, new CubeDeformation(0.025F))
            .texOffs(23, 72).addBox(-1F, -2.4F, -3.5F, 5F, 2F, 7F, new CubeDeformation(0.034F))
            .texOffs(48, 72).addBox(-1F, 1.65F, -3F, 5F, 1F, 6F, new CubeDeformation(0.043F))
            .texOffs(71, 72).addBox(1F, -0.2F, -3.65F, 1F, 1F, 1F, new CubeDeformation(0.052F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(84, 38).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(101, 38).addBox(-2F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037F))
            .texOffs(120, 38).addBox(-2F, 10F, -3.5F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(141, 38).addBox(-2F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019F))
            .texOffs(160, 38).addBox(-1F, 6F, -2.75F, 2F, 4F, 1F, new CubeDeformation(-0.01F))
            .texOffs(167, 38).addBox(-2F, 11F, -3.65F, 4F, 1F, 1F, new CubeDeformation(-0.001F)), PartPose.offset(-2F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(76, 55).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(93, 55).addBox(-2F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037F))
            .texOffs(112, 55).addBox(-2F, 10F, -3.5F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(133, 55).addBox(-2F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019F))
            .texOffs(152, 55).addBox(-1F, 6F, -2.75F, 2F, 4F, 1F, new CubeDeformation(-0.01F))
            .texOffs(159, 55).addBox(-2F, 11F, -3.65F, 4F, 1F, 1F, new CubeDeformation(-0.001F)), PartPose.offset(2F, 12F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }
    static ModelPart musketeer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(42, 0).addBox(-5F, -10.15F, -5F, 10F, 4F, 10F, new CubeDeformation(0.027F))
            .texOffs(83, 0).addBox(-4F, -11F, -4F, 8F, 1F, 9F, new CubeDeformation(0.036F))
            .texOffs(118, 0).addBox(-5F, -9F, -5.35F, 10F, 2F, 2F, new CubeDeformation(0.045F))
            .texOffs(143, 0).addBox(-1F, -8F, -5.85F, 2F, 1F, 1F, new CubeDeformation(0.054F))
            .texOffs(150, 0).addBox(-5F, -6F, 3.5F, 10F, 6F, 2F, new CubeDeformation(0.063F))
            .texOffs(175, 0).addBox(-3F, -9F, -5.5F, 6F, 1F, 1F, new CubeDeformation(0.072F))
            .texOffs(190, 0).addBox(4F, -6.1F, -4.5F, 1F, 6F, 9F, new CubeDeformation(0.081F))
            .texOffs(211, 0).addBox(4F, -6F, -4.7F, 1F, 6F, 1F, new CubeDeformation(0.09F))
            .texOffs(216, 0).addBox(4F, -2F, -5.35F, 1F, 1F, 1F, new CubeDeformation(0.099F))
            .texOffs(221, 0).addBox(-5F, -6.1F, -4.5F, 1F, 6F, 9F, new CubeDeformation(0.108F))
            .texOffs(242, 0).addBox(-5F, -6F, -4.7F, 1F, 6F, 1F, new CubeDeformation(0.117F))
            .texOffs(247, 0).addBox(-5F, -2F, -5.35F, 1F, 1F, 1F, new CubeDeformation(0.126F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 19).addBox(-4F, 0F, -3F, 8F, 12F, 6F, new CubeDeformation(0.009F))
            .texOffs(29, 19).addBox(-4F, 1F, -3.5F, 8F, 8F, 7F, new CubeDeformation(0.018F))
            .texOffs(60, 19).addBox(-4.5F, 8.7F, -4F, 9F, 2F, 8F, new CubeDeformation(0.027F))
            .texOffs(95, 19).addBox(-1F, 8.7F, -4.5F, 2F, 2F, 1F, new CubeDeformation(0.036F))
            .texOffs(102, 19).addBox(-0.5F, 9.2F, -5.15F, 1F, 1F, 1F, new CubeDeformation(0.045F))
            .texOffs(107, 19).addBox(-4.5F, 11F, -3.5F, 9F, 3F, 7F, new CubeDeformation(0.054F))
            .texOffs(140, 19).addBox(-5F, 0.2F, -4.5F, 10F, 2F, 9F, new CubeDeformation(0.063F))
            .texOffs(179, 19).addBox(-3.5F, 2.1F, -4F, 7F, 1F, 1F, new CubeDeformation(0.072F))
            .texOffs(196, 19).addBox(-3.5F, 0.2F, -4.9F, 2F, 2F, 1F, new CubeDeformation(0.081F))
            .texOffs(203, 19).addBox(-4F, 3F, 3.8F, 8F, 8F, 4F, new CubeDeformation(0.09F))
            .texOffs(228, 19).addBox(-5F, 0.1F, 4.5F, 10F, 3F, 3F, new CubeDeformation(0.099F))
            .texOffs(0, 38).addBox(2.5F, -0.6F, 4F, 1F, 4F, 4F, new CubeDeformation(0.108F))
            .texOffs(11, 38).addBox(2F, 8.1F, -4.65F, 2F, 3F, 1F, new CubeDeformation(0.117F))
            .texOffs(18, 38).addBox(2.5F, 8.5F, -5.25F, 1F, 1F, 1F, new CubeDeformation(0.126F))
            .texOffs(23, 38).addBox(-3.5F, -0.6F, 4F, 1F, 4F, 4F, new CubeDeformation(0.135F))
            .texOffs(34, 38).addBox(-4F, 8.1F, -4.65F, 2F, 3F, 1F, new CubeDeformation(0.144F))
            .texOffs(41, 38).addBox(-3.5F, 8.5F, -5.25F, 1F, 1F, 1F, new CubeDeformation(0.153F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(140, 38).addBox(-3F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.011F))
            .texOffs(157, 38).addBox(-3F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.002F))
            .texOffs(176, 38).addBox(-3F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.007F))
            .texOffs(195, 38).addBox(-3F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.016F))
            .texOffs(214, 38).addBox(-4F, -1.5F, -3F, 5F, 4F, 6F, new CubeDeformation(0.025F))
            .texOffs(0, 55).addBox(-4F, -2.4F, -3.5F, 5F, 2F, 7F, new CubeDeformation(0.034F))
            .texOffs(25, 55).addBox(-4F, 1.65F, -3F, 5F, 1F, 6F, new CubeDeformation(0.043F))
            .texOffs(48, 55).addBox(-2F, -0.2F, -3.65F, 1F, 1F, 1F, new CubeDeformation(0.052F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(147, 55).addBox(-1F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.011F))
            .texOffs(164, 55).addBox(-1F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.002F))
            .texOffs(183, 55).addBox(-1F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.007F))
            .texOffs(202, 55).addBox(-1F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.016F))
            .texOffs(221, 55).addBox(-1F, -1.5F, -3F, 5F, 4F, 6F, new CubeDeformation(0.025F))
            .texOffs(0, 72).addBox(-1F, -2.4F, -3.5F, 5F, 2F, 7F, new CubeDeformation(0.034F))
            .texOffs(25, 72).addBox(-1F, 1.65F, -3F, 5F, 1F, 6F, new CubeDeformation(0.043F))
            .texOffs(48, 72).addBox(1F, -0.2F, -3.65F, 1F, 1F, 1F, new CubeDeformation(0.052F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(46, 38).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(63, 38).addBox(-2F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037F))
            .texOffs(82, 38).addBox(-2F, 10F, -3.5F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(103, 38).addBox(-2F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019F))
            .texOffs(122, 38).addBox(-1F, 6F, -2.75F, 2F, 4F, 1F, new CubeDeformation(-0.01F))
            .texOffs(129, 38).addBox(-2F, 11F, -3.65F, 4F, 1F, 1F, new CubeDeformation(-0.001F)), PartPose.offset(-2F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(53, 55).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(70, 55).addBox(-2F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037F))
            .texOffs(89, 55).addBox(-2F, 10F, -3.5F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(110, 55).addBox(-2F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019F))
            .texOffs(129, 55).addBox(-1F, 6F, -2.75F, 2F, 4F, 1F, new CubeDeformation(-0.01F))
            .texOffs(136, 55).addBox(-2F, 11F, -3.65F, 4F, 1F, 1F, new CubeDeformation(-0.001F)), PartPose.offset(2F, 12F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }
    static ModelPart knight() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(42, 0).addBox(-4.5F, -10.15F, -4.5F, 9F, 4F, 9F, new CubeDeformation(0.027F))
            .texOffs(79, 0).addBox(-4F, -11.8F, -4F, 8F, 2F, 8F, new CubeDeformation(0.036F))
            .texOffs(112, 0).addBox(-5F, -7.15F, -5F, 10F, 1F, 10F, new CubeDeformation(0.045F))
            .texOffs(153, 0).addBox(-4F, -8.2F, -4.75F, 8F, 1F, 1F, new CubeDeformation(0.054F))
            .texOffs(172, 0).addBox(-1F, -11F, -5.2F, 2F, 4F, 1F, new CubeDeformation(0.063F))
            .texOffs(179, 0).addBox(-0.5F, -8.55F, -5.7F, 1F, 2F, 1F, new CubeDeformation(0.072F))
            .texOffs(184, 0).addBox(-1F, -12.6F, -3.5F, 2F, 1F, 7F, new CubeDeformation(0.081F))
            .texOffs(203, 0).addBox(-4.5F, -6F, 3.7F, 9F, 6F, 1F, new CubeDeformation(0.09F))
            .texOffs(224, 0).addBox(3.8F, -6.8F, -4F, 1F, 6F, 8F, new CubeDeformation(0.099F))
            .texOffs(243, 0).addBox(3.9F, -5.3F, -4.23F, 1F, 5F, 2F, new CubeDeformation(0.108F))
            .texOffs(0, 19).addBox(4.3F, -8F, -1.5F, 1F, 3F, 3F, new CubeDeformation(0.117F))
            .texOffs(9, 19).addBox(4.8F, -8F, -1F, 1F, 2F, 2F, new CubeDeformation(0.126F))
            .texOffs(37, 19).addBox(-4.8F, -6.8F, -4F, 1F, 6F, 8F, new CubeDeformation(0.162F))
            .texOffs(56, 19).addBox(-4.9F, -5.3F, -4.23F, 1F, 5F, 2F, new CubeDeformation(0.171F))
            .texOffs(63, 19).addBox(-5.3F, -8F, -1.5F, 1F, 3F, 3F, new CubeDeformation(0.18F))
            .texOffs(72, 19).addBox(-5.8F, -8F, -1F, 1F, 2F, 2F, new CubeDeformation(0.189F))
            .texOffs(0, 128).addBox(4.7F, -9.7F, -1.6F, 2F, 2F, 3F, new CubeDeformation(0.06F))
            .texOffs(16, 128).addBox(5.25F, -11.6F, -0.75F, 2F, 2F, 4F, new CubeDeformation(0.06F))
            .texOffs(32, 128).addBox(5.95F, -13.45F, 1.3F, 2F, 2F, 3F, new CubeDeformation(0.06F))
            .texOffs(48, 128).addBox(6.85F, -14.3F, 3.1F, 1F, 1F, 2F, new CubeDeformation(0.06F))
            .texOffs(0, 128).addBox(-6.7F, -9.7F, -1.6F, 2F, 2F, 3F, new CubeDeformation(0.06F))
            .texOffs(16, 128).addBox(-7.25F, -11.6F, -0.75F, 2F, 2F, 4F, new CubeDeformation(0.06F))
            .texOffs(32, 128).addBox(-7.95F, -13.45F, 1.3F, 2F, 2F, 3F, new CubeDeformation(0.06F))
            .texOffs(48, 128).addBox(-7.85F, -14.3F, 3.1F, 1F, 1F, 2F, new CubeDeformation(0.06F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(146, 19).addBox(-4F, 0F, -3F, 8F, 12F, 6F, new CubeDeformation(0.009F))
            .texOffs(175, 19).addBox(-4F, 1F, -3.5F, 8F, 8F, 7F, new CubeDeformation(0.018F))
            .texOffs(206, 19).addBox(-3F, 2F, -4.1F, 6F, 7F, 1F, new CubeDeformation(0.027F))
            .texOffs(221, 19).addBox(-4.5F, 1F, -4F, 9F, 1F, 8F, new CubeDeformation(0.036F))
            .texOffs(0, 38).addBox(-2F, 1.8F, -4.5F, 4F, 1F, 1F, new CubeDeformation(0.045F))
            .texOffs(11, 38).addBox(-4.5F, 8.8F, -4F, 9F, 2F, 8F, new CubeDeformation(0.054F))
            .texOffs(46, 38).addBox(-1.5F, 8.9F, -4.65F, 3F, 2F, 1F, new CubeDeformation(0.063F))
            .texOffs(55, 38).addBox(-0.5F, 9.45F, -5.15F, 1F, 1F, 1F, new CubeDeformation(0.072F))
            .texOffs(60, 38).addBox(-4F, 10.7F, -3.5F, 8F, 2F, 7F, new CubeDeformation(0.081F))
            .texOffs(127, 38).addBox(-4F, 1F, 4F, 8F, 12F, 1F, new CubeDeformation(0.126F))
            .texOffs(146, 38).addBox(-4F, 13F, 4F, 8F, 1F, 1F, new CubeDeformation(0.135F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(0, 55).addBox(-3F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.011F))
            .texOffs(17, 55).addBox(-3F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.002F))
            .texOffs(36, 55).addBox(-3F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.007F))
            .texOffs(55, 55).addBox(-3F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.016F))
            .texOffs(74, 55).addBox(-4.1F, -1F, -3F, 5F, 4F, 6F, new CubeDeformation(0.025F))
            .texOffs(97, 55).addBox(-4.2F, -1F, -3.5F, 5F, 3F, 7F, new CubeDeformation(0.034F))
            .texOffs(122, 55).addBox(-4.8F, -1F, -3.5F, 6F, 1F, 7F, new CubeDeformation(0.043F))
            .texOffs(149, 55).addBox(-4.8F, -3F, -3.5F, 6F, 2F, 7F, new CubeDeformation(0.052F))
            .texOffs(176, 55).addBox(-3.8F, -3.8F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.061F))
            .texOffs(195, 55).addBox(-2.2F, 0.5F, -4.1F, 1F, 1F, 1F, new CubeDeformation(0.07F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(33, 72).addBox(-1F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.011F))
            .texOffs(50, 72).addBox(-1F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.002F))
            .texOffs(69, 72).addBox(-1F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.007F))
            .texOffs(88, 72).addBox(-1F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.016F))
            .texOffs(107, 72).addBox(-0.9F, -1F, -3F, 5F, 4F, 6F, new CubeDeformation(0.025F))
            .texOffs(130, 72).addBox(-0.8F, -1F, -3.5F, 5F, 3F, 7F, new CubeDeformation(0.034F))
            .texOffs(155, 72).addBox(-1.2F, -1F, -3.5F, 6F, 1F, 7F, new CubeDeformation(0.043F))
            .texOffs(182, 72).addBox(-1.2F, -3F, -3.5F, 6F, 2F, 7F, new CubeDeformation(0.052F))
            .texOffs(209, 72).addBox(-0.2F, -3.8F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.061F))
            .texOffs(228, 72).addBox(1.2F, 0.5F, -4.1F, 1F, 1F, 1F, new CubeDeformation(0.07F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(165, 38).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(182, 38).addBox(-2F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037F))
            .texOffs(201, 38).addBox(-2F, 10F, -3.6F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(222, 38).addBox(-2F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019F))
            .texOffs(241, 38).addBox(-1F, 7F, -2.85F, 2F, 1F, 1F, new CubeDeformation(-0.01F))
            .texOffs(248, 38).addBox(-1F, 8F, -2.75F, 2F, 2F, 1F, new CubeDeformation(-0.001F))
            .texOffs(109, 38).addBox(-1.6F, -0F, -2.88F, 3F, 4F, 1F, new CubeDeformation(0.108F))
            .texOffs(118, 38).addBox(-1.6F, 3F, -3.05F, 3F, 1F, 1F, new CubeDeformation(0.117F)), PartPose.offset(-2F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(200, 55).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(217, 55).addBox(-2F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037F))
            .texOffs(236, 55).addBox(-2F, 10F, -3.6F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(0, 72).addBox(-2F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019F))
            .texOffs(19, 72).addBox(-1F, 7F, -2.85F, 2F, 1F, 1F, new CubeDeformation(-0.01F))
            .texOffs(26, 72).addBox(-1F, 8F, -2.75F, 2F, 2F, 1F, new CubeDeformation(-0.001F))
            .texOffs(91, 38).addBox(-1.4F, 0F, -2.88F, 3F, 4F, 1F, new CubeDeformation(0.09F))
            .texOffs(100, 38).addBox(-1.4F, 3F, -3.05F, 3F, 1F, 1F, new CubeDeformation(0.099F)), PartPose.offset(2F, 12F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }
    static ModelPart field_medic() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(42, 0).addBox(-4.5F, -10.15F, -4.5F, 9F, 4F, 9F, new CubeDeformation(0.027F))
            .texOffs(79, 0).addBox(-4F, -11.1F, -3.65F, 8F, 1F, 8F, new CubeDeformation(0.036F))
            .texOffs(112, 0).addBox(-4.5F, -6.2F, 3.15F, 9F, 6F, 2F, new CubeDeformation(0.045F))
            .texOffs(135, 0).addBox(-5F, -7.1F, -5F, 10F, 1F, 10F, new CubeDeformation(0.054F))
            .texOffs(176, 0).addBox(-2.5F, -10.25F, -5.15F, 5F, 4F, 1F, new CubeDeformation(0.063F))
            .texOffs(189, 0).addBox(-1.5F, -8.1F, 4F, 3F, 2F, 2F, new CubeDeformation(0.072F))
            .texOffs(200, 0).addBox(3.72F, -6.2F, -3F, 1F, 6F, 7F, new CubeDeformation(0.081F))
            .texOffs(217, 0).addBox(4.08F, -5F, -3F, 1F, 1F, 1F, new CubeDeformation(0.09F))
            .texOffs(222, 0).addBox(3.8F, -6.2F, 2.9F, 1F, 6F, 1F, new CubeDeformation(0.099F))
            .texOffs(227, 0).addBox(-4.72F, -6.2F, -3F, 1F, 6F, 7F, new CubeDeformation(0.108F))
            .texOffs(244, 0).addBox(-5.08F, -5F, -3F, 1F, 1F, 1F, new CubeDeformation(0.117F))
            .texOffs(249, 0).addBox(-4.8F, -6.2F, 2.9F, 1F, 6F, 1F, new CubeDeformation(0.126F))
            .texOffs(0, 19).addBox(-1.5F, -7F, 4.75F, 1F, 5F, 1F, new CubeDeformation(0.135F))
            .texOffs(5, 19).addBox(0.5F, -7F, 4.75F, 1F, 4F, 1F, new CubeDeformation(0.144F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(10, 19).addBox(-4F, 0F, -3F, 8F, 12F, 6F, new CubeDeformation(0.009F))
            .texOffs(39, 19).addBox(-3F, 2F, -3.5F, 6F, 11F, 1F, new CubeDeformation(0.018F))
            .texOffs(54, 19).addBox(-4.5F, 0F, -3.5F, 9F, 2F, 7F, new CubeDeformation(0.027F))
            .texOffs(87, 19).addBox(-2.5F, 2F, -3.92F, 5F, 1F, 1F, new CubeDeformation(0.036F))
            .texOffs(100, 19).addBox(-4.5F, 7.9F, -4F, 9F, 2F, 8F, new CubeDeformation(0.045F))
            .texOffs(135, 19).addBox(-1F, 7.8F, -4.65F, 2F, 2F, 1F, new CubeDeformation(0.054F))
            .texOffs(142, 19).addBox(-4F, 3F, 3F, 8F, 8F, 4F, new CubeDeformation(0.063F))
            .texOffs(167, 19).addBox(-4F, 1.3F, 4F, 8F, 2F, 3F, new CubeDeformation(0.072F))
            .texOffs(190, 19).addBox(2F, 0.6F, 3.5F, 1F, 3F, 4F, new CubeDeformation(0.081F))
            .texOffs(201, 19).addBox(2F, 3F, -4.1F, 1F, 5F, 1F, new CubeDeformation(0.09F))
            .texOffs(206, 19).addBox(2F, 6F, -4.45F, 1F, 1F, 1F, new CubeDeformation(0.099F))
            .texOffs(211, 19).addBox(-3F, 0.6F, 3.5F, 1F, 3F, 4F, new CubeDeformation(0.108F))
            .texOffs(222, 19).addBox(-3F, 3F, -4.1F, 1F, 5F, 1F, new CubeDeformation(0.117F))
            .texOffs(227, 19).addBox(-3F, 6F, -4.45F, 1F, 1F, 1F, new CubeDeformation(0.126F))
            .texOffs(232, 19).addBox(1.5F, 8.2F, -5F, 3F, 3F, 2F, new CubeDeformation(0.135F))
            .texOffs(243, 19).addBox(1.5F, 8.35F, -5.5F, 3F, 1F, 1F, new CubeDeformation(0.144F))
            .texOffs(0, 38).addBox(-4.5F, 11F, -3.5F, 9F, 4F, 7F, new CubeDeformation(0.153F))
            .texOffs(33, 38).addBox(-3F, 11F, -4.2F, 6F, 4F, 1F, new CubeDeformation(0.162F))
            .texOffs(48, 38).addBox(-3F, 14F, -4.75F, 6F, 1F, 1F, new CubeDeformation(0.171F))
            .texOffs(63, 38).addBox(3F, 4F, 4F, 2F, 5F, 2F, new CubeDeformation(0.18F))
            .texOffs(72, 38).addBox(3F, 6F, 4F, 2F, 1F, 2F, new CubeDeformation(0.189F))
            .texOffs(81, 38).addBox(-5F, 4F, 4F, 2F, 5F, 2F, new CubeDeformation(0.198F))
            .texOffs(90, 38).addBox(-5F, 6F, 4F, 2F, 1F, 2F, new CubeDeformation(0.207F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(182, 38).addBox(-3F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.011F))
            .texOffs(199, 38).addBox(-3F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.002F))
            .texOffs(218, 38).addBox(-3F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.007F))
            .texOffs(237, 38).addBox(-3F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.016F))
            .texOffs(0, 55).addBox(-3F, -1F, -2.5F, 4F, 4F, 5F, new CubeDeformation(0.025F))
            .texOffs(19, 55).addBox(-3F, -2F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.034F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(121, 55).addBox(-1F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.011F))
            .texOffs(138, 55).addBox(-1F, 7F, -2.65F, 4F, 3F, 5F, new CubeDeformation(-0.002F))
            .texOffs(157, 55).addBox(-1F, 4F, -2.5F, 4F, 3F, 5F, new CubeDeformation(0.007F))
            .texOffs(176, 55).addBox(-1F, 3.5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.016F))
            .texOffs(195, 55).addBox(-1F, -1F, -2.5F, 4F, 4F, 5F, new CubeDeformation(0.025F))
            .texOffs(214, 55).addBox(-1F, -2F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.034F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(99, 38).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(116, 38).addBox(-2F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037F))
            .texOffs(135, 38).addBox(-2F, 10F, -3.6F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(156, 38).addBox(-2F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019F))
            .texOffs(175, 38).addBox(-1F, 7F, -2.85F, 2F, 1F, 1F, new CubeDeformation(-0.01F)), PartPose.offset(-2F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(38, 55).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(55, 55).addBox(-2F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037F))
            .texOffs(74, 55).addBox(-2F, 10F, -3.6F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(95, 55).addBox(-2F, 4F, -2.75F, 4F, 2F, 5F, new CubeDeformation(-0.019F))
            .texOffs(114, 55).addBox(-1F, 7F, -2.85F, 2F, 1F, 1F, new CubeDeformation(-0.01F)), PartPose.offset(2F, 12F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }
    static ModelPart rocket_soldier() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.5F, -10.1F, -4.5F, 9F, 4F, 9F, new CubeDeformation(0.027F))
            .texOffs(37, 0).addBox(-5F, -11F, -4.5F, 10F, 2F, 9F, new CubeDeformation(0.036F))
            .texOffs(76, 0).addBox(-4F, -11.9F, -3.5F, 8F, 1F, 7F, new CubeDeformation(0.045F))
            .texOffs(107, 0).addBox(-1F, -12.8F, -3.5F, 2F, 1F, 7F, new CubeDeformation(0.054F))
            .texOffs(126, 0).addBox(-5F, -9F, -5F, 10F, 2F, 10F, new CubeDeformation(0.063F))
            .texOffs(167, 0).addBox(-5F, -7.14F, -5F, 10F, 1F, 10F, new CubeDeformation(0.072F))
            .texOffs(208, 0).addBox(-1F, -9F, -5.5F, 2F, 1F, 1F, new CubeDeformation(0.081F))
            .texOffs(215, 0).addBox(-4.5F, -6F, 3.5F, 9F, 6F, 1F, new CubeDeformation(0.09F))
            .texOffs(236, 0).addBox(3.95F, -7F, -3.1F, 1F, 6F, 7F, new CubeDeformation(0.099F))
            .texOffs(0, 14).addBox(4F, -7F, -2F, 2F, 4F, 4F, new CubeDeformation(0.108F))
            .texOffs(13, 14).addBox(5.4F, -6F, -1F, 1F, 2F, 2F, new CubeDeformation(0.117F))
            .texOffs(20, 14).addBox(0.25F, -10.94F, -5.5F, 4F, 4F, 1F, new CubeDeformation(0.126F))
            .texOffs(31, 14).addBox(0.75F, -10.42F, -5.82F, 3F, 3F, 1F, new CubeDeformation(0.135F))
            .texOffs(40, 14).addBox(1.25F, -9.9F, -6.18F, 2F, 2F, 1F, new CubeDeformation(0.144F))
            .texOffs(47, 14).addBox(1.25F, -9.67F, -6.34F, 2F, 1F, 1F, new CubeDeformation(0.153F))
            .texOffs(54, 14).addBox(2.27F, -9.77F, -6.5F, 1F, 1F, 1F, new CubeDeformation(0.162F))
            .texOffs(59, 14).addBox(-4.95F, -7F, -3.1F, 1F, 6F, 7F, new CubeDeformation(0.171F))
            .texOffs(76, 14).addBox(-6F, -7F, -2F, 2F, 4F, 4F, new CubeDeformation(0.18F))
            .texOffs(89, 14).addBox(-6.4F, -6F, -1F, 1F, 2F, 2F, new CubeDeformation(0.189F))
            .texOffs(96, 14).addBox(-4.25F, -10.94F, -5.5F, 4F, 4F, 1F, new CubeDeformation(0.198F))
            .texOffs(107, 14).addBox(-3.75F, -10.42F, -5.82F, 3F, 3F, 1F, new CubeDeformation(0.207F))
            .texOffs(116, 14).addBox(-3.25F, -9.9F, -6.18F, 2F, 2F, 1F, new CubeDeformation(0.216F))
            .texOffs(123, 14).addBox(-3.25F, -9.67F, -6.34F, 2F, 1F, 1F, new CubeDeformation(0.225F))
            .texOffs(130, 14).addBox(-2.23F, -9.77F, -6.5F, 1F, 1F, 1F, new CubeDeformation(0.234F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(135, 14).addBox(-4F, 0F, -3F, 8F, 12F, 6F, new CubeDeformation(0.009F))
            .texOffs(164, 14).addBox(-4F, 8.6F, -3.5F, 8F, 4F, 7F, new CubeDeformation(0.018F))
            .texOffs(195, 14).addBox(-4F, 1F, -3.5F, 8F, 8F, 7F, new CubeDeformation(0.027F))
            .texOffs(0, 33).addBox(-4.5F, 0.5F, -4F, 9F, 2F, 8F, new CubeDeformation(0.036F))
            .texOffs(35, 33).addBox(-4F, 0.1F, -4F, 8F, 1F, 8F, new CubeDeformation(0.045F))
            .texOffs(68, 33).addBox(-4F, 2.2F, -4.17F, 6F, 2F, 1F, new CubeDeformation(0.054F))
            .texOffs(83, 33).addBox(-3.5F, 4.05F, -4.18F, 3F, 1F, 1F, new CubeDeformation(0.063F))
            .texOffs(92, 33).addBox(2F, 1.6F, -4.45F, 2F, 2F, 1F, new CubeDeformation(0.072F))
            .texOffs(99, 33).addBox(0.86F, 2.6F, -4.45F, 2F, 2F, 1F, new CubeDeformation(0.081F))
            .texOffs(106, 33).addBox(-0.28F, 3.6F, -4.45F, 2F, 2F, 1F, new CubeDeformation(0.09F))
            .texOffs(113, 33).addBox(-1.42F, 4.6F, -4.45F, 2F, 2F, 1F, new CubeDeformation(0.099F))
            .texOffs(120, 33).addBox(-2.56F, 5.6F, -4.45F, 2F, 2F, 1F, new CubeDeformation(0.108F))
            .texOffs(127, 33).addBox(-3.7F, 6.6F, -4.45F, 2F, 2F, 1F, new CubeDeformation(0.117F))
            .texOffs(134, 33).addBox(-0.4F, 3.45F, -4.9F, 2F, 2F, 1F, new CubeDeformation(0.126F))
            .texOffs(141, 33).addBox(-4.5F, 9F, -4F, 9F, 2F, 8F, new CubeDeformation(0.135F))
            .texOffs(176, 33).addBox(-1F, 8.9F, -4.5F, 2F, 2F, 1F, new CubeDeformation(0.144F))
            .texOffs(183, 33).addBox(2F, 8.85F, -4.95F, 2F, 3F, 2F, new CubeDeformation(0.153F))
            .texOffs(192, 33).addBox(2F, 9F, -5.26F, 2F, 1F, 1F, new CubeDeformation(0.162F))
            .texOffs(199, 33).addBox(-4F, 8.85F, -4.95F, 2F, 3F, 2F, new CubeDeformation(0.171F))
            .texOffs(208, 33).addBox(-4F, 9F, -5.26F, 2F, 1F, 1F, new CubeDeformation(0.18F))
            .texOffs(215, 33).addBox(-4F, 1.6F, 3.15F, 8F, 10F, 3F, new CubeDeformation(0.189F))
            .texOffs(238, 33).addBox(-3.5F, 3F, 4.85F, 7F, 8F, 2F, new CubeDeformation(0.198F))
            .texOffs(0, 47).addBox(-4F, 1.7F, 4.3F, 8F, 3F, 3F, new CubeDeformation(0.207F))
            .texOffs(23, 47).addBox(2.1F, 2.7F, 6.25F, 1F, 8F, 1F, new CubeDeformation(0.216F))
            .texOffs(28, 47).addBox(2.1F, 4.55F, 6.62F, 1F, 2F, 1F, new CubeDeformation(0.225F))
            .texOffs(33, 47).addBox(-3.1F, 2.7F, 6.25F, 1F, 8F, 1F, new CubeDeformation(0.234F))
            .texOffs(38, 47).addBox(-3.1F, 4.55F, 6.62F, 1F, 2F, 1F, new CubeDeformation(0.243F))
            .texOffs(43, 47).addBox(-2F, 5F, 6.4F, 4F, 5F, 1F, new CubeDeformation(0.252F))
            .texOffs(54, 47).addBox(-1.5F, 8.6F, 6.76F, 3F, 1F, 1F, new CubeDeformation(0.261F))
            .texOffs(63, 47).addBox(-1.5F, 6.9F, 6.76F, 3F, 1F, 1F, new CubeDeformation(0.27F))
            .texOffs(72, 47).addBox(-1.5F, 5.2F, 6.76F, 3F, 1F, 1F, new CubeDeformation(0.279F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(81, 47).addBox(-3F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.011F))
            .texOffs(98, 47).addBox(-3F, -1F, -2.5F, 4F, 5F, 5F, new CubeDeformation(-0.002F))
            .texOffs(117, 47).addBox(-4F, -1.5F, -3F, 5F, 3F, 6F, new CubeDeformation(0.007F))
            .texOffs(140, 47).addBox(-4F, -2.5F, -3F, 5F, 2F, 6F, new CubeDeformation(0.016F))
            .texOffs(163, 47).addBox(-4F, -0.65F, -3F, 5F, 1F, 6F, new CubeDeformation(0.025F))
            .texOffs(186, 47).addBox(-3.6F, -2.9F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.034F))
            .texOffs(205, 47).addBox(-3F, 5F, -2.5F, 4F, 4F, 5F, new CubeDeformation(0.043F))
            .texOffs(224, 47).addBox(-3F, 4.85F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.052F))
            .texOffs(0, 64).addBox(-3F, 8.1F, -2F, 4F, 2F, 4F, new CubeDeformation(0.061F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(110, 64).addBox(-1F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.011F))
            .texOffs(127, 64).addBox(-1F, -1F, -2.5F, 4F, 5F, 5F, new CubeDeformation(-0.002F))
            .texOffs(146, 64).addBox(-1F, -1.5F, -3F, 5F, 3F, 6F, new CubeDeformation(0.007F))
            .texOffs(169, 64).addBox(-1F, -2.5F, -3F, 5F, 2F, 6F, new CubeDeformation(0.016F))
            .texOffs(192, 64).addBox(-1F, -0.65F, -3F, 5F, 1F, 6F, new CubeDeformation(0.025F))
            .texOffs(215, 64).addBox(-0.4F, -2.9F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.034F))
            .texOffs(234, 64).addBox(-1F, 5F, -2.5F, 4F, 4F, 5F, new CubeDeformation(0.043F))
            .texOffs(0, 81).addBox(-1F, 4.85F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.052F))
            .texOffs(19, 81).addBox(-1F, 8.1F, -2F, 4F, 2F, 4F, new CubeDeformation(0.061F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(17, 64).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(34, 64).addBox(-2F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037F))
            .texOffs(53, 64).addBox(-2F, 10F, -3.5F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(74, 64).addBox(-2F, 5F, -2.7F, 4F, 1F, 5F, new CubeDeformation(-0.019F))
            .texOffs(93, 64).addBox(-2F, 3F, -2.1F, 4F, 1F, 4F, new CubeDeformation(-0.01F)), PartPose.offset(-2F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(36, 81).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(-0.046F))
            .texOffs(53, 81).addBox(-2F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.037F))
            .texOffs(72, 81).addBox(-2F, 10F, -3.5F, 4F, 2F, 6F, new CubeDeformation(-0.028F))
            .texOffs(93, 81).addBox(-2F, 5F, -2.7F, 4F, 1F, 5F, new CubeDeformation(-0.019F))
            .texOffs(112, 81).addBox(-2F, 3F, -2.1F, 4F, 1F, 4F, new CubeDeformation(-0.01F)), PartPose.offset(2F, 12F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }
    static ModelPart raider() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4F, -10F, -4F, 8F, 10F, 8F, new CubeDeformation(0F))
            .texOffs(24, 0).addBox(-1F, -3F, -6F, 2F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(0, 66).addBox(-4.5F, -10.18F, -4.5F, 9F, 4F, 9F, new CubeDeformation(0.009F))
            .texOffs(37, 66).addBox(-4.0F, -10.93F, -4.0F, 8F, 1F, 8F, new CubeDeformation(0.018F))
            .texOffs(70, 66).addBox(-3.0F, -11.85F, -3.0F, 6F, 1F, 6F, new CubeDeformation(0.027F))
            .texOffs(95, 66).addBox(-1.0F, -12.75F, -3.0F, 2F, 1F, 6F, new CubeDeformation(0.036F))
            .texOffs(112, 66).addBox(-1.0F, -11.72F, -3.86F, 2F, 1F, 1F, new CubeDeformation(0.045F))
            .texOffs(119, 66).addBox(-1.0F, -10.78F, -4.5F, 2F, 1F, 1F, new CubeDeformation(0.054F))
            .texOffs(126, 66).addBox(-5.0F, -7.25F, -5.0F, 10F, 1F, 10F, new CubeDeformation(0.063F))
            .texOffs(167, 66).addBox(-5.0F, -8.1F, -5.0F, 10F, 1F, 10F, new CubeDeformation(0.072F))
            .texOffs(208, 66).addBox(-1.0F, -10.18F, -5.18F, 2F, 4F, 1F, new CubeDeformation(0.081F))
            .texOffs(215, 66).addBox(-0.5F, -7.7F, -5.22F, 1F, 3F, 1F, new CubeDeformation(0.09F))
            .texOffs(220, 66).addBox(-4.5F, -5.9F, 2.8F, 9F, 6F, 2F, new CubeDeformation(0.099F))
            .texOffs(0, 80).addBox(3.7F, -6.3F, -4.0F, 1F, 6F, 8F, new CubeDeformation(0.108F))
            .texOffs(19, 80).addBox(3.68F, -6F, -4.45F, 1F, 5F, 2F, new CubeDeformation(0.117F))
            .texOffs(26, 80).addBox(3.3F, -3.6F, -4.5F, 1F, 3F, 1F, new CubeDeformation(0.126F))
            .texOffs(31, 80).addBox(4.3F, -7F, -2.5F, 1F, 3F, 3F, new CubeDeformation(0.135F))
            .texOffs(40, 80).addBox(4.73F, -6F, -1.5F, 1F, 1F, 1F, new CubeDeformation(0.144F))
            .texOffs(45, 80).addBox(2.7F, -8.06F, -5.28F, 1F, 1F, 1F, new CubeDeformation(0.153F))
            .texOffs(50, 80).addBox(-4.7F, -6.3F, -4.0F, 1F, 6F, 8F, new CubeDeformation(0.162F))
            .texOffs(69, 80).addBox(-4.68F, -6F, -4.45F, 1F, 5F, 2F, new CubeDeformation(0.171F))
            .texOffs(76, 80).addBox(-4.3F, -3.6F, -4.5F, 1F, 3F, 1F, new CubeDeformation(0.18F))
            .texOffs(81, 80).addBox(-5.3F, -7F, -2.5F, 1F, 3F, 3F, new CubeDeformation(0.189F))
            .texOffs(90, 80).addBox(-5.73F, -6F, -1.5F, 1F, 1F, 1F, new CubeDeformation(0.198F))
            .texOffs(95, 80).addBox(-3.7F, -8.06F, -5.28F, 1F, 1F, 1F, new CubeDeformation(0.207F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(16, 20).addBox(-4F, 0F, -3F, 8F, 12F, 6F, new CubeDeformation(0F))
            .texOffs(100, 80).addBox(-4.0F, 1F, -3.5F, 8F, 12F, 7F, new CubeDeformation(0.009F))
            .texOffs(131, 80).addBox(-3.0F, 2F, -3.8F, 6F, 12F, 1F, new CubeDeformation(0.018F))
            .texOffs(146, 80).addBox(-2.0F, 3F, -3.98F, 4F, 12F, 1F, new CubeDeformation(0.027F))
            .texOffs(157, 80).addBox(-4.5F, 9F, -4.0F, 9F, 2F, 8F, new CubeDeformation(0.036F))
            .texOffs(192, 80).addBox(-1.5F, 9F, -4.5F, 3F, 2F, 1F, new CubeDeformation(0.045F))
            .texOffs(201, 80).addBox(-0.5F, 9.52F, -4.94F, 1F, 1F, 1F, new CubeDeformation(0.054F))
            .texOffs(206, 80).addBox(2.0F, 9F, -5.1F, 2F, 3F, 2F, new CubeDeformation(0.063F))
            .texOffs(215, 80).addBox(2.0F, 9.1F, -5.37F, 2F, 1F, 1F, new CubeDeformation(0.072F))
            .texOffs(222, 80).addBox(-4.0F, 1.4F, 3.5F, 8F, 14F, 1F, new CubeDeformation(0.081F))
            .texOffs(241, 80).addBox(-3.0F, 3F, 3.77F, 6F, 12F, 1F, new CubeDeformation(0.09F))
            .texOffs(0, 100).addBox(-3.0F, 13.9F, 4.23F, 6F, 1F, 1F, new CubeDeformation(0.099F))
            .texOffs(15, 100).addBox(1.7F, 2.35F, -4.3F, 2F, 2F, 1F, new CubeDeformation(0.108F))
            .texOffs(22, 100).addBox(0.42F, 3.35F, -4.3F, 2F, 2F, 1F, new CubeDeformation(0.117F))
            .texOffs(29, 100).addBox(-0.86F, 4.35F, -4.3F, 2F, 2F, 1F, new CubeDeformation(0.126F))
            .texOffs(36, 100).addBox(-2.14F, 5.35F, -4.3F, 2F, 2F, 1F, new CubeDeformation(0.135F))
            .texOffs(43, 100).addBox(-3.42F, 6.35F, -4.3F, 2F, 2F, 1F, new CubeDeformation(0.144F))
            .texOffs(50, 100).addBox(-5.0F, 0F, -4.0F, 10F, 3F, 8F, new CubeDeformation(0.153F))
            .texOffs(87, 100).addBox(-5.0F, -0.1F, -4.5F, 10F, 2F, 9F, new CubeDeformation(0.162F))
            .texOffs(126, 100).addBox(1.5F, 1.5F, -4.75F, 3F, 2F, 2F, new CubeDeformation(0.171F))
            .texOffs(137, 100).addBox(3.2F, 2.45F, -4.55F, 1F, 2F, 1F, new CubeDeformation(0.18F))
            .texOffs(142, 100).addBox(1.5F, 1.6F, -4.88F, 1F, 2F, 1F, new CubeDeformation(0.189F))
            .texOffs(147, 100).addBox(-4.5F, 1.5F, -4.75F, 3F, 2F, 2F, new CubeDeformation(0.198F))
            .texOffs(158, 100).addBox(-4.2F, 2.45F, -4.55F, 1F, 2F, 1F, new CubeDeformation(0.207F))
            .texOffs(163, 100).addBox(-2.5F, 1.6F, -4.88F, 1F, 2F, 1F, new CubeDeformation(0.216F))
            .texOffs(168, 100).addBox(1.28F, 2.25F, -5.45F, 2F, 2F, 1F, new CubeDeformation(0.225F))
            .texOffs(175, 100).addBox(1.78F, 2.85F, -5.73F, 1F, 1F, 1F, new CubeDeformation(0.234F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(40, 46).addBox(-3F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(0F))
            .texOffs(180, 100).addBox(-3.0F, 0F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.011000000000000001F))
            .texOffs(199, 100).addBox(-3.0F, 2F, -2.5F, 4F, 2F, 5F, new CubeDeformation(-0.0020000000000000018F))
            .texOffs(218, 100).addBox(-4.04F, -1F, -3.0F, 5F, 3F, 6F, new CubeDeformation(0.006999999999999999F))
            .texOffs(0, 112).addBox(-4.04F, -2F, -3.5F, 5F, 3F, 7F, new CubeDeformation(0.015999999999999997F))
            .texOffs(25, 112).addBox(-3.32F, -2.6F, -3.0F, 4F, 1F, 6F, new CubeDeformation(0.024999999999999998F))
            .texOffs(46, 112).addBox(-4.26F, -0.45F, -3.0F, 1F, 3F, 2F, new CubeDeformation(0.034F))
            .texOffs(53, 112).addBox(-4.26F, -1.25F, -1.0F, 1F, 3F, 2F, new CubeDeformation(0.043F))
            .texOffs(60, 112).addBox(-4.26F, -0.45F, 1.0F, 1F, 3F, 2F, new CubeDeformation(0.05199999999999999F))
            .texOffs(67, 112).addBox(-3.0F, 5F, -2.5F, 4F, 4F, 5F, new CubeDeformation(0.061F))
            .texOffs(86, 112).addBox(-3.0F, 8F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.06999999999999999F))
            .texOffs(105, 112).addBox(-3.0F, 4.8F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.079F))
            .texOffs(124, 112).addBox(-3.0F, 8.1F, -2.0F, 4F, 2F, 4F, new CubeDeformation(0.088F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(40, 46).addBox(-1F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(0F))
            .texOffs(0, 123).addBox(-1.0F, 0F, -2.5F, 4F, 6F, 5F, new CubeDeformation(-0.011000000000000001F))
            .texOffs(19, 123).addBox(-1.0F, 2F, -2.5F, 4F, 2F, 5F, new CubeDeformation(-0.0020000000000000018F))
            .texOffs(38, 123).addBox(-0.96F, -1F, -3.0F, 5F, 3F, 6F, new CubeDeformation(0.006999999999999999F))
            .texOffs(61, 123).addBox(-0.96F, -2F, -3.5F, 5F, 3F, 7F, new CubeDeformation(0.015999999999999997F))
            .texOffs(86, 123).addBox(-0.68F, -2.6F, -3.0F, 4F, 1F, 6F, new CubeDeformation(0.024999999999999998F))
            .texOffs(107, 123).addBox(3.26F, -0.45F, -3.0F, 1F, 3F, 2F, new CubeDeformation(0.034F))
            .texOffs(114, 123).addBox(3.26F, -1.25F, -1.0F, 1F, 3F, 2F, new CubeDeformation(0.043F))
            .texOffs(121, 123).addBox(3.26F, -0.45F, 1.0F, 1F, 3F, 2F, new CubeDeformation(0.05199999999999999F))
            .texOffs(128, 123).addBox(-1.0F, 5F, -2.5F, 4F, 4F, 5F, new CubeDeformation(0.061F))
            .texOffs(147, 123).addBox(-1.0F, 8F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.06999999999999999F))
            .texOffs(166, 123).addBox(-1.0F, 4.8F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.079F))
            .texOffs(185, 123).addBox(-1.0F, 8.1F, -2.0F, 4F, 2F, 4F, new CubeDeformation(0.088F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(0, 22).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(0F))
            .texOffs(141, 112).addBox(-2.0F, 0F, -2.0F, 4F, 6F, 4F, new CubeDeformation(0.034F))
            .texOffs(158, 112).addBox(-2.0F, 6F, -2.5F, 4F, 5F, 5F, new CubeDeformation(-0.037000000000000005F))
            .texOffs(177, 112).addBox(-2.0F, 8F, -2.5F, 4F, 1F, 5F, new CubeDeformation(-0.028F))
            .texOffs(196, 112).addBox(-2.0F, 5F, -2.5F, 4F, 2F, 5F, new CubeDeformation(-0.019000000000000003F))
            .texOffs(215, 112).addBox(-2.0F, 5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(-0.010000000000000002F))
            .texOffs(234, 112).addBox(-2.0F, 10F, -3.45F, 4F, 2F, 6F, new CubeDeformation(-0.0010000000000000009F)), PartPose.offset(-2F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(0, 22).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(0F))
            .texOffs(202, 123).addBox(-2.0F, 0F, -2.0F, 4F, 6F, 4F, new CubeDeformation(0.034F))
            .texOffs(219, 123).addBox(-2.0F, 6F, -2.5F, 4F, 5F, 5F, new CubeDeformation(-0.037000000000000005F))
            .texOffs(238, 123).addBox(-2.0F, 8F, -2.5F, 4F, 1F, 5F, new CubeDeformation(-0.028F))
            .texOffs(0, 135).addBox(-2.0F, 5F, -2.5F, 4F, 2F, 5F, new CubeDeformation(-0.019000000000000003F))
            .texOffs(19, 135).addBox(-2.0F, 5F, -2.5F, 4F, 1F, 5F, new CubeDeformation(-0.010000000000000002F))
            .texOffs(38, 135).addBox(-2.0F, 10F, -3.45F, 4F, 2F, 6F, new CubeDeformation(-0.0010000000000000009F)), PartPose.offset(2F, 12F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }
    static ModelPart provoker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4F, -10F, -4F, 8F, 10F, 8F, new CubeDeformation(0F))
            .texOffs(24, 0).addBox(-1F, -3F, -6F, 2F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(0, 66).addBox(-4.5F, -10.12F, -4.5F, 9F, 4F, 9F, new CubeDeformation(0.009F))
            .texOffs(37, 66).addBox(-4.0F, -11.6F, -4.0F, 8F, 2F, 8F, new CubeDeformation(0.018F))
            .texOffs(70, 66).addBox(-3.0F, -12.4F, -3.0F, 6F, 1F, 6F, new CubeDeformation(0.027F))
            .texOffs(95, 66).addBox(-2.0F, -13.23F, -2.0F, 4F, 1F, 4F, new CubeDeformation(0.036F))
            .texOffs(112, 66).addBox(-1.0F, -14.12F, -1.0F, 2F, 1F, 2F, new CubeDeformation(0.045F))
            .texOffs(121, 66).addBox(-1.0F, -14.7F, -0.45F, 2F, 1F, 4F, new CubeDeformation(0.054F))
            .texOffs(134, 66).addBox(-1.0F, -14.5F, 2.75F, 2F, 2F, 2F, new CubeDeformation(0.063F))
            .texOffs(143, 66).addBox(-1.0F, -12.65F, 3.8F, 2F, 1F, 2F, new CubeDeformation(0.072F))
            .texOffs(152, 66).addBox(-5.0F, -7.25F, -5.0F, 10F, 1F, 10F, new CubeDeformation(0.081F))
            .texOffs(193, 66).addBox(-5.5F, -9.14F, -5.0F, 11F, 2F, 10F, new CubeDeformation(0.09F))
            .texOffs(0, 80).addBox(-5.0F, -9.98F, -5.0F, 10F, 1F, 10F, new CubeDeformation(0.099F))
            .texOffs(41, 80).addBox(-1.0F, -10.35F, -5.42F, 2F, 3F, 1F, new CubeDeformation(0.108F))
            .texOffs(48, 80).addBox(-0.5F, -9.1F, -5.85F, 1F, 1F, 1F, new CubeDeformation(0.117F))
            .texOffs(53, 80).addBox(-4.5F, -6.4F, 2.7F, 9F, 6F, 2F, new CubeDeformation(0.126F))
            .texOffs(76, 80).addBox(3.72F, -6.75F, -2.85F, 1F, 5F, 7F, new CubeDeformation(0.135F))
            .texOffs(93, 80).addBox(4.2F, -7F, -1.55F, 1F, 5F, 4F, new CubeDeformation(0.144F))
            .texOffs(104, 80).addBox(4.53F, -5F, -0.65F, 1F, 1F, 2F, new CubeDeformation(0.153F))
            .texOffs(111, 80).addBox(3.6F, -3.6F, 1.5F, 1F, 3F, 2F, new CubeDeformation(0.162F))
            .texOffs(118, 80).addBox(3.1F, -8.88F, -5.11F, 1F, 2F, 1F, new CubeDeformation(0.171F))
            .texOffs(123, 80).addBox(-4.72F, -6.75F, -2.85F, 1F, 5F, 7F, new CubeDeformation(0.18F))
            .texOffs(140, 80).addBox(-5.2F, -7F, -1.55F, 1F, 5F, 4F, new CubeDeformation(0.189F))
            .texOffs(151, 80).addBox(-5.53F, -5F, -0.65F, 1F, 1F, 2F, new CubeDeformation(0.198F))
            .texOffs(158, 80).addBox(-4.6F, -3.6F, 1.5F, 1F, 3F, 2F, new CubeDeformation(0.207F))
            .texOffs(165, 80).addBox(-4.1F, -8.88F, -5.11F, 1F, 2F, 1F, new CubeDeformation(0.216F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(16, 20).addBox(-4F, 0F, -3F, 8F, 12F, 6F, new CubeDeformation(0F))
            .texOffs(170, 80).addBox(-4.0F, 0F, -3.5F, 8F, 12F, 7F, new CubeDeformation(0.009F))
            .texOffs(201, 80).addBox(-4.0F, 7F, -4.0F, 8F, 2F, 8F, new CubeDeformation(0.018F))
            .texOffs(0, 100).addBox(-4.0F, 5F, -4.0F, 8F, 2F, 8F, new CubeDeformation(0.027F))
            .texOffs(33, 100).addBox(-4.0F, 3F, -4.0F, 8F, 2F, 8F, new CubeDeformation(0.036F))
            .texOffs(66, 100).addBox(-4.5F, 1F, -4.0F, 9F, 2F, 8F, new CubeDeformation(0.045F))
            .texOffs(101, 100).addBox(-4.0F, 0.48F, -4.0F, 8F, 1F, 8F, new CubeDeformation(0.054F))
            .texOffs(134, 100).addBox(-1.15F, 1.75F, -4.35F, 5F, 2F, 1F, new CubeDeformation(0.063F))
            .texOffs(147, 100).addBox(0.8F, 3.58F, -4.46F, 3F, 1F, 1F, new CubeDeformation(0.072F))
            .texOffs(156, 100).addBox(-4.0F, 1.7F, -4.65F, 2F, 2F, 1F, new CubeDeformation(0.081F))
            .texOffs(163, 100).addBox(-2.64F, 2.8F, -4.65F, 2F, 2F, 1F, new CubeDeformation(0.09F))
            .texOffs(170, 100).addBox(-1.28F, 3.9F, -4.65F, 2F, 2F, 1F, new CubeDeformation(0.099F))
            .texOffs(177, 100).addBox(0.08F, 5.0F, -4.65F, 2F, 2F, 1F, new CubeDeformation(0.108F))
            .texOffs(184, 100).addBox(1.44F, 6.1F, -4.65F, 2F, 2F, 1F, new CubeDeformation(0.117F))
            .texOffs(191, 100).addBox(-2.65F, 2.88F, -5.22F, 2F, 2F, 1F, new CubeDeformation(0.126F))
            .texOffs(198, 100).addBox(-2.15F, 3.42F, -5.5F, 1F, 1F, 1F, new CubeDeformation(0.135F))
            .texOffs(203, 100).addBox(-4.5F, 9F, -4.0F, 9F, 2F, 8F, new CubeDeformation(0.144F))
            .texOffs(238, 100).addBox(-1.5F, 9F, -4.5F, 3F, 2F, 1F, new CubeDeformation(0.153F))
            .texOffs(247, 100).addBox(-0.5F, 9.52F, -4.94F, 1F, 1F, 1F, new CubeDeformation(0.162F))
            .texOffs(0, 111).addBox(2.0F, 8.7F, -5.0F, 2F, 3F, 2F, new CubeDeformation(0.171F))
            .texOffs(9, 111).addBox(2.0F, 9F, -5.2F, 2F, 1F, 1F, new CubeDeformation(0.18F))
            .texOffs(16, 111).addBox(-4.0F, 3F, 3.5F, 8F, 8F, 1F, new CubeDeformation(0.189F))
            .texOffs(35, 111).addBox(-3.0F, 2.65F, 3.85F, 6F, 8F, 1F, new CubeDeformation(0.198F))
            .texOffs(50, 111).addBox(-4.0F, 1.3F, 3.95F, 8F, 3F, 1F, new CubeDeformation(0.207F))
            .texOffs(69, 111).addBox(-1.0F, 5.3F, 4.28F, 2F, 1F, 1F, new CubeDeformation(0.216F))
            .texOffs(76, 111).addBox(-2.0F, 6.3F, 4.28F, 4F, 1F, 1F, new CubeDeformation(0.225F))
            .texOffs(87, 111).addBox(-3.0F, 7.3F, 4.28F, 6F, 1F, 1F, new CubeDeformation(0.234F))
            .texOffs(102, 111).addBox(-1.0F, 7.45F, 4.34F, 2F, 2F, 1F, new CubeDeformation(0.243F)), PartPose.offset(0F, 0F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(40, 46).addBox(-3F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(0F))
            .texOffs(109, 111).addBox(-3.0F, -1F, -2.5F, 4F, 6F, 5F, new CubeDeformation(0.016F))
            .texOffs(128, 111).addBox(-3.75F, -2F, -3.0F, 5F, 3F, 6F, new CubeDeformation(0.024999999999999998F))
            .texOffs(151, 111).addBox(-3.75F, 0F, -3.0F, 5F, 1F, 6F, new CubeDeformation(0.034F))
            .texOffs(174, 111).addBox(-3.6F, -2F, -3.0F, 5F, 1F, 6F, new CubeDeformation(0.043F))
            .texOffs(197, 111).addBox(-3.0F, 3.7F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.052F))
            .texOffs(216, 111).addBox(-3.0F, 5F, -2.5F, 4F, 4F, 5F, new CubeDeformation(0.061F))
            .texOffs(235, 111).addBox(-3.0F, 4.85F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.07F))
            .texOffs(0, 123).addBox(-3.0F, 7F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.079F))
            .texOffs(19, 123).addBox(-3.0F, 8.1F, -2.0F, 4F, 2F, 4F, new CubeDeformation(0.08800000000000001F)), PartPose.offset(-5F, 2F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(40, 46).addBox(-1F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(0F))
            .texOffs(158, 123).addBox(-1.0F, -1F, -2.5F, 4F, 6F, 5F, new CubeDeformation(0.016F))
            .texOffs(177, 123).addBox(-1.25F, -2F, -3.0F, 5F, 3F, 6F, new CubeDeformation(0.024999999999999998F))
            .texOffs(200, 123).addBox(-1.25F, 0F, -3.0F, 5F, 1F, 6F, new CubeDeformation(0.034F))
            .texOffs(223, 123).addBox(-1.4F, -2F, -3.0F, 5F, 1F, 6F, new CubeDeformation(0.043F))
            .texOffs(0, 135).addBox(-1.0F, 3.7F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.052F))
            .texOffs(19, 135).addBox(-1.0F, 5F, -2.5F, 4F, 4F, 5F, new CubeDeformation(0.061F))
            .texOffs(38, 135).addBox(-1.0F, 4.85F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.07F))
            .texOffs(57, 135).addBox(-1.0F, 7F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.079F))
            .texOffs(76, 135).addBox(-1.0F, 8.1F, -2.0F, 4F, 2F, 4F, new CubeDeformation(0.08800000000000001F)), PartPose.offset(5F, 2F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(0, 22).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(0F))
            .texOffs(36, 123).addBox(-2.0F, 0F, -2.5F, 4F, 5F, 5F, new CubeDeformation(0.016F))
            .texOffs(55, 123).addBox(-1.5F, 0.3F, -2.88F, 3F, 4F, 1F, new CubeDeformation(0.024999999999999998F))
            .texOffs(64, 123).addBox(-1.5F, 3.35F, -3.04F, 3F, 1F, 1F, new CubeDeformation(0.034F))
            .texOffs(73, 123).addBox(-2.0F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(0.043F))
            .texOffs(92, 123).addBox(-2.0F, 8F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.052F))
            .texOffs(111, 123).addBox(-2.0F, 4F, -2.5F, 4F, 2F, 5F, new CubeDeformation(0.061F))
            .texOffs(130, 123).addBox(-1.0F, 4.8F, -2.73F, 2F, 1F, 1F, new CubeDeformation(0.07F))
            .texOffs(137, 123).addBox(-2.0F, 10F, -3.5F, 4F, 2F, 6F, new CubeDeformation(0.079F)), PartPose.offset(-2F, 12F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(0, 22).addBox(-2F, 0F, -2F, 4F, 12F, 4F, new CubeDeformation(0F))
            .texOffs(93, 135).addBox(-2.0F, 0F, -2.5F, 4F, 5F, 5F, new CubeDeformation(0.016F))
            .texOffs(112, 135).addBox(-1.5F, 0.3F, -2.88F, 3F, 4F, 1F, new CubeDeformation(0.024999999999999998F))
            .texOffs(121, 135).addBox(-1.5F, 3.35F, -3.04F, 3F, 1F, 1F, new CubeDeformation(0.034F))
            .texOffs(130, 135).addBox(-2.0F, 5F, -2.5F, 4F, 6F, 5F, new CubeDeformation(0.043F))
            .texOffs(149, 135).addBox(-2.0F, 8F, -2.5F, 4F, 1F, 5F, new CubeDeformation(0.052F))
            .texOffs(168, 135).addBox(-2.0F, 4F, -2.5F, 4F, 2F, 5F, new CubeDeformation(0.061F))
            .texOffs(187, 135).addBox(-1.0F, 4.8F, -2.73F, 2F, 1F, 1F, new CubeDeformation(0.07F))
            .texOffs(194, 135).addBox(-2.0F, 10F, -3.5F, 4F, 2F, 6F, new CubeDeformation(0.079F)), PartPose.offset(2F, 12F, 0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }
}

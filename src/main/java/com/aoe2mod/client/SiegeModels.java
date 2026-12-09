package com.aoe2mod.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** SINH TỰ ĐỘNG bởi tools/gen_siege_art.py (dữ liệu: tools/siege_models.py) - đừng sửa tay. Hình dạng 9 vũ khí công thành. */
public final class SiegeModels {
    private SiegeModels() {}

    public static LayerDefinition create(String id) {
        return switch (id) {
            case "battering_ram" -> battering_ram();
            case "mangonel" -> mangonel();
            case "bombard_cannon" -> WagonCannon.layer();
            case "mounted_catapult" -> MountedCatapult.layer();
            case "corpse_wagon" -> CorpseWagon.layer();
            default -> throw new IllegalArgumentException(id);
        };
    }

    /** Tên các part gốc (bánh xe wheel_* / wheel_s_* nhỏ, vải cloth_*) để SiegeModel biết cái nào cần quay / nhuộm. */
    public static String[] wheels(String id) {
        return switch (id) {
            case "battering_ram" -> new String[]{"wheel_lf", "wheel_rf", "wheel_lb", "wheel_rb"};
            case "mangonel" -> new String[]{"wheel_lf", "wheel_rf", "wheel_lb", "wheel_rb"};
            case "bombard_cannon" -> new String[]{"wheel_l", "wheel_r"};
            case "corpse_wagon" -> CorpseWagon.WHEELS;
            default -> new String[0];
        };
    }

    public static String[] cloth(String id) {
        return switch (id) {
            case "battering_ram" -> new String[]{"cloth_0"};
            case "mangonel" -> new String[]{"cloth_0"};
            case "bombard_cannon" -> new String[0];
            case "mounted_catapult" -> MountedCatapult.CLOTH;
            case "corpse_wagon" -> CorpseWagon.CLOTH;
            default -> new String[0];
        };
    }

    public static final String[] IDS = {"battering_ram", "mangonel", "bombard_cannon", "mounted_catapult", "corpse_wagon"};

    private static LayerDefinition battering_ram() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-11F, -9F, -19F, 3F, 4F, 38F).texOffs(0, 0).addBox(8F, -9F, -19F, 3F, 4F, 38F).texOffs(0, 0).addBox(-11F, -9F, -17.5F, 22F, 3F, 3F).texOffs(0, 0).addBox(-11F, -9F, -7.5F, 22F, 3F, 3F).texOffs(0, 0).addBox(-11F, -9F, 4.5F, 22F, 3F, 3F).texOffs(0, 0).addBox(-11F, -9F, 14.5F, 22F, 3F, 3F).texOffs(0, 0).addBox(-8F, -9.2F, -19F, 16F, 1.2F, 38F).texOffs(0, 0).addBox(-13.5F, -7F, -12F, 27F, 2F, 2F).texOffs(0, 0).addBox(-13.5F, -7F, 10F, 27F, 2F, 2F).texOffs(0, 0).addBox(-11F, -20F, -16F, 3F, 11F, 3F).texOffs(0, 0).addBox(-11F, -20F, -1.5F, 3F, 11F, 3F).texOffs(0, 0).addBox(-11F, -20F, 13F, 3F, 11F, 3F).texOffs(0, 0).addBox(8F, -20F, -16F, 3F, 11F, 3F).texOffs(0, 0).addBox(8F, -20F, -1.5F, 3F, 11F, 3F).texOffs(0, 0).addBox(8F, -20F, 13F, 3F, 11F, 3F).texOffs(0, 0).addBox(-13F, -22F, -21F, 26F, 2F, 21F).texOffs(0, 0).addBox(-13F, -22F, 0F, 26F, 2F, 21F).texOffs(0, 0).addBox(-10F, -24F, -21F, 20F, 2F, 42F).texOffs(0, 0).addBox(-7F, -26F, -21F, 14F, 2F, 42F).texOffs(0, 0).addBox(-4F, -28F, -21F, 8F, 2F, 42F).texOffs(0, 0).addBox(-2F, -29.5F, -21F, 4F, 1.5F, 42F).texOffs(0, 0).addBox(-0.5F, -37F, -19.5F, 1F, 8F, 1F), PartPose.offset(0F, 24F, 0F));
        PartDefinition p1 = root.addOrReplaceChild("swing", CubeListBuilder.create().texOffs(0, 96).addBox(-0.6F, -0.2F, -9.5F, 1.2F, 3.4F, 1.2F).texOffs(0, 96).addBox(-0.6F, -0.2F, 8.5F, 1.2F, 3.4F, 1.2F).texOffs(0, 0).addBox(-3F, 3F, -27F, 6F, 6F, 44F).texOffs(0, 64).addBox(-3.6F, 2.4F, -31F, 7.2F, 7.2F, 4F).texOffs(0, 64).addBox(-3.4F, 2.6F, -22F, 6.8F, 6.8F, 1.2F).texOffs(0, 64).addBox(-3.4F, 2.6F, 11F, 6.8F, 6.8F, 1.2F), PartPose.offset(0F, 4F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("cloth_0", CubeListBuilder.create().texOffs(0, 184).addBox(-0.5F, -0F, 0.5F, 1F, 6F, 10F), PartPose.offset(0F, -12.5F, -19F));
        PartDefinition p3 = root.addOrReplaceChild("wheel_lf", CubeListBuilder.create().texOffs(0, 64).addBox(-2.8F, -1.6F, -1.6F, 5.6F, 3.2F, 3.2F), PartPose.offset(-13F, 18F, -11F));
        PartDefinition p4 = p3.addOrReplaceChild("wheel_lf_r0", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p5 = p3.addOrReplaceChild("wheel_lf_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.785398F, 0F, 0F));
        PartDefinition p6 = p3.addOrReplaceChild("wheel_lf_r2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p7 = p3.addOrReplaceChild("wheel_lf_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.35619F, 0F, 0F));
        PartDefinition p8 = p3.addOrReplaceChild("wheel_lf_r4", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p9 = p3.addOrReplaceChild("wheel_lf_r5", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.92699F, 0F, 0F));
        PartDefinition p10 = p3.addOrReplaceChild("wheel_lf_r6", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.71239F, 0F, 0F));
        PartDefinition p11 = p3.addOrReplaceChild("wheel_lf_r7", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.49779F, 0F, 0F));
        PartDefinition p12 = p3.addOrReplaceChild("wheel_lf_s0", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p13 = p3.addOrReplaceChild("wheel_lf_s1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.0472F, 0F, 0F));
        PartDefinition p14 = p3.addOrReplaceChild("wheel_lf_s2", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.0944F, 0F, 0F));
        PartDefinition p15 = p3.addOrReplaceChild("wheel_lf_s3", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p16 = p3.addOrReplaceChild("wheel_lf_s4", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.18879F, 0F, 0F));
        PartDefinition p17 = p3.addOrReplaceChild("wheel_lf_s5", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.23599F, 0F, 0F));
        PartDefinition p18 = root.addOrReplaceChild("wheel_rf", CubeListBuilder.create().texOffs(0, 64).addBox(-2.8F, -1.6F, -1.6F, 5.6F, 3.2F, 3.2F), PartPose.offset(13F, 18F, -11F));
        PartDefinition p19 = p18.addOrReplaceChild("wheel_rf_r0", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p20 = p18.addOrReplaceChild("wheel_rf_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.785398F, 0F, 0F));
        PartDefinition p21 = p18.addOrReplaceChild("wheel_rf_r2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p22 = p18.addOrReplaceChild("wheel_rf_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.35619F, 0F, 0F));
        PartDefinition p23 = p18.addOrReplaceChild("wheel_rf_r4", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p24 = p18.addOrReplaceChild("wheel_rf_r5", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.92699F, 0F, 0F));
        PartDefinition p25 = p18.addOrReplaceChild("wheel_rf_r6", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.71239F, 0F, 0F));
        PartDefinition p26 = p18.addOrReplaceChild("wheel_rf_r7", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.49779F, 0F, 0F));
        PartDefinition p27 = p18.addOrReplaceChild("wheel_rf_s0", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p28 = p18.addOrReplaceChild("wheel_rf_s1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.0472F, 0F, 0F));
        PartDefinition p29 = p18.addOrReplaceChild("wheel_rf_s2", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.0944F, 0F, 0F));
        PartDefinition p30 = p18.addOrReplaceChild("wheel_rf_s3", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p31 = p18.addOrReplaceChild("wheel_rf_s4", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.18879F, 0F, 0F));
        PartDefinition p32 = p18.addOrReplaceChild("wheel_rf_s5", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.23599F, 0F, 0F));
        PartDefinition p33 = root.addOrReplaceChild("wheel_lb", CubeListBuilder.create().texOffs(0, 64).addBox(-2.8F, -1.6F, -1.6F, 5.6F, 3.2F, 3.2F), PartPose.offset(-13F, 18F, 11F));
        PartDefinition p34 = p33.addOrReplaceChild("wheel_lb_r0", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p35 = p33.addOrReplaceChild("wheel_lb_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.785398F, 0F, 0F));
        PartDefinition p36 = p33.addOrReplaceChild("wheel_lb_r2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p37 = p33.addOrReplaceChild("wheel_lb_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.35619F, 0F, 0F));
        PartDefinition p38 = p33.addOrReplaceChild("wheel_lb_r4", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p39 = p33.addOrReplaceChild("wheel_lb_r5", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.92699F, 0F, 0F));
        PartDefinition p40 = p33.addOrReplaceChild("wheel_lb_r6", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.71239F, 0F, 0F));
        PartDefinition p41 = p33.addOrReplaceChild("wheel_lb_r7", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.49779F, 0F, 0F));
        PartDefinition p42 = p33.addOrReplaceChild("wheel_lb_s0", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p43 = p33.addOrReplaceChild("wheel_lb_s1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.0472F, 0F, 0F));
        PartDefinition p44 = p33.addOrReplaceChild("wheel_lb_s2", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.0944F, 0F, 0F));
        PartDefinition p45 = p33.addOrReplaceChild("wheel_lb_s3", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p46 = p33.addOrReplaceChild("wheel_lb_s4", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.18879F, 0F, 0F));
        PartDefinition p47 = p33.addOrReplaceChild("wheel_lb_s5", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.23599F, 0F, 0F));
        PartDefinition p48 = root.addOrReplaceChild("wheel_rb", CubeListBuilder.create().texOffs(0, 64).addBox(-2.8F, -1.6F, -1.6F, 5.6F, 3.2F, 3.2F), PartPose.offset(13F, 18F, 11F));
        PartDefinition p49 = p48.addOrReplaceChild("wheel_rb_r0", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p50 = p48.addOrReplaceChild("wheel_rb_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.785398F, 0F, 0F));
        PartDefinition p51 = p48.addOrReplaceChild("wheel_rb_r2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p52 = p48.addOrReplaceChild("wheel_rb_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.35619F, 0F, 0F));
        PartDefinition p53 = p48.addOrReplaceChild("wheel_rb_r4", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p54 = p48.addOrReplaceChild("wheel_rb_r5", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.92699F, 0F, 0F));
        PartDefinition p55 = p48.addOrReplaceChild("wheel_rb_r6", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.71239F, 0F, 0F));
        PartDefinition p56 = p48.addOrReplaceChild("wheel_rb_r7", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.49779F, 0F, 0F));
        PartDefinition p57 = p48.addOrReplaceChild("wheel_rb_s0", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p58 = p48.addOrReplaceChild("wheel_rb_s1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.0472F, 0F, 0F));
        PartDefinition p59 = p48.addOrReplaceChild("wheel_rb_s2", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.0944F, 0F, 0F));
        PartDefinition p60 = p48.addOrReplaceChild("wheel_rb_s3", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p61 = p48.addOrReplaceChild("wheel_rb_s4", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.18879F, 0F, 0F));
        PartDefinition p62 = p48.addOrReplaceChild("wheel_rb_s5", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.23599F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 216);
    }

    private static LayerDefinition mangonel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-11F, -9F, -17F, 3F, 4F, 34F).texOffs(0, 0).addBox(8F, -9F, -17F, 3F, 4F, 34F).texOffs(0, 0).addBox(-11F, -9F, -17F, 22F, 3F, 3F).texOffs(0, 0).addBox(-11F, -9F, -1.5F, 22F, 3F, 3F).texOffs(0, 0).addBox(-11F, -9F, 14F, 22F, 3F, 3F).texOffs(0, 0).addBox(-8F, -9.2F, -17F, 16F, 1.2F, 34F).texOffs(0, 0).addBox(-13.5F, -7F, -11F, 27F, 2F, 2F).texOffs(0, 0).addBox(-13.5F, -7F, 9F, 27F, 2F, 2F).texOffs(0, 0).addBox(-6.5F, -14.5F, -4.5F, 13F, 2F, 2.5F).texOffs(0, 0).addBox(-6.5F, -14.5F, 5.6F, 13F, 2F, 2.5F).texOffs(0, 0).addBox(-10F, -22.6F, 0F, 20F, 3.4F, 4.4F).texOffs(0, 96).addBox(-9.2F, -25.5F, -0.8F, 4.6F, 9F, 5.6F).texOffs(0, 0).addBox(-9.6F, -17F, -1.2F, 5.4F, 1.2F, 6.4F).texOffs(0, 0).addBox(-9.6F, -26.4F, -1.2F, 5.4F, 1.2F, 6.4F).texOffs(0, 96).addBox(4.6F, -25.5F, -0.8F, 4.6F, 9F, 5.6F).texOffs(0, 0).addBox(4.2F, -17F, -1.2F, 5.4F, 1.2F, 6.4F).texOffs(0, 0).addBox(4.2F, -26.4F, -1.2F, 5.4F, 1.2F, 6.4F).texOffs(0, 0).addBox(-5.5F, -18F, 9.5F, 1.6F, 9F, 6F).texOffs(0, 0).addBox(4F, -18F, 9.5F, 1.6F, 9F, 6F).texOffs(0, 96).addBox(-4F, -16F, 10.6F, 8F, 5F, 5F).texOffs(0, 64).addBox(5.6F, -14F, 12.4F, 3.4F, 1.6F, 1.6F).texOffs(0, 64).addBox(8.4F, -14.4F, 12.4F, 1.6F, 5.2F, 1.6F).texOffs(0, 64).addBox(-6.6F, -17.1F, 10.1F, 1F, 6.5F, 6.5F).texOffs(0, 0).addBox(-9.5F, -15F, -10F, 1.8F, 6F, 2.5F).texOffs(0, 0).addBox(8.5F, -15F, -10F, 1.8F, 6F, 2.5F).texOffs(0, 96).addBox(-9.5F, -15.7F, -10.6F, 19F, 2.2F, 3.6F).texOffs(0, 0).addBox(-9.7F, -31F, -15.5F, 1F, 22F, 1F), PartPose.offset(0F, 24F, 0F));
        PartDefinition p1 = root.addOrReplaceChild("post_lf", CubeListBuilder.create().texOffs(0, 0).addBox(-1.6F, -15.5F, -1.6F, 3.2F, 15.5F, 3.2F), PartPose.offsetAndRotation(-8F, 15F, -5F, -0.49F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("post_lb", CubeListBuilder.create().texOffs(0, 0).addBox(-1.6F, -15.5F, -1.6F, 3.2F, 15.5F, 3.2F), PartPose.offsetAndRotation(-8F, 15F, 9F, 0.49F, 0F, 0F));
        PartDefinition p3 = root.addOrReplaceChild("post_rf", CubeListBuilder.create().texOffs(0, 0).addBox(-1.6F, -15.5F, -1.6F, 3.2F, 15.5F, 3.2F), PartPose.offsetAndRotation(8F, 15F, -5F, -0.49F, 0F, 0F));
        PartDefinition p4 = root.addOrReplaceChild("post_rb", CubeListBuilder.create().texOffs(0, 0).addBox(-1.6F, -15.5F, -1.6F, 3.2F, 15.5F, 3.2F), PartPose.offsetAndRotation(8F, 15F, 9F, 0.49F, 0F, 0F));
        PartDefinition p5 = root.addOrReplaceChild("swing", CubeListBuilder.create().texOffs(0, 0).addBox(-1.6F, -21F, -1.6F, 3.2F, 24F, 3.2F).texOffs(0, 0).addBox(-5F, -23F, -5F, 10F, 2F, 10F).texOffs(0, 0).addBox(-5F, -26F, -5F, 10F, 3F, 1F).texOffs(0, 0).addBox(-5F, -26F, 4F, 10F, 3F, 1F).texOffs(0, 0).addBox(-5F, -26F, -4F, 1F, 3F, 8F).texOffs(0, 0).addBox(4F, -26F, -4F, 1F, 3F, 8F).texOffs(0, 0).addBox(-2.2F, -6.2F, -2.2F, 4.4F, 2.2F, 4.4F), PartPose.offset(0F, 3F, 2F));
        PartDefinition p6 = p5.addOrReplaceChild("rock", CubeListBuilder.create().texOffs(0, 112).addBox(-3F, -29F, -3F, 6F, 6F, 6F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p7 = root.addOrReplaceChild("cloth_0", CubeListBuilder.create().texOffs(0, 184).addBox(-0.5F, -0F, 0.5F, 1F, 6F, 10F), PartPose.offset(-9.2F, -6.5F, -15F));
        PartDefinition p8 = root.addOrReplaceChild("wheel_lf", CubeListBuilder.create().texOffs(0, 64).addBox(-2.8F, -1.6F, -1.6F, 5.6F, 3.2F, 3.2F), PartPose.offset(-13F, 18F, -10F));
        PartDefinition p9 = p8.addOrReplaceChild("wheel_lf_r0", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p10 = p8.addOrReplaceChild("wheel_lf_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.785398F, 0F, 0F));
        PartDefinition p11 = p8.addOrReplaceChild("wheel_lf_r2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p12 = p8.addOrReplaceChild("wheel_lf_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.35619F, 0F, 0F));
        PartDefinition p13 = p8.addOrReplaceChild("wheel_lf_r4", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p14 = p8.addOrReplaceChild("wheel_lf_r5", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.92699F, 0F, 0F));
        PartDefinition p15 = p8.addOrReplaceChild("wheel_lf_r6", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.71239F, 0F, 0F));
        PartDefinition p16 = p8.addOrReplaceChild("wheel_lf_r7", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.49779F, 0F, 0F));
        PartDefinition p17 = p8.addOrReplaceChild("wheel_lf_s0", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p18 = p8.addOrReplaceChild("wheel_lf_s1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.0472F, 0F, 0F));
        PartDefinition p19 = p8.addOrReplaceChild("wheel_lf_s2", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.0944F, 0F, 0F));
        PartDefinition p20 = p8.addOrReplaceChild("wheel_lf_s3", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p21 = p8.addOrReplaceChild("wheel_lf_s4", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.18879F, 0F, 0F));
        PartDefinition p22 = p8.addOrReplaceChild("wheel_lf_s5", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.23599F, 0F, 0F));
        PartDefinition p23 = root.addOrReplaceChild("wheel_rf", CubeListBuilder.create().texOffs(0, 64).addBox(-2.8F, -1.6F, -1.6F, 5.6F, 3.2F, 3.2F), PartPose.offset(13F, 18F, -10F));
        PartDefinition p24 = p23.addOrReplaceChild("wheel_rf_r0", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p25 = p23.addOrReplaceChild("wheel_rf_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.785398F, 0F, 0F));
        PartDefinition p26 = p23.addOrReplaceChild("wheel_rf_r2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p27 = p23.addOrReplaceChild("wheel_rf_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.35619F, 0F, 0F));
        PartDefinition p28 = p23.addOrReplaceChild("wheel_rf_r4", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p29 = p23.addOrReplaceChild("wheel_rf_r5", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.92699F, 0F, 0F));
        PartDefinition p30 = p23.addOrReplaceChild("wheel_rf_r6", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.71239F, 0F, 0F));
        PartDefinition p31 = p23.addOrReplaceChild("wheel_rf_r7", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.49779F, 0F, 0F));
        PartDefinition p32 = p23.addOrReplaceChild("wheel_rf_s0", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p33 = p23.addOrReplaceChild("wheel_rf_s1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.0472F, 0F, 0F));
        PartDefinition p34 = p23.addOrReplaceChild("wheel_rf_s2", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.0944F, 0F, 0F));
        PartDefinition p35 = p23.addOrReplaceChild("wheel_rf_s3", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p36 = p23.addOrReplaceChild("wheel_rf_s4", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.18879F, 0F, 0F));
        PartDefinition p37 = p23.addOrReplaceChild("wheel_rf_s5", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.23599F, 0F, 0F));
        PartDefinition p38 = root.addOrReplaceChild("wheel_lb", CubeListBuilder.create().texOffs(0, 64).addBox(-2.8F, -1.6F, -1.6F, 5.6F, 3.2F, 3.2F), PartPose.offset(-13F, 18F, 10F));
        PartDefinition p39 = p38.addOrReplaceChild("wheel_lb_r0", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p40 = p38.addOrReplaceChild("wheel_lb_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.785398F, 0F, 0F));
        PartDefinition p41 = p38.addOrReplaceChild("wheel_lb_r2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p42 = p38.addOrReplaceChild("wheel_lb_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.35619F, 0F, 0F));
        PartDefinition p43 = p38.addOrReplaceChild("wheel_lb_r4", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p44 = p38.addOrReplaceChild("wheel_lb_r5", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.92699F, 0F, 0F));
        PartDefinition p45 = p38.addOrReplaceChild("wheel_lb_r6", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.71239F, 0F, 0F));
        PartDefinition p46 = p38.addOrReplaceChild("wheel_lb_r7", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.49779F, 0F, 0F));
        PartDefinition p47 = p38.addOrReplaceChild("wheel_lb_s0", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p48 = p38.addOrReplaceChild("wheel_lb_s1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.0472F, 0F, 0F));
        PartDefinition p49 = p38.addOrReplaceChild("wheel_lb_s2", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.0944F, 0F, 0F));
        PartDefinition p50 = p38.addOrReplaceChild("wheel_lb_s3", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p51 = p38.addOrReplaceChild("wheel_lb_s4", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.18879F, 0F, 0F));
        PartDefinition p52 = p38.addOrReplaceChild("wheel_lb_s5", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.23599F, 0F, 0F));
        PartDefinition p53 = root.addOrReplaceChild("wheel_rb", CubeListBuilder.create().texOffs(0, 64).addBox(-2.8F, -1.6F, -1.6F, 5.6F, 3.2F, 3.2F), PartPose.offset(13F, 18F, 10F));
        PartDefinition p54 = p53.addOrReplaceChild("wheel_rb_r0", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p55 = p53.addOrReplaceChild("wheel_rb_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.785398F, 0F, 0F));
        PartDefinition p56 = p53.addOrReplaceChild("wheel_rb_r2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p57 = p53.addOrReplaceChild("wheel_rb_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.35619F, 0F, 0F));
        PartDefinition p58 = p53.addOrReplaceChild("wheel_rb_r4", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p59 = p53.addOrReplaceChild("wheel_rb_r5", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.92699F, 0F, 0F));
        PartDefinition p60 = p53.addOrReplaceChild("wheel_rb_r6", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.71239F, 0F, 0F));
        PartDefinition p61 = p53.addOrReplaceChild("wheel_rb_r7", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -6F, -2.93528F, 3F, 2.4F, 5.87056F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.49779F, 0F, 0F));
        PartDefinition p62 = p53.addOrReplaceChild("wheel_rb_s0", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offset(0F, 0F, 0F));
        PartDefinition p63 = p53.addOrReplaceChild("wheel_rb_s1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 1.0472F, 0F, 0F));
        PartDefinition p64 = p53.addOrReplaceChild("wheel_rb_s2", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 2.0944F, 0F, 0F));
        PartDefinition p65 = p53.addOrReplaceChild("wheel_rb_s3", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 3.14159F, 0F, 0F));
        PartDefinition p66 = p53.addOrReplaceChild("wheel_rb_s4", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 4.18879F, 0F, 0F));
        PartDefinition p67 = p53.addOrReplaceChild("wheel_rb_s5", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -5.2F, -0.8F, 1.8F, 4F, 1.6F), PartPose.offsetAndRotation(0F, 0F, 0F, 5.23599F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 216);
    }

}

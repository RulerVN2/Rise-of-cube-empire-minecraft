package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * Model tàu (v414), ba họ: "galley" (thon, có mái chèo, bục cung thủ), "fire" (thon, ống phun lửa bằng đồng ở mũi), "hulk" (bầu, có lầu mũi và lầu lái).
 * Texture textures/entity/ship.png 256x256 chia vùng: gỗ (0,0), vải trắng (0,128), gỗ sẫm (128,128), đồng (128,192); buồm và cờ (part cloth_*) tô theo màu đội.
 * Mặt trước là -z. Animation cơ bản: thân nhấp nhô + lắc nhẹ theo sóng, buồm phập phồng, mái chèo khua khi di chuyển.
 */
public class ShipModel extends EntityModel<AoeUnitEntity> {
    public static final String[] FAMILIES = {"galley", "war_galley", "galleon", "fire_galley", "fire", "fast_fire", "hulk", "war_hulk", "carrack", "transport", "fishing", "dromon", "lou_chuan", "dragon", "camara"};

    public static ModelLayerLocation layer(String family) { return new ModelLayerLocation(new ResourceLocation(Aoe2Mod.MODID, "ship_" + family), "main"); }

    private final ModelPart root;
    private final List<ModelPart> cloth = new ArrayList<>();
    private final List<ModelPart> oarsL = new ArrayList<>(), oarsR = new ArrayList<>();
    private final ModelPart sail;
    private float bob, roll, pitch;
    private int teamColor = 0xB8322A;

    public ShipModel(ModelPart root) {
        this.root = root;
        this.sail = root.getChild("cloth_sail");
        cloth.add(sail);
        cloth.add(root.getChild("cloth_flag"));
        for (String extra : new String[]{"cloth_sail2", "cloth_sail3"}) if (root.hasChild(extra)) cloth.add(root.getChild(extra));      // v428: tàu nhiều buồm (Lou Chuan, Dragon Ship)
        for (int i = 0; i < 8; i++) {
            if (root.hasChild("oar_l" + i)) { oarsL.add(root.getChild("oar_l" + i)); oarsR.add(root.getChild("oar_r" + i)); }
        }
    }

    private static final int WU = 0, WV = 0, CU = 0, CV = 128, DU = 128, DV = 128, MU = 128, MV = 192;       // gỗ, vải, gỗ sẫm, đồng

    public static LayerDefinition create(String family) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartPose base = PartPose.offset(0.0F, 24.0F, 0.0F);
        if (family.equals("fishing")) return createFishing(mesh, r, base);
        if (family.equals("camara")) return createCamara(mesh, r, base);
        if (family.equals("galley")) return createGalley(mesh, r, base, 0);
        if (family.equals("war_galley")) return createGalley(mesh, r, base, 1);
        if (family.equals("galleon")) return createGalleon(mesh, r, base);
        if (family.equals("fire_galley")) return createFire(mesh, r, base, 0);
        if (family.equals("fire")) return createFire(mesh, r, base, 1);
        if (family.equals("fast_fire")) return createFire(mesh, r, base, 2);
        if (family.equals("transport")) return createTransport(mesh, r, base);
        if (family.equals("hulk")) return createHulk(mesh, r, base, 0);
        if (family.equals("war_hulk")) return createHulk(mesh, r, base, 1);
        if (family.equals("carrack")) return createHulk(mesh, r, base, 2);
        if (family.equals("dromon")) return createDromon(mesh, r, base);
        if (family.equals("lou_chuan")) return createLouChuan(mesh, r, base);
        if (family.equals("dragon")) return createDragon(mesh, r, base);
        boolean hulk = family.equals("hulk");
        CubeListBuilder hull = CubeListBuilder.create().texOffs(WU, WV);
        if (hulk) {
            hull.addBox(-12.0F, -13.0F, -26.0F, 24.0F, 13.0F, 52.0F)        // thân bầu
                    .addBox(-8.0F, -13.0F, -34.0F, 16.0F, 13.0F, 8.0F)       // mũi tròn
                    .addBox(-10.0F, -21.0F, -33.0F, 20.0F, 8.0F, 12.0F)      // lầu mũi
                    .addBox(-11.0F, -24.0F, 18.0F, 22.0F, 11.0F, 14.0F)      // lầu lái
                    .addBox(-13.0F, -16.0F, -21.0F, 2.0F, 3.0F, 39.0F)       // lan can trái / phải
                    .addBox(11.0F, -16.0F, -21.0F, 2.0F, 3.0F, 39.0F);
        } else {
            hull.addBox(-9.0F, -12.0F, -30.0F, 18.0F, 12.0F, 60.0F)         // thân thon
                    .addBox(-6.0F, -12.0F, -40.0F, 12.0F, 12.0F, 10.0F)      // mũi thuôn
                    .addBox(-3.0F, -15.0F, -48.0F, 6.0F, 13.0F, 8.0F)        // mỏm mũi
                    .addBox(-7.0F, -17.0F, 30.0F, 14.0F, 17.0F, 8.0F)        // đuôi cao
                    .addBox(-10.0F, -15.0F, -28.0F, 2.0F, 3.0F, 58.0F)       // lan can
                    .addBox(8.0F, -15.0F, -28.0F, 2.0F, 3.0F, 58.0F);
            if (family.equals("galley")) hull.addBox(-6.0F, -19.0F, -29.0F, 12.0F, 2.0F, 11.0F);       // bục cung thủ ở mũi
        }
        r.addOrReplaceChild("hull", hull, base);
        float mastTop = hulk ? -66.0F : -58.0F;
        r.addOrReplaceChild("mast", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-1.5F, mastTop, -3.0F, 3.0F, -mastTop - 12.0F, 3.0F)                             // cột buồm
                .addBox(hulk ? -21.0F : -18.0F, mastTop + 4.0F, -2.5F, hulk ? 42.0F : 36.0F, 2.0F, 2.0F)   // trục buồm
                .addBox(-0.5F, mastTop - 8.0F, -2.0F, 1.0F, 8.0F, 1.0F), base);                           // cán cờ
        r.addOrReplaceChild("cloth_sail", CubeListBuilder.create().texOffs(CU, CV)
                .addBox(hulk ? -20.0F : -17.0F, 0.0F, -0.5F, hulk ? 40.0F : 34.0F, hulk ? 34.0F : 28.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F + mastTop + 6.0F, -1.5F));                                      // treo dưới trục buồm, bản lề ở mép trên
        r.addOrReplaceChild("cloth_flag", CubeListBuilder.create().texOffs(CU, CV)
                .addBox(0.5F, mastTop - 8.0F, -2.0F, 10.0F, 5.0F, 1.0F), base);
        if (family.equals("fire")) {
            r.addOrReplaceChild("siphon", CubeListBuilder.create().texOffs(MU, MV)
                    .addBox(-2.0F, -19.0F, -54.0F, 4.0F, 4.0F, 18.0F)                                     // ống phun lửa
                    .addBox(-4.0F, -18.0F, -22.0F, 8.0F, 6.0F, 8.0F), base);                              // lò than
        }
        if (hulk) {
            r.addOrReplaceChild("hooks", CubeListBuilder.create().texOffs(MU, MV)
                    .addBox(-14.0F, -18.0F, -12.0F, 1.0F, 5.0F, 1.0F).addBox(-14.0F, -18.0F, 4.0F, 1.0F, 5.0F, 1.0F)
                    .addBox(13.0F, -18.0F, -12.0F, 1.0F, 5.0F, 1.0F).addBox(13.0F, -18.0F, 4.0F, 1.0F, 5.0F, 1.0F), base);   // móc câu sắt
        } else {
            int n = family.equals("galley") ? 3 : 2;
            for (int i = 0; i < n; i++) {
                float z = -14.0F + i * (n == 3 ? 14.0F : 22.0F);
                r.addOrReplaceChild("oar_l" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(-16.0F, -0.5F, -0.5F, 16.0F, 1.0F, 1.0F),
                        PartPose.offsetAndRotation(-9.0F, 15.0F, z, 0.0F, 0.0F, -0.4F));
                r.addOrReplaceChild("oar_r" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(0.0F, -0.5F, -0.5F, 16.0F, 1.0F, 1.0F),
                        PartPose.offsetAndRotation(9.0F, 15.0F, z, 0.0F, 0.0F, 0.4F));
            }
        }
        return LayerDefinition.create(mesh, 256, 256);
    }


    /** Dromon (v436, theo bảng tham chiếu): galley dài thon, mũi bậc thang + mỏ đồng, 8 khiên tròn mỗi mạn, 7 chèo mỗi bên, đài đuôi có lan can, máy ném đá giữa tàu (cần có thìa, đống đá phía sau), cột gần đuôi với buồm latin tam giác lớn. */
    private static LayerDefinition createDromon(MeshDefinition mesh, PartDefinition r, PartPose base) {
        r.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(WU, WV)
                .addBox(-9.0F, -12.0F, -30.0F, 18.0F, 12.0F, 60.0F)          // thân
                .addBox(-8.0F, -11.0F, -38.0F, 16.0F, 10.0F, 8.0F)           // mũi bậc 1
                .addBox(-6.0F, -12.0F, -44.0F, 12.0F, 10.0F, 6.0F)           // mũi bậc 2
                .addBox(-3.0F, -15.0F, -48.0F, 6.0F, 10.0F, 4.0F)            // mũi bậc 3
                .addBox(-8.0F, -10.0F, 30.0F, 16.0F, 9.0F, 6.0F)             // đuôi thu hẹp
                .addBox(-6.0F, -12.0F, 36.0F, 12.0F, 8.0F, 4.0F)
                .addBox(-8.0F, -20.0F, 22.0F, 16.0F, 8.0F, 14.0F)            // đài đuôi
                .addBox(-9.0F, -24.0F, 22.0F, 2.0F, 4.0F, 14.0F).addBox(7.0F, -24.0F, 22.0F, 2.0F, 4.0F, 14.0F)       // lan can đài
                .addBox(-9.0F, -24.0F, 35.0F, 18.0F, 4.0F, 2.0F)
                .addBox(-10.0F, -15.0F, -28.0F, 2.0F, 3.0F, 50.0F).addBox(8.0F, -15.0F, -28.0F, 2.0F, 3.0F, 50.0F), base);
        CubeListBuilder shields = CubeListBuilder.create().texOffs(MU, MV);
        for (int i = 0; i < 8; i++) {
            float z = -28.0F + i * 6.2F;
            shields.addBox(-10.5F, -15.0F, z, 1.0F, 5.0F, 5.0F).addBox(9.5F, -15.0F, z, 1.0F, 5.0F, 5.0F);
        }
        r.addOrReplaceChild("shields", shields, base);
        r.addOrReplaceChild("ram", CubeListBuilder.create().texOffs(MU, MV)
                .addBox(-2.5F, -6.0F, -60.0F, 5.0F, 4.0F, 12.0F).addBox(-3.0F, -7.0F, -50.0F, 6.0F, 5.0F, 3.0F)
                .addBox(-1.5F, -5.0F, -66.0F, 3.0F, 3.0F, 6.0F), base);                                              // mỏ đồng 3 đoạn
        r.addOrReplaceChild("engine", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-7.0F, -16.0F, -12.0F, 14.0F, 4.0F, 16.0F)           // bệ máy
                .addBox(-8.0F, -28.0F, -7.0F, 2.0F, 12.0F, 3.0F).addBox(6.0F, -28.0F, -7.0F, 2.0F, 12.0F, 3.0F)       // trụ chữ A
                .addBox(-8.0F, -28.0F, -6.0F, 16.0F, 2.0F, 2.0F)             // trục
                .addBox(-8.0F, -20.0F, -3.0F, 16.0F, 1.0F, 1.0F)             // thanh giằng
                .addBox(-2.0F, -19.0F, 12.0F, 4.0F, 4.0F, 4.0F)              // đối trọng
                .addBox(-6.0F, -16.0F, 6.0F, 12.0F, 4.0F, 12.0F), base);     // đống đá phía sau máy
        r.addOrReplaceChild("arm", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-1.5F, -1.5F, -22.0F, 3.0F, 3.0F, 28.0F)
                .addBox(-3.0F, -3.0F, -27.0F, 6.0F, 2.0F, 6.0F)              // thìa ném đá ở đầu cần
                .addBox(-3.0F, -3.0F, -27.0F, 1.0F, 4.0F, 6.0F).addBox(2.0F, -3.0F, -27.0F, 1.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F - 27.0F, -6.0F, -0.55F, 0.0F, 0.0F));
        // buồm latin: sào chéo từ mũi-thấp (z=-10,y=-34) lên đuôi-cao (z=30,y=-70)
        r.addOrReplaceChild("mast", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-1.5F, -58.0F, 13.0F, 3.0F, 46.0F, 3.0F)
                .addBox(-0.5F, -66.0F, 14.0F, 1.0F, 8.0F, 1.0F), base);
        r.addOrReplaceChild("yard", CubeListBuilder.create().texOffs(DU, DV).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 56.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F - 34.0F, -10.0F, 0.733F, 0.0F, 0.0F));
        CubeListBuilder lateen = CubeListBuilder.create().texOffs(CU, CV);
        for (int k = 0; k < 9; k++) {
            float yc = -68.0F + k * 4.0F;
            float z0 = Math.max(-10.0F, -10.0F - 1.111F * (yc + 34.0F));
            lateen.addBox(-0.5F, yc + 48.0F, z0 - 10.0F, 1.0F, 4.0F, 30.0F - z0);       // tọa độ quanh tâm buồm (0,-50,10)
        }
        r.addOrReplaceChild("cloth_sail", lateen, PartPose.offset(0.0F, 24.0F - 50.0F, 10.0F));
        r.addOrReplaceChild("cloth_flag", CubeListBuilder.create().texOffs(CU, CV).addBox(0.5F, -66.0F, 14.0F, 12.0F, 6.0F, 1.0F), base);
        r.addOrReplaceChild("steer", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-12.0F, -12.0F, 26.0F, 2.0F, 2.0F, 14.0F).addBox(10.0F, -12.0F, 26.0F, 2.0F, 2.0F, 14.0F), base);   // chèo lái
        for (int i = 0; i < 7; i++) {
            float z = -26.0F + i * 7.0F;
            r.addOrReplaceChild("oar_l" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(-18.0F, -0.5F, -0.5F, 18.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(-10.0F, 15.0F, z, 0.0F, 0.0F, -0.4F));
            r.addOrReplaceChild("oar_r" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(0.0F, -0.5F, -0.5F, 18.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(10.0F, 15.0F, z, 0.0F, 0.0F, 0.4F));
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** Thêm một tháp 4 tầng (tầng thu nhỏ dần, mái cong hai lớp, chóp) vào builder: z từ a đến b (dài b-a), đáy sàn y=-14. */
    private static void pagoda(CubeListBuilder h, float a, float b) {
        h.addBox(-11.0F, -28.0F, a, 22.0F, 14.0F, b - a)                       // tầng 1
         .addBox(-14.0F, -31.0F, a - 3.0F, 28.0F, 3.0F, b - a + 6.0F)         // mái 1
         .addBox(-9.0F, -41.0F, a + 2.0F, 18.0F, 10.0F, b - a - 4.0F)         // tầng 2
         .addBox(-12.0F, -44.0F, a - 1.0F, 24.0F, 3.0F, b - a + 2.0F)         // mái 2
         .addBox(-7.0F, -53.0F, a + 4.0F, 14.0F, 9.0F, b - a - 8.0F)          // tầng 3
         .addBox(-10.0F, -56.0F, a + 1.0F, 20.0F, 3.0F, b - a - 2.0F)         // mái 3
         .addBox(-5.0F, -64.0F, a + 6.0F, 10.0F, 8.0F, b - a - 12.0F)         // tầng 4
         .addBox(-8.0F, -67.0F, a + 3.0F, 16.0F, 3.0F, b - a - 6.0F)          // mái 4
         .addBox(-1.0F, -73.0F, (a + b) / 2.0F - 1.0F, 2.0F, 6.0F, 2.0F);     // chóp
        float[] ys = {-34.0F, -47.0F, -59.0F}, xs = {14.0F, 12.0F, 10.0F};
        for (int t = 0; t < 3; t++) {                                          // góc mái cong lên
            float x = xs[t] - 1.0F, y = ys[t];
            h.addBox(-x - 2.0F, y, a - 4.0F + t * 2.0F, 3.0F, 3.0F, 3.0F).addBox(x - 1.0F, y, a - 4.0F + t * 2.0F, 3.0F, 3.0F, 3.0F)
             .addBox(-x - 2.0F, y, b + 1.0F - t * 2.0F, 3.0F, 3.0F, 3.0F).addBox(x - 1.0F, y, b + 1.0F - t * 2.0F, 3.0F, 3.0F, 3.0F);
        }
    }

    /** Lou Chuan (v436, ship_cn.png, theo bảng tham chiếu): thân đỏ rộng, HAI tháp 4 tầng mái cong, cột + buồm cao giữa hai tháp, cột lái, máy bắn đá ở boong mũi. */
    private static LayerDefinition createLouChuan(MeshDefinition mesh, PartDefinition r, PartPose base) {
        CubeListBuilder h = CubeListBuilder.create().texOffs(WU, WV)
                .addBox(-14.0F, -14.0F, -30.0F, 28.0F, 14.0F, 64.0F)         // thân
                .addBox(-12.0F, -13.0F, -38.0F, 24.0F, 12.0F, 8.0F)          // mũi bậc 1
                .addBox(-9.0F, -13.0F, -44.0F, 18.0F, 10.0F, 6.0F)           // mũi bậc 2
                .addBox(-6.0F, -16.0F, -48.0F, 12.0F, 10.0F, 4.0F)           // mũi bậc 3
                .addBox(-12.0F, -12.0F, 34.0F, 24.0F, 11.0F, 6.0F)           // đuôi
                .addBox(-10.0F, -14.0F, 40.0F, 20.0F, 12.0F, 4.0F)
                .addBox(-15.0F, -18.0F, -34.0F, 2.0F, 4.0F, 76.0F).addBox(13.0F, -18.0F, -34.0F, 2.0F, 4.0F, 76.0F);   // lan can vàng
        pagoda(h, -16.0F, 4.0F);                                               // tháp trước
        pagoda(h, 15.0F, 35.0F);                                               // tháp sau
        r.addOrReplaceChild("hull", h, base);
        r.addOrReplaceChild("engine", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-8.0F, -28.0F, -36.0F, 3.0F, 12.0F, 3.0F).addBox(5.0F, -28.0F, -36.0F, 3.0F, 12.0F, 3.0F)     // trụ máy bắn đá
                .addBox(-8.0F, -28.0F, -35.0F, 16.0F, 2.0F, 2.0F)
                .addBox(-6.0F, -19.0F, -26.0F, 12.0F, 4.0F, 8.0F)            // bệ + đống đá
                .addBox(-1.0F, -44.0F, -45.0F, 2.0F, 30.0F, 2.0F), base);     // cột cờ mũi
        r.addOrReplaceChild("boulder", CubeListBuilder.create().texOffs(DU, DV).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F),
                PartPose.offset(0.0F, 24.0F - 17.0F, -52.0F));
        r.addOrReplaceChild("arm", CubeListBuilder.create().texOffs(DU, DV).addBox(-1.5F, -1.5F, -20.0F, 3.0F, 3.0F, 28.0F)
                .addBox(-3.0F, -3.0F, -25.0F, 6.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F - 27.0F, -35.0F, -0.55F, 0.0F, 0.0F));
        r.addOrReplaceChild("mast", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-1.0F, -74.0F, 8.5F, 2.0F, 62.0F, 2.0F).addBox(-13.0F, -72.0F, 8.7F, 26.0F, 2.0F, 2.0F)       // cột giữa hai tháp
                .addBox(-1.5F, -78.0F, 40.0F, 3.0F, 66.0F, 3.0F).addBox(-20.0F, -74.0F, 40.5F, 40.0F, 2.0F, 2.0F)     // cột lái
                .addBox(-0.5F, -86.0F, 41.0F, 1.0F, 8.0F, 1.0F), base);
        r.addOrReplaceChild("cloth_sail", CubeListBuilder.create().texOffs(CU, CV).addBox(-19.0F, 0.0F, -0.5F, 38.0F, 34.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F - 72.0F, 42.5F));
        r.addOrReplaceChild("cloth_sail2", CubeListBuilder.create().texOffs(CU, CV).addBox(-12.0F, 0.0F, -0.5F, 24.0F, 40.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F - 70.0F, 9.5F));
        r.addOrReplaceChild("cloth_flag", CubeListBuilder.create().texOffs(CU, CV).addBox(0.5F, -86.0F, 41.0F, 12.0F, 6.0F, 1.0F), base);
        for (int i = 0; i < 5; i++) {
            float z = -20.0F + i * 12.0F;
            r.addOrReplaceChild("oar_l" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(-16.0F, -0.5F, -0.5F, 16.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(-14.0F, 16.0F, z, 0.0F, 0.0F, -0.4F));
            r.addOrReplaceChild("oar_r" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(0.0F, -0.5F, -0.5F, 16.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(14.0F, 16.0F, z, 0.0F, 0.0F, 0.4F));
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** Dragon Ship (v436, ship_cn.png, theo bảng tham chiếu): thân đỏ rất dài thon, 11 khiên mỗi mạn, cổ + đầu rồng vàng há miệng ở mũi, đuôi rồng cuộn xoắn ở lái, mái rơm 3 bậc giữa tàu, 1 cột + 1 buồm nhỏ phía mũi, thùng dầu + ống tre ở boong mũi. */
    private static LayerDefinition createDragon(MeshDefinition mesh, PartDefinition r, PartPose base) {
        r.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(WU, WV)
                .addBox(-7.0F, -11.0F, -34.0F, 14.0F, 11.0F, 70.0F)          // thân rất dài
                .addBox(-6.0F, -10.0F, -42.0F, 12.0F, 9.0F, 8.0F)            // mũi
                .addBox(-5.0F, -9.0F, 36.0F, 10.0F, 8.0F, 6.0F)              // đuôi
                .addBox(-8.0F, -14.0F, -32.0F, 2.0F, 3.0F, 66.0F).addBox(6.0F, -14.0F, -32.0F, 2.0F, 3.0F, 66.0F)       // lan can
                .addBox(-1.0F, -15.0F, 30.0F, 2.0F, 4.0F, 3.0F).addBox(-1.0F, -17.0F, 33.0F, 2.0F, 6.0F, 3.0F)           // vây lưng bậc thang về đuôi
                .addBox(-1.0F, -19.0F, 36.0F, 2.0F, 8.0F, 3.0F), base);
        CubeListBuilder shields = CubeListBuilder.create().texOffs(MU, MV);                                           // 11 khiên mỗi mạn
        for (int i = 0; i < 11; i++) {
            float z = -30.0F + i * 6.0F;
            shields.addBox(-9.5F, -12.0F, z, 1.0F, 5.0F, 5.0F).addBox(8.5F, -12.0F, z, 1.0F, 5.0F, 5.0F);
        }
        r.addOrReplaceChild("shields", shields, base);
        r.addOrReplaceChild("head", CubeListBuilder.create().texOffs(MU, MV)
                .addBox(-3.5F, -16.0F, -44.0F, 7.0F, 8.0F, 6.0F)             // cổ 1
                .addBox(-3.5F, -24.0F, -47.0F, 7.0F, 9.0F, 6.0F)             // cổ 2
                .addBox(-4.0F, -32.0F, -49.0F, 8.0F, 9.0F, 7.0F)             // cổ 3
                .addBox(-5.0F, -40.0F, -56.0F, 10.0F, 9.0F, 11.0F)           // sọ
                .addBox(-4.0F, -37.0F, -66.0F, 8.0F, 5.0F, 10.0F)            // mõm trên
                .addBox(-3.5F, -32.0F, -64.0F, 7.0F, 2.0F, 8.0F)             // hàm dưới
                .addBox(-3.0F, -33.0F, -65.0F, 1.0F, 2.0F, 1.0F).addBox(2.0F, -33.0F, -65.0F, 1.0F, 2.0F, 1.0F)       // nanh
                .addBox(-5.0F, -47.0F, -53.0F, 2.0F, 8.0F, 2.0F).addBox(3.0F, -47.0F, -53.0F, 2.0F, 8.0F, 2.0F)       // sừng
                .addBox(-1.0F, -44.0F, -50.0F, 2.0F, 6.0F, 10.0F)            // bờm
                .addBox(-10.0F, -35.0F, -62.0F, 6.0F, 1.0F, 1.0F).addBox(4.0F, -35.0F, -62.0F, 6.0F, 1.0F, 1.0F)       // râu
                .addBox(-2.0F, -24.0F, 36.0F, 4.0F, 14.0F, 4.0F)             // đuôi 1 (dựng lên từ lái)
                .addBox(-2.0F, -36.0F, 35.0F, 4.0F, 12.0F, 4.0F)             // đuôi 2
                .addBox(-2.0F, -42.0F, 28.0F, 4.0F, 6.0F, 11.0F)             // đuôi 3 (cuộn về phía trước)
                .addBox(-2.0F, -42.0F, 26.0F, 4.0F, 12.0F, 4.0F)             // đuôi 4 (rủ xuống)
                .addBox(-2.0F, -34.0F, 28.0F, 4.0F, 4.0F, 4.0F)              // đuôi 5 (xoắn hồi)
                .addBox(-1.0F, -48.0F, 33.0F, 2.0F, 6.0F, 4.0F), base);      // vây đuôi
        // mái rơm 3 bậc giữa tàu (vùng texture rơm ở (0,92))
        r.addOrReplaceChild("hutposts", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-7.0F, -24.0F, -1.0F, 2.0F, 11.0F, 2.0F).addBox(5.0F, -24.0F, -1.0F, 2.0F, 11.0F, 2.0F)
                .addBox(-7.0F, -24.0F, 13.0F, 2.0F, 11.0F, 2.0F).addBox(5.0F, -24.0F, 13.0F, 2.0F, 11.0F, 2.0F), base);
        r.addOrReplaceChild("thatch", CubeListBuilder.create().texOffs(0, 92)
                .addBox(-10.0F, -26.0F, -3.0F, 20.0F, 3.0F, 20.0F)
                .addBox(-8.0F, -29.0F, -1.0F, 16.0F, 3.0F, 16.0F)
                .addBox(-5.0F, -32.0F, 2.0F, 10.0F, 3.0F, 10.0F)
                .addBox(-2.0F, -34.0F, 5.0F, 4.0F, 2.0F, 4.0F), base);
        // cột + buồm nhỏ phía mũi
        r.addOrReplaceChild("mast", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-1.5F, -46.0F, -14.0F, 3.0F, 34.0F, 3.0F).addBox(-11.0F, -44.0F, -13.5F, 22.0F, 2.0F, 2.0F)
                .addBox(-0.5F, -53.0F, -13.0F, 1.0F, 7.0F, 1.0F), base);
        r.addOrReplaceChild("cloth_sail", CubeListBuilder.create().texOffs(CU, CV).addBox(-10.0F, 0.0F, -0.5F, 20.0F, 20.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F - 42.0F, -12.5F));
        r.addOrReplaceChild("cloth_flag", CubeListBuilder.create().texOffs(CU, CV).addBox(0.5F, -53.0F, -13.0F, 10.0F, 5.0F, 1.0F), base);
        r.addOrReplaceChild("barrels", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-5.0F, -16.0F, -34.0F, 5.0F, 5.0F, 5.0F).addBox(1.0F, -16.0F, -32.0F, 5.0F, 5.0F, 5.0F)
                .addBox(-4.0F, -14.0F, -27.0F, 9.0F, 3.0F, 4.0F), base);     // ống tre phun dầu
        for (int i = 0; i < 4; i++) {
            float z = -18.0F + i * 12.0F;
            r.addOrReplaceChild("oar_l" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(-16.0F, -0.5F, -0.5F, 16.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(-8.0F, 15.0F, z, 0.0F, 0.0F, -0.4F));
            r.addOrReplaceChild("oar_r" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(0.0F, -0.5F, -0.5F, 16.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(8.0F, 15.0F, z, 0.0F, 0.0F, 0.4F));
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** Camara (v436, theo bảng tham chiếu): thuyền Goths dài thon, mũi cao + đuôi thấp đều cong lên thành sừng, 5 khiên tròn mỗi mạn, một cột giữa thuyền với buồm vuông nhỏ, 3 chèo mỗi bên. */
    private static LayerDefinition createCamara(MeshDefinition mesh, PartDefinition r, PartPose base) {
        r.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(WU, WV)
                .addBox(-6.0F, -8.0F, -20.0F, 12.0F, 8.0F, 40.0F)            // thân dài hẹp
                .addBox(-4.0F, -9.0F, -26.0F, 8.0F, 8.0F, 6.0F)              // mũi
                .addBox(-2.5F, -16.0F, -31.0F, 5.0F, 12.0F, 4.0F)            // sừng mũi (cao)
                .addBox(-4.0F, -9.0F, 20.0F, 8.0F, 8.0F, 6.0F)               // đuôi
                .addBox(-2.5F, -13.0F, 26.0F, 5.0F, 8.0F, 3.0F)              // sừng đuôi (thấp hơn)
                .addBox(-7.0F, -10.0F, -18.0F, 1.0F, 2.0F, 38.0F).addBox(6.0F, -10.0F, -18.0F, 1.0F, 2.0F, 38.0F), base);
        CubeListBuilder sh = CubeListBuilder.create().texOffs(MU, MV);
        for (int i = 0; i < 5; i++) {
            float z = -13.0F + i * 6.5F;
            sh.addBox(-7.5F, -10.0F, z, 1.0F, 5.0F, 5.0F).addBox(6.5F, -10.0F, z, 1.0F, 5.0F, 5.0F);
        }
        r.addOrReplaceChild("shields", sh, base);
        r.addOrReplaceChild("mast", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-1.0F, -46.0F, -6.0F, 2.0F, 38.0F, 2.0F).addBox(-11.0F, -44.0F, -5.5F, 22.0F, 1.0F, 1.0F)
                .addBox(-0.5F, -52.0F, -5.5F, 1.0F, 6.0F, 1.0F), base);
        r.addOrReplaceChild("cloth_sail", CubeListBuilder.create().texOffs(CU, CV).addBox(-10.0F, 0.0F, -0.5F, 20.0F, 22.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F - 43.0F, -5.0F));
        r.addOrReplaceChild("cloth_flag", CubeListBuilder.create().texOffs(CU, CV).addBox(0.5F, -52.0F, -5.5F, 8.0F, 4.0F, 1.0F), base);
        for (int i = 0; i < 3; i++) {
            float z = -8.0F + i * 9.0F;
            r.addOrReplaceChild("oar_l" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(-14.0F, -0.5F, -0.5F, 14.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(-7.0F, 17.0F, z, 0.0F, 0.0F, -0.4F));
            r.addOrReplaceChild("oar_r" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(0.0F, -0.5F, -0.5F, 14.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(7.0F, 17.0F, z, 0.0F, 0.0F, 0.4F));
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** Thuyền chiến (v437, theo bảng tham chiếu): thân thon, mũi có bục cung thủ + mỏ đồng ở mớn nước, đài đuôi có lan can + bánh lái, 7 khiên tròn mỗi mạn, 7 chèo mỗi bên, một buồm vuông. */
    private static LayerDefinition createGalley(MeshDefinition mesh, PartDefinition r, PartPose base, int v) {
        CubeListBuilder h = CubeListBuilder.create().texOffs(WU, WV)
                .addBox(-8.0F, -10.0F, -26.0F, 16.0F, 10.0F, 50.0F)           // thân thon
                .addBox(-5.0F, -9.0F, -36.0F, 10.0F, 9.0F, 10.0F)             // mũi thuôn
                .addBox(-6.0F, -14.0F, -34.0F, 12.0F, 4.0F, 10.0F)            // bục cung thủ ở mũi
                .addBox(-6.0F, -17.0F, -34.0F, 12.0F, 3.0F, 1.0F).addBox(-6.0F, -17.0F, -25.0F, 12.0F, 3.0F, 1.0F)
                .addBox(-6.0F, -17.0F, -34.0F, 1.0F, 3.0F, 10.0F).addBox(5.0F, -17.0F, -34.0F, 1.0F, 3.0F, 10.0F)
                .addBox(-7.0F, -14.0F, 22.0F, 14.0F, 14.0F, 12.0F)            // đài đuôi
                .addBox(-7.0F, -17.0F, 22.0F, 14.0F, 3.0F, 1.0F).addBox(-7.0F, -17.0F, 33.0F, 14.0F, 3.0F, 1.0F)
                .addBox(-7.0F, -17.0F, 22.0F, 1.0F, 3.0F, 12.0F).addBox(6.0F, -17.0F, 22.0F, 1.0F, 3.0F, 12.0F)
                .addBox(-1.0F, -8.0F, 34.0F, 2.0F, 14.0F, 3.0F);              // bánh lái
        if (v == 1) h.addBox(-6.0F, -13.0F, 6.0F, 12.0F, 3.0F, 12.0F);     // War Galley: sàn giữa tàu cho cung thủ
        r.addOrReplaceChild("hull", h, base);
        r.addOrReplaceChild("ram", CubeListBuilder.create().texOffs(MU, MV).addBox(-1.5F, -6.0F, -46.0F, 3.0F, 3.0F, 11.0F), base);   // mỏ đồng
        CubeListBuilder sh = CubeListBuilder.create().texOffs(MU, MV);
        int ns = v == 1 ? 9 : 7;
        for (int i = 0; i < ns; i++) {
            float z = -22.0F + i * (v == 1 ? 5.2F : 6.5F);
            sh.addBox(-9.0F, -11.0F, z, 1.0F, 5.0F, 5.0F).addBox(8.0F, -11.0F, z, 1.0F, 5.0F, 5.0F);
        }
        r.addOrReplaceChild("shields", sh, base);
        CubeListBuilder gm = CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-1.5F, -56.0F, -3.0F, 3.0F, 46.0F, 3.0F)
                .addBox(-17.0F, -52.0F, -2.5F, 34.0F, 2.0F, 2.0F)
                .addBox(-0.5F, -64.0F, -2.0F, 1.0F, 8.0F, 1.0F);
        if (v == 1) {                                                          // War Galley: thêm cột mũi + buồm nhỏ
            gm.addBox(-1.0F, -46.0F, -21.0F, 2.0F, 36.0F, 2.0F).addBox(-9.0F, -43.0F, -20.5F, 18.0F, 1.0F, 1.0F);
            r.addOrReplaceChild("cloth_sail2", CubeListBuilder.create().texOffs(CU, CV).addBox(-8.0F, 0.0F, -0.5F, 16.0F, 16.0F, 1.0F),
                    PartPose.offset(0.0F, 24.0F - 42.0F, -20.0F));
        }
        r.addOrReplaceChild("mast", gm, base);
        r.addOrReplaceChild("cloth_sail", CubeListBuilder.create().texOffs(CU, CV).addBox(-16.0F, 0.0F, -0.5F, 32.0F, 26.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F - 50.0F, -1.5F));
        r.addOrReplaceChild("cloth_flag", CubeListBuilder.create().texOffs(CU, CV).addBox(0.5F, -64.0F, -2.0F, 9.0F, 4.0F, 1.0F), base);
        for (int i = 0; i < 7; i++) {
            float z = -20.0F + i * 6.5F;
            r.addOrReplaceChild("oar_l" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(-18.0F, -0.5F, -0.5F, 18.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(-9.0F, 15.0F, z, 0.0F, 0.0F, -0.4F));
            r.addOrReplaceChild("oar_r" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(0.0F, -0.5F, -0.5F, 18.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(9.0F, 15.0F, z, 0.0F, 0.0F, 0.4F));
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** Galleon (v437): tàu buồm cao 3 tầng, mũi + đuôi lầu cao, hàng lỗ pháo đồng, 2 cột (buồm lớn + buồm mũi), cột xiên mũi. */
    private static LayerDefinition createGalleon(MeshDefinition mesh, PartDefinition r, PartPose base) {
        r.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(WU, WV)
                .addBox(-9.0F, -14.0F, -30.0F, 18.0F, 14.0F, 60.0F)
                .addBox(-6.0F, -13.0F, -40.0F, 12.0F, 13.0F, 10.0F)
                .addBox(-8.0F, -22.0F, -34.0F, 16.0F, 8.0F, 12.0F)            // lầu mũi
                .addBox(-8.0F, -28.0F, 16.0F, 16.0F, 14.0F, 16.0F)            // lầu lái
                .addBox(-7.0F, -34.0F, 22.0F, 14.0F, 6.0F, 10.0F)             // tầng lái trên
                .addBox(-1.0F, -20.0F, -54.0F, 2.0F, 2.0F, 15.0F)             // cột xiên mũi
                .addBox(-10.0F, -17.0F, -22.0F, 1.0F, 3.0F, 38.0F).addBox(9.0F, -17.0F, -22.0F, 1.0F, 3.0F, 38.0F)
                .addBox(-1.0F, -10.0F, 32.0F, 2.0F, 16.0F, 3.0F), base);
        CubeListBuilder g = CubeListBuilder.create().texOffs(MU, MV);
        for (int i = 0; i < 5; i++) {                                          // lỗ pháo
            float z = -18.0F + i * 8.0F;
            g.addBox(-10.0F, -9.0F, z, 1.0F, 3.0F, 3.0F).addBox(9.0F, -9.0F, z, 1.0F, 3.0F, 3.0F);
        }
        g.addBox(-1.0F, -16.0F, -56.0F, 2.0F, 2.0F, 3.0F);
        r.addOrReplaceChild("guns", g, base);
        r.addOrReplaceChild("mast", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-1.5F, -68.0F, -9.0F, 3.0F, 56.0F, 3.0F).addBox(-19.0F, -64.0F, -8.5F, 38.0F, 2.0F, 2.0F)
                .addBox(-1.0F, -56.0F, -27.0F, 2.0F, 42.0F, 2.0F).addBox(-14.0F, -52.0F, -26.5F, 28.0F, 2.0F, 2.0F)
                .addBox(-0.5F, -76.0F, -8.0F, 1.0F, 8.0F, 1.0F), base);
        r.addOrReplaceChild("cloth_sail", CubeListBuilder.create().texOffs(CU, CV).addBox(-18.0F, 0.0F, -0.5F, 36.0F, 30.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F - 62.0F, -7.5F));
        r.addOrReplaceChild("cloth_sail2", CubeListBuilder.create().texOffs(CU, CV).addBox(-13.0F, 0.0F, -0.5F, 26.0F, 22.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F - 50.0F, -25.5F));
        r.addOrReplaceChild("cloth_flag", CubeListBuilder.create().texOffs(CU, CV).addBox(0.5F, -76.0F, -8.0F, 9.0F, 4.0F, 1.0F), base);
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** Thuyền lửa (v437): thân thấp, boong chất rơm/thùng dầu/than, 2 ống phun đồng chìa ra mũi, lưỡi mỏ ở mớn nước, đài đuôi thấp, buồm nhỏ, 4 chèo mỗi bên. */
    private static LayerDefinition createFire(MeshDefinition mesh, PartDefinition r, PartPose base, int v) {
        CubeListBuilder h = CubeListBuilder.create().texOffs(WU, WV)
                .addBox(-8.0F, -10.0F, -26.0F, 16.0F, 10.0F, 50.0F)
                .addBox(-5.0F, -9.0F, -36.0F, 10.0F, 9.0F, 10.0F)
                .addBox(-1.0F, -4.0F, -41.0F, 2.0F, 5.0F, 5.0F)               // lưỡi mỏ
                .addBox(-9.0F, -12.0F, -26.0F, 1.0F, 2.0F, 50.0F).addBox(8.0F, -12.0F, -26.0F, 1.0F, 2.0F, 50.0F)   // mạn
                .addBox(-7.0F, -15.0F, 22.0F, 14.0F, 5.0F, 10.0F)             // đài đuôi thấp
                .addBox(-1.0F, -8.0F, 32.0F, 2.0F, 14.0F, 3.0F);
        CubeListBuilder cargo = CubeListBuilder.create().texOffs(DU, DV);
        for (int i = 0; i < 3; i++) {                                           // thùng dầu
            float z = -6.0F + i * 6.0F;
            cargo.addBox(-6.0F, -15.0F, z, 4.0F, 5.0F, 4.0F).addBox(2.0F, -15.0F, z, 4.0F, 5.0F, 4.0F);
        }
        cargo.addBox(-6.0F, -15.0F, 14.0F, 4.0F, 5.0F, 4.0F).addBox(2.0F, -15.0F, 14.0F, 4.0F, 5.0F, 4.0F)
             .addBox(-5.0F, -14.0F, -24.0F, 10.0F, 4.0F, 8.0F)               // bó rơm mũi
             .addBox(-5.0F, -13.0F, -14.0F, 10.0F, 3.0F, 6.0F)               // đống than
             .addBox(-3.0F, -14.0F, 18.0F, 6.0F, 4.0F, 3.0F);                 // bó rơm đuôi
        r.addOrReplaceChild("hull", h, base);
        r.addOrReplaceChild("cargo", cargo, base);
        CubeListBuilder sp = CubeListBuilder.create().texOffs(MU, MV);
        if (v == 0) sp.addBox(-1.5F, -8.0F, -50.0F, 3.0F, 3.0F, 16.0F);            // Fire Galley: 1 ống phun
        else sp.addBox(-6.0F, -8.0F, -50.0F, 3.0F, 3.0F, 16.0F).addBox(3.0F, -8.0F, -50.0F, 3.0F, 3.0F, 16.0F);   // 2 ống phun lửa
        r.addOrReplaceChild("siphon", sp, base);
        r.addOrReplaceChild("mast", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-1.0F, -42.0F, 2.0F, 2.0F, 32.0F, 2.0F)
                .addBox(-12.0F, -39.0F, 2.5F, 24.0F, 1.0F, 1.0F)
                .addBox(-0.5F, -48.0F, 2.5F, 1.0F, 6.0F, 1.0F), base);
        r.addOrReplaceChild("cloth_sail", CubeListBuilder.create().texOffs(CU, CV).addBox(-11.0F, 0.0F, -0.5F, 22.0F, 20.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F - 38.0F, 3.0F));
        r.addOrReplaceChild("cloth_flag", CubeListBuilder.create().texOffs(CU, CV).addBox(0.5F, -48.0F, 2.5F, 8.0F, 4.0F, 1.0F), base);
        if (v == 2) {                                                          // Fast Fire Ship: thêm cột mũi + buồm thứ hai
            r.addOrReplaceChild("mast2", CubeListBuilder.create().texOffs(DU, DV)
                    .addBox(-1.0F, -38.0F, -17.0F, 2.0F, 28.0F, 2.0F).addBox(-9.0F, -35.0F, -16.5F, 18.0F, 1.0F, 1.0F), base);
            r.addOrReplaceChild("cloth_sail2", CubeListBuilder.create().texOffs(CU, CV).addBox(-8.0F, 0.0F, -0.5F, 16.0F, 14.0F, 1.0F),
                    PartPose.offset(0.0F, 24.0F - 34.0F, -16.0F));
        }
        for (int i = 0; i < (v == 0 ? 3 : 4); i++) {
            float z = -12.0F + i * 9.0F;
            r.addOrReplaceChild("oar_l" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(-18.0F, -0.5F, -0.5F, 18.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(-9.0F, 15.0F, z, 0.0F, 0.0F, -0.4F));
            r.addOrReplaceChild("oar_r" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(0.0F, -0.5F, -0.5F, 18.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(9.0F, 15.0F, z, 0.0F, 0.0F, 0.4F));
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** Hulk (v439, theo bảng tham chiếu): thân tròn bụng phệ, mũi cong có mỏ + neo treo, lầu mũi và lầu lái có răng cưa, cột buồm có thúng quan sát, một buồm vuông lớn, nắp hầm trên boong. v1 War Hulk: hàng khiên; v2 Carrack: lầu lái thêm tầng + cột lái. */
    private static LayerDefinition createHulk(MeshDefinition mesh, PartDefinition r, PartPose base, int v) {
        CubeListBuilder hh = CubeListBuilder.create().texOffs(WU, WV)
                .addBox(-12.0F, -12.0F, -26.0F, 24.0F, 12.0F, 50.0F)
                .addBox(-9.0F, -12.0F, -34.0F, 18.0F, 12.0F, 8.0F)            // mũi tròn
                .addBox(-2.5F, -19.0F, -38.0F, 5.0F, 9.0F, 4.0F)              // mũi cong lên
                .addBox(-1.0F, -22.0F, -52.0F, 2.0F, 2.0F, 14.0F)             // cột xiên mũi
                .addBox(-10.0F, -12.0F, 24.0F, 20.0F, 12.0F, 6.0F)            // đuôi
                .addBox(-13.0F, -15.0F, -22.0F, 1.0F, 3.0F, 38.0F).addBox(12.0F, -15.0F, -22.0F, 1.0F, 3.0F, 38.0F)   // lan can giữa tàu
                .addBox(-10.0F, -22.0F, -32.0F, 20.0F, 10.0F, 12.0F)          // lầu mũi
                .addBox(-10.0F, -25.0F, -32.0F, 4.0F, 3.0F, 2.0F).addBox(-2.0F, -25.0F, -32.0F, 4.0F, 3.0F, 2.0F).addBox(6.0F, -25.0F, -32.0F, 4.0F, 3.0F, 2.0F)
                .addBox(-10.0F, -25.0F, -26.0F, 2.0F, 3.0F, 3.0F).addBox(8.0F, -25.0F, -26.0F, 2.0F, 3.0F, 3.0F)
                .addBox(-11.0F, -28.0F, 16.0F, 22.0F, 16.0F, 14.0F)           // lầu lái
                .addBox(-11.0F, -31.0F, 28.0F, 4.0F, 3.0F, 2.0F).addBox(-2.0F, -31.0F, 28.0F, 4.0F, 3.0F, 2.0F).addBox(7.0F, -31.0F, 28.0F, 4.0F, 3.0F, 2.0F)
                .addBox(-11.0F, -31.0F, 16.0F, 4.0F, 3.0F, 2.0F).addBox(-2.0F, -31.0F, 16.0F, 4.0F, 3.0F, 2.0F).addBox(7.0F, -31.0F, 16.0F, 4.0F, 3.0F, 2.0F)
                .addBox(-11.0F, -31.0F, 21.0F, 2.0F, 3.0F, 3.0F).addBox(9.0F, -31.0F, 21.0F, 2.0F, 3.0F, 3.0F)
                .addBox(-1.0F, -8.0F, 30.0F, 2.0F, 14.0F, 3.0F);              // bánh lái
        if (v == 2) hh.addBox(-10.0F, -37.0F, 18.0F, 20.0F, 6.0F, 10.0F);      // Carrack: lầu lái thêm một tầng
        r.addOrReplaceChild("hull", hh, base);
        r.addOrReplaceChild("cargo", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-7.0F, -14.0F, 2.0F, 6.0F, 2.0F, 6.0F).addBox(2.0F, -14.0F, -10.0F, 6.0F, 2.0F, 6.0F)       // nắp hầm
                .addBox(-9.0F, -14.0F, -18.0F, 4.0F, 2.0F, 4.0F).addBox(5.0F, -14.0F, 10.0F, 4.0F, 2.0F, 4.0F), base);
        r.addOrReplaceChild("fittings", CubeListBuilder.create().texOffs(MU, MV)
                .addBox(-0.5F, -20.0F, -39.5F, 1.0F, 10.0F, 1.0F).addBox(-4.0F, -11.0F, -39.5F, 8.0F, 1.0F, 1.0F), base);   // neo treo ở mũi
        if (v == 1) {                                                          // War Hulk: hàng khiên dọc hai mạn
            CubeListBuilder hs = CubeListBuilder.create().texOffs(MU, MV);
            for (int i = 0; i < 7; i++) {
                float z = -22.0F + i * 5.5F;
                hs.addBox(-14.0F, -14.0F, z, 1.0F, 4.0F, 4.0F).addBox(13.0F, -14.0F, z, 1.0F, 4.0F, 4.0F);
            }
            r.addOrReplaceChild("shields", hs, base);
        }
        r.addOrReplaceChild("mast", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-1.5F, -70.0F, -4.5F, 3.0F, 58.0F, 3.0F)
                .addBox(-21.0F, -64.0F, -4.0F, 42.0F, 2.0F, 2.0F)
                .addBox(-4.0F, -75.0F, -7.0F, 8.0F, 5.0F, 8.0F)               // thúng quan sát
                .addBox(-0.5F, -84.0F, -4.0F, 1.0F, 9.0F, 1.0F), base);
        r.addOrReplaceChild("cloth_sail", CubeListBuilder.create().texOffs(CU, CV).addBox(-20.0F, 0.0F, -0.5F, 40.0F, 34.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F - 62.0F, -2.5F));
        r.addOrReplaceChild("cloth_flag", CubeListBuilder.create().texOffs(CU, CV).addBox(0.5F, -84.0F, -4.0F, 9.0F, 4.0F, 1.0F), base);
        if (v == 2) {                                                          // Carrack: cột lái + buồm nhỏ
            r.addOrReplaceChild("mast2", CubeListBuilder.create().texOffs(DU, DV)
                    .addBox(-1.0F, -52.0F, 11.0F, 2.0F, 40.0F, 2.0F).addBox(-10.0F, -48.0F, 11.5F, 20.0F, 1.0F, 1.0F), base);
            r.addOrReplaceChild("cloth_sail2", CubeListBuilder.create().texOffs(CU, CV).addBox(-9.0F, 0.0F, -0.5F, 18.0F, 16.0F, 1.0F),
                    PartPose.offset(0.0F, 24.0F - 47.0F, 12.0F));
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** Transport (v439, theo bảng tham chiếu): thân tròn bụng phệ, boong mở có lan can, cầu đổ bộ dựng nghiêng ở mũi, nhà đuôi, thùng/kiện hàng, một buồm rộng, không chèo. */
    private static LayerDefinition createTransport(MeshDefinition mesh, PartDefinition r, PartPose base) {
        CubeListBuilder hh = CubeListBuilder.create().texOffs(WU, WV)
                .addBox(-12.0F, -12.0F, -26.0F, 24.0F, 12.0F, 50.0F)
                .addBox(-9.0F, -11.0F, -33.0F, 18.0F, 11.0F, 7.0F)            // mũi tròn
                .addBox(-10.0F, -12.0F, 24.0F, 20.0F, 12.0F, 6.0F)            // đuôi
                .addBox(-13.0F, -16.0F, -28.0F, 1.0F, 4.0F, 54.0F).addBox(12.0F, -16.0F, -28.0F, 1.0F, 4.0F, 54.0F)   // lan can
                .addBox(-12.0F, -16.0F, -34.0F, 1.0F, 4.0F, 6.0F).addBox(11.0F, -16.0F, -34.0F, 1.0F, 4.0F, 6.0F)
                .addBox(-12.0F, -26.0F, 14.0F, 24.0F, 14.0F, 12.0F)           // nhà đuôi
                .addBox(-1.0F, -8.0F, 30.0F, 2.0F, 14.0F, 3.0F);              // bánh lái
        r.addOrReplaceChild("hull", hh, base);
        r.addOrReplaceChild("ramp", CubeListBuilder.create().texOffs(DU, DV).addBox(-8.0F, -19.0F, -1.0F, 16.0F, 19.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F - 12.0F, -32.0F, 0.3F, 0.0F, 0.0F));            // cầu đổ bộ dựng lên
        r.addOrReplaceChild("cargo", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-10.0F, -16.0F, -20.0F, 6.0F, 4.0F, 6.0F).addBox(-9.0F, -19.0F, -19.0F, 4.0F, 3.0F, 4.0F)   // kiện hàng
                .addBox(5.0F, -15.0F, -22.0F, 5.0F, 3.0F, 5.0F)
                .addBox(-10.0F, -16.0F, 4.0F, 4.0F, 4.0F, 4.0F).addBox(-4.0F, -16.0F, 8.0F, 4.0F, 4.0F, 4.0F)       // thùng
                .addBox(6.0F, -16.0F, 6.0F, 4.0F, 4.0F, 4.0F), base);
        r.addOrReplaceChild("mast", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-1.5F, -64.0F, -6.0F, 3.0F, 52.0F, 3.0F)
                .addBox(-19.0F, -60.0F, -5.5F, 38.0F, 2.0F, 2.0F)
                .addBox(-0.5F, -72.0F, -5.0F, 1.0F, 8.0F, 1.0F), base);
        r.addOrReplaceChild("cloth_sail", CubeListBuilder.create().texOffs(CU, CV).addBox(-18.0F, 0.0F, -0.5F, 36.0F, 32.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F - 58.0F, -4.0F));
        r.addOrReplaceChild("cloth_flag", CubeListBuilder.create().texOffs(CU, CV).addBox(0.5F, -72.0F, -5.0F, 9.0F, 4.0F, 1.0F), base);
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** Tàu cá (v437, theo bảng tham chiếu): xuồng gỗ nhỏ hai đầu cong, một buồm tam giác nghiêng (cột + sào đáy), đống lưới, 2 thùng, giỏ treo đuôi, 2 chèo gác mạn. */
    private static LayerDefinition createFishing(MeshDefinition mesh, PartDefinition r, PartPose base) {
        r.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(WU, WV)
                .addBox(-6.0F, -8.0F, -18.0F, 12.0F, 8.0F, 36.0F)            // thân
                .addBox(-4.0F, -9.0F, -24.0F, 8.0F, 8.0F, 6.0F)              // mũi
                .addBox(-2.0F, -12.0F, -26.0F, 4.0F, 5.0F, 3.0F)             // mũi cong lên
                .addBox(-5.0F, -9.0F, 18.0F, 10.0F, 8.0F, 5.0F)              // đuôi
                .addBox(-1.5F, -13.0F, 22.0F, 3.0F, 8.0F, 2.0F)              // trụ đuôi
                .addBox(-7.0F, -10.0F, -17.0F, 1.0F, 2.0F, 34.0F).addBox(6.0F, -10.0F, -17.0F, 1.0F, 2.0F, 34.0F), base);
        r.addOrReplaceChild("gear", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-5.0F, -11.0F, -14.0F, 6.0F, 3.0F, 8.0F)             // đống lưới
                .addBox(-4.0F, -12.0F, 6.0F, 4.0F, 4.0F, 4.0F).addBox(1.0F, -12.0F, 8.0F, 4.0F, 4.0F, 4.0F)   // 2 thùng
                .addBox(-9.0F, -9.0F, 17.0F, 3.0F, 4.0F, 3.0F), base);       // giỏ treo đuôi
        r.addOrReplaceChild("mast", CubeListBuilder.create().texOffs(DU, DV)
                .addBox(-1.0F, -50.0F, -3.0F, 2.0F, 40.0F, 2.0F)             // cột
                .addBox(-0.5F, -14.0F, -26.0F, 1.0F, 1.0F, 24.0F)            // sào đáy buồm
                .addBox(-0.5F, -56.0F, -2.5F, 1.0F, 6.0F, 1.0F), base);      // cán cờ
        CubeListBuilder sail = CubeListBuilder.create().texOffs(CU, CV);
        for (int k = 0; k < 8; k++) {                                          // buồm tam giác: càng xuống thấp càng dài về mũi
            float yc = -46.0F + 4.0F * k;
            float w = 3.0F + 3.0F * k;
            sail.addBox(-0.5F, yc + 32.0F, -w, 1.0F, 4.0F, w);
        }
        r.addOrReplaceChild("cloth_sail", sail, PartPose.offset(0.0F, 24.0F - 32.0F, -3.0F));
        r.addOrReplaceChild("cloth_flag", CubeListBuilder.create().texOffs(CU, CV).addBox(0.5F, -56.0F, -2.5F, 7.0F, 4.0F, 1.0F), base);
        for (int i = 0; i < 1; i++) {
            r.addOrReplaceChild("oar_l" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(-14.0F, -0.5F, -0.5F, 14.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(-7.0F, 15.0F, 4.0F, 0.0F, 0.0F, -0.4F));
            r.addOrReplaceChild("oar_r" + i, CubeListBuilder.create().texOffs(DU, DV).addBox(0.0F, -0.5F, -0.5F, 14.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(7.0F, 15.0F, 4.0F, 0.0F, 0.0F, 0.4F));
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float ph = (e.getId() % 17) * 0.37F;                                  // mỗi tàu lệch pha một chút
        bob = Mth.sin(ageInTicks * 0.07F + ph) * 0.035F;
        roll = Mth.sin(ageInTicks * 0.05F + ph * 1.7F) * 0.03F;
        pitch = Mth.cos(ageInTicks * 0.06F + ph) * 0.018F - 0.03F * Math.min(1.0F, limbSwingAmount);   // đang chạy: mũi hơi ngóc
        sail.xRot = -(0.06F + Mth.sin(ageInTicks * 0.09F + ph) * 0.03F + 0.10F * Math.min(1.0F, limbSwingAmount));   // buồm căng gió khi chạy
        float row = Mth.sin(limbSwing * 0.5F) * 0.45F * Math.min(1.0F, limbSwingAmount * 2.0F);
        for (ModelPart o : oarsL) o.yRot = row;
        for (ModelPart o : oarsR) o.yRot = -row;
        this.teamColor = e.getTeamColor();
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        ps.pushPose();
        ps.translate(0.0F, 1.5F + bob, 0.0F);                                 // xoay quanh mớn nước (gốc model ở cao 1.5 block)
        ps.mulPose(Axis.ZP.rotation(roll));
        ps.mulPose(Axis.XP.rotation(pitch));
        ps.translate(0.0F, -1.5F, 0.0F);
        for (ModelPart c : cloth) c.visible = false;
        root.render(ps, vc, light, overlay, r, g, b, a);
        int col = teamColor == 0xFFFFFF || teamColor == -1 ? 0xB8322A : teamColor;       // buồm + cờ: màu đội (buồm trơn, không họa tiết)
        float cr = ((col >> 16) & 255) / 255.0F, cg = ((col >> 8) & 255) / 255.0F, cb = (col & 255) / 255.0F;
        for (ModelPart c : cloth) { c.visible = true; c.render(ps, vc, light, overlay, cr * r, cg * g, cb * b, a); c.visible = false; }
        ps.popPose();
    }
}

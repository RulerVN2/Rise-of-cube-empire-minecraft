package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.scores.PlayerTeam;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * v500: dải màu đội trên thân lính để phân biệt quân mình / quân địch từ xa (camera RTS nhìn từ trên xuống):
 * một vòng cổ ngang vai (thấy cả từ trên cao) và một mảnh tabard phía trước và sau lưng. Màu lấy từ team vanilla của
 * đơn vị (TeamColors đặt theo màu người chơi), nên không cần đồng bộ thêm dữ liệu.
 */
public class TeamBandLayer<T extends net.minecraft.world.entity.LivingEntity, M extends net.minecraft.client.model.HumanoidModel<T>> extends RenderLayer<T, M> {
    private final boolean pants;
    private static final ResourceLocation WHITE = new ResourceLocation("textures/misc/white.png");

    /** pants = true (dân làng): quần đổi theo màu đội thay vì vòng cổ + tabard. */
    public TeamBandLayer(RenderLayerParent<T, M> parent, boolean pants) {
        super(parent);
        this.pants = pants;
    }

    /** Màu đội của đơn vị (RGB) hoặc -1 nếu chưa thuộc team nào. */
    public static int teamRgb(net.minecraft.world.entity.LivingEntity e) {
        if (e.getTeam() instanceof PlayerTeam pt && pt.getColor() != null && pt.getColor().getColor() != null) return pt.getColor().getColor();
        try {                                                  // dự phòng: team chưa tới client thì lấy màu của người chủ đang online
            java.util.Optional<java.util.UUID> owner = e instanceof AoeUnitEntity u ? u.getOwnerUUID()
                    : e instanceof com.aoe2mod.entity.VillagerUnit v ? v.getOwnerUUID() : java.util.Optional.empty();
            if (owner.isPresent()) {
                net.minecraft.world.entity.player.Player p = e.level().getPlayerByUUID(owner.get());
                if (p != null) return com.aoe2mod.civ.CivData.getColor(p).rgb;
            }
        } catch (RuntimeException ignored) {}
        return -1;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, T e, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float yaw, float pitch) {
        if (e.isInvisible()) return;
        int rgb = teamRgb(e);
        if (rgb < 0) return;
        float r = (rgb >> 16 & 255) / 255.0F, g = (rgb >> 8 & 255) / 255.0F, b = (rgb & 255) / 255.0F;
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        // vòng màu đội dưới chân (thấy rõ nhất khi nhìn từ trên xuống): trong hệ layer, chân đứng ở y = +24 px
        pose.pushPose();
        Matrix4f m0 = pose.last().pose();
        Matrix3f n0 = pose.last().normal();
        box(vc, m0, n0, -8.0F, 23.3F, -8.0F, 8.0F, 23.8F, -6.6F, r, g, b, light);
        box(vc, m0, n0, -8.0F, 23.3F, 6.6F, 8.0F, 23.8F, 8.0F, r, g, b, light);
        box(vc, m0, n0, -8.0F, 23.3F, -6.6F, -6.6F, 23.8F, 6.6F, r, g, b, light);
        box(vc, m0, n0, 6.6F, 23.3F, -6.6F, 8.0F, 23.8F, 6.6F, r, g, b, light);
        pose.popPose();
        if (pants) {                                                                   // quần theo màu đội
            for (net.minecraft.client.model.geom.ModelPart leg : new net.minecraft.client.model.geom.ModelPart[]{getParentModel().rightLeg, getParentModel().leftLeg}) {
                pose.pushPose();
                leg.translateAndRotate(pose);
                box(vc, pose.last().pose(), pose.last().normal(), -2.25F, 0.5F, -2.25F, 2.25F, 9.0F, 2.25F, r, g, b, light);
                pose.popPose();
            }
        } else {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            Matrix4f m = pose.last().pose();
            Matrix3f n = pose.last().normal();
            box(vc, m, n, -4.5F, -0.4F, -2.5F, 4.5F, 3.0F, 2.5F, r, g, b, light);          // vòng cổ / vai
            box(vc, m, n, -2.2F, 3.0F, -2.5F, 2.2F, 10.5F, -2.15F, r, g, b, light);        // tabard trước
            box(vc, m, n, -2.2F, 3.0F, 2.15F, 2.2F, 10.5F, 2.5F, r, g, b, light);          // tabard sau
            pose.popPose();
        }
    }

    private static void box(VertexConsumer vc, Matrix4f m, Matrix3f n, float x0, float y0, float z0, float x1, float y1, float z1,
                            float r, float g, float b, int light) {
        x0 /= 16.0F; y0 /= 16.0F; z0 /= 16.0F; x1 /= 16.0F; y1 /= 16.0F; z1 /= 16.0F;
        quad(vc, m, n, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, 0, 1, 0, r, g, b, 1.0F, light);       // trên
        quad(vc, m, n, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0, 0, -1, 0, r, g, b, 0.5F, light);      // dưới
        quad(vc, m, n, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, 0, 0, -1, r, g, b, 0.85F, light);     // trước
        quad(vc, m, n, x1, y0, z1, x0, y0, z1, x0, y1, z1, x1, y1, z1, 0, 0, 1, r, g, b, 0.85F, light);      // sau
        quad(vc, m, n, x0, y0, z1, x0, y0, z0, x0, y1, z0, x0, y1, z1, -1, 0, 0, r, g, b, 0.7F, light);      // trái
        quad(vc, m, n, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, 1, 0, 0, r, g, b, 0.7F, light);       // phải
    }

    private static void quad(VertexConsumer vc, Matrix4f m, Matrix3f n, float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz, float nx, float ny, float nz,
                             float r, float g, float b, float shade, int light) {
        float[][] p = {{ax, ay, az}, {bx, by, bz}, {cx, cy, cz}, {dx, dy, dz}};
        float[][] uv = {{0, 1}, {1, 1}, {1, 0}, {0, 0}};
        for (int i = 0; i < 4; i++)
            vc.vertex(m, p[i][0], p[i][1], p[i][2]).color(r * shade, g * shade, b * shade, 1.0F).uv(uv[i][0], uv[i][1])
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, nx, ny, nz).endVertex();
    }
}

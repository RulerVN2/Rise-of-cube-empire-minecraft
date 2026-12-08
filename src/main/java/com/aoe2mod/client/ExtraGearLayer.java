package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * v502: hình khối riêng gắn lên người lính (vai giáp, mào mũ, chùm lông, sừng, áo choàng, váy giáp, giáp cẳng tay).
 * Danh sách khối của từng đơn vị trong assets/aoe2/armor_extras.json (tools/import_armor_batch.py cập nhật),
 * texture textures/models/armor/<id>_extra.png (128x192; bố cục 64x96 nhân đôi).
 */
public class ExtraGearLayer extends RenderLayer<AoeUnitEntity, AoeUnitModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(Aoe2Mod.MODID, "extra_gear"), "main");
    private static Map<String, List<String>> table;
    private static final Map<String, ResourceLocation> TEX = new HashMap<>();
    private final ModelPart root;

    public ExtraGearLayer(RenderLayerParent<AoeUnitEntity, AoeUnitModel> parent, ModelPart root) {
        super(parent);
        this.root = root;
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        var r = mesh.getRoot();
        PartPose z = PartPose.ZERO;
        r.addOrReplaceChild("pauldron_r", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.5F, -3.0F, 6, 4, 6), z);
        r.addOrReplaceChild("pauldron_l", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -3.5F, -3.0F, 6, 4, 6), z);
        r.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(0, 12).addBox(-1.0F, -13.0F, -5.0F, 2, 5, 10), z);
        r.addOrReplaceChild("plume", CubeListBuilder.create().texOffs(0, 28).addBox(-1.5F, -14.0F, -1.5F, 3, 6, 3), z);
        r.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(0, 40).addBox(-6.0F, -11.0F, -1.0F, 2, 6, 2), z);
        r.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(0, 40).addBox(4.0F, -11.0F, -1.0F, 2, 6, 2), z);
        r.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(0, 52).addBox(-5.0F, 0.5F, 2.2F, 10, 16, 1), z);
        r.addOrReplaceChild("tasset", CubeListBuilder.create().texOffs(0, 72).addBox(-5.0F, 9.0F, -3.0F, 10, 5, 6), z);
        r.addOrReplaceChild("bracer_r", CubeListBuilder.create().texOffs(0, 86).addBox(-3.5F, 5.0F, -2.5F, 5, 4, 5), z);
        r.addOrReplaceChild("bracer_l", CubeListBuilder.create().texOffs(0, 86).addBox(-1.5F, 5.0F, -2.5F, 5, 4, 5), z);
        return LayerDefinition.create(mesh, 64, 96);
    }

    private static synchronized List<String> partsOf(String id) {
        if (table == null) {
            table = new HashMap<>();
            try (var in = ExtraGearLayer.class.getResourceAsStream("/assets/aoe2/armor_extras.json")) {
                if (in != null) {
                    JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                    for (var e : o.entrySet()) {
                        java.util.ArrayList<String> l = new java.util.ArrayList<>();
                        for (JsonElement p : (JsonArray) e.getValue()) l.add(p.getAsString());
                        table.put(e.getKey(), l);
                    }
                }
            } catch (Exception ex) {
                System.err.println("[aoe2] armor_extras.json error: " + ex);
            }
        }
        return table.getOrDefault(id, List.of());
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AoeUnitEntity e, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float yaw, float pitch) {
        if (e.isInvisible()) return;
        String id = e.getUnit().id;
        List<String> parts = partsOf(id);
        if (parts.isEmpty()) return;
        var tex = TEX.computeIfAbsent(id, k -> new ResourceLocation(Aoe2Mod.MODID, "textures/models/armor/" + k + "_extra.png"));
        var vc = buffer.getBuffer(RenderType.entityCutoutNoCull(tex));
        var m = getParentModel();
        for (String name : parts) {
            ModelPart parent = name.startsWith("pauldron") || name.startsWith("bracer") ? (name.endsWith("_r") ? m.rightArm : m.leftArm)
                    : name.equals("cape") || name.equals("tasset") ? m.body : m.head;
            pose.pushPose();
            parent.translateAndRotate(pose);
            root.getChild(name).render(pose, vc, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }
}

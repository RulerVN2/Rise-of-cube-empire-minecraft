package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * v575: lớp giáp cho đơn vị đã có bản vẽ Villager / Illager (khung vanilla). Dựng theo VillagerUnitArmorLayer của
 * Reign of Nether (GPL-3.0, solegendary): model giáp chuẩn (trong 0,5 / ngoài 1,0) lấy tư thế từ model lính bằng copyPropertiesTo.
 * Chỉ vẽ cho bộ giáp trong ARMORS (texture Immersive Armors, xem CREDITS.md); các bộ cũ vẫn bị bỏ vì bản vẽ mới đã gồm trang phục.
 */
public class UnitArmorLayer extends RenderLayer<AoeUnitEntity, AoeUnitModel> {
    /** Tên vật liệu giáp (aoe2:<tên>) được vẽ trên khung mới. */
    public static final Set<String> ARMORS = Set.of("man_at_arms", "knight");   // man_at_arms = giáp của Swordman (Human); knight = Knight (Human)

    private static final Map<String, ResourceLocation> CACHE = new HashMap<>();
    private final HumanoidArmorModel<AoeUnitEntity> inner, outer;

    public UnitArmorLayer(RenderLayerParent<AoeUnitEntity, AoeUnitModel> parent, HumanoidArmorModel<AoeUnitEntity> inner, HumanoidArmorModel<AoeUnitEntity> outer) {
        super(parent);
        this.inner = inner;
        this.outer = outer;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AoeUnitEntity e, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float yaw, float pitch) {
        if (UnitArt.of(e) == null || e.isInvisible()) return;
        piece(pose, buffer, light, e, EquipmentSlot.CHEST);
        piece(pose, buffer, light, e, EquipmentSlot.LEGS);
        piece(pose, buffer, light, e, EquipmentSlot.FEET);
        piece(pose, buffer, light, e, EquipmentSlot.HEAD);
    }

    private void piece(PoseStack pose, MultiBufferSource buffer, int light, AoeUnitEntity e, EquipmentSlot slot) {
        ItemStack st = e.getItemBySlot(slot);
        if (!(st.getItem() instanceof ArmorItem ai) || ai.getEquipmentSlot() != slot) return;
        String name = ai.getMaterial().getName();
        if (!ARMORS.contains(name.substring(name.indexOf(':') + 1))) return;
        boolean legs = slot == EquipmentSlot.LEGS;
        HumanoidArmorModel<AoeUnitEntity> m = legs ? inner : outer;
        getParentModel().copyPropertiesTo(m);
        m.setAllVisible(false);
        switch (slot) {
            case HEAD -> { m.head.visible = true; m.hat.visible = true; }
            case CHEST -> { m.body.visible = true; m.rightArm.visible = true; m.leftArm.visible = true; }
            case LEGS -> { m.body.visible = true; m.rightLeg.visible = true; m.leftLeg.visible = true; }
            default -> { m.rightLeg.visible = true; m.leftLeg.visible = true; }
        }
        if (ai instanceof DyeableLeatherItem d) {
            int c = d.getColor(st);
            draw(pose, buffer, light, m, ((c >> 16) & 255) / 255F, ((c >> 8) & 255) / 255F, (c & 255) / 255F, tex(name, legs, null));
            draw(pose, buffer, light, m, 1F, 1F, 1F, tex(name, legs, "overlay"));
        } else draw(pose, buffer, light, m, 1F, 1F, 1F, tex(name, legs, null));
    }

    private static void draw(PoseStack pose, MultiBufferSource buffer, int light, Model m, float r, float g, float b, ResourceLocation t) {
        m.renderToBuffer(pose, buffer.getBuffer(RenderType.armorCutoutNoCull(t)), light, OverlayTexture.NO_OVERLAY, r, g, b, 1F);
    }

    private static ResourceLocation tex(String name, boolean legs, String type) {
        String ns = "minecraft", n = name;
        int i = name.indexOf(':');
        if (i >= 0) { ns = name.substring(0, i); n = name.substring(i + 1); }
        String p = String.format(Locale.ROOT, "%s:textures/models/armor/%s_layer_%d%s.png", ns, n, legs ? 2 : 1, type == null ? "" : "_" + type);
        return CACHE.computeIfAbsent(p, ResourceLocation::new);
    }
}

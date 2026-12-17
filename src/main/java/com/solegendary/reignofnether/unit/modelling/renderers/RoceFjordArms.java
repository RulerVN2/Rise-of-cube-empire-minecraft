package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.unit.modelling.models.VillagerUnitModel;
import com.solegendary.reignofnether.unit.units.illagers.NordicTroopsUnit;
import com.solegendary.reignofnether.unit.units.villagers.RaiderUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.event.ModelEvent;

/** ROCE (Illager): the old mod's "Fjord Arms" (v952) as a render layer. Raider: spear in the right hand, torch plus a round
 *  shield strapped outboard on the left forearm. Nordic Troops: sword model in place of the Nordic Battleaxe and a Hearth
 *  shield in place of the vanilla shield. Purely visual: items, stats and AI are unchanged. */
public class RoceFjordArms<T extends AbstractIllager> extends RenderLayer<T, VillagerUnitModel<T>> {
    private static final ResourceLocation[] IDS = java.util.stream.Stream.of(
            "raider_spear", "raider_torch", "raider_round_shield", "nordic_javelin", "nordic_sword", "nordic_hearth_shield")
            .map(n -> ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "item/fjord_" + n)).toArray(ResourceLocation[]::new);
    private static final ItemStack CARRIER = new ItemStack(Items.STICK);

    public RoceFjordArms(RenderLayerParent<T, VillagerUnitModel<T>> parent) { super(parent); }

    public static void register(ModelEvent.RegisterAdditional event) {
        for (ResourceLocation id : IDS) event.register(id);
    }

    public static boolean applies(Object e) { return e instanceof RaiderUnit || e instanceof NordicTroopsUnit; }

    public static void draw(int index, PoseStack ps, MultiBufferSource buf, int light) {
        Minecraft mc = Minecraft.getInstance();
        var model = mc.getModelManager().getModel(IDS[index]);
        mc.getItemRenderer().render(CARRIER, ItemDisplayContext.NONE, false, ps, buf, light, OverlayTexture.NO_OVERLAY, model);
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, T e, float swing, float swingAmount,
                       float partial, float age, float yaw, float pitch) {
        if (e.isInvisible()) return;
        boolean raider = e instanceof RaiderUnit;
        if (raider) {
            hand(HumanoidArm.RIGHT, 0, true, ps, buf, light);   // spear
            torchAndShield(true, ps, buf, light);               // torch + round shield on the left arm
        } else if (e instanceof NordicTroopsUnit) {
            if (((NordicTroopsUnit) e).isJavelinReady()) javelinInHand(ps, buf, light);               // javelin overhead
            else if (!e.getMainHandItem().isEmpty()) hand(HumanoidArm.RIGHT, 4, true, ps, buf, light);   // sword
            if (!e.getOffhandItem().isEmpty()) torchAndShield(false, ps, buf, light);               // Hearth shield
        }
    }

    /** Javelin in the raised right hand: keeps the hand position, removes the arm rotation so the mesh points along the body's -Z. */
    private void javelinInHand(PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        getParentModel().translateToHand(HumanoidArm.RIGHT, ps);
        ps.translate(-1 / 16.0, 8 / 16.0, 0);
        var part = getParentModel().rightArm;
        ps.mulPose(new org.joml.Quaternionf().rotationZYX(part.zRot, part.yRot, part.xRot).conjugate());
        ps.mulPose(Axis.ZP.rotationDegrees(180));
        draw(3, ps, buf, light);
        ps.popPose();
    }

    private void hand(HumanoidArm arm, int index, boolean spear, PoseStack ps, MultiBufferSource buf, int light) {
        boolean left = arm == HumanoidArm.LEFT;
        ps.pushPose();
        getParentModel().translateToHand(arm, ps);
        ps.translate((left ? 1 : -1) / 16.0, 8 / 16.0, 0);
        ps.mulPose(Axis.XP.rotationDegrees(index == 0 ? -32 : -48));
        ps.mulPose(Axis.ZP.rotationDegrees(180));
        draw(index, ps, buf, light);
        ps.popPose();
    }

    private void torchAndShield(boolean raider, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        getParentModel().translateToHand(HumanoidArm.LEFT, ps);
        ps.translate(1 / 16.0, 8 / 16.0, 0);
        if (raider) {
            ps.pushPose();
            ps.translate(0, 0, -2.0 / 16);
            ps.mulPose(Axis.ZP.rotationDegrees(180));
            draw(1, ps, buf, Math.max(240, light) | 240);
            ps.popPose();
        }
        ps.translate(2 / 16.0, -2 / 16.0, 0);
        ps.mulPose(Axis.YP.rotationDegrees(-90));
        ps.mulPose(Axis.ZP.rotationDegrees(180));
        ps.scale(.88F, .88F, .88F);
        draw(raider ? 2 : 5, ps, buf, light);
        ps.popPose();
    }
}

package com.solegendary.reignofnether.roce;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.unit.modelling.models.RoceBbModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** PROTOTYPE: the Piercer Galley's bolt the Monster Canoe's bone dart or the Raven Longboat's arrow, pointed along its flight. */
public class ShipBoltRenderer extends EntityRenderer<RoceShipBolt> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/villager_ship_piercing_bolt.png");
    private final RoceBbModel<Mob> model = new RoceBbModel<>("villager_ship_piercing_bolt", RoceBbModel.Kind.STATIC);

    private static final ResourceLocation BONE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/horde_ship_bone_dart.png");
    private final RoceBbModel<Mob> bone = new RoceBbModel<>("horde_ship_bone_dart", RoceBbModel.Kind.STATIC);

    private static final ResourceLocation ARROW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/illager_ship_raven_arrow.png");
    private final RoceBbModel<Mob> arrow = new RoceBbModel<>("illager_ship_raven_arrow", RoceBbModel.Kind.STATIC);

    private static final ResourceLocation CHARIOT_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/steam_chariot_arrow.png");
    private final RoceBbModel<Mob> chariot = new RoceBbModel<>("steam_chariot_arrow", RoceBbModel.Kind.STATIC);

    private static final String[] ANCIENT = {"ancient_arrow", "ancient_bolt", "ancient_ship_harpoon", "ancient_umbral_orb"};   // harpoon: the Trireme's, drawn at ship size; orb: the Priest's
    private final java.util.List<RoceBbModel<Mob>> ancient = java.util.List.of(
            new RoceBbModel<>(ANCIENT[0], RoceBbModel.Kind.STATIC), new RoceBbModel<>(ANCIENT[1], RoceBbModel.Kind.STATIC),
            new RoceBbModel<>(ANCIENT[2], RoceBbModel.Kind.STATIC), new RoceBbModel<>(ANCIENT[3], RoceBbModel.Kind.STATIC));

    private static final String[] ELITE = {"villager_ship_steam_mine", "illager_ship_iron_arrow", "horde_ship_hex_bolt", "nether_ship_fire_dart", "ancient_ship_birdshot"};
    private final java.util.List<RoceBbModel<Mob>> elite = java.util.Arrays.stream(ELITE).map(n -> new RoceBbModel<Mob>(n, RoceBbModel.Kind.STATIC)).toList();

    public ShipBoltRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public void render(RoceShipBolt bolt, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.lerp(partialTick, bolt.yRotO, bolt.getYRot())));
        pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partialTick, bolt.xRotO, bolt.getXRot())));
        float size = bolt.look() >= RoceShipBolt.CHARIOT && bolt.look() != RoceShipBolt.HARPOON ? 1.0F : ShipPrototype.SIZE;
        pose.scale(size, size, size);
        pose.translate(0.0F, 1.5F, 0.0F);       // the model is built in entity model space: y down, its origin 1.5 blocks up
        pose.scale(1.0F, -1.0F, 1.0F);
        (bolt.look() >= RoceShipBolt.STEAM_MINE ? elite.get(bolt.look() - RoceShipBolt.STEAM_MINE) : bolt.look() >= RoceShipBolt.ANCIENT_ARROW ? ancient.get(bolt.look() - RoceShipBolt.ANCIENT_ARROW) : bolt.look() == RoceShipBolt.CHARIOT ? chariot : bolt.look() == RoceShipBolt.BONE ? bone : bolt.look() == RoceShipBolt.ARROW ? arrow : model).renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(bolt))), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        pose.popPose();
        super.render(bolt, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(RoceShipBolt bolt) {
        if (bolt.look() >= RoceShipBolt.STEAM_MINE)
            return ResourceLocation.fromNamespaceAndPath("reignofnether", "textures/entities/roce/" + ELITE[bolt.look() - RoceShipBolt.STEAM_MINE] + ".png");
        if (bolt.look() >= RoceShipBolt.ANCIENT_ARROW)
            return ResourceLocation.fromNamespaceAndPath("reignofnether", "textures/entities/roce/" + ANCIENT[bolt.look() - RoceShipBolt.ANCIENT_ARROW] + ".png");
        return bolt.look() == RoceShipBolt.CHARIOT ? CHARIOT_TEXTURE : bolt.look() == RoceShipBolt.BONE ? BONE_TEXTURE : bolt.look() == RoceShipBolt.ARROW ? ARROW_TEXTURE : TEXTURE; }
}

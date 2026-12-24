package com.solegendary.reignofnether.unit.modelling.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.unit.modelling.models.RoceBbModel;
import com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** ROCE: draws a Blockbench model ported from the old mod (Wizard by @phillay, Boomhand Gunner by @yair, both CC BY). */
public class RoceBbRenderer<T extends Mob> extends MobRenderer<T, RoceBbModel<T>> {
    private final ResourceLocation texture;
    private final float scale;
    private final boolean tipOnDeath;

    public RoceBbRenderer(EntityRendererProvider.Context ctx, RoceBbModel<T> model, String name, float scale, float shadow, boolean tipOnDeath) {
        super(ctx, model, shadow);
        this.texture = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/entities/roce/" + name + ".png");
        this.scale = scale;
        this.tipOnDeath = tipOnDeath;
    }

    /** set while a portrait is drawn: the HUD turns the unit itself */
    public static boolean drawingPortrait = false;
    /** heading of the unit being drawn right now: its model needs it to aim at something in the world */
    public static float drawnYaw = 0;

    /** The Steam Engine turns on the spot in one tick when its path bends (small zigzags of the block grid included), which looks like twitching on something that wide.
     *  What is drawn follows the real heading softly instead; the unit itself is not changed. Not for machines that shoot forwards: their shots must leave the barrel. */
    private static final class Heading { float last, now; int tick; }
    private final java.util.Map<T, Heading> headings = new java.util.WeakHashMap<>();

    /** degrees the drawn hull turns in one tick towards a heading that is `diff` degrees away */
    public static float turnStep(float diff) { return Mth.clamp(diff * 0.16F, -8.0F, 8.0F); }

    private float softHeading(T e, float partial) {
        Heading h = headings.computeIfAbsent(e, k -> { Heading n = new Heading(); n.last = n.now = e.yBodyRot; n.tick = e.tickCount; return n; });
        int behind = e.tickCount - h.tick;
        if (behind < 0 || behind > 20) h.last = h.now = e.yBodyRot;       // it was out of sight
        else for (int i = 0; i < behind; i++) { h.last = h.now; h.now += turnStep(Mth.wrapDegrees(e.yBodyRot - h.now)); }
        h.tick = e.tickCount;
        return Mth.rotLerp(partial, h.last, h.now);
    }

    @Override
    protected void setupRotations(T entity, PoseStack pose, float ageInTicks, float yaw, float partialTick) {
        drawnYaw = !drawingPortrait && entity instanceof SteamTankUnit ? softHeading(entity, partialTick) : yaw;
        super.setupRotations(entity, pose, ageInTicks, drawnYaw, partialTick);
    }

    @Override
    protected void scale(T entity, PoseStack pose, float partialTick) {
        pose.scale(scale, scale, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) { return texture; }

    @Override
    protected float getFlipDegrees(T e) { return tipOnDeath ? 90.0F : 0.0F; }
}

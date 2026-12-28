package com.aoe2mod.client;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A unit's head-and-shoulders portrait, drawn with the entity renderer itself (correct skin, frame, equipment layers, team bands) into a
 * transparent 128x128 RenderTarget, then scaled into the 32x32 cell of the info panel. Built after InventoryScreen.renderEntityInInventory.
 *
 * - Client-only sample entity: EntityType.create(level) but NOT addFreshEntity, no ticking, not sent to the server.
 * - Equipment / faction / owner / team colour: copy SynchedEntityData + equipment slots + UUID from the real soldier (the UUID lets TeamBandLayer find the right team).
 * - Cached by key (type, faction, team colour, equipment, RTS); redrawn only when the key changes, cleared on resource reload / world exit.
 * - Trial: only enabled for the Husk (The Horde). Zombie Worker is NOT in the code yet (Horde villagers are still the shared VillagerUnit),
 *   so the Husk is the nearest Horde unit with the Zombie frame. To add units: add a line to PROFILES.
 */
public final class UnitPortrait {
    private UnitPortrait() {}

    /** Frame of each soldier type. zoom: pixels / block in the 128 image; focusY: height (blocks, from feet) placed at the image centre;
     *  yaw: body tilt (degrees, 0 = facing front); pitch: camera tilt (degrees, positive = looking down). */
    public record Profile(float zoom, float focusY, float yaw, float pitch) {}

    /** === ADJUST HERE: camera angle, zoom and frame height per mob type. === */
    public static final Map<String, Profile> PROFILES = new HashMap<>();
    static {
        PROFILES.put("zombie", new Profile(135.0F, 1.58F, 25.0F, 8.0F));
        PROFILES.put("husk", new Profile(135.0F, 1.58F, 25.0F, 8.0F));
        PROFILES.put("drowned", new Profile(135.0F, 1.58F, 25.0F, 8.0F));
    }

    private static final int RES = 128;              // render resolution
    private static final int MAX_CACHE = 24;         // number of images kept (LRU), evicted ones free GPU memory at once

    private static final Map<String, RenderTarget> CACHE = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, RenderTarget> e) {
            if (size() <= MAX_CACHE) return false;
            e.getValue().destroyBuffers();
            return true;
        }
    };
    private static final Map<EntityType<?>, LivingEntity> SAMPLES = new HashMap<>();
    private static Level samplesLevel;
    private static boolean failed;                   // if rendering fails once it is turned off, back to the old icon (no log spam / no broken frames)

    /** Draw the portrait into a size x size cell at (x, y). false = not drawn (unit not enabled / level not ready / error): use the fallback icon. */
    public static boolean draw(GuiGraphics g, LivingEntity real, int x, int y, int size) {
        if (failed || !RenderSystem.isOnRenderThread()) return false;
        String uid;                                                                      // v726: villagers have portraits too
        if (real instanceof AoeUnitEntity a) uid = a.getUnit().id;
        else if (real instanceof com.aoe2mod.entity.VillagerUnit) uid = "villager";
        else return false;
        Profile prof = PROFILES.get(uid);
        if (prof == null) prof = autoProfile(real);                                         // v709: every unit has a portrait, frame computed by size
        Minecraft mc = Minecraft.getInstance();
        if (prof == null || mc.level == null || real.level() != mc.level) return false;
        try {
            ronTick(mc, real.getId());
            if (DIAG_ID != real.getId()) { DIAG_ID = real.getId(); org.slf4j.LoggerFactory.getLogger(Aoe2Mod.MODID).info("[aoe2] 3D portrait (RoN): {} id={} eye={} (hitbox {}) mod={}", uid, real.getId(), visualEye(uid, real), real.getEyeHeight(), java.util.Arrays.toString(ronMod(uid, real))); }
            g.flush();
            g.enableScissor(x, y, x + size, y + size);
            drawing = true;
            try {
                drawRoN(g, mc, real, uid, x, y, size);
            } finally {
                drawing = false;
                g.disableScissor();
            }
            return true;
        } catch (RuntimeException ex) {
            failed = true;
            org.slf4j.LoggerFactory.getLogger(Aoe2Mod.MODID).warn("[aoe2] unit portrait failed, falling back to the old icon: {}", ex.toString());
            return false;
        }
    }

    // ===== v709: head turns randomly (RoN's way: every few seconds pick a new look direction and turn toward it) =====
    private static int DIAG_ID = Integer.MIN_VALUE;
    /** v724: drawing a portrait: RenderLivingEvent handlers (fog, draw distance, health bars) skip the sample entity. */
    public static volatile boolean drawing;
    private static float headYaw, headPitch;                    // head angle applied to the current draw
    private static float lookX, lookY, tgtX, tgtY;
    private static int animId = Integer.MIN_VALUE;
    private static long nextChange, lastNano;
    private static final java.util.Random RND = new java.util.Random();
    private static final Map<String, Float> LAST_ANGLE = new HashMap<>();

    private static void animate(int id) {
        long now = System.nanoTime();
        float dt = lastNano == 0 ? 0F : Math.min(0.1F, (now - lastNano) / 1.0E9F);
        lastNano = now;
        long ms = now / 1_000_000L;
        if (id != animId) { animId = id; lookX = lookY = 0F; tgtX = tgtY = 0F; nextChange = ms + 300; }
        if (ms >= nextChange) {
            do { tgtX = (RND.nextFloat() * 2F - 1F) * 38F; } while (Math.abs(tgtX - lookX) < 15F);
            tgtY = (RND.nextFloat() * 2F - 1F) * 16F;
            nextChange = ms + 2000 + RND.nextInt(3000);
        }
        lookX += (tgtX - lookX) * Math.min(1F, 3F * dt);
        lookY += (tgtY - lookY) * Math.min(1F, 3F * dt);
    }

    /** Auto frame for units not in PROFILES: head and shoulders by height, limited by width. */
    /**
     * v726: RoN-style frame (PortraitRendererUnit): centre on the unit's EYE height, not the hitbox middle,
     * so four-legged beasts (Llama, Hoglin, Ravager...) show their face too. View area by height (humans ~1.2 blocks, bigger is wider).
     */
    private static Profile autoProfile(LivingEntity e) {
        float h = Math.max(0.5F, e.getBbHeight());
        float eye = Math.max(0.3F, Math.min(h, e.getEyeHeight()));
        float view = Math.max(1.05F, Math.min(2.6F, h * 0.6F));
        return new Profile(RES / view, eye - view * 0.08F, 25.0F, 8.0F);
    }

    /** Cache key: unit type + faction + team colour + each equipment slot + RTS mode (the renderer scales 1.2 in RTS). */
    static String key(AoeUnitEntity u) {
        StringBuilder sb = new StringBuilder(u.getUnit().id).append('|').append(u.getCivId()).append('|').append(TeamBandLayer.teamRgb(u))
                .append('|').append(RtsCamera.active);
        for (EquipmentSlot s : EquipmentSlot.values()) {
            var st = u.getItemBySlot(s);
            sb.append('|').append(st.isEmpty() ? "-" : ForgeRegistries.ITEMS.getKey(st.getItem()));
            if (st.hasTag()) sb.append('#').append(st.getTag().hashCode());   // armour dye colour is in NBT
        }
        return sb.toString();
    }

    /** Sample entity (one per type, reused), copies the real soldier's visible state and is set to stand still. */
    private static LivingEntity sample(LivingEntity real, Level level) {
        if (samplesLevel != level) { SAMPLES.clear(); samplesLevel = level; }
        LivingEntity s = SAMPLES.get(real.getType());
        if (s == null) {
            Entity made = real.getType().create(level);   // NOT added to the world
            if (!(made instanceof LivingEntity le)) return null;
            s = le;
            SAMPLES.put(real.getType(), s);
        }
        var values = real.getEntityData().getNonDefaultValues();
        if (values != null) s.getEntityData().assignValues(values);     // faction, owner, flags... through the mod's own sync logic
        s.setUUID(real.getUUID());                                       // team (team colour) looked up by scoreboard name = UUID
        for (EquipmentSlot slot : EquipmentSlot.values()) s.setItemSlot(slot, real.getItemBySlot(slot).copy());
        // fixed pose: not walking, attacking or hurt, no floating name
        s.setPose(Pose.STANDING);
        s.setSprinting(false);
        s.setShiftKeyDown(false);
        s.setInvisible(false);
        s.setCustomNameVisible(false);
        s.setCustomName(null);
        if (s instanceof net.minecraft.world.entity.Mob m) m.setAggressive(false);
        s.hurtTime = 0;
        s.deathTime = 0;
        s.swinging = false;
        s.attackAnim = 0.0F;
        s.oAttackAnim = 0.0F;
        s.tickCount = 0;
        s.walkAnimation.setSpeed(0.0F);
        return s;
    }

    private static void renderInto(Minecraft mc, RenderTarget target, LivingEntity e, Profile p) {
        Matrix4f oldProj = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorting oldSort = RenderSystem.getVertexSorting();
        PoseStack mv = RenderSystem.getModelViewStack();
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        float k = RtsCamera.active ? 1.2F : 1.0F;          // AoeUnitRenderer.scale enlarges 1.2 in RTS: compensate so the frame is unchanged
        float s = p.zoom() / k;
        // body faces the camera (like InventoryScreen: 180 = straight on), head follows the body, no pitch
        e.yBodyRot = e.yBodyRotO = 180.0F + p.yaw();
        e.yHeadRot = e.yHeadRotO = e.yBodyRot + headYaw;
        e.setYRot(e.yBodyRot);
        e.yRotO = e.yBodyRot;
        e.setXRot(headPitch);
        e.xRotO = headPitch;
        mv.pushPose();
        try {
            target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            target.clear(Minecraft.ON_OSX);
            target.bindWrite(true);                           // set viewport 128x128
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0.0F, target.width, target.height, 0.0F, 1000.0F, 21000.0F), VertexSorting.ORTHOGRAPHIC_Z);
            mv.setIdentity();
            mv.translate(0.0F, 0.0F, -11000.0F);
            RenderSystem.applyModelViewMatrix();
            RenderSystem.enableDepthTest();
            Lighting.setupForEntityInInventory();
            PoseStack pose = new PoseStack();
            pose.translate(target.width / 2.0F, target.height / 2.0F + p.focusY() * p.zoom(), 50.0F);   // feet placed below centre so focusY lands mid image
            pose.mulPoseMatrix(new Matrix4f().scaling(s, s, -s));
            Quaternionf rot = Axis.ZP.rotationDegrees(180.0F);
            Quaternionf cam = Axis.XP.rotationDegrees(p.pitch());
            rot.mul(cam);
            pose.mulPose(rot);
            cam.conjugate();
            d.overrideCameraOrientation(cam);
            d.setRenderShadow(false);
            MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
            RenderSystem.runAsFancy(() -> d.render(e, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, pose, buf, 0xF000F0));
            buf.endBatch();
        } finally {
            d.setRenderShadow(true);
            mv.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(oldProj, oldSort);
            Lighting.setupFor3DItems();                       // default GUI lighting
            mc.getMainRenderTarget().bindWrite(true);         // restore the window framebuffer + viewport
        }
    }

    // ===== v727: closely copies RoN's PortraitRendererUnit + PortraitRendererModifiers =====
    private static final int RON_FRAME = 60, RON_SIZE = 46, RON_OFF_X = 31, RON_OFF_Y = 105;
    private static final float RON_EYE = 1.74F;
    private static int rLookX, rLookY, rLastX, rLastY, rTgtX, rTgtY, rTicks, rId = Integer.MIN_VALUE;
    private static long rLastTick = Long.MIN_VALUE;

    private static int rr(int lo, int hi) { return lo + RND.nextInt(hi - lo + 1); }

    /** RoN randomiseAnimation. */
    private static void ronRandomise(boolean pos) {
        if (pos) { rLookX = rr(-100, 100); rLookY = rr(-40, 40); }
        rTicks = rr(30, 60);
        rLastX = rTgtX; rLastY = rTgtY;
        while (Math.abs(rTgtX - rLookX) < 50) rTgtX = rr(-100, 100);
        while (Math.abs(rTgtY - rLookY) < 20) rTgtY = rr(-40, 40);
    }

    /** RoN tickAnimation, runs by game tick (20/s) whether frames are fast or slow. */
    private static void ronTick(Minecraft mc, int id) {
        if (id != rId) { rId = id; ronRandomise(true); rLastTick = Long.MIN_VALUE; }
        long now = mc.level == null ? 0L : mc.level.getGameTime();
        if (rLastTick == Long.MIN_VALUE) rLastTick = now;
        int n = (int) Math.min(20L, Math.max(0L, now - rLastTick));
        rLastTick = now;
        for (int t = 0; t < n; t++) {
            if (--rTicks <= 0) ronRandomise(false);
            int sx = Math.abs(rLastX - rLookX) / 20, sy = Math.abs(rLastY - rLookY) / 20;
            if (rLookX < rTgtX) rLookX += sx;
            if (rLookX > rTgtX) rLookX -= sx;
            if (rLookY < rTgtY) rLookY += sy;
            if (rLookY > rTgtY) rLookY -= sy;
            if (Math.abs(rTgtX - rLookX) < sx) rLookX = rTgtX;
            if (Math.abs(rTgtY - rLookY) < sy) rLookY = rTgtY;
        }
    }

    /**
     * v729: the VISIBLE eye height. Every mod soldier's hitbox is human sized (eye 1.74), while RoN's formula relies on the vanilla mob's eye.
     * Number = vanilla hitbox eye (0.85 x height, unless the mob sets its own) times MonsterUnitRenderer's own scale versus vanilla.
     */
    static float visualEye(String uid, LivingEntity e) {
        return switch (uid) {
            case "ghast" -> 2.6F;                       // Ghast 4x4, eye 2.6 (renderer scales 4.5 like vanilla)
            case "slime", "slime_small", "magma_cube" -> e instanceof AoeUnitEntity a ? 0.325F * a.slimeSize() : 0.65F;   // v733: eye 0.625 x (0.52 x size)
            case "spider" -> 0.65F;    // Spider
            case "cave_spider" -> 0.45F;
            case "creeper" -> 1.445F;                   // cao 1,7
            case "wolf" -> 0.68F;
            case "phantom" -> 0.175F;                   // Phantom cao 0,5, eye 0,35 x cao
            case "blaze" -> 1.53F;
            case "hoglin" -> 1.19F * 1.15F;   // Hoglin 1.4 tall; our renderer scales 1.15
            case "llama" -> 1.7765F * 1.1F;             // Llama 1.87 tall, eye 0.95 x height; renderer scales 1.1
            case "camel_rider" -> 2.275F;               // Camel cao 2,375
            case "iron_golem" -> 2.295F;                // cao 2,7
            case "bonecrack_crawler" -> 0.7F;           // v834: low body (hitbox 1.4 tall but the model only ~0.8): the real eye is ~0.7 so it isn't pulled to the frame bottom
            case "baby_hoglin" -> 0.4F;                 // v838: RoN baby layout (vanilla baby Hoglin), hitbox 0,7
            case "wither_skeleton" -> 2.1F;             // cao 2,4
            default -> e.getEyeHeight();
        };
    }

    /** RoN PortraitRendererModifiers (yOffset, scale) by the vanilla mob type matching our soldier's frame. */
    static int[] ronMod(String uid, LivingEntity e) {
        return switch (uid) {
            case "iron_golem" -> new int[]{-54, -17};                          // IronGolem
            case "spider" -> new int[]{0, -18};               // Spider
            case "cave_spider" -> new int[]{9, -11};                           // CaveSpider
            case "slime", "slime_small", "magma_cube" -> new int[]{33 - 17 * (e instanceof AoeUnitEntity a ? a.slimeSize() : 2), -32};   // RoN: by size
            case "wolf" -> new int[]{12, 0};                                   // Wolf
            case "baby_hoglin" -> new int[]{0, 14};                            // v834: small so enlarge more to fill the frame
            case "phantom" -> new int[]{20, 0};                                // Phantom
            case "blaze" -> new int[]{-10, -5};                                // Blaze
            case "ghast" -> new int[]{-118, -37};                              // Ghast
            case "hoglin" -> new int[]{-18, -18};              // Hoglin
            case "piglin_grunt", "piglin_brute", "piglin_headhunter", "piglin_marksman", "marauder" -> new int[]{-6, 0};
            case "strider" -> new int[]{-6, -8};   // GruntUnit / BruteUnit / HeadhunterUnit
            case "wither_skeleton" -> new int[]{-15, -4};                      // WitherSkeleton
            case "llama", "camel_rider" -> new int[]{-6, -10};                 // nearest: Horse
            case "battering_ram", "mounted_catapult", "bombard_cannon", "corpse_wagon", "gyrodyne", "airship" ->      // v728: not in RoN: feet at 50/60 of the cell (whole cart fits), size like Ravager
                    new int[]{Math.round(50.0F - visualEye(uid, e) / RON_EYE * RON_OFF_Y), -25};
            default -> new int[]{0, 0};
        };
    }

    /** RoN drawEntityOnScreen: draws the LIVE unit itself (keeps walk / attack motion), turned briefly to the camera then restored. Our cell is smaller than RoN's 60px so scale by ratio. */
    private static void drawRoN(GuiGraphics gg, Minecraft mc, LivingEntity e, String uid, int x, int y, int size) {
        float r = size / (float) RON_FRAME;
        int[] mod = ronMod(uid, e);
        float k = RtsCamera.active ? 1.2F : 1.0F;                                // our renderer scales 1.2 in RTS (RoN doesn't): compensate
        if ("zombie_brute".equals(uid)) k *= 1.25F;
        float drawX = x + RON_OFF_X * r;
        float drawY = y + (visualEye(uid, e) / RON_EYE * RON_OFF_Y + mod[0]) * r;
        float sz = (RON_SIZE + mod[1]) * r / k;
        float f = (float) Math.atan(-rLookX / 40F);
        float g = (float) Math.atan(-rLookY / 40F);
        PoseStack mv = RenderSystem.getModelViewStack();
        mv.pushPose();
        mv.translate(drawX, drawY, 1050.0D);
        mv.scale(1.0F, 1.0F, -1.0F);
        RenderSystem.applyModelViewMatrix();
        PoseStack pose = new PoseStack();
        pose.translate(0.0D, 0.0D, 10.0D);
        pose.scale(sz, sz, sz);
        float h = e.yBodyRot, i = e.getYRot(), j = e.getXRot(), kO = e.yHeadRotO, l = e.yHeadRot;
        float bO = e.yBodyRotO, yO = e.yRotO, xO = e.xRotO;
        Quaternionf q = Axis.ZP.rotationDegrees(180.0F);
        Quaternionf q2 = Axis.XP.rotationDegrees(g * 20.0F);
        q.mul(q2);
        pose.mulPose(q);
        e.yBodyRot = e.yBodyRotO = 180.0F + f * 20.0F;
        e.setYRot(180.0F + f * 40.0F);
        e.yRotO = e.getYRot();
        e.setXRot("phantom".equals(uid) ? 35.0F : -g * 20.0F);             // v740: the Phantom flies flat, from straight ahead only a wing line shows: pitch the nose 35° to show body and wings
        e.xRotO = e.getXRot();
        e.yHeadRot = e.getYRot();
        e.yHeadRotO = e.getYRot();
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        d.setRenderShadow(false);
        q2.conjugate();
        d.overrideCameraOrientation(q2);
        try {
            RenderSystem.runAsFancy(() -> {
                MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
                d.render(e, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, pose, buf, 15728880);
                buf.endBatch();
            });
        } finally {
            d.setRenderShadow(true);
            e.yBodyRot = h; e.yBodyRotO = bO;
            e.setYRot(i); e.yRotO = yO;
            e.setXRot(j); e.xRotO = xO;
            e.yHeadRotO = kO;
            e.yHeadRot = l;
            mv.popPose();
            RenderSystem.applyModelViewMatrix();
            Lighting.setupFor3DItems();
        }
    }

    /** v723: exactly like vanilla InventoryScreen.renderEntityInInventory (GuiGraphics PoseStack, z=50, scale(s,s,-s)). */
    private static void drawVanilla(GuiGraphics g, Minecraft mc, LivingEntity e, Profile p, int x, int y, int size) {
        float k = RtsCamera.active ? 1.2F : 1.0F;
        float sc = p.zoom() * size / (float) RES / k;
        float cx = x + size / 2.0F;
        float feetY = y + size / 2.0F + p.focusY() * p.zoom() * size / (float) RES;
        e.yBodyRot = e.yBodyRotO = 180.0F + p.yaw();
        e.yHeadRot = e.yHeadRotO = e.yBodyRot + headYaw;
        e.setYRot(e.yBodyRot);
        e.yRotO = e.yBodyRot;
        e.setXRot(headPitch);
        e.xRotO = headPitch;
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(cx, feetY, 50.0D);
        pose.mulPoseMatrix(new org.joml.Matrix4f().scaling(sc, sc, -sc));
        Quaternionf rot = Axis.ZP.rotationDegrees(180.0F);
        Quaternionf cam = Axis.XP.rotationDegrees(p.pitch());
        rot.mul(cam);
        pose.mulPose(rot);
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        cam.conjugate();
        d.overrideCameraOrientation(cam);
        d.setRenderShadow(false);
        RenderSystem.runAsFancy(() -> d.render(e, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, pose, g.bufferSource(), 15728880));
        g.flush();
        d.setRenderShadow(true);
        pose.popPose();
        Lighting.setupFor3DItems();
    }

    /** v722: read back main framebuffer pixels in the portrait cell (diagnostics only, once per unit type). */
    private static java.nio.ByteBuffer grab(Minecraft mc, int x, int y, int size) {
        try {
            double sc = mc.getWindow().getGuiScale();
            int px = (int) Math.round(x * sc), pw = (int) Math.round(size * sc);
            int py = mc.getWindow().getHeight() - (int) Math.round((y + size) * sc);
            java.nio.ByteBuffer b = org.lwjgl.BufferUtils.createByteBuffer(pw * pw * 4);
            mc.getMainRenderTarget().bindRead();
            org.lwjgl.opengl.GL11.glReadPixels(px, py, pw, pw, org.lwjgl.opengl.GL11.GL_RGBA, org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE, b);
            mc.getMainRenderTarget().unbindRead();
            return b;
        } catch (Throwable t) {
            return null;
        }
    }

    /** v717: draw straight into the main framebuffer like RoN's PortraitRendererUnit.drawEntityOnScreen (no offscreen, no projection matrix change). */
    private static void drawDirect(Minecraft mc, LivingEntity e, Profile p, int x, int y, int size) {
        float k = RtsCamera.active ? 1.2F : 1.0F;
        float sc = p.zoom() * size / (float) RES / k;                           // GUI pixels per block
        float cx = x + size / 2.0F;
        float feetY = y + size / 2.0F + p.focusY() * p.zoom() * size / (float) RES;
        e.yBodyRot = e.yBodyRotO = 180.0F + p.yaw();
        e.yHeadRot = e.yHeadRotO = e.yBodyRot + headYaw;
        e.setYRot(e.yBodyRot);
        e.yRotO = e.yBodyRot;
        e.setXRot(headPitch);
        e.xRotO = headPitch;
        PoseStack mv = RenderSystem.getModelViewStack();
        mv.pushPose();
        mv.translate(cx, feetY, 1050.0D);
        mv.scale(1.0F, 1.0F, -1.0F);
        RenderSystem.applyModelViewMatrix();
        PoseStack pose = new PoseStack();
        pose.translate(0.0D, 0.0D, 10.0D);
        pose.scale(sc, sc, sc);
        Quaternionf rot = Axis.ZP.rotationDegrees(180.0F);
        Quaternionf cam = Axis.XP.rotationDegrees(p.pitch());
        rot.mul(cam);
        pose.mulPose(rot);
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        d.setRenderShadow(false);
        cam.conjugate();
        d.overrideCameraOrientation(cam);
        try {
            RenderSystem.runAsFancy(() -> {
                MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
                d.render(e, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, pose, buf, 15728880);
                buf.endBatch();
            });
        } finally {
            d.setRenderShadow(true);
            mv.popPose();
            RenderSystem.applyModelViewMatrix();
            Lighting.setupFor3DItems();
        }
    }

    /** v716: one-time diagnostic per unit type: count non-transparent pixels of the new image, write to the log. */
    private static final java.util.Set<String> PROBED = new java.util.HashSet<>();
    private static void probe(RenderTarget t, String id) {
        if (!PROBED.add(id)) return;
        try (com.mojang.blaze3d.platform.NativeImage img = new com.mojang.blaze3d.platform.NativeImage(t.width, t.height, false)) {
            RenderSystem.bindTexture(t.getColorTextureId());
            img.downloadTexture(0, false);
            int n = 0;
            for (int yy = 0; yy < t.height; yy++) for (int xx = 0; xx < t.width; xx++) if ((img.getPixelRGBA(xx, yy) >>> 24) != 0) n++;
            org.slf4j.LoggerFactory.getLogger(Aoe2Mod.MODID).info("[aoe2] 3D portrait probe: {} non-transparent pixels = {} / {}", id, n, t.width * t.height);
        } catch (Throwable ex) {
            org.slf4j.LoggerFactory.getLogger(Aoe2Mod.MODID).warn("[aoe2] 3D portrait probe error: {}", ex.toString());
        }
    }

    /** Draw the RenderTarget colour texture into the GUI cell. The framebuffer texture origin is bottom left so flip v (top = 1). */
    private static void blit(GuiGraphics g, RenderTarget t, int x, int y, int size) {
        g.flush();                                            // v715: flush the pending cell frame / background in the GUI buffer, otherwise they draw AFTER this image and cover the portrait
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, t.getColorTextureId());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        Matrix4f m = g.pose().last().pose();
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        b.vertex(m, x, y, 0.0F).uv(0.0F, 1.0F).endVertex();
        b.vertex(m, x, y + size, 0.0F).uv(0.0F, 0.0F).endVertex();
        b.vertex(m, x + size, y + size, 0.0F).uv(1.0F, 0.0F).endVertex();
        b.vertex(m, x + size, y, 0.0F).uv(1.0F, 1.0F).endVertex();
        BufferUploader.drawWithShader(b.end());
        RenderSystem.disableBlend();
    }

    /** Free every RenderTarget and sample entity (render thread only). */
    public static void clear() {
        Runnable r = () -> {
            for (RenderTarget t : CACHE.values()) t.destroyBuffers();
            CACHE.clear();
            LAST_ANGLE.clear();
            SAMPLES.clear();
            samplesLevel = null;
            failed = false;
        };
        if (RenderSystem.isOnRenderThread()) r.run();
        else RenderSystem.recordRenderCall(r::run);
    }

    // ===== v573: export portrait PNGs for every unit present in the world (client command /aoe2chandung) =====
    private static final int DUMP_RES = 256;

    /** Capture each (unit type, faction) pair standing in the client world to a transparent PNG, frame computed from the collision box. Returns the image count. */
    public static int dumpAll(Minecraft mc, java.nio.file.Path dir) throws java.io.IOException {
        if (mc.level == null) return 0;
        java.nio.file.Files.createDirectories(dir);
        java.util.Set<String> done = new java.util.HashSet<>();
        int n = 0;
        for (Entity real : mc.level.entitiesForRendering()) {
            String id, civ;
            if (real instanceof AoeUnitEntity u) { id = u.getUnit().id; civ = u.getCivId(); }
            else if (real instanceof com.aoe2mod.entity.VillagerUnit v) { id = "villager"; civ = v.civId(); }
            else continue;
            if (!done.add(id + "_" + civ)) continue;
            LivingEntity s = dumpSample((LivingEntity) real, mc.level);
            if (s == null) continue;
            float h = Math.max(1.0F, real.getBbHeight());
            float fit = Math.max(h, real.getBbWidth() * 1.5F);   // wide units (siege engines, spiders) aren't cut at the sides
            float zoom = DUMP_RES * 0.80F / fit;
            RenderTarget t = new TextureTarget(DUMP_RES, DUMP_RES, true, Minecraft.ON_OSX);
            try {
                renderInto(mc, t, s, new Profile(zoom, h * 0.5F, 25.0F, 8.0F));
                com.mojang.blaze3d.platform.NativeImage img = new com.mojang.blaze3d.platform.NativeImage(DUMP_RES, DUMP_RES, false);
                try {
                    RenderSystem.bindTexture(t.getColorTextureId());
                    img.downloadTexture(0, false);
                    img.flipY();
                    img.writeToFile(dir.resolve((civ.isEmpty() ? "none" : civ) + "_" + id + ".png"));
                    n++;
                } finally { img.close(); }
            } finally { t.destroyBuffers(); }
        }
        return n;
    }

    /** New sample entity (not added to the world) copying the real soldier's visible data and equipment, standing still. */
    private static LivingEntity dumpSample(LivingEntity real, Level level) {
        Entity made = real.getType().create(level);
        if (!(made instanceof LivingEntity s)) return null;
        var values = real.getEntityData().getNonDefaultValues();
        if (values != null) s.getEntityData().assignValues(values);
        s.setUUID(real.getUUID());
        for (EquipmentSlot slot : EquipmentSlot.values()) s.setItemSlot(slot, real.getItemBySlot(slot).copy());
        s.setPose(Pose.STANDING);
        s.setInvisible(false);
        s.setCustomNameVisible(false);
        s.setCustomName(null);
        if (s instanceof net.minecraft.world.entity.Mob m) m.setAggressive(false);
        s.walkAnimation.setSpeed(0.0F);
        return s;
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class DumpCommand {
        @SubscribeEvent
        public static void register(net.minecraftforge.client.event.RegisterClientCommandsEvent e) {
            e.getDispatcher().register(net.minecraft.commands.Commands.literal("aoe2chandung").executes(c -> {
                Minecraft mc = Minecraft.getInstance();
                java.nio.file.Path dir = mc.gameDirectory.toPath().resolve("aoe2_portraits");
                try {
                    int n = dumpAll(mc, dir);
                    c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("Saved " + n + " images to " + dir), false);
                    return n;
                } catch (Exception ex) {
                    c.getSource().sendFailure(net.minecraft.network.chat.Component.literal("Error: " + ex));
                    return 0;
                }
            }));
        }
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBus {
        @SubscribeEvent
        public static void onReload(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener((ResourceManagerReloadListener) rm -> clear());   // F3+T: new skin / model means redraw
        }
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID, value = Dist.CLIENT)
    public static class ForgeBus {
        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) { clear(); }
    }
}

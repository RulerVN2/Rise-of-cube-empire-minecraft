package com.solegendary.reignofnether.unit.modelling.models;

import net.minecraft.world.entity.Mob;
import com.solegendary.reignofnether.unit.modelling.renderers.RoceBbRenderer;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * ROCE (ported from the old mod, v792): model of a Blockbench file (bbmodel converted by tools/gen_bbmodel_entity.py into assets/aoe2/models/entity/&lt;name&gt;.json): a bone tree whose quads carry free UVs,
 * with optional Blockbench animations (keyframes are linear). Every frame the bone matrices are rebuilt in Blockbench space (y up, R = Rz*Ry*Rx about the bone pivot)
 * and the quads are drawn in Minecraft model space (y down: y_model = 24 - y). Subclasses choose the clip or add per-bone angles in {@link #animate}.
 */
public class RoceBbModel<T extends Mob> extends EntityModel<T> {
    public enum Kind { WIZARD, BOOMHAND, WAR_BEAR, CATAPULT, CREATURE, TUSKER, STATIC, WAGON, GYRO, AIRSHIP, ACID, DOCTOR, PROP, TARKAN, TANK, VANGUARD, HEAVY, SHIP, CLIPS, PEASANT, GRAZER, ANCIENT, GUARD }
    private final Kind kind;
    private static final java.util.Map<Object, Float> ATTACK_START = new java.util.WeakHashMap<>();
    private static final java.util.Map<Object, Float> SHIELD_START = new java.util.WeakHashMap<>();

    private static final Gson GSON = new Gson();

    protected static final class Track {
        float[][] rot, pos, scl;      // rows: time, x, y, z
    }

    protected static final class Clip {
        float len;
        String loop;
        Track[] tracks;
    }

    private final String[] names;
    private final int[] parent;
    private final float[][] pivot, rest, quads;
    private final Map<String, Integer> index = new HashMap<>();
    protected final Map<String, Clip> clips = new HashMap<>();
    private final float texW, texH;
    /** Extra rotation in degrees per bone (Blockbench convention), cleared every frame before {@link #animate}. */
    private final float[][] extra;
    private Clip clip;
    private float time;
    /** optional second clip that replaces the first one on some bones (Steam Vanguard: raised shield over walking / attacking) */
    private Clip overClip;
    private float overlayTime;
    private java.util.Set<String> overlayBones = java.util.Set.of();
    private static final java.util.Set<String> SHIELD_BONES = java.util.Set.of("shield_arm", "guard_hand", "pressure_shield");
    private static final java.util.Set<String> GUARD_BONES = java.util.Set.of("upper", "head", "steam_lance", "shield_arm", "guard_hand", "pressure_shield");
    /** the guard clip has the shield fully up from this second on (before its recoil) */
    private static final float GUARD_UP = 0.33F;
    private final Matrix4f[] world;
    /** Steam Engine: limbSwing grows by 4 per block, and one turn of its 9.5 pixel wheels is 3.73 blocks */
    private static final float LIMB_PER_WHEEL_TURN = 14.9F;
    private static final java.util.Set<String> WHEEL_BONES = java.util.Set.of("wheel_front_l", "wheel_front_r", "wheel_back_l", "wheel_back_r", "rod_0", "rod_2");
    /** Steam Engine: how far a puff of steam trails behind per unit it has risen above the chimney */
    private float steamDrag = 0;
    /** Chainhook Brute: extra length (model units) of the thrown chain over that of its clip, and how far the effects at the hooked unit move with it. Zero = as drawn by the clip. */
    private float hookReach = 0, hookFx = 0;
    /** length of the chain at rest, its scale is 1 + reach / this */
    private static final float CHAIN_LENGTH = 10.9F;
    /** Abomination: the poison ring is only there when its clip plays */
    private final java.util.Set<String> auraBones = new java.util.HashSet<>();
    private boolean hideAura = false;

    public RoceBbModel(String name, Kind kind) {
        this.kind = kind;
        JsonObject root;
        try (InputStreamReader in = new InputStreamReader(RoceBbModel.class.getResourceAsStream("/assets/reignofnether/models/entity/roce/" + name + ".json"), StandardCharsets.UTF_8)) {
            root = GSON.fromJson(in, JsonObject.class);
        } catch (java.io.IOException | NullPointerException e) {
            throw new IllegalStateException("model " + name + " is missing or corrupt", e);
        }
        JsonArray tex = root.getAsJsonArray("tex");
        texW = tex.get(0).getAsFloat();
        texH = tex.get(1).getAsFloat();
        JsonArray bs = root.getAsJsonArray("bones");
        int n = bs.size();
        names = new String[n];
        parent = new int[n];
        pivot = new float[n][];
        rest = new float[n][];
        quads = new float[n][];
        extra = new float[n][3];
        world = new Matrix4f[n];
        for (int i = 0; i < n; i++) {
            JsonObject b = bs.get(i).getAsJsonObject();
            names[i] = b.get("n").getAsString();
            index.put(names[i], i);
            if (names[i].startsWith("miasma_") || names[i].startsWith("venom_")) auraBones.add(names[i]);
            parent[i] = b.get("p").getAsInt();
            pivot[i] = floats(b.getAsJsonArray("o"));
            rest[i] = floats(b.getAsJsonArray("r"));
            quads[i] = floats(b.getAsJsonArray("q"));
            world[i] = new Matrix4f();
        }
        for (Map.Entry<String, JsonElement> en : root.getAsJsonObject("anims").entrySet()) {
            JsonObject a = en.getValue().getAsJsonObject();
            Clip c = new Clip();
            c.len = a.get("len").getAsFloat();
            c.loop = a.get("loop").getAsString();
            c.tracks = new Track[n];
            for (Map.Entry<String, JsonElement> te : a.getAsJsonObject("t").entrySet()) {
                Integer bi = index.get(te.getKey());
                if (bi == null) continue;
                Track t = new Track();
                JsonObject o = te.getValue().getAsJsonObject();
                t.rot = rows(o.getAsJsonArray("rotation"));
                t.pos = rows(o.getAsJsonArray("position"));
                t.scl = rows(o.getAsJsonArray("scale"));
                c.tracks[bi] = t;
            }
            clips.put(en.getKey(), c);
        }
    }

    private static float[] floats(JsonArray a) {
        float[] f = new float[a.size()];
        for (int i = 0; i < f.length; i++) f[i] = a.get(i).getAsFloat();
        return f;
    }

    private static float[][] rows(JsonArray a) {
        if (a == null) return null;
        float[][] r = new float[a.size()][];
        for (int i = 0; i < r.length; i++) r[i] = floats(a.get(i).getAsJsonArray());
        return r;
    }

    /** Sets which clip plays at which second (looping clips wrap, "once" clips stop at the last frame). Null = rest pose. */
    protected final void play(String name, float seconds) {
        clip = name == null ? null : clips.get(name);
        if (clip == null) return;
        time = clip.loop.equals("loop") ? ((seconds % clip.len) + clip.len) % clip.len : Math.max(0.0F, Math.min(clip.len, seconds));
    }

    protected final float len(String name) { return clips.get(name).len; }

    /** Adds degrees to a bone (Blockbench axes: right-handed, y up). Silently ignores unknown bones. */
    protected final void turn(String bone, float rx, float ry, float rz) {
        Integer i = index.get(bone);
        if (i == null) return;
        extra[i][0] += rx; extra[i][1] += ry; extra[i][2] += rz;
    }

    /** Steam Engine: where its flak aims, and how far the roof gun has turned towards it (degrees) */
    private static final class Aim { net.minecraft.world.phys.Vec3 at; float yaw, pitch, age, until; }
    private static final java.util.Map<Object, Aim> AIMS = new java.util.WeakHashMap<>();
    /** the flyer in model space, relative to the pivot of the sky_ bones; null = draw the rockets as the clip has them */
    private float[] skyTarget = null;

    /** The clip lets the rockets burst at a fixed spot in front of the hull. Here they get the real flyer as their goal (its last place if it is gone), and the roof gun turns and lifts towards it,
     *  9 degrees a tick, and back when the flak has been silent for 1.5 seconds (there is a short gap between two runs of the clip). */
    private void aimFlak(T e, boolean flak, float ageInTicks) {
        Aim a = AIMS.computeIfAbsent(e, k -> { Aim n = new Aim(); n.age = ageInTicks; return n; });
        float wantYaw = 0, wantPitch = 0;
        if (flak) a.until = ageInTicks + 30;
        if (ageInTicks < a.until && ageInTicks > a.until - 31 && e instanceof com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit st) {
            float partial = ageInTicks - e.tickCount;
            net.minecraft.world.entity.Entity foe = e.level().getEntity(st.getAirTargetId());
            if (foe != null) a.at = foe.getPosition(partial).add(0, foe.getEyeHeight(), 0);
            if (a.at != null) {
                net.minecraft.world.phys.Vec3 d = a.at.subtract(e.getPosition(partial)).yRot((float) Math.toRadians(RoceBbRenderer.drawnYaw - 180.0F)).scale(16);
                if (flak) skyTarget = new float[]{(float) -d.x, (float) d.y - 12.0F, (float) d.z};
                double tx = -d.x, tz = d.z + 4.0;        // from the turret's pivot
                wantYaw = net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(tx, tz)) - 180.0F);
                wantPitch = net.minecraft.util.Mth.clamp((float) Math.toDegrees(Math.atan2(d.y - 29.0, Math.sqrt(tx * tx + tz * tz))), 0.0F, 55.0F);
            }
        }
        float step = 9.0F * net.minecraft.util.Mth.clamp(ageInTicks - a.age, 0.0F, 20.0F);
        a.age = ageInTicks;
        a.yaw = net.minecraft.util.Mth.wrapDegrees(a.yaw + net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(wantYaw - a.yaw), -step, step));
        a.pitch += net.minecraft.util.Mth.clamp(wantPitch - a.pitch, -step, step);
        turn("turret", 0, a.yaw, 0);
        turn("salute", a.pitch, 0, 0);
    }

    /** Moves a point of rocket `g` (0 to 2) of the clip: its launch tube stays, its burst lands on skyTarget; the sparks of the burst keep their size. Returns the turn of the shot in radians. */
    private float aimSky(String bone, float[] pos) {
        Clip air = clips.get("attack_air");
        String g = bone.substring(0, 6);
        float[] from = air.tracks[index.get(g + "comet")].pos[1], to = air.tracks[index.get(g + "bloom")].pos[1];      // rows: time, x, y, z; the first row is the hidden start at 0
        float ex = to[1] - from[1], ey = to[2] - from[2], ez = to[3] - from[3], tx = skyTarget[0] - from[1], ty = skyTarget[1] - from[2], tz = skyTarget[2] - from[3];
        float turn = (float) (Math.atan2(tx, tz) - Math.atan2(ex, ez)), c = (float) Math.cos(turn), s = (float) Math.sin(turn);
        boolean burst = bone.startsWith("star", 6) || bone.startsWith("bloom", 6);
        float[] a = burst ? to : from;
        float x = pos[0] - a[1], y = pos[1] - a[2], z = pos[2] - a[3];
        float flat = burst ? 1.0F : (float) Math.sqrt((tx * tx + tz * tz) / (ex * ex + ez * ez)), up = burst ? 1.0F : ty / ey;
        pos[0] = (burst ? skyTarget[0] : a[1]) + (x * c + z * s) * flat;
        pos[1] = (burst ? skyTarget[1] : a[2]) + y * up;
        pos[2] = (burst ? skyTarget[2] : a[3]) + (z * c - x * s) * flat;
        return turn;
    }

    /** The Ancient units: each one says which of its clips runs (AncientAnimated); a blow of a hand to hand unit is started by the swing. */
    private void animateAncient(T e, float limbSwing, float limbSwingAmount, float ageInTicks) {
        var unit = (com.solegendary.reignofnether.unit.interfaces.AncientAnimated) e;
        if (RoceBbRenderer.drawingPortrait) { play(unit.idleClip(), ageInTicks / 20.0F); return; }
        String act = unit.actClip();
        if (act != null) { play(act, (unit.actClipAge() + ageInTicks % 1.0F) / 20.0F); return; }
        if (clips.containsKey(unit.blowClip())) {
            String blow = unit.blowClip();
            float from = Math.max(0.0F, unit.blowImpact() - 0.25F), ticks = (len(blow) - from) * 20.0F;
            Float st = ATTACK_START.get(e);
            if (this.attackTime > 0.0F && (st == null || ageInTicks - st >= ticks || ageInTicks < st)) { ATTACK_START.put(e, ageInTicks); st = ageInTicks; }
            if (st != null && ageInTicks >= st && ageInTicks - st < ticks) { play(blow, from + (ageInTicks - st) / 20.0F); return; }
        }
        String stride = unit.runClip() != null && limbSwingAmount > 0.6F ? unit.runClip() : unit.moveClip();
        if (limbSwingAmount > 0.05F && clips.containsKey(stride)) play(stride, limbSwing / 9.4F * len(stride));
        else play(unit.idleClip(), ageInTicks / 20.0F);
    }

    /** the elite warships: separate attack clips against ships and buildings, and the clips of a mode (under water, acid) */
    private void animateElite(com.solegendary.reignofnether.roce.ShipPrototype ship, String prefix, float ageInTicks) {
        boolean moving = (ship.getX() - ship.xo) * (ship.getX() - ship.xo) + (ship.getZ() - ship.zo) * (ship.getZ() - ship.zo) > 1.0E-4;
        float since = (ageInTicks - ship.attackStart) / 20.0F, changed = (ageInTicks - ship.modeStart) / 20.0F;
        var weapon = ship.hull().weapon;
        boolean submarine = weapon == com.solegendary.reignofnether.roce.ShipPrototype.Weapon.SUBMARINE;
        boolean witch = weapon == com.solegendary.reignofnether.roce.ShipPrototype.Weapon.WITCH;
        boolean under = submarine && ship.isSubmerged(), acid = witch && ship.mode() == com.solegendary.reignofnether.roce.ShipPrototype.ACID;
        if (RoceBbRenderer.drawingPortrait) { play(prefix + "idle", ageInTicks / 20.0F); return; }
        String shift = submarine ? (ship.mode() == com.solegendary.reignofnether.roce.ShipPrototype.DIVING ? "dive"
                        : ship.mode() == com.solegendary.reignofnether.roce.ShipPrototype.SURFACING ? "surface" : null)
                : witch ? (acid ? "switch_to_acid" : "switch_to_magic") : null;
        String attack = switch (weapon) {
            case SUBMARINE -> ship.attackingBuilding ? "attack_cannon" : under ? "attack_mine_submerged" : "attack_mine";
            case FLAGSHIP -> ship.attackingBuilding ? "attack_structure" : "attack_ship";
            case WITCH -> acid && !ship.attackingBuilding ? "attack_acid" : "attack_magic";
            case CRUISER -> ship.attackingBuilding ? "fire_mortar" : "fire_volley";
            default -> ship.attackingBuilding ? "soul_catapult" : "birdshot";
        };
        String stride = weapon == com.solegendary.reignofnether.roce.ShipPrototype.Weapon.FLAGSHIP ? "row" : "sail";
        if (shift != null && changed >= 0 && changed < len(prefix + shift)) play(prefix + shift, changed);
        else if (since >= 0 && since < len(prefix + attack)) play(prefix + attack, since);
        else if (under) play(prefix + "submerged", ageInTicks / 20.0F);
        else if (moving) play(prefix + stride + (acid ? "_acid" : ""), ageInTicks / 20.0F);
        else play(prefix + "idle" + (acid ? "_acid" : ""), ageInTicks / 20.0F);
    }

    /** Clips from the old mod: WizardModel (idle / walk / attack / cast / death), BoomhandGunnerModel (idle / march / fire). */
    protected void animate(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (kind == Kind.ANCIENT) {
            animateAncient(e, limbSwing, limbSwingAmount, ageInTicks);
            return;
        }
        if (kind == Kind.PEASANT) {              // Ancient Peasant: one "work" clip for building, gathering and slaughtering
            if (RoceBbRenderer.drawingPortrait) { play("idle", ageInTicks / 20.0F); return; }
            float ticks = len("work") * 20.0F;       // "work" runs once: it is timed from the swing that starts it, not from the unit's age
            Float st = ATTACK_START.get(e);
            if ((this.attackTime > 0.0F || e.swinging) && (st == null || ageInTicks - st >= ticks || ageInTicks < st)) { ATTACK_START.put(e, ageInTicks); st = ageInTicks; }
            if (st != null && ageInTicks >= st && ageInTicks - st < ticks) play("work", (ageInTicks - st) / 20.0F);
            else if (limbSwingAmount > 0.05F) play("walk", limbSwing / 9.4F * len("walk"));
            else play("idle", ageInTicks / 20.0F);
            return;
        }
        if (kind == Kind.GUARD) {                // Nether Guard: a swing per blow, the frenzied one once it has built up
            var guard = (com.solegendary.reignofnether.unit.units.piglins.NetherGuardUnit) e;
            String prefix = "animation.nether.nether_guard.", swing = prefix + (guard.isFrenzied() ? "frenzy" : "attack");
            float since = (ageInTicks - guard.swingStart) / 20.0F;
            if (!RoceBbRenderer.drawingPortrait && since >= 0 && since < len(swing)) play(swing, since);
            else if (!RoceBbRenderer.drawingPortrait && limbSwingAmount > 0.05F) play(prefix + "walk", limbSwing / 9.4F * len(prefix + "walk"));
            else play(prefix + "idle", ageInTicks / 20.0F);
            return;
        }
        if (kind == Kind.GRAZER) {               // Dark Sheep: it stands, and now and then lowers its head to graze
            float t = ageInTicks / 20.0F + e.getId() * 2.7F;
            if (t % 9.0F < len("graze")) play("graze", t % 9.0F);
            else play("idle", t);
            return;
        }
        if (kind == Kind.CLIPS) {                // Steam Chariot, Piglin Mortar, Nether Golem, Mounted Catapult: the attack runs from the unit's synced tick counter
            var unit = (com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit) e;
            String blow = unit.isActMelee() ? "melee" : clips.containsKey("throw") ? "throw" : "attack";
            String stride = clips.containsKey("walk") ? "walk" : clips.containsKey("run") ? "run" : "move";
            if (RoceBbRenderer.drawingPortrait) play("idle", ageInTicks / 20.0F);
            else if (unit.getActAge() >= 0) play(blow, (unit.getActAge() + ageInTicks % 1.0F) / 20.0F);
            else if (limbSwingAmount > 0.05F) play(stride, limbSwing / 9.4F * len(stride));
            else play("idle", ageInTicks / 20.0F);
            return;
        }
        if (kind == Kind.SHIP) {                 // fleets: attack once per shot, sail while moving, idle otherwise
            var ship = (com.solegendary.reignofnether.roce.ShipPrototype) e;
            String prefix = ship.hull().clips;
            float since = (ageInTicks - ship.attackStart) / 20.0F;
            float landing = (ageInTicks - ship.unloadStart) / 20.0F;
            if (ship.hull().elite()) {
                animateElite(ship, prefix, ageInTicks);
                return;
            }
            if (!RoceBbRenderer.drawingPortrait && clips.containsKey(prefix + "unload") && landing >= 0 && landing < len(prefix + "unload")) play(prefix + "unload", landing);
            else if (!RoceBbRenderer.drawingPortrait && clips.containsKey(prefix + "attack") && since >= 0 && since < len(prefix + "attack")) play(prefix + "attack", since);
            else if (!RoceBbRenderer.drawingPortrait && (e.getX() - e.xo) * (e.getX() - e.xo) + (e.getZ() - e.zo) * (e.getZ() - e.zo) > 1.0E-4) play(prefix + "sail", ageInTicks / 20.0F);
            else if (clips.containsKey(prefix + "idle")) play(prefix + "idle", ageInTicks / 20.0F);
            else play(prefix + (e.level().getFluidState(e.blockPosition()).is(net.minecraft.tags.FluidTags.LAVA) ? "swim_lava" : "swim_water"), ageInTicks / 20.0F);   // the Lava Ghast
        } else if (kind == Kind.WIZARD) {
            if (e.deathTime > 0 && clips.containsKey("death")) play("death", e.deathTime / 20.0F * len("death"));
            else if (this.attackTime > 0.0F && clips.containsKey("attack")) play("attack", this.attackTime * len("attack"));
            else if (limbSwingAmount > 0.05F && clips.containsKey("walk")) play("walk", limbSwing / 9.4F * len("walk"));
            else if (limbSwingAmount > 0.05F && clips.containsKey("move")) play("move", limbSwing / 9.4F * len("move"));   // Nova Studio's Wizard V2 names the walk cycle "move"
            else if (e.isAggressive() && clips.containsKey("cast")) play("cast", (ageInTicks / 20.0F) % len("cast"));
            else if (clips.containsKey("idle")) play("idle", ageInTicks / 20.0F);
        } else if (kind == Kind.WAR_BEAR) {      // old mod WarBearModel (v904)
            // Nova Studio's War Bear V2 has only idle / move / attack, so every clip is looked up before it is used
            String swipe = clips.containsKey("paw_swipe") ? "paw_swipe" : "attack";
            String stride = clips.containsKey("walk") ? "walk" : "move";
            if (e.deathTime > 0 && clips.containsKey("death")) play("death", Math.min(len("death"), e.deathTime / 20.0F * len("death")));
            else if (this.attackTime > 0.0F && clips.containsKey(swipe)) play(swipe, this.attackTime * len(swipe));
            else if (e.hurtTime > 0 && e.hurtDuration > 0 && clips.containsKey("hit")) play("hit", (1.0F - e.hurtTime / (float) e.hurtDuration) * len("hit"));
            else if (limbSwingAmount > 0.45F && clips.containsKey("gallop")) play("gallop", limbSwing / 10.0F * len("gallop"));
            else if (limbSwingAmount > 0.05F && clips.containsKey(stride)) play(stride, limbSwing / (stride.equals("walk") ? 14.0F : 12.0F) * len(stride));
            else if (e.isAggressive() && clips.containsKey("stand_roar")) play("stand_roar", (ageInTicks / 20.0F) % len("stand_roar"));
            else if (clips.containsKey("idle")) play("idle", (ageInTicks / 20.0F) % len("idle"));
        } else if (kind == Kind.CATAPULT) {      // old mod MountedCatapultModel (v939): attack clip runs once from the throw
            if (e instanceof com.solegendary.reignofnether.unit.units.villagers.BombardCannonUnit gb && gb.getGreatboltAge() >= 0 && clips.containsKey("greatbolt")) {
                play("greatbolt", (gb.getGreatboltAge() + ageInTicks % 1.0F) / 20.0F);   // Cannon (Villager) Greatbolt: 1.2 s, runs from the synced tick counter
                return;
            }
            float atkLen = len("attack");
            Float st = ATTACK_START.get(e);
            if (this.attackTime > 0.0F && (st == null || ageInTicks - st >= atkLen * 20.0F || ageInTicks < st)) { ATTACK_START.put(e, ageInTicks); st = ageInTicks; }
            if (st != null && ageInTicks >= st && ageInTicks - st < atkLen * 20.0F) play("attack", (ageInTicks - st) / 20.0F);
            else if (limbSwingAmount > 0.05F) play("move", limbSwing / 9.4F * len("move"));
            else play("idle", (ageInTicks / 20.0F) % len("idle"));
        } else if (kind == Kind.TANK) {          // Steam Tank (Ironvale V2): attack_air while the flak guns fire, attack once per melee blow, move / idle otherwise
            // the wheels and rods follow the ground whatever the hull does, and keep their angle when it halts (playing "move" and "idle" in turn made them jump back at every stop)
            overClip = clips.get("move");
            overlayTime = (limbSwing / LIMB_PER_WHEEL_TURN * overClip.len) % overClip.len;
            overlayBones = WHEEL_BONES;
            if (RoceBbRenderer.drawingPortrait) { play("idle", (ageInTicks / 20.0F) % len("idle")); return; }
            boolean flak = e instanceof com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit t0 && t0.getAirAge() >= 0;
            aimFlak(e, flak, ageInTicks);
            if (e instanceof com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit st && flak && clips.containsKey("attack_air")) {
                play("attack_air", (st.getAirAge() + ageInTicks % 1.0F) / 20.0F);
                return;
            }
            float atkLen = len("attack");
            Float st2 = ATTACK_START.get(e);
            if (this.attackTime > 0.0F && (st2 == null || ageInTicks - st2 >= atkLen * 20.0F || ageInTicks < st2)) { ATTACK_START.put(e, ageInTicks); st2 = ageInTicks; }
            if (st2 != null && ageInTicks >= st2 && ageInTicks - st2 < atkLen * 20.0F) play("attack", (ageInTicks - st2) / 20.0F);
            else {                               // idle breathing always; driving fades in a slow rocking of the hull and drags the steam backwards
                float going = Math.min(1.0F, limbSwingAmount / 0.2F);
                play("idle", (ageInTicks / 20.0F) % len("idle"));
                turn("hull", 0.9F * going * (float) Math.sin(limbSwing / LIMB_PER_WHEEL_TURN * 4.0 * Math.PI), 0, 0);
                steamDrag = 1.1F * going;
            }
        } else if (kind == Kind.VANGUARD) {      // Steam Vanguard: attack once per blow, move / idle otherwise; Shield Stance lays the raised shield of "guard" over them
            float atkLen = len("attack");
            Float st = ATTACK_START.get(e);
            if (this.attackTime > 0.0F && (st == null || ageInTicks - st >= atkLen * 20.0F || ageInTicks < st)) { ATTACK_START.put(e, ageInTicks); st = ageInTicks; }
            boolean attacking = st != null && ageInTicks >= st && ageInTicks - st < atkLen * 20.0F;
            if (attacking) play("attack", (ageInTicks - st) / 20.0F);
            else if (limbSwingAmount > 0.05F) play("move", limbSwing / 9.4F * len("move"));
            else play("idle", ageInTicks / 20.0F);
            if (e instanceof com.solegendary.reignofnether.unit.interfaces.ShieldStanceUnit s && s.isHoldingUpShield()) {
                Float up = SHIELD_START.get(e);
                if (up == null || ageInTicks < up) { SHIELD_START.put(e, ageInTicks); up = ageInTicks; }
                overClip = clips.get("guard");
                overlayTime = Math.min(GUARD_UP, (ageInTicks - up) / 20.0F);
                overlayBones = attacking ? SHIELD_BONES : GUARD_BONES;
            } else SHIELD_START.remove(e);
        } else if (kind == Kind.HEAVY) {         // Chainhook Brute, Abomination: one full-body clip at a time, attack before walk / idle
            // the damage falls when the blow starts, so the clip starts with the weapon already raised (its impact is then about 0.35 s away)
            if (e instanceof com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit b && b.isHooking() && e.deathTime == 0) { playHook(b, ageInTicks - e.tickCount); return; }
            if (!auraBones.isEmpty()) {          // the poison ring runs beside whatever the body does
                hideAura = e.deathTime > 0 || RoceBbRenderer.drawingPortrait;
                overClip = clips.get("poison_aura");
                overlayTime = (ageInTicks / 20.0F) % overClip.len;
                overlayBones = auraBones;
            }
            boolean twice = e instanceof com.solegendary.reignofnether.unit.units.monsters.AbominationUnit a && a.isDoubleChopping();
            String blow = twice ? "double_chop" : "attack";
            float from = twice ? 0.45F : clips.containsKey("double_chop") ? 0.4F : 0.3F, ticks = (len(blow) - from) * 20.0F;
            Float st = ATTACK_START.get(e);
            if (this.attackTime > 0.0F && (st == null || ageInTicks - st >= ticks || ageInTicks < st)) { ATTACK_START.put(e, ageInTicks); st = ageInTicks; }
            if (st != null && ageInTicks >= st && ageInTicks - st < ticks) play(blow, from + (ageInTicks - st) / 20.0F);
            else if (limbSwingAmount > 0.05F) play("walk", limbSwing / 9.4F * len("walk"));
            else play("idle", ageInTicks / 20.0F);
        } else if (kind == Kind.ACID) {          // Acid Thrower: "fire" runs once from the throw (30 ticks), "travel" while driving
            float atkLen = len("fire");
            Float st = ATTACK_START.get(e);
            if (this.attackTime > 0.0F && (st == null || ageInTicks - st >= atkLen * 20.0F || ageInTicks < st)) { ATTACK_START.put(e, ageInTicks); st = ageInTicks; }
            if (st != null && ageInTicks >= st && ageInTicks - st < atkLen * 20.0F) play("fire", (ageInTicks - st) / 20.0F);
            else if (limbSwingAmount > 0.05F) play("travel", limbSwing / 12.0F * len("travel"));
        } else if (kind == Kind.CREATURE) {      // old mod creature models (Bonecrack Crawler, Flittermass Swarm, Stray Goat): death / attack / walk / idle when the file has them
            if (e.deathTime > 0 && clips.containsKey("death")) play("death", e.deathTime / 20.0F * len("death"));
            else if (this.attackTime > 0.0F && clips.containsKey("attack")) play("attack", this.attackTime * len("attack"));
            else if (limbSwingAmount > 0.05F && clips.containsKey("walk")) play("walk", limbSwing / 12.0F * len("walk"));
            else if (limbSwingAmount > 0.05F && clips.containsKey("move")) play("move", limbSwing / 12.0F * len("move"));   // Nova Studio files (Bonecrack Crawler, Flittermass Swarm) name the walk cycle "move"
            else if (clips.containsKey("idle")) play("idle", (ageInTicks / 20.0F) % len("idle"));
        } else if (kind == Kind.TUSKER) {        // old mod GildedTuskerModel (v797)
            if (this.attackTime > 0.0F) play("loose", this.attackTime * len("loose"));
            else if (limbSwingAmount > 0.05F) play("roll_out", limbSwing / 6.0F * len("roll_out"));
            else if (e.isAggressive()) play("aim", (ageInTicks / 20.0F) % len("aim"));
            else play("loaded_idle", (ageInTicks / 20.0F) % len("loaded_idle"));
        } else if (kind == Kind.WAGON) {         // old mod Grave Hauler (Corpse Wagon): fire / roll / idle clips of the bbmodel
            if (limbSwingAmount > 0.05F && clips.containsKey("travel")) play("travel", limbSwing / 12.0F * len("travel"));   // War Wagon
            else if (this.attackTime > 0.0F && clips.containsKey("fire")) play("fire", this.attackTime * len("fire"));
            else if (limbSwingAmount > 0.05F && clips.containsKey("roll")) play("roll", limbSwing / 12.0F * len("roll"));
            else if (clips.containsKey("idle")) play("idle", (ageInTicks / 20.0F) % len("idle"));
        } else if (kind == Kind.TARKAN) {        // Piglin Tarkan (Blockbench model by the user): torch_strike on every swing, gallop while moving, rest pose when standing
            if (this.attackTime > 0.0F && clips.containsKey("torch_strike")) play("torch_strike", this.attackTime * len("torch_strike"));
            else if (limbSwingAmount > 0.05F && clips.containsKey("gallop")) play("gallop", limbSwing / 8.0F * len("gallop"));
        } else if (kind == Kind.GYRO) {          // Steam Gyro: the rotor ("propeller", pivot above the cabin) spins about the vertical axis
            turn("propeller", 0.0F, ageInTicks * 40.0F, 0.0F);
        } else if (kind == Kind.AIRSHIP) {       // Nomad Airship: the propeller spins about the fore-aft axis
            turn("propeller", 0.0F, 0.0F, ageInTicks * 40.0F);
        } else if (kind == Kind.PROP) {          // Healing Ward / Scout Eye: their single clip loops
            for (String k : clips.keySet()) { play(k, (ageInTicks / 20.0F) % len(k)); break; }
        } else if (kind == Kind.DOCTOR) {        // Piglin Doctor: "place_ward" runs once while planting, "walk" while moving; the stone axe (left arm) swings when attacking
            boolean placing = e instanceof com.solegendary.reignofnether.unit.units.piglins.PiglinDoctorUnit d && d.isPlacing();
            Float st = ATTACK_START.get(e);
            if (placing) {
                if (st == null || ageInTicks < st) { ATTACK_START.put(e, ageInTicks); st = ageInTicks; }
                play("place_ward", Math.min(len("place_ward"), (ageInTicks - st) / 20.0F));
            } else {
                if (st != null) ATTACK_START.remove(e);
                if (limbSwingAmount > 0.05F) play("walk", limbSwing / 12.0F * len("walk"));
            }
            if (this.attackTime > 0.0F && !placing) turn("left_arm", 110.0F * (float) Math.sin(this.attackTime * Math.PI), 0.0F, 0.0F);
        } else if (kind == Kind.STATIC) {        // Lava Tank: no clips in the file
            return;
        } else {
            if (this.attackTime > 0.0F && clips.containsKey("fire")) play("fire", this.attackTime * len("fire"));
            else if (this.attackTime > 0.0F && clips.containsKey("attack")) play("attack", this.attackTime * len("attack"));   // Nova Studio's Boomhand Gunner V3: idle / move / attack
            else if (limbSwingAmount > 0.05F && clips.containsKey("march")) play("march", limbSwing / 12.0F * len("march"));
            else if (limbSwingAmount > 0.05F && clips.containsKey("move")) play("move", limbSwing / 12.0F * len("move"));
            else if (clips.containsKey("idle")) play("idle", ageInTicks / 20.0F);
        }
    }

    /** The clip throws the hook 4.5 blocks far and reels it in to 1.75; the chain and the effects are stretched to where the hooked unit really is. */
    private void playHook(com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit b, float partial) {
        float age = b.getHookAge() + partial;
        var hooked = b.getHooked();
        if (hooked != null) {
            var d = hooked.getPosition(partial).subtract(b.getPosition(partial));
            b.drawnHookDistance = (float) Math.hypot(d.x, d.z) / com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit.MODEL_SCALE;
        }
        boolean missed = b.hasHookMissed();
        play(missed ? "hook_cast" : "hook_pull", age / 20.0F);
        float u = Math.max(0.0F, Math.min(1.0F, (age - 20.0F) / 12.0F));
        float drawn = missed ? 4.5F : 4.5F - 2.75F * u * u * (3.0F - 2.0F * u);
        Track hook = clip.tracks[index.get("meat_hook")];
        float out = hook == null ? 0.0F : -sample(hook.pos, time, 0.0F)[2];
        float share = age < 18.0F || missed ? Math.min(1.0F, out / (missed ? 23.0F : 27.0F)) : Math.max(0.0F, Math.min(1.0F, (36.0F - age) / 4.0F));
        hookFx = (b.drawnHookDistance - drawn) * 16.0F;
        hookReach = Math.max(-out, hookFx * share);
    }

    @Override
    public final void setupAnim(T e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        for (float[] x : extra) { x[0] = 0; x[1] = 0; x[2] = 0; }
        clip = null;
        overClip = null;
        hookReach = 0;
        hookFx = 0;
        hideAura = false;
        steamDrag = 0;
        skyTarget = null;
        animate(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }

    private static float[] sample(float[][] rows, float t, float def) {
        if (rows == null || rows.length == 0) return new float[]{def, def, def};
        if (t <= rows[0][0]) return new float[]{rows[0][1], rows[0][2], rows[0][3]};
        for (int i = 1; i < rows.length; i++) {
            if (t <= rows[i][0]) {
                float[] a = rows[i - 1], b = rows[i];
                float f = (t - a[0]) / Math.max(1.0E-6F, b[0] - a[0]);
                return new float[]{a[1] + (b[1] - a[1]) * f, a[2] + (b[2] - a[2]) * f, a[3] + (b[3] - a[3]) * f};
            }
        }
        float[] l = rows[rows.length - 1];
        return new float[]{l[1], l[2], l[3]};
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        Matrix4f pose = ps.last().pose();
        Matrix3f nrm = ps.last().normal();
        Vector3f v = new Vector3f();
        Vector3f nv = new Vector3f();
        Matrix4f local = new Matrix4f();
        for (int i = 0; i < names.length; i++) {
            boolean over = overClip != null && overlayBones.contains(names[i]);
            Clip c0 = over ? overClip : clip;
            float time = over ? overlayTime : this.time;
            Track t = c0 == null ? null : c0.tracks[i];
            float[] rot = t == null ? new float[]{0, 0, 0} : sample(t.rot, time, 0.0F);
            float[] pos = t == null ? new float[]{0, 0, 0} : sample(t.pos, time, 0.0F);
            float[] scl = t == null || t.scl == null ? new float[]{1, 1, 1} : sample(t.scl, time, 1.0F);
            if (hookFx != 0) {
                if (names[i].equals("meat_hook")) pos[2] -= hookReach;
                else if (names[i].equals("chain")) scl[2] += hookReach / CHAIN_LENGTH;
                else if (names[i].startsWith("strike_") || names[i].startsWith("skid_") || names[i].startsWith("reel_")) pos[2] -= hookFx;
            }
            if (steamDrag != 0 && names[i].startsWith("steam_")) pos[2] += Math.max(0.0F, pos[1] - 28.2F) * steamDrag;
            float skyTurn = skyTarget != null && names[i].startsWith("sky_") && scl[0] > 0.0F ? aimSky(names[i], pos) : 0.0F;
            float[] o = pivot[i];
            Matrix4f m = world[i].identity();
            if (parent[i] >= 0) m.set(world[parent[i]]);
            m.translate(o[0] + pos[0], o[1] + pos[1], o[2] + pos[2]).rotateY(skyTurn)
                    .rotateZ((float) Math.toRadians(rest[i][2] + rot[2] + extra[i][2]))
                    .rotateY((float) Math.toRadians(rest[i][1] + rot[1] + extra[i][1]))
                    .rotateX((float) Math.toRadians(rest[i][0] + rot[0] + extra[i][0]))
                    .scale(scl[0], scl[1], scl[2])
                    .translate(-o[0], -o[1], -o[2]);
            if (hideAura && auraBones.contains(names[i])) continue;
            float[] q = quads[i];
            // one matrix per bone, and the all-at-once vertex call that vanilla cubes use: the step-by-step
            // calls made and threw away two objects for every corner, the largest cost of a big battle
            local.set(pose).translate(0.0F, 1.5F, 0.0F).scale(1.0F / 16.0F, -1.0F / 16.0F, 1.0F / 16.0F).mul(m);
            for (int k = 0; k + 22 < q.length; k += 23) {
                nv.set(q[k + 20], q[k + 21], q[k + 22]);
                m.transformDirection(nv);
                // Hidden FX and loads can have zero scale, including from a parent.
                if (nv.lengthSquared() == 0.0F) continue;
                nv.normalize();
                nv.y = -nv.y;
                nrm.transform(nv);
                for (int c = 0; c < 4; c++) {
                    int p = k + c * 5;
                    local.transformPosition(v.set(q[p], q[p + 1], q[p + 2]));
                    vc.vertex(v.x, v.y, v.z, r, g, b, a, q[p + 3] / texW, q[p + 4] / texH,
                            overlay, light, nv.x, nv.y, nv.z);
                }
            }
        }
    }
}

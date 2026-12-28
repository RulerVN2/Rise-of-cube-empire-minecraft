package com.aoe2mod.ability;

import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * v815: RoN unit abilities as buttons on the HUD, with RoN's autocast toggle where RoN has one (right click on the button).
 * Cooldowns, range and effects are RoN's (ability/abilities/*.java); a research gates the ability like RoN hides the button.
 * Per-unit state lives in the entity's persistent NBT and is mirrored to clients in one synced string (see {@link #encode}).
 */
public final class UnitAbilities {
    private UnitAbilities() {}

    public enum Target { NONE, POINT }

    /**
     * @param mode      abilities sharing a mode group are exclusive toggles (RoN SetFangsLine / SetFangsCircle); "" = a normal ability
     * @param toggle    an on/off state instead of a cast (RoN ToggleShield)
     */
    public record Ab(String id, Set<String> units, @Nullable String tech, int cd, Target target, double range,
                     boolean canAuto, boolean autoDefault, Item icon, String mode, boolean toggle) {
        public boolean forUnit(String unitId) { return units.contains(unitId); }
    }

    private static final Set<String> BLOODLUST_UNITS = Set.of("piglin_brute", "piglin_headhunter", "hoglin", "marauder");

    public static final List<Ab> ALL = List.of(
            new Ab("fangs_line", Set.of("evoker"), null, 0, Target.NONE, 0, false, false, Items.STICK, "fangs", false),
            new Ab("fangs_circle", Set.of("evoker"), null, 0, Target.NONE, 0, false, false, Items.HEART_OF_THE_SEA, "fangs", false),
            new Ab("summon_vexes", Set.of("evoker"), "evoker_vexes", 60 * 20, Target.NONE, 0, true, false, Items.TOTEM_OF_UNDYING, "", false),
            new Ab("bloodlust", BLOODLUST_UNITS, "bloodlust", 100, Target.NONE, 0, false, false, Items.REDSTONE, "", false),
            new Ab("shield", Set.of("piglin_brute"), "brute_shields", 0, Target.NONE, 0, false, false, Items.SHIELD, "", true),
            new Ab("wither_cloud", Set.of("wither_skeleton"), "wither_clouds", 50 * 20, Target.NONE, 0, false, false, Items.WITHER_ROSE, "", false),
            new Ab("firewall", Set.of("blaze"), "blaze_firewall", 20 * 20, Target.POINT, 15, false, false, Items.FIRE_CHARGE, "", false),
            new Ab("potion_heal", Set.of("witch"), "healing_potions", 12 * 20, Target.POINT, 8, true, true, Items.SPLASH_POTION, "", false),
            new Ab("potion_water", Set.of("witch"), "water_potions", 8 * 20, Target.POINT, 8, true, true, Items.WATER_BUCKET, "", false),
            new Ab("potion_regen", Set.of("witch"), null, 10 * 20, Target.POINT, 8, true, true, Items.GLISTERING_MELON_SLICE, "", false),
            new Ab("potion_harm", Set.of("witch"), null, 10 * 20, Target.POINT, 8, true, true, Items.LINGERING_POTION, "", false),
            new Ab("powder_burst", Set.of("boomhand_gunner"), null, 22 * 20, Target.NONE, 0, true, true, Items.GUNPOWDER, "", false),
            new Ab("scream", Set.of("bonecrack_crawler"), null, 25 * 20, Target.NONE, 0, true, true, Items.SCULK_SHRIEKER, "", false),
            new Ab("bat_swarm", Set.of("flittermass_swarm"), null, 30 * 20, Target.POINT, 12, true, true, Items.BAT_SPAWN_EGG, "", false),
            new Ab("spin_webs", Set.of("spider", "cave_spider"), "spider_webs", 30 * 20, Target.POINT, 8, true, false, Items.COBWEB, "", false),
            // RoN MountSpider / MountHoglin / MountRavager: one click, the soldier finds the nearest free mount of the same owner within 30 blocks, walks there and climbs on
            new Ab("roar", Set.of("ravager"), null, 20 * 20, Target.NONE, 0, false, false, Items.GOAT_HORN, "", false),      // v909 RoN Roar
            new Ab("siege_mode", Set.of("ravager"), null, 0, Target.NONE, 0, false, false, Items.CROSSBOW, "", true),      // v910 RoN Siege Mode (needs a Pillager rider)
            new Ab("mount_spider", Set.of("skeleton_archer", "stray"), "spider_jockeys", 0, Target.NONE, 0, false, false, Items.SPIDER_EYE, "", false),
            new Ab("mount_hoglin", Set.of("piglin_headhunter"), "hoglin_cavalry", 0, Target.NONE, 0, false, false, Items.SADDLE, "", false),
            new Ab("mount_ravager", Set.of("pillager", "evoker"), "ravager_cavalry", 0, Target.NONE, 0, false, false, Items.RAVAGER_SPAWN_EGG, "", false));

    public static final int SCREAM_RANGE = 7, POWDER_BURST_RADIUS = 4, BAT_SWARM_RADIUS = 4, BAT_SWARM_SECONDS = 8;
    public static final int VEXES = 3, VEX_SECONDS = 30, VEX_RANGE = 20, WITHER_CLOUD_SECONDS = 15, WEB_SECONDS = 6, BLOODLUST_SECONDS = 10;
    public static final double SHIELD_SPEED = 0.5D, SHIELD_RESIST = 0.66D, BLOODLUST_ATTACK_SPEED = 1.6D;

    @Nullable
    public static Ab byId(String id) {
        for (Ab a : ALL) if (a.id.equals(id)) return a;
        return null;
    }

    public static List<Ab> of(String unitId) {
        List<Ab> out = new ArrayList<>();
        for (Ab a : ALL) if (a.forUnit(unitId)) out.add(a);
        return out;
    }

    /** Ability shown for this unit: its research done (RoN hides the button until then). */
    public static boolean available(Ab a, Set<String> techs) { return a.tech == null || techs.contains(a.tech); }

    // ------------------------------------------------------------------ state (server: persistent NBT)
    private static CompoundTag tag(AoeUnitEntity u) {
        CompoundTag p = u.getPersistentData();
        if (!p.contains("aoe2_ab")) p.put("aoe2_ab", new CompoundTag());
        return p.getCompound("aoe2_ab");
    }

    public static long cdUntil(AoeUnitEntity u, String id) { return tag(u).getLong("cd_" + id); }
    public static boolean ready(AoeUnitEntity u, String id) { return u.level().getGameTime() >= cdUntil(u, id); }

    public static void startCd(AoeUnitEntity u, Ab a) {
        int cd = a.cd;
        if (u.getUnit().tags.contains("mage") && (u.ownerHasTech("vigor") || u.ownerHasTech("arcane_focus"))) cd = (int) (cd * 0.75D);        // RoN Vigor shortens spell cooldowns
        tag(u).putLong("cd_" + a.id, u.level().getGameTime() + cd);
        sync(u);
    }

    public static boolean auto(AoeUnitEntity u, String id) {
        Ab a = byId(id);
        CompoundTag t = tag(u);
        return a != null && a.canAuto && (t.contains("auto_" + id) ? t.getBoolean("auto_" + id) : a.autoDefault);
    }

    public static String mode(AoeUnitEntity u, String group, String def) {
        String m = tag(u).getString("mode_" + group);
        return m.isEmpty() ? def : m;
    }

    public static boolean on(AoeUnitEntity u, String id) { return tag(u).getBoolean("on_" + id); }

    /** Mirror for clients: "id:cdUntil:auto:on;..." plus the active mode ids. */
    public static String encode(AoeUnitEntity u) {
        StringBuilder sb = new StringBuilder();
        for (Ab a : of(u.getUnit().id)) {
            boolean active = !a.mode.isEmpty() ? mode(u, a.mode, a.mode.equals("fangs") ? "fangs_line" : "").equals(a.id) : a.toggle && on(u, a.id);
            sb.append(a.id).append(':').append(cdUntil(u, a.id)).append(':').append(auto(u, a.id) ? 1 : 0).append(':').append(active ? 1 : 0).append(';');
        }
        return sb.toString();
    }

    public static void sync(AoeUnitEntity u) { u.setAbilitySync(encode(u)); }

    // ------------------------------------------------------------------ use
    /** Player pressed the button (pos = target point for POINT abilities). Returns true if something happened. */
    public static boolean use(AoeUnitEntity u, String id, @Nullable BlockPos pos, boolean toggleAuto) {
        Ab a = byId(id);
        if (a == null || !a.forUnit(u.getUnit().id) || !(u.level() instanceof ServerLevel sl) || !u.isAlive() || u.getOwnerUUID().isEmpty()) return false;
        if (!available(a, com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).techs(u.getOwnerUUID().get()))) return false;
        if (toggleAuto) {
            if (!a.canAuto) return false;
            tag(u).putBoolean("auto_" + id, !auto(u, id));
            sync(u);
            return true;
        }
        if (!a.mode.isEmpty()) { tag(u).putString("mode_" + a.mode, id); sync(u); return true; }
        if (id.equals("siege_mode")) {                                                  // v910: Ravager Siege Mode: only with a Pillager rider
            boolean ok = u.toggleSiege();
            if (!ok) u.getOwnerUUID().map(o -> sl.getServer().getPlayerList().getPlayer(o)).ifPresent(pl -> pl.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.aoe2.siege.needpillager"), true));
            return ok;
        }
        if (a.toggle) { setShield(u, !on(u, id)); return true; }
        if (!ready(u, id)) return false;
        Vec3 at = pos == null ? null : Vec3.atBottomCenterOf(pos);
        if (a.target == Target.POINT) {
            if (at == null) return false;
            if (u.distanceToSqr(at) > (a.range + 1.0D) * (a.range + 1.0D)) return false;
        }
        boolean done = cast(u, sl, a, at);
        if (done) startCd(u, a);
        return done;
    }

    private static boolean cast(AoeUnitEntity u, ServerLevel sl, Ab a, @Nullable Vec3 at) {
        switch (a.id) {
            case "summon_vexes" -> { summonVexes(u, sl); return true; }
            case "bloodlust" -> {
                float cost = bloodlustCost(u);
                if (u.getHealth() <= cost) return false;
                u.hurt(sl.damageSources().magic(), cost);
                u.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, BLOODLUST_SECONDS * 20, 0));                   // RoN Bloodlust: +20% speed
                u.addEffect(new MobEffectInstance(MobEffects.REGENERATION, (int) (cost * 20 * 2.5F) + 40, 0));               // and regenerates the health it cost
                u.getPersistentData().putLong("aoe2_bloodlust", sl.getGameTime() + BLOODLUST_SECONDS * 20L);                 // +60% attack speed (melee / ranged goals)
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.ANGRY_VILLAGER, u.getX(), u.getY() + 1.2D, u.getZ(), 6, 0.4D, 0.4D, 0.4D, 0.0D);
                u.playSound(SoundEvents.PIGLIN_ANGRY, 1.0F, 0.8F);
                return true;
            }
            case "wither_cloud" -> { u.getPersistentData().putInt("aoe2_wither_cloud", WITHER_CLOUD_SECONDS * 20); return true; }
            case "firewall" -> { firewall(u, sl, at); return true; }
            case "potion_heal" -> { com.aoe2mod.game.WitchPotions.throwManual(u, com.aoe2mod.game.WitchPotions.Kind.HEAL, at); return true; }
            case "potion_water" -> { com.aoe2mod.game.WitchPotions.throwManual(u, com.aoe2mod.game.WitchPotions.Kind.WATER, at); return true; }
            case "potion_regen" -> { com.aoe2mod.game.WitchPotions.throwManual(u, com.aoe2mod.game.WitchPotions.Kind.REGEN, at); return true; }
            case "potion_harm" -> { com.aoe2mod.game.WitchPotions.throwManual(u, com.aoe2mod.game.WitchPotions.Kind.HARM, at); return true; }
            case "spin_webs" -> { webs(u, sl, BlockPos.containing(at)); return true; }
            case "mount_spider", "mount_hoglin", "mount_ravager" -> {
                if (u.autoMount(AoeUnitEntity.MOUNT_SEARCH_RANGE, false)) return true;
                u.getOwnerUUID().map(o -> sl.getServer().getPlayerList().getPlayer(o)).ifPresent(pl ->
                        pl.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.aoe2.mount.nofound"), true));
                return false;
            }
            case "powder_burst" -> { powderBurst(u, sl); return true; }
            case "scream" -> { scream(u, sl); return true; }
            case "roar" -> { roar(u, sl); return true; }
            case "bat_swarm" -> { batSwarm(u, sl, at); return true; }
            default -> { return false; }
        }
    }

    /** RoN health cost 12 / 18 (hoglin) / 24 (marauder) out of RoN health; kept as the same share of this mod's health. */
    public static float bloodlustCost(AoeUnitEntity u) {
        String id = u.getUnit().id;
        double share = id.equals("marauder") ? 24.0D / 80.0D : id.equals("hoglin") ? 18.0D / 75.0D : id.equals("piglin_brute") ? 12.0D / 60.0D : 12.0D / 40.0D;
        return (float) Math.max(1.0D, Math.round(u.getMaxHealth() * share));
    }

    public static boolean bloodlusting(LivingEntity e) { return e.getPersistentData().getLong("aoe2_bloodlust") > e.level().getGameTime(); }

    private static final java.util.UUID SHIELD_SLOW = java.util.UUID.fromString("5c7a2e00-aaaa-4c10-9e11-000000000815");

    /** RoN ToggleShield: shield raised = half speed, projectiles deal 66% less. */
    public static void setOn(AoeUnitEntity u, String id, boolean on) { tag(u).putBoolean("on_" + id, on); sync(u); }

    public static void setShield(AoeUnitEntity u, boolean up) {
        tag(u).putBoolean("on_shield", up);
        var spd = u.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (spd != null) {
            spd.removeModifier(SHIELD_SLOW);
            if (up) spd.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(SHIELD_SLOW, "aoe2_shield", -SHIELD_SPEED,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        u.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, up ? new net.minecraft.world.item.ItemStack(Items.SHIELD) : net.minecraft.world.item.ItemStack.EMPTY);
        sync(u);
    }

    public static void summonVexes(AoeUnitEntity u, ServerLevel sl) {
        for (int k = 0; k < VEXES; k++) {
            net.minecraft.world.entity.monster.Vex v = net.minecraft.world.entity.EntityType.VEX.create(sl);
            if (v == null) break;
            v.moveTo(u.getX() + (k - 1), u.getY() + 1.0D, u.getZ(), u.getYRot(), 0F);
            v.setOwner(u);
            v.setBoundOrigin(u.blockPosition());
            v.setLimitedLife(VEX_SECONDS * 20);
            sl.addFreshEntity(v);
        }
        u.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.0F, 1.0F);
    }

    /** RoN FirewallShot: a blaze fireball that leaves a line of fire behind it (here: fire along the ground from the blaze to the point, up to 15 blocks). */
    private static void firewall(AoeUnitEntity u, ServerLevel sl, Vec3 at) {
        Vec3 from = u.position();
        Vec3 d = at.subtract(from).multiply(1, 0, 1);
        double len = Math.min(15.0D, d.length());
        if (len < 0.5D) return;
        d = d.normalize();
        for (double s = 2.0D; s <= len; s += 1.0D) {
            BlockPos col = BlockPos.containing(from.x + d.x * s, from.y, from.z + d.z * s);
            int y = sl.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, col.getX(), col.getZ());
            BlockPos p = new BlockPos(col.getX(), y, col.getZ());
            if (sl.isEmptyBlock(p) && Blocks.FIRE.defaultBlockState().canSurvive(sl, p)) sl.setBlock(p, Blocks.FIRE.defaultBlockState(), 3);
        }
        u.playSound(SoundEvents.BLAZE_SHOOT, 3.0F, 1.0F);
    }


    private static boolean foe(AoeUnitEntity u, ServerLevel sl, LivingEntity e) {
        return e.isAlive() && e != u && com.aoe2mod.building.BuildingDefense.isFoe(sl.getServer(), u.getOwnerUUID().orElse(null), e);
    }

    /** v820 Boomhand Gunner: Powder Burst, a point-blank ring blast: every enemy within 4 blocks takes 8 damage, is thrown back and burns 4 seconds. */
    private static void powderBurst(AoeUnitEntity u, ServerLevel sl) {
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, u.getBoundingBox().inflate(POWDER_BURST_RADIUS), x -> foe(u, sl, x))) {
            e.hurt(sl.damageSources().mobAttack(u), 8.0F);
            e.setSecondsOnFire(4);
            Vec3 away = e.position().subtract(u.position()).multiply(1.0D, 0.0D, 1.0D);
            if (away.lengthSqr() > 1.0E-4D) { Vec3 k = away.normalize().scale(0.9D); e.push(k.x, 0.35D, k.z); e.hurtMarked = true; }
        }
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION, u.getX(), u.getY() + 0.8D, u.getZ(), 2, 0.6D, 0.2D, 0.6D, 0.0D);
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, u.getX(), u.getY() + 0.5D, u.getZ(), 30, 1.6D, 0.3D, 1.6D, 0.05D);
        u.playSound(SoundEvents.GENERIC_EXPLODE, 1.0F, 1.3F);
    }

    public static final int ROAR_RANGE = 5, ROAR_SLOW_SECONDS = 10;
    public static final float ROAR_DAMAGE = 4.0F, ROAR_BUILDING_DAMAGE = 8.0F;
    public static final double ROAR_KNOCKBACK = 1.6D;

    /** v909 RoN Roar: every enemy within 5 blocks takes damage, is thrown back hard and slowed (Slowness II, 10 s); enemy buildings in range are damaged too. */
    private static void roar(AoeUnitEntity u, ServerLevel sl) {
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, u.getBoundingBox().inflate(ROAR_RANGE), x -> foe(u, sl, x) && x.distanceTo(u) <= ROAR_RANGE + 1.0F)) {
            e.hurt(sl.damageSources().mobAttack(u), ROAR_DAMAGE);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ROAR_SLOW_SECONDS * 20, 1));
            Vec3 away = e.position().subtract(u.position()).multiply(1.0D, 0.0D, 1.0D);
            double resist = e.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE);
            if (away.lengthSqr() > 1.0E-4D) { Vec3 k = away.normalize().scale(ROAR_KNOCKBACK * Math.max(0.0D, 1.0D - resist)); e.push(k.x, 0.2D, k.z); e.hurtMarked = true; }
        }
        com.aoe2mod.building.BuildingHealth.damageAt(sl, u.position(), ROAR_RANGE, ROAR_BUILDING_DAMAGE, u.getOwnerUUID().orElse(null));
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, u.getX(), u.getY() + 1.0D, u.getZ(), 40, 1.5D, 0.5D, 1.5D, 0.1D);
        u.playSound(SoundEvents.RAVAGER_ROAR, 1.5F, 1.0F);
        u.playSound(SoundEvents.GENERIC_EXPLODE, 0.8F, 1.0F);
    }

    /** v818 Bonecrack Crawler: a scream that slows (Slowness II) and weakens every enemy within 7 blocks for 5 seconds. */
    private static void scream(AoeUnitEntity u, ServerLevel sl) {
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, u.getBoundingBox().inflate(SCREAM_RANGE), x -> foe(u, sl, x))) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
        }
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SONIC_BOOM, u.getX(), u.getY() + 1.0D, u.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        u.playSound(SoundEvents.ENDERMAN_SCREAM, 1.5F, 0.6F);
    }

    /** v818 Flittermass Swarm: its bats rush the point; enemies within 4 blocks get Wither and Slowness for 8 seconds. */
    private static void batSwarm(AoeUnitEntity u, ServerLevel sl, Vec3 at) {
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(BAT_SWARM_RADIUS), x -> foe(u, sl, x))) {
            e.addEffect(new MobEffectInstance(MobEffects.WITHER, BAT_SWARM_SECONDS * 20, 0));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, BAT_SWARM_SECONDS * 20, 0));
        }
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, at.x, at.y + 1.0D, at.z, 60, BAT_SWARM_RADIUS * 0.5D, 0.8D, BAT_SWARM_RADIUS * 0.5D, 0.02D);
        u.playSound(SoundEvents.BAT_TAKEOFF, 1.5F, 0.7F);
    }

    /** Ticks since this ability was last cast (from the synced state string), or -1 if it never was / is unknown; the client uses it to play the cast animation. */
    public static long castAge(String sync, String id, long now) {
        Ab a = byId(id);
        if (a == null || sync == null) return -1;
        for (String part : sync.split(";")) {
            String[] f = part.split(":");
            if (f.length >= 2 && f[0].equals(id)) {
                try { long until = Long.parseLong(f[1]); return until > 0 && now >= until - a.cd ? now - (until - a.cd) : -1; } catch (NumberFormatException ex) { return -1; }
            }
        }
        return -1;
    }

    /** RoN SpinWebs: cobwebs around the point for 6 seconds. */
    private static void webs(AoeUnitEntity u, ServerLevel sl, BlockPos c) {
        List<BlockPos> placed = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            if (Math.abs(dx) + Math.abs(dz) == 2 && sl.random.nextBoolean()) continue;
            int y = sl.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, c.getX() + dx, c.getZ() + dz);
            BlockPos p = new BlockPos(c.getX() + dx, y, c.getZ() + dz);
            if (sl.isEmptyBlock(p)) { sl.setBlock(p, Blocks.COBWEB.defaultBlockState(), 3); placed.add(p); }
        }
        u.playSound(SoundEvents.SPIDER_AMBIENT, 1.0F, 0.6F);
        com.aoe2mod.ability.TempBlocks.add(sl, placed, Blocks.COBWEB, WEB_SECONDS * 20);
    }

    // ------------------------------------------------------------------ per-tick (server)
    public static void tick(AoeUnitEntity u) {
        if (!(u.level() instanceof ServerLevel sl)) return;
        if (u.tickCount == 5) { if (on(u, "shield")) setShield(u, true); else sync(u); }
        int cloud = u.getPersistentData().getInt("aoe2_wither_cloud");
        if (cloud > 0) {                                                                                  // RoN WitherCloud: clouds of wither II + weakness every second
            if (cloud % 20 == 0) {
                for (var eff : new MobEffectInstance[]{new MobEffectInstance(MobEffects.WITHER, 40, 1), new MobEffectInstance(MobEffects.WEAKNESS, 40, 0)}) {
                    AreaEffectCloud c = new AreaEffectCloud(sl, u.getX(), u.getY(), u.getZ());
                    c.setOwner(u);
                    c.setRadius(4.0F);
                    c.setRadiusOnUse(0);
                    c.setDurationOnUse(0);
                    c.setDuration(40);
                    c.setRadiusPerTick(-c.getRadius() / 40.0F);
                    c.addEffect(eff);
                    sl.addFreshEntity(c);
                }
            }
            u.getPersistentData().putInt("aoe2_wither_cloud", cloud - 1);
        }
        if (u.tickCount % 4 != 0 || u.getOwnerUUID().isEmpty()) return;
        if (u.getUnit().id.equals("evoker") && auto(u, "summon_vexes") && ready(u, "summon_vexes") && u.ownerHasTech("evoker_vexes")) {
            boolean enemy = !sl.getEntitiesOfClass(LivingEntity.class, new AABB(u.blockPosition()).inflate(VEX_RANGE), e -> e.isAlive() && e != u
                    && com.aoe2mod.building.BuildingDefense.isFoe(sl.getServer(), u.getOwnerUUID().orElse(null), e)).isEmpty();
            if (enemy) { summonVexes(u, sl); startCd(u, byId("summon_vexes")); }
        }
        String uid = u.getUnit().id;
        if (uid.equals("boomhand_gunner") && auto(u, "powder_burst") && ready(u, "powder_burst")) {
            int close = sl.getEntitiesOfClass(LivingEntity.class, u.getBoundingBox().inflate(POWDER_BURST_RADIUS - 0.5D), x -> foe(u, sl, x)).size();
            if (close >= 2 || (close >= 1 && u.getHealth() < u.getMaxHealth() * 0.5F)) { powderBurst(u, sl); startCd(u, byId("powder_burst")); }
        }
        if (uid.equals("bonecrack_crawler") && auto(u, "scream") && ready(u, "scream")) {
            LivingEntity t = u.getTarget();
            if (t != null && t.isAlive() && u.distanceToSqr(t) <= 25.0D) { scream(u, sl); startCd(u, byId("scream")); }
        }
        if (uid.equals("flittermass_swarm") && auto(u, "bat_swarm") && ready(u, "bat_swarm")) {
            LivingEntity t = u.getTarget();
            if (t != null && t.isAlive() && u.distanceToSqr(t) <= 144.0D) { batSwarm(u, sl, t.position()); startCd(u, byId("bat_swarm")); }
        }
        if (auto(u, "spin_webs") && ready(u, "spin_webs") && u.ownerHasTech("spider_webs") && byId("spin_webs").forUnit(u.getUnit().id)) {
            LivingEntity t = u.getTarget();
            if (t != null && t.isAlive() && u.distanceToSqr(t) <= 64.0D) { webs(u, sl, t.blockPosition()); startCd(u, byId("spin_webs")); }
        }
    }
}

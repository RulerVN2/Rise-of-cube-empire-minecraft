package com.aoe2mod.game;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * v591: the Witch behaves like Reign of Nether: throws potions on its own, no more gold draining.
 * Lingering Harming: a damage-over-time pool on enemies, thrown at the current target.
 * Healing: a big instant heal for badly hurt allies around the one hit.
 * Lingering Regeneration: a heal-over-time pool when several allies are hurt together.
 * Self-used (RoN autocast style), own cooldowns. No water potion (RoN) yet. Temporary numbers, NOT balanced.
 */
public final class WitchPotions {
    private WitchPotions() {}

    /** v804 (RoN numbers): throw range 8; pool radius 3, 5 s (10 s after "Extended Lingering Potions"); healing / water potion radius 4; cooldowns 10 / 10 / 12 / 8 s. */
    public static final double RANGE = 8.0D, RADIUS = 3.0D, SPLASH_RADIUS = 4.0D;
    public static final int HARM_CD = 200, REGEN_CD = 200, HEAL_CD = 240, WATER_CD = 160, POOL_TICKS = 100, POOL_TICKS_LONG = 200, FLIGHT = 20;
    /** Instant Damage II in the pool: 6 health per second (vanilla applies 50% each time); Instant Health II: 8; Regeneration II: ~2.4 health per second. */
    public static final float HARM_DPS = 6.0F, HEAL_AMOUNT = 8.0F;
    public static final int REGEN_TICKS = 60;

    /** A Witch's cooldown state and existing pools (server only, not saved). */
    public static final class State {
        int harm, heal, regen, water;
        final List<Pending> pending = new ArrayList<>();
        final List<Pool> pools = new ArrayList<>();
    }

    private record Pending(Kind kind, Vec3 pos, int delay) {}
    private static final class Pool {
        final Kind kind; final Vec3 pos; int left;
        Pool(Kind k, Vec3 p, int l) { kind = k; pos = p; left = l; }
    }
    public enum Kind { HARM, HEAL, REGEN, WATER }

    private static boolean isWitchUnit(AoeUnitEntity w) { return w.getUnit().tags.contains("witch"); }

    private static boolean ally(AoeUnitEntity w, LivingEntity e) {
        if (e == w) return true;
        if (e instanceof Player p) return w.getOwnerUUID().filter(p.getUUID()::equals).isPresent() || w.isAlliedTo(p);
        if (e instanceof AoeUnitEntity u) return w.isAlliedTo(u) || u.getOwnerUUID().isPresent() && u.getOwnerUUID().equals(w.getOwnerUUID());
        if (e instanceof VillagerUnit v) return v.getOwnerUUID().isPresent() && v.getOwnerUUID().equals(w.getOwnerUUID());
        return false;
    }

    private static boolean enemy(AoeUnitEntity w, LivingEntity e) {
        return e.isAlive() && (e instanceof AoeUnitEntity || e instanceof VillagerUnit || e instanceof Player) && !ally(w, e) && w.canAttack(e);
    }

    /** Undead mobs (Zombie, Skeleton...) are healed by harming potions: Witches don't throw at them (like RoN). */
    private static boolean undead(LivingEntity e) { return e.getMobType() == net.minecraft.world.entity.MobType.UNDEAD; }

    private static java.util.Set<String> techs(AoeUnitEntity w, ServerLevel sl) {
        return w.getOwnerUUID().map(o -> com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).techs(o)).orElse(java.util.Set.of());
    }

    private static boolean hurtLow(LivingEntity e, double frac) { return e.isAlive() && e.getHealth() < e.getMaxHealth() * frac; }

    /** Called every server tick of a Witch. */
    public static void tick(AoeUnitEntity w, State st) {
        if (!(w.level() instanceof ServerLevel sl) || !isWitchUnit(w)) return;
        if (st.harm > 0) st.harm--;
        if (st.heal > 0) st.heal--;
        if (st.regen > 0) st.regen--;
        if (st.water > 0) st.water--;
        // potion in flight: on arrival becomes a pool / heal
        for (int i = st.pending.size() - 1; i >= 0; i--) {
            Pending p = st.pending.get(i);
            if (p.delay > 1) { st.pending.set(i, new Pending(p.kind, p.pos, p.delay - 1)); continue; }
            st.pending.remove(i);
            land(w, sl, st, p);
        }
        // existing pool: acts once a second
        for (int i = st.pools.size() - 1; i >= 0; i--) {
            Pool pool = st.pools.get(i);
            if (--pool.left <= 0) { st.pools.remove(i); continue; }
            if (pool.left % 10 == 0) sl.sendParticles(pool.kind == Kind.HARM ? ParticleTypes.WITCH : ParticleTypes.HAPPY_VILLAGER,
                    pool.pos.x, pool.pos.y + 0.2D, pool.pos.z, 4, RADIUS * 0.4D, 0.1D, RADIUS * 0.4D, 0.0D);
            if (pool.left % 20 != 0) continue;
            AABB box = new AABB(pool.pos, pool.pos).inflate(RADIUS, 1.5D, RADIUS);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, x -> x.isAlive())) {
                if (pool.kind == Kind.HARM && enemy(w, e) && !undead(e)) { e.invulnerableTime = 0; e.hurt(sl.damageSources().indirectMagic(w, w), HARM_DPS); }
                else if (pool.kind == Kind.REGEN && ally(w, e)) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, REGEN_TICKS, 1));
            }
        }
        if (w.tickCount % 10 != 0 || w.getOwnerUUID().isEmpty()) return;
        // decide to throw
        List<LivingEntity> near = sl.getEntitiesOfClass(LivingEntity.class, w.getBoundingBox().inflate(RANGE),
                e -> e.isAlive() && (e instanceof AoeUnitEntity || e instanceof VillagerUnit || e instanceof Player));
        java.util.Set<String> have = techs(w, sl);
        if (com.aoe2mod.ability.UnitAbilities.ready(w, "potion_water") && com.aoe2mod.ability.UnitAbilities.auto(w, "potion_water") && have.contains("water_potions")) {                          // Water Potion (needs research): put out burning allies
            LivingEntity burning = near.stream().filter(e -> ally(w, e) && e.isOnFire())
                    .min(Comparator.comparingDouble(e -> e.getHealth() / e.getMaxHealth())).orElse(null);
            if (burning != null) { throwAt(w, sl, st, Kind.WATER, burning.position()); com.aoe2mod.ability.UnitAbilities.startCd(w, com.aoe2mod.ability.UnitAbilities.byId("potion_water")); return; }
        }
        if (com.aoe2mod.ability.UnitAbilities.ready(w, "potion_heal") && com.aoe2mod.ability.UnitAbilities.auto(w, "potion_heal") && have.contains("healing_potions")) {                         // Healing Potion (needs research)
            LivingEntity patient = near.stream().filter(e -> ally(w, e) && hurtLow(e, 0.6D))
                    .min(Comparator.comparingDouble(e -> e.getHealth() / e.getMaxHealth())).orElse(null);
            if (patient != null) { throwAt(w, sl, st, Kind.HEAL, patient.position()); com.aoe2mod.ability.UnitAbilities.startCd(w, com.aoe2mod.ability.UnitAbilities.byId("potion_heal")); return; }
        }
        if (com.aoe2mod.ability.UnitAbilities.ready(w, "potion_regen") && com.aoe2mod.ability.UnitAbilities.auto(w, "potion_regen")) {
            for (LivingEntity a : near) {
                if (!ally(w, a) || !hurtLow(a, 0.9D)) continue;
                long cluster = near.stream().filter(e -> ally(w, e) && hurtLow(e, 0.9D) && e.distanceToSqr(a) <= RADIUS * RADIUS).count();
                if (cluster >= 3) { throwAt(w, sl, st, Kind.REGEN, a.position()); com.aoe2mod.ability.UnitAbilities.startCd(w, com.aoe2mod.ability.UnitAbilities.byId("potion_regen")); return; }
            }
        }
        if (com.aoe2mod.ability.UnitAbilities.ready(w, "potion_harm") && com.aoe2mod.ability.UnitAbilities.auto(w, "potion_harm")) {
            LivingEntity t = w.getTarget();
            if (t != null && enemy(w, t) && !undead(t) && w.distanceToSqr(t) <= RANGE * RANGE) { throwAt(w, sl, st, Kind.HARM, t.position()); com.aoe2mod.ability.UnitAbilities.startCd(w, com.aoe2mod.ability.UnitAbilities.byId("potion_harm")); }
        }
    }

    /** v815: thrown from the ability button (RoN ThrowXPotion), the cooldown is handled by UnitAbilities. */
    public static void throwManual(AoeUnitEntity w, Kind kind, Vec3 target) {
        if (!(w.level() instanceof ServerLevel sl) || target == null) return;
        throwAt(w, sl, w.witchState(), kind, target);
    }

    private static void throwAt(AoeUnitEntity w, ServerLevel sl, State st, Kind kind, Vec3 target) {
        // a real bottle (water, no effect) only for the arc and break particles; effects computed below
        ThrownPotion shot = new ThrownPotion(sl, w);
        ItemStack bottle = PotionUtils.setPotion(new ItemStack(kind == Kind.HEAL || kind == Kind.WATER ? Items.SPLASH_POTION : Items.LINGERING_POTION), Potions.WATER);
        bottle.getOrCreateTag().putInt("CustomPotionColor", kind == Kind.HARM ? 0x5B2A86 : kind == Kind.HEAL ? 0xF82423 : kind == Kind.WATER ? 0x385DC6 : 0xCD5CAB);      // v686: colour by potion type (poison purple, healing red, regeneration pink), no longer all water bottles
        shot.setItem(bottle);
        Vec3 d = target.subtract(w.getEyePosition()).multiply(1, 0, 1).scale(0.05D).add(0, 0.5D, 0);
        shot.setDeltaMovement(d);
        sl.addFreshEntity(shot);
        sl.playSound(null, w.getX(), w.getY(), w.getZ(), SoundEvents.WITCH_THROW, SoundSource.HOSTILE, 1.0F, 0.8F + w.getRandom().nextFloat() * 0.4F);
        st.pending.add(new Pending(kind, target, FLIGHT));
    }

    private static void land(AoeUnitEntity w, ServerLevel sl, State st, Pending p) {
        if (p.kind == Kind.HEAL) {
            sl.sendParticles(ParticleTypes.HEART, p.pos.x, p.pos.y + 1.0D, p.pos.z, 6, RADIUS * 0.3D, 0.4D, RADIUS * 0.3D, 0.0D);
            sl.playSound(null, p.pos.x, p.pos.y, p.pos.z, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, 1.1F);
            AABB box = new AABB(p.pos, p.pos).inflate(SPLASH_RADIUS, 2.0D, SPLASH_RADIUS);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, x -> x.isAlive()))
                if (ally(w, e) && !undead(e)) e.heal(HEAL_AMOUNT * (float) Math.max(0.0D, 1.0D - Math.sqrt(e.distanceToSqr(p.pos)) / SPLASH_RADIUS));   // vanilla: weaker farther from the centre
        } else if (p.kind == Kind.WATER) {
            sl.sendParticles(ParticleTypes.SPLASH, p.pos.x, p.pos.y + 0.5D, p.pos.z, 20, SPLASH_RADIUS * 0.3D, 0.3D, SPLASH_RADIUS * 0.3D, 0.0D);
            sl.playSound(null, p.pos.x, p.pos.y, p.pos.z, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, 1.0F);
            AABB box = new AABB(p.pos, p.pos).inflate(SPLASH_RADIUS, 2.0D, SPLASH_RADIUS);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, x -> x.isAlive() && x.isOnFire())) e.clearFire();   // like RoN: extinguish
        } else {
            sl.playSound(null, p.pos.x, p.pos.y, p.pos.z, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, 0.9F);
            st.pools.add(new Pool(p.kind, p.pos, techs(w, sl).contains("lingering_potions") ? POOL_TICKS_LONG : POOL_TICKS));
        }
    }
}

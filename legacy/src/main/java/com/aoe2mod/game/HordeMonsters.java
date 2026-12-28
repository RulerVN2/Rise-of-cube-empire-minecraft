package com.aoe2mod.game;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * The Horde's tamed beast mechanics (temporary numbers, NOT balanced through real play):
 *  - A dying Slime splits into 3 small Slimes (no housing) of the same owner.
 *  - Cave Spider: each hit poisons for {@link #POISON_TICKS} ticks (CombatEvents).
 *  - Creeper: with enemies / enemy buildings near, lights a {@link #FUSE} tick (1.5 s) fuse then explodes: a siege hit of
 *    {@link #BLAST_DAMAGE} on enemy soldiers within {@link #BLAST_RADIUS} blocks (falling off) and {@link #BLAST_BUILDING} on enemy buildings; the Creeper dies.
 */
public final class HordeMonsters {
    private HordeMonsters() {}

    public static final int POISON_TICKS = 60, FUSE = 30, SPLIT = 3;
    public static final float BLAST_DAMAGE = 16.0F, BLAST_RADIUS = 3.5F, BLAST_BUILDING = 70.0F;
    /** Cave Spider poison: level II (1 damage every ~0.6 s) for 3 s ~ 5 damage per new bite. */
    public static final int POISON_LEVEL = 1;

    /** v733: Slimes NO longer split on death (RoN blocks death splitting); small Slimes are flung off when hit, see AoeUnitEntity.hurt. */
    public static void onDeath(AoeUnitEntity u) {
        if (!(u.level() instanceof ServerLevel sl) || !u.getUnit().id.equals("slime")) return;
        sl.sendParticles(ParticleTypes.ITEM_SLIME, u.getX(), u.getY() + 0.5D, u.getZ(), 16, 0.4D, 0.3D, 0.4D, 0.05D);
    }

    /** A size 1 Slime (unit slime_small, no housing) of the same owner, around the parent (RoN spawnTinySlime). */
    public static void spawnTiny(ServerLevel sl, AoeUnitEntity u, int i, int n) {
        UUID owner = u.getOwnerUUID().orElse(null);
        AoeUnitEntity s = com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.SLIME_SMALL).get().create(sl);
        if (s == null) return;
        double a = i * Math.PI * 2.0D / Math.max(1, n), r = u.getBbWidth() * 0.5D + 0.3D;
        s.moveTo(u.getX() + Math.cos(a) * r, u.getY() + 0.5D, u.getZ() + Math.sin(a) * r, u.getYRot(), 0.0F);
        s.finalizeSpawn(sl, sl.getCurrentDifficultyAt(u.blockPosition()), net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED, null, null);
        if (owner != null) s.adoptScenario(owner, com.aoe2mod.civ.Owners.civ(sl.getServer(), owner), colorOf(u, owner));
        s.setStance(u.getStance());
        s.setCommand(com.aoe2mod.unit.UnitCommand.IDLE);
        sl.addFreshEntity(s);
        s.setSlimeSize(1, true);
        sl.sendParticles(ParticleTypes.ITEM_SLIME, s.getX(), s.getY() + 0.3D, s.getZ(), 6, 0.2D, 0.2D, 0.2D, 0.05D);
    }

    private static com.aoe2mod.civ.PlayerColor colorOf(AoeUnitEntity u, UUID owner) {
        return com.aoe2mod.civ.Owners.color(u.getServer(), owner);
    }

    /** v657: self-detonate order from the Detonate button: light at once (following ticks count to {@link #FUSE} then explode). */
    public static boolean ignite(AoeUnitEntity u) {
        if (!u.getUnit().id.equals("creeper") || !(u.level() instanceof ServerLevel sl) || u.getFuse() > 0) return false;
        sl.playSound(null, u.blockPosition(), SoundEvents.CREEPER_PRIMED, SoundSource.HOSTILE, 1.0F, 0.6F);
        u.setFuse(1);
        u.getNavigation().stop();
        return true;
    }

    /** Every server tick of Horde beasts. */
    public static void tick(AoeUnitEntity u) {
        if (!u.getUnit().id.equals("creeper") || !(u.level() instanceof ServerLevel sl)) return;
        boolean near = false;
        LivingEntity t = u.getTarget();
        if (t != null && t.isAlive() && u.distanceToSqr(t) < 3.6D * 3.6D) near = true;      // v686: AI creepers stopped farther than 2.6 from the target so never exploded
        UUID owner = u.getOwnerUUID().orElse(null);
        if (!near && owner != null && sl.getGameTime() % 5 == 0) {
            for (OwnedBlockEntity be : AreaRegistry.all(sl)) {
                if (!BuildingHealth.isBuilding(be) || !BuildingHealth.isEnemy(sl, owner, be)) continue;
                if (BuildingHealth.distanceTo(be, u.position()) < 3.5D) { near = true; break; }
            }
        }
        int f = u.getFuse();
        if (near || f > 0) {                                              // once lit it can't be put out (like a Creeper)
            if (f == 0) sl.playSound(null, u.blockPosition(), SoundEvents.CREEPER_PRIMED, SoundSource.HOSTILE, 1.0F, 0.6F);
            u.setFuse(f + 1);
            u.getNavigation().stop();
            if (f + 1 >= FUSE) explode(sl, u, owner);
        }
    }

    private static void explode(ServerLevel sl, AoeUnitEntity u, UUID owner) {
        Vec3 c = u.position();
        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 0.5D, c.z, 1, 0, 0, 0, 0);
        sl.playSound(null, u.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 1.0F);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(u.blockPosition()).inflate(BLAST_RADIUS), x -> x != u && x.isAlive())) {
            if (!DiplomacyData.enemyOf(u, owner, e)) continue;                // doesn't blow up own / allied / neutral troops
            double d = e.position().distanceTo(c);
            if (d > BLAST_RADIUS) continue;
            e.invulnerableTime = 0;
            e.hurt(u.damageSources().mobAttack(u), (float) (BLAST_DAMAGE * (1.0D - 0.5D * d / BLAST_RADIUS)));
        }
        if (owner != null) for (OwnedBlockEntity be : AreaRegistry.all(sl)) {
            if (!BuildingHealth.isBuilding(be) || !BuildingHealth.isEnemy(sl, owner, be)) continue;
            if (BuildingHealth.distanceTo(be, c) <= BLAST_RADIUS) BuildingHealth.damage(sl, be, BLAST_BUILDING, owner, c);
        }
        u.setFuse(0);
        u.discard();                                                       // gone on explosion, no splitting / drops
    }
}

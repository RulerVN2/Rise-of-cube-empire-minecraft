package com.aoe2mod.entity.goal;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.SiegeBolt;
import com.aoe2mod.entity.SiegeBoulder;
import com.aoe2mod.unit.UnitCommand;
import com.aoe2mod.unit.UnitStance;
import com.aoe2mod.unit.UnitType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.UUID;

/**
 * Self-operating AI of siege weapons (no driver needed):
 *  - Battering Ram: only attacks enemy buildings; goes up to the wall and rams every `reloadTicks`.
 *  - Mangonel: lobs stones at enemy soldiers (wide blast) or buildings; has a minimum range, backs off when closed on.
 *  - Trebuchet: like the Mangonel but very long range, big minimum range, very strong against buildings, inaccurate against soldiers.
 *  - Oil Smithy (Britons, support): splashes oil over an area, no damage; oiled enemies take extra damage + fire from foot archers / Trebuchet (OilEvents). Doesn't attack buildings.
 *  - Scorpion: straight piercing bolts through several enemies, and (weakly) buildings.
 * Targets: soldiers set by targetSelector (getTarget), buildings by player order (siegeTarget) or nearest found when AGGRESSIVE.
 */
public class SiegeAttackGoal extends Goal {
    private static final double RAM_REACH = 1.9D;

    private final AoeUnitEntity unit;
    private final UnitType type;
    private final boolean ram;
    private final boolean artillery;
    private final boolean cannon;
    private final boolean oil;
    private final boolean trebuchet;
    private final boolean rocket;
    private final boolean fork;
    private int salvo;                    // Rocket Cart: rockets left in the current volley
    private int salvoGap;
    private Vec3 salvoAim = Vec3.ZERO;
    private Vec3 aimVel = Vec3.ZERO;      // velocity (blocks/tick) of the aimed living target, for leading
    private Vec3 salvoLead = Vec3.ZERO;   // lead offset computed for the current rocket volley
    private OwnedBlockEntity salvoBuilding;
    private OwnedBlockEntity building;
    private boolean ordered;              // v923: the building target came from a player order (siegeTarget); if that order is cancelled (Move / Stop / other) drop it too
    private int cooldown;
    private int forkHits;                 // Fork Cart: hits landed on the current building
    private OwnedBlockEntity forkTarget;
    private int forkImpact, forkLift;       // countdown until the blade hits / starts rising
    private boolean forkHeavy;
    private float forkBd;
    private Vec3 forkAim = Vec3.ZERO;
    private int scan;
    private int repath;
    private int fail;
    private int pause;

    public SiegeAttackGoal(AoeUnitEntity unit) {
        this.unit = unit;
        this.type = unit.getUnit();
        this.ram = type.tags.contains("siege_ram");
        this.artillery = type.tags.contains("siege_artillery");
        this.cannon = type.tags.contains("siege_cannon");
        this.oil = type.tags.contains("siege_oil");
        this.trebuchet = type.tags.contains("siege_trebuchet");
        this.rocket = type.tags.contains("siege_rocket");
        this.fork = type.tags.contains("siege_fork");
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** Siege Engineers (University): ranged siege +1 tile (≈3.4 blocks) and 20% more building damage. */
    private boolean engineers() {
        UUID o = owner();
        return o != null && unit.level() instanceof ServerLevel sl
                && com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).has(o, "removed_siege_engineers");
    }

    private float range() { return type.range() + (float) unit.getCivRange() + (!ram && engineers() ? 3.4F : 0F); }

    private LivingEntity living() {
        if (ram) return null;
        LivingEntity t = unit.getTarget();
        return t != null && t.isAlive() ? t : null;
    }

    private UUID owner() { return unit.getOwnerUUID().orElse(null); }

    /** v955 (RoN RangedAttackGroundGoal): "Attack on the ground" for siege: fires at the clicked point, stays firing until another order. */
    private boolean groundOrder() { return !ram && !fork && unit.groundTarget != null; }
    private int tooClose;

    /** Building target: the player's order first, then the current one, then find one (AGGRESSIVE, not MOVE). */
    private OwnedBlockEntity resolveBuilding() {
        if (!(unit.level() instanceof ServerLevel sl)) return null;
        UUID o = owner();
        if (o == null) return null;
        if (unit.getSiegeTarget() != null) {
            OwnedBlockEntity be = BuildingHealth.at(sl, unit.getSiegeTarget());
            if (be != null && BuildingHealth.isEnemy(sl, o, be)) { ordered = true; return building = be; }
            unit.setSiegeTarget(null);
            building = null;
        } else if (ordered) {                                  // RoN: a new order (move / stop) replaces the building attack at once, no finishing the old target
            ordered = false;
            building = null;
            salvo = 0;
        }
        if (unit.getCommand() == UnitCommand.MOVE) { building = null; return null; }      // has a move order: don't turn back to shoot self-found buildings
        if (building != null && (building.isRemoved() || !BuildingHealth.isBuilding(building) || !BuildingHealth.isEnemy(sl, o, building))) building = null;
        if (building != null) return building;
        if (pause > 0) { pause--; return null; }
        if (oil || unit.getStance() != UnitStance.AGGRESSIVE || unit.getCommand() == UnitCommand.MOVE) return null;
        if (++scan < 20) return null;
        scan = 0;
        return building = BuildingHealth.nearestEnemy(sl, o, unit.position(), ram ? 24.0D : Math.min(range(), 60.0D));
    }

    @Override
    public boolean canUse() {
        return groundOrder() || living() != null || resolveBuilding() != null;
    }

    @Override
    public boolean canContinueToUse() { return canUse(); }

    @Override
    public void start() { cooldown = 20; fail = 0; repath = 0; }

    @Override
    public void stop() {
        salvo = 0;
        forkHits = 0;
        forkTarget = null;
        unit.setAggressive(false);
        unit.getNavigation().stop();
        building = null;
    }

    @Override public boolean requiresUpdateEveryTick() { return true; }

    /** Fork Cart: the moment the blade hits the building: damage, rubble, dust ring, shake; then a countdown for the chain-raise sound. */
    private void forkStrike() {
        if (!(unit.level() instanceof ServerLevel sl)) return;
        OwnedBlockEntity be = forkTarget;
        if (be == null || be.isRemoved() || !BuildingHealth.isBuilding(be)) return;
        Vec3 a = forkAim;
        BuildingHealth.damage(sl, be, forkBd, owner(), unit.position());
        net.minecraft.core.particles.BlockParticleOption brick = new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState());
        sl.sendParticles(brick, a.x, a.y, a.z, forkHeavy ? 36 : 14, 0.5D, 0.6D, 0.5D, 0.1D);
        sl.sendParticles(ParticleTypes.CRIT, a.x, a.y, a.z, forkHeavy ? 12 : 5, 0.3D, 0.3D, 0.3D, 0.25D);           // sparks of iron on stone
        for (int k = 0; k < (forkHeavy ? 14 : 8); k++) {                                                              // dust ring spreading from the strike
            double ang = k * 2 * Math.PI / (forkHeavy ? 14 : 8);
            sl.sendParticles(ParticleTypes.CLOUD, a.x, unit.getY() + 0.15D, a.z, 0, Math.cos(ang), 0.04D, Math.sin(ang), forkHeavy ? 0.16D : 0.1D);
        }
        unit.playSound(SoundEvents.ANVIL_LAND, forkHeavy ? 1.0F : 0.7F, forkHeavy ? 0.5F : 0.7F + unit.getRandom().nextFloat() * 0.2F);
        sl.playSound(null, a.x, a.y, a.z, SoundEvents.STONE_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, forkHeavy ? 1.3F : 0.8F, forkHeavy ? 0.6F : 0.85F);
        if (forkHeavy) {
            sl.sendParticles(ParticleTypes.POOF, a.x, a.y, a.z, 8, 0.5D, 0.4D, 0.5D, 0.05D);
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, a.x, a.y, a.z, 6, 0.4D, 0.3D, 0.4D, 0.02D);
            sl.playSound(null, a.x, a.y, a.z, SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 1.4F);
        }
        forkLift = 3;
    }

    @Override
    public void tick() {
        if (fork) {
            if (forkImpact > 0 && --forkImpact == 0) forkStrike();
            if (forkLift > 0 && --forkLift == 0) unit.playSound(SoundEvents.CHAIN_PLACE, 0.8F, 0.7F);                // chain pulls the blade up
        }
        if (rocket && salvo > 0 && --salvoGap <= 0) { salvoGap = 2; salvo--; launchRocket(); }   // rocket volley: one every 2 ticks
        if (groundOrder()) {
            net.minecraft.core.BlockPos g = unit.groundTarget;
            Vec3 aim = new Vec3(g.getX() + 0.5D, g.getY() + 1.0D, g.getZ() + 0.5D);
            aimVel = Vec3.ZERO;
            unit.getLookControl().setLookAt(aim.x, unit.getEyeY(), aim.z, 30.0F, 30.0F);
            engage(aim, Math.sqrt(unit.distanceToSqr(aim.x, unit.getY(), aim.z)), aim, true, null);
            return;
        }
        LivingEntity t = living();
        if (t != null) {
            Vec3 aim = t.position().add(0.0D, t.getBbHeight() * 0.5D, 0.0D);
            aimVel = t.getDeltaMovement();
            engage(aim, unit.distanceTo(t), t.position(), unit.getSensing().hasLineOfSight(t), null);
            unit.getLookControl().setLookAt(t, 30.0F, 30.0F);
            return;
        }
        aimVel = Vec3.ZERO;
        OwnedBlockEntity be = resolveBuilding();
        if (be == null) return;
        Vec3 cp = BuildingHealth.closestPoint(be, unit.position());
        double d = BuildingHealth.distanceTo(be, unit.position());
        double aimY = Math.max(be.hitbox().minY + 0.8D, Math.min(cp.y + 0.0D, be.hitbox().maxY - 0.5D));
        Vec3 aim = new Vec3(cp.x, ram ? cp.y : Math.max(aimY, unit.getY() + 1.0D), cp.z);
        unit.getLookControl().setLookAt(cp.x, unit.getEyeY(), cp.z, 30.0F, 30.0F);
        engage(aim, d, cp, true, be);
    }

    /** Advance / back off to attack distance then strike. `dist` = distance to the target (or building edge), `goal` = approach point. */
    private void engage(Vec3 aim, double dist, Vec3 goal, boolean sees, OwnedBlockEntity be) {
        boolean hold = unit.getCommand() == UnitCommand.HOLD;
        double reach = ram ? RAM_REACH : range() * 0.92D;
        boolean inRange = dist <= reach && (ram || sees || artillery);
        if (!artillery && !ram && !sees) inRange = false;
        if (dist >= type.minReach) tooClose = 0;
        if (artillery && !unit.isShip() && dist < type.minReach && !hold && ++tooClose <= 80) {      // v955: back off at most ~4 s; if it can't (blocked) just fire instead of standing still                        // too close: back out of minimum range
            Vec3 away = unit.position().subtract(goal);
            away = away.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, 1.0D) : away.normalize();
            if (--repath <= 0) { repath = 10; unit.getNavigation().moveTo(unit.getX() + away.x * 6.0D, unit.getY(), unit.getZ() + away.z * 6.0D, 1.0D); }
            unit.setAggressive(false);
            return;
        }
        if (!inRange) {
            unit.setAggressive(false);
            if (hold) return;
            if (--repath <= 0) {
                repath = 10;
                Vec3 away = unit.position().subtract(goal);
                away = away.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, 1.0D) : away.normalize();
                Vec3 stand = be == null ? goal : goal.add(away.scale(ram ? 1.0D : Math.max(1.0D, reach * 0.7D)));
                if (unit.isShip()) {                                       // siege ship (v417): stands on the navigable water nearest the target, within range
                    BlockPos w = com.aoe2mod.entity.ShipWater.findNavigable(unit.level(), BlockPos.containing(goal), 28);
                    if (w == null) { unit.setSiegeTarget(null); building = null; pause = 100; return; }
                    stand = new Vec3(w.getX() + 0.5D, w.getY(), w.getZ() + 0.5D);
                }
                boolean ok = unit.getNavigation().moveTo(stand.x, stand.y, stand.z, 1.0D);
                fail = ok ? 0 : fail + 1;
                if (fail > 5 && be != null) {                              // can't reach the building: give up, rest a while then search again
                    unit.setSiegeTarget(null);
                    building = null;
                    pause = 100;
                    fail = 0;
                }
            }
            return;
        }
        unit.getNavigation().stop();
        if (trebuchet) {                                                     // the Trebuchet must set up (packed -> unpacked) before firing
            unit.requestUnpack();
            if (!unit.isUnpacked()) { unit.setAggressive(false); return; }
        }
        unit.setAggressive(true);
        if (--cooldown > 0) return;
        cooldown = Math.max(8, (int) Math.round(type.reloadTicks / (1.0D + unit.getCivRate() + (trebuchet && unit.ownerHasTech("kataparuto") ? 0.33D : 0.0D))));   // Kataparuto: Trebuchet fires 33% faster
        fire(aim, be);
    }

    /** One rocket of the volley: starts from a random tube on the rack, flies to the area around the target (spreading like a hive). */
    private void launchRocket() {
        if (!(unit.level() instanceof ServerLevel sl)) return;
        double yaw = Math.toRadians(unit.yBodyRot);
        Vec3 fwd = new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw));
        Vec3 side = new Vec3(Math.cos(yaw), 0.0D, Math.sin(yaw));
        double lx = (unit.getRandom().nextDouble() - 0.5D) * 1.3D, ly = 0.9D + unit.getRandom().nextDouble() * 0.9D;
        Vec3 muzzle = new Vec3(unit.getX(), unit.getY() + ly, unit.getZ()).add(fwd.scale(0.9D)).add(side.scale(lx));
        double acc = Math.min(0.9D, unit.getSmithAccuracy());                // Ballistics: tighter
        double sc = 1.15D * (1.0D - acc * 0.7D);                             // spread around the aim point (blocks): still a "hive" but tighter, hits more
        Vec3 a = salvoAim.add(salvoLead).add((unit.getRandom().nextDouble() - 0.5D) * sc * 2.0D, (unit.getRandom().nextDouble() - 0.5D) * 0.6D, (unit.getRandom().nextDouble() - 0.5D) * sc * 2.0D);
        double bd = type.buildingDamage * (1.0D + unit.getSmithProj() * 0.05D) * (engineers() ? 1.2D : 1.0D);
        double dmg = (type.projDamage + unit.getSmithProj()) * (unit.ownerHasTech("rocketry") ? 1.25D : 1.0D);       // Rocketry (Chinese): +25%
        SiegeBoulder r = new SiegeBoulder(sl, unit, (float) dmg, (float) bd, 1.5F, false).setRocket();
        r.setPos(muzzle.x, muzzle.y, muzzle.z);
        r.shoot(a.x - muzzle.x, a.y - muzzle.y, a.z - muzzle.z, type.projSpeed, 0.5F * (float) (1.0D - acc));
        sl.addFreshEntity(r);
        sl.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, 3, 0.08D, 0.08D, 0.08D, 0.02D);
        sl.sendParticles(ParticleTypes.SMOKE, muzzle.x - fwd.x * 0.3D, muzzle.y, muzzle.z - fwd.z * 0.3D, 3, 0.1D, 0.1D, 0.1D, 0.01D);
        unit.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.9F, 0.9F + unit.getRandom().nextFloat() * 0.4F);
        unit.swing(InteractionHand.MAIN_HAND, true);
    }

    private void fire(Vec3 aim, OwnedBlockEntity be) {
        if (!(unit.level() instanceof ServerLevel sl)) return;
        float bd = type.buildingDamage * (float) (1.0D + unit.getSmithProj() * 0.05D) * (engineers() ? 1.2F : 1.0F);
        if (ram) bd += unit.ramBonusDamage();                                 // Garrison: +10 per infantryman / villager inside
        if (ram) {                                                           // ramming: buildings only
            if (be != null) {
                if (fork) {                                                  // Fork Cart: after 3 hits on the same building, later hits are 12% stronger each (up to +96%)
                    if (forkTarget != be) { forkTarget = be; forkHits = 0; }
                    bd *= 1.0F + 0.12F * Math.min(8, forkHits / 3);
                    forkHits++;
                    forkHeavy = forkHits % 3 == 0;                           // 3rd hit: heavy slam, more rubble + dust
                    forkImpact = 3;                                          // the blade takes ~2.5 ticks to fall: delay damage + effects to match the animation
                    forkBd = bd;
                    forkAim = aim;
                    unit.swing(InteractionHand.MAIN_HAND, true);
                    unit.playSound(SoundEvents.CHAIN_BREAK, 0.9F, 0.6F);     // chain released: the blade falls
                    return;
                }
                unit.swing(InteractionHand.MAIN_HAND, true);
                unit.playSound(SoundEvents.ANVIL_LAND, 0.6F, 0.6F + unit.getRandom().nextFloat() * 0.3F);
                BuildingHealth.damage(sl, be, bd, owner(), unit.position());
            }
            return;
        }
        Vec3 muzzle = new Vec3(unit.getX(), unit.getY() + type.height * 0.75D, unit.getZ());
        unit.swing(InteractionHand.MAIN_HAND, true);
        if (artillery) {
            double jit = cannon ? 0.7D : oil ? 1.0D : (type.tags.contains("siege_trebuchet") ? 3.2D : 1.6D);
            Vec3 jitter = new Vec3((unit.getRandom().nextDouble() - 0.5D) * jit, 0.0D, (unit.getRandom().nextDouble() - 0.5D) * jit);
            Vec3 a = aim.add(jitter);
            Vec3 v = SiegeBoulder.solve(a.x - muzzle.x, a.y - muzzle.y, a.z - muzzle.z, cannon);
            float blast = type.blast * (type.tags.contains("siege_trebuchet") && unit.ownerHasTech("warwolf") ? 1.5F : 1.0F);   // Warwolf
            SiegeBoulder b = new SiegeBoulder(sl, unit, (float) type.projDamage + (float) unit.getSmithProj(), bd, blast, cannon);
            Vec3 dir = v.normalize();
            double out = cannon ? 2.2D : 0.0D;                                // cannonball leaves the muzzle
            b.setPos(muzzle.x + dir.x * out, muzzle.y + (cannon ? 0.1D : 0.0D), muzzle.z + dir.z * out);
            b.shoot(v.x, v.y, v.z, (float) v.length(), 0.0F);
            if (!cannon && !oil && unit.ownerHasTech("fire_pots")) b.ignite();      // Chemistry: the Mangonel line + Trebuchet throw flaming cobblestone
            if (type.tags.contains("siege_trebuchet")) b.setScale(3.8F);      // big Trebuchet shot + fire smoke trail to be visible
            if (oil) b.setOil();
            if (type.tags.contains("siege_corpse")) b.setCorpse();
            sl.addFreshEntity(b);
            if (oil) {
                sl.sendParticles(ParticleTypes.SQUID_INK, muzzle.x, muzzle.y, muzzle.z, 8, 0.2D, 0.2D, 0.2D, 0.03D);
                unit.playSound(SoundEvents.BUCKET_EMPTY_LAVA, 1.0F, 0.9F);
            } else if (cannon) {
                sl.sendParticles(ParticleTypes.LARGE_SMOKE, b.getX(), b.getY(), b.getZ(), 14, 0.15D, 0.15D, 0.15D, 0.03D);
                sl.sendParticles(ParticleTypes.FLAME, b.getX(), b.getY(), b.getZ(), 6, 0.1D, 0.1D, 0.1D, 0.05D);
                unit.playSound(SoundEvents.GENERIC_EXPLODE, 1.2F, 1.1F);
            } else {
                unit.playSound(SoundEvents.PISTON_EXTEND, 1.0F, 0.6F);
                boolean treb = type.tags.contains("siege_trebuchet");                 // arm springs up: dust at the machine's base
                for (int k = 0; k < (treb ? 16 : 10); k++) {
                    double ang = k * 2 * Math.PI / (treb ? 16 : 10);
                    sl.sendParticles(ParticleTypes.CLOUD, unit.getX() + Math.cos(ang) * 0.8D, unit.getY() + 0.1D, unit.getZ() + Math.sin(ang) * 0.8D, 0, Math.cos(ang), 0.05D, Math.sin(ang), treb ? 0.14D : 0.09D);
                }
                sl.sendParticles(ParticleTypes.POOF, muzzle.x, muzzle.y, muzzle.z, treb ? 8 : 4, 0.25D, 0.25D, 0.25D, 0.03D);
            }
        } else if (rocket) {                                                 // Rocket Cart: start a volley of 8 ("hive")
            salvo = 8;
            salvoGap = 0;
            salvoAim = aim;
            double flight = Math.sqrt(aim.distanceToSqr(muzzle)) / Math.max(0.3D, type.projSpeed) + 8.0D;     // flight time + half the volley (ticks)
            salvoLead = aimVel.scale(flight * (unit.getSmithAccuracy() > 0 ? 1.0D : 0.6D));                    // lead a running target: full with Ballistics, 60% without
            salvoLead = new Vec3(salvoLead.x, 0.0D, salvoLead.z);
            salvoBuilding = be;
            unit.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.4F, 0.7F);
        } else {
            SiegeBolt bolt = new SiegeBolt(sl, unit, (type.projDamage + unit.getSmithProj()) * (unit.ownerHasTech("rocketry") ? 1.25D : 1.0D), bd);   // Rocketry (Chinese): Scorpion +25%
            bolt.setPos(muzzle.x, muzzle.y, muzzle.z);
            double dx = aim.x - muzzle.x, dy = aim.y - muzzle.y, dz = aim.z - muzzle.z;
            double flat = Math.sqrt(dx * dx + dz * dz);
            bolt.shoot(dx, dy + flat * type.style.arc, dz, type.projSpeed, type.spread * (float) (1.0D - unit.getSmithAccuracy()));
            sl.addFreshEntity(bolt);
            unit.playSound(SoundEvents.CROSSBOW_SHOOT, 1.0F, 0.6F);
            Vec3 bd0 = new Vec3(dx, dy, dz).normalize();                          // Scorpion: string snap, glint + wind along the shot
            for (int k = 0; k < 6; k++)
                sl.sendParticles(ParticleTypes.CRIT, muzzle.x, muzzle.y, muzzle.z, 0, bd0.x + (unit.getRandom().nextDouble() - 0.5D) * 0.4D, bd0.y + (unit.getRandom().nextDouble() - 0.5D) * 0.4D, bd0.z + (unit.getRandom().nextDouble() - 0.5D) * 0.4D, 0.4D);
            sl.sendParticles(ParticleTypes.CLOUD, muzzle.x, muzzle.y, muzzle.z, 0, bd0.x, bd0.y, bd0.z, 0.12D);
        }
    }
}

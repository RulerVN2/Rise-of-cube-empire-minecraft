package com.aoe2mod.entity.goal;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.ThrownJavelin;
import com.aoe2mod.unit.UnitType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import com.aoe2mod.unit.UnitCommand;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Shoot arrows at the target without using ammo. Damage scaled by the held bow's factor
 * via CombatEvents.onArrowJoin (RangedBoost). Keep distance, back off when closed on.
 */
public class UnitRangedAttackGoal extends Goal {
    private final AoeUnitEntity unit;
    private final UnitType type;
    private int cooldown;
    private int seeTime;
    private int chaseRecalc;

    private boolean launcher() {
        return (type.style == UnitType.Style.BOW || type.style == UnitType.Style.LONGBOW || type.style == UnitType.Style.CROSSBOW)
                && (unit.getMainHandItem().getItem() instanceof net.minecraft.world.item.BowItem || unit.getMainHandItem().getItem() instanceof net.minecraft.world.item.CrossbowItem);
    }

    private boolean crossbow() { return unit.getMainHandItem().getItem() instanceof net.minecraft.world.item.CrossbowItem; }

    /** Tick (remaining cooldown) at which drawing / loading starts: bow 20 ticks like vanilla; crossbow loads 20 ticks and holds 6 ticks before firing. */
    private int lead() {
        int iv = Math.max(8, com.aoe2mod.unit.Balance.interval(type));
        return crossbow() ? Math.min(26, iv - 2) : Math.min(20, iv - 2);
    }

    private void releaseLauncher() {
        if (unit.isUsingItem()) unit.stopUsingItem();
        if (crossbow() && net.minecraft.world.item.CrossbowItem.isCharged(unit.getMainHandItem()))
            net.minecraft.world.item.CrossbowItem.setCharged(unit.getMainHandItem(), false);
    }

    public UnitRangedAttackGoal(AoeUnitEntity unit) {
        this.unit = unit;
        this.type = unit.getUnit();
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity t = unit.getTarget();
        return (t != null && t.isAlive()) || (unit.groundTarget != null && groundOk());
    }

    @Override public boolean canContinueToUse() { return canUse(); }
    @Override public void start() { unit.setAggressive(true); cooldown = 20; }

    @Override
    public void stop() {
        if (launcher()) releaseLauncher();
        unit.setAggressive(false);
        seeTime = 0;
        unit.getNavigation().stop();
    }

    @Override public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        LivingEntity target = unit.getTarget();
        if (target == null) { groundTick(); return; }
        if (unit.isStunned()) return;                                     // v904: stunned by a War Bear
        boolean shotgun = shotgun();
        float range = shotgun ? SHOTGUN_RANGE + (float) unit.getCivRange() : com.aoe2mod.unit.Balance.range(type) + (float) unit.getCivRange();
        if (type.id.equals("evoker") && com.aoe2mod.ability.UnitAbilities.mode(unit, "fangs", "fangs_line").equals("fangs_circle")) range = 3.0F;      // v815 RoN FANGS_RANGE_CIRCLE      // v414: range() = own range if any (ships), else by shot style
        boolean siege = unit.isSieging();
        if (siege) range *= 2.0F;                                                              // v910 RoN Siege Mode: double range
        double dist = unit.distanceToSqr(target);
        boolean sees = unit.getSensing().hasLineOfSight(target);
        seeTime = sees ? seeTime + 1 : 0;
        unit.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (launcher() && sees && !unit.isPassenger()) {                       // bow / crossbow: turn the whole body to the target so both arms aim straight (not head turned 75° with a still body)
            float want = (float) (net.minecraft.util.Mth.atan2(target.getZ() - unit.getZ(), target.getX() - unit.getX()) * (180.0D / Math.PI)) - 90.0F;
            float yaw = net.minecraft.util.Mth.approachDegrees(unit.getYRot(), want, 35.0F);
            unit.setYRot(yaw);
            unit.yBodyRot = yaw;
        }

        boolean hold = unit.getCommand() == UnitCommand.HOLD;
        if (!hold) {
            // v930 (like RoN UnitRangedAttackGoal): advance when farther than (range - 1) or target unseen, in range stand and shoot; no backing or strafing.
            // Repath every 5 ticks (RoN tickPathRecalcMax) instead of every tick so groups don't jitter.
            double stand = shotgun ? 5.0D : Math.max(2.0D, range - 1.0D);
            if (dist > stand * stand || !sees) {
                if (--chaseRecalc <= 0 || unit.getNavigation().isDone()) {
                    chaseRecalc = 5;
                    unit.getNavigation().moveTo(target, 1.0D);
                }
            } else {
                chaseRecalc = 0;
                unit.getNavigation().stop();
            }
        }

        boolean ready = sees && dist <= range * range && !(siege && dist < SIEGE_MIN_RANGE * SIEGE_MIN_RANGE);      // v910: minimum range 6 blocks in Siege Mode
        if (launcher()) {
            net.minecraft.world.item.ItemStack st = unit.getMainHandItem();
            boolean xb = crossbow();
            boolean loaded = xb && net.minecraft.world.item.CrossbowItem.isCharged(st);
            if (!ready) {
                if (unit.isUsingItem()) unit.stopUsingItem();                 // lost target midway: release the string (a loaded crossbow keeps it)
            } else if (!unit.isUsingItem() && !loaded && cooldown <= lead()) {
                if (cooldown < lead() - 2) cooldown = lead();                 // just entered range: still draw fully before firing
                unit.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);
            } else if (xb && unit.isUsingItem() && !loaded && unit.getTicksUsingItem() >= lead() - 6) {
                unit.stopUsingItem();                                         // crossbow: loaded -> show the bolt, hold the aim pose
                net.minecraft.world.item.CrossbowItem.setCharged(st, true);
            }
        }
        if (--cooldown <= 0 && ready) {
            if (launcher()) releaseLauncher();
            shoot(target);
            cooldown = Math.max(5, (int) Math.round(com.aoe2mod.unit.Balance.interval(type) / (1.0D + unit.getCivRate())
                    * (unit.getUnit().tags.contains("mage") && (unit.ownerHasTech("vigor") || unit.ownerHasTech("arcane_focus")) ? 0.75D : 1.0D)
                    / (com.aoe2mod.ability.UnitAbilities.bloodlusting(unit) ? com.aoe2mod.ability.UnitAbilities.BLOODLUST_ATTACK_SPEED : 1.0D)));      // v810 Vigor, v815 Bloodlust
        }
    }

    /** Only normal projectile styles can fire at the ground (not magic / spit / flamethrower / burst). */
    private boolean groundOk() {
        return !type.id.equals("evoker") && type.style != UnitType.Style.SPIT && type.style != UnitType.Style.MAGIC && !flame() && !shotgun();
    }

    /**
     * v932 (RoN RangedAttackGroundGoal): with a ground point set and no live target, advance into range and fire at it on the attack rhythm;
     * enemies come first (live targets take priority), then back to the ground. Other orders (move, attack, stop) clear the point in setCommand.
     */
    private void groundTick() {
        net.minecraft.core.BlockPos g = unit.groundTarget;
        if (g == null || unit.isStunned() || !groundOk()) return;
        Vec3 aim = Vec3.atCenterOf(g);
        unit.getLookControl().setLookAt(aim.x, aim.y, aim.z, 30.0F, 30.0F);
        float range = com.aoe2mod.unit.Balance.range(type) + (float) unit.getCivRange();
        double dist = Math.sqrt(unit.distanceToSqr(aim.x, aim.y, aim.z));
        if (dist > range - 1.0D) {
            if (unit.getCommand() != UnitCommand.HOLD && (--chaseRecalc <= 0 || unit.getNavigation().isDone())) {
                chaseRecalc = 5;
                unit.getNavigation().moveTo(aim.x, aim.y, aim.z, 1.0D);
            }
        } else {
            chaseRecalc = 0;
            unit.getNavigation().stop();
        }
        if (--cooldown <= 0 && dist <= range) {
            shootOne(null, aim, 0);
            cooldown = Math.max(5, (int) Math.round(com.aoe2mod.unit.Balance.interval(type) / (1.0D + unit.getCivRate())));
        }
    }

    private static final float SHOTGUN_RANGE = 10.0F;
    private static final float SIEGE_MIN_RANGE = 6.0F;

    private boolean shotgun() { return type.id.equals("huo_hu_gunner") || boom(); }

    private boolean boom() { return type.id.equals("boomhand_gunner"); }

    /** Huo Hu Gunner: a cone of 5 lead pellets; each pellet's damage falls with distance (near x1.7 -> far x0.35). */
    private void shootShotgun(LivingEntity target) {
        double d = Math.sqrt(unit.distanceToSqr(target));
        double mult = Math.max(0.35D, Math.min(1.7D, 1.7D - 1.35D * (d - 2.0D) / (SHOTGUN_RANGE - 2.0D)));
        if (boom()) mult = Math.max(0.3D, Math.min(1.9D, 1.9D - 1.6D * (d - 2.0D) / (SHOTGUN_RANGE - 1.0D)));      // v820 Boomhand: x1.9 point-blank -> x0.3 at 9 blocks
        double base = (boom() ? com.aoe2mod.unit.Balance.damage(type) : type.projDamage) + unit.getSmithProj();
        base *= mult;
        double dx = target.getX() - unit.getX();
        double dz = target.getZ() - unit.getZ();
        for (int n = 0; n < 5; n++) {
            ThrownJavelin pellet = new ThrownJavelin(unit.level(), unit, new ItemStack(Items.AIR), base).withKind(2, boom() ? Items.FIRE_CHARGE : Items.CHARCOAL);
            pellet.pickup = AbstractArrow.Pickup.DISALLOWED;
            if (boom()) {                                                  // v820: fire charge pellets: exact damage (skips the Balance override), set the target on fire
                pellet.getPersistentData().putFloat(com.aoe2mod.event.ArmorEvents.EXACT_TAG, (float) base);
                pellet.getPersistentData().putBoolean(com.aoe2mod.event.CombatEvents.BOOSTED_TAG, true);
                pellet.setSecondsOnFire(4);
            }
            double dy = target.getEyeY() - 1.1D - pellet.getY();
            double flat = Math.sqrt(dx * dx + dz * dz);
            pellet.shoot(dx, dy + flat * type.style.arc, dz, type.projSpeed, type.spread * (float) (1.0D - unit.getSmithAccuracy()));
            unit.level().addFreshEntity(pellet);
        }
        if (unit.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            Vec3 look = unit.getLookAngle();
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, unit.getX() + look.x * 0.9D, unit.getEyeY() - 0.3D, unit.getZ() + look.z * 0.9D, 10, 0.15D, 0.12D, 0.15D, 0.03D);
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, unit.getX() + look.x * 0.9D, unit.getEyeY() - 0.3D, unit.getZ() + look.z * 0.9D, 6, 0.1D, 0.08D, 0.1D, 0.05D);
        }
        com.aoe2mod.entity.ShotFx.shoot(unit, UnitType.Style.CANNON, true);
        unit.playSound(com.aoe2mod.registry.ModSounds.gunFire(type.id), 0.9F, 1.0F);
    }

    private boolean flame() { return type.id.equals("lava_tank"); }

    private void shoot(LivingEntity target) {
        if (flame()) { com.aoe2mod.event.RonTechEvents.flame(unit, target); return; }          // v827: Lava Tank: fire cone instead of a projectile
        if (shotgun()) { shootShotgun(target); return; }
        int volley = type.id.endsWith("chu_ko_nu") ? 3 : type.tags.contains("ship_longship") ? 4 : type.id.equals("pillager") && unit.ownerHasTech("multishot") ? 3 : 1;                  // Chu Ko Nu: 3 arrows per volley
        for (int n = 0; n < volley; n++) shootOne(target, n);
    }

    /**
     * v815: RoN Evoker. Line fangs (10 fangs, 1.25 apart, delay k, range 10) or circle fangs (5 at r1.5 + 8 at r2.5, range 3),
     * chosen with the Fangs buttons like RoN's SetFangsLine / SetFangsCircle (default line). Vanilla fangs skip the caster's allies.
     * Summon Vexes is its own ability (UnitAbilities).
     */
    private void castFangs(LivingEntity target) {
        boolean circle = com.aoe2mod.ability.UnitAbilities.mode(unit, "fangs", "fangs_line").equals("fangs_circle");
        if (circle) {
            for (int k = 0; k < 5; k++) { float a = k * (float) Math.PI * 0.4F; fang(unit.getX() + Math.cos(a) * 1.5D, unit.getZ() + Math.sin(a) * 1.5D, unit.getY(), unit.getY() + 1, a, 0); }
            for (int k = 0; k < 8; k++) { float a = k * (float) Math.PI * 2.0F / 8.0F + 1.2566371F; fang(unit.getX() + Math.cos(a) * 2.5D, unit.getZ() + Math.sin(a) * 2.5D, unit.getY(), unit.getY() + 1, a, 3); }
        } else {
            double lo = Math.min(target.getBlockY(), unit.getY()), hi = Math.max(target.getBlockY(), unit.getY()) + 1.0D;
            float a = (float) Math.atan2(target.getZ() - unit.getZ(), target.getX() - unit.getX());
            for (int k = 0; k < 10; k++) { double r = 1.25D * (k + 1); fang(unit.getX() + Math.cos(a) * r, unit.getZ() + Math.sin(a) * r, lo, hi, a, k); }
        }
        unit.playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0F, 1.0F);
    }

    private void fang(double x, double z, double minY, double maxY, float yaw, int delay) {
        net.minecraft.core.BlockPos bp = net.minecraft.core.BlockPos.containing(x, maxY, z);
        double off = 0.0D;
        boolean ok = false;
        do {
            net.minecraft.core.BlockPos below = bp.below();
            if (unit.level().getBlockState(below).isFaceSturdy(unit.level(), below, net.minecraft.core.Direction.UP)) {
                if (!unit.level().isEmptyBlock(bp)) {
                    var shape = unit.level().getBlockState(bp).getCollisionShape(unit.level(), bp);
                    if (!shape.isEmpty()) off = shape.max(net.minecraft.core.Direction.Axis.Y);
                }
                ok = true;
                break;
            }
            bp = bp.below();
        } while (bp.getY() >= Math.floor(minY) - 1);
        if (ok) unit.level().addFreshEntity(new net.minecraft.world.entity.projectile.EvokerFangs(unit.level(), x, bp.getY() + off, z, yaw, delay, unit));
    }

    private void shootOne(LivingEntity target, int n) { shootOne(target, null, n); }

    /** aim != null: fire at a ground point (RoN Attack Ground), only for normal styles (bow, crossbow, javelin, gun). */
    private void shootOne(LivingEntity target, Vec3 aim, int n) {
        if (aim == null && type.id.equals("evoker")) { castFangs(target); return; }
        if (aim == null && type.style == UnitType.Style.SPIT) { shootSpit(target); return; }
        double tx = aim != null ? aim.x : target.getX(), ty = aim != null ? aim.y : target.getEyeY(), tz = aim != null ? aim.z : target.getZ();      // v679: Llama spit
        AbstractArrow proj;
        if (type.style == UnitType.Style.JAVELIN || type.style == UnitType.Style.AXE) {
            Item javelin = ForgeRegistries.ITEMS.getValue(type.weapon.contains(":") ? new ResourceLocation(type.weapon) : new ResourceLocation(Aoe2Mod.MODID, type.weapon));      // v743: weapons may be vanilla items (Headhunter: trident)
            proj = new ThrownJavelin(unit.level(), unit, new ItemStack(javelin == null ? Items.AIR : javelin), type.projDamage + unit.getSmithProj())
                    .withKind(type.style == UnitType.Style.AXE ? 1 : 0, javelin == null ? Items.AIR : javelin);      // axes spin, javelins fly straight
        } else if (type.style == UnitType.Style.CANNON) {
            proj = new ThrownJavelin(unit.level(), unit, new ItemStack(Items.AIR), type.projDamage + unit.getSmithProj()).withKind(2, Items.CHARCOAL);   // lead shot + smoke
            if (unit.level() instanceof net.minecraft.server.level.ServerLevel sl) {
                Vec3 look = unit.getLookAngle();
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, unit.getX() + look.x * 0.9D, unit.getEyeY() - 0.3D, unit.getZ() + look.z * 0.9D, 6, 0.1D, 0.1D, 0.1D, 0.02D);
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, unit.getX() + look.x * 0.9D, unit.getEyeY() - 0.3D, unit.getZ() + look.z * 0.9D, 3, 0.05D, 0.05D, 0.05D, 0.01D);
            }
        } else {
            proj = new com.aoe2mod.entity.UnitArrow(unit.level(), unit);
            proj.setBaseDamage(n > 0 && type.tags.contains("ship_longship") ? 0.5D
                    : n > 0 && type.id.equals("pillager") ? (type.projDamage + unit.getSmithProj()) * com.aoe2mod.tech.MilTech.MULTISHOT_SIDE_DAMAGE
                    : type.projDamage + unit.getSmithProj());             // bows/crossbows also get the CombatEvents factor; Longship: 3 extra arrows deal only minimum damage
            // v125: removed cannonball knockback (soldiers aren't thrown back)
        }
        proj.pickup = AbstractArrow.Pickup.DISALLOWED;
        if (type.id.equals("wizard")) proj.setSecondsOnFire(5);                         // v796: the Wizard's fireball: hit targets catch fire
        else if (type.style == UnitType.Style.MAGIC) proj.setCritArrow(true);                 // v793: Windcaller: a light gust (crit trail) instead of arrows
        double dx = tx - unit.getX();
        double dy = ty - 1.1D - proj.getY();
        double dz = tz - unit.getZ();
        if (n > 0 || type.id.endsWith("chu_ko_nu")) {      // (the Longship fans too)                       // Chu Ko Nu: fan of 3 arrows (-8°, 0, +8°) so several are clearly seen
            double ang = Math.toRadians(n == 0 ? 0.0D : (n % 2 == 1 ? 8.0D : -8.0D) * ((n + 1) / 2));
            double c = Math.cos(ang), sn = Math.sin(ang);
            double rx = dx * c - dz * sn, rz = dx * sn + dz * c;
            dx = rx; dz = rz;
            proj.setPos(proj.getX(), proj.getY() + (n == 0 ? 0.0D : 0.08D * n), proj.getZ());
        }
        double flat = Math.sqrt(dx * dx + dz * dz);
        proj.shoot(dx, dy + flat * type.style.arc, dz, type.projSpeed, type.spread * (float) (1.0D - unit.getSmithAccuracy()));
        if (unit.isSieging() && proj instanceof com.aoe2mod.entity.UnitArrow) {                  // v910 RoN Siege Mode: arcs high and falls on the target
            Vec3 lob = com.aoe2mod.entity.ArrowLob.velocity(tx - unit.getX(), (aim != null ? aim.y : target.getY(0.5D)) - proj.getY(), tz - unit.getZ());
            proj.shoot(lob.x, lob.y, lob.z, (float) lob.length(), 0.0F);
        }
        if (n == 0) com.aoe2mod.entity.ShotFx.shoot(unit, type.style, false);        // muzzle flash / wind streak on firing
        if (n > 0) {
            level0(unit).addFreshEntity(proj);                              // Chu Ko Nu extra arrows: no extra shot sound
            return;
        }
        SoundEvent sound = switch (type.style) {
            case CANNON -> com.aoe2mod.registry.ModSounds.gunFire(type.id);
            case CROSSBOW -> SoundEvents.CROSSBOW_SHOOT;
            case JAVELIN, AXE -> SoundEvents.TRIDENT_THROW;
            case MAGIC -> type.id.equals("wizard") ? SoundEvents.BLAZE_SHOOT : SoundEvents.ILLUSIONER_CAST_SPELL;
            default -> SoundEvents.ARROW_SHOOT;
        };
        unit.playSound(sound, type.style == UnitType.Style.CANNON ? 0.9F : 1.0F,
                type.style == UnitType.Style.CANNON ? 1.0F : 1.0F / (unit.getRandom().nextFloat() * 0.4F + 0.8F));
        unit.level().addFreshEntity(proj);
    }

    private void shootSpit(LivingEntity target) {
        com.aoe2mod.entity.UnitSpit spit = new com.aoe2mod.entity.UnitSpit(unit.level(), unit, type.projDamage + unit.getSmithProj());
        double dx = target.getX() - unit.getX();
        double dy = target.getY(0.33D) - spit.getY();
        double dz = target.getZ() - unit.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        spit.shoot(dx, dy + flat * type.style.arc, dz, type.projSpeed, type.spread * (float) (1.0D - unit.getSmithAccuracy()));
        unit.playSound(SoundEvents.LLAMA_SPIT, 1.0F, 1.0F + (unit.getRandom().nextFloat() - unit.getRandom().nextFloat()) * 0.2F);
        unit.level().addFreshEntity(spit);
    }

    private static net.minecraft.world.level.Level level0(AoeUnitEntity u) { return u.level(); }
}

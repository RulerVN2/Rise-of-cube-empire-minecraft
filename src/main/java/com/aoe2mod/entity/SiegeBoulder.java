package com.aoe2mod.entity;

import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.diplomacy.DiplomacyData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Tảng đá của Mangonel: đạn vanilla kiểu Snowball (client vẽ bằng viên cobblestone), bay theo đường cong, rơi xuống thì nổ diện rộng:
 * làm mất máu lính / quái của kẻ thù (không phá khối) và giảm máu công trình kẻ thù gần điểm rơi. Bay xuyên qua quân bạn.
 */
public class SiegeBoulder extends Snowball {
    public static final double GRAVITY = 0.03D;

    private float unitDamage = 12F;
    private float buildingDamage = 30F;
    private double radius = 2.6D;
    private boolean cannon;
    private boolean oil;
    private boolean friendlyFire;                       // máy công thành (trừ Oil Smithy): nổ trúng cả quân mình / đồng minh
    @javax.annotation.Nullable private UUID ownerPlayer;

    /** Kích thước vẽ (đồng bộ xuống client) để đạn Trebuchet / Mangonel to và dễ nhìn. */
    private static final net.minecraft.network.syncher.EntityDataAccessor<Float> DATA_SCALE =
            net.minecraft.network.syncher.SynchedEntityData.defineId(SiegeBoulder.class, net.minecraft.network.syncher.EntityDataSerializers.FLOAT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_ROCKET =
            net.minecraft.network.syncher.SynchedEntityData.defineId(SiegeBoulder.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_OIL =
            net.minecraft.network.syncher.SynchedEntityData.defineId(SiegeBoulder.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    public SiegeBoulder(net.minecraft.world.entity.EntityType<? extends SiegeBoulder> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SCALE, 1.0F);
        this.entityData.define(DATA_OIL, false);
        this.entityData.define(DATA_ROCKET, false);
    }

    /** Vụ nổ của máy công thành làm đau cả quân mình (AoeUnitEntity.hurt dùng hàm này để không chặn sát thương đồng đội). */
    public boolean isFriendlyFire() { return friendlyFire && !oil; }

    public boolean isRocket() { return this.entityData.get(DATA_ROCKET); }

    /** Rocket Cart: tên lửa nhỏ bay thẳng (không rơi), để lại vệt lửa + khói, nổ nhỏ khi trúng. */
    public SiegeBoulder setRocket() {
        this.entityData.set(DATA_ROCKET, true);
        this.entityData.set(DATA_SCALE, 1.0F);
        this.setItem(new ItemStack(net.minecraft.world.item.Items.FIREWORK_ROCKET));
        return this;
    }

    @Override
    protected float getGravity() { return isRocket() ? 0.0F : super.getGravity(); }

    public float getScale() { return this.entityData.get(DATA_SCALE); }

    public boolean isOil() { return this.entityData.get(DATA_OIL); }

    public SiegeBoulder setScale(float s) { this.entityData.set(DATA_SCALE, s); return this; }

    public SiegeBoulder(Level level, LivingEntity shooter, float unitDamage, float buildingDamage, float radius, boolean cannon) {
        super(com.aoe2mod.registry.ModEntities.SIEGE_BOULDER.get(), level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
        this.entityData.set(DATA_SCALE, cannon ? 1.6F : 2.4F);                                          // Trebuchet được SiegeAttackGoal đặt to hơn
        this.unitDamage = unitDamage;
        this.buildingDamage = buildingDamage;
        this.radius = radius > 0F ? radius : 2.6D;
        this.cannon = cannon;
        if (shooter instanceof AoeUnitEntity u) {
            this.ownerPlayer = u.getOwnerUUID().orElse(null);
            this.friendlyFire = u.getUnit().tags.contains("siege") && !u.getUnit().tags.contains("siege_oil");
        }
        this.setItem(new ItemStack(cannon ? com.aoe2mod.registry.ModItems.SIEGE_CANNONBALL.get() : net.minecraft.world.item.Items.COBBLESTONE));      // máy bắn đá bắn ra cục cobblestone
    }

    /** Đạn của công trình (Bombard Tower): không có người bắn, chỉ có chủ là người chơi `ownerPlayer`. */
    public SiegeBoulder(Level level, double x, double y, double z, @javax.annotation.Nullable UUID ownerPlayer, float unitDamage, float buildingDamage, float radius, boolean cannon) {
        super(com.aoe2mod.registry.ModEntities.SIEGE_BOULDER.get(), level);
        this.setPos(x, y, z);
        this.entityData.set(DATA_SCALE, 1.6F);
        this.unitDamage = unitDamage;
        this.buildingDamage = buildingDamage;
        this.radius = radius > 0F ? radius : 2.6D;
        this.cannon = cannon;
        this.ownerPlayer = ownerPlayer;
        this.setItem(new ItemStack(cannon ? com.aoe2mod.registry.ModItems.SIEGE_CANNONBALL.get() : net.minecraft.world.item.Items.COBBLESTONE));      // máy bắn đá bắn ra cục cobblestone
    }

    /** Chemistry: tảng đá bốc lửa (lửa Minecraft vẽ quanh viên đá + hạt lửa); chỉ hiệu ứng. */
    public SiegeBoulder ignite() {
        this.setSecondsOnFire(60);
        return this;
    }

    private boolean bomb;

    /** v613 Airship: bom TNT thả thẳng xuống; nổ diện rộng chỉ gây sát thương (không phá khối), không làm đau quân mình. */
    public SiegeBoulder setBomb() {
        this.bomb = true;
        this.entityData.set(DATA_SCALE, 1.0F);
        this.setItem(new ItemStack(net.minecraft.world.item.Items.TNT));
        return this;
    }

    private boolean corpse;

    /** The Horde - Corpse Wagon: đạn là đầu zombie, trúng gây độc 4 giây cho mọi kẻ địch trong vùng nổ. */
    public SiegeBoulder setCorpse() {
        this.corpse = true;
        this.entityData.set(DATA_SCALE, 1.6F);
        this.setItem(new ItemStack(net.minecraft.world.item.Items.ZOMBIE_HEAD));
        return this;
    }

    /** Oil Smithy: bình dầu (hiện bằng viên fire charge), trúng thì chỉ đánh dấu mọi kẻ địch trong vùng (xem OilEvents), không sát thương. */
    public SiegeBoulder setOil() {
        this.oil = true;
        this.entityData.set(DATA_OIL, true);
        this.entityData.set(DATA_SCALE, 2.2F);
        this.setItem(new ItemStack(net.minecraft.world.item.Items.FIRE_CHARGE));
        return this;
    }

    @Override
    public void tick() {
        super.tick();
        if (isRocket() && !level().isClientSide && tickCount > 80) { discard(); return; }   // tên lửa hụt: tự tắt sau 4 giây
        if (level().isClientSide) {                                                   // vệt bay: dầu = lửa + khói đen, đá = khói + bụi, Trebuchet đậm hơn
            if (isRocket()) {                                                         // tên lửa: đuôi lửa, khói xám, tia lửa
                Vec3 back = getDeltaMovement().normalize().scale(-0.35D);
                level().addParticle(ParticleTypes.FLAME, getX() + back.x, getY() + back.y, getZ() + back.z, back.x * 0.05D, 0.0D, back.z * 0.05D);
                level().addParticle(ParticleTypes.SMOKE, getX() + back.x * 1.6D, getY() + back.y * 1.6D, getZ() + back.z * 1.6D, 0.0D, 0.01D, 0.0D);
                if (tickCount % 2 == 0) level().addParticle(ParticleTypes.FIREWORK, getX() + back.x, getY() + back.y, getZ() + back.z, back.x * 0.1D, 0.02D, back.z * 0.1D);
            } else if (isOil()) {
                level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0.0D, 0.02D, 0.0D);
                level().addParticle(ParticleTypes.LAVA, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
                level().addParticle(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
            } else {
                level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY(), getZ(), 0.0D, 0.01D, 0.0D);
                if (getScale() > 2.0F) level().addParticle(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
                if (isOnFire()) {                                                     // Chemistry: đá bốc lửa
                    level().addParticle(ParticleTypes.FLAME, getX(), getY() + 0.2D, getZ(), 0.0D, 0.02D, 0.0D);
                    level().addParticle(ParticleTypes.FLAME, getX() + (random.nextDouble() - 0.5D) * 0.5D, getY(), getZ() + (random.nextDouble() - 0.5D) * 0.5D, 0.0D, 0.03D, 0.0D);
                    if (tickCount % 3 == 0) level().addParticle(ParticleTypes.LAVA, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        if (getOwner() instanceof AoeUnitEntity u && u.isAlliedTo(e)) return false;
        return super.canHitEntity(e);
    }

    @Override
    protected void onHit(HitResult result) {
        if (level().isClientSide || !(level() instanceof ServerLevel sl)) return;
        Vec3 p = result.getLocation();
        LivingEntity shooter = getOwner() instanceof LivingEntity l ? l : null;
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius + 0.5D).move(p.subtract(position())),
                x -> x.isAlive() && x != shooter)) {
            boolean ally = shooter != null && (shooter.isAlliedTo(e) || (ownerPlayer != null && ownerPlayer.equals(DiplomacyData.ownerOf(e))));
            if (ally && !(isFriendlyFire() && !(e instanceof net.minecraft.world.entity.player.Player))) continue;   // friendly fire: quân mình/đồng minh (không tính người chơi)
            boolean foe = ally || (shooter == null ? com.aoe2mod.building.BuildingDefense.isFoe(sl.getServer(), ownerPlayer, e)
                    : (e instanceof Enemy || DiplomacyData.enemyOf(shooter, ownerPlayer, e)));
            if (!foe) continue;
            double d = e.position().add(0.0D, e.getBbHeight() * 0.5D, 0.0D).distanceTo(p);
            if (d > radius) continue;
            float f = (float) (1.0D - 0.6D * d / radius);
            if (oil) { com.aoe2mod.event.OilEvents.mark(e); continue; }       // dầu: chỉ đánh dấu, không gây sát thương
            e.hurt(damageSources().thrown(this, shooter), unitDamage * f);
            if (corpse) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 80, 0));   // Corpse Wagon: đầu zombie gây độc
            if (isOnFire()) e.setSecondsOnFire(3);                          // đạn bốc lửa (Chemistry / Fire Pots) đốt mục tiêu
        }
        if (corpse && com.aoe2mod.game.PlagueCloud.unlocked(sl, ownerPlayer)) com.aoe2mod.game.PlagueCloud.spawn(sl, p, ownerPlayer);   // v850: Plague Cloud research
        if (oil) {
            sl.sendParticles(ParticleTypes.DRIPPING_OBSIDIAN_TEAR, p.x, p.y + 0.6D, p.z, 30, radius * 0.4D, 0.4D, radius * 0.4D, 0.0D);
            sl.sendParticles(ParticleTypes.SQUID_INK, p.x, p.y + 0.2D, p.z, 20, radius * 0.4D, 0.1D, radius * 0.4D, 0.02D);
            sl.sendParticles(ParticleTypes.FLAME, p.x, p.y + 0.3D, p.z, 60, radius * 0.45D, 0.2D, radius * 0.45D, 0.04D);          // biển lửa nhỏ trên mặt đất
            sl.sendParticles(ParticleTypes.LAVA, p.x, p.y + 0.3D, p.z, 20, radius * 0.4D, 0.1D, radius * 0.4D, 0.0D);
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y + 0.8D, p.z, 14, radius * 0.3D, 0.4D, radius * 0.3D, 0.03D);
            sl.playSound(null, p.x, p.y, p.z, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.NEUTRAL, 0.8F, 0.8F);
            sl.playSound(null, p.x, p.y, p.z, SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 1.0F, 0.8F);
            sl.sendParticles(ParticleTypes.EXPLOSION, p.x, p.y + 0.4D, p.z, 2, radius * 0.25D, 0.0D, radius * 0.25D, 0.0D);     // v686: nổ như TNT
            sl.playSound(null, p.x, p.y, p.z, SoundEvents.GENERIC_EXPLODE, SoundSource.NEUTRAL, 0.9F, 1.0F);
            this.discard();
            return;
        }
        if (BuildingHealth.damageAt(sl, p, cannon ? 1.2D : 1.0D, buildingDamage, ownerPlayer)) BuildingHealth.siegeBlast(sl, p, cannon ? 2.0F : 2.4F);      // v956: trúng công trình thì luôn có nổ lớn tại điểm trúng (RoN)
        if (isRocket()) {                                                  // nổ nhỏ của tên lửa: chớp lửa, khói, tia lửa văng
            sl.sendParticles(ParticleTypes.EXPLOSION, p.x, p.y + 0.2D, p.z, 1, 0.1D, 0.1D, 0.1D, 0.0D);
            sl.sendParticles(ParticleTypes.FLAME, p.x, p.y + 0.2D, p.z, 8, 0.25D, 0.2D, 0.25D, 0.05D);
            sl.sendParticles(ParticleTypes.FIREWORK, p.x, p.y + 0.3D, p.z, 10, 0.2D, 0.2D, 0.2D, 0.12D);
            sl.sendParticles(ParticleTypes.SMOKE, p.x, p.y + 0.4D, p.z, 5, 0.2D, 0.2D, 0.2D, 0.02D);
            sl.playSound(null, p.x, p.y, p.z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.NEUTRAL, 1.0F, 0.9F + level().random.nextFloat() * 0.3F);
            // v686: không return: tên lửa cũng nổ như TNT (hiệu ứng) ở khối dưới
        }
        // nổ kiểu TNT (chỉ hiệu ứng, không phá khối): cầu nổ, bụi, lửa, mảnh khối đất / đá văng lên
        int puffs = (int) Math.round(10 + radius * 4);
        boolean big = getScale() > 3.0F;                                   // Trebuchet: cầu nổ lớn như TNT
        sl.sendParticles(big ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION, p.x, p.y + 0.4D, p.z, big ? 1 : (cannon ? 2 : 3), radius * 0.25D, 0.0D, radius * 0.25D, 0.0D);
        sl.sendParticles(ParticleTypes.POOF, p.x, p.y + 0.2D, p.z, puffs, radius * 0.3D, 0.3D, radius * 0.3D, 0.05D);
        sl.sendParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y + 0.6D, p.z, 10 + (int) (radius * 3), radius * 0.35D, 0.4D, radius * 0.35D, 0.03D);
        sl.sendParticles(ParticleTypes.FLAME, p.x, p.y + 0.3D, p.z, 12 + (int) (radius * 3) + (isOnFire() ? 20 + (int) (radius * 6) : 0), radius * 0.3D, 0.2D, radius * 0.3D, 0.06D);
        net.minecraft.world.level.block.state.BlockState ground = sl.getBlockState(net.minecraft.core.BlockPos.containing(p.x, p.y - 0.5D, p.z));
        if (!ground.isAir())
            sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, ground), p.x, p.y + 0.3D, p.z, 20 + (int) (radius * 8), radius * 0.35D, 0.2D, radius * 0.35D, 0.25D);
        sl.playSound(null, p.x, p.y, p.z, SoundEvents.GENERIC_EXPLODE, SoundSource.NEUTRAL, big ? 1.6F : cannon ? 1.0F : 1.1F, big ? 0.8F : cannon ? 0.9F : 1.0F);
        int ring = big ? 36 : 24;                                          // sóng xung kích: vòng bụi toả ra mặt đất
        for (int k = 0; k < ring; k++) {
            double ang = k * 2 * Math.PI / ring;
            sl.sendParticles(ParticleTypes.CLOUD, p.x + Math.cos(ang) * 0.4D, p.y + 0.15D, p.z + Math.sin(ang) * 0.4D, 0, Math.cos(ang), 0.03D, Math.sin(ang), 0.18D + radius * 0.05D);
        }
        sl.sendParticles(ParticleTypes.CRIT, p.x, p.y + 0.4D, p.z, 14 + (int) (radius * 4), radius * 0.3D, 0.3D, radius * 0.3D, 0.35D);   // mảnh vỡ văng
        this.discard();
    }

    /**
     * Góc bắn + vận tốc để tảng đá rơi đúng điểm cách `dist` ngang và chênh cao `dy`. Mô phỏng từng tick giống Snowball
     * (di chuyển, nhân 0,99, trừ trọng lực) rồi chia đôi vận tốc, nên đã tính cả lực cản. Trả về {vx, vy, vz} đơn vị là tốc độ ban đầu.
     */
    public static Vec3 solve(double dx, double dy, double dz, boolean cannon) {
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist < 0.5D) return new Vec3(0.0D, 1.0D, 0.0D);
        // v848: flatter arcs so the shot flies faster (catapults 58/48 deg -> 36/30 deg, cannons 14/22 deg -> 8/10 deg: flight time about 30-40% shorter).
        // A target above the muzzle needs a steeper arc, or the low apex falls short of it.
        double deg = cannon ? (dist > 24.0D ? 10.0D : 8.0D) : (dist > 18.0D ? 30.0D : 36.0D);
        if (dy > 1.5D) deg = Math.min(cannon ? 30.0D : 58.0D, deg + (dy - 1.5D) * 5.0D);
        double theta = Math.toRadians(deg);
        double lo = 0.15D, hi = 3.2D;
        for (int i = 0; i < 24; i++) {
            double mid = (lo + hi) * 0.5D;
            if (range(mid, theta, dy) < dist) lo = mid; else hi = mid;
        }
        double v = (lo + hi) * 0.5D;
        double c = Math.cos(theta);
        return new Vec3(dx / dist * c * v, Math.sin(theta) * v, dz / dist * c * v);
    }

    /** Quãng đường ngang khi tảng đá hạ xuống độ cao dy (so với nơi bắn). */
    private static double range(double v, double theta, double dy) {
        double x = 0.0D, y = 0.0D, vx = v * Math.cos(theta), vy = v * Math.sin(theta);
        for (int t = 0; t < 400; t++) {
            double ny = y + vy;
            double nx = x + vx;
            vx *= 0.99D;
            vy = vy * 0.99D - GRAVITY;
            if (vy < 0.0D && ny <= dy) {
                double k = (y - dy) / Math.max(1.0E-6D, y - ny);
                return x + (nx - x) * Math.max(0.0D, Math.min(1.0D, k));
            }
            x = nx;
            y = ny;
        }
        return x;
    }
}

package com.solegendary.reignofnether.unit.units.villagers;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** ROCE: a ranged unit whose attack is a Blockbench clip. The attack goal only starts the clip; the shot (or blow) comes at the tick
 *  the artist drew it. An attack is dropped if the unit walks off before that tick; a blow at the enemy it is chasing is not. */
public abstract class RoceClipUnit extends RoceVillagerSoldier {
    private static final EntityDataAccessor<Integer> ACT_AGE = SynchedEntityData.defineId(RoceClipUnit.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ACT_MELEE = SynchedEntityData.defineId(RoceClipUnit.class, EntityDataSerializers.BOOLEAN);

    private LivingEntity actTarget;
    private Vec3 actPoint;
    private Vec3 actFrom;

    protected RoceClipUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    /** tick of the clip at which the shot or blow happens, and the tick at which the clip ends */
    protected abstract int releaseTick(boolean melee);
    protected abstract int clipTicks(boolean melee);
    /** true: an enemy this close is struck by hand instead of shot */
    protected boolean useMelee(LivingEntity target) { return false; }
    /** server: the shot leaves, or the blow lands. target is null when only a spot was aimed at */
    protected abstract void release(@Nullable LivingEntity target, Vec3 point, boolean melee);

    @Override protected VillagerProfession profession() { return null; }
    @Override protected boolean ranged() { return true; }
    @Override protected ItemStack mainHandItem() { return new ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.HAND_BOMBARD.get()); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ACT_AGE, -1);
        this.entityData.define(ACT_MELEE, false);
    }

    /** drops an attack that has not landed yet */
    protected void cancelAct() { this.entityData.set(ACT_AGE, -1); }

    /** ticks since the attack clip started, -1 when not attacking (synced for the model) */
    public int getActAge() { return this.entityData.get(ACT_AGE); }
    public boolean isActMelee() { return this.entityData.get(ACT_MELEE); }

    @Override
    public void performUnitRangedAttack(LivingEntity target, float velocity) { start(target, target.position(), useMelee(target)); }

    @Override
    public void performUnitRangedAttack(double x, double y, double z, float velocity) { start(null, new Vec3(x, y, z), false); }

    /** starts the attack (melee = false) or the second action of the unit (melee = true) */
    protected void start(@Nullable LivingEntity target, Vec3 point, boolean melee) {
        if (level().isClientSide() || getActAge() >= 0) return;
        actTarget = target;
        actPoint = point;
        actFrom = position();
        this.entityData.set(ACT_MELEE, melee);
        this.entityData.set(ACT_AGE, 0);
        face();
    }

    private void face() {
        if (actTarget != null && actTarget.isAlive()) actPoint = actTarget.position();
        float yaw = (float) (Mth.atan2(actPoint.z - getZ(), actPoint.x - getX()) * (180.0 / Math.PI)) - 90.0F;
        setYRot(yaw); setYBodyRot(yaw); setYHeadRot(yaw);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        int age = getActAge();
        if (age < 0) return;
        boolean melee = isActMelee();
        // a hand to hand unit keeps stepping after the enemy it strikes: only a shot, or a new order, is spoiled by walking
        boolean chasing = melee && actTarget != null && actTarget == getTarget();
        if (age < releaseTick(melee) && !chasing) {
            double dx = getX() - actFrom.x, dz = getZ() - actFrom.z;
            if (dx * dx + dz * dz > 1.0) { this.entityData.set(ACT_AGE, -1); return; }   // ordered away
        }
        if (age <= releaseTick(melee)) face();
        if (age == releaseTick(melee) && isAlive()) release(actTarget != null && actTarget.isAlive() ? actTarget : null, actPoint, melee);
        this.entityData.set(ACT_AGE, age + 1 >= clipTicks(melee) ? -1 : age + 1);
    }

    /** a spot given in the model's own Blockbench units (front -Z, +X the unit's left), in the world */
    protected Vec3 modelPoint(double x, double y, double z) {
        double yaw = Math.toRadians(getYRot());
        double fx = -Math.sin(yaw), fz = Math.cos(yaw), lx = Math.cos(yaw), lz = Math.sin(yaw);
        return position().add((fx * -z + lx * x) / 16, y / 16, (fz * -z + lz * x) / 16);
    }
}

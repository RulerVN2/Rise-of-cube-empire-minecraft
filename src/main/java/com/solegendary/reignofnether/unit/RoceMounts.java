package com.solegendary.reignofnether.unit;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;

/** ROCE (old mod AoeUnitEntity.spawnMount): a cavalry unit spawns with its own mount. The rider is the RoN unit: a Mob
 *  passenger uses its vehicle's navigation, so RoN's move / attack goals drive the mount. Mounts cannot be hurt, carry the
 *  tag "roce_mount" and are removed with their rider (see {@link #dismiss}). */
public final class RoceMounts {
    public static final String TAG = "roce_mount";

    private RoceMounts() {}

    public static void horse(Mob rider, double speed, @Nullable Item armor) {
        mount(rider, EntityType.HORSE.create(rider.level()), speed, armor, true);
    }

    public static void camel(Mob rider, double speed) {
        mount(rider, EntityType.CAMEL.create(rider.level()), speed, null, false);
    }

    private static void mount(Mob rider, @Nullable AbstractHorse m, double speed, @Nullable Item armor, boolean variant) {
        if (m == null) return;
        m.moveTo(rider.getX(), rider.getY(), rider.getZ(), rider.getYRot(), 0.0F);
        m.setTamed(true);
        m.setInvulnerable(true);
        AttributeInstance spd = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) spd.setBaseValue(speed * 1.05);
        AttributeInstance fr = m.getAttribute(Attributes.FOLLOW_RANGE);
        if (fr != null) fr.setBaseValue(64.0);
        CompoundTag t = m.saveWithoutId(new CompoundTag());
        if (variant) t.putInt("Variant", rider.getRandom().nextInt(7) | (rider.getRandom().nextInt(5) << 8));
        t.put("SaddleItem", new ItemStack(Items.SADDLE).save(new CompoundTag()));
        if (armor != null) t.put("ArmorItem", new ItemStack(armor).save(new CompoundTag()));
        m.load(t);
        m.setPersistenceRequired();
        m.getPersistentData().putBoolean(TAG, true);
        rider.level().addFreshEntity(m);
        rider.startRiding(m, true);
    }

    /** Called every tick of the rider: keeps a camel from sitting down (it would stop moving). */
    public static void keepUp(Mob rider) {
        if (rider.getVehicle() instanceof Camel c && c.isCamelSitting()) c.standUpInstantly();
        // the mount never panics (vanilla PanicGoal / camel brain: hurt-by, fire, freezing) - it only carries its rider
        if (rider.getVehicle() instanceof AbstractHorse m && m.getPersistentData().getBoolean(TAG)) {
            if (m.getLastHurtByMob() != null) m.setLastHurtByMob(null);
            if (m.isOnFire()) m.clearFire();
            if (m.getTicksFrozen() > 0) m.setTicksFrozen(0);
            // the rider drives the mount: no vanilla goals (PanicGoal, wandering) and no camel brain behaviours (panic, stroll) at all
            if (!m.goalSelector.getAvailableGoals().isEmpty()) m.goalSelector.removeAllGoals(g -> true);
            if (!m.targetSelector.getAvailableGoals().isEmpty()) m.targetSelector.removeAllGoals(g -> true);
            if (m instanceof Camel c && rider.level() instanceof net.minecraft.server.level.ServerLevel sl) {
                @SuppressWarnings("unchecked") net.minecraft.world.entity.ai.Brain<Camel> brain = (net.minecraft.world.entity.ai.Brain<Camel>) (net.minecraft.world.entity.ai.Brain<?>) c.getBrain();
                brain.stopAll(sl, c);
                c.getBrain().removeAllBehaviors();
            }
            if (m instanceof Camel c) {
                c.getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.HURT_BY);
                c.getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.HURT_BY_ENTITY);
                c.getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.AVOID_TARGET);
            }
        }
    }

    public static void dismiss(Mob rider) {
        if (!rider.level().isClientSide() && rider.getVehicle() instanceof AbstractHorse m && m.getPersistentData().getBoolean(TAG))
            m.discard();
    }
}

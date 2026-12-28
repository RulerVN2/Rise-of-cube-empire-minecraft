package com.aoe2weapons.entity;

import com.aoe2weapons.registry.ModEntities;
import com.aoe2weapons.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A javelin in flight. Behaves like an arrow: sticks in the ground, can be picked up. */
public class ThrownJavelin extends AbstractArrow {

    private ItemStack javelinStack = new ItemStack(ModItems.SKIRMISHER_JAVELIN.get());
    /** Item shown in flight (synced to client) and flight style: 0 = javelin, 1 = spinning axe, 2 = cannonball. */
    private static final net.minecraft.network.syncher.EntityDataAccessor<String> DATA_ITEM =
            net.minecraft.network.syncher.SynchedEntityData.defineId(ThrownJavelin.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> DATA_KIND =
            net.minecraft.network.syncher.SynchedEntityData.defineId(ThrownJavelin.class, net.minecraft.network.syncher.EntityDataSerializers.INT);

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ITEM, "");
        this.entityData.define(DATA_KIND, 0);
    }

    public int getKind() { return this.entityData.get(DATA_KIND); }

    /** Item drawn on the client: the synced item id, default javelin if empty. */
    public ItemStack displayStack() {
        String id = this.entityData.get(DATA_ITEM);
        if (id.isEmpty()) return new ItemStack(ModItems.SKIRMISHER_JAVELIN.get());
        net.minecraft.world.item.Item it = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(id));
        return it == null ? ItemStack.EMPTY : new ItemStack(it);
    }

    public ThrownJavelin withKind(int kind, net.minecraft.world.item.Item shown) {
        this.entityData.set(DATA_KIND, kind);
        net.minecraft.resources.ResourceLocation k = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(shown);
        if (k != null) this.entityData.set(DATA_ITEM, k.toString());
        return this;
    }

    @Override
    public void tick() {
        if (getKind() == 2) {                                              // cannonball: smoke trail, vanishes on hitting ground
            if (level().isClientSide) {
                level().addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, getX(), getY(), getZ(), 0.0D, 0.01D, 0.0D);
            } else if (this.inGround) {
                if (level() instanceof net.minecraft.server.level.ServerLevel sl)
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, getX(), getY(), getZ(), 4, 0.1D, 0.1D, 0.1D, 0.02D);
                discard();
            }
        }
    }

    public ThrownJavelin(EntityType<? extends ThrownJavelin> type, Level level) {
        super(type, level);
        this.setBaseDamage(2.2D);
    }

    public ThrownJavelin(Level level, LivingEntity shooter, ItemStack stack, double baseDamage) {
        super(ModEntities.JAVELIN.get(), shooter, level);
        this.javelinStack = stack.copy();
        this.javelinStack.setCount(1);
        this.setBaseDamage(baseDamage);
    }

    @Override
    protected ItemStack getPickupItem() {
        return javelinStack.copy();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("Javelin", javelinStack.save(new CompoundTag()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Javelin", 10)) {
            javelinStack = ItemStack.of(tag.getCompound("Javelin"));
        }
    }
}

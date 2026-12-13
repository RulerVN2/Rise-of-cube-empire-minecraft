package com.aoe2mod.entity;

import com.aoe2mod.registry.ModEntities;
import com.aoe2mod.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Lao đang bay. Hoạt động như mũi tên: cắm xuống đất, nhặt lại được. */
public class ThrownJavelin extends AbstractArrow implements com.aoe2mod.event.ProjectileEvents.StuckAccess {
    // AOE2-ONLY-BEGIN
    @Override public boolean aoe2$inGround() { return this.inGround; }
    @Override public void aoe2$setInGround(boolean v) { this.inGround = v; }

    /** v907 (như RoN): lính đứng trong / trên công trình của mình ném lao thì lao bay xuyên công trình đó, giống UnitArrow (server lẫn client). */
    @javax.annotation.Nullable public net.minecraft.world.phys.AABB originBox;
    private boolean originChecked;
    // AOE2-ONLY-END

    private ItemStack javelinStack = new ItemStack(ModItems.SKIRMISHER_JAVELIN.get());
    /** Vật phẩm hiển thị khi bay (đồng bộ xuống client) và kiểu bay: 0 = lao, 1 = rìu xoay, 2 = đạn đại bác. */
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

    /** Vật phẩm vẽ trên client: item theo id đồng bộ, rỗng thì dùng lao mặc định. */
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
        // AOE2-ONLY-BEGIN
        if (!originChecked) { originChecked = true; if (getKind() != 2) originBox = com.aoe2mod.economy.AreaRegistry.boxAround(level(), position(), 1.0D); }
        super.tick();
        if (originBox != null) com.aoe2mod.event.ProjectileEvents.freeIfStuckInPassable(this, originBox);
        // AOE2-ONLY-END
        if (getKind() == 2) {                                              // đạn đại bác: vệt khói, chạm đất thì biến mất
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

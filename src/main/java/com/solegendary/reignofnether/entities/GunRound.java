package com.solegendary.reignofnether.entities;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** ROCE: the round fired by the Musketeer (style 1) and the Gyrodyne (style 2). An arrow in every rule (damage comes from the shooter in
 *  RoN's damage hook); its own entity type so the client always draws the gun sprite instead of an arrow model (see GunRoundRenderer). */
public class GunRound extends AbstractArrow {
    private static final EntityDataAccessor<Integer> STYLE = SynchedEntityData.defineId(GunRound.class, EntityDataSerializers.INT);

    public GunRound(EntityType<? extends GunRound> type, Level level) { super(type, level); }

    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(STYLE, 1); }
    public int getStyle() { return entityData.get(STYLE); }
    public GunRound style(int s) { entityData.set(STYLE, s); return this; }

    @Override protected ItemStack getPickupItem() { return ItemStack.EMPTY; }
    @Override protected SoundEvent getDefaultHitGroundSoundEvent() { return SoundEvents.ARROW_HIT; }
}

package com.solegendary.reignofnether.entities;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** ROCE (Illager): the Nordic Troops' javelin in flight. An arrow in every rule (the "roce_javelin" tag sets its damage,
 *  see RoceCombatEvents); only the model differs (drawn by ThrownJavelinRenderer). */
public class ThrownJavelin extends AbstractArrow {
    public ThrownJavelin(EntityType<? extends ThrownJavelin> type, Level level) { super(type, level); }

    @Override protected ItemStack getPickupItem() { return ItemStack.EMPTY; }
    @Override protected SoundEvent getDefaultHitGroundSoundEvent() { return SoundEvents.TRIDENT_HIT_GROUND; }
}

package com.aoe2mod.entity;

import com.aoe2mod.registry.ModEntities;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/**
 * v679: the Llama unit's spit (Villager Stable). A vanilla LlamaSpit (look and effects like a real Llama) but its own entity type
 * with a long tracking range (far RTS camera) and damage from unit stats instead of a fixed 1.
 */
public class UnitSpit extends LlamaSpit {
    private float damage = 3.0F;

    public UnitSpit(EntityType<? extends UnitSpit> type, Level level) {
        super(type, level);
    }

    public UnitSpit(Level level, LivingEntity shooter, double damage) {
        super(ModEntities.UNIT_SPIT.get(), level);
        this.setOwner(shooter);
        this.damage = (float) damage;
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        Entity owner = this.getOwner();
        if (owner instanceof LivingEntity shooter && hit.getEntity() != owner) {
            hit.getEntity().hurt(this.damageSources().mobProjectile(this, shooter), damage);
        }
    }
}

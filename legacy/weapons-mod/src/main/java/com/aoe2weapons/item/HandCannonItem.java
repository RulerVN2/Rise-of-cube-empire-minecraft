package com.aoe2weapons.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * The Rocket Soldier's hand gun: each shot uses 1 gunpowder, the round is fast and hurts a lot,
 * but reloads slowly (cooldown). The round is an arrow that can't be picked back up (lead shot isn't recovered).
 */
public class HandCannonItem extends Item {
    private final double damage;
    private final int cooldownTicks;

    public HandCannonItem(Properties properties, double damage, int cooldownTicks) {
        super(properties);
        this.damage = damage;
        this.cooldownTicks = cooldownTicks;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean creative = player.getAbilities().instabuild;
        int powderSlot = -1;
        if (!creative) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).is(Items.GUNPOWDER)) {
                    powderSlot = i;
                    break;
                }
            }
            if (powderSlot < 0) {
                return InteractionResultHolder.fail(stack);          // out of gunpowder
            }
        }
        if (!level.isClientSide) {
            Arrow shot = new Arrow(level, player);
            shot.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 4.2F, 0.5F);
            shot.setBaseDamage(damage);
            shot.setKnockback(1);
            shot.pickup = AbstractArrow.Pickup.DISALLOWED;
            level.addFreshEntity(shot);

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.5F, 1.7F);
            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.SMOKE, player.getX() + player.getLookAngle().x,
                        player.getEyeY() - 0.1D + player.getLookAngle().y, player.getZ() + player.getLookAngle().z,
                        8, 0.08D, 0.08D, 0.08D, 0.01D);
                server.sendParticles(ParticleTypes.FLAME, player.getX() + player.getLookAngle().x * 1.1D,
                        player.getEyeY() - 0.1D + player.getLookAngle().y * 1.1D,
                        player.getZ() + player.getLookAngle().z * 1.1D, 2, 0.02D, 0.02D, 0.02D, 0.0D);
            }
            if (!creative) {
                player.getInventory().getItem(powderSlot).shrink(1);
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
        }
        player.getCooldowns().addCooldown(this, cooldownTicks);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}

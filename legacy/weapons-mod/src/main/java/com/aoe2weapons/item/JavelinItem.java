package com.aoe2weapons.item;

import com.aoe2weapons.entity.ThrownJavelin;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Javelin: right click to throw, recoverable like an arrow. Elite Skirmisher throws harder and faster. */
public class JavelinItem extends Item {
    private final double damage;
    private final float velocity;
    private final int cooldown;

    public JavelinItem(Properties properties, double damage, float velocity, int cooldownTicks) {
        super(properties);
        this.damage = damage;
        this.velocity = velocity;
        this.cooldown = cooldownTicks;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            ThrownJavelin javelin = new ThrownJavelin(level, player, stack, damage);
            javelin.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, 1.0F);
            if (player.getAbilities().instabuild) {
                javelin.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }
            level.addFreshEntity(javelin);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW,
                SoundSource.PLAYERS, 1.0F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.getCooldowns().addCooldown(this, cooldown);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}

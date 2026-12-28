package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.ThrownJavelin;
import com.aoe2mod.item.RangedBoost;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * v911 (like RoN): no counter bonuses any more. Only Cave Spider poison, Nordic Troops' projectile reduction and each unit's table damage for projectiles.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class CombatEvents {
    public static final String BOOSTED_TAG = "aoe2_boosted";

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        if (event.getSource().getDirectEntity() != attacker) return;   // melee hits only
        if (attacker instanceof com.aoe2mod.entity.AoeUnitEntity ca0 && ca0.getUnit().id.equals("cave_spider"))
            event.getEntity().addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, com.aoe2mod.game.HordeMonsters.POISON_TICKS, com.aoe2mod.game.HordeMonsters.POISON_LEVEL));   // Cave Spider: poison
    }

    /** Nordic Troops (mod's own trait): projectiles deal only 65% damage. */
    @SubscribeEvent
    public static void onHuskarlShot(LivingHurtEvent event) {
        if (event.getEntity() instanceof com.aoe2mod.entity.AoeUnitEntity u && u.getUnit().id.equals("nordic_troops")
                && event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)) {
            event.setAmount(event.getAmount() * (0.65F));      // v907: Nordic Troops (Hearth Troop style): high pierce armor, 65%
        }
    }

    /** Arrows from units' bows/crossbows are multiplied by that weapon's damage factor. */
    @SubscribeEvent
    public static void onArrowJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (!(arrow.getOwner() instanceof LivingEntity shooter)) return;
        if (arrow.getPersistentData().getBoolean(BOOSTED_TAG)) return;
        if (shooter instanceof com.aoe2mod.entity.AoeUnitEntity bu && com.aoe2mod.unit.Balance.damage(bu.getUnit()) >= 0.0D) {     // v540: exact table damage
            float exact = (float) (com.aoe2mod.unit.Balance.damage(bu.getUnit()) + bu.getSmithProj());
            if (bu.getUnit().id.equals("pillager") && bu.getVehicle() instanceof com.aoe2mod.entity.AoeUnitEntity rv && com.aoe2mod.entity.AoeUnitEntity.isRavager(rv.getUnit().id)) {
                exact *= 1.0F + 2.0F / 6.0F;                                                        // v909 RoN: a Pillager riding a Ravager +2 damage (over base 6), arrows explode on hit
                RavagerEvents.markExplosive(arrow, bu.getOwnerUUID().orElse(null), rv.isSieged());
            }
            arrow.getPersistentData().putFloat(ArmorEvents.EXACT_TAG, exact);
            arrow.getPersistentData().putBoolean(BOOSTED_TAG, true);
            return;
        }
        if (arrow instanceof ThrownJavelin tj && tj.getKind() != 2) return;      // javelins / axes: no factor (cannonballs still use the gun factor)

        double multiplier = 1.0D;
        if (shooter.getMainHandItem().getItem() instanceof RangedBoost boost) {
            multiplier = boost.getArrowDamageMultiplier();
        } else if (shooter.getOffhandItem().getItem() instanceof RangedBoost boost) {
            multiplier = boost.getArrowDamageMultiplier();
        }
        if (multiplier != 1.0D) {
            arrow.setBaseDamage(arrow.getBaseDamage() * multiplier);
            arrow.getPersistentData().putBoolean(BOOSTED_TAG, true);
        }
    }
}

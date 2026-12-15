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
 * v911 (như RoN): không còn bonus khắc chế. Chỉ còn độc của Cave Spider, Nordic Troops giảm đạn và sát thương đúng bảng cho đạn của từng đơn vị.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class CombatEvents {
    public static final String BOOSTED_TAG = "aoe2_boosted";

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        if (event.getSource().getDirectEntity() != attacker) return;   // chỉ tính đòn cận chiến
        if (attacker instanceof com.aoe2mod.entity.AoeUnitEntity ca0 && ca0.getUnit().id.equals("cave_spider"))
            event.getEntity().addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, com.aoe2mod.game.HordeMonsters.POISON_TICKS, com.aoe2mod.game.HordeMonsters.POISON_LEVEL));   // Nhện Hang: độc
    }

    /** Nordic Troops (nét riêng của mod): đạn bắn chỉ còn 65% sát thương. */
    @SubscribeEvent
    public static void onHuskarlShot(LivingHurtEvent event) {
        if (event.getEntity() instanceof com.aoe2mod.entity.AoeUnitEntity u && u.getUnit().id.equals("nordic_troops")
                && event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)) {
            event.setAmount(event.getAmount() * (0.65F));      // v907: Nordic Troops (Hearth Troop style): high pierce armor, 65%
        }
    }

    /** Mũi tên bắn từ cung/nỏ của các đơn vị được nhân hệ số sát thương của vũ khí đó. */
    @SubscribeEvent
    public static void onArrowJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (!(arrow.getOwner() instanceof LivingEntity shooter)) return;
        if (arrow.getPersistentData().getBoolean(BOOSTED_TAG)) return;
        if (shooter instanceof com.aoe2mod.entity.AoeUnitEntity bu && com.aoe2mod.unit.Balance.damage(bu.getUnit()) >= 0.0D) {     // v540: sát thương đúng bảng
            float exact = (float) (com.aoe2mod.unit.Balance.damage(bu.getUnit()) + bu.getSmithProj());
            if (bu.getUnit().id.equals("pillager") && bu.getVehicle() instanceof com.aoe2mod.entity.AoeUnitEntity rv && com.aoe2mod.entity.AoeUnitEntity.isRavager(rv.getUnit().id)) {
                exact *= 1.0F + 2.0F / 6.0F;                                                        // v909 RoN: Pillager đang cưỡi Ravager +2 sát thương (trên 6 gốc), tên nổ khi trúng
                RavagerEvents.markExplosive(arrow, bu.getOwnerUUID().orElse(null), rv.isSieged());
            }
            arrow.getPersistentData().putFloat(ArmorEvents.EXACT_TAG, exact);
            arrow.getPersistentData().putBoolean(BOOSTED_TAG, true);
            return;
        }
        if (arrow instanceof ThrownJavelin tj && tj.getKind() != 2) return;      // lao / rìu: không nhân hệ số (đạn đại bác vẫn nhân hệ số của súng)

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

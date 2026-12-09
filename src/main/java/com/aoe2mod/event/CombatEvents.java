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
 * Cơ chế "khắc chế" kiểu AoE2: giáo/giáo dài/lạc đà khắc kỵ binh, thương xung phong,
 * cung/nỏ của từng đơn vị bắn mũi tên mạnh hơn.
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
        if (attacker instanceof com.aoe2mod.entity.AoeUnitEntity ba && com.aoe2mod.unit.Balance.has(ba.getUnit().id)) return;   // v540: 3 phe dùng bảng Warcraft 3, không cộng bonus vũ khí kiểu cũ

        // v829: the old AoE2 weapon-bonus table (spear / lancer / Huskarl / Ninja / Samurai / Watchman / Chieftains ... keyed on held items) was removed: none of those units exist any more and every current unit uses the Balance table above.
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

    /** Phần "bonus" (v408): sát thương cộng thêm của đòn khắc chế, kiểu AoE2 - giáp chỉ trừ vào phần tấn công thường, phần bonus tính riêng. */
    private static final java.util.Map<LivingEntity, float[]> BONUS = new java.util.WeakHashMap<>();   // {tỉ lệ bonus trong tổng, tick}

    /** Tỉ lệ bonus của đòn hiện tại (0 nếu không có); lấy ra là xóa. Dùng bởi ArmorEvents. */
    static float takeBonusShare(LivingEntity target) {
        float[] b = BONUS.remove(target);
        return b != null && b[1] == (float) target.level().getGameTime() ? b[0] : 0.0F;
    }
}

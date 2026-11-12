package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.ModConfig;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.registry.ModAttributes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Giáp cận chiến / giáp xuyên tách riêng (ARMOR = giáp cận chiến, PIERCE_ARMOR = giáp xuyên).
 * v404 (config aoe2DamageFormula, mặc định bật): sát thương lên lính / dân làng theo đúng luật AoE2:
 *     sát thương = max(tối thiểu, max(0, tấn công - giáp) + bonus khắc chế)        (tối thiểu = minimumDamage, mặc định 1)
 * tính SAU mọi hệ số khắc chế / bonus (handler này chạy cuối cùng ở LivingHurtEvent). Vì vanilla vẫn trừ giáp theo phần trăm sau sự kiện,
 * kết quả mong muốn được ghi lại rồi áp ở LivingDamageEvent (giữ nguyên tỉ lệ của các giảm sát thương khác như hiệu ứng Resistance).
 * Tắt config: giữ cách cũ (phần trăm của Minecraft, đạn dùng giáp xuyên).
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class ArmorEvents {
    private ArmorEvents() {}

    private static final Map<LivingEntity, float[]> PENDING = new WeakHashMap<>();     // {sát thương mong muốn, kết quả vanilla dự kiến, tick}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity e = event.getEntity();
        if (!(e instanceof AoeUnitEntity) && !(e instanceof VillagerUnit)) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_ARMOR)) return;
        boolean proj = event.getSource().is(DamageTypeTags.IS_PROJECTILE);
        AttributeInstance pierce = e.getAttribute(ModAttributes.PIERCE_ARMOR.get());
        float dmg = event.getAmount();
        if (dmg <= 0.0F) return;
        float tough = (float) e.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        float viaMelee = CombatRules.getDamageAfterAbsorb(dmg, (float) e.getArmorValue(), tough);
        if (ModConfig.AOE2_DAMAGE.get()) {
            double armor = proj && pierce != null ? pierce.getValue() : e.getArmorValue();
            float min = Math.min(dmg, ModConfig.MIN_DAMAGE.get().floatValue());
            float share = CombatEvents.takeBonusShare(e);          // phần bonus khắc chế không bị giáp thường trừ (AoE2)
            float bonus = dmg * share, baseDmg = dmg - bonus;
            float want = Math.max(min, Math.max(0.0F, baseDmg - (float) Math.max(0.0D, armor)) + bonus);
            PENDING.put(e, new float[]{want, viaMelee, e.level().getGameTime()});
            return;
        }
        if (!proj || pierce == null) return;
        float viaPierce = CombatRules.getDamageAfterAbsorb(dmg, (float) pierce.getValue(), tough);
        if (viaMelee > 0.0F) event.setAmount(dmg * viaPierce / viaMelee);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDamage(LivingDamageEvent event) {
        float[] p = PENDING.remove(event.getEntity());
        if (p == null || p[2] != (float) event.getEntity().level().getGameTime()) return;
        if (p[1] > 0.0F) event.setAmount(p[0] * event.getAmount() / p[1]);
        else event.setAmount(p[0]);
    }
}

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
        float wc3 = balanced(event, e, proj, dmg);
        if (wc3 >= 0.0F) {                                           // v540: mô hình Warcraft 3 cho 3 phe (unit/Balance)
            PENDING.put(e, new float[]{wc3, viaMelee, e.level().getGameTime()});
            return;
        }
        if (ModConfig.AOE2_DAMAGE.get()) {
            double armor = proj && pierce != null ? pierce.getValue() : e.getArmorValue();
            armor = Math.max(0.0D, armor) - com.aoe2mod.game.GloomZone.armorPenalty(e);          // v631: phạt Gloom thật (giáp có thể âm)
            float min = Math.min(dmg, ModConfig.MIN_DAMAGE.get().floatValue());
            float share = CombatEvents.takeBonusShare(e);          // phần bonus khắc chế không bị giáp thường trừ (AoE2)
            float bonus = dmg * share, baseDmg = dmg - bonus;
            float want = Math.max(min, Math.max(0.0F, baseDmg - (float) armor) + bonus);
            PENDING.put(e, new float[]{want, viaMelee, e.level().getGameTime()});
            return;
        }
        if (!proj || pierce == null) return;
        float viaPierce = CombatRules.getDamageAfterAbsorb(dmg, (float) pierce.getValue(), tough);
        if (viaMelee > 0.0F) event.setAmount(dmg * viaPierce / viaMelee);
    }

    /** Thẻ trên mũi tên / đạn: sát thương chính xác mong muốn (vanilla làm tròn lên theo vận tốc). */
    public static final String EXACT_TAG = "aoe2_exact_dmg";

    /**
     * Sát thương theo bảng Warcraft 3 nếu bên đánh hoặc bên bị đánh thuộc bảng cân bằng (hoặc là dân làng); -1 nếu không áp dụng.
     * = sát thương gốc x hệ số [loại đòn][loại giáp] x (giảm theo điểm giáp).
     */
    private static float balanced(LivingHurtEvent event, LivingEntity e, boolean proj, float dmg) {
        net.minecraft.world.entity.Entity src = event.getSource().getEntity();
        AoeUnitEntity atk = src instanceof AoeUnitEntity a ? a : null;
        com.aoe2mod.unit.Balance.Stat tb = e instanceof AoeUnitEntity tu ? com.aoe2mod.unit.Balance.of(tu.getUnit().id) : null;
        boolean atkBal = atk != null && com.aoe2mod.unit.Balance.has(atk.getUnit().id);
        if (tb == null && !(e instanceof VillagerUnit) && !atkBal) return -1.0F;
        float raw = dmg;
        if (proj && event.getSource().getDirectEntity() != null && event.getSource().getDirectEntity().getPersistentData().contains(EXACT_TAG))
            raw = event.getSource().getDirectEntity().getPersistentData().getFloat(EXACT_TAG);
        com.aoe2mod.unit.Balance.Atk at = atk != null ? com.aoe2mod.unit.Balance.atkOf(atk.getUnit(), proj) : proj ? com.aoe2mod.unit.Balance.Atk.PIERCE : com.aoe2mod.unit.Balance.Atk.NORMAL;
        com.aoe2mod.unit.Balance.Arm ar = tb != null ? tb.arm() : com.aoe2mod.unit.Balance.Arm.MEDIUM;
        double armor = com.aoe2mod.game.GloomZone.armorPenalty(e) * -1.0D + (tb != null || e instanceof VillagerUnit ? e.getArmorValue() : (proj && e.getAttribute(ModAttributes.PIERCE_ARMOR.get()) != null ? e.getAttributeValue(ModAttributes.PIERCE_ARMOR.get()) : e.getArmorValue()));
        return (float) Math.max(0.1D, raw * com.aoe2mod.unit.Balance.mult(at, ar) * com.aoe2mod.unit.Balance.armorFactor(armor));
    }

    /** Sát thương gai của Corpse Wagon trả lại mỗi đòn cận chiến. */
    public static final float CORPSE_SPIKES = 1.5F;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDamage(LivingDamageEvent event) {
        LivingEntity v = event.getEntity();
        net.minecraft.world.entity.Entity src = event.getSource().getEntity();
        if ((v instanceof AoeUnitEntity || v instanceof VillagerUnit) && (src instanceof AoeUnitEntity || src instanceof VillagerUnit))
            v.invulnerableTime = 0;      // v543: lính đánh lính không có khung miễn sát thương 0,5 giây của Minecraft (nhiều lính vây một mục tiêu mới đủ sát thương)
        if (v instanceof AoeUnitEntity wagon && wagon.getUnit().id.equals("corpse_wagon") && src instanceof LivingEntity hitter && hitter != wagon
                && event.getSource().getDirectEntity() == src && !event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)
                && !event.getSource().is(net.minecraft.world.damagesource.DamageTypes.THORNS)
                && !(hitter instanceof AoeUnitEntity hu && hu.getUnit().isSiege())) {
            hitter.invulnerableTime = 0;  // v545: gai trước xe Corpse Wagon đâm lại kẻ đánh cận chiến
            hitter.hurt(wagon.damageSources().thorns(wagon), CORPSE_SPIKES);
        }
        float[] p = PENDING.remove(event.getEntity());
        if (p != null && p[2] == (float) event.getEntity().level().getGameTime()) {
            if (p[1] > 0.0F) event.setAmount(p[0] * event.getAmount() / p[1]);
            else event.setAmount(p[0]);
        }
        if (v instanceof AoeUnitEntity wu && wu.getUnit().tags.contains("witch") && magicSource(event.getSource()))
            event.setAmount(event.getAmount() * WITCH_MAGIC_TAKEN);          // v804 (RoN): Witch kháng phép 60%
    }

    /** RoN Witch: magicDamageResist 0,6 -> nhận 40% sát thương phép. */
    public static final float WITCH_MAGIC_TAKEN = 0.4F;

    private static boolean magicSource(net.minecraft.world.damagesource.DamageSource s) {
        if (s.is(net.minecraft.tags.DamageTypeTags.WITCH_RESISTANT_TO)) return true;
        net.minecraft.world.entity.Entity a = s.getEntity();
        return a instanceof AoeUnitEntity u && com.aoe2mod.unit.Balance.of(u.getUnit().id) != null && com.aoe2mod.unit.Balance.of(u.getUnit().id).atk() == com.aoe2mod.unit.Balance.Atk.MAGIC;
    }
}

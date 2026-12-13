package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.ThrownJavelin;
import com.aoe2mod.item.RangedBoost;
import com.aoe2mod.registry.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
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

        ItemStack weapon = attacker.getMainHandItem();
        LivingEntity target = event.getEntity();

        // Spearman: +50% sát thương lên ngựa và người đang cưỡi ngựa
        if (weapon.is(ModItems.SPEARMAN_SPEAR.get()) && isMounted(target)) {
            bonus(event, 1.5F);
        }
        // Pikeman: +80% (mạnh hơn giáo thường)
        if (weapon.is(ModItems.PIKEMAN_PIKE.get()) && isMounted(target)) {
            bonus(event, 1.8F);
        }
        // Halberdier: +100% (mạnh nhất trong các loại giáo dài)
        if (weapon.is(ModItems.HALBERDIER_HALBERD.get()) && isMounted(target)) {
            bonus(event, 2.0F);
        }
        // Fire Lancer (Chinese): +90% / +110% lên kỵ binh, và đốt cháy mục tiêu 2 giây
        if (weapon.is(ModItems.FIRE_LANCER_SPEAR.get()) || weapon.is(ModItems.ELITE_FIRE_LANCER_SPEAR.get())) {
            boolean elite = weapon.is(ModItems.ELITE_FIRE_LANCER_SPEAR.get());
            if (isMounted(target)) bonus(event, (elite ? 2.1F : 1.9F));
            target.setSecondsOnFire(2);
            if (attacker instanceof com.aoe2mod.entity.AoeUnitEntity fa)
                com.aoe2mod.entity.ShotFx.fireJet(fa, target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D));   // luồng lửa phun ra rõ ràng
        }
        // Huskarl (Goths): +60% / +80% lên xạ thủ (cung, nỏ, kỵ cung, skirmisher)
        if ((weapon.is(ModItems.HUSKARL_SWORD.get()) || weapon.is(ModItems.ELITE_HUSKARL_SWORD.get())) && target instanceof com.aoe2mod.entity.AoeUnitEntity tu
                && (tu.getUnit().tags.contains("foot_archer") || tu.getUnit().tags.contains("cavalry_archer") || tu.getUnit().tags.contains("skirmisher"))) {
            bonus(event, (weapon.is(ModItems.ELITE_HUSKARL_SWORD.get()) ? 1.8F : 1.6F));
        }
        // Ninja (Japanese): x2 / x2.2 lên đơn vị rẻ không tốn vàng (dòng Scout, Spearman, Skirmisher)
        if ((weapon.is(ModItems.NINJA_SWORD.get()) || weapon.is(ModItems.ELITE_NINJA_SWORD.get())) && target instanceof com.aoe2mod.entity.AoeUnitEntity nu
                && TRASH_IDS.contains(nu.getUnit().id)) {
            bonus(event, (weapon.is(ModItems.ELITE_NINJA_SWORD.get()) ? 2.2F : 2.0F));
        }
        // Samurai (Japanese): sát thương lớn lên đơn vị riêng (unique unit) của civ khác
        if ((weapon.is(ModItems.SAMURAI_KATANA.get()) || weapon.is(ModItems.ELITE_SAMURAI_KATANA.get())) && target instanceof com.aoe2mod.entity.AoeUnitEntity su
                && isUniqueUnit(su.getUnit().id)) {
            bonus(event, (weapon.is(ModItems.ELITE_SAMURAI_KATANA.get()) ? 2.4F : 2.2F));
        }
        // Watchman (Britons, v426): khắc kỵ binh (Scout line x2.2 / Knight line x1.25; Elite x2.4 / x1.35) + sát thương thêm theo giáp xuyên của mục tiêu (0,5 / 0,75 mỗi điểm)
        if (attacker instanceof com.aoe2mod.entity.AoeUnitEntity wa && wa.getUnit().id.endsWith("watchman") && target instanceof com.aoe2mod.entity.AoeUnitEntity wt && event.getAmount() > 0.0F) {
            boolean elite = wa.getUnit().id.startsWith("elite_");
            float m = 1.0F;
            if (wt.getUnit().tags.contains("light_cavalry")) m = elite ? 2.4F : 2.2F;
            else if (wt.getUnit().id.equals("knight") || wt.getUnit().id.equals("cavalier") || wt.getUnit().id.equals("paladin")) m = elite ? 1.35F : 1.25F;
            net.minecraft.world.entity.ai.attributes.AttributeInstance pa = wt.getAttribute(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get());
            double pv = pa == null ? 0.0D : pa.getValue();
            if (pv > 0.0D) m += (float) (pv * (elite ? 0.75D : 0.5D) / event.getAmount());      // một bonus gộp (bonus() ghi đè phần chia sẻ nên không gọi hai lần)
            if (m > 1.0F) bonus(event, m);
        }
        // Chieftains (Vikings, v421): bộ binh (cả lính giáo) +5 sát thương lên kỵ binh, +4 lên lạc đà (thang mod x0,55)
        if (attacker instanceof com.aoe2mod.entity.AoeUnitEntity ca && ca.getUnit().tags.contains("infantry") && ca.ownerHasTech("chieftains")
                && target instanceof com.aoe2mod.entity.AoeUnitEntity ct && event.getAmount() > 0.0F) {
            float flat = ct.getUnit().tags.contains("camel") ? 2.2F : ct.getUnit().tags.contains("cavalry") ? 2.75F : 0.0F;
            if (flat > 0.0F) bonus(event, 1.0F + flat / event.getAmount());
        }
        // Camel Rider: +60% sát thương lên kỵ binh (lạc đà khắc ngựa)
        if (weapon.is(ModItems.CAMEL_RIDER_SCIMITAR.get()) && isMounted(target)) {
            bonus(event, 1.6F);
        }
        // Knight: +60% khi đang cưỡi ngựa (xung phong); Steppe Lancer: +30%
        if (weapon.is(ModItems.KNIGHT_LANCE.get()) && attacker.getVehicle() instanceof AbstractHorse) {
            bonus(event, 1.6F);
        }
        if (weapon.is(ModItems.KNIGHT_SWORD.get()) && attacker.getVehicle() instanceof AbstractHorse) {
            bonus(event, 1.25F);          // kiếm khi cưỡi ngựa: +25%
        }
        if (weapon.is(ModItems.STEPPE_LANCER_LANCE.get()) && attacker.getVehicle() instanceof AbstractHorse) {
            bonus(event, 1.3F);
        }
        // Imperial Age (Stable)
        if (weapon.is(ModItems.HEAVY_CAMEL_RIDER_SCIMITAR.get()) && isMounted(target)) {
            bonus(event, 1.9F);           // lạc đà hạng nặng khắc kỵ binh
        }
        if (weapon.is(ModItems.PALADIN_LANCE.get()) && attacker.getVehicle() instanceof AbstractHorse) {
            bonus(event, 1.7F);
        }
        if (weapon.is(ModItems.PALADIN_SWORD.get()) && attacker.getVehicle() instanceof AbstractHorse) {
            bonus(event, 1.3F);
        }
        if (weapon.is(ModItems.HUSSAR_SWORD.get()) && attacker.getVehicle() instanceof AbstractHorse) {
            bonus(event, 1.5F);
        }
        if (weapon.is(ModItems.ELITE_STEPPE_LANCER_LANCE.get()) && attacker.getVehicle() instanceof AbstractHorse) {
            bonus(event, 1.4F);
        }
        // Light Cavalry +35%, Cavalier +50% khi đang cưỡi ngựa
        if (weapon.is(ModItems.LIGHT_CAVALRY_SWORD.get()) && attacker.getVehicle() instanceof AbstractHorse) {
            bonus(event, 1.35F);
        }
        if (weapon.is(ModItems.CAVALIER_SWORD.get()) && attacker.getVehicle() instanceof AbstractHorse) {
            bonus(event, 1.5F);
        }
        // Cataphract (Byzantines): +30% / +40% khi đang cưỡi ngựa
        if (weapon.is(ModItems.CATAPHRACT_SWORD.get()) && attacker.getVehicle() instanceof AbstractHorse) {
            bonus(event, 1.3F);
        }
        if (weapon.is(ModItems.ELITE_CATAPHRACT_SWORD.get()) && attacker.getVehicle() instanceof AbstractHorse) {
            bonus(event, 1.4F);
        }
        // Scout Cavalry: +40% sát thương khi đang cưỡi ngựa (xung phong)
        if (weapon.is(ModItems.SCOUT_CAVALRY_LANCE.get()) && attacker.getVehicle() instanceof AbstractHorse) {
            bonus(event, 1.4F);
        }
    }




    /** Đơn vị riêng của các civ (trừ Samurai): mục tiêu của bonus Samurai. */
    private static final java.util.Set<String> UNIQUE_IDS = java.util.Set.of("longbowman", "elite_longbowman", "mangudai", "elite_mangudai", "throwing_axeman",
            "elite_throwing_axeman", "cataphract", "elite_cataphract", "woad_raider", "elite_woad_raider", "chu_ko_nu", "elite_chu_ko_nu", "huskarl", "elite_huskarl", "berserk", "elite_berserk");

    /** Đơn vị rẻ không tốn vàng: mục tiêu của bonus Ninja. */
    private static final java.util.Set<String> TRASH_IDS = java.util.Set.of("scout_cavalry", "light_cavalry", "hussar", "spearman", "pikeman", "halberdier", "skirmisher", "elite_skirmisher");

    static boolean isUniqueUnit(String id) { return UNIQUE_IDS.contains(id); }

    /** Japanese: Kỵ Cung gây thêm sát thương lên cung thủ (cung, nỏ, kỵ cung; không tính Skirmisher). */
    @SubscribeEvent
    public static void onJapaneseCavArcher(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof com.aoe2mod.entity.AoeUnitEntity shooter) || !(event.getSource().getDirectEntity() instanceof AbstractArrow)) return;
        if (!"japanese".equals(shooter.getCivId()) || !shooter.getUnit().tags.contains("cavalry_archer")) return;
        if (event.getEntity() instanceof com.aoe2mod.entity.AoeUnitEntity tu && !tu.getUnit().tags.contains("skirmisher")
                && (tu.getUnit().tags.contains("foot_archer") || tu.getUnit().tags.contains("cavalry_archer"))) {
            event.setAmount(event.getAmount() + 0.7F);
        }
    }

    /** Huskarl gần như miễn nhiễm đạn bắn: sát thương từ đạn (mũi tên, lao, đạn chì...) chỉ còn 55% (Elite 40%). */
    @SubscribeEvent
    public static void onHuskarlShot(LivingHurtEvent event) {
        if (event.getEntity() instanceof com.aoe2mod.entity.AoeUnitEntity u && (u.getUnit().id.endsWith("huskarl") || u.getUnit().id.equals("nordic_troops"))
                && event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)) {
            event.setAmount(event.getAmount() * (u.getUnit().id.startsWith("elite_") ? 0.40F : u.getUnit().id.equals("nordic_troops") ? 0.65F : 0.55F));      // v907: Nordic Troops (Hearth Troop style): high pierce armor, 65%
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

    /** Phần "bonus" (v408): sát thương cộng thêm của đòn khắc chế, kiểu AoE2 - giáp chỉ trừ vào phần tấn công thường, phần bonus tính riêng. */
    private static final java.util.Map<LivingEntity, float[]> BONUS = new java.util.WeakHashMap<>();   // {tỉ lệ bonus trong tổng, tick}

    private static void bonus(LivingHurtEvent event, float mult) {
        if (mult > 1.0F && event.getEntity() instanceof com.aoe2mod.entity.AoeUnitEntity tu && event.getSource().getEntity() instanceof LivingEntity at) {
            ItemStack w = at.getMainHandItem();
            String cls = w.is(ModItems.SPEARMAN_SPEAR.get()) || w.is(ModItems.PIKEMAN_PIKE.get()) || w.is(ModItems.HALBERDIER_HALBERD.get()) ? "spear"
                    : w.is(ModItems.CAMEL_RIDER_SCIMITAR.get()) || w.is(ModItems.HEAVY_CAMEL_RIDER_SCIMITAR.get()) ? "camel" : "other";
            mult = 1.0F + (mult - 1.0F) * (1.0F - com.aoe2mod.unit.BonusArmor.resist(tu.getUnit().id, cls));      // giáp chống bonus riêng (Cataphract...)
        }
        float after = event.getAmount() * mult;
        event.setAmount(after);
        if (mult > 1.0F) BONUS.put(event.getEntity(), new float[]{(mult - 1.0F) / mult, event.getEntity().level().getGameTime()});
    }

    /** Tỉ lệ bonus của đòn hiện tại (0 nếu không có); lấy ra là xóa. Dùng bởi ArmorEvents. */
    static float takeBonusShare(LivingEntity target) {
        float[] b = BONUS.remove(target);
        return b != null && b[1] == (float) target.level().getGameTime() ? b[0] : 0.0F;
    }

    private static boolean isMounted(LivingEntity e) {
        return e instanceof AbstractHorse || e.getVehicle() instanceof AbstractHorse;
    }
}

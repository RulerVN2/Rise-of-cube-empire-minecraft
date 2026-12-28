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
 * Melee and pierce armour separated (ARMOR = melee, PIERCE_ARMOR = pierce).
 * v404 (config aoe2DamageFormula, default on): damage to soldiers / villagers follows the AoE2 rule:
 *     damage = max(minimum, max(0, attack - armour) + counter bonus)        (minimum = minimumDamage, default 1)
 * computed AFTER every counter / bonus factor (this handler runs last in LivingHurtEvent). Since vanilla still subtracts armour by percent after the event,
 * the wanted result is recorded and applied in LivingDamageEvent (keeping the ratio of other reductions like the Resistance effect).
 * Config off: the old way (Minecraft percent, projectiles use pierce armour).
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class ArmorEvents {
    private ArmorEvents() {}

    private static final Map<LivingEntity, float[]> PENDING = new WeakHashMap<>();     // {wanted damage, expected vanilla result, tick}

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
        if (wc3 >= 0.0F) {                                           // v540: Warcraft 3 model for 3 factions (unit/Balance)
            PENDING.put(e, new float[]{wc3, viaMelee, e.level().getGameTime()});
            return;
        }
        if (ModConfig.AOE2_DAMAGE.get()) {
            double armor = proj && pierce != null ? pierce.getValue() : e.getArmorValue();
            armor = Math.max(0.0D, armor);
            float min = Math.min(dmg, ModConfig.MIN_DAMAGE.get().floatValue());
            float want = Math.max(min, Math.max(0.0F, dmg - (float) armor));
            PENDING.put(e, new float[]{want, viaMelee, e.level().getGameTime()});
            return;
        }
        if (!proj || pierce == null) return;
        float viaPierce = CombatRules.getDamageAfterAbsorb(dmg, (float) pierce.getValue(), tough);
        if (viaMelee > 0.0F) event.setAmount(dmg * viaPierce / viaMelee);
    }

    /** Tag on arrows / shots: exact wanted damage (vanilla rounds up by velocity). */
    public static final String EXACT_TAG = "aoe2_exact_dmg";

    /**
     * RoN damage (v911) if attacker or victim is in the balance table (or is a villager); -1 if not applicable.
     * = base damage x (1 - armour%) x (1 - ranged resistance).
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
        // v911 (like RoN): damage x (1 - Minecraft armour%) x (1 - ranged resistance for projectiles); magic ignores armour
        double armorMul = at == com.aoe2mod.unit.Balance.Atk.MAGIC ? 1.0D
                : com.aoe2mod.unit.Balance.armorFactor(e.getArmorValue(), e.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
        double rangedMul = proj && tb != null ? 1.0D - com.aoe2mod.unit.Balance.rangedResist(tb) : 1.0D;
        return (float) Math.max(0.1D, raw * armorMul * rangedMul);
    }

    /** Corpse Wagon thorn damage returned per melee hit. */
    public static final float CORPSE_SPIKES = 1.5F;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDamage(LivingDamageEvent event) {
        LivingEntity v = event.getEntity();
        net.minecraft.world.entity.Entity src = event.getSource().getEntity();
        if ((v instanceof AoeUnitEntity || v instanceof VillagerUnit) && (src instanceof AoeUnitEntity || src instanceof VillagerUnit))
            v.invulnerableTime = 0;      // v543: soldier vs soldier has no Minecraft 0.5 s invulnerability frame (so many soldiers on one target do full damage)
        if (v instanceof AoeUnitEntity wagon && wagon.getUnit().id.equals("corpse_wagon") && src instanceof LivingEntity hitter && hitter != wagon
                && event.getSource().getDirectEntity() == src && !event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)
                && !event.getSource().is(net.minecraft.world.damagesource.DamageTypes.THORNS)
                && !(hitter instanceof AoeUnitEntity hu && hu.getUnit().isSiege())) {
            hitter.invulnerableTime = 0;  // v545: the spikes on the Corpse Wagon's front stab melee attackers back
            hitter.hurt(wagon.damageSources().thorns(wagon), CORPSE_SPIKES);
        }
        float[] p = PENDING.remove(event.getEntity());
        if (p != null && p[2] == (float) event.getEntity().level().getGameTime()) {
            if (p[1] > 0.0F) event.setAmount(p[0] * event.getAmount() / p[1]);
            else event.setAmount(p[0]);
        }
        if (v instanceof AoeUnitEntity wu && wu.getUnit().tags.contains("witch") && magicSource(event.getSource()))
            event.setAmount(event.getAmount() * WITCH_MAGIC_TAKEN);          // v804 (RoN): Witch 60% magic resistance
    }

    /** RoN Witch: magicDamageResist 0.6 -> takes 40% magic damage. */
    public static final float WITCH_MAGIC_TAKEN = 0.4F;

    private static boolean magicSource(net.minecraft.world.damagesource.DamageSource s) {
        if (s.is(net.minecraft.tags.DamageTypeTags.WITCH_RESISTANT_TO)) return true;
        net.minecraft.world.entity.Entity a = s.getEntity();
        return a instanceof AoeUnitEntity u && com.aoe2mod.unit.Balance.of(u.getUnit().id) != null && com.aoe2mod.unit.Balance.of(u.getUnit().id).atk() == com.aoe2mod.unit.Balance.Atk.MAGIC;
    }
}

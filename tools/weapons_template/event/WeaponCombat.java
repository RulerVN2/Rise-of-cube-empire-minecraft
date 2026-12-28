package com.aoe2weapons.event;

import com.aoe2weapons.WeaponList;
import com.aoe2weapons.WeaponsMod;
import com.aoe2weapons.entity.ThrownJavelin;
import com.aoe2weapons.item.RangedBoost;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Mechanics tied to the weapon ITSELF (no AoE2 unit needed): spears / camels hit cavalry harder, lances hit harder while mounted,
 * Fire Lancer sets targets on fire, bows / crossbows multiply arrow damage. Numbers taken automatically from the main mod (WeaponList).
 */
@Mod.EventBusSubscriber(modid = WeaponsMod.MODID)
public class WeaponCombat {
    private static final String BOOSTED_TAG = "aoe2weapons_boosted";

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        if (event.getSource().getDirectEntity() != attacker) return;
        var key = ForgeRegistries.ITEMS.getKey(attacker.getMainHandItem().getItem());
        if (key == null || !WeaponsMod.MODID.equals(key.getNamespace())) return;
        String id = key.getPath();
        LivingEntity target = event.getEntity();
        float mult = 1.0F;
        Float vm = WeaponList.VS_MOUNTED.get(id);
        if (vm != null && isMounted(target)) mult *= vm;
        Float wr = WeaponList.WHEN_RIDING.get(id);
        if (wr != null && attacker.getVehicle() instanceof AbstractHorse) mult *= wr;
        if (id.endsWith("fire_lancer_spear")) {                       // Fire Lancer: +90% / +110% on cavalry and 2 s of fire
            if (isMounted(target)) mult *= id.startsWith("elite_") ? 2.1F : 1.9F;
            target.setSecondsOnFire(2);
        }
        if (mult != 1.0F) event.setAmount(event.getAmount() * mult);
    }

    /** Arrows from a bow / crossbow with a factor (RangedBoost) get the damage multiplier. */
    @SubscribeEvent
    public static void onArrowJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof AbstractArrow arrow) || arrow instanceof ThrownJavelin) return;
        if (!(arrow.getOwner() instanceof LivingEntity shooter)) return;
        if (arrow.getPersistentData().getBoolean(BOOSTED_TAG)) return;
        double multiplier = 1.0D;
        if (shooter.getMainHandItem().getItem() instanceof RangedBoost boost) multiplier = boost.getArrowDamageMultiplier();
        else if (shooter.getOffhandItem().getItem() instanceof RangedBoost boost) multiplier = boost.getArrowDamageMultiplier();
        if (multiplier != 1.0D) {
            arrow.setBaseDamage(arrow.getBaseDamage() * multiplier);
            arrow.getPersistentData().putBoolean(BOOSTED_TAG, true);
        }
    }

    private static boolean isMounted(LivingEntity e) {
        return e instanceof AbstractHorse || e.getVehicle() instanceof AbstractHorse;
    }
}

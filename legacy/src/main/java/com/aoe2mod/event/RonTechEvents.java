package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.BuildingDefense;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/**
 * v810 — hiệu ứng của các công nghệ lấy từ Reign of Nether (Piglin, Horde, enchant của Villager).
 * Phần lớn khả năng "bật tay" của RoN được làm thành hiệu ứng tự động cho đơn giản.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class RonTechEvents {
    private RonTechEvents() {}

    private static boolean foe(LivingEntity of, UUID owner, LivingEntity e) {
        return of.level().getServer() != null && owner != null && e != of && BuildingDefense.isFoe(of.level().getServer(), owner, e);
    }

    private static String id(LivingEntity e) { return e instanceof AoeUnitEntity u ? u.getUnit().id : ""; }

    /** v823 RoN Cleaving Flails: the Marauder's big hit also hits the 2 nearest enemies within 2 blocks of the target for 2 less damage and stuns them 1 s. */
    public static void cleave(AoeUnitEntity a, LivingEntity target) {
        UUID owner = a.getOwnerUUID().orElse(null);
        if (owner == null || !a.ownerHasTech("cleaving_flails") || !(a.level() instanceof ServerLevel sl)) return;
        float dmg = Math.max(1.0F, (float) a.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) - 2.0F);
        var near = new java.util.ArrayList<>(sl.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(2.0D), e -> e != target && foe(a, owner, e)));
        near.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(a)));
        for (int i = 0; i < Math.min(2, near.size()); i++) {
            LivingEntity e = near.get(i);
            if (e.hurt(a.damageSources().mobAttack(a), dmg)) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 6));
        }
    }

    /** v904 War Bear: cú vả quét mọi kẻ địch trong 2.5 block quanh mục tiêu (tối đa 6, mỗi con 75% sát thương), hất lùi; mục tiêu và các con bị trúng đều choáng 1.5 s. */
    public static final int BEAR_STUN_TICKS = 30;
    public static final double BEAR_RADIUS = 2.5D;

    public static void bearSwipe(AoeUnitEntity a, LivingEntity target) {
        UUID owner = a.getOwnerUUID().orElse(null);
        if (!(a.level() instanceof ServerLevel sl)) return;
        stunAny(target, BEAR_STUN_TICKS);
        knock(a, target, 0.9D);
        if (owner != null) {
            float dmg = (float) a.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * 0.75F;
            var near = new java.util.ArrayList<>(sl.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(BEAR_RADIUS), e -> e != target && e != a && foe(a, owner, e)));
            near.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(target)));
            for (int i = 0; i < Math.min(6, near.size()); i++) {
                LivingEntity e = near.get(i);
                e.invulnerableTime = 0;
                if (e.hurt(a.damageSources().mobAttack(a), dmg)) { stunAny(e, BEAR_STUN_TICKS); knock(a, e, 0.6D); }
            }
        }
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 3, 1.0D, 0.2D, 1.0D, 0.0D);
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, target.getX(), target.getY() + 0.3D, target.getZ(), 14, 1.2D, 0.2D, 1.2D, 0.2D);
        a.playSound(net.minecraft.sounds.SoundEvents.POLAR_BEAR_WARNING, 1.2F, 0.8F);
        a.playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
    }

    private static void stunAny(LivingEntity e, int ticks) {
        if (e instanceof AoeUnitEntity u) u.stun(ticks);
        else e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 9, false, true));
    }

    private static void knock(AoeUnitEntity a, LivingEntity e, double k) {
        double dx = e.getX() - a.getX(), dz = e.getZ() - a.getZ();
        e.knockback(k, -dx, -dz);
    }

    /** v827 Lava Tank: a fire cone in front of the tank (about 40 degrees either side of the target, out to its range): every foe inside takes the table damage and burns for 3 s. */
    public static void flame(AoeUnitEntity a, LivingEntity target) {
        UUID owner = a.getOwnerUUID().orElse(null);
        if (owner == null || !(a.level() instanceof ServerLevel sl)) return;
        com.aoe2mod.entity.ShotFx.fireJet(a, target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D));
        double reach = com.aoe2mod.unit.Balance.range(a.getUnit()) + a.getCivRange() + 1.0D;
        net.minecraft.world.phys.Vec3 dir = new net.minecraft.world.phys.Vec3(target.getX() - a.getX(), 0.0D, target.getZ() - a.getZ());
        if (dir.lengthSqr() < 1.0E-4D) return;
        dir = dir.normalize();
        float dmg = (float) (com.aoe2mod.unit.Balance.damage(a.getUnit()) + a.getSmithProj());
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, a.getBoundingBox().inflate(reach, 2.0D, reach), x -> foe(a, owner, x))) {
            double dx = e.getX() - a.getX(), dz = e.getZ() - a.getZ(), d = Math.sqrt(dx * dx + dz * dz);
            if (d > reach + e.getBbWidth() * 0.5D) continue;
            if (d > 1.5D && (dx * dir.x + dz * dir.z) / d < 0.75D) continue;                 // outside the cone
            if (e.hurt(a.damageSources().mobAttack(a), dmg)) e.setSecondsOnFire(3);
        }
    }

    /** Gọi từ AoeUnitEntity.doHurtTarget khi đòn cận chiến trúng. */
    public static void onMeleeHit(AoeUnitEntity a, LivingEntity target) {
        UUID owner = a.getOwnerUUID().orElse(null);
        if (owner == null || !(a.level() instanceof ServerLevel sl)) return;
        String u = a.getUnit().id;
        if (u.equals("flittermass_swarm")) a.heal((float) a.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * 0.5F);      // v818 Siphon: heals half of the damage it deals
        if (u.equals("witherborn")) target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));        // v815 RoN Witherborn: hits wither
        if (u.equals("magma_cube") && a.slimeSize() >= 2) target.setRemainingFireTicks(40 * a.slimeSize());      // v823 RoN MagmaCubeUnit.doHurtTarget: burns 40 ticks per size
    }

    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {                              // Charred Bones: Wither Skeleton miễn nhiễm lửa thường (không miễn dung nham)
        if (event.getEntity() instanceof AoeUnitEntity v && v.getUnit().id.equals("wither_skeleton") && v.ownerHasTech("fire_resistance")
                && (event.getSource().is(DamageTypes.IN_FIRE) || event.getSource().is(DamageTypes.ON_FIRE))) {
            v.clearFire();
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel sl)) return;
        var src = event.getSource();
        if (victim instanceof AoeUnitEntity v) {
            String vid = v.getUnit().id;
            if (vid.equals("piglin_brute") && src.is(DamageTypeTags.IS_PROJECTILE) && com.aoe2mod.ability.UnitAbilities.on(v, "shield"))   // v815 RoN Toggle Shield (button)
                event.setAmount(event.getAmount() * (float) (1.0D - com.aoe2mod.ability.UnitAbilities.SHIELD_RESIST));
        }
        if (victim.getPersistentData().getLong("aoe2_breached") > sl.getGameTime()) event.setAmount(event.getAmount() * 1.2F);   // Breaching: giáp yếu đi
        if (!(src.getEntity() instanceof AoeUnitEntity a)) return;
        UUID owner = a.getOwnerUUID().orElse(null);
        if (owner == null) return;
        String u = a.getUnit().id;
        if (a.getUnit().tags.contains("mage") && (a.ownerHasTech("zeal") || a.ownerHasTech("arcane_surge"))) event.setAmount(event.getAmount() * 1.25F);      // Zeal: pháp sư +25% sát thương
        if (src.getDirectEntity() == a && a.getUnit().tags.contains("infantry") && a.ownerHasTech("breaching") && foe(a, owner, victim))
            victim.getPersistentData().putLong("aoe2_breached", sl.getGameTime() + 100L);                                 // đòn cận chiến đánh dấu 5 giây
        if (u.equals("ghast") && a.ownerHasTech("soul_fireballs"))                                                      // Soul Fireballs: lửa hồn làm chậm quanh điểm trúng
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, victim.getBoundingBox().inflate(3.0D)))
                if (e == victim || foe(a, owner, e)) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel sl) || sl.getServer() == null) return;
        if (!(event.getSource().getEntity() instanceof AoeUnitEntity k)) return;
        UUID owner = k.getOwnerUUID().orElse(null);
        if (owner == null || !foe(k, owner, victim)) return;
        String kid = k.getUnit().id;
        if (kid.equals("piglin_headhunter") && k.ownerHasTech("greedy_tridents") && victim instanceof AoeUnitEntity vu) {       // Greedy Tridents: tiền thưởng
            var st = com.aoe2mod.unit.Balance.of(vu.getUnit().id);
            int bounty = Math.max(3, st == null ? 3 : (int) Math.round(st.gold() * 0.15D));
            ServerPlayer p = sl.getServer().getPlayerList().getPlayer(owner);
            if (p != null) ResourceData.add(p, ResourceType.GOLD, bounty);
            else com.aoe2mod.game.Economy.add(sl.getServer(), owner, ResourceType.GOLD, bounty);
        }
        if (kid.equals("drowned") && (victim instanceof com.aoe2mod.entity.VillagerUnit
                || (victim instanceof AoeUnitEntity pv && pv.getUnit().id.startsWith("piglin_")))) {                    // v815 RoN Drowned: zombify Villagers and Piglins
            Mob[] out = new Mob[1];
            com.aoe2mod.block.OwnedBlockEntity.spawnAtFor(sl, BlockPos.containing(victim.position()), owner,
                    com.aoe2mod.tech.Techs.resolve(com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).techs(owner), "zombie"), out);
        }
        if ((kid.equals("slime") || kid.equals("slime_small")) && k.ownerHasTech("slime_conversion")                            // Slimy Conversion: kẻ bị Slime hạ hóa thành Slime
                && (victim instanceof AoeUnitEntity || victim instanceof com.aoe2mod.entity.VillagerUnit)) {
            Mob[] out = new Mob[1];
            com.aoe2mod.block.OwnedBlockEntity.spawnAtFor(sl, BlockPos.containing(victim.position()), owner, victim.getBbHeight() >= 1.7F ? "slime" : "slime_small", out);
            sl.sendParticles(ParticleTypes.ITEM_SLIME, victim.getX(), victim.getY() + 0.5D, victim.getZ(), 16, 0.4D, 0.4D, 0.4D, 0.05D);
        }
    }
}

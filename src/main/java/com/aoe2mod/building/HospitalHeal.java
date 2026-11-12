package com.aoe2mod.building;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.UUID;

/** Xenon Hospital (Byzantines): mỗi giây hồi 0.5 máu cho quân / dân làng / chủ đứng quanh công trình (Monk hồi 1.5 máu/giây, nên chậm hơn 3 lần). */
public final class HospitalHeal {
    public static final double RADIUS = 8.0D;
    public static final float HEAL = 0.5F;

    private HospitalHeal() {}

    public static void tick(ServerLevel level, OwnedBlockEntity be) {
        if (level.getGameTime() % 20 != (be.getBlockPos().getX() & 15) || !BuildingHealth.isBuilding(be)) return;
        UUID owner = be.getOwner();
        AABB box = new AABB(be.getBlockPos()).inflate(RADIUS, 4.0D, RADIUS);
        List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && e.getHealth() < e.getMaxHealth() && mine(e, owner));
        for (LivingEntity e : near) {
            e.heal(HEAL);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, e.getX(), e.getY() + e.getBbHeight() * 0.6D, e.getZ(), 2, 0.25, 0.3, 0.25, 0.0);
        }
    }

    private static boolean mine(LivingEntity e, UUID owner) {
        if (e instanceof Player p) return p.getUUID().equals(owner);
        if (e instanceof AoeUnitEntity u) return u.getOwnerUUID().filter(owner::equals).isPresent();
        if (e instanceof VillagerUnit v) return v.getOwnerUUID().filter(owner::equals).isPresent();
        return false;
    }
}

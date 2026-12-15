package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.core.particles.ParticleTypes;
import com.aoe2mod.civ.CivData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Cừu và lợn như trong AoE2: trung lập cho tới khi có đơn vị (lính, dân làng hoặc người chơi) đứng gần.
 * Ai ở gần nhất thì chúng thuộc về người đó; phe khác đến gần hơn thì chúng bị chuyển sang. Gà không bị ảnh hưởng.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class LivestockEvents {
    public static final String OWNER_TAG = "Aoe2Owner";
    private static final double RANGE = 6.0D;
    /** Celts: lính (không phải dân làng) trong tầm này chiếm cả gia súc của phe địch, ưu tiên hơn đơn vị gần hơn. */
    private static final double CELT_RANGE = 12.0D;

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity animal = event.getEntity();
        if (!(animal instanceof Sheep) && !(animal instanceof Pig)) return;
        if (animal.level().isClientSide || animal.tickCount % 40 != 0) return;

        LivingEntity best = null;
        UUID bestOwner = null;
        double bestDist = Double.MAX_VALUE;
        boolean bestCelt = false;
        for (LivingEntity e : animal.level().getEntitiesOfClass(LivingEntity.class, animal.getBoundingBox().inflate(CELT_RANGE),
                x -> x != animal && x.isAlive())) {
            UUID owner = ownerOf(e);
            if (owner == null) continue;
            double d = e.distanceToSqr(animal);
            boolean celt = e instanceof AoeUnitEntity u && "celts".equals(u.getCivId());   // bonus Celts: tầm 12 block, ưu tiên cao nhất
            if (!celt && d > RANGE * RANGE) continue;
            if (celt && d > CELT_RANGE * CELT_RANGE) continue;
            if ((celt && !bestCelt) || (celt == bestCelt && d < bestDist)) {
                bestDist = d;
                best = e;
                bestOwner = owner;
                bestCelt = celt;
            }
        }
        if (best == null) return;
        if (animal instanceof Sheep sheep && animal.level() instanceof ServerLevel sl0) {   // lông cừu theo màu chủ
            ServerPlayer op = sl0.getServer().getPlayerList().getPlayer(bestOwner);
            if (op != null) {
                net.minecraft.world.item.DyeColor dye = CivData.getColor(op).dye();
                if (sheep.getColor() != dye) sheep.setColor(dye);
            }
        }
        UUID current = getOwner(animal);
        if (!bestOwner.equals(current)) {
            animal.getPersistentData().putUUID(OWNER_TAG, bestOwner);
            if (animal.level() instanceof ServerLevel sl) {
                sl.sendParticles(bestCelt && current != null ? ParticleTypes.ENCHANT : ParticleTypes.HAPPY_VILLAGER, animal.getX(), animal.getY() + 1.0D, animal.getZ(), 6, 0.3, 0.4, 0.3, 0.0);
            }
        }
    }

    @Nullable
    private static UUID ownerOf(LivingEntity e) {
        if (e instanceof Player p) return p.isSpectator() ? null : p.getUUID();
        if (e instanceof AoeUnitEntity u) return u.getOwnerUUID().orElse(null);
        if (e instanceof VillagerUnit v) return v.getOwnerUUID().orElse(null);
        return null;
    }

    /** Chủ hiện tại của cừu/lợn, hoặc null nếu trung lập. */
    @Nullable
    public static UUID getOwner(LivingEntity animal) {
        return animal.getPersistentData().hasUUID(OWNER_TAG) ? animal.getPersistentData().getUUID(OWNER_TAG) : null;
    }
}

package com.aoe2mod.building;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;
import java.util.UUID;

/**
 * v712: like RoN, soldiers garrisoned in a tower still SHOW on the roof. The real soldiers stay in storage (Garrison) as before; this only builds
 * "display copies": unowned copies with no AI, invulnerable, no collision, at most 5. Display copies are never saved:
 * on world reload EntityJoinLevelEvent discards them, and Garrison.tick rebuilds them.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class GarrisonDisplay {
    private GarrisonDisplay() {}

    public static final String TAG = "aoe2_gdisp";

    public static boolean towerLike(AreaKind k) {
        return k == AreaKind.WATCH_TOWER || k == AreaKind.GUARD_TOWER || k == AreaKind.KEEP || k == AreaKind.DARK_TOWER;
    }

    public static int wanted(OwnedBlockEntity be) { return Math.min(5, be.garrison.size()); }

    /** Delete old display copies then rebuild to match the garrison storage. */
    public static void sync(ServerLevel level, OwnedBlockEntity be) {
        if (!towerLike(be.getKind())) return;
        clear(level, be);
        AABB box = be.hitbox();
        if (box == null) return;
        int n = wanted(be);
        double cx = (box.minX + box.maxX) / 2.0D, cz = (box.minZ + box.maxZ) / 2.0D, y = box.maxY;
        if (be.getKind() == AreaKind.WATCH_TOWER) y = box.minY + 15.0D;         // v718: roof removed, soldiers stand on the wooden floor (layer y=14, floor surface y=15)
        else if (be.getKind() == AreaKind.DARK_TOWER) y = box.minY + 11.0D;     // Nether: blackstone floor at layer y=10, railing at layer 11
        else if (be.getKind() == AreaKind.GUARD_TOWER) y = box.minY + 16.0D;    // guard tower floor at layer y=15
        for (int i = 0; i < n; i++) {
            CompoundTag t = be.garrison.list().get(i).copy();
            t.remove("Owner");                                    // unowned: no population, can't be selected / attacked
            Optional<EntityType<?>> type = EntityType.by(t);
            if (type.isEmpty()) continue;
            Entity e = type.get().create(level);
            if (!(e instanceof AoeUnitEntity m)) continue;        // soldiers only (villagers in towers don't show)
            m.load(t);
            m.setUUID(UUID.randomUUID());                         // UUID differs from the real soldier in storage (the old UUID is reused when leaving the tower)
            double a = Math.PI * 2.0D * i / Math.max(1, n);
            double r = n == 1 ? 0.0D : 0.9D;
            m.moveTo(cx + Math.cos(a) * r, y, cz + Math.sin(a) * r, (float) Math.toDegrees(a) + 90.0F, 0.0F);
            m.setNoAi(true);
            m.setInvulnerable(true);
            m.setSilent(true);
            m.setNoGravity(true);
            m.noPhysics = true;
            m.setTarget(null);
            m.getPersistentData().putBoolean(TAG, true);
            spawning = true;
            try { level.addFreshEntity(m); } finally { spawning = false; }
            be.garrisonDisplay.add(m.getUUID());
        }
    }

    public static void clear(ServerLevel level, OwnedBlockEntity be) {
        for (UUID id : be.garrisonDisplay) {
            Entity e = level.getEntity(id);
            if (e != null) e.discard();
        }
        be.garrisonDisplay.clear();
    }

    private static boolean spawning;

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        // discard display copies read back from disk (not built by sync()): Garrison.tick builds new ones
        if (!event.getLevel().isClientSide && !spawning && event.getEntity().getPersistentData().getBoolean(TAG)) event.setCanceled(true);
    }
}

package com.aoe2mod.game;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

import java.util.List;
import java.util.UUID;

/** v786 (like RoN): villagers near the Town Center are called up as Militia; leaving the Town Center area they turn back into villagers.
 *  Differs from RoN: a finished Governor Center (Villager's Mill) is needed to unlock. */
public final class MilitiaConversion {
    public static final String TAG = "aoe2_called_militia";
    /** Max distance to the Town Center (horizontal, blocks). */
    public static final int RANGE = 30;
    /** Extended Muster (Governor Center research). */
    public static final int RANGE_EXTENDED = 40;

    private MilitiaConversion() {}

    public static boolean hasGovernorCenter(ServerLevel sl, UUID owner) {
        for (OwnedBlockEntity be : AreaRegistry.coresOf(sl, owner))
            if (be.getKind() == AreaKind.MILL && BuildingHealth.isBuilding(be)) return true;
        return false;
    }

    public static int range(ServerLevel sl, UUID owner) {
        return com.aoe2mod.tech.MonkTech.has(sl.getServer(), owner, "extended_muster") ? RANGE_EXTENDED : RANGE;
    }

    public static boolean nearTownCenter(ServerLevel sl, UUID owner, net.minecraft.core.BlockPos pos) {
        int r = range(sl, owner);
        for (OwnedBlockEntity be : AreaRegistry.coresOf(sl, owner)) {
            if (be.getKind() != AreaKind.TOWN_CENTER || !BuildingHealth.isBuilding(be)) continue;
            double dx = be.getBlockPos().getX() - pos.getX(), dz = be.getBlockPos().getZ() - pos.getZ();
            if (dx * dx + dz * dz <= (double) r * r) return true;
        }
        return false;
    }

    /** Player's order. Returns the number of villagers turned into Militia; messages the player. */
    public static int call(ServerPlayer p, List<VillagerUnit> villagers) {
        if (!(p.level() instanceof ServerLevel sl) || villagers.isEmpty()) return 0;
        if (com.aoe2mod.civ.Owners.civ(sl.getServer(), p.getUUID()) != com.aoe2mod.civ.Civ.HUMAN
                || !hasGovernorCenter(sl, p.getUUID())) {
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.aoe2.militia.need"), true);
            return 0;
        }
        int n = 0;
        for (VillagerUnit v : villagers) {
            if (!v.isAlive() || !nearTownCenter(sl, p.getUUID(), v.blockPosition())) continue;
            Mob[] out = new Mob[1];
            OwnedBlockEntity.spawnAtFor(sl, v.blockPosition(), p.getUUID(), "militia", out);
            if (out[0] == null) continue;
            out[0].addTag(TAG);
            v.discard();
            n++;
        }
        p.displayClientMessage(net.minecraft.network.chat.Component.translatable(n == 0 ? "message.aoe2.militia.far" : "message.aoe2.militia.ok", n), true);
        return n;
    }

    /** Every second: called-up Militia that left the Town Center area (or lost the Town Center) turn back into villagers. */
    public static void tick(AoeUnitEntity u) {
        if (u.level().isClientSide() || u.tickCount < 100 || u.tickCount % 20 != 0 || !u.getTags().contains(TAG) || !u.isAlive()) return;
        if (!(u.level() instanceof ServerLevel sl)) return;
        UUID owner = u.getOwnerUUID().orElse(null);
        if (owner == null || nearTownCenter(sl, owner, u.blockPosition())) return;
        backToVillager(sl, u, owner);
    }

    public static Mob backToVillager(ServerLevel sl, AoeUnitEntity u, UUID owner) {
        Mob[] out = new Mob[1];
        OwnedBlockEntity.spawnAtFor(sl, u.blockPosition(), owner, "villager", out);
        u.discard();
        return out[0];
    }
}

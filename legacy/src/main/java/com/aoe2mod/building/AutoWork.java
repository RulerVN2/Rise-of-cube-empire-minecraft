package com.aoe2mod.building;

import com.aoe2mod.block.DepositBlock;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.DepositKind;
import com.aoe2mod.economy.GatherRates;
import com.aoe2mod.economy.Profession;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.UUID;

/** AoE2 style: after an economy building finishes, the villagers who built it go gather resources nearby (Lumber Camp -> chop wood...). */
public final class AutoWork {
    private AutoWork() {}

    private static final int SEARCH = 24;

    /** Called when building `core` (type `kind`) of `owner` has just finished. */
    public static void onBuilt(ServerLevel level, BlockPos core, AreaKind kind, UUID owner) {
        if (owner == null) return;
        Profession job;
        BlockPos site;
        switch (kind) {
            case LUMBER_CAMP -> { job = Profession.LUMBERJACK; site = nearest(level, core, ResourceType.WOOD); }
            case MINING_CAMP -> {
                BlockPos gold = nearest(level, core, ResourceType.GOLD);
                if (gold != null) { job = Profession.GOLD_MINER; site = gold; }
                else { job = Profession.LUMBERJACK; site = nearest(level, core, ResourceType.WOOD); }
            }
            case MILL -> { job = Profession.FARMER; site = nearest(level, core, ResourceType.FOOD); }
            default -> { return; }
        }
        if (site == null) return;
        List<VillagerUnit> builders = level.getEntitiesOfClass(VillagerUnit.class, new AABB(core).inflate(SEARCH + 8.0D),
                v -> v.isAlive() && core.equals(v.getBuildSite()) && owner.equals(v.getOwnerUUID().orElse(null)));
        for (VillagerUnit v : builders) {
            v.setProfession(job);
            v.setWorkSite(site);
        }
    }

    /** For the scripted AI: the resource block of `type` nearest `core` (as when a camp finishes). */
    public static BlockPos nearestDeposit(ServerLevel level, BlockPos core, ResourceType type) { return nearest(level, core, type); }

    /** Resource block of `type` nearest `core` (within SEARCH blocks); for stone only exposed blocks. */
    private static BlockPos nearest(ServerLevel level, BlockPos core, ResourceType type) {
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -SEARCH; dx <= SEARCH; dx++) {
            for (int dz = -SEARCH; dz <= SEARCH; dz++) {
                for (int dy = -4; dy <= 10; dy++) {
                    p.set(core.getX() + dx, core.getY() + dy, core.getZ() + dz);
                    if (!level.hasChunkAt(p)) continue;
                    BlockState st = level.getBlockState(p);
                    if (st.isAir()) continue;
                    GatherRates.Gain g = GatherRates.forBlock(st);
                    if (g == null || g.type() != type) continue;
                    if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, p)) continue;
                    if (type == ResourceType.FOOD && st.getBlock() instanceof DepositBlock d && d.kind == DepositKind.FISH) continue;
                    if (type == ResourceType.STONE && !exposed(level, p)) continue;
                    double d2 = p.distSqr(core);
                    if (d2 < bd) { bd = d2; best = p.immutable(); }
                }
            }
        }
        return best;
    }

    private static boolean exposed(ServerLevel level, BlockPos p) {
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            if (!level.getBlockState(p.relative(d)).isSolidRender(level, p.relative(d))) return true;
        }
        return false;
    }
}

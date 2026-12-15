package com.aoe2mod.game;

import com.aoe2mod.block.ConstructionSiteBlockEntity;
import com.aoe2mod.building.AutoWork;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.economy.Profession;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * AI kinh tế đơn giản cho các ô kịch bản không có người ngồi (mỗi giây một lần):
 * cheat tài nguyên (nếu bật), cử dân làng tới xây công trường theo số thợ cài sẵn, rồi chia dân rảnh đi làm theo bảng tỉ lệ nghề.
 * Quân do trigger lập (TaskForce) không do class này lo.
 */
public final class AiDirector {
    private AiDirector() {}

    private static final ResourceType[] ORDER = {ResourceType.FOOD, ResourceType.WOOD, ResourceType.GOLD, ResourceType.STONE};

    public static void tick(MinecraftServer server, ScenarioData sc, ScenarioState st) {
        ServerLevel ow = server.overworld();
        MatchData md = MatchData.get(server);
        for (int slot = 1; slot <= ScenarioData.SLOTS; slot++) {
            if (!sc.activeSlot(slot) || md.slots[slot - 1].player != null) continue;       // chỉ ô không có người ngồi
            ScenarioData.AiCfg cfg = sc.ai[slot - 1];
            if (!cfg.enabled) continue;
            UUID owner = ScenarioData.syntheticOwner(slot);
            cheat(server, st, cfg, slot, owner);
            List<VillagerUnit> vs = new ArrayList<>();
            for (Entity e : ow.getAllEntities()) if (e instanceof VillagerUnit v && v.isAlive() && v.getOwnerUUID().filter(owner::equals).isPresent()) vs.add(v);
            if (vs.isEmpty()) continue;
            assignBuilders(ow, vs, owner, cfg.builders);
            assignJobs(ow, vs, owner, jobsFor(st, cfg, slot));
        }
    }

    private static int[] jobsFor(ScenarioState st, ScenarioData.AiCfg cfg, int slot) {
        return st.jobs[slot - 1] != null ? st.jobs[slot - 1] : cfg.jobs;
    }

    private static void cheat(MinecraftServer server, ScenarioState st, ScenarioData.AiCfg cfg, int slot, UUID owner) {
        boolean on = st.cheat[slot - 1] == 0 ? cfg.cheat : st.cheat[slot - 1] == 1;
        if (!on) return;
        int rate = st.cheatRate[slot - 1] > 0 ? st.cheatRate[slot - 1] : cfg.cheatRate;      // mỗi loại, mỗi phút
        st.cheatCarry[slot - 1] += rate / 60.0D;
        int whole = (int) st.cheatCarry[slot - 1];
        if (whole <= 0) return;
        st.cheatCarry[slot - 1] -= whole;
        for (ResourceType t : ORDER) Economy.add(server, owner, t, whole);
    }

    /** Mỗi công trường chưa xong của AI cần đủ `need` dân đang đi xây; thiếu thì lấy dân gần nhất (chưa đi xây chỗ khác). */
    private static void assignBuilders(ServerLevel ow, List<VillagerUnit> vs, UUID owner, int need) {
        for (ConstructionSiteBlockEntity site : AreaRegistry.activeSites(ow)) {
            if (!owner.equals(site.getOwner())) continue;
            BlockPos pos = site.getBlockPos();
            int have = 0;
            for (VillagerUnit v : vs) if (pos.equals(v.getBuildSite())) have++;
            while (have < need) {
                VillagerUnit best = null;
                double bd = Double.MAX_VALUE;
                for (VillagerUnit v : vs) {
                    if (v.getBuildSite() != null || v.getCarried() > 0 && v.getCarried() >= v.carryCapacity()) continue;
                    double d = v.blockPosition().distSqr(pos);
                    if (d < bd) { bd = d; best = v; }
                }
                if (best == null) break;
                best.setWorkSite(null);
                best.setProfession(Profession.IDLE);
                best.setBuildSite(pos);
                best.getNavigation().stop();
                have++;
            }
        }
    }

    private static Profession profFor(ResourceType t) {
        return switch (t) { case WOOD -> Profession.LUMBERJACK; case GOLD -> Profession.GOLD_MINER; case STONE -> Profession.STONE_MINER; default -> Profession.FARMER; };
    }

    /** Chia dân (không đang xây) theo tỉ trọng nghề; mỗi giây giao tối đa 2 dân rảnh việc để khỏi quét map quá nhiều. */
    private static void assignJobs(ServerLevel ow, List<VillagerUnit> vs, UUID owner, int[] jobs) {
        int sum = 0;
        for (int j : jobs) sum += j;
        if (sum <= 0) return;
        List<VillagerUnit> workers = new ArrayList<>();
        for (VillagerUnit v : vs) if (v.getBuildSite() == null) workers.add(v);
        if (workers.isEmpty()) return;
        Map<ResourceType, Integer> have = new HashMap<>();
        List<VillagerUnit> idle = new ArrayList<>();
        for (VillagerUnit v : workers) {
            Profession p = v.getProfession();
            if (p == Profession.IDLE || p.resource == null) idle.add(v);
            else have.merge(p.resource, 1, Integer::sum);
        }
        int total = workers.size();
        int given = 0;
        for (VillagerUnit v : idle) {
            if (given >= 2) break;
            ResourceType pick = null;
            double bestGap = -1.0D;
            for (int i = 0; i < 4; i++) {                                           // loại đang thiếu nhiều nhất so với tỉ lệ
                double want = total * (double) jobs[i] / sum;
                double gap = want - have.getOrDefault(ORDER[i], 0);
                if (jobs[i] > 0 && gap > bestGap) { bestGap = gap; pick = ORDER[i]; }
            }
            if (pick == null) return;
            BlockPos home = dropNear(ow, owner, v.blockPosition(), pick);
            if (home == null) continue;                                              // chưa có chỗ nộp: chưa giao việc
            BlockPos site = AutoWork.nearestDeposit(ow, home, pick);
            if (site == null) continue;
            v.setProfession(profFor(pick));
            v.setWorkSite(site);
            have.merge(pick, 1, Integer::sum);
            given++;
        }
    }

    /** Công trình của AI gần dân nhất nhận loại tài nguyên này (Town Center, Lumber/Mining Camp, Mill). */
    private static BlockPos dropNear(ServerLevel ow, UUID owner, BlockPos from, ResourceType t) {
        return AreaRegistry.nearestDrop(ow, from, owner, t, 160.0D);
    }
}

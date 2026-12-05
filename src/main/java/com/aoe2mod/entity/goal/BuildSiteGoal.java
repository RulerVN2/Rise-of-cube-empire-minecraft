package com.aoe2mod.entity.goal;

import com.aoe2mod.block.ConstructionSiteBlockEntity;
import com.aoe2mod.building.BuildingExits;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Dân làng được lệnh xây: đi tới mép công trường, rồi đứng đó "đóng búa" (vung tay, tiếng gỗ, bụi) cho tới khi công trình xong.
 * Công trường chỉ dựng thêm lớp khi có thợ (xem ConstructionSiteBlockEntity). Xong việc thì tự trở lại nghề cũ.
 */
public class BuildSiteGoal extends Goal {
    private final VillagerUnit villager;
    private int repath;
    private int swing;
    private int lost;
    private int stuck;
    private boolean wasBlocked;

    public BuildSiteGoal(VillagerUnit villager) {
        this.villager = villager;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() { return villager.getBuildSite() != null && !villager.level().isClientSide; }

    @Override public boolean canContinueToUse() { return canUse(); }

    @Override
    public void start() { lost = 0; repath = 0; }

    @Override
    public void stop() {
        villager.setBuildingNow(false);
        villager.setActivity(VillagerUnit.ACT_IDLE, 0);
    }

    /** Công trường chưa xong (cần thợ) của cùng chủ gần nhất trong 14 block, ví dụ đoạn tường kế tiếp. */
    private BlockPos nextSite(ServerLevel level) {
        java.util.UUID owner = villager.getOwnerUUID().orElse(null);
        if (owner == null) return null;
        BlockPos best = null;
        double bd = 14.0D * 14.0D;
        for (ConstructionSiteBlockEntity s : com.aoe2mod.economy.AreaRegistry.activeSites(level)) {
            if (!owner.equals(s.getOwner()) || !s.needsBuilders()) continue;
            double d = s.area().getCenter().distanceToSqr(villager.position());
            if (d < bd) { bd = d; best = s.getBlockPos(); }
        }
        return best;
    }

    @Override
    public void tick() {
        BlockPos site = villager.getBuildSite();
        if (site == null || !(villager.level() instanceof ServerLevel level)) return;
        if (!(level.getBlockEntity(site) instanceof ConstructionSiteBlockEntity be) || be.isFinished()) {
            if (++lost > 20) {                                      // công trình xong (hoặc bị hủy): như AoE2, tự sang công trường chưa xong gần nhất, không thì trở lại việc cũ
                BlockPos next = villager.buildQueue.poll();             // v685: công trường xếp hàng (Shift) trước, rồi mới tới công trường gần nhất
                if (next == null) next = nextSite(level);
                villager.setBuildSite(next);
                lost = 0;
            }
            villager.setBuildingNow(false);
            return;
        }
        lost = 0;
        if (wasBlocked && !be.isBlocked()) { repath = 0; stuck = 0; }                // vừa hết vướng: dựng lại đường ngay, đừng đợi
        wasBlocked = be.isBlocked();
        net.minecraft.world.phys.AABB fp = be.area();
        Vec3 pos = villager.position();
        villager.getLookControl().setLookAt(fp.getCenter().x, site.getY() + 1.5D, fp.getCenter().z);
        double gx = Math.max(Math.max(fp.minX - pos.x, 0.0D), pos.x - fp.maxX), gz = Math.max(Math.max(fp.minZ - pos.z, 0.0D), pos.z - fp.maxZ);
        double gap2 = gx * gx + gz * gz;
        boolean near = gap2 <= 2.4D * 2.4D && Math.abs(pos.y - site.getY()) <= 6.0D;     // sát móng công trình
        if (!near && gap2 <= 5.0D * 5.0D && villager.getNavigation().isDone()) {         // không tới sát được (vướng cây, dốc, vật cản): đứng gần ~5 block cũng được, đừng để công trường tự dừng
            if (++stuck > 30) near = true;
        } else if (near || gap2 > 5.0D * 5.0D) {
            stuck = 0;
        }
        villager.setActivity(near ? VillagerUnit.ACT_BUILDING : VillagerUnit.ACT_MOVING, Math.round(be.progress() * 100.0F));
        if (!near) {
            villager.setBuildingNow(false);
            if (--repath <= 0) {
                repath = 12;
                double px = Math.max(fp.minX - 1.0D, Math.min(fp.maxX + 1.0D, pos.x)), pz = Math.max(fp.minZ - 1.0D, Math.min(fp.maxZ + 1.0D, pos.z));
                if (px > fp.minX && px < fp.maxX && pz > fp.minZ && pz < fp.maxZ) {          // đang ở trong vùng: đẩy ra mép gần nhất
                    double l = px - fp.minX, r = fp.maxX - px, t = pz - fp.minZ, d = fp.maxZ - pz, m = Math.min(Math.min(l, r), Math.min(t, d));
                    if (m == l) px = fp.minX - 1.0D; else if (m == r) px = fp.maxX + 1.0D; else if (m == t) pz = fp.minZ - 1.0D; else pz = fp.maxZ + 1.0D;
                }
                BlockPos p = BuildingExits.standNear(level, (int) Math.floor(px), (int) Math.floor(pz), site.getY());
                if (p == null) p = BuildingExits.approachPoint(level, site, be.half(), villager.blockPosition());
                if (p != null) villager.moveToSmart(p, 1.15D, 0);
            }
            return;
        }
        villager.getNavigation().stop();
        villager.setBuildingNow(true);
        if (++swing % 6 == 0) {
            villager.swing(InteractionHand.MAIN_HAND);
            level.playSound(null, villager.blockPosition(), swing % 12 == 0 ? SoundEvents.WOOD_HIT : SoundEvents.ANVIL_PLACE,
                    SoundSource.NEUTRAL, 0.35F, 1.1F + villager.getRandom().nextFloat() * 0.3F);
            double hx = villager.getX() + (site.getX() + 0.5D - villager.getX()) * 0.3D, hz = villager.getZ() + (site.getZ() + 0.5D - villager.getZ()) * 0.3D;
            level.sendParticles(ParticleTypes.CRIT, hx, villager.getY() + 1.1D, hz, 3, 0.15D, 0.1D, 0.15D, 0.02D);
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState()),
                    hx, villager.getY() + 0.9D, hz, 5, 0.2D, 0.2D, 0.2D, 0.05D);
            if (swing % 12 != 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hx, villager.getY() + 1.1D, hz, 3, 0.12D, 0.1D, 0.12D, 0.1D);      // búa gõ đinh: tia lửa nhỏ
            if (swing % 18 == 0) level.sendParticles(ParticleTypes.CLOUD, hx, villager.getY() + 0.2D, hz, 3, 0.3D, 0.05D, 0.3D, 0.01D);
        }
    }
}

package com.aoe2mod.entity.goal;

import com.aoe2mod.block.ConstructionSiteBlockEntity;
import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.building.EngineerCharges;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * War Engineer (Chinese). Ưu tiên: (1) đặt thuốc nổ lên công trình kẻ thù được lệnh, (2) xây tường được lệnh, (3) rảnh thì sửa vũ khí công thành của mình / đồng minh gần đó.
 * Thuốc nổ: mỗi 15 giây mới chuẩn bị được một bọc; công trình đã có bọc thì không đặt thêm. Sửa chữa: 6 máu / giây, nhanh hơn dân làng (dân làng không sửa được).
 */
public class EngineerGoal extends Goal {
    public static final int CHARGE_RELOAD = 300;
    public static final float REPAIR_PER_SECOND = 6.0F;

    private final AoeUnitEntity e;
    private int mode;                 // 1 thuốc nổ, 2 xây, 3 sửa
    private int scan;
    private int repath;
    private int lost;
    private int swing;
    private AoeUnitEntity patient;

    public EngineerGoal(AoeUnitEntity e) {
        this.e = e;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (e.level().isClientSide || e.getOwnerUUID().isEmpty()) return false;
        if (e.getChargeTarget() != null) { mode = 1; return true; }
        if (e.getBuildSite() != null) { mode = 2; return true; }
        if (e.getRally() == null && ++scan >= 20) {
            scan = 0;
            patient = findPatient();
            if (patient != null) { mode = 3; return true; }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return switch (mode) {
            case 1 -> e.getChargeTarget() != null;
            case 2 -> e.getBuildSite() != null && e.getChargeTarget() == null;
            case 3 -> patient != null && patient.isAlive() && patient.getHealth() < patient.getMaxHealth()
                    && e.getRally() == null && e.getChargeTarget() == null && e.getBuildSite() == null;
            default -> false;
        };
    }

    @Override public void start() { repath = 0; lost = 0; }

    @Override
    public void stop() {
        e.setBuildingNow(false);
        patient = null;
        mode = 0;
    }

    private AoeUnitEntity findPatient() {
        UUID owner = e.getOwnerUUID().orElse(null);
        List<AoeUnitEntity> near = e.level().getEntitiesOfClass(AoeUnitEntity.class, e.getBoundingBox().inflate(16.0D),
                u -> u != e && u.isAlive() && u.getUnit().isSiege() && u.getHealth() < u.getMaxHealth()
                        && (owner != null && owner.equals(u.getOwnerUUID().orElse(null)) || e.isAlliedTo(u)));
        AoeUnitEntity best = null;
        double bd = Double.MAX_VALUE;
        for (AoeUnitEntity u : near) {
            double d = u.distanceToSqr(e);
            if (d < bd) { bd = d; best = u; }
        }
        return best;
    }

    private void goNear(Vec3 p, double speed) {
        if (--repath <= 0) {
            repath = 10;
            e.getNavigation().moveTo(p.x, p.y, p.z, speed);
        }
    }

    private void tell(String key) {
        if (e.level() instanceof ServerLevel sl) {
            ServerPlayer p = e.getOwnerUUID().map(id -> sl.getServer().getPlayerList().getPlayer(id)).orElse(null);
            if (p != null) p.displayClientMessage(Component.translatable(key), true);
        }
    }

    @Override
    public void tick() {
        if (!(e.level() instanceof ServerLevel level)) return;
        switch (mode) {
            case 1 -> tickCharge(level);
            case 2 -> tickBuild(level);
            case 3 -> tickRepair(level);
            default -> {}
        }
    }

    // ------------------------------------------------------------ thuốc nổ
    private void tickCharge(ServerLevel level) {
        BlockPos core = e.getChargeTarget();
        OwnedBlockEntity be = BuildingHealth.at(level, core);
        UUID owner = e.getOwnerUUID().orElse(null);
        if (be == null || !BuildingHealth.isEnemy(level, owner, be)) { e.setChargeTarget(null); return; }
        Vec3 cp = BuildingHealth.closestPoint(be, e.position());
        double dx = cp.x - e.getX(), dz = cp.z - e.getZ();
        e.getLookControl().setLookAt(cp.x, cp.y + 1.0D, cp.z);
        if (dx * dx + dz * dz > 2.4D * 2.4D) { goNear(cp, 1.15D); return; }
        e.getNavigation().stop();
        if (EngineerCharges.has(level, core)) {
            tell("message.aoe2.engineer.has_charge");
            e.setChargeTarget(null);
            return;
        }
        if (e.getChargeCooldown() > 0) {
            if (e.tickCount % 60 == 0) tell("message.aoe2.engineer.reload");
            return;
        }
        if (!EngineerCharges.place(level, core, owner)) { e.setChargeTarget(null); return; }
        e.setChargeCooldown(CHARGE_RELOAD);
        e.setChargeTarget(null);
        e.swing(InteractionHand.MAIN_HAND);
        tell("message.aoe2.engineer.placed");
        Vec3 away = e.position().subtract(cp);
        away = away.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, -1.0D) : away.normalize();
        Vec3 flee = e.position().add(away.scale(7.0D));
        e.getNavigation().moveTo(flee.x, flee.y, flee.z, 1.3D);
    }

    // ------------------------------------------------------------ xây tường
    private void tickBuild(ServerLevel level) {
        BlockPos site = e.getBuildSite();
        if (!(level.getBlockEntity(site) instanceof ConstructionSiteBlockEntity be) || be.isFinished()) {
            e.setBuildingNow(false);
            if (++lost > 20) {                                      // xong đoạn này: tự sang đoạn tường chưa xong gần nhất
                e.setBuildSite(nextSite(level));
                lost = 0;
            }
            return;
        }
        lost = 0;
        AABB fp = be.area();
        Vec3 pos = e.position();
        e.getLookControl().setLookAt(fp.getCenter().x, site.getY() + 1.5D, fp.getCenter().z);
        double gx = Math.max(Math.max(fp.minX - pos.x, 0.0D), pos.x - fp.maxX), gz = Math.max(Math.max(fp.minZ - pos.z, 0.0D), pos.z - fp.maxZ);
        boolean near = gx * gx + gz * gz <= 2.6D * 2.6D && Math.abs(pos.y - site.getY()) <= 6.0D;
        if (!near) {
            e.setBuildingNow(false);
            double px = Math.max(fp.minX - 1.0D, Math.min(fp.maxX + 1.0D, pos.x)), pz = Math.max(fp.minZ - 1.0D, Math.min(fp.maxZ + 1.0D, pos.z));
            goNear(new Vec3(px, site.getY(), pz), 1.15D);
            return;
        }
        e.getNavigation().stop();
        e.setBuildingNow(true);
        if (++swing % 6 == 0) {
            e.swing(InteractionHand.MAIN_HAND);
            level.playSound(null, e.blockPosition(), swing % 12 == 0 ? SoundEvents.WOOD_HIT : SoundEvents.ANVIL_PLACE, SoundSource.NEUTRAL, 0.35F, 1.1F);
            level.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + 1.1D, e.getZ(), 3, 0.2D, 0.1D, 0.2D, 0.02D);
        }
    }

    private BlockPos nextSite(ServerLevel level) {
        UUID owner = e.getOwnerUUID().orElse(null);
        if (owner == null) return null;
        BlockPos best = null;
        double bd = 14.0D * 14.0D;
        for (ConstructionSiteBlockEntity s : com.aoe2mod.economy.AreaRegistry.activeSites(level)) {
            if (!owner.equals(s.getOwner()) || !s.needsBuilders()) continue;
            var k = s.building();
            if (k == null || !(k.core == com.aoe2mod.economy.AreaKind.PALISADE_WALL || k.core == com.aoe2mod.economy.AreaKind.STONE_WALL)) continue;
            double d = s.area().getCenter().distanceToSqr(e.position());
            if (d < bd) { bd = d; best = s.getBlockPos(); }
        }
        return best;
    }

    // ------------------------------------------------------------ sửa vũ khí công thành
    private void tickRepair(ServerLevel level) {
        e.getLookControl().setLookAt(patient, 30.0F, 30.0F);
        if (e.distanceToSqr(patient) > 3.2D * 3.2D) { goNear(patient.position(), 1.15D); return; }
        e.getNavigation().stop();
        if (e.tickCount % 10 == 0) {
            e.swing(InteractionHand.MAIN_HAND);
            patient.heal(REPAIR_PER_SECOND / 2.0F);
            level.sendParticles(ParticleTypes.CRIT, patient.getX(), patient.getY() + patient.getBbHeight() * 0.6D, patient.getZ(), 3, 0.3D, 0.3D, 0.3D, 0.05D);
            if (e.tickCount % 20 == 0) level.playSound(null, patient.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.NEUTRAL, 0.3F, 1.4F);
        }
    }
}

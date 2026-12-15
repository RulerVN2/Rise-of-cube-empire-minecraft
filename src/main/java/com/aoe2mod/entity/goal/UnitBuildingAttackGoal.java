package com.aoe2mod.entity.goal;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.building.BuildingHealth;
import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.UUID;

/**
 * Mọi lính trên bộ (bộ binh, kỵ binh, cung thủ, skirmisher, súng; không Monk, không máy công thành) đánh công trình địch khi người chơi ra lệnh
 * (chuột phải lên công trình, cùng đường lệnh với máy công thành: siegeTarget). Gặp lính địch thì dừng đánh công trình để chiến đấu (MeleeAttackGoal).
 * Cận chiến: 80% sát thương thường (+2 cho bộ binh có Arson), mỗi 1 giây một đòn. Lính tầm xa: đứng trong ~80% tầm bắn, bắn theo tốc độ bắn của chính nó, sát thương đạn 80% (tính giáp xuyên của công trình). Số liệu tự đặt, CHƯA cân bằng.
 */
public class UnitBuildingAttackGoal extends Goal {
    private final AoeUnitEntity unit;
    private int cooldown, repath, fail, repathGap = 10;
    private double lastGap = Double.MAX_VALUE;

    public UnitBuildingAttackGoal(AoeUnitEntity unit) {
        this.unit = unit;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public static boolean canAttackBuildings(AoeUnitEntity u) {
        var t = u.getUnit();
        return !t.isSiege() && !t.tags.contains("monk");
    }

    private OwnedBlockEntity building() {
        if (!(unit.level() instanceof ServerLevel sl) || unit.getSiegeTarget() == null) return null;
        UUID o = unit.getOwnerUUID().orElse(null);
        OwnedBlockEntity be = BuildingHealth.at(sl, unit.getSiegeTarget());
        if (be != null && o != null && BuildingHealth.isEnemy(sl, o, be)) return be;
        unit.setSiegeTarget(null);                                       // công trình đã sập / không còn là kẻ thù
        return null;
    }

    /**
     * v918 (như RoN getClosestGroundPos + isPosInsideBuilding(pos, 2)): đi tới một Ô ĐỨNG thật (sàn đặc, 2 ô trống, không phải nước) quanh móng công trình,
     * nằm trong tầm đánh của hitbox, gần lính nhất và còn đường tới; trước đây lính nhắm một điểm trên hitbox + 1 block, điểm đó hay nằm trong móng / bậc thang nên không có đường và lệnh bị bỏ sau ~1 giây.
     */
    private Vec3 standCell(OwnedBlockEntity be, double reach, boolean ranged) {
        net.minecraft.world.phys.AABB b = be.hitbox();
        if (b == null) return null;
        var lv = unit.level();
        double want = Math.max(1.0D, (ranged ? reach * 0.9D : reach) - 0.25D);
        int x0 = (int) Math.floor(b.minX - want - 1), x1 = (int) Math.ceil(b.maxX + want + 1), z0 = (int) Math.floor(b.minZ - want - 1), z1 = (int) Math.ceil(b.maxZ + want + 1);
        if ((x1 - x0) * (z1 - z0) > 6000) return null;
        java.util.List<net.minecraft.core.BlockPos> cells = new java.util.ArrayList<>();
        net.minecraft.core.BlockPos.MutableBlockPos f = new net.minecraft.core.BlockPos.MutableBlockPos();
        int baseY = (int) Math.floor(b.minY);
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            if (!lv.hasChunkAt(f.set(x, baseY, z))) continue;
            for (int y = baseY - 3; y <= baseY + 3; y++) {
                f.set(x, y, z);
                if (!lv.getBlockState(f).getCollisionShape(lv, f).isEmpty()) continue;
                net.minecraft.core.BlockPos below = f.below(), head = f.above();
                var bs = lv.getBlockState(below);
                if (bs.getCollisionShape(lv, below).isEmpty() || !bs.getFluidState().isEmpty() || !lv.getFluidState(f).isEmpty()) continue;
                if (!lv.getBlockState(head).getCollisionShape(lv, head).isEmpty()) continue;
                Vec3 c = new Vec3(x + 0.5D, y, z + 0.5D);
                if (BuildingHealth.distanceTo(be, c.add(0.0D, 0.5D, 0.0D)) > want) continue;
                cells.add(f.immutable());
            }
        }
        cells.sort(java.util.Comparator.comparingDouble(c -> c.distSqr(unit.blockPosition())));
        int tried = 0;
        for (net.minecraft.core.BlockPos c : cells) {
            if (++tried > 5) break;
            var path = unit.getNavigation().createPath(c, 0);
            if (path != null && path.canReach()) return Vec3.atBottomCenterOf(c);
        }
        return null;
    }

    @Override
    public boolean canUse() {
        LivingEntity t = unit.getTarget();
        return (t == null || !t.isAlive()) && building() != null;
    }

    @Override
    public boolean canContinueToUse() { return canUse(); }

    @Override
    public void start() { cooldown = 10; repath = 0; fail = 0; repathGap = 10; lastGap = Double.MAX_VALUE; }

    @Override
    public void stop() {
        unit.setAggressive(false);
        unit.getNavigation().stop();
    }

    @Override public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        OwnedBlockEntity be = building();
        if (be == null || !(unit.level() instanceof ServerLevel sl)) return;
        Vec3 cp = BuildingHealth.closestPoint(be, unit.position());
        double d = BuildingHealth.distanceTo(be, unit.position());
        boolean ranged = unit.getUnit().isRanged();
        boolean flame = unit.getUnit().id.equals("lava_tank");
        double reach = flame ? 4.5D : ranged ? Math.max(3.0D, (unit.getUnit().style.range + unit.getCivRange()) * 0.8D) : 1.7D + (unit.getVehicle() != null ? 0.7D : 0.0D);
        unit.getLookControl().setLookAt(cp.x, unit.getEyeY(), cp.z, 30.0F, 30.0F);
        if (d > reach) {
            unit.setAggressive(false);
            if (unit.getCommand() == com.aoe2mod.unit.UnitCommand.HOLD) return;
            if (--repath <= 0) {
                // v931 (RoN MeleeAttackBuildingGoal A1+A5): đường dựng lại mà không gần thêm thì giãn nhịp dựng lại gấp đôi (tối đa 100 tick) thay vì cứ 10 tick
                repathGap = d < lastGap - 0.3D ? 10 : Math.min(repathGap * 2, 100);
                lastGap = d;
                repath = repathGap;
                Vec3 stand = standCell(be, reach, ranged);
                if (stand == null) {                                      // no cell found: the old straight-line guess
                    Vec3 away = unit.position().subtract(cp);
                    away = away.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, 1.0D) : away.normalize();
                    stand = cp.add(away.scale(ranged ? reach * 0.85D : 1.0D));
                }
                boolean ok = com.aoe2mod.entity.RtsPath.moveTo(unit, stand.x, stand.y, stand.z, 1.15D);
                fail = ok ? 0 : fail + 1;
                if (fail > 6) {                                           // không tới được: bỏ lệnh
                    unit.setSiegeTarget(null);
                    fail = 0;
                }
            }
            return;
        }
        unit.getNavigation().stop();
        unit.setAggressive(true);
        if (--cooldown > 0) return;
        if (ranged) {                                                     // cung / skirmisher / súng: bắn vào công trình, tính giáp xuyên
            cooldown = Math.max(8, (int) Math.round(unit.getUnit().shootInterval / (1.0D + unit.getCivRate())));
            float pd = (float) (unit.getUnit().projDamage + unit.getSmithProj()) * 0.8F;
            if (flame) pd *= 2.1F;                                              // v827: Lava Tank: about 10 damage per second to buildings
            if (unit.getUnit().id.equals("boomhand_gunner")) pd *= 2.2F;      // v820: Boomhand: decent siege damage from mid range (~13 blocks)
            if (unit.getUnit().tags.contains("ship_longship")) pd += unit.getUnit().id.startsWith("elite_") ? 4.0F : 3.5F;      // Longship (v421): +7 / +8 lên công trình (thang mod x0,5)
            unit.swing(InteractionHand.MAIN_HAND, true);
            boolean gun = unit.getUnit().style == com.aoe2mod.unit.UnitType.Style.CANNON && !flame;
            if (flame) com.aoe2mod.entity.ShotFx.fireJet(unit, cp.add(0.0D, 0.5D, 0.0D));
            if (!flame) {
                unit.playSound(gun ? com.aoe2mod.registry.ModSounds.gunFire(unit.getUnit().id) : SoundEvents.ARROW_SHOOT, gun ? 0.9F : 0.8F, gun ? 1.0F : 0.9F + unit.getRandom().nextFloat() * 0.3F);
                com.aoe2mod.entity.ShotFx.shoot(unit, unit.getUnit().style, false);
            }
            sl.sendParticles(gun ? net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE : net.minecraft.core.particles.ParticleTypes.CRIT, cp.x, cp.y, cp.z, 5, 0.2D, 0.2D, 0.2D, 0.03D);
            BuildingHealth.damage(sl, be, Math.max(1.0F, pd), unit.getOwnerUUID().orElse(null), unit.position(), BuildingHealth.Hit.PIERCE);
            return;
        }
        cooldown = 20;
        float bd = (float) unit.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.8F * (float) com.aoe2mod.unit.Balance.buildingMult(unit.getUnit().id);   // v543: Raider phá công trình mạnh
        if (unit.getUnit().tags.contains("infantry") && unit.getOwnerUUID().isPresent()) {            // Goths: bộ binh +1 / +2 / +3 lên công trình (Feudal / Castle / Imperial)
            java.util.UUID ow = unit.getOwnerUUID().get();
            if ("goths".equals(com.aoe2mod.civ.TeamBonus.civOf(sl.getServer(), ow)))
                bd += Math.max(0, Math.min(3, com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).age(ow)));
        }
        if (unit.getUnit().tags.contains("infantry") && unit.ownerHasTech("arson")) bd += 2.0F;      // Arson: bộ binh +2 lên công trình
        unit.swing(InteractionHand.MAIN_HAND, true);
        unit.playSound(SoundEvents.SHIELD_BLOCK, 0.5F, 0.8F + unit.getRandom().nextFloat() * 0.4F);
        BuildingHealth.damage(sl, be, Math.max(1.0F, bd), unit.getOwnerUUID().orElse(null), unit.position(), BuildingHealth.Hit.MELEE);
    }
}

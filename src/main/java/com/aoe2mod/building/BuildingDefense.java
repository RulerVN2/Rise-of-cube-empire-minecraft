package com.aoe2mod.building;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.diplomacy.Stance;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.entity.SiegeBoulder;
import com.aoe2mod.entity.TowerArrow;
import com.aoe2mod.tech.PlayerTechData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Castle và dòng tháp tự bắn: cứ vài tick tìm kẻ địch (lính / dân / người chơi mà chủ đã đặt ENEMY trong menu ngoại giao, và quái vật) trong tầm,
 * rồi bắn tên (Bombard Tower: đạn đại bác nổ lan) từ đỉnh công trình. Chỉ số theo data.json của AoE2 (Attack 5/7/8/11, reload 2s, Bombard Tower 6s),
 * quy đổi như lính cung (x0,75). Mod KHÔNG có cơ chế garrison nên số tên mỗi lượt là mức cân bằng riêng (Watch/Guard 1, Keep 2, Castle 3).
 * Công nghệ University của chủ: Arrowslits +1 sát thương tháp, Murder Holes bỏ tầm tối thiểu, Siege Engineers (xem SiegeAttackGoal).
 */
public final class BuildingDefense {
    private BuildingDefense() {}

    /** Tầm tối thiểu (block, tính từ mép công trình): gần hơn thì không bắn được, trừ khi có Murder Holes. */
    public static final double MIN_RANGE = 2.5D;
    private static final double ARROW_SPEED = 2.6D;

    /** {tầm, sát thương AoE2 mỗi mũi, số mũi, hồi chiêu tick, tầm tối thiểu cho đạn nổ}. */
    private static double[] stats(AreaKind k) {
        return switch (k) {
            case TOWN_CENTER -> new double[]{24, 5, 0, 40, 0};      // v450: Town Center không có tên gốc: chỉ bắn khi có lính tầm xa garrison bên trong
            case WATCH_TOWER -> new double[]{26, 5, 1, 40, 0};
            case GUARD_TOWER -> new double[]{26, 7, 1, 40, 0};
            case KEEP -> new double[]{28, 8, 2, 40, 0};
            case CASTLE -> new double[]{30, 11, 3, 40, 0};
            case BOMBARD_TOWER -> new double[]{28, 14, 1, 120, 8};
            default -> null;
        };
    }

    /** Có nên coi `e` là mục tiêu của công trình thuộc `owner`: lính / dân / người chơi của kẻ thù (ENEMY), hoặc quái vật. */
    public static boolean isFoe(MinecraftServer server, @Nullable UUID owner, Entity e) {
        if (!e.isAlive()) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        UUID oo = DiplomacyData.ownerOf(e);
        if (oo != null) return owner != null && !oo.equals(owner) && DiplomacyData.get(server).stance(owner, oo) == Stance.ENEMY;
        return e instanceof Enemy;
    }

    public static void tick(ServerLevel level, OwnedBlockEntity be) {
        if (be.defCool > 0) be.defCool--;
        if (be.defCool > 0 || be.getOwner() == null || !BuildingHealth.isBuilding(be)) return;
        if ((level.getGameTime() + be.getBlockPos().getX() * 7L + be.getBlockPos().getZ()) % 5 != 0) return;
        AreaKind k = be.getKind();
        double[] st = stats(k);
        AABB box = be.hitbox();
        if (st == null || box == null) return;
        if (k == AreaKind.TOWN_CENTER && Garrison.extraArrows(be, st[1]) <= 0) return;          // v450: không ai garrison (hoặc toàn dân làng): Town Center không bắn
        UUID owner = be.getOwner();
        Set<String> techs = PlayerTechData.get(level.getServer()).techs(owner);
        boolean murder = techs.contains("murder_holes");
        double range = st[0];
        Vec3 top = new Vec3(box.getCenter().x, box.maxY - (k == AreaKind.CASTLE ? 2.5D : 1.5D), box.getCenter().z);
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        if (be.focusId >= 0) {                                                  // v291: mục tiêu người chơi chỉ định, ưu tiên nếu còn sống, còn trong tầm
            if (level.getGameTime() > be.focusUntil) be.focusId = -1;
            else if (level.getEntity(be.focusId) instanceof LivingEntity f && isFoe(level.getServer(), owner, f)) {
                double fe = BuildingHealth.distanceTo(be, f.position());
                double fmin = k == AreaKind.BOMBARD_TOWER ? st[4] : (murder ? 0.0D : MIN_RANGE);
                if (fe <= range && fe >= fmin) { best = f; bestD = 0.0D; }
            } else be.focusId = -1;
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box.inflate(range), x -> isFoe(level.getServer(), owner, x))) {
            double edge = BuildingHealth.distanceTo(be, e.position());
            if (edge > range) continue;
            double min = k == AreaKind.BOMBARD_TOWER ? st[4] : (murder ? 0.0D : MIN_RANGE);
            if (edge < min) continue;
            double d = e.distanceToSqr(top);
            if (d < bestD) { bestD = d; best = e; }
        }
        if (best == null) return;
        if (!be.defLogged) { be.defLogged = true; org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2] {} at {} fires at {} ({} blocks)", k, be.getBlockPos(), best.getType().getDescriptionId(), String.format("%.1f", Math.sqrt(best.distanceToSqr(top)))); }
        be.defCool = (int) Math.max(1, Math.round(st[3] / (techs.contains("stronghold") ? 1.25D : 1.0D)));   // Stronghold (Celts): bắn nhanh hơn 25%
        Vec3 aim = best.position().add(0.0D, best.getBbHeight() * 0.65D, 0.0D);
        if (k == AreaKind.BOMBARD_TOWER) {
            Vec3 v = SiegeBoulder.solve(aim.x - top.x, aim.y - top.y, aim.z - top.z, true);
            SiegeBoulder b = new SiegeBoulder(level, top.x, top.y, top.z, owner, (float) st[1] * 0.6F, 0F, 1.8F, true);
            b.shoot(v.x, v.y, v.z, (float) v.length(), 0.0F);
            level.addFreshEntity(b);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, top.x, top.y, top.z, 12, 0.2D, 0.2D, 0.2D, 0.03D);
            level.playSound(null, top.x, top.y, top.z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.0F, 1.2F);
            return;
        }
        double atk = st[1] + (k != AreaKind.CASTLE && techs.contains("arrowslits") ? 1.0D : 0.0D)
                + (k != AreaKind.CASTLE && techs.contains("yeomen") ? 2.0D : 0.0D);          // Yeomen (Britons): tháp +2 sát thương
        int n = (int) st[2] + (k != AreaKind.CASTLE && techs.contains("yasama") ? 2 : 0);               // Yasama (Japanese): tháp bắn thêm 2 mũi tên
        n = Math.min(Garrison.arrowCap(k, n), n + Garrison.extraArrows(be, atk));            // Garrison: floor(tổng DPS tầm xa bên trong / sát thương một mũi); TC tối đa 10, Castle 20, tháp +4
        double baseDamage = atk * 0.75D / ARROW_SPEED;
        double reach = box.getXsize() * 0.5D - 2.5D;
        for (int i = 0; i < n; i++) {
            Vec3 from = top;
            if (k == AreaKind.CASTLE) {                                         // 4 tháp góc thay nhau bắn
                int c = (int) ((level.getGameTime() / 40L + i) % 4L);
                from = new Vec3(top.x + ((c & 1) == 0 ? -reach : reach), top.y + 1.0D, top.z + ((c & 2) == 0 ? -reach : reach));
            }
            double dx = aim.x - from.x, dy = aim.y - from.y, dz = aim.z - from.z;
            double flat = Math.sqrt(dx * dx + dz * dz);
            Vec3 start = from;                                                  // v289: tên bắt đầu ngoài hộp công trình (ở giao điểm hộp với đường tới mục tiêu); khối của công trình không bao giờ chạm tên, cả ở client lẫn server
            java.util.Optional<Vec3> exit = box.inflate(0.8D).clip(aim, from);
            if (exit.isPresent()) start = exit.get();
            TowerArrow a = new TowerArrow(level, start.x, start.y, start.z, owner, baseDamage);
            a.originBox = box.inflate(1.0D);
            a.shoot(dx, dy + flat * 0.2D * (1.6D / ARROW_SPEED) * (1.6D / ARROW_SPEED), dz, (float) ARROW_SPEED, 1.2F + Math.min(i, 3));
            level.addFreshEntity(a);
        }
        level.playSound(null, top.x, top.y, top.z, SoundEvents.ARROW_SHOOT, SoundSource.BLOCKS, 1.0F, 0.9F + level.random.nextFloat() * 0.2F);
    }
}

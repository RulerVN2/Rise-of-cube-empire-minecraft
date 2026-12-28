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
 * Castle and the self-firing tower line: every few ticks find enemies (soldiers / villagers / players the owner marked ENEMY in the diplomacy menu, and monsters) in range,
 * then shoot arrows (Bombard Tower: exploding cannonballs) from the top. Stats per AoE2 data.json (Attack 5/7/8/11, reload 2s, Bombard Tower 6s),
 * converted like archers (x0.75). The mod has NO garrison mechanic so arrows per volley are own balance (Watch/Guard 1, Keep 2, Castle 3).
 * The owner's University techs: Arrowslits +1 tower damage, Murder Holes removes minimum range, Siege Engineers (see SiegeAttackGoal).
 */
public final class BuildingDefense {
    private BuildingDefense() {}

    /** Minimum range (blocks, from building edge): closer can't be shot, unless Murder Holes. */
    public static final double MIN_RANGE = 2.5D;
    private static final double ARROW_SPEED = 2.6D;

    /** {range, AoE2 damage per arrow, arrows, cooldown ticks, minimum range for explosive shots}. */
    private static double[] stats(AreaKind k) {
        return switch (k) {
            case TOWN_CENTER -> new double[]{24, 5, 0, 40, 0};      // v450: Town Center has no innate attack: only shoots with ranged soldiers garrisoned
            case WATCH_TOWER -> new double[]{26, 6, 0, 40, 0};      // v634: each faction's single tower, only shoots with ranged soldiers inside (base 0 arrows)
            case GUARD_TOWER -> new double[]{26, 7, 1, 40, 0};
            case KEEP -> new double[]{28, 8, 2, 40, 0};
            case DARK_TOWER -> new double[]{28, 7, 0, 36, 0};      // v633/v634: range 28, 7 damage, only shoots with ranged soldiers inside
            default -> null;
        };
    }

    /** v939: Bone Pit (The Horde's Blacksmith): bunker for 1 Skeleton Archer, range 22, 6 damage per arrow, only shoots with a soldier inside. */
    public static final double BONE_PIT_RANGE = 22.0D;
    private static double[] stats(OwnedBlockEntity be) {
        return Garrison.bonePit(be) ? new double[]{BONE_PIT_RANGE, 6, 0, 40, 0} : stats(be.getKind());
    }

    /** v815: attack range of a defensive building (0 = does not shoot), for the client range circle. */
    public static double range(AreaKind k) {
        double[] st = stats(k);
        return st == null ? 0.0D : st[0];
    }

    /** Whether `e` is a target for a building owned by `owner`: enemy (ENEMY) soldiers / villagers / players, or monsters. */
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
        double[] st = stats(be);
        AABB box = be.hitbox();
        if (st == null || box == null) return;
        if (st[2] <= 0 && Garrison.extraArrows(be, st[1], k == AreaKind.TOWN_CENTER) <= 0) return;          // v450: nobody garrisoned (or only villagers): Town Center doesn't shoot
        UUID owner = be.getOwner();
        Set<String> techs = PlayerTechData.get(level.getServer()).techs(owner);
        boolean murder = false;
        double range = st[0];
        Vec3 top = new Vec3(box.getCenter().x, box.maxY - 1.5D, box.getCenter().z);
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        if (be.focusId >= 0) {                                                  // v291: the player's chosen target, preferred while alive and in range
            if (level.getGameTime() > be.focusUntil) be.focusId = -1;
            else if (level.getEntity(be.focusId) instanceof LivingEntity f && isFoe(level.getServer(), owner, f)) {
                double fe = BuildingHealth.distanceTo(be, f.position());
                double fmin = (murder ? 0.0D : MIN_RANGE);
                if (fe <= range && fe >= fmin) { best = f; bestD = 0.0D; }
            } else be.focusId = -1;
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box.inflate(range), x -> isFoe(level.getServer(), owner, x))) {
            double edge = BuildingHealth.distanceTo(be, e.position());
            if (edge > range) continue;
            double min = (murder ? 0.0D : MIN_RANGE);
            if (edge < min) continue;
            double d = e.distanceToSqr(top);
            if (d < bestD) { bestD = d; best = e; }
        }
        if (best == null) return;
        if (!be.defLogged) { be.defLogged = true; org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2] {} at {} fires at {} ({} blocks)", k, be.getBlockPos(), best.getType().getDescriptionId(), String.format("%.1f", Math.sqrt(best.distanceToSqr(top)))); }
        be.defCool = (int) Math.max(1, Math.round(st[3] / (techs.contains("stronghold") ? 1.25D : 1.0D)));   // Stronghold (Celts): fires 25% faster
        Vec3 aim = best.position().add(0.0D, best.getBbHeight() * 0.65D, 0.0D);
        double atk = st[1]
                + (techs.contains("yeomen") ? 2.0D : 0.0D)          // Yeomen (Britons): towers +2 damage
                + (Garrison.bonePit(be) && techs.contains("bone_arrowheads") ? 1.0D : 0.0D);          // v939: Bone Arrowheads: Bone Pit +1 damage
        int n = (int) st[2] + (techs.contains("yasama") ? 2 : 0);               // Yasama (Japanese): towers fire 2 extra arrows
        n = Math.min(Garrison.arrowCap(k, n), n + Garrison.extraArrows(be, atk, k == AreaKind.TOWN_CENTER));            // Garrison: floor(total ranged DPS inside / damage of one arrow); TC at most 10, Castle 20, towers +4
        double baseDamage = atk * 0.75D / ARROW_SPEED;
        double reach = box.getXsize() * 0.5D - 2.5D;
        for (int i = 0; i < n; i++) {
            Vec3 from = top;
            double dx = aim.x - from.x, dy = aim.y - from.y, dz = aim.z - from.z;
            double flat = Math.sqrt(dx * dx + dz * dz);
            Vec3 start = from;                                                  // v289: the arrow starts outside the building box (where the box meets the line to the target); the building's blocks never touch it, on client or server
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

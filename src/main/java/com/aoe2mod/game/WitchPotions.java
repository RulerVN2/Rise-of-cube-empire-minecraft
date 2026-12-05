package com.aoe2mod.game;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * v591: Witch hoạt động như Reign of Nether: tự ném bình, không còn hút vàng.
 * Bình độc đọng (Lingering Harming): vũng sát thương theo thời gian lên kẻ địch, ném vào mục tiêu đang đánh.
 * Bình hồi máu (Healing): hồi ngay một lượng lớn cho đồng minh bị thương nặng quanh người trúng bình.
 * Bình hồi phục đọng (Lingering Regeneration): vũng hồi máu theo thời gian khi nhiều đồng minh cùng bị thương.
 * Tự dùng (kiểu autocast của RoN), có hồi chiêu riêng. Bình nước (RoN) chưa có. Số tạm, CHƯA cân bằng.
 */
public final class WitchPotions {
    private WitchPotions() {}

    public static final double RANGE = 14.0D, RADIUS = 2.5D;
    public static final int HARM_CD = 200, HEAL_CD = 240, REGEN_CD = 300, POOL_TICKS = 100, FLIGHT = 20;
    public static final float HARM_DPS = 2.5F, REGEN_HPS = 1.5F, HEAL_AMOUNT = 10.0F;

    /** Trạng thái hồi chiêu và vũng đang tồn tại của một Witch (chỉ server, không lưu). */
    public static final class State {
        int harm, heal, regen;
        final List<Pending> pending = new ArrayList<>();
        final List<Pool> pools = new ArrayList<>();
    }

    private record Pending(Kind kind, Vec3 pos, int delay) {}
    private static final class Pool {
        final Kind kind; final Vec3 pos; int left;
        Pool(Kind k, Vec3 p, int l) { kind = k; pos = p; left = l; }
    }
    public enum Kind { HARM, HEAL, REGEN }

    private static boolean isWitchUnit(AoeUnitEntity w) { return w.getUnit().tags.contains("witch"); }

    private static boolean ally(AoeUnitEntity w, LivingEntity e) {
        if (e == w) return true;
        if (e instanceof Player p) return w.getOwnerUUID().filter(p.getUUID()::equals).isPresent() || w.isAlliedTo(p);
        if (e instanceof AoeUnitEntity u) return w.isAlliedTo(u) || u.getOwnerUUID().isPresent() && u.getOwnerUUID().equals(w.getOwnerUUID());
        if (e instanceof VillagerUnit v) return v.getOwnerUUID().isPresent() && v.getOwnerUUID().equals(w.getOwnerUUID());
        return false;
    }

    private static boolean enemy(AoeUnitEntity w, LivingEntity e) {
        return e.isAlive() && (e instanceof AoeUnitEntity || e instanceof VillagerUnit || e instanceof Player) && !ally(w, e) && w.canAttack(e);
    }

    private static boolean hurtLow(LivingEntity e, double frac) { return e.isAlive() && e.getHealth() < e.getMaxHealth() * frac; }

    /** Gọi mỗi tick server của Witch. */
    public static void tick(AoeUnitEntity w, State st) {
        if (!(w.level() instanceof ServerLevel sl) || !isWitchUnit(w)) return;
        if (st.harm > 0) st.harm--;
        if (st.heal > 0) st.heal--;
        if (st.regen > 0) st.regen--;
        // bình đang bay: tới nơi thì thành vũng / hồi máu
        for (int i = st.pending.size() - 1; i >= 0; i--) {
            Pending p = st.pending.get(i);
            if (p.delay > 1) { st.pending.set(i, new Pending(p.kind, p.pos, p.delay - 1)); continue; }
            st.pending.remove(i);
            land(w, sl, st, p);
        }
        // vũng đang tồn tại: mỗi giây tác dụng một lần
        for (int i = st.pools.size() - 1; i >= 0; i--) {
            Pool pool = st.pools.get(i);
            if (--pool.left <= 0) { st.pools.remove(i); continue; }
            if (pool.left % 10 == 0) sl.sendParticles(pool.kind == Kind.HARM ? ParticleTypes.WITCH : ParticleTypes.HAPPY_VILLAGER,
                    pool.pos.x, pool.pos.y + 0.2D, pool.pos.z, 4, RADIUS * 0.4D, 0.1D, RADIUS * 0.4D, 0.0D);
            if (pool.left % 20 != 0) continue;
            AABB box = new AABB(pool.pos, pool.pos).inflate(RADIUS, 1.5D, RADIUS);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, x -> x.isAlive())) {
                if (pool.kind == Kind.HARM && enemy(w, e)) e.hurt(sl.damageSources().indirectMagic(w, w), HARM_DPS);
                else if (pool.kind == Kind.REGEN && ally(w, e)) e.heal(REGEN_HPS);
            }
        }
        if (w.tickCount % 10 != 0 || w.getOwnerUUID().isEmpty()) return;
        // quyết định ném
        List<LivingEntity> near = sl.getEntitiesOfClass(LivingEntity.class, w.getBoundingBox().inflate(RANGE),
                e -> e.isAlive() && (e instanceof AoeUnitEntity || e instanceof VillagerUnit || e instanceof Player));
        if (st.heal <= 0) {
            LivingEntity patient = near.stream().filter(e -> ally(w, e) && hurtLow(e, 0.6D))
                    .min(Comparator.comparingDouble(e -> e.getHealth() / e.getMaxHealth())).orElse(null);
            if (patient != null) { throwAt(w, sl, st, Kind.HEAL, patient.position()); st.heal = HEAL_CD; return; }
        }
        if (st.regen <= 0) {
            for (LivingEntity a : near) {
                if (!ally(w, a) || !hurtLow(a, 0.9D)) continue;
                long cluster = near.stream().filter(e -> ally(w, e) && hurtLow(e, 0.9D) && e.distanceToSqr(a) <= RADIUS * RADIUS).count();
                if (cluster >= 3) { throwAt(w, sl, st, Kind.REGEN, a.position()); st.regen = REGEN_CD; return; }
            }
        }
        if (st.harm <= 0) {
            LivingEntity t = w.getTarget();
            if (t != null && enemy(w, t) && w.distanceToSqr(t) <= RANGE * RANGE) { throwAt(w, sl, st, Kind.HARM, t.position()); st.harm = HARM_CD; }
        }
    }

    private static void throwAt(AoeUnitEntity w, ServerLevel sl, State st, Kind kind, Vec3 target) {
        // bình thật (nước, không hiệu ứng) chỉ để có đường bay và hạt khi vỡ; hiệu ứng tính riêng bên dưới
        ThrownPotion shot = new ThrownPotion(sl, w);
        ItemStack bottle = PotionUtils.setPotion(new ItemStack(kind == Kind.HEAL ? Items.SPLASH_POTION : Items.LINGERING_POTION), Potions.WATER);
        bottle.getOrCreateTag().putInt("CustomPotionColor", kind == Kind.HARM ? 0x5B2A86 : kind == Kind.HEAL ? 0xF82423 : 0xCD5CAB);      // v686: màu theo loại bình (độc tím, hồi máu đỏ, hồi phục hồng), không còn toàn bình nước
        shot.setItem(bottle);
        Vec3 d = target.subtract(w.getEyePosition()).multiply(1, 0, 1).scale(0.05D).add(0, 0.5D, 0);
        shot.setDeltaMovement(d);
        sl.addFreshEntity(shot);
        sl.playSound(null, w.getX(), w.getY(), w.getZ(), SoundEvents.WITCH_THROW, SoundSource.HOSTILE, 1.0F, 0.8F + w.getRandom().nextFloat() * 0.4F);
        st.pending.add(new Pending(kind, target, FLIGHT));
    }

    private static void land(AoeUnitEntity w, ServerLevel sl, State st, Pending p) {
        if (p.kind == Kind.HEAL) {
            sl.sendParticles(ParticleTypes.HEART, p.pos.x, p.pos.y + 1.0D, p.pos.z, 6, RADIUS * 0.3D, 0.4D, RADIUS * 0.3D, 0.0D);
            sl.playSound(null, p.pos.x, p.pos.y, p.pos.z, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, 1.1F);
            AABB box = new AABB(p.pos, p.pos).inflate(RADIUS, 1.5D, RADIUS);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, box, x -> x.isAlive())) if (ally(w, e)) e.heal(HEAL_AMOUNT);
        } else {
            sl.playSound(null, p.pos.x, p.pos.y, p.pos.z, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, 0.9F);
            st.pools.add(new Pool(p.kind, p.pos, POOL_TICKS));
        }
    }
}

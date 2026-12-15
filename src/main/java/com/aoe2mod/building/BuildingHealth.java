package com.aoe2mod.building;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.AreaRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Máu công trình (lưu ở lõi, OwnedBlockEntity) và việc phá công trình: vũ khí công thành đánh vào hitbox, hết máu thì sập
 * (xóa mọi khối trong vùng chiếm, rồi lõi). Chỉ công trình của người chơi mà chủ của đòn đánh đã đặt là ENEMY (menu ngoại giao) mới bị đánh.
 * Máu theo data.json của AoE2 (DE).
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = com.aoe2mod.Aoe2Mod.MODID)
public final class BuildingHealth {
    private BuildingHealth() {}

    public static int maxHp(AreaKind k) {
        return switch (k) {
            case TOWN_CENTER -> 2400;
            case HOUSE -> 550;
            case LUMBER_CAMP, MINING_CAMP, MILL -> 600;
            case BARRACKS -> 1200;
            case WITCH_HUT, SWAMP_NEST -> 700;                 // The Horde: phòng thủ yếu
            case CRYPT -> 900;
            case STABLE, SIEGE_WORKSHOP -> 1500;
            case BLACKSMITH, MARKET -> 1800;
            case UNIVERSITY -> 2100;
            case WATCH_TOWER -> 1500;      // v634: tháp duy nhất, bền như Guard Tower cũ
            case GUARD_TOWER -> 1500;
            case KEEP -> 2250;
            case DARK_TOWER -> 1800;
            case PALISADE_WALL -> 250;
            case BRIDGE -> 600;
            case PORTAL -> 1200;
            case PORTAL_MILITARY -> 1800;
            case FORTRESS -> 3000;
            case HOGLIN_STABLE -> 1500;
            case BASTION -> 2000;
            case WITHER_SHRINE, BASALT_SPRINGS -> 1200;
            case FLAME_SPIRE -> 1200;
            case NETHER_HOUSE -> 1800;
            case STONE_WALL -> 1800;
            case FORTIFIED_WALL -> 3000;
            case PALISADE_GATE -> 240;                       // theo aoe2techtree data.json (v128)
            case STONE_GATE -> 1650;
            default -> 1000;
        };
    }

    /** Loại đòn đánh công trình: cận chiến (trừ giáp cận chiến), tên / đạn xuyên (trừ giáp cung), công thành (bỏ qua giáp). */
    public enum Hit { MELEE, PIERCE, SIEGE }

    /**
     * Giáp cận chiến / giáp cung của công trình, đúng chỉ số AoE2 DE (aoe2techtree data.json), kèm Masonry +1/+1 và Architecture +1/+1.
     * Thứ tự: {melee, pierce}. Nhà ở có giáp cận chiến -2 (đánh vào dễ hơn).
     */
    public static int[] armor(AreaKind k, java.util.Set<String> techs) {
        int m, p;
        switch (k) {
            case TOWN_CENTER -> { m = 3; p = 5; }
            case HOUSE -> { m = -2; p = 7; }
            case LUMBER_CAMP, MINING_CAMP, MILL, BARRACKS, BLACKSMITH, WITCH_HUT, CRYPT, SWAMP_NEST -> { m = 0; p = 7; }
            case STABLE, SIEGE_WORKSHOP, MARKET -> { m = 1; p = 8; }
            case UNIVERSITY -> { m = 2; p = 9; }
            case WATCH_TOWER -> { m = 2; p = 8; }
            case GUARD_TOWER -> { m = 2; p = 8; }
            case KEEP -> { m = 3; p = 9; }
            case DARK_TOWER -> { m = 3; p = 8; }
            case PALISADE_WALL -> { m = 2; p = 5; }
            case STONE_WALL -> { m = 8; p = 10; }
            case FORTIFIED_WALL -> { m = 12; p = 12; }
            default -> { m = 0; p = 0; }                    // cổng (data.json: 0 / 0) và các lõi khác
        }
        return new int[]{m, p};
    }

    /** Sát thương sau giáp. Mod có máu lính khoảng 1/3 AoE2 nên giáp quy đổi chia 3; luôn còn ít nhất 10% đòn gốc. */
    public static float afterArmor(float amount, Hit kind, int armor) {
        if (kind == Hit.SIEGE) return amount;
        return Math.max(amount * 0.1F, amount - armor / 3.0F);
    }

    /** Byzantines: công trình +10% / +20% / +30% / +40% máu ở Dark / Feudal / Castle / Imperial (age 0..3). */
    public static float civMul(String civId, int age) {
        return "byzantines".equals(civId) ? 1.0F + 0.10F * (Math.max(0, Math.min(3, age)) + 1) : 1.0F;
    }

    /** Máu tối đa kèm công nghệ University của chủ: Masonry +10%, Architecture +10% (AoE2: cộng vào mọi công trình trừ tường / ruộng). */
    public static float maxHp(AreaKind k, java.util.Set<String> techs) {
        float mul = 1.0F;
        if (techs.contains("great_wall") && (k.isWall() || k.isGate() || k == AreaKind.WATCH_TOWER || k == AreaKind.GUARD_TOWER
                || k == AreaKind.KEEP)) mul += 0.30F;       // Great Wall (Chinese): tường + tháp +30% máu
        return maxHp(k) * mul;
    }

    /** Lõi này có phải công trình thật (có hitbox) chứ không phải Work Area / Drop-off. */
    public static boolean isBuilding(OwnedBlockEntity be) {
        return !be.isRemoved() && be.getBuilding() != null && be.getOwner() != null;
    }

    /** Công trình `be` có phải của kẻ thù của `attackerOwner` (người đó đã đặt ENEMY với chủ công trình) không. */
    public static boolean isEnemy(ServerLevel level, @Nullable UUID attackerOwner, OwnedBlockEntity be) {
        UUID o = be.getOwner();
        return attackerOwner != null && o != null && !o.equals(attackerOwner)
                && DiplomacyData.get(level.getServer()).stance(attackerOwner, o) == com.aoe2mod.diplomacy.Stance.ENEMY;
    }

    /** Khoảng cách từ điểm `p` tới hitbox gần nhất của công trình (0 nếu nằm trong). */
    public static double distanceTo(OwnedBlockEntity be, Vec3 p) {
        AABB b = be.hitbox();
        if (b == null) return Double.MAX_VALUE;
        double dx = Math.max(Math.max(b.minX - p.x, 0.0D), p.x - b.maxX);
        double dy = Math.max(Math.max(b.minY - p.y, 0.0D), p.y - b.maxY);
        double dz = Math.max(Math.max(b.minZ - p.z, 0.0D), p.z - b.maxZ);
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Điểm trên hitbox gần `p` nhất (để đi tới / nhắm bắn). */
    public static Vec3 closestPoint(OwnedBlockEntity be, Vec3 p) {
        AABB b = be.hitbox();
        if (b == null) return Vec3.atCenterOf(be.getBlockPos());
        return new Vec3(Math.max(b.minX, Math.min(p.x, b.maxX)), Math.max(b.minY, Math.min(p.y, b.maxY)), Math.max(b.minZ, Math.min(p.z, b.maxZ)));
    }

    /** Công trình kẻ thù gần `from` nhất trong bán kính `range` (tính tới hitbox), hoặc null. */
    @Nullable
    public static OwnedBlockEntity nearestEnemy(ServerLevel level, UUID attackerOwner, Vec3 from, double range) {
        OwnedBlockEntity best = null;
        double bestD = range;
        for (OwnedBlockEntity be : AreaRegistry.all(level)) {
            if (!isBuilding(be) || !isEnemy(level, attackerOwner, be)) continue;
            double d = distanceTo(be, from);
            if (d <= bestD) {
                bestD = d;
                best = be;
            }
        }
        return best;
    }

    /** Công trình tại toạ độ lõi `core` (nếu là công trình thật đang nạp). */
    @Nullable
    public static OwnedBlockEntity at(ServerLevel level, BlockPos core) {
        return level.getBlockEntity(core) instanceof OwnedBlockEntity be && isBuilding(be) ? be : null;
    }

    /** Làm công trình mất `amount` máu; trả về true nếu nó vừa sập. */
    public static boolean damage(ServerLevel level, OwnedBlockEntity be, float amount, @Nullable UUID attackerOwner) {
        return damage(level, be, amount, attackerOwner, null);
    }

    /** Như trên; `from` = nơi kẻ tấn công đứng (để mảnh vỡ văng ra đúng mặt bị đánh), null = tâm công trình. */
    public static boolean damage(ServerLevel level, OwnedBlockEntity be, float amount, @Nullable UUID attackerOwner, @Nullable Vec3 from) {
        return damage(level, be, amount, attackerOwner, from, Hit.SIEGE);
    }

    public static boolean damage(ServerLevel level, OwnedBlockEntity be, float amount, @Nullable UUID attackerOwner, @Nullable Vec3 from, Hit kind) {
        if (!isBuilding(be) || amount <= 0F) return false;
        if (kind != Hit.SIEGE && be.getOwner() != null) {
            int[] ar = armor(be.getKind(), com.aoe2mod.tech.PlayerTechData.get(level.getServer()).techs(be.getOwner()));
            amount = afterArmor(amount, kind, kind == Hit.MELEE ? ar[0] : ar[1]);
        }
        float hp = be.getHp() - amount;
        com.aoe2mod.network.HitboxSync.markDirty(level);
        if (be.getOwner() != null && attackerOwner != null && level.random.nextFloat() < 0.1F
                && com.aoe2mod.tech.PlayerTechData.get(level.getServer()).techs(be.getOwner()).contains("silverfish")) {     // v815 RoN Silverfish research: 10% per hit
            AABB sb = be.hitbox();
            BlockPos at = sb != null ? BlockPos.containing(sb.getCenter().x, sb.minY, sb.maxZ + 1.0D) : be.getBlockPos();
            com.aoe2mod.block.OwnedBlockEntity.spawnAtFor(level, at, be.getOwner(), "silverfish", new net.minecraft.world.entity.Mob[1]);
        }
        if (be.getOwner() != null && attackerOwner != null) {                    // cảnh báo chủ công trình
            AABB bx = be.hitbox();
            net.minecraft.world.phys.Vec3 ac = bx != null ? bx.getCenter() : net.minecraft.world.phys.Vec3.atCenterOf(be.getBlockPos());
            com.aoe2mod.event.AlertEvents.notify(level.getServer(), be.getOwner(), attackerOwner, false, ac.x, ac.z);
        }
        AABB box = be.hitbox();
        BlockState hitState = Blocks.OAK_PLANKS.defaultBlockState();
        if (box != null) {
            Vec3 c = box.getCenter();
            Vec3 at = from != null ? closestPoint(be, from) : new Vec3(c.x, box.minY + 1.5D, c.z);
            if (from != null) at = new Vec3(at.x, Math.max(box.minY + 0.6D, Math.min(at.y + 0.8D, box.maxY - 0.4D)), at.z);
            BlockPos probe = BlockPos.containing(at);                              // lấy đúng loại khối ở chỗ bị đánh (gỗ / đá...)
            for (int dx = -1; dx <= 1 && hitState.is(Blocks.OAK_PLANKS); dx++) for (int dz = -1; dz <= 1; dz++) {
                BlockState st = level.getBlockState(probe.offset(dx, 0, dz));
                if (!st.isAir() && st.getFluidState().isEmpty() && !(st.getBlock() instanceof com.aoe2mod.block.OwnedBlock)) { hitState = st; break; }
            }
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, hitState), at.x, at.y, at.z, 14, 0.35D, 0.35D, 0.35D, 0.08D);
            level.sendParticles(ParticleTypes.POOF, at.x, at.y, at.z, 2, 0.25D, 0.25D, 0.25D, 0.02D);
            if (level.random.nextInt(3) == 0) level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 4, 0.2D, 0.2D, 0.2D, 0.3D);
        }
        level.playSound(null, be.getBlockPos(), hitState.getSoundType().getBreakSound(), SoundSource.BLOCKS, 0.8F, 0.7F + level.random.nextFloat() * 0.3F);
        if (hp > 0F && box != null && !be.getKind().isWall() && !be.getKind().isGate() && level.random.nextFloat() < 0.3F) {          // v933 (RoN onBlockBreak explodeChance 0.3): đòn trúng thì có thể nổ tại điểm trúng, có lửa khi dưới 75% máu
            Vec3 c0 = box.getCenter();
            Vec3 hp0 = from != null ? closestPoint(be, from) : new Vec3(c0.x, box.minY + 1.5D, c0.z);
            blast(level, hp0.x, Math.max(box.minY + 1.0D, Math.min(hp0.y + 0.8D, box.maxY - 0.5D)), hp0.z, 2.0F, hp / Math.max(1F, be.getMaxHp()) < 0.75F);
        }
        if (hp <= 0F) {
            collapse(level, be);
            return true;
        }
        crumble(level, be, amount);
        be.setHp(hp);
        return false;
    }

    /** Phần khối thân tối đa bị phá khi máu về 0 (RoN: công trình sập khi còn ~nửa số khối). */
    private static final float CRUMBLE_MAX = 0.55F;

    /**
     * v683 (như RoN destroyRandomBlocks): mất máu thì mất dần từng khối ngẫu nhiên ở mặt ngoài công trình, tỉ lệ với máu mất,
     * để nhìn thấy công trình tan rã trước khi sập. Tường / cổng giữ nguyên (chỉ sập một lần).
     */
    private static void crumble(ServerLevel level, OwnedBlockEntity be, float amount) {
        if (be.getKind().isWall() || be.getKind().isGate()) return;
        AABB box = be.hitbox();
        if (box == null) return;
        BlockPos core = be.getBlockPos();
        if (be.blockTotal <= 0) {
            int n = 0;
            BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
            for (int x = (int) Math.floor(box.minX); x < box.maxX; x++) for (int y = (int) Math.floor(box.minY); y < box.maxY; y++)
                for (int z = (int) Math.floor(box.minZ); z < box.maxZ; z++) if (crumbly(level.getBlockState(q.set(x, y, z)), q, core)) n++;
            be.blockTotal = Math.max(1, n);
        }
        be.blockDebt += CRUMBLE_MAX * be.blockTotal * amount / Math.max(1F, be.getMaxHp());
        int k = (int) be.blockDebt;
        if (k <= 0) return;
        be.blockDebt -= k;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int removed = 0, blastsLeft = 2;      // tối đa 2 vụ nổ mỗi lần trúng đòn để máy khỏi giật khi bị công thành
        for (int tries = 0; tries < k * 40 + 40 && removed < k; tries++) {
            int x = (int) Math.floor(box.minX + level.random.nextDouble() * box.getXsize());
            int z = (int) Math.floor(box.minZ + level.random.nextDouble() * box.getZsize());
            int y = (int) Math.floor(box.maxY - 1 - Math.pow(level.random.nextDouble(), 2.0D) * box.getYsize());      // ưu tiên phần trên (mái, tường cao)
            p.set(x, y, z);
            BlockState st = level.getBlockState(p);
            if (!crumbly(st, p, core) || !exposed(level, p)) continue;
            if (level.random.nextInt(3) == 0) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), x + 0.5D, y + 0.5D, z + 0.5D, 6, 0.3D, 0.3D, 0.3D, 0.08D);
            if (be.lostPos.size() < 4000) { be.lostPos.add(p.immutable()); be.lostState.add(st); }      // v684: nhớ để dân sửa dựng lại
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
            removed++;
            if (blastsLeft > 0 && level.random.nextFloat() < 0.2F) {      // RoN explodeChance 0.2, bán kính 2.0, lửa khi dưới 75%
                blastsLeft--;
                blast(level, x + 0.5D, y + 0.5D, z + 0.5D, 2.0F, be.getHp() / Math.max(1F, be.getMaxHp()) < 0.75F);
            }
        }
    }

    /** Đang trong vụ nổ do công trình gây ra (explode chạy đồng bộ, Detonate bắn ngay trong lời gọi). */
    private static boolean inBuildingBlast = false;

    /**
     * v757 (như RoN onBlockBreak / destroy): nổ THẬT (hạt, âm thanh, lửa) nhưng không có người gây nổ, không phá địa hình
     * (Explosion.BlockInteraction NONE) và onBuildingBlast xoá danh sách thực thể trúng nổ nên không ai bị đau / hất văng.
     */
    private static void blast(ServerLevel level, double x, double y, double z, float radius, boolean fire) {
        inBuildingBlast = true;
        try {
            level.explode(null, null, null, x, y, z, radius, fire, net.minecraft.world.level.Level.ExplosionInteraction.NONE);
        } finally {
            inBuildingBlast = false;
        }
        // v933: người chơi báo không thấy nổ khi công trình bị đánh / sập: gói nổ của game có thể không tới (hoặc quá nhỏ), nên tự gửi hạt + tiếng nổ rõ ràng
        level.sendParticles(radius >= 2.0F ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.3D, z, 8, 0.4D * radius, 0.3D, 0.4D * radius, 0.02D);
        if (fire) level.sendParticles(ParticleTypes.FLAME, x, y, z, 10, 0.4D * radius, 0.3D, 0.4D * radius, 0.04D);
        level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 0.9F + 0.3F * radius, 0.85F + level.random.nextFloat() * 0.3F);
    }

    /** Vụ nổ của công trình: bỏ mọi thực thể (lính, vật phẩm...) khỏi danh sách bị ảnh hưởng, như RoN BuildingServerEvents.onExplosion. */
    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onBuildingBlast(net.minecraftforge.event.level.ExplosionEvent.Detonate evt) {
        if (inBuildingBlast) {
            evt.getAffectedEntities().clear();
            evt.getAffectedBlocks().clear();
        }
    }

    /** Công trình còn thiếu khối hoặc chưa đầy máu thì sửa được. */
    public static boolean needsRepair(OwnedBlockEntity be) {
        return isBuilding(be) && (!be.lostPos.isEmpty() || be.getHp() < be.getMaxHp() - 0.5F);
    }

    /**
     * v684 (như RoN BuildRepairGoal): một nhịp sửa của dân: dựng lại một khối đã mất (máu hồi đúng phần khối đó đã làm mất), hoặc hồi một ít máu nếu
     * công trình hỏng mà không mất khối (tường / cổng). Miễn phí như RoN. Trả về true nếu còn việc.
     */
    public static boolean repairStep(ServerLevel level, OwnedBlockEntity be) {
        if (!needsRepair(be)) return false;
        float max = be.getMaxHp();
        float heal = max * 0.02F;
        while (!be.lostPos.isEmpty()) {
            int i = be.lostPos.size() - 1;
            BlockPos p = be.lostPos.remove(i);
            BlockState st = be.lostState.remove(i);
            if (!level.getBlockState(p).isAir()) continue;                          // chỗ đó đã có khối khác: bỏ qua
            level.setBlock(p, st, 2 | 16);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D, 5, 0.25D, 0.25D, 0.25D, 0.03D);
            heal = max / Math.max(1.0F, CRUMBLE_MAX * Math.max(1, be.blockTotal));
            break;
        }
        float hp = Math.min(max, be.getHp() + heal);
        if (be.lostPos.isEmpty() && hp >= max - 0.5F) hp = max;
        be.setHp(hp);
        com.aoe2mod.network.HitboxSync.markDirty(level);
        return needsRepair(be);
    }

    private static boolean crumbly(BlockState st, BlockPos p, BlockPos core) {
        return !st.isAir() && !p.equals(core) && !st.is(Blocks.BEDROCK) && !st.is(Blocks.BARRIER) && !(st.getBlock() instanceof com.aoe2mod.block.OwnedBlock)
                && st.getFluidState().isEmpty();
    }

    private static boolean exposed(ServerLevel level, BlockPos p) {
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            BlockPos n = p.relative(d);
            if (!level.getBlockState(n).isSolidRender(level, n)) return true;
        }
        return false;
    }

    /**
     * Công trình hư hại bốc khói / cháy (kiểu RoN), gọi mỗi 10 tick từ lõi: dưới 75% máu có khói, dưới 50% có lửa, dưới 25% cháy dữ dội và đổ mảnh vụn.
     */
    public static void damageEffects(ServerLevel level, OwnedBlockEntity be) {
        if (!isBuilding(be)) return;
        float max = be.getMaxHp(), hp = be.getHp();
        float r = hp / Math.max(1.0F, max);
        if (r >= 0.75F) return;
        AABB box = be.hitbox();
        if (box == null) return;
        int n = r < 0.25F ? 4 : r < 0.5F ? 3 : 2;
        for (int i = 0; i < n; i++) {
            double x = box.minX + level.random.nextDouble() * box.getXsize();
            double z = box.minZ + level.random.nextDouble() * box.getZsize();
            double y = box.minY + box.getYsize() * (0.35D + level.random.nextDouble() * 0.6D);
            level.sendParticles(r < 0.5F ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 1, 0.1D, 0.3D, 0.1D, 0.01D);
            if (r < 0.5F) level.sendParticles(ParticleTypes.FLAME, x, y - 0.3D, z, r < 0.25F ? 3 : 1, 0.2D, 0.15D, 0.2D, 0.01D);
            if (r < 0.25F && level.random.nextInt(3) == 0) level.sendParticles(ParticleTypes.LAVA, x, y, z, 1, 0.1D, 0.1D, 0.1D, 0.0D);
        }
        if (r < 0.5F && level.random.nextInt(8) == 0) level.playSound(null, be.getBlockPos(), SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
    }

    /** Đòn nổ tại `pos` bán kính `radius`: làm giảm máu mọi công trình kẻ thù có hitbox chạm vùng đó. */
    public static boolean damageAt(ServerLevel level, Vec3 pos, double radius, float amount, @Nullable UUID attackerOwner) {
        return damageAt(level, pos, radius, amount, attackerOwner, Hit.SIEGE);
    }

    /** Trả về true nếu đòn trúng ít nhất một công trình địch. v956: mảnh vỡ / vụ nổ bung ra đúng mặt công trình bị đạn trúng (trước đây luôn ở giữa công trình). */
    public static boolean damageAt(ServerLevel level, Vec3 pos, double radius, float amount, @Nullable UUID attackerOwner, Hit kind) {
        boolean any = false;
        for (OwnedBlockEntity be : AreaRegistry.all(level)) {
            if (!isBuilding(be) || !isEnemy(level, attackerOwner, be)) continue;
            AABB b = be.hitbox();
            if (b != null && b.inflate(radius).contains(pos)) { damage(level, be, amount, attackerOwner, pos, kind); any = true; }
        }
        return any;
    }

    /** v956: vụ nổ chắc chắn (không ngẫu nhiên) tại điểm đạn công thành trúng công trình. */
    public static void siegeBlast(ServerLevel level, Vec3 p, float radius) { blast(level, p.x, p.y, p.z, radius, true); }

    /** Công trình sập: dọn mọi khối trong vùng chiếm (không rơi vật phẩm), hiệu ứng nổ, rồi xóa lõi (bỏ chỗ ở, gỡ hitbox). */
    public static void collapse(ServerLevel level, OwnedBlockEntity be) {
        com.aoe2mod.building.Garrison.releaseAll(level, be);                 // lính đồn trú ra ngoài trước khi nhà sập
        be.refundQueue();                                                    // v805 (RoN): hoàn tiền hàng đợi
        AABB box = be.hitbox();
        BlockPos core = be.getBlockPos();
        UUID owner = be.getOwner();
        Building b = be.getBuilding();
        if (box != null) {
            BlockState air = Blocks.AIR.defaultBlockState();
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            int blasts = 0;
            for (int x = (int) Math.floor(box.minX); x < box.maxX; x++) {
                for (int y = (int) Math.floor(box.minY); y < box.maxY; y++) {
                    for (int z = (int) Math.floor(box.minZ); z < box.maxZ; z++) {
                        p.set(x, y, z);
                        BlockState st = level.getBlockState(p);
                        if (st.isAir() || st.is(Blocks.BEDROCK) || p.equals(core)) continue;
                        if (blasts < 6 && (x & 1) == 0 && (z & 1) == 1 && level.random.nextInt(18) == 0) {      // v756 như RoN: nổ rải theo khung (x chẵn, z lẻ)
                            blast(level, x + 0.5D, y + 0.5D, z + 0.5D, 1.0F, false);
                            blasts++;
                        }
                        if (level.random.nextInt(14) == 0) {
                            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), x + 0.5D, y + 0.5D, z + 0.5D, 4, 0.3D, 0.3D, 0.3D, 0.1D);
                        }
                        level.setBlock(p, air, 2 | 16);
                    }
                }
            }
            Vec3 c = box.getCenter();
            for (int k = 0; k < 10; k++)                                                   // v933: nổ rải đều khắp công trình (vòng quét ở trên dồn về phía x nhỏ)
                blast(level, box.minX + level.random.nextDouble() * box.getXsize(), box.minY + 1.0D + level.random.nextDouble() * Math.max(1.0D, box.getYsize() - 2.0D),
                        box.minZ + level.random.nextDouble() * box.getZsize(), 1.0F + level.random.nextInt(2), false);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, box.minY + 2.0D, c.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            level.sendParticles(ParticleTypes.POOF, c.x, box.minY + 1.0D, c.z, 40, box.getXsize() * 0.3D, 1.0D, box.getZsize() * 0.3D, 0.05D);
            level.playSound(null, core, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 2.0F, 0.6F);
        }
        level.setBlock(core, Blocks.AIR.defaultBlockState(), 3);                 // OwnedBlock.onRemove: bỏ chỗ ở, gỡ barrier còn sót, báo client
        ServerPlayer sp = owner == null || b == null ? null : level.getServer().getPlayerList().getPlayer(owner);
        if (sp != null) {
            sp.displayClientMessage(Component.translatable("message.aoe2.building.destroyed", BuildingNames.of(b.id, com.aoe2mod.civ.CivData.getCiv(sp) == null ? "" : com.aoe2mod.civ.CivData.getCiv(sp).id)), false);
        }
    }
}

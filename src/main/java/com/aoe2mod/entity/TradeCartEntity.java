package com.aoe2mod.entity;

import com.aoe2mod.building.BuildingExits;
import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.pop.PopData;
import com.aoe2mod.tech.PlayerTechData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

/**
 * Trade Cart (xe buôn): đi lại giữa hai Market của cùng một người chơi, mỗi lần tới chợ nhận vàng theo khoảng cách giữa hai chợ
 * (xấp xỉ bình phương như AoE2, tối thiểu {@link #MIN_DIST} block, tối đa {@link #MAX_GOLD}). Chọn chợ xa nhất đang nạp làm điểm đến.
 * Chỉ tính 1 chỗ ở như lính. Công nghệ Caravan: +20% tốc độ.
 */
public class TradeCartEntity extends PathfinderMob {
    public static final int MIN_DIST = 30;
    public static final int MAX_GOLD = 517;
    private static final double GOLD_PER_TILE_SQ = 0.010D;     // vàng = (khoảng cách / 3)^2 * hệ số
    private static final UUID CARAVAN = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0101");

    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
            SynchedEntityData.defineId(TradeCartEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    @Nullable private BlockPos home;     // chợ vừa rời / vừa tới
    @Nullable private BlockPos dest;     // chợ đang đi tới
    private boolean manual;                          // v303: người chơi điều khiển: ngừng tự buôn cho tới khi đỗ gần một chợ của mình
    @Nullable private net.minecraft.world.phys.Vec3 manualTarget;
    private int idleTicks;
    private int stuckTicks;
    private double lastDist = Double.MAX_VALUE;

    public TradeCartEntity(EntityType<? extends TradeCartEntity> type, Level level) {
        super(type, level);
        this.noCulling = true;   // không bị cắt theo khối nhìn (camera RTS làm đơn vị nhấp nháy lúc mất lúc có)
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        AoeUnitEntity.avoidWater(this);                              // xe buôn cũng không chọn đường qua nước
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_OWNER, Optional.empty());
    }

    public Optional<UUID> getOwnerUUID() { return this.entityData.get(DATA_OWNER); }

    public void setHome(BlockPos market) { this.home = market.immutable(); this.dest = null; }

    public void setOwner(@Nullable Player player) {
        UUID prev = getOwnerUUID().orElse(null);
        this.entityData.set(DATA_OWNER, Optional.ofNullable(player).map(Player::getUUID));
        if (level() instanceof ServerLevel sl) {
            PopData.retarget(sl.getServer(), prev, player == null ? null : player.getUUID(), getUUID());
        }
    }

    private void trackPop() {
        if (level() instanceof ServerLevel sl) getOwnerUUID().ifPresent(o -> PopData.track(sl.getServer(), o, getUUID()));
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy() && level() instanceof ServerLevel sl) {
            getOwnerUUID().ifPresent(o -> PopData.untrack(sl.getServer(), o, getUUID()));
        }
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        getOwnerUUID().ifPresent(id -> tag.putUUID("Owner", id));
        if (home != null) tag.putLong("Home", home.asLong());
        if (dest != null) tag.putLong("Dest", dest.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_OWNER, tag.hasUUID("Owner") ? Optional.of(tag.getUUID("Owner")) : Optional.empty());
        home = tag.contains("Home") ? BlockPos.of(tag.getLong("Home")) : null;
        dest = tag.contains("Dest") ? BlockPos.of(tag.getLong("Dest")) : null;
    }

    /** Vàng nhận được khi đi giữa hai chợ cách nhau `blocks` block (0 nếu quá gần). */
    public static int tradeGold(double blocks) {
        if (blocks < MIN_DIST) return 0;
        double tiles = blocks / 3.0D;
        return (int) Math.min(MAX_GOLD, Math.floor(tiles * tiles * GOLD_PER_TILE_SQ));
    }

    // ngựa kéo xe (model ngựa vẽ ở client): âm thanh ngựa cho tự nhiên
    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound() { return net.minecraft.sounds.SoundEvents.HORSE_AMBIENT; }
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource s) { return net.minecraft.sounds.SoundEvents.HORSE_HURT; }
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound() { return net.minecraft.sounds.SoundEvents.HORSE_DEATH; }
    @Override protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) { this.playSound(net.minecraft.sounds.SoundEvents.HORSE_STEP, 0.15F, 1.0F); }
    @Override public int getAmbientSoundInterval() { return 240; }

    // ------------------------------------------------------------------ AI
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LeafGuard.check(this);                                          // không đứng trên lá cây
        WaterGuard.check(this);                                         // không bước xuống nước, vòng qua
        if (!(level() instanceof ServerLevel sl) || getOwnerUUID().isEmpty()) return;
        UUID owner = getOwnerUUID().get();
        if (this.tickCount % 40 == 3) {
            trackPop();
            refreshCaravan(sl, owner);
        }
        if (this.tickCount % 10 != 0) return;
        ServerPlayer player = sl.getServer().getPlayerList().getPlayer(owner);
        if (manual && manualStep(sl, owner)) return;
        if (home == null || !isMarket(sl, home)) home = nearestMarket(sl, owner, blockPosition());
        if (home == null) { notifyOnce(player, "message.aoe2.trade.no_market"); return; }
        if (dest == null || !isMarket(sl, dest) || dest.equals(home)) {
            dest = farthestMarket(sl, owner, home);
            stuckTicks = 0;
            lastDist = Double.MAX_VALUE;
            if (dest == null) { notifyOnce(player, "message.aoe2.trade.need_two"); return; }
        }
        idleTicks = 0;
        BlockPos approach = BuildingExits.approachPoint(sl, dest, AreaKind.MARKET, blockPosition());
        if (BuildingExits.atEdge(dest, AreaKind.MARKET, position())) {
            arrive(sl, player);
            return;
        }
        double d = position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(approach));
        stuckTicks = d > lastDist - 0.5D ? stuckTicks + 10 : 0;
        lastDist = d;
        if (stuckTicks >= 200) {                       // kẹt: thử đường khác (đi bước ngắn lệch hướng)
            stuckTicks = 0;
            lastDist = Double.MAX_VALUE;
            walkToward(sl, approach, 12, level().random.nextInt(21) - 10);
            return;
        }
        if (getNavigation().isDone() || this.tickCount % 40 == 0) walkToward(sl, approach, 28, 0);
    }

    /** Người chơi ra lệnh đi tới `target` (xếp lưới nhỏ theo thứ tự `idx` trong nhóm). Xe buôn ngừng tự buôn tới khi đỗ gần một chợ của mình. */
    public void orderMove(BlockPos target, int idx, int count) {
        int cols = (int) Math.ceil(Math.sqrt(Math.max(1, count)));
        double ox = ((idx % cols) - (cols - 1) / 2.0D) * 2.0D, oz = ((idx / cols) - ((count + cols - 1) / cols - 1) / 2.0D) * 2.0D;
        manual = true;
        manualTarget = new net.minecraft.world.phys.Vec3(target.getX() + 0.5D + ox, target.getY(), target.getZ() + 0.5D + oz);
        dest = null;
        lastDist = Double.MAX_VALUE;
        stuckTicks = 0;
        getNavigation().moveTo(manualTarget.x, manualTarget.y, manualTarget.z, 1.0D);
    }

    /** Điều khiển tay: true = vẫn đang ở chế độ tay (bỏ qua AI buôn); false = đã đỗ gần chợ, quay lại tự buôn. */
    private boolean manualStep(ServerLevel sl, UUID owner) {
        if (manualTarget != null) {
            double dx = manualTarget.x - getX(), dz = manualTarget.z - getZ();
            if (dx * dx + dz * dz < 6.0D) manualTarget = null;
            else if (getNavigation().isDone() || this.tickCount % 40 == 0) { BlockPos t = BlockPos.containing(manualTarget); walkToward(sl, t, 28, 0); }
            return true;
        }
        BlockPos m = nearestMarket(sl, owner, blockPosition());
        if (m != null && m.distSqr(blockPosition()) <= 14.0D * 14.0D) {
            manual = false;
            home = m;
            dest = null;
            return false;
        }
        return true;
    }

    /** Đi một bước tối đa `step` block về phía điểm đến (đường dài chia thành các chặng ngắn cho pathfinder). */
    private void walkToward(ServerLevel sl, BlockPos target, int step, int sideOffset) {
        double dx = target.getX() + 0.5D - getX(), dz = target.getZ() + 0.5D - getZ();
        double len = Math.sqrt(dx * dx + dz * dz);
        double tx, tz;
        if (len <= step) {
            tx = target.getX() + 0.5D; tz = target.getZ() + 0.5D;
        } else {
            tx = getX() + dx / len * step - dz / len * sideOffset;
            tz = getZ() + dz / len * step + dx / len * sideOffset;
        }
        int ty = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(tx), Mth.floor(tz));
        getNavigation().moveTo(tx, ty, tz, 1.0D);
    }

    private void arrive(ServerLevel sl, @Nullable ServerPlayer player) {
        BlockPos from = home;
        int gold = tradeGold(Math.sqrt(from.distSqr(dest)));
        if (player != null && gold > 0) {
            ResourceData.add(player, ResourceType.GOLD, gold);
            player.displayClientMessage(Component.translatable("message.aoe2.trade.gold", gold), true);
        }
        home = dest;                                   // quay đầu: chợ vừa tới thành điểm xuất phát
        dest = null;
        lastDist = Double.MAX_VALUE;
        getNavigation().stop();
    }

    private void notifyOnce(@Nullable ServerPlayer p, String key) {
        if (p != null && idleTicks++ % 60 == 0) p.displayClientMessage(Component.translatable(key), true);
    }

    private void refreshCaravan(ServerLevel sl, UUID owner) {
        boolean has = PlayerTechData.get(sl.getServer()).has(owner, "caravan");
        AttributeInstance inst = getAttribute(Attributes.MOVEMENT_SPEED);
        if (inst == null) return;
        boolean applied = inst.getModifier(CARAVAN) != null;
        if (has == applied) return;
        inst.removeModifier(CARAVAN);
        if (has) inst.addPermanentModifier(new AttributeModifier(CARAVAN, "aoe2 caravan", 0.2D, AttributeModifier.Operation.MULTIPLY_BASE));
    }

    // ------------------------------------------------------------------ tìm chợ
    private static boolean isMarket(ServerLevel sl, BlockPos pos) {
        return sl.isLoaded(pos) && sl.getBlockEntity(pos) instanceof OwnedBlockEntity be && be.getKind() == AreaKind.MARKET;
    }

    @Nullable
    private static BlockPos nearestMarket(ServerLevel sl, UUID owner, BlockPos from) {
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (OwnedBlockEntity be : AreaRegistry.all(sl)) {
            if (be.getKind() != AreaKind.MARKET || !owner.equals(be.getOwner())) continue;
            double d = be.getBlockPos().distSqr(from);
            if (d < bd) { bd = d; best = be.getBlockPos(); }
        }
        return best;
    }

    /** Chợ của cùng người chơi xa nhất (đang nạp) và cách `from` ít nhất MIN_DIST; null nếu không có. */
    @Nullable
    private static BlockPos farthestMarket(ServerLevel sl, UUID owner, BlockPos from) {
        BlockPos best = null;
        double bd = (double) MIN_DIST * MIN_DIST;
        for (OwnedBlockEntity be : AreaRegistry.all(sl)) {
            if (be.getKind() != AreaKind.MARKET || !owner.equals(be.getOwner()) || !sl.isLoaded(be.getBlockPos())) continue;
            double d = be.getBlockPos().distSqr(from);
            if (d >= bd) { bd = d; best = be.getBlockPos(); }
        }
        return best;
    }
}

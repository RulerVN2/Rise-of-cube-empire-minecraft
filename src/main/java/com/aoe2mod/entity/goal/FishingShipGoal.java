package com.aoe2mod.entity.goal;

import com.aoe2mod.block.DepositBlock;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.economy.DepositKind;
import com.aoe2mod.economy.GatherRates;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.ShipWater;
import com.aoe2mod.unit.UnitCommand;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Fishing Ship (v415): tự đánh cá khi đang rảnh (không ở lệnh Move / Hold; ra lệnh di chuyển thì tới nơi rồi tự tìm bãi cá quanh đó).
 * Vòng lặp: tìm bãi cá (DepositBlock FISH còn cá) trong SEARCH block -> tới ô nước sâu gần bãi nhất -> thả lưới trong tầm REACH (tàu không vào bãi cạn nên
 * lưới với xa) -> đầy khoang thì về Dock của chủ gần nhất, cộng Thực -> quay lại. Không có Dock: đứng chờ. Chủ không online: giữ cá, nộp sau.
 * Fishing Lines / Gillnets (Dock): mỗi cái nhanh hơn ~10% và chở thêm 8.
 */
public class FishingShipGoal extends Goal {
    private static final String CARRY = "aoe2_fish";
    private static final int SEARCH = 28;
    private static final double REACH = 7.5D;
    private static final int WATER_NEAR = 5;         // ô nước sâu phải cách bãi cá không quá chừng này (chéo 5 = 7,07 < REACH)
    private static final int DOCK_SEARCH = 160;

    private final AoeUnitEntity ship;
    private BlockPos shoal, shoalWater, dock, dockWater;
    private final Set<BlockPos> bad = new HashSet<>();
    private int work, wait, repath, stall;
    private boolean returning;
    private double lastD;

    public FishingShipGoal(AoeUnitEntity ship) {
        this.ship = ship;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    public static int carried(AoeUnitEntity ship) { return ship.getPersistentData().getInt(CARRY); }

    private Set<String> techs() {
        UUID owner = ship.getOwnerUUID().orElse(null);
        if (owner == null || ship.getServer() == null) return Set.of();
        return com.aoe2mod.tech.PlayerTechData.get(ship.getServer()).techs(owner);
    }

    private static int bonus(Set<String> t) { return (t.contains("fishing_lines") ? 1 : 0) + (t.contains("gillnets") ? 1 : 0); }

    public static int capacity(Set<String> t) { return 24 + 8 * bonus(t); }

    private static int workTicks(Set<String> t) { return 20 - 2 * bonus(t); }

    @Override
    public boolean canUse() {
        if (ship.getTarget() != null) ship.setTarget(null);          // tàu cá không đánh: bỏ mọi mục tiêu (kể cả do lệnh tấn công) để lệnh di chuyển vẫn chạy
        return ship.getCommand() != UnitCommand.MOVE && ship.getCommand() != UnitCommand.HOLD && ship.isAlive() && ship.getOwnerUUID().isPresent();   // Hold = ngừng đánh cá
    }

    @Override public boolean canContinueToUse() { return canUse(); }
    @Override public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void start() { shoal = null; shoalWater = null; dock = null; dockWater = null; work = 0; wait = 0; repath = 0; stall = 0; returning = false; bad.clear(); }

    @Override
    public void stop() { ship.getNavigation().stop(); work = 0; }

    private double flat(BlockPos p) {
        double dx = ship.getX() - (p.getX() + 0.5D), dz = ship.getZ() - (p.getZ() + 0.5D);
        return Math.sqrt(dx * dx + dz * dz);
    }

    private boolean isFish(BlockPos p) {
        BlockState st = ship.level().getBlockState(p);
        return st.getBlock() instanceof DepositBlock d && d.kind == DepositKind.FISH && !st.getValue(DepositBlock.DEPLETED);
    }

    @Override
    public void tick() {
        if (!(ship.level() instanceof ServerLevel sl)) return;
        if (wait > 0) { wait--; return; }
        Set<String> t = techs();
        if (returning || carried(ship) >= capacity(t)) { returning = true; deliver(sl); return; }
        if (shoal == null && !findShoal()) {                                        // quanh đây hết cá: có cá trong khoang thì đem về, không thì 5 giây sau tìm lại
            if (carried(ship) > 0) returning = true; else wait = 100;
            return;
        }
        if (!isFish(shoal)) { shoal = null; shoalWater = null; work = 0; return; }   // bãi vừa cạn: tìm bãi khác
        if (flat(shoal) > REACH) {
            work = 0;
            sail(shoalWater, shoal);
            return;
        }
        ship.getNavigation().stop();
        if (work == 0) {
            sl.playSound(null, ship.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL, 0.6F, 0.8F);
            sl.sendParticles(ParticleTypes.SPLASH, shoal.getX() + 0.5D, shoal.getY() + 1.0D, shoal.getZ() + 0.5D, 10, 0.3D, 0.05D, 0.3D, 0.1D);
        }
        if (++work % 8 == 0) sl.sendParticles(ParticleTypes.FISHING, shoal.getX() + 0.5D, shoal.getY() + 1.0D, shoal.getZ() + 0.5D, 4, 0.4D, 0.1D, 0.4D, 0.02D);
        if (work < workTicks(t)) return;
        work = 0;
        GatherRates.Gain gain = GatherRates.harvest(sl, shoal);
        if (gain == null) { shoal = null; shoalWater = null; return; }
        ship.getPersistentData().putInt(CARRY, Math.min(capacity(t), carried(ship) + gain.amount()));
        sl.playSound(null, ship.blockPosition(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL, 0.5F, 1.0F);
    }

    /** Bãi cá còn cá gần nhất mà có ô nước sâu đủ gần để thả lưới. */
    private boolean findShoal() {
        BlockPos c = ship.blockPosition();
        BlockPos best = null, bestW = null;
        double bestD = Double.MAX_VALUE;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -SEARCH; dx <= SEARCH; dx++) {
            for (int dz = -SEARCH; dz <= SEARCH; dz++) {
                double d = dx * dx + dz * dz;
                if (d >= bestD) continue;
                p.set(c.getX() + dx, c.getY(), c.getZ() + dz);
                if (!ship.level().isLoaded(p)) continue;
                for (int dy = -6; dy <= 1; dy++) {
                    p.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
                    if (!isFish(p) || bad.contains(p)) continue;
                    BlockPos w = ShipWater.findNavigable(ship.level(), new BlockPos(p.getX(), c.getY(), p.getZ()), WATER_NEAR);
                    if (w == null) { bad.add(p.immutable()); continue; }             // bãi nằm sâu trong chỗ cạn: tàu không với tới
                    best = p.immutable(); bestW = w; bestD = d;
                    break;
                }
            }
        }
        shoal = best;
        shoalWater = bestW;
        return best != null;
    }

    /** Đi tới ô nước `water`; kẹt lâu không tiến gần `goal` thì bỏ mục tiêu này. */
    private void sail(BlockPos water, BlockPos goal) {
        if (--repath <= 0 || ship.getNavigation().isDone()) {
            repath = 40;
            ship.getNavigation().moveTo(water.getX() + 0.5D, water.getY(), water.getZ() + 0.5D, 1.0D);
            double d = flat(goal);
            if (d > lastD - 0.5D) stall++; else stall = 0;
            lastD = d;
            if (stall > 6) {                                                         // ~12 giây không nhích lại gần
                stall = 0;
                if (goal.equals(shoal)) { bad.add(shoal); shoal = null; shoalWater = null; }
                else { dock = null; dockWater = null; wait = 60; }
            }
        }
    }

    private void deliver(ServerLevel sl) {
        UUID owner = ship.getOwnerUUID().orElse(null);
        if (owner == null) return;
        if (dock == null || !(sl.getBlockEntity(dock) instanceof com.aoe2mod.block.OwnedBlockEntity)) {
            dock = AreaRegistry.nearest(sl, ship.blockPosition(), AreaKind.DOCK, owner, DOCK_SEARCH);
            dockWater = dock == null ? null : ShipWater.findNavigable(sl, dock, 24);
            if (dock == null || dockWater == null) { dock = null; wait = 100; ship.getNavigation().stop(); return; }   // chưa có Dock: chờ
        }
        if (flat(dockWater) > 3.5D) { sail(dockWater, dockWater); return; }
        ship.getNavigation().stop();
        ServerPlayer player = ship.getServer() == null ? null : ship.getServer().getPlayerList().getPlayer(owner);
        if (player == null) { wait = 100; return; }                                   // chủ không online: giữ cá, nộp sau
        int n = carried(ship);
        ResourceData.add(player, ResourceType.FOOD, n);
        ship.getPersistentData().putInt(CARRY, 0);
        returning = false;
        com.aoe2mod.effect.FloatingText.spawn(sl, ship.getX(), ship.getY() + 2.6D, ship.getZ(),
                net.minecraft.network.chat.Component.literal("+" + n + " ")
                        .append(net.minecraft.network.chat.Component.translatable("resource.aoe2." + ResourceType.FOOD.key())).withStyle(net.minecraft.ChatFormatting.RED));
        sl.playSound(null, ship.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.8F, 1.1F);
        wait = 10;
        stall = 0;
    }
}

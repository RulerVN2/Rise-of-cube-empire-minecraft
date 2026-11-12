package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Tàu (v414): đơn vị có tag "ship". Dùng lại toàn bộ hệ chọn / lệnh / mục tiêu của AoeUnitEntity, chỉ khác phần di chuyển:
 * <ul>
 *   <li>Nổi ở mặt nước (không chìm, không nhảy), tự giữ độ cao theo mặt nước; lái kiểu tàu: quay mũi dần rồi tiến theo hướng mũi.</li>
 *   <li>Tìm đường bằng ShipNavigation: chỉ qua nước sâu cách bờ ~2 block, nên không mắc cạn.</li>
 *   <li>Không bị hư hại do va đất / ngạt / rơi / chen chúc; bị đẩy vào chỗ cạn thì tự đưa về nước sâu gần nhất ("LandGuard").</li>
 * </ul>
 */
public class ShipUnit extends AoeUnitEntity {
    /** Phần thân chìm dưới mặt khối nước trên cùng (block). */
    public static final double DRAFT = 0.45D;
    private double wantVX, wantVZ;
    private int aground;

    public ShipUnit(EntityType<? extends AoeUnitEntity> type, Level level) {
        super(type, level);
        this.moveControl = new ShipMove(this);
        this.setMaxUpStep(0.0F);
    }

    @Override protected PathNavigation createNavigation(Level level) { return new ShipNavigation(this, level); }

    /** Thân tàu luôn theo hướng mũi (yRot): không xoay theo "đầu" như sinh vật. */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                ShipUnit.this.yBodyRot = ShipUnit.this.getYRot();
                ShipUnit.this.yHeadRot = ShipUnit.this.getYRot();
            }
        };
    }

    @Override public boolean canBreatheUnderwater() { return true; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override protected void checkFallDamage(double y, boolean onGround, net.minecraft.world.level.block.state.BlockState state, BlockPos pos) {}

    /** Không hư hại vì địa hình: lại gần bờ, chạm cầu tàu, bị chèn giữa các tàu khác đều không mất máu. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.DROWN) || source.is(DamageTypes.FALL)
                || source.is(DamageTypes.CRAMMING) || source.is(DamageTypes.FLY_INTO_WALL)) return false;
        return super.hurt(source, amount);
    }

    /** Chìm: nghiêng dần (ShipRenderer.getFlipDegrees) và lún xuống nước trong 2 giây rồi biến mất, thay cho kiểu ngã ngang 1 giây của sinh vật. */
    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= 40 && !level().isClientSide() && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    void setWant(double vx, double vz) { this.wantVX = vx; this.wantVZ = vz; }

    @Override
    public void travel(Vec3 input) {
        if (!isEffectiveAi()) { super.travel(input); return; }
        int sea = ShipWater.surface(level(), Mth.floor(getX()), Mth.floor(getZ()), Mth.floor(getY()) + 1);
        Vec3 dm = getDeltaMovement();
        double vy;
        if (sea != ShipWater.NONE) {
            double targetY = sea + 1.0D - DRAFT;                      // nổi: kéo nhẹ về đúng mớn nước
            vy = Mth.clamp((targetY - getY()) * 0.3D, -0.2D, 0.2D);
        } else {
            vy = dm.y - 0.08D;                                        // không còn nước bên dưới: rơi như vật thường
        }
        if (isDeadOrDying()) vy = -0.035D;                            // đang chìm
        boolean stopped = isDeadOrDying() || isPlanted();
        double tx = stopped ? 0.0D : wantVX, tz = stopped ? 0.0D : wantVZ;
        setDeltaMovement(dm.x + (tx - dm.x) * 0.12D, vy, dm.z + (tz - dm.z) * 0.12D);     // tăng / giảm tốc từ từ: trượt nước
        move(MoverType.SELF, getDeltaMovement());
        calculateEntityAnimation(false);
        wantVX = 0.0D;                                                // phải được đặt lại mỗi tick bởi ShipMove
        wantVZ = 0.0D;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.tickCount % 10 == 0) landGuard();
    }

    /** Đang không ở trên nước sâu và cũng không đi đâu được trong 3 giây: đưa về ô đi tàu được gần nhất. */
    private void landGuard() {
        int bx = Mth.floor(getX()), bz = Mth.floor(getZ());
        int sea = ShipWater.surface(level(), bx, bz, Mth.floor(getY()) + 1);
        if (sea != ShipWater.NONE && ShipWater.deep(level(), bx, sea, bz)) { aground = 0; return; }
        if (!getNavigation().isDone()) { aground = Math.min(aground, 3); return; }      // đang tự lui ra: chờ thêm
        if (++aground < 6) return;
        aground = 0;
        BlockPos w = ShipWater.findNavigable(level(), blockPosition(), 16);
        if (w == null) return;
        moveTo(w.getX() + 0.5D, w.getY() + 1.0D - DRAFT, w.getZ() + 0.5D, getYRot(), 0.0F);
        setDeltaMovement(Vec3.ZERO);
        getNavigation().stop();
    }

    /** Lái tàu: quay mũi tối đa TURN độ mỗi tick về phía điểm cần tới, tiến theo hướng mũi; đang quay gắt thì giảm tốc. */
    private static final class ShipMove extends MoveControl {
        private static final float TURN = 7.0F;
        private final ShipUnit ship;

        ShipMove(ShipUnit ship) { super(ship); this.ship = ship; }

        @Override public void strafe(float forward, float right) {}       // tàu không đi ngang

        @Override
        public void tick() {
            if (this.operation != MoveControl.Operation.MOVE_TO) { this.operation = MoveControl.Operation.WAIT; return; }
            this.operation = MoveControl.Operation.WAIT;
            double dx = this.wantedX - ship.getX(), dz = this.wantedZ - ship.getZ();
            if (dx * dx + dz * dz < 0.04D) return;
            float target = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            float yaw = rotlerp(ship.getYRot(), target, TURN);
            ship.setYRot(yaw);
            ship.yBodyRot = yaw;
            ship.yHeadRot = yaw;
            float off = Math.abs(Mth.wrapDegrees(target - yaw));
            double sp = this.speedModifier * ship.getAttributeValue(Attributes.MOVEMENT_SPEED);
            double v = sp * sp / 0.454D * (off > 60.0F ? 0.25D : off > 25.0F ? 0.6D : 1.0D);       // cùng thang tốc độ với lính trên bộ
            double rad = yaw * (Math.PI / 180.0D);
            ship.setWant(-Math.sin(rad) * v, Math.cos(rad) * v);
        }
    }
}

package com.aoe2mod.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import javax.annotation.Nullable;

/**
 * Điều hướng của đơn vị không quân: bay thẳng (không tính đường), bỏ qua địa hình vì luôn lơ lửng trên mọi thứ (xem AirMoveControl).
 * Giữ nguyên giao diện của PathNavigation để các goal có sẵn (moveTo / isDone / stop) hoạt động như với lính bộ.
 */
public class AirNavigation extends FlyingPathNavigation {
    private double gx, gz, speed;
    private boolean active;
    @Nullable private Entity follow;

    public AirNavigation(Mob mob, Level level) { super(mob, level); }

    @Override
    public boolean moveTo(double x, double y, double z, double speed) {
        this.gx = x; this.gz = z; this.speed = speed; this.active = true; this.follow = null;
        this.mob.getMoveControl().setWantedPosition(x, this.mob.getY(), z, speed);
        return true;
    }

    @Override
    public boolean moveTo(Entity target, double speed) {
        this.follow = target; this.speed = speed; this.active = true;
        this.gx = target.getX(); this.gz = target.getZ();
        this.mob.getMoveControl().setWantedPosition(gx, this.mob.getY(), gz, speed);
        return true;
    }

    @Override
    public boolean moveTo(@Nullable Path path, double speed) { return false; }

    @Nullable
    @Override
    public Path getPath() { return null; }

    @Override
    public void tick() {
        if (!active) return;
        if (follow != null) {
            if (!follow.isAlive()) { stop(); return; }
            gx = follow.getX(); gz = follow.getZ();
        }
        if (arrived()) { if (follow == null) active = false; return; }
        this.mob.getMoveControl().setWantedPosition(gx, this.mob.getY(), gz, speed);
    }

    private boolean arrived() {
        double dx = gx - this.mob.getX(), dz = gz - this.mob.getZ();
        return dx * dx + dz * dz < 1.0D;
    }

    @Override public boolean isDone() { return !active || (follow == null && arrived()); }

    @Override public boolean isInProgress() { return active && !isDone(); }

    @Override
    public void stop() {
        this.active = false;
        this.follow = null;
    }
}

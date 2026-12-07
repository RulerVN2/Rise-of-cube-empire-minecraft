package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;

/**
 * v734: điều hướng mặt đất cho lính / dân, chép các bản vá PathNavigationMixin của RoN:
 * 1. không để vanilla tự tính lại đường khi có khối đổi gần đó (vanilla tính lại về một đích CŨ => lính đi giật lùi / lắc qua lại,
 *    mod này xây / phá khối liên tục); việc tính lại là của các goal di chuyển.
 * 2. đơn vị rộng hơn 1 block: nới ngưỡng độ cao khi chuyển sang nút kế (3 + 0,5 như MAX_FALL_DROP của RoN),
 * 3. và khi nút kế ở thấp hơn chân mà thân đã gần mép thì cho đi tiếp luôn (thân rộng chìa ra mép vẫn "đứng trên đất" nên kẹt xoay tại chỗ).
 * Làm bằng lớp con thay cho mixin để tên phương thức được ForgeGradle tự đổi khi build.
 */
public class UnitNavigation extends GroundPathNavigation {
    public static final double MAX_FALL_DROP = 3.0D;

    public UnitNavigation(Mob mob, Level level) { super(mob, level); }

    @Override
    public boolean shouldRecomputePath(BlockPos pos) { return false; }

    @Override
    public void recomputePath() { }

    private boolean wide() {
        if (this.mob.getBbWidth() <= 1.0F) return false;
        return !(this.mob instanceof AoeUnitEntity u) || (!u.isShip() && !u.isAirUnit());
    }

    @Override
    protected void followThePath() {
        Path p = this.path;
        if (p != null && !p.isDone() && wide()) {
            int idx = p.getNextNodeIndex();
            Node next = p.getNode(idx);
            double dx = Math.abs(this.mob.getX() - (next.x + 0.5D)), dz = Math.abs(this.mob.getZ() - (next.z + 0.5D));
            double dy = Math.abs(this.mob.getY() - next.y);
            float reach = this.mob.getBbWidth() > 0.75F ? this.mob.getBbWidth() / 2.0F : 0.75F - this.mob.getBbWidth() / 2.0F;
            if (dx < reach && dz < reach && dy < MAX_FALL_DROP + 0.5D) p.advance();                    // (2) vanilla chỉ cho lệch 1 block chiều cao
            else if (idx < p.getNodeCount() - 1 && next.y < this.mob.getY() - 0.5D) {                 // (3) RoN commitDescent: nút kế là chỗ thấp hơn
                double ex = (next.x + 0.5D) - this.mob.getX(), ez = (next.z + 0.5D) - this.mob.getZ();
                double r = this.mob.getBbWidth() / 2.0D + 1.0D;
                if (ex * ex + ez * ez <= r * r) p.advance();
            }
        }
        if (this.path == null || this.path.isDone()) return;      // v747: advance() ở trên có thể kết thúc đường đi; vanilla sẽ đọc nút thứ n+1 và crash server (IndexOutOfBounds)
        super.followThePath();
    }
}

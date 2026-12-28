package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;

/**
 * v734: ground navigation for soldiers / villagers, copying RoN's PathNavigationMixin patches:
 * 1. don't let vanilla repath when nearby blocks change (vanilla repaths to an OLD target => soldiers walk backwards / oscillate,
 *    this mod builds / breaks blocks constantly); repathing is the move goals' job.
 * 2. units wider than 1 block: widen the height threshold for advancing to the next node (3 + 0.5 like RoN's MAX_FALL_DROP),
 * 3. and when the next node is below the feet and the body is near the edge, just go on (a wide body over the edge still "stands on ground" and spun in place).
 * Done with a subclass instead of mixins so ForgeGradle remaps method names at build.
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
            if (dx < reach && dz < reach && dy < MAX_FALL_DROP + 0.5D) p.advance();                    // (2) vanilla only allows 1 block of height difference
            else if (idx < p.getNodeCount() - 1 && next.y < this.mob.getY() - 0.5D) {                 // (3) RoN commitDescent: the next node is a lower spot
                double ex = (next.x + 0.5D) - this.mob.getX(), ez = (next.z + 0.5D) - this.mob.getZ();
                double r = this.mob.getBbWidth() / 2.0D + 1.0D;
                if (ex * ex + ez * ez <= r * r) p.advance();
            }
        }
        if (this.path == null || this.path.isDone()) return;      // v747: advance() above can end the path; vanilla would read node n+1 and crash the server (IndexOutOfBounds)
        super.followThePath();
    }
}

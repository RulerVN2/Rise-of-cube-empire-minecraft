package com.aoe2mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * v685 (như RoN GroupPace): nhóm được lệnh đi chung thì đi theo tốc độ của người chậm nhất. Ai tụt lại quá 3 block so với khoảng cách trung bình
 * thì chạy hết tốc độ để bắt kịp, ai ở trước quá 3 block thì đi chậm lại. Tốc độ chậm nhất cố định lúc ra lệnh.
 */
public final class GroupPace {
    private static final double SLACK = 3.0D, AHEAD = 0.6D;
    private final List<WeakReference<AoeUnitEntity>> members = new ArrayList<>();
    private final double dx, dz, slowest;
    private long refTick = -1;
    private double ref;
    private boolean hasMelee;
    private static final double RANGED_BEHIND = 4.0D;      // v931 (RoN GroupPace): lính bắn xa đi sau lính cận chiến vài block

    public GroupPace(List<AoeUnitEntity> units, BlockPos dest) {
        double s = Double.MAX_VALUE;
        for (AoeUnitEntity u : units) {
            members.add(new WeakReference<>(u));
            s = Math.min(s, u.getAttributeValue(Attributes.MOVEMENT_SPEED));
        }
        this.slowest = s;
        this.dx = dest.getX() + 0.5D;
        this.dz = dest.getZ() + 0.5D;
    }

    private double left(AoeUnitEntity u) { return Math.hypot(u.getX() - dx, u.getZ() - dz); }

    /** Hệ số nhân tốc độ (≤ 1) cho đơn vị này ở tick hiện tại. */
    public double multiplier(AoeUnitEntity u) {
        long now = u.level().getGameTime();
        if (now != refTick) {
            refTick = now;
            double sum = 0.0D, all = 0.0D; int n = 0, na = 0;
            for (WeakReference<AoeUnitEntity> r : members) {
                AoeUnitEntity m = r.get();
                if (m == null || !m.isAlive()) continue;
                double l = left(m);
                all += l; na++;
                if (!m.getUnit().isRanged()) { sum += l; n++; }
            }
            hasMelee = n > 0;                                      // "đội hình ở đâu" = khoảng cách TB của lính cận chiến (nếu có), như RoN
            ref = n > 0 ? sum / n : na > 0 ? all / na : 0.0D;
        }
        double own = u.getAttributeValue(Attributes.MOVEMENT_SPEED);
        if (own <= 0.0D) return 1.0D;
        double cap = Math.min(1.0D, slowest / own);
        double l = left(u);
        double want = ref + (hasMelee && u.getUnit().isRanged() ? RANGED_BEHIND : 0.0D);
        if (l - want > SLACK) return 1.0D;
        if (want - l > SLACK) return cap * AHEAD;
        return cap;
    }
}

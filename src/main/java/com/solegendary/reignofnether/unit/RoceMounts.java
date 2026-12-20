package com.solegendary.reignofnether.unit;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;

/** ROCE (old mod AoeUnitEntity.spawnMount): a cavalry unit spawns with its own mount. The rider is the RoN unit: a Mob
 *  passenger uses its vehicle's navigation, so RoN's move / attack goals drive the mount. Mounts cannot be hurt, carry the
 *  tag "roce_mount" and are removed with their rider (see {@link #dismiss}). */
public final class RoceMounts {
    public static final String TAG = "roce_mount";

    private RoceMounts() {}

    public static void horse(Mob rider, double speed, @Nullable Item armor) {
        mount(rider, EntityType.HORSE.create(rider.level()), speed, armor, true);
    }

    public static void camel(Mob rider, double speed) {
        mount(rider, EntityType.CAMEL.create(rider.level()), speed, null, false);
    }

    private static void mount(Mob rider, @Nullable AbstractHorse m, double speed, @Nullable Item armor, boolean variant) {
        if (m == null) return;
        m.moveTo(rider.getX(), rider.getY(), rider.getZ(), rider.getYRot(), 0.0F);
        m.setTamed(true);
        m.setInvulnerable(true);
        AttributeInstance spd = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) spd.setBaseValue(speed * 1.05);
        AttributeInstance fr = m.getAttribute(Attributes.FOLLOW_RANGE);
        if (fr != null) fr.setBaseValue(64.0);
        CompoundTag t = m.saveWithoutId(new CompoundTag());
        if (variant) t.putInt("Variant", rider.getRandom().nextInt(7) | (rider.getRandom().nextInt(5) << 8));
        t.put("SaddleItem", new ItemStack(Items.SADDLE).save(new CompoundTag()));
        if (armor != null) t.put("ArmorItem", new ItemStack(armor).save(new CompoundTag()));
        m.load(t);
        m.setPersistenceRequired();
        m.getPersistentData().putBoolean(TAG, true);
        rider.level().addFreshEntity(m);
        rider.startRiding(m, true);
    }

    /** Called every tick of the rider: keeps a camel from sitting down (it would stop moving). */
    public static void keepUp(Mob rider) {
        if (rider.getVehicle() instanceof Camel c && c.isCamelSitting()) c.standUpInstantly();
        // the mount never panics (vanilla PanicGoal / camel brain: hurt-by, fire, freezing) - it only carries its rider
        if (rider.getVehicle() instanceof AbstractHorse m && m.getPersistentData().getBoolean(TAG)) {
            watchSpin(rider, m);
            keepHeading(rider, m);
            reachNodes(m);
            breakOrbit(rider, m);
            if (m.getLastHurtByMob() != null) m.setLastHurtByMob(null);
            if (m.isOnFire()) m.clearFire();
            if (m.getTicksFrozen() > 0) m.setTicksFrozen(0);
            // the rider drives the mount: no vanilla goals (PanicGoal, wandering) and no camel brain behaviours (panic, stroll) at all
            if (!m.goalSelector.getAvailableGoals().isEmpty()) m.goalSelector.removeAllGoals(g -> true);
            if (!m.targetSelector.getAvailableGoals().isEmpty()) m.targetSelector.removeAllGoals(g -> true);
            if (m instanceof Camel c && rider.level() instanceof net.minecraft.server.level.ServerLevel sl) {
                @SuppressWarnings("unchecked") net.minecraft.world.entity.ai.Brain<Camel> brain = (net.minecraft.world.entity.ai.Brain<Camel>) (net.minecraft.world.entity.ai.Brain<?>) c.getBrain();
                brain.stopAll(sl, c);
                c.getBrain().removeAllBehaviors();
            }
            if (m instanceof Camel c) {
                c.getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.HURT_BY);
                c.getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.HURT_BY_ENTITY);
                c.getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.AVOID_TARGET);
            }
        }
    }

    /** The mount alone owns the heading (vanilla copies the rider's yaw into the mount and clamps the rider to it, so two writers fought and the
     *  pair spun). The rider never turns on its own: its look goals are removed, and while the pair is idle the rider's yaw / head / body are
     *  pinned to the mount's. While moving or fighting, the rider is left alone so the unit still turns toward its path and target. */
    private static void keepHeading(Mob rider, AbstractHorse m) {
        if (rider.tickCount % 20 == 1)
            rider.goalSelector.removeAllGoals(g -> g instanceof net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
                    || g instanceof net.minecraft.world.entity.ai.goal.RandomLookAroundGoal
                    || g instanceof net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal);
        boolean idle = rider.getTarget() == null && !m.getMoveControl().hasWanted() && m.getNavigation().isDone();
        if (!idle) { ANCHOR.remove(rider); holdResets[0]++; return; }
        String inputs = String.format("in[m xxa=%.3f yya=%.3f zza=%.3f speed=%.3f rider xxa=%.3f zza=%.3f jump=%s ctrl=%s dash=%s ground=%s moveCtl=%s navDone=%s]",
                m.xxa, m.yya, m.zza, m.getSpeed(), rider.xxa, rider.zza, m.isJumping(), m.getControllingPassenger() == rider,
                m instanceof Camel cc && cc.isDashing(), m.onGround(), m.getMoveControl().hasWanted(), m.getNavigation().isDone());
        float y = m.getYRot();
        rider.setYRot(y);
        rider.yRotO = y;
        rider.setYHeadRot(y);
        rider.setYBodyRot(y);
        rider.xxa = 0; rider.zza = 0;
        m.xxa = 0; m.zza = 0;
        brakeIdle(rider, m, inputs);
        holdPosition(rider, m);
    }

    /** diagnostics: the last few times a mount started a path from rest, with the call stack that did it (GameTests print this) */
    public static final java.util.ArrayDeque<String> moveStarts = new java.util.ArrayDeque<>();
    public static void recordMoveStart(Mob mount, net.minecraft.world.level.pathfinder.Path path, Throwable where) {
        StringBuilder sb = new StringBuilder();
        var end = path.getNodeCount() > 0 ? path.getEndNode().asBlockPos().toShortString() : "-";
        sb.append("{mount at ").append(mount.blockPosition().toShortString()).append(" tick ").append(mount.tickCount).append(" end ").append(end).append(" nodes ").append(path.getNodeCount()).append(" via ");
        var st = where.getStackTrace();
        for (int i = 1; i < Math.min(st.length, 9); i++) sb.append(st[i].getClassName().substring(st[i].getClassName().lastIndexOf('.') + 1)).append('.').append(st[i].getMethodName()).append(':').append(st[i].getLineNumber()).append(" < ");
        sb.append("}");
        synchronized (moveStarts) { moveStarts.addLast(sb.toString()); while (moveStarts.size() > 12) moveStarts.removeFirst(); }
    }

    /** where an idle mount stood when it became idle: {x, z} */
    private static final java.util.Map<Mob, double[]> ANCHOR = new java.util.WeakHashMap<>();
    /** how many ticks an idle mount was put back on its spot (GameTests read this) */
    public static int holds = 0;
    /** diagnostics: how often the anchor was dropped: [not idle, hurt, off the ground] */
    public static final int[] holdResets = new int[3];

    /** GameTests (camelRiderCrossesStepsWithRtsPaths): an idle mount with no order, no path and every input at zero still crept ~0.011 blocks per tick
     *  (up to 6 blocks past its goal); the source was never found (not the mount's or rider's input, dash, MoveControl or navigation). Whatever it is,
     *  an idle mount stays where it stopped: its horizontal position is put back each tick. Not while it is being hurt (knockback still works)
     *  or off the ground. */
    private static void holdPosition(Mob rider, AbstractHorse m) {
        if (rider.hurtTime > 0 || m.hurtTime > 0) { ANCHOR.remove(rider); holdResets[1]++; return; }
        if (!m.onGround()) { ANCHOR.remove(rider); holdResets[2]++; return; }
        double[] a = ANCHOR.get(rider);
        if (a == null) { ANCHOR.put(rider, new double[]{m.getX(), m.getZ()}); return; }
        double dx = m.getX() - a[0], dz = m.getZ() - a[1];
        if (dx * dx + dz * dz > 0.03 * 0.03) {
            holds++;
            m.setPos(a[0], m.getY(), a[1]);
        }
    }

    /** how many ticks an idle mount (no order, no path, no input) still carried horizontal speed and was braked (GameTests read this) */
    public static int idleBrakes = 0;
    public static String lastIdleBrake = "";
    private static final java.util.Map<Mob, int[]> BRAKE_LOG = new java.util.WeakHashMap<>();   // {tick of last log, consecutive brakes}

    /** GameTests: a Knight / Camel Rider that had arrived kept sliding at a steady ~0.056 blocks per tick with no path, no MoveControl target and
     *  zero input on the mount and the rider (nothing in the mod writes that speed). An idle mount stands still: drop the leftover speed, and log the
     *  speed seen at the start of the next tick so a source that re-applies it every tick shows up as a repeating value. */
    /** Speeds below this are left alone. It was 0.02, exactly the speed an arrived mount crept at in GameTests (camelRiderCrossesStepsWithRtsPaths:
     *  0.020, 0.000 per tick for hundreds of ticks, 6 blocks past the goal): the brake then fired on some ticks and not on others. */
    private static final double BRAKE_MIN_SPEED = 0.003;

    private static void brakeIdle(Mob rider, AbstractHorse m, String inputs) {
        net.minecraft.world.phys.Vec3 d = m.getDeltaMovement();
        double h = Math.hypot(d.x, d.z);
        int[] st = BRAKE_LOG.computeIfAbsent(rider, r -> new int[]{0, 0});
        if (h < BRAKE_MIN_SPEED) { st[1] = 0; return; }
        if (!m.onGround()) return;
        idleBrakes++;
        st[1]++;
        lastIdleBrake = String.format("delta=%.3f,%.3f consecutive=%d wanted=%s onPos=%s %s", d.x, d.z, st[1], m.getMoveControl().hasWanted(), m.getOnPos(), inputs);
        if (rider.tickCount - st[0] >= 100) {
            st[0] = rider.tickCount;
            com.solegendary.reignofnether.ReignOfNether.LOGGER.info("[MountIdlePush] {} on {}: {}", rider.getType(), m.getType(), lastIdleBrake);
        }
        m.setDeltaMovement(0, d.y, 0);
    }

    /** Vanilla counts a waypoint as reached only when the mob is within |dy| < 1 of the node. A tall mount that stands one block off the node's
     *  height (steps, slabs, a path node one level up or down) circles the waypoint forever, hopping at it (the player's observation: the spin starts
     *  when going up or down a block). A mount is wide: reaching a node horizontally is enough while the height gap is under 2.5 blocks. */
    private static void reachNodes(AbstractHorse m) {
        var path = m.getNavigation().getPath();
        if (path == null || path.isDone()) return;
        var n = path.getNextNode();
        double dx = m.getX() - (n.x + 0.5), dz = m.getZ() - (n.z + 0.5), dy = Math.abs(m.getY() - n.y);
        if (dx * dx + dz * dz < 0.85 * 0.85 && dy >= 1.0 && dy < 2.5) path.advance();
    }

    /** how many times {@link #breakOrbit} had to step in (GameTests assert it stays 0) */
    public static int orbitBreaks = 0;

    private static final java.util.Map<Mob, float[]> ORBIT = new java.util.WeakHashMap<>();   // {lastYaw, consecutive fast-turn ticks}

    /** Log 471ca7c0: with the rider idle, the mount's MoveControl turns the full 90 deg every tick while pushing forward (zza 0.32) - it circles a
     *  waypoint that sits within ~0.2 blocks of itself and never reaches it. A real turn toward a destination ends in 2-3 ticks, so 6 ticks in
     *  a row of 45+ deg turns is that orbit: drop the path and the rider's move order, and stop the push. */
    private static void breakOrbit(Mob rider, AbstractHorse m) {
        float[] o = ORBIT.computeIfAbsent(rider, r -> new float[]{m.getYRot(), 0});
        float d = Math.abs(net.minecraft.util.Mth.wrapDegrees(m.getYRot() - o[0]));
        o[0] = m.getYRot();
        o[1] = d >= 45 ? o[1] + 1 : 0;
        if (o[1] < 6) return;
        o[1] = 0;
        orbitBreaks++;
        com.solegendary.reignofnether.ReignOfNether.LOGGER.warn("[MountOrbit] {} on {}: circling at {}, path and move order dropped", rider.getType(), m.getType(), m.blockPosition());
        var path = m.getNavigation().getPath();
        if (path != null && !path.isDone()) {
            var n = path.getNextNode();
            com.solegendary.reignofnether.ReignOfNether.LOGGER.warn("[MountOrbit] mount y={} nextNode=({},{},{}) dy={} horizontal={} nodes={}/{} maxUpStep={} mountSize={}x{} riderMaxUpStep={}",
                    String.format("%.2f", m.getY()), n.x, n.y, n.z, String.format("%.2f", m.getY() - n.y),
                    String.format("%.2f", Math.hypot(m.getX() - (n.x + 0.5), m.getZ() - (n.z + 0.5))), path.getNextNodeIndex(), path.getNodeCount(),
                    m.maxUpStep(), m.getBbWidth(), m.getBbHeight(), rider.maxUpStep());
        } else {
            com.solegendary.reignofnether.ReignOfNether.LOGGER.warn("[MountOrbit] no path; mount y={} wanted={} jumping={} maxUpStep={}",
                    String.format("%.2f", m.getY()), m.getMoveControl().hasWanted(), m.jumping, m.maxUpStep());
        }
        m.getNavigation().stop();
        m.setZza(0);
        m.setXxa(0);
        if (rider instanceof com.solegendary.reignofnether.unit.interfaces.Unit u && u.getMoveGoal() != null)
            u.getMoveGoal().setMoveTarget(null);
        m.getNavigation().stop();
    }

    // --- spin diagnostics: a mount that turns a lot without going anywhere is logged (once per episode) and stopped, so the log shows why
    private static final java.util.Map<Mob, float[]> SPIN = new java.util.WeakHashMap<>();   // {turned, lastYaw, startX, startZ, ticks}

    private static final java.util.Map<Mob, Integer> TRACE = new java.util.WeakHashMap<>();   // ticks of per-tick tracing left after a spin was detected

    private static void trace(Mob rider, AbstractHorse m) {
        Integer left = TRACE.get(rider);
        if (left == null) return;
        com.solegendary.reignofnether.ReignOfNether.LOGGER.warn("[MountSpin-trace {}] mount yRot={} body={} head={} zza={} xxa={} jump={} | rider yRot={} body={} head={} zza={} xxa={} | delta={} controller={} controlledLocal={}",
                left, String.format("%.0f", m.getYRot()), String.format("%.0f", m.yBodyRot), String.format("%.0f", m.yHeadRot), m.zza, m.xxa, m.jumping,
                String.format("%.0f", rider.getYRot()), String.format("%.0f", rider.yBodyRot), String.format("%.0f", rider.yHeadRot), rider.zza, rider.xxa,
                m.getDeltaMovement(), m.getControllingPassenger(), m.isControlledByLocalInstance());
        if (left <= 1) TRACE.remove(rider); else TRACE.put(rider, left - 1);
    }

    private static void watchSpin(Mob rider, AbstractHorse m) {
        trace(rider, m);
        float[] w = SPIN.computeIfAbsent(rider, r -> new float[]{0, m.getYRot(), (float) m.getX(), (float) m.getZ(), 0});
        w[0] += Math.abs(net.minecraft.util.Mth.wrapDegrees(m.getYRot() - w[1]));
        w[1] = m.getYRot();
        if (++w[4] < 100) return;
        double moved = Math.hypot(m.getX() - w[2], m.getZ() - w[3]);
        if (w[0] > 540 && moved < 3.0) {
            com.solegendary.reignofnether.ReignOfNether.LOGGER.warn("[MountSpin] {} on {} turned {} deg in 5 s and moved {} blocks at {}; rider target={} nav.done={} navTarget={} wanted={} onGround={} hCollision={} speed={} delta={} pose={}",
                    rider.getType(), m.getType(), (int) w[0], String.format("%.1f", moved), m.blockPosition(), rider.getTarget(), m.getNavigation().isDone(),
                    m.getNavigation().getTargetPos(), m.getMoveControl().hasWanted(), m.onGround(), m.horizontalCollision, m.getSpeed(), m.getDeltaMovement(), m.getPose());
            m.getNavigation().stop();
            TRACE.put(rider, 30);                          // log the next 30 ticks one by one
            rider.stopRiding();                            // and reset the pair: a fresh ride clears whatever state the two were fighting over
            rider.startRiding(m, true);
        }
        w[0] = 0; w[2] = (float) m.getX(); w[3] = (float) m.getZ(); w[4] = 0;
    }

    public static void dismiss(Mob rider) {
        if (!rider.level().isClientSide() && rider.getVehicle() instanceof AbstractHorse m && m.getPersistentData().getBoolean(TAG))
            m.discard();
    }
}

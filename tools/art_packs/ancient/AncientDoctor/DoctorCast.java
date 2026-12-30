// Standalone Java 17 adapter. One server-side instance per caster.
public final class DoctorCast<T> {
    public enum Side { ALLY, ENEMY, NEUTRAL }
    public interface World<U> {
        Side relation(U caster, U unit);
        boolean alive(U unit);
        boolean injured(U unit);
        boolean canReach(U caster, U unit);
        void poison(U caster, U enemy);
        void launchFlask(U caster, U ally);
        void heal(U caster, U ally);
    }

    private final T caster;
    private final World<T> world;
    private T target;
    private int elapsed;
    private boolean healing;
    public DoctorCast(T caster, World<T> world) {
        this.caster = caster;
        this.world = world;
    }
    private boolean allowed(T unit, boolean ally) {
        if (unit == null || caster.equals(unit) || !world.alive(unit)) return false;
        Side side = world.relation(caster, unit);
        return ally ? side == Side.ALLY && world.injured(unit) : side == Side.ENEMY;
    }
    public boolean begin(T unit, boolean heal) {
        if (target != null || !world.alive(caster) || !allowed(unit, heal)
                || !world.canReach(caster, unit)) return false;
        target = unit;
        healing = heal;
        elapsed = 0;
        return true;
    }
    public String animation() {
        if (target == null) return "idle";
        return "animation.ancient.plague_doctor." + (healing ? "throw_heal" : "cast_poison");
    }
    public void cancel() { target = null; }
    public void tick() {
        if (target == null) return;
        if (!world.alive(caster)) { cancel(); return; }
        ++elapsed;
        if (elapsed == (healing ? 12 : 11)) {
            if (!allowed(target, healing) || !world.canReach(caster, target)) { cancel(); return; }
            if (healing) world.launchFlask(caster, target);
            else world.poison(caster, target);
        }
        if (elapsed >= (healing ? 28 : 32)) cancel();
    }
    // Invoke once on the server when a flask impacts, then discard the projectile.
    public void impact(T hit) {
        if (allowed(hit, true)) world.heal(caster, hit);
    }
}

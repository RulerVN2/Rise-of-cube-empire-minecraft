// Java 17. One instance per unit. Call tick() once per server tick.
public final class ImmortalController {
    public enum Mode { SPEAR, BOW }
    public enum Event { NONE, THRUST, SHOOT, CHANGED }
    private Mode mode = Mode.SPEAR;
    private int tick, duration;
    private boolean switching;

    public Mode mode() { return mode; }
    public boolean busy() { return duration != 0; }
    public boolean toggle() { return start(true); }
    public boolean attack() { return start(false); }
    private boolean start(boolean swap) {
        if (busy()) return false;
        tick = 0;
        switching = swap;
        duration = swap ? 16 : mode == Mode.SPEAR ? 17 : 24;
        return true;
    }
    public String animation(boolean moving) {
        boolean melee = mode == Mode.SPEAR;
        String clip = switching ? (melee ? "to_bow" : "to_spear")
            : busy() ? (melee ? "thrust" : "shoot")
            : moving ? (melee ? "march" : "bow_walk") : (melee ? "guard" : "bow_ready");
        return "animation.ancient.immortal." + clip;
    }
    public Event tick() {
        if (!busy()) return Event.NONE;
        if (++tick >= duration) {
            duration = tick = 0;
            if (switching) {
                switching = false;
                mode = mode == Mode.SPEAR ? Mode.BOW : Mode.SPEAR;
                return Event.CHANGED;
            }
        } else if (!switching) {
            if (mode == Mode.SPEAR && tick == 8) return Event.THRUST;
            if (mode == Mode.BOW && tick == 15) return Event.SHOOT;
        }
        return Event.NONE;
    }
}

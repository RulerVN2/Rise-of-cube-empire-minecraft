package com.solegendary.reignofnether.unit.interfaces;

/** ROCE (Ancient): which clip of the artist's model a unit plays (RoceBbModel.Kind.ANCIENT). */
public interface AncientAnimated {
    default String idleClip() { return "idle"; }
    default String moveClip() { return "walk"; }
    /** a clip played while the unit is moving fast, or null */
    default String runClip() { return null; }
    /** the clip running right now from the unit's own counter, or null */
    default String actClip() { return null; }
    /** ticks since that clip started */
    default int actClipAge() { return -1; }
    /** the clip of a hand to hand blow, played on each swing */
    default String blowClip() { return "attack"; }
    /** second of that clip at which the weapon lands: the clip starts a quarter of a second before it, as the damage falls at once */
    default float blowImpact() { return 0.25F; }
}

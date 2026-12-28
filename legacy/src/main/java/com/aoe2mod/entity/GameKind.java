package com.aoe2mod.entity;

/** Wild game: registry id, stats, temperament. */
public enum GameKind {
    //          id               health   speed  damage   retaliates  width  height   model scale
    BOAR("wild_boar", 22.0D, 0.30D, 5.0D, true, 0.9F, 0.9F, 1.0F, 55),
    DEER("deer", 14.0D, 0.32D, 0.0D, false, 0.8F, 1.9F, 1.0F, 25),
    ELEPHANT("wild_elephant", 70.0D, 0.22D, 12.0D, true, 2.0F, 2.9F, 1.5F, 130);

    public final String id;
    public final double health;
    public final double speed;
    public final double damage;
    public final boolean fightsBack;
    public final float width;
    public final float height;
    public final float modelScale;
    public final int food;   // Food the player gets when killing it (see GatherRates.forKill)

    GameKind(String id, double health, double speed, double damage, boolean fightsBack,
             float width, float height, float modelScale, int food) {
        this.id = id;
        this.health = health;
        this.speed = speed;
        this.damage = damage;
        this.fightsBack = fightsBack;
        this.width = width;
        this.height = height;
        this.modelScale = modelScale;
        this.food = food;
    }
}

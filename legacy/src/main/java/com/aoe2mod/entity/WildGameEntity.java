package com.aoe2mod.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Wild game (boar, deer, elephant). One class, three EntityTypes.
 * Boar and elephant retaliate when hit; deer flee. A player's kill gives Food (see GatherRates).
 */
public class WildGameEntity extends PathfinderMob {
    private GameKind kind;

    public WildGameEntity(EntityType<? extends WildGameEntity> type, Level level) {
        super(type, level);
        this.kind = getKind();
        this.noCulling = true;   // not culled by view blocks (the RTS camera made units blink in and out)
    }

    /** registerGoals() runs in Mob's constructor (before fields are set), so derive from EntityType. */
    public GameKind getKind() {
        if (kind == null) {
            GameKind found = GameKind.BOAR;
            var key = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(getType());
            for (GameKind k : GameKind.values()) if (key != null && k.id.equals(key.getPath())) found = k;
            kind = found;
        }
        return kind;
    }

    public static AttributeSupplier.Builder createAttributes(GameKind kind) {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, kind.health)
                .add(Attributes.MOVEMENT_SPEED, kind.speed)
                .add(Attributes.ATTACK_DAMAGE, Math.max(kind.damage, 0.1D))
                .add(Attributes.KNOCKBACK_RESISTANCE, kind == GameKind.ELEPHANT ? 0.8D : 0.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LeafGuard.check(this);   // v364: wild game doesn't stand on leaves / pumpkins / melons / berry bushes
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (getKind().fightsBack) {
            this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25D, true));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        } else {
            this.goalSelector.addGoal(1, new PanicGoal(this, 1.6D));
        }
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    /** Natural spawn spots: grass / dirt ground with enough light. */
    public static boolean checkSpawn(EntityType<? extends WildGameEntity> type,
                                     net.minecraft.world.level.LevelAccessor level,
                                     net.minecraft.world.entity.MobSpawnType reason,
                                     net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON) && level.getRawBrightness(pos, 0) > 8;
    }

    // Temporarily similar vanilla sounds (no own sounds yet).
    @Override
    protected SoundEvent getAmbientSound() {
        return switch (kind) {
            case BOAR -> SoundEvents.PIG_AMBIENT;
            case DEER -> SoundEvents.SHEEP_AMBIENT;
            case ELEPHANT -> SoundEvents.RAVAGER_AMBIENT;
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return switch (kind) {
            case BOAR -> SoundEvents.PIG_HURT;
            case DEER -> SoundEvents.SHEEP_HURT;
            case ELEPHANT -> SoundEvents.RAVAGER_HURT;
        };
    }

    @Override
    protected SoundEvent getDeathSound() {
        return switch (kind) {
            case BOAR -> SoundEvents.PIG_DEATH;
            case DEER -> SoundEvents.SHEEP_DEATH;
            case ELEPHANT -> SoundEvents.RAVAGER_DEATH;
        };
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;      // RTS: the player is moved with the camera (RtsRecenter) so game at the old spot counts as "far" and vanishes; like vanilla Animal, never despawn
    }
}

package com.solegendary.reignofnether.unit.units.monsters;

import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.ability.Abilities;
import com.solegendary.reignofnether.ability.AbilityClientboundPacket;
import com.solegendary.reignofnether.ability.abilities.HookPull;
import com.solegendary.reignofnether.keybinds.Keybindings;
import com.solegendary.reignofnether.registrars.MobEffectRegistrar;
import com.solegendary.reignofnether.roce.RoceTech;
import com.solegendary.reignofnether.unit.Relationship;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** ROCE (The Horde, Crypt): Chainhook Brute (id: Zombie Brute, old mod). RoN Zombie logic with the old mod's stats: slow, heavily armoured melee.
 *  Hook Pull ({@link HookPull}): throws its hook at an enemy unit and drags it in. Timing of the art's hook_pull clip: the hook lands at tick 18, pulls during ticks 21-32. */
public class ZombieBruteUnit extends ZombieUnit {
    final static public float attackDamage = 7f;
    final static public float attacksPerSecond = 0.5f;
    final static public float maxHealth = 45f;
    final static public float armorValue = 5f;
    final static public float movementSpeed = 0.22f;
    final static public float attackRange = 2;
    final static public float aggroRange = 10;
    final static public float rangedDamageResist = 0.2f;

    public ZombieBruteUnit(EntityType<? extends Zombie> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Unit.createDefaultAttributes()
                .add(Attributes.MOVEMENT_SPEED, movementSpeed)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.ARMOR, armorValue)
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.FOLLOW_RANGE, Unit.getFollowRange())
                .add(AttributeRegistrar.ATTACK_DAMAGE.get(), attackDamage)
                .add(AttributeRegistrar.ATTACKS_PER_SECOND.get(), attacksPerSecond)
                .add(AttributeRegistrar.ATTACK_RANGE.get(), attackRange)
                .add(AttributeRegistrar.AGGRO_RANGE.get(), aggroRange)
                .add(AttributeRegistrar.SIGHT_RANGE.get(), Unit.DEFAULT_SIGHT_RANGE)
                .add(AttributeRegistrar.RANGED_DAMAGE_RESIST.get(), rangedDamageResist)
                .add(AttributeRegistrar.MAGIC_DAMAGE_RESIST.get(), 0)
                .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0);
    }

    @Override public ResourceCost getCost() { return ResourceCosts.ZOMBIE_BRUTE; }

    /** old mod: Brute Warhammer in hand and the Immersive "heavy" armour set; the helmet is only for looks, the sun still burns it like a plain Zombie. */
    @Override
    public void setupEquipmentAndUpgradesServer() {
        this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, com.solegendary.reignofnether.roce.RoceWeapons.looksOnly(new net.minecraft.world.item.ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.BRUTE_WARHAMMER.get())));
        this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.ZOMBIE_BRUTE_HELMET.get()));
        this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.ZOMBIE_BRUTE_CHESTPLATE.get()));
        this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new net.minecraft.world.item.ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.ZOMBIE_BRUTE_LEGGINGS.get()));
        this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new net.minecraft.world.item.ItemStack(com.solegendary.reignofnether.registrars.ItemRegistrar.ZOMBIE_BRUTE_BOOTS.get()));
    }

    @Override
    public SunlightEffect getSunlightEffect() { return SunlightEffect.FIRE; }

    // ------------------------------------------------------------------ Hook Pull

    public static final HookPull HOOK_PULL = new HookPull();
    public static final Abilities ABILITIES = new Abilities();
    static { ABILITIES.add(HOOK_PULL, Keybindings.abilitySlot1); }

    public static final int HOOK_LATCH_TICK = 18, HOOK_FIRST_PULL = 21, HOOK_LAST_PULL = 32, HOOK_END = 36;
    /** the drawn size of the model, which the length of the chain has to take into account */
    public static final float MODEL_SCALE = 0.95f;
    /** units at least this wide (War Bear, Ravager, Abomination, Hoglin...) are too heavy to drag */
    public static final float TOO_WIDE = 1.29f;
    private static final double HOOK_STOP = 1.75, MAX_HEIGHT_DIFFERENCE = 1.5;
    private static final int NO_HOOK = -2, HOOK_MISSED = -1;

    /** synced: entity id of the unit at the end of the chain, or NO_HOOK / HOOK_MISSED */
    private static final EntityDataAccessor<Integer> HOOKED = SynchedEntityData.defineId(ZombieBruteUnit.class, EntityDataSerializers.INT);
    /** ticks since the throw, counted on both sides */
    private int hookAge = 0;
    /** a unit it was told to hook and is still walking to (server) */
    private LivingEntity hookOrder = null;
    private double pullFrom = 0;
    /** client: the last distance the model has drawn the chain at, for a hook that found nothing */
    public float drawnHookDistance = 4.5f;

    @Override public Abilities getAbilities() { return ABILITIES; }
    @Override public void updateAbilityButtons() { }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HOOKED, NO_HOOK);
    }

    public boolean isHooking() { return this.entityData.get(HOOKED) != NO_HOOK; }
    public boolean hasHookMissed() { return this.entityData.get(HOOKED) == HOOK_MISSED; }
    public boolean isBusyWithHook() { return isHooking() || hookOrder != null; }
    public int getHookAge() { return hookAge; }
    public LivingEntity getHooked() { return this.entityData.get(HOOKED) >= 0 && level().getEntity(this.entityData.get(HOOKED)) instanceof LivingEntity e ? e : null; }

    /** what a hook can drag at all, whoever owns it: not a building, a hero, a flyer, an engine, a rider or a mount, nor a very large unit */
    public static boolean isHookable(LivingEntity e) {
        return e instanceof Unit u && !(e instanceof com.solegendary.reignofnether.unit.interfaces.HeroUnit) && e.isAlive() && !e.isRemoved() && !u.isFlyingUnit() && !RoceTech.isMachine(e) && !RoceTech.isCavalry(e) && !e.isPassenger() && !e.isVehicle() && e.getBbWidth() < TOO_WIDE;
    }

    private boolean canHook(LivingEntity e) {
        return e != this && isHookable(e) && e.level() == level() && UnitServerEvents.getUnitToEntityRelationship(this, e) == Relationship.HOSTILE;
    }

    private static double flatDistance(Entity a, Entity b) { return Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ()); }
    private double stopDistance(LivingEntity e) { return Math.max(HOOK_STOP, (getBbWidth() + e.getBbWidth()) * 0.5 + 0.12); }

    private boolean inHookReach(LivingEntity e, double extra) {
        return flatDistance(this, e) <= HookPull.RANGE + extra && Math.abs(getY() - e.getY()) <= MAX_HEIGHT_DIFFERENCE && hasLineOfSight(e);
    }

    /** the player's order: walks into reach first */
    public void orderHook(LivingEntity target) {
        if (!level().isClientSide() && !isHooking() && canHook(target)) hookOrder = target;
    }

    private void beginHook(LivingEntity target) {
        hookOrder = null;
        hookAge = 0;
        this.entityData.set(HOOKED, target.getId());
        getNavigation().stop();
        HOOK_PULL.setToMaxCooldown(this);
        AbilityClientboundPacket.sendSetCooldownPacket(getId(), HOOK_PULL.action, HOOK_PULL.cooldownMax);
        playSound(SoundEvents.CHAIN_PLACE, 1.5F, 0.8F);
    }

    private void endHook() { this.entityData.set(HOOKED, NO_HOOK); hookAge = 0; }

    /** no attack and no chase while it handles the hook */
    @Override public LivingEntity getTarget() { return !level().isClientSide() && isBusyWithHook() ? null : super.getTarget(); }
    /** a new order does not waste a hook in the air; Stop, a stun or death do */
    @Override public boolean ignoreNonStopCommands() { return isHooking(); }
    @Override public void resetBehaviours() { if (level().isClientSide()) return; hookOrder = null; if (isHooking()) endHook(); }

    private void face(Entity e) {
        float yaw = (float) (Mth.atan2(e.getZ() - getZ(), e.getX() - getX()) * (180.0 / Math.PI)) - 90.0F;
        setYRot(yaw); yBodyRot = yaw; yHeadRot = yaw;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            hookAge = isHooking() ? hookAge + 1 : 0;
            if (getHooked() != null) face(getHooked());
            return;
        }
        if (isRemoved() || !isAlive()) return;
        if (isHooking()) tickHook();
        else if (hookOrder != null) {
            if (!canHook(hookOrder)) hookOrder = null;
            else if (inHookReach(hookOrder, 0)) beginHook(hookOrder);
            else if (tickCount % 10 == 0) getNavigation().moveTo(hookOrder, getSpeedModifier());
        }
        else if (tickCount % 5 == 0 && HOOK_PULL.isAutocasting(this) && HOOK_PULL.isOffCooldown(this)) {
            LivingEntity t = getTargetGoal().getTarget();
            if (t != null && canHook(t) && inHookReach(t, 0) && flatDistance(this, t) > stopDistance(t) + 1.25 && !hookedByAnother(t)) beginHook(t);
        }
    }

    private boolean hookedByAnother(LivingEntity t) {
        return !level().getEntitiesOfClass(ZombieBruteUnit.class, t.getBoundingBox().inflate(HookPull.RANGE + 1), b -> b != this && b.getHooked() == t).isEmpty();
    }

    private void tickHook() {
        hookAge++;
        getNavigation().stop();
        LivingEntity t = getHooked();
        if (hasHookMissed()) { if (hookAge >= HOOK_LAST_PULL) endHook(); return; }
        if (t != null) face(t);
        if (hookAge < HOOK_LATCH_TICK) return;
        if (hookAge == HOOK_LATCH_TICK) {
            if (t == null || !canHook(t) || !inHookReach(t, 1.5)) { this.entityData.set(HOOKED, HOOK_MISSED); return; }
            pullFrom = flatDistance(this, t);
            t.addEffect(new MobEffectInstance(MobEffectRegistrar.STUN.get(), HOOK_LAST_PULL - HOOK_LATCH_TICK + 1), this);
            playSound(SoundEvents.CHAIN_HIT, 1.5F, 0.7F);
            t.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 0.8F);
            return;
        }
        if (hookAge >= HOOK_END) {
            endHook();
            if (t != null && canHook(t)) getTargetGoal().setTarget(t);
            return;
        }
        if (hookAge < HOOK_FIRST_PULL || hookAge > HOOK_LAST_PULL) return;
        if (t == null || !canHook(t)) { endHook(); return; }
        double stop = stopDistance(t), d = flatDistance(this, t);
        double u = (hookAge - HOOK_FIRST_PULL + 1.0) / (HOOK_LAST_PULL - HOOK_FIRST_PULL + 1.0);
        double step = d - (pullFrom - (pullFrom - stop) * u * u * (3 - 2 * u));
        if (d <= stop || step <= 1.0E-4) return;
        Vec3 delta = new Vec3((getX() - t.getX()) * step / d, 0, (getZ() - t.getZ()) * step / d);
        if (t.level().noCollision(t, t.getBoundingBox().move(delta))) t.move(MoverType.SELF, delta);
        else if (t.level().noCollision(t, t.getBoundingBox().move(delta.add(0, 1.01, 0)))) t.setPos(t.getX() + delta.x, t.getY() + 1.01, t.getZ() + delta.z);   // up a step of the ground
        else endHook();   // never through a wall
    }

    /** the chain reaches far out of its own box */
    @Override public AABB getBoundingBoxForCulling() { return isHooking() ? getBoundingBox().inflate(HookPull.RANGE + 1) : super.getBoundingBoxForCulling(); }
}

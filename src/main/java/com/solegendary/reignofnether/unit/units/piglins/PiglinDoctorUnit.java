package com.solegendary.reignofnether.unit.units.piglins;

import com.solegendary.reignofnether.ability.Abilities;
import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.ability.AbilityClientboundPacket;
import com.solegendary.reignofnether.ability.abilities.PlaceHealingWard;
import com.solegendary.reignofnether.ability.abilities.PlaceScoutEye;
import com.solegendary.reignofnether.entities.HealingWard;
import com.solegendary.reignofnether.entities.ScoutEye;
import com.solegendary.reignofnether.player.PlayerServerEvents;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.resources.Resources;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.resources.ResourcesServerEvents;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.monsters.AbstractTotem;
import com.solegendary.reignofnether.unit.units.villagers.RoceVillagerSoldier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** ROCE (Nether, Basalt Springs): Piglin Doctor. A support unit that plants Healing Wards and Scout Eyes (max 3 of each, they cost a little wood and gold)
 *  and defends itself with a stone axe (low damage). The "place_ward" clip of its model plays while it plants; the object appears halfway (tick 10 of 20). */
public class PiglinDoctorUnit extends RoceVillagerSoldier {
    final static public float maxHealth = 45f, movementSpeed = 0.25f, attackDamage = 2f, attacksPerSecond = 0.7f, armorValue = 0f, rangedDamageResist = 0f;
    public static final float REACH = 4f;
    public static final int PLACE_TICKS = 20, PLACE_AT = 10;

    public static final PlaceHealingWard WARD_ABILITY = new PlaceHealingWard();
    public static final PlaceScoutEye EYE_ABILITY = new PlaceScoutEye();
    private static final Abilities DOCTOR_ABILITIES = new Abilities();
    static { DOCTOR_ABILITIES.add(WARD_ABILITY); DOCTOR_ABILITIES.add(EYE_ABILITY); }

    public static final EntityDataAccessor<Boolean> PLACING = SynchedEntityData.defineId(PiglinDoctorUnit.class, EntityDataSerializers.BOOLEAN);

    private Ability pendingAbility;       // walking to the spot
    private BlockPos pendingPos;
    private Ability placeAbility;         // planting right now
    private BlockPos placePos;
    private int placeStart = -1;

    public PiglinDoctorUnit(EntityType<? extends Vindicator> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, 2f, armorValue, rangedDamageResist);
    }

    @Override protected void defineSynchedData() { super.defineSynchedData(); this.entityData.define(PLACING, false); }
    public boolean isPlacing() { return this.entityData.get(PLACING); }

    @Override protected VillagerProfession profession() { return null; }
    @Override protected boolean ranged() { return false; }
    @Override protected ItemStack mainHandItem() { return com.solegendary.reignofnether.roce.RoceWeapons.looksOnly(new ItemStack(Items.STONE_AXE)); }
    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.PIGLIN_DOCTOR; }
    @Override public Abilities getAbilities() { return DOCTOR_ABILITIES; }
    @Override public void updateAbilityButtons() { }

    /** Called (server side) by the two abilities: plant now if close enough, otherwise walk there first. */
    public void requestPlace(Ability ability, BlockPos bp) {
        if (level().isClientSide()) return;
        placeAbility = null; placeStart = -1; this.entityData.set(PLACING, false);
        if (flatDistanceTo(bp) <= REACH) {
            startPlacing(ability, bp);
        } else {
            pendingAbility = ability; pendingPos = bp;
            if (getMoveGoal() != null) getMoveGoal().setMoveTarget(bp);
        }
    }

    private double flatDistanceTo(BlockPos bp) {
        double dx = bp.getX() + 0.5 - getX(), dz = bp.getZ() + 0.5 - getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    private void startPlacing(Ability ability, BlockPos bp) {
        pendingAbility = null; pendingPos = null;
        if (getMoveGoal() != null) getMoveGoal().stopMoving();
        placeAbility = ability; placePos = bp; placeStart = tickCount;
        this.entityData.set(PLACING, true);
        this.getLookControl().setLookAt(bp.getX() + 0.5, bp.getY() + 1, bp.getZ() + 0.5);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || !(level() instanceof ServerLevel sl)) return;
        if (pendingAbility != null) {
            if (getMoveGoal() == null || !pendingPos.equals(getMoveGoal().getMoveTarget())) {       // a new order replaced the walk
                pendingAbility = null; pendingPos = null;
            } else if (flatDistanceTo(pendingPos) <= REACH - 0.5) {
                startPlacing(pendingAbility, pendingPos);
            }
        }
        if (placeAbility != null) {
            int t = tickCount - placeStart;
            if (t >= PLACE_AT && placePos != null) {
                Ability a = placeAbility; BlockPos bp = placePos;
                placePos = null;
                plant(sl, a, bp);
            }
            if (t >= PLACE_TICKS) { placeAbility = null; placeStart = -1; this.entityData.set(PLACING, false); }
        }
    }

    private void plant(ServerLevel sl, Ability ability, BlockPos bp) {
        boolean ward = ability == WARD_ABILITY;
        if (!ability.isOffCooldown(this)) return;
        int wood = ward ? PlaceHealingWard.COST_WOOD : PlaceScoutEye.COST_WOOD, ore = ward ? PlaceHealingWard.COST_ORE : PlaceScoutEye.COST_ORE;
        String owner = getOwnerName();
        if (!ResourcesServerEvents.canAfford(owner, com.solegendary.reignofnether.resources.ResourceName.WOOD, wood)
                || !ResourcesServerEvents.canAfford(owner, com.solegendary.reignofnether.resources.ResourceName.ORE, ore)) {
            PlayerServerEvents.sendMessageToPlayer(owner, "abilities.reignofnether.place_not_enough_resources");
            return;
        }
        EntityType<? extends AbstractTotem> type = ward ? EntityRegistrar.HEALING_WARD.get() : EntityRegistrar.SCOUT_EYE.get();
        int max = ward ? HealingWard.MAX_PER_PLAYER : ScoutEye.MAX_PER_PLAYER;
        // at the limit the oldest one goes away
        List<AbstractTotem> mine = new ArrayList<>();
        for (LivingEntity le : new ArrayList<>(UnitServerEvents.getAllUnits()))
            if (le.getType() == type && le instanceof AbstractTotem t && owner.equals(t.getOwnerName()) && le.isAlive()) mine.add(t);
        mine.sort((a, b) -> Integer.compare(b.tickCount, a.tickCount));
        while (mine.size() >= max) mine.remove(0).kill();
        if (UnitServerEvents.spawnMob(type, sl, bp, owner) == null) return;
        ResourcesServerEvents.addSubtractResources(new Resources(owner, 0, -wood, -ore));
        ability.setToMaxCooldown(this);
        AbilityClientboundPacket.sendSetCooldownPacket(getId(), ability.action, ability.cooldownMax);
    }
}

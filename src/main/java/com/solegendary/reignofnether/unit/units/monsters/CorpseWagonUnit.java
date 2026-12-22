package com.solegendary.reignofnether.unit.units.monsters;

import com.solegendary.reignofnether.entities.RoceShell;
import com.solegendary.reignofnether.fogofwar.FogOfWarClientboundPacket;
import com.solegendary.reignofnether.registrars.ItemRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.RoceSiegeUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.RoceVillagerSoldier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** ROCE (The Horde, Blight Forge): Corpse Wagon (old mod). Slow siege cart that flings rotting corpses (explosive shots, range 22) at units and buildings. Model: the old mod's Grave Hauler (variant of Breakwall Catapult by @yair, CC BY), clips fire / roll / idle. */
public class CorpseWagonUnit extends RoceVillagerSoldier implements RoceSiegeUnit {
    final static public float maxHealth = 55f, movementSpeed = 0.17f, attackDamage = 8.0f, attacksPerSecond = 0.1818f, attackRange = 22f, armorValue = 8f, rangedDamageResist = 0f;

    public CorpseWagonUnit(EntityType<? extends Vindicator> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected VillagerProfession profession() { return null; }
    @Override protected boolean ranged() { return true; }
    @Override protected ItemStack mainHandItem() { return new ItemStack(ItemRegistrar.HAND_BOMBARD.get()); }
    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override protected boolean canShellBuildings() { return true; }
    @Override public ResourceCost getCost() { return ResourceCosts.CORPSE_WAGON; }
    @Override public float getBuildingDamage() { return attackDamage; }

    @Override
    public void performUnitRangedAttack(LivingEntity target, float velocity) {
        shoot(target.getX(), target.getY(0.4), target.getZ());
        if (!level().isClientSide() && target instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }

    @Override
    public void performUnitRangedAttack(double x, double y, double z, float velocity) { shoot(x, y, z); }

    private void shoot(double tx, double ty, double tz) {
        if (level().isClientSide()) return;
        RoceShell shell = new RoceShell(level(), this, new ItemStack(Items.ROTTEN_FLESH), 2.0F);
        shell.setPos(getX(), getEyeY() - 0.1, getZ());
        double dx = tx - shell.getX(), dy = ty - shell.getY(), dz = tz - shell.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        shell.shoot(dx, flat * RoceShell.launchSlope(flat, dy, 1.4, 0.04), dz, 1.4F, 1.0F); // aimed so that it lands on the target
        this.playSound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 1.2F, 0.6F);
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        if (level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getEyeY(), getZ(), 4, 0.2, 0.1, 0.2, 0.01);
        level().addFreshEntity(shell);
        if (level() instanceof ServerLevel sl2)
            com.solegendary.reignofnether.roce.PlagueClouds.fired(sl2, getOwnerName(), new net.minecraft.world.phys.Vec3(tx, ty, tz), (int) (flat * 1.6) + 5);
    }

    /** HUD: what a direct hit of the shell really does to an unarmoured unit */
    @Override public double getShownDamage() { return 13 * blastUnitMult; }

    /** it cannot shoot enemies closer than this, so units that reach it (cavalry above all) beat it unless it is guarded, like a Meat Wagon */
    public float minRange = 6f;
    @Override public float getMinAttackRange() { return minRange; }

    /** share of its blast (13 on a direct hit) that units take; buildings are not affected (UnitServerEvents.onEntityDamaged) */
    public float blastUnitMult = attackDamage / 13f;
}

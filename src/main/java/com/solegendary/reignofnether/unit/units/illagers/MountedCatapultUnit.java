package com.solegendary.reignofnether.unit.units.illagers;

import com.solegendary.reignofnether.unit.units.villagers.RoceVillagerSoldier;

import com.solegendary.reignofnether.entities.BlazeUnitFireball;
import com.solegendary.reignofnether.entities.RoceShell;
import com.solegendary.reignofnether.fogofwar.FogOfWarClientboundPacket;
import com.solegendary.reignofnether.registrars.ItemRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.Relationship;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.RoceSiegeUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.ArrayList;

/** ROCE (Illager, Siege Camp): Mounted Catapult "Rook" (old mod v939). A RoN unit body drawn as the Blockbench cart pulled by a
 *  horse; it lobs a boulder (28 range, 9.7 damage, also to buildings) every 3.3 s. Stats from the old mod's Balance table. */
public class MountedCatapultUnit extends RoceVillagerSoldier implements RoceSiegeUnit {

    final static public float maxHealth = 45f;
    final static public float movementSpeed = 0.30f; // was 0.36 (faster than every cavalry unit); now the same as the War Wagon, so cavalry can catch it
    final static public float attackDamage = 9.7f;
    final static public float attacksPerSecond = 0.303f;
    final static public float attackRange = 28f;
    final static public float armorValue = 2f;
    final static public float rangedDamageResist = 0f;

    public MountedCatapultUnit(EntityType<? extends Vindicator> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected VillagerProfession profession() { return null; }
    @Override protected boolean ranged() { return true; }
    @Override protected ItemStack mainHandItem() { return new ItemStack(ItemRegistrar.HAND_BOMBARD.get()); }
    @Override protected ItemStack offHandItem() { return ItemStack.EMPTY; }
    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override protected boolean canShellBuildings() { return true; }
    @Override public ResourceCost getCost() { return ResourceCosts.MOUNTED_CATAPULT; }

    @Override
    public void performUnitRangedAttack(LivingEntity pTarget, float velocity) {
        shootShell(pTarget.getX(), pTarget.getY(0.4), pTarget.getZ(), new ItemStack(net.minecraft.world.item.Items.COBBLESTONE), 2.0F);
        if (!level().isClientSide() && pTarget instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }

    @Override
    public void performUnitRangedAttack(double x, double y, double z, float velocity) {
        shootShell(x, y, z, new ItemStack(net.minecraft.world.item.Items.COBBLESTONE), 2.0F);
    }

    private void shootShell(double tx, double ty, double tz, ItemStack look, float radius) {
        if (level().isClientSide()) return;
        RoceShell shell = new RoceShell(level(), this, look, radius);
        shell.setPos(getX(), getEyeY() - 0.1, getZ());
        if (com.solegendary.reignofnether.roce.RoceTech.firePots(this)) shell.setFireSeconds(4);
        double dx = tx - shell.getX(), dy = ty - shell.getY(), dz = tz - shell.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        shell.shoot(dx, flat * com.solegendary.reignofnether.entities.RoceShell.launchSlope(flat, dy, 1.4, 0.04), dz, 1.4F, 1.0F); // aimed to land on the target
        this.playSound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 1.2F, 0.6F);
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        if (level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getEyeY(), getZ(), 4, 0.2, 0.1, 0.2, 0.01);
        level().addFreshEntity(shell);
    }

    @Override public float getBuildingDamage() { return 9.7f; }

    /** HUD: what a direct hit of the shell really does to an unarmoured unit */
    @Override public double getShownDamage() { return 13; }
    @Override public float getBlastUnitMult() { return 13f / FULL_BLAST; }
}

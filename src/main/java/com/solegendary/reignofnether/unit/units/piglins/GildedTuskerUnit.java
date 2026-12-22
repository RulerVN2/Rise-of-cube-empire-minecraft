package com.solegendary.reignofnether.unit.units.piglins;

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

/** ROCE (Nether, Portal Military): Gilded Tusker (old mod, Blockbench model "Stormbolt Ballista"). Direct-fire ballista: fast flat bolts, range 26, hurt units and buildings. */
public class GildedTuskerUnit extends RoceVillagerSoldier implements RoceSiegeUnit, com.solegendary.reignofnether.unit.interfaces.DirectHitShooter {
    final static public float maxHealth = 60f, movementSpeed = 0.2f, attackDamage = 14.0f, attacksPerSecond = 0.2222f, attackRange = 26f, armorValue = 2f, rangedDamageResist = 0f;

    private static final float BLAST_RADIUS = 2.0F;   // same as the Cannon

    public GildedTuskerUnit(EntityType<? extends Vindicator> entityType, Level level) { super(entityType, level); }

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
    @Override public ResourceCost getCost() { return ResourceCosts.GILDED_TUSKER; }
    @Override public float getBuildingDamage() { return attackDamage; }

    @Override
    public void performUnitRangedAttack(LivingEntity target, float velocity) {
        var aim = leadTarget(target, 2.8);
        shoot(aim.x, aim.y, aim.z);
        if (!level().isClientSide() && target instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }

    @Override
    public void performUnitRangedAttack(double x, double y, double z, float velocity) { shoot(x, y, z); }

    private void shoot(double tx, double ty, double tz) {
        if (level().isClientSide()) return;
        RoceShell shell = new RoceShell(level(), this, new ItemStack(Items.GOLD_NUGGET), BLAST_RADIUS);
        shell.setPos(getX(), getEyeY() - 0.1, getZ());
        double dx = tx - shell.getX(), dy = ty - shell.getY(), dz = tz - shell.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        shell.shoot(dx, flat * com.solegendary.reignofnether.entities.RoceShell.launchSlope(flat, dy, 2.8, 0.04), dz, 2.8F, 1.0F); // aimed to land on the target
        this.playSound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 1.2F, 0.6F);
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        if (level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getEyeY(), getZ(), 4, 0.2, 0.1, 0.2, 0.01);
        level().addFreshEntity(shell);
    }

    private LivingEntity directHit = null;
    @Override public LivingEntity getDirectHit() { return directHit; }
    @Override public void setDirectHit(LivingEntity victim) { directHit = victim; }
}

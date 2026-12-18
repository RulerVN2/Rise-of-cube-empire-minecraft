package com.solegendary.reignofnether.unit.units.monsters;

import com.solegendary.reignofnether.entities.AcidBottle;
import com.solegendary.reignofnether.entities.RoceShell;
import com.solegendary.reignofnether.fogofwar.FogOfWarClientboundPacket;
import com.solegendary.reignofnether.registrars.ItemRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.RoceVillagerSoldier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** ROCE (The Horde, Blight Forge): Acid Thrower. A tracked cart that lobs bottles of acid: little damage, but every enemy unit hit is Corroded
 *  (-3 armour for 5 s, refreshed not stacked). The bottle leaves 7 ticks into the "fire" clip of the model, when the arm releases it. */
public class AcidThrowerUnit extends RoceVillagerSoldier {
    final static public float maxHealth = 45f, movementSpeed = 0.2f, attackDamage = 3.0f, attacksPerSecond = 0.25f, attackRange = 20f, armorValue = 1f, rangedDamageResist = 0f;
    private static final int RELEASE_TICKS = 7;

    private Vec3 pendingTarget;
    private int releaseAt = -1;

    public AcidThrowerUnit(EntityType<? extends Vindicator> entityType, Level level) { super(entityType, level); }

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
    @Override public ResourceCost getCost() { return ResourceCosts.ACID_THROWER; }

    @Override
    public void performUnitRangedAttack(LivingEntity target, float velocity) {
        start(target.getX(), target.getY(0.4), target.getZ());
        if (!level().isClientSide() && target instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }

    @Override
    public void performUnitRangedAttack(double x, double y, double z, float velocity) { start(x, y, z); }

    private void start(double tx, double ty, double tz) {
        if (level().isClientSide() || releaseAt >= 0) return;
        pendingTarget = new Vec3(tx, ty, tz);
        releaseAt = tickCount + RELEASE_TICKS;
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
    }

    @Override
    public void tick() {
        super.tick();
        if (releaseAt >= 0 && tickCount >= releaseAt && level() instanceof ServerLevel sl) {
            releaseAt = -1;
            Vec3 t = pendingTarget;
            AcidBottle b = new AcidBottle(sl, this, attackDamage);
            b.setPos(getX(), getY() + 2.0, getZ());
            double dx = t.x - b.getX(), dy = t.y - b.getY(), dz = t.z - b.getZ();
            double flat = Math.sqrt(dx * dx + dz * dz);
            b.shoot(dx, flat * RoceShell.launchSlope(flat, dy, 1.1, 0.04), dz, 1.1F, 0.5F);
            this.playSound(SoundEvents.SPLASH_POTION_THROW, 1.0F, 0.8F);
            sl.addFreshEntity(b);
        }
    }
}

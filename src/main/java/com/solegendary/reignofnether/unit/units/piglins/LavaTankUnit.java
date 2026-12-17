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

/** ROCE (Nether, Portal Military): Lava Tank (old mod, Blockbench model). Short-range flamethrower: a stream of fire shots (range 6) that set targets and buildings alight. */
public class LavaTankUnit extends RoceVillagerSoldier implements RoceSiegeUnit {
    final static public float maxHealth = 110f, movementSpeed = 0.2f, attackDamage = 3.0f, attacksPerSecond = 1.667f, attackRange = 6f, armorValue = 10f, rangedDamageResist = 0f;

    public LavaTankUnit(EntityType<? extends Vindicator> entityType, Level level) { super(entityType, level); }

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
    @Override public ResourceCost getCost() { return ResourceCosts.LAVA_TANK; }
    @Override public float getBuildingDamage() { return attackDamage; }

    private boolean isFoe(LivingEntity e) {
        // not isAlliedTo(): this body is an illager, and AbstractIllager.isAlliedTo treats every teamless illager (the Militia too) as an ally
        if (e == this || !e.isAlive() || !(e instanceof Unit)) return false;
        return com.solegendary.reignofnether.unit.UnitServerEvents.getUnitToEntityRelationship(this, e) == com.solegendary.reignofnether.unit.Relationship.HOSTILE;
    }

    /** the old mod's flame cone: every enemy unit within 6 blocks in front (a ~45 degree half-angle) is hurt and set alight */
    @Override
    public void performUnitRangedAttack(LivingEntity target, float velocity) {
        if (level().isClientSide()) return;
        net.minecraft.world.phys.Vec3 dir = target.position().subtract(position()).multiply(1, 0, 1);
        dir = dir.lengthSqr() < 1.0E-6 ? new net.minecraft.world.phys.Vec3(0, 0, 1) : dir.normalize();
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(attackRange + 1, 2, attackRange + 1), this::isFoe)) {
            net.minecraft.world.phys.Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
            double d = to.length();
            if (d > attackRange + e.getBbWidth() * 0.5 || (d > 1.5 && to.normalize().dot(dir) < 0.7)) continue;
            e.invulnerableTime = 0;
            if (e.hurt(damageSources().mobAttack(this), attackDamage)) e.setSecondsOnFire(3);
        }
        this.playSound(SoundEvents.BLAZE_SHOOT, 0.8F, 0.8F);
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        if (level() instanceof ServerLevel sl)
            for (int i = 1; i <= 5; i++)
                sl.sendParticles(ParticleTypes.FLAME, getX() + dir.x * i, getY() + 1.0, getZ() + dir.z * i, 3, 0.25, 0.2, 0.25, 0.02);
        if (target instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }

    @Override
    public void performUnitRangedAttack(double x, double y, double z, float velocity) { shoot(x, y, z); }

    private void shoot(double tx, double ty, double tz) {
        if (level().isClientSide()) return;
        RoceShell shell = new RoceShell(level(), this, new ItemStack(Items.MAGMA_BLOCK), 1.0F);
        shell.setPos(getX(), getEyeY() - 0.1, getZ());
        shell.setFireSeconds(4);
        double dx = tx - shell.getX(), dy = ty - shell.getY(), dz = tz - shell.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        shell.shoot(dx, dy + flat * 0.06, dz, 1.6F, 1.0F);
        this.playSound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 1.2F, 0.6F);
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        if (level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getEyeY(), getZ(), 4, 0.2, 0.1, 0.2, 0.01);
        level().addFreshEntity(shell);
    }
}

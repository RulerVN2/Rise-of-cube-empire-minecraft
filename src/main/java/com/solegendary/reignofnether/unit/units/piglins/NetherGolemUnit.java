package com.solegendary.reignofnether.unit.units.piglins;

import com.solegendary.reignofnether.entities.RoceShell;
import com.solegendary.reignofnether.fogofwar.FogOfWarClientboundPacket;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.DirectHitShooter;
import com.solegendary.reignofnether.unit.interfaces.RoceSiegeUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** ROCE (Nether, Portal Military, needs a Fortress): Nether Golem (the artist's Gilded Golem). A heavy front-line unit: a two-fisted
 *  slam on enemies within 3 blocks, a thrown blackstone boulder at those further off and at buildings. Model supplied by the project owner. */
public class NetherGolemUnit extends RoceClipUnit implements RoceSiegeUnit, DirectHitShooter {
    final static public float maxHealth = 200f, movementSpeed = 0.21f, attackDamage = 11f, attacksPerSecond = 0.4f, attackRange = 14f, armorValue = 5f, rangedDamageResist = 0.2f;
    private static final double MELEE_REACH = 3;
    private LivingEntity directHit;

    public NetherGolemUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override protected boolean canShellBuildings() { return true; }
    @Override public ResourceCost getCost() { return ResourceCosts.NETHER_GOLEM; }
    @Override public float getBuildingDamage() { return 5f; }
    @Override public double getShownDamage() { return attackDamage; }
    @Override public float getBlastUnitMult() { return attackDamage * 0.5f / FULL_BLAST; }
    @Override public LivingEntity getDirectHit() { return directHit; }
    @Override public void setDirectHit(LivingEntity victim) { directHit = victim; }
    @Override protected int releaseTick(boolean melee) { return melee ? 17 : 24; }
    @Override protected int clipTicks(boolean melee) { return melee ? 28 : 40; }

    private boolean within(LivingEntity target, double reach) {
        return Math.hypot(target.getX() - getX(), target.getZ() - getZ()) - target.getBbWidth() / 2 <= reach && Math.abs(target.getY() - getY()) < 3;
    }

    @Override protected boolean useMelee(LivingEntity target) { return within(target, MELEE_REACH); }

    @Override
    protected void release(LivingEntity target, Vec3 point, boolean melee) {
        if (melee) {
            if (target != null && within(target, MELEE_REACH + 1)) doHurtTarget(target);
            this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 0.7F);
            return;
        }
        Vec3 from = modelPoint(11, 42.287, -31.01);
        Vec3 at = target != null ? leadTarget(target, 1.2) : point;
        RoceShell rock = new RoceShell(level(), this, new ItemStack(Items.BLACKSTONE), 1.5F);
        rock.setShipShot(RoceShell.GOLEM_ROCK);
        rock.setPos(from.x, from.y, from.z);
        double dx = at.x - from.x, dy = at.y - from.y, dz = at.z - from.z, flat = Math.sqrt(dx * dx + dz * dz);
        rock.shoot(dx, flat * RoceShell.launchSlope(flat, dy, 1.2, 0.04), dz, 1.2F, 0.5F);
        level().addFreshEntity(rock);
        this.playSound(SoundEvents.ANCIENT_DEBRIS_BREAK, 1.5F, 0.6F);
        if (level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.SMOKE, from.x, from.y, from.z, 8, 0.3, 0.3, 0.3, 0.02);
        if (target instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }
}

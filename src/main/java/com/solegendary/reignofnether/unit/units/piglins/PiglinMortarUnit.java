package com.solegendary.reignofnether.unit.units.piglins;

import com.solegendary.reignofnether.entities.RoceShell;
import com.solegendary.reignofnether.fogofwar.FogOfWarClientboundPacket;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.interfaces.RoceSiegeUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.RoceClipUnit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** ROCE (Nether, Portal Military, needs a Fortress): Piglin Mortar. Two Piglins and a mortar: a high, slow shot with a wide blast,
 *  and nothing it can do about an enemy that gets close. Model supplied by the project owner. */
public class PiglinMortarUnit extends RoceClipUnit implements RoceSiegeUnit {
    final static public float maxHealth = 60f, movementSpeed = 0.18f, attackDamage = 14f, attacksPerSecond = 0.1667f, attackRange = 28f, armorValue = 2f, rangedDamageResist = 0f;
    private static final float BLAST_RADIUS = 2.5f;
    /** rise per flat block of the barrel: 32 degrees off the vertical */
    private static final double SLOPE = 1.6, GRAVITY = 0.04;

    public PiglinMortarUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override protected boolean canShellBuildings() { return true; }
    @Override public ResourceCost getCost() { return ResourceCosts.PIGLIN_MORTAR; }
    @Override public float getBuildingDamage() { return 18f; }
    @Override public float getMinAttackRange() { return 8f; }
    @Override public double getShownDamage() { return attackDamage; }
    @Override public float getBlastUnitMult() { return attackDamage / FULL_BLAST; }
    @Override protected int releaseTick(boolean melee) { return 28; }
    @Override protected int clipTicks(boolean melee) { return 48; }

    /** the speed at which a shell leaving at SLOPE comes down on a spot flat blocks away and dy higher (same drag and gravity as RoceShell) */
    static double speedFor(double flat, double dy) {
        double low = 0.3, high = 4;
        for (int i = 0; i < 30; i++) {
            double speed = (low + high) / 2, len = Math.sqrt(1 + SLOPE * SLOPE);
            double vx = speed / len, vy = speed * SLOPE / len, x = 0, y = 0;
            for (int t = 0; t < 200 && (vy > 0 || y > dy); t++) {
                x += vx; y += vy;
                vx *= 0.99; vy = vy * 0.99 - GRAVITY;
            }
            if (x < flat) low = speed; else high = speed;
        }
        return (low + high) / 2;
    }

    @Override
    protected void release(LivingEntity target, Vec3 point, boolean melee) {
        Vec3 from = modelPoint(0, 24.11, -9.07);
        Vec3 at = target != null ? target.position().add(0, 0.3, 0) : point;
        RoceShell shell = new RoceShell(level(), this, new ItemStack(Items.MAGMA_BLOCK), BLAST_RADIUS);
        shell.setShipShot(RoceShell.MORTAR_SHELL);
        shell.setPos(from.x, from.y, from.z);
        double dx = at.x - from.x, dz = at.z - from.z, flat = Math.sqrt(dx * dx + dz * dz);
        shell.shoot(dx, flat * SLOPE, dz, (float) speedFor(flat, at.y - from.y), 0.5F);
        level().addFreshEntity(shell);
        this.playSound(SoundEvents.GENERIC_EXPLODE, 1.2F, 1.3F);
        if (level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, from.x, from.y, from.z, 8, 0.2, 0.2, 0.2, 0.03);
            sl.sendParticles(ParticleTypes.FLAME, from.x, from.y, from.z, 6, 0.1, 0.1, 0.1, 0.04);
        }
        if (target instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }
}

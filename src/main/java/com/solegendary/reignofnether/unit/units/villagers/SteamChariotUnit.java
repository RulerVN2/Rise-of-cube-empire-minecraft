package com.solegendary.reignofnether.unit.units.villagers;

import com.solegendary.reignofnether.fogofwar.FogOfWarClientboundPacket;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.roce.RoceShipBolt;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** ROCE (Villager, Stable): Steam Chariot Archer, the fast ranged cavalry that takes the Llama's place. Model supplied by the project owner. */
public class SteamChariotUnit extends RoceClipUnit {
    final static public float maxHealth = 75f, movementSpeed = 0.32f, attackDamage = 5f, attacksPerSecond = 0.55f, attackRange = 16f, armorValue = 2f, rangedDamageResist = 0.1f;

    public SteamChariotUnit(EntityType<? extends Vindicator> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override public ResourceCost getCost() { return ResourceCosts.STEAM_CHARIOT; }
    @Override protected int releaseTick(boolean melee) { return 15; }
    @Override protected int clipTicks(boolean melee) { return 32; }

    @Override
    protected void release(LivingEntity target, Vec3 point, boolean melee) {
        Vec3 from = modelPoint(-3.5, 36, 1.5);
        Vec3 at = target != null ? target.position().add(0, target.getBbHeight() * 0.6, 0) : point;
        Vec3 way = at.subtract(from);
        if (way.lengthSqr() < 0.01) return;
        RoceShipBolt arrow = new RoceShipBolt(EntityRegistrar.SHIP_BOLT.get(), level());
        arrow.setLook(RoceShipBolt.CHARIOT);
        arrow.aimAt(target);
        arrow.launch(this, from, way.normalize(), getUnitAttackDamage(), way.length() + 3);
        level().addFreshEntity(arrow);
        this.playSound(SoundEvents.CROSSBOW_SHOOT, 1.0F, 1.0F);
        if (target instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }
}

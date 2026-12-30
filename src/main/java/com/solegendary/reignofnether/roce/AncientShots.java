package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.entities.RoceShell;
import com.solegendary.reignofnether.fogofwar.FogOfWarClientboundPacket;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** ROCE (Ancient): the shots of the Ancient units. */
public final class AncientShots {
    private AncientShots() { }

    /** a straight arrow or bolt at the target (or the spot), turned sideways by {@code turn} degrees; it stops in the first enemy it meets */
    public static void bolt(Mob shooter, LivingEntity target, Vec3 point, Vec3 from, int look, float damage, int turn) {
        Vec3 at = target != null ? target.position().add(0, target.getBbHeight() * 0.6, 0) : point;
        Vec3 way = at.subtract(from);
        if (way.lengthSqr() < 0.01) return;
        RoceShipBolt bolt = new RoceShipBolt(EntityRegistrar.SHIP_BOLT.get(), shooter.level());
        bolt.setLook(look);
        bolt.aimAt(target);
        bolt.launch(shooter, from, way.normalize().yRot((float) Math.toRadians(turn)), damage, way.length() + 4);
        shooter.level().addFreshEntity(bolt);
        shooter.playSound(SoundEvents.CROSSBOW_SHOOT, 0.8F, 1.0F);
        reveal(shooter, target);
    }

    /** a heavy thing thrown in an arc that bursts where it lands (the Demolisher's stone, the Storm Roc's mace) */
    public static void lob(Mob shooter, LivingEntity target, Vec3 point, Vec3 from, int look, float radius, double speed) {
        Vec3 at = target != null ? target.position().add(0, 0.3, 0) : point;
        RoceShell shell = new RoceShell(shooter.level(), shooter, new ItemStack(Items.DEEPSLATE), radius);
        shell.setShipShot(look);
        shell.setPos(from.x, from.y, from.z);
        double dx = at.x - from.x, dy = at.y - from.y, dz = at.z - from.z, flat = Math.sqrt(dx * dx + dz * dz);
        shell.shoot(dx, flat * RoceShell.launchSlope(flat, dy, speed, 0.04), dz, (float) speed, 0.5F);
        shooter.level().addFreshEntity(shell);
        shooter.playSound(SoundEvents.ANCIENT_DEBRIS_BREAK, 1.3F, 0.7F);
        reveal(shooter, target);
    }

    private static void reveal(Mob shooter, LivingEntity target) {
        if (target instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), shooter.getId());
    }
}

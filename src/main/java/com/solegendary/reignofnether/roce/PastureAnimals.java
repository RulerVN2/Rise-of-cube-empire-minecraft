package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Prototype for the Pasture (Khitans): livestock that stands still inside the pen and that only the owner's units can kill (design note:
 *  "stays in one area for villagers to take meat, cannot run away, only the owner can kill it"). No building yet: this is the animal side, checked by a GameTest. */
@Mod.EventBusSubscriber(modid = "reignofnether")
public final class PastureAnimals {
    private PastureAnimals() {}

    /** persistent-data tag: its value is the owner's name */
    public static final String TAG = "roce_pasture";

    public static boolean isPastureAnimal(net.minecraft.world.entity.Entity e) {
        return e instanceof Animal && e.getPersistentData().contains(TAG);
    }

    /** Spawns livestock that cannot walk (no AI), is never despawned and belongs to {@code owner}. */
    public static <T extends Animal> T spawn(ServerLevel level, EntityType<T> type, BlockPos pos, String owner) {
        T animal = type.create(level);
        if (animal == null) return null;
        animal.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        animal.setNoAi(true);
        animal.setPersistenceRequired();
        animal.getPersistentData().putString(TAG, owner);
        level.addFreshEntity(animal);
        return animal;
    }

    /** Only the owner's units can hurt it. Anything else (enemy units, players, fire, explosions) does nothing; /kill and the void still work. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHurt(LivingHurtEvent evt) {
        var victim = evt.getEntity();
        if (!isPastureAnimal(victim)) return;
        if (evt.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        String owner = victim.getPersistentData().getString(TAG);
        if (evt.getSource().getEntity() instanceof Unit attacker && owner.equals(attacker.getOwnerName())) return;
        evt.setCanceled(true);
    }
}
